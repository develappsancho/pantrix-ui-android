package com.pantrixui.android.foundation.diagnostics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.ObserverModifierNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.findNearestAncestor
import androidx.compose.ui.node.observeReads
import androidx.compose.ui.platform.InspectorInfo
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.token.color.LocalPantrixColors
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.contrastRatio
import com.pantrixui.android.foundation.token.color.roles
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixGround
import kotlin.math.floor

/** How readable a colour must be on the colour under it, as WCAG 2.2 asks. */
public enum class ContrastNeed(
    /** The contrast it needs at the least, as [contrastRatio] measures it. */
    public val ratio: Float
) {
    /** Text: 4.5:1. */
    Text(TEXT_RATIO),

    /** Text of 18pt and more, or of 14pt and more in bold: 3:1. */
    LargeText(MARK_RATIO),

    /** What shows a control or its state without words, as a checkbox's box, a field's edge or a focus ring: 3:1. */
    Mark(MARK_RATIO)
}

/**
 * A colour a component draws on another, and how readable it must be there.
 *
 * @property what The pair's name in a finding, e.g. `label on container`.
 * @property foreground The colour drawn: text, an icon, a mark.
 * @property background The colour it is drawn on.
 * @property need How readable it must be.
 */
@Immutable
public data class ContrastPair(
    public val what: String,
    public val foreground: Color,
    public val background: Color,
    public val need: ContrastNeed
)

/**
 * Tells the theme's diagnostics, while they are on, which colours [component] draws on which: a pair that reads under
 * what it needs is reported as [PantrixCheck.LowContrast], once for the component and those colours however many of
 * it show them. [pairs] is called only while the diagnostics are on, and again when they or the theme's colours change.
 *
 * A background that lets through what is under it, as that of a button without a fill, is measured over the ground an
 * app's own fill tells (`LocalPantrixGround`), where one does; else on the theme's background and on its surface,
 * where the component stands on one of the theme's own grounds, and the lower of the two counts. On a fill of another
 * colour that tells no ground, which gives what stands on it a content colour of its own, such a pair is not measured:
 * what is under it is not known. Nor is a pair with an unspecified colour.
 *
 * @param component The component's name in a finding, e.g. `Button`.
 * @param pairs The colours it draws on which, in the state it is in. A disabled component, which no one is asked to
 *   read, gives none.
 */
public fun Modifier.checkContrast(
    component: String,
    pairs: () -> List<ContrastPair>
): Modifier = this then ContrastElement(component, pairs)

private data class ContrastElement(
    private val component: String,
    private val pairs: () -> List<ContrastPair>
) : ModifierNodeElement<ContrastNode>() {
    override fun create(): ContrastNode = ContrastNode(component, pairs)

    override fun update(node: ContrastNode) {
        node.update(component, pairs)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "checkContrast"
        properties["component"] = component
    }
}

/**
 * Measures the pairs of a component while the diagnostics where it stands are on, and holds a suspicion for each that
 * reads under what it needs; named after the nearest automation tag at it or around it.
 */
private class ContrastNode(
    private var component: String,
    private var pairs: () -> List<ContrastPair>
) : Modifier.Node(),
    ObserverModifierNode,
    CompositionLocalConsumerModifierNode {
    private var desk: DiagnosticsDesk? = null
    private var held: List<PairHolder> = emptyList()

    fun update(
        component: String,
        pairs: () -> List<ContrastPair>
    ) {
        this.component = component
        this.pairs = pairs
        if (isAttached) measure()
    }

    override fun onAttach() {
        measure()
    }

    override fun onDetach() {
        withdraw()
    }

    override fun onObservedReadsChanged() {
        measure()
    }

    /** Measures the pairs again, and holds what reads under its need now. */
    private fun measure() {
        withdraw()
        var diagnostics = PantrixDiagnostics.Off
        var colors: PantrixColors? = null
        var onAGround = true
        var told = Color.Unspecified
        observeReads {
            diagnostics = currentValueOf(LocalPantrixDiagnostics)
            colors = currentValueOf(LocalPantrixColors)
            // The theme's own grounds give no content colour; a fill of another colour gives its own.
            onAGround = currentValueOf(LocalPantrixContentColor).isUnspecified
            told = currentValueOf(LocalPantrixGround)
        }
        val theme = colors
        val window = currentValueOf(LocalDiagnosticsDesk)
        if (theme == null || window == null || !diagnostics.isOn) return
        val place = this
        held = pairs().mapNotNull { pair -> pair.measuredOn(theme, onAGround, told) }.map { measured ->
            PairHolder(diagnostics, measured, component, place)
        }
        held.forEach { window.raise(it.key, it) }
        desk = window
    }

    private fun withdraw() {
        desk?.let { window -> held.forEach { window.drop(it.key, it) } }
        held = emptyList()
        desk = null
    }

    /** The tag of the component, the nearest at the node or around it, and the screen it is on. */
    fun where(): Pair<String?, String?> {
        if (!isAttached) return null to null
        val tag = (findNearestAncestor(TaggedNode.Key) as? TaggedNode)?.tag
        return tag to currentValueOf(LocalTestScope)
    }

    fun bounds(): Rect? = boundsInWindowOrNull()
}

/** A pair of a component that reads under its need, in the theme it stands in. */
private class PairHolder(
    override val sink: PantrixDiagnostics,
    private val measured: MeasuredPair,
    private val component: String,
    private val node: ContrastNode
) : SuspicionHolder {
    val key: Any = ContrastKey(component, measured.pair, measured.ground)

    override val reportAfterNanos: Long
        get() = 0L

    override fun finding(): PantrixFinding {
        val (tag, screen) = node.where()
        return measured.finding(component = component, testTag = tag, screen = screen)
    }

    override fun boundsInWindow(): Rect? = node.bounds()
}

/** A pair of the theme's own colours that reads under its need. */
private class ThemePairHolder(
    override val sink: PantrixDiagnostics,
    private val measured: MeasuredPair,
    private val screen: String?
) : SuspicionHolder {
    val key: Any = ContrastKey(component = null, pair = measured.pair, ground = measured.ground)

    override val reportAfterNanos: Long
        get() = 0L

    override fun finding(): PantrixFinding = measured.finding(component = null, testTag = null, screen = screen)

    override fun boundsInWindow(): Rect? = null
}

/** What a pair of colours that reads under its need suspects: the same colours of the same component are one. */
private data class ContrastKey(
    val component: String?,
    val pair: ContrastPair,
    val ground: Color?
)

/**
 * A pair as it was measured: its contrast, and the ground it was measured on where it lets that through, the theme's or
 * the one a fill told.
 */
private class MeasuredPair(
    val pair: ContrastPair,
    val ratio: Float,
    val ground: Color?,
    val groundName: String?
) {
    fun finding(
        component: String?,
        testTag: String?,
        screen: String?
    ): PantrixFinding {
        val owner = component ?: "the theme"
        val on = when (groundName) {
            null -> ""
            TOLD -> " on the ground its fill tells, ${hexOf(ground ?: Color.Unspecified)}"
            else -> " on the theme's $groundName"
        }
        val read = ratioText(ratio)
        val needed = ratioText(pair.need.ratio)
        return PantrixFinding(
            check = PantrixCheck.LowContrast,
            component = component,
            testTag = testTag,
            screen = screen,
            message = "The ${pair.what} of $owner reads at $read:1$on, under the $needed:1 ${pair.need.word} needs. " +
                "Choose colours further apart.",
            values = buildMap {
                put(RATIO, read)
                put(NEEDED, needed)
                put(FOREGROUND, hexOf(pair.foreground))
                put(BACKGROUND, hexOf(pair.background))
                groundName?.let { put(GROUND, it) }
            }
        )
    }
}

/**
 * This pair as it is read in [theme]: null where it reads as it needs or cannot be measured. A background that lets
 * the ground through is laid over the ground a fill [told], where one did, itself over the theme's background; else
 * over the theme's background and over its surface, and the lower reading counts, where the pair is [onAGround] of
 * the theme's; on another fill it is not measured.
 */
private fun ContrastPair.measuredOn(
    theme: PantrixColors,
    onAGround: Boolean = true,
    told: Color = Color.Unspecified
): MeasuredPair? {
    val opaque = background.alpha >= 1f
    val unknown = !foreground.isSpecified || !background.isSpecified
    val known = told.isSpecified
    val readable = opaque || onAGround || known
    if (unknown || !readable) return null
    val readings = when {
        opaque -> {
            listOf(MeasuredPair(this, contrastRatio(foreground, background), ground = null, groundName = null))
        }

        known -> {
            val ground = told.compositeOver(theme.background)
            listOf(MeasuredPair(this, contrastRatio(foreground, background.compositeOver(ground)), ground, TOLD))
        }

        else -> {
            listOf(BACKGROUND to theme.background, SURFACE to theme.surface).map { (name, ground) ->
                MeasuredPair(this, contrastRatio(foreground, background.compositeOver(ground)), ground, name)
            }
        }
    }
    return readings.minBy { it.ratio }.takeIf { it.ratio < need.ratio }
}

/**
 * Raises a suspicion for each pair of the theme's own colours that reads under its need, while [diagnostics] are on:
 * the words and marks of each role on its fill and on the page, and the text and lines of the page.
 */
@Composable
internal fun CheckThemeContrast(
    colors: PantrixColors,
    diagnostics: PantrixDiagnostics,
    desk: DiagnosticsDesk,
    screen: String?
) {
    if (!diagnostics.isOn) return
    DisposableEffect(colors, diagnostics, desk, screen) {
        val held = colors.ownPairs().mapNotNull { pair -> pair.measuredOn(colors) }.map { measured ->
            ThemePairHolder(diagnostics, measured, screen)
        }
        held.forEach { desk.raise(it.key, it) }
        onDispose { held.forEach { desk.drop(it.key, it) } }
    }
}

/** The pairs of its own colours a theme is read by, as Pantrix's own sets are tested. */
private fun PantrixColors.ownPairs(): List<ContrastPair> {
    val named = listOf("primary", "success", "info", "warning", "danger", "neutral").zip(roles())
    val ofRoles = named.flatMap { (name, role) ->
        listOf(
            ContrastPair("$name.onColor on $name.color", role.onColor, role.color, ContrastNeed.Text),
            ContrastPair("$name.onContainer on $name.container", role.onContainer, role.container, ContrastNeed.Text),
            ContrastPair("$name.color on background", role.color, background, ContrastNeed.Text),
            ContrastPair("$name.color on surface", role.color, surface, ContrastNeed.Text)
        )
    }
    val texts = listOf("onSurface" to onSurface, "textPrimary" to textPrimary, "textSecondary" to textSecondary)
    val marks = listOf("borderStrong" to borderStrong, "focusRing" to focusRing)
    val grounds = listOf("background" to background, "surface" to surface)
    val ofThePage = grounds.flatMap { (groundName, ground) ->
        texts.map { (name, text) -> ContrastPair("$name on $groundName", text, ground, ContrastNeed.Text) } +
            marks.map { (name, mark) -> ContrastPair("$name on $groundName", mark, ground, ContrastNeed.Mark) }
    }
    return ofRoles + ofThePage
}

/** The word a finding says what a pair needs with. */
private val ContrastNeed.word: String
    get() = when (this) {
        ContrastNeed.Text -> "text"
        ContrastNeed.LargeText -> "large text"
        ContrastNeed.Mark -> "a mark"
    }

/** A ratio cut to its hundredths, the same in every language: `2.94`. */
private fun ratioText(ratio: Float): String {
    val hundredths = floor(ratio * HUNDRED).toInt()
    return "${hundredths / HUNDRED}.${(hundredths % HUNDRED).toString().padStart(2, '0')}"
}

/** A colour as it is written in code: `#RRGGBB`, and `#AARRGGBB` where it lets something through. */
private fun hexOf(color: Color): String {
    val argb = color.toArgb().toUInt().toString(HEX).padStart(ARGB_DIGITS, '0').uppercase()
    return "#" + if (color.alpha >= 1f) argb.drop(2) else argb
}

private const val TEXT_RATIO = 4.5f
private const val MARK_RATIO = 3f
private const val HUNDRED = 100
private const val HEX = 16
private const val ARGB_DIGITS = 8
private const val RATIO = "ratio"
private const val NEEDED = "needed"
private const val FOREGROUND = "foreground"
private const val BACKGROUND = "background"
private const val SURFACE = "surface"
private const val TOLD = "told ground"
private const val GROUND = "ground"

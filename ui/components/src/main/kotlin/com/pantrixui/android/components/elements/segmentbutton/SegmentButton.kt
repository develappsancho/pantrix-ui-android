package com.pantrixui.android.components.elements.segmentbutton

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.platform.LocalGraphicsContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import androidx.compose.ui.util.lerp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.selection.FocusGoesWithTheStop
import com.pantrixui.android.components.elements.selection.NO_PART
import com.pantrixui.android.components.elements.selection.arrowTarget
import com.pantrixui.android.components.elements.selection.fairWidths
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.selection.stopFor
import com.pantrixui.android.components.elements.selection.walkingShowsTheFocus
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.a11y.minTouchTarget
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.shadow.PantrixShadow
import com.pantrixui.android.foundation.token.shadow.toShadow
import com.pantrixui.android.foundation.token.style.toShape
import com.pantrixui.android.foundation.token.typography.ProvidePantrixTextStyle

/**
 * One choice of [PantrixSegmentButton]: the value it stands for, its label, an icon or a slot before it, a slot after
 * it, and a key for automation.
 *
 * Two options are equal when what they hold is: the slots by the lambdas themselves, which a list of options made
 * anew each time it is drawn gives anew. Keep such a list in a `remember` where it is long or drawn often.
 *
 * @property value What the control gives to its `onSelect` when the segment is chosen, and compares with its
 *   `selected` by `==`.
 * @property label The visible text, and the segment's name for a screen reader.
 * @property icon Drawn before the label, in the label's colour, or null for none. A screen reader passes over it.
 * @property enabled Whether the segment can be chosen. A press does nothing on one that cannot, and the arrow keys
 *   skip it.
 * @property leading What stands before the label in place of [icon]: no larger than the style's icon size, in the
 *   label's colour of the segment's state, chosen, not chosen or disabled, which it may set otherwise for itself, as
 *   a group's own dot does. Null leaves the icon as it is.
 * @property trailing What follows the label at the icon's distance, as large as it is, in the label's colour and
 *   type: how many there are of what the segment shows, `214`. It takes its room before the label, which is cut
 *   where the segment is narrow. The segment is named by its label, and a screen reader hears the slot's words after
 *   it.
 * @property tagKey The segment's automation key, the same in every language: the segment is `Segment_<tagKey>`, or
 *   `Segment_<index>` without one, inside the tag of a control that has a key: `SegmentButton_sort.Segment_newest`.
 */
@Immutable
public class SegmentOption<out T>(
    public val value: T,
    public val label: String,
    public val icon: ImageVector? = null,
    public val enabled: Boolean = true,
    public val leading: (@Composable () -> Unit)? = null,
    public val trailing: (@Composable () -> Unit)? = null,
    public val tagKey: String? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is SegmentOption<*> &&
            value == other.value && label == other.label && icon == other.icon &&
            enabled == other.enabled && leading == other.leading && trailing == other.trailing &&
            tagKey == other.tagKey
    }

    override fun hashCode(): Int = arrayOf(value, label, icon, enabled, leading, trailing, tagKey).contentHashCode()

    override fun toString(): String = "SegmentOption(value=$value, label=$label, icon=$icon, enabled=$enabled, " +
        "leading=$leading, trailing=$trailing, tagKey=$tagKey)"
}

/**
 * A segment button: a small set of choices side by side in one control, one of them chosen.
 *
 * It is a radio group drawn as one control. A screen reader hears a group of radio buttons, one of them selected, and
 * a choice changes what is on the screen around it at once: a list's order, a chart's span, a map's layer. A pill
 * slides to the chosen segment, and its label takes the primary colour. Choosing the segment that is chosen already
 * does nothing.
 *
 * The control is one stop for Tab, on the chosen segment. The arrow keys choose the next or the previous segment, the
 * other way round in a right-to-left layout, round from the last to the first, and skip a segment that cannot be
 * chosen. A press takes the focus to the control where a press can.
 *
 * The track is as tall as the style says, with the theme's touch target reserved around it. A label set larger than
 * the track, at a large font scale, makes it taller. Use it for two to five choices of a word or two: for more, or for
 * longer ones, a radio group; for actions rather than a choice, buttons.
 *
 * @param options the choices, in order. An empty list draws nothing.
 * @param selected the value of the chosen segment, compared with each option's by `==`. A value no option has, null
 *   among them, chooses none: no segment is selected and no pill is drawn.
 * @param onSelect called with the value of the segment the user chose, by a press or by a key, when it is not the
 *   chosen one already. The control chooses nothing by itself: a segment is chosen when [selected] says so.
 * @param modifier the control's modifier, outside the touch target it reserves.
 * @param enabled false disables every segment. The pill stays where it is, so that the choice can still be read.
 * @param fullWidth true spans the control across the width it is given, each segment taking an equal share, so that
 *   the segments stay where they are whatever their labels say in another language. False makes each segment as wide
 *   as its label; in a room too narrow for that, the short labels stay whole and the long ones share what is left.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this control's own colours: the ones it sets, with the theme's for the rest. A disabled control's
 *   track and a segment that cannot be chosen keep the theme's.
 * @param labelStyle the type the labels are set in: the style's `labelRole` at its `labelWeight`, which is the theme's
 *   `label` unless a style gives one. A label set larger than the track makes it taller, as a large font scale does.
 * @param contentDescription what a screen reader calls the group of segments, as a radio group is called by what it
 *   chooses: `Indentation`. Where words beside the control say it, the same words; null for a group heard by its
 *   segments alone.
 * @param tagKey the control's automation key: the control is `SegmentButton_<tagKey>`, and its segments are named
 *   inside it, `SegmentButton_<tagKey>.Segment_<key>`, so that two controls with the same options are told apart. A
 *   choice is reported as a `SegmentButton` event, `select`, which carries the segment's key, or its place without one,
 *   and never its label.
 */
@PantrixComponent(
    name = "SegmentButton",
    category = "elements",
    description = "A small set of choices side by side in one control, one of them chosen: a radio group drawn as " +
        "one control, with a pill that slides to the choice.",
    keywords = ["segmented control", "segmented button", "toggle group", "button toggle", "single choice"]
)
@PantrixExample(
    title = "A list's sort order",
    code = """
var sort by rememberSaveable { mutableStateOf(Sort.Newest) }
PantrixSegmentButton(
    options = listOf(
        SegmentOption(Sort.Newest, stringResource(R.string.newest), tagKey = "newest"),
        SegmentOption(Sort.Cheapest, stringResource(R.string.cheapest), tagKey = "cheapest"),
        SegmentOption(Sort.Nearest, stringResource(R.string.nearest), tagKey = "nearest")
    ),
    selected = sort,
    onSelect = { sort = it },
    tagKey = "sort"
)
"""
)
@PantrixExample(
    title = "In a toolbar, sized to its labels",
    code = """
PantrixSegmentButton(
    options = spans.map { SegmentOption(it, it.label, tagKey = it.name) },
    selected = span,
    onSelect = { span = it },
    fullWidth = false,
    tagKey = "span"
)
"""
)
@PantrixExample(
    title = "With icons, and a choice that is not open yet",
    code = """
PantrixSegmentButton(
    options = listOf(
        SegmentOption("list", stringResource(R.string.list), icon = PantrixIcons.Menu, tagKey = "list"),
        SegmentOption("map", stringResource(R.string.map), PantrixIcons.Search, enabled = false, tagKey = "map")
    ),
    selected = view,
    onSelect = { view = it },
    tagKey = "view"
)
"""
)
@PantrixExample(
    title = "A pill in colours of its own",
    code = """
val primary = PantrixTheme.colors.primary
PantrixSegmentButton(
    options = sorts,
    selected = sort,
    onSelect = { sort = it },
    colors = SegmentButtonColors(pill = primary.color, selectedContent = primary.onColor),
    tagKey = "sort"
)
"""
)
@Composable
public fun <T> PantrixSegmentButton(
    options: List<SegmentOption<T>>,
    selected: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fullWidth: Boolean = true,
    style: SegmentButtonStyle? = null,
    colors: SegmentButtonColors? = null,
    labelStyle: TextStyle = PantrixTheme.style(SegmentButtonStyle, style).labelled(),
    contentDescription: String? = null,
    tagKey: String? = null
) {
    if (options.isEmpty()) return
    val resolved = PantrixTheme.style(SegmentButtonStyle, style)
    val theme = PantrixTheme.colors
    val own = colors.orTheme()
    val ltr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val tag = rememberPantrixTestTag("SegmentButton", tagKey = tagKey)
    val chosen = options.indexOfFirst { it.value == selected }
    // A segment that cannot be chosen takes no focus, so a disabled control is no stop whatever this says.
    val tabStop = options.stopFor(chosen) { it.enabled }
    val focusRequesters = remember(options.size) { List(options.size) { FocusRequester() } }
    var focused by remember { mutableStateOf(false) }
    val slide = remember { PillSlide() }
    val track = resolved.shape.toShape()
    val pill = remember(track, resolved.trackPadding) { InsetShape(track, resolved.trackPadding) }
    val select = rememberSegmentSelect(options, onSelect, tag)
    val pillShadow = rememberPillShadow(pill, resolved.pillShadow.toShadow())

    FocusGoesWithTheStop(focusRequesters, tabStop, focused)
    PillSlidesToTheSelection(slide, chosen)

    Layout(
        content = {
            options.forEachIndexed { index, option ->
                Segment(
                    option = option,
                    tag = rememberPartTestTag(tag, tagKey, "Segment", option.tagKey ?: index.toString()),
                    chosen = index == chosen,
                    active = enabled && option.enabled,
                    tabStop = index == tabStop,
                    style = resolved,
                    colors = own,
                    shape = pill,
                    labelStyle = labelStyle,
                    focusRequester = focusRequesters[index],
                    onClick = {
                        // A segment that is not the stop cannot take the focus by itself: the stop takes it, and the
                        // focus goes on from there with the choice.
                        if (focusRequesters.getOrNull(tabStop)?.requestFocus() == true) focused = true
                        if (index != chosen) select(index)
                    },
                    onKey = { key ->
                        val target = options.arrowTarget(key, from = index, ltr = ltr) { it.enabled }
                        if (target != NO_PART && target != chosen) select(target)
                        target != NO_PART
                    }
                )
            }
        },
        modifier = modifier
            .pantrixTestTag(tag)
            .checkContrast("SegmentButton") { own.readablePairs(enabled) }
            // Outside the track, so that the room it reserves is not drawn as the track. With full width the segments
            // share the most the control is given: it fills its parent without a fillMaxWidth.
            .minTouchTarget(PantrixTheme.platform.minTouchTarget)
            .onFocusChanged { focused = it.hasFocus }
            .track(track, own.track.takeIf { enabled } ?: theme.disabledContainer, resolved, own.border)
            // After the padding, so that the pill is drawn where the segments are placed.
            .pill(slide, chosen, pill, own.pill, pillShadow)
            .selectableGroup()
            .thenIf(contentDescription != null) {
                semantics { this.contentDescription = contentDescription.orEmpty() }
            },
        measurePolicy = remember(fullWidth, resolved, slide) { SegmentsMeasurePolicy(fullWidth, resolved, slide) }
    )
}

/**
 * One segment: an icon or a slot, a label and a slot after it in the middle of its share of the track, in the colour
 * of what the segment is, and one radio button for a screen reader, named by its label. The focus ring goes inside
 * the segment, which the track would cut off outside it.
 */
@Composable
private fun <T> Segment(
    option: SegmentOption<T>,
    tag: String?,
    chosen: Boolean,
    active: Boolean,
    tabStop: Boolean,
    style: SegmentButtonStyle,
    colors: SegmentButtonColors,
    shape: Shape,
    labelStyle: TextStyle,
    focusRequester: FocusRequester,
    onClick: () -> Unit,
    onKey: (Key) -> Boolean
) {
    val theme = PantrixTheme.colors
    val platform = PantrixTheme.platform
    val source = remember { MutableInteractionSource() }
    val ink = when {
        !active -> theme.disabledContent
        chosen -> colors.selectedContent
        else -> colors.unselectedContent
    }
    // The ring is drawn inside the segment, on the pill or on the track: the theme's on the theme's own two fills,
    // and on a fill of the caller's what the segment is written in.
    val themes = if (chosen) colors.pill == theme.surface else colors.track == theme.neutral.container
    val ring = if (themes) theme.focusRing else ink
    Row(
        modifier = Modifier
            .pantrixTestTag(tag)
            .checkName("SegmentButton", option.label)
            .focusRequester(focusRequester)
            // One stop for Tab: the arrow keys reach the others.
            .focusProperties { canFocus = tabStop }
            .walkingShowsTheFocus()
            .onPreviewKeyEvent { event -> event.type == KeyEventType.KeyDown && onKey(event.key) }
            .focusRing(source, shape, ring, platform.focusRingWidth, inset = true)
            .clip(shape)
            .thenIf(!chosen) { underAPointer(source, ink) }
            .selectable(
                selected = chosen,
                interactionSource = source,
                // None on the chosen segment: pressing the choice again does nothing, and a press drawn over the pill
                // would say it did.
                indication = if (chosen) null else pantrixPressIndicationWithColor(ink),
                enabled = active,
                role = Role.RadioButton,
                onClick = onClick
            )
            .padding(horizontal = style.segmentPadding),
        horizontalArrangement = Arrangement.spacedBy(style.iconGap, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val iconSize = style.iconSize.toDp()
        val leading = option.leading
        if (leading != null) {
            Box(Modifier.sizeIn(maxWidth = iconSize, maxHeight = iconSize), contentAlignment = Alignment.Center) {
                SegmentSlot(ink, labelStyle, leading)
            }
        } else {
            option.icon?.let { icon ->
                PantrixIcon(imageVector = icon, contentDescription = null, size = iconSize, tint = ink)
            }
        }
        // Measured after the icon and the slots, the label takes what they leave in the width the segment is given.
        PantrixText(
            text = option.label,
            modifier = Modifier.weight(1f, fill = false),
            style = labelStyle,
            color = ink,
            maxLines = 1,
            role = TextRole.Label
        )
        option.trailing?.let { SegmentSlot(ink, labelStyle, it) }
    }
}

/** What a segment's slot is drawn in unless it says otherwise: its label's colour and type. */
@Composable
private fun SegmentSlot(
    ink: Color,
    labelStyle: TextStyle,
    content: @Composable () -> Unit
) {
    ProvidePantrixContentColor(ink) { ProvidePantrixTextStyle(labelStyle, content) }
}

/**
 * What choosing a segment does: the choice is felt and reported once, by the segment's key, and its value is given to
 * the app.
 */
@Composable
private fun <T> rememberSegmentSelect(
    options: List<SegmentOption<T>>,
    onSelect: (T) -> Unit,
    tag: String?
): (index: Int) -> Unit {
    val analytics = PantrixTheme.analytics
    val haptics = PantrixTheme.haptics
    val screen = LocalTestScope.current
    val currentOptions by rememberUpdatedState(options)
    val currentOnSelect by rememberUpdatedState(onSelect)
    return remember(tag, screen, analytics, haptics) {
        { index ->
            val option = currentOptions[index]
            haptics.perform(HapticType.Selection)
            analytics.track(
                PantrixUiEvent(
                    component = "SegmentButton",
                    action = "select",
                    testTag = tag,
                    screen = screen,
                    props = mapOf("segment" to (option.tagKey ?: index.toString()))
                )
            )
            currentOnSelect(option.value)
        }
    }
}

/** Starts the pill's slide whenever the choice changes: at once where the theme has no motion. */
@Composable
private fun PillSlidesToTheSelection(
    slide: PillSlide,
    chosen: Int
) {
    val motion = PantrixTheme.motion
    LaunchedEffect(chosen) {
        val millis = motion.duration(motion.fast)
        slide.slideTo(chosen, if (millis > 0) tween(millis, easing = motion.standardEasing.curve) else null)
    }
}

/**
 * Lays the segments out side by side and edge to edge, all as tall as the tallest needs and at least as the style
 * says less the track's padding, and tells [slide] where each one is.
 *
 * Their widths are worked out from their labels before anything is measured, so that a long label cannot take the
 * room of the segments after it: see [fairWidths].
 */
private class SegmentsMeasurePolicy(
    private val fullWidth: Boolean,
    private val style: SegmentButtonStyle,
    private val slide: PillSlide
) : MeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints
    ): MeasureResult {
        val natural = measurables.map { it.maxIntrinsicWidth(Constraints.Infinity) }
        val gap = style.segmentGap.takeOrElse { 0.dp }.roundToPx()
        val gaps = gap * (measurables.size - 1).coerceAtLeast(0)
        // A room without an end has a width of Constraints.Infinity, which fairWidths takes as such.
        val room = if (constraints.hasBoundedWidth) {
            (constraints.maxWidth - gaps).coerceAtLeast(0)
        } else {
            constraints.maxWidth
        }
        val widths = fairWidths(natural, room, equal = fullWidth)
        val least = (style.height.roundToPx() - style.trackPadding.roundToPx() * 2).coerceAtLeast(0)
        val height = measurables.indices.maxOf { measurables[it].maxIntrinsicHeight(widths[it]) }
            .coerceAtLeast(least)
            .coerceIn(constraints.minHeight, constraints.maxHeight)
        val placeables = measurables.mapIndexed { index, measurable ->
            measurable.measure(Constraints.fixed(widths[index], height))
        }
        val width = (widths.sum() + gaps).coerceIn(constraints.minWidth, constraints.maxWidth)
        val rtl = layoutDirection == LayoutDirection.Rtl
        return layout(width, height) {
            var start = 0
            val places = placeables.map { placeable ->
                placeable.placeRelative(start, 0)
                // Where the segment is drawn: from the right edge, right to left.
                val left = if (rtl) width - start - placeable.width else start
                start += placeable.width + gap
                SegmentPlace(left.toFloat(), placeable.width.toFloat())
            }
            slide.place(places)
        }
    }
}

/** Where a segment is in the track's own coordinates: its left edge and its width, in pixels. */
@Immutable
private data class SegmentPlace(
    val left: Float,
    val width: Float
) {
    /** The place [fraction] of the way from this one to [other]. */
    fun towards(
        other: SegmentPlace,
        fraction: Float
    ): SegmentPlace = SegmentPlace(lerp(left, other.left, fraction), lerp(width, other.width, fraction))
}

/**
 * Where the pill is, frame by frame.
 *
 * The pill is drawn at its segment's place as that place is in the frame being drawn, so it is there from the first
 * frame and stays on its segment while the control changes size. When the choice changes, it slides from where it was
 * drawn last to the new segment's place; a choice that changes again on the way starts the next slide from where the
 * pill has got to.
 */
@Stable
private class PillSlide {
    /** Where each segment is, as the last layout placed them. */
    private var places by mutableStateOf(emptyList<SegmentPlace>())

    /** The choice the slide has caught up with. Until it has caught up, the pill holds where it was drawn last. */
    private var selection by mutableIntStateOf(UNSEEN)

    /** Where the slide under way started, or null when there is none. */
    private var from by mutableStateOf<SegmentPlace?>(null)
    private val progress = Animatable(1f)

    /** Where the pill was drawn last, or null when it was not. Written while drawing, and read when a slide starts. */
    private var drawn: SegmentPlace? = null

    /** Takes the places a layout put the segments in. */
    fun place(segments: List<SegmentPlace>) {
        if (segments != places) places = segments
    }

    /** Where to draw the pill in this frame, with the segment [chosen] now, or null to draw none. */
    fun pillAt(chosen: Int): SegmentPlace? {
        val target = places.getOrNull(chosen)
        val start = from
        // Between the frame that changes the choice and the one that starts the slide, the pill waits where it is.
        val waiting = selection != chosen
        val pill = when {
            target == null -> null
            waiting -> drawn ?: target
            start == null -> target
            else -> start.towards(target, progress.value)
        }
        drawn = pill
        return pill
    }

    /** Slides the pill to the segment [chosen] as [spec] says: at once without one, or when no pill is drawn yet. */
    suspend fun slideTo(
        chosen: Int,
        spec: AnimationSpec<Float>?
    ) {
        if (spec == null || selection == UNSEEN || drawn == null) {
            progress.snapTo(1f)
            from = null
            selection = chosen
        } else {
            // Set back before the choice is taken up: taken up first, the pill would be drawn for a frame at the end
            // of a slide that has not begun.
            progress.snapTo(0f)
            from = drawn
            selection = chosen
            progress.animateTo(1f, spec)
            from = null
        }
    }
}

/** The track: clipped to [shape], filled, edged inside where [style] gives an edge, and its padding in from it. */
private fun Modifier.track(shape: Shape, fill: Color, style: SegmentButtonStyle, edgeColor: Color): Modifier {
    val width = style.borderWidth.takeOrElse { 0.dp }
    return clip(shape)
        .background(fill)
        .thenIf(width > 0.dp) { border(width, edgeColor, shape) }
        .padding(style.trackPadding)
}

/**
 * The painters of [shadow]'s layers in [shape], the lowest first: what draws the pill's shadow wherever the pill is in
 * the frame. No shadow is none.
 */
@Composable
private fun rememberPillShadow(shape: Shape, shadow: PantrixShadow): List<Painter> {
    val shadows = LocalGraphicsContext.current.shadowContext
    return remember(shape, shadow, shadows) {
        shadow.layers.asReversed().map { layer ->
            shadows.createDropShadowPainter(
                shape = shape,
                shadow = Shadow(
                    radius = layer.blur,
                    color = layer.color,
                    spread = layer.spread,
                    offset = DpOffset(layer.offsetX, layer.offsetY)
                )
            )
        }
    }
}

/**
 * Draws the pill behind the segments, at the chosen segment's place and as tall as the segments are, over its shadow's
 * layers.
 */
private fun Modifier.pill(
    slide: PillSlide,
    chosen: Int,
    shape: Shape,
    color: Color,
    shadow: List<Painter>
): Modifier = drawBehind {
    val at = slide.pillAt(chosen)
    if (at != null) {
        val size = Size(at.width, size.height)
        val outline = shape.createOutline(size, layoutDirection, this)
        translate(left = at.left) {
            shadow.forEach { layer -> with(layer) { draw(size) } }
            drawOutline(outline, color)
        }
    }
}

/**
 * [outer] drawn [inset] inside its own edge: each corner smaller by [inset], so that its curves share [outer]'s
 * centres, as the pill's do the track's. A corner that was half the height is still half the height. A shape without
 * corners of its own is drawn as it is.
 */
@Immutable
internal class InsetShape(
    private val outer: Shape,
    private val inset: Dp
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        if (outer !is CornerBasedShape) return outer.createOutline(size, layoutDirection, density)
        val by = with(density) { inset.toPx() }
        // The corners are worked out for the shape this one is inside of: larger by the inset on each side.
        val whole = Size(size.width + by * 2, size.height + by * 2)

        fun CornerSize.inset(): CornerSize = CornerSize((toPx(whole, density) - by).coerceAtLeast(0f))
        return outer.copy(
            topStart = outer.topStart.inset(),
            topEnd = outer.topEnd.inset(),
            bottomEnd = outer.bottomEnd.inset(),
            bottomStart = outer.bottomStart.inset()
        ).createOutline(size, layoutDirection, density)
    }

    override fun equals(other: Any?): Boolean =
        this === other || (other is InsetShape && outer == other.outer && inset == other.inset)

    override fun hashCode(): Int = arrayOf(outer, inset).contentHashCode()

    override fun toString(): String = "InsetShape(outer=$outer, inset=$inset)"
}

/** A choice no slide has caught up with yet. */
private const val UNSEEN = Int.MIN_VALUE

/** What a segmented control in these colours is read by while it can be used: the chosen label, and the others. */
private fun SegmentButtonColors.readablePairs(enabled: Boolean): List<ContrastPair> = if (enabled) {
    listOf(
        ContrastPair("selectedContent on pill", selectedContent, pill, ContrastNeed.Text),
        ContrastPair("unselectedContent on track", unselectedContent, track, ContrastNeed.Text)
    )
} else {
    emptyList()
}

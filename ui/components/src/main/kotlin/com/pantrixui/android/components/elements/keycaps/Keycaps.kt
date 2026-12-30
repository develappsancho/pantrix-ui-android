package com.pantrixui.android.components.elements.keycaps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.keyboard.PantrixShortcut
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.style.toShape

/** How large [PantrixKeycaps] are drawn. */
public enum class KeycapsSize {
    /** In the theme's caption type: at the end of a field or a button that opens what the shortcut opens. */
    Small,

    /** In the theme's footnote type: at the end of a row that names the command, as a menu's. The default. */
    Medium
}

/**
 * What [PantrixKeycaps] are painted with, where they are not the theme's: a colour that is set is used, and one that
 * is left out stays the theme's.
 *
 * ```
 * // Keycaps on a fill of the app's own, written in what reads on it:
 * PantrixKeycaps(
 *     shortcut = paste,
 *     colors = KeycapsColors(container = Color.Transparent, border = onBanner, content = onBanner)
 * )
 * ```
 *
 * @property container The fill of each cap: the theme's `background`, a step from the `surface` most rows stand on.
 * @property border The edge around each cap: the theme's `border`.
 * @property content The key's name on the cap: the theme's `textSecondary`, quieter than the words it stands by.
 */
@Immutable
public data class KeycapsColors(
    public val container: Color = Color.Unspecified,
    public val border: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified
)

/**
 * The keys of a [shortcut], each on a cap of its own, as a menu, a list of shortcuts or a hint writes one: `Ctrl` `K`,
 * in the order and by the names Android writes them with a keyboard attached ([PantrixShortcut.keys]).
 *
 * The names are those on the keys themselves, in every language; the space bar, which has none on it, is called what
 * the theme's language calls it. A shortcut that is a character, `PantrixShortcut('?')`, is a cap with it.
 *
 * A screen reader hears the shortcut once, as it is written ([PantrixShortcut.written]): "Ctrl+K". The caps are not
 * pressed and take no stop of Tab: what the shortcut does is the app's, and the keys run it.
 *
 * The caps stand on the line of the words beside them: their first baseline is their keys', so a row that lines its
 * children up by their baselines (`Modifier.alignByBaseline()`) sets them in a sentence, "or press Ctrl V anywhere". A
 * paragraph that breaks does not take them along.
 *
 * ```
 * Row(verticalAlignment = Alignment.CenterVertically) {
 *     PantrixText(text = "Command palette", modifier = Modifier.weight(1f))
 *     PantrixKeycaps(shortcut = AppShortcuts.Palette, tagKey = "palette")
 * }
 * ```
 *
 * @param shortcut the shortcut whose keys are drawn.
 * @param modifier the caps' modifier.
 * @param size how large the caps are: [KeycapsSize.Medium], for the end of a row, by default.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this call's own colours, where they are not the theme's: the ones set here, with the theme's for the
 *   rest.
 * @param tagKey the caps' automation key: they are `Keycaps_<tagKey>`, and are tagged only when given one.
 */
@PantrixComponent(
    name = "Keycaps",
    category = "elements",
    description = "The keys of a keyboard shortcut, each on a cap of its own, in the order and by the names Android " +
        "writes them, read as one by a screen reader.",
    keywords = ["keyboard shortcut", "keycap", "kbd", "hotkey", "key combination", "accelerator"]
)
@PantrixExample(
    title = "A command's shortcut at the end of its row",
    code = """
Row(verticalAlignment = Alignment.CenterVertically) {
    PantrixText(text = stringResource(R.string.command_palette), modifier = Modifier.weight(1f))
    PantrixKeycaps(shortcut = PantrixShortcut(Key.K, ctrl = true), tagKey = "palette")
}
"""
)
@PantrixExample(
    title = "A shortcut in a sentence, on its line",
    code = """
Row {
    PantrixText(text = "or press ", modifier = Modifier.alignByBaseline())
    PantrixKeycaps(
        shortcut = PantrixShortcut(Key.V, ctrl = true),
        modifier = Modifier.alignByBaseline(),
        size = KeycapsSize.Small
    )
    PantrixText(text = " anywhere on this screen", modifier = Modifier.alignByBaseline())
}
"""
)
@Composable
public fun PantrixKeycaps(
    shortcut: PantrixShortcut,
    modifier: Modifier = Modifier,
    size: KeycapsSize = KeycapsSize.Medium,
    style: KeycapsStyle? = null,
    colors: KeycapsColors? = null,
    tagKey: String? = null
) {
    val strings = PantrixTheme.strings
    val keys = remember(shortcut, strings) { shortcut.keys(strings) }
    val spoken = remember(shortcut, strings) { shortcut.written(strings) }
    val paint = colors.orTheme()
    // Not tagged without a key: a shortcut's caps are seldom what a test binds to.
    val tag = if (tagKey != null) rememberPantrixTestTag(component = COMPONENT, tagKey = tagKey) else null
    KeycapRow(
        keys = keys,
        size = size,
        style = style,
        paint = paint,
        modifier = modifier
            .pantrixTestTag(tag)
            .checkContrast(COMPONENT) {
                listOf(ContrastPair("content on container", paint.content, paint.container, ContrastNeed.Text))
            }
            .semantics { contentDescription = spoken }
    )
}

/**
 * The caps of [keys], one to a key, drawn in [paint] and told to no screen reader: what [PantrixKeycaps] draws, and
 * what a component that says the shortcut itself draws at the end of its row, as the command palette does.
 *
 * @param style the caller's own style, over the theme's.
 */
@Composable
internal fun KeycapRow(
    keys: List<String>,
    size: KeycapsSize,
    style: KeycapsStyle?,
    paint: KeycapsColors,
    modifier: Modifier = Modifier
) {
    val resolved = PantrixTheme.style(KeycapsStyle, style)
    val room = resolved.forSize(size)
    val shape = resolved.shape.toShape()
    val type = size.type()
    // A key's sign may be drawn by another face, which rounds its line differently: the caps of a shortcut are all as
    // tall as its tallest.
    Row(modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(resolved.gap)) {
        keys.forEach { key ->
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .defaultMinSize(minWidth = room.minWidth)
                    .clip(shape)
                    .background(paint.container)
                    .border(resolved.borderWidth, paint.border, shape)
                    .padding(horizontal = room.horizontalPadding, vertical = room.verticalPadding),
                contentAlignment = Alignment.Center
            ) {
                PantrixText(
                    text = key,
                    style = type,
                    color = paint.content,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    role = TextRole.Decorative
                )
            }
        }
    }
}

/** The type a key's name is written in at this size. */
@Composable
@ReadOnlyComposable
private fun KeycapsSize.type(): TextStyle = when (this) {
    KeycapsSize.Small -> PantrixTheme.typography.caption
    KeycapsSize.Medium -> PantrixTheme.typography.footnote
}

/** These colours with the theme's where one is not set: what keycaps are drawn in where they stand. */
@Composable
@ReadOnlyComposable
internal fun KeycapsColors?.orTheme(): KeycapsColors {
    val theme = PantrixTheme.colors
    val own = this ?: KeycapsColors()
    return KeycapsColors(
        container = own.container.takeOrElse { theme.background },
        border = own.border.takeOrElse { theme.border },
        content = own.content.takeOrElse { theme.textSecondary }
    )
}

private const val COMPONENT = "Keycaps"

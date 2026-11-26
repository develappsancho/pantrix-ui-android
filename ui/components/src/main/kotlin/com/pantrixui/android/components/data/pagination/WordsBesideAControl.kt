package com.pantrixui.android.components.data.pagination

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor

/**
 * Words and, beside them, the control they name: the row a [PantrixPageSize] and a [PantrixPageJump] are. The words
 * are before the control, where the row starts, and the two stand in the middle of the row's height, [control]
 * being the taller.
 *
 * The control is measured first and has the width it asks for. The words have what it leaves, on one line, and are
 * cut where that is too little; in a place that is as wide as its content makes it, as one that scrolls sideways,
 * they are whole. A row with a weight on its words would give them no width at all there.
 *
 * The words are for the eye alone: they say nothing to a screen reader, which is told them as the control's name by
 * whoever draws the control.
 *
 * @param tag the row's tag, which its words are named inside where the row has a [tagKey].
 * @param control the control: one layout, as a select and a text field are.
 */
@Composable
internal fun WordsBesideAControl(
    words: String,
    enabled: Boolean,
    tag: String?,
    tagKey: String?,
    modifier: Modifier,
    control: @Composable () -> Unit
) {
    val gap = PantrixTheme.spacing.sm
    Layout(
        content = {
            PantrixText(
                text = words,
                modifier = Modifier.pantrixTestTag(rememberPartTestTag(tag, tagKey, part = "Text", key = "label")),
                style = PantrixTheme.typography.label,
                color = wordsColor(enabled),
                maxLines = 1,
                role = TextRole.Decorative
            )
            control()
        },
        modifier = modifier.pantrixTestTag(tag)
    ) { (written, shown), constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val between = gap.roundToPx()
        val control = shown.measure(loose)
        val left = if (loose.hasBoundedWidth) loose.maxWidth - control.width - between else Constraints.Infinity
        val words = written.measure(loose.copy(maxWidth = left.coerceAtLeast(0)))
        // Words that have no room at all leave no gap behind them either.
        val before = if (words.width == 0) 0 else words.width + between
        val width = constraints.constrainWidth(before + control.width)
        val height = constraints.constrainHeight(maxOf(words.height, control.height))
        layout(width, height) {
            // From the row's start, which is at the right where the language is read from the right.
            words.placeRelative(0, (height - words.height) / 2)
            control.placeRelative(before, (height - control.height) / 2)
        }
    }
}

/**
 * What the words beside a control are written in. Beside one that can be used they are a text as any other, in
 * what a text is written in where the row stands. Beside one that cannot they are the theme's disabled text on the
 * theme's own grounds, and on a fill a share of what is written there: the theme's disabled text is a colour for
 * its grounds.
 */
@Composable
@ReadOnlyComposable
private fun wordsColor(enabled: Boolean): Color {
    val theme = PantrixTheme.colors
    val written = LocalPantrixContentColor.current
    // A ground gives its content no colour, or one of the theme's own inks, as a card does.
    val onAFill = written.isSpecified && written != theme.onSurface && written != theme.textPrimary &&
        written != theme.textSecondary
    return when {
        enabled -> Color.Unspecified
        onAFill -> written.copy(alpha = written.alpha * DISABLED_ON_A_FILL)
        else -> theme.textDisabled
    }
}

/**
 * Makes what it is on as wide as [needs] says, in pixels, and no wider than its place lets it be. It is asked as
 * the layout is measured, where a text is measured at the density it is drawn at.
 */
internal fun Modifier.asWideAs(needs: Density.() -> Int): Modifier = layout { measurable, constraints ->
    val width = constraints.constrainWidth(needs())
    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    // The width that was asked for, and not what came back: a place that only asks how wide this would be is
    // answered by what is under it with the width it has by itself, whatever it was told to be.
    layout(width, placeable.height) { placeable.place(0, 0) }
}

/** How wide [text] is on one line in [style], in pixels: what a text of that type asks for. */
internal fun TextMeasurer.widthOf(
    text: String,
    style: TextStyle,
    density: Density
): Int = measure(text = text, style = style, softWrap = false, maxLines = 1, density = density).size.width

/** How much of its colour a text that names a control which cannot be used keeps on a fill, as the sibling's does. */
private const val DISABLED_ON_A_FILL = 0.38f

package com.pantrixui.android.components.data.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.codeblock.CodeMark
import com.pantrixui.android.components.data.codeblock.CodeMarkAction
import com.pantrixui.android.components.data.codeblock.icon
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonStyle
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.LabelledButton
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.style.toShape

/**
 * Where a mark's message stands under its line, and how much room it has: what a code block and a comparison view give
 * it from their own styles.
 *
 * @property start How far from the line's left side the message starts: where the line's code starts.
 * @property end The room after it, at the line's right side.
 * @property room The room under the line: half of it stands over the message, all of it under.
 * @property iconSize How large the tone's icon before the message is.
 * @property stacked Whether what said so stands under the message rather than at its end: in a narrow column, where
 *   the two side by side would leave the message a few letters to a line.
 */
internal class NotePlace(
    val start: Dp,
    val end: Dp,
    val room: Dp,
    val iconSize: Dp,
    val stacked: Boolean = false
)

/**
 * The message of a [mark] under the line it is about: the tone's icon, the [message], and what said so at its end; and
 * under them, where [actions] holds any, the mark's actions as small buttons outlined in what the band pairs with. It
 * starts where the line's code starts, on the mark's band, and is written in what the theme pairs with that band.
 *
 * It is one thing to a screen reader, which comes to it after the line; each action is a button of its own after it. A
 * selection leaves it out: it is said about the code, and is no part of it.
 *
 * @param role the theme's role the mark's tone is drawn in.
 * @param reading the direction the app is written in: the message is the app's own words, in a line laid out from the
 *   left.
 * @param tag the message's automation tag.
 * @param actions what can be done about the mark, drawn as buttons: none where the line's view draws no actions.
 * @param actionTag the automation tag of the action at a place among them, from nought.
 */
@Composable
@Suppress("LongParameterList") // What the message says, where it stands, and how it is reached by a test.
internal fun CodeNote(
    mark: CodeMark,
    message: String,
    role: PantrixColor,
    place: NotePlace,
    reading: LayoutDirection,
    tag: String?,
    actions: List<CodeMarkAction>,
    actionTag: @Composable (Int) -> String?
) {
    DisableSelection {
        Column(
            modifier = Modifier
                .pantrixTestTag(tag)
                .semantics(mergeDescendants = true) {}
                // Close under the line it is about, and further from the line after it.
                .padding(start = place.start, top = place.room / 2, end = place.end, bottom = place.room),
            verticalArrangement = Arrangement.spacedBy(NOTE_GAP)
        ) {
            NoteWords(mark, message, role, place, reading)
            if (actions.isNotEmpty()) NoteActions(actions, role, actionTag)
        }
    }
}

/**
 * The message's own words: the tone's icon, the message in the app's direction, and what said so, at its end or, where
 * the note is [NotePlace.stacked], under it.
 */
@Composable
private fun NoteWords(
    mark: CodeMark,
    message: String,
    role: PantrixColor,
    place: NotePlace,
    reading: LayoutDirection
) {
    val across = if (place.stacked) Alignment.Top else Alignment.CenterVertically
    Row(horizontalArrangement = Arrangement.spacedBy(NOTE_GAP), verticalAlignment = across) {
        mark.tone.icon()?.let { icon ->
            PantrixIcon(imageVector = icon, contentDescription = null, size = place.iconSize, tint = role.color)
        }
        if (place.stacked) {
            Column(modifier = Modifier.weight(1f)) {
                Message(message, role, Modifier, reading)
                mark.source?.let { source -> Source(source, role) }
            }
        } else {
            Message(message, role, Modifier.weight(1f), reading)
            mark.source?.let { source -> Source(source, role) }
        }
    }
}

/** The message, the app's own words, read in the app's direction: only its place is the code's. */
@Composable
private fun Message(
    message: String,
    role: PantrixColor,
    modifier: Modifier,
    reading: LayoutDirection
) {
    CompositionLocalProvider(LocalLayoutDirection provides reading) {
        PantrixText(
            text = message,
            modifier = modifier,
            style = PantrixTheme.typography.footnote,
            color = role.onContainer
        )
    }
}

/** What said so: a rule's name, a check's, on one line. */
@Composable
private fun Source(
    source: String,
    role: PantrixColor
) {
    PantrixText(text = source, style = PantrixTheme.typography.caption, color = role.onContainer, maxLines = 1)
}

/** The mark's [actions] as small buttons, outlined in what the band pairs with, in the mark's order. */
@Composable
private fun NoteActions(
    actions: List<CodeMarkAction>,
    role: PantrixColor,
    actionTag: @Composable (Int) -> String?
) {
    val style = PantrixTheme.style(ButtonStyle)
    val colors = ButtonColors(container = Color.Transparent, content = role.onContainer, border = role.onContainer)
    Row(horizontalArrangement = Arrangement.spacedBy(NOTE_GAP)) {
        actions.forEachIndexed { index, action ->
            LabelledButton(
                text = action.label,
                onClick = action.onClick,
                modifier = Modifier,
                variant = ButtonVariant.Outline,
                size = ButtonSize.ExtraSmall,
                enabled = true,
                loading = false,
                fullWidth = false,
                leadingIcon = null,
                trailingIcon = null,
                style = style,
                shape = style.shape.toShape(),
                colors = colors,
                contentDescription = null,
                form = null,
                tag = actionTag(index),
                touchTarget = PantrixTheme.platform.minTouchTarget,
                interactionSource = null
            )
        }
    }
}

/** Between the icon, the message and what said so, and between the words and the actions under them. */
private val NOTE_GAP = 8.dp

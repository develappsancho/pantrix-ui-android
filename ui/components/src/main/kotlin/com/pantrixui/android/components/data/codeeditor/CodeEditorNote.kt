package com.pantrixui.android.components.data.codeeditor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.codeblock.CodeMark
import com.pantrixui.android.components.data.codeblock.CodeMarkAction
import com.pantrixui.android.components.data.codeblock.icon
import com.pantrixui.android.components.data.codeblock.of
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonStyle
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.LabelledButton
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.style.toShape
import kotlin.math.roundToInt

/**
 * A mark's message, under the line it is about and over the lines after it, so that no line moves: the tone's icon,
 * the message and what said so, on the soft fill of the tone's role, and under them the mark's actions as buttons.
 * Where it has no room under the line, it stands over it.
 *
 * A mouse over the note, and the focus in it, keep it on the screen through [engine], whatever the caret and the mouse
 * say of the text. Escape in it, and an action once it has run, give the focus back to the text by [backToText].
 *
 * @param place where the line the message is about stands, its row's top, and where along it the message starts:
 *   the editor works it out when the message is placed, and nothing while the line is off the screen.
 */
@Composable
internal fun MarkNote(
    note: ShownNote,
    look: EditorLook,
    engine: CodeEditorEngine,
    backToText: () -> Unit,
    place: Density.() -> Offset?
) {
    val role = note.mark.tone.of(PantrixTheme.colors)
    val tag = rememberPartTestTag(look.tag, look.tagKey, part = "Note", key = (note.line + 1).toString())
    val hold = remember(engine) { NoteHold(engine) }
    DisposableEffect(note) { onDispose { hold.gone(note) } }
    Column(
        modifier = Modifier
            .noteLayout(look, place)
            .pantrixTestTag(tag)
            .widthIn(max = NOTE_WIDTH)
            .clip(ShapeRole.Small.toShape())
            .background(role.container)
            // Said as it comes, as the caret comes into a marked stretch, and as it changes: its words as one, and its
            // actions, buttons of their own, after them.
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }
            .heldBy(hold, note)
            .onPreviewKeyEvent { event ->
                val escape = event.type == KeyEventType.KeyDown && event.key == Key.Escape
                if (escape) backToText()
                escape
            }
            .padding(horizontal = NOTE_SIDE, vertical = NOTE_OVER),
        verticalArrangement = Arrangement.spacedBy(NOTE_GAP)
    ) {
        NoteWords(note.mark, role, look)
        if (note.mark.actions.isNotEmpty()) NoteActions(note.mark.actions, role, look, engine, backToText)
    }
}

/** The note's own words: the tone's icon, the message and what said so. */
@Composable
private fun NoteWords(
    mark: CodeMark,
    role: PantrixColor,
    look: EditorLook
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(NOTE_GAP),
        verticalAlignment = Alignment.CenterVertically
    ) {
        mark.tone.icon()?.let { icon ->
            PantrixIcon(
                imageVector = icon,
                contentDescription = null,
                size = look.style.iconSize.toDp(),
                tint = role.color
            )
        }
        mark.message?.let { message ->
            PantrixText(text = message, style = PantrixTheme.typography.footnote, color = role.onContainer)
        }
        mark.source?.let { source ->
            PantrixText(text = source, style = PantrixTheme.typography.caption, color = role.onContainer, maxLines = 1)
        }
    }
}

/**
 * The mark's [actions] as small buttons, outlined in what the note's fill pairs with: the first is what Ctrl+. takes
 * the focus to, and each gives the focus back to the text once it has run.
 */
@Composable
private fun NoteActions(
    actions: List<CodeMarkAction>,
    role: PantrixColor,
    look: EditorLook,
    engine: CodeEditorEngine,
    backToText: () -> Unit
) {
    val style = PantrixTheme.style(ButtonStyle)
    val colors = ButtonColors(container = Color.Transparent, content = role.onContainer, border = role.onContainer)
    Row(horizontalArrangement = Arrangement.spacedBy(NOTE_GAP)) {
        actions.forEachIndexed { index, action ->
            LabelledButton(
                text = action.label,
                onClick = {
                    action.onClick()
                    backToText()
                },
                modifier = if (index == 0) Modifier.focusRequester(engine.noteAction) else Modifier,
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
                tag = rememberPartTestTag(look.tag, look.tagKey, part = "NoteAction", key = (index + 1).toString()),
                touchTarget = PantrixTheme.platform.minTouchTarget,
                interactionSource = null
            )
        }
    }
}

/**
 * What keeps a note on the screen: a mouse over it, or the focus in it. While either holds, the editor shows it as it
 * was, so that a press reaches its actions.
 */
private class NoteHold(private val engine: CodeEditorEngine) {
    var pointerOver = false
    var focusInside = false

    fun update(note: ShownNote) {
        val held = pointerOver || focusInside
        if (held) {
            engine.heldNote = note
        } else if (engine.heldNote == note) {
            engine.heldNote = null
        }
    }

    /** The note left the screen: nothing of it is held any more. */
    fun gone(note: ShownNote) {
        pointerOver = false
        focusInside = false
        if (engine.heldNote == note) engine.heldNote = null
    }
}

/** Tells [hold] when a mouse comes over the note and leaves it, and when the focus comes into it and leaves it. */
private fun Modifier.heldBy(
    hold: NoteHold,
    note: ShownNote
): Modifier = this
    .onFocusChanged { focus ->
        hold.focusInside = focus.hasFocus
        hold.update(note)
    }
    .pointerInput(hold, note) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent()
                when (event.type) {
                    PointerEventType.Enter -> hold.pointerOver = true
                    PointerEventType.Exit -> hold.pointerOver = false
                    else -> continue
                }
                hold.update(note)
            }
        }
    }

/**
 * Places the note at [place], under the line it is about and inside the code's room, or over the line where it has no
 * room under it.
 */
private fun Modifier.noteLayout(
    look: EditorLook,
    place: Density.() -> Offset?
): Modifier = layout { measurable, constraints ->
    val room = (constraints.maxWidth - look.codeStart.roundToPx()).coerceAtLeast(0)
    val placeable = measurable.measure(Constraints(maxWidth = room))
    layout(constraints.maxWidth, constraints.maxHeight) {
        val at = place() ?: return@layout
        val x = at.x.roundToInt()
            .coerceAtMost(constraints.maxWidth - placeable.width)
            .coerceAtLeast(look.codeStart.roundToPx())
        val under = at.y.roundToInt() + look.rowPx
        val over = at.y.roundToInt() - placeable.height
        val y = if (under + placeable.height <= constraints.maxHeight) under else over
        placeable.place(x, y)
    }
}

/** A message's widest, its room at the sides and over and under, and between its icon, its words and its source. */
private val NOTE_WIDTH = 480.dp
private val NOTE_SIDE = 8.dp
private val NOTE_OVER = 4.dp
private val NOTE_GAP = 6.dp

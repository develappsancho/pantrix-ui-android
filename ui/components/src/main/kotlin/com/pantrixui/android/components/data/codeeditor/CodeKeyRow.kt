package com.pantrixui.android.components.data.codeeditor

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

/**
 * The row of keys at an editor's foot while it has the focus: [keys], in a row that scrolls sideways where they do
 * not fit, under a line as wide as the editor's edge. Where a phone's keyboard covers the editor's foot, the row
 * stands on the keyboard's top edge instead, over the code ([aboveTheKeyboard]); the editor has a page that scrolls
 * show the caret with the row's room under it.
 *
 * The keys never take the focus: the code keeps it, and with it the keyboard. The arrows go on moving the caret
 * while they are held, as a keyboard's do.
 */
@Composable
internal fun KeyRow(
    engine: CodeEditorEngine,
    keys: List<CodeKey>,
    look: EditorLook
) {
    val strings = PantrixTheme.strings
    val acts = remember(engine) { KeyActs(engine) }
    val place = remember { RowPlace() }
    DisposableEffect(engine) { onDispose { engine.rowHeight = 0 } }
    ShowsTheCaretOverTheKeyboard(engine, WindowInsets.ime)
    Column(
        modifier = Modifier
            .aboveTheKeyboard(place, WindowInsets.ime, LocalWindowInfo.current)
            .onSizeChanged { engine.rowHeight = it.height }
            .background(look.paint.code.container)
    ) {
        Box(Modifier.fillMaxWidth().height(look.style.borderWidth).background(look.paint.border))
        CompositionLocalProvider(LocalTestScope provides (look.tag ?: LocalTestScope.current)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = PantrixTheme.spacing.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                keys.forEachIndexed { index, key -> RowKey(key, index, acts, look, strings) }
            }
        }
    }
}

/**
 * One key of the row: a key of text, written in the code's type and tagged by its place in the row; or one of the
 * editor's own, as its icon, tagged by its name.
 */
@Composable
private fun RowKey(
    key: CodeKey,
    index: Int,
    acts: KeyActs,
    look: EditorLook,
    strings: PantrixStrings
) {
    // A key never takes the focus from the code: the keyboard would go with it.
    val focusless = Modifier.focusProperties { canFocus = false }
    val own = ownKey(key, strings)
    if (own == null) {
        val text = (key as CodeKey.Text).text
        PantrixButton(
            onClick = { acts.press(key) },
            contentDescription = text,
            modifier = focusless,
            variant = ButtonVariant.Text,
            size = ButtonSize.Small,
            tagKey = "text$index"
        ) {
            PantrixText(text = text, style = look.type, maxLines = 1)
        }
        return
    }
    val state = acts.state
    val held = rememberHeld(repeats = key in HELD) { acts.press(key) }
    PantrixIconButton(
        contentDescription = own.name,
        onClick = { held.click { acts.press(key) } },
        modifier = focusless,
        size = ButtonSize.Small,
        enabled = when (key) {
            CodeKey.Undo -> state.canUndo
            CodeKey.Redo -> state.canRedo
            else -> true
        },
        tagKey = own.tagKey,
        interactionSource = held.source
    ) {
        PantrixIcon(own.icon, contentDescription = null, modifier = Modifier.rotate(own.turn))
    }
}

/** What one of the editor's own keys shows and is called: its icon, turned by [turn] degrees, and its tag's key. */
private class OwnKey(
    val icon: ImageVector,
    val turn: Float,
    val name: String,
    val tagKey: String
)

/**
 * What [key] shows and is called, where it is one of the editor's own: nothing for a key of text. The icons have no
 * arrow up or down: Up and Down show the one back, turned.
 */
private fun ownKey(
    key: CodeKey,
    strings: PantrixStrings
): OwnKey? = when (key) {
    is CodeKey.Text -> null
    CodeKey.Tab -> OwnKey(TabIcon, 0f, strings.indent, "tab")
    CodeKey.Undo -> OwnKey(UndoIcon, 0f, strings.undo, "undo")
    CodeKey.Redo -> OwnKey(RedoIcon, 0f, strings.redo, "redo")
    CodeKey.Left -> OwnKey(PantrixIcons.ArrowBack, 0f, strings.caretLeft, "left")
    CodeKey.Right -> OwnKey(PantrixIcons.ArrowForward, 0f, strings.caretRight, "right")
    CodeKey.Up -> OwnKey(PantrixIcons.ArrowBack, QUARTER_TURN, strings.caretUp, "up")
    CodeKey.Down -> OwnKey(PantrixIcons.ArrowBack, -QUARTER_TURN, strings.caretDown, "down")
}

/**
 * A key held as a keyboard's is: it acts once the press has been held for [REPEAT_AFTER], and again every
 * [REPEAT_EVERY] until it is let go, or until it has nothing more to do, as an arrow at the text's end has not. A press
 * let go before that is a click, which acts once; the click that ends a held press does not act again.
 *
 * @property source The key's interactions, which tell when it is pressed and let go.
 */
private class Held(val source: MutableInteractionSource) {
    /** Whether the press now ending has acted while it was held. */
    var acted: Boolean = false

    /** Runs [act] for a click, unless the press it ends acted while it was held. */
    fun click(act: () -> Unit) {
        if (acted) acted = false else act()
    }
}

/** A key that [repeats] [act], which returns whether it changed anything, while it is held; or one that only clicks. */
@Composable
private fun rememberHeld(
    repeats: Boolean,
    act: () -> Boolean
): Held {
    val acting by rememberUpdatedState(act)
    val held = remember { Held(MutableInteractionSource()) }
    if (repeats) {
        LaunchedEffect(held) {
            // Each interaction ends what the one before began: a press let go, or taken over by the row's scroll,
            // stops acting.
            held.source.interactions.collectLatest { interaction ->
                if (interaction is PressInteraction.Press) {
                    held.acted = false
                    delay(REPEAT_AFTER)
                    held.acted = true
                    while (acting()) delay(REPEAT_EVERY)
                }
            }
        }
    }
    return held
}

/**
 * What the keys of the row do to the editor's text and its selection.
 *
 * @property engine The editor's engine, which types a key of text with the editor's help.
 */
private class KeyActs(private val engine: CodeEditorEngine) {
    val state: CodeEditorState get() = engine.state

    /**
     * The column Up and Down keep to, with the selection they left: the next press of one of them from there goes
     * on in that column, through the lines too short for it.
     */
    private var goal: Pair<TextRange, Int>? = null

    /** Does what [key] does, and returns whether that changed the text or the selection. */
    fun press(key: CodeKey): Boolean {
        val revision = state.revision
        val selection = state.selection
        when (key) {
            is CodeKey.Text -> engine.type(key.text)
            CodeKey.Tab -> state.indent(engine.aids.indent)
            CodeKey.Undo -> state.undo()
            CodeKey.Redo -> state.redo()
            CodeKey.Left -> along(forward = false)
            CodeKey.Right -> along(forward = true)
            CodeKey.Up -> overLines(down = false)
            CodeKey.Down -> overLines(down = true)
        }
        return state.revision != revision || state.selection != selection
    }

    /** Moves the caret a character on, or back; a selection gives the caret its end, or its start. */
    private fun along(forward: Boolean) {
        val selection = state.selection
        val document = state.document
        val step = if (forward) 1 else -1
        var caret = when {
            !selection.collapsed -> if (forward) selection.max else selection.min
            else -> (selection.end + step).coerceIn(0, document.length)
        }
        // A character past Unicode's first plane is two of the text's, and the caret never stands between them.
        val inPair = document.characterAt(caret)?.isLowSurrogate() == true &&
            document.characterAt(caret - 1)?.isHighSurrogate() == true
        if (selection.collapsed && inPair) caret += step
        state.selection = TextRange(caret)
    }

    /**
     * Moves the caret a line up, or [down], into the column it was in where the line is long enough, and to the end
     * of one that is not; from the first line to the text's start, and from the last to its end.
     */
    private fun overLines(down: Boolean) {
        val selection = state.selection
        val from = if (down) selection.max else selection.min
        val line = state.lineOf(from)
        val column = goal?.takeIf { it.first == selection }?.second ?: (from - state.lineStart(line))
        val to = if (down) line + 1 else line - 1
        val caret = when {
            to < 0 -> 0
            to >= state.lineCount -> state.length
            else -> state.lineStart(to) + minOf(column, state.line(to).length)
        }
        state.selection = TextRange(caret)
        goal = state.selection to column
    }
}

/**
 * Types [text] in place of the selection as the keyboard types it, with the editor's help: what a key of text puts in.
 * The field is written anew after, as it is for any change it did not make.
 */
private fun CodeEditorEngine.type(text: String) {
    val document = state.document
    val selection = state.selection
    val revision = state.revision
    val typing = Typing(selection.min, selection.max, text, selection)
    val aid = aids.aid(document, typing) { place -> closers.has(place, revision) }
    val edit = if (aid == null) {
        FieldEdit(selection.min, selection.length, text)
    } else {
        FieldEdit(aid.start, aid.end - aid.start, aid.text)
    }
    val change = CodeEditorBuffer(document, selection)
    change.replace(edit.start, edit.start + edit.removedLength, edit.inserted)
    change.selection = aid?.selection ?: TextRange(selection.min + text.length)
    commit(change, edit.kind(), revision, aid?.closed)
}

/**
 * An icon of the row's own, drawn as the library's icons are: on a 24-unit grid, in a stroke 2 units wide and round
 * at its ends. Each straight line is drawn on its own, so that where two meet their round ends make a round corner,
 * as the corners of the library's icons are round.
 */
private fun keyIcon(
    name: String,
    lines: PathBuilder.() -> Unit
): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = ICON_GRID.dp,
    defaultHeight = ICON_GRID.dp,
    viewportWidth = ICON_GRID,
    viewportHeight = ICON_GRID
).addPath(
    pathData = PathBuilder().apply(lines).nodes,
    stroke = SolidColor(Color.Black),
    strokeLineWidth = ICON_STROKE,
    strokeLineCap = StrokeCap.Round,
    strokeLineJoin = StrokeJoin.Round
).build()

/** Tab: an arrow to the right, up to a bar. */
@Suppress("MagicNumber") // An icon's points on its grid are its drawing.
private val TabIcon: ImageVector = keyIcon("CodeKeyTab") {
    moveTo(4f, 12f)
    lineTo(16f, 12f)
    moveTo(12f, 8f)
    lineTo(16f, 12f)
    moveTo(16f, 12f)
    lineTo(12f, 16f)
    moveTo(20f, 6f)
    lineTo(20f, 18f)
}

/** Undo: an arrow back to the left, from a turn that comes round from below. */
@Suppress("MagicNumber") // An icon's points on its grid are its drawing.
private val UndoIcon: ImageVector = keyIcon("CodeKeyUndo") {
    moveTo(9f, 4f)
    lineTo(4f, 9f)
    moveTo(4f, 9f)
    lineTo(9f, 14f)
    moveTo(4f, 9f)
    lineTo(14.5f, 9f)
    arcTo(5.5f, 5.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 20f, y1 = 14.5f)
    arcTo(5.5f, 5.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 14.5f, y1 = 20f)
    moveTo(14.5f, 20f)
    lineTo(11f, 20f)
}

/** Redo: undo's arrow, the other way. */
@Suppress("MagicNumber") // An icon's points on its grid are its drawing.
private val RedoIcon: ImageVector = keyIcon("CodeKeyRedo") {
    moveTo(15f, 4f)
    lineTo(20f, 9f)
    moveTo(20f, 9f)
    lineTo(15f, 14f)
    moveTo(20f, 9f)
    lineTo(9.5f, 9f)
    arcTo(5.5f, 5.5f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 4f, y1 = 14.5f)
    arcTo(5.5f, 5.5f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 9.5f, y1 = 20f)
    moveTo(9.5f, 20f)
    lineTo(13f, 20f)
}

/** The keys that go on while they are held. */
private val HELD = setOf(CodeKey.Left, CodeKey.Right, CodeKey.Up, CodeKey.Down)

/** How long a key is held before it acts again, and how often it does after that: a keyboard's own pace. */
private const val REPEAT_AFTER = 400L
private const val REPEAT_EVERY = 50L

/** A quarter of a turn, in degrees. */
private const val QUARTER_TURN = 90f

/** The grid the row's icons are drawn on, and the width of their stroke. */
private const val ICON_GRID = 24f
private const val ICON_STROKE = 2f

package com.pantrixui.android.components.data.codeeditor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * The editor's find bar, over its lines: the search field, its three switches, which match of how many is selected,
 * the buttons that go to the match before and after the selection, and the one that closes the bar; under them, where
 * the text can be changed and the bar is asked to, the replace field and its two buttons. Where the editor is narrow,
 * what does not fit beside the search field goes on a row of its own.
 *
 * Enter in the search field goes to the next match and Shift+Enter to the one before; Enter in the replace field
 * replaces the selected match. Escape closes the bar and gives the editor the focus.
 */
@Composable
internal fun FindBar(
    engine: CodeEditorEngine,
    look: EditorLook,
    editable: Boolean
) {
    val find = engine.state.find
    val strings = PantrixTheme.strings
    val spacing = PantrixTheme.spacing
    val queryFocus = remember { FocusRequester() }
    val acts = remember(engine) { FindActs(engine) }
    LaunchedEffect(find.focusAsked) {
        if (find.focusAsked > 0) {
            queryFocus.requestFocus()
            // A selection of the search would bring its handles over the bar: the caret goes to the search's end.
            find.query.edit { selection = TextRange(length) }
        }
    }
    CompositionLocalProvider(LocalTestScope provides (look.tag ?: LocalTestScope.current)) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.sm)
                .onPreviewKeyEvent(acts::barKey),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            // The switch of the replace row stays with the search field, and the count with the steps.
            Row(
                modifier = Modifier.weight(1f).widthIn(min = FIELD_LEAST),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (editable) ReplaceSwitch(find, strings)
                QueryField(find, strings, Modifier.weight(1f).focusRequester(queryFocus), acts)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                PantrixText(
                    text = countOf(engine, strings),
                    // Said as the selection steps from one match to the next.
                    modifier = Modifier.widthIn(min = COUNT_LEAST).semantics { liveRegion = LiveRegionMode.Polite },
                    style = PantrixTheme.typography.label,
                    color = PantrixTheme.colors.textSecondary
                )
                Steps(acts, strings)
            }
            if (editable && find.replacing) ReplaceRow(find, strings, acts)
        }
    }
}

/** The replace field, which takes the room the search field takes, and its two buttons. */
@Composable
private fun FlowRowScope.ReplaceRow(
    find: CodeFind,
    strings: PantrixStrings,
    acts: FindActs
) {
    PantrixTextField(
        state = find.replacementField,
        modifier = Modifier.weight(1f).widthIn(min = FIELD_LEAST),
        placeholder = strings.replace,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        onKeyboardAction = KeyboardActionHandler { acts.replaceNext() },
        contentDescription = strings.replace,
        tagKey = "replacement"
    )
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
        PantrixButton(
            text = strings.replace,
            onClick = acts::replaceNext,
            variant = ButtonVariant.Outline,
            size = ButtonSize.Small,
            tagKey = "replace"
        )
        PantrixButton(
            text = strings.replaceAll,
            onClick = acts::replaceAll,
            variant = ButtonVariant.Outline,
            size = ButtonSize.Small,
            tagKey = "replaceAll"
        )
    }
}

/** The button that shows the replace row and hides it again. */
@Composable
private fun ReplaceSwitch(
    find: CodeFind,
    strings: PantrixStrings
) {
    PantrixIconButton(
        imageVector = if (find.replacing) PantrixIcons.ChevronDown else PantrixIcons.ChevronForward,
        contentDescription = strings.replace,
        onClick = { find.replacing = !find.replacing },
        modifier = Modifier.semantics {
            stateDescription = if (find.replacing) strings.expanded else strings.collapsed
        },
        size = ButtonSize.Small,
        tagKey = "replacing"
    )
}

/**
 * The search field, with the search's three switches at its end: red, and saying why, while it holds a regular
 * expression that cannot be read.
 */
@Composable
private fun QueryField(
    find: CodeFind,
    strings: PantrixStrings,
    modifier: Modifier,
    acts: FindActs
) {
    val valid = find.search.isValid
    PantrixTextField(
        state = find.query,
        modifier = modifier.onPreviewKeyEvent(acts::queryKey),
        placeholder = strings.search,
        supportingText = if (valid) null else strings.invalidRegularExpression,
        error = !valid,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        trailingIcon = { Switches(find, strings) },
        onKeyboardAction = KeyboardActionHandler { acts.step(backwards = false) },
        contentDescription = strings.search,
        tagKey = "find"
    )
}

/** The three switches of the search: capitals, whole words and regular expressions, each with its sign. */
@Composable
private fun Switches(
    find: CodeFind,
    strings: PantrixStrings
) {
    val search = find.search
    Row {
        Switch(MATCH_CASE_SIGN, strings.matchCase, search.matchCase, "matchCase") {
            find.search = search.copy(matchCase = it)
        }
        Switch(WHOLE_WORD_SIGN, strings.wholeWord, search.wholeWord, "wholeWord") {
            find.search = search.copy(wholeWord = it)
        }
        Switch(REGEX_SIGN, strings.regularExpression, search.regex, "regex") { find.search = search.copy(regex = it) }
    }
}

/**
 * A switch of the search, which shows [sign] and is called [name]: filled while it is [on], and read out as selected.
 */
@Composable
private fun Switch(
    sign: String,
    name: String,
    on: Boolean,
    tagKey: String,
    onChange: (Boolean) -> Unit
) {
    PantrixIconButton(
        contentDescription = name,
        onClick = { onChange(!on) },
        modifier = Modifier.semantics { selected = on },
        variant = if (on) ButtonVariant.Soft else ButtonVariant.Text,
        size = ButtonSize.Small,
        tagKey = tagKey
    ) {
        PantrixText(text = sign, style = PantrixTheme.typography.code)
    }
}

/** The buttons that go to the match before the selection and after it, and the one that closes the bar. */
@Composable
private fun Steps(
    acts: FindActs,
    strings: PantrixStrings
) {
    Row {
        PantrixIconButton(
            contentDescription = strings.previousMatch,
            onClick = { acts.step(backwards = true) },
            size = ButtonSize.Small,
            tagKey = "previous"
        ) {
            // The icons have no arrow up: the one down, turned.
            PantrixIcon(PantrixIcons.ChevronDown, contentDescription = null, modifier = Modifier.rotate(HALF_TURN))
        }
        PantrixIconButton(
            imageVector = PantrixIcons.ChevronDown,
            contentDescription = strings.nextMatch,
            onClick = { acts.step(backwards = false) },
            size = ButtonSize.Small,
            tagKey = "next"
        )
        PantrixIconButton(
            imageVector = PantrixIcons.Close,
            contentDescription = strings.close,
            onClick = acts::close,
            size = ButtonSize.Small,
            tagKey = "close"
        )
    }
}

/**
 * What the bar says of the matches: which of how many is selected, how many there are while none is, that there are
 * none, or nothing while there is no search or the matches of a long text are being looked for.
 */
private fun countOf(
    engine: CodeEditorEngine,
    strings: PantrixStrings
): String {
    val matches = engine.matches
    val position = matches?.positionOf(engine.state.selection)
    return when {
        matches == null -> ""
        matches.count == 0 -> strings.noMatches
        position != null -> strings.matchPosition(position, matches.count)
        else -> strings.matchCount(matches.count)
    }
}

/** What the find bar's buttons and keys do in the editor that [engine] runs. */
private class FindActs(private val engine: CodeEditorEngine) {
    private val state: CodeEditorState get() = engine.state
    private val find: CodeFind get() = state.find

    /** Selects the match after the selection, or before it. */
    fun step(backwards: Boolean) {
        state.findNext(find.search, backwards)
    }

    fun replaceNext() {
        state.replaceNext(find.search, find.replacement)
    }

    fun replaceAll() {
        state.replaceAll(find.search, find.replacement)
    }

    /** Closes the bar, and gives the editor the focus back. */
    fun close() {
        find.close()
        engine.focusWanted = true
    }

    /** Shift+Enter in the search field: the match before the selection. */
    fun queryKey(event: KeyEvent): Boolean {
        val back = event.type == KeyEventType.KeyDown && event.key == Key.Enter && event.isShiftPressed
        if (back) step(backwards = true)
        return back
    }

    /** Escape anywhere in the bar closes it. */
    fun barKey(event: KeyEvent): Boolean {
        val escape = event.type == KeyEventType.KeyDown && event.key == Key.Escape
        if (escape) close()
        return escape
    }
}

/**
 * Answers the find bar's keys in the editor, and returns whether [event] was one: Ctrl+F opens the bar with the
 * selection as what it looks for, where that is on one line, and Ctrl+H opens it with its replace row, where the text
 * can be changed; Ctrl+G and F3 select the next match, and with Shift the one before.
 */
internal fun CodeEditorState.findKey(
    event: KeyEvent,
    editable: Boolean
): Boolean {
    val key = event.findKey(editable)
    when (key) {
        FindKey.Open, FindKey.OpenReplacing -> {
            val selected = selection
            if (!selected.collapsed && lineOf(selected.min) == lineOf(selected.max)) {
                find.search = find.search.copy(text = document.substring(selected.min, selected.max))
            }
            find.open(replacing = key == FindKey.OpenReplacing)
        }

        FindKey.Step -> {
            findNext(find.search, backwards = event.isShiftPressed)
        }

        null -> {}
    }
    return key != null
}

/** What a key of the find bar does in the editor. */
private enum class FindKey {
    /** Opens the bar. */
    Open,

    /** Opens the bar with its replace row. */
    OpenReplacing,

    /** Selects the next match, or with Shift the one before. */
    Step
}

/** The find bar's key this is, or nothing where it is none of them. */
private fun KeyEvent.findKey(editable: Boolean): FindKey? {
    val command = isCommand()
    val stepKey = if (command) key == Key.G else key == Key.F3
    return when {
        command && key == Key.H -> FindKey.OpenReplacing.takeIf { editable }
        command && key == Key.F && !isShiftPressed -> FindKey.Open
        stepKey -> FindKey.Step
        else -> null
    }
}

/** The signs of the search's three switches, as editors write them. */
private const val MATCH_CASE_SIGN = "Aa"
private const val WHOLE_WORD_SIGN = "ab"
private const val REGEX_SIGN = ".*"

/**
 * The least room the search field with its switches and the replace field take, before what is beside them goes on
 * a row of its own.
 */
private val FIELD_LEAST = 240.dp

/** The least room the count of the matches takes, so that the bar does not move as the number grows. */
private val COUNT_LEAST = 48.dp

/** Half a turn, in degrees. */
private const val HALF_TURN = 180f

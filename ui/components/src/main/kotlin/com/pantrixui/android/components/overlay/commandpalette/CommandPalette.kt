package com.pantrixui.android.components.overlay.commandpalette

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.input.ImeAction
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.Said
import com.pantrixui.android.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.spinner.PantrixSpinner
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.overlay.modal.ModalHost
import com.pantrixui.android.components.overlay.modal.ModalPlacement
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.toDp

/**
 * Every command of the app, found by its name and run from the keyboard: what Ctrl+K opens.
 *
 * The palette is modal, as a dialog is: a scrim over the app, the focus inside, and back, Escape and a click on the
 * scrim asking to close. Whether it is shown is the caller's: give [visible], and act on [onDismissRequest] and on
 * [onRun], which is where the palette is closed before the command does its work. It stands at the top of the window,
 * where its field stays while the list under it grows and shrinks.
 *
 * **Finding.** The field takes the focus as the palette opens, and keeps it while the list is walked. With nothing
 * typed every command is listed, under its group. What is typed narrows the list to the commands whose label, group
 * or keywords hold each word of it, compared in the theme's language; inside a group those whose label starts with it
 * come first, and the letters found are marked. What is typed is held in [query]: an app that gives it reads it, to
 * look for more commands where the palette cannot, such as on its server, and gives them as
 * [PantrixCommand.alwaysListed], which are listed whatever is typed. While [searching] a spinner stands at the field's
 * end, and a list with nothing in it says that it is being searched, not that nothing matches. The palette empties
 * [query] each time it closes, so that it opens empty.
 *
 * **Running.** One command is highlighted, at first the first that can be run. The arrows down and up move the
 * highlight over the commands that can be run and stop at the ends, Page Down and Page Up a page at a time, and the
 * pointer moves it to the row it passes over. Enter, the keyboard's action and a press on a row run the command. A
 * command that is not `enabled` is listed, faint, and is not run. Typing starts the highlight again at the first
 * command; commands that change while the same text stands, as an app's search answers, leave it where it was moved
 * to, while that command is listed.
 *
 * **Shortcuts.** A command's [PantrixCommand.shortcut] is written at its row's end, a keycap for each of its keys.
 * The palette opens by a shortcut of the app's, and the commands run by theirs, with [commandShortcuts] on the
 * window's root.
 *
 * **To a screen reader** the palette is announced by the theme's name for a list of commands. The highlighted row is
 * selected, the groups are headings, and as what is typed narrows the list, the number of commands left is said.
 *
 * ```
 * var open by rememberSaveable { mutableStateOf(false) }
 * Box(Modifier.shortcutRoot().onShortcut(PantrixShortcut(Key.K, ctrl = true)) { open = true }) {
 *     …
 *     PantrixCommandPalette(
 *         visible = open,
 *         onDismissRequest = { open = false },
 *         commands = commands,
 *         onRun = { command ->
 *             open = false
 *             run(command.key)
 *         },
 *         tagKey = "commands"
 *     )
 * }
 * ```
 *
 * @param visible whether the palette is shown. It never hides itself.
 * @param onDismissRequest called for back, Escape and a click on the scrim.
 * @param commands every command, in the order they are listed under their groups. No two have one key.
 * @param onRun called with the command run, by Enter, the keyboard's action or a press. Close the palette here.
 * @param modifier the panel's modifier.
 * @param placeholder what the empty field shows, or null for the theme's words for searching commands.
 * @param emptyText what stands in the list's place while nothing matches, or null for the theme's words for it.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this palette's own colours, where they are not the theme's: the ones set here, with the theme's for
 *   the rest.
 * @param query what is typed in the field, hoisted: an app reads it to search for commands of its own as it changes.
 *   The palette empties it as it closes; what is put in it before the palette opens is what the field opens with.
 * @param searching whether the app is searching for commands for what is typed: a spinner stands at the field's end,
 *   and a list with nothing in it says the theme's words for a search that has not answered, to the eye and to a
 *   screen reader, in place of [emptyText].
 * @param groups what the palette says of its groups besides their commands: a count at a heading's end, placeholders
 *   while a group's commands are still searched, and a note under them. A group no command names is listed while it
 *   is loading. Empty for none.
 * @param footer what stands under the list, past a line: the keys that move and run, "↑ ↓ to move", in the quieter
 *   colour and the footnote type. Null for nothing there.
 * @param empty what stands in the list's place while nothing matches and the app is not [searching], given what is
 *   typed: an icon, a title, a line and a button that clears the search, laid out as the app has them. It is given
 *   the quieter colour and the body's type, in the middle across. [emptyText] says it where this is null.
 * @param presentation how the palette is shown: a panel near the top of the window, by default; over the whole
 *   window with a button beside the field that closes it, as a phone's search; or the one in a narrow window and the
 *   other in a wider one. Chosen as the palette opens, it stays until it has closed.
 * @param tagKey the palette's automation key: the panel is `CommandPalette_<tagKey>`, its field
 *   `CommandPalette_<tagKey>.TextField_query`, the field's spinner `CommandPalette_<tagKey>.Spinner_searching` and a
 *   command's row `CommandPalette_<tagKey>.Command_<key>`. What is
 *   done is reported as a `CommandPalette` event: `open`, `dismiss` with `via` (`back` or `scrim`), and `run` with the
 *   command's key and `via` (`key` or `click`). What is typed is never reported.
 */
@PantrixComponent(
    name = "CommandPalette",
    category = "overlay",
    description = "Every command of the app in a modal panel at the top of the window, found by name as it is " +
        "typed and run from the keyboard, with their groups and their shortcuts.",
    keywords = ["command menu", "spotlight", "launcher", "ctrl+k", "quick open"]
)
@PantrixExample(
    title = "Opened with Ctrl+K",
    code = """
var open by rememberSaveable { mutableStateOf(false) }
Box(Modifier.shortcutRoot().onShortcut(PantrixShortcut(Key.K, ctrl = true)) { open = true }) {
    PantrixCommandPalette(
        visible = open,
        onDismissRequest = { open = false },
        commands = commands,
        onRun = { command ->
            open = false
            run(command.key)
        },
        tagKey = "commands"
    )
}
"""
)
@PantrixExample(
    title = "Commands a server finds as it is typed",
    code = """
val query = rememberTextFieldState()
var found by remember { mutableStateOf(emptyList<PantrixCommand>()) }
var searching by remember { mutableStateOf(false) }
LaunchedEffect(query) {
    snapshotFlow { query.text.toString() }.collectLatest { text ->
        searching = text.isNotBlank()
        if (searching) delay(200)
        found = if (text.isBlank()) emptyList() else server.search(text).map { issue ->
            PantrixCommand(key = "issue:" + issue.id, label = issue.title, group = "Issues", alwaysListed = true)
        }
        searching = false
    }
}
PantrixCommandPalette(
    visible = open,
    onDismissRequest = { open = false },
    commands = pages + found,
    onRun = { command ->
        open = false
        run(command.key)
    },
    query = query,
    searching = searching,
    tagKey = "commands"
)
"""
)
@PantrixExample(
    title = "Commands with groups, shortcuts and keywords",
    code = """
val commands = listOf(
    PantrixCommand(
        key = "rename",
        label = stringResource(R.string.rename),
        group = stringResource(R.string.file),
        shortcut = PantrixShortcut(Key.R, ctrl = true)
    ),
    PantrixCommand(
        key = "delete",
        label = stringResource(R.string.delete),
        group = stringResource(R.string.file),
        enabled = selection.isNotEmpty()
    ),
    PantrixCommand(
        key = "appearance",
        label = stringResource(R.string.appearance),
        group = stringResource(R.string.view),
        keywords = listOf("theme", "dark")
    )
)
"""
)
@Composable
public fun PantrixCommandPalette(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    commands: List<PantrixCommand>,
    onRun: (PantrixCommand) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    emptyText: String? = null,
    style: CommandPaletteStyle? = null,
    colors: CommandPaletteColors? = null,
    query: TextFieldState = rememberTextFieldState(),
    searching: Boolean = false,
    groups: List<CommandGroup> = emptyList(),
    footer: (@Composable () -> Unit)? = null,
    empty: (@Composable (query: String) -> Unit)? = null,
    presentation: CommandPalettePresentation = CommandPalettePresentation.Panel,
    tagKey: String? = null
) {
    requireOneKeyEach(commands)
    val resolved = PantrixTheme.style(CommandPaletteStyle, style)
    val paint = colors.orTheme()
    val analytics = PantrixTheme.analytics
    val tag = rememberPantrixTestTag(COMPONENT, tagKey = tagKey)
    val screen = LocalTestScope.current
    val currentOnRun by rememberUpdatedState(onRun)
    LaunchedEffect(visible) {
        if (visible) analytics.track(PantrixUiEvent(COMPONENT, "open", testTag = tag, screen = screen))
    }
    val margin = resolved.margin
    val fullScreen = presentation.fillsTheWindow(visible)
    val dismiss = { via: String ->
        val props = mapOf("via" to via)
        analytics.track(PantrixUiEvent(COMPONENT, "dismiss", testTag = tag, screen = screen, props = props))
        onDismissRequest()
    }
    ModalHost(
        visible = visible,
        onDismissRequest = { dismissal -> dismiss(dismissal.name.lowercase()) },
        scrimColor = paint.scrim,
        placement = if (fullScreen) ModalPlacement.BottomUnderStatusBar else ModalPlacement.Top,
        margin = if (fullScreen) {
            PaddingValues()
        } else {
            PaddingValues(start = margin, top = margin + resolved.topSpace, end = margin, bottom = margin)
        },
        dismissOnScrimClick = true,
        dismissOnBack = true,
        paneTitle = PantrixTheme.strings.commands,
        modifier = modifier
            .pantrixTestTag(tag)
            .checkContrast("CommandPalette") {
                listOf(
                    ContrastPair("content on container", paint.content, paint.container, ContrastNeed.Text),
                    ContrastPair("heading on container", paint.heading, paint.container, ContrastNeed.Text)
                )
            }
    ) {
        val look = PaletteLook(resolved, paint, tag, tagKey)
        CommandPanel(
            commands = commands,
            words = PaletteWords(placeholder, emptyText),
            look = look,
            onRun = { command, via ->
                val props = mapOf("command" to command.key, "via" to via)
                analytics.track(PantrixUiEvent(COMPONENT, "run", testTag = tag, screen = screen, props = props))
                currentOnRun(command)
            },
            query = query,
            searching = searching,
            parts = PaletteParts(groups, footer, empty, onCancel = if (fullScreen) ({ dismiss(VIA_CANCEL) }) else null)
        )
    }
}

/** What a palette is drawn with: its style, its colours, and its tag and key, which name its parts. */
@Immutable
internal class PaletteLook(
    val style: CommandPaletteStyle,
    val paint: CommandPalettePaint,
    val tag: String?,
    val tagKey: String?
)

/** The caller's own words for the empty field and for a list with nothing in it, or null for the theme's. */
@Immutable
internal class PaletteWords(
    val placeholder: String?,
    val emptyText: String?
)

/**
 * What a call puts in its palette beside the commands: what it says of its groups, what stands under the list and in
 * its place while nothing matches, and, over the whole window, what [onCancel] closes it with beside the field.
 */
@Immutable
internal class PaletteParts(
    val groups: List<CommandGroup> = emptyList(),
    val footer: (@Composable () -> Unit)? = null,
    val empty: (@Composable (query: String) -> Unit)? = null,
    val onCancel: (() -> Unit)? = null
)

/**
 * The panel: the field, and under it the list of what it finds or the words for nothing found, or for a search
 * [searching]. It is composed anew each time the palette opens and empties [query] as it goes, so that the field opens
 * empty; the field takes the focus where [takesFocus]: a scene that draws the panel by itself leaves it unfocused, with
 * no cursor to blink.
 */
@Composable
internal fun CommandPanel(
    commands: List<PantrixCommand>,
    words: PaletteWords,
    look: PaletteLook,
    onRun: (PantrixCommand, String) -> Unit,
    takesFocus: Boolean = true,
    query: TextFieldState = rememberTextFieldState(),
    searching: Boolean = false,
    parts: PaletteParts = PaletteParts()
) {
    val style = look.style
    val strings = PantrixTheme.strings
    DisposableEffect(query) { onDispose { query.clearText() } }
    val language = PantrixTheme.locale.language
    val typed = query.text.toString()
    val list = remember(commands, typed, language) { commandList(commands, typed, language) }
    // Typing starts the highlight again at the first command that can be run. Commands that change while the same text
    // stands, as an app's search answers, leave it on the command it was moved to, while that one is listed.
    var moved by remember(typed) { mutableStateOf<String?>(null) }
    val highlighted = moved?.takeIf { key -> list.runnable.any { it.key == key } } ?: list.runnable.firstOrNull()?.key
    val rows = rememberLazyListState()
    val walk = PaletteWalk(list, rows, { highlighted }, { moved = it })
    // A list with nothing in it is being searched, or has nothing that matches.
    val nothing = if (searching) strings.searching else words.emptyText ?: strings.noMatches
    val focus = remember { FocusRequester() }
    if (takesFocus) {
        LaunchedEffect(focus) {
            // One frame first, as the modal waits for one: the window lays its content out after composing it, and a
            // field that is not placed yet takes no focus.
            withFrameNanos {}
            focus.requestFocus()
        }
    }

    val fullScreen = parts.onCancel != null
    PanelFrame(look, fullScreen) {
        FieldRow(parts.onCancel) {
            PaletteField(
                query = query,
                placeholder = words.placeholder ?: strings.searchCommands,
                searching = searching,
                look = look,
                modifier = Modifier
                    .focusRequester(focus)
                    .onPreviewKeyEvent { event -> walk.keyed(event) { onRun(it, VIA_KEY) } },
                onAction = { walk.current()?.let { onRun(it, VIA_KEY) } }
            )
        }
        PantrixHorizontalDivider(color = look.paint.line)
        val found = Found(list, highlighted, rows, typed, if (searching) null else parts.empty, nothing)
        ListOrEmpty(found, look, parts.groups, fullScreen, onPoint = { moved = it }, onRun = { onRun(it, VIA_CLICK) })
        parts.footer?.let { footer -> PaletteFooter(look, footer) }
        // How many commands are left is said as what is typed narrows the list; nothing is said before.
        if (typed.isNotBlank()) {
            val left = list.listed.size
            Said(if (left == 0) nothing else strings.itemCount(left))
        }
    }
}

/**
 * The field the commands are searched by, named to a screen reader by its [placeholder], with a spinner at its end
 * while the app is [searching]. Its own tag is named inside the palette's, where the palette has a key of its own;
 * [onAction] is the keyboard's action.
 */
@Composable
private fun PaletteField(
    query: TextFieldState,
    placeholder: String,
    searching: Boolean,
    look: PaletteLook,
    modifier: Modifier,
    onAction: () -> Unit
) {
    val scope = if (look.tagKey != null) look.tag else LocalTestScope.current
    // A field's slot does not size what is put in it: the lens takes the size of a field's own icons.
    val iconSize = PantrixTheme.style(TextFieldStyle).iconSize
    CompositionLocalProvider(LocalTestScope provides scope) {
        PantrixTextField(
            state = query,
            modifier = Modifier.fillMaxWidth().padding(PantrixTheme.spacing.md).then(modifier),
            placeholder = placeholder,
            // A placeholder is not a name: the field is named by the same words, as a search field with no label is.
            contentDescription = placeholder,
            leadingIcon = {
                PantrixIcon(imageVector = PantrixIcons.Search, contentDescription = null, size = iconSize.toDp())
            },
            trailingIcon = if (searching) {
                // The list says it is being searched: the spinner is for the eye.
                { PantrixSpinner(size = iconSize.toDp(), contentDescription = null, tagKey = SPINNER_KEY) }
            } else {
                null
            },
            showClearButton = true,
            // What is typed is looked for as it is typed: a keyboard that put a word of its own in its place would look
            // for something else.
            keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Go),
            onKeyboardAction = { onAction() },
            tagKey = FIELD_KEY
        )
    }
}

/** What the keys pressed in the field do with the highlight of [list]. */
private class PaletteWalk(
    val list: CommandList,
    val rows: LazyListState,
    val highlighted: () -> String?,
    val highlight: (String?) -> Unit
) {
    /** The highlighted command, or null where nothing can be run. */
    fun current(): PantrixCommand? = list.runnable.firstOrNull { it.key == highlighted() }

    /**
     * Moves the highlight by the arrows and the page keys, and runs the highlighted command by Enter: true for a key
     * that did one of them. A key held with a modifier does neither, and is the field's.
     */
    fun keyed(
        event: KeyEvent,
        run: (PantrixCommand) -> Unit
    ): Boolean {
        val plain = event.type == KeyEventType.KeyDown && !event.isShiftPressed && !event.isHeld()
        val step = if (plain) stepOf(event.key) else 0
        val enter = plain && (event.key == Key.Enter || event.key == Key.NumPadEnter)
        if (enter) current()?.let(run)
        if (step != 0) moveBy(step)
        return enter || step != 0
    }

    /** How many commands on [key] moves the highlight: a row by an arrow, a page by a page key, and none by another. */
    private fun stepOf(key: Key): Int {
        val page = (rows.layoutInfo.visibleItemsInfo.size - 1).coerceAtLeast(1)
        return when (key) {
            Key.DirectionDown -> 1
            Key.DirectionUp -> -1
            Key.PageDown -> page
            Key.PageUp -> -page
            else -> 0
        }
    }

    /** Moves the highlight [step] commands that can be run on, stopping at the ends. */
    private fun moveBy(step: Int) {
        val runnable = list.runnable
        if (runnable.isEmpty()) return
        val at = runnable.indexOfFirst { it.key == highlighted() }
        val to = if (at < 0) 0 else (at + step).coerceIn(0, runnable.lastIndex)
        highlight(runnable[to].key)
    }
}

/** Whether a modifier that makes a key another shortcut is held with it: Alt, Ctrl or Meta. */
private fun KeyEvent.isHeld(): Boolean = isAltPressed || isCtrlPressed || isMetaPressed

private const val COMPONENT = "CommandPalette"
private const val FIELD_KEY = "query"
private const val SPINNER_KEY = "searching"
private const val VIA_KEY = "key"
private const val VIA_CLICK = "click"
private const val VIA_CANCEL = "cancel"

package com.pantrixui.android.components.data.jsonview

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.folded
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.data.common.CopyColors
import com.pantrixui.android.components.data.common.CopyLook
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.selection.disclosure
import com.pantrixui.android.components.elements.selection.rememberPartTestTagAsWritten
import com.pantrixui.android.components.elements.selection.walkingShowsTheFocus
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.toDp

/**
 * What every line of a JSON view is drawn with.
 *
 * @property type The theme's code type as the lines set it: each line of text as tall as the type's line height.
 * @property search What is looked for in the lines, or nothing.
 * @property language The theme's language, whose small letters a search compares.
 * @property softWrap Whether a line too long for the view goes on under itself.
 * @property digits How wide the widest line number is, or nothing where the lines carry no numbers.
 */
@Immutable
@Suppress("LongParameterList") // Built in one place, by the view, and read by every line.
internal class JsonViewLook(
    val style: JsonViewStyle,
    val paint: JsonViewPaint,
    val type: TextStyle,
    val tag: String?,
    val tagKey: String?,
    val search: String,
    val softWrap: Boolean,
    val digits: Dp,
    val language: String,
    val chevron: Dp
) {
    /**
     * What the button that copies the document is: all of it, as an open view writes it, whatever is folded on the
     * screen. It stands over the end of the view's first line, on the view's own fill, and the first line ends
     * before it: at the view's right, where a document's lines end in every language.
     */
    val copy: CopyLook = CopyLook(
        component = "JsonView",
        clipLabel = COPY_LABEL,
        tag = tag,
        tagKey = tagKey,
        colors = CopyColors(container = paint.container, ink = paint.key, mark = paint.punctuation, ring = paint.ring),
        iconSize = chevron
    )

    /** This look for the line that is selected: everything on it in the colour that reads on its fill. */
    fun forTheSelected(): JsonViewLook =
        JsonViewLook(style, paint.forTheSelected(), type, tag, tagKey, search, softWrap, digits, language, chevron)

    /**
     * The room the line numbers take before a line: the numbers, and a level's indent between them and the line.
     * Nothing where the lines carry no numbers.
     */
    val gutter: Dp get() = if (digits > 0.dp) digits + style.indent else 0.dp

    /**
     * The tag of [line]: `Row` and its path as it is written, or `End` and its path for the line that closes an open
     * value. A line of a text that is not JSON has none.
     */
    @Composable
    fun tagOf(line: JsonLine): String? = when (line.kind) {
        JsonLineKind.Raw -> null
        JsonLineKind.Close -> rememberPartTestTagAsWritten(tag, tagKey, part = "End", key = line.path.asTagKey())
        else -> rememberPartTestTagAsWritten(tag, tagKey, part = "Row", key = line.path.asTagKey())
    }
}

/**
 * A path as the key of a tag: the path itself, which starts with a slash, and `root` for the text's own value, whose
 * path is empty. No path is `root`, so no two values of a document share a key but two members of one name.
 */
private fun String.asTagKey(): String = ifEmpty { ROOT_TAG_KEY }

/**
 * One line of the document.
 *
 * A line where a value starts can hold the focus; a line that folds is a button too, with a chevron before its words
 * that points down while it is open. The line that closes an open value is passed over by a screen reader, which is
 * told of that value where it opens.
 *
 * Where lines are selected, a press on a line where a value starts selects it instead, and the chevron's room folds.
 *
 * @param isStop whether this is the line Tab stops on: the one the focus was on last, or the first on the screen
 *   where that one is scrolled away.
 * @param endRoom room left free at the line's end, for what stands over it there.
 * @param rowWidth how wide the widest line that was on the screen is, in pixels: what a line is at the least where
 *   the document scrolls sideways, so that a pointer's mark reaches as far on a short line as on a long one.
 * @param onKey what a key pressed on the line does, and whether it was the document's.
 * @param selected whether the line is the one selected, filled and written in the colour that reads there.
 * @param onSelect what selecting the line asks for, or null where lines are not selected.
 */
@Composable
internal fun Line(
    line: JsonLine,
    look: JsonViewLook,
    walk: LineWalk,
    isStop: Boolean,
    endRoom: Dp,
    rowWidth: () -> Int,
    onToggle: () -> Unit,
    onKey: (Key) -> Boolean,
    selected: Boolean = false,
    onSelect: (() -> Unit)? = null
) {
    val shown = remember(look, selected) { if (selected) look.forTheSelected() else look }
    LineOf(line, shown, walk, isStop, endRoom, rowWidth, onToggle, onKey, selected, onSelect)
}

/** [Line], drawn in its [look]: the selected line's where it is the one selected. */
@Composable
private fun LineOf(
    line: JsonLine,
    look: JsonViewLook,
    walk: LineWalk,
    isStop: Boolean,
    endRoom: Dp,
    rowWidth: () -> Int,
    onToggle: () -> Unit,
    onKey: (Key) -> Boolean,
    selected: Boolean,
    onSelect: (() -> Unit)?
) {
    val style = look.style
    val paint = look.paint
    val words = remember(line, paint, look.search, look.language) { line.written(paint, look.search, look.language) }
    val measure = remember(line.level, look) { LineMeasurePolicy(line.level, look) }
    val press = LinePress(selected, onSelect, onToggle, onKey, chevronReach = { measure.chevronReach })
    Layout(
        content = {
            PantrixText(
                text = words,
                modifier = Modifier.layoutId(WORDS),
                style = look.type,
                color = paint.punctuation,
                // A line that does not go on under itself is cut where the view scrolls it, not shortened to dots.
                overflow = TextOverflow.Clip,
                softWrap = look.softWrap,
                // What a line that folds holds is said in words, on the line itself.
                role = if (line.folds) TextRole.Decorative else TextRole.Paragraph
            )
            if (line.folds) Chevron(open = line.kind == JsonLineKind.Open, look = look)
            if (look.digits > 0.dp) LineNumber(line.number, look)
        },
        modifier = Modifier
            .pantrixTestTag(look.tagOf(line))
            .thenIf(!look.softWrap) { asWideAs(rowWidth) }
            // From side to side, under the guides and the focus ring.
            .thenIf(selected) { background(paint.selectedContainer) }
            .guided(line, look)
            .thenIf(line.walked) { walkedBy(line, look, walk, isStop, press) }
            // A line is one thing to a screen reader, read as it is written. A line that folds is one already, as a
            // button, and says what it is in words.
            .thenIf(!line.folds) {
                semantics(mergeDescendants = true) { if (line.kind == JsonLineKind.Close) hideFromAccessibility() }
            }
            .padding(
                start = style.horizontalPadding,
                top = style.linePadding,
                end = style.horizontalPadding + endRoom,
                bottom = style.linePadding
            ),
        measurePolicy = measure
    )
}

/**
 * What a press and a key on a line do.
 *
 * @property selected Whether the line is the one selected.
 * @property onSelect What selecting the line asks for, or null where lines are not selected.
 * @property onToggle What folding or unfolding the line asks for.
 * @property onKey What a key pressed on the line does, and whether it was the document's.
 * @property chevronReach How far from the line's start a press folds rather than selects, in pixels, past the line's
 *   own padding: up to the chevron's far edge and half the gap after it.
 */
private class LinePress(
    val selected: Boolean,
    val onSelect: (() -> Unit)?,
    val onToggle: () -> Unit,
    val onKey: (Key) -> Boolean,
    val chevronReach: () -> Int
)

/**
 * Lets the focus stand on a line, by the document's own keys and by Tab where the line [isStop]. A line that folds is
 * a button as well; where lines are selected, every line that holds the focus is selected by a press.
 *
 * The focus ring is inside the line's own edges: the lines stand one under another, inside an edge that cuts off what
 * is drawn outside it.
 */
@Composable
private fun Modifier.walkedBy(
    line: JsonLine,
    look: JsonViewLook,
    walk: LineWalk,
    isStop: Boolean,
    press: LinePress
): Modifier {
    val onKey = press.onKey
    val source = remember { MutableInteractionSource() }
    val requester = remember { FocusRequester() }
    val wanted = walk.wanted == line.number
    // A key on another line, or a press on this one, sent the focus here: the line takes it as soon as it is built.
    LaunchedEffect(wanted) {
        if (wanted) {
            requester.requestFocus()
            walk.arrived()
        }
    }
    val ringed = focusRing(source, RectangleShape, look.paint.ring, PantrixTheme.platform.focusRingWidth, inset = true)
        .walkingShowsTheFocus()
        .onKeyEvent { event -> event.type == KeyEventType.KeyDown && onKey(event.key) }
        .focusRequester(requester)
        // Where the focus came by itself, Tab comes again: to this line.
        .onFocusChanged { if (it.isFocused) walk.stoppedOn(line.number) }
        // One stop for Tab in the whole document; the other lines take the focus when they are sent it.
        .focusProperties { canFocus = isStop || wanted }
    val onSelect = press.onSelect
    return when {
        onSelect != null -> ringed.selectedByAPress(line, look, source, press, onSelect)
        line.folds -> ringed.foldedByAPress(line, look, source, press.onToggle)
        else -> ringed.focusable(interactionSource = source)
    }
        // A line shown selected in a view that does not select says so all the same.
        .thenIf(onSelect == null && press.selected) { semantics { selected = true } }
}

/**
 * Makes a line one that is selected by a press and by Enter, as a tree's row is chosen, and told to a screen reader
 * as selected. A line that folds still folds: by a press on its chevron or a little past it, by Space, and by its act
 * for a screen reader, which is told whether it is open, as [foldedByAPress] tells it.
 */
@Composable
private fun Modifier.selectedByAPress(
    line: JsonLine,
    look: JsonViewLook,
    source: MutableInteractionSource,
    press: LinePress,
    onSelect: () -> Unit
): Modifier {
    val pressed = underAPointer(source, look.paint.key)
        .thenIf(line.folds) { foldedFromTheChevron(look, press) }
        .selectable(
            selected = press.selected,
            interactionSource = source,
            indication = pantrixPressIndicationWithColor(look.paint.key),
            onClick = onSelect
        )
    return if (line.folds) {
        val said = line.spoken()
        pressed
            .disclosure(open = line.kind == JsonLineKind.Open, enabled = true, onExpand = press.onToggle)
            .semantics { contentDescription = said }
    } else {
        pressed
    }
}

/**
 * Where a line that folds is selected by a press: a press of its own that folds it, from the line's start up to its
 * chevron's far edge and half the gap after it, and Space, which a press on the line would take for Enter. The chevron
 * is drawn small, and the room before it is room for a finger.
 */
@Composable
private fun Modifier.foldedFromTheChevron(
    look: JsonViewLook,
    press: LinePress
): Modifier {
    val toggle by rememberUpdatedState(press.onToggle)
    val reach by rememberUpdatedState(press.chevronReach)
    val start = look.style.horizontalPadding
    return onPreviewKeyEvent { event ->
        val space = event.key == Key.Spacebar
        if (space && event.type == KeyEventType.KeyDown) toggle()
        space
    }.pointerInput(start) {
        awaitEachGesture {
            // Before the line's own press sees it: a press taken here is not the line's.
            val down = awaitFirstDown(pass = PointerEventPass.Initial)
            if (down.position.x <= start.toPx() + reach()) {
                down.consume()
                waitForUpOrCancellation(pass = PointerEventPass.Initial)?.let { up ->
                    up.consume()
                    toggle()
                }
            }
        }
    }
}

/**
 * Makes a line a button that folds and unfolds its value. A screen reader is offered what a press does and told
 * whether the value is open; it hears the value's name as it is, without the quotes and the escapes it is written
 * in, how many things a folded one holds, and how deep the line is, which the eye is told by the indent: all in the
 * theme's words.
 */
@Composable
private fun Modifier.foldedByAPress(
    line: JsonLine,
    look: JsonViewLook,
    source: MutableInteractionSource,
    onToggle: () -> Unit
): Modifier {
    val folded = line.kind == JsonLineKind.Folded
    val said = line.spoken()
    return underAPointer(source, look.paint.key)
        .clickable(
            interactionSource = source,
            indication = pantrixPressIndicationWithColor(look.paint.key),
            role = Role.Button,
            onClick = onToggle
        )
        .disclosure(open = !folded, enabled = true, onExpand = onToggle)
        .semantics { contentDescription = said }
}

/**
 * What a screen reader hears of a line that folds, in the theme's words: its name, how many things it holds where it
 * is folded, and how deep it is.
 */
@Composable
private fun JsonLine.spoken(): String {
    val strings = PantrixTheme.strings
    return listOfNotNull(
        said,
        strings.itemCount(count).takeIf { kind == JsonLineKind.Folded },
        strings.level(level + 1)
    ).joinToString(strings.listSeparator)
}

/**
 * A line as wide as the widest that was on the screen, where it is told no width: the document then scrolls
 * sideways, and a short line's mark and ring reach as far as a long line's.
 */
private fun Modifier.asWideAs(width: () -> Int): Modifier = layout { measurable, constraints ->
    val least = if (constraints.hasBoundedWidth) constraints.minWidth else maxOf(constraints.minWidth, width())
    val placeable = measurable.measure(constraints.copy(minWidth = least))
    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
}

/**
 * The lines that run down from the open values that hold this line: one for each level out, under the chevron of the
 * line that opened it. A line that is held back by half the view's width has no guide past that.
 */
private fun Modifier.guided(
    line: JsonLine,
    look: JsonViewLook
): Modifier {
    val style = look.style
    // A line of no width is drawn a hairline wide. A line that is in nothing has none to draw: the text's own value,
    // and every line of a text that is not JSON.
    val none = line.level == 0 || style.guideWidth <= 0.dp
    return if (none) {
        this
    } else {
        drawBehind {
            val side = style.horizontalPadding.toPx()
            val gutter = look.gutter.toPx()
            val first = side + gutter + look.chevron.toPx() / 2
            val step = style.indent.toPx()
            // As far in as a line is set: half the room it has, where it wraps.
            val furthest = if (look.softWrap) (size.width - 2 * side - gutter) / 2 else size.width
            repeat(line.level) { out ->
                val x = first + out * step
                if (out * step <= furthest) {
                    drawLine(look.paint.guide, Offset(x, 0f), Offset(x, size.height), style.guideWidth.toPx())
                }
            }
        }
    }
}

/** The chevron before a line that folds: it points down while the line is open, and forward while it is folded. */
@Composable
private fun Chevron(
    open: Boolean,
    look: JsonViewLook
) {
    // Decorative: the line offers what a press does.
    PantrixIcon(
        imageVector = if (open) PantrixIcons.ChevronDown else PantrixIcons.ChevronForward,
        contentDescription = null,
        modifier = Modifier.layoutId(CHEVRON),
        size = look.chevron,
        tint = look.paint.punctuation
    )
}

/**
 * A line's number, before everything else of the line. It is not the document's: a screen reader passes it over,
 * and a selection leaves it out.
 */
@Composable
private fun LineNumber(
    number: Int,
    look: JsonViewLook
) {
    DisableSelection {
        PantrixText(
            text = number.toString(),
            modifier = Modifier.layoutId(NUMBER),
            style = look.type,
            color = look.paint.punctuation,
            role = TextRole.Decorative
        )
    }
}

/**
 * The line over a text that is not JSON: where the reading stopped, in the theme's words, with a mark before it in
 * the chevron's place.
 *
 * @param rightRoom room left free at the note's right, for what stands over it there: at its right in whatever
 *   direction the note is written, since the view's corner is the document's, which is laid out from the left.
 */
@Composable
internal fun FaultNote(
    fault: JsonFault,
    look: JsonViewLook,
    rightRoom: Dp
) {
    val style = look.style
    Row(
        modifier = Modifier
            .pantrixTestTag(rememberPartTestTagAsWritten(look.tag, look.tagKey, part = "Note", key = FAULT))
            .fillMaxWidth()
            .padding(horizontal = style.horizontalPadding, vertical = style.linePadding)
            .roomAtTheRight(rightRoom),
        horizontalArrangement = Arrangement.spacedBy(style.chevronGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixIcon(
            imageVector = PantrixIcons.Error,
            contentDescription = null,
            size = style.chevronSize.toDp(),
            tint = look.paint.fault
        )
        PantrixText(
            text = PantrixTheme.strings.jsonUnreadable(fault.line, fault.column),
            style = PantrixTheme.typography.label,
            color = look.paint.fault
        )
    }
}

/**
 * This line as it is written: its name and a colon, its value, the comma that ends it, and after a folded value how
 * many things it holds. The name and a value that holds no other are each in their own colour of [paint]; what is left
 * is in the colour the text is given, which is the punctuation's.
 *
 * What [search] looks for is marked wherever a name or a value has it, in capitals or in small letters as [language]
 * writes them, and a folded value that holds some of it is marked whole.
 */
internal fun JsonLine.written(
    paint: JsonViewPaint,
    search: String = "",
    language: String = ""
): AnnotatedString = buildAnnotatedString {
    val found = SpanStyle(color = paint.onMatch, background = paint.match)
    if (name != null) {
        withStyle(SpanStyle(color = paint.key)) { append(name) }
        name.placesOf(search, language).forEach { addStyle(found, it, it + search.length) }
        append(NAME_END)
    }
    val start = length
    val ink = when (scalar) {
        JsonKind.String -> paint.string
        JsonKind.Number -> paint.number
        JsonKind.Literal -> paint.literal
        null -> null
    }
    if (ink == null) append(value) else withStyle(SpanStyle(color = ink)) { append(value) }
    // A bracket is nothing to look for: a value is searched where it holds no other, and so is a line of a text
    // that is not JSON.
    val searched = scalar != null || kind == JsonLineKind.Raw
    if (holdsMatch) addStyle(found, start, length)
    if (searched) value.placesOf(search, language).forEach { addStyle(found, start + it, start + it + search.length) }
    if (comma) append(COMMA)
    if (kind == JsonLineKind.Folded) append("$COUNT_START$count$COUNT_END")
}

/**
 * Where [search] starts in this text, each time it is there, one after another; nowhere for a search of nothing. The
 * two are compared folded as [language] writes letters small, a letter for a letter, so the places are the text's.
 */
private fun String.placesOf(
    search: String,
    language: String
): List<Int> {
    if (search.isBlank()) return emptyList()
    val text = folded(language)
    val query = search.folded(language)
    val next: (Int) -> Int = { from -> text.indexOf(query, from) }
    return generateSequence(next(0)) { next(it + search.length) }
        .takeWhile { it >= 0 }
        .toList()
}

/**
 * Sets a line out: its number at its start where lines carry numbers, its words set in by the line's level with the
 * chevron's room before them, and the chevron in that room, half way up the first line of the words.
 *
 * However deep the line is, it is set in by no more than half the width it has: a document that nests further than
 * the screen is wide keeps half of it for its words. The line takes all of that width, so that a pointer's mark and a
 * press reach from side to side. Told no width, where the document scrolls sideways, it is as wide as its indent, the
 * chevron's room and its words, which then stand on one line, and no narrower than it is asked to be.
 */
private class LineMeasurePolicy(
    private val level: Int,
    private val look: JsonViewLook
) : MeasurePolicy {
    /**
     * How far in a press folds the line rather than selects it, from the start of what the line's padding holds: up to
     * the chevron's far edge and half the gap after it, as the line was last measured. Read when a press comes, not
     * while the line is drawn.
     */
    var chevronReach: Int = 0
        private set

    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints
    ): MeasureResult {
        val style = look.style
        val gutter = look.gutter.roundToPx()
        val room = look.chevron.roundToPx() + style.chevronGap.roundToPx()
        val wraps = constraints.hasBoundedWidth
        val indent = level * style.indent.roundToPx()
        val setIn = if (wraps) minOf(indent, (constraints.maxWidth - gutter).coerceAtLeast(0) / 2) else indent
        val before = gutter + setIn + room
        val left = if (wraps) (constraints.maxWidth - before).coerceAtLeast(0) else Constraints.Infinity
        val words = measurables.first { it.layoutId == WORDS }.measure(Constraints(maxWidth = left))
        val chevron = measurables.firstOrNull { it.layoutId == CHEVRON }?.measure(Constraints())
        val number = measurables.firstOrNull { it.layoutId == NUMBER }?.measure(Constraints())
        chevronReach = gutter + setIn + look.chevron.roundToPx() + style.chevronGap.roundToPx() / 2
        val width = if (wraps) constraints.maxWidth else maxOf(constraints.minWidth, before + words.width)
        val height = constraints.constrainHeight(maxOf(words.height, chevron?.height ?: 0))
        return layout(width, height) {
            number?.place(look.digits.roundToPx() - number.width, 0)
            chevron?.place(gutter + setIn, (look.type.lineHeight.roundToPx() - chevron.height) / 2)
            words.place(before, 0)
        }
    }
}

internal const val FAULT: String = "fault"
private const val ROOT_TAG_KEY = "root"
private const val COUNT_START = "  ("
private const val COUNT_END = ")"
private const val WORDS = "words"
private const val CHEVRON = "chevron"
private const val NUMBER = "number"

/** [room] at the right in every language: the corner it keeps clear is the document's, laid out from the left. */
@Suppress("FixedSideLayout") // A JSON document is laid out from the left in every language.
private fun Modifier.roomAtTheRight(room: Dp): Modifier = absolutePadding(right = room)

/** What a copied document is called on a clipboard that names what it holds: a name, the same in every language. */
private const val COPY_LABEL = "JSON"

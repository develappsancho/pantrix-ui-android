package com.pantrixui.android.components.data.codeblock

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.color.PantrixColors

/**
 * What a run of code is, which is what it is coloured by.
 *
 * Each kind is drawn in a colour of the theme's, and two kinds that seldom meet in one language share one: a
 * [Property] is drawn as a [Type] is and a [Tag] as a [Keyword] is, since the files of data and of settings, JSON,
 * YAML, TOML, have properties and no types, and the markups, XML and HTML, have tags and no keywords. A screen that
 * shows the two side by side gives them colours of their own. A reader of a language that knows more folds the rest
 * in: an operator is [Punctuation], an escape inside a string is a part of the [StringLiteral].
 */
public enum class CodeTokenKind {
    /** What no other kind claims: names, the room between words. A token of it takes a colour off what is under it. */
    Plain,

    /** A comment. It is slanted as well as coloured. */
    Comment,

    /** A word of the language: `fun`, `val`, `return`. */
    Keyword,

    /** The name of a type. */
    Type,

    /** A string or a character, with its quotes. */
    StringLiteral,

    /** A number. */
    Number,

    /** Brackets, commas, semicolons: what holds the code together and says nothing itself. */
    Punctuation,

    /** A name that says something about what follows it: `@Composable`, `@Override`, a decorator, an attribute. */
    Annotation,

    /**
     * The name of a member or a setting: a key of a JSON object or of a YAML map, a setting's name in a file of
     * settings, an attribute of an XML element, a property after a dot. It is drawn as a [Type] is, unless it is
     * given a colour of its own.
     */
    Property,

    /**
     * The name of an element of a markup: `div` in `<div>`, with its brackets left to [Punctuation]. It is drawn as
     * a [Keyword] is, unless it is given a colour of its own.
     */
    Tag
}

/**
 * One coloured run of a text of code: the letters from [start] up to [end], and what they are.
 *
 * Its place counts the letters of the text it is given with: of the whole text for [codeLines], which then cuts a
 * run that goes over several lines into one for each, and of the line itself for a [CodeLine]. Where two runs lie
 * over the same letters the later one colours them. What reaches past the text's end is cut there, and a run that
 * holds nothing colours nothing.
 *
 * @property start The place of the run's first letter, counted from nought.
 * @property end The place after its last letter.
 * @property kind What the run is.
 */
@Immutable
public data class CodeToken(
    public val start: Int,
    public val end: Int,
    public val kind: CodeTokenKind
)

/**
 * What a mark on a line of code means: the role of the theme its band is drawn in, and its bar where the mark gives
 * the bar no tone of its own and shows one.
 *
 * A tint says nothing to someone who cannot see it. What a mark means stands in its message, as words.
 */
public enum class CodeTone {
    /** The brand's colour: the line someone was sent to, the one a step of a guide is about. */
    Primary,

    /** Something worth knowing that is neither good nor bad. */
    Info,

    /** Something that is well: a line that was added, a check that passed. */
    Success,

    /** Something to look at before it becomes a problem. */
    Warning,

    /** Something that is wrong: a finding, a failure, a line that was taken out. */
    Danger,

    /** Set apart without a judgement in it. */
    Neutral
}

/**
 * What is said about a line of code: a band behind the line in the soft fill of the [tone]'s role, a bar down its
 * left edge in the role's colour unless [showBar] is false, with a [gutter] a sign before its number, and with a
 * [message] the message under the line.
 *
 * ```
 * // The line someone was sent to:
 * CodeMark(CodeTone.Primary)
 * // A finding, with what reported it:
 * CodeMark(CodeTone.Danger, message = "This may be null here.", source = "kotlin:S2259")
 * // A changed line of a comparison, the one the screen is at, and one it is not at, on its band alone:
 * CodeMark(CodeTone.Warning, bar = CodeTone.Primary, gutter = "~")
 * CodeMark(CodeTone.Warning, gutter = "~", showBar = false)
 * ```
 *
 * @property tone What the mark means.
 * @property message What is written under the line, in the app's own words and in its reading direction. A screen
 *   reader comes to it after the line. Nothing by default: the band alone.
 * @property source What said so, at the message's end: a rule's name, a check's. It is written only with a message.
 * @property bar The tone the bar down the line's left edge is drawn in, where it is not the band's: the one line of
 *   several marked alike that the screen is at, as the difference a comparison shows. The [tone]'s by default.
 * @property gutter A sign of a character or two before the line's number, written in what the theme pairs with the
 *   band: `+`, `−` and `~` for a line a comparison added, took out and changed. The lines leave room for the widest
 *   sign once any line has one, so that they start under one another, and without numbers the sign stands alone
 *   before the code. A screen reader does not read it, as it does not read the numbers: what the line is stands in
 *   the [message], as words, or in the [description]. Nothing by default.
 * @property showBar Whether the line carries a bar at all: true by default. Without one the band alone marks it, and
 *   the bar of the one line a screen is at stands out among many lines marked alike. [bar] is not drawn either.
 * @property description What a screen reader is told of the line or the stretch, where nothing on the screen says it
 *   in words: `Changed`, for a line with a `~` before it and no message. It is never drawn. A code editor says it as
 *   the caret comes to the mark and with a line read apart from the field; a code block with the line. Nothing by
 *   default.
 * @property actions What can be done about what the mark says, one or two of them: a fix, the next problem. A code
 *   editor draws them as buttons under the message it shows, and Ctrl+. takes the focus to the first; a code block
 *   draws none. None by default.
 */
@Immutable
public data class CodeMark(
    public val tone: CodeTone,
    public val message: String? = null,
    public val source: String? = null,
    public val bar: CodeTone? = null,
    public val gutter: String? = null,
    public val showBar: Boolean = true,
    public val description: String? = null,
    public val actions: List<CodeMarkAction> = emptyList()
) {
    init {
        require(actions.size <= MOST_ACTIONS) {
            "A mark offers $MOST_ACTIONS actions at the most, under its message: ${actions.map { it.label }}"
        }
    }
}

/**
 * One line of a [PantrixCodeBlock]: what it says, how it is coloured, and what is said about it.
 *
 * What is said about a line is carried by the line and not kept beside the lines under its number: a number can name
 * a line the block does not have.
 *
 * @property text The line, without what ends it. A tab in it is laid out as wide as four spaces, wherever it stands in
 *   the line: write the room as spaces where columns are to line up after words of different lengths.
 * @property tokens The runs of [text] that have a colour, each placed by the letters of this line.
 * @property mark What is said about the line, or nothing.
 */
@Immutable
public data class CodeLine(
    public val text: String,
    public val tokens: List<CodeToken> = emptyList(),
    public val mark: CodeMark? = null
)

/**
 * The lines of [code], each with the runs of [tokens] that lie on it: what the [PantrixCodeBlock] that takes a text
 * is given, and where a screen starts that marks some of the lines itself.
 *
 * ```
 * val lines = remember(source) {
 *     codeLines(source, kotlinTokens(source)).mapIndexed { index, line ->
 *         if (index == failed) line.copy(mark = CodeMark(CodeTone.Danger, message = why)) else line
 *     }
 * }
 * PantrixCodeBlock(lines = lines, lineNumbers = true)
 * ```
 *
 * A line ends at a line feed, at a carriage return, or at the two together. The break that ends the text ends its
 * last line and starts no other: a file that ends as files do has no empty line after it. A text of nothing is one
 * empty line.
 *
 * @param code the text.
 * @param tokens the runs of [code] that have a colour, placed by the letters of the whole text. A run that goes over
 *   a line's end, as a comment of several lines does, is cut into one for each line.
 * @return the lines in the text's order, without what ends them.
 */
public fun codeLines(
    code: String,
    tokens: List<CodeToken> = emptyList()
): List<CodeLine> {
    val spans = code.lineSpans()
    val perLine = tokens.byLine(spans, code.length)
    return spans.mapIndexed { index, span ->
        CodeLine(text = code.substring(span.start, span.end), tokens = perLine[index].orEmpty())
    }
}

/** Where a line of a text stands in it: from [start] up to [end], without what ends the line. */
internal data class LineSpan(
    val start: Int,
    val end: Int
)

/** Where the lines of this text stand in it. The break that ends the text starts no line. */
internal fun String.lineSpans(): List<LineSpan> {
    val spans = mutableListOf<LineSpan>()
    var start = 0
    var at = 0
    while (at < length) {
        val char = this[at]
        if (char == '\n' || char == '\r') {
            spans += LineSpan(start, at)
            // A carriage return and the line feed after it are one break.
            if (char == '\r' && getOrNull(at + 1) == '\n') at++
            start = at + 1
        }
        at++
    }
    if (start < length || spans.isEmpty()) spans += LineSpan(start, length)
    return spans
}

/**
 * These runs, given by the letters of a whole text of [length], as the runs of each of its lines: for the line at a
 * place, the runs that lie on it, placed by its own letters, in the order they were given.
 */
private fun List<CodeToken>.byLine(
    spans: List<LineSpan>,
    length: Int
): Map<Int, List<CodeToken>> {
    val perLine = mutableMapOf<Int, MutableList<CodeToken>>()
    for (token in this) {
        val from = token.start.coerceIn(0, length)
        val to = token.end.coerceIn(from, length)
        var line = spans.lineAt(from)
        while (line < spans.size && spans[line].start < to) {
            val span = spans[line]
            val start = maxOf(from, span.start)
            val end = minOf(to, span.end)
            if (start < end) {
                val own = CodeToken(start - span.start, end - span.start, token.kind)
                perLine.getOrPut(line) { mutableListOf() } += own
            }
            line++
        }
    }
    return perLine
}

/** The place of the line that the letter at [offset] is on: the last line that starts at or before it. */
private fun List<LineSpan>.lineAt(offset: Int): Int {
    var low = 0
    var high = lastIndex
    while (low < high) {
        val middle = (low + high + 1) / 2
        if (this[middle].start <= offset) low = middle else high = middle - 1
    }
    return low
}

/**
 * What can be done about what a [CodeMark] says: a button under its message, named by [label], that runs [onClick].
 *
 * @property label What the action does, in a few words: `Add the comma`.
 * @property onClick What the action does. The editor gives the focus back to its text after it.
 */
@Immutable
public class CodeMarkAction(
    public val label: String,
    public val onClick: () -> Unit
) {
    override fun equals(other: Any?): Boolean =
        this === other || (other is CodeMarkAction && label == other.label && onClick == other.onClick)

    override fun hashCode(): Int = 31 * label.hashCode() + onClick.hashCode()

    override fun toString(): String = "CodeMarkAction(label=$label)"
}

/** The most actions a mark offers. */
private const val MOST_ACTIONS = 2

/** The role of the theme this tone is drawn in. */
internal fun CodeTone.of(theme: PantrixColors): PantrixColor = when (this) {
    CodeTone.Primary -> theme.primary
    CodeTone.Info -> theme.info
    CodeTone.Success -> theme.success
    CodeTone.Warning -> theme.warning
    CodeTone.Danger -> theme.danger
    CodeTone.Neutral -> theme.neutral
}

/**
 * The icon before a message of this tone, as an alert of the same tone has it: none for the brand's tone and for
 * the one without a judgement, which say nothing an icon could.
 */
internal fun CodeTone.icon(): ImageVector? = when (this) {
    CodeTone.Info -> PantrixIcons.Info
    CodeTone.Success -> PantrixIcons.Success
    CodeTone.Warning -> PantrixIcons.Warning
    CodeTone.Danger -> PantrixIcons.Error
    CodeTone.Primary, CodeTone.Neutral -> null
}

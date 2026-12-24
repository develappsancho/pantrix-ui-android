package com.pantrixui.android.components.data.codeblock

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.data.common.COPY_INSET
import com.pantrixui.android.components.data.common.COPY_ROOM
import com.pantrixui.android.components.data.common.CopyButton
import com.pantrixui.android.components.data.common.CopyColors
import com.pantrixui.android.components.data.common.CopyLook
import com.pantrixui.android.components.data.common.digitsWidth
import com.pantrixui.android.components.data.common.forLines
import com.pantrixui.android.components.data.common.rememberTabRoom
import com.pantrixui.android.components.data.common.signsWidth
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.style.toShape

/**
 * Code set out to be read: in the theme's code type, a line to a line, each run of it in the colour of what it is,
 * and ready to be copied.
 *
 * The block does not know the language it shows. What colours the code are the [tokens] its caller gives: the runs
 * of the text and what each is, as whatever read the code found them. Code given none is written in one colour.
 *
 * A header stands over the code while there is something to say in it: a [title], which is a file's name most
 * often, the [language], an [icon], what the screen puts in [trailing]. The button that copies stands at its end;
 * a block that has nothing else to put there has no header, and the button stands in a strip of its own over the
 * code. That button copies all of the code, whatever part of it is on the screen, and shows a tick for a moment
 * after. What is on the screen can be selected too, and copied a part at a time.
 *
 * A line too long for the block is not broken: the code scrolls sideways, under line numbers that stay where they
 * are. A line of code broken where the room ends loses what its indent says. With [softWrap] a line goes on under
 * itself all the same, for a narrow screen where the words matter more than the columns.
 *
 * The block fills the width it is given. Given a height, it scrolls inside it under a header that stays, and only
 * the lines on the screen are built. With no height, in a page that scrolls, it is as tall as its lines where it has
 * no more than three hundred; longer code is no taller there than the window, and scrolls in it. Where it scrolls, a
 * bar at its edge shows how far, and a mouse can drag it.
 *
 * A screen reader reads the code a line at a time, and passes the line numbers.
 *
 * Code is written from left to right in every language, and so are its lines here. The header is laid out as the
 * app is.
 *
 * ```
 * PantrixCodeBlock(code = snippet, language = "Kotlin", tagKey = "usage")
 * ```
 *
 * @param code the code. Its lines end at a line feed, at a carriage return, or at the two together, and the break
 *   that ends the text starts no line.
 * @param modifier the block's modifier. A height given here is the room the code scrolls in.
 * @param tokens the runs of [code] that have a colour, placed by the letters of the whole text. None by default.
 * @param title what the header says first: a file's name, or what the code is. A title too long for the header is
 *   cut short.
 * @param language the language's name, written after the title in the header, as it is to be read: `Kotlin`, `TS`.
 *   The block keeps no list of languages.
 * @param icon an icon before the title.
 * @param lineNumbers whether each line carries its number before the code.
 * @param firstLineNumber the number of the first line. A part taken out of a file starts where it started there.
 * @param softWrap whether a line too long for the block goes on under itself. By default no line does, and the code
 *   scrolls sideways.
 * @param selectable whether the code can be selected, by a pointer drawn over it or a finger held on it, and copied
 *   by the system's own means. What is copied so is what the lines on the screen show, without their numbers and
 *   without what is said about them. Code that scrolls in its own height has built the lines on its screen and no
 *   others, and "select all" there selects those. The button copies all of it.
 * @param copyable whether the block has the button that copies the code.
 * @param onCopy called after that button was pressed, with whether the code got to the clipboard: a screen that
 *   says so in its own way listens here. The button itself shows a tick for a moment and tells a screen reader,
 *   unless the system shows every copy itself (`PantrixClipboard.traits`): there nothing more is needed.
 * @param trailing what the screen puts at the header's end, before the button that copies: a count, a button of
 *   its own. It is drawn in the block's text colour.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets
 *   change.
 * @param colors this block's own colours, where they are not the theme's: the ones set here, with the theme's for
 *   the rest.
 * @param leading what the screen puts at the header's start, before the icon and the title, written in the header's
 *   colour: the tabs of one file in two forms, as a page of documentation shows a setup for two repositories.
 * @param textStyle what the code is set in: the theme's `code` where it is not given, a smaller one on a phone's page.
 * @param tagKey the block's automation key: the block is `CodeBlock_<tagKey>`, a line of it
 *   `CodeBlock_<tagKey>.Line_<number>`, the message under a line `CodeBlock_<tagKey>.Note_<number>`, and the button
 *   that copies `CodeBlock_<tagKey>.Button_copy`. A press on that button is reported as a `CodeBlock` `copy` event
 *   with whether the code got there. Nothing of the code is reported.
 */
@PantrixComponent(
    name = "CodeBlock",
    category = "data",
    description = "Code set out to be read: coloured by the tokens its caller gives, with line numbers that stay " +
        "while it scrolls sideways, marks on its lines, a header and a button that copies.",
    keywords = ["snippet", "syntax highlighting", "source code", "pre", "copy code", "monospace"]
)
@PantrixExample(
    title = "A snippet, coloured by the app's own reader of the language",
    code = """
PantrixCodeBlock(
    code = snippet,
    tokens = remember(snippet) { kotlinTokens(snippet) },
    language = "Kotlin",
    tagKey = "usage"
)
"""
)
@PantrixExample(
    title = "A file in a room of its own, with its lines numbered",
    code = """
PantrixCodeBlock(
    code = file.text,
    modifier = Modifier.height(320.dp),
    title = file.name,
    lineNumbers = true,
    tagKey = "source"
)
"""
)
@PantrixExample(
    title = "A finding on the line it is about",
    code = """
val lines = remember(source, finding) {
    codeLines(source).mapIndexed { index, line ->
        if (index == finding.line) {
            line.copy(mark = CodeMark(CodeTone.Danger, message = finding.message, source = finding.rule))
        } else {
            line
        }
    }
}
PantrixCodeBlock(lines = lines, title = "AuthRepository.kt", lineNumbers = true, tagKey = "review")
"""
)
@Composable
public fun PantrixCodeBlock(
    code: String,
    modifier: Modifier = Modifier,
    tokens: List<CodeToken> = emptyList(),
    title: String? = null,
    language: String? = null,
    icon: ImageVector? = null,
    lineNumbers: Boolean = false,
    firstLineNumber: Int = 1,
    softWrap: Boolean = false,
    selectable: Boolean = true,
    copyable: Boolean = true,
    onCopy: ((copied: Boolean) -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    style: CodeBlockStyle? = null,
    colors: CodeBlockColors? = null,
    leading: (@Composable RowScope.() -> Unit)? = null,
    textStyle: TextStyle? = null,
    tagKey: String? = null
) {
    val lines = remember(code, tokens) { codeLines(code, tokens) }
    CodeBlockBody(
        lines = lines,
        header = CodeHeader(title, language, icon, trailing, copyable, onCopy, leading),
        options = CodeOptions(lineNumbers, firstLineNumber, softWrap, selectable, textStyle),
        modifier = modifier,
        style = style,
        colors = colors,
        tagKey = tagKey
    )
}

/**
 * [PantrixCodeBlock] given its lines one by one, each with what is said about it: a band behind a line that is to
 * be looked at, the lines that were added and taken out, a finding with its message under the line it is about.
 *
 * [codeLines] makes the lines of a text, to be marked from there.
 *
 * ```
 * val lines = remember(source, finding) {
 *     codeLines(source).mapIndexed { index, line ->
 *         if (index == finding.line) line.copy(mark = CodeMark(CodeTone.Danger, message = finding.message)) else line
 *     }
 * }
 * PantrixCodeBlock(lines = lines, title = "AuthRepository.kt", lineNumbers = true, tagKey = "review")
 * ```
 *
 * A line with a mark is drawn on the soft fill of its tone's role, and written in the one colour the theme pairs
 * with that fill; a bar in the role's colour runs down its left edge. A mark's message stands under its line, after
 * the tone's icon, in the app's own reading direction, and does not scroll sideways with the code.
 *
 * @param lines the lines, in their order. The button copies their texts, a line to a line.
 * @param modifier the block's modifier. A height given here is the room the code scrolls in.
 * @param title what the header says first: a file's name, or what the code is.
 * @param language the language's name, written after the title in the header, as it is to be read.
 * @param icon an icon before the title.
 * @param lineNumbers whether each line carries its number before the code.
 * @param firstLineNumber the number of the first line. A part taken out of a file starts where it started there.
 * @param softWrap whether a line too long for the block goes on under itself.
 * @param selectable whether the code can be selected and copied by the system's own means.
 * @param copyable whether the block has the button that copies the code.
 * @param onCopy called after that button was pressed, with whether the code got to the clipboard.
 * @param trailing what the screen puts at the header's end, before the button that copies.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets
 *   change.
 * @param colors this block's own colours, where they are not the theme's: the ones set here, with the theme's for
 *   the rest.
 * @param leading what the screen puts at the header's start, before the icon and the title: the tabs of a file in
 *   two forms, written in the header's colour.
 * @param textStyle what the code is set in: the theme's `code` where it is not given.
 * @param tagKey the block's automation key, as the other overload has it.
 */
@Composable
public fun PantrixCodeBlock(
    lines: List<CodeLine>,
    modifier: Modifier = Modifier,
    title: String? = null,
    language: String? = null,
    icon: ImageVector? = null,
    lineNumbers: Boolean = false,
    firstLineNumber: Int = 1,
    softWrap: Boolean = false,
    selectable: Boolean = true,
    copyable: Boolean = true,
    onCopy: ((copied: Boolean) -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    style: CodeBlockStyle? = null,
    colors: CodeBlockColors? = null,
    leading: (@Composable RowScope.() -> Unit)? = null,
    textStyle: TextStyle? = null,
    tagKey: String? = null
) {
    CodeBlockBody(
        lines = lines,
        header = CodeHeader(title, language, icon, trailing, copyable, onCopy, leading),
        options = CodeOptions(lineNumbers, firstLineNumber, softWrap, selectable, textStyle),
        modifier = modifier,
        style = style,
        colors = colors,
        tagKey = tagKey
    )
}

/**
 * What stands in a block's header.
 *
 * @property onCopy Told whether the code got to the clipboard, after the button that copies was pressed.
 */
@Immutable
internal class CodeHeader(
    val title: String?,
    val language: String?,
    val icon: ImageVector?,
    val trailing: (@Composable () -> Unit)?,
    val copyable: Boolean,
    val onCopy: ((Boolean) -> Unit)?,
    val leading: (@Composable RowScope.() -> Unit)? = null
) {
    /**
     * Whether there is something to say in the header: its title, the language, an icon, what the screen put at
     * either end. A block with none of them has no header, and its button stands in a strip of its own.
     */
    val titled: Boolean
        get() = title != null || language != null || icon != null || trailing != null || leading != null

    /** Whether something stands over the lines: a header, or the button's strip. */
    val shown: Boolean get() = titled || copyable
}

/** How a block was asked to set out its lines. */
@Immutable
internal class CodeOptions(
    val lineNumbers: Boolean,
    val firstLineNumber: Int,
    val softWrap: Boolean,
    val selectable: Boolean,
    val textStyle: TextStyle? = null
)

/** The block itself: its fill and its edge, its header, and its lines. */
@Composable
private fun CodeBlockBody(
    lines: List<CodeLine>,
    header: CodeHeader,
    options: CodeOptions,
    modifier: Modifier,
    style: CodeBlockStyle?,
    colors: CodeBlockColors?,
    tagKey: String?
) {
    val resolved = PantrixTheme.style(CodeBlockStyle, style)
    val paint = colors.orTheme()
    val tag = rememberPantrixTestTag("CodeBlock", tagKey = tagKey)
    val last = options.firstLineNumber + lines.size - 1
    val signs = remember(lines) { lines.mapNotNullTo(mutableSetOf()) { it.mark?.gutter } }
    val look = rememberLook(resolved, paint, tag, tagKey, options, last, signs)
    val edge = resolved.shape.toShape()
    val shown by rememberUpdatedState(lines)
    // The direction the app is written in, for what is the app's own words: the header, a message under a line.
    val reading = LocalLayoutDirection.current
    Column(
        modifier = modifier
            .pantrixTestTag(tag)
            .checkContrast("CodeBlock") {
                val inks = listOf(
                    "text" to paint.text,
                    "comment" to paint.comment,
                    "keyword" to paint.keyword,
                    "type" to paint.type,
                    "string" to paint.string,
                    "number" to paint.number,
                    "punctuation" to paint.punctuation,
                    "annotation" to paint.annotation,
                    "lineNumber" to paint.lineNumber,
                    "property" to paint.property,
                    "tag" to paint.tag
                )
                inks.map { (name, ink) -> ContrastPair("$name on container", ink, paint.container, ContrastNeed.Text) }
            }
            .clip(edge)
            .background(paint.container)
            // A border of no width is drawn a hairline wide.
            .thenIf(resolved.borderWidth > 0.dp) { border(resolved.borderWidth, paint.border, edge) }
            .padding(resolved.borderWidth)
            .semantics { isTraversalGroup = true }
    ) {
        if (header.shown) HeaderRow(header, look, text = { shown.joinToString(separator = "\n") { it.text } })
        // A line of no height is nothing: a block without an edge, or told no line, has no line under its header.
        val headerLine = resolved.headerLineWidth.takeOrElse { resolved.borderWidth }
        if (header.titled) Box(Modifier.fillMaxWidth().height(headerLine).background(paint.border))
        // The strip of a button that stands alone is the room over the first line.
        val over = if (header.shown && !header.titled) 0.dp else resolved.verticalPadding
        // Code is written from left to right in every language.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            CodeLines(lines, look, options.selectable, reading, over)
        }
    }
}

/**
 * What the lines of a block whose last line is numbered [last] are drawn with, kept while nothing of it changes.
 *
 * @param signs the signs the marks of the lines put before their numbers.
 */
@Composable
private fun rememberLook(
    style: CodeBlockStyle,
    paint: CodeBlockPaint,
    tag: String?,
    tagKey: String?,
    options: CodeOptions,
    last: Int,
    signs: Set<String>
): CodeLook {
    val code = options.textStyle ?: PantrixTheme.typography.code
    val type = remember(code) { code.forLines() }
    val digits = digitsWidth(last, type, options.lineNumbers)
    val signed = signsWidth(signs, type)
    val tabs = rememberTabRoom(type)
    val first = options.firstLineNumber
    return remember(style, paint, type, tag, tagKey, options.softWrap, digits, first, tabs, signed) {
        CodeLook(style, paint, type, tag, tagKey, options.softWrap, digits, first, tabs, signed)
    }
}

/**
 * The header of a block: what the screen put at its start, its icon, its title and the language, and at its end what
 * the screen put there and the button that copies. It is laid out as the app is, and is as tall as the tallest thing
 * in it.
 *
 * A block with nothing to say there has no header: its button stands alone at the end of a strip that is no taller
 * than the button and what is between it and the block's edge.
 *
 * @param text what the button copies, asked for at the press.
 */
@Composable
private fun HeaderRow(
    header: CodeHeader,
    look: CodeLook,
    text: () -> String
) {
    val style = look.style
    val paint = look.paint
    val headerSide = style.headerHorizontalPadding.takeOrElse { style.horizontalPadding }
    Row(
        modifier = Modifier
            .heightIn(min = if (header.titled) style.headerHeight else COPY_ROOM)
            // The button stands as far from the block's end as from its top.
            .padding(
                start = headerSide,
                top = if (header.titled) 0.dp else COPY_INSET,
                end = if (header.copyable) COPY_INSET else headerSide
            ),
        horizontalArrangement = Arrangement.spacedBy(HEADER_GAP),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(HEADER_GAP),
            verticalAlignment = Alignment.CenterVertically
        ) {
            header.leading?.let { leading ->
                CompositionLocalProvider(LocalPantrixContentColor provides paint.text) { leading() }
            }
            header.icon?.let { icon ->
                PantrixIcon(
                    imageVector = icon,
                    contentDescription = null,
                    size = style.iconSize.toDp(),
                    tint = paint.lineNumber
                )
            }
            header.title?.let { title ->
                PantrixText(
                    text = title,
                    modifier = Modifier.weight(1f, fill = false),
                    style = PantrixTheme.typography.label,
                    color = paint.text,
                    maxLines = 1
                )
            }
            header.language?.let { language ->
                PantrixText(
                    text = language,
                    style = PantrixTheme.typography.caption,
                    color = paint.lineNumber,
                    maxLines = 1
                )
            }
        }
        header.trailing?.let { trailing ->
            CompositionLocalProvider(LocalPantrixContentColor provides paint.text) { trailing() }
        }
        if (header.copyable) CopyButton(text = text, look = copyLook(header, look), onCopy = header.onCopy)
    }
}

/**
 * What the button that copies the code is: drawn on the block's own fill, in the colours of the header, and named
 * on a clipboard by the block's title, or by its language where it has no title.
 */
@Composable
private fun copyLook(
    header: CodeHeader,
    look: CodeLook
): CopyLook {
    val paint = look.paint
    val label = header.title ?: header.language ?: CLIP_LABEL
    val iconSize = look.style.iconSize.toDp()
    return remember(look, label, iconSize) {
        val colors = CopyColors(paint.container, ink = paint.text, mark = paint.lineNumber, ring = paint.ring)
        CopyLook("CodeBlock", label, look.tag, look.tagKey, colors, iconSize = iconSize)
    }
}

/** Between the things in the header. */
private val HEADER_GAP = 8.dp

/**
 * What copied code is called on a clipboard that names what it holds, where the block has neither a title nor a
 * language to call it by.
 */
private const val CLIP_LABEL = "Code"

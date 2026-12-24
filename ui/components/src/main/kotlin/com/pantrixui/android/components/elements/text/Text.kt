package com.pantrixui.android.components.elements.text

import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.typography.LocalPantrixTextStyle

/**
 * What a piece of text *is*, which decides how a screen reader treats it.
 *
 * A visual style is not a substitute: text styled like a heading but not marked as one is
 * invisible to the heading-navigation every screen reader user relies on to skim a page.
 */
public sealed interface TextRole {
    /** Ordinary prose. */
    public data object Paragraph : TextRole

    /**
     * A heading at [level] (1 = page title). Enables heading navigation.
     *
     * @property level The heading's depth: 1 for the page's title, 2 for its sections, and so on down. It is for
     *   whoever reads the code: Compose tells a screen reader that a text is a heading and has no word for its depth,
     *   so no reader hears it.
     */
    public data class Heading(val level: Int) : TextRole

    /** Names a control or a value. */
    public data object Label : TextRole

    /**
     * Purely visual — hidden from assistive technology.
     *
     * For text already announced by something else: the letter inside an avatar whose
     * content description is the person's full name. Its words are left out of the semantics
     * tree, so a parent heard as one does not read them with its own: a test finds it by its tag.
     */
    public data object Decorative : TextRole
}

/**
 * Text in the theme's type. [style] is the base text unless given, `LocalPantrixTextStyle`: the label role, or what a
 * part of the screen around it provides. [role] tells a screen reader what the text is: a heading, a label,
 * decoration. [selectable] lets the user select and copy it.
 *
 * The colour is [color], or else the style's, or else the theme's `textPrimary`: on the theme's own grounds, the page,
 * a surface and a card, a text is drawn in the primary text colour. Only a fill says otherwise: on a solid button, a
 * card filled with a role's colour or anything else that gives its content a colour, a text takes that colour, which
 * is the one that reads there.
 *
 * The text is set in the size its style says, and what does not fit is cut as [overflow] says. A text that is to get
 * smaller to fit its room is [com.pantrixui.android.components.elements.autotext.PantrixAutoText].
 *
 * @param text the text.
 * @param modifier the text's modifier.
 * @param style the base text: `LocalPantrixTextStyle` unless given, the label role or what a part of the screen around
 *   it provides.
 * @param color the text's colour, or else the style's, or else the theme's `textPrimary`; on a fill, the colour written
 *   there.
 * @param textAlign how the lines are aligned in the text's width.
 * @param maxLines the most lines the text takes; what goes past them is cut as [overflow] says.
 * @param minLines the least lines the text is tall.
 * @param overflow how a text longer than [maxLines] is cut: with an ellipsis at its end unless told. A text of one line
 *   can be cut in its middle, `TextOverflow.MiddleEllipsis`, so that a file's name keeps its extension, or at its
 *   start, `TextOverflow.StartEllipsis`, so that a path keeps the folder it ends in. A screen reader hears the whole
 *   text.
 * @param softWrap whether the text wraps where its width ends.
 * @param role what the text is, for a screen reader: prose, a heading, a label or decoration.
 * @param selectable whether the user can select the text and copy it.
 * @param onTextLayout called with the text as it is laid out.
 * @param tagKey the text's automation key: the text is `Text_<tagKey>`. Without one it has no tag.
 */
@PantrixComponent(
    name = "Text",
    category = "elements",
    description = "Text in one of the theme's type roles, which a screen reader hears as prose, a heading, a label " +
        "or not at all.",
    keywords = ["label", "paragraph", "heading", "typography", "caption", "body text"]
)
@PantrixExample(
    title = "Section heading",
    code = """
PantrixText(
    text = stringResource(R.string.account),
    style = PantrixTheme.typography.headline,
    role = TextRole.Heading(level = 2)
)
"""
)
@PantrixExample(
    title = "Muted supporting text",
    code = """
PantrixText(
    text = stringResource(R.string.sync_hint),
    style = PantrixTheme.typography.footnote,
    color = PantrixTheme.colors.textSecondary
)
"""
)
@PantrixExample(
    title = "A file's name that keeps its extension where it does not fit",
    code = """
PantrixText(text = file.name, maxLines = 1, overflow = TextOverflow.MiddleEllipsis)
"""
)
@Composable
public fun PantrixText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalPantrixTextStyle.current,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    softWrap: Boolean = true,
    role: TextRole = TextRole.Paragraph,
    selectable: Boolean = false,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    tagKey: String? = null
) {
    SizedText(
        text = text,
        autoSize = null,
        modifier = modifier,
        style = style,
        color = color,
        textAlign = textAlign,
        maxLines = maxLines,
        minLines = minLines,
        overflow = overflow,
        softWrap = softWrap,
        role = role,
        selectable = selectable,
        onTextLayout = onTextLayout,
        tagKey = tagKey
    )
}

/**
 * [PantrixText] for an [AnnotatedString], with its spans and links, and [inlineContent] for the placeholders it
 * names.
 *
 * @param text the text, with its spans and links.
 * @param modifier the text's modifier.
 * @param style the base text: `LocalPantrixTextStyle` unless given, the label role or what a part of the screen around
 *   it provides.
 * @param color the text's colour, or else the style's, or else the theme's `textPrimary`; on a fill, the colour written
 *   there.
 * @param textAlign how the lines are aligned in the text's width.
 * @param maxLines the most lines the text takes; what goes past them is cut as [overflow] says.
 * @param minLines the least lines the text is tall.
 * @param overflow how a text longer than [maxLines] is cut: with an ellipsis unless told.
 * @param softWrap whether the text wraps where its width ends.
 * @param role what the text is, for a screen reader: prose, a heading, a label or decoration.
 * @param selectable whether the user can select the text and copy it.
 * @param inlineContent what stands in each placeholder [text] names, by its id.
 * @param onTextLayout called with the text as it is laid out.
 * @param tagKey the text's automation key: the text is `Text_<tagKey>`. Without one it has no tag.
 */
@Composable
public fun PantrixText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalPantrixTextStyle.current,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    softWrap: Boolean = true,
    role: TextRole = TextRole.Paragraph,
    selectable: Boolean = false,
    inlineContent: Map<String, InlineTextContent> = emptyMap(),
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    tagKey: String? = null
) {
    SizedText(
        text = text,
        autoSize = null,
        modifier = modifier,
        style = style,
        color = color,
        textAlign = textAlign,
        maxLines = maxLines,
        minLines = minLines,
        overflow = overflow,
        softWrap = softWrap,
        role = role,
        selectable = selectable,
        inlineContent = inlineContent,
        onTextLayout = onTextLayout,
        tagKey = tagKey
    )
}

/**
 * [PantrixText] with a rule for the size it is set in: what [PantrixText] itself is drawn by, with no rule, and what
 * a text that shrinks to fit is drawn by, with its own.
 *
 * It is not public. A text that shrinks is a component of its own,
 * [com.pantrixui.android.components.elements.autotext.PantrixAutoText], whose rule fits a width, a height and a number
 * of lines at once, and keeps its cut where the smallest size still does not fit.
 *
 * @param autoSize finds the size the text is set in while it is laid out, or null for the size its style says.
 */
@Composable
internal fun SizedText(
    text: String,
    autoSize: TextAutoSize?,
    modifier: Modifier = Modifier,
    style: TextStyle,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    softWrap: Boolean = true,
    role: TextRole = TextRole.Paragraph,
    selectable: Boolean = false,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    tagKey: String? = null
) {
    val merged = resolveTextStyle(style, color, textAlign)
    val tag = rememberTextTag(tagKey)

    SelectableIf(selectable) {
        BasicText(
            text = text,
            modifier = modifier.textSemantics(tag, role),
            style = merged,
            onTextLayout = onTextLayout,
            overflow = overflow,
            softWrap = softWrap,
            maxLines = maxLines,
            minLines = minLines,
            autoSize = autoSize
        )
    }
}

/** [SizedText] for an [AnnotatedString], with its spans and links. */
@Composable
internal fun SizedText(
    text: AnnotatedString,
    autoSize: TextAutoSize?,
    modifier: Modifier = Modifier,
    style: TextStyle,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    softWrap: Boolean = true,
    role: TextRole = TextRole.Paragraph,
    selectable: Boolean = false,
    inlineContent: Map<String, InlineTextContent> = emptyMap(),
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    tagKey: String? = null
) {
    val merged = resolveTextStyle(style, color, textAlign)
    val tag = rememberTextTag(tagKey)

    SelectableIf(selectable) {
        BasicText(
            text = text,
            modifier = modifier.textSemantics(tag, role),
            style = merged,
            onTextLayout = onTextLayout,
            overflow = overflow,
            softWrap = softWrap,
            maxLines = maxLines,
            minLines = minLines,
            autoSize = autoSize,
            inlineContent = inlineContent
        )
    }
}

/**
 * The theme's look for a link inside a text of an app's own: its colour, its underline, and the tints under a pointer,
 * a press and the keyboard's focus, as [com.pantrixui.android.components.elements.link.PantrixLink] is drawn.
 *
 * ```
 * val styles = pantrixTextLinkStyles()
 * PantrixText(
 *     buildAnnotatedString {
 *         append(stringResource(R.string.agree_to))
 *         withLink(LinkAnnotation.Url(termsUrl, styles)) { append(stringResource(R.string.terms)) }
 *     }
 * )
 * ```
 *
 * It is underlined, not only coloured, and always: a link told apart from its sentence by colour alone fails WCAG 1.4.1
 * for anyone who cannot distinguish the two colours, and a finger has no pointer to underline it under.
 *
 * @param color the link's colour, and the tint under the keyboard's focus and a press: the theme's `primary` where it
 *   is not given.
 */
@Composable
@ReadOnlyComposable
public fun pantrixTextLinkStyles(color: Color = Color.Unspecified): TextLinkStyles {
    val colors = PantrixTheme.colors
    val link = color.takeOrElse { colors.primary.color }
    val underline = TextDecoration.Underline
    return TextLinkStyles(
        style = SpanStyle(color = link, textDecoration = underline),
        focusedStyle = SpanStyle(
            background = focusRingWhereItStands().copy(alpha = LINK_HIGHLIGHT_ALPHA),
            textDecoration = underline
        ),
        hoveredStyle = SpanStyle(background = link.copy(alpha = LINK_HIGHLIGHT_ALPHA), textDecoration = underline),
        pressedStyle = SpanStyle(background = link.copy(alpha = LINK_PRESSED_ALPHA), textDecoration = underline)
    )
}

@Composable
@ReadOnlyComposable
private fun resolveTextStyle(
    style: TextStyle,
    color: Color,
    textAlign: TextAlign?
): TextStyle {
    // A text is `textPrimary`. The content colour stands before it for a text on a fill, where the primary text
    // colour would not read: the theme's own grounds give none, so on a page, a surface and a card nothing does.
    val resolvedColor = color
        .takeOrElse { style.color }
        .takeOrElse { LocalPantrixContentColor.current }
        .takeOrElse { PantrixTheme.colors.textPrimary }

    return style.merge(
        color = resolvedColor,
        textAlign = textAlign ?: TextAlign.Unspecified,
        textDirection = style.textDirection.saidFor(LocalLayoutDirection.current)
    )
}

/**
 * The direction a paragraph is written in, said outright for the direction its layout is read in. It is what Compose
 * makes of a direction left unsaid when it lays a text out, so that nothing is drawn another way for it.
 *
 * It is said here so that a turn of the reading direction is a change of the text's style, which lays the text out
 * again. Left to Compose it does not always: its cache of a plain text (`ParagraphLayoutCache`, foundation 1.12.1)
 * takes the new direction when something around the text asks how wide it would be, as a `FlowRow` asks its
 * children, and the layout that follows finds nothing changed and keeps the paragraph it had. The text then stays
 * written from the side it was read from before, until something else lays it out.
 */
private fun TextDirection.saidFor(layout: LayoutDirection): TextDirection {
    val fromTheRight = layout == LayoutDirection.Rtl
    return when (this) {
        TextDirection.Unspecified -> if (fromTheRight) TextDirection.Rtl else TextDirection.Ltr
        TextDirection.Content -> if (fromTheRight) TextDirection.ContentOrRtl else TextDirection.ContentOrLtr
        else -> this
    }
}

/**
 * Text is not tagged unless given a key: tagging every label would double the semantics tree for
 * nodes no test binds to.
 */
@Composable
private fun rememberTextTag(tagKey: String?): String? {
    return if (tagKey != null) rememberPantrixTestTag(component = "Text", tagKey = tagKey) else null
}

/**
 * What the text is to a screen reader. A decorative text is cleared as well as hidden: its words stay in the tree of a
 * hidden node, and a parent that is heard as one, such as a row pressed as a whole, reads them with its own all the
 * same in the tree Compose merges.
 */
private fun Modifier.textSemantics(
    tag: String?,
    role: TextRole
): Modifier {
    val tagged = pantrixTestTag(tag)
    return if (role is TextRole.Decorative) {
        tagged.clearAndSetSemantics { hideFromAccessibility() }
    } else {
        tagged.semantics { if (role is TextRole.Heading) heading() }
    }
}

private const val LINK_HIGHLIGHT_ALPHA = 0.12f
private const val LINK_PRESSED_ALPHA = 0.2f

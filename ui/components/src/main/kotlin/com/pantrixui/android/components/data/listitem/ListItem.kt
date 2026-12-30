package com.pantrixui.android.components.data.listitem

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.offset
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.divider.DefaultThickness
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.selection.ControlPosition
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.style.toShape
import com.pantrixui.android.foundation.token.typography.TypeRole
import com.pantrixui.android.foundation.token.typography.get

/** The line a [PantrixListItem] draws under itself, which parts it from the row under it. */
public enum class ListItemDivider {
    /** No line: the rows are parted by their room, or by what the list draws between them. */
    None,

    /** A line under the whole row, from one side to the other. */
    Full,

    /**
     * A line under the row from where its text starts, past what leads it: the rows' avatars or icons stand in an
     * unbroken column.
     */
    Inset
}

/**
 * A row of a list: a title, with what leads it, what ends it and a line or two under it, as a list of messages, of
 * settings or of results has.
 *
 * See the overload that takes an [AnnotatedString] title for everything the row does: this one writes [headline] as it
 * is.
 *
 * @param headline what the row is, in a few words: its name for a screen reader.
 * @param modifier the row's modifier. The row is as wide as it is given, and at least as tall as its style's height
 *   for the lines it has.
 * @param supportingText a line or two under the title, in a smaller and quieter type: what the row says more.
 * @param overline a short line over the title, in the theme's caption: a category, a date.
 * @param trailingText a short text at the end of the title's line, on its baseline, in [trailingTextStyle]: a time,
 *   a count, a setting's value.
 * @param leading what leads the row: an icon, an avatar, a picture. It is given the row's quiet colour.
 * @param trailing what ends the row: a badge, a button, a switch. It is given the row's quiet colour.
 * @param chevron whether a chevron ends the row, after [trailing], for a row that leads on to another screen.
 * @param onClick what a press on the row does. Null makes it a row that is read and not pressed.
 * @param selected whether the row is the one chosen, as the message shown beside a list is.
 * @param enabled whether the row can be pressed. One that cannot is written in the disabled colour.
 * @param divider the line the row draws under itself.
 * @param supportingMaxLines how many lines [supportingText] runs to before it is cut.
 * @param style this call's own style: over every enclosing one and under the density.
 * @param colors this row's own colours, where they are not the theme's.
 * @param headlineStyle the type the title is set in: the style's `headlineRole` unless given.
 * @param supportingTextStyle the type the supporting text is set in: the style's `supportingRole` unless given.
 * @param trailingTextStyle the type [trailingText] is set in: [supportingTextStyle] unless given, as a time beside a
 *   message's title is written in the message's own small type.
 * @param size how tall the row is at the least: a step of the style's family, Material 3's own row unless told; a row
 *   of two or three lines is the step's own taller one.
 * @param headlineMaxLines how many lines the title runs to before it is cut with an ellipsis: as many as it needs
 *   unless told, and one for a row that stands as tall as the rows beside it whatever its title.
 * @param supportingLeading what stands before [supportingText] on its line: a tag, a small icon, a dot. It is given
 *   the row's quiet colour and stands in the middle of the text's first line, and where the two have no room it is the
 *   text that is cut.
 * @param tagKey the row's automation key: the row is `ListItem_<tagKey>`.
 */
@PantrixComponent(
    name = "ListItem",
    category = "data",
    description = "A row of a list: a title with an overline, a supporting text and a trailing text, what leads " +
        "and ends it, a chevron, a press, a selected state and a line under it, at Material 3's list heights.",
    keywords = ["list row", "list tile", "table view cell", "settings row", "inbox row", "two line list", "cell"]
)
@PantrixExample(
    title = "An inbox: who wrote, when and about what",
    code = """
LazyColumn {
    items(messages, key = { it.id }) { message ->
        PantrixListItem(
            headline = message.from,
            supportingText = message.subject,
            trailingText = message.time,
            leading = { PantrixAvatar(contentDescription = null, initials = message.initials) },
            selected = message.id == open,
            onClick = { open = message.id },
            divider = ListItemDivider.Inset,
            tagKey = "message_" + message.id
        )
    }
}
"""
)
@PantrixExample(
    title = "Settings that lead on",
    code = """
PantrixListItem(
    headline = stringResource(R.string.downloads),
    trailingText = stringResource(R.string.wifi_only),
    leading = { PantrixIcon(PantrixIcons.Download, contentDescription = null) },
    chevron = true,
    onClick = { navigate(Screen.Downloads) },
    tagKey = "downloads"
)
"""
)
@PantrixExample(
    title = "Three lines, read and not pressed",
    code = """
PantrixListItem(
    headline = order.title,
    overline = order.date,
    supportingText = order.summary,
    trailing = { PantrixTag(text = order.status) },
    tagKey = "order_" + order.id
)
"""
)
@Composable
public fun PantrixListItem(
    headline: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    overline: String? = null,
    trailingText: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    chevron: Boolean = false,
    onClick: (() -> Unit)? = null,
    selected: Boolean = false,
    enabled: Boolean = true,
    divider: ListItemDivider = ListItemDivider.None,
    supportingMaxLines: Int = 2,
    style: ListItemStyle? = null,
    colors: ListItemColors? = null,
    headlineStyle: TextStyle? = null,
    supportingTextStyle: TextStyle? = null,
    trailingTextStyle: TextStyle? = null,
    size: ListItemSize = ListItemSize.Medium,
    headlineMaxLines: Int = Int.MAX_VALUE,
    supportingLeading: (@Composable () -> Unit)? = null,
    tagKey: String? = null
) {
    PantrixListItem(
        headline = AnnotatedString(headline),
        modifier = modifier,
        supportingText = supportingText,
        overline = overline,
        trailingText = trailingText,
        leading = leading,
        trailing = trailing,
        chevron = chevron,
        onClick = onClick,
        selected = selected,
        enabled = enabled,
        divider = divider,
        supportingMaxLines = supportingMaxLines,
        style = style,
        colors = colors,
        tagKey = tagKey,
        headlineStyle = headlineStyle,
        supportingTextStyle = supportingTextStyle,
        trailingTextStyle = trailingTextStyle,
        size = size,
        headlineMaxLines = headlineMaxLines,
        supportingLeading = supportingLeading
    )
}

/**
 * A row of a list whose title has more in it than words: a word marked where a search found it, a part in bold.
 *
 * The row writes its title over a line or two: an [overline] over it, a [supportingText] under it, a [trailingText]
 * at the end of its line. A mark of the supporting text's own, a state beside a place, stands before it on its line in
 * [supportingLeading]. What [leading] and [trailing] hold stands beside them, in the middle of a row of one or two
 * lines and at the top of a row of three. A [chevron] says the row leads on.
 *
 * A row with [onClick] is pressed as one target, at least as tall as Android's touch target: it shows the press,
 * a fill under a pointer and a focus ring inside its edges, and reports a press as a `ListItem` event, `click`,
 * never with its words. A [selected] row is filled in the primary role's container and written in what is paired
 * with it, and says so to a screen reader. A screen reader hears the row as one node: the overline, the title, the
 * trailing text, the words in [supportingLeading] and the supporting text, in that order. What is one thing to hear by
 * itself stays a node of its own, after the row: a tag, and a control in [trailing], a switch or a button. A row that
 * is the switch or the checkbox itself, pressed anywhere on it, is the overload that takes `checked`.
 *
 * ```
 * PantrixListItem(
 *     headline = buildAnnotatedString {
 *         append(entry.title.take(found.first))
 *         withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(entry.title.substring(found)) }
 *         append(entry.title.drop(found.last + 1))
 *     },
 *     supportingText = entry.where,
 *     onClick = { open(entry) }
 * )
 * ```
 *
 * @param headline what the row is, with its spans: its name for a screen reader.
 * @param modifier the row's modifier. The row is as wide as it is given, and at least as tall as its style's height
 *   for the lines it has.
 * @param supportingText a line or two under the title, in a smaller and quieter type: what the row says more.
 * @param overline a short line over the title, in the theme's caption: a category, a date.
 * @param trailingText a short text at the end of the title's line, on its baseline, in [trailingTextStyle]: a time,
 *   a count, a setting's value.
 * @param leading what leads the row: an icon, an avatar, a picture. It is given the row's quiet colour.
 * @param trailing what ends the row: a badge, a button, a switch. It is given the row's quiet colour.
 * @param chevron whether a chevron ends the row, after [trailing], for a row that leads on to another screen. It is
 *   drawn in the row's quiet colour, turned round where the layout is read from the right, and not read out.
 * @param onClick what a press on the row does. Null makes it a row that is read and not pressed.
 * @param selected whether the row is the one chosen, as the message shown beside a list is.
 * @param enabled whether the row can be pressed. One that cannot takes no press and is written in the disabled
 *   colour.
 * @param divider the line the row draws under itself: none, one across the row, or one from where its text starts.
 * @param supportingMaxLines how many lines [supportingText] runs to before it is cut with an ellipsis.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets
 *   change.
 * @param colors this row's own colours: the ones it sets, with the theme's for the rest.
 * @param headlineStyle the type the title is set in: the style's `headlineRole` unless given. A colour in it is not
 *   the title's, which is the row's.
 * @param supportingTextStyle the type the supporting text is set in: the style's `supportingRole` unless given.
 * @param trailingTextStyle the type [trailingText] is set in: [supportingTextStyle] unless given, as a time beside a
 *   message's title is written in the message's own small type.
 * @param size how tall the row is at the least: a step of the style's family, Material 3's own row unless told; a row
 *   of two or three lines is the step's own taller one.
 * @param headlineMaxLines how many lines the title runs to before it is cut with an ellipsis: as many as it needs
 *   unless told, and one for a row that stands as tall as the rows beside it whatever its title.
 * @param supportingLeading what stands before [supportingText] on its line: a tag, a small icon, a dot. It is given
 *   the row's quiet colour and stands in the middle of the text's first line, and where the two have no room it is the
 *   text that is cut.
 * @param tagKey the row's automation key: the row is `ListItem_<tagKey>`.
 */
@Composable
public fun PantrixListItem(
    headline: AnnotatedString,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    overline: String? = null,
    trailingText: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    chevron: Boolean = false,
    onClick: (() -> Unit)? = null,
    selected: Boolean = false,
    enabled: Boolean = true,
    divider: ListItemDivider = ListItemDivider.None,
    supportingMaxLines: Int = 2,
    style: ListItemStyle? = null,
    colors: ListItemColors? = null,
    headlineStyle: TextStyle? = null,
    supportingTextStyle: TextStyle? = null,
    trailingTextStyle: TextStyle? = null,
    size: ListItemSize = ListItemSize.Medium,
    headlineMaxLines: Int = Int.MAX_VALUE,
    supportingLeading: (@Composable () -> Unit)? = null,
    tagKey: String? = null
) {
    val tag = rememberPantrixTestTag(LIST_ITEM, tagKey = tagKey)
    ListItemRow(
        words = ListItemWords(
            headline = headline,
            supportingText = supportingText,
            overline = overline,
            trailingText = trailingText,
            supportingLeading = supportingLeading,
            headlineMaxLines = headlineMaxLines,
            supportingMaxLines = supportingMaxLines
        ),
        types = ListItemTypes(headlineStyle, supportingTextStyle, trailingTextStyle),
        modifier = modifier,
        leading = leading,
        trailing = trailing,
        chevron = chevron,
        press = onClick?.let { ListItemPress.Click(rememberPress(it, tag)) },
        semantics = Modifier.semantics(mergeDescendants = true) { if (selected) this.selected = true },
        selected = selected,
        enabled = enabled,
        divider = divider,
        style = style,
        colors = colors,
        size = size,
        tag = tag
    )
}

/**
 * A row of a list that is a switch or a checkbox as a whole: a setting among settings that lead on, one of several rows
 * to be chosen.
 *
 * It is laid out as every other [PantrixListItem] is, so that a page of settings lines up whatever each row does: its
 * text starts where theirs does, in their types, and the control stands in the row's middle as what ends a row does. A
 * press anywhere on the row turns it, with the control's haptic, and TalkBack hears one control, named by the row's
 * words, that says whether it is on. A row with a switch in the other overloads' `trailing` is two things instead: a
 * row, and a switch at its end that is pressed by itself.
 *
 * Without [onCheckedChange] the row is read-only: it takes no press and no focus, and still says its name and its
 * state.
 *
 * ```
 * PantrixListItem(
 *     headline = stringResource(R.string.dark_mode),
 *     checked = settings.dark,
 *     onCheckedChange = { settings.dark = it },
 *     supportingText = stringResource(R.string.dark_mode_help),
 *     tagKey = "dark_mode"
 * )
 * ```
 *
 * @param headline what the row is, in a few words: the control's name for a screen reader.
 * @param checked whether the control is on.
 * @param onCheckedChange called with the value the user asks for, the opposite of [checked]. The row changes nothing by
 *   itself: it is on when [checked] says so. Null makes it read-only.
 * @param modifier the row's modifier.
 * @param control which control the row is: [ListItemControl.Switch], as a setting is, or [ListItemControl.Checkbox], as
 *   one of several rows to be chosen is.
 * @param controlPosition where the control stands: at the row's end, or before everything else in it, as the boxes of a
 *   list to choose from may.
 * @param supportingText a line or two under the title, in a smaller and quieter type: what the setting does.
 * @param overline a short line over the title, in the theme's caption.
 * @param trailingText a short text at the end of the title's line, on its baseline: what the setting comes to now.
 * @param leading what leads the row: an icon, an avatar, a picture. It is given the row's quiet colour.
 * @param enabled whether the row can be turned. One that cannot is written in the disabled colour, its control too, and
 *   says so.
 * @param divider the line the row draws under itself.
 * @param supportingMaxLines how many lines [supportingText] runs to before it is cut.
 * @param style this call's own style: over every enclosing one and under the density.
 * @param colors this row's own colours, where they are not the theme's. The control is in the theme's own.
 * @param headlineStyle the type the title is set in: the style's `headlineRole` unless given.
 * @param supportingTextStyle the type the supporting text is set in: the style's `supportingRole` unless given.
 * @param trailingTextStyle the type [trailingText] is set in: [supportingTextStyle] unless given.
 * @param size how tall the row is at the least: a step of the style's family, Material 3's own row unless told.
 * @param headlineMaxLines how many lines the title runs to before it is cut with an ellipsis: as many as it needs
 *   unless told.
 * @param supportingLeading what stands before [supportingText] on its line: a tag, a small icon, a dot.
 * @param tagKey the row's automation key: the row is `ListItem_<tagKey>`. A change is reported as a `ListItem` `toggle`
 *   event that carries the new value, and never the row's words.
 */
@Composable
public fun PantrixListItem(
    headline: String,
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    control: ListItemControl = ListItemControl.Switch,
    controlPosition: ControlPosition = ControlPosition.End,
    supportingText: String? = null,
    overline: String? = null,
    trailingText: String? = null,
    leading: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    divider: ListItemDivider = ListItemDivider.None,
    supportingMaxLines: Int = 2,
    style: ListItemStyle? = null,
    colors: ListItemColors? = null,
    headlineStyle: TextStyle? = null,
    supportingTextStyle: TextStyle? = null,
    trailingTextStyle: TextStyle? = null,
    size: ListItemSize = ListItemSize.Medium,
    headlineMaxLines: Int = Int.MAX_VALUE,
    supportingLeading: (@Composable () -> Unit)? = null,
    tagKey: String? = null
) {
    val tag = rememberPantrixTestTag(LIST_ITEM, tagKey = tagKey)
    val mark: @Composable () -> Unit = { ControlMark(control, checked, enabled) }
    // At the start the control and what leads the row are two things of it, the row's gap between them.
    val controlThenLeading: @Composable () -> Unit = {
        mark()
        leading?.invoke()
    }
    val first = controlPosition == ControlPosition.Start
    ListItemRow(
        words = ListItemWords(
            headline = AnnotatedString(headline),
            supportingText = supportingText,
            overline = overline,
            trailingText = trailingText,
            supportingLeading = supportingLeading,
            headlineMaxLines = headlineMaxLines,
            supportingMaxLines = supportingMaxLines
        ),
        types = ListItemTypes(headlineStyle, supportingTextStyle, trailingTextStyle),
        modifier = modifier,
        leading = if (first) controlThenLeading else leading,
        trailing = if (first) null else mark,
        chevron = false,
        press = onCheckedChange?.let { control.toggle(checked, it, tag) },
        semantics = Modifier.saidAs(control, checked, enabled),
        selected = false,
        enabled = enabled,
        divider = divider,
        style = style,
        colors = colors,
        size = size,
        tag = tag
    )
}

/** What a row writes: see [PantrixListItem], whose parameters these are. */
internal class ListItemWords(
    val headline: AnnotatedString,
    val supportingText: String?,
    val overline: String?,
    val trailingText: String?,
    val supportingLeading: (@Composable () -> Unit)?,
    val headlineMaxLines: Int,
    val supportingMaxLines: Int
) {
    /** How many lines the row is tall enough for: the title's, and one for each of what stands over it and under it. */
    val lines: Int = 1 + listOfNotNull(overline, supportingText ?: supportingLeading).size
}

/** The types a caller has a row write its title, its supporting text and its trailing text in: null for the style's. */
internal class ListItemTypes(
    val headline: TextStyle?,
    val supporting: TextStyle?,
    val trailing: TextStyle?
)

/** What a press on a row does. */
internal sealed interface ListItemPress {
    /** It opens what the row stands for: [onClick]. */
    class Click(val onClick: () -> Unit) : ListItemPress

    /** It turns the row, a control of this [role] as a whole: [change] is given the other value than [checked]. */
    class Toggle(
        val checked: Boolean,
        val role: Role,
        val change: (Boolean) -> Unit
    ) : ListItemPress
}

/**
 * A row of a list, whatever a press on it does: what every [PantrixListItem] is drawn by.
 *
 * @param press what a press does, or null for a row that is only read.
 * @param semantics what the row tells a screen reader of itself besides its words, which it merges.
 * @param tag the row's automation tag.
 */
@Composable
private fun ListItemRow(
    words: ListItemWords,
    types: ListItemTypes,
    modifier: Modifier,
    leading: (@Composable () -> Unit)?,
    trailing: (@Composable () -> Unit)?,
    chevron: Boolean,
    press: ListItemPress?,
    semantics: Modifier,
    selected: Boolean,
    enabled: Boolean,
    divider: ListItemDivider,
    style: ListItemStyle?,
    colors: ListItemColors?,
    size: ListItemSize,
    tag: String?
) {
    val resolved = PantrixTheme.style(ListItemStyle, style)
    val paint = colors.orTheme()
    val look = paint.lookOf(selected, enabled)
    val type = resolved.typeOf(types)
    // Where the text is across the row, read only while the line under it is drawn.
    var textSpan by remember { mutableStateOf(0f to 0f) }
    Row(
        modifier = modifier
            .pantrixTestTag(tag)
            .listItemChecks(words.headline.text, enabled, look)
            .listItemDivider(divider, paint.divider, resolved.horizontalPadding) { textSpan }
            .heightIn(min = leastHeightOf(resolved.forSize(size), words.lines, pressed = press != null))
            .listItemPress(press, enabled, resolved, look)
            .then(semantics)
            .padding(horizontal = resolved.horizontalPadding, vertical = resolved.verticalPadding),
        horizontalArrangement = Arrangement.spacedBy(resolved.gap),
        // A row of three lines is read from its top, and what leads it stands there; a row of fewer, in its middle.
        verticalAlignment = if (words.lines > 2) Alignment.Top else Alignment.CenterVertically
    ) {
        leading?.let { ProvidePantrixContentColor(look.quiet) { it() } }
        Column(
            Modifier
                .weight(1f)
                .onPlaced { place ->
                    val bounds = place.boundsInParent()
                    textSpan = bounds.left to bounds.right
                }
        ) {
            TitleLines(words, type, look)
            SupportingLine(words.supportingLeading, look.quiet) {
                words.supportingText?.let {
                    SupportingText(it, words.supportingMaxLines, type.supporting, look.quiet)
                }
            }
        }
        trailing?.let { ProvidePantrixContentColor(look.quiet) { it() } }
        if (chevron) {
            PantrixIcon(
                imageVector = PantrixIcons.ChevronForward,
                contentDescription = null,
                size = resolved.chevronSize.toDp(),
                tint = look.quiet
            )
        }
    }
}

/** The types a row of this style writes in: those given, and the style's roles for the rest. */
@Composable
@ReadOnlyComposable
private fun ListItemStyle.typeOf(given: ListItemTypes): ListItemType {
    val typography = PantrixTheme.typography
    val supporting = given.supporting ?: typography[supportingRole ?: TypeRole.Label]
    return ListItemType(
        title = given.headline ?: typography[headlineRole ?: TypeRole.Body],
        supporting = supporting,
        trailing = given.trailing ?: supporting,
        overline = typography.caption
    )
}

/** The checks of a row's name and of what it is written in on its fill, which a row that cannot be pressed skips. */
private fun Modifier.listItemChecks(
    name: String,
    enabled: Boolean,
    look: ListItemLook
): Modifier = checkName(LIST_ITEM, name).checkContrast(LIST_ITEM) {
    if (!enabled) return@checkContrast emptyList()
    listOf(
        ContrastPair("title on its fill", look.ink, look.fill, ContrastNeed.Text),
        ContrastPair("supporting text on its fill", look.quiet, look.fill, ContrastNeed.Text)
    )
}

/** The types a row writes in: its title's, its supporting text's, its trailing text's and its overline's. */
private class ListItemType(
    val title: TextStyle,
    val supporting: TextStyle,
    val trailing: TextStyle,
    val overline: TextStyle
)

/** The overline, and under it the title, cut after its most lines, with the trailing text on its line. */
@Composable
private fun TitleLines(
    words: ListItemWords,
    type: ListItemType,
    look: ListItemLook
) {
    val ink = look.ink
    val quiet = look.quiet
    val trailingText = words.trailingText
    words.overline?.let { PantrixText(it, style = type.overline, color = quiet, maxLines = 1) }
    if (trailingText == null) {
        PantrixText(words.headline, style = type.title, color = ink, maxLines = words.headlineMaxLines)
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
            PantrixText(
                words.headline,
                Modifier.weight(1f).alignByBaseline(),
                style = type.title,
                color = ink,
                maxLines = words.headlineMaxLines
            )
            PantrixText(trailingText, Modifier.alignByBaseline(), style = type.trailing, color = quiet, maxLines = 1)
        }
    }
}

/**
 * The line under the title: the [text], and before it what [leading] holds, a small step of the theme's away. What
 * leads has the room it needs, and the words have what it leaves: where the two have too little it is the words that
 * are cut. The taller of the two, the mark or the text's first line, has the other in its middle, and the text's
 * further lines run on under its first.
 */
@Composable
private fun SupportingLine(
    leading: (@Composable () -> Unit)?,
    quiet: Color,
    text: @Composable () -> Unit
) {
    if (leading == null) {
        text()
        return
    }
    val gap = PantrixTheme.spacing.sm
    val lead: @Composable () -> Unit = {
        Row(horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.CenterVertically) {
            ProvidePantrixContentColor(quiet) { leading() }
        }
    }
    Layout(contents = listOf(lead, text)) { (leads, texts), constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val mark = leads.single().measure(loose)
        // A mark that shows nothing for now takes no gap: the words then start where the title does.
        val start = if (mark.width == 0) 0 else mark.width + gap.roundToPx()
        val words = texts.firstOrNull()?.measure(loose.offset(horizontal = -start))
        val line = words?.firstLineHeight() ?: 0
        val markTop = ((line - mark.height) / 2).coerceAtLeast(0)
        val wordsTop = ((mark.height - line) / 2).coerceAtLeast(0)
        val width = words?.let { start + it.width } ?: mark.width
        val height = maxOf(markTop + mark.height, wordsTop + (words?.height ?: 0))
        layout(constraints.constrainWidth(width), constraints.constrainHeight(height)) {
            mark.placeRelative(x = 0, y = markTop)
            words?.placeRelative(x = start, y = wordsTop)
        }
    }
}

/** How tall the first line of this text is: all of it but the way from its first baseline to its last. */
private fun Placeable.firstLineHeight(): Int {
    val first = this[FirstBaseline]
    val last = this[LastBaseline]
    val written = first != AlignmentLine.Unspecified && last != AlignmentLine.Unspecified
    return if (written) height - (last - first) else height
}

/** What the row says more, cut with an ellipsis after [maxLines] lines. */
@Composable
private fun SupportingText(
    text: String,
    maxLines: Int,
    style: TextStyle,
    color: Color
) {
    PantrixText(text, style = style, color = color, maxLines = maxLines, overflow = TextOverflow.Ellipsis)
}

/** The least height of a row of [lines] lines, and never under Android's touch target where it is [pressed]. */
@Composable
private fun leastHeightOf(
    style: ListItemSizeStyle,
    lines: Int,
    pressed: Boolean
): Dp {
    val least = when (lines) {
        1 -> style.oneLineHeight
        2 -> style.twoLineHeight
        else -> style.threeLineHeight
    }
    return if (pressed) max(least, PantrixTheme.platform.minTouchTarget) else least
}

/**
 * The line under the row, drawn over its fill: across it, or from where its text starts, which [textSpan] tells as
 * the text's left and right inside the row's [padding]. Where the layout is read from the right the text starts at
 * its right.
 */
@Composable
private fun Modifier.listItemDivider(
    divider: ListItemDivider,
    color: Color,
    padding: Dp,
    textSpan: () -> Pair<Float, Float>
): Modifier {
    if (divider == ListItemDivider.None) return this
    val ltr = LocalLayoutDirection.current == LayoutDirection.Ltr
    return drawWithContent {
        drawContent()
        val thickness = DefaultThickness.toPx()
        val y = size.height - thickness / 2
        val (left, right) = textSpan()
        val inset = divider == ListItemDivider.Inset
        val start = if (inset && ltr) padding.toPx() + left else 0f
        val end = if (inset && !ltr) padding.toPx() + right else size.width
        drawLine(color, Offset(start, y), Offset(end, y), thickness)
    }
}

/**
 * The fill and, for a row that is pressed, the press: the press's mark and a fill under a pointer in the row's ink,
 * and the focus ring inside the row's edges, all as [look] has them.
 */
@Composable
private fun Modifier.listItemPress(
    press: ListItemPress?,
    enabled: Boolean,
    style: ListItemStyle,
    look: ListItemLook
): Modifier {
    val ink = look.ink
    val shape = style.shape.toShape()
    val source = remember { MutableInteractionSource() }
    val platform = PantrixTheme.platform
    val indication = pantrixPressIndicationWithColor(ink)
    return this
        .thenIf(condition = press != null) {
            focusRing(source, shape, look.ring, platform.focusRingWidth, inset = true)
        }
        .clip(shape)
        .background(look.fill, shape)
        .thenIf(condition = press != null) { underAPointer(source, ink) }
        .then(
            when (press) {
                null -> Modifier

                is ListItemPress.Click -> Modifier.clickable(source, indication, enabled, onClick = press.onClick)

                is ListItemPress.Toggle ->
                    Modifier.toggleable(press.checked, source, indication, enabled, press.role, press.change)
            }
        )
}

/** What a press does: it is reported as a `ListItem` event, `click`, by the row's tag, and then [onClick] is called. */
@Composable
private fun rememberPress(
    onClick: () -> Unit,
    tag: String?
): () -> Unit {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    val current by rememberUpdatedState(onClick)
    return remember(analytics, screen, tag) {
        {
            analytics.track(PantrixUiEvent(LIST_ITEM, "click", testTag = tag, screen = screen))
            current()
        }
    }
}

/** The name the row's tag, its checks and its events carry. */
internal const val LIST_ITEM = "ListItem"

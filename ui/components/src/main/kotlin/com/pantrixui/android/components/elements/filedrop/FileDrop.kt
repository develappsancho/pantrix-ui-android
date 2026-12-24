package com.pantrixui.android.components.elements.filedrop

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.Said
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.files.FilePickRequest
import com.pantrixui.android.foundation.files.FilePicker
import com.pantrixui.android.foundation.files.PantrixFile
import com.pantrixui.android.foundation.files.PantrixFileType
import com.pantrixui.android.foundation.files.fileDropTarget
import com.pantrixui.android.foundation.files.rememberFilePicker
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.style.toShape

/**
 * Somewhere to give the app a file: a zone with a dashed edge that opens Android's picker when it is pressed, and
 * takes the files dropped on it from another app or another window.
 *
 * The press is the way in a phone is used by, and the only one where nothing is dragged in: a keyboard, a screen
 * reader. The zone says so in its words, which put the picker first and the drop after it. Where only pictures are
 * taken ([PantrixFileType.Images]), the press opens Android's photo picker.
 *
 * What is chosen or dropped is screened before the app is handed it: a file of a kind not in [accept], one larger
 * than [maxSize], and, where only one is taken, every one after the first go to [onRejected] with the reason, and the
 * rest to [onFiles]. The zone keeps nothing: what was taken is the app's to list, with [PantrixFileItem]s under the
 * zone, and what was not is the app's to say, in [supportingText] with [error]. A screen reader is told politely how
 * many files the zone took and how many it did not.
 *
 * Nothing is read here: a [PantrixFile] reads its bytes when the app asks it to, which a large file should be read for
 * off the screen's work, and sent where it goes as it is read.
 *
 * ```
 * PantrixFileDrop(
 *     onFiles = { files -> attachments += files },
 *     accept = listOf(PantrixFileType.Pdf),
 *     multiple = true,
 *     maxSize = 10_000_000,
 *     onRejected = { refused = it },
 *     supportingText = stringResource(R.string.pdf_up_to_10_mb),
 *     tagKey = "attachments"
 * )
 * ```
 *
 * @param onFiles handed the files the zone took, at least one, in the order they came.
 * @param modifier the zone's modifier, with its supporting text. The zone fills the width it is given.
 * @param accept the kinds of file the zone takes. The picker shows only these.
 * @param multiple whether the zone takes more than one file at a time.
 * @param maxSize the most bytes a file the zone takes may have, or null for any size.
 * @param onRejected handed the files the zone did not take, each with why, at least one.
 * @param label what the zone says first, or null for the theme's "Choose files". A screen reader names the zone by it.
 * @param supportingText a line under the zone: what it takes and how large, or what was wrong.
 * @param enabled whether the zone takes anything: a press or a drop. A zone that does not is drawn faint.
 * @param error whether the zone shows that what it was given was not right: its edge and its supporting text in the
 *   danger colour. A screen reader hears the supporting text as the error.
 * @param picker what a press opens: Android's own picker, or a test's.
 * @param interactionSource the zone's interactions: its press, its hover and its focus.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this zone's own colours: the ones it sets, with the theme's for the rest.
 * @param actionLabel what the zone says under its [label], or null for the theme's words: the other way in, "or drop
 *   them here".
 * @param dragOverLabel what the zone says in place of its [label] while something is dragged over it, or null for the
 *   theme's "Drop to add".
 * @param tagKey the zone's automation key: it is `FileDrop_<tagKey>`.
 */
@PantrixComponent(
    name = "FileDrop",
    category = "elements",
    description = "A zone that opens Android's file picker when pressed and takes the files dropped on it, " +
        "screened by kind, size and number.",
    keywords = ["upload", "dropzone", "file picker", "drag and drop", "file input", "attachment"]
)
@PantrixExample(
    title = "Attachments on a form",
    code = """
var attachments by remember { mutableStateOf(emptyList<PantrixFile>()) }
PantrixFileDrop(
    onFiles = { attachments += it },
    accept = listOf(PantrixFileType.Pdf, PantrixFileType.Images),
    multiple = true,
    maxSize = 10_000_000,
    supportingText = stringResource(R.string.pdf_or_image_up_to_10_mb),
    tagKey = "attachments"
)
attachments.forEach { file ->
    PantrixFileItem(name = file.name, size = file.size, onRemove = { attachments -= file })
}
"""
)
@PantrixExample(
    title = "A refusal, with its reason",
    code = """
var refused by remember { mutableStateOf<List<RejectedFile>>(emptyList()) }
PantrixFileDrop(
    onFiles = { avatar = it.single(); refused = emptyList() },
    accept = listOf(PantrixFileType.Images),
    maxSize = 2_000_000,
    onRejected = { refused = it },
    error = refused.isNotEmpty(),
    supportingText = if (refused.isEmpty()) stringResource(R.string.image_up_to_2_mb)
        else stringResource(R.string.image_too_large),
    tagKey = "avatar"
)
"""
)
@Composable
public fun PantrixFileDrop(
    onFiles: (List<PantrixFile>) -> Unit,
    modifier: Modifier = Modifier,
    accept: List<PantrixFileType> = listOf(PantrixFileType.Any),
    multiple: Boolean = false,
    maxSize: Long? = null,
    onRejected: (List<RejectedFile>) -> Unit = {},
    label: String? = null,
    supportingText: String? = null,
    enabled: Boolean = true,
    error: Boolean = false,
    picker: FilePicker = rememberFilePicker(),
    interactionSource: MutableInteractionSource? = null,
    style: FileDropStyle? = null,
    colors: FileDropColors? = null,
    actionLabel: String? = null,
    dragOverLabel: String? = null,
    tagKey: String? = null
) {
    require(maxSize == null || maxSize >= 0) { "A zone takes files of no fewer than none bytes: $maxSize" }
    val tag = rememberPantrixTestTag(component = "FileDrop", tagKey = tagKey)
    val request = remember(accept, multiple) { FilePickRequest(accept, multiple) }
    val paint = colors.orTheme()
    var over by remember { mutableStateOf(false) }
    var news by remember { mutableStateOf<News?>(null) }
    val take = rememberTaking(request, maxSize, onFiles, onRejected, tag) { news = it }
    val track = rememberTracking(tag)
    Column(modifier) {
        FileDropZone(
            look = DropLook(PantrixTheme.style(FileDropStyle, style), paint, tag),
            words = dropWordsOf(label, actionLabel, dragOverLabel),
            over = over && enabled,
            enabled = enabled,
            errorWords = if (error) supportingText.orEmpty() else null,
            source = interactionSource ?: remember { MutableInteractionSource() },
            onBrowse = {
                track(BROWSE)
                picker.pick(request) { take(it, VIA_PICKER) }
            },
            onOver = { over = it },
            onDropped = {
                track(DROP)
                take(it, VIA_DROP)
            }
        )
        if (supportingText != null) {
            PantrixText(
                text = supportingText,
                modifier = Modifier.padding(top = PantrixTheme.spacing.xs),
                style = PantrixTheme.typography.footnote,
                color = if (error) paint.error else paint.supporting
            )
        }
        // A new piece of news is a new node, said even where its words are the last one's: two drops of one file.
        news?.let { key(it) { Said(it.words) } }
    }
}

/** What a zone is drawn with: its geometry, its colours and its tag. */
@Immutable
internal class DropLook(
    val style: FileDropStyle,
    val paint: FileDropPaint,
    val tag: String?
)

/** What a zone says: its first line, its second, and its first while something is over it. */
@Immutable
internal class DropWords(
    val label: String,
    val action: String,
    val over: String
)

/**
 * The theme's words for a zone, with [label], [action] and [over] in place of its first line, its second and its first
 * while something is over it, where given. A phone's zone is pressed far more often than anything is dropped on it:
 * its words put the picker first.
 */
@Composable
internal fun dropWordsOf(
    label: String?,
    action: String? = null,
    over: String? = null
): DropWords {
    val strings = PantrixTheme.strings
    return DropWords(
        label = label ?: strings.chooseFiles,
        action = action ?: strings.orDropHere,
        over = over ?: strings.dropToAdd
    )
}

/**
 * The zone itself: its dashed edge, its icon and its two lines, the press that opens the picker and the drop. [over]
 * draws it as something dragged over it is; [errorWords], where not null, are what a screen reader hears as the
 * error.
 */
@Composable
internal fun FileDropZone(
    look: DropLook,
    words: DropWords,
    over: Boolean,
    enabled: Boolean,
    errorWords: String?,
    source: MutableInteractionSource,
    onBrowse: () -> Unit,
    onOver: (Boolean) -> Unit,
    onDropped: (List<PantrixFile>) -> Unit,
    modifier: Modifier = Modifier
) {
    val style = look.style
    val paint = look.paint
    val shape = style.shape.toShape()
    val hovered by source.collectIsHoveredAsState()
    val colours = zoneColours(paint, over, enabled, errorWords != null, hovered)
    Box(
        modifier = modifier
            .pantrixTestTag(look.tag)
            .checkName("FileDrop", words.label)
            .checkContrast("FileDrop") { paint.readablePairs(over, enabled) }
            .fillMaxWidth()
            .defaultMinSize(minHeight = style.minHeight)
            .focusRing(source, shape, focusRingWhereItStands(), PantrixTheme.platform.focusRingWidth)
            .clip(shape)
            .background(colours.fill)
            .dashedEdge(shape, colours.edge, style)
            .fileDropTarget(enabled = enabled, onOver = onOver, onFiles = onDropped)
            // A click watches the pointer's hover too: the edge under a pointer needs nothing more.
            .clickable(
                interactionSource = source,
                indication = pantrixPressIndicationWithColor(colours.content),
                enabled = enabled,
                role = Role.Button,
                onClick = onBrowse
            )
            .semantics { if (errorWords != null) error(errorWords) }
            .padding(style.padding),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(style.gap)
        ) {
            PantrixIcon(
                imageVector = PantrixIcons.Upload,
                contentDescription = null,
                size = style.iconSize.toDp(),
                tint = colours.content
            )
            PantrixText(
                text = if (over) words.over else words.label,
                style = PantrixTheme.typography.body.copy(fontWeight = FontWeight.SemiBold),
                color = colours.content,
                textAlign = TextAlign.Center
            )
            // Kept where it stands while something is over the zone, so that the zone does not change its height.
            PantrixText(
                text = words.action,
                modifier = Modifier.alpha(if (over) 0f else 1f),
                style = PantrixTheme.typography.body,
                color = colours.action,
                textAlign = TextAlign.Center
            )
        }
    }
}

/** What a zone is drawn in now: its fill, its edge, its first line and its icon, and its second line. */
private class ZoneColours(
    val fill: Color,
    val edge: Color,
    val content: Color,
    val action: Color
)

/** [paint] for a zone something is [over] or not, [enabled] or not, showing an error or not, [hovered] or not. */
@Composable
private fun zoneColours(
    paint: FileDropPaint,
    over: Boolean,
    enabled: Boolean,
    error: Boolean,
    hovered: Boolean
): ZoneColours {
    val motion = PantrixTheme.motion
    val spec = tween<Color>(motion.duration(motion.fast), easing = motion.standardEasing.curve)
    val edge = when {
        !enabled -> paint.disabled
        over -> paint.overBorder
        error -> paint.error
        hovered -> paint.hoveredBorder
        else -> paint.border
    }
    val content = when {
        !enabled -> paint.disabled
        over -> paint.overContent
        else -> paint.content
    }
    val fill by animateColorAsState(if (over) paint.overContainer else paint.container, spec, "PantrixFileDropFill")
    val drawnEdge by animateColorAsState(edge, spec, "PantrixFileDropEdge")
    return ZoneColours(
        fill = fill,
        edge = drawnEdge,
        content = content,
        action = if (enabled) paint.action else paint.disabled
    )
}

/**
 * A dashed line around [shape], inside it: the stroke's outer side on the shape's edge, where the zone's clip does
 * not cut it in half.
 */
private fun Modifier.dashedEdge(
    shape: Shape,
    color: Color,
    style: FileDropStyle
): Modifier = drawBehind {
    val width = style.borderWidth.toPx()
    // An edge of no width is none: Compose would draw it a hairline wide.
    if (width <= 0f) return@drawBehind
    val outline = shape.createOutline(Size(size.width - width, size.height - width), layoutDirection, this)
    val dashes = PathEffect.dashPathEffect(floatArrayOf(style.dashLength.toPx(), style.dashGap.toPx()))
    translate(width / 2, width / 2) { drawOutline(outline, color, style = Stroke(width = width, pathEffect = dashes)) }
}

/** Something to tell a screen reader: a new one each time, though its words be the last one's. */
private class News(
    val words: String
)

/**
 * What the zone does with files chosen or dropped: screens them, hands the app what it took and what it did not,
 * reports how many of each and how they came, and has [tell] say it.
 */
@Composable
private fun rememberTaking(
    request: FilePickRequest,
    maxSize: Long?,
    onFiles: (List<PantrixFile>) -> Unit,
    onRejected: (List<RejectedFile>) -> Unit,
    tag: String?,
    tell: (News) -> Unit
): (List<PantrixFile>, String) -> Unit {
    val analytics = PantrixTheme.analytics
    val strings = PantrixTheme.strings
    val screen = LocalTestScope.current
    val currentOnFiles by rememberUpdatedState(onFiles)
    val currentOnRejected by rememberUpdatedState(onRejected)
    val currentTell by rememberUpdatedState(tell)
    return remember(request, maxSize, tag, analytics, strings, screen) {
        { files, via ->
            val screened = screened(files, request, maxSize)
            val taken = screened.accepted.size
            val refused = screened.rejected.size
            analytics.track(
                PantrixUiEvent(
                    component = COMPONENT,
                    action = FILES,
                    testTag = tag,
                    screen = screen,
                    props = mapOf("count" to "$taken", "rejected" to "$refused", "via" to via)
                )
            )
            if (taken > 0) currentOnFiles(screened.accepted)
            if (refused > 0) currentOnRejected(screened.rejected)
            val said = listOfNotNull(
                strings.filesAdded(taken).takeIf { taken > 0 },
                strings.filesRejected(refused).takeIf { refused > 0 }
            )
            if (said.isNotEmpty()) currentTell(News(said.joinToString(strings.sentenceSeparator)))
        }
    }
}

/** Reports [action] of the zone tagged [tag]: a press or a drop, of which no file's name is ever told. */
@Composable
private fun rememberTracking(tag: String?): (String) -> Unit {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    return remember(tag, analytics, screen) {
        { action -> analytics.track(PantrixUiEvent(COMPONENT, action, testTag = tag, screen = screen)) }
    }
}

private const val COMPONENT = "FileDrop"
private const val BROWSE = "browse"
private const val DROP = "drop"
private const val FILES = "files"
private const val VIA_PICKER = "picker"
private const val VIA_DROP = "drop"

/**
 * What a drop zone in these colours is read by while it can be used: its words on its fill, and its action while
 * nothing is over it. While something is, the action keeps its place and is not seen.
 */
private fun FileDropPaint.readablePairs(
    over: Boolean,
    enabled: Boolean
): List<ContrastPair> = when {
    !enabled -> emptyList()

    over -> listOf(ContrastPair("content on container", overContent, overContainer, ContrastNeed.Text))

    else -> listOf(
        ContrastPair("content on container", content, container, ContrastNeed.Text),
        ContrastPair("action on container", action, container, ContrastNeed.Text)
    )
}

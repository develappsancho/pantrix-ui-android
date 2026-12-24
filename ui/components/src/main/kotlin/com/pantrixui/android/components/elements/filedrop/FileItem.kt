package com.pantrixui.android.components.elements.filedrop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.edge
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.style.toShape

/**
 * A file the app took, in a row: its icon, its name, its size or what went wrong with it, how far it is sent, and the
 * button that takes it away. The rows stand under a [PantrixFileDrop], each for a file the app keeps.
 *
 * A long name is cut in its middle, so that its start and its extension both show: `Quarterly rep….pdf`. The size is
 * written as the language writes one, `1,2 MB` in Turkish; an [error] stands in its place, in the danger colour, and
 * the row's edge turns that colour too. A [progress] draws a bar under the words, filled from the start of the reading
 * direction, and a screen reader hears it as one.
 *
 * A screen reader hears the row as one thing, its name and its size or error, and the button apart from it, named for
 * what it removes: `Remove report.pdf`.
 *
 * ```
 * PantrixFileItem(name = file.name, size = file.size, onRemove = { attachments -= file }, progress = sent[file])
 * ```
 *
 * @param name what the file is called.
 * @param modifier the row's modifier. The row fills the width it is given.
 * @param size how many bytes the file has, or null to say nothing of it.
 * @param onRemove what the remove button does, or null for a row with no button.
 * @param progress how much of the file is sent, from nought to one, or null for no bar.
 * @param error what went wrong with the file, in the place of its size, or null.
 * @param icon what stands before the name: a file by default.
 * @param enabled whether the remove button can be pressed. A row that cannot is drawn faint.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param tagKey the row's automation key: it is `FileItem_<tagKey>`, and its button's `IconButton_remove` inside it.
 *   Tagged only when given one.
 */
@PantrixComponent(
    name = "FileItem",
    category = "elements",
    description = "A row for a file the app took: its name, its size or error, how far it is sent, and a button " +
        "that removes it.",
    keywords = ["upload progress", "attachment row", "file row", "uploaded file", "remove file"]
)
@PantrixExample(
    title = "The files of a drop zone",
    code = """
attachments.forEach { file ->
    PantrixFileItem(name = file.name, size = file.size, onRemove = { attachments -= file }, tagKey = file.name)
}
"""
)
@PantrixExample(
    title = "A file being sent, and one that failed",
    code = """
PantrixFileItem(name = "Contract.pdf", size = 1_250_000, progress = 0.4f)
PantrixFileItem(name = "Scan.png", size = 8_400_000, error = stringResource(R.string.too_large), onRemove = {})
"""
)
@Composable
public fun PantrixFileItem(
    name: String,
    modifier: Modifier = Modifier,
    size: Long? = null,
    onRemove: (() -> Unit)? = null,
    progress: Float? = null,
    error: String? = null,
    icon: ImageVector = PantrixIcons.File,
    enabled: Boolean = true,
    style: FileItemStyle? = null,
    tagKey: String? = null
) {
    val resolved = PantrixTheme.style(FileItemStyle, style)
    val theme = PantrixTheme.colors
    val strings = PantrixTheme.strings
    val shape = resolved.shape.toShape()
    // Not tagged without a key, as a row of a list is not: a test finds it by its name.
    val tag = if (tagKey != null) rememberPantrixTestTag(component = "FileItem", tagKey = tagKey) else null
    val faint = if (enabled) null else theme.textDisabled
    val wrong = error != null
    Row(
        modifier = modifier
            .pantrixTestTag(tag)
            .fillMaxWidth()
            .defaultMinSize(minHeight = resolved.minHeight)
            .clip(shape)
            .background(theme.surface)
            .edge(resolved.borderWidth, if (wrong) theme.danger.color else theme.border, shape)
            .padding(horizontal = resolved.horizontalPadding, vertical = resolved.verticalPadding),
        horizontalArrangement = Arrangement.spacedBy(resolved.gap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixIcon(
            imageVector = icon,
            contentDescription = null,
            size = resolved.iconSize.toDp(),
            tint = faint ?: if (wrong) theme.danger.color else theme.textSecondary
        )
        Column(
            // One thing to hear: the name, and the size or what went wrong.
            modifier = Modifier.weight(1f).semantics(mergeDescendants = true) { if (error != null) error(error) },
            verticalArrangement = Arrangement.spacedBy(resolved.gap / 2)
        ) {
            PantrixText(
                text = name,
                style = PantrixTheme.typography.body,
                color = faint ?: theme.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.MiddleEllipsis
            )
            val detail = error ?: size?.let(strings::fileSize)
            if (detail != null) {
                PantrixText(
                    text = detail,
                    style = PantrixTheme.typography.footnote,
                    color = faint ?: if (wrong) theme.danger.color else theme.textSecondary,
                    maxLines = 2
                )
            }
            if (progress != null) ProgressLine(progress, resolved)
        }
        if (onRemove != null) RemoveButton(name, onRemove, enabled, tag)
    }
}

/** How far a file is sent: a bar in the primary role's colour on its pale fill, as a screen reader hears a bar. */
@Composable
private fun ProgressLine(
    progress: Float,
    style: FileItemStyle
) {
    val primary = PantrixTheme.colors.primary
    val done = progress.coerceIn(0f, 1f)
    Box(
        Modifier
            .fillMaxWidth()
            .height(style.progressHeight)
            .clip(PantrixTheme.shapes.full)
            .background(primary.container)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(done, 0f..1f) }
            .drawBehind {
                val width = size.width * done
                val start = if (layoutDirection == LayoutDirection.Rtl) size.width - width else 0f
                drawRect(primary.color, topLeft = Offset(start, 0f), size = Size(width, size.height))
            }
    )
}

/**
 * The button that takes the file named [name] away, named for it. Its press is reported by the button itself, in the
 * row's tag: one press, one event.
 */
@Composable
private fun RemoveButton(
    name: String,
    onRemove: () -> Unit,
    enabled: Boolean,
    tag: String?
) {
    CompositionLocalProvider(LocalTestScope provides (tag ?: LocalTestScope.current)) {
        PantrixIconButton(
            imageVector = PantrixIcons.Close,
            contentDescription = PantrixTheme.strings.remove(name),
            onClick = onRemove,
            size = ButtonSize.Small,
            enabled = enabled,
            tagKey = "remove"
        )
    }
}

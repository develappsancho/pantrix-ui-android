package com.pantrixui.android.components.overlay.commandpalette

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.style.toShape
import com.pantrixui.android.foundation.token.typography.ProvidePantrixTextStyle

/**
 * The palette's [field], and beside it, where the palette fills the window, a button in the theme's word for leaving
 * without doing anything, which closes it by [onCancel]: the way out a phone's search has where no scrim is left to
 * press.
 */
@Composable
internal fun FieldRow(
    onCancel: (() -> Unit)?,
    field: @Composable () -> Unit
) {
    if (onCancel == null) {
        field()
        return
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { field() }
        PantrixButton(
            text = PantrixTheme.strings.cancel,
            onClick = onCancel,
            modifier = Modifier.padding(end = PantrixTheme.spacing.sm),
            variant = ButtonVariant.Text,
            tagKey = CANCEL_KEY
        )
    }
}

/**
 * What the app puts in the list's place while nothing matches: in the middle across, in the quieter colour and the
 * body's type, with room around it as the theme's words for it have.
 */
@Composable
internal fun EmptyOfTheApp(
    look: PaletteLook,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = look.style.itemHorizontalPadding, vertical = PantrixTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ProvidePantrixContentColor(look.paint.heading) {
            ProvidePantrixTextStyle(PantrixTheme.typography.body, content)
        }
    }
}

/** What stands under the palette's list, past a line: the app's note, in the quieter colour and the footnote type. */
@Composable
internal fun PaletteFooter(
    look: PaletteLook,
    footer: @Composable () -> Unit
) {
    PantrixHorizontalDivider(color = look.paint.line)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = look.style.itemHorizontalPadding, vertical = PantrixTheme.spacing.sm)
    ) {
        ProvidePantrixContentColor(look.paint.heading) {
            ProvidePantrixTextStyle(PantrixTheme.typography.footnote, footer)
        }
    }
}

/**
 * What stands before a command's label: its own mark, in [ink] and no narrower than an icon, its icon, or the room of
 * an icon where [iconRoom] and it has neither, so that the labels of a list start where their like do.
 */
@Composable
internal fun CommandStart(
    command: PantrixCommand,
    iconRoom: Boolean,
    ink: Color,
    style: CommandPaletteStyle
) {
    val icon = command.icon
    val leading = command.leading
    val size = style.iconSize.toDp()
    when {
        leading != null -> Box(Modifier.sizeIn(minWidth = size), contentAlignment = Alignment.Center) {
            ProvidePantrixContentColor(ink, leading)
        }

        icon != null -> PantrixIcon(imageVector = icon, contentDescription = null, size = size, tint = ink)

        iconRoom -> Spacer(Modifier.size(size))
    }
}

/** What stands after a command's label, before its shortcut: the command's own end, quiet and in the footnote type. */
@Composable
internal fun CommandEnd(
    quiet: Color,
    trailing: @Composable () -> Unit
) {
    ProvidePantrixContentColor(quiet) { ProvidePantrixTextStyle(PantrixTheme.typography.footnote, trailing) }
}

/**
 * The panel's surface and its column: within the style's widest width and tallest height, with its corners and its
 * shadow; or, [fullScreen], the whole window, square and flat, kept clear of its top and bottom bars.
 */
@Composable
internal fun PanelFrame(
    look: PaletteLook,
    fullScreen: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    val style = look.style
    PantrixSurface(
        color = look.paint.container,
        shape = if (fullScreen) RectangleShape else style.shape.toShape(),
        elevation = if (fullScreen) 0.dp else style.elevation
    ) {
        val size = if (fullScreen) {
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical))
        } else {
            Modifier.widthIn(max = style.maxWidth).fillMaxWidth().heightIn(max = style.maxHeight)
        }
        Column(size, content = content)
    }
}

/**
 * What the palette's list shows for what is typed: the [list] with its [highlighted] command, its [rows]' state and
 * what was [typed]; the app's own [empty] place, null while it is searching or where it gives none; and the words for
 * nothing found.
 */
internal class Found(
    val list: CommandList,
    val highlighted: String?,
    val rows: LazyListState,
    val typed: String,
    val empty: (@Composable (query: String) -> Unit)?,
    val nothing: String
)

/**
 * The list of what was [found], where it lists anything or a group is still searched; or the app's empty place, or
 * the words for nothing found. Over the whole window the list fills what the field leaves, and an empty place stands
 * at its top.
 */
@Composable
internal fun ColumnScope.ListOrEmpty(
    found: Found,
    look: PaletteLook,
    groups: List<CommandGroup>,
    fullScreen: Boolean,
    onPoint: (String) -> Unit,
    onRun: (PantrixCommand) -> Unit
) {
    val empty = found.empty
    val listing = found.list.listed.isNotEmpty() || groups.any { it.loading }
    when {
        listing -> CommandRows(
            list = found.list,
            highlighted = found.highlighted,
            rows = found.rows,
            look = look,
            onPoint = onPoint,
            onRun = onRun,
            modifier = Modifier.weight(1f, fill = fullScreen),
            groups = groups
        )

        empty != null -> EmptyOfTheApp(look) { empty(found.typed) }

        else -> Empty(found.nothing, look)
    }
    if (fullScreen && !listing) Spacer(Modifier.weight(1f))
}

/** The automation key of the button that closes a palette over the whole window. */
private const val CANCEL_KEY = "cancel"

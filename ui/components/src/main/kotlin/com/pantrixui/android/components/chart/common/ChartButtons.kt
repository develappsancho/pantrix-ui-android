package com.pantrixui.android.components.chart.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFormat
import com.pantrixui.android.components.chart.export.ChartPicture
import com.pantrixui.android.components.chart.export.PictureOf
import com.pantrixui.android.components.chart.export.ending
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.overlay.menu.PantrixMenu
import com.pantrixui.android.components.overlay.menu.PantrixMenuItem
import com.pantrixui.android.components.overlay.popover.PopoverAlignment
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * A button of a chart's own, small beside the plot: a picture, turned by [turn] degrees, called [name] for a screen
 * reader. One that is not [enabled] is faint and does nothing, and stays where the keys find it.
 */
@Composable
internal fun ToolButton(
    icon: ImageVector,
    name: String,
    look: ChartLook,
    tag: String?,
    enabled: Boolean = true,
    turn: Float = 0f,
    onPress: () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val shape = PantrixTheme.shapes.sm
    val ink = if (enabled) look.paint.label else look.paint.disabled
    Box(
        modifier = Modifier
            .pantrixTestTag(tag)
            .size(ZOOM_BUTTON)
            .focusRing(source, shape, look.paint.ring, PantrixTheme.platform.focusRingWidth, inset = true)
            .clip(shape)
            .thenIf(enabled) { underAPointer(source, ink) }
            .clickable(
                interactionSource = source,
                indication = if (enabled) pantrixPressIndicationWithColor(ink) else null,
                role = Role.Button,
                onClick = { if (enabled) onPress() }
            )
            .semantics {
                contentDescription = name
                if (!enabled) disabled()
            },
        contentAlignment = Alignment.Center
    ) {
        PantrixIcon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.rotate(turn),
            size = ZOOM_ICON,
            tint = ink
        )
    }
}

/**
 * The button that takes a chart out of the app as a file. Where the reader has kinds of file to choose from it
 * opens a menu of them, each named as its ending is written; with one kind alone, a press makes that file. The
 * file is made as the press comes, of the chart as it is then, and handed to whoever asked for it.
 */
@Composable
internal fun ExportButton(
    export: ChartExport,
    picture: (PictureOf) -> ChartPicture?,
    look: ChartLook,
    report: ChartReport
) {
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    var choosing by remember { mutableStateOf(false) }
    // A chart has no fill of its own: its file stands on the theme's ground unless it is told otherwise.
    val ground = export.background.takeOrElse { PantrixTheme.colors.background }
    val make: (ChartExportFormat) -> Unit = { format ->
        val made = picture(PictureOf(density, direction, export, ground))
        if (made != null) {
            export.onExport(made.file(format, export.fileName, export.scale))
            report.exported(format.ending)
        }
    }
    val button: @Composable () -> Unit = {
        ToolButton(PantrixIcons.Download, PantrixTheme.strings.exportChart, look, look.tag?.let { "$it.Export" }) {
            if (export.formats.size == 1) make(export.formats.single()) else choosing = true
        }
    }
    if (export.formats.size == 1) {
        button()
    } else {
        PantrixMenu(
            visible = choosing,
            onDismissRequest = { choosing = false },
            anchor = button,
            alignment = PopoverAlignment.End
        ) {
            export.formats.forEach { format ->
                PantrixMenuItem(
                    text = format.ending.uppercase(),
                    // The menu was asked to close before a row's press is told.
                    onClick = { make(format) },
                    modifier = Modifier.pantrixTestTag(look.tag?.let { "$it.Export_${format.ending}" })
                )
            }
        }
    }
}

/**
 * The chart's own buttons where it is given an [export]: the one that takes it out of the app, which makes the
 * file of what [picture] draws; or none, where it is given none.
 */
internal fun exportTools(
    export: ChartExport?,
    look: ChartLook,
    report: ChartReport,
    picture: (PictureOf) -> ChartPicture?
): (@Composable () -> Unit)? = export?.let { { ExportButton(it, picture, look, report) } }

/** The chart's own buttons of each kind that is given, in one row: none where none is. */
internal fun toolsOf(vararg tools: (@Composable () -> Unit)?): (@Composable () -> Unit)? {
    val given = tools.filterNotNull()
    return if (given.isEmpty()) null else ({ given.forEach { it() } })
}

/**
 * A chart with its own buttons, [tools], in a row over it at the side lines end at, [gap] above it; or, given none,
 * the chart alone. The chart is handed the modifier it is laid out with: [modifier] itself where it has no buttons,
 * and where it has, what places it under them, [modifier] going to the whole.
 */
@Composable
internal fun ChartWithTools(
    tools: (@Composable () -> Unit)?,
    gap: Dp,
    modifier: Modifier,
    chart: @Composable (Modifier) -> Unit
) {
    if (tools == null) {
        chart(modifier)
        return
    }
    Layout(
        content = {
            Row(Modifier.layoutId(ToolsSlot.Buttons), horizontalArrangement = Arrangement.spacedBy(TOOL_GAP)) {
                tools()
            }
            chart(Modifier.layoutId(ToolsSlot.Chart))
        },
        modifier = modifier
    ) { measurables, constraints ->
        val buttons = measurables.first { it.layoutId == ToolsSlot.Buttons }
            .measure(constraints.copy(minWidth = 0, minHeight = 0))
        val above = buttons.height + gap.roundToPx()
        val chart = measurables.first { it.layoutId == ToolsSlot.Chart }.measure(constraints.under(above))
        val width = maxOf(chart.width, buttons.width).coerceIn(constraints.minWidth, constraints.maxWidth)
        val height = (chart.height + above).coerceIn(constraints.minHeight, constraints.maxHeight)
        layout(width, height) {
            // The keys come to the buttons before the chart, as they are placed.
            val end = width - buttons.width
            buttons.place(if (layoutDirection == LayoutDirection.Rtl) 0 else end, 0)
            chart.place(0, above)
        }
    }
}

/** How large what a chart draws in was last laid out: the box its picture is drawn in. */
internal class DrawnSize {
    var size: IntSize = IntSize.Zero
}

/** What a chart with its own buttons is laid out of. */
private enum class ToolsSlot {
    Buttons,
    Chart
}

/** These constraints with [above] pixels of their height taken by what stands over what they are given to. */
private fun Constraints.under(above: Int): Constraints = Constraints(
    minWidth = minWidth,
    maxWidth = maxWidth,
    minHeight = (minHeight - above).coerceAtLeast(0),
    maxHeight = if (hasBoundedHeight) (maxHeight - above).coerceAtLeast(0) else Constraints.Infinity
)

/** How large a chart's own button is, and its picture: half the button and four more. */
internal val ZOOM_BUTTON: Dp = 28.dp
private val ZOOM_ICON: Dp = 18.dp

/** Between two of a chart's own buttons. */
internal val TOOL_GAP: Dp = 4.dp

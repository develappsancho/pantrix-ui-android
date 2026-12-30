package com.pantrixui.android.components.chart.statustracker

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartWithTools
import com.pantrixui.android.components.chart.common.DrawnSize
import com.pantrixui.android.components.chart.common.SaidByKeys
import com.pantrixui.android.components.chart.common.Swatch
import com.pantrixui.android.components.chart.common.SwatchBox
import com.pantrixui.android.components.chart.common.bandRect
import com.pantrixui.android.components.chart.common.checkChartContrast
import com.pantrixui.android.components.chart.common.drawPattern
import com.pantrixui.android.components.chart.common.drawsPatterns
import com.pantrixui.android.components.chart.common.exportTools
import com.pantrixui.android.components.chart.common.orTheme
import com.pantrixui.android.components.chart.common.patternOf
import com.pantrixui.android.components.chart.common.rememberChartReport
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.math.roundToInt

/**
 * One block of a [PantrixStatusTracker]: what was the case at one step of a run, as a colour and a few words.
 *
 * ```
 * StatusBlock("12 October: operational", color = PantrixTheme.colors.success.color)
 * ```
 *
 * A block that is only partly what its colour says, a day half full, is filled so far from its foot:
 *
 * ```
 * StatusBlock("13 October: 12 of 24 places taken", color = PantrixTheme.colors.success.color, fraction = 0.5f)
 * ```
 *
 * Two are the same block where their names, their colours and how full they are agree.
 *
 * @property name What the block stands for, in words: its step and what was the case at it. Written under the row
 *   when the block is pointed at, and said to a screen reader.
 * @property color The colour of the block. Left out, the block is in the colour of a chart's grid: a step of which
 *   nothing is known.
 * @property pattern The texture the block is drawn with besides its colour. Left out, none, and where the tracker's
 *   patterns are on (`ChartStyle.patterns`), the turn of its colour among the row's colours, in the order they first
 *   come: a status is one texture, as it is one colour, and the first status none.
 * @property fraction How much of the block is in its colour, from its foot up, from nought to one: the whole of it
 *   unless told. The rest is in the colour of a chart's grid, as a block of which nothing is known. The [name] says the
 *   amount in words: nothing else tells a screen reader of it.
 * @throws IllegalArgumentException if [fraction] is less than nought or more than one.
 */
@Immutable
public class StatusBlock(
    public val name: String,
    public val color: Color = Color.Unspecified,
    public val pattern: ChartPattern? = null,
    public val fraction: Float = 1f
) {
    init {
        require(fraction in 0f..1f) { "A block is filled from nought to one: $fraction" }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is StatusBlock &&
            name == other.name && color == other.color && pattern == other.pattern && fraction == other.fraction
    }

    override fun hashCode(): Int = listOf(name, color, pattern, fraction).hashCode()

    override fun toString(): String = "StatusBlock(name=$name)"
}

/**
 * A status tracker: a run of steps as a row of blocks, each in the colour of what was the case at it. The days a
 * service was up, the builds that passed: where the bad ones are is seen at a glance, and which they were is read
 * by pointing at them.
 *
 * The [blocks] stand side by side from where lines start, each as wide as an even share of the row. The name of
 * the block that is pointed at is written under the row, beside a patch of its colour, unless [caption] says
 * otherwise; with a block pointed at, the others are drawn faint.
 *
 * **Pointing at a block.** A pointer over a block points at it; a finger does by a tap, and a tap on the block it
 * points at lets go of it. With the keyboard the row is one stop for Tab: the arrows go from block to block, Home
 * and End to the first and the last, and Escape lets go. The block is told to [state], as a selection whose `x` is
 * its place counted from nought. A press, Enter or Space on it calls [onSelect].
 *
 * **A marked range.** A line under the blocks of [highlighted] marks them as the ones that are meant, as the two weeks
 * a page shows of the month the row stands for. It is no selection: pointing at a block leaves it where it is.
 *
 * **To a screen reader** the row is its [description], then each block by its name, in the blocks' order. A row of more
 * than two hundred blocks is told by its description alone. What the keys go to is said as they go to it. A block that
 * is highlighted is said to be selected.
 *
 * In a language read from the right the first block stands at the right, and the arrows go the way they point.
 *
 * ```
 * PantrixStatusTracker(
 *     blocks = days.map { StatusBlock("${it.date}: ${it.status}", colorOf(it.status)) },
 *     description = "Uptime, last thirty days",
 *     tagKey = "uptime"
 * )
 * ```
 *
 * @param blocks the blocks, in the order they are read.
 * @param modifier the tracker's modifier.
 * @param caption whether the name of the block that is pointed at is written under the row. The line's room is kept
 *   whether a block is pointed at or not, so that the row does not move.
 * @param export what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the
 *   chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such
 *   button. The line under the row is not in it.
 * @param state what the reader points at: the tracker's own where none is given.
 * @param description what the row shows, in a few words, for a screen reader.
 * @param onSelect called with the place of the block that is pressed, counted from nought.
 * @param style this tracker's own geometry: the fields set here, with the theme's for the rest.
 * @param colors this tracker's own colours, where they are not the theme's.
 * @param highlighted the places of the blocks a line is drawn under, counted from nought, or null for none: what of
 *   the range the row has no blocks for is left out. The line is in the first of the chart's colours
 *   (`ChartColors.series`), and its room is kept while a range is given, so that the row does not move as it changes.
 * @param tagKey the tracker's automation key: the tracker is `StatusTracker_<tagKey>`, its row
 *   `StatusTracker_<tagKey>.Blocks`, a block `StatusTracker_<tagKey>.Block_<number>` counted from one and the line
 *   under the row `StatusTracker_<tagKey>.Caption`. A press on a block is reported as a `StatusTracker` `select`
 *   event with the block's number. Nothing of the names is reported.
 */
@PantrixComponent(
    name = "StatusTracker",
    category = "chart",
    description = "A run of steps as a row of coloured blocks, with the name of the block that is pointed at " +
        "written under it, reachable by keys and by a screen reader.",
    keywords = ["uptime", "status bar", "health history", "timeline blocks", "incident history"]
)
@PantrixExample(
    title = "The days a service was up",
    code = """
PantrixStatusTracker(
    blocks = days.map { StatusBlock(it.summary, colorOf(it.status)) },
    description = stringResource(R.string.uptime_last_thirty_days),
    tagKey = "uptime"
)
"""
)
@PantrixExample(
    title = "Opening a step when its block is pressed",
    code = """
PantrixStatusTracker(
    blocks = builds.map { StatusBlock(it.title, colorOf(it.result)) },
    caption = false,
    onSelect = { openBuild(builds[it]) },
    tagKey = "builds"
)
"""
)
@PantrixExample(
    title = "Days that are partly full, and the week on show marked",
    code = """
PantrixStatusTracker(
    blocks = days.map { StatusBlock(it.summary, PantrixTheme.colors.success.color, fraction = it.taken) },
    highlighted = 7..13,
    description = stringResource(R.string.places_taken),
    tagKey = "month"
)
"""
)
@Composable
public fun PantrixStatusTracker(
    blocks: List<StatusBlock>,
    modifier: Modifier = Modifier,
    caption: Boolean = true,
    export: ChartExport? = null,
    state: ChartState = rememberChartState(),
    description: String? = null,
    onSelect: ((Int) -> Unit)? = null,
    style: ChartStyle? = null,
    colors: ChartColors? = null,
    highlighted: IntRange? = null,
    tagKey: String? = null
) {
    val tag = rememberPantrixTestTag("StatusTracker", tagKey = tagKey)
    val resolved = PantrixTheme.style(ChartStyle, style)
    val paint = colors.orTheme()
    val patterns = resolved.drawsPatterns()
    val look = remember(resolved, paint, tag, patterns) { ChartLook(resolved, paint, tag, patterns = patterns) }
    val pointed = pointedBlock(state.selection, blocks.size)
    val report = rememberChartReport(tag, "StatusTracker", what = "block")
    // Kept while nothing of it changes: the boxes a screen reader finds the blocks by, as many as two hundred, are
    // then not composed again each time the pointer goes on to the next block.
    val pointing = remember(state, onSelect, report) { TrackerPointing(state, onSelect, report) }
    val drawn = remember { DrawnSize() }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val tools = exportTools(export, look, report) { of ->
        of.picture(drawn.size, null) { drawTracker(blocks, highlighted, null, look, rtl) }
    }
    val whole = modifier.pantrixTestTag(tag).checkChartContrast(paint).semantics { isTraversalGroup = true }
    ChartWithTools(tools, resolved.labelGap, whole) { laid ->
        Column(
            modifier = laid,
            verticalArrangement = Arrangement.spacedBy(resolved.legendGap)
        ) {
            TrackerRow(
                blocks = blocks,
                highlighted = highlighted,
                pointing = pointing,
                look = look,
                description = description ?: PantrixTheme.strings.chart,
                drawn = drawn
            )
            if (caption) {
                TrackerCaption(pointed?.let { blocks[it] }, pointed?.let { blocks.patterns(look.patterns)[it] }, look)
            }
        }
    }
}

/**
 * The row of blocks: drawn in one piece, one stop for Tab, with a box on each block for a screen reader to find it
 * by. How large it is drawn is kept in [drawn].
 */
@Composable
private fun TrackerRow(
    blocks: List<StatusBlock>,
    highlighted: IntRange?,
    pointing: TrackerPointing,
    look: ChartLook,
    description: String,
    drawn: DrawnSize
) {
    val platform = PantrixTheme.platform
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val source = remember { MutableInteractionSource() }
    val hand = remember { TrackerHand(pointing) }
    SideEffect {
        hand.pointing = pointing
        hand.count = blocks.size
        hand.rtl = rtl
    }
    val pointed = pointedBlock(pointing.state.selection, blocks.size)
    Box(
        modifier = Modifier
            .pantrixTestTag(look.tag?.let { "$it.Blocks" })
            .fillMaxWidth()
            .height(look.style.trackerHeight + if (highlighted == null) 0.dp else MARK_GAP + MARK_THICKNESS)
            .onSizeChanged {
                hand.width = it.width.toFloat()
                drawn.size = it
            }
            .focusRing(source, PantrixTheme.shapes.sm, look.paint.ring, platform.focusRingWidth)
            .onFocusChanged { if (!it.isFocused) hand.leftByFocus() }
            .focusable(interactionSource = source)
            .onKeyEvent(hand::key)
            .pointerInput(hand) { followPointer(hand) }
            .pointerInput(hand) { detectTapGestures { hand.press(it) } }
            .semantics {
                contentDescription = description
                role = Role.Image
            }
            .drawBehind { drawTracker(blocks, highlighted, pointed, look, rtl) }
    ) {
        if (blocks.size <= MOST_TOLD) BlockBoxes(blocks, highlighted, pointing, look)
        SaidByKeys(source) { pointedBlock(hand.goneTo, blocks.size)?.let { blocks[it].name } }
    }
}

/** A mouse over the row points at the block under it, and lets go of it as it leaves the row. */
private suspend fun PointerInputScope.followPointer(hand: TrackerHand) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull() ?: continue
            hand.mouse = change.type == PointerType.Mouse
            if (hand.mouse) {
                when (event.type) {
                    PointerEventType.Move, PointerEventType.Enter -> hand.hover(change.position)
                    PointerEventType.Exit -> hand.left()
                }
            }
        }
    }
}

/**
 * The boxes a screen reader finds the blocks by: one over each block, which says the block's name. They are drawn
 * as nothing and take no press of a pointer, which goes through them to the row.
 */
@Composable
private fun BlockBoxes(
    blocks: List<StatusBlock>,
    highlighted: IntRange?,
    pointing: TrackerPointing,
    look: ChartLook
) {
    // As tall as the blocks: the line of the ones that are highlighted is under them, and is nobody's.
    Row(Modifier.fillMaxWidth().height(look.style.trackerHeight)) {
        blocks.forEachIndexed { index, block ->
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .pantrixTestTag(look.tag?.let { "$it.Block_${index + 1}" })
                    .semantics {
                        contentDescription = block.name
                        if (highlighted != null && index in highlighted) selected = true
                        val call = pointing.onSelect
                        if (call != null) {
                            onClick {
                                pointing.state.selection = ChartSelection(index)
                                call(index)
                                pointing.report.selected("${index + 1}")
                                true
                            }
                        }
                    }
            )
        }
    }
}

/**
 * The line under the row: the name of the block that is pointed at beside a patch of its colour, and the line's
 * room with nothing in it while none is. It is for the eye: a screen reader has the block's own box.
 */
@Composable
private fun TrackerCaption(
    block: StatusBlock?,
    pattern: ChartPattern?,
    look: ChartLook
) {
    Row(
        modifier = Modifier
            .pantrixTestTag(look.tag?.let { "$it.Caption" })
            .clearAndSetSemantics { },
        horizontalArrangement = Arrangement.spacedBy(look.style.swatchGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (block != null) {
            val swatch = Swatch(patch = true, pattern = pattern ?: ChartPattern.None)
            SwatchBox(swatch, block.color.takeOrElse { look.paint.grid }, look.style, look.paint.ground)
        }
        PantrixText(
            text = block?.name.orEmpty(),
            style = PantrixTheme.typography.footnote,
            color = look.paint.label,
            maxLines = 1
        )
    }
}

/** The blocks, the one that is [pointed] at in full, and the line under those of the range that is [highlighted]. */
private fun DrawScope.drawTracker(
    blocks: List<StatusBlock>,
    highlighted: IntRange?,
    pointed: Int?,
    look: ChartLook,
    rtl: Boolean
) {
    drawBlocks(blocks, pointed, look, rtl)
    // As much of the range as the row has blocks for.
    val marked = highlighted?.let { it.first.coerceAtLeast(0)..it.last.coerceAtMost(blocks.lastIndex) }
    if (marked == null || marked.isEmpty()) return
    val first = blockRect(marked.first, blocks.size, look, rtl)
    val last = blockRect(marked.last, blocks.size, look, rtl)
    val left = minOf(first.left, last.left)
    val thickness = MARK_THICKNESS.toPx()
    drawRoundRect(
        color = look.paint.of(0, Color.Unspecified),
        topLeft = Offset(left, first.bottom + MARK_GAP.toPx()),
        size = Size(maxOf(first.right, last.right) - left, thickness),
        cornerRadius = CornerRadius(thickness / 2f)
    )
}

/** Where the block [index] of [count] stands: as tall as the style has a tracker, whatever is drawn under it. */
private fun DrawScope.blockRect(
    index: Int,
    count: Int,
    look: ChartLook,
    rtl: Boolean
): Rect {
    val row = Size(size.width, look.style.trackerHeight.toPx())
    return bandRect(index, count, row, look.style.barGap.toPx(), rtl)
}

/**
 * The blocks, each in its colour, or in the grid's where it names none, with round corners, cut with its texture. One
 * that is not full is in its own colour as far up as it is filled, and in the grid's over that. With a block [pointed]
 * at, the others are drawn faint.
 */
private fun DrawScope.drawBlocks(
    blocks: List<StatusBlock>,
    pointed: Int?,
    look: ChartLook,
    rtl: Boolean
) {
    val patterns = blocks.patterns(look.patterns)
    blocks.forEachIndexed { index, block ->
        val rect = blockRect(index, blocks.size, look, rtl)
        val radius = CornerRadius(minOf(look.style.barRadius.toPx(), rect.width / 2f))
        val strength = if (pointed == null || pointed == index) 1f else FAINT
        val filled = {
            val color = block.color.takeOrElse { look.paint.grid }
            drawRoundRect(color.fainter(strength), rect.topLeft, rect.size, radius)
            drawPattern(patterns[index], Path().apply { addRoundRect(RoundRect(rect, radius)) }, look.paint.ground)
        }
        if (block.fraction == 1f) {
            filled()
        } else {
            // The two parts meet on a pixel's edge, and neither is drawn under the other: a faint one would show it.
            val level = (rect.bottom - rect.height * block.fraction).roundToInt().toFloat()
            clipRect(bottom = level) {
                drawRoundRect(look.paint.grid.fainter(strength), rect.topLeft, rect.size, radius)
            }
            clipRect(top = level) { filled() }
        }
    }
}

/** This colour with [strength] of its own strength left. */
private fun Color.fainter(strength: Float): Color = if (strength == 1f) this else copy(alpha = alpha * strength)

/**
 * The textures of the blocks: each its own, and where it names none, the turn of its colour among the row's colours
 * in the order they first come, where the tracker [draws] patterns.
 */
internal fun List<StatusBlock>.patterns(draws: Boolean): List<ChartPattern> {
    val colors = map { it.color }.distinct()
    return map { block -> patternOf(colors.indexOf(block.color), block.pattern, draws) }
}

/** How many blocks are told one by one at the most: a screen reader is not given a thousand stops. */
private const val MOST_TOLD = 200

/** How far under the blocks the line of those that are highlighted runs, and how thick it is. */
private val MARK_GAP = 3.dp
private val MARK_THICKNESS = 2.dp

/** How much of its colour a block is drawn in while another is pointed at. */
private const val FAINT = 0.45f

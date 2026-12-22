package com.pantrixui.android.components.date.elasticdatepicker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.divider.lineWhereItStands
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.link.PantrixLink
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.inputs.textfield.typed
import com.pantrixui.android.components.overlay.select.PantrixSelect
import com.pantrixui.android.components.overlay.select.SelectOption
import com.pantrixui.android.foundation.date.PantrixTimePoint.Absolute
import com.pantrixui.android.foundation.date.PantrixTimePoint.Now
import com.pantrixui.android.foundation.date.PantrixTimePoint.Relative
import com.pantrixui.android.foundation.date.PantrixTimeRange
import com.pantrixui.android.foundation.date.PantrixTimeUnit
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.platform.numberKeyboardOptions
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.typography.LocalPantrixTextStyle
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/**
 * A panel of a picker's own in its quick menu, after Elastic UI's custom quick select panels: [title] over [content],
 * with a line between it and the menu's other parts.
 *
 * @property title what the panel is called, a heading over it.
 * @property content what the panel holds. What is chosen in it is the caller's to hand over.
 */
@Immutable
public class ElasticQuickPanel(
    public val title: String,
    public val content: @Composable () -> Unit
)

/**
 * The parts of a picker's quick menu, for a menu in an order of the caller's own, after Elastic UI's custom quick
 * select render. Each part stands where it is called, and the menu draws a line between each two; a part with nothing
 * to show, the ranges used lately where there are none, takes no room and no line. A part left out is not in the
 * menu.
 */
@Stable
public interface ElasticQuickMenuScope {
    /** The last or the next amount of a unit, ‹ and › to move the range by its length, and Apply. */
    @Composable
    public fun QuickSelect()

    /** The ranges the picker offers by name, in two columns. */
    @Composable
    public fun CommonlyUsed()

    /** The ranges used lately, the latest first, where there are any. */
    @Composable
    public fun RecentlyUsed()

    /** The picker's own panels, `customQuickPanels`, each a part of its own. */
    @Composable
    public fun CustomPanels()

    /** The refresh by itself, where the picker takes a change of it. */
    @Composable
    public fun AutoRefresh()

    /** A panel of the caller's own: [title] over [content]. */
    @Composable
    public fun Panel(
        title: String,
        content: @Composable () -> Unit
    )
}

/**
 * The quick menu: its parts in the caller's order where it gave one, and otherwise in Elastic UI's: the quick select,
 * the ranges offered by name in two columns, those used lately, the picker's own panels and the refresh by itself,
 * a line between each two. A choice of a range in it is handed over at once and closes it; ‹ and › move the range and
 * keep it open. A picker that is only its refresh by itself has that alone.
 */
@Composable
internal fun QuickMenu(
    model: ElasticModel,
    acts: ElasticActs
) {
    val parts = QuickMenuParts(model, acts)
    val own = model.options.quickMenu
    Parts {
        when {
            model.options.layout == ElasticDatePickerLayout.AutoRefreshOnly -> {
                parts.AutoRefresh()
            }

            own != null -> {
                parts.own()
            }

            else -> {
                parts.QuickSelect()
                parts.CommonlyUsed()
                parts.RecentlyUsed()
                parts.CustomPanels()
                parts.AutoRefresh()
            }
        }
    }
}

/** The quick menu's parts, on the model drawn last. */
private class QuickMenuParts(
    private val model: ElasticModel,
    private val acts: ElasticActs
) : ElasticQuickMenuScope {
    @Composable
    override fun QuickSelect() = QuickSelect(model, acts)

    @Composable
    override fun CommonlyUsed() {
        if (model.options.commonlyUsed.isNotEmpty()) CommonlyUsed(model, acts)
    }

    @Composable
    override fun RecentlyUsed() {
        if (model.options.recentlyUsed?.ranges.orEmpty().isNotEmpty()) RecentlyUsed(model, acts)
    }

    @Composable
    override fun CustomPanels() {
        model.options.customQuickPanels.forEach { panel -> Panel(panel.title, panel.content) }
    }

    @Composable
    override fun AutoRefresh() = AutoRefreshSection(model, acts)

    @Composable
    override fun Panel(
        title: String,
        content: @Composable () -> Unit
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
            SectionName(title)
            content()
        }
    }
}

/**
 * The quick menu's parts one under another, a line between each two with the menu's gap on either side of it. The
 * parts are the caller's to order and leave out, so the lines are the column's, drawn where it placed the parts, and
 * not the parts' own.
 */
@Composable
private fun Parts(content: @Composable () -> Unit) {
    val gap = PantrixTheme.spacing.md
    val colour = lineWhereItStands()
    val lines = remember { LinesBetween() }
    Layout(
        content = content,
        modifier = Modifier.fillMaxWidth().drawBehind {
            val thick = LINE.toPx()
            lines.tops.forEach { top -> drawRect(colour, Offset(0f, top.toFloat()), Size(size.width, thick)) }
        }
    ) { measurables, constraints ->
        val space = gap.roundToPx()
        val thick = LINE.roundToPx()
        val placed = measurables.map { it.measure(constraints.copy(minHeight = 0)) }.filter { it.height > 0 }
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else placed.maxOfOrNull { it.width } ?: 0
        val height = placed.sumOf { it.height } + (placed.size - 1).coerceAtLeast(0) * (2 * space + thick)
        layout(width, height) {
            val tops = mutableListOf<Int>()
            var top = 0
            placed.forEachIndexed { index, part ->
                if (index > 0) {
                    tops += top + space
                    top += 2 * space + thick
                }
                part.placeRelative(0, top)
                top += part.height
            }
            lines.tops = tops
        }
    }
}

/** Where the lines between the quick menu's parts are, as they were last placed: what is drawn after placing. */
private class LinesBetween {
    var tops: List<Int> = emptyList()
}

/**
 * The last or the next amount of a unit and Apply, in one row ([QuickSelectRow]); it starts at the
 * range on show where that is such a range, and at the last 15 minutes where not. ‹ and › move the range on show back
 * and on by its own length, as moments.
 */
@Composable
private fun QuickSelect(
    model: ElasticModel,
    acts: ElasticActs
) {
    val strings = PantrixTheme.strings
    val start = remember(model.range) { quickOf(model.range) }
    var last by remember(model.range) { mutableStateOf(start.last) }
    var typed by remember(model.range) { mutableStateOf(start.amount.toString()) }
    var unit by remember(model.range) { mutableStateOf(start.unit) }
    val amount = typed.toIntOrNull()?.takeIf { it > 0 }
    val enabled = model.options.enabled
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        QuickSelectHeader(model, acts)
        QuickSelectRow(
            direction = {
                PantrixSelect(
                    options = listOf(SelectOption(true, strings.lastTime), SelectOption(false, strings.nextTime)),
                    selected = last,
                    onSelect = { last = it },
                    enabled = enabled,
                    contentDescription = strings.timeTense,
                    tagKey = model.derived("direction")
                )
            },
            amount = {
                PantrixTextField(
                    value = typed,
                    onValueChange = { text -> typed = text.filter(Char::isDigit).take(AMOUNT_DIGITS) },
                    enabled = enabled,
                    showCharacterCount = false,
                    keyboardOptions = remember { numberKeyboardOptions(ImeAction.Done) },
                    // A few digits: the field's own room at its sides would take most of the row's share.
                    style = TextFieldStyle(horizontalPadding = PantrixTheme.spacing.sm),
                    contentDescription = strings.timeValue,
                    tagKey = model.derived("amount")
                )
            },
            unit = {
                PantrixSelect(
                    options = PantrixTimeUnit.entries.map { SelectOption(it, strings.timeWords.unit(it, amount ?: 0)) },
                    selected = unit,
                    onSelect = { unit = it },
                    enabled = enabled,
                    contentDescription = strings.timeUnit,
                    tagKey = model.derived("unit")
                )
            },
            apply = { inWords ->
                QuickApply(model, inWords, enabled && amount != null) {
                    amount?.let { acts.apply(quickRange(last, it, unit), true) }
                }
            },
            applyInWords = panelButtonWidth(strings.apply),
            shown = boxesOf(if (last) strings.lastTime else strings.nextTime, strings.timeWords.unit(unit, amount ?: 0))
        )
    }
}

/**
 * The quick select's direction, amount, unit and Apply, a gap apart, in one row centred on its height, as Elastic UI
 * has them. Apply is as wide as its word, and the other three share what it leaves in the measure of what each needs:
 * the selects what their longest option does in the box and in a row of the list, which is as wide as the box, and the
 * amount [AMOUNT_LEAST].
 *
 * It is the room that decides. Where the four do not have what they need, Apply is its tick alone ([applyInWords] is
 * how wide its word makes it), and the selects have less than they need: each keeps what the words it [shown] take in
 * its box, the unit's first, and where the room is less than that the direction's words are cut. A phone 360 wide
 * does that in English, and in Turkish one 411 wide, whose "Önümüzdeki" is the longest of the next and the last. Only
 * the Apply that is shown is composed: a screen reader hears one. The row is a `SubcomposeLayout`, which answers no
 * questions of its intrinsic size.
 */
@Composable
private fun QuickSelectRow(
    direction: @Composable () -> Unit,
    amount: @Composable () -> Unit,
    unit: @Composable () -> Unit,
    apply: @Composable (inWords: Boolean) -> Unit,
    applyInWords: Int,
    shown: IntArray
) {
    val gap = PantrixTheme.spacing.sm
    SubcomposeLayout(Modifier.fillMaxWidth()) { constraints ->
        val space = gap.roundToPx()
        val directions = subcompose(QuickPart.Direction, direction).first()
        val amounts = subcompose(QuickPart.Amount, amount).first()
        val units = subcompose(QuickPart.Unit, unit).first()
        val wants = intArrayOf(
            directions.maxIntrinsicWidth(Constraints.Infinity),
            AMOUNT_LEAST.roundToPx(),
            units.maxIntrinsicWidth(Constraints.Infinity)
        )
        val oneRow = wants.sum() + applyInWords + GAPS * space
        // Asked how wide it would be, the row is as wide as its parts want.
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else oneRow
        val inWords = oneRow <= width
        val applied = subcompose(if (inWords) QuickPart.ApplyInWords else QuickPart.ApplyTick) {
            apply(inWords)
        }.first().measure(Constraints())
        val room = (width - applied.width - GAPS * space).coerceAtLeast(0)
        val widths = if (room >= wants.sum()) shares(wants, room) else squeezed(wants, shown, room)
        val controls = listOf(directions, amounts, units).mapIndexed { index, part ->
            part.measure(Constraints.fixedWidth(widths[index]))
        }
        val line = maxOf(controls.maxOf { it.height }, applied.height)
        layout(width, line) {
            var x = 0
            controls.forEach { part ->
                part.placeRelative(x, (line - part.height) / 2)
                x += part.width + space
            }
            applied.placeRelative(x, (line - applied.height) / 2)
        }
    }
}

/** The quick select's Apply: its word where [inWords], and its tick alone, named by the word, where not. */
@Composable
private fun QuickApply(
    model: ElasticModel,
    inWords: Boolean,
    enabled: Boolean,
    onApply: () -> Unit
) {
    val words = PantrixTheme.strings.apply
    val key = model.derived("quick_apply")
    if (inWords) {
        PanelButton(text = words, onClick = onApply, enabled = enabled, tagKey = key)
    } else {
        PanelIconButton(icon = PantrixIcons.Check, name = words, onClick = onApply, enabled = enabled, tagKey = key)
    }
}

/** The quick select's parts, as its row composes them. */
private enum class QuickPart { Direction, Amount, Unit, ApplyInWords, ApplyTick }

/**
 * How wide a select's box is for each of [words], in pixels: the words in the type its field types in, its room at
 * its start, and its chevron's slot at its end.
 */
@Composable
private fun boxesOf(vararg words: String): IntArray {
    val box = PantrixTheme.style(TextFieldStyle)
    val type = box.typed()
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val asked = words.toList()
    val icon = box.iconSize.toDp()
    return remember(asked, box, type, measurer, density, icon) {
        // The box's room at its start, the words, the room beside the slot and the slot: the icon and its padding.
        val around = with(density) {
            box.horizontalPadding.roundToPx() * 2 + icon.roundToPx() + box.iconPadding.roundToPx()
        }
        IntArray(asked.size) { measurer.measure(asked[it], type, maxLines = 1, density = density).size.width + around }
    }
}

/**
 * The widths of the direction, the amount and the unit in a [room] less than they [wants]. The amount keeps its own.
 * Each select keeps what the words it [shown] (the direction's, then the unit's) take, the unit's first, and the two
 * share what is left over in the measure of what each wants past that; where the room is less, the direction has
 * what the unit leaves.
 */
internal fun squeezed(
    wants: IntArray,
    shown: IntArray,
    room: Int
): IntArray {
    val amount = minOf(wants[1], room)
    val rest = room - amount
    val direction = minOf(shown[0], wants[0])
    val unit = minOf(shown[1], wants[2])
    if (rest < direction + unit) {
        val kept = minOf(unit, rest)
        return intArrayOf(rest - kept, amount, kept)
    }
    val over = (wants[0] - direction) + (wants[2] - unit)
    val spare = (rest - direction - unit).toLong()
    val first = direction + (spare * (wants[0] - direction) / over.coerceAtLeast(1)).toInt()
    return intArrayOf(first, amount, rest - first)
}

/**
 * The widths of the direction, the amount and the unit in [room]: shares of it in the measure of what each [wants],
 * the amount's what the other two leave of it.
 */
internal fun shares(
    wants: IntArray,
    room: Int
): IntArray {
    val wanted = wants.sum().coerceAtLeast(1)
    val first = (wants[0].toLong() * room / wanted).toInt()
    val last = (wants[2].toLong() * room / wanted).toInt()
    return intArrayOf(first, room - first - last, last)
}

/** The quick select's name, and ‹ and ›, which move the range on show by its own length and keep the menu open. */
@Composable
private fun QuickSelectHeader(
    model: ElasticModel,
    acts: ElasticActs
) {
    val strings = PantrixTheme.strings
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        SectionName(strings.quickSelect, Modifier.weight(1f))
        PantrixIconButton(
            imageVector = PantrixIcons.ChevronBack,
            contentDescription = strings.previousTimeWindow,
            onClick = { model.moved(-1)?.let { acts.apply(it, false) } },
            enabled = model.options.enabled,
            tagKey = model.derived("previous")
        )
        PantrixIconButton(
            imageVector = PantrixIcons.ChevronForward,
            contentDescription = strings.nextTimeWindow,
            onClick = { model.moved(1)?.let { acts.apply(it, false) } },
            enabled = model.options.enabled,
            tagKey = model.derived("next")
        )
    }
}

/**
 * The ranges offered by name, in two columns, the first half in the first: each a link that hands it over. They are
 * laid out a row of two at a time, so that a name on two lines makes its row taller and the next two stay level.
 */
@Composable
private fun CommonlyUsed(
    model: ElasticModel,
    acts: ElasticActs
) {
    val ranges = model.options.commonlyUsed
    val half = (ranges.size + 1) / 2
    val row = linkRow()
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
        SectionName(PantrixTheme.strings.commonlyUsed)
        // A link is a row tall: the rows need no gap of their own.
        Column {
            for (index in 0 until half) {
                Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
                    for (each in listOf(index, index + half)) {
                        Box(Modifier.weight(1f)) {
                            if (each < ranges.size) {
                                RangeLink(
                                    words = ranges[each].label,
                                    row = row,
                                    enabled = model.options.enabled,
                                    tagKey = model.derived("commonly_used_$each")
                                ) { acts.apply(ranges[each].range, true) }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** The ranges used lately, the latest first, each in words, a link that hands it over. */
@Composable
private fun RecentlyUsed(
    model: ElasticModel,
    acts: ElasticActs
) {
    val ranges = model.options.recentlyUsed?.ranges.orEmpty()
    val row = linkRow()
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
        SectionName(PantrixTheme.strings.recentlyUsed)
        Column {
            ranges.forEachIndexed { index, range ->
                RangeLink(
                    words = model.wording.range(range, model.options.commonlyUsed),
                    row = row,
                    enabled = model.options.enabled,
                    tagKey = model.derived("recently_used_$index")
                ) { acts.apply(range, true) }
            }
        }
    }
}

/**
 * How tall a row of the quick menu's ranges is at the least: a line of its words and the theme's `sm`, 28dp, as close
 * as Elastic UI sets its links.
 */
@Composable
private fun linkRow(): Dp =
    with(LocalDensity.current) { LocalPantrixTextStyle.current.lineHeight.toDp() } + PantrixTheme.spacing.sm

/**
 * A range of the quick menu as a link that hands it over, in a [row] of its own: at least that tall, and as tall as
 * its words where they take two lines. It is laid out no taller, and Compose takes a touch beside it within Android's
 * touch target.
 */
@Composable
private fun RangeLink(
    words: String,
    row: Dp,
    enabled: Boolean,
    tagKey: String?,
    onClick: () -> Unit
) {
    PantrixLink(
        text = words,
        onClick = onClick,
        modifier = Modifier.heightIn(min = row),
        style = LocalPantrixTextStyle.current,
        color = Color.Unspecified,
        enabled = enabled,
        tagKey = tagKey,
        touchTarget = 0.dp
    )
}

/** A section's name over it. */
@Composable
internal fun SectionName(
    name: String,
    modifier: Modifier = Modifier
) {
    PantrixText(
        text = name,
        modifier = modifier,
        style = PantrixTheme.typography.label.copy(fontWeight = FontWeight.SemiBold),
        role = TextRole.Heading(SECTION_LEVEL)
    )
}

/** What a quick select starts at: a direction, an amount and a unit. */
internal class Quick(
    val last: Boolean,
    val amount: Int,
    val unit: PantrixTimeUnit
)

/** The quick select of [range] where it is the last or the next amount of a unit, and the last 15 minutes where not. */
internal fun quickOf(range: PantrixTimeRange): Quick {
    val start = range.start
    val end = range.end
    return when {
        end == Now && start is Relative && start.amount < 0 && start.roundTo == null -> {
            Quick(last = true, amount = abs(start.amount), unit = start.unit)
        }

        start == Now && end is Relative && end.amount > 0 && end.roundTo == null -> {
            Quick(last = false, amount = end.amount, unit = end.unit)
        }

        else -> {
            Quick(last = true, amount = DEFAULT_AMOUNT, unit = PantrixTimeUnit.Minutes)
        }
    }
}

/** The range a quick select makes: the last [amount] [unit]s to now, or from now the next. */
internal fun quickRange(
    last: Boolean,
    amount: Int,
    unit: PantrixTimeUnit
): PantrixTimeRange = if (last) {
    PantrixTimeRange(Relative(-amount, unit), Now)
} else {
    PantrixTimeRange(Now, Relative(amount, unit))
}

/**
 * The range on show moved [times] its own length on, back where less than nought, as moments: from 14:00 to 14:15 one
 * back is from 13:45 to 14:00, and today one back is yesterday. Null where the range is out of order.
 */
internal fun ElasticModel.moved(times: Int): PantrixTimeRange? {
    val read = drafted.resolve(now, firstDayOfWeek, offsetAt) ?: return null
    // A rounded end is a unit's last millisecond: the length is taken to the second, a whole day for today.
    val length = ((read.endInclusive - read.start) + HALF_A_SECOND).inWholeSeconds.coerceAtLeast(1).seconds * times
    return PantrixTimeRange(Absolute(read.start + length), Absolute(read.endInclusive + length))
}

private val HALF_A_SECOND = 500.milliseconds

/** What the quick select's amount needs: two digits and the field's narrowed room. */
private val AMOUNT_LEAST = 40.dp

/** The line between two parts of the quick menu. */
private val LINE = 1.dp

/** Between the four controls of the quick select. */
private const val GAPS = 3

private const val AMOUNT_DIGITS = 4
private const val DEFAULT_AMOUNT = 15
private const val SECTION_LEVEL = 3

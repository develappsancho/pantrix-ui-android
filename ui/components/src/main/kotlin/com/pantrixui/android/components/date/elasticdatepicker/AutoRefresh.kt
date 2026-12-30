package com.pantrixui.android.components.date.elasticdatepicker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.overlay.select.PantrixSelect
import com.pantrixui.android.components.overlay.select.SelectOption
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.date.PantrixTimeUnit
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.platform.numberKeyboardOptions
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.math.ceil
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * How often an elastic date picker reads its range again by itself, as Elastic UI's refresh interval: every [every]
 * [unit]s while it is not [paused]. The picker counts the time and does what Refresh does at each turn: `onRefresh`,
 * which is waited for before the next turn is counted, or the same range handed over where it has none.
 *
 * @property every how many [unit]s come between two refreshes; one at least.
 * @property unit what [every] counts.
 * @property paused whether it waits: the picker counts nothing.
 * @throws IllegalArgumentException where [every] is less than one.
 */
@Immutable
public data class PantrixAutoRefresh(
    public val every: Int,
    public val unit: AutoRefreshUnit = AutoRefreshUnit.Seconds,
    public val paused: Boolean = true
) {
    init {
        require(every >= 1) { "A refresh by itself comes every one unit at least: $every" }
    }

    /** How long the picker waits between two refreshes. */
    public val interval: Duration
        get() = when (unit) {
            AutoRefreshUnit.Seconds -> every.seconds
            AutoRefreshUnit.Minutes -> every.minutes
            AutoRefreshUnit.Hours -> every.hours
        }
}

/** What a refresh by itself is counted in. */
public enum class AutoRefreshUnit {
    /** Seconds. */
    Seconds,

    /** Minutes. */
    Minutes,

    /** Hours. */
    Hours
}

/** The unit of time a refresh's unit is: its words are those of a unit of time. */
internal val AutoRefreshUnit.timeUnit: PantrixTimeUnit
    get() = when (this) {
        AutoRefreshUnit.Seconds -> PantrixTimeUnit.Seconds
        AutoRefreshUnit.Minutes -> PantrixTimeUnit.Minutes
        AutoRefreshUnit.Hours -> PantrixTimeUnit.Hours
    }

/** [refresh]'s interval written short, in the language's digits: "5 s", "5 dk". */
internal fun PantrixStrings.short(refresh: PantrixAutoRefresh): String {
    val unit = when (refresh.unit) {
        AutoRefreshUnit.Seconds -> secondsShort
        AutoRefreshUnit.Minutes -> minutesShort
        AutoRefreshUnit.Hours -> hoursShort
    }
    return "${number(refresh.every)} $unit"
}

/** [refresh]'s interval in words, in the language's digits: "5 seconds", "5 saniye". */
internal fun PantrixStrings.inWords(refresh: PantrixAutoRefresh): String =
    "${number(refresh.every)} ${timeWords.unit(refresh.unit.timeUnit, refresh.every)}"

/**
 * The refresh a picker's menu starts at where it was given none: one second, as Elastic UI's, or the least one that
 * is no shorter than [least], in the largest unit it is a whole number of.
 */
internal fun startingRefresh(least: Duration): PantrixAutoRefresh = when {
    least <= 1.seconds -> PantrixAutoRefresh(every = 1)
    least < 1.minutes -> PantrixAutoRefresh(every = ceil(least / 1.seconds).toInt())
    least < 1.hours -> PantrixAutoRefresh(every = ceil(least / 1.minutes).toInt(), unit = AutoRefreshUnit.Minutes)
    else -> PantrixAutoRefresh(every = ceil(least / 1.hours).toInt(), unit = AutoRefreshUnit.Hours)
}

/**
 * The quick menu's refresh by itself, as Elastic UI's: a switch that turns it on, before how many of a unit come
 * between two refreshes. Each change is handed over at once. An amount of nothing, or a refresh shorter than the
 * picker's least, draws the amount as wrong and changes nothing. Nothing of it where the picker takes no change of it.
 */
@Composable
internal fun AutoRefreshSection(
    model: ElasticModel,
    acts: ElasticActs
) {
    val change = acts.changeAutoRefresh ?: return
    val strings = PantrixTheme.strings
    val least = model.options.minAutoRefresh
    val refresh = model.options.autoRefresh ?: startingRefresh(least)
    var typed by remember(refresh, strings.digits) { mutableStateOf(strings.number(refresh.every)) }
    var unit by remember(refresh) { mutableStateOf(refresh.unit) }
    val amount = typed.toIntOrNull()?.takeIf { it >= 1 }
    // What the amount and the unit make, where that is a refresh the picker takes.
    val made = amount?.let { PantrixAutoRefresh(it, unit, refresh.paused) }?.takeIf { it.interval >= least }
    val enabled = model.options.enabled
    AutoRefreshRow(
        switch = {
            PantrixSwitchButton(
                checked = !refresh.paused,
                onCheckedChange = { on -> change((made ?: refresh).copy(paused = !on)) },
                enabled = enabled,
                label = strings.refreshEvery,
                tagKey = model.derived("auto_refresh")
            )
        },
        amount = {
            PantrixTextField(
                value = typed,
                onValueChange = { text ->
                    typed = strings.amountTyped(text)
                    typed.toIntOrNull()?.takeIf { it >= 1 }?.let { PantrixAutoRefresh(it, unit, refresh.paused) }
                        ?.takeIf { it.interval >= least && it != refresh }
                        ?.let(change)
                },
                enabled = enabled,
                error = made == null,
                showCharacterCount = false,
                keyboardOptions = remember { numberKeyboardOptions(ImeAction.Done) },
                style = TextFieldStyle(horizontalPadding = PantrixTheme.spacing.sm),
                contentDescription = strings.refreshEvery + strings.listSeparator + strings.timeValue,
                tagKey = model.derived("auto_refresh_amount")
            )
        },
        unit = {
            PantrixSelect(
                options = AutoRefreshUnit.entries.map {
                    SelectOption(it, strings.timeWords.unit(it.timeUnit, amount ?: refresh.every))
                },
                selected = unit,
                onSelect = { chosen ->
                    unit = chosen
                    amount?.let { PantrixAutoRefresh(it, chosen, refresh.paused) }
                        ?.takeIf { it.interval >= least && it != refresh }
                        ?.let(change)
                },
                enabled = enabled,
                contentDescription = strings.refreshEvery + strings.listSeparator + strings.timeUnit,
                tagKey = model.derived("auto_refresh_unit")
            )
        }
    )
}

/**
 * The switch, the amount and the unit of a refresh by itself, a gap apart: in one row where all three have what they
 * need, the switch as wide as its words and the other two sharing the rest in the measure of what each needs; where
 * not, the switch on a line of its own and the two under it.
 */
@Composable
private fun AutoRefreshRow(
    switch: @Composable () -> Unit,
    amount: @Composable () -> Unit,
    unit: @Composable () -> Unit
) {
    val gap = PantrixTheme.spacing.sm
    Layout(contents = listOf(switch, amount, unit), modifier = Modifier.fillMaxWidth()) { parts, constraints ->
        val (switches, amounts, units) = parts
        val space = gap.roundToPx()
        val switched = switches.first().measure(Constraints())
        val wants = intArrayOf(0, AMOUNT_LEAST.roundToPx(), units.first().maxIntrinsicWidth(Constraints.Infinity))
        val oneRow = switched.width + wants.sum() + 2 * space
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else oneRow
        val fits = oneRow <= width
        val room = (if (fits) width - switched.width - 2 * space else width - space).coerceAtLeast(0)
        // The amount and the unit share the room as the quick select's do: the first share, nothing, is no part.
        val widths = shares(wants, room)
        val amounted = amounts.first().measure(Constraints.fixedWidth(widths[1]))
        val united = units.first().measure(Constraints.fixedWidth(widths[2]))
        val pair = maxOf(amounted.height, united.height)
        val height = if (fits) maxOf(pair, switched.height) else switched.height + space + pair
        layout(width, height) {
            if (fits) {
                switched.placeRelative(0, (height - switched.height) / 2)
                amounted.placeRelative(switched.width + space, (height - amounted.height) / 2)
                united.placeRelative(switched.width + space + amounted.width + space, (height - united.height) / 2)
            } else {
                switched.placeRelative(0, 0)
                val top = switched.height + space
                amounted.placeRelative(0, top + (pair - amounted.height) / 2)
                united.placeRelative(amounted.width + space, top + (pair - united.height) / 2)
            }
        }
    }
}

/**
 * At the field's end while the range refreshes by itself: a line, and a button with the refresh's mark and how
 * often, written short, as Elastic UI's. A press opens the quick menu, where it is set. A screen reader hears it
 * named in words.
 */
@Composable
internal fun AutoRefreshBadge(
    model: ElasticModel,
    acts: ElasticActs
) {
    val refresh = model.options.autoRefresh?.takeIf { !it.paused && model.options.enabled } ?: return
    val strings = PantrixTheme.strings
    val source = remember { MutableInteractionSource() }
    val colour = model.wordsColor(model.paint.content)
    val shape = PantrixTheme.shapes.sm
    val name = strings.autoRefresh + strings.listSeparator + strings.inWords(refresh)
    Box(Modifier.width(1.dp).fillMaxHeight().background(model.paint.border))
    Row(
        modifier = Modifier
            .fillMaxHeight()
            .pantrixTestTag(rememberPartTestTag(model.tag, model.tagKey, part = "Button", key = "auto_refresh"))
            .focusRing(source, shape, focusRingWhereItStands(), PantrixTheme.platform.focusRingWidth, inset = true)
            .underAPointer(source, colour)
            .clickable(
                interactionSource = source,
                indication = pantrixPressIndicationWithColor(colour),
                onClick = { acts.open(ElasticOpen.QuickMenu) }
            )
            .clearAndSetSemantics {
                contentDescription = name
                role = Role.Button
            }
            .padding(horizontal = model.style.padding),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixIcon(
            imageVector = PantrixIcons.Refresh,
            contentDescription = null,
            size = BADGE_ICON,
            tint = model.wordsColor(model.paint.icon)
        )
        PantrixText(text = strings.short(refresh), style = PantrixTheme.typography.label, color = colour, maxLines = 1)
    }
}

private val BADGE_ICON = 16.dp
private val AMOUNT_LEAST = 40.dp

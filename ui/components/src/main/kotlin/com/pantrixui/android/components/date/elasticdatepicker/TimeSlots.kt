package com.pantrixui.android.components.date.elasticdatepicker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.date.PantrixTime
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * The times of a day by the half hour, as Elastic UI lists them beside its calendar: in a box of their own, on the
 * page's ground with rounded corners, as tall as it is given and scrolling through the rest, the one [selected] falls
 * in filled and in view when the list opens. A press chooses its time, to the minute.
 */
@Composable
internal fun TimeSlots(
    model: ElasticModel,
    part: ElasticEnd,
    selected: PantrixTime,
    onSelect: (PantrixTime) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = PantrixTheme.strings
    val marked = selected.hour * SLOTS_AN_HOUR + selected.minute / SLOT_MINUTES
    val list = rememberLazyListState(initialFirstVisibleItemIndex = (marked - ROWS_BEFORE).coerceAtLeast(0))
    LazyColumn(
        state = list,
        modifier = modifier
            .pantrixTestTag(rememberPartTestTag(model.tag, model.tagKey, part = "Times", key = part.key))
            .width(SLOT_WIDTH)
            .clip(PantrixTheme.shapes.md)
            .background(PantrixTheme.colors.background),
        contentPadding = PaddingValues(vertical = PantrixTheme.spacing.xs)
    ) {
        items(SLOTS) { index ->
            val time = PantrixTime(index / SLOTS_AN_HOUR, index % SLOTS_AN_HOUR * SLOT_MINUTES)
            Slot(
                model = model,
                words = strings.time(time.hour, time.minute, is24Hour = model.options.is24Hour),
                chosen = index == marked,
                tag = rememberPartTestTag(
                    model.tag,
                    model.tagKey,
                    part = "Time",
                    key = "${part.key}_${time.hour}_${time.minute}"
                ),
                onClick = { onSelect(time) }
            )
        }
    }
}

/**
 * A time of the list: its words in the middle of its row, a panel's row tall, filled where it is the one the end falls
 * in.
 */
@Composable
private fun Slot(
    model: ElasticModel,
    words: String,
    chosen: Boolean,
    tag: String?,
    onClick: () -> Unit
) {
    val colors = PantrixTheme.colors
    val source = remember { MutableInteractionSource() }
    val shape = PantrixTheme.shapes.sm
    val enabled = model.options.enabled
    val content = when {
        !enabled -> colors.textDisabled
        chosen -> colors.primary.onContainer
        else -> colors.textPrimary
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(panelRow())
            .pantrixTestTag(tag)
            .focusRing(source, shape, focusRingWhereItStands(), PantrixTheme.platform.focusRingWidth, inset = true)
            .padding(horizontal = PantrixTheme.spacing.xs, vertical = PantrixTheme.spacing.xs / 2)
            .clip(shape)
            .background(if (chosen && enabled) colors.primary.container else Color.Transparent)
            .underAPointer(source, content)
            .clickable(
                interactionSource = source,
                indication = pantrixPressIndicationWithColor(content),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .semantics { selected = chosen },
        contentAlignment = Alignment.Center
    ) {
        PantrixText(text = words, style = PantrixTheme.typography.label, color = content, maxLines = 1)
    }
}

/** How wide the times' column is. */
internal val SLOT_WIDTH = 80.dp

/** How many times stand over the one the end falls in when the list opens: it is in view, not at the top. */
private const val ROWS_BEFORE = 3
private const val SLOT_MINUTES = 30
private const val SLOTS_AN_HOUR = 2
private const val SLOTS = 48

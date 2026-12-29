package com.pantrixui.android.components.date.elasticdatepicker

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.date.PantrixTimePoint.Absolute
import com.pantrixui.android.foundation.date.PantrixTimeRange
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.style.toShape
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * Elastic UI's time window buttons, beside a picker's field and its button or under a narrow field: ‹ and › move the
 * range back and on by its own length, zoom out widens it by [zoomFactor] of its length and zoom in narrows it by as
 * much, half of it at each end. The range they hand over is of moments, as the quick menu's ‹ and › hand over.
 *
 * ‹, › and zoom in take nothing while the range has no length, and none of them while its ends are out of order. A
 * range of no length is widened by half a second at each end.
 *
 * @property shift whether ‹ and › are there.
 * @property zoomOut whether zoom out is there.
 * @property zoomIn whether zoom in is there: Elastic UI leaves it out unless it is asked for.
 * @property zoomFactor how much of the range's length a zoom adds or takes away, half at each end.
 * @throws IllegalArgumentException where [zoomFactor] is not more than nought and at most one.
 */
@Immutable
public data class ElasticTimeWindowButtons(
    public val shift: Boolean = true,
    public val zoomOut: Boolean = true,
    public val zoomIn: Boolean = false,
    public val zoomFactor: Double = 0.5
) {
    init {
        require(zoomFactor > 0.0 && zoomFactor <= 1.0) {
            "A zoom adds or takes away a share of the range, more than nought and at most all of it: $zoomFactor"
        }
    }
}

/**
 * The range on show, as moments, with [factor] of its length added at its ends, half at each, or taken from them
 * where it [narrows]. A range of no length is widened by half a second at each end, and not narrowed: null then, as
 * where the ends are out of order.
 */
internal fun ElasticModel.zoomed(
    factor: Double,
    narrows: Boolean
): PantrixTimeRange? {
    val read = drafted.resolve(now, firstDayOfWeek, offsetAt)
    val length = read?.let { it.endInclusive - it.start }
    val delta = length?.let { (it * factor / 2).takeIf { half -> half > Duration.ZERO } ?: NO_LENGTH_WIDENED }
    return when {
        read == null || delta == null -> null
        !narrows -> PantrixTimeRange(Absolute(read.start - delta), Absolute(read.endInclusive + delta))
        length > Duration.ZERO -> PantrixTimeRange(Absolute(read.start + delta), Absolute(read.endInclusive - delta))
        else -> null
    }
}

/** How long the range on show is, and null where its ends are out of order. */
internal val ElasticModel.length: Duration?
    get() = drafted.resolve(now, firstDayOfWeek, offsetAt)?.let { it.endInclusive - it.start }

/** How wide the box of the time window buttons is: each of them as wide as the field is tall. Nought where none is. */
internal val ElasticModel.timeWindowWidth: Dp
    get() {
        val asked = options.timeWindowButtons ?: return 0.dp
        val count = listOf(asked.shift, asked.shift, asked.zoomIn, asked.zoomOut).count { it }
        return style.height * count + EDGE * (count - 1).coerceAtLeast(0)
    }

/**
 * The time window buttons the picker was given, in Elastic UI's order, in a box of the field's height and edge with a
 * line between each two: ‹, zoom in, zoom out, ›. Nothing where it was given none, or where none of them is asked for.
 */
@Composable
internal fun TimeWindowButtons(
    model: ElasticModel,
    acts: ElasticActs
) {
    val buttons = model.options.timeWindowButtons ?: return
    val parts = windowButtons(model, acts, buttons, PantrixTheme.strings)
    if (parts.isEmpty()) return
    val shape = model.style.shape.toShape()
    val enabled = model.options.enabled
    val edge = if (enabled) model.paint.border else model.paint.disabled
    Row(
        modifier = Modifier
            .height(model.style.height)
            .clip(shape)
            .background(if (enabled) model.paint.container else model.paint.disabledContainer)
            .border(EDGE, edge, shape),
        verticalAlignment = Alignment.CenterVertically
    ) {
        parts.forEachIndexed { index, part ->
            if (index > 0) Box(Modifier.width(EDGE).fillMaxHeight().background(edge))
            part()
        }
    }
}

/**
 * The time window buttons [buttons] asks for, in Elastic UI's order: ‹, zoom in, zoom out, ›. Moving a range of no
 * length, or narrowing it, would hand over the same range or one out of order, so those take nothing then.
 */
private fun windowButtons(
    model: ElasticModel,
    acts: ElasticActs,
    buttons: ElasticTimeWindowButtons,
    strings: PantrixStrings
): List<@Composable () -> Unit> {
    val length = model.length
    val readable = model.options.enabled && length != null
    val hasLength = readable && length > Duration.ZERO

    fun handed(range: PantrixTimeRange?) = range?.let { acts.apply(it, false) }

    return buildList {
        if (buttons.shift) {
            add {
                WindowButton(
                    model = model,
                    icon = PantrixIcons.ChevronBack,
                    name = strings.previousTimeWindow,
                    key = "window_previous",
                    enabled = hasLength
                ) {
                    handed(model.moved(-1))
                }
            }
        }
        if (buttons.zoomIn) {
            add {
                WindowButton(
                    model = model,
                    icon = PantrixIcons.ZoomIn,
                    name = strings.zoomIn,
                    key = "window_zoom_in",
                    enabled = hasLength
                ) {
                    handed(model.zoomed(buttons.zoomFactor, narrows = true))
                }
            }
        }
        if (buttons.zoomOut) {
            add {
                WindowButton(
                    model = model,
                    icon = PantrixIcons.ZoomOut,
                    name = strings.zoomOut,
                    key = "window_zoom_out",
                    enabled = readable
                ) {
                    handed(model.zoomed(buttons.zoomFactor, narrows = false))
                }
            }
        }
        if (buttons.shift) {
            add {
                WindowButton(
                    model = model,
                    icon = PantrixIcons.ChevronForward,
                    name = strings.nextTimeWindow,
                    key = "window_next",
                    enabled = hasLength
                ) {
                    handed(model.moved(1))
                }
            }
        }
    }
}

/** One of the time window buttons: a square of the field's height with [icon] in its middle, named [name]. */
@Composable
private fun WindowButton(
    model: ElasticModel,
    icon: ImageVector,
    name: String,
    key: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val tint = if (enabled) model.paint.icon else model.paint.disabled
    Box(
        modifier = Modifier
            .width(model.style.height)
            .fillMaxHeight()
            .pantrixTestTag(rememberPartTestTag(model.tag, model.tagKey, part = "Button", key = key))
            .focusRing(
                source,
                PantrixTheme.shapes.sm,
                focusRingWhereItStands(),
                PantrixTheme.platform.focusRingWidth,
                inset = true
            )
            .underAPointer(source, tint)
            .clickable(
                interactionSource = source,
                indication = pantrixPressIndicationWithColor(tint),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .semantics { contentDescription = name },
        contentAlignment = Alignment.Center
    ) {
        PantrixIcon(imageVector = icon, contentDescription = null, size = WINDOW_ICON, tint = tint)
    }
}

/** What a range of no length is widened by at each end: Elastic UI's half a second. */
private val NO_LENGTH_WIDENED = 500.milliseconds
private val EDGE = 1.dp
private val WINDOW_ICON = 20.dp

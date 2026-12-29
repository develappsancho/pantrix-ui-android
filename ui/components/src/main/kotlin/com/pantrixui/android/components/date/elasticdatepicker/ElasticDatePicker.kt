package com.pantrixui.android.components.date.elasticdatepicker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.date.common.DatePickerPresentation
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.date.LocalPantrixClock
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.date.PantrixTimePoint
import com.pantrixui.android.foundation.date.PantrixTimeRange
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * A range of time that can move with the clock, as a dashboard is filtered by: "the last 15 minutes" is still the last
 * 15 minutes at the next refresh. Elastic UI's `EuiSuperDatePicker`, built again on Pantrix.
 *
 * A field holds the range and a button beside it refreshes it or takes an edit. Every part opens a panel, a popover
 * by default, or a sheet or a dialog where [presentation] asks for one:
 *
 * - **The quick menu's button**, the calendar at the field's start, opens the last or the next amount of a unit,
 *   ‹ and › to move the range by its own length, the ranges [commonlyUsed] offers by name, and those [recentlyUsed]
 *   holds. A choice there is handed over at once.
 * - **The range's name**, "Last 15 minutes" or "Today", stands in the field while the range has one. A press on it
 *   shows the two ends, start → end, and opens the start's panel.
 * - **An end** opens its tabs: a moment on a calendar, with the times of the day by the half hour and the moment to
 *   type; an amount of time from now, with the moment it falls on and a switch that rounds it; or now itself. Moving
 *   to a tab makes the end what that tab shows. An edit waits: the field is painted in the success colour with a mark
 *   at its end, and the button beside it says Update, which hands the range over. An end before the start paints the
 *   field in the danger colour, and Update takes nothing. With [updateButton] `None` each edit is handed over at once.
 *   Apply at the end of the moment's field on the calendar's and the relative tab takes the edit and closes the panel,
 *   and the button of now's tab makes the end now and does the same.
 * - **Refresh** reads the range again where no edit waits: [onRefresh] where it is given, and [onRangeChange] with the
 *   same range where not.
 *
 * A press outside an open popover goes on to what it lands on, as in Elastic UI: one press on the other end opens that
 * end's panel, one on Update takes the edit, and one on the open end's button closes its panel. A sheet and a dialog
 * stand over a scrim, and a press on it closes them alone.
 *
 * The panels are set close, as Elastic UI's are: an end's popover is as wide as its calendar and the times beside it,
 * the quick menu's 400dp, and the text fields, selects, tabs and buttons in them are 8 lower than a form's: 40dp.
 *
 * The range is the caller's: a new [range] drops an edit that waits. Where the field has less room than its words
 * and its button need, the button beside it is its icon alone.
 *
 * ```
 * val lastQuarterHour = PantrixTimeRange(PantrixTimePoint.Relative(-15, PantrixTimeUnit.Minutes), PantrixTimePoint.Now)
 * var range by remember { mutableStateOf(lastQuarterHour) }
 * PantrixElasticDatePicker(range = range, onRangeChange = { range = it }, recentlyUsed = rememberRecentRanges())
 * ```
 *
 * @param range the range on show. Its ends can be relative to now.
 * @param onRangeChange handed the range the reader chose from the quick menu or updated after an edit, or the same
 *   range on a refresh without [onRefresh].
 * @param modifier the picker's modifier. The picker fills the width it is given, up to the style's `maxWidth`, unless
 *   the style's `fillsWidth` makes it as wide as what it shows.
 * @param commonlyUsed the ranges the quick menu offers by name: by default Elastic UI's eight, in the theme's language.
 *   A range on show that is one of these is called by its name.
 * @param recentlyUsed the ranges the reader chose lately, which the quick menu lists and each range the reader applies
 *   is recorded in; null for none. `rememberRecentRanges()` keeps them across a configuration change.
 * @param updateButton the button beside the field: its words and icon, its icon alone, or none, every edit then handed
 *   over at once.
 * @param presentation what the panels open in: by default a sheet in a narrow window and a popover beside the part
 *   pressed in a wider one, chosen as a panel opens; or always a popover, a sheet or a dialog.
 * @param loading whether what the range filters loads: the button beside the field spins and takes no press.
 * @param enabled whether the picker takes a choice at all. One that takes none is drawn faint and opens nothing.
 * @param minDate the first day an end's calendar offers, or null for none so early.
 * @param maxDate the last day it offers, or null for none so late.
 * @param onRefresh what Refresh does where no edit waits, the button spinning while it runs; null to hand the same
 *   range to [onRangeChange]. What it throws stops the spinning and goes no further: what went wrong is the caller's
 *   to tell, as it is when a turn of [autoRefresh] fails.
 * @param roundRelativeUnits whether an end that is an amount from now is put in the unit that reads best, "~ 2 hours
 *   ago" for 90 minutes, or keeps its own.
 * @param firstDayOfWeek the day the calendar's weeks start on and a week is rounded to, as ISO 8601 numbers the days:
 *   1 is Monday. Null is the language's, `PantrixLocale.firstDayOfWeek`.
 * @param is24Hour whether a moment is written and chosen by a clock of twenty-four hours, `22:00`, or of twelve,
 *   `10:00 PM`.
 * @param style this call's own style of the field: over every enclosing one and under the density.
 * @param colors the field's own colours: the ones it sets, with the theme's for the rest.
 * @param autoRefresh how often the range is read again by itself, or null for never. While it is not paused the
 *   field ends in how often, written short, and Refresh is done at each turn: [onRefresh], waited for before the next
 *   turn is counted, or the same range handed to [onRangeChange]. An [onRefresh] that fails pauses it, and says so
 *   through [onAutoRefreshChange].
 * @param onAutoRefreshChange handed the refresh by itself as the reader sets it in the quick menu, where it has a
 *   part of its own; null for no such part.
 * @param minAutoRefresh the shortest refresh by itself the reader can set: a shorter one draws its amount as wrong.
 * @param layout what the field shows: the range, the quick menu's button alone, or the refresh by itself alone.
 * @param timeWindowButtons Elastic UI's buttons that move the range by its length and zoom it, beside the field or
 *   under a narrow one, or null for none.
 * @param customQuickPanels panels of the caller's own in the quick menu, after the ranges used lately.
 * @param quickMenu the quick menu's parts in an order of the caller's own, some left out or panels of its own put in
 *   among them; null for Elastic UI's order.
 * @param timeZoneName the time zone the moments are in, named in the ends' panels with its difference from UTC:
 *   "Time zone: Europe/Istanbul (UTC+03:00)". It names, and changes nothing; null for no such line.
 * @param utcOffset the difference from UTC the moments are read and written in at a moment; null for the screen's
 *   clock's ([LocalPantrixClock]), the device's unless a test or a preview gives another.
 * @param disabledText what a picker that takes no choice shows in the place of its range; null for the range.
 * @param tagKey the picker's automation key: it is `ElasticDatePicker_<tagKey>`, its parts `.Button_quick_menu`,
 *   `.Button_name`, `.Button_start`, `.Button_end`, `.Button_auto_refresh`, the time window buttons
 *   `.Button_window_previous`, `.Button_window_zoom_in`, `.Button_window_zoom_out` and `.Button_window_next`, and the
 *   button beside the field `Button_<tagKey>_update`, or `IconButton_<tagKey>_update` where the picker is narrower
 *   than 400dp and the button is its icon alone.
 * @throws IllegalArgumentException where [firstDayOfWeek] is not a day of the week.
 */
@PantrixComponent(
    name = "ElasticDatePicker",
    category = "date",
    description = "A range of time that can move with the clock, chosen from a quick menu or end by end, as a " +
        "moment, an amount of time from now or now, in a popover, a sheet or a dialog, with a button that refreshes " +
        "it or takes an edit.",
    keywords = ["date range picker", "relative time", "quick select", "time range", "last 24 hours", "time filter"]
)
@PantrixExample(
    title = "The last 15 minutes of a dashboard, with the ranges used lately",
    code = """
var range by remember {
    mutableStateOf(PantrixTimeRange(PantrixTimePoint.Relative(-15, PantrixTimeUnit.Minutes), PantrixTimePoint.Now))
}
PantrixElasticDatePicker(
    range = range,
    onRangeChange = { range = it },
    recentlyUsed = rememberRecentRanges(),
    tagKey = "dashboard"
)
"""
)
@PantrixExample(
    title = "Logs filtered as each end changes, the panels in a sheet",
    code = """
val today = PantrixQuickRange.commonlyUsed(PantrixTheme.strings).first().range
var range by remember { mutableStateOf(today) }
PantrixElasticDatePicker(
    range = range,
    onRangeChange = { range = it },
    updateButton = ElasticDatePickerUpdateButton.None,
    presentation = DatePickerPresentation.Sheet,
    tagKey = "logs"
)
"""
)
@Composable
public fun PantrixElasticDatePicker(
    range: PantrixTimeRange,
    onRangeChange: (PantrixTimeRange) -> Unit,
    modifier: Modifier = Modifier,
    commonlyUsed: List<PantrixQuickRange> = PantrixQuickRange.commonlyUsed(PantrixTheme.strings),
    recentlyUsed: PantrixRecentRanges? = null,
    updateButton: ElasticDatePickerUpdateButton = ElasticDatePickerUpdateButton.Text,
    presentation: DatePickerPresentation = DatePickerPresentation.Adaptive,
    loading: Boolean = false,
    enabled: Boolean = true,
    minDate: PantrixDate? = null,
    maxDate: PantrixDate? = null,
    onRefresh: (suspend () -> Unit)? = null,
    roundRelativeUnits: Boolean = true,
    firstDayOfWeek: Int? = null,
    is24Hour: Boolean = true,
    style: ElasticDatePickerStyle? = null,
    colors: ElasticDatePickerColors? = null,
    autoRefresh: PantrixAutoRefresh? = null,
    onAutoRefreshChange: ((PantrixAutoRefresh) -> Unit)? = null,
    minAutoRefresh: Duration = Duration.ZERO,
    layout: ElasticDatePickerLayout = ElasticDatePickerLayout.Full,
    timeWindowButtons: ElasticTimeWindowButtons? = null,
    customQuickPanels: List<ElasticQuickPanel> = emptyList(),
    quickMenu: (@Composable ElasticQuickMenuScope.() -> Unit)? = null,
    timeZoneName: String? = null,
    utcOffset: ((Instant) -> Duration)? = null,
    disabledText: String? = null,
    tagKey: String? = null
) {
    val screenClock = LocalPantrixClock.current
    ElasticDatePicker(
        range = range,
        onRangeChange = onRangeChange,
        modifier = modifier,
        options = ElasticOptions(
            commonlyUsed = commonlyUsed,
            recentlyUsed = recentlyUsed,
            updateButton = updateButton,
            presentation = presentation,
            loading = loading,
            enabled = enabled,
            minDate = minDate,
            maxDate = maxDate,
            roundRelativeUnits = roundRelativeUnits,
            firstDayOfWeek = firstDayOfWeek,
            is24Hour = is24Hour,
            autoRefresh = autoRefresh,
            minAutoRefresh = minAutoRefresh,
            layout = layout,
            timeWindowButtons = timeWindowButtons,
            customQuickPanels = customQuickPanels,
            quickMenu = quickMenu,
            timeZoneName = timeZoneName,
            disabledText = disabledText
        ),
        onRefresh = onRefresh,
        style = style,
        colors = colors,
        tagKey = tagKey,
        clock = screenClock.clock,
        offsetAt = utcOffset ?: screenClock.utcOffset,
        onAutoRefreshChange = onAutoRefreshChange
    )
}

/** The button beside an elastic date picker's field. */
public enum class ElasticDatePickerUpdateButton {
    /** Refresh, or Update while an edit waits, in words with an icon; its icon alone where the field is narrow. */
    Text,

    /** The icon alone, named for a screen reader. */
    Icon,

    /** No button: every edit is handed over at once. */
    None
}

/** What an elastic date picker's field shows, after Elastic UI's quick select only and auto refresh only. */
public enum class ElasticDatePickerLayout {
    /** The quick menu's button, the range and the button beside it. */
    Full,

    /** The quick menu's button alone, with the button beside it: the range is shown somewhere else. */
    QuickSelectOnly,

    /** The refresh by itself alone, "Auto refresh" and how often or off, which opens a menu that sets it. */
    AutoRefreshOnly
}

/** What an elastic date picker offers and how it says it, apart from the range and the calls. */
@Immutable
@Suppress("LongParameterList") // What the picker was given, apart from the range, the calls and the looks.
internal class ElasticOptions(
    val commonlyUsed: List<PantrixQuickRange>,
    val recentlyUsed: PantrixRecentRanges?,
    val updateButton: ElasticDatePickerUpdateButton,
    val presentation: DatePickerPresentation,
    val loading: Boolean,
    val enabled: Boolean,
    val minDate: PantrixDate?,
    val maxDate: PantrixDate?,
    val roundRelativeUnits: Boolean,
    val firstDayOfWeek: Int?,
    val is24Hour: Boolean,
    val autoRefresh: PantrixAutoRefresh? = null,
    val minAutoRefresh: Duration = Duration.ZERO,
    val layout: ElasticDatePickerLayout = ElasticDatePickerLayout.Full,
    val timeWindowButtons: ElasticTimeWindowButtons? = null,
    val customQuickPanels: List<ElasticQuickPanel> = emptyList(),
    val quickMenu: (@Composable ElasticQuickMenuScope.() -> Unit)? = null,
    val timeZoneName: String? = null,
    val disabledText: String? = null
)

/** An end of a range, and its key among a picker's parts. */
internal enum class ElasticEnd(
    val key: String
) {
    Start("start"),
    End("end")
}

/** The panel a picker has open. */
internal enum class ElasticOpen { QuickMenu, Start, End }

/** The edit of each end that waits for Update: null where the end is as the range has it. */
@Stable
internal class ElasticDraft {
    var start by mutableStateOf<PantrixTimePoint?>(null)
    var end by mutableStateOf<PantrixTimePoint?>(null)

    /** The range [range] with the edits that wait. */
    fun of(range: PantrixTimeRange): PantrixTimeRange = PantrixTimeRange(start ?: range.start, end ?: range.end)

    /** Whether the end [part] of [range] has an edit that waits. */
    fun edits(
        part: ElasticEnd,
        range: PantrixTimeRange
    ): Boolean = when (part) {
        ElasticEnd.Start -> start != null && start != range.start
        ElasticEnd.End -> end != null && end != range.end
    }

    fun set(
        part: ElasticEnd,
        point: PantrixTimePoint
    ) {
        if (part == ElasticEnd.Start) start = point else end = point
    }

    fun clear() {
        start = null
        end = null
    }
}

/**
 * What a picker's parts are drawn and said with at one moment: the range and the edit that waits, whether the edit can
 * be taken, the words, now and the clock, the panel open, and the options.
 */
@Immutable
@Suppress("LongParameterList") // Everything a part draws and says, so that each part takes this one value.
internal class ElasticModel(
    val range: PantrixTimeRange,
    val draft: ElasticDraft,
    val options: ElasticOptions,
    val wording: TimeWording,
    val now: Instant,
    val offsetAt: (Instant) -> Duration,
    val firstDayOfWeek: Int,
    val open: ElasticOpen?,
    val busy: Boolean,
    val style: ElasticDatePickerStyle,
    val paint: ElasticPaint,
    val tag: String?,
    val tagKey: String?
) {
    val drafted: PantrixTimeRange = draft.of(range)
    val waits: Boolean = draft.edits(ElasticEnd.Start, range) || draft.edits(ElasticEnd.End, range)
    val valid: Boolean = drafted.resolve(now, firstDayOfWeek, offsetAt) != null

    /** The range's name, where it has one and no end is open or edited: what the field shows in place of the ends. */
    val name: String? = wording.name(range, options.commonlyUsed)
        .takeIf { open != ElasticOpen.Start && open != ElasticOpen.End && !waits }

    /** The end [part] of the range as it is drawn: with its edit. */
    fun pointOf(part: ElasticEnd): PantrixTimePoint = if (part == ElasticEnd.Start) drafted.start else drafted.end
}

/**
 * What a picker does: hands over a range, keeps an edit, takes the edits or refreshes, takes them and closes the
 * panel, makes an end what is given and takes it, opens a panel, and closes one by a press outside it that also does
 * what it presses on the field.
 */
@Suppress("LongParameterList") // One act for each thing a picker does.
internal class ElasticActs(
    val apply: (range: PantrixTimeRange, close: Boolean) -> Unit,
    val edit: (part: ElasticEnd, point: PantrixTimePoint) -> Unit,
    val update: () -> Unit,
    val take: () -> Unit,
    val setAndTake: (part: ElasticEnd, point: PantrixTimePoint) -> Unit,
    val open: (ElasticOpen?) -> Unit,
    val presses: FieldPresses,
    val changeAutoRefresh: ((PantrixAutoRefresh) -> Unit)? = null,
    val autoRefresh: suspend (every: Duration) -> Unit = {}
)

/** The picker, on [clock] and the clock [offsetAt] tells: a test and a screenshot give their own. */
@Composable
internal fun ElasticDatePicker(
    range: PantrixTimeRange,
    onRangeChange: (PantrixTimeRange) -> Unit,
    modifier: Modifier,
    options: ElasticOptions,
    onRefresh: (suspend () -> Unit)?,
    style: ElasticDatePickerStyle?,
    colors: ElasticDatePickerColors?,
    tagKey: String?,
    clock: Clock,
    offsetAt: (Instant) -> Duration,
    onAutoRefreshChange: ((PantrixAutoRefresh) -> Unit)? = null
) {
    require(options.firstDayOfWeek == null || options.firstDayOfWeek in 1..WEEK_DAYS) {
        "A week starts on one of its days, 1 for Monday to 7 for Sunday: ${options.firstDayOfWeek}"
    }
    val strings = PantrixTheme.strings
    val week = options.firstDayOfWeek ?: PantrixTheme.locale.firstDayOfWeek
    val draft = remember(range) { ElasticDraft() }
    val open = remember { mutableStateOf<ElasticOpen?>(null) }
    val now = nowAsItPasses(clock, step = stepOf(range, isOpen = open.value != null))
    val presses = remember { FieldPresses(open) }
    val refreshing = remember { mutableStateOf(false) }
    val model = ElasticModel(
        range = range,
        draft = draft,
        options = options,
        wording = TimeWording(strings, now, offsetAt, week, options.roundRelativeUnits, options.is24Hour),
        now = now,
        offsetAt = offsetAt,
        firstDayOfWeek = week,
        open = if (options.enabled) open.value else null,
        busy = options.loading || refreshing.value,
        style = PantrixTheme.style(ElasticDatePickerStyle, style),
        paint = colors.orTheme(),
        tag = rememberPantrixTestTag(component = COMPONENT, tagKey = tagKey),
        tagKey = tagKey
    )
    val acts = rememberElasticActs(
        model = model,
        draft = draft,
        open = open,
        presses = presses,
        refreshing = refreshing,
        onRangeChange = onRangeChange,
        onRefresh = onRefresh,
        onAutoRefreshChange = onAutoRefreshChange
    )
    ElasticField(model, acts, modifier)
    SideEffect { presses.composed() }
    // The refresh by itself, counted anew as its interval changes and stopped while it is paused.
    val every = options.autoRefresh?.takeIf { !it.paused && options.enabled }?.interval
    LaunchedEffect(every, acts) {
        if (every != null) acts.autoRefresh(every)
    }
}

/**
 * What a picker does, on the model drawn last: hands a range over and records it, keeps an edit, which with no button
 * is handed over at once where it can be taken, takes the edits or refreshes, and opens and closes its panels.
 */
@Composable
private fun rememberElasticActs(
    model: ElasticModel,
    draft: ElasticDraft,
    open: MutableState<ElasticOpen?>,
    presses: FieldPresses,
    refreshing: MutableState<Boolean>,
    onRangeChange: (PantrixTimeRange) -> Unit,
    onRefresh: (suspend () -> Unit)?,
    onAutoRefreshChange: ((PantrixAutoRefresh) -> Unit)?
): ElasticActs {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    val scope = rememberCoroutineScope()
    val currentChange by rememberUpdatedState(onRangeChange)
    val currentRefresh by rememberUpdatedState(onRefresh)
    val currentModel by rememberUpdatedState(model)
    val currentAutoRefreshChange by rememberUpdatedState(onAutoRefreshChange)
    // A part of the quick menu only where the caller takes a change of it.
    val takesAChange = onAutoRefreshChange != null
    return remember(analytics, screen, scope, draft, presses, takesAChange) {
        val doings = ElasticDoings(
            model = { currentModel },
            draft = draft,
            open = open,
            refreshing = refreshing,
            change = { currentChange(it) },
            refresh = { currentRefresh },
            autoRefreshChange = { currentAutoRefreshChange },
            scope = scope,
            track = { action ->
                analytics.track(
                    PantrixUiEvent(component = COMPONENT, action = action, testTag = currentModel.tag, screen = screen)
                )
            }
        )
        ElasticActs(
            apply = doings::apply,
            edit = doings::edit,
            update = doings::update,
            take = doings::take,
            setAndTake = doings::setAndTake,
            open = doings::open,
            presses = presses,
            changeAutoRefresh = if (takesAChange) { refresh -> currentAutoRefreshChange?.invoke(refresh) } else null,
            autoRefresh = doings::autoRefresh
        )
    }
}

/**
 * What a picker's acts do, on the [model] drawn last and with the [change] and the [refresh] it was given last: what
 * [ElasticActs] holds, each written once.
 */
@Suppress("LongParameterList") // What the acts read: the model, the state they change and the caller's calls.
private class ElasticDoings(
    private val model: () -> ElasticModel,
    private val draft: ElasticDraft,
    private val open: MutableState<ElasticOpen?>,
    private val refreshing: MutableState<Boolean>,
    private val change: (PantrixTimeRange) -> Unit,
    private val refresh: () -> (suspend () -> Unit)?,
    private val autoRefreshChange: () -> ((PantrixAutoRefresh) -> Unit)?,
    private val scope: CoroutineScope,
    private val track: (String) -> Unit
) {
    /** Hands [chosen] over and records it, the edit dropped and, where [close] is, the panel closed. */
    fun apply(
        chosen: PantrixTimeRange,
        close: Boolean
    ) {
        model().options.recentlyUsed?.record(chosen)
        track(SELECT)
        draft.clear()
        if (close) open.value = null
        change(chosen)
    }

    /** Keeps an edit: with no button it is handed over at once where it can be taken. */
    fun edit(
        part: ElasticEnd,
        point: PantrixTimePoint
    ) {
        val edited = kept(part, point)
        if (model().options.updateButton == ElasticDatePickerUpdateButton.None && edited != null) {
            apply(edited, close = false)
        }
    }

    /** Update takes the edit that waits where it can be taken; Refresh, where none waits, reads the range again. */
    fun update() {
        val now = model()
        when {
            now.waits && now.valid -> apply(now.drafted, close = true)
            !now.waits -> refreshed(now.range)
        }
    }

    /** A panel's Apply: the edit that waits where it can be taken, and the panel closed where none waits. */
    fun take() {
        val now = model()
        when {
            now.waits && now.valid -> apply(now.drafted, close = true)
            !now.waits -> open.value = null
        }
    }

    /** Now's button: the end made [point] and taken where the range can be, the panel left open on it where not. */
    fun setAndTake(
        part: ElasticEnd,
        point: PantrixTimePoint
    ) {
        kept(part, point)?.let { apply(it, close = true) }
    }

    /** Opens [panel], or closes the one open where it is null. */
    fun open(panel: ElasticOpen?) {
        if (panel != null && panel != open.value) track(OPEN)
        open.value = panel
    }

    /**
     * The end [part] made [point], and the range that makes where it can be taken. The model is the one drawn before
     * the edit: whether the edit can be taken is read here.
     */
    private fun kept(
        part: ElasticEnd,
        point: PantrixTimePoint
    ): PantrixTimeRange? {
        draft.set(part, point)
        val now = model()
        return draft.of(now.range).takeIf { it.resolve(now.now, now.firstDayOfWeek, now.offsetAt) != null }
    }

    /**
     * The refresh by itself, every [every]: until it is stopped, or until a refresh fails, which pauses it and says
     * so. A turn that comes while Refresh still runs is left out.
     */
    suspend fun autoRefresh(every: Duration) {
        while (true) {
            delay(every)
            if (!refreshing.value && !turn()) return
        }
    }

    /**
     * One turn of the refresh by itself: false where [refresh] failed, and the refresh was paused for it. Whatever it
     * throws stops the turns, as in Elastic UI: what it was is the caller's to tell.
     */
    @Suppress("TooGenericExceptionCaught", "SwallowedException")
    private suspend fun turn(): Boolean {
        track(AUTO_REFRESH)
        val running = refresh() ?: run {
            change(model().range)
            return true
        }
        return try {
            running()
            true
        } catch (stopped: CancellationException) {
            throw stopped
        } catch (failed: Exception) {
            model().options.autoRefresh?.let { autoRefreshChange()?.invoke(it.copy(paused = true)) }
            false
        }
    }

    /**
     * [refresh] where it is given, the button spinning while it runs; the same range handed over where not. What it
     * throws stops the spinning and goes no further, as a turn of the refresh by itself does: an error thrown in the
     * picker's scope would end the app.
     */
    @Suppress("TooGenericExceptionCaught", "SwallowedException")
    private fun refreshed(range: PantrixTimeRange) {
        track(REFRESH)
        val running = refresh() ?: return change(range)
        scope.launch {
            refreshing.value = true
            try {
                running()
            } catch (stopped: CancellationException) {
                throw stopped
            } catch (failed: Exception) {
                // What went wrong is the caller's to tell; the picker is left as it was.
            } finally {
                refreshing.value = false
            }
        }
    }
}

private const val COMPONENT = "ElasticDatePicker"
private const val SELECT = "select"
private const val REFRESH = "refresh"
private const val OPEN = "open"
private const val AUTO_REFRESH = "autoRefresh"
private const val WEEK_DAYS = 7

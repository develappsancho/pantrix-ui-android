package com.pantrixui.android.demo

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.demo.catalog.DemoLanguage
import com.pantrixui.android.demo.catalog.LocalDemoLanguage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.ComponentExamples
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours

/**
 * The examples of the pages "Date Picker" and "Time Picker" that show what the others leave out: a today of another
 * place, hours past midnight, and a picker's own colours and its being disabled.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class DateTimeSamplesTest {
    /**
     * 22 and 23, then 00 to 06 take a press, the hours between do not, and an hour after midnight is the next day's.
     */
    @Test
    fun the_night_shift_passes_midnight() = runComposeUiTest {
        setContent { Page(DemoComponent.TimePicker) }
        onNodeWithText("Vardiya başlangıcı: 22:00").assertExists()
        onNodeWithTag("TimePicker_night.Hour_12").assertIsNotEnabled()
        onNodeWithTag("TimePicker_night.Hour_21").assertIsNotEnabled()
        onNodeWithTag("TimePicker_night.Hour_7").assertIsNotEnabled()
        onNodeWithTag("TimePicker_night.Hour_0").assertIsEnabled()
        onNodeWithTag("TimePicker_night.Hour_6").assertIsEnabled()
        press("TimePicker_night.Hour_1")
        onNodeWithText("Vardiya başlangıcı: 01:00, ertesi gün").assertExists()
        press("TimePicker_night.Hour_23")
        onNodeWithText("Vardiya başlangıcı: 23:00").assertExists()
    }

    /**
     * In a tablet's window on its side the meeting's dialog has room for both: the time stands to the right of the
     * calendar, level.
     */
    @Test
    fun the_meeting_s_time_stands_beside_its_calendar() = runComposeUiTest {
        setContent { Page(DemoComponent.TimePicker) }
        press("Button_meeting")
        untilShown()
        val calendar = onNodeWithTag("DatePicker_meeting").getUnclippedBoundsInRoot()
        val clock = onNodeWithTag("TimePicker_meeting").getUnclippedBoundsInRoot()
        assertEquals(12.dp, clock.left - calendar.right, "the theme's md between them")
        assertEquals(calendar.top, clock.top)
    }

    /** The switch disables the time picker: no value takes a press, and the chosen one stays. */
    @Test
    fun the_switch_disables_the_alarm_s_picker() = runComposeUiTest {
        setContent { Page(DemoComponent.TimePicker) }
        onNodeWithTag("TimePicker_alarm.Hour_8").assertIsEnabled()
        press("SwitchButton_alarm_enabled")
        onNodeWithTag("TimePicker_alarm.Hour_8").assertIsNotEnabled()
        onNodeWithTag("TimePicker_alarm.Minute_30").assertIsNotEnabled()
        press("SwitchButton_alarm_enabled")
        onNodeWithTag("TimePicker_alarm.Hour_8").assertIsEnabled()
    }

    /** The switch disables the calendar: no day takes a press and the month does not turn. */
    @Test
    fun the_switch_disables_the_trip_s_calendar() = runComposeUiTest {
        setContent { Page(DemoComponent.DatePicker) }
        val today = "DatePicker_trip.Day_${PantrixDate.today().key()}"
        onNodeWithTag(today).assertIsEnabled()
        onNodeWithTag("DatePicker_trip.IconButton_next").assertIsEnabled()
        press("SwitchButton_trip_enabled")
        onNodeWithTag(today).assertIsNotEnabled()
        onNodeWithTag("DatePicker_trip.IconButton_next").assertIsNotEnabled()
        onNodeWithTag("DatePicker_trip.IconButton_previous").assertIsNotEnabled()
    }

    /**
     * Kiritimati and Pago Pago are 25 hours apart: the calendar's today is a day earlier in the second, two in the hour
     * after 10:00 UTC, its ring moves with it, and the line under the calendar says the hotel's day.
     */
    @Test
    fun the_calendar_s_today_is_the_hotel_s() = runComposeUiTest {
        val strings = PantrixStrings.Turkish
        setContent { Page(DemoComponent.DatePicker) }
        val now = Clock.System.now()
        val kiritimati = PantrixDate.of(now, offset = 14.hours)
        val pagoPago = PantrixDate.of(now, offset = (-11).hours)
        assertTrue(pagoPago < kiritimati, "Pago Pago's day is before Kiritimati's")
        val ringed = "DatePicker_arrival.Day_${kiritimati.key()}"
        assertEquals(strings.today, stateOf(ringed))
        onNodeWithText("Otelde bugün ${strings.written(kiritimati)} (UTC+14)").assertExists()

        press("SegmentButton_hotel.Segment_pago_pago")
        onNodeWithText("Otelde bugün ${strings.written(pagoPago)} (UTC-11)").assertExists()
        assertNotEquals(strings.today, stateOf(ringed), "the ring is no longer on Kiritimati's day")
    }

    /** A press on [tag], wherever it stands on the page: a click by its action, as a screen reader gives one. */
    private fun ComposeUiTest.press(tag: String): SemanticsNodeInteraction =
        onNodeWithTag(tag).performSemanticsAction(SemanticsActions.OnClick).also { waitForIdle() }

    private fun ComposeUiTest.stateOf(tag: String): String? =
        onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription)

    /** A day as the calendar's tags write it: `2026_10_18`. */
    private fun PantrixDate.key(): String = toString().replace('-', '_')

    /** A day as the examples write it, in the theme's language with the month's short name: "18 Eki 2026". */
    private fun PantrixStrings.written(day: PantrixDate): String = date(day.day, day.month, day.year)
}

/** The page of [component] as the app shows it: light, in Turkish, and with motion off. */
@Composable
private fun Page(component: DemoComponent) {
    val language = DemoLanguage.Turkish
    CompositionLocalProvider(LocalDemoLanguage provides language) {
        PantrixTheme(darkTheme = false, motion = PantrixMotion(reduceMotion = true), locale = language.locale) {
            ComponentExamples(component, Modifier.verticalScroll(rememberScrollState()))
        }
    }
}

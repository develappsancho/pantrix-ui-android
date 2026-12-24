package com.pantrixui.android.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.jsonview.PantrixJsonView
import com.pantrixui.android.components.date.datefilledtextfield.PantrixDateFilledTextField
import com.pantrixui.android.components.date.datetextfield.PantrixDateTextField
import com.pantrixui.android.components.date.elasticdatepicker.PantrixElasticDatePicker
import com.pantrixui.android.components.date.timefilledtextfield.PantrixTimeFilledTextField
import com.pantrixui.android.components.date.timetextfield.PantrixTimeTextField
import com.pantrixui.android.components.inputs.autoresizetextfield.PantrixAutoResizeTextField
import com.pantrixui.android.components.inputs.filledautoresizetextfield.PantrixFilledAutoResizeTextField
import com.pantrixui.android.components.inputs.filledsecuretextfield.PantrixFilledSecureTextField
import com.pantrixui.android.components.inputs.filledtextfield.PantrixFilledTextField
import com.pantrixui.android.components.inputs.securetextfield.PantrixSecureTextField
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.overlay.commandpalette.PantrixCommand
import com.pantrixui.android.components.overlay.commandpalette.PantrixCommandPalette
import com.pantrixui.android.components.overlay.multiselect.PantrixMultiSelect
import com.pantrixui.android.components.overlay.select.PantrixSelect
import com.pantrixui.android.components.overlay.select.SelectOption
import com.pantrixui.android.foundation.adaptive.LocalPantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.date.PantrixTime
import com.pantrixui.android.foundation.date.PantrixTimePoint.Now
import com.pantrixui.android.foundation.date.PantrixTimePoint.Relative
import com.pantrixui.android.foundation.date.PantrixTimeRange
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Minutes
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Text the user typed or read never goes into an analytics event, in any component that takes text: a word and then a
 * number are typed into every field each one shows, and no field of any event it reports holds either. The page jump
 * is left out: it reports the page it goes to, a number out of the pages there are, as it is meant to. A component
 * that comes to take text joins the list.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TypedTextIsNeverReportedTest {
    @Test
    fun a_text_field() = typedInto("TextField") {
        PantrixTextField(rememberTextFieldState(), label = "Name", showClearButton = true, tagKey = KEY)
    }

    @Test
    fun a_filled_text_field() = typedInto("FilledTextField") {
        PantrixFilledTextField(rememberTextFieldState(), label = "Name", showClearButton = true, tagKey = KEY)
    }

    @Test
    fun an_auto_resize_text_field() = typedInto("AutoResizeTextField") {
        PantrixAutoResizeTextField(rememberTextFieldState(), label = "Note", showClearButton = true, tagKey = KEY)
    }

    @Test
    fun a_filled_auto_resize_text_field() = typedInto("FilledAutoResizeTextField") {
        PantrixFilledAutoResizeTextField(rememberTextFieldState(), label = "Note", showClearButton = true, tagKey = KEY)
    }

    @Test
    fun a_secure_text_field() = typedInto("SecureTextField") {
        PantrixSecureTextField(rememberTextFieldState(), label = "Password", tagKey = KEY)
    }

    @Test
    fun a_filled_secure_text_field() = typedInto("FilledSecureTextField") {
        PantrixFilledSecureTextField(rememberTextFieldState(), label = "Password", tagKey = KEY)
    }

    @Test
    fun a_date_text_field() = typedInto("DateTextField") {
        var date by remember { mutableStateOf<PantrixDate?>(null) }
        PantrixDateTextField(value = date, onValueChange = { date = it }, label = "Date", tagKey = KEY)
    }

    @Test
    fun a_filled_date_text_field() = typedInto("DateFilledTextField") {
        var date by remember { mutableStateOf<PantrixDate?>(null) }
        PantrixDateFilledTextField(value = date, onValueChange = { date = it }, label = "Date", tagKey = KEY)
    }

    @Test
    fun a_time_text_field() = typedInto("TimeTextField") {
        var time by remember { mutableStateOf<PantrixTime?>(null) }
        PantrixTimeTextField(value = time, onValueChange = { time = it }, label = "Time", tagKey = KEY)
    }

    @Test
    fun a_filled_time_text_field() = typedInto("TimeFilledTextField") {
        var time by remember { mutableStateOf<PantrixTime?>(null) }
        PantrixTimeFilledTextField(value = time, onValueChange = { time = it }, label = "Time", tagKey = KEY)
    }

    @Test
    fun a_select_s_search() = typedInto("Select", open = { onNodeWithTag("Select_$KEY").performClick() }) {
        PantrixSelect(options = OPTIONS, selected = null, onSelect = {}, searchable = true, tagKey = KEY)
    }

    @Test
    fun a_multi_select_s_search() = typedInto(
        "MultiSelect",
        open = { onNodeWithTag("MultiSelect_$KEY").performClick() }
    ) {
        PantrixMultiSelect(
            options = OPTIONS,
            selected = emptySet(),
            onSelectionChange = {},
            searchable = true,
            tagKey = KEY
        )
    }

    /** What a JSON view shows and what it is searched for are text the user reads and types: neither is reported. */
    @Test
    fun a_json_view_s_document_and_its_search() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                PantrixJsonView(json = """{"name": "$WORD $NUMBER", "tags": ["$WORD"]}""", search = WORD, tagKey = KEY)
            }
        }
        onNodeWithTag("JsonView_$KEY.Row_/tags").performClick()
        onNodeWithTag("JsonView_$KEY.Row_root").performSemanticsAction(SemanticsActions.Collapse)
        waitForIdle()
        assertReported("JsonView", analytics)
    }

    @Test
    fun the_command_palette() = typedInto("CommandPalette") {
        PantrixCommandPalette(visible = true, onDismissRequest = {}, commands = COMMANDS, onRun = {}, tagKey = KEY)
    }

    @Test
    fun the_fields_of_an_elastic_date_picker() = typedInto(
        "ElasticDatePicker",
        open = { onNodeWithTag("ElasticDatePicker_$KEY.Button_name").performClick() }
    ) {
        CompositionLocalProvider(LocalPantrixWindow provides PantrixWindow(DpSize(1000.dp, 900.dp))) {
            var range by remember { mutableStateOf(PantrixTimeRange(Relative(-15, Minutes), Now)) }
            PantrixElasticDatePicker(range = range, onRangeChange = { range = it }, tagKey = KEY)
        }
    }

    /** Shows [content], opens what [open] opens, types into every field there and checks what [component] told. */
    private fun typedInto(
        component: String,
        open: ComposeUiTest.() -> Unit = {},
        content: @Composable () -> Unit
    ) = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                Column {
                    content()
                    Box(Modifier.testTag(ELSEWHERE).size(1.dp).focusable())
                }
            }
        }
        open()
        // What opens a window of its own, as the palette does, is drawn after the wait for its first frame.
        untilShown()
        // Counted again after each field: one that closes what it was shown in takes the fields after it away.
        var typed = 0
        while (typed < onAllNodes(hasSetTextAction()).fetchSemanticsNodes().size) {
            val field = onAllNodes(hasSetTextAction())[typed]
            field.requestFocus()
            field.performTextInput(WORD)
            field.performTextReplacement(NUMBER)
            // A field with no action of its own for the keyboard's key is typed into all the same.
            @Suppress("RETURN_VALUE_NOT_USED") // A field with no action of its own throws.
            runCatching { field.performImeAction() }
            // Leaving the field is when one that told its text on the way out would tell it.
            @Suppress("RETURN_VALUE_NOT_USED") // Whether the focus moved is not what is asked here.
            runCatching { onNodeWithTag(ELSEWHERE).requestFocus() }
            waitForIdle()
            typed++
        }
        assertTrue(typed > 0, "$component shows no field that takes text")
        assertReported(component, analytics)
    }

    /** [component] reported something, and nothing that anything reported holds the text that was typed. */
    private fun assertReported(
        component: String,
        analytics: RecordingAnalytics
    ) {
        val events = analytics.events
        assertTrue(analytics.eventsOf(component).isNotEmpty(), "$component reported nothing: $events")
        events.forEach { event -> assertNoTypedText(event) }
    }

    private fun assertNoTypedText(event: PantrixUiEvent) {
        val told = listOfNotNull(event.component, event.action, event.testTag, event.screen) +
            event.props.keys + event.props.values
        listOf(WORD, NUMBER).forEach { typed ->
            assertTrue(told.none { typed.lowercase() in it.lowercase() }, "\"$typed\" was reported: $event")
        }
    }
}

/** The key the components are given here. */
private const val KEY = "probe"

/** A word no component's name, tag or key holds. */
private const val WORD = "Zqxvw"

/** A number no component reports of itself. */
private const val NUMBER = "4093"

/** What takes the focus when a field is left. */
private const val ELSEWHERE = "elsewhere"

private val OPTIONS = listOf(SelectOption("kotlin", "Kotlin"), SelectOption("swift", "Swift"))

private val COMMANDS = listOf(
    PantrixCommand(key = "new", label = "New file"),
    PantrixCommand(key = "open", label = "Open")
)

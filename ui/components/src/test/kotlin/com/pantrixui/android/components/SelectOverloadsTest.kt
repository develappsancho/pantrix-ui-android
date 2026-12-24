package com.pantrixui.android.components

import android.view.KeyEvent
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.FormState
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.inputs.textfield.TextFieldColors
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.overlay.multiselect.PantrixMultiSelect
import com.pantrixui.android.components.overlay.select.PantrixSelect
import com.pantrixui.android.components.overlay.select.SelectColors
import com.pantrixui.android.components.overlay.select.SelectOption
import com.pantrixui.android.components.overlay.select.SelectStyle
import com.pantrixui.android.testing.pressAsTheWindowDoes
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A select's overloads. Bound to a form's field, the field's value is the choice, a choice changes the field and
 * marks it touched, the field's error takes the help's place, the field's id is the key, and the form can send the
 * focus to the select. And what each overload is told, of a select and of a multi select, reaches the control
 * underneath it.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SelectOverloadsTest {
    /** The field's value is what the box shows. A choice changes the field, marks it touched and closes the list. */
    @Test
    fun the_box_shows_the_field_s_value_and_a_choice_changes_the_field() = runComposeUiTest {
        lateinit var field: FormField<String?>
        setContent {
            TestTheme {
                field = rememberFormState().plan(initial = "team")
                OnAPage { PantrixSelect(field = field, options = PLANS, label = "Plan") }
            }
        }
        assertEquals(listOf("Plan", "Team"), said(SELECT))
        assertFalse(field.touched)

        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(PRO).performClick()
        waitForIdle()
        assertEquals("pro", field.value)
        assertTrue(field.touched)
        onNodeWithTag(LIST).assertDoesNotExist()
        assertEquals(listOf("Plan", "Pro"), said(SELECT))
    }

    /**
     * While the field is in error its message stands where the help stood and is what a screen reader is told, and a
     * choice that puts the field right brings the help back.
     */
    @Test
    fun the_field_s_error_takes_the_help_s_place_and_a_choice_puts_it_right() = runComposeUiTest {
        lateinit var form: FormState
        setContent {
            TestTheme {
                form = rememberFormState()
                OnAPage { PantrixSelect(field = form.plan(), options = PLANS, label = "Plan", supportingText = HELP) }
            }
        }
        onNodeWithText(HELP, useUnmergedTree = true).assertExists()
        onNodeWithTag(SELECT).assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))

        runOnIdle { assertFalse(form.validateAll()) }
        waitForIdle()
        onNodeWithText(REQUIRED, useUnmergedTree = true).assertExists()
        onNodeWithText(HELP, useUnmergedTree = true).assertDoesNotExist()
        onNodeWithTag(SELECT).assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, REQUIRED))

        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(PRO).performClick()
        waitForIdle()
        onNodeWithText(HELP, useUnmergedTree = true).assertExists()
        onNodeWithText(REQUIRED, useUnmergedTree = true).assertDoesNotExist()
        onNodeWithTag(SELECT).assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
    }

    /** A choice is checked as it is made, and not when the focus leaves: a rule's message shows at once. */
    @Test
    fun a_choice_a_rule_refuses_shows_the_rule_s_message_at_once() = runComposeUiTest {
        lateinit var field: FormField<String?>
        setContent {
            TestTheme {
                field = rememberFormState().field("plan", initial = null, Rules.satisfies(NOT_FREE) { it != "free" })
                OnAPage { PantrixSelect(field = field, options = PLANS) }
            }
        }
        assertNull(field.error)
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(FREE).performClick()
        waitForIdle()
        assertEquals(NOT_FREE, field.error)
        onNodeWithText(NOT_FREE, useUnmergedTree = true).assertExists()
    }

    /** A form that is reset puts the field back to what it started as, and the box shows its placeholder again. */
    @Test
    fun a_form_that_is_reset_empties_the_box() = runComposeUiTest {
        lateinit var form: FormState
        setContent {
            TestTheme {
                form = rememberFormState()
                OnAPage { PantrixSelect(field = form.plan(), options = PLANS, placeholder = PLACEHOLDER) }
            }
        }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(PRO).performClick()
        waitForIdle()
        onNodeWithText(PLACEHOLDER, useUnmergedTree = true).assertDoesNotExist()

        runOnIdle { form.reset() }
        waitForIdle()
        onNodeWithText(PLACEHOLDER, useUnmergedTree = true).assertExists()
        onNodeWithText("Pro", useUnmergedTree = true).assertDoesNotExist()
    }

    /** A form that is submitted with the field in error can send the focus to the select. */
    @Test
    fun a_form_can_send_the_focus_to_the_select_in_error() = runComposeUiTest {
        lateinit var form: FormState
        setKeyboardContent {
            TestTheme {
                form = rememberFormState()
                OnAPage { PantrixSelect(field = form.plan(), options = PLANS) }
            }
        }
        runOnIdle {
            assertFalse(form.validateAll())
            assertTrue(form.focusFirstError())
        }
        waitForIdle()
        onNodeWithTag(SELECT).assertIsFocused()
    }

    /** The field's id is the select's key: its list, its search field and its options are named by it. */
    @Test
    fun the_field_s_id_is_the_select_s_key() = runComposeUiTest {
        setContent {
            TestTheme {
                OnAPage { PantrixSelect(field = rememberFormState().plan(), options = PLANS, searchable = true) }
            }
        }
        onNodeWithTag(SELECT).performClick()
        listOf(LIST, SEARCH, FREE, PRO, TEAM).forEach { onNodeWithTag(it).assertExists() }
    }

    /** What the overload for a field is told reaches the select underneath, every part of it. */
    @Test
    fun what_a_bound_select_is_told_reaches_the_select_underneath() = runComposeUiTest {
        val source = MutableInteractionSource()
        val heard = mutableListOf<Interaction>()
        var enabled by mutableStateOf(true)
        setContent {
            TestTheme {
                LaunchedEffect(source) { source.interactions.collect { heard += it } }
                OnAPage {
                    PantrixSelect(
                        field = rememberFormState().plan(),
                        options = PLANS,
                        modifier = Modifier.testTag(OUTER),
                        enabled = enabled,
                        label = "Plan",
                        placeholder = PLACEHOLDER,
                        supportingText = HELP,
                        searchable = true,
                        searchPlaceholder = SEARCH_WORDS,
                        style = OWN_ROWS,
                        fieldStyle = OWN_BOX,
                        colors = SelectColors(content = OWN_AMBER),
                        fieldColors = TextFieldColors(placeholder = OWN_PINK),
                        contentDescription = DESCRIPTION,
                        interactionSource = source
                    )
                }
            }
        }
        listOf("Plan", PLACEHOLDER, HELP).forEach { onNodeWithText(it, useUnmergedTree = true).assertExists() }
        onNodeWithTag(OUTER, useUnmergedTree = true).assertExists()
        onNodeWithTag(SELECT).assert(
            SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf(DESCRIPTION))
        )
        assertEquals(dp(OWN_BOX_WIDTH), bounds(SELECT).width)
        assertEquals(OWN_PINK, inkOf(PLACEHOLDER))

        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        assertEquals(1, heard.filterIsInstance<PressInteraction.Press>().size)
        onNodeWithTag(SEARCH).assert(
            SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf(SEARCH_WORDS))
        )
        assertEquals(dp(OWN_ROW_HEIGHT), bounds(PRO).height)
        assertEquals(OWN_AMBER, inkOf("Pro", within = LIST))

        pressAsTheWindowDoes(LIST, KeyEvent.KEYCODE_ESCAPE)
        enabled = false
        waitForIdle()
        onNodeWithTag(SELECT).assertIsNotEnabled()
    }

    /** What a multi select's overload for a field is told reaches the multi select underneath, every part of it. */
    @Test
    fun what_a_bound_multi_select_is_told_reaches_the_multi_select_underneath() = runComposeUiTest {
        val source = MutableInteractionSource()
        val heard = mutableListOf<Interaction>()
        var enabled by mutableStateOf(true)
        setContent {
            TestTheme {
                LaunchedEffect(source) { source.interactions.collect { heard += it } }
                OnAPage {
                    PantrixMultiSelect(
                        field = rememberFormState().field("plan", initial = emptySet()),
                        options = PLANS,
                        modifier = Modifier.testTag(OUTER),
                        enabled = enabled,
                        label = "Plans",
                        placeholder = PLACEHOLDER,
                        supportingText = HELP,
                        valueText = SUMMARY,
                        searchable = true,
                        searchPlaceholder = SEARCH_WORDS,
                        style = OWN_ROWS,
                        fieldStyle = OWN_BOX,
                        colors = SelectColors(content = OWN_AMBER),
                        fieldColors = TextFieldColors(placeholder = OWN_PINK),
                        contentDescription = DESCRIPTION,
                        interactionSource = source
                    )
                }
            }
        }
        listOf("Plans", PLACEHOLDER, HELP).forEach { onNodeWithText(it, useUnmergedTree = true).assertExists() }
        onNodeWithTag(OUTER, useUnmergedTree = true).assertExists()
        onNodeWithTag(MULTI).assert(
            SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf(DESCRIPTION))
        )
        assertEquals(dp(OWN_BOX_WIDTH), bounds(MULTI).width)
        assertEquals(OWN_PINK, inkOf(PLACEHOLDER))

        onNodeWithTag(MULTI).performClick()
        waitForIdle()
        assertEquals(1, heard.filterIsInstance<PressInteraction.Press>().size)
        onNodeWithTag(MULTI_SEARCH).assert(
            SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf(SEARCH_WORDS))
        )
        assertEquals(dp(OWN_ROW_HEIGHT), bounds(MULTI_PRO).height)
        assertEquals(OWN_AMBER, inkOf("Pro", within = MULTI_LIST))

        onNodeWithTag(MULTI_PRO).performClick()
        waitForIdle()
        onNodeWithText(SUMMARY, useUnmergedTree = true).assertExists()

        pressAsTheWindowDoes(MULTI_LIST, KeyEvent.KEYCODE_ESCAPE)
        enabled = false
        waitForIdle()
        onNodeWithTag(MULTI).assertIsNotEnabled()
    }

    /** What the caller keeps of a field's interactions is the field's: a press on it is heard there. */
    @Test
    fun a_hoisted_source_hears_the_presses_on_a_select_and_on_a_multi_select() = runComposeUiTest {
        val ofOne = MutableInteractionSource()
        val ofSeveral = MutableInteractionSource()
        val heard = mutableListOf<Pair<String, Interaction>>()
        setContent {
            TestTheme {
                LaunchedEffect(Unit) { ofOne.interactions.collect { heard += "one" to it } }
                LaunchedEffect(Unit) { ofSeveral.interactions.collect { heard += "several" to it } }
                OnAPage {
                    PantrixSelect(
                        options = PLANS,
                        selected = null,
                        onSelect = {},
                        tagKey = "plan",
                        interactionSource = ofOne
                    )
                }
                Box(Modifier.offset(x = 600.dp, y = 200.dp)) {
                    PantrixMultiSelect(
                        options = PLANS,
                        selected = emptySet(),
                        onSelectionChange = {},
                        tagKey = "plan",
                        interactionSource = ofSeveral
                    )
                }
            }
        }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        assertEquals(listOf("one"), heard.filter { it.second is PressInteraction.Press }.map { it.first })

        pressAsTheWindowDoes(LIST, KeyEvent.KEYCODE_ESCAPE)
        onNodeWithTag(MULTI).performClick()
        waitForIdle()
        assertEquals(listOf("one", "several"), heard.filter { it.second is PressInteraction.Press }.map { it.first })
    }

    private fun ComposeUiTest.bounds(tag: String): Rect = onNodeWithTag(tag).fetchSemanticsNode().boundsOnTheScreen

    /** What the node tagged [tag] says: its texts, in the order a screen reader is told them. */
    private fun ComposeUiTest.said(tag: String): List<String> =
        onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsProperties.Text].map { it.text }

    private fun ComposeUiTest.dp(value: Int): Float = with(density) { value.dp.toPx() }
}

/** The window as a page, with [content] placed at a point of it that has room for a list on every side. */
@Composable
private fun OnAPage(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.offset(x = 100.dp, y = 200.dp)) { content() }
    }
}

/** A field of a plan that has to be chosen: nothing is, until one is, unless the form starts with one. */
@Composable
private fun FormState.plan(initial: String? = null): FormField<String?> =
    field("plan", initial = initial, Rules.required<String>(REQUIRED))

private val PLANS = listOf(
    SelectOption(value = "free", label = "Free", tagKey = "free"),
    SelectOption(value = "pro", label = "Pro", tagKey = "pro"),
    SelectOption(value = "team", label = "Team", tagKey = "team")
)

/** A style of the call's own for the list, and one for the box: each changes one thing that is measured. */
private const val OWN_ROW_HEIGHT = 60
private const val OWN_BOX_WIDTH = 333
private val OWN_ROWS = SelectStyle(itemHeight = OWN_ROW_HEIGHT.dp)
private val OWN_BOX = TextFieldStyle(minWidth = OWN_BOX_WIDTH.dp)

private const val SELECT = "Select_plan"
private const val LIST = "SelectList_plan"
private const val SEARCH = "SelectSearch_plan"
private const val FREE = "$SELECT.SelectOption_free"
private const val PRO = "$SELECT.SelectOption_pro"
private const val TEAM = "$SELECT.SelectOption_team"
private const val MULTI = "MultiSelect_plan"
private const val MULTI_LIST = "MultiSelectList_plan"
private const val MULTI_SEARCH = "MultiSelectSearch_plan"
private const val MULTI_PRO = "$MULTI.MultiSelectOption_pro"

/** A tag of the caller's own, on the modifier it gives the whole field. */
private const val OUTER = "outer"

private const val HELP = "You can change it later"
private const val REQUIRED = "Choose a plan"
private const val NOT_FREE = "This workspace needs a paid plan"
private const val PLACEHOLDER = "No plan yet"
private const val SEARCH_WORDS = "Search the plans"
private const val SUMMARY = "One plan"
private const val DESCRIPTION = "The plan you pay for"

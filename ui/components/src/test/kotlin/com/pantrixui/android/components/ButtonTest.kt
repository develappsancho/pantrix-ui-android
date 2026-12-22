package com.pantrixui.android.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonSizeStyle
import com.pantrixui.android.components.elements.button.ButtonStyle
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.button.labelStyle
import com.pantrixui.android.components.elements.form.FormState
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.style.ProvidePantrixStyles
import com.pantrixui.android.foundation.token.style.pantrixStyles
import com.pantrixui.android.foundation.token.typography.PantrixTypography
import com.pantrixui.android.foundation.token.typography.TypeRole
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.RecordingHaptics
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * What a button does when it is pressed, and what a screen reader knows about it: a click runs its action and is
 * reported, a disabled or loading button does neither, and a form it submits is validated first.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ButtonTest {
    @Test
    fun a_click_runs_the_action_and_is_reported() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var clicks = 0
        setContent {
            TestTheme(analytics = analytics) {
                PantrixButton(text = "Save", onClick = { clicks++ }, variant = ButtonVariant.Outline, tagKey = "save")
            }
        }
        onNodeWithTag("Button_save")
            .assertTextEquals("Save")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertHasClickAction()
            .performClick()
        assertEquals(1, clicks)
        val event = analytics.events.single()
        assertEquals(listOf("Button", "click", "Button_save"), listOf(event.component, event.action, event.testTag))
        assertEquals(mapOf("variant" to "Outline"), event.props)
    }

    @Test
    fun a_disabled_button_does_nothing() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var clicks = 0
        setContent {
            TestTheme(analytics = analytics) {
                PantrixButton(text = "Save", onClick = { clicks++ }, enabled = false, tagKey = "save")
            }
        }
        onNodeWithTag("Button_save").assertIsNotEnabled().performClick()
        assertEquals(0, clicks)
        assertTrue(analytics.events.isEmpty(), "a disabled button reported ${analytics.events}")
    }

    @Test
    fun a_loading_button_says_it_is_loading_and_does_nothing() = runComposeUiTest {
        var clicks = 0
        setContent {
            TestTheme { PantrixButton(text = "Save", onClick = { clicks++ }, loading = true, tagKey = "save") }
        }
        onNodeWithTag("Button_save")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Loading"))
            .assertIsNotEnabled()
            .performClick()
        assertEquals(0, clicks)
    }

    @Test
    fun a_loading_button_shows_a_spinner_in_place_of_its_leading_icon() = runComposeUiTest {
        var loading by mutableStateOf(false)
        setContent {
            TestTheme {
                PantrixButton(
                    text = "Save",
                    onClick = {},
                    loading = loading,
                    leadingIcon = { PantrixIcon(PantrixIcons.Check, contentDescription = null, tagKey = "leading") },
                    trailingIcon = {
                        PantrixIcon(PantrixIcons.ChevronForward, contentDescription = null, tagKey = "trailing")
                    },
                    tagKey = "save"
                )
            }
        }
        onNodeWithTag("Icon_leading", useUnmergedTree = true).assertExists()
        onNodeWithTag("Icon_trailing", useUnmergedTree = true).assertExists()
        loading = true
        waitForIdle()
        onNodeWithTag("Icon_leading", useUnmergedTree = true).assertDoesNotExist()
        onNodeWithTag("Icon_trailing", useUnmergedTree = true).assertExists()
    }

    /** The spinner is as large as an icon of the button's size, so that a button is as wide loading as it was. */
    @Test
    fun a_loading_button_s_spinner_is_as_large_as_its_size_s_icon() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    ButtonSize.entries.forEach { size ->
                        PantrixButton(text = "Save", onClick = {}, size = size, loading = true, tagKey = size.name)
                    }
                }
            }
        }
        val spinners = ButtonSize.entries.map { size ->
            val spinner = onNodeWithTag("Button_${size.name.lowercase()}", useUnmergedTree = true).onChildren()[0]
            spinner.getUnclippedBoundsInRoot().width
        }
        assertEquals(listOf(16.dp, 20.dp, 24.dp, 28.dp, 32.dp), spinners)
    }

    @Test
    fun a_description_names_the_button_for_a_screen_reader() = runComposeUiTest {
        setContent {
            TestTheme { PantrixButton(text = "+", onClick = {}, contentDescription = "Add a row", tagKey = "add") }
        }
        onNodeWithTag("Button_add").assertContentDescriptionEquals("Add a row")
    }

    /**
     * A description stands for what is in the button: a screen reader hears it alone, and not the label or the content
     * after it as a second name. The button is still a button that can be pressed, and says that it is loading.
     */
    @Test
    fun a_description_is_all_a_screen_reader_hears_of_a_button() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixButton(text = "+", onClick = {}, contentDescription = "Add a row", tagKey = "add")
                    PantrixButton(
                        text = "Save",
                        onClick = {},
                        loading = true,
                        contentDescription = "Save the draft",
                        tagKey = "save"
                    )
                    PantrixButton(onClick = {}, contentDescription = "Pay 120 lira", tagKey = "pay") {
                        PantrixText("Pay")
                        PantrixText("120")
                    }
                }
            }
        }
        listOf("add", "save", "pay").forEach { key ->
            onNodeWithTag("Button_$key")
                .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Text))
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        }
        onNodeWithTag("Button_add").assertContentDescriptionEquals("Add a row").assertHasClickAction()
        onNodeWithTag("Button_save")
            .assertContentDescriptionEquals("Save the draft")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Loading"))
        onNodeWithTag("Button_pay").assertContentDescriptionEquals("Pay 120 lira")
        // What is drawn is still there, for a test to find.
        onNodeWithText("+", useUnmergedTree = true).assertExists()
    }

    @Test
    fun the_slot_form_shows_its_content_and_takes_clicks() = runComposeUiTest {
        var clicks = 0
        setContent {
            TestTheme {
                PantrixButton(onClick = { clicks++ }, contentDescription = "Next page", tagKey = "next") {
                    PantrixIcon(PantrixIcons.ArrowForward, contentDescription = null, tagKey = "arrow")
                }
            }
        }
        onNodeWithTag("Icon_arrow", useUnmergedTree = true).assertExists()
        onNodeWithTag("Button_next").assertContentDescriptionEquals("Next page").performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun a_small_button_still_takes_the_platform_touch_target() = runComposeUiTest {
        var clicks = 0
        setContent {
            TestTheme {
                Box(Modifier.testTag("room")) {
                    PantrixButton(text = "Save", onClick = { clicks++ }, size = ButtonSize.ExtraSmall, tagKey = "save")
                }
            }
        }
        // The layout keeps room for a finger around the smaller button, and a touch in that room reaches it.
        onNodeWithTag("room").assertHeightIsAtLeast(48.dp)
        onNodeWithTag("Button_save").performTouchInput { click(Offset(centerX, -ABOVE_THE_BUTTON.toPx())) }
        assertEquals(1, clicks)
    }

    /**
     * A button is as tall as its style says while its label fits in that, and as tall as its label where a reader's
     * larger type makes the label taller. A height that stayed as it was set cut the top and the bottom off the words.
     */
    @Test
    fun a_button_grows_with_a_label_set_larger_than_it() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = LARGE_TYPE)) {
                        ButtonSize.entries.forEach { size ->
                            PantrixButton(text = "Send ${size.ordinal}", onClick = {}, size = size, tagKey = size.name)
                            PantrixText(text = "Only ${size.ordinal}", style = size.labelStyle())
                        }
                    }
                }
            }
        }
        val heights = listOf(24.dp, 32.dp, 40.dp, 48.dp, 56.dp)
        ButtonSize.entries.forEach { size ->
            val button = onNodeWithTag("Button_${size.name.lowercase()}").getUnclippedBoundsInRoot()
            val label = onNodeWithText("Send ${size.ordinal}", useUnmergedTree = true).getUnclippedBoundsInRoot()
            val alone = onNodeWithText("Only ${size.ordinal}").getUnclippedBoundsInRoot()
            assertEquals(alone.height, label.height, "the label of a $size button is as tall as its words are")
            assertEquals(maxOf(heights[size.ordinal], label.height), button.height, "the height of a $size button")
            assertTrue(label.top >= button.top && label.bottom <= button.bottom, "the label is $label in $button")
        }
    }

    @Test
    fun each_size_sets_its_label_in_its_own_step_of_the_type_scale() = runComposeUiTest {
        lateinit var typography: PantrixTypography
        setContent {
            TestTheme {
                typography = PantrixTheme.typography
                Column {
                    ButtonSize.entries.forEach { size -> PantrixButton(text = size.name, onClick = {}, size = size) }
                }
            }
        }
        val steps = mapOf(
            ButtonSize.ExtraSmall to typography.caption,
            ButtonSize.Small to typography.footnote,
            ButtonSize.Medium to typography.label,
            ButtonSize.Large to typography.body,
            ButtonSize.ExtraLarge to typography.callout
        )
        steps.forEach { (size, step) ->
            val label = onNodeWithText(size.name, useUnmergedTree = true).textLayout().layoutInput.style
            assertEquals(step.fontSize, label.fontSize, "$size's type size")
            assertEquals(step.lineHeight, label.lineHeight, "$size's line height")
            // Every size is still a label: the weight and the tracking stay the label's.
            assertEquals(typography.label.fontWeight, label.fontWeight, "$size's weight")
            assertEquals(typography.label.letterSpacing, label.letterSpacing, "$size's tracking")
        }
    }

    /** A theme that gives a size another step or a weight sets that size's labels in them, and no other size's. */
    @Test
    fun a_size_s_label_takes_the_step_and_the_weight_its_style_gives() = runComposeUiTest {
        lateinit var typography: PantrixTypography
        val bold = ButtonStyle(medium = ButtonSizeStyle(labelRole = TypeRole.Body, labelWeight = FontWeight.Bold))
        setContent {
            TestTheme {
                typography = PantrixTheme.typography
                ProvidePantrixStyles(pantrixStyles(ButtonStyle.override(bold))) {
                    Column {
                        PantrixButton(text = "Save", onClick = {})
                        PantrixButton(text = "Cancel", onClick = {}, size = ButtonSize.Small)
                    }
                }
            }
        }
        val medium = onNodeWithText("Save", useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(typography.body.fontSize, medium.fontSize, "the step the theme gives the medium size")
        assertEquals(FontWeight.Bold, medium.fontWeight, "the weight it gives it")
        assertEquals(typography.label.letterSpacing, medium.letterSpacing, "the label's tracking still")
        val small = onNodeWithText("Cancel", useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(typography.footnote.fontSize, small.fontSize, "the small size keeps its own step")
        assertEquals(typography.label.fontWeight, small.fontWeight, "and the label's weight")
    }

    @Test
    fun a_full_width_button_spans_its_container() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.width(300.dp)) {
                    PantrixButton(text = "Save", onClick = {}, fullWidth = true, tagKey = "save")
                }
            }
        }
        onNodeWithTag("Button_save").assertWidthIsEqualTo(300.dp)
    }

    @Test
    fun an_invalid_form_keeps_the_action_back_and_focuses_its_first_error() = runComposeUiTest {
        val haptics = RecordingHaptics()
        var saves = 0
        setKeyboardContent {
            TestTheme(haptics = haptics) {
                val form = rememberFormState()
                val name = form.field("name", "", Rules.notBlank("Required"))
                Column {
                    Box(Modifier.testTag("name").focusRequester(name.focusRequester).focusable())
                    PantrixButton(text = "Save", onClick = { saves++ }, form = form, tagKey = "save")
                }
            }
        }
        onNodeWithTag("Button_save").performClick()
        assertEquals(0, saves)
        assertEquals(listOf(HapticType.Error), haptics.played)
        onNodeWithTag("name").assertIsFocused()
    }

    @Test
    fun a_valid_form_lets_the_action_run() = runComposeUiTest {
        var saves = 0
        setContent {
            TestTheme {
                val form = rememberFormState()
                form.field("name", "Ada", Rules.notBlank("Required"))
                PantrixButton(text = "Save", onClick = { saves++ }, form = form, tagKey = "save")
            }
        }
        onNodeWithTag("Button_save").performClick()
        assertEquals(1, saves)
    }

    @Test
    fun a_form_being_submitted_shows_its_button_loading() = runComposeUiTest {
        val release = CompletableDeferred<Unit>()
        setContent {
            TestTheme {
                val form = rememberFormState()
                val scope = rememberCoroutineScope()
                PantrixButton(
                    text = "Save",
                    onClick = { scope.launch { form.submit { release.await() } } },
                    form = form,
                    tagKey = "save"
                )
            }
        }
        onNodeWithTag("Button_save").performClick()
        waitForIdle()
        onNodeWithTag("Button_save")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Loading"))
        release.complete(Unit)
        waitForIdle()
        onNodeWithTag("Button_save").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.StateDescription))
    }

    @Test
    fun enter_in_a_form_presses_the_button_that_submits_it() = runComposeUiTest {
        var saves = 0
        lateinit var form: FormState
        setContent {
            TestTheme {
                form = rememberFormState()
                form.field("name", "Ada", Rules.notBlank("Required"))
                PantrixButton(text = "Save", onClick = { saves++ }, form = form, tagKey = "save")
            }
        }
        runOnIdle { form.requestSubmit() }
        assertEquals(1, saves)
    }

    /**
     * A pointer over a button lays a light cover of its content colour on it, so a mouse shows what a click would
     * press, and the cover goes with the pointer. A button that cannot be pressed takes none.
     */
    @Test
    fun a_pointer_over_a_button_lays_a_cover_on_it_and_one_that_cannot_be_pressed_takes_none() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixButton(text = "Save", onClick = {}, variant = ButtonVariant.Text, tagKey = "save")
                PantrixButton("Send", onClick = {}, enabled = false, variant = ButtonVariant.Text, tagKey = "send")
            }
        }

        fun ground(tag: String) = drawnAs(tag).let { it[it.width / 2, 2] }
        assertEquals(COLOR_PAGE, ground("Button_save"), "a button at rest")
        onNodeWithTag("Button_save").performMouseInput { moveTo(center) }
        waitForIdle()
        assertNotEquals(COLOR_PAGE, ground("Button_save"), "a button under a pointer")
        onNodeWithTag("Button_send").performMouseInput { moveTo(center) }
        waitForIdle()
        assertEquals(COLOR_PAGE, ground("Button_send"), "one that cannot be pressed")
        assertEquals(COLOR_PAGE, ground("Button_save"), "the one the pointer left")
    }

    private companion object {
        /** Above the visible button, inside the room around it: an extra-small button is well under 48dp tall. */
        val ABOVE_THE_BUTTON = 6.dp

        /** A type three times the size it is set in: larger than any a user can ask Android for. */
        const val LARGE_TYPE = 3f
    }

    /**
     * A button's label is a text Android lays out its own way: over a font scale of 1.03 a size in sp goes through a
     * table and not through one factor. At the font scales a user can set, the button is as tall as its label and no
     * label is cut.
     */
    @Test
    @Config(qualifiers = QUALIFIERS)
    fun a_button_is_as_tall_as_its_label_at_every_font_scale() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false) {
                Column {
                    FONT_SCALES.forEachIndexed { index, scale ->
                        CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = scale)) {
                            PantrixButton("Save $index", onClick = {}, size = ButtonSize.ExtraSmall, tagKey = "s$index")
                        }
                    }
                }
            }
        }
        val heights = FONT_SCALES.indices.map { index ->
            val button = boundsOf("Button_s$index")
            val label = onNodeWithText("Save $index", useUnmergedTree = true).getUnclippedBoundsInRoot()
            val scale = FONT_SCALES[index]
            assertEquals(maxOf(EXTRA_SMALL, label.height), button.height, "the button at a font scale of $scale")
            assertTrue(
                label.top >= button.top && label.bottom <= button.bottom,
                "at a font scale of $scale the label is $label in the button $button"
            )
            button.height
        }
        assertEquals(EXTRA_SMALL, heights.first(), "the button as it is set")
        assertTrue(heights.last() > EXTRA_SMALL, "the button grew with the largest type: $heights")
    }

    private fun ComposeUiTest.boundsOf(tag: String): DpRect = onNodeWithTag(tag).getUnclippedBoundsInRoot()
}

/** The smallest button: the first whose label a larger type outgrows. */
private val EXTRA_SMALL = 24.dp

/** The font scales a user can set: as set, under the one Android scales by a table from, over it, and the largest. */
private val FONT_SCALES = listOf(1f, 1.02f, 1.3f, 2f)

/** The window of the test, and the SDK Robolectric draws natively, as the screenshot tests have them. */
private const val QUALIFIERS = "w400dp-h800dp-mdpi"

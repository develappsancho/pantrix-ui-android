package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.card.CardColors
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.container.scaffold.PantrixScaffold
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.container.tab.PantrixTabs
import com.pantrixui.android.components.container.tab.TabItem
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.components.elements.chip.ChipColors
import com.pantrixui.android.components.elements.chip.PantrixChip
import com.pantrixui.android.components.elements.link.PantrixLink
import com.pantrixui.android.components.elements.radiobutton.PantrixRadioButton
import com.pantrixui.android.components.elements.radiobutton.PantrixRadioGroup
import com.pantrixui.android.components.elements.radiobutton.RadioOption
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.autoresizetextfield.PantrixAutoResizeTextField
import com.pantrixui.android.components.inputs.filledautoresizetextfield.PantrixFilledAutoResizeTextField
import com.pantrixui.android.components.inputs.filledsecuretextfield.PantrixFilledSecureTextField
import com.pantrixui.android.components.inputs.filledtextfield.PantrixFilledTextField
import com.pantrixui.android.components.inputs.securetextfield.PantrixSecureTextField
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * What a text is drawn in where it is given no colour.
 *
 * On the theme's own grounds, the background and a surface, it is a text token: `textPrimary`, and `textDisabled`
 * for the text of what cannot be used. On a fill it is the colour that reads on the fill: a role's `onColor`, a
 * card's own content colour, the disabled content on the disabled container.
 *
 * The built-in themes give `onSurface` and `textPrimary` one colour, and `disabledContent` and
 * `textDisabled` another, so a test in them cannot say which of them a text took. These run in [TOLD_APART], where
 * each is a colour of its own.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TextColorTest {
    @Test
    fun the_colours_these_tests_tell_apart_are_each_their_own() {
        val colors = TOLD_APART
        val told = listOf(
            colors.onSurface,
            colors.textPrimary,
            colors.textSecondary,
            colors.textDisabled,
            colors.disabledContent,
            colors.primary.onColor,
            colors.primary.onContainer,
            colors.neutral.onContainer
        )
        assertEquals(told.size, told.toSet().size, "two of them are one colour: $told")
    }

    @Test
    fun a_text_on_the_theme_s_own_grounds_is_the_primary_text_colour() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                val colors = PantrixTheme.colors
                Column {
                    PantrixText(text = "On nothing")
                    PantrixSurface { PantrixText(text = "On a surface") }
                    PantrixSurface(color = colors.background) { PantrixText(text = "On the background") }
                    // No role has it, so nothing says what reads on it: the text keeps its own colour.
                    PantrixSurface(color = OWN_BROWN) { PantrixText(text = "On a colour of no role") }
                    PantrixCard(variant = CardVariant.Elevated) { PantrixText(text = "In an elevated card") }
                    PantrixCard(variant = CardVariant.Outlined) { PantrixText(text = "In an outlined card") }
                    PantrixCard(variant = CardVariant.Filled, colors = CardColors(container = colors.surface)) {
                        PantrixText(text = "In a card given the surface")
                    }
                    Box(Modifier.size(PAGE)) {
                        PantrixScaffold { PantrixText(text = "On the page") }
                    }
                    Box(Modifier.size(PAGE)) {
                        PantrixScaffold(containerColor = colors.surface) { PantrixText(text = "On a page of surface") }
                    }
                }
            }
        }
        val texts = listOf(
            "On nothing",
            "On a surface",
            "On the background",
            "On a colour of no role",
            "In an elevated card",
            "In an outlined card",
            "In a card given the surface",
            "On the page",
            "On a page of surface"
        )
        texts.forEach { text -> assertEquals(TOLD_APART.textPrimary, inkOf(text), text) }
    }

    @Test
    fun a_text_on_a_fill_takes_the_colour_that_reads_on_it() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                val colors = PantrixTheme.colors
                Column {
                    PantrixSurface(color = colors.primary.color) { PantrixText(text = "On the brand") }
                    PantrixSurface(color = colors.primary.container) { PantrixText(text = "On its container") }
                    PantrixSurface(contentColor = OWN_PINK) { PantrixText(text = "Told by the surface") }
                    PantrixCard(variant = CardVariant.Filled) { PantrixText(text = "In a filled card") }
                    PantrixCard(colors = CardColors(container = colors.danger.color)) {
                        PantrixText(text = "In a card of a role")
                    }
                    PantrixCard(colors = CardColors(container = OWN_PURPLE, content = OWN_AMBER)) {
                        PantrixText(text = "In a card of its own")
                    }
                    PantrixButton(text = "Save", onClick = {})
                    PantrixButton(text = "Delete", onClick = {}, variant = ButtonVariant.Destructive)
                    ProvidePantrixContentColor(OWN_TEAL) { PantrixText(text = "Told by the caller") }
                }
            }
        }
        val colors = TOLD_APART
        val expected = mapOf(
            "On the brand" to colors.primary.onColor,
            "On its container" to colors.primary.onContainer,
            "Told by the surface" to OWN_PINK,
            "In a filled card" to colors.neutral.onContainer,
            "In a card of a role" to colors.danger.onColor,
            "In a card of its own" to OWN_AMBER,
            "Save" to colors.primary.onColor,
            "Delete" to colors.danger.onColor,
            "Told by the caller" to OWN_TEAL
        )
        assertEquals(expected, expected.mapValues { (text, _) -> inkOf(text) })
    }

    /** A surface on a fill is a ground again: what the fill gave its content does not reach a text on the surface. */
    @Test
    fun a_ground_inside_a_fill_gives_a_text_its_own_colour_back() = runComposeUiTest {
        val provided = mutableMapOf<String, Color>()
        setContent {
            TestTheme(colors = TOLD_APART) {
                PantrixSurface(color = PantrixTheme.colors.primary.color) {
                    Column {
                        PantrixSurface {
                            provided["surface"] = LocalPantrixContentColor.current
                            PantrixText(text = "A surface on the brand")
                        }
                        PantrixCard {
                            provided["card"] = LocalPantrixContentColor.current
                            PantrixText(text = "A card on the brand")
                        }
                        Box(Modifier.size(PAGE)) {
                            PantrixScaffold {
                                provided["scaffold"] = LocalPantrixContentColor.current
                                PantrixText(text = "A page on the brand")
                            }
                        }
                    }
                }
            }
        }
        listOf("A surface on the brand", "A card on the brand", "A page on the brand").forEach { text ->
            assertEquals(TOLD_APART.textPrimary, inkOf(text), text)
        }
        // A ground gives none at all: an icon and a spinner on it draw in their own defaults too.
        assertEquals(
            mapOf("surface" to Color.Unspecified, "card" to Color.Unspecified, "scaffold" to Color.Unspecified),
            provided
        )
    }

    @Test
    fun what_is_typed_in_a_field_is_the_primary_text_colour() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                Column {
                    PantrixTextField(state = rememberTextFieldState("Ada"), tagKey = "a")
                    PantrixFilledTextField(state = rememberTextFieldState("Ada"), tagKey = "a")
                    PantrixSecureTextField(state = rememberTextFieldState("Ada"), tagKey = "a")
                    PantrixFilledSecureTextField(state = rememberTextFieldState("Ada"), tagKey = "a")
                    PantrixAutoResizeTextField(state = rememberTextFieldState("Ada"), tagKey = "a")
                    PantrixFilledAutoResizeTextField(state = rememberTextFieldState("Ada"), tagKey = "a")
                }
            }
        }
        FIELDS.forEach { field -> assertEquals(TOLD_APART.textPrimary, typedIn("${field}_a"), field) }
    }

    @Test
    fun a_chip_s_label_is_the_primary_text_colour_and_on_a_fill_the_fill_s_pair() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                val colors = PantrixTheme.colors
                Column {
                    PantrixChip(label = "Plain", onClick = {})
                    PantrixChip(
                        label = "Given the surface",
                        onClick = {},
                        colors = ChipColors(container = colors.surface)
                    )
                    PantrixChip(
                        label = "Given the brand",
                        onClick = {},
                        colors = ChipColors(container = colors.primary.color)
                    )
                    PantrixChip(label = "Chosen", selected = true, onSelectedChange = {})
                }
            }
        }
        val colors = TOLD_APART
        val expected = mapOf(
            "Plain" to colors.textPrimary,
            "Given the surface" to colors.textPrimary,
            "Given the brand" to colors.primary.onColor,
            "Chosen" to colors.primary.onContainer
        )
        assertEquals(expected, expected.mapValues { (text, _) -> inkOf(text) })
    }

    /** On a surface they took the surface's content colour: the label of a control is a text like any other. */
    @Test
    fun the_labels_of_controls_on_a_surface_are_the_primary_text_colour() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                PantrixSurface {
                    Column {
                        PantrixCheckbox(checked = false, onCheckedChange = {}, label = "Terms")
                        PantrixRadioButton(selected = false, onClick = {}, label = "Card")
                        PantrixSwitchButton(checked = false, onCheckedChange = {}, label = "Wi-Fi")
                        PantrixRadioGroup(options = PLANS, selected = null, onSelect = {}, label = "Plan")
                        PantrixTextField(state = rememberTextFieldState(), label = "Name")
                    }
                }
            }
        }
        listOf("Terms", "Card", "Wi-Fi", "Plan", "Monthly", "Name").forEach { text ->
            assertEquals(TOLD_APART.textPrimary, inkOf(text), text)
        }
    }

    /**
     * A label, a help text, a link, a tab, an outlined chip, a button with no fill: the text of what cannot be used,
     * on no fill of its own. A disabled filled field has no fill either, so its label, its placeholder and what was
     * typed in it are among them, and an icon in it is drawn with them.
     */
    @Suppress("LongMethod") // Every component that writes a text it cannot use, each on its own row.
    @Test
    fun the_text_of_what_cannot_be_used_is_the_disabled_text_colour_on_a_ground() = runComposeUiTest {
        val given = mutableMapOf<String, Color>()
        setContent {
            TestTheme(colors = TOLD_APART) {
                Column {
                    PantrixCheckbox(
                        checked = false,
                        onCheckedChange = {},
                        enabled = false,
                        label = "Terms",
                        supportingText = "Read"
                    )
                    PantrixRadioButton(
                        selected = false,
                        onClick = {},
                        enabled = false,
                        label = "Card",
                        supportingText = "Visa"
                    )
                    PantrixSwitchButton(
                        checked = false,
                        onCheckedChange = {},
                        enabled = false,
                        label = "Wi-Fi",
                        supportingText = "Off"
                    )
                    PantrixRadioGroup(
                        options = PLANS,
                        selected = null,
                        onSelect = {},
                        enabled = false,
                        label = "Plan",
                        supportingText = "Pick"
                    )
                    PantrixTextField(
                        state = rememberTextFieldState("Ada"),
                        enabled = false,
                        label = "Name",
                        supportingText = "As on your card",
                        maxLength = 10
                    )
                    PantrixFilledTextField(
                        state = rememberTextFieldState("Ankara"),
                        enabled = false,
                        label = "City",
                        supportingText = "Where you live",
                        tagKey = "city"
                    )
                    PantrixFilledTextField(
                        state = rememberTextFieldState(),
                        enabled = false,
                        placeholder = "Street",
                        leadingIcon = { given["a filled field's icon"] = LocalPantrixContentColor.current }
                    )
                    DISABLED_WITHOUT_A_FILL.forEach { (text, variant) ->
                        PantrixButton(
                            text = text,
                            onClick = {},
                            variant = variant,
                            enabled = false,
                            leadingIcon = { given["the icon beside $text"] = LocalPantrixContentColor.current }
                        )
                    }
                    PantrixLink(text = "Terms of use", onClick = {}, enabled = false)
                    PantrixTabs(
                        tabs = listOf(TabItem(label = "Inbox"), TabItem(label = "Drafts", enabled = false)),
                        selectedIndex = 0,
                        onSelect = {}
                    )
                    PantrixChip(label = "Archive", onClick = {}, enabled = false)
                }
            }
        }
        val beside = listOf("Terms", "Read", "Card", "Visa", "Wi-Fi", "Off", "Plan", "Pick")
        val ofTheGroup = listOf("Monthly", "Billed each month")
        val ofFields = listOf("Name", "As on your card", "3/10", "City", "Where you live", "Street")
        val texts = beside + ofTheGroup + ofFields + listOf("Terms of use", "Drafts", "Archive", "Skip", "Cancel")
        texts.forEach { text -> assertEquals(TOLD_APART.textDisabled, inkOf(text), text) }
        assertEquals(TOLD_APART.textDisabled, typedIn("FilledTextField_city"), "what was typed in a filled field")
        // What is drawn with those texts in the same control is drawn in their colour.
        assertEquals(3, given.size, "$given")
        given.forEach { (what, color) -> assertEquals(TOLD_APART.textDisabled, color, what) }
    }

    /**
     * The disabled content colour is the pair of the disabled container: what is written on that fill is drawn in it,
     * and what a disabled button or card gives the content it holds.
     */
    @Test
    fun the_text_on_a_disabled_fill_is_the_disabled_content_colour() = runComposeUiTest {
        var iconInTheBox: Color? = null
        setContent {
            TestTheme(colors = TOLD_APART) {
                Column {
                    PantrixTextField(
                        state = rememberTextFieldState("Ada"),
                        enabled = false,
                        leadingIcon = { iconInTheBox = LocalPantrixContentColor.current },
                        tagKey = "name"
                    )
                    PantrixTextField(state = rememberTextFieldState(), enabled = false, placeholder = "Your name")
                    PantrixChip(label = "In stock", selected = true, onSelectedChange = {}, enabled = false)
                    PantrixSegmentButton(options = DAYS, selected = "day", onSelect = {}, enabled = false)
                    PantrixButton(text = "Save", onClick = {}, enabled = false)
                    PantrixCard(onClick = {}, enabled = false) { PantrixText(text = "Closed") }
                }
            }
        }
        listOf("Your name", "In stock", "Day", "Week", "Save", "Closed").forEach { text ->
            assertEquals(TOLD_APART.disabledContent, inkOf(text), text)
        }
        assertEquals(TOLD_APART.disabledContent, typedIn("TextField_name"), "what was typed in a field's box")
        assertEquals(TOLD_APART.disabledContent, iconInTheBox, "an icon in a field's box")
    }

    /** The colour of what was typed in the field tagged [tag]. */
    private fun ComposeUiTest.typedIn(tag: String): Color = onNodeWithTag(tag).textLayout().layoutInput.style.color

    private companion object {
        /** Room for a scaffold, which fills what it is given. */
        val PAGE = 120.dp

        /** Every field there is, by the name its tag starts with. */
        val FIELDS = listOf(
            "TextField",
            "FilledTextField",
            "SecureTextField",
            "FilledSecureTextField",
            "AutoResizeTextField",
            "FilledAutoResizeTextField"
        )
        val PLANS = listOf(RadioOption(value = "monthly", label = "Monthly", supportingText = "Billed each month"))

        /** The buttons that have no fill, each with the label it is given here: a disabled one has none either. */
        val DISABLED_WITHOUT_A_FILL = listOf("Skip" to ButtonVariant.Text, "Cancel" to ButtonVariant.Outline)
        val DAYS = listOf(SegmentOption(value = "day", label = "Day"), SegmentOption(value = "week", label = "Week"))
    }
}

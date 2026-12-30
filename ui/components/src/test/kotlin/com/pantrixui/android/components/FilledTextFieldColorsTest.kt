package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldColors
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldStyle
import com.pantrixui.android.components.inputs.filledtextfield.PantrixFilledTextField
import com.pantrixui.android.components.inputs.filledtextfield.orTheme
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.testing.advanceTimeBy
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * A filled text field's own colours. One that is set is drawn on its part of the field and on no other, one that is
 * left out stays the theme's role, and a disabled field has no fill and is drawn in the theme's disabled colour
 * whatever it is given.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class FilledTextFieldColorsTest {
    /**
     * In [TOLD_APART], where the secondary text, the surface and the edge under a pointer are each a colour no other
     * role has. The light theme gives each of them another role's colour, and a field that took that role would be
     * the same field there.
     */
    @Test
    fun a_colour_that_is_left_out_stays_the_theme_s_and_one_that_is_set_changes_only_itself() = runComposeUiTest {
        lateinit var theme: PantrixColors
        lateinit var none: FilledTextFieldColors
        lateinit var empty: FilledTextFieldColors
        lateinit var changed: List<FilledTextFieldColors>
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: FilledTextFieldColors? = null
                theme = PantrixTheme.colors
                none = nothing.orTheme()
                empty = FilledTextFieldColors().orTheme()
                changed = CHANGES.map { change -> change(FilledTextFieldColors()).orTheme() }
            }
        }
        val themes = FilledTextFieldColors(
            container = theme.neutral.container,
            focusedContainer = theme.surface,
            hoveredOutline = theme.borderHover,
            focusedOutline = theme.primary.color,
            error = theme.danger.color,
            text = theme.textPrimary,
            label = theme.textSecondary,
            placeholder = theme.textSecondary,
            supportingText = theme.textSecondary,
            icon = theme.textSecondary,
            cursor = theme.primary.color,
            scrollBar = theme.borderStrong
        )
        assertEquals(themes, none)
        assertEquals(themes, empty)
        assertEquals(CHANGES.map { change -> change(themes) }, changed)
        // Every change shows: no two come to the same colours, and none comes to the theme's.
        assertEquals(CHANGES.size + 1, (changed + themes).toSet().size)
    }

    @Test
    fun each_colour_is_drawn_on_its_own_part_of_the_field() = runComposeUiTest {
        var inTheSlot = Color.Unspecified
        setContent {
            TestTheme {
                Page {
                    PantrixFilledTextField(
                        state = rememberTextFieldState("Ada"),
                        label = "Name",
                        supportingText = "As it is on your card",
                        trailingIcon = { inTheSlot = LocalPantrixContentColor.current },
                        showClearButton = true,
                        maxLength = 40,
                        colors = OWN,
                        tagKey = "name"
                    )
                    PantrixFilledTextField(
                        state = rememberTextFieldState(),
                        label = "City",
                        colors = OWN,
                        tagKey = "rest"
                    )
                    // Without a label, the placeholder shows whenever the field is empty.
                    PantrixFilledTextField(
                        state = rememberTextFieldState(),
                        placeholder = "name@example.com",
                        colors = OWN,
                        tagKey = "bare"
                    )
                }
            }
        }
        // The label is the same colour on its own line above the text and at rest in the text's place.
        assertEquals(OWN.label, colorOf("Name"))
        assertEquals(OWN.label, colorOf("City"))
        assertEquals(OWN.text, field("name").textLayout().layoutInput.style.color)
        assertEquals(OWN.supportingText, colorOf("As it is on your card"))
        assertEquals(OWN.supportingText, colorOf("3/40"))
        assertEquals(OWN.placeholder, colorOf("name@example.com"))
        // What a caller puts in a slot takes the icon's colour, and so does the cross of the clear button.
        assertEquals(OWN.icon, inTheSlot)
        val cross = onNodeWithTag("FilledTextFieldClear_name").captureToImage().toPixelMap()
        assertNotNull(cross.boundsOf(OWN.icon), "the clear button's cross is not in the icon's colour")
        // At rest the box has no outline: its fill is on its edge too.
        pixelsOf("bare").assertEdge(OWN.container, OWN.container, "a field at rest")
    }

    /** With an outline the box changes its fill too, and both are the field's own. */
    @Test
    fun the_outline_and_the_fill_under_it_take_their_own_colours() = runComposeUiTest {
        setContent {
            TestTheme {
                Page { PantrixFilledTextField(state = rememberTextFieldState(), colors = OWN, tagKey = "name") }
            }
        }
        pixelsOf("name").assertEdge(OWN.container, OWN.container, "a field at rest")
        field("name").performMouseInput { enter(center) }
        waitForIdle()
        pixelsOf("name").assertEdge(OWN.hoveredOutline, OWN.container, "a field under a pointer")
        field("name").performMouseInput { exit() }
        field("name").requestFocus()
        waitForIdle()
        pixelsOf("name").assertEdge(OWN.focusedOutline, OWN.focusedContainer, "a field with the focus")
    }

    /** One colour says that the text is wrong: on the outline, in the message, in the count and in the caret. */
    @Test
    fun an_error_is_told_in_the_field_s_own_error_colour() = runComposeUiTest {
        setContent {
            TestTheme {
                Page {
                    PantrixFilledTextField(
                        state = rememberTextFieldState(),
                        error = true,
                        colors = OWN,
                        tagKey = "bare"
                    )
                    PantrixFilledTextField(
                        state = rememberTextFieldState("ada@example"),
                        label = "Email",
                        supportingText = "Enter a valid email",
                        error = true,
                        maxLength = 5,
                        colors = OWN,
                        tagKey = "email"
                    )
                }
            }
        }
        pixelsOf("bare").assertEdge(OWN.error, OWN.focusedContainer, "a field in error")
        assertEquals(OWN.error, colorOf("Enter a valid email"))
        // Text set in code can pass the limit, and the count then says so in the same colour.
        assertEquals(OWN.error, colorOf("11/5"))
        // The label keeps its own colour: the outline and the message say that something is wrong.
        assertEquals(OWN.label, colorOf("Email"))
        field("bare").performClick()
        assertCaret("bare", OWN.error)
    }

    /**
     * The caret's colour is the colour of what is selected with it: the handles and the highlight. A field that
     * leaves the caret to the theme leaves the selection as it is around the field.
     */
    @Test
    fun the_caret_takes_its_own_colour_and_the_selection_goes_with_it() = runComposeUiTest {
        lateinit var theme: PantrixColors
        lateinit var around: TextSelectionColors
        lateinit var own: TextSelectionColors
        lateinit var left: TextSelectionColors
        setContent {
            TestTheme {
                theme = PantrixTheme.colors
                around = LocalTextSelectionColors.current
                Page {
                    PantrixFilledTextField(
                        state = rememberTextFieldState(),
                        leadingIcon = { own = LocalTextSelectionColors.current },
                        colors = OWN,
                        tagKey = "own"
                    )
                    PantrixFilledTextField(
                        state = rememberTextFieldState(),
                        leadingIcon = { left = LocalTextSelectionColors.current },
                        colors = FilledTextFieldColors(container = OWN.container),
                        tagKey = "themes"
                    )
                }
            }
        }
        val highlight = OWN.cursor.copy(alpha = around.backgroundColor.alpha)
        assertEquals(TextSelectionColors(handleColor = OWN.cursor, backgroundColor = highlight), own)
        assertEquals(around, left)
        field("own").performClick()
        assertCaret("own", OWN.cursor)
        field("themes").performClick()
        assertCaret("themes", theme.primary.color)
    }

    /**
     * A disabled field looks the same across a product, so it does not take a field's own colours and has no fill. A
     * read-only one is not disabled: its text can be selected and copied, and it is drawn as the field it is.
     */
    @Test
    fun a_disabled_field_keeps_the_theme_s_disabled_colour_and_a_read_only_one_takes_its_own() = runComposeUiTest {
        lateinit var theme: PantrixColors
        var inTheSlot = Color.Unspecified
        setContent {
            TestTheme {
                theme = PantrixTheme.colors
                Page {
                    PantrixFilledTextField(
                        state = rememberTextFieldState("kept"),
                        enabled = false,
                        label = "Name",
                        supportingText = "Set by your organisation",
                        leadingIcon = { inTheSlot = LocalPantrixContentColor.current },
                        maxLength = 10,
                        colors = OWN,
                        tagKey = "name"
                    )
                    PantrixFilledTextField(
                        state = rememberTextFieldState(),
                        enabled = false,
                        placeholder = "Nothing yet",
                        colors = OWN,
                        tagKey = "bare"
                    )
                    PantrixFilledTextField(
                        state = rememberTextFieldState("PX-1042"),
                        readOnly = true,
                        label = "Order",
                        colors = OWN,
                        tagKey = "order"
                    )
                }
            }
        }
        // A disabled filled field has no fill: all of it is on whatever the field is put on, and is disabled text.
        val disabled = theme.textDisabled
        assertEquals(disabled, colorOf("Name"))
        assertEquals(disabled, field("name").textLayout().layoutInput.style.color)
        assertEquals(disabled, colorOf("Set by your organisation"))
        assertEquals(disabled, colorOf("4/10"))
        assertEquals(disabled, colorOf("Nothing yet"))
        assertEquals(disabled, inTheSlot)
        pixelsOf("bare").assertEdge(PAGE, PAGE, "a disabled field")
        assertEquals(OWN.label, colorOf("Order"))
        assertEquals(OWN.text, field("order").textLayout().layoutInput.style.color)
        pixelsOf("order").assertEdge(OWN.container, OWN.container, "a read-only field")
    }

    /** The bar that shows how far a text is scrolled is drawn beside the text, in its own colour. */
    @Test
    fun the_scroll_bar_takes_its_own_colour() = runComposeUiTest {
        setContent {
            TestTheme {
                Page {
                    // As wide as the style's least: left to itself, a box grows with a long text before it wraps it.
                    PantrixFilledTextField(
                        state = rememberTextFieldState(LONG_NOTE),
                        modifier = Modifier.width(ANDROID.minWidth),
                        label = "Note",
                        lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3, maxHeightInLines = 3),
                        colors = OWN,
                        tagKey = "note"
                    )
                }
            }
        }
        // In the room between the text and the box's end, a little way down the first line of the text.
        val pixels = pixelsOf("note")
        val x = pixels.width - (ANDROID.horizontalPadding / 2).value.toInt()
        val y = (ANDROID.verticalPadding + LABEL_LINE).value.toInt() + UNDER_THE_EDGE_PX
        assertClose(OWN.scrollBar, pixels[x, y], "beside a text that runs past its box")
    }

    /** The overloads are one component: whichever holds the text, the colours go to the same parts. */
    @Test
    fun the_field_of_a_value_and_the_field_of_a_form_take_the_colours_too() = runComposeUiTest {
        setContent {
            TestTheme {
                Page {
                    PantrixFilledTextField(
                        state = rememberTextFieldState("Ada Lovelace"),
                        label = "Name",
                        supportingText = "As it is on your card",
                        leadingIcon = { PantrixIcon(PantrixIcons.Person, contentDescription = null) },
                        showClearButton = true,
                        maxLength = 40,
                        colors = OWN,
                        tagKey = "state"
                    )
                    PantrixFilledTextField(
                        value = "Ada Lovelace",
                        onValueChange = {},
                        label = "Name",
                        supportingText = "As it is on your card",
                        leadingIcon = { PantrixIcon(PantrixIcons.Person, contentDescription = null) },
                        showClearButton = true,
                        maxLength = 40,
                        colors = OWN,
                        tagKey = "value"
                    )
                    PantrixFilledTextField(value = "", onValueChange = {}, colors = OWN, tagKey = "bare")
                    PantrixFilledTextField(
                        field = rememberFormState().field("city", initial = "Ankara"),
                        colors = OWN
                    )
                }
            }
        }
        assertSamePixels(pixelsOf("state"), pixelsOf("value"), "a field of a value in its own colours")
        assertEquals(OWN.text, field("value").textLayout().layoutInput.style.color)
        pixelsOf("bare").assertEdge(OWN.container, OWN.container, "a field of a value")
        field("bare").performClick()
        pixelsOf("bare").assertEdge(OWN.focusedOutline, OWN.focusedContainer, "a field of a value with the focus")
        assertCaret("bare", OWN.cursor)
        // A form's field is tagged by its id.
        assertEquals(OWN.text, field("city").textLayout().layoutInput.style.color)
        pixelsOf("city").assertEdge(OWN.container, OWN.container, "a form's field")
    }

    /**
     * An outline at rest is drawn only where the colours have one. A pointer and the focus put their own in its place,
     * and a field that is disabled, which has no fill either, has none.
     */
    @Test
    fun an_outline_at_rest_is_drawn_where_the_field_has_one() = runComposeUiTest {
        var enabled by mutableStateOf(true)
        setContent {
            TestTheme {
                Page {
                    PantrixFilledTextField(
                        state = rememberTextFieldState(),
                        enabled = enabled,
                        colors = OWN.copy(outline = OWN_BROWN),
                        tagKey = "name"
                    )
                }
            }
        }
        pixelsOf("name").assertEdge(OWN_BROWN, OWN.container, "a field at rest")
        field("name").performMouseInput { enter(center) }
        waitForIdle()
        pixelsOf("name").assertEdge(OWN.hoveredOutline, OWN.container, "a field under a pointer")
        field("name").performMouseInput { exit() }
        field("name").requestFocus()
        waitForIdle()
        pixelsOf("name").assertEdge(OWN.focusedOutline, OWN.focusedContainer, "a field with the focus")
        enabled = false
        waitForIdle()
        pixelsOf("name").assertEdge(PAGE, PAGE, "a disabled field")
    }

    /** The field [key]. */
    private fun ComposeUiTest.field(key: String): SemanticsNodeInteraction = onNodeWithTag("FilledTextField_$key")

    /** The field [key] as it is drawn, with what is behind it. */
    private fun ComposeUiTest.pixelsOf(key: String): PixelMap = field(key).captureToImage().toPixelMap()

    /** The colour the text [text] is drawn in. */
    private fun ComposeUiTest.colorOf(text: String): Color =
        onNodeWithText(text, useUnmergedTree = true).textLayout().layoutInput.style.color

    /**
     * The caret of the field [key], which has the focus and no text, is drawn in [color]. A caret blinks, so the
     * field is looked at over a whole blink: the caret is drawn in at least one of the looks.
     */
    private fun ComposeUiTest.assertCaret(
        key: String,
        color: Color
    ) {
        val drawn = (0 until LOOKS_IN_A_BLINK).any { look ->
            if (look > 0) advanceTimeBy(BETWEEN_LOOKS_MS)
            val pixels = pixelsOf(key)
            val inside = IntRect(INSIDE_PX, INSIDE_PX, pixels.width - INSIDE_PX, pixels.height - INSIDE_PX)
            pixels.boundsOf(color, within = inside) != null
        }
        assertTrue(drawn, "no caret in $color in the field $key")
    }

    /**
     * In the middle of the box's top edge, in a field with nothing above its box: [edge] on the edge itself, and
     * [fill] under it. A box with no outline has its fill on the edge too.
     */
    private fun PixelMap.assertEdge(
        edge: Color,
        fill: Color,
        what: String
    ) {
        assertClose(edge, this[width / 2, 0], "the top edge of $what")
        assertClose(fill, this[width / 2, UNDER_THE_EDGE_PX], "under the top edge of $what")
    }
}

/** A column on a colour no part of a field has, so that a box with no fill shows what is behind it. */
@Composable
private fun Page(content: @Composable () -> Unit) {
    Column(Modifier.background(PAGE)) { content() }
}

/**
 * A colour for each part of a field, every one unlike the others and unlike the theme's, so that a part drawn in
 * another part's colour, or in the theme's, shows.
 */
private val OWN = FilledTextFieldColors(
    container = Color(0xFFE8F5E9),
    focusedContainer = Color(0xFFFFF8E1),
    hoveredOutline = Color(0xFFAD1457),
    focusedOutline = Color(0xFF6A1B9A),
    error = Color(0xFFE65100),
    text = Color(0xFF1B5E20),
    label = Color(0xFF0D47A1),
    placeholder = Color(0xFF8D6E63),
    supportingText = Color(0xFF455A64),
    icon = Color(0xFF827717),
    cursor = Color(0xFF00B8D4),
    scrollBar = Color(0xFF3E2723)
)

/** Each colour set by itself: what one change makes of a field's colours. */
private val CHANGES: List<(FilledTextFieldColors) -> FilledTextFieldColors> = listOf(
    { it.copy(container = OWN.container) },
    { it.copy(focusedContainer = OWN.focusedContainer) },
    { it.copy(hoveredOutline = OWN.hoveredOutline) },
    { it.copy(focusedOutline = OWN.focusedOutline) },
    { it.copy(error = OWN.error) },
    { it.copy(text = OWN.text) },
    { it.copy(label = OWN.label) },
    { it.copy(placeholder = OWN.placeholder) },
    { it.copy(supportingText = OWN.supportingText) },
    { it.copy(icon = OWN.icon) },
    { it.copy(cursor = OWN.cursor) },
    { it.copy(scrollBar = OWN.scrollBar) }
)

/** The Android preset, which the fields that are measured here are drawn in, and the line its label stands on. */
private val ANDROID = FilledTextFieldStyle.preset
private val LABEL_LINE = 16.dp

/** A colour of the page that neither theme nor [OWN] has, so that a pixel that shows it is one nothing was drawn on. */
private val PAGE = Color(0xFFFFE0B2)

/** A few pixels in from the box's top edge: past the outline, and clear of the label. */
private const val UNDER_THE_EDGE_PX = 3

/** Far enough in from the field's edge to be past the box's outline and the curve of its corners. */
private const val INSIDE_PX = 8

/** A blink is a second, the caret drawn for half of it: four looks a quarter of a second apart catch it. */
private const val LOOKS_IN_A_BLINK = 4
private const val BETWEEN_LOOKS_MS = 250L

private const val LONG_NOTE =
    "Ring twice and wait: the bell on the street door is slow, and the courier before you left the parcel with a " +
        "neighbour who was away for a week."

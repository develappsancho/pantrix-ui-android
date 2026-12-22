package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.inputs.textfield.TextFieldColors
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.inputs.textfield.orTheme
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
 * A text field's own colours. One that is set is drawn on its part of the field and on no other, one that is left out
 * stays the theme's role, and a disabled field is drawn in the theme's disabled colours whatever it is given.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TextFieldColorsTest {
    /**
     * In [TOLD_APART], where the surface, the secondary text and the edge under a pointer are each a colour no other
     * role has. The light theme gives each of them another role's colour, and a field that took that role would be
     * the same field there.
     */
    @Test
    fun a_colour_that_is_left_out_stays_the_theme_s_and_one_that_is_set_changes_only_itself() = runComposeUiTest {
        lateinit var theme: PantrixColors
        lateinit var none: TextFieldColors
        lateinit var empty: TextFieldColors
        lateinit var changed: List<TextFieldColors>
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: TextFieldColors? = null
                theme = PantrixTheme.colors
                none = nothing.orTheme()
                empty = TextFieldColors().orTheme()
                changed = CHANGES.map { change -> change(TextFieldColors()).orTheme() }
            }
        }
        val themes = TextFieldColors(
            container = theme.surface,
            border = theme.border,
            hoveredBorder = theme.borderHover,
            focusedBorder = theme.primary.color,
            error = theme.danger.color,
            text = theme.textPrimary,
            // The label alone stays unset: it is left to what a text is drawn in where the field stands.
            label = Color.Unspecified,
            placeholder = theme.textSecondary,
            supportingText = theme.textSecondary,
            icon = theme.textSecondary,
            cursor = theme.primary.color,
            scrollBar = theme.borderStrong,
            // The error's own colour, which the label of a wrong field takes unless told otherwise.
            errorLabel = theme.danger.color
        )
        assertEquals(themes, none)
        assertEquals(themes, empty)
        assertEquals(CHANGES.map { change -> change(themes) }.map(::errorLabelFollows), changed)
        // Every change shows: no two come to the same colours, and none comes to the theme's.
        assertEquals(CHANGES.size + 1, (changed + themes).toSet().size)
    }

    @Test
    fun each_colour_is_drawn_on_its_own_part_of_the_field() = runComposeUiTest {
        var inTheSlot = Color.Unspecified
        setContent {
            TestTheme {
                Page {
                    PantrixTextField(
                        state = rememberTextFieldState("Ada"),
                        label = "Name",
                        supportingText = "As it is on your card",
                        trailingIcon = { inTheSlot = LocalPantrixContentColor.current },
                        showClearButton = true,
                        maxLength = 40,
                        colors = OWN,
                        tagKey = "name"
                    )
                    PantrixTextField(
                        state = rememberTextFieldState(),
                        placeholder = "name@example.com",
                        colors = OWN,
                        tagKey = "bare"
                    )
                }
            }
        }
        assertEquals(OWN.label, colorOfText("Name"))
        assertEquals(OWN.text, field("name").textLayout().layoutInput.style.color)
        assertEquals(OWN.supportingText, colorOfText("As it is on your card"))
        assertEquals(OWN.supportingText, colorOfText("3/40"))
        assertEquals(OWN.placeholder, colorOfText("name@example.com"))
        // What a caller puts in a slot takes the icon's colour, and so does the cross of the clear button.
        assertEquals(OWN.icon, inTheSlot)
        val cross = onNodeWithTag("TextFieldClear_name").captureToImage().toPixelMap()
        assertNotNull(cross.boundsOf(OWN.icon), "the clear button's cross is not in the icon's colour")
        pixelsOf("bare").assertEdge(OWN.border, THIN, OWN.container, "a field at rest")
    }

    /** The box reports the pointer itself, so the colour under one is the field's own as the focus's is. */
    @Test
    fun the_border_takes_its_own_colour_under_a_pointer_and_with_the_focus() = runComposeUiTest {
        setContent {
            TestTheme {
                Page { PantrixTextField(state = rememberTextFieldState(), colors = OWN, tagKey = "name") }
            }
        }
        pixelsOf("name").assertEdge(OWN.border, THIN, OWN.container, "a field at rest")
        field("name").performMouseInput { enter(center) }
        waitForIdle()
        pixelsOf("name").assertEdge(OWN.hoveredBorder, THIN, OWN.container, "a field under a pointer")
        field("name").performMouseInput { exit() }
        field("name").requestFocus()
        waitForIdle()
        pixelsOf("name").assertEdge(OWN.focusedBorder, THICK, OWN.container, "a field with the focus")
    }

    /** One colour says that the text is wrong, wherever the field says it: on the border, the label, the message. */
    @Test
    fun an_error_is_told_in_the_field_s_own_error_colour() = runComposeUiTest {
        setContent {
            TestTheme {
                Page {
                    PantrixTextField(state = rememberTextFieldState(), error = true, colors = OWN, tagKey = "bare")
                    PantrixTextField(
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
        pixelsOf("bare").assertEdge(OWN.error, THIN, OWN.container, "a field in error")
        // The label of a wrong field takes the error label's colour, here a colour of its own.
        assertEquals(OWN.errorLabel, colorOfText("Email"))
        assertEquals(OWN.error, colorOfText("Enter a valid email"))
        // Text set in code can pass the limit, and the count then says so in the same colour.
        assertEquals(OWN.error, colorOfText("11/5"))
        field("bare").performClick()
        pixelsOf("bare").assertEdge(OWN.error, THICK, OWN.container, "a field in error with the focus")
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
                    PantrixTextField(
                        state = rememberTextFieldState(),
                        leadingIcon = { own = LocalTextSelectionColors.current },
                        colors = OWN,
                        tagKey = "own"
                    )
                    PantrixTextField(
                        state = rememberTextFieldState(),
                        leadingIcon = { left = LocalTextSelectionColors.current },
                        colors = TextFieldColors(border = OWN.border),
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
     * A disabled field looks the same across a product, so it does not take a field's own colours. A read-only one
     * is not disabled: its text can be selected and copied, and it is drawn as the field it is.
     */
    @Test
    fun a_disabled_field_keeps_the_theme_s_disabled_colours_and_a_read_only_one_takes_its_own() = runComposeUiTest {
        lateinit var theme: PantrixColors
        var inTheSlot = Color.Unspecified
        setContent {
            // In `TOLD_APART`: the light theme gives the disabled content, the disabled text and an edge under a
            // pointer one colour, and the disabled fill a divider's.
            TestTheme(colors = TOLD_APART) {
                theme = PantrixTheme.colors
                Page {
                    PantrixTextField(
                        state = rememberTextFieldState("kept"),
                        enabled = false,
                        label = "Name",
                        supportingText = "Set by your organisation",
                        leadingIcon = { inTheSlot = LocalPantrixContentColor.current },
                        maxLength = 10,
                        colors = OWN,
                        tagKey = "name"
                    )
                    PantrixTextField(
                        state = rememberTextFieldState(),
                        enabled = false,
                        placeholder = "Nothing yet",
                        colors = OWN,
                        tagKey = "bare"
                    )
                    PantrixTextField(
                        state = rememberTextFieldState("PX-1042"),
                        readOnly = true,
                        colors = OWN,
                        tagKey = "order"
                    )
                }
            }
        }
        // In the box, on its disabled fill: that fill's pair.
        val disabled = theme.disabledContent
        assertEquals(disabled, field("name").textLayout().layoutInput.style.color)
        assertEquals(disabled, colorOfText("Nothing yet"))
        assertEquals(disabled, inTheSlot)
        // Outside the box, on whatever the field is put on: disabled text.
        assertEquals(theme.textDisabled, colorOfText("Name"))
        assertEquals(theme.textDisabled, colorOfText("Set by your organisation"))
        assertEquals(theme.textDisabled, colorOfText("4/10"))
        pixelsOf("bare").assertEdge(theme.border, THIN, theme.disabledContainer, "a disabled field")
        assertEquals(OWN.text, field("order").textLayout().layoutInput.style.color)
        pixelsOf("order").assertEdge(OWN.border, THIN, OWN.container, "a read-only field")
    }

    /**
     * A field that sets one colour is the theme's field in every other. Its label is still left to the colour of the
     * content around the field, since it stands outside the box on whatever the field is put on.
     */
    @Test
    fun a_field_that_sets_one_colour_keeps_the_theme_s_for_the_rest() = runComposeUiTest {
        lateinit var theme: PantrixColors
        val bordered = TextFieldColors(border = OWN.border)
        setContent {
            TestTheme {
                theme = PantrixTheme.colors
                Column(Modifier.background(theme.primary.color)) {
                    CompositionLocalProvider(LocalPantrixContentColor provides theme.primary.onColor) {
                        PantrixTextField(
                            state = rememberTextFieldState("Ada"),
                            label = "Name",
                            supportingText = "As it is on your card",
                            colors = bordered,
                            tagKey = "name"
                        )
                        PantrixTextField(state = rememberTextFieldState(), colors = bordered, tagKey = "bare")
                    }
                }
            }
        }
        assertEquals(theme.primary.onColor, colorOfText("Name"))
        assertEquals(theme.textPrimary, field("name").textLayout().layoutInput.style.color)
        assertEquals(theme.textSecondary, colorOfText("As it is on your card"))
        pixelsOf("bare").assertEdge(OWN.border, THIN, theme.surface, "a field with a border of its own")
    }

    /** The overloads are one component: whichever holds the text, the colours go to the same parts. */
    @Test
    fun the_field_of_a_value_and_the_field_of_a_form_take_the_colours_too() = runComposeUiTest {
        setContent {
            TestTheme {
                Page {
                    PantrixTextField(
                        state = rememberTextFieldState("Ada Lovelace"),
                        label = "Name",
                        supportingText = "As it is on your card",
                        leadingIcon = { PantrixIcon(PantrixIcons.Person, contentDescription = null) },
                        showClearButton = true,
                        maxLength = 40,
                        colors = OWN,
                        tagKey = "state"
                    )
                    PantrixTextField(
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
                    PantrixTextField(value = "", onValueChange = {}, colors = OWN, tagKey = "bare")
                    PantrixTextField(field = rememberFormState().field("city", initial = "Ankara"), colors = OWN)
                }
            }
        }
        assertSamePixels(pixelsOf("state"), pixelsOf("value"), "a field of a value in its own colours")
        assertEquals(OWN.text, field("value").textLayout().layoutInput.style.color)
        pixelsOf("bare").assertEdge(OWN.border, THIN, OWN.container, "a field of a value")
        field("bare").performClick()
        pixelsOf("bare").assertEdge(OWN.focusedBorder, THICK, OWN.container, "a field of a value with the focus")
        assertCaret("bare", OWN.cursor)
        // A form's field is tagged by its id.
        assertEquals(OWN.text, field("city").textLayout().layoutInput.style.color)
        pixelsOf("city").assertEdge(OWN.border, THIN, OWN.container, "a form's field")
    }

    /**
     * The bar beside a text of several lines that runs past its box is the field's own colour, the theme's
     * `borderStrong` unless set, and the disabled content colour where the field cannot be used: in [TOLD_APART] that
     * one is a colour no other role has.
     */
    @Test
    fun the_scroll_bar_takes_its_own_colour_and_the_disabled_content_colour_when_disabled() = runComposeUiTest {
        lateinit var theme: PantrixColors
        setContent {
            TestTheme(colors = TOLD_APART) {
                theme = PantrixTheme.colors
                Page {
                    BarField("theme", colors = null)
                    BarField("own", colors = OWN)
                    BarField("off", colors = OWN, enabled = false)
                }
            }
        }
        assertEquals(theme.borderStrong, pixelsOf("theme").besideTheText(), "the theme's bar")
        assertEquals(OWN.scrollBar, pixelsOf("own").besideTheText(), "the field's own bar")
        assertEquals(theme.disabledContent, pixelsOf("off").besideTheText(), "a disabled field's bar")
    }

    /** The field [key]. */
    private fun ComposeUiTest.field(key: String): SemanticsNodeInteraction = onNodeWithTag("TextField_$key")

    /** What is drawn in the room after the text, a little way down from its top: where the bar is at its start. */
    private fun PixelMap.besideTheText(): Color {
        val style = TextFieldStyle.preset
        return this[width - (style.horizontalPadding / 2).value.toInt(), style.verticalPadding.value.toInt() + 3]
    }

    /** The field [key] as it is drawn, with what is behind it. */
    private fun ComposeUiTest.pixelsOf(key: String): PixelMap = field(key).captureToImage().toPixelMap()

    /** The colour the text [text] is drawn in. */
    private fun ComposeUiTest.colorOfText(text: String): Color =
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
     * Down the middle of the top edge of a field with nothing above its box: a border [thickness] pixels thick in
     * [border], and [fill] under it.
     */
    private fun PixelMap.assertEdge(
        border: Color,
        thickness: Int,
        fill: Color,
        what: String
    ) {
        val x = width / 2
        (0 until thickness).forEach { y -> assertClose(border, this[x, y], "row $y of the border of $what") }
        assertClose(fill, this[x, thickness], "the fill under the border of $what")
    }
}

/** A field of three lines, as wide as the Android style's least, whose text runs past them. */
@Composable
private fun BarField(
    key: String,
    colors: TextFieldColors?,
    enabled: Boolean = true
) {
    PantrixTextField(
        state = rememberTextFieldState((1..6).joinToString("\n") { "Line $it" }),
        modifier = Modifier.width(TextFieldStyle.preset.minWidth),
        enabled = enabled,
        lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3, maxHeightInLines = 3),
        colors = colors,
        tagKey = key
    )
}

/** A column on the page's colour, so that what is behind a field is known. */
@Composable
private fun Page(content: @Composable () -> Unit) {
    Column(Modifier.background(PantrixTheme.colors.background)) { content() }
}

/**
 * A colour for each part of a field, every one unlike the others and unlike the theme's, so that a part drawn in
 * another part's colour, or in the theme's, shows.
 */
private val OWN = TextFieldColors(
    container = Color(0xFFFFF8E1),
    border = Color(0xFF00695C),
    hoveredBorder = Color(0xFFAD1457),
    focusedBorder = Color(0xFF6A1B9A),
    error = Color(0xFFE65100),
    text = Color(0xFF1B5E20),
    label = Color(0xFF0D47A1),
    placeholder = Color(0xFF8D6E63),
    supportingText = Color(0xFF455A64),
    icon = Color(0xFF827717),
    cursor = Color(0xFF00B8D4),
    scrollBar = Color(0xFFBF360C),
    errorLabel = Color(0xFF3E2723)
)

/** [colors] as the theme resolves them: a field given an error colour and no error label writes its label in it. */
private fun errorLabelFollows(colors: TextFieldColors): TextFieldColors {
    return if (colors.error == OWN.error) colors.copy(errorLabel = OWN.error) else colors
}

/** Each colour set by itself: what one change makes of a field's colours. */
private val CHANGES: List<(TextFieldColors) -> TextFieldColors> = listOf(
    { it.copy(container = OWN.container) },
    { it.copy(border = OWN.border) },
    { it.copy(hoveredBorder = OWN.hoveredBorder) },
    { it.copy(focusedBorder = OWN.focusedBorder) },
    { it.copy(error = OWN.error) },
    { it.copy(text = OWN.text) },
    { it.copy(label = OWN.label) },
    { it.copy(placeholder = OWN.placeholder) },
    { it.copy(supportingText = OWN.supportingText) },
    { it.copy(icon = OWN.icon) },
    { it.copy(cursor = OWN.cursor) },
    { it.copy(scrollBar = OWN.scrollBar) },
    { it.copy(errorLabel = OWN.errorLabel) }
)

/** A border at rest, and the thicker one of the focus, in pixels where a dp is one. */
private const val THIN = 1
private const val THICK = 2

/** Far enough in from the field's edge to be past the box's border and the curve of its corners. */
private const val INSIDE_PX = 6

/** A blink is a second, the caret drawn for half of it: four looks a quarter of a second apart catch it. */
private const val LOOKS_IN_A_BLINK = 4
private const val BETWEEN_LOOKS_MS = 250L

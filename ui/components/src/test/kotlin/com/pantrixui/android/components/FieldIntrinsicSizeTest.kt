package com.pantrixui.android.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.inputs.autoresizetextfield.PantrixAutoResizeTextField
import com.pantrixui.android.components.inputs.filledautoresizetextfield.PantrixFilledAutoResizeTextField
import com.pantrixui.android.components.inputs.filledtextfield.PantrixFilledTextField
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.toDp
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A parent that sizes itself by what it holds asks a field how wide or how tall it would be, and measures nothing.
 * What the field answers is what it is when it is measured: as wide as it is where it is offered any width, which is
 * never less than its box's least, and as tall as its label, its box and its help come to.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class FieldIntrinsicSizeTest {
    /**
     * A box that is as wide as the widest it holds would be gives a field the width the field takes by itself. The
     * least a field says it could be is no less than its box's least width either.
     */
    @Test
    fun a_field_is_as_wide_where_it_is_asked_as_where_it_is_offered_any_width() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Row(Modifier.horizontalScroll(rememberScrollState())) {
                        FIELDS.forEach { (name, field) -> field("${name}_offered") }
                    }
                    FIELDS.forEach { (name, field) ->
                        Box(Modifier.testTag("widest_$name").width(IntrinsicSize.Max)) { field("${name}_widest") }
                        Box(Modifier.testTag("narrowest_$name").width(IntrinsicSize.Min)) { field("${name}_narrowest") }
                    }
                }
            }
        }
        FIELDS.forEach { (name, _) ->
            val offered = widthOf("${name}_offered")
            assertTrue(offered >= LEAST, "the $name field is $offered wide by itself, under its least width")
            // What asked is as wide as the answer, and the field in it is as wide as it is by itself: a field that
            // answered too much would be the narrower of the two, and one that answered too little would be cut.
            assertEquals(offered, widthOfNode("widest_$name"), "what the $name field says its widest is")
            assertEquals(offered, widthOf("${name}_widest"), "the width of the $name field, asked for its widest")
            val narrowest = widthOfNode("narrowest_$name")
            assertTrue(narrowest in LEAST..offered, "the $name field says it could be $narrowest wide, and is $offered")
        }
        // A long text is what makes a field wider than its least: one that shrinks its text stays as wide.
        assertTrue(widthOf("long_offered") > LEAST, "the long text did not widen its field")
        assertEquals(LEAST, widthOf("fitted_offered"), "the width of a field that shrinks its text")
    }

    /**
     * A row that is as tall as the tallest it holds gives a field the height the field takes by itself, with its
     * label and its help.
     */
    @Test
    fun a_field_is_as_tall_where_it_is_asked_as_where_it_is_measured() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    TALL_FIELDS.forEach { (name, field) ->
                        field("${name}_measured", Modifier.width(LEAST))
                        Row(Modifier.testTag("row_$name").height(IntrinsicSize.Min)) {
                            field("${name}_asked", Modifier.width(LEAST))
                            Box(Modifier.width(RULE).fillMaxHeight())
                        }
                    }
                }
            }
        }
        TALL_FIELDS.forEach { (name, _) ->
            val measured = heightOf("${name}_measured")
            assertEquals(measured, heightOf("${name}_asked"), "the height of the $name field in a row as tall as it")
            val row = onNodeWithTag("row_$name").getUnclippedBoundsInRoot()
            assertEquals(measured, row.bottom - row.top, "the height of the row around the $name field")
        }
    }

    /**
     * A field that fills a row as tall as something beside it is as tall as that, and its box takes the height: the
     * label is at the row's top and the help at its bottom.
     */
    @Test
    fun a_field_that_fills_a_row_as_tall_as_what_stands_beside_it_gives_the_height_to_its_box() = runComposeUiTest {
        setContent {
            TestTheme {
                Row(Modifier.testTag("row").height(IntrinsicSize.Min)) {
                    PantrixTextField(
                        state = rememberTextFieldState("Ada"),
                        modifier = Modifier.width(LEAST).fillMaxHeight(),
                        label = "Name",
                        supportingText = "As it is on your card",
                        tagKey = "beside"
                    )
                    Box(Modifier.size(width = RULE, height = TALL))
                }
            }
        }
        val field = onNodeWithTag("TextField_beside").getUnclippedBoundsInRoot()
        assertEquals(TALL, field.bottom - field.top, "the height of the field beside something taller")
        assertEquals(field.top, boundsOfText("Name").top, "the top of the label")
        assertEquals(field.bottom, boundsOfText("As it is on your card").bottom, "the bottom of the help")
    }

    /** How wide the field with the key [key] is, whichever component it is. */
    private fun ComposeUiTest.widthOf(key: String): Dp = boundsOf(key).let { it.right - it.left }

    /** How wide the node tagged [tag] is. */
    private fun ComposeUiTest.widthOfNode(tag: String): Dp =
        onNodeWithTag(tag).getUnclippedBoundsInRoot().let { it.right - it.left }

    /** How tall the field with the key [key] is. */
    private fun ComposeUiTest.heightOf(key: String): Dp = boundsOf(key).let { it.bottom - it.top }

    /** Where the field with the key [key] is: its tag starts with its component's name. */
    private fun ComposeUiTest.boundsOf(key: String): DpRect {
        val tag = COMPONENTS.map { "${it}_$key" }.first { onAllNodesWithTag(it).fetchSemanticsNodes().isNotEmpty() }
        return onNodeWithTag(tag).getUnclippedBoundsInRoot()
    }

    private fun ComposeUiTest.boundsOfText(text: String): DpRect =
        onNodeWithText(text, useUnmergedTree = true).getUnclippedBoundsInRoot()
}

/** A field with a key and a modifier of its caller's. */
private typealias Field = @Composable (key: String, modifier: Modifier) -> Unit

@Composable
private operator fun Field.invoke(key: String) = this(key, Modifier)

/** The components a field's tag can start with. */
private val COMPONENTS = listOf("TextField", "FilledTextField", "AutoResizeTextField", "FilledAutoResizeTextField")

/** The fields that are asked how wide they would be: each kind, with a short text, a long one, and slots. */
private val FIELDS: List<Pair<String, Field>> = listOf(
    "short" to { key, modifier ->
        PantrixTextField(state = rememberTextFieldState("Ada"), modifier = modifier, tagKey = key)
    },
    "long" to { key, modifier ->
        PantrixTextField(state = rememberTextFieldState(LONG), modifier = modifier, tagKey = key)
    },
    "slotted" to { key, modifier ->
        PantrixTextField(
            state = rememberTextFieldState("Ada"),
            modifier = modifier,
            label = "Name",
            supportingText = "As it is on your card",
            leadingIcon = { SlotIcon() },
            showClearButton = true,
            tagKey = key
        )
    },
    "filled" to { key, modifier ->
        PantrixFilledTextField(state = rememberTextFieldState("Ada"), modifier = modifier, label = "Name", tagKey = key)
    },
    "fitted" to { key, modifier ->
        PantrixAutoResizeTextField(state = rememberTextFieldState(LONG), modifier = modifier, tagKey = key)
    },
    "filledfitted" to { key, modifier ->
        PantrixFilledAutoResizeTextField(state = rememberTextFieldState(LONG), modifier = modifier, tagKey = key)
    }
)

/** The fields that are asked how tall they would be: with a label and help, of one line and of several. */
private val TALL_FIELDS: List<Pair<String, Field>> = listOf(
    "line" to { key, modifier ->
        PantrixTextField(
            state = rememberTextFieldState("Ada"),
            modifier = modifier,
            label = "Name",
            supportingText = "As it is on your card",
            tagKey = key
        )
    },
    "lines" to { key, modifier ->
        PantrixTextField(
            state = rememberTextFieldState("one\ntwo\nthree"),
            modifier = modifier,
            label = "Note",
            supportingText = HELP_OF_TWO_LINES,
            lineLimits = TextFieldLineLimits.MultiLine(),
            tagKey = key
        )
    },
    "filledlines" to { key, modifier ->
        PantrixFilledTextField(
            state = rememberTextFieldState("one\ntwo\nthree"),
            modifier = modifier,
            label = "Note",
            supportingText = HELP_OF_TWO_LINES,
            lineLimits = TextFieldLineLimits.MultiLine(),
            tagKey = key
        )
    }
)

/** An icon at the size the platform's slot is made for. */
@Composable
private fun SlotIcon() {
    PantrixIcon(
        imageVector = PantrixIcons.Search,
        contentDescription = null,
        size = PantrixTheme.style(TextFieldStyle).iconSize.toDp()
    )
}

/** The least a box is wide in the Android preset, which these tests are drawn in. */
private val LEAST = TextFieldStyle.preset.minWidth

/** Something narrow beside a field, and something taller than a field of one line. */
private val RULE = 8.dp
private val TALL = 160.dp

/** One line that is wider than a box at its least width. */
private const val LONG = "The second door on the left after the porter's lodge"

/** Help that wraps under a box at its least width. */
private const val HELP_OF_TWO_LINES = "Ring twice and wait: the bell on the street door is slow to be heard"

package com.pantrixui.android.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * What a piece of text is to a screen reader, which its role decides, and the colour it is drawn in, which comes from
 * where it is when it is not given one.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TextTest {
    @Test
    fun a_heading_is_a_heading_to_a_screen_reader() = runComposeUiTest {
        setContent { TestTheme { PantrixText(text = "Account", role = TextRole.Heading(level = 2)) } }
        onNodeWithText("Account").assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
    }

    @Test
    fun prose_and_labels_are_read_as_they_are() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixText(text = "Prose")
                    PantrixText(text = "Name", role = TextRole.Label)
                }
            }
        }
        listOf("Prose", "Name").forEach { text ->
            onNodeWithText(text)
                .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Heading))
                .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.HideFromAccessibility))
        }
    }

    /** Hidden, and with no text left for anything to read: a parent that merges takes in a hidden text all the same. */
    @Test
    fun decorative_text_is_hidden_from_screen_readers_and_has_no_text_to_read() = runComposeUiTest {
        setContent { TestTheme { PantrixText(text = "AL", role = TextRole.Decorative, tagKey = "initials") } }
        onNodeWithTag("Text_initials")
            .assert(hiddenFromScreenReaders)
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Text))
        onNodeWithText("AL").assertDoesNotExist()
    }

    /**
     * Inside something a screen reader hears as one, such as a row that is pressed as a whole, a decorative text adds
     * nothing to what is heard. Hidden alone, its text would still be taken in with the rest: "AL, Ada Lovelace".
     */
    @Test
    fun decorative_text_adds_nothing_to_what_a_parent_that_merges_says() = runComposeUiTest {
        setContent {
            TestTheme {
                Row(Modifier.clickable {}.testTag("row")) {
                    PantrixText(text = "AL", role = TextRole.Decorative)
                    PantrixText(text = "Ada Lovelace")
                }
            }
        }
        onNodeWithTag("row").assertTextEquals("Ada Lovelace")
    }

    @Test
    fun a_tag_key_tags_the_text_and_without_one_it_is_untagged() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixText(text = "Total", tagKey = "total")
                    PantrixText(text = "Untagged")
                }
            }
        }
        onNodeWithTag("Text_total").assertTextEquals("Total")
        onNodeWithText("Untagged").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.TestTag))
    }

    @Test
    fun a_given_colour_wins_then_the_style_then_where_the_text_sits_then_primary_text() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                ProvidePantrixContentColor(Color.Blue) {
                    Column {
                        PantrixText(text = "Given", color = Color.Red)
                        PantrixText(text = "Styled", style = PantrixTheme.typography.body.copy(color = Color.Green))
                        PantrixText(text = "Inherited")
                    }
                }
                PantrixText(text = "Default")
            }
        }
        assertEquals(Color.Red, onNodeWithText("Given").textLayout().layoutInput.style.color)
        assertEquals(Color.Green, onNodeWithText("Styled").textLayout().layoutInput.style.color)
        assertEquals(Color.Blue, onNodeWithText("Inherited").textLayout().layoutInput.style.color)
        assertEquals(colors.textPrimary, onNodeWithText("Default").textLayout().layoutInput.style.color)
    }

    @Test
    fun text_that_does_not_fit_its_lines_is_cut_short() = runComposeUiTest {
        val sentence = "A sentence far too long for the box it is in"
        setContent {
            TestTheme { Box(Modifier.width(80.dp)) { PantrixText(text = sentence, maxLines = 1) } }
        }
        assertTrue(onNodeWithText(sentence).textLayout().hasVisualOverflow, "the line was not cut short")
    }

    @Test
    fun selectable_text_is_read_the_same_as_any_other() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixText(
                    text = "Order 8F2A-19C4",
                    role = TextRole.Heading(level = 2),
                    selectable = true,
                    tagKey = "order"
                )
            }
        }
        onNodeWithTag("Text_order")
            .assertTextEquals("Order 8F2A-19C4")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
    }

    /**
     * A selectable text is nothing a keyboard stops on: what holds a selection would be a stop for Tab that shows
     * nothing, once for every such text. Tab goes from what stands before it to what stands after it, and back.
     */
    @Test
    fun a_selectable_text_is_no_stop_for_tab() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                Column {
                    Box(Modifier.testTag("before").size(20.dp).focusable())
                    PantrixText(text = "Order 8F2A-19C4", selectable = true)
                    PantrixText(text = buildAnnotatedString { append("Ada Lovelace") }, selectable = true)
                    Box(Modifier.testTag("after").size(20.dp).focusable())
                }
            }
        }
        onNodeWithTag("before").requestFocus()
        onNodeWithTag("before").performKeyInput { pressKey(Key.Tab) }
        waitForIdle()
        onNodeWithTag("after").assertIsFocused()
        onNodeWithTag("after").performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }
        waitForIdle()
        onNodeWithTag("before").assertIsFocused()
    }

    /** A text given no style is set in the label type, as a string and as an annotated string alike. */
    @Test
    fun a_text_given_no_style_is_set_in_the_label_type_in_both_its_forms() = runComposeUiTest {
        lateinit var label: TextStyle
        lateinit var body: TextStyle
        setContent {
            TestTheme {
                label = PantrixTheme.typography.label
                body = PantrixTheme.typography.body
                Column {
                    PantrixText(text = "Plain")
                    PantrixText(text = AnnotatedString("Annotated"))
                }
            }
        }
        assertTrue(label.fontSize != body.fontSize, "the label and the body are one size: the type is not told")
        listOf("Plain", "Annotated").forEach { text ->
            val set = onNodeWithText(text).textLayout().layoutInput.style
            assertEquals(label.fontSize to label.lineHeight, set.fontSize to set.lineHeight, "the type of $text")
            assertEquals(label.fontWeight, set.fontWeight, "the weight of $text")
        }
    }

    /**
     * A text is written from the side its layout is read from, and turns with it while it is on screen: also where
     * what holds it asks how wide it would be before it lays it out, as a `FlowRow` asks its children. Compose's
     * cache of a plain text takes the new direction at that question and then keeps the paragraph it had. The text
     * says its direction itself, so that a turn of the layout is a change of the text.
     */
    @OptIn(ExperimentalLayoutApi::class)
    @Test
    fun a_text_turns_with_its_layout_where_its_width_is_asked_before_it_is_laid_out() = runComposeUiTest {
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Column {
                        Layout(
                            content = {
                                PantrixText(text = "Asked", modifier = Modifier.testTag("asked").fillMaxWidth())
                            },
                            modifier = Modifier.width(200.dp)
                        ) { measurables, constraints ->
                            val text = measurables.single()
                            text.maxIntrinsicWidth(constraints.maxHeight)
                            val placed = text.measure(constraints)
                            layout(placed.width, placed.height) { placed.placeRelative(0, 0) }
                        }
                        FlowRow(modifier = Modifier.width(300.dp)) {
                            Row(modifier = Modifier.weight(1f).widthIn(min = 200.dp)) {
                                PantrixText(text = "Flowed", modifier = Modifier.testTag("flowed").weight(1f))
                                PantrixText(text = "value")
                            }
                        }
                    }
                }
            }
        }

        // Whether what is written in the node stands in its right half: where its first and last drawn columns are.
        fun atTheRight(tag: String): Boolean {
            val image = drawnAs(tag)
            val ground = image[0, 0]
            val written = (0 until image.width).filter { x ->
                (0 until image.height).any { y -> image[x, y] != ground }
            }
            assertTrue(written.isNotEmpty(), "nothing is written in $tag")
            return (written.first() + written.last()) / 2 > image.width / 2
        }
        listOf("asked", "flowed").forEach { tag ->
            assertEquals(false, atTheRight(tag), "$tag, read from the left")
        }
        direction = LayoutDirection.Rtl
        waitForIdle()
        listOf("asked", "flowed").forEach { tag ->
            assertEquals(true, atTheRight(tag), "$tag, turned to be read from the right")
        }
        direction = LayoutDirection.Ltr
        waitForIdle()
        listOf("asked", "flowed").forEach { tag ->
            assertEquals(false, atTheRight(tag), "$tag, turned back")
        }
    }

    @Test
    fun the_annotated_form_takes_a_role_and_a_tag_as_well() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixText(
                    text = buildAnnotatedString { append("Security") },
                    role = TextRole.Heading(level = 3),
                    tagKey = "security"
                )
            }
        }
        onNodeWithTag("Text_security")
            .assertTextEquals("Security")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
    }
}

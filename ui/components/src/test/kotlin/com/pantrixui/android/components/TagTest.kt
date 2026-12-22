package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.tag.PantrixTag
import com.pantrixui.android.components.data.tag.TagSize
import com.pantrixui.android.components.data.tag.TagSizeStyle
import com.pantrixui.android.components.data.tag.TagStyle
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.pantrixTestTagOf
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.style.ProvidePantrixStyles
import com.pantrixui.android.foundation.token.style.pantrixStyles
import com.pantrixui.android.foundation.token.typography.PantrixTypography
import com.pantrixui.android.foundation.token.typography.TypeRole
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.assertTouchTargetOf
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * What a tag is and is not: as tall as its platform's label and as wide as its words with the room around them, an
 * icon or a dot before them, one line cut where the room ends, one thing to a screen reader, and nothing to press.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TagTest {
    /**
     * A tag given a press is a button: the platform's touch target around it, its press run and reported as a `Tag`
     * event; a tag given none is only read.
     */
    @Test
    fun a_tag_given_a_press_is_a_button_that_reports_it() = runComposeUiTest {
        var pressed = 0
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                Column {
                    PantrixTag(
                        text = "Plain text",
                        trailingIcon = PantrixIcons.ChevronDown,
                        onClick = { pressed++ },
                        tagKey = KEY
                    )
                    PantrixTag(text = "Read", tagKey = "read")
                }
            }
        }
        onNodeWithTag(TAG).assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        onNodeWithTag(TAG).assertTouchTargetOf()
        onNodeWithTag(TAG).performClick()
        waitForIdle()
        assertEquals(1, pressed)
        assertEquals(listOf("click"), analytics.eventsOf("Tag").map { it.action })
        onNodeWithTag("Tag_read").assertHasNoClickAction()
    }

    /**
     * In a row lower than the touch target a tag given a press keeps its own height, and the row its own: on a phone a
     * touch 10dp over the 24dp tag, outside what it draws, presses it, and one 14dp over it does not.
     */
    @Test
    fun a_pressable_tag_keeps_its_height_and_is_pressed_past_it_up_to_the_touch_target() = runComposeUiTest {
        var pressed = 0
        setContent {
            TestTheme {
                Row(Modifier.padding(top = 40.dp).height(44.dp), verticalAlignment = Alignment.CenterVertically) {
                    PantrixTag(text = "Valid", onClick = { pressed++ }, tagKey = KEY)
                }
            }
        }
        onNodeWithTag(TAG).assertHeightIsEqualTo(24.dp).assertTouchTargetOf()
        val tag = onNodeWithTag(TAG).fetchSemanticsNode().boundsInRoot
        val over = { distance: Dp ->
            onRoot().performTouchInput { click(Offset(tag.center.x, tag.top - distance.toPx())) }
            waitForIdle()
        }
        over(10.dp)
        assertEquals(1, pressed, "a touch inside its reach")
        over(14.dp)
        assertEquals(1, pressed, "a touch past its reach")
    }

    /** 24dp tall, and as wide as the words with 8dp on each side. */
    @Test
    fun a_tag_is_24dp_tall_and_as_wide_as_its_words_and_their_room() = runComposeUiTest {
        setContent { TestTheme { PantrixTag(text = "Paid", tagKey = KEY) } }
        onNodeWithTag(TAG).assertHeightIsEqualTo(24.dp)
        assertNear(8.dp, wordsIn().left - tag().left, "the room before the words")
        assertNear(8.dp, tag().right - wordsIn().right, "and after them")
    }

    /** A larger type makes the tag taller, so that the words are never cut from above and below. */
    @Test
    fun a_larger_type_makes_the_tag_taller() = runComposeUiTest {
        var scale by mutableStateOf(1f)
        setContent {
            TestTheme {
                val density = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = scale)) {
                    PantrixTag(text = "Paid", tagKey = KEY)
                }
            }
        }
        onNodeWithTag(TAG).assertHeightIsEqualTo(24.dp)
        scale = LARGE_TYPE
        waitForIdle()
        val tall = tag()
        assertTrue(tall.bottom - tall.top > 24.dp, "a tag of large type is ${tall.bottom - tall.top} tall")
        assertTrue(wordsIn().top >= tall.top && wordsIn().bottom <= tall.bottom, "the words stand inside it")
    }

    /**
     * An icon or a dot stands before the words, with the style's room between: the icon where both are given. In a
     * right-to-left layout, before is the right.
     */
    @Test
    fun the_icon_or_the_dot_stands_before_the_words() = runComposeUiTest {
        var icon by mutableStateOf<ImageVector?>(null)
        var dot by mutableStateOf(false)
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    PantrixTag(text = "Paid", icon = icon, dot = dot, tagKey = KEY)
                }
            }
        }
        // Before the words: the room, the mark and the gap after it.
        listOf(
            Triple(null, false, 8.dp),
            Triple(null, true, 8.dp + 6.dp + 4.dp),
            Triple(PantrixIcons.Check, false, 8.dp + 14.dp + 4.dp),
            Triple(PantrixIcons.Check, true, 8.dp + 14.dp + 4.dp)
        ).forEach { (given, dotted, before) ->
            icon = given
            dot = dotted
            direction = LayoutDirection.Ltr
            waitForIdle()
            assertNear(before, wordsIn().left - tag().left, "icon $given, dot $dotted")
            direction = LayoutDirection.Rtl
            waitForIdle()
            assertNear(before, tag().right - wordsIn().right, "icon $given, dot $dotted, from the right")
        }
    }

    /** The words are one line, and where the room is less than they need they are cut. The tag is no taller. */
    @Test
    fun the_words_are_one_line_cut_where_the_room_ends() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.width(NARROW)) { PantrixTag(text = "Three changes are waiting for review", tagKey = KEY) }
            }
        }
        onNodeWithTag(TAG).assertWidthIsEqualTo(NARROW).assertHeightIsEqualTo(24.dp)
        val layout = onNodeWithText("Three changes are waiting for review", useUnmergedTree = true).textLayout()
        assertEquals(1, layout.lineCount)
        assertTrue(layout.hasVisualOverflow, "the words are cut")
    }

    /**
     * The words of a medium tag are set in the theme's footnote type unless the tag is given another, and are drawn as
     * it is told now. A type given goes over the size's: what it sets, with the footnote's for the rest. A colour in it
     * is not the tag's: the words keep the colour of its tone.
     */
    @Test
    fun the_words_are_set_in_the_footnote_type_unless_another_is_given() = runComposeUiTest {
        var given by mutableStateOf<TextStyle?>(null)
        lateinit var type: PantrixTypography
        setContent {
            TestTheme {
                type = PantrixTheme.typography
                PantrixTag(text = "Paid", tagKey = KEY, textStyle = given ?: TextStyle.Default)
            }
        }

        fun drawn(): TextStyle = onNodeWithText("Paid", useUnmergedTree = true).textLayout().layoutInput.style
        val footnote = drawn()
        assertEquals(type.footnote.fontSize, footnote.fontSize)
        assertEquals(type.footnote.fontWeight, footnote.fontWeight)
        assertEquals(type.footnote.lineHeight, footnote.lineHeight)
        assertNotEquals(type.footnote.fontSize, type.body.fontSize, "the two types are one size: nothing is told")
        given = type.body.copy(fontWeight = FontWeight.Bold, color = Color.Magenta)
        waitForIdle()
        assertEquals(type.body.fontSize, drawn().fontSize, "the size of the type given")
        assertEquals(FontWeight.Bold, drawn().fontWeight, "its weight")
        assertEquals(footnote.color, drawn().color, "the tone's colour, not the type's")
        given = TextStyle(fontWeight = FontWeight.Black)
        waitForIdle()
        assertEquals(type.footnote.fontSize, drawn().fontSize, "the footnote's size under a weight alone")
        assertEquals(FontWeight.Black, drawn().fontWeight, "the weight given over it")
    }

    /** Each size is its own height, and sets its words in its own step of the type scale. */
    @Test
    fun each_size_is_its_own_height_and_sets_its_words_in_its_own_type() = runComposeUiTest {
        lateinit var type: PantrixTypography
        setContent {
            TestTheme {
                type = PantrixTheme.typography
                Column {
                    TagSize.entries.forEach { size -> PantrixTag(text = size.name, size = size, tagKey = size.name) }
                }
            }
        }
        val steps = mapOf(
            TagSize.ExtraSmall to (20.dp to type.caption),
            TagSize.Small to (22.dp to type.caption),
            TagSize.Medium to (24.dp to type.footnote),
            TagSize.Large to (32.dp to type.label)
        )
        steps.forEach { (size, step) ->
            val (height, words) = step
            onNodeWithTag(pantrixTestTagOf("Tag", size.name)).assertHeightIsEqualTo(height)
            val drawn = onNodeWithText(size.name, useUnmergedTree = true).textLayout().layoutInput.style
            assertEquals(words.fontSize, drawn.fontSize, "$size's type size")
            assertEquals(words.fontWeight, drawn.fontWeight, "$size's weight")
        }
    }

    /** A theme that gives a size another role or a weight sets that size's words in them, and no other size's. */
    @Test
    fun a_size_s_role_and_weight_from_its_style_set_its_words() = runComposeUiTest {
        lateinit var type: PantrixTypography
        val heavy = TagStyle(small = TagSizeStyle(textRole = TypeRole.Footnote, textWeight = FontWeight.ExtraBold))
        setContent {
            TestTheme {
                type = PantrixTheme.typography
                ProvidePantrixStyles(pantrixStyles(TagStyle.override(heavy))) {
                    Column {
                        PantrixTag(text = "Owner", size = TagSize.Small)
                        PantrixTag(text = "Paid")
                    }
                }
            }
        }
        val small = onNodeWithText("Owner", useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(type.footnote.fontSize, small.fontSize, "the role the theme gives the small size")
        assertEquals(FontWeight.ExtraBold, small.fontWeight, "the weight it gives it")
        val medium = onNodeWithText("Paid", useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(type.footnote.fontWeight, medium.fontWeight, "the medium size keeps its role's weight")
    }

    /** A screen reader hears a tag as one thing, its words: the icon and the dot say nothing. */
    @Test
    fun a_screen_reader_hears_the_words_as_one_thing() = runComposeUiTest {
        setContent { TestTheme { PantrixTag(text = "Overdue", icon = PantrixIcons.Info, dot = true, tagKey = KEY) } }
        val said = onNodeWithTag(TAG).fetchSemanticsNode().config
        assertEquals(listOf("Overdue"), said[SemanticsProperties.Text].map { it.text })
        assertNull(said.getOrNull(SemanticsProperties.ContentDescription))
    }

    /**
     * The dot is no node of its own, which Android would give a finger's room around, and the icon's is hidden from a
     * screen reader: it is given the tag's words and nothing else.
     */
    @Test
    fun the_dot_is_no_node_and_the_icon_s_is_hidden() = runComposeUiTest {
        setContent {
            TestTheme {
                Row {
                    PantrixTag(text = "Dot", dot = true, tagKey = "dot")
                    PantrixTag(text = "Icon", icon = PantrixIcons.Info, tagKey = KEY)
                }
            }
        }
        onNodeWithTag("Tag_dot", useUnmergedTree = true).onChildren().assertCountEquals(1)
        val icon = onNodeWithTag(TAG, useUnmergedTree = true).onChildren()
        icon.assertCountEquals(2)
        icon[0].assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.HideFromAccessibility))
    }

    /** A description is said in place of the words, and the words are not said with it. */
    @Test
    fun a_description_is_said_in_place_of_the_words() = runComposeUiTest {
        setContent { TestTheme { PantrixTag(text = "Overdue", contentDescription = "Payment: overdue", tagKey = KEY) } }
        val said = onNodeWithTag(TAG).fetchSemanticsNode().config
        assertEquals(listOf("Payment: overdue"), said[SemanticsProperties.ContentDescription])
        assertNull(said.getOrNull(SemanticsProperties.Text))
        onAllNodesWithText("Overdue", useUnmergedTree = true).assertCountEquals(0)
    }

    /** Nothing presses a tag: it has no press, takes no focus, and Tab passes it by. */
    @Test
    fun a_tag_takes_no_press_and_no_focus_and_tab_passes_it_by() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                Row {
                    PantrixButton(text = "Before", onClick = {}, tagKey = "before")
                    PantrixTag(text = "Paid", tagKey = KEY)
                    PantrixButton(text = "After", onClick = {}, tagKey = "after")
                }
            }
        }
        onNodeWithTag(TAG)
            .assertHasNoClickAction()
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Focused))
        onNodeWithTag("Button_before").requestFocus().performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag("Button_after").assertIsFocused()
    }

    /** A tag is found by its key, and one without a key is not tagged at all. */
    @Test
    fun a_tag_is_tagged_only_when_it_is_given_a_key() = runComposeUiTest {
        setContent {
            TestTheme {
                Row {
                    PantrixTag(text = "Draft")
                    PantrixTag(text = "Paid", tagKey = KEY)
                }
            }
        }
        val tagged = SemanticsMatcher("tagged as a tag") {
            it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("Tag") == true
        }
        onAllNodes(tagged, useUnmergedTree = true).assertCountEquals(1)
        onNodeWithTag(TAG).assert(SemanticsMatcher.expectValue(SemanticsProperties.TestTag, TAG))
    }

    /** A call's own style goes over the theme's: the fields it sets, and only those. */
    @Test
    fun a_call_s_style_goes_over_the_theme_s() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixTag(
                    text = "Paid",
                    icon = PantrixIcons.Check,
                    style = TagStyle(
                        medium = TagSizeStyle(
                            height = 40.dp,
                            horizontalPadding = 2.dp,
                            iconSize = IconSizeSpec.Fixed(20.dp),
                            iconPadding = 1.dp
                        )
                    ),
                    tagKey = KEY
                )
            }
        }
        onNodeWithTag(TAG).assertHeightIsEqualTo(40.dp)
        assertNear(2.dp + 20.dp + 1.dp, wordsIn().left - tag().left, "the room, the icon and the gap")
    }

    private fun ComposeUiTest.tag(): DpRect = onNodeWithTag(TAG).getUnclippedBoundsInRoot()

    private fun ComposeUiTest.wordsIn(): DpRect =
        onNodeWithText("Paid", useUnmergedTree = true).getUnclippedBoundsInRoot()
}

private const val KEY = "state"
private const val TAG = "Tag_state"
private const val LARGE_TYPE = 2f
private val NARROW = 80.dp

/** [actual] within half a dp of [expected]: a text's bounds fall between pixels. */
private fun assertNear(
    expected: Dp,
    actual: Dp,
    message: String
) {
    assertTrue(abs((expected - actual).value) <= HALF_A_DP, "$message: $actual, not $expected")
}

private const val HALF_A_DP = 0.5f

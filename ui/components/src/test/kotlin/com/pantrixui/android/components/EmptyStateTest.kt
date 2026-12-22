package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.container.emptystate.EmptyStateColors
import com.pantrixui.android.components.container.emptystate.EmptyStateStyle
import com.pantrixui.android.components.container.emptystate.PantrixEmptyState
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.typography.PantrixTypography
import com.pantrixui.android.foundation.token.typography.TypeRole
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * What an empty state is: its title and description read as one, the icon not read, the app's action pressed, its
 * words in the middle of its room and no wider than they run, its icon on a circle or the tile its style gives, and its
 * words in the roles and weights its style gives.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class EmptyStateTest {
    /** The title and the description are one thing to a screen reader; the icon is not read; the action is its own. */
    @Test
    fun a_screen_reader_reads_the_words_as_one_and_the_action_after_them() = runComposeUiTest {
        var cleared = 0
        setContent {
            TestTheme {
                PantrixEmptyState(
                    title = "No orders match",
                    description = "Try another word.",
                    icon = PantrixIcons.Search,
                    action = { PantrixButton(text = "Clear the filter", onClick = { cleared++ }, tagKey = "clear") },
                    tagKey = "orders"
                )
            }
        }
        val words = onNodeWithText("No orders match").fetchSemanticsNode()
        val read = words.config[SemanticsProperties.Text].map { it.text }
        assertEquals(listOf("No orders match", "Try another word."), read)
        val described = onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.ContentDescription))
            .fetchSemanticsNodes().mapNotNull { it.config.getOrNull(SemanticsProperties.ContentDescription) }
        assertEquals(emptyList(), described, "nothing of the icon is read")
        onNodeWithTag("Button_clear").performClick()
        assertEquals(1, cleared)
        onNodeWithTag("EmptyState_orders").assertExists()
    }

    /**
     * It fills the width it is given and stands in its middle: the words in a wide room run no wider than 360dp,
     * centred, and the icon's circle stands over them, in the middle too.
     */
    @Test
    fun the_words_run_no_wider_than_the_style_lets_them_in_the_middle_of_the_room() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixEmptyState(
                    title = "Nothing opened yet",
                    description = "Paste a document, or open a file, and it is kept here, under the documents " +
                        "opened before it, the last one first, until it is closed for good.",
                    icon = PantrixIcons.Folder,
                    modifier = Modifier.width(800.dp),
                    tagKey = "recent"
                )
            }
        }
        val room = onNodeWithTag("EmptyState_recent").getBoundsInRoot()
        val words = onNodeWithText("Nothing opened yet").getBoundsInRoot()
        assertEquals(800.dp, room.width)
        assertTrue(words.width <= 360.dp, "the words run ${words.width}")
        val middle = (room.left + room.right) / 2
        assertTrue(abs((((words.left + words.right) / 2) - middle).value) < 1f, "in the middle: $words in $room")
    }

    /**
     * The icon stands on a circle: the corner of the square it fills is the page's. A style that gives a tile fills
     * that corner too.
     */
    @Test
    fun the_icon_stands_on_a_circle_unless_its_style_gives_a_tile() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Stood(shape = null, key = "circle")
                    Stood(shape = ShapeSpec.Fixed(RectangleShape), key = "tile")
                }
            }
        }
        val circle = onNodeWithTag("EmptyState_circle").captureToImage().toPixelMap()
        val round = assertNotNull(circle.boundsOf(FILL), "the circle")
        assertFalse(circle[round.left, round.top].isCloseTo(FILL), "the circle's corner is filled")
        val tile = onNodeWithTag("EmptyState_tile").captureToImage().toPixelMap()
        val square = assertNotNull(tile.boundsOf(FILL), "the tile")
        assertTrue(tile[square.left, square.top].isCloseTo(FILL), "the tile's corner is not filled")
        // A circle's own ends are drawn a pixel fainter on each side.
        assertTrue(square.width - round.width in 0..2, "$round is as wide as $square")
        assertTrue(square.height - round.height in 0..2, "$round is as tall as $square")
    }

    /** The title is in the title's type and the description in the callout's, unless the style gives others. */
    @Test
    fun the_words_take_the_roles_and_the_weights_their_style_gives() = runComposeUiTest {
        var style by mutableStateOf<EmptyStateStyle?>(null)
        lateinit var type: PantrixTypography
        setContent {
            TestTheme {
                type = PantrixTheme.typography
                PantrixEmptyState(title = "No projects", description = "Create one.", style = style, tagKey = "p")
            }
        }

        fun drawn(text: String): TextStyle = onNodeWithText(text, useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(type.title.fontSize, drawn("No projects").fontSize)
        assertEquals(type.title.fontWeight, drawn("No projects").fontWeight)
        assertEquals(type.callout.fontSize, drawn("Create one.").fontSize)
        style = EmptyStateStyle(
            titleWeight = FontWeight.ExtraBold,
            descriptionRole = TypeRole.Footnote,
            descriptionWeight = FontWeight.Medium
        )
        waitForIdle()
        assertEquals(type.title.fontSize, drawn("No projects").fontSize, "the title's role, which the style keeps")
        assertEquals(FontWeight.ExtraBold, drawn("No projects").fontWeight, "the weight the style gives it")
        assertEquals(type.footnote.fontSize, drawn("Create one.").fontSize, "the description's role from the style")
        assertEquals(FontWeight.Medium, drawn("Create one.").fontWeight, "and its weight")
    }

    /** A title alone is an empty state too: no circle, no description and no action. */
    @Test
    fun a_title_alone_is_an_empty_state() = runComposeUiTest {
        setContent { TestTheme { PantrixEmptyState(title = "No messages", tagKey = "inbox") } }
        val words = onNodeWithText("No messages").fetchSemanticsNode()
        assertEquals(listOf("No messages"), words.config[SemanticsProperties.Text].map { it.text })
    }
}

/** An empty state with an icon on a fill of [FILL] in [shape], or its style's own, in `EmptyState_[key]`. */
@Composable
private fun Stood(
    shape: ShapeSpec?,
    key: String
) {
    PantrixEmptyState(
        title = "No messages",
        icon = PantrixIcons.Search,
        style = shape?.let { EmptyStateStyle(iconShape = it) },
        colors = EmptyStateColors(iconContainer = FILL),
        tagKey = key
    )
}

/** A fill for the icon that no role of the theme has. */
private val FILL = Color(0xFFFF00FF)

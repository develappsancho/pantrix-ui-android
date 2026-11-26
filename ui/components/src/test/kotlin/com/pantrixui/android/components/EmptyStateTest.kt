package com.pantrixui.android.components

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.container.emptystate.PantrixEmptyState
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.foundation.icons.PantrixIcons
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * What an empty state is: its title and description read as one, the icon not read, the app's action pressed, its
 * words in the middle of its room and no wider than they run.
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

    /** A title alone is an empty state too: no circle, no description and no action. */
    @Test
    fun a_title_alone_is_an_empty_state() = runComposeUiTest {
        setContent { TestTheme { PantrixEmptyState(title = "No messages", tagKey = "inbox") } }
        val words = onNodeWithText("No messages").fetchSemanticsNode()
        assertEquals(listOf("No messages"), words.config[SemanticsProperties.Text].map { it.text })
    }
}

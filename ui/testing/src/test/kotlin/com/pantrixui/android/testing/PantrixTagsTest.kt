package com.pantrixui.android.testing

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.pantrixTestTagOf
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Finding a Pantrix component by its name, its key and its scope, as the screen's code names them. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PantrixTagsTest {
    /** A node tagged as the component [component] given [tagKey] is, holding [content]. */
    @Composable
    private fun Tagged(
        component: String,
        tagKey: String? = null,
        content: @Composable () -> Unit = {}
    ) {
        Box(Modifier.pantrixTestTag(rememberPantrixTestTag(component, tagKey))) { content() }
    }

    /** A component is found by its name and by its key as the screen's code wrote it, cut as the component cuts it. */
    @Test
    fun a_component_is_found_by_its_name_and_its_key() = runComposeUiTest {
        val long = "the key of a button that says far more than a key should"
        setContent {
            Column {
                Tagged("Button", "Save draft")
                Tagged("ButtonGroup", "Save draft")
                Tagged("Button", long)
            }
        }
        onPantrixNode("Button", "Save draft").assertExists()
        onPantrixNode("Button", "save_draft").assertExists()
        onPantrixNode("Button", "Save").assertDoesNotExist()
        onPantrixNode("Button", long).assertExists()
        onPantrixNode("ButtonGroup", "Save draft").assertExists()
    }

    /** A scope is part of the tag: a component in one is found by naming it, and the scope is its whole chain. */
    @Test
    fun the_scope_is_the_whole_chain_the_component_stands_in() = runComposeUiTest {
        setContent {
            Column {
                Tagged("Button", "pay")
                TestScope("Checkout") { TestScope("Payment") { Tagged("Button", "pay") } }
            }
        }
        onAllPantrixNodes("Button", "pay").assertCountEquals(1)
        onPantrixNode("Button", "pay", scope = "Checkout.Payment").assertExists()
        onPantrixNode("Button", "pay", scope = "Checkout").assertDoesNotExist()
        onPantrixNode("Button", "pay", scope = "Payment").assertDoesNotExist()
    }

    /**
     * Without a key, every node of the component in the scope is found, one given no key among them. A component of a
     * longer name is not, nor an app's own tag that is the name alone, nor a part inside a control: that one is found
     * inside the control's tag.
     */
    @Test
    fun without_a_key_every_node_of_the_component_is_found() = runComposeUiTest {
        setContent {
            Column {
                Tagged("Button", "save")
                TestScope("Button_save") { Tagged("Icon", "check") }
                Tagged("Button", "cancel")
                Tagged("Button")
                Tagged("ButtonGroup", "actions")
                Box(Modifier.testTag("Button"))
                TestScope("Checkout") { Tagged("Button", "pay") }
            }
        }
        onAllPantrixNodes("Button").assertCountEquals(3)
        onAllPantrixNodes("Button", scope = "Checkout").assertCountEquals(1)
        onAllPantrixNodes("Icon").assertCountEquals(0)
        onPantrixNode("Icon", "check", scope = "Button_save").assertExists()
        onAllPantrixNodes("Icon", scope = "Button_save").assertCountEquals(1)
    }

    /**
     * The screen's Pantrix tags, in the order of its tree: one a component took from where it is called among them,
     * an app's own tag of another shape left out, and the tags inside a node that merges what it holds left out of
     * the tree a screen reader reads.
     */
    @Test
    fun the_screen_s_tags_are_listed_in_the_order_of_its_tree() = runComposeUiTest {
        setContent {
            Column {
                TestScope("Checkout") { Tagged("Button", "pay") }
                Box(Modifier.testTag("login"))
                Tagged("Button")
                Box(Modifier.semantics(mergeDescendants = true) {}.pantrixTestTag(pantrixTestTagOf("Card", "plan"))) {
                    Tagged("Badge", "new")
                }
            }
        }
        val tags = pantrixTags()
        assertEquals("Checkout.Button_pay", tags.first())
        assertTrue(tags[1].startsWith("Button#"), "a component given no key: ${tags[1]}")
        assertEquals(listOf("Card_plan", "Badge_new"), tags.drop(2))
        assertEquals(listOf("Checkout.Button_pay", tags[1], "Card_plan"), pantrixTags(useUnmergedTree = false))
    }

    /** A test starts with the module's activity, and a component is found by its tag there. */
    @Test
    fun a_test_starts_with_the_module_s_activity_and_finds_a_component() = runComposeUiTest {
        setContent {
            TestScope("Checkout") { Box(Modifier.pantrixTestTag(rememberPantrixTestTag("Button", "Pay now"))) }
        }
        onPantrixNode("Button", "Pay now", scope = "Checkout").assertExists()
        assertEquals(listOf("Checkout.Button_pay_now"), pantrixTags())
    }
}

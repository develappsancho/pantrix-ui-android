package com.pantrixui.android.foundation.testing

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsPropertiesAndroid
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * What a key becomes in a tag: small letters and digits, no longer than a tag carries, and the key of a control that
 * another control is built on, in which the name of the part is what is kept whole.
 */
@RunWith(RobolectricTestRunner::class)
class TestTagTest {
    @Test
    fun a_key_is_written_in_small_letters_and_digits_with_one_separator_between_its_words() {
        assertEquals("save", "save".toTagSlug())
        assertEquals("save_draft", "Save Draft".toTagSlug())
        assertEquals("orders_2026", "--orders//2026--".toTagSlug())
    }

    /** A key cut in the middle of its words ends in a letter or a digit, never in the separator before the next. */
    @Test
    fun a_key_longer_than_a_tag_carries_is_cut_and_does_not_end_in_a_separator() {
        val long = "a".repeat(MAX_TAG_KEY_LENGTH + 8)
        assertEquals("a".repeat(MAX_TAG_KEY_LENGTH), long.toTagSlug())
        // The cut falls right after a separator: thirty-one letters, a separator, and more.
        val words = "a".repeat(MAX_TAG_KEY_LENGTH - 1) + "_more"
        assertEquals("a".repeat(MAX_TAG_KEY_LENGTH - 1), words.toTagSlug())
    }

    /** The tag a test builds for a key and a scope is written as a component writes its own. */
    @Test
    fun a_tag_built_for_a_key_is_the_component_s_name_and_the_key_after_its_scope() {
        assertEquals("Button_save", pantrixTestTagOf("Button", "save"))
        assertEquals("Button_save_draft", pantrixTestTagOf("Button", "Save Draft"))
        assertEquals("Checkout.Payment.Button_save", pantrixTestTagOf("Button", "save", scope = "Checkout.Payment"))
        assertEquals("Select_orders_page_size", pantrixTestTagOf("Select", derivedTagKey("orders", "page_size")))
    }

    /** A component's own tag is the one a test builds for its key and the scope it stands in. */
    @Test
    @OptIn(ExperimentalTestApi::class)
    fun a_component_s_tag_is_the_one_built_for_its_key_and_its_scope() = runComposeUiTest {
        var outside: String? = null
        var inside: String? = null
        setContent {
            outside = rememberPantrixTestTag("Button", tagKey = "Save Draft")
            TestScope("Checkout") {
                TestScope("Payment") { inside = rememberPantrixTestTag("Button", tagKey = "save") }
            }
        }
        waitForIdle()
        assertEquals(pantrixTestTagOf("Button", "Save Draft"), outside)
        assertEquals(pantrixTestTagOf("Button", "save", scope = "Checkout.Payment"), inside)
    }

    @Test
    fun a_derived_key_is_the_outer_key_and_the_part_s_name() {
        assertEquals("orders_page_size", derivedTagKey("orders", "page_size"))
        assertEquals("orders_page_jump", derivedTagKey("orders", "page_jump"))
        assertEquals("path_more", derivedTagKey("Path", "more"))
    }

    /**
     * Joined by hand, two parts of a control with a long key came to one key, the part's name cut away. Derived, the
     * outer key gives way and each part keeps its name: the two are told apart, and a tag carries either whole.
     */
    @Test
    fun a_long_outer_key_gives_way_and_the_part_s_name_is_kept_whole() {
        val long = "quarterly_orders_of_the_northern_region"
        assertEquals("${long}_page_size".toTagSlug(), "${long}_page_jump".toTagSlug(), "joined by hand")

        val size = derivedTagKey(long, "page_size")
        val jump = derivedTagKey(long, "page_jump")
        // Twenty-two characters of the outer key, the separator and the nine of the part's name: thirty-two.
        assertEquals("quarterly_orders_of_th_page_size", size)
        assertEquals("quarterly_orders_of_th_page_jump", jump)
        listOf(size, jump).forEach { key ->
            assertTrue(key.length <= MAX_TAG_KEY_LENGTH, "$key is ${key.length} characters")
            assertEquals(key, key.toTagSlug(), "a tag carries the key as it is")
        }
    }

    /** The outer key is cut where that leaves no separator beside the one that joins the two. */
    @Test
    fun a_derived_key_has_one_separator_between_its_two_halves() {
        // Twenty-two characters are left for the outer key, and its twenty-second is a separator.
        assertEquals("abcdefghijklmnopqrstu_page_size", derivedTagKey("abcdefghijklmnopqrstu_vwxyz", "page_size"))
        assertEquals("page_size", derivedTagKey("___", "page_size"))
        assertEquals("orders_page_size", derivedTagKey("orders", "Page Size"))
        // A part's name as long as a tag carries leaves no room for the outer key, and none of it is kept.
        assertEquals("x".repeat(MAX_TAG_KEY_LENGTH), derivedTagKey("orders", "x".repeat(MAX_TAG_KEY_LENGTH + 8)))
        assertEquals("x".repeat(MAX_TAG_KEY_LENGTH - 1), derivedTagKey("orders", "x".repeat(MAX_TAG_KEY_LENGTH - 1)))
    }

    /**
     * While tagging is off a component still knows its tag, the keyed one and the one of its call site: its analytics
     * events carry it.
     */
    @Test
    @OptIn(ExperimentalTestApi::class)
    fun while_tagging_is_off_a_component_still_knows_its_tag() = runComposeUiTest {
        var keyed: String? = null
        var unkeyed: String? = null
        setContent {
            CompositionLocalProvider(LocalTestTagPolicy provides TestTagPolicy.Off) {
                TestScope("Checkout") {
                    keyed = rememberPantrixTestTag("Button", tagKey = "save")
                    unkeyed = rememberPantrixTestTag("Button")
                }
            }
        }
        waitForIdle()
        assertEquals("Checkout.Button_save", keyed)
        assertTrue(unkeyed.orEmpty().startsWith("Checkout.Button#"), "the tag of the call site: $unkeyed")
    }

    /**
     * While tagging is off a tag puts nothing in the semantics tree, not even an empty node: the tree is as it is
     * without the tag. Turned on, the tag is there for a test to find; turned off again, it is gone.
     */
    @Test
    @OptIn(ExperimentalTestApi::class)
    fun while_tagging_is_off_a_tag_adds_no_node_to_the_semantics_tree() = runComposeUiTest {
        var tagged by mutableStateOf(false)
        var policy by mutableStateOf(TestTagPolicy.Off)
        setContent {
            CompositionLocalProvider(LocalTestTagPolicy provides policy) {
                Box(Modifier.size(SIDE).then(if (tagged) Modifier.pantrixTestTag(TAG) else Modifier))
            }
        }
        val bare = nodeCount()
        tagged = true
        waitForIdle()
        assertEquals(bare, nodeCount(), "a tag while tagging is off changed the tree")
        onNodeWithTag(TAG).assertDoesNotExist()
        policy = TestTagPolicy.Stable
        waitForIdle()
        onNodeWithTag(TAG).assertExists()
        policy = TestTagPolicy.Off
        waitForIdle()
        onNodeWithTag(TAG).assertDoesNotExist()
        assertEquals(bare, nodeCount(), "turned off again, the tag left a node behind")
    }

    /**
     * On a node with semantics of its own, as a control's, the tag leaves the node's semantics when tagging is turned
     * off and comes back when it is turned on, and what else the node says stays.
     */
    @Test
    @OptIn(ExperimentalTestApi::class)
    fun a_control_s_tag_follows_the_policy_and_the_rest_of_its_semantics_stays() = runComposeUiTest {
        var policy by mutableStateOf(TestTagPolicy.Stable)
        setContent {
            CompositionLocalProvider(LocalTestTagPolicy provides policy) {
                Box(Modifier.size(SIDE).pantrixTestTag(TAG).clickable(onClickLabel = "Open") {})
            }
        }
        onNodeWithTag(TAG).assertHasClickAction()
        policy = TestTagPolicy.Off
        waitForIdle()
        onNodeWithTag(TAG).assertDoesNotExist()
        onNode(hasClickAction()).assertExists()
        policy = TestTagPolicy.Stable
        waitForIdle()
        onNodeWithTag(TAG).assertHasClickAction()
    }

    /**
     * The mark that shows the tags to Android's UI automation adds no node and leaves the tags under it as they were:
     * it only says the tags are ids.
     */
    @Test
    @OptIn(ExperimentalTestApi::class)
    fun the_automation_root_adds_no_node_and_keeps_the_tags_under_it() = runComposeUiTest {
        var marked by mutableStateOf(false)
        setContent {
            val root = if (marked) Modifier.pantrixAutomationRoot() else Modifier
            Box(root.size(SIDE).pantrixTestTag(TAG))
        }
        val before = nodeCount()
        marked = true
        waitForIdle()
        assertEquals(before, nodeCount())
        onNodeWithTag(TAG).assertExists()
    }

    /**
     * A window of the app's own, a `Popup` it opens itself, is out of reach of the mark the theme puts on the app's:
     * its test tags reach UI automation through the mark it puts on its own root.
     */
    @Test
    @OptIn(ExperimentalTestApi::class)
    fun an_own_popup_shows_its_tags_to_automation_through_its_own_root() = runComposeUiTest {
        var marked by mutableStateOf(false)
        setContent {
            PantrixTheme {
                Popup {
                    val root = if (marked) Modifier.pantrixAutomationRoot() else Modifier
                    Box(root.size(SIDE).testTag("layer"))
                }
            }
        }
        // The theme's root, in the app's window, and none in the popup's.
        onAllNodes(SHOWS_TAGS_TO_AUTOMATION, useUnmergedTree = true).assertCountEquals(1)

        marked = true
        waitForIdle()
        onAllNodes(SHOWS_TAGS_TO_AUTOMATION, useUnmergedTree = true).assertCountEquals(2)
        onNodeWithTag("layer").assert(SHOWS_TAGS_TO_AUTOMATION)
    }

    /** How many nodes the semantics tree has, unmerged: the root and every node under it. */
    @OptIn(ExperimentalTestApi::class)
    private fun ComposeUiTest.nodeCount(): Int =
        onAllNodes(SemanticsMatcher("any node") { true }, useUnmergedTree = true).fetchSemanticsNodes().size
}

/** A tag of the tests' own. */
private const val TAG = "Box_probe"

/** How large the tagged box is. */
private val SIDE = 10.dp

/** A node that shows the test tags under it to UI automation, as resource ids. */
@OptIn(ExperimentalComposeUiApi::class)
private val SHOWS_TAGS_TO_AUTOMATION =
    SemanticsMatcher.expectValue(SemanticsPropertiesAndroid.TestTagsAsResourceId, true)

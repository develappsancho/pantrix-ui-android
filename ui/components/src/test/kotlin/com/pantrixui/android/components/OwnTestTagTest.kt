package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.foundation.testing.TestTagPolicy
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * An app's own `Modifier.testTag`, given in a component's modifier, is the tag a test finds: in the place of the
 * component's own while Pantrix tags, and alone while it does not. The component's events carry its own tag either
 * way, which is what an app's analytics tells its components apart by.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class OwnTestTagTest {
    /** While Pantrix tags, an app's own tag takes the place of the component's, keyed or not. */
    @Test
    fun an_app_s_own_tag_takes_the_place_of_the_component_s() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixButton(text = "Kaydet", onClick = {}, tagKey = "save", modifier = Modifier.testTag(PAY))
                    PantrixButton(text = "Vazgeç", onClick = {}, modifier = Modifier.testTag(CANCEL))
                }
            }
        }
        onNodeWithTag(PAY).assertHasClickAction()
        onNodeWithTag(CANCEL).assertHasClickAction()
        val tags = tagsOnScreen()
        assertTrue(PAY in tags && CANCEL in tags, "the app's own tags: $tags")
        assertTrue(tags.none { it.startsWith("Button") }, "a component's own tag stayed beside the app's: $tags")
    }

    /** While Pantrix tags nothing, an app's own tag is the only one on the screen. */
    @Test
    fun while_pantrix_tags_nothing_an_app_s_own_tag_is_the_only_one() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixTheme(testTagPolicy = TestTagPolicy.Off) {
                    Column {
                        PantrixButton(text = "Kaydet", onClick = {}, tagKey = "save", modifier = Modifier.testTag(PAY))
                        PantrixButton(text = "Vazgeç", onClick = {}, tagKey = "cancel")
                    }
                }
            }
        }
        onNodeWithTag(PAY).assertHasClickAction()
        val tags = tagsOnScreen()
        assertTrue(PAY in tags, "the app's own tag: $tags")
        assertTrue(tags.none { it.startsWith("Button") }, "a component was tagged while tagging is off: $tags")
    }

    /** A component's events carry its own tag whether Pantrix tags or not, and whatever tag the app gave it. */
    @Test
    fun a_component_s_events_carry_its_own_tag_whatever_the_tags_on_the_screen() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var policy by mutableStateOf(TestTagPolicy.Stable)
        setContent {
            TestTheme(analytics = analytics) {
                PantrixTheme(testTagPolicy = policy) {
                    Column {
                        PantrixButton(text = "Kaydet", onClick = {}, tagKey = "save", modifier = Modifier.testTag(PAY))
                        PantrixButton(text = "Vazgeç", onClick = {}, tagKey = "cancel")
                    }
                }
            }
        }
        onNodeWithTag(PAY).performClick()
        onNodeWithText("Vazgeç").performClick()
        policy = TestTagPolicy.Off
        waitForIdle()
        onNodeWithTag(PAY).performClick()
        onNodeWithText("Vazgeç").performClick()
        assertEquals(
            listOf("Button_save", "Button_cancel", "Button_save", "Button_cancel"),
            analytics.events.map { it.testTag }
        )
    }

    /** Every automation tag on the screen, of the app's and of Pantrix's. */
    private fun ComposeUiTest.tagsOnScreen(): List<String> =
        onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.TestTag), useUnmergedTree = true)
            .fetchSemanticsNodes()
            .map { it.config[SemanticsProperties.TestTag] }
}

/** The app's own tag of the button that pays, as an external suite already knows it. */
private const val PAY = "pay_button"

/** The app's own tag of the button that cancels. */
private const val CANCEL = "cancel_button"

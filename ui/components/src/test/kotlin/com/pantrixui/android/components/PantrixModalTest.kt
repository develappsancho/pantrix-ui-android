package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.overlay.modal.ModalPosition
import com.pantrixui.android.components.overlay.modal.PantrixModal
import com.pantrixui.android.foundation.analytics.PantrixAnalytics
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The modal an app draws its own content in: what it adds to the layer every modal of Pantrix stands on, which
 * `ModalTest` holds. Its tag and its events, where its content sits, the room it keeps, and the scrim it dims with.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PantrixModalTest {
    @Test
    fun the_content_is_tagged_by_the_modal_s_key_and_announced_by_its_title() = runComposeUiTest {
        setContent { Search() }
        untilShown()
        onNodeWithTag(SEARCH).assertExists()
        onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, TITLE)).assertExists()
    }

    @Test
    fun a_press_on_the_scrim_and_escape_ask_to_dismiss_and_are_reported_by_how_they_came() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var asked = 0
        setKeyboardContent { Search(analytics = analytics, onDismissRequest = { asked++ }) }
        untilShown()
        onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }
        onNodeWithTag(BUTTON).requestFocus()
        onNodeWithTag(BUTTON).performKeyInput { pressKey(Key.Escape) }
        assertEquals(2, asked)
        val events = analytics.eventsOf("Modal")
        assertEquals(listOf("dismiss", "dismiss"), events.map { it.action })
        assertEquals(listOf("scrim", "back"), events.map { it.props["via"] })
        assertEquals(listOf(SEARCH, SEARCH), events.map { it.testTag })
    }

    @Test
    fun a_modal_that_neither_the_scrim_nor_back_dismisses_asks_nothing() = runComposeUiTest {
        var asked = 0
        setContent {
            Search(dismissOnScrimClick = false, dismissOnBack = false, onDismissRequest = { asked++ })
        }
        untilShown()
        onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }
        onNodeWithTag(BUTTON).requestFocus()
        onNodeWithTag(BUTTON).performKeyInput { pressKey(Key.Escape) }
        assertEquals(0, asked)
    }

    /** In the middle the content is centred in the window; at the top it is the margin under the top, in the middle. */
    @Test
    fun at_the_top_the_content_is_its_margin_under_the_window_s_top_and_in_the_middle_across() = runComposeUiTest {
        setContent { Search(position = ModalPosition.Top) }
        untilShown()
        val window = onNode(isDialog()).getUnclippedBoundsInRoot()
        val content = onNodeWithTag(SEARCH).getUnclippedBoundsInRoot()
        assertEquals(window.top + MARGIN, content.top, "the margin over it")
        assertEquals((window.left + window.right) / 2, (content.left + content.right) / 2, "in the middle across")
    }

    @Test
    fun in_the_middle_the_content_is_centred_in_the_window() = runComposeUiTest {
        setContent { Search() }
        untilShown()
        val window = onNode(isDialog()).getUnclippedBoundsInRoot()
        val content = onNodeWithTag(SEARCH).getUnclippedBoundsInRoot()
        assertEquals((window.top + window.bottom) / 2, (content.top + content.bottom) / 2)
        assertEquals((window.left + window.right) / 2, (content.left + content.right) / 2)
    }

    /** Content that fills what it is given stops the theme's extra large step short of the window, or at its edge. */
    @Test
    fun the_margin_is_the_theme_s_extra_large_step_and_none_makes_the_content_the_window() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.size(WINDOW)) {
                    PantrixModal(visible = true, onDismissRequest = {}, tagKey = "kept") { Filling() }
                    PantrixModal(visible = true, onDismissRequest = {}, margin = PaddingValues(), tagKey = "page") {
                        Filling()
                    }
                }
            }
        }
        untilShown()
        val kept = onNodeWithTag("Modal_kept").getUnclippedBoundsInRoot()
        val page = onNodeWithTag("Modal_page").getUnclippedBoundsInRoot()
        assertEquals(page.left + MARGIN, kept.left, "the margin kept")
        assertEquals(page.right - MARGIN, kept.right)
        assertEquals(page.top + MARGIN, kept.top)
        assertTrue(page.right - page.left > kept.right - kept.left, "no margin kept")
    }

    /**
     * Left to the theme, the scrim dims what is under the modal in the theme's scrim; given a colour, it is drawn in
     * that one.
     */
    @Test
    fun a_scrim_left_out_is_the_theme_s_and_one_given_is_its_own() = runComposeUiTest {
        var own by mutableStateOf(false)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Box(Modifier.fillMaxSize().background(COLOR_PAGE))
                PantrixModal(
                    visible = true,
                    onDismissRequest = {},
                    scrimColor = if (own) OWN_PURPLE else TOLD_APART.scrim,
                    tagKey = "dim"
                ) { Box(Modifier.size(40.dp).background(TOLD_APART.surface)) }
            }
        }
        untilShown()
        val themed = onNode(isDialog()).captureToImage().toPixelMap()[1, 1]
        // The modal's window draws the scrim as it is, its alpha and all: the app's window shows through it.
        assertTrue(themed.isCloseTo(TOLD_APART.scrim), "the theme's scrim: $themed")
        own = true
        waitForIdle()
        assertEquals(OWN_PURPLE, onNode(isDialog()).captureToImage().toPixelMap()[1, 1], "the scrim given")
    }
}

/** A search in a modal, its one button tagged [BUTTON], over a box [WINDOW] large. */
@Composable
private fun Search(
    position: ModalPosition = ModalPosition.Center,
    dismissOnScrimClick: Boolean = true,
    dismissOnBack: Boolean = true,
    analytics: PantrixAnalytics = PantrixAnalytics.NoOp,
    onDismissRequest: () -> Unit = {}
) {
    TestTheme(analytics = analytics) {
        Box(Modifier.size(WINDOW)) {
            PantrixModal(
                visible = true,
                onDismissRequest = onDismissRequest,
                position = position,
                paneTitle = TITLE,
                dismissOnScrimClick = dismissOnScrimClick,
                dismissOnBack = dismissOnBack,
                tagKey = "search"
            ) {
                Box(Modifier.size(CONTENT).background(Color.White)) {
                    PantrixButton(text = "Find", onClick = {}, tagKey = "find")
                }
            }
        }
    }
}

/** Content that takes all the room it is given. */
@Composable
private fun Filling() {
    Box(Modifier.fillMaxSize().background(Color.White))
}

private const val SEARCH = "Modal_search"
private const val BUTTON = "Button_find"
private const val TITLE = "Search"
private val WINDOW: Dp = 400.dp
private val CONTENT: Dp = 120.dp
private val MARGIN: Dp = 24.dp

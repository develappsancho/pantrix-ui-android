package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.carousel.PantrixCarousel
import com.pantrixui.android.components.elements.text.PantrixText
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/**
 * A phone or a tablet that is given a mouse is offered what a mouse needs, while the mouse is what points at the
 * component, and is a thing to touch again after a finger.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class LeadTest {
    @Test
    fun a_mouse_brings_the_carousel_s_buttons_on_a_platform_used_by_touch() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixCarousel(
                    pageCount = 3,
                    currentPage = 1,
                    onPageChange = {},
                    modifier = Modifier.width(300.dp).height(200.dp),
                    tagKey = "news"
                ) { index -> PantrixText("Slide $index") }
            }
        }
        onNodeWithTag(NEXT).assertDoesNotExist()
        onNodeWithTag(CAROUSEL).performMouseInput { moveTo(center) }
        onNodeWithTag(NEXT).assertExists()
        onNodeWithTag(CAROUSEL).performTouchInput { click(center) }
        onNodeWithTag(NEXT).assertDoesNotExist()
    }

    private companion object {
        const val CAROUSEL = "Carousel_news"
        const val NEXT = "$CAROUSEL.Control_next"
    }
}

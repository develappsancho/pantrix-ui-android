package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.carousel.PantrixCarousel
import com.pantrixui.android.components.data.codeblock.PantrixCodeBlock
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * A keyboard connected to an Android device: while it is what was used last, the lines of code are a stop it scrolls
 * them from and the carousel has its buttons, and under a finger neither is there.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class KeyboardLeadsTest {
    @Test
    fun a_keyboard_leads_while_it_is_used() = runComposeUiTest {
        lateinit var input: InputModeManager
        setContent {
            PantrixTheme(darkTheme = false) {
                input = LocalInputModeManager.current
                Column(Modifier.width(300.dp)) {
                    PantrixCodeBlock(code = "line\n".repeat(60), modifier = Modifier.height(200.dp), tagKey = "code")
                    PantrixCarousel(pageCount = 3, currentPage = 1, onPageChange = {}, tagKey = "news") {
                        PantrixText("Slide $it")
                    }
                }
            }
        }
        waitForIdle()
        assertEquals(InputMode.Touch, input.inputMode)
        onNodeWithTag(WINDOW).assertDoesNotExist()
        onNodeWithTag(NEXT).assertDoesNotExist()
        // What a key press does to the window: it leaves the touch mode.
        runOnUiThread { input.requestInputMode(InputMode.Keyboard) }
        waitForIdle()
        assertEquals(InputMode.Keyboard, input.inputMode)
        onNodeWithTag(WINDOW).assertExists()
        onNodeWithTag(NEXT).assertExists()
    }

    private companion object {
        const val WINDOW = "CodeBlock_code.Lines_window"
        const val NEXT = "Carousel_news.Control_next"
    }
}

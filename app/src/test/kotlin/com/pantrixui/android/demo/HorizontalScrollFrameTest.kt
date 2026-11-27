package com.pantrixui.android.demo

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import com.pantrixui.android.demo.page.HorizontalScrollFrame
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Yana kayan çerçeve ([HorizontalScrollFrame]) iki ucunda bir odak halkasının yeri kadar boşluk bırakır ve içeriği
 * bunu söyler: odağı alan öğe o boşluğun içine getirilir.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class HorizontalScrollFrameTest {
    /**
     * Bir telefonda düğme, parmağa ayrılan yerin ortasında ve ondan küçük çizilir: halkası da çizilen düğmenin
     * çevresindedir, yerin kenarından içeride. Çerçeve başından birkaç piksel kaymışken baştaki düğme odağı alınca
     * çerçeve halkayı gösterecek kadar değil, en başına kadar geri kayar: içerik çevresindeki yazıyla yeniden aynı
     * hizadadır. Sonundaki düğmede de en sonuna kadar gider. Android emülatöründe çerçeve, başa klavyeyle dönülünce
     * bir halka kadar kaymış kalıyordu.
     *
     * Kayma küçük tutulur: Compose uzun bir yoldan getirdiğini hedefinden birkaç piksel öteye taşır, o taşma
     * çerçeveyi kendi başına da uca yapıştırır ve neyin istendiğini gizler.
     */
    @Test
    fun the_first_and_the_last_button_bring_the_frame_to_its_very_ends() = runSizedComposeUiTest(
        width = WINDOW,
        height = WINDOW
    ) {
        val scroll = ScrollState(initial = 0)
        lateinit var modes: InputModeManager
        setContent {
            modes = LocalInputModeManager.current
            PantrixTheme {
                HorizontalScrollFrame(modifier = Modifier.width(FRAME), state = scroll) {
                    Row { repeat(COUNT) { index -> Button(tag = button(index)) } }
                }
            }
        }
        // The ring is drawn for the keyboard: the app is used by one, as after a key that is pressed. The focus is on
        // the second button first: one that has the focus already asks for nothing when it is asked for it.
        runOnIdle { modes.requestInputMode(InputMode.Keyboard) }
        onNodeWithTag(button(1)).requestFocus()
        waitForIdle()
        runOnIdle { scroll.dispatchRawDelta(NUDGE - scroll.value) }
        waitForIdle()
        assertEquals(NUDGE.toInt(), scroll.value, "the frame, a little way from its start")
        onNodeWithTag(button(0)).requestFocus()
        waitForIdle()
        assertEquals(0, scroll.value, "at the first button the frame is at its start")

        runOnIdle { scroll.dispatchRawDelta(scroll.maxValue - NUDGE) }
        waitForIdle()
        assertEquals(scroll.maxValue - NUDGE.toInt(), scroll.value, "the frame, a little way from its end")
        onNodeWithTag(button(COUNT - 1)).requestFocus()
        waitForIdle()
        assertEquals(scroll.maxValue, scroll.value, "at the last button the frame is at its end")
    }

    private fun button(index: Int): String = "button_$index"

    /** Parmağa ayrılan 48dp'lik yerin ortasında, 40dp çizilen ve halkası çevresinde duran bir düğme. */
    @Composable
    private fun Button(tag: String) {
        val source = remember { MutableInteractionSource() }
        Box(modifier = Modifier.size(TOUCH), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .testTag(tag)
                    .size(DRAWN)
                    .focusRing(source, RectangleShape, Color.Red, PantrixTheme.platform.focusRingWidth)
                    .focusable(interactionSource = source)
            )
        }
    }

    private companion object {
        const val WINDOW = 400
        const val COUNT = 8
        val FRAME = 200.dp
        val TOUCH = 48.dp
        val DRAWN = 40.dp

        /** Çerçevenin ucundan kaydığı kadar, piksel: uçtaki düğme bütün görünür, halkasının kenarı görünmez. */
        const val NUDGE = 6f
    }
}

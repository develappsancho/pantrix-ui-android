package com.pantrixui.android.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.demo.shell.DemoIcons
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Demo'nun kendi ikonlarının köşeleri yuvarlaktır, kütüphanenin ikonlarınınki gibi.
 *
 * Masaüstü, iOS ve web aynı boyayla çizer (Skia) ve o boya yuvarlak birleşim istenen bir çizgiyi sivri köşeyle çizer:
 * tek yol olarak çizilen bir ikonun köşeleri orada sivrilir. `DemoIcons` bu yüzden her çizgiyi kendi başına çizer ve
 * köşeyi iki yuvarlak uç örter. Burada bir köşenin ucuna bakılır: yuvarlak bir köşe çizginin yarı kalınlığı kadar
 * taşar, sivri bir köşe ondan öteye uzanır.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class DemoIconsTest {
    @Test
    fun a_corner_of_an_icon_is_round_and_not_pointed() = runSizedComposeUiTest(width = SIZE, height = SIZE) {
        setContent {
            Box(modifier = Modifier.background(Color.White)) {
                PantrixIcon(imageVector = DemoIcons.Code, contentDescription = null, size = SIZE.dp, tint = Color.Black)
            }
        }
        val pixels = onRoot().captureToImage().toPixelMap()
        // Sol ayracın ucu (4, 12)'dedir; ikon 24 birimlik bir ızgaradadır ve burada bir birim sekiz pikseldir. İki
        // birim kalınlığındaki çizginin yuvarlak ucu köşeden bir birim, sivri ucu 1,41 birim sola taşar.
        val tip = TIP_X * UNIT
        val row = TIP_Y * UNIT
        assertTrue(pixels[tip - UNIT / 2, row].luminance() < DARK, "the stroke is drawn at its corner")
        assertTrue(pixels[tip - UNIT - 2, row].luminance() > LIGHT, "the corner ends where a round one ends")
    }

    private companion object {
        const val SIZE = 192
        const val UNIT = 8
        const val TIP_X = 4
        const val TIP_Y = 12
        const val DARK = 0.2f
        const val LIGHT = 0.8f
    }
}

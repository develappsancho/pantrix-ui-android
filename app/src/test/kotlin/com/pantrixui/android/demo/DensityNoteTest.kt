package com.pantrixui.android.demo

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithTag
import com.pantrixui.android.demo.catalog.DemoLanguage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.ComponentPage
import com.pantrixui.android.demo.page.densityRatio
import com.pantrixui.android.demo.shell.DemoSettings
import com.pantrixui.android.demo.theme.AppTheme
import com.pantrixui.android.foundation.token.density.PantrixDensity
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Bir sayfanın yazdığı dp ölçüleri varsayılan yoğunluk içindir; tema onları yoğunluğun oranıyla çarpar. Yoğunluk
 * varsayılan değilken sayfa bunu başında söyler: oranıyla, uygulamanın dilinde. Varsayılan yoğunlukta not yoktur.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class DensityNoteTest {
    @Test
    fun a_page_says_the_density_it_is_drawn_at_unless_it_is_the_default() =
        runSizedComposeUiTest(width = WIDTH, height = HEIGHT) {
            val settings = DemoSettings()
            setContent {
                AppTheme(settings = settings) { ComponentPage(component = DemoComponent.Badge, onOpenCatalogue = {}) }
            }
            onNodeWithTag(NOTE).assertDoesNotExist()

            settings.density = PantrixDensity.Compact
            waitForIdle()
            onNodeWithTag(NOTE).assertTextContains("Yoğunluk: Sıkı (×0,85)")
            onNodeWithTag(NOTE).assertTextContains("varsayılan yoğunluk (Rahat)", substring = true)

            settings.language = DemoLanguage.English
            settings.density = PantrixDensity.Spacious
            waitForIdle()
            onNodeWithTag(NOTE).assertTextContains("Density: Spacious (×1.15)")
            onNodeWithTag(NOTE).assertTextContains("the default density (Comfortable)", substring = true)

            settings.density = PantrixDensity.Comfortable
            waitForIdle()
            onNodeWithTag(NOTE).assertDoesNotExist()
        }

    /** Oran iki ondalıkla yazılır, dilin ondalık işaretiyle; yuvarlanır, kesilmez. */
    @Test
    fun a_ratio_is_written_with_two_decimals_and_the_language_s_mark() {
        assertEquals("0,85", densityRatio(scale = 0.85f, decimal = ","))
        assertEquals("1.15", densityRatio(scale = 1.15f, decimal = "."))
        assertEquals("1.00", densityRatio(scale = 1f, decimal = "."))
        assertEquals("1,05", densityRatio(scale = 1.049999f, decimal = ","))
    }

    private companion object {
        const val WIDTH = 1200
        const val HEIGHT = 900
        const val NOTE = "Alert_density"
    }
}

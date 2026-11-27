package com.pantrixui.android.demo

import android.os.Build
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.demo.shell.DemoSettings
import com.pantrixui.android.demo.shell.SettingsPage
import com.pantrixui.android.demo.theme.AppTheme
import com.pantrixui.android.demo.theme.LocalDemoFindings
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.diagnostics.PantrixCheck
import com.pantrixui.android.foundation.diagnostics.PantrixFinding
import com.pantrixui.android.foundation.diagnostics.PantrixFindings
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * "Ayarlar"daki "Bu cihaz" kartı Android'in sürümünü ve pencerenin sınıflarını temadan okur: bileşenlerin düzenlerini
 * seçen pencere odur (`PantrixTheme.window`). Uygulamanın kendi ayrı bir pencere bilgisi yoktur.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SettingsPageTest {
    @Test
    fun the_device_card_names_the_android_version_and_the_window_it_is_drawn_in() =
        runSizedComposeUiTest(width = WIDTH, height = HEIGHT) {
            setContent { AppTheme { SettingsPage(modifier = Modifier.verticalScroll(rememberScrollState())) } }
            onNodeWithText("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})").performScrollTo()
                .assertExists()
            onNodeWithText("Pencere genişliği: Expanded").assertExists()
        }

    /** Temaya başka bir pencere verilince kart onu yazar: cihazın değil temanın penceresini. */
    @Test
    fun the_device_card_names_the_window_the_theme_is_given() =
        runSizedComposeUiTest(width = WIDTH, height = HEIGHT) {
            setContent {
                AppTheme {
                    PantrixTheme(window = PantrixWindow(DpSize(PHONE_WIDTH.dp, PHONE_HEIGHT.dp))) {
                        SettingsPage(modifier = Modifier.verticalScroll(rememberScrollState()))
                    }
                }
            }
            onNodeWithText("Pencere genişliği: Compact").performScrollTo().assertExists()
            onNodeWithText("Pencere genişliği: Expanded").assertDoesNotExist()
        }

    /** Tanılama "Ayarlar"dan kapatılınca bulunanlar unutulur: inspector'da eski bir sayı kalmaz. */
    @Test
    fun turned_off_the_diagnostics_forget_what_they_found() =
        runSizedComposeUiTest(width = WIDTH, height = HEIGHT) {
            val settings = DemoSettings()
            lateinit var findings: PantrixFindings
            setContent {
                AppTheme(settings = settings) {
                    findings = LocalDemoFindings.current
                    SettingsPage(modifier = Modifier.verticalScroll(rememberScrollState()))
                }
            }
            findings.report(PantrixFinding(PantrixCheck.MissingName, "IconButton", null, null, "A blank name."))
            onNodeWithTag("SwitchButton_diagnostics").performScrollTo().performClick()
            waitForIdle()
            assertEquals(false, settings.diagnostics)
            assertEquals(emptyList(), findings.all)
        }

    private companion object {
        const val WIDTH = 900
        const val HEIGHT = 1400
        const val PHONE_WIDTH = 360
        const val PHONE_HEIGHT = 800
    }
}

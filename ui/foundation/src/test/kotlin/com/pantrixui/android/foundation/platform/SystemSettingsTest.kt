package com.pantrixui.android.foundation.platform

import android.content.ContentResolver
import android.net.Uri
import android.provider.Settings
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/** What the user turns on in Android's accessibility settings while the app runs is followed, and not read once. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SystemSettingsTest {
    @Test
    fun a_setting_changed_while_the_app_runs_is_followed() = runComposeUiTest {
        lateinit var resolver: ContentResolver
        var told = Triple(false, false, false)
        setContent {
            resolver = LocalContext.current.contentResolver
            told = Triple(systemReduceMotion(), systemIsInHighContrast(), systemDifferentiatesWithoutColor())
        }
        waitForIdle()
        assertEquals(Triple(false, false, false), told)
        Settings.Global.putFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        tell(resolver, Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE))
        assertEquals(Triple(true, false, false), told, "reduced motion")
        Settings.Secure.putInt(resolver, "high_text_contrast_enabled", 1)
        tell(resolver, Settings.Secure.getUriFor("high_text_contrast_enabled"))
        Settings.Secure.putInt(resolver, "accessibility_display_daltonizer_enabled", 1)
        tell(resolver, Settings.Secure.getUriFor("accessibility_display_daltonizer_enabled"))
        assertEquals(Triple(true, true, true), told, "all three")
        Settings.Global.putFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        tell(resolver, Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE))
        assertEquals(Triple(false, true, true), told, "motion again")
    }

    /** Tells the observers of [setting] that it changed, as Android's own provider does. */
    private fun ComposeUiTest.tell(
        resolver: ContentResolver,
        setting: Uri
    ) {
        runOnUiThread { resolver.notifyChange(setting, null) }
        waitForIdle()
    }
}

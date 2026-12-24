package com.pantrixui.android.demo.shell

import android.content.Context
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.core.app.ApplicationProvider
import com.pantrixui.android.demo.catalog.DemoLanguage
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Ayarların uygulama yeniden açılınca kaldığı yerden sürmesi: kayıttan başlar, değişince yazılırlar. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class KeptSettingsTest {
    @Test
    fun the_settings_begin_as_they_were_kept_and_a_change_is_kept() = runComposeUiTest {
        val store = MemoryStore("theme=Dark;rightToLeft=true")
        lateinit var settings: DemoSettings
        setContent { settings = rememberDemoSettings(store) }
        waitForIdle()
        assertEquals(ThemeMode.Dark, settings.theme)
        assertEquals(true, settings.rightToLeft)
        assertEquals(emptyList(), store.written, "nothing has changed, and nothing is written")

        settings.theme = ThemeMode.Light
        waitForIdle()
        assertEquals(1, store.written.size)
        assertTrue("theme=Light" in store.written.single() && "rightToLeft=true" in store.written.single())
    }

    /** Bir yer verilmeyen uygulama, bir testteki gibi, hiçbir yerden okumaz: ayarlar ilk günkü gibidir. */
    @Test
    fun settings_given_no_store_begin_as_the_app_does() = runComposeUiTest {
        lateinit var settings: DemoSettings
        setContent { settings = rememberDemoSettings(store = null) }
        waitForIdle()
        assertEquals(ThemeMode.System, settings.theme)
        assertEquals(false, settings.rightToLeft)
    }

    /** Uygulamanın dosyasına yazılan kayıt, etkinlik yeniden kurulunca oradan okunur. */
    @Test
    fun the_app_s_own_file_keeps_the_record() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertNull(SharedPreferencesSettings(context).read(), "nothing was ever written")
        val record = DemoSettings(theme = ThemeMode.Dark).record(DemoLanguage.English)
        SharedPreferencesSettings(context).write(record)
        assertEquals(record, SharedPreferencesSettings(context).read())
    }

    private class MemoryStore(private val record: String?) : DemoSettingsStore {
        val written = mutableListOf<String>()

        override fun read(): String? = record

        override fun write(record: String) {
            written += record
        }
    }
}

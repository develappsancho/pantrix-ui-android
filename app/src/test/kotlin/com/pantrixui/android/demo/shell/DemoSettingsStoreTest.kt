package com.pantrixui.android.demo.shell

import com.pantrixui.android.demo.catalog.DemoLanguage
import com.pantrixui.android.demo.theme.TypographyStyle
import com.pantrixui.android.foundation.token.density.PantrixDensity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/** Ayarların kaydı: uygulama kapanınca duran satır, ve okunamayan bir satırın yerine ne açıldığı. */
class DemoSettingsStoreTest {
    @Test
    fun a_record_is_read_back_as_the_settings_it_was_made_of() {
        val settings = DemoSettings(
            language = DemoLanguage.Turkish,
            theme = ThemeMode.Dark,
            typography = TypographyStyle.POPPINS,
            density = PantrixDensity.Spacious,
            rightToLeft = true,
            ownSnackbarColors = true,
            diagnostics = false
        )
        val record = settings.record(SYSTEM)
        assertEquals(
            "language=Turkish;theme=Dark;typography=POPPINS;density=Spacious;" +
                "rightToLeft=true;ownSnackbarColors=true;diagnostics=false",
            record
        )
        assertSame(settings, demoSettingsOf(record, SYSTEM))
    }

    /** Dilini değiştirmemiş birinin kaydı dil taşımaz: cihazın dili değişince uygulamanınki de değişir. */
    @Test
    fun the_device_s_own_language_is_not_kept() {
        val record = DemoSettings(language = SYSTEM, theme = ThemeMode.Light).record(SYSTEM)
        assertFalse("language" in record, record)
        assertEquals(DemoLanguage.Turkish, demoSettingsOf(record, DemoLanguage.Turkish).language)
        assertEquals(ThemeMode.Light, demoSettingsOf(record, DemoLanguage.Turkish).theme)
    }

    /** Hiç kayıt yoksa, ya da kayıt başka bir şeyse, uygulama ilk günkü gibi açılır. */
    @Test
    fun what_cannot_be_read_opens_as_the_app_does() {
        listOf(null, "", "none", ";;=;", "theme", "theme=;density=Huge;diagnostics=maybe").forEach { record ->
            assertSame(DemoSettings(language = SYSTEM), demoSettingsOf(record, SYSTEM))
        }
    }

    /** Okunamayan bir değer yalnızca kendi ayarını bırakır; bilinmeyen bir ad kimseyi etkilemez. */
    @Test
    fun a_value_that_cannot_be_read_leaves_the_others() {
        val read = demoSettingsOf("theme=Sepia;density=Compact;later=1;rightToLeft=true", SYSTEM)
        assertSame(DemoSettings(language = SYSTEM, density = PantrixDensity.Compact, rightToLeft = true), read)
    }

    private fun assertSame(
        expected: DemoSettings,
        actual: DemoSettings
    ) {
        assertEquals(expected.language, actual.language)
        assertEquals(expected.theme, actual.theme)
        assertEquals(expected.typography, actual.typography)
        assertEquals(expected.density, actual.density)
        assertEquals(expected.rightToLeft, actual.rightToLeft)
        assertEquals(expected.ownSnackbarColors, actual.ownSnackbarColors)
        assertEquals(expected.diagnostics, actual.diagnostics)
    }

    private companion object {
        /** Cihazın dili. Ayarların kendi başına kurulunca aldığı dil değil. */
        val SYSTEM = DemoLanguage.English
    }
}

package com.pantrixui.android.demo.shell

import androidx.compose.runtime.saveable.SaverScope
import com.pantrixui.android.demo.catalog.DemoLanguage
import com.pantrixui.android.demo.theme.TypographyStyle
import com.pantrixui.android.foundation.token.density.PantrixDensity
import kotlin.test.Test
import kotlin.test.assertEquals

/** Uygulamanın ayarları ekran dönünce saklanır ve geri okunur: her biri kendi değeriyle. */
class DemoSettingsTest {
    @Test
    fun the_settings_start_as_the_system_and_the_library_have_them() {
        val settings = DemoSettings()
        // Kendi başına kurulan ayarlar Türkçedir, sayfaların yazıldığı dil; uygulama cihazın dilinde açılır.
        assertEquals(DemoLanguage.Turkish, settings.language)
        assertEquals(ThemeMode.System, settings.theme)
        assertEquals(TypographyStyle.NONE, settings.typography)
        assertEquals(PantrixDensity.Comfortable, settings.density)
        assertEquals(false, settings.rightToLeft)
        assertEquals(false, settings.ownSnackbarColors)
        // Tanılama açık başlar.
        assertEquals(true, settings.diagnostics)
    }

    @Test
    fun settings_saved_are_read_back_as_they_were() {
        val settings = DemoSettings(
            language = DemoLanguage.English,
            theme = ThemeMode.Dark,
            typography = TypographyStyle.POPPINS,
            density = PantrixDensity.Spacious,
            rightToLeft = true,
            ownSnackbarColors = true,
            diagnostics = false
        )
        val read = roundTrip(settings)
        assertEquals(DemoLanguage.English, read.language)
        assertEquals(ThemeMode.Dark, read.theme)
        assertEquals(TypographyStyle.POPPINS, read.typography)
        assertEquals(PantrixDensity.Spacious, read.density)
        assertEquals(true, read.rightToLeft)
        assertEquals(true, read.ownSnackbarColors)
        assertEquals(false, read.diagnostics)
    }

    /** İki anahtar yan yana saklanır: biri ötekinin yerine okunmaz. */
    @Test
    fun the_two_switches_are_not_read_back_as_each_other() {
        assertEquals(false, roundTrip(DemoSettings(rightToLeft = true)).ownSnackbarColors)
        assertEquals(false, roundTrip(DemoSettings(ownSnackbarColors = true)).rightToLeft)
        assertEquals(ThemeMode.Light, roundTrip(DemoSettings(theme = ThemeMode.Light)).theme)
        assertEquals(PantrixDensity.Compact, roundTrip(DemoSettings(density = PantrixDensity.Compact)).density)
        val jakarta = roundTrip(DemoSettings(typography = TypographyStyle.PLUS_JAKARTA_SANS))
        assertEquals(TypographyStyle.PLUS_JAKARTA_SANS, jakarta.typography)
        // Dil öteki ayarlardan sonra saklanır ve hiçbirini yerinden oynatmaz.
        val english = roundTrip(DemoSettings(language = DemoLanguage.English))
        assertEquals(DemoLanguage.English, english.language)
        assertEquals(ThemeMode.System, english.theme)
        assertEquals(false, english.ownSnackbarColors)
        assertEquals(DemoLanguage.Turkish, roundTrip(DemoSettings(ownSnackbarColors = true)).language)
    }

    /** Her seçeneğin iki dilde de bir adı vardır ve bir dilde iki seçenek aynı adı taşımaz. */
    @Test
    fun every_choice_has_a_name_to_show_in_both_languages() {
        val choices = listOf(
            ThemeMode.entries.map { it.title },
            TypographyStyle.entries.map { it.title },
            PantrixDensity.entries.map { it.title }
        )
        choices.forEach { titles ->
            DemoLanguage.entries.forEach { language ->
                val names = titles.map { it[language] }
                assertEquals(true, names.all { it.isNotBlank() }, names.toString())
                assertEquals(names.size, names.toSet().size, names.toString())
            }
        }
        // Bir dilin adı kendi dilinde yazar.
        assertEquals(listOf("Türkçe", "English"), DemoLanguage.entries.map { it.title })
    }

    private fun roundTrip(settings: DemoSettings): DemoSettings {
        val saved = with(DemoSettings.Saver) { SaverScope { true }.save(settings) }
        return checkNotNull(DemoSettings.Saver.restore(checkNotNull(saved)))
    }
}

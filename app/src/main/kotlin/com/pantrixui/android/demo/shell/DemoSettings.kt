package com.pantrixui.android.demo.shell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import com.pantrixui.android.demo.catalog.Bilingual
import com.pantrixui.android.demo.catalog.DemoLanguage
import com.pantrixui.android.demo.theme.TypographyStyle
import com.pantrixui.android.foundation.token.density.PantrixDensity
import kotlinx.coroutines.flow.drop

/** Uygulamanın teması: sistemin açık ya da koyu modunu izler, ya da ondan bağımsız olarak biridir. */
enum class ThemeMode(val title: Bilingual) {
    System(title = Bilingual(tr = "Sistem", en = "System")),
    Light(title = Bilingual(tr = "Açık", en = "Light")),
    Dark(title = Bilingual(tr = "Koyu", en = "Dark"))
}

/**
 * Uygulamanın ayarları: dili, ve bir bileşene farklı bir temada, yazı tipinde, yoğunlukta ve yazı yönünde bakmak
 * için görünüşü. Hepsi uygulamanın tamamına uygulanır ([com.pantrixui.android.demo.theme.AppTheme]): bir ayar
 * değiştirilir, sonra istenen sayfa açılıp öyle görülür.
 *
 * Üst bar'daki düğmeler ve "Ayarlar" sayfası aynı nesneyi değiştirir. Ekran dönünce kaybolmaz ([Saver]); etkinlik
 * onlara bir yer verdiyse uygulama kapanınca da kaybolmaz ([DemoSettingsStore]).
 */
@Stable
class DemoSettings(
    language: DemoLanguage = DemoLanguage.Turkish,
    theme: ThemeMode = ThemeMode.System,
    typography: TypographyStyle = TypographyStyle.NONE,
    density: PantrixDensity = PantrixDensity.Comfortable,
    rightToLeft: Boolean = false,
    ownSnackbarColors: Boolean = false,
    diagnostics: Boolean = true
) {
    /**
     * Uygulamanın dili. Uygulama cihazın dilinde açılır ([rememberDemoSettings]); kendi başına kurulan ayarlarda
     * Türkçedir, sayfaların yazıldığı dil.
     */
    var language: DemoLanguage by mutableStateOf(language)

    /** Açık, koyu, ya da sistemin seçtiği. */
    var theme: ThemeMode by mutableStateOf(theme)

    /** Yazı ölçeğinin yazı tipi. */
    var typography: TypographyStyle by mutableStateOf(typography)

    /** Bileşenlerin içindeki ve aralarındaki boşluğun ölçeği. */
    var density: PantrixDensity by mutableStateOf(density)

    /** Yazı yönü sağdan sola mı: Arapça ya da İbranice bir arayüzde olduğu gibi. */
    var rightToLeft: Boolean by mutableStateOf(rightToLeft)

    /** Snackbar'lar tonlarının değil uygulamanın kendi renginde mi çizilsin: "Snackbar" sayfasındaki anahtar. */
    var ownSnackbarColors: Boolean by mutableStateOf(ownSnackbarColors)

    /**
     * Temanın tanılaması açık mı: bulduğu, uygulamanın üstündeki inspector'da ve günlükte görünür. Açık başlar;
     * "Ayarlar"dan kapatılır.
     */
    var diagnostics: Boolean by mutableStateOf(diagnostics)

    companion object {
        /** Ayarları, her birinin sırası ve değeriyle saklar. */
        val Saver: Saver<DemoSettings, Any> = listSaver(
            save = {
                val places = listOf(it.theme.ordinal, it.typography.ordinal, it.density.ordinal)
                places + listOf(it.rightToLeft, it.ownSnackbarColors, it.language.ordinal, it.diagnostics)
            },
            restore = { saved ->
                DemoSettings(
                    theme = ThemeMode.entries[saved[0] as Int],
                    typography = TypographyStyle.entries[saved[1] as Int],
                    density = PantrixDensity.entries[saved[2] as Int],
                    rightToLeft = saved[3] as Boolean,
                    ownSnackbarColors = saved[4] as Boolean,
                    language = DemoLanguage.entries[saved[5] as Int],
                    diagnostics = saved[6] as Boolean
                )
            }
        )
    }
}

/**
 * Uygulamanın ayarları, ekran dönünce de aynı kalan. Dil cihazın dilinden başlar: Türkçe ya da İngilizce.
 *
 * [store] verilirse ayarlar oradaki kayıttan başlar ve her değişiklik oraya yazılır: uygulama bir daha açılınca son
 * bırakıldığı gibidir. Dönen bir ekranda geçerli olan saklanan durumdur; ikisi aynıdır.
 */
@Composable
fun rememberDemoSettings(store: DemoSettingsStore?): DemoSettings {
    val system = DemoLanguage.ofSystem()
    val settings = rememberSaveable(saver = DemoSettings.Saver) { demoSettingsOf(store?.read(), system) }
    if (store != null) {
        LaunchedEffect(settings, store, system) {
            // İlk değer kayıttan okunandır: yalnızca değişen yazılır.
            snapshotFlow { settings.record(system) }.drop(1).collect(store::write)
        }
    }
    return settings
}

/**
 * Uygulamanın ayarları, içindeki her ekrana: üst bar'daki düğmeler ve "Ayarlar" sayfası onları buradan okur ve
 * değiştirir. Uygulamanın dışında, bir testte tek başına çizilen bir sayfada varsayılan ayarlardır.
 */
val LocalDemoSettings = staticCompositionLocalOf { DemoSettings() }

/** Uygulamanın teması şu an koyu mu: ayar "Sistem"deyken sistemin modu, değilken ayarın kendisi. */
val LocalDemoDarkTheme = staticCompositionLocalOf { false }

/** Yazı tipinin "Ayarlar"da ve menüde yazan adı. */
val TypographyStyle.title: Bilingual
    get() = when (this) {
        TypographyStyle.NONE -> Bilingual(tr = "Varsayılan", en = "Default")
        TypographyStyle.PLUS_JAKARTA_SANS -> Bilingual(tr = "Plus Jakarta Sans", en = "Plus Jakarta Sans")
        TypographyStyle.POPPINS -> Bilingual(tr = "Poppins", en = "Poppins")
    }

/** Yoğunluğun "Ayarlar"da yazan adı. */
val PantrixDensity.title: Bilingual
    get() = when (this) {
        PantrixDensity.Compact -> Bilingual(tr = "Sıkı", en = "Compact")
        PantrixDensity.Comfortable -> Bilingual(tr = "Rahat", en = "Comfortable")
        PantrixDensity.Spacious -> Bilingual(tr = "Ferah", en = "Spacious")
    }

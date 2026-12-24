package com.pantrixui.android.demo.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.demo.catalog.LocalDemoLanguage
import com.pantrixui.android.demo.shell.DemoSettings
import com.pantrixui.android.demo.shell.LocalDemoDarkTheme
import com.pantrixui.android.demo.shell.LocalDemoSettings
import com.pantrixui.android.demo.shell.ThemeMode
import com.pantrixui.android.foundation.diagnostics.PantrixDiagnostics
import com.pantrixui.android.foundation.diagnostics.PantrixFindings
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.typography.PantrixTypeface
import com.pantrixui.android.foundation.token.typography.PantrixTypography
import com.pantrixui.android.foundation.token.typography.rememberPantrixTypography

/**
 * Uygulamada kullanılacak tipografi kaynağını belirler.
 */
enum class TypographyStyle {
    /** Pantrix'in kendi tipografisi, [rememberPantrixTypography] (varsayılan). */
    NONE,

    /** PlusJakartaSans tabanlı tipografi. */
    PLUS_JAKARTA_SANS,

    /** Poppins tabanlı tipografi. */
    POPPINS
}

/** Seçimin yazı tipi: kütüphanenin kendisi ya da uygulamanın kendi dosyalarından biri. */
val TypographyStyle.typeface: PantrixTypeface
    get() = when (this) {
        TypographyStyle.NONE -> PantrixTypeface.Default
        TypographyStyle.PLUS_JAKARTA_SANS -> PlusJakartaSans
        TypographyStyle.POPPINS -> Poppins
    }

/**
 * Uygulamanın ana teması: [settings]'teki tema, yazı tipi, yoğunluk ve yazı yönüyle [PantrixTheme].
 *
 * Renkler Pantrix'in açık ve koyu setlerinden gelir. Ayar "Sistem"deyken sistemin açık ya da koyu modunu izler;
 * "Açık" ya da "Koyu" seçildiğinde sistem ne derse desin o temadır.
 *
 * Dil ayarlardan gelir ([DemoSettings.language]): uygulamanın kendi metinleri o dilde yazar ([LocalDemoLanguage]),
 * bileşenlerin kendiliğinden söyledikleri de ("Kapat", "Yükleniyor") cihazın dili ne olursa olsun ona uyar.
 *
 * Yazı yönünü tema dilden çıkarır ve içindeki her şeye kendisi verir: dışarıdan verilen bir `LocalLayoutDirection`'ı
 * ezer. Bu yüzden "sağdan sola" ayarı yönü değil dili değiştirir: metinleri seçili dilde kalan, yönü sağdan sola bir
 * dil ([rightToLeft]).
 *
 * Tanılama açıkken ([DemoSettings.diagnostics]) temanın bulduğu, uygulamanın bulgularında toplanır ve günlüğe de
 * yazılır ([LocalDemoFindings]): üstteki inspector onları gösterir.
 *
 * Ayarlar birer state'tir: biri değiştiğinde tema yeniden kurulur ve uygulamanın tamamı yeni temayla çizilir.
 * Ayarları, dili ve temanın koyu olup olmadığını içindeki her ekrana da verir ([LocalDemoSettings],
 * [LocalDemoLanguage], [LocalDemoDarkTheme]).
 */
@Composable
fun AppTheme(
    settings: DemoSettings = remember { DemoSettings() },
    content: @Composable () -> Unit
) {
    val dark = when (settings.theme) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    val locale = settings.language.locale
    val findings = remember { PantrixFindings(then = PantrixDiagnostics.Log) }
    // Tanılama kapanınca bulunanlar da unutulur: inspector'da eski bir sayı kalmaz. Yeniden açılınca süren her bulgu
    // yine bildirilir.
    LaunchedEffect(settings.diagnostics) { if (!settings.diagnostics) findings.clear() }
    CompositionLocalProvider(
        LocalDemoSettings provides settings,
        LocalDemoLanguage provides settings.language,
        LocalDemoDarkTheme provides dark,
        LocalDemoFindings provides findings
    ) {
        PantrixTheme(
            darkTheme = dark,
            typography = defaultTypography(settings.typography),
            density = settings.density,
            locale = if (settings.rightToLeft) locale.rightToLeft() else locale,
            diagnostics = if (settings.diagnostics) findings else PantrixDiagnostics.Off,
            content = content
        )
    }
}

/** Uygulamanın tanılamasının bulguları: tanılama açıkken temanın bulduğu. Uygulamanın dışında, boş bir liste. */
val LocalDemoFindings = staticCompositionLocalOf { PantrixFindings() }

/**
 * Aynı dil, sağdan sola yönle: gerçek bir dil değildir, "Ayarlar"daki anahtarın dilidir. Bileşenlerin aynalanmış
 * hâline bakmak için uygulamanın metinlerini Arapçaya çevirmek gerekmez.
 */
private fun PantrixLocale.rightToLeft() = PantrixLocale(
    languageTag = languageTag,
    layoutDirection = LayoutDirection.Rtl
)

/**
 * [style] seçiminin tipografisi: Pantrix'in ölçeği, seçilen yazı tipiyle, kodu [JetBrainsMono] ile. Seçim bir
 * state'tir; değiştiğinde tema yeni tipografiyle kurulur.
 */
@Composable
fun defaultTypography(style: TypographyStyle = TypographyStyle.NONE): PantrixTypography =
    rememberPantrixTypography(style.typeface, codeTypeface = JetBrainsMono)

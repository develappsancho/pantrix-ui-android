package com.pantrixui.android.demo.shell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.overlay.menu.PantrixMenu
import com.pantrixui.android.components.overlay.menu.PantrixMenuItem
import com.pantrixui.android.components.overlay.popover.PopoverAlignment
import com.pantrixui.android.components.overlay.tooltip.PantrixTooltip
import com.pantrixui.android.demo.catalog.DemoLanguage
import com.pantrixui.android.demo.catalog.here
import com.pantrixui.android.demo.catalog.said
import com.pantrixui.android.demo.theme.TypographyStyle
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.TestScope

/**
 * Bir sayfanın bar'ının sonundaki, görünüşü değiştiren düğmeler: dil, tema ve görünüş. Her sayfa onları
 * [com.pantrixui.android.components.container.page.PantrixPageScaffold]'un `trailing`'inde, eylemlerinden sonra
 * gösterir.
 *
 * Bir sayfadan ötekine geçilirken, Android'in geri hareketi parmakla tutulurken de, iki sayfa birlikte durur ve bu
 * düğmeler ikisinin bar'ında da vardır. Bu yüzden durdukları sayfanın adıyla bulunurlar, [page]'in [TestScope]'unda:
 * `overview.Button_language`, `badge.IconButton_theme`. Sayfaların kendileri adsızdır: bir ad, içlerindeki her
 * etiketin önüne geçerdi.
 *
 * @param page durdukları sayfanın dilden bağımsız anahtarı: `overview`, `badge`.
 */
@Composable
internal fun DemoBarButtons(page: String) {
    TestScope(page) {
        LanguageButton()
        ThemeButton()
        AppearanceMenu()
    }
}

/**
 * Uygulamanın dilini değiştiren düğme: üstünde basılınca geçilecek dilin kısaltması yazar, Türkçedeyken "EN",
 * İngilizcedeyken "TR". Ekran okuyucuya ve basılı tutulunca ne yapacağını o dilde söyler. Aynı ayar "Ayarlar"da da
 * vardır.
 */
@Composable
private fun LanguageButton() {
    val settings = LocalDemoSettings.current
    val other = if (settings.language == DemoLanguage.Turkish) DemoLanguage.English else DemoLanguage.Turkish
    val label = said(tr = "İngilizceye geç", en = "Switch to Turkish")
    PantrixTooltip(text = label) {
        PantrixButton(
            text = if (other == DemoLanguage.English) "EN" else "TR",
            onClick = { settings.language = other },
            variant = ButtonVariant.Text,
            size = ButtonSize.Small,
            contentDescription = label,
            tagKey = "language"
        )
    }
}

/**
 * Temayı açıktan koyuya, koyudan açığa çeviren düğme: ikonu basılınca geçilecek temayı gösterir. Basıldıktan sonra
 * tema sistemi izlemez; "Ayarlar"da yeniden "Sistem" seçilebilir.
 */
@Composable
private fun ThemeButton() {
    val settings = LocalDemoSettings.current
    val dark = LocalDemoDarkTheme.current
    val label = if (dark) {
        said(tr = "Açık temaya geç", en = "Switch to the light theme")
    } else {
        said(tr = "Koyu temaya geç", en = "Switch to the dark theme")
    }
    PantrixTooltip(text = label) {
        PantrixIconButton(
            imageVector = if (dark) DemoIcons.Sun else DemoIcons.Moon,
            contentDescription = label,
            onClick = { settings.theme = if (dark) ThemeMode.Light else ThemeMode.Dark },
            tagKey = "theme"
        )
    }
}

/**
 * Yazı tipini ve yazı yönünü değiştiren menü: bir bileşene başka bir yazı tipiyle ya da sağdan sola bakmak için
 * sayfadan ayrılmak gerekmez. Seçili yazı tipinin yanında bir onay işareti durur. Hepsi ve fazlası "Ayarlar"da da
 * vardır.
 */
@Composable
private fun AppearanceMenu() {
    val settings = LocalDemoSettings.current
    var open by remember { mutableStateOf(false) }
    val label = said(tr = "Yazı tipi ve yön", en = "Typeface and direction")
    PantrixMenu(
        visible = open,
        onDismissRequest = { open = false },
        anchor = {
            PantrixTooltip(text = label) {
                PantrixIconButton(
                    imageVector = DemoIcons.Type,
                    contentDescription = label,
                    onClick = { open = true },
                    tagKey = "appearance"
                )
            }
        },
        alignment = PopoverAlignment.End,
        tagKey = "appearance"
    ) {
        TypographyStyle.entries.forEach { style ->
            PantrixMenuItem(
                text = style.title.here,
                onClick = { settings.typography = style },
                icon = if (settings.typography == style) PantrixIcons.Check else null,
                tagKey = "font_${style.name}"
            )
        }
        PantrixHorizontalDivider()
        PantrixMenuItem(
            text = if (settings.rightToLeft) {
                said(tr = "Soldan sağa yaz", en = "Write left to right")
            } else {
                said(tr = "Sağdan sola yaz", en = "Write right to left")
            },
            onClick = { settings.rightToLeft = !settings.rightToLeft },
            tagKey = "direction"
        )
    }
}

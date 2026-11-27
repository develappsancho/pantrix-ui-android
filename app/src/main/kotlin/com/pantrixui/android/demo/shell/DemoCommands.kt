package com.pantrixui.android.demo.shell

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import com.pantrixui.android.components.overlay.commandpalette.PantrixCommand
import com.pantrixui.android.components.overlay.commandpalette.PantrixCommandPalette
import com.pantrixui.android.demo.catalog.DemoLanguage
import com.pantrixui.android.demo.catalog.here
import com.pantrixui.android.demo.catalog.said
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.navigation.DemoRoute
import com.pantrixui.android.demo.navigation.DemoSection
import com.pantrixui.android.foundation.keyboard.PantrixShortcut
import com.pantrixui.android.foundation.keyboard.onShortcut
import com.pantrixui.android.foundation.keyboard.shortcutRoot

/**
 * Uygulamanın kökü: bağlı bir klavyede Ctrl+K her sayfada uygulamanın komut paletini açar ([onOpen]). Kök, içinde
 * hiçbir şey odakta değilken odağı tutar (`shortcutRoot`): uygulama yeni açılmışken de, bir alandan odak kalkmışken
 * de kısayol duyulur.
 */
internal fun Modifier.demoCommandRoot(onOpen: () -> Unit): Modifier =
    shortcutRoot().onShortcut(OPEN_PALETTE, onTrigger = onOpen)

/**
 * Uygulamanın kendi komut paleti: bütün sayfaları bölümleriyle listeler, temayı ve dili değiştirir.
 *
 * @param visible palet açık mı.
 * @param onClose paleti kapatır.
 * @param settings temanın ve dilin değiştirildiği ayarlar.
 * @param onOpen bir bileşenin sayfasını açar.
 * @param onGo bir bölüme gider.
 */
@Composable
internal fun DemoCommandPalette(
    visible: Boolean,
    onClose: () -> Unit,
    settings: DemoSettings,
    onOpen: (DemoComponent) -> Unit,
    onGo: (DemoRoute) -> Unit
) {
    val dark = LocalDemoDarkTheme.current
    PantrixCommandPalette(
        visible = visible,
        onDismissRequest = onClose,
        commands = demoCommands(settings, dark),
        onRun = { command ->
            onClose()
            run(command.key, settings, dark, onOpen, onGo)
        },
        tagKey = "demo"
    )
}

/** Paletin komutları: bölümler, uygulamanın ayarları ve her bileşenin sayfası, bölümünün başlığı altında. */
@Composable
private fun demoCommands(
    settings: DemoSettings,
    dark: Boolean
): List<PantrixCommand> {
    val sections = said(tr = "Bölümler", en = "Sections")
    val appearance = said(tr = "Görünüş", en = "Appearance")
    val theme = if (dark) {
        said(tr = "Açık temaya geç", en = "Switch to the light theme")
    } else {
        said(tr = "Koyu temaya geç", en = "Switch to the dark theme")
    }
    val other = if (settings.language == DemoLanguage.Turkish) DemoLanguage.English else DemoLanguage.Turkish
    val places = listOf(
        PantrixCommand(key = OVERVIEW, label = DemoSection.Overview.title.here, group = sections),
        PantrixCommand(key = CATALOGUE, label = DemoSection.Components.title.here, group = sections),
        PantrixCommand(key = SETTINGS, label = DemoSection.Settings.title.here, group = sections),
        PantrixCommand(
            key = THEME,
            label = theme,
            group = appearance,
            keywords = listOf("tema", "theme", "koyu", "dark", "açık", "light")
        ),
        PantrixCommand(
            key = LANGUAGE,
            label = other.title,
            group = appearance,
            keywords = listOf("dil", "language")
        )
    )
    val pages = DemoComponent.entries.map { component ->
        PantrixCommand(key = component.key, label = component.title.here, group = component.category.title.here)
    }
    return places + pages
}

/** Komutun yaptığı: bir yere gitmek, bir ayarı değiştirmek ya da bir sayfayı açmak. */
private fun run(
    key: String,
    settings: DemoSettings,
    dark: Boolean,
    onOpen: (DemoComponent) -> Unit,
    onGo: (DemoRoute) -> Unit
) {
    when (key) {
        OVERVIEW -> {
            onGo(DemoRoute.Overview)
        }

        CATALOGUE -> {
            onGo(DemoRoute.Components)
        }

        SETTINGS -> {
            onGo(DemoRoute.Settings)
        }

        THEME -> {
            settings.theme = if (dark) ThemeMode.Light else ThemeMode.Dark
        }

        LANGUAGE -> {
            settings.language = if (settings.language == DemoLanguage.Turkish) {
                DemoLanguage.English
            } else {
                DemoLanguage.Turkish
            }
        }

        else -> {
            DemoComponent.entries.firstOrNull { it.key == key }?.let(onOpen)
        }
    }
}

private val OPEN_PALETTE = PantrixShortcut(Key.K, ctrl = true)

private const val OVERVIEW = "go-overview"
private const val CATALOGUE = "go-components"
private const val SETTINGS = "go-settings"
private const val THEME = "switch-theme"
private const val LANGUAGE = "switch-language"

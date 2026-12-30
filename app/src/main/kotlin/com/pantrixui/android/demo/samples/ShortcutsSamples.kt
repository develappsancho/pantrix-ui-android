package com.pantrixui.android.demo.samples

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.keycaps.PantrixKeycaps
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.keyboard.PantrixShortcut
import com.pantrixui.android.foundation.keyboard.onShortcut
import com.pantrixui.android.foundation.keyboard.shortcutRoot
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Klavye kısayolları: bir tuş ve onunla basılı tutulanlar. Bir tablete ya da telefona takılan bir klavyeden çalışan
 * komutlar içindir: `Ctrl+S`, `Ctrl+Shift+F`.
 *
 * - **Kısayol.** `PantrixShortcut(Key.S, ctrl = true)` tuşu ve basılı tutulanları söyler; `written()` onu yazıldığı
 *   gibi verir (`Ctrl+Alt+Shift+K`), `keys()` tuş tuş. Meta tuşu Android'in kendi kısayollarınındır: bir kısayol onu
 *   tutmaz, Meta ile basılan tuş bir kısayolu çalıştırmaz.
 * - **Dinlemek.** `Modifier.onShortcut(shortcut) { … }` odak o öğede ya da içindeyken kısayolu dinler, içindeki
 *   kontrolden önce: odaktaki bir alan, çalıştırdığı kısayolun harfini yazmaz.
 * - **Bir karakter.** `PantrixShortcut('?')` bir tuşu değil, yazılan karakteri dinler: "?" İngilizce klavyede Shift ve
 *   /, Türkçe klavyede Shift ve *'dır. Odaktaki kontrolden sonra duyulur: bir alana yazılan "?" alanındır.
 * - **Odağın kökü.** `Modifier.shortcutRoot()` içinde hiçbir şey odakta değilken odağı kendisi tutar: bir ekranın
 *   kısayolları, bir alana basılmadan da duyulur.
 * - **Kendi tuşunu karşılayan alan.** `isPressedBy(event)` bir tuş olayının kısayolu basıp basmadığını söyler: bir
 *   alan bir tuşu `onPreviewKeyEvent` ile kendisi karşılar.
 */
@DemoPage(
    DemoComponent.Shortcuts,
    api = [
        "PantrixShortcut",
        "Modifier.onShortcut",
        "Modifier.shortcutRoot"
    ]
)
internal object ShortcutsDemo

/**
 * İki kısayol: kutu `onShortcut` ile kaydetme kısayolunu ve yazılan "?" karakterini dinler, `shortcutRoot` ile de
 * içinde bir alan odakta değilken odağı kendisi tutar. Bir kısayola bas: sayı artar, yardım açılır ya da kapanır. Alana
 * yazarken kaydetme yine duyulur, alandan önce; "?" ise alana yazılır. Telefona ya da tablete bir klavye takılıysa
 * çalışır; emülatörde bilgisayarın klavyesi de olur.
 */
@DemoExample(DemoComponent.Shortcuts, "Bir ekranın kısayolu", uses = ["SAVE", "HELP"])
@Composable
internal fun ShortcutsOnAScreen() {
    var saved by remember { mutableIntStateOf(0) }
    var help by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .widthIn(max = 400.dp)
            .border(1.dp, PantrixTheme.colors.divider, PantrixTheme.shapes.md)
            .shortcutRoot()
            .onShortcut(SAVE) { saved++ }
            .onShortcut(HELP) { help = !help }
            .padding(PantrixTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixText(text = "Kaydet")
            PantrixKeycaps(shortcut = SAVE, tagKey = "save")
            PantrixText(text = "Yardım")
            PantrixKeycaps(shortcut = HELP, tagKey = "help")
        }
        PantrixTextField(
            state = rememberTextFieldState(),
            modifier = Modifier.fillMaxWidth(),
            label = "Not",
            tagKey = "shortcut_note"
        )
        PantrixText(
            text = "Kaydedildi: $saved kez",
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary,
            tagKey = "saved_count"
        )
        PantrixText(
            text = if (help) "Yardım açık" else "Yardım kapalı",
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary,
            tagKey = "help_state"
        )
    }
}

/**
 * Bir kısayolun yazılışı. `written()` onu tek bir yazı olarak, `keys()` tuş tuş verir: bir menünün satırına, bir
 * ipucuna ya da tuşları ayrı ayrı çizen `PantrixKeycaps`'e. Basılı tutulanlar hep aynı sırayla gelir, kısayol hangi
 * sırayla kurulmuş olursa olsun: Ctrl, Alt, Shift, en sonda tuş.
 */
@DemoExample(DemoComponent.Shortcuts, "Kısayolun yazılışı", uses = ["SEARCH", "SAVE", "FIND"])
@Composable
internal fun ShortcutsWritten() {
    listOf(SAVE, FIND, SEARCH).forEach { shortcut ->
        PantrixText(
            text = "${shortcut.written()} · ${shortcut.keys().joinToString(" ")}",
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary
        )
    }
}

/**
 * Alanın kendi karşıladığı bir tuş. Alan Ctrl+F'yi kendisi dinler (`onPreviewKeyEvent`) ve olayı kısayola sorar
 * (`isPressedBy`): alana yazarken bu tuşa basılınca alan "f" yazmaz, yalnızca sayı artar. Bir ekranın bütün
 * kısayolları için `onShortcut` yeter; bu, tuşu yalnızca odaktayken karşılayan bir alan içindir.
 */
@DemoExample(DemoComponent.Shortcuts, "Alanın kendi tuşu", uses = ["FIND"])
@Composable
internal fun ShortcutsInAField() {
    var found by remember { mutableIntStateOf(0) }
    Column(
        modifier = Modifier.widthIn(max = 400.dp),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixText(text = "Aramak için ${FIND.written()}")
        PantrixTextField(
            state = rememberTextFieldState(),
            modifier = Modifier
                .fillMaxWidth()
                .onPreviewKeyEvent { event -> FIND.isPressedBy(event).also { if (it) found++ } },
            label = "Metin",
            tagKey = "find_text"
        )
        PantrixText(
            text = "Arandı: $found kez",
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary,
            tagKey = "found_count"
        )
    }
}

/** Kaydetme kısayolu: Ctrl ile S. */
private val SAVE = PantrixShortcut(Key.S, ctrl = true)

/** Yardımın kısayolu: hangi tuş yazarsa yazsın "?". */
private val HELP = PantrixShortcut('?')

/** Arama kısayolu: Ctrl, Shift ve F; Shift önce yazılmış, yine Ctrl'den sonra gelir. */
private val SEARCH = PantrixShortcut(Key.F, shift = true, ctrl = true)

/** Bulma kısayolu: Ctrl ile F. */
private val FIND = PantrixShortcut(Key.F, ctrl = true)

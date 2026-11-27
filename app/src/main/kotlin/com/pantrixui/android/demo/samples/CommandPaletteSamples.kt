package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.overlay.commandpalette.CommandPaletteColors
import com.pantrixui.android.components.overlay.commandpalette.CommandPaletteStyle
import com.pantrixui.android.components.overlay.commandpalette.PantrixCommand
import com.pantrixui.android.components.overlay.commandpalette.PantrixCommandPalette
import com.pantrixui.android.components.overlay.commandpalette.commandShortcuts
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.keyboard.PantrixShortcut
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.shape.ShapeRole

/**
 * Uygulamanın bütün komutları tek bir yerde, adlarıyla bulunur ve çalıştırılır: bir düğmenin ya da bir klavyenin
 * Ctrl+K'sının açtığı panel. Bu demo'da da bir klavye bağlıyken her sayfada Ctrl+K bütün sayfaları listeleyen bir
 * palet açar.
 *
 * - **Modal bir panel.** Bir dialog gibi: arkasında bir scrim, odak içinde; geri, Esc ve scrim'e dokunmak kapatmak
 *   ister. Gösterilip gösterilmediği ekranın durumudur (`visible`, `onDismissRequest`); palet kendini kapatmaz.
 *   `onRun`, komut işini yapmadan önce paletin kapatıldığı yerdir.
 * - **Üstte durur.** Pencerenin üst kısmında, ortada: yazdıkça liste altında kısalır ve uzar, alan yerinde kalır.
 *   Telefonda kenar payları kadar geniştir ve klavyenin üstünde biter.
 * - **Komutlar.** Bir `PantrixCommand`'ın `key`'i her dilde aynıdır; `label` okunan adı, `group` altında durduğu
 *   başlığı, `icon` önündeki ikonu, `shortcut` sonundaki kısayolu, `keywords` onu bulduran başka sözleri,
 *   `supportingText` etiketin altındaki ikinci satırı verir.
 * - **Arama.** Yazılan her söz etiket, grup, anahtar sözcükler ya da ikinci satırda aranır; büyük küçük harf
 *   temanın diline göre karşılaştırılır (Türkçede İ ile i, I ile ı). Grupların sırası korunur, her grubun içinde
 *   baştan ve bir sözün başından eşleşenler öne geçer; bulunan harfler kalın yazılır.
 * - **Klavye.** Alan odağı tutar; aşağı ve yukarı ok çalıştırılabilen komutlar arasında gider ve uçlarda durur, Page
 *   Down ve Page Up bir sayfa atlar, fare üstünden geçtiği satırı vurgular. Enter, klavyenin eylemi ve satıra basmak
 *   komutu çalıştırır. Her açılışta alan boştur ve vurgu ilk çalıştırılabilen komuttadır.
 * - **Devre dışı.** `enabled = false` olan komut listededir, soluk yazılır; oklar onu atlar ve çalışmaz.
 * - **Kısayollar.** `PantrixShortcut` bir tuşu ve onunla basılan Ctrl, Shift ve Alt'ı tutar. Satırın sonunda bir
 *   klavyede yazıldığı gibi yazılır: Ctrl+Shift+K. `Modifier.onShortcut` bir kısayolu, `Modifier.commandShortcuts`
 *   listedeki her komutun kısayolunu bağlar; pencerenin kökündeki `Modifier.shortcutRoot` hiçbir şey odakta değilken
 *   de kısayolların duyulmasını sağlar.
 * - **Ekran okuyucu.** Palet açılınca temanın komut listesi adıyla duyurulur. Vurgulanan satır seçilidir, gruplar
 *   başlıktır, kısayol satırın durumu olarak okunur; yazdıkça kaç komut kaldığı söylenir.
 * - **Ölçüler.** Panel bir dialog'unkidir, en çok 560dp genişliğinde; satırlar bir liste satırının 48dp'sidir.
 */
@DemoPage(
    DemoComponent.CommandPalette,
    api = [
        "PantrixCommandPalette",
        "PantrixCommand",
        "CommandPaletteStyle",
        "CommandPaletteColors",
        "Modifier.commandShortcuts",
        "PantrixShortcut",
        "Modifier.onShortcut",
        "Modifier.shortcutRoot"
    ]
)
internal object CommandPaletteDemo

/**
 * Bir dosya düzenleyicisinin komutları, gruplarıyla. Düğmeyle açılır; yazdıkça liste daralır, oklarla gezilir, Enter
 * vurgulanan komutu çalıştırır ve palet kapanır. "Sil" şu an çalıştırılamaz: listededir ama oklar onu atlar.
 * "Görünüm"ü "tema" ya da "karanlık" yazarak da bulursun: anahtar sözcükleri bunlardır. İki komutun etiketinin altında
 * ne yaptığını söyleyen ikinci bir satır var (`supportingText`); arama onu da okur: "adres" yaz.
 */
@DemoExample(DemoComponent.CommandPalette, "Gruplar, kısayollar ve anahtar sözcükler")
@Composable
internal fun CommandPaletteCommands() {
    var open by rememberSaveable { mutableStateOf(false) }
    var ran by rememberSaveable { mutableStateOf<String?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
        PantrixButton(text = "Komut paletini aç", onClick = { open = true }, tagKey = "open_editor")
        PantrixText(
            text = "Son çalıştırılan: ${ran ?: "yok"}",
            color = PantrixTheme.colors.textSecondary,
            tagKey = "ran_editor"
        )
    }
    PantrixCommandPalette(
        visible = open,
        onDismissRequest = { open = false },
        commands = EDITOR_COMMANDS,
        onRun = { command ->
            open = false
            ran = command.label
        },
        tagKey = "editor"
    )
}

/**
 * Komutların kendi kısayolları: aynı liste hem paletin gösterdiği hem klavyenin çalıştırdığıdır. Bir klavye bağlıyken
 * alana yazarken Ctrl+B "Kalın"ı, Ctrl+I "İtalik"i çalıştırır; harf alana yazılmaz. Odak bu kartın içindeyken
 * duyulurlar: bütün pencere için kökte durmaları gerekir.
 */
@DemoExample(DemoComponent.CommandPalette, "Komutların kendi kısayolları")
@Composable
internal fun CommandPaletteShortcuts() {
    var open by rememberSaveable { mutableStateOf(false) }
    var ran by rememberSaveable { mutableStateOf<String?>(null) }
    val note = rememberTextFieldState()
    val run = { command: PantrixCommand -> ran = command.label }
    Column(
        modifier = Modifier.fillMaxWidth().commandShortcuts(TEXT_COMMANDS, onRun = run),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        PantrixTextField(
            state = note,
            modifier = Modifier.fillMaxWidth(),
            label = "Not",
            placeholder = "Buraya yaz, sonra Ctrl+B",
            tagKey = "note"
        )
        PantrixButton(
            text = "Biçim komutları",
            onClick = { open = true },
            variant = ButtonVariant.Outline,
            tagKey = "open_text"
        )
        PantrixText(
            text = "Son çalıştırılan: ${ran ?: "yok"}",
            color = PantrixTheme.colors.textSecondary,
            tagKey = "ran_text"
        )
    }
    PantrixCommandPalette(
        visible = open,
        onDismissRequest = { open = false },
        commands = TEXT_COMMANDS,
        onRun = { command ->
            open = false
            run(command)
        },
        tagKey = "text"
    )
}

/**
 * Paletin kendi sözleri ve kendi renkleri: alanın yer tutucusu ve hiçbir şey eşleşmediğinde yazılan söz çağıranın,
 * vurgulanan satır uygulamanın kendi morunda. "zzz" yazınca boş listenin sözü görünür.
 */
@DemoExample(DemoComponent.CommandPalette, "Kendi sözleri ve kendi renkleri")
@Composable
internal fun CommandPaletteOwnWords() {
    var open by rememberSaveable { mutableStateOf(false) }
    val own = ownColors()
    PantrixButton(text = "Bir yere git", onClick = { open = true }, variant = ButtonVariant.Outline, tagKey = "open_go")
    PantrixCommandPalette(
        visible = open,
        onDismissRequest = { open = false },
        commands = PLACES,
        onRun = { open = false },
        placeholder = "Bir sayfanın adını yaz…",
        emptyText = "Bu adla bir sayfa yok",
        colors = CommandPaletteColors(highlightedContainer = own.container, highlightedContent = own.onContainer),
        tagKey = "go"
    )
}

/**
 * Kendi stiliyle: `CommandPaletteStyle` paletin genişliğini, köşesini ve satırlarını değiştirir. Burada palet en çok
 * 420dp genişlikte, köşeleri orta yuvarlak ve satırları 40dp yüksekliğindedir; verilmeyen her alan temanın stilinden
 * gelir.
 */
@DemoExample(DemoComponent.CommandPalette, "Kendi stiliyle")
@Composable
internal fun CommandPaletteOwnStyle() {
    var open by rememberSaveable { mutableStateOf(false) }
    PantrixButton(text = "Dar paleti aç", onClick = { open = true }, tagKey = "open_narrow")
    PantrixCommandPalette(
        visible = open,
        onDismissRequest = { open = false },
        commands = EDITOR_COMMANDS,
        onRun = { open = false },
        style = CommandPaletteStyle(maxWidth = 420.dp, shape = ShapeRole.Medium, itemHeight = 40.dp, iconGap = 12.dp),
        tagKey = "narrow"
    )
}

private val EDITOR_COMMANDS = listOf(
    PantrixCommand(
        key = "new",
        label = "Yeni dosya",
        group = "Dosya",
        icon = PantrixIcons.Plus,
        shortcut = PantrixShortcut(Key.N, ctrl = true)
    ),
    PantrixCommand(
        key = "open",
        label = "Dosya aç",
        group = "Dosya",
        icon = PantrixIcons.Folder,
        shortcut = PantrixShortcut(Key.O, ctrl = true)
    ),
    PantrixCommand(
        key = "rename",
        label = "Yeniden adlandır",
        group = "Dosya",
        shortcut = PantrixShortcut(Key.R, ctrl = true, shift = true)
    ),
    PantrixCommand(key = "delete", label = "Sil", group = "Dosya", enabled = false),
    PantrixCommand(
        key = "copy",
        label = "Bağlantıyı kopyala",
        group = "Dosya",
        icon = PantrixIcons.Copy,
        keywords = listOf("link", "paylaş"),
        supportingText = "Dosyayı görebilenler için bir adres"
    ),
    PantrixCommand(
        key = "zoom_in",
        label = "Yakınlaştır",
        group = "Görünüm",
        icon = PantrixIcons.ZoomIn,
        shortcut = PantrixShortcut(Key.Equals, ctrl = true)
    ),
    PantrixCommand(
        key = "zoom_out",
        label = "Uzaklaştır",
        group = "Görünüm",
        icon = PantrixIcons.ZoomOut,
        shortcut = PantrixShortcut(Key.Minus, ctrl = true)
    ),
    PantrixCommand(
        key = "appearance",
        label = "Görünüm ayarları",
        group = "Görünüm",
        icon = PantrixIcons.Eye,
        keywords = listOf("tema", "karanlık", "açık"),
        supportingText = "Tema, yazı boyutu, satır aralığı"
    ),
    PantrixCommand(
        key = "search",
        label = "Dosyalarda ara",
        icon = PantrixIcons.Search,
        shortcut = PantrixShortcut(Key.F, ctrl = true, shift = true)
    )
)

private val TEXT_COMMANDS = listOf(
    PantrixCommand(
        key = "bold",
        label = "Kalın",
        group = "Biçim",
        shortcut = PantrixShortcut(Key.B, ctrl = true)
    ),
    PantrixCommand(
        key = "italic",
        label = "İtalik",
        group = "Biçim",
        shortcut = PantrixShortcut(Key.I, ctrl = true)
    ),
    PantrixCommand(
        key = "clear",
        label = "Biçimi temizle",
        group = "Biçim",
        shortcut = PantrixShortcut(Key.Backslash, ctrl = true)
    )
)

private val PLACES = listOf(
    PantrixCommand(key = "home", label = "Ana sayfa", icon = PantrixIcons.Inbox),
    PantrixCommand(key = "profile", label = "Profil", icon = PantrixIcons.Person),
    PantrixCommand(key = "favourites", label = "Favoriler", icon = PantrixIcons.Star),
    PantrixCommand(key = "calendar", label = "Takvim", icon = PantrixIcons.Calendar)
)

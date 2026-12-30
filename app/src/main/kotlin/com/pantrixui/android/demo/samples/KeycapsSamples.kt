package com.pantrixui.android.demo.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.keycaps.KeycapSizeStyle
import com.pantrixui.android.components.elements.keycaps.KeycapsColors
import com.pantrixui.android.components.elements.keycaps.KeycapsSize
import com.pantrixui.android.components.elements.keycaps.KeycapsStyle
import com.pantrixui.android.components.elements.keycaps.PantrixKeycaps
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.keyboard.PantrixShortcut
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.style.toShape

/**
 * Bir klavye kısayolunun tuşları, her biri kendi kapağında: bir menünün, bir kısayol listesinin ya da bir ipucunun
 * kısayolu yazdığı gibi. Kısayol bir `PantrixShortcut`'tır; bir tabletin ya da bir telefonun klavyesi takılıyken
 * çalışan kısayollar böyle gösterilir.
 *
 * - **Tuşların sırası.** Değiştiriciler basıldıkları sırayla, tuştan önce gelir: `Ctrl` `Alt` `Shift` `F`. Sıra ve
 *   adlar kısayolun `keys()`'indendir.
 * - **Bir karakter.** `PantrixShortcut('?')` bir tuş değil, bir karakterdir: kapağında kendisi yazar.
 * - **Boşluk.** Tuşların adları her dilde üstlerinde yazandır; üstünde adı olmayan boşluk tuşu temanın dilinde yazılır:
 *   "Space", "Boşluk".
 * - **Ekran okuyucu.** Kısayol bir kez, yazıldığı gibi okunur (`written()`): "Ctrl+K". Kapaklar basılmaz ve Tab'ın
 *   durağı değildir.
 * - **İki boyut.** `KeycapsSize.Medium` bir satırın sonu için (footnote), `KeycapsSize.Small` bir alanın ya da bir
 *   başlatıcının sonu için (caption).
 * - **Cümlenin içinde.** Kapakların ilk taban çizgisi tuşlarınındır: `Modifier.alignByBaseline()` ile hizalanan bir
 *   satırda yanındaki yazıyla aynı çizgide durur.
 * - **Renk ve stil.** `KeycapsColors` ile verilen renk kullanılır, verilmeyen temanınki kalır: dolgu `background`,
 *   kenar `border`, tuş `textSecondary`. `KeycapsStyle` köşeyi, kenarı, kapaklar arasını ve her boyutun ölçüsünü
 *   değiştirir.
 * - **Otomasyon.** `tagKey` ile kapaklar `Keycaps_<tagKey>` olur; anahtar verilmezse etiketlenmez.
 */
@DemoPage(
    DemoComponent.Keycaps,
    api = ["PantrixKeycaps", "KeycapsSize", "KeycapsColors", "KeycapsStyle", "KeycapSizeStyle"]
)
internal object KeycapsDemo

/** Komutların listesi: adı solda, kısayolu sağda kapaklarda. */
@DemoExample(DemoComponent.Keycaps, "Bir komutun kısayolu")
@Composable
internal fun KeycapsCommands() {
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        COMMANDS.forEach { command ->
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                PantrixText(text = command.name, modifier = Modifier.weight(1f))
                PantrixKeycaps(shortcut = command.shortcut, tagKey = command.key)
            }
        }
    }
}

/**
 * Değiştiriciler, kısayol hangi sırayla yazılmış olursa olsun, basıldıkları sırayla çizilir: önce `Ctrl`, sonra `Alt`,
 * sonra `Shift`, en sonda tuş. Kapakların sözleri `keys()`'ten gelir; altındaki satır `written()`'ın yazdığıdır, ekran
 * okuyucunun okuduğu da odur.
 */
@DemoExample(DemoComponent.Keycaps, "Tuşların sırası ve yazılışı", uses = ["FORMAT"])
@Composable
internal fun KeycapsOrder() {
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixKeycaps(shortcut = FORMAT, tagKey = "format_order")
        PantrixText(
            text = "${FORMAT.keys().joinToString(" · ")}  →  ${FORMAT.written()}",
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary
        )
    }
}

/**
 * Küçük kapaklar bir cümlenin içinde: üç parça da `alignByBaseline` ile aynı taban çizgisinde durur. Uzun bir paragraf
 * kırılırken kapakları yanına almaz; kısa bir ipucu içindir.
 */
@DemoExample(DemoComponent.Keycaps, "Bir cümlenin içinde")
@Composable
internal fun KeycapsInASentence() {
    Row {
        PantrixText(text = "Ya da bu ekranın herhangi bir yerinde ", modifier = Modifier.alignByBaseline())
        PantrixKeycaps(
            shortcut = PASTE,
            modifier = Modifier.alignByBaseline(),
            size = KeycapsSize.Small,
            tagKey = "paste"
        )
        PantrixText(text = " tuşlarına bas.", modifier = Modifier.alignByBaseline())
    }
}

/**
 * Kendi renkleri ve ölçüleriyle: bilgi dolgusunun üstünde, dolgusuz ve kenarı yazının renginde kapaklar; kapaklar
 * arasında daha az yer, daha geniş kapaklar.
 */
@DemoExample(DemoComponent.Keycaps, "Kendi renkleri ve ölçüleri")
@Composable
internal fun KeycapsOwnLook() {
    val info = PantrixTheme.colors.info
    Row(
        modifier = Modifier
            .clip(ShapeRole.Medium.toShape())
            .background(info.container)
            .padding(PantrixTheme.spacing.md),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixText(text = "Biçimlendir", color = info.onContainer)
        PantrixKeycaps(
            shortcut = FORMAT,
            style = KeycapsStyle(gap = 2.dp, medium = KeycapSizeStyle(minWidth = 28.dp)),
            colors = KeycapsColors(
                container = Color.Transparent,
                border = info.onContainer,
                content = info.onContainer
            ),
            tagKey = "own"
        )
    }
}

/** Bir komut: otomasyon anahtarı, adı ve kısayolu. */
private class Command(
    val key: String,
    val name: String,
    val shortcut: PantrixShortcut
)

/** Bir komut listesinin komutları. */
private val COMMANDS = listOf(
    Command("palette", "Palet", PantrixShortcut(Key.K, ctrl = true)),
    Command("save", "Kaydet", PantrixShortcut(Key.S, ctrl = true)),
    Command("copy", "Kopyala", PantrixShortcut(Key.C, ctrl = true, shift = true)),
    Command("format", "Biçimlendir", PantrixShortcut(Key.F, ctrl = true, shift = true, alt = true)),
    Command("send", "Gönder", PantrixShortcut(Key.Enter, ctrl = true)),
    Command("pause", "Duraklat", PantrixShortcut(Key.Spacebar)),
    Command("help", "Yardım", PantrixShortcut('?'))
)

/** Ctrl'ün, Alt'ın, Shift'in ve F'nin kısayolu: değiştiricileri kısayolun sırasından başka bir sırayla yazılmış. */
private val FORMAT = PantrixShortcut(Key.F, shift = true, alt = true, ctrl = true)

/** Yapıştırmanın kısayolu. */
private val PASTE = PantrixShortcut(Key.V, ctrl = true)

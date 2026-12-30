package com.pantrixui.android.demo.samples

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.pointer.pointerInput
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.data.codeblock.PantrixCodeBlock
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.foundation.files.PantrixFile
import com.pantrixui.android.foundation.files.rememberFileSaver
import com.pantrixui.android.foundation.platform.ClipboardTraits
import com.pantrixui.android.foundation.platform.LocalClipboardTraits
import com.pantrixui.android.foundation.platform.LocalShareSheet
import com.pantrixui.android.foundation.platform.PantrixClipboard
import com.pantrixui.android.foundation.platform.ShareResult
import com.pantrixui.android.foundation.platform.ShareSheet
import com.pantrixui.android.foundation.platform.currentClipboardTraits
import com.pantrixui.android.foundation.platform.onPaste
import com.pantrixui.android.foundation.platform.rememberPantrixClipboard
import com.pantrixui.android.foundation.platform.rememberShareSheet
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.launch

/**
 * Pano, düz metin için. Compose'un panosu bir `ClipEntry` alır ve verir; `PantrixClipboard` bir metni tek bir
 * çağrıyla koyar, oraya varıp varmadığını söyler ve panodaki metni okur.
 *
 * - **Kopyalamak.** `rememberPantrixClipboard()` panoyu verir; `copyText(text, label)` metni koyar ve vardıysa `true`
 *   döner. `label`, Android'in panodaki kaydının adıdır.
 * - **Okumak.** `readText()` panodaki düz metni verir, yoksa `null`. Android 12 ve sonrası, uygulama panoyu okuyunca
 *   bunu ekranın altında kısa bir bildirimle söyler.
 * - **Yapıştırmayı duymak.** `Modifier.onPaste` odak düğümün içindeyken bir klavyenin Ctrl+V'sini duyar, içteki bir
 *   metin alanı yapıştırmayı kendisi almadıkça.
 * - **Panonun huyu.** `ClipboardTraits` panonun nasıl olduğunu söyler: yazılabilir mi (`writable`), okunabilir mi
 *   (`readable`), sistem kopyalananı kendisi gösteriyor mu (`announcedBySystem`). Android 13 ve sonrası kopyalananı
 *   kendisi gösterir ve uygulamadan bir daha söylememesini ister.
 * - **Bir testte.** `LocalClipboardTraits` panonun huyunu verir: bir test ya da önizleme başka bir huy verir,
 *   örneğin hiç yazılamayan bir pano.
 * - **Başka bir uygulamaya göndermek.** `rememberShareSheet()` Android'in paylaşım seçicisini verir
 *   (`Intent.ACTION_SEND`). Seçici okuyucunun neyi seçtiğini uygulamaya söylemez: `share(text, title)` açıldığını
 *   `ShareResult.Started` ile, açılamadığını `ShareResult.Failed` ile söyler. `LocalShareSheet` bir test ya da
 *   önizlemede başka bir sayfa, ya da hiçbirini verir; sayfa yoksa `rememberShareSheet()` `null` döner ve ekran
 *   kopyalamayı önerir.
 * - **Bir dosya göndermek.** `share(files, text, title)` resimleri ve dosyaları (`PantrixFile`) yanlarında bir metinle
 *   gönderir. `takesFiles` sayfanın dosya alıp almadığını söyler: Android'in seçicisi alır, bir fonksiyondan yapılan
 *   sayfa almaz.
 */
@DemoPage(
    DemoComponent.Clipboard,
    api = [
        "PantrixClipboard",
        "rememberPantrixClipboard",
        "ClipboardTraits",
        "currentClipboardTraits",
        "LocalClipboardTraits",
        "Modifier.onPaste",
        "ShareSheet",
        "rememberShareSheet",
        "ShareResult",
        "LocalShareSheet"
    ]
)
internal object ClipboardDemo

/**
 * Bir metni kopyalamak. Düğme IBAN'ı panoya koyar ve sonucu kartın "Son olay" satırına yazar. Sistem kopyalananı
 * kendisi gösteriyorsa (Android 13 ve sonrası) uygulama bir şey söylemez: başarıyı ikinci kez duyurmak gürültüdür.
 * Üstteki satır bu cihazın panosunu anlatır (`currentClipboardTraits()`).
 */
@DemoExample(DemoComponent.Clipboard, "Bir metni kopyalamak", uses = ["IBAN"])
@Composable
internal fun ClipboardCopyText() {
    val report = LocalExampleEvents.current
    val scope = rememberCoroutineScope()
    val clipboard: PantrixClipboard = rememberPantrixClipboard()
    val traits = currentClipboardTraits()
    PantrixText(
        text = "Yazılabilir: ${if (traits.writable) "evet" else "hayır"} · " +
            "sistem duyuruyor: ${if (traits.announcedBySystem) "evet" else "hayır"}",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary
    )
    PantrixButton(
        text = "IBAN'ı kopyala",
        onClick = {
            scope.launch {
                val copied = clipboard.copyText(IBAN, label = "IBAN")
                if (!copied || !clipboard.traits.announcedBySystem) {
                    report(if (copied) "IBAN kopyalandı" else "IBAN kopyalanamadı")
                }
            }
        },
        variant = ButtonVariant.Outline,
        tagKey = "copy_iban"
    )
}

/**
 * Panodan yapıştırmak. Düğme panodaki metni okur (`readText()`): üstteki örnekte kopyalanan IBAN'ı bulur. Alttaki
 * kart bir yapıştırmayı duyar (`Modifier.onPaste`): bir klavye bağlıyken karta bas, sonra Ctrl+V'ye. İkisi de
 * okuduğunu kartın "Son olay" satırına yazar.
 */
@DemoExample(DemoComponent.Clipboard, "Panodan yapıştırmak")
@Composable
internal fun ClipboardPaste() {
    val report = LocalExampleEvents.current
    val scope = rememberCoroutineScope()
    val clipboard = rememberPantrixClipboard()
    val zone = remember { FocusRequester() }
    var pasted by remember { mutableStateOf<String?>(null) }
    PantrixText(
        text = "Okunabilir: ${if (clipboard.traits.readable) "evet" else "hayır"}",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary
    )
    PantrixButton(
        text = "Panodakini oku",
        onClick = {
            scope.launch {
                val text = clipboard.readText()
                report(if (text == null) "Panoda metin yok" else "Panoda: ${text.take(SHOWN)}")
            }
        },
        variant = ButtonVariant.Outline,
        enabled = clipboard.traits.readable,
        tagKey = "read_clipboard"
    )
    var focused by remember { mutableStateOf(false) }
    PantrixCard(
        modifier = Modifier
            .onPaste { text ->
                pasted = text
                report("Yapıştırıldı: ${text.take(SHOWN)}")
            }
            .focusRequester(zone)
            .onFocusChanged { focused = it.isFocused }
            // Dokunulan ekranda basılabilen bir kart odak almaz; bu kart her zaman alır, bir dokunuş da onu verir.
            .focusable()
            .pointerInput(zone) { detectTapGestures { zone.requestFocus() } },
        variant = CardVariant.Outlined,
        tagKey = "paste_zone"
    ) {
        PantrixText(
            text = pasted?.let { "Yapıştırılan: ${it.take(SHOWN)}" } ?: if (focused) "Şimdi Ctrl+V" else "Bas, sonra Ctrl+V"
        )
    }
}

/**
 * Yazılamayan bir pano: içteki bölüm `LocalClipboardTraits`'e `ClipboardTraits(writable = false)` verdi, bir testin
 * panosu olmayan bir cihazı göstermesi gibi. Kod bloğunun kopyalama düğmesine bas: düğme bir başarı göstermez, blok
 * kopyalayamadığını `onCopy(false)` ile söyler ve örnek onu kartın "Son olay" satırına yazar.
 */
@DemoExample(DemoComponent.Clipboard, "Yazılamayan bir pano")
@Composable
internal fun ClipboardNotWritable() {
    val report = LocalExampleEvents.current
    CompositionLocalProvider(LocalClipboardTraits provides ClipboardTraits(writable = false)) {
        PantrixCodeBlock(
            code = "./gradlew :app:installDebug",
            language = "Shell",
            onCopy = { copied -> report(if (copied) "Kopyalandı" else "Kopyalanamadı") },
            tagKey = "no_board"
        )
    }
}

/**
 * Başka bir uygulamaya göndermek: düğme bağlantıyı Android'in paylaşım seçicisine verir, sonucu kartın "Son olay"
 * satırına yazar. Seçici ne seçildiğini söylemez: "açıldı" der, "gönderildi" demez. Anahtarı aç: içteki bölüm
 * `LocalShareSheet`'e hiçbirini vermez, ve düğme bağlantıyı kopyalar.
 */
@DemoExample(DemoComponent.Clipboard, "Başka bir uygulamaya göndermek", uses = ["ShareOrCopy", "LINK"])
@Composable
internal fun ClipboardShare() {
    var none by remember { mutableStateOf(false) }
    PantrixSwitchButton(
        checked = none,
        onCheckedChange = { none = it },
        label = "Paylaşım sayfası olmasaydı",
        tagKey = "no_sheet"
    )
    if (none) {
        CompositionLocalProvider(LocalShareSheet provides null) { ShareOrCopy() }
    } else {
        ShareOrCopy()
    }
}

/**
 * Bir dosyayı yanında bir metinle göndermek: uygulamanın kendi yaptığı küçük bir tablo, bir `PantrixFile` olarak.
 * Dosyayı seçilen uygulamaya kütüphanenin kendi sağlayıcısı ödünç verir: uygulamanın manifestine bir şey yazması
 * gerekmez. Dosya almayan bir sayfada (`takesFiles`) düğme dosyayı kaydeder (`rememberFileSaver`).
 */
@DemoExample(DemoComponent.Clipboard, "Bir dosya göndermek", uses = ["ORDER"])
@Composable
internal fun ClipboardShareFile() {
    val report = LocalExampleEvents.current
    val sheet = rememberShareSheet()
    val saver = rememberFileSaver()
    val file = remember { PantrixFile(name = "siparis-4821.csv", bytes = ORDER.encodeToByteArray()) }
    if (sheet != null && sheet.takesFiles) {
        PantrixButton(
            text = "Siparişi gönder",
            onClick = {
                sheet.share(files = listOf(file), text = "Sipariş 4821 ekte.", title = "Sipariş 4821") { result ->
                    report("Dosya: $result")
                }
            },
            tagKey = "send_file"
        )
    } else {
        PantrixButton(
            text = "Siparişi kaydet",
            onClick = { saver.save(file) { result -> report("Dosya: $result") } },
            variant = ButtonVariant.Outline,
            tagKey = "save_file"
        )
    }
}

/** Bağlantıyı paylaşım sayfasına veren, ya da sayfa olmayan yerde kopyalayan düğme. */
@Composable
private fun ShareOrCopy() {
    val report = LocalExampleEvents.current
    val sheet: ShareSheet? = rememberShareSheet()
    val clipboard = rememberPantrixClipboard()
    val scope = rememberCoroutineScope()
    if (sheet != null) {
        PantrixButton(
            text = "Başka bir uygulamayla gönder",
            onClick = {
                sheet.share(LINK, title = "Sipariş 4821") { result ->
                    report(
                        when (result) {
                            ShareResult.Shared -> "Gönderildi"
                            ShareResult.Cancelled -> "Sayfa kapatıldı"
                            ShareResult.Started -> "Paylaşım sayfası açıldı"
                            ShareResult.Failed -> "Sayfa gösterilemedi"
                        }
                    )
                }
            },
            tagKey = "send_link"
        )
    } else {
        PantrixButton(
            text = "Bağlantıyı kopyala",
            onClick = { scope.launch { report(if (clipboard.copyText(LINK)) "Kopyalandı" else "Kopyalanamadı") } },
            variant = ButtonVariant.Outline,
            tagKey = "copy_link"
        )
    }
}

/** Gönderilecek bir bağlantı. */
private const val LINK = "https://formatico.pantrixui.com/s/2f9"

/** Gönderilecek bir sipariş, virgülle ayrılmış satırlar olarak. */
private const val ORDER = "Ürün,Adet\nDefter,3\nKalem,12\n"

/** Kopyalanacak bir IBAN. */
private const val IBAN = "TR33 0006 1005 1978 6457 8413 26"

/** Okunan ya da yapıştırılan bir metnin kartta gösterilen ilk harfleri. */
private const val SHOWN = 40

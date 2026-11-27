package com.pantrixui.android.demo.page

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.codeblock.CodeBlockStyle
import com.pantrixui.android.components.data.codeblock.PantrixCodeBlock
import com.pantrixui.android.components.overlay.snackbar.LocalPantrixSnackbars
import com.pantrixui.android.demo.catalog.said
import com.pantrixui.android.foundation.platform.ClipboardTraits
import com.pantrixui.android.foundation.platform.LocalClipboardTraits
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import kotlinx.coroutines.launch

/**
 * Bir kod parçası: kütüphanenin `PantrixCodeBlock`'u, Kotlin'i bu uygulamanın kendi okuyucusuyla ([kotlinTokens])
 * renklendirilmiş. Uzun satır bölünmez, kod yana kayar: bölünen bir satırın girintisi kaybolur ve kod okunmaz olur.
 * Üstündeki düğme kodu panoya kopyalar ve uygulamanın snackbar'ı ile haber verir; sistemin kendisi haber veriyorsa
 * (Android 13 ve üstü) yalnızca kopyalanamadığında.
 *
 * @param framed kendi çerçevesi ve yuvarlak köşeleri olsun mu. Bir örnek kartının içinde çerçeve kartındır.
 * @param tagKey bloğun test anahtarı: kopyalama düğmesi `CodeBlock_<tagKey>.Button_copy` olur.
 */
@Composable
internal fun CodeBlock(
    code: String,
    modifier: Modifier = Modifier,
    framed: Boolean = true,
    tagKey: String? = null
) {
    val snackbars = LocalPantrixSnackbars.current
    // Panonun bu Android'deki huylarını kütüphane söyler: sistem kopyalananı kendisi gösteriyor mu.
    val traits = LocalClipboardTraits.current
    val scope = rememberCoroutineScope()
    val done = said(tr = "Kod panoya kopyalandı", en = "Code copied to the clipboard")
    val failed = said(tr = "Kod panoya kopyalanamadı", en = "The code could not be copied")
    PantrixCodeBlock(
        code = code,
        modifier = modifier.fillMaxWidth(),
        tokens = remember(code) { kotlinTokens(code) },
        onCopy = { copied ->
            // Blok panoya yazma bitince haber verir: sistem yazmayı reddederse cevap "kopyalanamadı"dır. Snackbar
            // olanı söyler, basıldığını değil.
            copyMessage(copied, traits, done, failed)?.let { scope.launch { snackbars?.show(message = it) } }
        },
        style = if (framed) null else UNFRAMED,
        tagKey = tagKey
    )
}

/**
 * Bir kopyalamadan sonra snackbar'ın söylediği; söylenecek bir şey yoksa null. Kural örnek uygulamanındır; panonun
 * bu Android'deki huylarını kütüphane söyler ([ClipboardTraits]).
 *
 * Kopyalanamayan her zaman söylenir. Kopyalanan, sistemin kendisi gösteriyorsa söylenmez.
 */
internal fun copyMessage(
    copied: Boolean,
    traits: ClipboardTraits,
    done: String,
    failed: String
): String? = when {
    !copied -> failed
    traits.announcedBySystem -> null
    else -> done
}

/** Bir örnek kartının içindeki kodun biçimi: köşesi ve kenarı yoktur, ikisi de kartındır. */
private val UNFRAMED = CodeBlockStyle(shape = ShapeSpec.Fixed(RectangleShape), borderWidth = 0.dp)

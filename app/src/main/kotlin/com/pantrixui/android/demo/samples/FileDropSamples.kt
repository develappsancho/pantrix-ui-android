package com.pantrixui.android.demo.samples

import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.filedrop.FileDropColors
import com.pantrixui.android.components.elements.filedrop.FileDropStyle
import com.pantrixui.android.components.elements.filedrop.FileItemStyle
import com.pantrixui.android.components.elements.filedrop.FileRejection
import com.pantrixui.android.components.elements.filedrop.PantrixFileDrop
import com.pantrixui.android.components.elements.filedrop.PantrixFileItem
import com.pantrixui.android.components.elements.filedrop.RejectedFile
import com.pantrixui.android.components.elements.image.PantrixImage
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.files.PantrixFile
import com.pantrixui.android.foundation.files.PantrixFileType
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.shape.ShapeRole
import kotlinx.coroutines.delay

/**
 * Kullanıcının uygulamaya dosya verdiği yer: basınca Android'in seçicisini açan, başka bir uygulamadan üstüne
 * bırakılan dosyaları alan kesik kenarlı bir bölge. Seçmek ve okumak foundation'ın dosya API'siyledir.
 *
 * - **Basmak her zaman çalışır.** Bölgeye basmak (ya da odaktayken Enter veya Boşluk) Android'in belge seçicisini
 *   açar; yalnızca görsel alınıyorsa fotoğraf seçicisini. İkisi de izin istemez.
 * - **Bırakmak da olur.** Bölünmüş ekranda ya da bir tabletin yan yana pencerelerinde, başka bir uygulamadan
 *   sürüklenen dosyalar bölgenin üstüne bırakılır. Sürüklerken bölge birincil rolün rengine döner ve "Eklemek için
 *   bırakın" der. Yazısı önce seçmeyi, sonra bırakmayı söyler: telefonun yolu basmaktır.
 * - **Eleme.** `accept` alınan türleri, `maxSize` en büyük boyutu, `multiple` birden fazla dosyayı belirler. Uymayan
 *   dosyalar nedenleriyle (tür, boyut, sayı) `onRejected`'a gider, gerisi `onFiles`'a; ne söyleneceği uygulamanındır.
 * - **Bölge durum tutmaz.** Alınan dosyaları uygulama tutar ve bölgenin altına `PantrixFileItem` satırları olarak
 *   dizer: ad (uzunsa ortası kısaltılır), dile göre boyut, kaldırma düğmesi, isteğe bağlı ilerleme ve hata.
 * - **Okumak.** `PantrixFile` adını, boyutunu ve türünü taşır; baytlarını `readBytes()` istendiğinde okur. Dosyanın
 *   kendi adresi de oradadır: `uri`.
 * - **Ekran okuyucu.** Bütün bölge tek bir düğmedir. Kaç dosya alındığı ve kaç dosyanın alınmadığı kibarca
 *   duyurulur; `error` ile yardım metni hata olarak okunur.
 * - **Ölçüler.** Bölge 140dp yüksekliğindedir, satırlar 56dp.
 */
@DemoPage(
    DemoComponent.FileDrop,
    api = [
        "PantrixFileDrop",
        "PantrixFileItem",
        "FileDropStyle",
        "FileDropColors",
        "FileItemStyle",
        "RejectedFile",
        "FileRejection",
        "PantrixFile",
        "PantrixFileType",
        "FilePicker",
        "FilePickRequest",
        "rememberFilePicker",
        "Modifier.fileDropTarget"
    ]
)
internal object FileDropDemo

/**
 * Bir formun ekleri: PDF ya da görsel, birden fazla, her biri en çok 10 MB. Alınan her dosya bir satır olur ve
 * gönderiliyormuş gibi dolan bir çubuk alır; kaldırma düğmesi satırı siler. Alınmayanlar nedenleriyle yardım
 * metninde yazılır.
 */
@DemoExample(DemoComponent.FileDrop, "Ekler: türler, boyut ve satırlar")
@Composable
internal fun FileDropAttachments() {
    val attachments = remember { mutableStateListOf<PantrixFile>() }
    val sent = remember { mutableStateMapOf<PantrixFile, Float>() }
    var refused by remember { mutableStateOf(emptyList<RejectedFile>()) }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixFileDrop(
            onFiles = { files ->
                attachments += files
                refused = emptyList()
            },
            accept = listOf(PantrixFileType.Pdf, PantrixFileType.Images),
            multiple = true,
            maxSize = TEN_MEGABYTES,
            onRejected = { refused = it },
            supportingText = if (refused.isEmpty()) "PDF ya da görsel, her biri en çok 10 MB" else reasonOf(refused),
            error = refused.isNotEmpty(),
            tagKey = "attachments"
        )
        attachments.forEach { file ->
            key(file) {
                SendingLater(file, sent)
                PantrixFileItem(
                    name = file.name,
                    size = file.size,
                    onRemove = {
                        attachments -= file
                        sent -= file
                    },
                    progress = sent[file]?.takeIf { it < 1f },
                    tagKey = file.name
                )
            }
        }
    }
}

/**
 * Tek bir görsel, en çok 2 MB: bir profil resmi. Fotoğraf seçicisi açılır. Seçilen resim okunur ve gösterilir; daha
 * büyüğü ya da görsel olmayan bir dosya reddedilir ve nedeni bölgenin altında hata olarak yazılır.
 */
@DemoExample(DemoComponent.FileDrop, "Tek bir görsel ve ret nedeni", uses = ["toImageBitmap"])
@Composable
internal fun FileDropAvatar() {
    var avatar by remember { mutableStateOf<PantrixFile?>(null) }
    var refused by remember { mutableStateOf<RejectedFile?>(null) }
    var picture by remember { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(avatar) {
        // Baytlar ancak istenince okunur: burada, bölgenin işi bittikten sonra.
        picture = avatar?.let { file -> runCatching { file.readBytes().toImageBitmap() }.getOrNull() }
    }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixFileDrop(
            onFiles = { files ->
                avatar = files.single()
                refused = null
            },
            accept = listOf(PantrixFileType.Images),
            maxSize = TWO_MEGABYTES,
            onRejected = { refused = it.first() },
            label = "Profil resmi seçin",
            supportingText = refused?.let { reasonOf(listOf(it)) } ?: "PNG, JPEG ya da WebP, en çok 2 MB",
            error = refused != null,
            tagKey = "avatar"
        )
        picture?.let {
            PantrixImage(bitmap = it, contentDescription = "Seçilen resim", modifier = Modifier.size(PICTURE_SIZE))
        }
        avatar?.let { PantrixFileItem(name = it.name, size = it.size, onRemove = { avatar = null }, tagKey = "avatar") }
    }
}

/**
 * Bölgenin kendi sözleri ve renkleri: üç satırını da çağıran yazar (ilk satırı, altındaki öteki yolu ve bir dosya
 * üstündeyken söylediğini), dolgusu ve kenarı uygulamanın kendi rengidir. Verilmeyen bir söz temanın sözüdür. Anahtar
 * kapalıyken bölge hiçbir şey almaz: basılmaz, üstüne bırakılan alınmaz, soluk çizilir.
 */
@DemoExample(DemoComponent.FileDrop, "Kendi sözleri, renkleri ve devre dışı")
@Composable
internal fun FileDropOwnWords() {
    var open by rememberSaveable { mutableStateOf(true) }
    var taken by remember { mutableIntStateOf(0) }
    val own = ownColors()
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixSwitchButton(checked = open, onCheckedChange = { open = it }, label = "Bölge dosya alıyor", tagKey = "accepting")
        PantrixFileDrop(
            onFiles = { taken += it.size },
            multiple = true,
            label = "Raporlarınızı seçin",
            enabled = open,
            colors = FileDropColors(container = own.container, border = own.color, action = own.color),
            actionLabel = "ya da başka bir uygulamadan buraya bırakın",
            dragOverLabel = "Bırakın, rapora eklensin",
            tagKey = "reports"
        )
        PantrixText(
            text = "Alınan dosya: $taken",
            color = PantrixTheme.colors.textSecondary,
            tagKey = "taken"
        )
    }
}

/**
 * Kendi stiliyle: `FileDropStyle` bırakma alanının yüksekliğini, kesik çizgisini ve köşesini, `FileItemStyle` dosya
 * satırının yüksekliğini ve ilerleme çizgisini verir. Verilmeyen her alan temanın stilinden gelir.
 */
@DemoExample(DemoComponent.FileDrop, "Kendi stiliyle alçak bir alan ve sık satırlar")
@Composable
internal fun FileDropOwnStyle() {
    val files = remember { mutableStateListOf<PantrixFile>() }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
        PantrixFileDrop(
            onFiles = { files += it },
            multiple = true,
            style = FileDropStyle(minHeight = 72.dp, shape = ShapeRole.Large, dashLength = 4.dp, dashGap = 4.dp),
            tagKey = "low"
        )
        files.forEach { file ->
            key(file) {
                PantrixFileItem(
                    name = file.name,
                    size = file.size,
                    onRemove = { files -= file },
                    style = FileItemStyle(minHeight = 40.dp, verticalPadding = 4.dp, progressHeight = 2.dp),
                    tagKey = file.name
                )
            }
        }
    }
}

/** [file] gönderiliyormuş gibi: çubuğu birkaç adımda doldurur. */
@Composable
private fun SendingLater(
    file: PantrixFile,
    sent: MutableMap<PantrixFile, Float>
) {
    LaunchedEffect(file) {
        if (file in sent) return@LaunchedEffect
        repeat(STEPS + 1) { step ->
            sent[file] = step / STEPS.toFloat()
            delay(STEP_MILLIS)
        }
    }
}

/** Alınmayan dosyaların nedenleri, her neden kendi dosyalarıyla, kullanıcıya söylenecek biçimde. */
private fun reasonOf(refused: List<RejectedFile>): String = refused.groupBy { it.reason }.entries.joinToString(" · ") {
    val names = it.value.joinToString { rejected -> rejected.file.name }
    when (it.key) {
        FileRejection.Type -> "Bu tür alınmıyor: $names"
        FileRejection.Size -> "Çok büyük: $names"
        FileRejection.Count -> "Yalnızca bir dosya alınır: $names"
    }
}

/** Bir resim dosyasının baytlarından ekranda gösterilecek resim: Android'in kendi çözücüsüyle. */
private fun ByteArray.toImageBitmap(): ImageBitmap = BitmapFactory.decodeByteArray(this, 0, size).asImageBitmap()

/** Seçilen resmin gösterildiği kare. */
private val PICTURE_SIZE = 96.dp

private const val TEN_MEGABYTES = 10_000_000L
private const val TWO_MEGABYTES = 2_000_000L

/** Sahte gönderimin adımları ve her adımın süresi. */
private const val STEPS = 10
private const val STEP_MILLIS = 150L

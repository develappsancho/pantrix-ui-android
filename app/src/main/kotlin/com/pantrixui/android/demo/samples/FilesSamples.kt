package com.pantrixui.android.demo.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.files.FilePickRequest
import com.pantrixui.android.foundation.files.FilePicker
import com.pantrixui.android.foundation.files.FileSaveResult
import com.pantrixui.android.foundation.files.FileSaver
import com.pantrixui.android.foundation.files.LocalFilePicker
import com.pantrixui.android.foundation.files.LocalFileSaver
import com.pantrixui.android.foundation.files.PantrixFile
import com.pantrixui.android.foundation.files.PantrixFileType
import com.pantrixui.android.foundation.files.fileDropTarget
import com.pantrixui.android.foundation.files.rememberFilePicker
import com.pantrixui.android.foundation.files.rememberFileSaver
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Dosyalar, bir bileşen olmadan: Android'in kendi dosya seçicisi ve bir yere bırakılan dosyalar. `PantrixFileDrop` bu
 * ikisinin üstünde kurulur; kendi görünüşünü isteyen bir ekran onları doğrudan kullanır.
 *
 * - **Seçici.** `rememberFilePicker()` Android'in belge seçicisini verir (`FilePicker`); `pick(request) { files -> … }`
 *   onu açar ve seçilenleri verir. `FilePickRequest` neyin gösterileceğini (`accept`) ve birden çok dosyanın seçilip
 *   seçilemeyeceğini (`multiple`) söyler. Yalnızca resim istendiğinde fotoğraf seçicisi açılır.
 * - **Bırakmak.** `Modifier.fileDropTarget(onOver, onFiles)` bir öğeye bırakılan dosyaları alır: bölünmüş ekranda ya da
 *   bir tabletin yan yana pencerelerinde, başka bir uygulamadan. `onOver` dosyalar üstündeyken `true` söyler. Bir
 *   telefonun yanında çoğu zaman başka bir uygulama yoktur: bırakma yeri hiçbir zaman tek yol değildir, yanına bir
 *   seçici konur.
 * - **Kaydetmek.** `rememberFileSaver()` Android'in yeni belge penceresini verir (`FileSaver`); `save(file) { result ->
 *   … }` dosyayı kullanıcının seçtiği yere yazar ve ne olduğunu söyler (`FileSaveResult`): kaydedildi, vazgeçildi ya
 *   da yazılamadı.
 * - **Dosya.** `PantrixFile` adını, boyunu ve türünü taşır; içeriği istenince okunur.
 * - **Bir ekranın seçicisi.** `LocalFilePicker` bir seçici verince `rememberFilePicker()` Android'inkinin yerine onu
 *   döndürür: bir önizleme ya da bir test, bir ekranın bütün seçicilerine aynı seçiciyi bir kerede verir.
 *   `LocalFileSaver` kaydedici için aynısını yapar.
 */
@DemoPage(
    DemoComponent.Files,
    api = [
        "rememberFilePicker",
        "FilePicker",
        "FilePickRequest",
        "Modifier.fileDropTarget",
        "PantrixFile",
        "PantrixFileType",
        "LocalFilePicker",
        "rememberFileSaver",
        "FileSaver",
        "FileSaveResult",
        "LocalFileSaver"
    ]
)
internal object FilesDemo

/**
 * Android'in kendi seçicisi: "PDF seç" yalnızca PDF'leri gösterir ve birden çok dosya seçtirir
 * (`FilePickRequest(accept = listOf(PantrixFileType.Pdf), multiple = true)`). Seçilenler adlarıyla ve boylarıyla
 * altta yazar; vazgeçilirse liste boş gelir.
 */
@DemoExample(DemoComponent.Files, "Dosya seçtirmek", uses = ["FileLines"])
@Composable
internal fun FilesPick() {
    val picker: FilePicker = rememberFilePicker()
    var chosen by remember { mutableStateOf(emptyList<PantrixFile>()) }
    PantrixButton(
        text = "PDF seç",
        onClick = {
            picker.pick(FilePickRequest(accept = listOf(PantrixFileType.Pdf), multiple = true)) { files ->
                chosen = files
            }
        },
        variant = ButtonVariant.Outline,
        tagKey = "pick_pdf"
    )
    FileLines(files = chosen, empty = "Bir dosya seçilmedi")
}

/**
 * Bir yere bırakılan dosyalar: kutu `fileDropTarget` taşır. Ekranı ikiye böl, yanına bir dosya uygulaması aç ve bir
 * dosyayı kutunun üstüne sürükle: kutu üstündeyken renklenir, bırakınca dosyalar altta yazar. Tek uygulamalı bir
 * telefonda dosya bırakılmaz; orada seçici kullanılır.
 */
@DemoExample(DemoComponent.Files, "Bir yere bırakılan dosyalar", uses = ["FileLines"])
@Composable
internal fun FilesDrop() {
    var over by remember { mutableStateOf(false) }
    var dropped by remember { mutableStateOf(emptyList<PantrixFile>()) }
    val colors = PantrixTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
            .background(if (over) colors.primary.container else Color.Transparent, PantrixTheme.shapes.md)
            .border(1.dp, if (over) colors.primary.color else colors.border, PantrixTheme.shapes.md)
            .fileDropTarget(onOver = { over = it }, onFiles = { files -> dropped = files }),
        contentAlignment = Alignment.Center
    ) {
        PantrixText(text = if (over) "Bırak" else "Dosyaları buraya sürükle", color = colors.textSecondary)
    }
    FileLines(files = dropped, empty = "Bir dosya bırakılmadı")
}

/**
 * Bir ekranın seçicisini dışarıdan vermek: "Örnek dosyalar" açıkken ekran `LocalFilePicker` ile bir örnek seçici alır
 * ve "Teklif seç" Android'in seçicisini açmadan iki örnek dosya verir; kapalıyken Android'in seçicisi açılır. Ekranın
 * kendisi değişmez, `rememberFilePicker()` çağırır: bir önizleme ya da test onu böyle sınar. `PantrixFileDrop` da
 * varsayılan seçicisini buradan alır.
 */
@DemoExample(DemoComponent.Files, "Örnek dosyalarla bir ekran", uses = ["OfferScreen", "FileLines"])
@Composable
internal fun FilesGivenPicker() {
    var samples by remember { mutableStateOf(true) }
    val sample = remember {
        FilePicker { _, onPicked ->
            onPicked(listOf(PantrixFile("teklif.pdf", ByteArray(48_000)), PantrixFile("ek.pdf", ByteArray(12_000))))
        }
    }
    PantrixSwitchButton(
        checked = samples,
        onCheckedChange = { samples = it },
        label = "Örnek dosyalar",
        tagKey = "sample_files"
    )
    CompositionLocalProvider(LocalFilePicker provides sample.takeIf { samples }) {
        OfferScreen()
    }
}

/** Bir teklif ekranı: dosyasını `rememberFilePicker()`'ın verdiği seçiciyle seçtirir. */
@Composable
private fun OfferScreen() {
    val picker = rememberFilePicker()
    var chosen by remember { mutableStateOf(emptyList<PantrixFile>()) }
    PantrixButton(
        text = "Teklif seç",
        onClick = {
            picker.pick(FilePickRequest(accept = listOf(PantrixFileType.Pdf), multiple = true)) { chosen = it }
        },
        variant = ButtonVariant.Outline,
        tagKey = "pick_offer"
    )
    FileLines(files = chosen, empty = "Bir teklif seçilmedi")
}

/**
 * Uygulamanın yaptığı bir dosyayı kullanıcıya vermek: "Notu kaydet" Android'in yeni belge penceresini açar, dosya
 * seçilen yere yazılır ve ne olduğu altta yazar: kaydedildi, vazgeçildi ya da yazılamadı.
 */
@DemoExample(DemoComponent.Files, "Dosya kaydettirmek", uses = ["SaveLine"])
@Composable
internal fun FilesSave() {
    val saver: FileSaver = rememberFileSaver()
    var result by remember { mutableStateOf<FileSaveResult?>(null) }
    PantrixButton(
        text = "Notu kaydet",
        onClick = {
            val note = PantrixFile("not.txt", "Pazartesi: tasarımı gözden geçir".encodeToByteArray())
            saver.save(note) { result = it }
        },
        variant = ButtonVariant.Outline,
        tagKey = "save_note"
    )
    SaveLine(result, tagKey = "note_result")
}

/**
 * Bir ekranın kaydedicisini dışarıdan vermek: "Örnek kaydedici" açıkken ekran `LocalFileSaver` ile bir kaydedici alır
 * ve "Raporu kaydet" pencere açmadan dosyayı alıp kaydedildi der; kapalıyken Android'in penceresi açılır. Bir
 * önizleme ya da test, ekranı değiştirmeden böyle sınar.
 */
@DemoExample(DemoComponent.Files, "Örnek kaydediciyle bir ekran", uses = ["ReportScreen", "SaveLine"])
@Composable
internal fun FilesGivenSaver() {
    var sample by remember { mutableStateOf(true) }
    val kept = remember { FileSaver { _, onResult -> onResult(FileSaveResult.Saved) } }
    PantrixSwitchButton(
        checked = sample,
        onCheckedChange = { sample = it },
        label = "Örnek kaydedici",
        tagKey = "sample_saver"
    )
    CompositionLocalProvider(LocalFileSaver provides kept.takeIf { sample }) {
        ReportScreen()
    }
}

/** Bir rapor ekranı: dosyasını `rememberFileSaver()`'ın verdiği kaydediciyle kaydettirir. */
@Composable
private fun ReportScreen() {
    val saver = rememberFileSaver()
    var result by remember { mutableStateOf<FileSaveResult?>(null) }
    PantrixButton(
        text = "Raporu kaydet",
        onClick = { saver.save(PantrixFile("rapor.csv", "ay,ziyaret\nekim,1200".encodeToByteArray())) { result = it } },
        variant = ButtonVariant.Outline,
        tagKey = "save_report"
    )
    SaveLine(result, tagKey = "report_result")
}

/** Bir kaydetmenin sonucu, ya da henüz kaydedilmemişken bunu söyleyen satır; anahtarı [tagKey]. */
@Composable
private fun SaveLine(
    result: FileSaveResult?,
    tagKey: String
) {
    PantrixText(
        text = when (result) {
            null -> "Henüz kaydedilmedi"
            FileSaveResult.Saved -> "Kaydedildi"
            FileSaveResult.Cancelled -> "Vazgeçildi"
            FileSaveResult.Failed -> "Kaydedilemedi"
        },
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary,
        tagKey = tagKey
    )
}

/** Dosyaların adları ve boyları, ya da hiç dosya yokken [empty]. */
@Composable
private fun FileLines(
    files: List<PantrixFile>,
    empty: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
        if (files.isEmpty()) {
            PantrixText(text = empty, style = PantrixTheme.typography.footnote, color = PantrixTheme.colors.textSecondary)
        }
        files.forEach { file ->
            val size = file.size?.let { bytes -> " · ${PantrixTheme.strings.fileSize(bytes)}" }.orEmpty()
            PantrixText(text = "${file.name}$size", style = PantrixTheme.typography.footnote)
        }
    }
}

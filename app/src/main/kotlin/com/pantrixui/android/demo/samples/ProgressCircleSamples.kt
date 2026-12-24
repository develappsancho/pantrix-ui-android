package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.progresscircle.PantrixProgressCircle
import com.pantrixui.android.components.elements.progresscircle.ProgressCircleStyle
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.platform.ExportedFile
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Bir iş ilerledikçe dolan bir halka: bir yüklemenin ne kadarının gittiği, bir kurulumun kaç adımının geride
 * kaldığı, bir kotanın ne kadarının kullanıldığı. Sonu bilinen bir bütünün payını gösterir; sonu bilinmeyen iş
 * için spinner vardır.
 *
 * - **Değer.** Halka saat on ikiden başlar ve saat yönünde, `value`'nun `max`'e oranı kadar dolar; bütünü soluk bir
 *   halka gösterir. Sıfırın altındaki değer sıfır, `max`'i aşan değer bütündür.
 * - **Ortası.** `content` halkanın ortasında durur: pay bir sayı olarak, bir ikon.
 * - **Renk.** Halka `color` ile, verilmezse durduğu yerin içerik rengiyle (dolu bir kartın üstünde olduğu gibi),
 *   o da yoksa birincil renkle çizilir; izi aynı rengin soluk bir payıdır (`trackColor` başka söylemedikçe).
 * - **Ölçüler.** `ProgressCircleStyle` halkanın boyunu ve kalınlığını verir; modifier'daki bir boyut da halkanındır.
 * - **Hareket.** Değer değişince halka yeni değere gider; Android animasyonları kaldırmışsa gitmez, orada olur.
 * - **Ekran okuyucu.** Adı `contentDescription` olan ve ulaştığı payı söyleyen bir ilerleme çubuğudur. Ortasına
 *   yazılan sayı da okunur; payı zaten duyan TalkBack'ten gizlenmesi iyidir.
 * - **Yön.** Halka sağdan sola okunan dilde de saat yönünde dolar.
 * - **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip
 *   olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
 * - **Otomasyon.** `ProgressCircle_<tagKey>`.
 */
@DemoPage(DemoComponent.ProgressCircle, api = ["PantrixProgressCircle", "ProgressCircleStyle"])
internal object ProgressCircleDemo

/** En yalın hâli: yüzde yetmiş ikisi tamamlanmış bir iş. `max` verilmezse yüzdür. */
@DemoExample(DemoComponent.ProgressCircle, "Bir bütünün payı")
@Composable
internal fun ProgressCirclePlain() {
    PantrixProgressCircle(value = 72, contentDescription = "Yüklenen", tagKey = "plain")
}

/**
 * Pay halkanın ortasına yazılı ve düğmelerle değişiyor: halka yeni değere gider. Ortadaki yazı ekran okuyucudan
 * gizli (`clearAndSetSemantics`): payı halkanın kendisi söylüyor.
 */
@DemoExample(DemoComponent.ProgressCircle, "Ortasında payıyla")
@Composable
internal fun ProgressCircleWithShare() {
    var done by remember { mutableIntStateOf(3) }
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixProgressCircle(
            value = done,
            max = 8,
            contentDescription = "Kurulum",
            style = ProgressCircleStyle(size = 72.dp, strokeWidth = 8.dp),
            tagKey = "share"
        ) {
            PantrixText(text = "$done/8", modifier = Modifier.clearAndSetSemantics { })
        }
        PantrixButton(
            text = "Geri",
            onClick = { done = (done - 1).coerceAtLeast(0) },
            variant = ButtonVariant.Outline,
            tagKey = "progress_back"
        )
        PantrixButton(text = "İleri", onClick = { done = (done + 1).coerceAtMost(8) }, tagKey = "progress_next")
    }
}

/**
 * Üç boy, `ProgressCircleStyle` ile: bir satırın içinde küçük, bir kartta orta, bir özetin başında büyük. Halkanın
 * kalınlığı da boyuyla birlikte verilir.
 */
@DemoExample(DemoComponent.ProgressCircle, "Boyutlar")
@Composable
internal fun ProgressCircleSizes() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixProgressCircle(
            value = 40,
            contentDescription = "Küçük",
            style = ProgressCircleStyle(size = 32.dp, strokeWidth = 4.dp),
            tagKey = "small"
        )
        PantrixProgressCircle(value = 40, contentDescription = "Orta", tagKey = "medium")
        PantrixProgressCircle(
            value = 40,
            contentDescription = "Büyük",
            style = ProgressCircleStyle(size = 96.dp, strokeWidth = 10.dp),
            tagKey = "large"
        )
    }
}

/**
 * Halkanın rengi neyi gösterdiğini söyleyebilir: az kalan kota uyarı renginde, dolan kota tehlike renginde. Dolu bir
 * yüzeyin üstünde renk verilmeyen halka, yüzeyin içerik rengiyle çizilir.
 */
@DemoExample(DemoComponent.ProgressCircle, "Renkler")
@Composable
internal fun ProgressCircleColors() {
    val colors = PantrixTheme.colors
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixProgressCircle(value = 35, color = colors.success.color, contentDescription = "Kota", tagKey = "ok")
        PantrixProgressCircle(value = 80, color = colors.warning.color, contentDescription = "Kota", tagKey = "warn")
        PantrixProgressCircle(value = 97, color = colors.danger.color, contentDescription = "Kota", tagKey = "full")
        PantrixSurface(color = colors.primary.color) {
            PantrixProgressCircle(
                value = 60,
                modifier = Modifier.padding(PantrixTheme.spacing.md),
                contentDescription = "Yüklenen",
                tagKey = "on_fill"
            )
        }
    }
}

/**
 * `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da
 * PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet"
 * onu Android'in yeni belge penceresiyle kaydettirir.
 *
 * Dosyada halka dolduğu kadarıyla çizilir; ortasına `content` ile konan dosyaya çıkmaz. `export` `content`'ten önce
 * gelir: sondaki lambda yine ortadaki içeriktir.
 */
@DemoExample(DemoComponent.ProgressCircle, "Dışa aktarma")
@Composable
internal fun ProgressCircleExported() {
    var file by remember { mutableStateOf<ChartExportFile?>(null) }
    PantrixProgressCircle(
        value = 72,
        contentDescription = "Yüklenen",
        export = ChartExport(fileName = "yuklenen") { file = it },
        tagKey = "exported"
    ) {
        PantrixText(text = PantrixTheme.strings.percent(0.72), style = PantrixTheme.typography.caption)
    }
    ExportedFile(file, tagKey = "exported")
}

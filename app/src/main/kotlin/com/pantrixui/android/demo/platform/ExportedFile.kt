package com.pantrixui.android.demo.platform

import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.export.ChartExportFormat
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.image.PantrixImage
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.said
import com.pantrixui.android.foundation.files.PantrixFile
import com.pantrixui.android.foundation.files.rememberFileSaver
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Bir grafiğin ürettiği dosyayı gösterir: adını, türünü ve boyunu; PNG ise resmin kendisini, en çok kendi boyunda;
 * ve dosyayı Android'in kaydetme penceresiyle veren "Dosyayı kaydet" düğmesini (kütüphanenin `rememberFileSaver`'ı).
 * Henüz dosya yokken bunu söyler.
 *
 * Grafik sayfalarının dışa aktarma örnekleri bunu paylaşır: dosyanın nereye gideceği uygulamanındır, kütüphanenin
 * değil. Düğmenin anahtarı `<tagKey>_save`'dir.
 */
@Composable
internal fun ExportedFile(
    file: ChartExportFile?,
    tagKey: String
) {
    val saver = rememberFileSaver()
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixText(
            text = file?.let { "${it.name} · ${it.mimeType} · ${it.bytes.size / KILOBYTE + 1} KB" }
                ?: said("Henüz bir dosya üretilmedi", "No file made yet"),
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary
        )
        if (file != null) {
            PantrixButton(
                text = said("Dosyayı kaydet", "Save the file"),
                onClick = { saver.save(PantrixFile(file.name, file.bytes, file.mimeType)) {} },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Small,
                tagKey = "${tagKey}_save"
            )
        }
        if (file != null && file.format == ChartExportFormat.Png) {
            val picture = remember(file) {
                BitmapFactory.decodeByteArray(file.bytes, 0, file.bytes.size).asImageBitmap()
            }
            // Kendi piksellerinden büyük değil: küçük bir grafiğin resmi kartın boyunca şişirilmez.
            val wide = with(LocalDensity.current) { picture.width.toDp() }
            PantrixImage(
                bitmap = picture,
                modifier = Modifier
                    .widthIn(max = wide)
                    .fillMaxWidth()
                    .aspectRatio(picture.width.toFloat() / picture.height),
                contentDescription = said("Üretilen resim", "The picture made")
            )
        }
    }
}

/** Bir kilobaytın baytları. */
private const val KILOBYTE = 1024

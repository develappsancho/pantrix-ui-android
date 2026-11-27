package com.pantrixui.android.demo.shell

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.unit.dp

/**
 * Örnek uygulamanın kendi ikonları: gezinmedeki bölümler ve üst bar'daki düğmeler için. Kütüphanenin ikonları
 * (`PantrixIcons`) bir bileşen kütüphanesinin onlarsız yapamayacağı kadardır; bir uygulamanın ev, ızgara ya da ayar
 * ikonu kendisinindir.
 *
 * Kütüphaneninkilerle aynı ızgarada ve aynı kalemle çizildiler: 24 birim, 2 birimlik çizgi, uçları ve köşeleri
 * yuvarlak. Böylece bir `PantrixIcons` ikonunun yanında farklı bir ağırlıkta durmazlar. Hepsi siyahtır; rengi
 * `PantrixIcon` verir.
 */
internal object DemoIcons {
    /** Genel bakış: bir ev. */
    val Home: ImageVector = icon("Home") {
        moveTo(4f, 11f)
        lineTo(12f, 4f)
        lineTo(20f, 11f)
        moveTo(6f, 9.5f)
        lineTo(6f, 20f)
        lineTo(18f, 20f)
        lineTo(18f, 9.5f)
        moveTo(10f, 20f)
        lineTo(10f, 14f)
        lineTo(14f, 14f)
        lineTo(14f, 20f)
    }

    /** Bütün bileşenler: dört kare. */
    val Grid: ImageVector = icon("Grid") {
        square(4f, 4f)
        square(13.5f, 4f)
        square(4f, 13.5f)
        square(13.5f, 13.5f)
    }

    /** Temeller: üst üste üç katman. */
    val Layers: ImageVector = icon("Layers") {
        moveTo(12f, 4f)
        lineTo(20f, 8.5f)
        lineTo(12f, 13f)
        lineTo(4f, 8.5f)
        close()
        moveTo(4f, 12.5f)
        lineTo(12f, 17f)
        lineTo(20f, 12.5f)
        moveTo(4f, 16.5f)
        lineTo(12f, 21f)
        lineTo(20f, 16.5f)
    }

    /** Öğeler: bir düğme ve üstünde imleç. */
    val Element: ImageVector = icon("Element") {
        roundRect(3f, 6f, 18f, 9f, 4.5f)
        moveTo(8f, 10.5f)
        lineTo(16f, 10.5f)
        moveTo(12f, 18f)
        lineTo(12f, 21f)
        moveTo(8.5f, 19f)
        lineTo(7f, 20.5f)
        moveTo(15.5f, 19f)
        lineTo(17f, 20.5f)
    }

    /** Form: bir metin alanı ve içinde imleç. */
    val Form: ImageVector = icon("Form") {
        roundRect(3f, 6f, 18f, 12f, 3f)
        moveTo(7.5f, 9.5f)
        lineTo(7.5f, 14.5f)
        moveTo(11f, 14.5f)
        lineTo(16.5f, 14.5f)
    }

    /** Tarih: başında iki halkası olan bir takvim yaprağı, üstünde bir gün. */
    val Calendar: ImageVector = icon("Calendar") {
        roundRect(3f, 5f, 18f, 16f, 3f)
        moveTo(3f, 10f)
        lineTo(21f, 10f)
        moveTo(8f, 3f)
        lineTo(8f, 7f)
        moveTo(16f, 3f)
        lineTo(16f, 7f)
        moveTo(7.5f, 14.5f)
        lineTo(10.5f, 14.5f)
    }

    /** Kapsayıcılar: başlığı olan bir kart. */
    val Container: ImageVector = icon("Container") {
        roundRect(4f, 4f, 16f, 16f, 3f)
        moveTo(4f, 9.5f)
        lineTo(20f, 9.5f)
        moveTo(8f, 14.5f)
        lineTo(14f, 14.5f)
    }

    /** Gezinme: bir pusula. */
    val Compass: ImageVector = icon("Compass") {
        circle(12f, 12f, 8.5f)
        moveTo(15.5f, 8.5f)
        lineTo(13.5f, 13.5f)
        lineTo(8.5f, 15.5f)
        lineTo(10.5f, 10.5f)
        close()
    }

    /** Katmanlar: bir pencerenin üstünde bir başkası. */
    val Overlay: ImageVector = icon("Overlay") {
        roundRect(8f, 8f, 12f, 12f, 2.5f)
        moveTo(16f, 5f)
        lineTo(6.5f, 5f)
        arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = false, isPositiveArc = false, 4f, 7.5f)
        lineTo(4f, 16f)
    }

    /** Veri: üç sütunlu bir grafik. */
    val Chart: ImageVector = icon("Chart") {
        moveTo(5f, 20f)
        lineTo(5f, 12f)
        moveTo(12f, 20f)
        lineTo(12f, 5f)
        moveTo(19f, 20f)
        lineTo(19f, 9f)
    }

    /** Grafikler: yükselen bir çizgi. */
    val Trend: ImageVector = icon("Trend") {
        moveTo(4f, 17f)
        lineTo(9f, 11f)
        lineTo(13f, 14f)
        lineTo(20f, 6f)
    }

    /** Uyarlanabilir: bir tablet ve önünde bir telefon. */
    val Devices: ImageVector = icon("Devices") {
        moveTo(8f, 7f)
        lineTo(8f, 6.5f)
        arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, 10.5f, 4f)
        lineTo(18.5f, 4f)
        arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, 21f, 6.5f)
        lineTo(21f, 14.5f)
        arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, 18.5f, 17f)
        lineTo(15f, 17f)
        roundRect(3f, 10f, 8f, 11f, 2f)
    }

    /** Ayarlar: üç sürgü. */
    val Sliders: ImageVector = icon("Sliders") {
        moveTo(4f, 7f)
        lineTo(11f, 7f)
        moveTo(16f, 7f)
        lineTo(20f, 7f)
        circle(13.5f, 7f, 2.5f)
        moveTo(4f, 17f)
        lineTo(7f, 17f)
        moveTo(12f, 17f)
        lineTo(20f, 17f)
        circle(9.5f, 17f, 2.5f)
    }

    /** Açık tema: güneş. */
    val Sun: ImageVector = icon("Sun") {
        circle(12f, 12f, 4f)
        moveTo(12f, 3f)
        lineTo(12f, 4.5f)
        moveTo(12f, 19.5f)
        lineTo(12f, 21f)
        moveTo(3f, 12f)
        lineTo(4.5f, 12f)
        moveTo(19.5f, 12f)
        lineTo(21f, 12f)
        moveTo(5.6f, 5.6f)
        lineTo(6.7f, 6.7f)
        moveTo(17.3f, 17.3f)
        lineTo(18.4f, 18.4f)
        moveTo(5.6f, 18.4f)
        lineTo(6.7f, 17.3f)
        moveTo(17.3f, 6.7f)
        lineTo(18.4f, 5.6f)
    }

    /** Koyu tema: hilal. */
    val Moon: ImageVector = icon("Moon") {
        moveTo(20f, 13.5f)
        arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = true, 10.5f, 4f)
        arcTo(7f, 7f, 0f, isMoreThanHalf = false, isPositiveArc = false, 20f, 13.5f)
        close()
    }

    /** Kod: iki açılı ayraç. */
    val Code: ImageVector = icon("Code") {
        moveTo(8.5f, 7.5f)
        lineTo(4f, 12f)
        lineTo(8.5f, 16.5f)
        moveTo(15.5f, 7.5f)
        lineTo(20f, 12f)
        lineTo(15.5f, 16.5f)
    }

    /** Yazı tipi: bir "A" ve yanında küçüğü. */
    val Type: ImageVector = icon("Type") {
        moveTo(3.5f, 18.5f)
        lineTo(8.5f, 5.5f)
        lineTo(13.5f, 18.5f)
        moveTo(5.5f, 14f)
        lineTo(11.5f, 14f)
        moveTo(15f, 18.5f)
        lineTo(18f, 11f)
        lineTo(21f, 18.5f)
        moveTo(16.2f, 16f)
        lineTo(19.8f, 16f)
    }

    /** Dil: bir yerküre, ortasından geçen bir boylam ve ekvator. */
    val Globe: ImageVector = icon("Globe") {
        circle(12f, 12f, 9f)
        moveTo(12f, 3f)
        arcTo(4f, 9f, 0f, isMoreThanHalf = false, isPositiveArc = true, 12f, 21f)
        arcTo(4f, 9f, 0f, isMoreThanHalf = false, isPositiveArc = true, 12f, 3f)
        moveTo(3f, 12f)
        lineTo(21f, 12f)
    }

    /** E-posta: bir zarf. */
    val Mail: ImageVector = icon("Mail") {
        roundRect(3f, 5f, 18f, 14f, 2f)
        moveTo(4f, 7f)
        lineTo(12f, 13f)
        lineTo(20f, 7f)
    }

    /** Şifre: bir asma kilit. */
    val Lock: ImageVector = icon("Lock") {
        roundRect(5f, 11f, 14f, 10f, 2f)
        moveTo(8f, 11f)
        lineTo(8f, 8f)
        arcTo(4f, 4f, 0f, isMoreThanHalf = false, isPositiveArc = true, 16f, 8f)
        lineTo(16f, 11f)
    }

    /** Çizgileri yuvarlak uçlu ve yuvarlak köşeli, 24 birimlik ızgarada bir ikon. */
    private fun icon(
        name: String,
        lines: PathBuilder.() -> Unit
    ): ImageVector = ImageVector
        .Builder(
            name = name,
            defaultWidth = GRID.dp,
            defaultHeight = GRID.dp,
            viewportWidth = GRID,
            viewportHeight = GRID
        )
        .addPath(
            pathData = PathBuilder().apply(lines).nodes,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = STROKE,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()

    /** Köşeleri yuvarlak bir dikdörtgen: sol üst köşesi, eni, boyu ve köşesinin yarıçapı. */
    private fun PathBuilder.roundRect(
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        radius: Float
    ) {
        val right = left + width
        val bottom = top + height
        moveTo(left + radius, top)
        lineTo(right - radius, top)
        arcTo(radius, radius, 0f, isMoreThanHalf = false, isPositiveArc = true, right, top + radius)
        lineTo(right, bottom - radius)
        arcTo(radius, radius, 0f, isMoreThanHalf = false, isPositiveArc = true, right - radius, bottom)
        lineTo(left + radius, bottom)
        arcTo(radius, radius, 0f, isMoreThanHalf = false, isPositiveArc = true, left, bottom - radius)
        lineTo(left, top + radius)
        arcTo(radius, radius, 0f, isMoreThanHalf = false, isPositiveArc = true, left + radius, top)
        close()
    }

    /** Izgaradaki dört kareden biri. */
    private fun PathBuilder.square(
        left: Float,
        top: Float
    ) = roundRect(left, top, SQUARE, SQUARE, SQUARE_CORNER)

    private fun PathBuilder.circle(
        centreX: Float,
        centreY: Float,
        radius: Float
    ) {
        moveTo(centreX - radius, centreY)
        arcTo(radius, radius, 0f, isMoreThanHalf = true, isPositiveArc = true, centreX + radius, centreY)
        arcTo(radius, radius, 0f, isMoreThanHalf = true, isPositiveArc = true, centreX - radius, centreY)
        close()
    }

    private const val GRID = 24f
    private const val STROKE = 2f
    private const val SQUARE = 6.5f
    private const val SQUARE_CORNER = 1.5f
}

package com.pantrixui.android.demo.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor

/**
 * Bir rengi bir şeklin içine boyayan ve içeriğini o şekle kırpan en yalın kapsayıcı; istenirse 1dp'lik bir kenarı ve
 * bir gölgesi olur. Bir panel, renkli bir bant, bir slaydın zemini.
 *
 * Asıl işi içerik rengidir. Kütüphanenin kuralı şudur: bir dolgu, üstüne ne renkle yazıldığını söyler; temanın kendi
 * zeminleri söylemez. Bir rolün dolgusuyla boyanan yüzeyin içindeki `PantrixText` ve `PantrixIcon`, o dolguda okunan
 * rengi kendilerine söylenmeden alır.
 *
 * - **Dolgu.** `color` yüzeyin rengidir; verilmezse temanın `surface`'ıdır.
 * - **Bir rolün dolgusunda.** Rolün `color`'ı üstünde içindekiler `onColor` ile, `container`'ı üstünde `onContainer`
 *   ile çizilir.
 * - **Zeminlerde.** Temanın `surface`'ı ve `background`'u üstünde yüzey içerik rengi vermez: her bileşen kendi
 *   varsayılanıyla çizilir, yazı `textPrimary`, ikon `onSurface` ile.
 * - **Temanın bilmediği renkte.** Hiçbir rolde olmayan bir dolguda da yüzey renk vermez; üstünde okunan renk
 *   `contentColor` ile verilir.
 * - **Dolgunun içindeki zemin.** Bir dolgunun üstünde duran zemin renkli yüzey yeniden bir zemindir: dolgunun
 *   içindekilere verdiği renk orada biter.
 * - **Şekil.** `shape` köşeleri belirler, varsayılanı temanın `md` şeklidir. İçerik o şekle kırpılır.
 * - **Kenar.** `border` bir renk aldığında yüzeyin çevresine 1dp'lik bir çizgi çizilir.
 * - **Gölge.** `elevation` yüzeyin altına bir gölge koyar; varsayılanı sıfırdır.
 * - **İçerik bir kutudadır.** `content` bir `BoxScope`'tur: çocuklar üst üste durur ve `Modifier.align` ile yerleşir.
 *   Yüzeyin kendi iç boşluğu yoktur.
 */
@DemoPage(
    DemoComponent.Surface,
    api = ["PantrixSurface", "PantrixColors.contentColorFor", "LocalPantrixContentColor"]
)
internal object SurfaceDemo

/**
 * En az yazılan hâli: içeriğiyle bir `PantrixSurface`. Rengi temanın `surface`'ı, şekli temanın `md` şeklidir; kenarı
 * ve gölgesi yoktur. Yüzey içeriği kadar yer kaplar ve kendi iç boşluğu yoktur: boşluğu içindeki yazı verir.
 */
@DemoExample(DemoComponent.Surface, "En yalın hâli")
@Composable
internal fun SurfacePlain() {
    PantrixSurface {
        PantrixText(text = "Varsayılan yüzey", modifier = Modifier.padding(PantrixTheme.spacing.lg))
    }
}

/**
 * `color` bir rolün dolgusu olduğunda yüzey, içindekilere o dolguyla eşleşen rengi verir: rolün `color`'ı üstünde
 * `onColor`, `container`'ı üstünde `onContainer`. Satırlardaki ikona ve yazıya renk verilmedi; ikisi de yüzeyin
 * verdiğini alır.
 */
@DemoExample(DemoComponent.Surface, "Bir rolün dolgusunda", uses = ["SurfaceLine"])
@Composable
internal fun SurfaceOnARole() {
    val primary = PantrixTheme.colors.primary
    val success = PantrixTheme.colors.success
    PantrixSurface(modifier = Modifier.fillMaxWidth(), color = primary.color) {
        SurfaceLine(text = "primary.color: içindekiler onColor ile çizilir")
    }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), color = primary.container) {
        SurfaceLine(text = "primary.container: içindekiler onContainer ile çizilir")
    }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), color = success.container) {
        SurfaceLine(text = "success.container: kural her rolde aynıdır")
    }
}

/**
 * Temanın kendi zeminlerinde, `surface` ve `background`, yüzey içerik rengi vermez: her bileşen kendi varsayılanıyla
 * çizilir, yazı `textPrimary`, ikon `onSurface` ile.
 *
 * Hiçbir rolde olmayan bir dolguda da öyledir: tema o rengin üstünde ne okunduğunu bilemez. Üçüncü yüzey uygulamanın
 * kendi moruyla boyandı ve içindekiler yine varsayılanlarıyla çizildi. Dördüncüsüne `contentColor` verildi: üstünde
 * okunan rengi böyle bir dolguda çağıran söyler.
 */
@DemoExample(DemoComponent.Surface, "Zeminlerde ve temanın bilmediği renkte", uses = ["SurfaceLine"])
@Composable
internal fun SurfaceOnGrounds() {
    val colors = PantrixTheme.colors
    val own = ownColors()
    PantrixSurface(modifier = Modifier.fillMaxWidth(), color = colors.surface, border = colors.divider) {
        SurfaceLine(text = "surface: içerik rengi yok")
    }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), color = colors.background, border = colors.divider) {
        SurfaceLine(text = "background: içerik rengi yok")
    }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), color = own.color) {
        SurfaceLine(text = "Temanın bilmediği renk: içerik rengi yok")
    }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), color = own.color, contentColor = own.onColor) {
        SurfaceLine(text = "Aynı renk: contentColor verildi")
    }
}

/**
 * Bir dolgunun üstündeki zemin renkli yüzey yeniden bir zemindir. Dıştaki yüzey içindekilere `onColor` verir; içteki
 * yüzey temanın `surface`'ıdır ve o rengi içeri taşımaz: içindeki yazı yeniden `textPrimary`, ikon `onSurface` ile
 * çizilir. Dolgunun verdiği renk o zeminde okunmazdı.
 */
@DemoExample(DemoComponent.Surface, "Dolgunun içinde bir zemin", uses = ["SurfaceLine"])
@Composable
internal fun SurfaceGroundOnAFill() {
    PantrixSurface(modifier = Modifier.fillMaxWidth(), color = PantrixTheme.colors.primary.color) {
        Column(modifier = Modifier.padding(PantrixTheme.spacing.md)) {
            SurfaceLine(text = "Dolgunun üstünde")
            PantrixSurface(modifier = Modifier.fillMaxWidth()) {
                SurfaceLine(text = "İçteki yüzeyde: yeniden zemin")
            }
        }
    }
}

/**
 * İçerik rengi `LocalPantrixContentColor` ile taşınır; kendi çizdiğin bir şey de onu okuyabilir. Buradaki nokta bir
 * `Box`'tır ve rengini oradan alır. Zeminlerde değer `Color.Unspecified`'dır: nokta orada kendi varsayılanını seçer.
 */
@DemoExample(DemoComponent.Surface, "İçerik rengini okumak", uses = ["SurfaceDot"])
@Composable
internal fun SurfaceReadContentColor() {
    val danger = PantrixTheme.colors.danger
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
        PantrixSurface(color = danger.color) { SurfaceDot() }
        PantrixSurface(color = danger.container) { SurfaceDot() }
        PantrixSurface(border = PantrixTheme.colors.divider) { SurfaceDot() }
    }
}

/**
 * `shape` yüzeyin köşeleridir: temanın şekillerinden biri ya da herhangi bir `Shape`. Kare yüzeyler temanın
 * şekillerinden beşini gösterir; varsayılan `md`'dir.
 *
 * İçerik yüzeyin şekline kırpılır. En alttaki yüzeyin içindeki bant kenardan kenara bir dikdörtgendir; köşelerini
 * yüzeyin `xl` şekli kesti.
 */
@DemoExample(DemoComponent.Surface, "Şekil ve kırpma")
@Composable
internal fun SurfaceShapes() {
    val shapes = PantrixTheme.shapes
    val info = PantrixTheme.colors.info
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        listOf("none" to shapes.none, "sm" to shapes.sm, "md" to shapes.md, "xl" to shapes.xl, "full" to shapes.full)
            .forEach { (name, shape) ->
                PantrixSurface(modifier = Modifier.size(72.dp), color = info.container, shape = shape) {
                    PantrixText(text = name, modifier = Modifier.align(Alignment.Center))
                }
            }
    }
    PantrixSurface(
        modifier = Modifier.widthIn(max = 360.dp),
        shape = shapes.xl,
        border = PantrixTheme.colors.divider
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(64.dp).background(info.color))
            PantrixText(
                text = "Bandın köşelerini yüzeyin şekli kesti",
                modifier = Modifier.padding(PantrixTheme.spacing.lg)
            )
        }
    }
}

/**
 * `border` bir renk aldığında yüzeyin çevresine, şeklini izleyen 1dp'lik bir çizgi çizilir; verilmezse kenar yoktur.
 * Bir panelin kenarı çoğunlukla temanın `divider` rengidir. Kalınlık değişmez: yalnızca rengi verilir.
 */
@DemoExample(DemoComponent.Surface, "Kenar")
@Composable
internal fun SurfaceBorder() {
    val colors = PantrixTheme.colors
    PantrixSurface(modifier = Modifier.fillMaxWidth(), shape = PantrixTheme.shapes.lg, border = colors.divider) {
        PantrixText(text = "divider renginde kenar", modifier = Modifier.padding(PantrixTheme.spacing.lg))
    }
    PantrixSurface(
        modifier = Modifier.fillMaxWidth(),
        color = colors.primary.container,
        shape = PantrixTheme.shapes.lg,
        border = colors.primary.color
    ) {
        PantrixText(text = "Dolgu ve rolün renginde kenar", modifier = Modifier.padding(PantrixTheme.spacing.lg))
    }
}

/**
 * `elevation` yüzeyin altına, şeklini izleyen bir gölge koyar. Burada temanın yükseklik ölçeğinin beş basamağı var:
 * `PantrixTheme.elevation`, 0dp'den 8dp'ye. Gölge yüzeyin sınırlarının dışına çizilir: çevresinde ona yer gerekir.
 */
@DemoExample(DemoComponent.Surface, "Gölge")
@Composable
internal fun SurfaceElevation() {
    val elevation = PantrixTheme.elevation
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl)
    ) {
        listOf(
            "none" to elevation.none,
            "sm" to elevation.sm,
            "md" to elevation.md,
            "lg" to elevation.lg,
            "xl" to elevation.xl
        ).forEach { (name, depth) ->
            PantrixSurface(modifier = Modifier.size(72.dp), elevation = depth) {
                PantrixText(text = name, modifier = Modifier.align(Alignment.Center))
            }
        }
    }
}

/**
 * `content` bir `BoxScope`'tur: çocuklar alt alta dizilmez, üst üste durur ve her biri `Modifier.align` ile yerini
 * seçer. Alt alta dizmek için içine bir `Column` konur.
 */
@DemoExample(DemoComponent.Surface, "İçerik bir kutudadır")
@Composable
internal fun SurfaceBox() {
    val spacing = PantrixTheme.spacing
    PantrixSurface(
        modifier = Modifier.fillMaxWidth().height(120.dp),
        color = PantrixTheme.colors.neutral.container
    ) {
        PantrixText(text = "TopStart", modifier = Modifier.align(Alignment.TopStart).padding(spacing.md))
        PantrixText(text = "Center", modifier = Modifier.align(Alignment.Center))
        PantrixText(text = "BottomEnd", modifier = Modifier.align(Alignment.BottomEnd).padding(spacing.md))
    }
}

/** Bir yüzeyin içindeki satır: bir ikon ve bir yazı. İkisine de renk verilmez; yüzeyin verdiği rengi alırlar. */
@Composable
private fun SurfaceLine(text: String) {
    Row(
        modifier = Modifier.padding(PantrixTheme.spacing.lg),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixIcon(imageVector = PantrixIcons.Info, contentDescription = null)
        PantrixText(text = text)
    }
}

/** Çevresindeki içerik renginde bir nokta; hiçbir şey renk vermediyse temanın `onSurface` renginde. */
@Composable
private fun SurfaceDot() {
    val color = LocalPantrixContentColor.current.takeOrElse { PantrixTheme.colors.onSurface }
    Box(modifier = Modifier.padding(PantrixTheme.spacing.lg).size(16.dp).background(color, CircleShape))
}

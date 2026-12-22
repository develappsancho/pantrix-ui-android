package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.icon.IconStyle
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.image.PantrixImage
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.R
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.style.ProvidePantrixStyles
import com.pantrixui.android.foundation.token.style.pantrixStyles

/**
 * Tek renkle çizilen, kare bir ikon. Rengini çoğunlukla kendisi bulur: durduğu yerin içerik rengini alır, bir düğmenin
 * içinde düğmenin etiketiyle aynı renkte çizilir.
 *
 * İkon bir resim değildir: kaynağının kendi renkleri kullanılmaz, hepsi tek renge boyanır. Kendi renkleriyle
 * çizilecek bir fotoğraf, bir çizim ya da bir logo `PantrixImage`'dır.
 *
 * - **Üç kaynak.** Bir vektör (`imageVector`), bir bitmap (`bitmap`) ya da herhangi bir `painter`: üçü de aynı
 *   boyutta ve tek renkle çizilir.
 * - **Boyut.** `size` ikonun genişliği ve yüksekliğidir; verilmezse temanın `IconStyle`'ındaki boyut, ikon boyutu
 *   ölçeğinin `xl`'i, Pantrix'in kendi ölçeğinde 24dp. Kaynağın kendi boyutu ne olursa olsun ikon bu boyutta çizilir.
 * - **Renk.** `tint` verilmeyen ikon durduğu yerin içerik rengini alır: bir düğmenin etiketinin rengini, devre dışı
 *   bir kontrolün soluk rengini. Hiçbir şeyin renk vermediği yerde temanın `onSurface` rengiyle çizilir.
 * - **Ekran okuyucu.** `contentDescription` her ikonda verilen bir karardır: bir söz verilirse okuyucu onu okur;
 *   yanındaki etiket ne olduğunu zaten söylüyorsa null verilir ve ikon okuyucudan gizlenir.
 * - **Kütüphanenin ikonları.** `PantrixIcons` bileşenlerin kendi ikonlarını ve bir uygulamanın ekranları için
 *   birkaçını taşır: 24 birimlik ızgarada, 2 birim kalınlığında, uçları ve köşeleri yuvarlak çizgiler.
 * - **Sağdan sola.** Geriyi ve ileriyi gösteren altı ikon sağdan sola düzende aynalanır: `ChevronBack`,
 *   `ChevronForward`, `FirstPage`, `LastPage`, `ArrowBack` ve `ArrowForward`. Ötekiler her dilde aynı çizilir.
 * - **Otomasyon.** `tagKey` verilen ikon `Icon_<tagKey>` etiketini taşır. Anahtar verilmeyen ikon etiketlenmez.
 */
@DemoPage(DemoComponent.Icon, api = ["PantrixIcon", "PantrixIcons", "IconStyle"])
internal object IconDemo

/**
 * En az yazılan hâli: bir vektör ve `contentDescription`. Açıklamanın varsayılanı yoktur, her ikonda yazılır.
 *
 * İlk satırda ikonun yanında ne olduğunu söyleyen bir etiket var. İkon süstür: `contentDescription = null` verildi ve
 * ekran okuyucudan gizlendi, okuyucu yalnızca "Kaydedildi" der. İkinci satırdaki ikon tek başına durur ve anlamı
 * kendisi taşır: açıklaması "Uyarı"dır, okuyucu onu okur. Açıklama ikonun neye benzediğini değil, ne dediğini söyler.
 */
@DemoExample(DemoComponent.Icon, "Süs olan ve adı olan ikon")
@Composable
internal fun IconDecorativeAndNamed() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixIcon(imageVector = PantrixIcons.Check, contentDescription = null)
        PantrixText(text = "Kaydedildi")
    }
    PantrixIcon(imageVector = PantrixIcons.Warning, contentDescription = "Uyarı", tagKey = "alert")
}

/**
 * `size` ikonun genişliği ve yüksekliğidir: 16, 20, 24, 32 ve 48 dp. Ortadaki ikona boyut verilmedi: temanın ikon
 * stilindeki boyuttadır, 24dp.
 *
 * İkon, kaynağının kendi boyutu ne olursa olsun bu boyutta çizilir. Çizgisi ızgarasına göredir, 24 birimde 2 birim:
 * ikonla birlikte kalınlaşır ve incelir.
 */
@DemoExample(DemoComponent.Icon, "Boyutlar")
@Composable
internal fun IconSizes() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixIcon(imageVector = PantrixIcons.Star, contentDescription = null, size = 16.dp, tagKey = "size_16")
        PantrixIcon(imageVector = PantrixIcons.Star, contentDescription = null, size = 20.dp, tagKey = "size_20")
        PantrixIcon(imageVector = PantrixIcons.Star, contentDescription = null, tagKey = "size_default")
        PantrixIcon(imageVector = PantrixIcons.Star, contentDescription = null, size = 32.dp, tagKey = "size_32")
        PantrixIcon(imageVector = PantrixIcons.Star, contentDescription = null, size = 48.dp, tagKey = "size_48")
    }
}

/**
 * İlk satır: renk verilmeyen ikon sayfada temanın `onSurface` rengiyle çizilir; `tint` ona bir rolün rengini verir.
 *
 * İkinci satırdaki ikonların hiçbirine `tint` verilmedi. Her biri durduğu yerin içerik rengini aldı: `primary` ile
 * doldurulmuş bir yüzeyde o dolgunun üstünde okunan rengi, bir düğmenin içinde etiketin rengini, devre dışı bir
 * düğmede onun soluk rengini.
 */
@DemoExample(DemoComponent.Icon, "Renk ve durduğu yerin rengi")
@Composable
internal fun IconTintAndContentColour() {
    val colors = PantrixTheme.colors
    val spacing = PantrixTheme.spacing
    Row(horizontalArrangement = Arrangement.spacedBy(spacing.lg)) {
        PantrixIcon(imageVector = PantrixIcons.Info, contentDescription = null)
        PantrixIcon(imageVector = PantrixIcons.Info, contentDescription = null, tint = colors.info.color)
        PantrixIcon(imageVector = PantrixIcons.Success, contentDescription = null, tint = colors.success.color)
        PantrixIcon(imageVector = PantrixIcons.Warning, contentDescription = null, tint = colors.warning.color)
        PantrixIcon(imageVector = PantrixIcons.Error, contentDescription = null, tint = colors.danger.color)
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        PantrixSurface(color = colors.primary.color) {
            PantrixIcon(
                imageVector = PantrixIcons.Inbox,
                contentDescription = null,
                modifier = Modifier.padding(spacing.sm),
                tagKey = "on_a_fill"
            )
        }
        PantrixButton(
            text = "Yenile",
            onClick = {},
            leadingIcon = { PantrixIcon(imageVector = PantrixIcons.Refresh, contentDescription = null) },
            tagKey = "refresh"
        )
        PantrixButton(
            text = "Yenile",
            onClick = {},
            enabled = false,
            leadingIcon = { PantrixIcon(imageVector = PantrixIcons.Refresh, contentDescription = null) },
            tagKey = "refresh_disabled"
        )
    }
}

/**
 * Üç kaynak, aynı boyutta ve aynı renkte: bir vektör, bir bitmap ve bir `painter`. Bitmap burada kodla çizildi; bir
 * uygulamada bir kaynaktan ya da bir görsel yükleyiciden gelir.
 *
 * Üçüncü ikonun kaynağı Pantrix'in iki renkli işaretidir, bir drawable (`painterResource(R.drawable.pantrix_mark)`).
 * `PantrixIcon` onu tek renge boyar ve kendi boyutuna getirir. Yanındaki, aynı kaynağın `PantrixImage` ile çizilmiş
 * hâlidir: resim kendi renklerini korur.
 */
@DemoExample(DemoComponent.Icon, "Üç kaynak: vektör, bitmap, painter", uses = ["targetBitmap"])
@Composable
internal fun IconSources() {
    val bitmap = remember { targetBitmap() }
    val logo = painterResource(R.drawable.pantrix_mark)
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixIcon(imageVector = PantrixIcons.Star, contentDescription = null, size = 32.dp, tagKey = "vector")
        PantrixIcon(bitmap = bitmap, contentDescription = null, size = 32.dp, tagKey = "bitmap")
        PantrixIcon(painter = logo, contentDescription = null, size = 32.dp, tagKey = "painter")
        PantrixImage(painter = logo, modifier = Modifier.size(32.dp), contentDescription = null)
    }
}

/**
 * Geriyi ve ileriyi gösteren ikonlar okuma yönünü izler: sağdan sola bir düzende aynalanırlar. Arama merceği ve
 * oynatma üçgeni aynalanmaz: her dilde aynı çizilirler.
 *
 * İki satırda da aynı altı ikon aynı sırayla yazıldı. İkinci satır sağdan sola düzendedir: ikonlar sağdan sola
 * dizilir ve oklar ters yöne bakar; arama ve oynatma ikonları ise olduğu gibi çizilir.
 */
@DemoExample(DemoComponent.Icon, "Sağdan sola aynalanan ikonlar", uses = ["DirectionalIcons"])
@Composable
internal fun IconRightToLeft() {
    DirectionalIcons()
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        DirectionalIcons()
    }
}

/**
 * `PantrixIcons`'taki bütün ikonlar, adlarıyla. Ad kodda yazıldığı gibidir: `PantrixIcons.Check`. Altında "aynalanır"
 * yazanlar sağdan sola düzende ters çevrilir; bu bilgi ikonun kendisinden, `autoMirror` alanından okunur.
 *
 * Adları altlarında yazdığı için ikonlar süstür ve ekran okuyucudan gizlidir.
 */
@DemoExample(DemoComponent.Icon, "Bütün ikonlar", uses = ["ALL_ICONS"])
@Composable
internal fun IconGallery() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)
    ) {
        ALL_ICONS.forEach { icon ->
            Column(
                modifier = Modifier.width(104.dp),
                verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PantrixIcon(imageVector = icon, contentDescription = null, tagKey = icon.name)
                PantrixText(
                    text = icon.name,
                    style = PantrixTheme.typography.caption,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                if (icon.autoMirror) {
                    PantrixText(
                        text = "aynalanır",
                        style = PantrixTheme.typography.caption,
                        color = PantrixTheme.colors.textSecondary
                    )
                }
            }
        }
    }
}

/**
 * İkonun boyutu bir parametre değil, stilidir: `IconStyle` boyut verilmeyen ikonun boyutunu taşır.
 * `ProvidePantrixStyles` onu ağacın bir bölümü için değiştirir; `PantrixTheme`'in `styles` parametresi uygulamanın
 * tamamı için. Burada ilk ikon boyutunu stilden alır, ikincisine `size` verildi: parametre stilin üstündedir.
 */
@DemoExample(DemoComponent.Icon, "Stille varsayılan boyut")
@Composable
internal fun IconStyleOverride() {
    val styles = remember { pantrixStyles(IconStyle.override(IconStyle(size = IconSizeSpec.Fixed(32.dp)))) }
    ProvidePantrixStyles(styles = styles) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixIcon(imageVector = PantrixIcons.Star, contentDescription = null)
            PantrixIcon(imageVector = PantrixIcons.Star, contentDescription = null, size = 16.dp)
        }
    }
}

/** Geriyi ve ileriyi gösteren dört ikon, ve her dilde aynı çizilen iki ikon. */
@Composable
private fun DirectionalIcons() {
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)) {
        PantrixIcon(imageVector = PantrixIcons.ArrowBack, contentDescription = "Geri")
        PantrixIcon(imageVector = PantrixIcons.ChevronBack, contentDescription = "Önceki")
        PantrixIcon(imageVector = PantrixIcons.ChevronForward, contentDescription = "Sonraki")
        PantrixIcon(imageVector = PantrixIcons.ArrowForward, contentDescription = "İleri")
        PantrixIcon(imageVector = PantrixIcons.Search, contentDescription = "Ara")
        PantrixIcon(imageVector = PantrixIcons.Play, contentDescription = "Oynat")
    }
}

/** Kodla çizilmiş 96 piksellik bir bitmap: saydam zeminde bir halka ve ortasında bir nokta. */
private fun targetBitmap(): ImageBitmap {
    val bitmap = ImageBitmap(width = 96, height = 96)
    val canvas = Canvas(bitmap)
    val ring = Paint().apply {
        style = PaintingStyle.Stroke
        strokeWidth = 8f
    }
    canvas.drawCircle(center = Offset(48f, 48f), radius = 36f, paint = ring)
    canvas.drawCircle(center = Offset(48f, 48f), radius = 12f, paint = Paint())
    return bitmap
}

/** `PantrixIcons`'ın ikonları, kütüphanede yazıldıkları sırayla. */
private val ALL_ICONS = listOf(
    PantrixIcons.Check,
    PantrixIcons.Close,
    PantrixIcons.ChevronDown,
    PantrixIcons.ChevronForward,
    PantrixIcons.ChevronBack,
    PantrixIcons.FirstPage,
    PantrixIcons.LastPage,
    PantrixIcons.ArrowBack,
    PantrixIcons.ArrowForward,
    PantrixIcons.Calendar,
    PantrixIcons.Clock,
    PantrixIcons.Refresh,
    PantrixIcons.ZoomOut,
    PantrixIcons.ZoomIn,
    PantrixIcons.FitScreen,
    PantrixIcons.MoreHorizontal,
    PantrixIcons.Minus,
    PantrixIcons.Menu,
    PantrixIcons.Plus,
    PantrixIcons.Info,
    PantrixIcons.Success,
    PantrixIcons.Warning,
    PantrixIcons.Error,
    PantrixIcons.Inbox,
    PantrixIcons.Star,
    PantrixIcons.Folder,
    PantrixIcons.Person,
    PantrixIcons.Search,
    PantrixIcons.Download,
    PantrixIcons.Upload,
    PantrixIcons.File,
    PantrixIcons.Copy,
    PantrixIcons.Eye,
    PantrixIcons.EyeOff,
    PantrixIcons.Pause,
    PantrixIcons.Play,
    PantrixIcons.Image,
    PantrixIcons.ExternalLink,
    PantrixIcons.ChevronUp,
    PantrixIcons.Code,
    PantrixIcons.Settings,
    PantrixIcons.Sun,
    PantrixIcons.Moon,
    PantrixIcons.Clipboard,
    PantrixIcons.History,
    PantrixIcons.Delete,
    PantrixIcons.Share
)

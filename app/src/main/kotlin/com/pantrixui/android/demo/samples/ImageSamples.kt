package com.pantrixui.android.demo.samples

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.image.PantrixImage
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.R
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixPalette

/**
 * Bir resim: bir fotoğraf, bir çizim, bir logo. `PantrixIcon`'dan farkı renklerdir: ikon bulunduğu yerin tek rengine
 * boyanır, resim kendi renklerini korur.
 *
 * Resmi kendisi yüklemez: hazır bir `Painter`, bir `ImageVector` ya da bir `ImageBitmap` alır. Bir drawable'ın
 * `Painter`'ını `painterResource`, vektörünü `ImageVector.vectorResource` verir.
 *
 * - **Üç kaynak.** Bir `Painter`, bir `ImageVector` ya da bir `ImageBitmap`: her biri için bir `PantrixImage` vardır,
 *   öteki parametreleri aynıdır.
 * - **Kendi renkleri.** Resim çevresindeki içerik rengine boyanmaz. Renklerini yalnızca `colorFilter` değiştirir.
 * - **Anlatan ya da süsleyen.** `contentDescription` resmi ekran okuyucuya anlatır. Süs olan resim bunu
 *   `contentDescription = null` ile söyler ve okuyucudan gizlenir.
 * - **Boyut.** Boyutu `modifier` verir. Verilmezse resim kaynağının kendi boyutundadır.
 * - **Sığdırma.** `contentScale` resmin kendisine verilen alana nasıl sığacağını söyler. Varsayılanı `Fit`'tir:
 *   resmin tamamı, oranı korunarak görünür.
 * - **Hizalama.** `alignment` resmin alanın neresinde duracağını söyler; varsayılanı ortasıdır.
 * - **Saydamlık.** `alpha` resmi soluk çizer.
 * - **Örnekleme.** `ImageBitmap` alan biçimde `filterQuality`, bitmap kendi boyutundan büyük ya da küçük çizilirken
 *   nasıl örnekleneceğini söyler.
 * - **Otomasyon.** Resim yalnızca `tagKey` verildiğinde bir test etiketi taşır: `tagKey = "logo"` için `Image_logo`.
 */
@DemoPage(DemoComponent.Image, api = ["PantrixImage"])
internal object ImageDemo

/**
 * En yalın hâli: bir `Painter` ve bir boyut. Resim kendi renkleriyle çizilir ve verilen alana oranını koruyarak
 * sığar.
 *
 * Açıklama verildi: resim ekran okuyucuya ne olduğuyla okunur.
 */
@DemoExample(DemoComponent.Image, "Bir resim")
@Composable
internal fun ImagePlain() {
    PantrixImage(
        painter = painterResource(R.drawable.pantrix_mark),
        modifier = Modifier.size(96.dp),
        contentDescription = "Pantrix UI'ın işareti"
    )
}

/**
 * Boyut verilmeyen resim kaynağının kendi boyutundadır: bu çizim 450dp'lik bir karedir. Bulunduğu yer daha darsa
 * oranını koruyarak oraya sığar.
 *
 * Düğmeye bas: resim görünür; yeniden basınca gizlenir.
 */
@DemoExample(DemoComponent.Image, "Kendi boyutunda")
@Composable
internal fun ImageOwnSize() {
    var showContent by remember { mutableStateOf(false) }
    PantrixButton(
        text = if (showContent) "Resmi gizle" else "Resmi göster",
        onClick = { showContent = !showContent },
        tagKey = "toggle_image"
    )
    AnimatedVisibility(showContent) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            PantrixImage(
                painter = painterResource(R.drawable.pantrix_mark),
                contentDescription = "Pantrix UI'ın işareti",
                tagKey = "pantrix_mark"
            )
        }
    }
}

/**
 * `contentDescription` resmi ekran okuyucuya anlatır: soldaki resim "Pantrix UI'ın işareti" diye okunur. Sağdakinin
 * açıklaması `null`: süs olduğunu söyler ve ekran okuyucudan gizlenir. Bir şey anlatan resme açıklama verilir,
 * yalnızca süsleyen resme `null`.
 *
 * Resim yalnızca `tagKey` verildiğinde bir test etiketi taşır: soldakinin etiketi `Image_logo`'dur, sağdakinin
 * etiketi yoktur.
 */
@DemoExample(DemoComponent.Image, "Anlatan resim ve süs")
@Composable
internal fun ImageDescribedAndDecorative() {
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl)) {
        PantrixImage(
            painter = painterResource(R.drawable.pantrix_mark),
            modifier = Modifier.size(64.dp),
            contentDescription = "Pantrix UI'ın işareti",
            tagKey = "logo"
        )
        PantrixImage(
            painter = painterResource(R.drawable.pantrix_mark),
            modifier = Modifier.size(64.dp),
            contentDescription = null
        )
    }
}

/**
 * `contentScale` resmin kendisine verilen alana nasıl sığacağını söyler. Üç alan aynı boyda, 120'ye 72 dp; resim
 * karedir.
 *
 * `Fit` (varsayılan) resmin tamamını gösterir, yanlarda boşluk kalır. `Crop` alanı doldurur, taşan üstü ve altı
 * kesilir. `FillBounds` alanı doldurmak için resmi gerer, oranı bozulur.
 *
 * Öteki değerler de verilebilir: `Inside` yalnızca alandan büyük bir resmi küçültür, `None` resmi hiç ölçeklemez.
 */
@DemoExample(DemoComponent.Image, "Sığdırma")
@Composable
internal fun ImageContentScale() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        listOf(
            "Fit" to ContentScale.Fit,
            "Crop" to ContentScale.Crop,
            "FillBounds" to ContentScale.FillBounds
        ).forEach { (name, scale) ->
            Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
                PantrixImage(
                    painter = painterResource(R.drawable.pantrix_mark),
                    modifier = Modifier
                        .size(width = 120.dp, height = 72.dp)
                        .background(PantrixTheme.colors.neutral.container),
                    contentScale = scale,
                    contentDescription = null
                )
                PantrixText(
                    text = name,
                    style = PantrixTheme.typography.footnote,
                    color = PantrixTheme.colors.textSecondary
                )
            }
        }
    }
}

/**
 * `alignment` resmin alanın neresinde duracağını söyler; varsayılanı ortasıdır. Burada resim alana `Fit` ile sığıyor
 * ve yanlarda yer kalıyor: `CenterStart` resmi satırın başladığı yana, `CenterEnd` bittiği yana yaslar.
 *
 * `Crop` ile kırpılan bir resimde `alignment` hangi parçanın görüneceğini seçer.
 */
@DemoExample(DemoComponent.Image, "Hizalama")
@Composable
internal fun ImageAlignment() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        listOf(
            "CenterStart" to Alignment.CenterStart,
            "Center" to Alignment.Center,
            "CenterEnd" to Alignment.CenterEnd
        ).forEach { (name, alignment) ->
            Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
                PantrixImage(
                    painter = painterResource(R.drawable.pantrix_mark),
                    modifier = Modifier
                        .size(width = 120.dp, height = 72.dp)
                        .background(PantrixTheme.colors.neutral.container),
                    alignment = alignment,
                    contentDescription = null
                )
                PantrixText(
                    text = name,
                    style = PantrixTheme.typography.footnote,
                    color = PantrixTheme.colors.textSecondary
                )
            }
        }
    }
}

/**
 * Resim kendi renklerini korur; onları `colorFilter` değiştirir. Sırayla: resmin kendisi, `ColorFilter.tint` ile tek
 * bir renge boyanmış hâli, doygunluğu sıfıra indiren bir renk matrisiyle gri tonlu hâli ve `alpha = 0.4f` ile soluk
 * hâli.
 */
@DemoExample(DemoComponent.Image, "Renk süzgeci ve saydamlık")
@Composable
internal fun ImageColorFilterAndAlpha() {
    val painter = painterResource(R.drawable.pantrix_mark)
    val grayscale = remember { ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        PantrixImage(painter = painter, modifier = Modifier.size(64.dp), contentDescription = null)
        PantrixImage(
            painter = painter,
            modifier = Modifier.size(64.dp),
            colorFilter = ColorFilter.tint(PantrixTheme.colors.textSecondary),
            contentDescription = null
        )
        PantrixImage(painter = painter, modifier = Modifier.size(64.dp), colorFilter = grayscale, contentDescription = null)
        PantrixImage(painter = painter, modifier = Modifier.size(64.dp), alpha = 0.4f, contentDescription = null)
    }
}

/**
 * İkinci biçim bir `ImageVector` alır ve vektörün kendi renklerini çizer: ilk resim iki renkli bir çizim, bir
 * drawable'dan okunmuş vektör (`ImageVector.vectorResource`).
 *
 * `PantrixIcons.Star` siyah çizilmiş bir ikondur. `PantrixImage` onu olduğu gibi, siyah çizer; koyu temada zeminden
 * zor ayrılır. Yanındaki `PantrixIcon` aynı vektörü bulunduğu yerin içerik rengine boyar. Tek renkli bir işaret
 * `PantrixIcon` ile, kendi renkleri olan bir çizim `PantrixImage` ile çizilir; bir resmi boyamak gerekirse
 * `colorFilter` verilir, sondaki gibi.
 */
@DemoExample(DemoComponent.Image, "Bir vektörden: ikonla farkı")
@Composable
internal fun ImageFromAVector() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixImage(
            imageVector = ImageVector.vectorResource(R.drawable.pantrix_mark),
            modifier = Modifier.size(48.dp),
            contentDescription = "Pantrix UI'ın işareti"
        )
        PantrixImage(
            imageVector = PantrixIcons.Star,
            modifier = Modifier.size(48.dp),
            contentDescription = "Yıldız, resim olarak",
            tagKey = "star_image"
        )
        PantrixIcon(
            imageVector = PantrixIcons.Star,
            contentDescription = "Yıldız, ikon olarak",
            size = 48.dp,
            tagKey = "star_icon"
        )
        PantrixImage(
            imageVector = PantrixIcons.Star,
            modifier = Modifier.size(48.dp),
            contentDescription = "Yıldız, boyanmış resim olarak",
            colorFilter = ColorFilter.tint(ownColors().color)
        )
    }
}

/**
 * Üçüncü biçim bir `ImageBitmap` alır ve kendine ait bir parametresi vardır: `filterQuality`, bitmap kendi boyutundan
 * büyük ya da küçük çizilirken nasıl örnekleneceğini söyler.
 *
 * Buradaki bitmap sekize sekiz piksellik bir dama tahtası ve 96dp'ye büyütülüyor. Soldakine `FilterQuality.None`
 * verildi: pikseller keskin kalır. Sağdaki varsayılanda: pikseller kenarlarında birbirine karışır.
 */
@DemoExample(DemoComponent.Image, "Bir bitmap'ten ve örnekleme", uses = ["imageCheckerboard"])
@Composable
internal fun ImageFromABitmap() {
    val checkerboard = remember { imageCheckerboard() }
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl)) {
        PantrixImage(
            bitmap = checkerboard,
            modifier = Modifier.size(96.dp),
            contentDescription = "Dama tahtası, keskin pikseller",
            filterQuality = FilterQuality.None,
            tagKey = "checkerboard_sharp"
        )
        PantrixImage(
            bitmap = checkerboard,
            modifier = Modifier.size(96.dp),
            contentDescription = "Dama tahtası, yumuşatılmış pikseller",
            tagKey = "checkerboard_smooth"
        )
    }
}

/**
 * Resmin şekil, zemin ya da iç boşluk parametresi yoktur: üçünü de `modifier` verir. Burada `clip` alanı keser,
 * `background` kesilen alanı boyar, `padding` resmi kenarlardan içeri alır.
 *
 * Soldaki bir daire (`shapes.full`), sağdaki yuvarlak köşeli bir kare (`shapes.lg`).
 */
@DemoExample(DemoComponent.Image, "Şekil ve zemin")
@Composable
internal fun ImageShapeAndGround() {
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl)) {
        PantrixImage(
            painter = painterResource(R.drawable.pantrix_mark),
            modifier = Modifier
                .size(72.dp)
                .clip(PantrixTheme.shapes.full)
                .background(PantrixTheme.colors.neutral.container)
                .padding(PantrixTheme.spacing.md),
            contentDescription = "Pantrix UI'ın işareti"
        )
        PantrixImage(
            painter = painterResource(R.drawable.pantrix_mark),
            modifier = Modifier
                .size(72.dp)
                .clip(PantrixTheme.shapes.lg)
                .background(PantrixTheme.colors.neutral.container)
                .padding(PantrixTheme.spacing.md),
            contentDescription = "Pantrix UI'ın işareti"
        )
    }
}

/**
 * Bir başlığın arkasındaki soluk logo gibi: resim yüzeyi `fillMaxSize()` ile kaplar, `ContentScale.Crop` taşan
 * kısmını keser, `alpha` onu yazının arkasında soluk bırakır.
 *
 * Açıklaması `null`'dır: süstür, ekran okuyucu yalnızca yazıyı okur.
 */
@DemoExample(DemoComponent.Image, "Bir içeriğin arkasında, süs olarak")
@Composable
internal fun ImageBehindContent() {
    PantrixSurface(
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth().height(120.dp),
        color = PantrixTheme.colors.primary.container,
        shape = PantrixTheme.shapes.lg
    ) {
        PantrixImage(
            painter = painterResource(R.drawable.pantrix_mark),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.25f,
            contentDescription = null
        )
        PantrixText(
            text = "Pantrix UI",
            modifier = Modifier.align(Alignment.Center),
            style = PantrixTheme.typography.title
        )
    }
}

/** Sekize sekiz piksellik bir dama tahtası: büyütülünce örneklemenin ne yaptığı görülsün diye bu kadar küçük. */
private fun imageCheckerboard(): ImageBitmap {
    val bitmap = ImageBitmap(width = 8, height = 8)
    val canvas = Canvas(bitmap)
    val paint = Paint()
    for (row in 0 until 8) {
        for (column in 0 until 8) {
            val dark = (row + column) % 2 == 0
            paint.color = if (dark) PantrixPalette.Violet.shade600 else PantrixPalette.Violet.shade100
            canvas.drawRect(
                left = column.toFloat(),
                top = row.toFloat(),
                right = column + 1f,
                bottom = row + 1f,
                paint = paint
            )
        }
    }
    return bitmap
}

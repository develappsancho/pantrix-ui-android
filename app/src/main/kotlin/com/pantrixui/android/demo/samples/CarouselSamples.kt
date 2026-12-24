package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.data.carousel.CarouselColors
import com.pantrixui.android.components.data.carousel.CarouselControls
import com.pantrixui.android.components.data.carousel.CarouselIndicator
import com.pantrixui.android.components.data.carousel.CarouselPlacement
import com.pantrixui.android.components.data.carousel.CarouselStyle
import com.pantrixui.android.components.data.carousel.PantrixCarousel
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColor

/**
 * Yan yana duran slaytlar, biri ekranda: öne çıkanlar, bir resim galerisi, adım adım bir tanıtım. Kaydırmak slaydı
 * çevirir; altındaki noktalar nerede olunduğunu söyler.
 *
 * Hangi slaydın ekranda olduğu ekranın durumudur: carousel'e slaydın sırası verilir (`currentPage`), kaydırma nerede
 * bittiğini geri bildirir (`onPageChange`). Düğmeler, noktalar ve ok tuşları kendiliğinden bir şey çevirmez; istenen
 * slaydı bildirir.
 *
 * - **Göstergeler.** Altında noktalar, bir sayaç ("2 / 4") ya da hiçbiri: `CarouselStyle.indicator`.
 * - **Önceki ve sonraki düğmeleri.** Parmakla slaytları kaydırmak çevirir ve düğmeler görünmez. Bir fare carousel'in
 *   üstündeyken ya da ekran takılı bir klavyeyle kullanılırken göstergenin iki yanında dururlar. `CarouselStyle.controls`
 *   onları hep gösterir (`CarouselControls.Always`) ya da hiç göstermez.
 * - **Komşu slaytlar.** `peek` ile iki yandaki slaytların kenarı görünür: bir kaydırmayla gelecek olan şimdiden
 *   bellidir.
 * - **Dönen slaytlar.** `loop` ile sondan sonra ilki gelir.
 * - **Kendiliğinden ilerleme.** `autoAdvanceMillis` ile carousel kendiliğinden ilerler; okuyucu bir slaydı tutarken,
 *   fare üstündeyken ve klavyeyle gelinen odak içindeyken bekler. Noktaların yanındaki düğme onu durdurur ve yeniden
 *   başlatır. Hareketin azaltıldığı temada kendiliğinden ilerlemez.
 * - **Slaydın üstünde.** `CarouselPlacement.Overlaid` düğmeleri ve noktaları slaydın üstüne, kendi dolgusuna koyar:
 *   bir galeride yer kaplamazlar.
 * - **Yükseklik.** Yükseklik verilen carousel'in slaytları noktalardan kalan yeri doldurur. Verilmeyen, ekrandaki
 *   slaydın yüksekliğindedir ve bir slayttan ötekine geçerken sıçramadan değişir.
 * - **Klavye.** Slaytlar tek bir duraktır: ok tuşları çevirir, Home ve End başa ve sona götürür.
 * - **Dokunma.** Noktalar parmak için tek bir hedeftir: sol yarısı bir geri, sağ yarısı bir ileri götürür; sağdan sola
 *   düzende yarılar yer değiştirir.
 * - **Ekran okuyucu.** Nerede olunduğunu her değişimde söyler: "Slayt 2 / 4". Kendiliğinden ilerleyen carousel her
 *   geçişte araya girmez.
 */
@DemoPage(
    DemoComponent.Carousel,
    api = [
        "PantrixCarousel",
        "CarouselStyle",
        "CarouselIndicator",
        "CarouselControls",
        "CarouselPlacement",
        "CarouselColors"
    ]
)
internal object CarouselDemo

/**
 * En yalın hâli: dört slayt ve altında noktalar. Slaydın sırası ekranın durumudur; carousel onu `currentPage` ile alır
 * ve kaydırma bittiğinde `onPageChange` ile geri bildirir. Altındaki satır aynı durumu okur.
 *
 * Yükseklik carousel'e verildi (180dp): slaytlar, noktalardan kalan yeri doldurur. Düğme yok: kaydırmak ya da
 * noktaların bir yarısına dokunmak yeter.
 */
@DemoExample(DemoComponent.Carousel, "Öne çıkanlar: noktalarla", uses = ["CarouselSlide"])
@Composable
internal fun CarouselFeatured() {
    var slide by rememberSaveable { mutableIntStateOf(0) }
    PantrixCarousel(
        pageCount = TITLES.size,
        currentPage = slide,
        onPageChange = { slide = it },
        modifier = Modifier.height(180.dp),
        contentDescription = "Öne çıkanlar",
        tagKey = "featured"
    ) { index ->
        CarouselSlide(index, modifier = Modifier.fillMaxSize())
    }
    PantrixText(text = "Ekranda: ${TITLES[slide]}", color = PantrixTheme.colors.textSecondary)
}

/**
 * `peek = 24.dp` ile slaytların iki yanında komşuları görünür: bir kaydırmayla gelecek olan şimdiden bellidir.
 * `indicator = CarouselIndicator.Count` noktaların yerine bir sayaç yazar; `controls = CarouselControls.Always`
 * sayacın iki yanına önceki ve sonraki düğmelerini koyar.
 */
@DemoExample(DemoComponent.Carousel, "Komşuları görünen kartlar, sayaçla ve düğmelerle")
@Composable
internal fun CarouselOffers() {
    var slide by rememberSaveable { mutableIntStateOf(1) }
    PantrixCarousel(
        pageCount = TITLES.size,
        currentPage = slide,
        onPageChange = { slide = it },
        contentDescription = "Teklifler",
        style = CarouselStyle(
            peek = 24.dp,
            indicator = CarouselIndicator.Count,
            controls = CarouselControls.Always
        ),
        tagKey = "offers"
    ) { index ->
        CarouselSlide(index, modifier = Modifier.fillMaxWidth().height(96.dp))
    }
}

/**
 * Kaydırılmayan bir tanıtım: `swipeEnabled = false`, gösterge ve düğmeler de kapalı. Adımlar yalnızca "Devam" ile
 * ilerler. Hangi adımda olunduğu ekranın kendi durumudur; düğme onu bir artırır, carousel oraya döner.
 */
@DemoExample(DemoComponent.Carousel, "Kendi düğmesiyle ilerleyen tanıtım")
@Composable
internal fun CarouselIntroduction() {
    var step by rememberSaveable { mutableIntStateOf(0) }
    val last = STEPS.lastIndex
    PantrixCarousel(
        pageCount = STEPS.size,
        currentPage = step,
        onPageChange = { step = it },
        swipeEnabled = false,
        contentDescription = "Tanıtım",
        style = CarouselStyle(indicator = CarouselIndicator.None, controls = CarouselControls.Never),
        tagKey = "introduction"
    ) { index ->
        PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
            PantrixText(text = STEPS[index], modifier = Modifier.padding(PantrixTheme.spacing.lg))
        }
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixButton(
            text = if (step == last) "Baştan" else "Devam",
            onClick = { step = if (step == last) 0 else step + 1 },
            variant = ButtonVariant.Soft,
            size = ButtonSize.Small,
            tagKey = "introduction_next"
        )
        PantrixText(text = "Adım ${step + 1} / ${STEPS.size}", color = PantrixTheme.colors.textSecondary)
    }
}

/**
 * Temanın zemini olmayan bir dolgunun üstünde carousel. Renk verilmedi: dolgu, üstüne ne renkle yazıldığını söyler.
 * Ekrandaki slaydın noktası ve düğmeler o renkte, öteki noktalar onun bir payındadır.
 */
@DemoExample(DemoComponent.Carousel, "Bir dolgunun üstünde")
@Composable
internal fun CarouselOnAFill() {
    var slide by rememberSaveable { mutableIntStateOf(0) }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), color = PantrixTheme.colors.primary.color) {
        PantrixCarousel(
            pageCount = 3,
            currentPage = slide,
            onPageChange = { slide = it },
            modifier = Modifier.padding(PantrixTheme.spacing.md),
            contentDescription = "Dolgu üstünde",
            style = CarouselStyle(controls = CarouselControls.Always),
            tagKey = "filled"
        ) { index ->
            CarouselSlide(index, modifier = Modifier.fillMaxWidth().height(72.dp))
        }
    }
}

/**
 * Resim galerisi gibi: `loop` ile slaytlar döner, `autoAdvanceMillis` ile altı saniyede bir kendiliğinden ilerler.
 * `placement = CarouselPlacement.Overlaid` düğmeleri ve noktaları slaydın üstüne, carousel'in kendi dolgusuna koyar
 * (açık temada koyu, koyu temada açık); yer kaplamazlar.
 *
 * Noktaların yanındaki düğme dönmeyi durdurur ve yeniden başlatır. Bir slaydı tutarken, fare üstündeyken ve klavyeyle
 * gelinen odak içindeyken carousel kendiliğinden bekler; bir basışın bir düğmede bıraktığı odak onu bekletmez.
 */
@DemoExample(DemoComponent.Carousel, "Kendiliğinden dönen galeri")
@Composable
internal fun CarouselGallery() {
    var slide by rememberSaveable { mutableIntStateOf(0) }
    PantrixCarousel(
        pageCount = TITLES.size,
        currentPage = slide,
        onPageChange = { slide = it },
        modifier = Modifier.height(200.dp),
        contentDescription = "Galeri",
        loop = true,
        autoAdvanceMillis = GALLERY_MILLIS,
        style = CarouselStyle(controls = CarouselControls.Always, placement = CarouselPlacement.Overlaid),
        tagKey = "gallery"
    ) { index ->
        CarouselSlide(index, modifier = Modifier.fillMaxSize())
    }
}

/**
 * Slaytların yüksekliği birbirinden farklı ve carousel'e yükseklik verilmemiş. Carousel ekrandaki slaydın
 * yüksekliğindedir; bir slayttan ötekine geçerken yüksekliği de onunla birlikte, sıçramadan değişir. Altındaki satır
 * bunu gösterir: slaytla birlikte aşağı ve yukarı kayar.
 */
@DemoExample(DemoComponent.Carousel, "Farklı yükseklikte slaytlar")
@Composable
internal fun CarouselNotes() {
    var slide by rememberSaveable { mutableIntStateOf(0) }
    PantrixCarousel(
        pageCount = NOTES.size,
        currentPage = slide,
        onPageChange = { slide = it },
        contentDescription = "Notlar",
        loop = true,
        tagKey = "notes"
    ) { index ->
        PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
            PantrixText(text = NOTES[index], modifier = Modifier.padding(PantrixTheme.spacing.lg))
        }
    }
    PantrixText(
        text = "Bu satır, slaytların yüksekliğiyle birlikte yer değiştirir.",
        color = PantrixTheme.colors.textSecondary
    )
}

/**
 * Kendi renkleriyle: `CarouselColors` noktaları, noktaların izini, düğmeleri ve slaytın üstündeki örtüyü boyar. Burada
 * noktalar markanın değil başarının rengindedir; verilmeyen her renk temanınkidir.
 */
@DemoExample(DemoComponent.Carousel, "Kendi renkleriyle", uses = ["CarouselSlide"])
@Composable
internal fun CarouselOwnColors() {
    var slide by rememberSaveable { mutableIntStateOf(0) }
    PantrixCarousel(
        pageCount = TITLES.size,
        currentPage = slide,
        onPageChange = { slide = it },
        modifier = Modifier.height(160.dp),
        colors = CarouselColors(
            indicator = PantrixTheme.colors.success.color,
            indicatorTrack = PantrixTheme.colors.success.container,
            control = PantrixTheme.colors.success.color
        ),
        contentDescription = "Öne çıkanlar",
        tagKey = "green"
    ) { index ->
        CarouselSlide(index, modifier = Modifier.fillMaxSize())
    }
}

/** Bir slayt: temanın yumuşak dolgularından birinde, ortasında adı yazan bir kart. */
@Composable
private fun CarouselSlide(
    index: Int,
    modifier: Modifier = Modifier
) {
    val role = roles()[index % ROLES]
    PantrixSurface(modifier = modifier, color = role.container, contentColor = role.onContainer) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            PantrixText(text = TITLES[index % TITLES.size], style = PantrixTheme.typography.title)
        }
    }
}

@Composable
private fun roles(): List<PantrixColor> {
    val colors = PantrixTheme.colors
    return listOf(colors.info, colors.success, colors.warning, colors.danger)
}

private const val ROLES = 4

private val TITLES = listOf("Yeni gelenler", "Haftanın seçimi", "İndirimdekiler", "Son fırsat")

/** Galerinin bir slaytta kaldığı süre: okumaya yetecek kadar. */
private const val GALLERY_MILLIS = 6_000

private val NOTES = listOf(
    "Kısa bir not.",
    "Daha uzun bir not: birkaç satır sürer, çünkü anlatacak daha çok şeyi vardır. Carousel bu slayda gelirken " +
        "yüksekliği de yavaş yavaş artar; altındaki satır aşağı kayar.",
    "Orta boy bir not, iki satır kadar tutar ve öncekinden kısadır."
)

private val STEPS = listOf(
    "Pantrix'e hoş geldin. Bu tanıtım üç adım sürer.",
    "Bileşenler telefonda, tablette ve katlanan telefonda aynı tasarım dilini konuşur.",
    "Hazırsın: bileşen listesine dönüp birini açabilirsin."
)

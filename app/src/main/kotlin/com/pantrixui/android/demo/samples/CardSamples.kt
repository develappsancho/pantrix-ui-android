package com.pantrixui.android.demo.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.card.CardColors
import com.pantrixui.android.components.container.card.CardStyle
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.container.card.PantrixCardSkeleton
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.image.PantrixImage
import com.pantrixui.android.components.elements.skeleton.SkeletonColors
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.components.overlay.snackbar.LocalPantrixSnackbars
import com.pantrixui.android.demo.R
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Tek bir konuyu toplayan kapsayıcı: kendi yüzeyinde bir başlık, bir gövde ve eylemler, üstlerinde kenardan kenara
 * duran bir görsel. Bir sipariş, bir makale, bir ayar grubu.
 *
 * Kart en geniş parçası kadar geniştir. Genişlik verildiğinde, çoğunlukla `fillMaxWidth()` ile, görseli o genişliğe
 * yayılır ve eylemleri kartın bitiş kenarına yaslanır.
 *
 * - **Üç varyant.** `variant` kartın durduğu yerden nasıl ayrıldığını söyler: `Elevated` bir gölgeyle, `Filled` bir
 *   dolguyla, `Outlined` ince bir kenarla.
 * - **Yuvalar.** `header` gövdenin üstünde, `footer` altında durur; `media` hepsinin üstünde, kartın iç boşluğunu
 *   almadan kenardan kenara çizilir. Gövdedeki satırların arasında temanın küçük boşluğu (`spacing.sm`) vardır.
 * - **Yükseklik.** Yükseklik verilen kartın gövdesi onu doldurur: `footer` kartın dibinde durur ve gövdede `weight`
 *   alan bir çocuk aradaki yeri alır. Bir satırın kartları böylece aynı boyda olur.
 * - **Tek bir düğme.** `onClick` verilen kartın tamamı tek bir düğmedir: ekran okuyucu tek bir hedef duyar.
 *   `footer`'daki bir düğme kendi basışını korur.
 * - **Basılamayan kart.** `onClick`'i olan ve `enabled`'ı false olan kart, içindekilere temanın devre dışı rengini
 *   verir; kendi rengini veren bir çocuk onu korur.
 * - **İçerik rengi.** Temanın `surface`'ı üstünde, yani `Elevated` ve `Outlined` kartta, kart içindekilere renk vermez:
 *   her çocuk kendi varsayılanıyla çizilir. `Filled` kart ve bir rolün dolgusu verilen kart, o dolguda okunan rengi
 *   verir.
 * - **Kendi renkleri.** `CardColors` dolguyu, içeriğin rengini ve kenarı verir; verilmeyen varyantınki kalır.
 * - **Köşeler ve gölge.** İkisi de stilden gelir (`CardStyle`): orta köşe ve `Elevated` kartın altında 2dp gölge.
 * - **İskelet.** `PantrixCardSkeleton` verisi gelmemiş bir kartın yerini tutar: kartın kendi yüzeyi, içinde başlığın,
 *   satırların ve düğmelerin yerinde çubuklar. Ekran okuyucuya bir kez, kartın tamamı için duyurulur.
 * - **Otomasyon.** `tagKey` karta `Card_<tagKey>` etiketini verir; bir basış, varyantıyla birlikte `Card` olayı olarak
 *   bildirilir.
 */
@DemoPage(
    DemoComponent.Card,
    api = ["PantrixCard", "PantrixCardSkeleton", "CardVariant", "CardStyle", "CardColors"]
)
internal object CardDemo

/**
 * En az yazılan hâli: bir `PantrixCard` ve gövdesi. Varyant verilmedi, `Elevated`'dır. Gövdedeki satırlar alt alta
 * durur, aralarında temanın küçük boşluğu vardır.
 *
 * İlk karta genişlik verilmedi: en geniş satırı kadar geniştir. İkincisine `fillMaxWidth()` verildi ve bulunduğu yeri
 * doldurur.
 */
@DemoExample(DemoComponent.Card, "En yalın hâli")
@Composable
internal fun CardPlain() {
    PantrixCard {
        PantrixText(text = "Haftalık özet", style = PantrixTheme.typography.title)
        PantrixText(text = "Üç yeni sipariş, bir iade")
    }
    PantrixCard(modifier = Modifier.fillMaxWidth()) {
        PantrixText(text = "Aylık özet", style = PantrixTheme.typography.title)
        PantrixText(text = "Genişlik verildi: kart bulunduğu yeri doldurur")
    }
}

/**
 * `variant` kartın durduğu yerden nasıl ayrıldığını seçer. `Elevated` temanın `surface` rengindedir ve bir gölgeyle
 * yükselir. `Filled` yükselmez, nötr rolün dolgusuyla ayrılır: zaten yükselmiş bir yüzeyin üstündeki kart içindir.
 * `Outlined` temanın `divider` renginde ince bir kenarla çevrilir: çok gölgenin gürültüye dönüştüğü sık kart listeleri
 * içindir.
 */
@DemoExample(DemoComponent.Card, "Üç varyant")
@Composable
internal fun CardVariants() {
    PantrixCard(modifier = Modifier.fillMaxWidth(), variant = CardVariant.Elevated) {
        PantrixText(text = "Yükseltilmiş kart", style = PantrixTheme.typography.title)
        PantrixText(text = "Varsayılan varyant: gölgeyle ayrılır")
    }
    PantrixCard(modifier = Modifier.fillMaxWidth(), variant = CardVariant.Filled) {
        PantrixText(text = "Dolgulu kart", style = PantrixTheme.typography.title)
        PantrixText(text = "Gölge yerine renkle ayrılır")
    }
    PantrixCard(modifier = Modifier.fillMaxWidth(), variant = CardVariant.Outlined) {
        PantrixText(text = "Kenarlı kart", style = PantrixTheme.typography.title)
        PantrixText(text = "İnce bir kenarla ayrılır")
    }
}

/**
 * Kartın üç yuvası. `media` en üstte, başlığın da üstünde durur ve kartın iç boşluğunu almaz: kartın kenarlarına kadar
 * uzanır, köşelerini kart keser. `header` gövdenin üstündedir, çoğunlukla kartın başlığıdır. `footer` eylemleri bir
 * satırda, kartın bitiş kenarında toplar; ana eylem sonda durur.
 *
 * Karta genişlik verildiği için görsel o genişliğe yayılır ve eylemler bitiş kenarına yaslanır.
 */
@DemoExample(DemoComponent.Card, "Görsel, başlık ve eylemler")
@Composable
internal fun CardSlots() {
    PantrixCard(
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        header = {
            PantrixText(
                text = "Jetpack Compose",
                style = PantrixTheme.typography.title,
                role = TextRole.Heading(level = 3)
            )
        },
        media = {
            PantrixImage(
                painter = painterResource(R.drawable.pantrix_mark),
                modifier = Modifier.height(140.dp).background(PantrixTheme.colors.info.container),
                contentDescription = null
            )
        },
        footer = {
            PantrixButton(text = "Sonra", onClick = {}, variant = ButtonVariant.Text, tagKey = "article_later")
            PantrixButton(text = "Oku", onClick = {}, tagKey = "article_read")
        },
        tagKey = "article"
    ) {
        PantrixText(text = "Telefon, tablet ve katlanan telefon için tek bir tasarım sistemi.")
    }
}

/**
 * Bir satırdaki kartlar en uzununun boyunda: satıra `height(IntrinsicSize.Min)`, her karta `weight(1f)` ve
 * `fillMaxHeight()` verildi. Yükseklik verilen kartın gövdesi onu doldurur: `footer` kartın dibinde durur, kısa
 * açıklamalı planın düğmesi de. Gövdede `Modifier.weight(1f)` alan bir çocuk aradaki yeri alır ve fiyatı düğmenin
 * üstüne iter.
 *
 * Yükseklik verilmeyen bir kart içindekiler kadar uzundur ve `footer` gövdenin hemen altında durur.
 */
@DemoExample(DemoComponent.Card, "Bir satırda aynı boyda")
@Composable
internal fun CardsOfOneHeight() {
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        PLANS.forEach { plan ->
            PantrixCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                variant = CardVariant.Outlined,
                footer = { PantrixButton(text = "Seç", onClick = {}, tagKey = "plan_${plan.key}") },
                tagKey = "plan_${plan.key}"
            ) {
                PantrixText(text = plan.name, style = PantrixTheme.typography.title)
                PantrixText(text = plan.summary, color = PantrixTheme.colors.textSecondary)
                Spacer(Modifier.weight(1f))
                PantrixText(text = plan.price, style = PantrixTheme.typography.callout)
            }
        }
    }
}

/** Bir plan: adı, ne için olduğu ve fiyatı. */
private class Plan(val key: String, val name: String, val summary: String, val price: String)

private val PLANS = listOf(
    Plan("solo", "Tek kişi", "Bir uygulama için.", "Ücretsiz"),
    Plan("team", "Ekip", "Beş kişiye kadar bir ekip, ortak bir tema ve paylaşılan bileşenler için.", "Aylık 400 ₺")
)

/**
 * `onClick` verilen kartın tamamı tek bir düğmedir. Bir şey açan kartı kurmanın erişilebilir yolu budur: ekran okuyucu
 * tek bir hedef duyar, kartın yazısıyla ya da verildiyse `contentDescription` ile. İlk karta bas: uygulamanın
 * snackbar'ı haber verir.
 *
 * İkinci kartın `enabled`'ı false: basılamaz ve içindekilere temanın devre dışı rengini verir; basılamadığını
 * yazısının bu rengi söyler. `onClick`'i olmayan bir kart `enabled`'a bakmaz.
 */
@DemoExample(DemoComponent.Card, "Tamamı tek bir düğme")
@Composable
internal fun CardAsAButton() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    PantrixCard(
        modifier = Modifier.fillMaxWidth(),
        variant = CardVariant.Outlined,
        onClick = { scope.launch { snackbars?.show(message = "Sipariş #1043 açıldı", tagKey = "order_opened") } },
        contentDescription = "Sipariş 1043'ü aç",
        tagKey = "order_1043"
    ) {
        PantrixText(text = "Sipariş #1043", style = PantrixTheme.typography.title)
        PantrixText(text = "Kartın tamamı tek bir düğme", color = PantrixTheme.colors.textSecondary)
    }
    PantrixCard(
        modifier = Modifier.fillMaxWidth(),
        variant = CardVariant.Outlined,
        onClick = {},
        enabled = false,
        tagKey = "order_1039"
    ) {
        PantrixText(text = "Sipariş #1039", style = PantrixTheme.typography.title)
        PantrixText(text = "İptal edildi, açılamaz")
    }
}

/**
 * `colors` karta varyantının değil, verilen renkleri verir; verilmeyen alan varyantınki kalır.
 *
 * İlk karta yalnızca dolgu verildi ve o dolgu temanın bir rolünün rengi: tema, üstünde okunan rengi kendisi eşleştirir.
 * İkincinin dolgusu temanın hiçbir rolünde yok, uygulamanın kendi moru: üstünde ne okunacağını tema bilemez, `content`
 * de verilir. Üçüncü `Outlined` kartın yalnızca kenarı değişti.
 */
@DemoExample(DemoComponent.Card, "Kendi renkleriyle")
@Composable
internal fun CardOwnColors() {
    val own = ownColors()
    PantrixCard(
        modifier = Modifier.fillMaxWidth(),
        variant = CardVariant.Filled,
        colors = CardColors(container = PantrixTheme.colors.info.container)
    ) {
        PantrixText(text = "Yeni özellik", style = PantrixTheme.typography.title)
        PantrixText(text = "Yalnızca dolgu verildi, yazının rengini tema eşleştirdi")
    }
    PantrixCard(
        modifier = Modifier.fillMaxWidth(),
        variant = CardVariant.Filled,
        colors = CardColors(container = own.container, content = own.onContainer),
        tagKey = "own_colors"
    ) {
        PantrixText(text = "Üyelik", style = PantrixTheme.typography.title)
        PantrixText(text = "Dolgu da içeriğin rengi de verildi")
    }
    PantrixCard(
        modifier = Modifier.fillMaxWidth(),
        variant = CardVariant.Outlined,
        colors = CardColors(border = own.color)
    ) {
        PantrixText(text = "Seçili plan", style = PantrixTheme.typography.title)
        PantrixText(text = "Yalnızca kenarın rengi verildi")
    }
}

/**
 * `shape` tek bir kartın köşelerini değiştirir ve stilin köşesinin önüne geçer. `contentPadding` başlığın, gövdenin ve
 * eylemlerin çevresindeki boşluktur; varsayılanı `spacing.lg`'dir, ikinci kartta `spacing.sm` verildi.
 *
 * `style` kartın geometrisini değiştirir: son kartta `CardStyle(elevation = 8.dp)` ile daha derin bir gölge. Yalnızca
 * verilen alan değişir: kartın köşesi stilin orta köşesi kalır.
 */
@DemoExample(DemoComponent.Card, "Şekil, iç boşluk ve stil")
@Composable
internal fun CardShapePaddingAndStyle() {
    PantrixCard(modifier = Modifier.fillMaxWidth(), shape = PantrixTheme.shapes.none) {
        PantrixText(text = "Köşeli", style = PantrixTheme.typography.title)
        PantrixText(text = "shape = PantrixTheme.shapes.none")
    }
    PantrixCard(
        modifier = Modifier.fillMaxWidth(),
        variant = CardVariant.Outlined,
        contentPadding = PaddingValues(PantrixTheme.spacing.sm)
    ) {
        PantrixText(text = "Dar iç boşluk", style = PantrixTheme.typography.title)
        PantrixText(text = "contentPadding = PaddingValues(PantrixTheme.spacing.sm)")
    }
    PantrixCard(modifier = Modifier.fillMaxWidth(), style = CardStyle(elevation = 8.dp)) {
        PantrixText(text = "Daha derin gölge", style = PantrixTheme.typography.title)
        PantrixText(text = "style = CardStyle(elevation = 8.dp)")
    }
}

/**
 * "Yenile"ye bas: iki kart iki saniyeliğine iskeletleriyle yer değiştirir. `PantrixCardSkeleton` bir karta benzetilerek
 * çizilmez, kartın kendi şekli, dolgusu, gölgesi, iç boşluğu ve aralıklarıyla kurulur. Çubukları, yerini tuttukları
 * şeyin kapladığı yeri kaplar: veri gelince kartın yüksekliği değişmez ve altındaki hiçbir şey yerinden oynamaz.
 *
 * İskelet kartın içinde ne olduğunu bilemez: `showHeader`, `lines`, `footerButtons` ve `mediaHeight` yerine geçtiği
 * karta göre verilir. İlk kartın bir başlığı, bir satırı ve iki düğmesi var: `lines = 1`, `footerButtons = 2`.
 *
 * "Kampanya" kartının dolgusu ve içeriğinin rengi dışarıdan verildi. İskeleti de kartın renklerini `colors` ile alır;
 * çubukları `skeletonColors` ile verilen renkte çizilir.
 */
@DemoExample(DemoComponent.Card, "Veri gelene kadar: iskelet")
@Composable
internal fun CardSkeleton() {
    val own = ownColors()
    val campaign = CardColors(container = own.container, content = own.onContainer)
    var loading by remember { mutableStateOf(false) }
    LaunchedEffect(loading) {
        if (loading) {
            delay(2_000)
            loading = false
        }
    }
    if (loading) {
        PantrixCardSkeleton(modifier = Modifier.fillMaxWidth(), lines = 1, footerButtons = 2)
    } else {
        PantrixCard(
            modifier = Modifier.fillMaxWidth(),
            header = {
                PantrixText(
                    text = "Sipariş #1042",
                    style = PantrixTheme.typography.title,
                    role = TextRole.Heading(level = 3)
                )
            },
            footer = {
                PantrixButton(
                    text = "Yenile",
                    onClick = { loading = true },
                    variant = ButtonVariant.Text,
                    tagKey = "reload"
                )
                PantrixButton(text = "Takip et", onClick = {}, tagKey = "track")
            }
        ) {
            PantrixText(text = "İki ürün, perşembe günü teslim")
        }
    }
    if (loading) {
        PantrixCardSkeleton(
            modifier = Modifier.fillMaxWidth(),
            variant = CardVariant.Filled,
            colors = campaign,
            skeletonColors = SkeletonColors(base = own.onContainer.copy(alpha = 0.3f), highlight = own.container),
            lines = 1
        )
    } else {
        PantrixCard(
            modifier = Modifier.fillMaxWidth(),
            variant = CardVariant.Filled,
            colors = campaign,
            tagKey = "campaign"
        ) {
            PantrixText(text = "Kampanya", style = PantrixTheme.typography.title)
            PantrixText(text = "Dolgusu ve içeriğinin rengi dışarıdan verildi")
        }
    }
}

/**
 * Yüklenen bir liste: iki kenarlı kartın iskeleti. `mediaHeight` kartın göstereceği görselin yerini tutar, `lines`
 * gövdenin satırlarının, `footerButtons` eylemlerin.
 *
 * Tek başına duran iskelet ekran okuyucuya bir kez, kartın tamamı için duyurulur: temanın "yükleniyor" sözüyle. Zaten
 * yüklendiğini söyleyen bir şeyin içinde bu söz kapatılır: burada yüklendiğini liste bir kez söyler, iskeletlere
 * `contentDescription = null` verildi.
 */
@DemoExample(DemoComponent.Card, "Yüklenen liste")
@Composable
internal fun CardSkeletonList() {
    val loading = PantrixTheme.strings.loading
    Column(
        modifier = Modifier.widthIn(max = 360.dp).semantics { contentDescription = loading },
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        repeat(2) {
            PantrixCardSkeleton(
                modifier = Modifier.fillMaxWidth(),
                variant = CardVariant.Outlined,
                lines = 2,
                footerButtons = 1,
                mediaHeight = 96.dp,
                contentDescription = null
            )
        }
    }
}

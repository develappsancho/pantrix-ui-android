package com.pantrixui.android.demo.page

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.elements.autotext.PantrixAutoText
import com.pantrixui.android.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentButtonStyle
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.demo.catalog.Bilingual
import com.pantrixui.android.demo.catalog.DemoLanguage
import com.pantrixui.android.demo.catalog.ExampleContent
import com.pantrixui.android.demo.catalog.LocalDemoLanguage
import com.pantrixui.android.demo.catalog.said
import com.pantrixui.android.foundation.adaptive.FoldOrientation
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindowFrame
import com.pantrixui.android.foundation.adaptive.WindowFold
import com.pantrixui.android.foundation.adaptive.WindowPosture
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.typography.ProvidePantrixTextStyle
import kotlin.math.roundToInt

/** Bir örneğin iki görünüşü: kendisi ve onu çizen kod. */
internal enum class ExampleView {
    Preview,
    Code
}

/**
 * Bir kartın otomasyon anahtarı taşıyan parçaları. Bir parçanın anahtarı, ön eki ve örneğin adıdır ([keyOf]):
 * `view_BadgeDotAndCount`.
 *
 * Kütüphane bir anahtarın ilk 32 harfini etikete taşır: adı uzun bir örnekte adın sonu kesilir. Aynı sayfanın iki
 * örneği kesilince aynı anahtara düşerse iki kart aynı etiketi taşır ve bir test birini ötekinin yerine bulur;
 * `DemoCatalogTest` bunu her parça için tutar.
 */
internal enum class CardPart(private val prefix: String) {
    /** Örnek ile kodu arasında geçen düğme. */
    View("view"),

    /** Kodun kopyalama düğmesi. */
    Copy("copy"),

    /** Kodun altında, uygulamanın kendi adlarını söyleyen not. */
    Own("own"),

    /** "Son olay" satırı. */
    Log("log"),

    /** Pencere seçicisi ve sabit pencerenin çerçevesi. */
    Window("win"),

    /** Yerine sığmayan pencere seçicisinin yana kayan çerçevesi. */
    Selector("sel"),

    /** Pencerenin o anki sınıflarını söyleyen satır. */
    Now("now");

    /** [example] adlı örneğin kartında bu parçanın anahtarı. */
    fun keyOf(example: String): String = "${prefix}_$example"
}

/**
 * Pencereye bakan bir örneğe kartının verdiği pencere: gerçeği, ya da sabit bir boyut. "Dar" bir telefon, "Orta" dik
 * tutulan küçük bir tablet, "Kısa" yatay tutulan bir telefon, "Geniş" yatay tutulan büyük bir tablettir. "Kitap" ile
 * "Masa" yarı açık tutulan, katlanan bir telefonun iç ekranıdır ([fold]).
 *
 * Dördü dört ayrı genişlik sınıfına düşer: `Compact`, `Medium`, `Expanded`, `Large`. Yükseklikte "Kısa" `Compact`,
 * "Orta" `Expanded`, öteki ikisi `Medium`'dur: üç yükseklik sınıfı da görülür. Bunlar varsayılan sınırlarla böyledir;
 * sabit bir pencere, gerçeği hangi sınırlarla sınıflanıyorsa onlarla sınıflanır.
 *
 * "Orta" 8 inçlik bir tabletin dik hâlidir: 768 dp, `Medium`'un iki sınırından da uzaktır. "Kısa" bugünün
 * telefonlarının çoğu gibi yatayda 840 dp'yi geçer ve 480 dp'den kısadır; "Dar"daki telefonun yatayı değildir, o 800
 * dp ile `Medium`'da kalırdı. "Geniş" 10 inçlik bir tabletin yatay hâlidir: 1280 × 800 dp.
 *
 * "Kitap" ile "Masa", Android Emulator'ün Resizable cihazının katlanan ekranıdır: 2208 × 1840 piksel, 420 dpi, yani
 * 841 × 701 dp, kat yeri ortasında. Kitap gibi tutulunca kat yeri dikeydir; telefon çevrilip masaya konunca 701 × 841
 * olur ve kat yeri yatay durur. İkisinde de kat yeri kalınlığı olmayan bir çizgidir ve ekranı ikiye ayırır. "Kitap"
 * `Expanded` genişlik ile `Medium` yüksekliktir, "Masa" `Medium` genişlik ile `Medium` yükseklik. Bu ikisi yalnızca
 * katlanmaya bakan bir örneğin ([ExampleContent.folds]) seçicisinde durur.
 *
 * Öteki sabit pencereler düzdür: katlanma duruşu yalnızca gerçeğinde, "Kitap"ta ve "Masa"da okunur.
 *
 * @property fold sabit pencerenin kat yerinin yönü; düz bir pencerede null.
 */
internal enum class ExampleWindow(
    val size: DpSize?,
    val fold: FoldOrientation? = null
) {
    Real(null),
    Narrow(DpSize(360.dp, 800.dp)),
    Medium(DpSize(768.dp, 1024.dp)),
    Short(DpSize(880.dp, 400.dp)),
    Wide(DpSize(1280.dp, 800.dp)),
    Book(DpSize(841.dp, 701.dp), FoldOrientation.Vertical),
    Tabletop(DpSize(701.dp, 841.dp), FoldOrientation.Horizontal)
}

/**
 * Bir örneğin kartı: başlığı, altında ne gösterdiğini anlatan açıklaması, ve ikisinin altında ya örneğin kendisi ya
 * da kodu. İkisi arasında başlığın yanındaki düğme geçer.
 *
 * Örnek sayfanın zemininde çizilir, kartın yüzeyinde değil: bir bileşen uygulamada çoğunlukla zeminin üstünde durur
 * ve varsayılan renkleri oraya göredir. Kod görünürken örnek kompozisyondan çıkar; geri dönüldüğünde baştan kurulur.
 *
 * Kod elle yazılmaz: örneğin composable'ının gövdesidir, derleme sırasında kaynaktan okunur. Ekranda çalışan ile
 * gösterilen aynı satırlardır.
 *
 * Kod, kütüphanenin değil bu uygulamanın olan bir adı çağırıyorsa ([ExampleContent.appNames]), altında bunu söyleyen
 * bir not durur ([AppNamesNote]).
 *
 * Kart iki şeyi örneğin yerine üstlenir, her örnek kendi kopyasını kurmasın diye:
 * - **Son olay.** Olan biteni [LocalExampleEvents] ile bildiren bir örneğin altında en son bildirilen yazar.
 * - **Pencere.** Pencereye bakan bir örneğin ([ExampleContent.windowed]) açıklamasının altında bir pencere seçicisi
 *   durur; örnek seçilen pencerenin genişliğinde ve o pencere verilerek kurulur ([WindowFrame]).
 */
@Composable
internal fun ExampleCard(
    example: ExampleContent,
    modifier: Modifier = Modifier
) {
    val spacing = PantrixTheme.spacing
    val language = LocalDemoLanguage.current
    var view by rememberSaveable(example.key) { mutableStateOf(ExampleView.Preview) }
    var window by rememberSaveable(example.key) { mutableStateOf(ExampleWindow.Real) }
    // Örneğin en son bildirdiği. Örnek koda geçilip dönülünce ya da dil değişince baştan kurulur; satır da onunla
    // boşalır: bir dilde bildirilen, öteki dilin kartında kalmaz.
    var event by rememberSaveable(example.key, language) { mutableStateOf<String?>(null) }
    PantrixCard(
        modifier = modifier.fillMaxWidth(),
        variant = CardVariant.Outlined,
        contentPadding = PaddingValues(0.dp),
        tagKey = example.key
    ) {
        // Kart, içindekilerin arasına kendi boşluğunu koyar; başlık, çizgi ve örnek aralıksız tek bir sütundur.
        Column {
            Column(
                modifier = Modifier.padding(spacing.lg),
                verticalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.md),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PantrixText(
                        text = example.title[language],
                        modifier = Modifier.weight(1f),
                        style = PantrixTheme.typography.callout,
                        role = TextRole.Heading(level = 3)
                    )
                    PantrixSegmentButton(
                        options = remember(language) { viewsIn(language) },
                        selected = view,
                        onSelect = { chosen ->
                            view = chosen
                            event = null
                        },
                        fullWidth = false,
                        tagKey = CardPart.View.keyOf(example.key)
                    )
                }
                // Açıklamanın kod blokları da örneğin bölümünde: iki örneğin açıklamasındaki bloklar ayrı etiketlenir.
                TestScope(example.key) {
                    DocBlocks(
                        text = example.description[language],
                        style = PantrixTheme.typography.footnote,
                        color = PantrixTheme.colors.textSecondary
                    )
                }
                if (example.windowed && view == ExampleView.Preview) {
                    WindowChoice(chosen = window, onChoose = { window = it }, key = example.key, folds = example.folds)
                }
            }
            PantrixHorizontalDivider()
            when (view) {
                ExampleView.Preview -> {
                    // Örnek kartın içinde ama bir ekranda durur gibi çizilir: stili verilmeyen bir yazısı bir kartınki
                    // gibi `body` değil, bir sayfadaki gibi `label`'dır.
                    ProvidePantrixTextStyle(PantrixTheme.typography.label) {
                        ExamplePreview(
                            example = example,
                            window = window,
                            event = event,
                            onEvent = { event = it }
                        )
                    }
                }

                ExampleView.Code -> {
                    CodeBlock(code = example.code[language], framed = false, tagKey = CardPart.Copy.keyOf(example.key))
                    // Kodun çağırdığı, bu uygulamanın olan adlar: kodu kopyalayan onların yerine kendi kodunu yazar.
                    AppNamesNote(
                        names = example.appNames,
                        modifier = Modifier.padding(start = spacing.lg, end = spacing.lg, bottom = spacing.lg),
                        tagKey = CardPart.Own.keyOf(example.key)
                    )
                }
            }
        }
    }
}

/**
 * Örneğin kendisi, sayfanın zemininde: pencereye bakan bir örnek seçilen pencerenin çerçevesinde, ötekiler kartın
 * genişliğinde. Olan biteni bildiren bir örneğin altında "Son olay" satırı durur.
 */
@Composable
private fun ExamplePreview(
    example: ExampleContent,
    window: ExampleWindow,
    event: String?,
    onEvent: (String) -> Unit
) {
    val spacing = PantrixTheme.spacing
    // Örneğin o anki dildeki hâli: dil değişince öteki ikiz kurulur ve örnek baştan başlar.
    val content = example.contentIn(LocalDemoLanguage.current)
    Column(modifier = Modifier.fillMaxWidth().background(PantrixTheme.colors.background)) {
        CompositionLocalProvider(LocalExampleEvents provides onEvent) {
            if (example.windowed) {
                WindowFrame(window = window, key = example.key, content = content)
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    content()
                }
            }
        }
        if (example.events) {
            val last = event ?: said(tr = "henüz yok", en = "none yet")
            PantrixText(
                text = said(tr = "Son olay: $last", en = "Last event: $last"),
                // Satır başka bir yere basılınca değişir: ekran okuyucu, odağı düğmede kalan birine değişeni söyler.
                modifier = Modifier
                    .padding(start = spacing.lg, end = spacing.lg, bottom = spacing.lg)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                style = PantrixTheme.typography.footnote,
                color = PantrixTheme.colors.textSecondary,
                // Kısa bir önek: etiket anahtarının ilk 32 harfini tutar ve örneğin adı ona sığmalıdır.
                tagKey = CardPart.Log.keyOf(example.key)
            )
        }
    }
}

/**
 * Pencereye bakan bir örneğin seçicisi ve altında, örneğe verilen pencerenin sınıfları. "Gerçek" uygulamanın kendi
 * penceresidir; ötekiler sabit birer boyuttur ve gerçek pencere hangi sınırlarla sınıflanıyorsa onlarla sınıflanır.
 * Karta sığmadığı için küçültülerek çizilen bir pencerede satır ölçeği de söyler ([Picture]). Satır yerine sığmazsa
 * yazısı küçülür ve tek satırda kalır; en küçük boyunda da sığmayacaksa ikinci satıra iner.
 *
 * Seçici yerini doldurur ve hiçbir etiketi kesilmez: düğmeler yeri eşit paylaşır; eşit payların bir etiketi keseceği
 * dar yerde, bir telefonda, her düğme kendi etiketi kadar yer alır ([segmentPaddingIn]). Öyle de sığmayan seçici, büyük
 * bir yazıda, yana kayar.
 */
@Composable
private fun WindowChoice(
    chosen: ExampleWindow,
    onChoose: (ExampleWindow) -> Unit,
    key: String,
    folds: Boolean
) {
    val spacing = PantrixTheme.spacing
    val given = windowOf(chosen)
    val language = LocalDemoLanguage.current
    val options = remember(language, folds) { windowsIn(language, folds) }
    val width = given.widthClass.name
    val height = given.heightClass.name
    // Seçicinin yeri, kartın örneğe ayırdığı yer kadardır: satırın söylediği ölçek, çerçevenin çizdiğidir.
    BoxWithConstraints {
        val room = maxWidth
        val padding = segmentPaddingIn(room = room, labels = options.map { it.label })
        val picture = chosen.pictureIn(room = room, edge = spacing.md)
        val selector = @Composable {
            PantrixSegmentButton(
                options = options,
                selected = chosen,
                onSelect = onChoose,
                fullWidth = padding == null,
                // Bileşen stilindeki boşluğu temanın yoğunluğuyla çarpar: verilen, çarpılınca istenen boşluktur.
                style = padding?.let { SegmentButtonStyle(segmentPadding = it / PantrixTheme.density.scale) },
                tagKey = CardPart.Window.keyOf(key)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            // Yeri eşit paylaşan seçici olduğu yerde durur. Öteki kendi genişliğindedir ve yere sığmadığında kayar.
            if (padding == null) {
                selector()
            } else {
                HorizontalScrollFrame(tagKey = CardPart.Selector.keyOf(key), content = selector)
            }
            val posture = when {
                given.posture.isBook -> said(tr = " · kitap duruşu", en = " · book posture")
                given.posture.isTabletop -> said(tr = " · masa duruşu", en = " · tabletop posture")
                else -> ""
            }
            val classes = said(
                tr = "Şu an: $width genişlik · $height yükseklik",
                en = "Now: $width width · $height height"
            ) + posture
            // Yüzde ile sözcüğünün arası bölünmez bir boşluktur: dar bir kartta satır ikisinin arasından kırılmaz.
            val scale = picture.percent?.let { said(tr = " · %$it\u00A0ölçek", en = " · $it%\u00A0scale") }.orEmpty()
            val line = classes + scale
            val footnote = PantrixTheme.typography.footnote
            // Yerine sığmayan satır önce küçülür ve tek satırda kalır: dar bir kartta ölçeği de taşıyan satır böyledir.
            // En küçük boyunda da sığmayacaksa, büyük bir yazıda, ikinci satıra iner: kesilmez.
            PantrixAutoText(
                text = line,
                modifier = Modifier.fillMaxWidth(),
                style = footnote,
                minFontSize = NOW_SMALLEST,
                color = PantrixTheme.colors.textSecondary,
                maxLines = if (fitsOnALine(line, footnote.copy(fontSize = NOW_SMALLEST), room)) 1 else 2,
                tagKey = CardPart.Now.keyOf(key)
            )
        }
    }
}

/** [text], [style] ile yazılınca [room] genişliğindeki yere tek satırda sığar mı. */
@Composable
private fun fitsOnALine(
    text: String,
    style: TextStyle,
    room: Dp
): Boolean {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(text, style, room, measurer, density) {
        val width = measurer.measure(text = text, style = style, softWrap = false, maxLines = 1).size.width
        with(density) { width <= room.roundToPx() }
    }
}

/**
 * Bir örneği, ona verilen pencerenin genişliğinde çizer ve o pencereyi içindekilere verir: örnekteki her
 * `PantrixTheme.window` ve `responsive(...)` ona sorar.
 *
 * "Gerçek" seçiliyken örnek kartın genişliğindedir. Sabit bir pencerede o pencerenin genişliğinde kurulur ve bir
 * kenarla çevrilir: dar pencere geniş bir kartta telefon genişliğinde durur. Karta sığmayan pencere sıkıştırılmaz
 * ([Picture]): küçültülerek bütünüyle çizilir, bir tablette "Geniş" gibi; fazla küçülmesi gerekiyorsa, telefonda
 * "Geniş" gibi, kendi boyutunda kalır ve yana kayar. Kenar örneğe değmez: arada bir boşluk vardır ve örnek, kenarın
 * içinde tam pencerenin genişliğinde kurulur. Küçülen yalnızca örnektir; kenar ve boşluğu oldukları gibi kalır.
 *
 * Pencere değişince örnek yeniden kurulmaz: içerik hep aynı yerden çağrılır, yalnızca çevresindeki genişlik, ölçek ve
 * verilen pencere değişir. Pencere değişirken neyin durumunu koruduğunu gösteren örnekler buna dayanır.
 *
 * Sabit pencere bir `PantrixWindowFrame`'dir: kat yeri olan pencerede kat yeri, pencerenin sol üst köşesinden
 * ölçülür ve kat yerinde bölünen bir düzen tam oradan bölünür. Kat yeri örneğin üstüne çizilir: nerede olduğu
 * görülür. "Gerçek"te çerçeve pencere vermez; kat yeri, varsa, uygulamanın penceresinde nerdeyse oradadır.
 */
@Composable
private fun WindowFrame(
    window: ExampleWindow,
    key: String,
    content: @Composable () -> Unit
) {
    val spacing = PantrixTheme.spacing
    val given = windowOf(window)
    // Kartın boşluğu ölçümden önce düşülür: ölçülen genişlik, çerçevenin içinde kaydığı yerin ta kendisidir ve kaymayan
    // bir pencere ona piksel pikseline sığdırılır.
    BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(spacing.lg)) {
        val room = maxWidth
        val picture = window.pictureIn(room = room, edge = spacing.md)
        val framed = when (val size = window.size) {
            null -> {
                Modifier.width(room)
            }

            else -> {
                Modifier
                    // Kaymayan pencere yerinden bir piksel de geniş olamaz: sığar, ya da sığacak kadar küçülür.
                    .thenIf(!picture.scrolls) { widthIn(max = room) }
                    .border(1.dp, PantrixTheme.colors.border, PantrixTheme.shapes.md)
                    .padding(spacing.md)
                    .drawnSmaller(width = size.width, scale = picture.scale)
                    // Küçültülen katmanın içinde: kat yeri örnekle birlikte küçülür.
                    .thenIf(window.fold != null) { foldDrawn(given.posture) }
            }
        }
        // Çubuğun anahtarı seçicininkiyle aynıdır: önek kısa kalır ve örneğin adı etikete sığar.
        HorizontalScrollFrame(tagKey = CardPart.Window.keyOf(key)) {
            PantrixWindowFrame(window = given.takeIf { window.size != null }, modifier = framed) {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                    content()
                }
            }
        }
    }
}

/**
 * Sabit bir pencerenin, kartın örneğe ayırdığı yerde çizilişi.
 *
 * Yere sığan pencere kendi boyutundadır. Sığmayan pencere sıkıştırılmaz: bir düzeni sığmadığı bir yere sıkıştırmak
 * onun o pencerede nasıl göründüğünü göstermez. Küçültülür: örnek pencerenin tam genişliğinde kurulur ve yere sığan
 * küçük bir resmi çizilir; düzenin tamamı bir bakışta görülür, hiçbir şey kaymaz. Küçültmenin bir sonu vardır
 * ([SMALLEST_SCALE]): ondan küçük bir resimdeki yazı okunmaz. O kadar küçülmesi gereken pencere kendi boyutunda
 * çizilir ve yana kayar.
 *
 * @property scale örneğin çizildiği ölçek: küçültülmeyen pencerede 1.
 * @property scrolls pencere kendi boyutunda çizilip yana mı kayıyor.
 */
@Immutable
private class Picture(
    val scale: Float,
    val scrolls: Boolean
) {
    /** Ölçeğin yüzdesi, örnek küçültülüyorsa. Yüze yuvarlanan bir küçültme 99 yazar: yüzde yüz, küçültme değildir. */
    val percent: Int?
        get() = if (scale < 1f) (scale * PERCENT).roundToInt().coerceAtMost(PERCENT - 1) else null
}

/**
 * Bu pencerenin [room] genişliğindeki yerde çizilişi. Pencerenin kenarı ile örnek arasında, iki yanda, [edge] kadar
 * boşluk vardır: örneğe kalan yer o kadar dardır. "Gerçek" hep kendi boyutundadır.
 */
private fun ExampleWindow.pictureIn(
    room: Dp,
    edge: Dp
): Picture {
    val width = size?.width ?: return Picture(scale = 1f, scrolls = false)
    // Pencerenin, kenarın içinde kalan yere sığan payı.
    val fitting = (room - edge * 2) / width
    return when {
        fitting >= 1f -> Picture(scale = 1f, scrolls = false)
        fitting >= SMALLEST_SCALE -> Picture(scale = fitting, scrolls = false)
        else -> Picture(scale = 1f, scrolls = true)
    }
}

/**
 * İçeriği [width] genişliğinde kurar ve [scale] oranında küçük çizer; ölçek 1 ise yalnızca o genişliği verir.
 *
 * Küçültülen içerik tam genişliğinde ölçülür: düzeni o genişliğin düzenidir. Çizilen onun küçük bir resmidir ve
 * içeriğin tuttuğu yer resminin boyutudur: altında, küçülmemiş hâlinin yüksekliği kadar bir boşluk kalmaz. Resim bir
 * katmandır: dokunuşun yeri de onunla ölçeklenir ve içindeki bir düğmeye basılır. Küçültülen içeriğe ayrılan
 * genişliğin bir sonu vardır: çağıran onu, yerinden geniş olamayacak biçimde sınırlar.
 */
private fun Modifier.drawnSmaller(
    width: Dp,
    scale: Float
): Modifier = if (scale == 1f) {
    width(width)
} else {
    layout { measurable, constraints ->
        // İçerik, resminin sığacağı yüksekliğin küçülmeden önceki karşılığına kadar uzayabilir.
        val bounded = constraints.hasBoundedHeight
        val tallest = if (bounded) (constraints.maxHeight / scale).toInt() else Constraints.Infinity
        val placeable = measurable.measure(Constraints.fixedWidth(width.roundToPx()).copy(maxHeight = tallest))
        // Ölçek dp ile bulunur, yer pikselle verilir ve ikisi bir piksel ayrı düşebilir: resim, ayrılan yere sığacak
        // kadar da küçülür ve kenarının dışına bir piksel taşmaz.
        val fitted = minOf(scale, constraints.maxWidth / placeable.width.toFloat())
        val drawnWidth = (placeable.width * fitted).toInt().coerceAtLeast(constraints.minWidth)
        val drawnHeight = (placeable.height * fitted).roundToInt()
        layout(drawnWidth, drawnHeight.coerceIn(constraints.minHeight, constraints.maxHeight)) {
            placeable.placeWithLayer(x = 0, y = 0) {
                scaleX = fitted
                scaleY = fitted
                transformOrigin = TransformOrigin(pivotFractionX = 0f, pivotFractionY = 0f)
            }
        }
    }
}

/**
 * [posture]un kat yerlerini içeriğin üstüne kesik bir çizgiyle çizer. Yalnızca örneğin kapladığı yere çizer: kısa
 * bir örnekte pencerenin altına taşmaz. Dokunuşları geçirir; yalnızca resimdir.
 */
@Composable
private fun Modifier.foldDrawn(posture: WindowPosture): Modifier {
    val line = PantrixTheme.colors.textSecondary
    return drawWithContent {
        drawContent()
        clipRect {
            posture.folds.forEach { fold ->
                val center = fold.bounds.center
                val vertical = fold.orientation == FoldOrientation.Vertical
                val start = if (vertical) Offset(center.x, 0f) else Offset(0f, center.y)
                val end = if (vertical) Offset(center.x, size.height) else Offset(size.width, center.y)
                val dash = FOLD_DASH.toPx()
                drawLine(
                    color = line,
                    start = start,
                    end = end,
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash))
                )
            }
        }
    }
}

/**
 * Pencere seçicisinin düğmelerinde etiketin iki yanındaki boşluk, [labels] etiketli düğmeler [room] genişliğindeki
 * yeri eşit paylaşamıyorsa; paylaşabiliyorsa null.
 *
 * Eşit paylar, en uzun etiket kendi payına sığdıkça tutar. Sığmadığında her düğme kendi etiketi kadardır ve
 * etiketlerden artan yer düğmelerin iki yanına eşit bölünür: seçici yine yerini doldurur. Boşluk [TIGHTEST]'ten dar
 * olmaz; o zaman seçici yerinden geniştir.
 *
 * Ölçüler bileşenindir ([SegmentButtonStyle]): bir düğme, etiketi ve iki yanındaki boşluktur; düğmelerin durduğu
 * yolun da iki ucunda boşluğu vardır. Etiketler bileşenin onları yazdığı stille ölçülür.
 */
@Composable
private fun segmentPaddingIn(
    room: Dp,
    labels: List<String>
): Dp? {
    val style = PantrixTheme.style(SegmentButtonStyle)
    val type = PantrixTheme.typography.label
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(room, labels, style, type, measurer, density) {
        with(density) {
            val texts = labels.map { measurer.measure(text = it, style = type, maxLines = 1).size.width }
            val inside = room.roundToPx() - style.trackPadding.roundToPx() * 2
            val widest = texts.max() + style.segmentPadding.roundToPx() * 2
            if (widest * texts.size <= inside) {
                null
            } else {
                ((inside - texts.sum()) / (texts.size * 2)).toDp().coerceAtLeast(TIGHTEST)
            }
        }
    }
}

/**
 * [chosen] seçiliyken örneğe verilen pencere: gerçeği, ya da gerçeğin sınırlarıyla sınıflanan sabit bir boyut.
 * Kat yeri olan sabit pencerede kat yeri yarı açık, tam ortadadır ve ekranı ikiye ayırır.
 */
@Composable
private fun windowOf(chosen: ExampleWindow): PantrixWindow {
    val real = PantrixTheme.window
    val density = LocalDensity.current
    return remember(chosen, real, density) {
        chosen.size?.let { size ->
            val posture = chosen.fold?.let { with(density) { halfOpenFold(size, it) } } ?: WindowPosture.Flat
            PantrixWindow(size, posture = posture, breakpoints = real.breakpoints)
        } ?: real
    }
}

/**
 * [size] boyutundaki pencerenin tam ortasında, [orientation] yönünde yarı açık duran bir kat yeri, pikselle: tek
 * ekranlı bir katlanan telefonunki gibi kalınlığı olmayan, ekranı ikiye ayıran ve hiçbir yeri örtmeyen bir çizgi.
 */
private fun Density.halfOpenFold(
    size: DpSize,
    orientation: FoldOrientation
): WindowPosture {
    val width = size.width.toPx()
    val height = size.height.toPx()
    val vertical = orientation == FoldOrientation.Vertical
    val bounds = if (vertical) Rect(width / 2, 0f, width / 2, height) else Rect(0f, height / 2, width, height / 2)
    val fold = WindowFold(
        bounds = bounds,
        orientation = orientation,
        isHalfOpened = true,
        isSeparating = true,
        isOccluding = false
    )
    return WindowPosture(listOf(fold))
}

/** Kartın iki görünüşünün düğmeleri, [language] dilindeki adlarıyla. */
private fun viewsIn(language: DemoLanguage) = listOf(
    SegmentOption(
        value = ExampleView.Preview,
        label = Bilingual(tr = "Önizleme", en = "Preview")[language],
        tagKey = "preview"
    ),
    SegmentOption(value = ExampleView.Code, label = Bilingual(tr = "Kod", en = "Code")[language], tagKey = "code")
)

/**
 * Pencere seçicisinin düğmeleri, [language] dilindeki adlarıyla: beş pencere, katlanmaya bakan bir örnekte ([folds])
 * katlanan telefonun iki duruşu da.
 */
private fun windowsIn(
    language: DemoLanguage,
    folds: Boolean
): List<SegmentOption<ExampleWindow>> {
    fun option(
        window: ExampleWindow,
        name: Bilingual,
        tagKey: String
    ) = SegmentOption(value = window, label = name[language], tagKey = tagKey)
    val sizes = listOf(
        option(ExampleWindow.Real, Bilingual(tr = "Gerçek", en = "Real"), tagKey = "real"),
        option(ExampleWindow.Narrow, Bilingual(tr = "Dar", en = "Narrow"), tagKey = "narrow"),
        option(ExampleWindow.Medium, Bilingual(tr = "Orta", en = "Medium"), tagKey = "medium"),
        option(ExampleWindow.Short, Bilingual(tr = "Kısa", en = "Short"), tagKey = "short"),
        option(ExampleWindow.Wide, Bilingual(tr = "Geniş", en = "Wide"), tagKey = "wide")
    )
    if (!folds) return sizes
    return sizes + listOf(
        option(ExampleWindow.Book, Bilingual(tr = "Kitap", en = "Book"), tagKey = "book"),
        option(ExampleWindow.Tabletop, Bilingual(tr = "Masa", en = "Table"), tagKey = "tabletop")
    )
}

/** Bir örneğin en çok küçültüldüğü ölçek: karta bunun altında sığan pencere küçültülmez, yana kayar. */
private const val SMALLEST_SCALE = 0.6f
private const val PERCENT = 100

/**
 * Pencere seçicisinin bir düğmesinde etiketin iki yanındaki en dar boşluk: Android'in 12 dp'sinin yarısı kadar. Beş
 * düğme 360 dp'lik bir pencereye iki dilde de, "Ayarlar"ın sunduğu her yazı tipinde ve her yoğunlukta, en az bu
 * boşlukla sığar. Katlanmaya bakan bir kartın yedi düğmesi orada sığmaz ve yana kayar.
 */
private val TIGHTEST = 6.dp

/** Kat yerini çizen kesik çizginin bir parçasının ve aradaki boşluğun uzunluğu. */
private val FOLD_DASH = 4.dp

/** "Şu an" satırının yazısının küçülebildiği en küçük boy: dipnotun 12 sp'sinden iki sp küçük. */
private val NOW_SMALLEST = 10.sp

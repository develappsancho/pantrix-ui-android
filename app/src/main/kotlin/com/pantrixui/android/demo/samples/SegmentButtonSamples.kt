package com.pantrixui.android.demo.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentButtonColors
import com.pantrixui.android.components.elements.segmentbutton.SegmentButtonStyle
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.shape.ShapeRole

/**
 * Yan yana duran birkaç seçenek tek bir kontrolde, biri seçili. Tek bir kontrol olarak çizilmiş bir radyo grubudur ve
 * seçim, çevresindeki ekranı hemen değiştirir: bir listenin sırasını, bir grafiğin aralığını, bir haritanın katmanını.
 *
 * Bir iki sözcüklük, iki ila beş seçenek içindir. Daha çok ya da daha uzun seçenek için radyo grubu, bir seçim değil
 * de işler için düğmeler kullanılır. Kontrol kendiliğinden bir şey seçmez: `selected` hangi değeri söylüyorsa o
 * seçilidir; basış ve ok tuşları istenen değeri `onSelect` ile bildirir.
 *
 * - **Kayan hap.** Seçili segmentin altındaki hap oraya kayar ve etiketi `primary` renginde yazılır. Seçili segmente
 *   yeniden basmak bir şey yapmaz.
 * - **Genişlik.** `fullWidth` (varsayılan) kontrolü verilen genişliğe yayar ve segmentlere eşit pay verir: etiketler
 *   başka bir dilde ne derse desin segmentler yerinde kalır. `fullWidth = false` her segmenti etiketi kadar yapar.
 * - **İkonlar.** `SegmentOption(icon = …)` etiketin önüne, etiketin renginde bir ikon koyar; ekran okuyucu onu atlar.
 * - **Yuvalar.** `leading` ikonun yerine, `trailing` etiketin arkasına uygulamanın kendi parçasını koyar: bir sayı,
 *   renkli bir nokta. İkisi de etiketin rengini ve yazısını alır; segmentin adı yine etiketidir.
 * - **Seçilemeyen segment.** `SegmentOption(enabled = false)` tek bir segmenti kapatır: basılmaz ve ok tuşları onu
 *   atlar. Kontrolün `enabled = false`'u hepsini kapatır; hap yerinde kalır ve seçim okunmaya devam eder.
 * - **Hiçbiri seçili değilken.** `selected` hiçbir seçeneğin değeri değilse, null da öyledir, hiçbir segment seçili
 *   değildir ve hap çizilmez.
 * - **Klavye.** Takılı bir klavyede kontrol Tab için tek duraktır, seçili segmentte. Ok tuşları sonraki ya da önceki
 *   segmenti seçer, sondan başa döner ve seçilemeyeni atlar; sağdan sola düzende yönler değişir.
 * - **Ekran okuyucu.** Bir radyo düğmeleri grubu okunur: her segment etiketiyle adlandırılır, biri seçilidir.
 * - **Ölçüler.** 40dp yüksekliğinde, tam yuvarlak bir haptır; hap izin kenarından 4dp içeride, etiketin iki yanında
 *   12dp boşluk durur.
 * - **Kendi renkleri ve stil.** `SegmentButtonColors` izin, hapın ve seçili ile seçili olmayan etiketlerin rengini,
 *   `SegmentButtonStyle` izin şeklini, yüksekliğini ve iç boşluklarını verir. `labelStyle` etiketlerin yazısını
 *   değiştirir; renkleri segmentin durumundan gelir.
 * - **Yazı ölçeği.** İz stilin dediği yüksekliktedir ve çevresinde 48dp'lik dokunma hedefi kadar yer ayrılır.
 *   Sistemin yazı boyutu büyütülünce izden uzun olan etiket izi de uzatır.
 */
@DemoPage(
    DemoComponent.SegmentButton,
    api = ["PantrixSegmentButton", "SegmentOption", "SegmentButtonStyle", "SegmentButtonColors"]
)
internal object SegmentButtonDemo

/**
 * En yalın hâli: seçenekler, seçili değer ve `onSelect`. Kontrol verilen genişliğe yayılır ve üç segment onu eşit
 * paylaşır (`fullWidth`, varsayılan). Seçim hemen uygulanır: altındaki satır seçilenle birlikte değişir.
 *
 * Seçili segmentin altındaki hap oraya kayar ve etiketi `primary` renginde yazılır. Klavyede kontrol tek bir Tab
 * durağıdır; ok tuşları seçimi bir sonrakine ya da bir öncekine taşır.
 */
@DemoExample(DemoComponent.SegmentButton, "Genişliği eşit paylaşan segmentler", uses = ["SORTS"])
@Composable
internal fun SegmentButtonFullWidth() {
    var sort by rememberSaveable { mutableStateOf("newest") }
    PantrixSegmentButton(
        options = SORTS,
        selected = sort,
        onSelect = { sort = it },
        modifier = Modifier.widthIn(max = 480.dp),
        tagKey = "sort"
    )
    PantrixText(
        text = "Sıralama: ${SORTS.first { it.value == sort }.label}",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary,
        tagKey = "sort_result"
    )
}

/**
 * `fullWidth = false` her segmenti etiketi kadar geniş yapar: bir araç çubuğunda ya da bir başlığın yanında kontrol
 * yalnızca gerektiği kadar yer tutar. Yer hepsine yetmezse kısa etiketler bütün kalır, uzun olanlar kalanı paylaşır.
 *
 * İki kontrol de böyledir: dört seçenekli bir zaman aralığı ve üç seçenekli bir cihaz seçimi.
 */
@DemoExample(DemoComponent.SegmentButton, "Etiketleri kadar geniş", uses = ["SPANS", "DEVICES"])
@Composable
internal fun SegmentButtonAsWideAsItsLabels() {
    var span by rememberSaveable { mutableStateOf("week") }
    var device by rememberSaveable { mutableStateOf("phone") }
    PantrixSegmentButton(
        options = SPANS,
        selected = span,
        onSelect = { span = it },
        fullWidth = false,
        tagKey = "span"
    )
    PantrixText(
        text = "Gösterilen: son ${SPANS.first { it.value == span }.label.lowercase()}",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary,
        tagKey = "span_result"
    )
    PantrixSegmentButton(
        options = DEVICES,
        selected = device,
        onSelect = { device = it },
        fullWidth = false,
        tagKey = "device"
    )
}

/**
 * `SegmentOption(icon = …)` etiketin önüne bir ikon koyar: ikon etiketin rengindedir ve ekran okuyucu onu atlar.
 *
 * "Klasörler" henüz açık değil (`enabled = false`): devre dışı renkle yazılır, basılmaz ve ok tuşları onu atlar.
 *
 * `contentDescription` grubun adıdır: TalkBack segmentlerden önce "Görünüm" der, hangi seçimin yapıldığını.
 */
@DemoExample(DemoComponent.SegmentButton, "İkonlar ve seçilemeyen bir segment")
@Composable
internal fun SegmentButtonIcons() {
    var view by rememberSaveable { mutableStateOf("list") }
    PantrixSegmentButton(
        options = listOf(
            SegmentOption("list", "Liste", icon = PantrixIcons.Menu, tagKey = "list"),
            SegmentOption("search", "Ara", icon = PantrixIcons.Search, tagKey = "search"),
            SegmentOption("folders", "Klasörler", icon = PantrixIcons.Folder, enabled = false, tagKey = "folders")
        ),
        selected = view,
        onSelect = { view = it },
        modifier = Modifier.widthIn(max = 480.dp),
        contentDescription = "Görünüm",
        tagKey = "view"
    )
}

/**
 * `SegmentOption`'ın iki yuvası etiketin iki yanına uygulamanın kendi parçasını koyar: `leading` önüne, ikonun yerine
 * ve bir ikondan büyük olmadan; `trailing` arkasına. İkisine de segmentin durumundaki etiket rengi ve yazısı verilir:
 * buradaki sayılar seçili segmentte ana renkte, ötekilerde sessiz renktedir. Bir yuva kendi rengini seçebilir: her
 * durum grubunun noktası kendi rengindedir.
 *
 * Segmentin adı yine etiketidir; ekran okuyucu sayıyı ondan sonra okur: "4xx, 30". Seçenekler `remember` içinde
 * kurulur: iki seçenek yuvaları aynı lambdaysa eşittir.
 */
@DemoExample(DemoComponent.SegmentButton, "Sayılar ve renkli noktalar")
@Composable
internal fun SegmentButtonSlots() {
    var status by rememberSaveable { mutableStateOf("all") }
    val options = remember {
        listOf("all" to 214, "2xx" to 180, "4xx" to 30, "5xx" to 4).map { (group, count) ->
            SegmentOption(
                value = group,
                label = if (group == "all") "Tümü" else group,
                leading = if (group == "all") null else ({ StatusDot(group) }),
                trailing = { PantrixText(text = count.toString()) },
                tagKey = group
            )
        }
    }
    PantrixSegmentButton(
        options = options,
        selected = status,
        onSelect = { status = it },
        fullWidth = false,
        contentDescription = "Durum kodları",
        tagKey = "status"
    )
}

/** Bir durum grubunun kendi renginde bir nokta: başarılı yeşil, istemcinin hatası sarı, sunucunun hatası kırmızı. */
@Composable
private fun StatusDot(group: String) {
    val colors = PantrixTheme.colors
    val color = when (group) {
        "2xx" -> colors.success.color
        "4xx" -> colors.warning.color
        else -> colors.danger.color
    }
    Box(Modifier.size(8.dp).background(color, CircleShape))
}

/**
 * `selected` hiçbir seçeneğin değeri değilse hiçbir segment seçili değildir ve hap çizilmez; null da böyle bir
 * değerdir. Bir cevabın önceden seçilmemesi gereken yerde kullanılır.
 *
 * Birine bas: hap orada belirir. Bundan sonra seçim iki segment arasında kayar; kontrol seçimi kendiliğinden
 * kaldırmaz.
 */
@DemoExample(DemoComponent.SegmentButton, "Hiçbiri seçili değilken")
@Composable
internal fun SegmentButtonNothingSelected() {
    var helpful by rememberSaveable { mutableStateOf<String?>(null) }
    PantrixText(text = if (helpful == null) "Bu sayfa işinize yaradı mı?" else "Cevabınız kaydedildi")
    PantrixSegmentButton(
        options = listOf(
            SegmentOption("yes", "Evet", tagKey = "yes"),
            SegmentOption("no", "Hayır", tagKey = "no")
        ),
        selected = helpful,
        onSelect = { helpful = it },
        fullWidth = false,
        tagKey = "helpful"
    )
}

/**
 * `colors` yalnızca verilen alanları değiştirir: burada hap uygulamanın kendi morundadır (`pill`), üstündeki etiket o
 * morun üstünde okunan renktedir (`selectedContent`); iz ve seçili olmayan etiketler temanın renginde kalır.
 *
 * Uygulamanın moru temanın hiçbir rolünde yok: böyle bir hapın üstünde okunan rengi de çağıran verir. Devre dışı bir
 * kontrolün izi ve seçilemeyen bir segment, renk verilse de temanın renkleriyle çizilir.
 */
@DemoExample(DemoComponent.SegmentButton, "Kendi renkleri", uses = ["SPANS"])
@Composable
internal fun SegmentButtonOwnColors() {
    val own = ownColors()
    var span by rememberSaveable { mutableStateOf("week") }
    PantrixSegmentButton(
        options = SPANS,
        selected = span,
        onSelect = { span = it },
        modifier = Modifier.widthIn(max = 480.dp),
        colors = SegmentButtonColors(pill = own.color, selectedContent = own.onColor),
        tagKey = "span_own"
    )
}

/**
 * `enabled = false` her segmenti kapatır: iz ve etiketler devre dışı renklerle çizilir, kontrol basış ve odak almaz.
 * Hap yerinde kalır: hangi seçeneğin seçili olduğu yine okunur.
 *
 * Bu kontrolün seçenekleri ilk örnektekilerle aynıdır. Segmentler kontrolün test etiketi içinde adlandırıldığı için
 * çakışmazlar: oradaki `SegmentButton_sort.Segment_newest`, buradaki `SegmentButton_locked.Segment_newest`'tir.
 */
@DemoExample(DemoComponent.SegmentButton, "Devre dışı", uses = ["SORTS"])
@Composable
internal fun SegmentButtonDisabled() {
    PantrixSegmentButton(
        options = SORTS,
        selected = "newest",
        onSelect = {},
        modifier = Modifier.widthIn(max = 480.dp),
        enabled = false,
        tagKey = "locked"
    )
}

/**
 * `style` tek bir kontrolün geometrisini değiştirir: izin şekli (`shape`) ve yüksekliği (`height`), izin kenarıyla hap
 * arasındaki boşluk (`trackPadding`), etiketin iki yanındaki boşluk (`segmentPadding`). Yalnızca verilen alanlar
 * değişir; gerisi temanın stilinden gelir.
 *
 * Hapın kendi şekli yoktur: izin şeklidir, her köşesi `trackPadding` kadar küçültülmüş. Böylece ikisinin köşeleri aynı
 * merkezin çevresinde döner.
 */
@DemoExample(DemoComponent.SegmentButton, "Stil")
@Composable
internal fun SegmentButtonOwnStyle() {
    var size by rememberSaveable { mutableStateOf("m") }
    PantrixSegmentButton(
        options = listOf(
            SegmentOption("s", "Küçük", tagKey = "s"),
            SegmentOption("m", "Orta", tagKey = "m"),
            SegmentOption("l", "Büyük", tagKey = "l")
        ),
        selected = size,
        onSelect = { size = it },
        fullWidth = false,
        style = SegmentButtonStyle(
            shape = ShapeRole.Small,
            height = 48.dp,
            trackPadding = 6.dp,
            segmentPadding = 20.dp
        ),
        tagKey = "size"
    )
}

/**
 * Dar bir sütunda kendi yazısıyla: üç seçenek temanın `footnote` yazısıyla (`labelStyle`) sığar. Yazının rengi
 * segmentindir: seçili olanınki ana renk, ötekilerinki sessiz.
 */
@DemoExample(DemoComponent.SegmentButton, "Kendi yazısıyla")
@Composable
internal fun SegmentButtonOwnLabelStyle() {
    var mode by rememberSaveable { mutableStateOf("auto") }
    PantrixSegmentButton(
        options = listOf(
            SegmentOption("light", "Açık", tagKey = "light"),
            SegmentOption("dark", "Koyu", tagKey = "dark"),
            SegmentOption("auto", "Sistem", tagKey = "auto")
        ),
        selected = mode,
        onSelect = { mode = it },
        modifier = Modifier.widthIn(max = 220.dp),
        labelStyle = PantrixTheme.typography.footnote,
        tagKey = "mode"
    )
}

private val SORTS = listOf(
    SegmentOption("newest", "En yeni", tagKey = "newest"),
    SegmentOption("cheapest", "En ucuz", tagKey = "cheapest"),
    SegmentOption("nearest", "En yakın", tagKey = "nearest")
)

private val SPANS = listOf(
    SegmentOption("day", "Gün", tagKey = "day"),
    SegmentOption("week", "Hafta", tagKey = "week"),
    SegmentOption("month", "Ay", tagKey = "month"),
    SegmentOption("year", "Yıl", tagKey = "year")
)

/** Bir önizlemenin cihazları. */
private val DEVICES = listOf(
    SegmentOption("phone", "Telefon", tagKey = "phone"),
    SegmentOption("tablet", "Tablet", tagKey = "tablet"),
    SegmentOption("watch", "Saat", tagKey = "watch")
)

package com.pantrixui.android.demo.samples

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.common.PaneHandleColors
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.container.twopane.PaneSize
import com.pantrixui.android.components.container.twopane.PantrixTwoPane
import com.pantrixui.android.components.container.twopane.TwoPaneOrientation
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.adaptive.FoldOrientation
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindowFrame
import com.pantrixui.android.foundation.adaptive.WindowFold
import com.pantrixui.android.foundation.adaptive.WindowPosture
import com.pantrixui.android.foundation.adaptive.byPosture
import com.pantrixui.android.foundation.adaptive.paneCount
import com.pantrixui.android.foundation.adaptive.rememberFoldsInNode
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.math.roundToInt

/**
 * İki paneli bir arada yan yana ya da alt alta dizen `PantrixTwoPane`, ve bir düzenin kaç panel göstereceğini,
 * katlanan bir cihazın kat yerinin nerede olduğunu söyleyen yardımcılar.
 *
 * Geniş bir pencerede yan yana duran çoğu zaman iki şeydir: bir liste ve seçileni, bir belge ve özellikleri, bir
 * video ve kontrolleri. `PantrixTwoPane` ikisini aynı yere dizer: birinciye verilen payı ya da genişliği verir,
 * aralarına düzenin sütun arasını koyar. Katlanan bir cihazda kat yeri yeri ikiye ayırıyorsa paneller tam orada
 * buluşur: biri kat yerinin bir yanında, öteki öbür yanında; hiçbir şey kat yerinin üstüne düşmez.
 *
 * - **Yan yana ya da alt alta.** `TwoPaneOrientation.SideBySide` birinci paneli başa, ikinciyi sona koyar;
 *   `TwoPaneOrientation.Stacked` birinciyi üste, ikinciyi alta.
 * - **Pay ya da sabit boyut.** `PaneSize.Fraction(0.4f)` birinciye yerin %40'ını, `PaneSize.Fixed(320.dp)` 320 dp
 *   verir; ikinci geri kalanı alır. Aradaki boşluk `gap`'tir, varsayılanı `PantrixTheme.layout.gutter`.
 * - **Sürüklenen ayırıcı.** `onFirstSizeChange` verilince aradaki boşlukta bir tutamak durur: parmak, işaretçi ve
 *   klavye birinci paneli onunla büyütür ve küçültür. Boyut, `firstSize` hangi türle verildiyse o türle bildirilir;
 *   uygulama onu tutar ve geri verir. Tutamağın çubuğu `PaneHandleColors` ile kendi renklerini alır.
 * - **Kenarlara taşan şerit.** Parmağın tutamağı tuttuğu şerit boşluktan genişse bölmelerin kenarına taşar. Oradaki
 *   bir dokunuş alttaki bölmeye gider; tutamağı yalnızca ayırıcının yönünde giden bir sürükleme taşır, aynı yönde
 *   kayan bir bölmenin üstünde bile. Fare şeritteyken yalnızca tutamağındır.
 * - **Kat yerinde buluşur.** Kitap gibi tutulan bir katlanabilirde dikey kat yeri yan yana iki paneli, masaya konunca
 *   yatay kat yeri alt alta iki paneli ayırır. O zaman pay da boşluk da geçmez: bölünme kat yerindedir, aradaki
 *   boşluk kat yerinin kendisidir, `WindowFold.bounds`: tek ekranlı bir katlanabilirde kalınlığı olmayan bir çizgi,
 *   iki ekranlı bir cihazda menteşenin genişliği.
 * - **Okuma yönü.** Sağdan sola okunan bir dilde yan yana iki panelin birincisi sağdadır. Kat yeri ekranda olduğu
 *   yerde kalır; birinci panel onun baş tarafındadır.
 * - **Kaç panel.** `PantrixTheme.window.paneCount()` pencerenin kaç panele yer verdiğini söyler: `Compact` ve `Medium`
 *   bir, `Expanded`'dan itibaren iki, `paneCount(maxPanes = 3)` ile sorulursa `Large`'dan itibaren üç; kitap gibi
 *   tutulan bir katlanabilirde her genişlikte en az iki. `PantrixTwoPane` hep ikisini çizer; birini ne zaman
 *   göstereceğine düzen karar verir.
 * - **Panelin penceresi.** Bir panelin içindekiler paneli kendi penceresi sayar: `PantrixTheme.window` orada panelin
 *   genişliğini ve sınıfını verir. Dar bir paneldeki liste bir telefondaymış gibi dizilir.
 * - **Kendi düzenin.** `rememberFoldsInNode()` kat yerlerini bir düğümün kendi koordinatlarında verir: kat yerine göre
 *   dizilen kendi düzenini yazan, onun `modifier`'ını düğüme koyar ve ölçerken `folds`'u okur.
 * - **Önizleme ve test.** `PantrixWindowFrame` bir kutuyu kendi başına bir pencere yapar: içindekilere verilen
 *   pencereyi söyler, kat yerini o kutunun köşesinden ölçer. Bu sayfadaki kartların "Kitap" ve "Masa" pencereleri
 *   böyle çizilir.
 * - **Nereden okunur.** Kat yeri Jetpack WindowManager'dan okunur, cihaz katlandıkça, açıldıkça ve çevrildikçe.
 *   Katlanmayan cihazlarda pencere düzdür; paneller payla bölünür.
 */
@DemoPage(
    DemoComponent.AdaptiveTwoPane,
    api = [
        "PantrixTwoPane",
        "TwoPaneOrientation",
        "PaneSize",
        "PaneHandleColors",
        "PantrixWindow.paneCount",
        "rememberFoldsInNode",
        "FoldsInNode",
        "PantrixWindowFrame",
        "WindowFold"
    ]
)
internal object AdaptiveTwoPaneDemo

/**
 * Bir gelen kutusu ve açılan ileti, yan yana: liste 300 dp, ileti geri kalanı. Bir iletiye bas: yanındaki panel onu
 * gösterir.
 *
 * Karttaki pencere seçicisinden "Kitap"ı seç: kat yeri ortadadır ve paneller tam orada ayrılır. Liste artık 300 dp
 * değil, kat yerine kadardır; paneller kalınlığı olmayan kat yerinde buluşur. Örneğin üstündeki kesik çizgi kat
 * yerinin yeridir. Öteki pencerelerde liste 300 dp'dir ve aralarında düzenin sütun arası durur. "Dar"da iletiye yer
 * kalmaz: bir sonraki örnek orada tek panel gösterir.
 */
@DemoExample(DemoComponent.AdaptiveTwoPane, "Liste ve açılan, yan yana", windowed = true, folds = true)
@Composable
internal fun AdaptiveTwoPaneInbox() {
    var opened by rememberSaveable { mutableStateOf(MAILS.first().id) }
    val scroll = rememberScrollState()
    PantrixTwoPane(
        first = { Inbox(opened = opened, onOpen = { opened = it }, scroll = scroll, tagKey = "inbox") },
        second = { Message(mail = MAILS.first { it.id == opened }) },
        modifier = Modifier.fillMaxWidth().height(INBOX_HEIGHT),
        firstSize = PaneSize.Fixed(300.dp),
        tagKey = "inbox"
    )
}

/**
 * Kaç panel gösterileceğini pencere söyler: `PantrixTheme.window.paneCount()`. İki panele yer varsa liste ve ileti
 * yan yana durur. Yoksa biri görünür: önce liste, bir iletiye basınca ileti, "Gelen kutusu" düğmesiyle yine liste.
 *
 * Panel sayısı değişince liste başka bir yerden çağrılır ve yeniden kurulur. Kaydırma yeri yine kaybolmaz: onu liste
 * değil örnek hatırlar, `rememberScrollState()`, ve listeye verir. Listeyi kaydır, bir iletiyi aç, sonra karttaki
 * pencere seçicisinden "Dar" ile "Geniş" arasında geç: açılan ileti de listenin yeri de kalır.
 *
 * "Dar" ve "Orta" bir panel, "Kısa", "Geniş" ve "Kitap" iki panel yazar. "Kitap"ın 841 dp'si zaten `Expanded`'dır;
 * daha dar bir katlanabilir de kitap gibi tutulunca iki panel alır. "Masa"da kat yeri yataydır ve yan yana iki paneli
 * ayırmaz: 701 dp'lik pencere `Medium`'dur ve tek panel gösterir.
 */
@DemoExample(DemoComponent.AdaptiveTwoPane, "Bir panel ya da iki: paneCount", windowed = true, folds = true)
@Composable
internal fun AdaptiveTwoPaneCount() {
    var opened by rememberSaveable { mutableStateOf<String?>(null) }
    val scroll = rememberScrollState()
    val panes = PantrixTheme.window.paneCount()
    val mail = MAILS.firstOrNull { it.id == opened }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixText(
            text = "paneCount(): $panes",
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary,
            tagKey = "pane_count"
        )
        Box(modifier = Modifier.fillMaxWidth().height(INBOX_HEIGHT)) {
            when {
                panes >= 2 -> {
                    PantrixTwoPane(
                        first = { Inbox(opened = opened, onOpen = { opened = it }, scroll = scroll, tagKey = "count") },
                        second = { if (mail != null) Message(mail = mail) else NothingOpened() },
                        modifier = Modifier.fillMaxSize(),
                        firstSize = PaneSize.Fixed(300.dp),
                        tagKey = "count"
                    )
                }

                // Tek panelde açık bir ileti listenin yerini alır; liste kapanınca da kaydırma yeri durur.
                mail != null -> {
                    Message(mail = mail, onBack = { opened = null })
                }

                else -> {
                    Inbox(opened = null, onOpen = { opened = it }, scroll = scroll, tagKey = "count")
                }
            }
        }
    }
}

/**
 * Masaya konan bir katlanabilir için: üstte bakılan, altta kontroller. `TwoPaneOrientation.Stacked` birinci paneli
 * üste koyar; burada üstteki yerin %60'ını alır.
 *
 * Karttaki pencere seçicisinden "Masa"yı seç: pencere 701 × 841 dp'dir ve kat yeri ortasında yatay durur. Düzen masa
 * duruşunda pencerenin bütün yüksekliğini alır, `byPosture(flat = 360.dp, tabletop = window.size.height)`, ve
 * paneller tam kat yerinde ayrılır: video üst yarıda, kontroller alt yarıda. Öteki pencerelerde düzen 360 dp
 * yüksekliğindedir ve payla bölünür. "Kitap"ta kat yeri dikeydir, alt alta iki paneli ayırmaz: pay geçer.
 */
@DemoExample(DemoComponent.AdaptiveTwoPane, "Masada: üstte video, altta kontroller", windowed = true, folds = true)
@Composable
internal fun AdaptiveTwoPaneTabletop() {
    val window = PantrixTheme.window
    var playing by rememberSaveable { mutableStateOf(false) }
    var second by rememberSaveable { mutableIntStateOf(VIDEO_START) }
    PantrixTwoPane(
        first = { Player(playing = playing, second = second) },
        second = {
            PlayerControls(
                playing = playing,
                onPlay = { playing = !playing },
                onBack = { second = (second - SKIP).coerceAtLeast(0) },
                onForward = { second = (second + SKIP).coerceAtMost(VIDEO_LENGTH) }
            )
        },
        modifier = Modifier.fillMaxWidth().height(window.byPosture(flat = 360.dp, tabletop = window.size.height)),
        orientation = TwoPaneOrientation.Stacked,
        firstSize = PaneSize.Fraction(0.6f),
        tagKey = "player"
    )
}

/**
 * Panellerin ölçüsü ve yönü. Seçicilerle birincinin payını, panellerin yönünü ve okuma yönünü değiştir: her panel
 * kendi boyutunu yazar.
 *
 * - **Pay.** `PaneSize.Fraction(0.3f)` birinciye, aradaki boşluk düşüldükten sonra kalan yerin %30'unu verir.
 * - **Sabit.** `PaneSize.Fixed(200.dp)` birinciye 200 dp verir; yer bundan darsa birinci bütün yeri alır.
 * - **Alt alta.** `TwoPaneOrientation.Stacked`'da pay ve sabit boyut yüksekliğe uygulanır.
 * - **Sağdan sola.** Yan yana iki panelde birinci sağa geçer; alt alta ikisi yerinde kalır. Uygulama okuma yönünü
 *   dilinden alır; burada `LocalLayoutDirection` ile yalnızca bu iki panele verildi.
 */
@DemoExample(DemoComponent.AdaptiveTwoPane, "Pay, sabit boyut, yön ve okuma yönü", uses = ["SIZES"])
@Composable
internal fun AdaptiveTwoPaneSizes() {
    var size by rememberSaveable { mutableIntStateOf(0) }
    var stacked by rememberSaveable { mutableStateOf(false) }
    var rtl by rememberSaveable { mutableStateOf(false) }
    val spacing = PantrixTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        PantrixSegmentButton(
            options = SIZES.mapIndexed { index, (label, _) -> SegmentOption(index, label, tagKey = "size_$index") },
            selected = size,
            onSelect = { size = it },
            tagKey = "size"
        )
        PantrixSegmentButton(
            options = listOf(
                SegmentOption(false, "Yan yana", tagKey = "side_by_side"),
                SegmentOption(true, "Alt alta", tagKey = "stacked")
            ),
            selected = stacked,
            onSelect = { stacked = it },
            tagKey = "orientation"
        )
        PantrixSegmentButton(
            options = listOf(
                SegmentOption(false, "Soldan sağa", tagKey = "ltr"),
                SegmentOption(true, "Sağdan sola", tagKey = "rtl")
            ),
            selected = rtl,
            onSelect = { rtl = it },
            tagKey = "direction"
        )
    }
    val direction = if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        PantrixTwoPane(
            first = { MeasuredPane(name = "Birinci", color = PantrixTheme.colors.primary.container) },
            second = { MeasuredPane(name = "İkinci", color = PantrixTheme.colors.surface) },
            modifier = Modifier.fillMaxWidth().height(240.dp),
            orientation = if (stacked) TwoPaneOrientation.Stacked else TwoPaneOrientation.SideBySide,
            firstSize = SIZES[size].second,
            tagKey = "sizes"
        )
    }
}

/**
 * Sürüklenen bir ayırıcı: metin üstte, ağaç altta, aralarında bir tutamak. Tutamağı sürükle ya da bağlı bir klavyede
 * ona Tab'la gelip yukarı ve aşağı oklarına bas: üstteki panel uzar ya da kısalır, her panel kendi boyutunu yazar.
 * Home ve End üstteki paneli en kısa ve en uzun hâline götürür; hiçbir panel 120 dp'den kısa olmaz.
 *
 * Tutamak `onFirstSizeChange` verilince gelir. Pay bir pay olarak bildirilir; uygulama onu tutar ve `firstSize`'a geri
 * verir, paneller ancak o zaman yer değiştirir. Ekran okuyucu tutamağı "Bölme boyutu" adıyla ve üstteki panelin
 * yerdeki payıyla okur, payı kendisi de değiştirebilir. Bir kat yeri yeri ikiye ayırıyorsa tutamak yoktur: panelleri
 * kat yeri dizer.
 *
 * Çubuk burada `PaneHandleColors` ile kendi renklerindedir: dururken güçlü kenar çizgisinin, üstüne gelinince ve
 * sürüklenirken birincil rengin. Verilmeyen renk, odaktaki gibi, temanınkidir.
 */
@DemoExample(DemoComponent.AdaptiveTwoPane, "Sürüklenen ayırıcı: üstte metin, altta ağaç")
@Composable
internal fun AdaptiveTwoPaneHandle() {
    var share by rememberSaveable { mutableFloatStateOf(0.5f) }
    PantrixTwoPane(
        first = { MeasuredPane(name = "Metin", color = PantrixTheme.colors.primary.container) },
        second = { MeasuredPane(name = "Ağaç", color = PantrixTheme.colors.surface) },
        modifier = Modifier.fillMaxWidth().height(360.dp),
        orientation = TwoPaneOrientation.Stacked,
        firstSize = PaneSize.Fraction(share),
        tagKey = "split",
        onFirstSizeChange = { size -> if (size is PaneSize.Fraction) share = size.fraction },
        handleColors = PaneHandleColors(
            bar = PantrixTheme.colors.borderStrong,
            hoveredBar = PantrixTheme.colors.primary.color
        )
    )
}

/**
 * Kat yerine göre dizilen kendi düzenini yazmak için: `rememberFoldsInNode()` kat yerlerini bir düğümün kendi
 * koordinatlarında, pikselle verir. `modifier`'ını düğüme koy ve ölçerken `folds`'u oku: düğüm yer değiştirdikçe,
 * pencere değiştikçe ve cihaz katlandıkça düzen yeniden ölçülür. Düğümü kesmeyen kat yeri listede yoktur.
 *
 * Buradaki araç çubuğu düğmelerini ortaya dizer. Dikey bir kat yeri onu kesiyorsa düğmelerin yarısı kat yerinin önüne,
 * yarısı arkasına geçer: hiçbir düğme kat yerine düşmez. Karttaki pencere seçicisinden "Kitap"ı seç: düğmeler
 * kat yerinin iki yanına ayrılır ve alttaki satır kat yerinin çubuktaki yerini yazar.
 */
@DemoExample(DemoComponent.AdaptiveTwoPane, "Kendi düzenin: rememberFoldsInNode", windowed = true, folds = true)
@Composable
internal fun AdaptiveTwoPaneFoldsInNode() {
    val folds = rememberFoldsInNode()
    val density = LocalDensity.current
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        FoldAwareToolbar(modifier = Modifier.fillMaxWidth().then(folds.modifier)) {
            TOOLS.forEachIndexed { index, tool ->
                PantrixButton(text = tool, onClick = {}, variant = ButtonVariant.Soft, tagKey = "tool_$index")
            }
        }
        val fold = folds.separatingFold
        val words = if (fold == null) {
            "Bu çubuğu kesen bir kat yeri yok"
        } else {
            with(density) {
                val start = fold.bounds.left.toDp().value.roundToInt()
                val end = fold.bounds.right.toDp().value.roundToInt()
                // Tek ekranlı bir katlanabilirin kat yeri bir çizgidir: başı ve sonu aynı yerdedir.
                val place = if (start == end) "$start" else "$start–$end"
                "Kat yeri çubuğun $place dp'sinde, ${fold.orientation.name}"
            }
        }
        PantrixText(
            text = words,
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary,
            tagKey = "fold_in_node"
        )
    }
}

/**
 * Bir önizlemede ya da bir testte katlanan bir pencere: `PantrixWindowFrame` bir kutuyu kendi başına pencere yapar.
 * İçindekiler `PantrixTheme.window` ile ona verilen pencereyi okur, kat yerini de kutunun köşesinden ölçer. Burada 280
 * × 160 dp'lik, ortasında kitap gibi yarı açık bir kat yeri olan bir pencere kuruldu: içindeki iki panel tam
 * kat yerinde ayrılır ve dar pencere kitap duruşunda iki panel yazar.
 *
 * Kat yerinin yeri pikselledir. `WindowFold`'un `bounds`'u kat yerinin kendisidir: katlanan bir telefonda kalınlığı
 * olmayan bir çizgi, iki ekranlı bir cihazda ekranı örten menteşe. Dokunulanlar onun dışında kalır.
 */
@DemoExample(DemoComponent.AdaptiveTwoPane, "Önizlemede katlanan bir pencere", uses = ["bookWindow"])
@Composable
internal fun AdaptiveTwoPaneWindowFrame() {
    val density = LocalDensity.current
    val window = remember(density) { bookWindow(DpSize(280.dp, 160.dp), density = density) }
    PantrixWindowFrame(
        window = window,
        modifier = Modifier.size(280.dp, 160.dp).border(1.dp, PantrixTheme.colors.border)
    ) {
        PantrixTwoPane(
            first = { MeasuredPane(name = "Sol sayfa", color = PantrixTheme.colors.surface) },
            second = { MeasuredPane(name = "Sağ sayfa", color = PantrixTheme.colors.surface) },
            modifier = Modifier.fillMaxSize(),
            tagKey = "framed"
        )
    }
    PantrixText(
        text = "${window.widthClass.name} genişlik · paneCount(): ${window.paneCount()} · " +
            "isBook: ${if (window.posture.isBook) "evet" else "hayır"}",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary,
        tagKey = "framed_window"
    )
}

/** [size] boyutunda, ortasında kitap gibi yarı açık, dikey bir kat yeri olan bir pencere: kat yeri bir çizgidir. */
internal fun bookWindow(
    size: DpSize,
    density: Density
): PantrixWindow = with(density) {
    val middle = size.width.toPx() / 2
    val fold = WindowFold(
        bounds = Rect(left = middle, top = 0f, right = middle, bottom = size.height.toPx()),
        orientation = FoldOrientation.Vertical,
        isHalfOpened = true,
        isSeparating = true,
        isOccluding = false
    )
    PantrixWindow(size, posture = WindowPosture(listOf(fold)))
}

/** Bir gelen kutusunun ileti listesi: her satır gönderen ve konu. [opened] açık olan iletidir. */
@Composable
private fun Inbox(
    opened: String?,
    onOpen: (String) -> Unit,
    scroll: ScrollState,
    tagKey: String
) {
    val colors = PantrixTheme.colors
    PantrixSurface(modifier = Modifier.fillMaxSize(), border = colors.border) {
        Column(modifier = Modifier.verticalScroll(scroll)) {
            MAILS.forEachIndexed { index, mail ->
                if (index > 0) PantrixHorizontalDivider()
                val selected = mail.id == opened
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(selected = selected, onClick = { onOpen(mail.id) })
                        .background(if (selected) colors.primary.container else Color.Transparent)
                        .padding(PantrixTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)
                ) {
                    val text = if (selected) colors.primary.onContainer else Color.Unspecified
                    PantrixText(text = mail.from, style = PantrixTheme.typography.callout, color = text, maxLines = 1)
                    PantrixText(
                        text = mail.subject,
                        style = PantrixTheme.typography.footnote,
                        color = if (selected) text else colors.textSecondary,
                        maxLines = 1,
                        tagKey = "${tagKey}_mail_${mail.id}"
                    )
                }
            }
        }
    }
}

/** Açılan ileti. [onBack] verilmişse, tek panelde, başında listeye dönen bir düğme durur. */
@Composable
private fun Message(
    mail: Mail,
    onBack: (() -> Unit)? = null
) {
    val spacing = PantrixTheme.spacing
    PantrixSurface(modifier = Modifier.fillMaxSize(), border = PantrixTheme.colors.border) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            if (onBack != null) {
                PantrixButton(
                    text = "Gelen kutusu",
                    onClick = onBack,
                    variant = ButtonVariant.Text,
                    leadingIcon = { PantrixIcon(PantrixIcons.ArrowBack, contentDescription = null) },
                    tagKey = "back"
                )
            }
            PantrixText(text = mail.subject, style = PantrixTheme.typography.headline, tagKey = "message_subject")
            PantrixText(
                text = mail.from,
                style = PantrixTheme.typography.footnote,
                color = PantrixTheme.colors.textSecondary
            )
            PantrixText(text = mail.body)
        }
    }
}

/** İki panel varken, henüz bir ileti açılmamışsa ikincinin yerinde durur. */
@Composable
private fun NothingOpened() {
    PantrixSurface(modifier = Modifier.fillMaxSize(), border = PantrixTheme.colors.border) {
        PantrixText(
            text = "Okumak için bir ileti seç",
            modifier = Modifier.align(Alignment.Center),
            color = PantrixTheme.colors.textSecondary,
            tagKey = "nothing_opened"
        )
    }
}

/** Videonun oynatıldığı yer: ortada oynatılırken duraklat, dururken oynat işareti; altında geçen süre. */
@Composable
private fun Player(
    playing: Boolean,
    second: Int
) {
    PantrixSurface(modifier = Modifier.fillMaxSize(), color = PantrixTheme.colors.textPrimary) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
        ) {
            PantrixIcon(
                imageVector = if (playing) PantrixIcons.Pause else PantrixIcons.Play,
                contentDescription = null,
                size = 48.dp,
                tint = PantrixTheme.colors.background
            )
            PantrixText(
                text = "${clock(second)} / ${clock(VIDEO_LENGTH)}",
                color = PantrixTheme.colors.background,
                tagKey = "video_time"
            )
        }
    }
}

/** Videonun kontrolleri: geri, oynat ya da duraklat, ileri. */
@Composable
private fun PlayerControls(
    playing: Boolean,
    onPlay: () -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit
) {
    PantrixSurface(modifier = Modifier.fillMaxSize(), border = PantrixTheme.colors.border) {
        Row(
            modifier = Modifier.align(Alignment.Center),
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixButton(text = "10 sn geri", onClick = onBack, variant = ButtonVariant.Outline, tagKey = "rewind")
            PantrixButton(text = if (playing) "Duraklat" else "Oynat", onClick = onPlay, tagKey = "play")
            PantrixButton(text = "10 sn ileri", onClick = onForward, variant = ButtonVariant.Outline, tagKey = "skip")
        }
    }
}

/** Kendi boyutunu yazan bir panel. */
@Composable
private fun MeasuredPane(
    name: String,
    color: Color
) {
    var size by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current
    val words = with(density) { "${size.width.toDp().value.roundToInt()} × ${size.height.toDp().value.roundToInt()}" }
    PantrixSurface(
        modifier = Modifier.fillMaxSize().onSizeChanged { size = it },
        color = color,
        border = PantrixTheme.colors.border
    ) {
        // Ölçüler soldan sağa yazılır: sağdan sola bir paragrafta genişlik ile yükseklik yer değiştirmiş okunurdu.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                PantrixText(text = name, style = PantrixTheme.typography.callout)
                PantrixText(text = "$words dp", style = PantrixTheme.typography.footnote)
            }
        }
    }
}

/**
 * Düğmelerini ortaya dizen bir araç çubuğu. Onu kesen dikey bir kat yeri varsa düğmelerin yarısı kat yerinin önünde
 * ona dayanır, yarısı arkasında ondan başlar.
 */
@Composable
private fun FoldAwareToolbar(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val folds = rememberFoldsInNode()
    val gap = PantrixTheme.spacing.sm
    Layout(content = content, modifier = modifier.then(folds.modifier)) { measurables, constraints ->
        val buttons = measurables.map { it.measure(constraints.copy(minWidth = 0)) }
        val space = gap.roundToPx()
        val width = constraints.maxWidth
        val height = buttons.maxOf { it.height }
        val fold = folds.separatingFold?.takeIf { it.orientation == FoldOrientation.Vertical }
        layout(width, height) {
            if (fold == null) {
                // Kat yeri yok: hepsi ortada.
                val row = buttons.sumOf { it.width } + space * (buttons.size - 1)
                var x = (width - row) / 2
                buttons.forEach { button ->
                    button.placeRelative(x, (height - button.height) / 2)
                    x += button.width + space
                }
            } else {
                // Kat yeri var: yarısı kat yerinin önünde ona dayalı, yarısı arkasında. Kat yeri ekranda olduğu yerde
                // durduğu için düğmeler ekrandaki yerlerine, soldan sağa konur; sırayı yazı yönü verir.
                val fromLeft = if (layoutDirection == LayoutDirection.Rtl) buttons.asReversed() else buttons
                val before = fromLeft.take(fromLeft.size / 2)
                var x = fold.bounds.left.roundToInt() - before.sumOf { it.width + space }
                fromLeft.forEachIndexed { index, button ->
                    if (index == before.size) x = fold.bounds.right.roundToInt() + space
                    button.place(x, (height - button.height) / 2)
                    x += button.width + space
                }
            }
        }
    }
}

/** [seconds] saniyenin dakika ve saniyesi: 01:05. */
private fun clock(seconds: Int): String =
    "${(seconds / MINUTE).toString().padStart(2, '0')}:${(seconds % MINUTE).toString().padStart(2, '0')}"

/** Bir gelen kutusunun bir iletisi. */
private class Mail(
    val id: String,
    val from: String,
    val subject: String,
    val body: String
)

private val MAILS = listOf(
    Mail("1", "Elif Kaya", "Yarınki toplantı", "Toplantıyı saat 10'a aldım. Sunumu bir gün önce paylaşır mısın?"),
    Mail("2", "Can Demir", "Sürüm notları", "1.4 sürümünün notlarını ekledim. Eksik gördüğün bir şey olursa yaz."),
    Mail("3", "Ayşe Yılmaz", "Tasarım incelemesi", "Yeni ayarlar ekranının taslakları hazır; perşembe bakalım mı?"),
    Mail("4", "Mert Şahin", "Fatura", "Ekim faturası ektedir. Ödeme ayın 30'una kadar yapılabilir."),
    Mail("5", "Zeynep Arslan", "Test sonuçları", "Gece çalışan testlerin hepsi geçti; tablet ekranında bir uyarı var."),
    Mail("6", "Deniz Aydın", "Öğle yemeği", "Cuma günü ekipçe dışarıda yiyelim mi? Yer önerisi olan yazsın."),
    Mail("7", "Burak Çelik", "Erişilebilirlik", "Ekran okuyucuyla bütün akışı denedim; iki düğmenin adı eksik."),
    Mail("8", "Selin Koç", "Yeni katılan", "Pazartesi ekibe yeni bir geliştirici katılıyor; ilk haftayı planlayalım."),
    Mail("9", "Emre Öztürk", "Sunucu bakımı", "Cumartesi gece 02:00 ile 04:00 arasında sunucular bakımda olacak."),
    Mail("10", "Ece Polat", "Kullanıcı görüşmeleri", "Bu hafta beş kullanıcıyla konuştum; notlar paylaşılan klasörde.")
)

/** Pay ve sabit boyut seçicisinin seçenekleri: adı ve birinci panele verdiği. */
private val SIZES = listOf(
    "Yarı yarıya" to PaneSize.Fraction(0.5f),
    "%30" to PaneSize.Fraction(0.3f),
    "200 dp" to PaneSize.Fixed(200.dp)
)

private val TOOLS = listOf("Kes", "Kopyala", "Yapıştır", "Sil")

private val INBOX_HEIGHT = 420.dp
private const val VIDEO_START = 83
private const val VIDEO_LENGTH = 225
private const val SKIP = 10
private const val MINUTE = 60

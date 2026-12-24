package com.pantrixui.android.demo.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.tab.PantrixTabs
import com.pantrixui.android.components.container.tab.TabIndicator
import com.pantrixui.android.components.container.tab.TabIndicatorWidth
import com.pantrixui.android.components.container.tab.TabItem
import com.pantrixui.android.components.container.tab.TabsColors
import com.pantrixui.android.components.container.tab.TabsStyle
import com.pantrixui.android.components.data.tag.PantrixTag
import com.pantrixui.android.components.data.tag.TagTone
import com.pantrixui.android.components.elements.badge.BadgeColors
import com.pantrixui.android.components.elements.badge.BadgeTone
import com.pantrixui.android.components.elements.badge.ItemBadge
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.typography.TypeRole
import kotlinx.coroutines.launch

/**
 * Aynı içeriğin görünümleri arasında geçen bir sekme satırı: biri seçilidir ve bir işaret, bir sonraki seçilene kayar.
 *
 * Sekmeler yalnızca satırdır; seçilen görünümü uygulama, satırın altında kendisi çizer. Hangi sekmenin seçili olduğu
 * da ekranın durumudur: satıra sırası verilir (`selectedIndex`), kullanıcının seçtiği geri bildirilir (`onSelect`).
 * Satır kendiliğinden bir şey seçmez.
 *
 * - **İşaret.** Seçili sekmeyi stilin `indicator`'ı işaretler: altında bir çizgi, üstünde bir çizgi, arkasında bir hap
 *   ya da yalnızca rengi. İşaret seçim değişince kayar; hareketin azaltıldığı temada yerine hemen geçer.
 * - **Paylaşılan ya da kayan satır.** Sekmeler satırın genişliğini paylaşır. `scrollable` ile her biri etiketi kadar
 *   geniştir ve satır yana kayar: seçili sekmede açılır, sonra seçileni ortasına getirir.
 * - **İkon ve rozet.** `TabItem.icon` etiketin önünde, `TabItem.badge` arkasında durur: bir sayı ya da bir nokta.
 *   Sekme dar kaldığında kısaltılan etikettir, rozet bütün kalır. Rozet 99'u aşan sayıyı "99+" diye yazar;
 *   `ItemBadge.maxCount` bu sınırı yükseltir, `ItemBadge.compact` sayıyı temanın dilinde binlerle kısaltır.
 * - **Devre dışı sekme.** `enabled`'ı false olan sekmeye basmak bir şey yapmaz, ok tuşları onu atlar ve hangi renk
 *   verilirse verilsin temanın devre dışı yazı rengiyle çizilir.
 * - **Klavye.** Takılı bir klavyede satır Tab tuşu için tek bir duraktır, seçili sekmenin üstünde. Ok tuşları sonraki
 *   ve önceki sekmeyi seçer, sağdan sola düzende ters yönde; Home ve End ilkini ve sonuncuyu. Bir sekme odaktayken odak
 *   seçimle birlikte gider.
 * - **Ekran okuyucu.** Her sekme, seçili olup olmadığını söyleyen bir sekmedir ve hepsi tek bir gruptur. Rozetin
 *   açıklaması etiketten sonra, sekmenin parçası olarak okunur.
 * - **Ölçüler.** Bir sekme 48dp yüksekliğindedir ve hiçbir zaman dokunma hedefinden alçak olmaz; işaret 3dp
 *   kalınlığındadır.
 * - **Renk.** Satırın kendi dolgusu yoktur: sayfanın ya da bir yüzeyin üstünde durur. `TabsColors` seçili ve seçili
 *   olmayan sekmelerin, işaretin ve alttaki ince çizginin rengini verir.
 * - **Kapatılan sekme.** `TabItem.onClose` verilen sekmenin sonunda bir çarpı durur; Delete tuşu ve TalkBack'in
 *   "Kapat" eylemi de onu kapatır. `trailing` son sekmenin hemen ardına bir düğme koyar: yeni bir sekme açan "+".
 * - **Otomasyon.** `tagKey` ile satır `Tabs_<tagKey>`, sekmeleri `Tabs_<tagKey>.Tab_<key>` olur. Bir seçim, sekmenin
 *   sırasıyla ve basışla mı tuşla mı yapıldığıyla bildirilir; etiketiyle hiçbir zaman.
 */
@DemoPage(
    DemoComponent.Tabs,
    api = ["PantrixTabs", "TabItem", "ItemBadge", "TabIndicator", "TabIndicatorWidth", "TabsStyle", "TabsColors"]
)
internal object TabsDemo

/**
 * En yalın hâli: satırın genişliğini eşit paylaşan üç sekme ve altında seçilen görünüm. Seçili sekmenin sırası ekranın
 * durumudur; `rememberSaveable` ile tutulur ve ekran dönünce kaybolmaz.
 *
 * Görünümü sekmeler çizmez: altındaki metin burada, `when` ile seçilir. Varsayılan işaret seçili sekmenin altındaki
 * çizgidir.
 */
@DemoExample(DemoComponent.Tabs, "Bir profilin görünümleri")
@Composable
internal fun TabsPlain() {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    PantrixTabs(
        tabs = listOf(
            TabItem(label = "Genel", tagKey = "general"),
            TabItem(label = "Güvenlik", tagKey = "security"),
            TabItem(label = "Bildirimler", tagKey = "notifications")
        ),
        selectedIndex = tab,
        onSelect = { tab = it },
        tagKey = "profile"
    )
    PantrixText(
        text = when (tab) {
            0 -> "Ad, e-posta ve dil"
            1 -> "Parola ve iki adımlı doğrulama"
            else -> "Hangi bildirimlerin geleceği"
        },
        color = PantrixTheme.colors.textSecondary
    )
}

/**
 * `TabItem.badge` etiketin arkasına bir `ItemBadge` koyar: `count` verilirse bir sayı, verilmezse bir nokta.
 * "Hareketler" sekmesi görülmemiş hareketlerin sayısını gösterir; sekme açılınca sayı sıfırlanır ve rozet kalkar.
 * "Ayarlar"daki nokta bekleyen bir güncellemeyi söyler.
 *
 * TalkBack rozetin `contentDescription`'ını sekmenin adından sonra okur: "Hareketler, 3 yeni hareket". Tek başına bir
 * sayı neyi saydığını söylemez; bu yüzden açıklamanın varsayılanı yoktur, null vermek bir karardır.
 */
@DemoExample(DemoComponent.Tabs, "Rozetli sekmeler")
@Composable
internal fun TabsBadges() {
    var view by rememberSaveable { mutableIntStateOf(0) }
    var unseen by rememberSaveable { mutableIntStateOf(3) }
    PantrixTabs(
        tabs = listOf(
            TabItem(label = "Özet", tagKey = "overview"),
            TabItem(
                label = "Hareketler",
                tagKey = "activity",
                badge = if (unseen > 0) ItemBadge(contentDescription = "$unseen yeni hareket", count = unseen) else null
            ),
            TabItem(
                label = "Ayarlar",
                tagKey = "settings",
                badge = ItemBadge(contentDescription = "Güncelleme var", tone = BadgeTone.Primary)
            )
        ),
        selectedIndex = view,
        onSelect = { chosen ->
            view = chosen
            if (chosen == 1) unseen = 0
        },
        tagKey = "account"
    )
    PantrixText(
        text = when (view) {
            0 -> "Hesabın özeti: bakiye ve son hareketler"
            1 -> "Son otuz günün hareketleri"
            else -> "Bildirimler, dil ve gizlilik"
        },
        color = PantrixTheme.colors.textSecondary
    )
}

/**
 * Seçili sekmeyi neyin işaretlediğini stil söyler: `TabsStyle(indicator = ...)`. Dört satır aynı seçimi gösterir ve
 * her birinin üstünde işaretinin adı yazar; birinde başka bir sekmeye bas, dördü birlikte değişir.
 *
 * `Underline` varsayılandır: seçili sekmenin alt kenarında bir çizgi. `Top` aynı çizgiyi üst kenara koyar,
 * değiştirdiği içeriğin altında duran bir satır için. `Pill` seçili sekmenin arkasına `primary` rolünün soluk
 * dolgusunda bir hap koyar ve satırın altındaki ince çizgiyi çizmez: bir segment düğmesine benzer, burada bir grafiğin
 * dönemini seçer. `None` işaret çizmez; seçili sekmeyi yalnızca rengi söyler.
 */
@DemoExample(DemoComponent.Tabs, "Seçili sekmenin işareti", uses = ["PERIODS"])
@Composable
internal fun TabsIndicators() {
    var period by rememberSaveable { mutableIntStateOf(1) }
    val caption = PantrixTheme.typography.caption
    val quiet = PantrixTheme.colors.textSecondary
    PantrixText(text = "Underline", style = caption, color = quiet)
    PantrixTabs(tabs = PERIODS, selectedIndex = period, onSelect = { period = it }, tagKey = "underline")
    PantrixText(text = "Top", style = caption, color = quiet)
    PantrixTabs(
        tabs = PERIODS,
        selectedIndex = period,
        onSelect = { period = it },
        style = TabsStyle(indicator = TabIndicator.Top),
        tagKey = "top"
    )
    PantrixText(text = "Pill", style = caption, color = quiet)
    PantrixTabs(
        tabs = PERIODS,
        selectedIndex = period,
        onSelect = { period = it },
        style = TabsStyle(indicator = TabIndicator.Pill),
        tagKey = "period"
    )
    PantrixText(text = "None", style = caption, color = quiet)
    PantrixTabs(
        tabs = PERIODS,
        selectedIndex = period,
        onSelect = { period = it },
        style = TabsStyle(indicator = TabIndicator.None),
        tagKey = "none"
    )
}

/**
 * Satıra sığmayacak kadar çok kategori, her biri ikonuyla. `scrollable = true` ile her sekme etiketi kadar geniştir
 * ve satır yana kayar. Seçilen sekme satırın ortasına gelir, böylece iki yanındaki sekmeler de görünür ve basılır.
 *
 * "Gelen kutusu"ndaki sayı yazılan en büyük sayıyı aşar: "99+". "Yıldızlı"nın rozeti `maxCount = 999` ile yüzlerce
 * iletiyi tam yazar: "142". "Günlük"ün rozeti `compact = true` ile sayıyı bir kartın rakamı gibi binlerle kısaltır,
 * temanın dilinde: İngilizcede "884.4K", Türkçede "884,4 B". Sayı bir Long da olabilir. Son kategori devre dışıdır:
 * basılamaz ve ok tuşları onu atlar.
 */
@DemoExample(DemoComponent.Tabs, "Yana kayan, ikonlu kategoriler", uses = ["CATEGORIES"])
@Composable
internal fun TabsScrollable() {
    var category by rememberSaveable { mutableIntStateOf(0) }
    PantrixTabs(
        tabs = CATEGORIES,
        selectedIndex = category,
        onSelect = { category = it },
        scrollable = true,
        tagKey = "categories"
    )
}

/**
 * Seçimi kullanıcı kadar uygulama da değiştirir. Burada seçili sekme bir pager'ın sayfasıdır: sayfayı yana kaydır,
 * işaret yeni sekmeye kayar. Bir sekmeye basıldığında sekmeler yalnızca basılanı bildirir; sayfayı çeviren
 * `onSelect`'teki koddur.
 */
@DemoExample(DemoComponent.Tabs, "Kaydırılan sayfalarla birlikte")
@Composable
internal fun TabsWithAPager() {
    val pager = rememberPagerState { 3 }
    val scope = rememberCoroutineScope()
    PantrixTabs(
        tabs = listOf(
            TabItem(label = "Fotoğraflar", tagKey = "photos"),
            TabItem(label = "Videolar", tagKey = "videos"),
            TabItem(label = "Belgeler", tagKey = "documents")
        ),
        selectedIndex = pager.currentPage,
        onSelect = { scope.launch { pager.animateScrollToPage(it) } },
        tagKey = "library"
    )
    HorizontalPager(state = pager, modifier = Modifier.height(96.dp)) { page ->
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            PantrixText(
                text = when (page) {
                    0 -> "248 fotoğraf"
                    1 -> "12 video"
                    else -> "37 belge"
                }
            )
        }
    }
}

/**
 * `selectedIndex` sekmelerin dışında bir sıra olduğunda hiçbir sekme seçili değildir ve işaret çizilmez: uygulama,
 * sekmelerden hiçbirinin görünümü olmayan bir yerdedir. Düğmeye bas: seçim kalkar. Bir sekmeye bas: geri gelir.
 */
@DemoExample(DemoComponent.Tabs, "Seçili sekme olmadan")
@Composable
internal fun TabsNoSelection() {
    var view by rememberSaveable { mutableIntStateOf(0) }
    PantrixTabs(
        tabs = listOf(
            TabItem(label = "Akış", tagKey = "feed"),
            TabItem(label = "Keşfet", tagKey = "explore"),
            TabItem(label = "Kayıtlar", tagKey = "saved")
        ),
        selectedIndex = view,
        onSelect = { view = it },
        tagKey = "home"
    )
    PantrixButton(
        text = "Arama sonuçlarını aç",
        onClick = { view = -1 },
        variant = ButtonVariant.Outline,
        size = ButtonSize.Small,
        tagKey = "tabs_open_search"
    )
    PantrixText(
        text = if (view < 0) "Arama sonuçları açık: hiçbir sekme seçili değil" else "Bir sekmenin görünümü açık",
        color = PantrixTheme.colors.textSecondary
    )
}

/**
 * `colors` satıra temanın değil, verilen renkleri verir. İlk satıra seçili sekmenin ve çizginin rengi verildi; seçili
 * olmayanlar ve alttaki ince çizgi temanın renginde kalır. "Bekleyen" sekmesinin rozeti de tonunun değil, kendisine
 * verilen rengin dolgusuyla çizilir.
 *
 * İkinci satır bir hap satırı ve yalnızca hapın dolgusu verildi. O dolgu temanın bir rolünün rengi olduğu için seçili
 * etiketin rengini tema eşleştirir. Hiçbir rolde olmayan bir dolguda `selectedContent` de verilir.
 */
@DemoExample(DemoComponent.Tabs, "Kendi renkleriyle", uses = ["PERIODS"])
@Composable
internal fun TabsOwnColors() {
    val own = ownColors()
    var order by rememberSaveable { mutableIntStateOf(0) }
    var period by rememberSaveable { mutableIntStateOf(0) }
    PantrixTabs(
        tabs = listOf(
            TabItem(
                label = "Bekleyen",
                tagKey = "pending",
                badge = ItemBadge(
                    contentDescription = "2 bekleyen sipariş",
                    count = 2,
                    colors = BadgeColors(container = own.color, content = own.onColor)
                )
            ),
            TabItem(label = "Kargoda", tagKey = "shipped"),
            TabItem(label = "Teslim edildi", tagKey = "delivered")
        ),
        selectedIndex = order,
        onSelect = { order = it },
        colors = TabsColors(selectedContent = own.color, indicator = own.color),
        tagKey = "orders"
    )
    PantrixTabs(
        tabs = PERIODS,
        selectedIndex = period,
        onSelect = { period = it },
        style = TabsStyle(indicator = TabIndicator.Pill),
        colors = TabsColors(indicator = PantrixTheme.colors.success.container),
        tagKey = "success_pill"
    )
}

/**
 * Belgelerin sekmeleri: her biri `onClose` ile kapatılır, son sekmenin ardındaki "+" (`trailing`) yeni bir belge açar
 * ve onu seçer. Çarpı odak almaz ve ayrıca okunmaz: odaktaki sekme Delete ile, TalkBack'te "Kapat" eylemiyle kapanır.
 * Tek kalan sekmenin çarpısı yoktur. Satırın altında ince çizgi yok: `TabsStyle(dividerWidth = 0.dp)`.
 * Kaydedilmemiş bir belgenin (`unsaved`) çarpısının yerinde bir nokta durur: noktaya basmak da sekmeyi kapatır; bir
 * fare üstüne gelince ya da sekme klavyenin odağındayken nokta çarpıya döner. "Belge 2" ve yeni açılanlar
 * kaydedilmemiştir.
 */
@DemoExample(DemoComponent.Tabs, "Kapatılan sekmeler ve sonlarında bir düğme")
@Composable
internal fun TabsClosable() {
    var documents by rememberSaveable { mutableStateOf(listOf(1, 2, 3)) }
    var chosen by rememberSaveable { mutableIntStateOf(0) }
    var unsaved by rememberSaveable { mutableStateOf(listOf(2)) }
    PantrixTabs(
        tabs = documents.map { number ->
            TabItem(
                label = "Belge $number",
                tagKey = "document_$number",
                onClose = if (documents.size > 1) {
                    {
                        val at = documents.indexOf(number)
                        documents = documents - number
                        if (at < chosen || chosen > documents.lastIndex) chosen = (chosen - 1).coerceAtLeast(0)
                    }
                } else {
                    null
                },
                unsaved = number in unsaved
            )
        },
        selectedIndex = chosen,
        onSelect = { chosen = it },
        scrollable = true,
        style = TabsStyle(dividerWidth = 0.dp),
        trailing = {
            PantrixIconButton(
                imageVector = PantrixIcons.Plus,
                contentDescription = "Yeni belge",
                onClick = {
                    val next = (documents.maxOrNull() ?: 0) + 1
                    documents = documents + next
                    unsaved = unsaved + next
                    chosen = documents.lastIndex
                },
                tagKey = "new_document"
            )
        },
        tagKey = "documents"
    )
}

/** Bir grafiğin dönemi. */
private val PERIODS = listOf(
    TabItem(label = "Gün", tagKey = "day"),
    TabItem(label = "Hafta", tagKey = "week"),
    TabItem(label = "Ay", tagKey = "month")
)

/** Satıra sığmayacak kadar çok kategori, her biri ikonuyla. Sonuncusu devre dışı. */
private val CATEGORIES = listOf(
    TabItem(
        label = "Gelen kutusu",
        icon = PantrixIcons.Inbox,
        tagKey = "inbox",
        badge = ItemBadge(contentDescription = "99'dan fazla okunmamış ileti", count = 128)
    ),
    TabItem(
        label = "Yıldızlı",
        icon = PantrixIcons.Star,
        tagKey = "starred",
        badge = ItemBadge(
            contentDescription = "142 yıldızlı ileti",
            count = 142,
            tone = BadgeTone.Info,
            maxCount = 999
        )
    ),
    TabItem(
        label = "Günlük",
        icon = PantrixIcons.Menu,
        tagKey = "log",
        badge = ItemBadge(
            contentDescription = "884.400 kayıt",
            count = 884_400L,
            tone = BadgeTone.Neutral,
            compact = true
        )
    ),
    TabItem(label = "Klasörler", icon = PantrixIcons.Folder, tagKey = "folders"),
    TabItem(label = "Kişiler", icon = PantrixIcons.Person, tagKey = "people"),
    TabItem(label = "Takvim", icon = PantrixIcons.Calendar, tagKey = "calendar"),
    TabItem(label = "Arama", icon = PantrixIcons.Search, tagKey = "search"),
    TabItem(label = "Arşiv", icon = PantrixIcons.Folder, enabled = false, tagKey = "archive")
)

/**
 * Alt çizgi yalnızca etiket kadar (`TabsStyle.indicatorWidth = TabIndicatorWidth.Content`): sekmenin iç boşluğu
 * çizginin dışında kalır. Etiketler stilin yazısıyla yazılır (`labelRole`), seçili olan kalın (`selectedLabelWeight`),
 * ötekiler yarı kalın (`labelWeight`). Sekmelerin iç boşluğu yok, aralarında `gap` kadar boşluk var: ilk etiket satırın
 * kenarından başlar, etiketler 18dp aralıklı durur.
 */
@DemoExample(DemoComponent.Tabs, "Etiket kadar alt çizgi")
@Composable
internal fun TabsUnderlinedLabels() {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    PantrixTabs(
        tabs = listOf(TabItem("Genel bakış", tagKey = "overview"), TabItem("Geçmiş", tagKey = "history")),
        selectedIndex = tab,
        onSelect = { tab = it },
        scrollable = true,
        style = TabsStyle(
            horizontalPadding = 0.dp,
            edgePadding = 0.dp,
            minTabWidth = 0.dp,
            gap = 18.dp,
            indicatorWidth = TabIndicatorWidth.Content,
            labelRole = TypeRole.Body,
            labelWeight = FontWeight.SemiBold,
            selectedLabelWeight = FontWeight.Bold
        ),
        tagKey = "underlined"
    )
}

/**
 * Bir sekme etiketinin yanında kendi içeriğini taşıyabilir: `trailing` etiketin ardından, `leading` ikonun yerinde
 * durur. İçindeki yazı ve ikon, kendi rengi yoksa sekmenin durumunun rengini alır. Burada bir sekmenin yeni olduğunu
 * küçük bir `PantrixTag` söyler, ötekinin başında durumunu gösteren bir nokta var. Ekran okuyucu etiketten sonra
 * yuvadaki sözü de okur.
 */
@DemoExample(DemoComponent.Tabs, "Etiketin yanında bir söz")
@Composable
internal fun TabsWithSlots() {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val live = PantrixTheme.colors.success.color
    PantrixTabs(
        tabs = listOf(
            TabItem("Belgeler", tagKey = "docs"),
            TabItem("Sohbet", trailing = { PantrixTag(text = "Yeni", tone = TagTone.Info) }, tagKey = "chat"),
            TabItem("Yayın", leading = { Box(Modifier.size(8.dp).background(live, CircleShape)) }, tagKey = "live")
        ),
        selectedIndex = tab,
        onSelect = { tab = it },
        scrollable = true,
        tagKey = "slots"
    )
}

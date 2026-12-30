package com.pantrixui.android.demo.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import com.pantrixui.android.components.elements.badge.ItemBadge
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.divider.PantrixVerticalDivider
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.navigation.sidebar.PantrixSidebar
import com.pantrixui.android.components.navigation.sidebar.SidebarColors
import com.pantrixui.android.components.navigation.sidebar.SidebarFlyout
import com.pantrixui.android.components.navigation.sidebar.SidebarGroup
import com.pantrixui.android.components.navigation.sidebar.SidebarItem
import com.pantrixui.android.components.navigation.sidebar.SidebarSlotScope
import com.pantrixui.android.components.navigation.sidebar.SidebarStyle
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.HorizontalScrollFrame
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.shape.ShapeRole

/**
 * Bir uygulamanın yanındaki hedefler sütunu: gruplar, içinde hedefleri olan bölümler ve yer daraldığında indiği ikon
 * rayı. Geniş bir pencerenin gezinmesidir: bu uygulamanın 600dp'den geniş bir penceredeki yan menüsü de bir
 * `PantrixSidebar`'dır.
 *
 * Sidebar bulunduğu yerin boyu kadardır. Gerçek bir ekranda `PantrixScaffold`'un yan çubuğudur: pencere boyundadır ve
 * scaffold'un verdiği `insets` ile satırlarını sistem çubuklarının dışında tutar. Burada kayan bir sayfanın içinde
 * durduğu için her örnek boyu belli bir kutudadır; yanındaki alan açık olan hedefi yazar.
 *
 * - **İki düzey.** Satırlar gruplar hâlinde verilir (`SidebarGroup`) ve gruplar arasına bir çizgi çekilir; adı olan
 *   bir grubun adı satırlarının üstünde yazar. Çocukları olan satır bir bölümdür, hedef değildir: basılınca yerinde
 *   açılır ya da kapanır. Daha derini yoktur: bir çocuğun çocukları çizilmez.
 * - **Durum uygulamanındır.** Bulunulan hedef (`selected`) ve açık bölümler (`expanded`) çağıranın durumudur; bir
 *   satıra basmak yalnızca ister (`onSelect`, `onExpandedChange`). Kendi durumunu tutan bir sidebar geri hareketiyle,
 *   bir bağlantıyla açılan sayfayla ve geri yüklenen bir süreçle çatışırdı.
 * - **Tek bölüm açık.** `singleExpanded` ile, ki varsayılandır, bir bölümü açmak açık olanı kapatır: altı bölümlü bir
 *   sidebar altı satır boyunda kalır. false verilince birden çok bölüm açık kalabilir.
 * - **İkon rayı.** `collapsed` sidebar'ı ikonlardan bir raya indirir: bir hedefin adını ikonu taşır ve bir tooltip
 *   gösterir. Bir bölüm içindekileri rayın yanında açar (`flyout`): bir kartta ya da sayfayı yana iten bir sütunda.
 *   İkonu olmayan bir üst düzey satır rayda adının baş harfiyle durur.
 * - **Kendiliğinden daralır.** `adaptive` ile, ki varsayılandır, sidebar sütununun yanında sayfaya 840dp kalmıyorsa
 *   kendiliğinden raya iner.
 * - **Başlık, sabit hedefler, alt bilgi.** `header` satırların üstünde, `footerItems` ve `footer` altında durur;
 *   hiçbiri kaymaz. Başlık ve alt bilgi hangi hâlde olduklarını `SidebarSlotScope.collapsed` ile öğrenir.
 * - **Nerede olunduğu.** Bulunulan hedef üç yolla belli olur: dolgusu, daha kalın yazısı ve TalkBack için seçili
 *   durumu. Onu tutan bölümün adı da kalın yazılır; rayda o bölüm dolguyu ve kenardaki çubuğu taşır.
 * - **Boy ve kaydırma.** Satırlar başlıkla sabit hedeflerin arasında kalan yeri alır ve sığmadığında kendi içinde
 *   kayar; kayarken kenarında Pantrix'in kaydırma çubuğu durur. Bir satır 48dp'lik dokunma hedefinden alçak olmaz ve
 *   büyüyen yazıyla birlikte uzar.
 * - **Renkler ve stil.** `SidebarColors` dolguyu, yazıyı, seçili satırı, çizgileri ve raydaki çubuğu boyar;
 *   `SidebarStyle` genişliği, satırları ve köşeleri verir. Sütun 248dp, ray 76dp genişliğindedir. `textStyle`
 *   satırların, `titleTextStyle` grup başlıklarının yazısını verir; bulunulan hedef verilen yazıdan bir kademe
 *   kalındır.
 * - **Ekran okuyucu ve klavye.** Bir bölüm açık olup olmadığını söyler; kapalı bir bölüm içindekileri hiç kurmaz.
 *   Rayın açtığı sütun geri hareketi ve Escape ile kapanır ve odak bölümün satırına döner.
 */
@DemoPage(
    DemoComponent.Sidebar,
    api = [
        "PantrixSidebar",
        "SidebarGroup",
        "SidebarItem",
        "SidebarSlotScope",
        "SidebarFlyout",
        "SidebarStyle",
        "SidebarColors"
    ]
)
internal object SidebarDemo

/**
 * En yalın hâli: gruplar hâlinde satırlar (`groups`), bulunulan hedefin anahtarı (`selected`), açık bölümlerin
 * anahtarları (`expanded`) ve ikisinin değişmesini isteyen iki geri bildirim. Sidebar kendiliğinden bir şey
 * değiştirmez; durum burada `rememberSaveable` ile tutulur ve ekran dönünce kaybolmaz.
 *
 * "Kalite" ve "Sürümler" birer bölümdür: basılınca yerinde açılır, biri açılınca öteki kapanır. "Çökmeler"i seç ve
 * "Kalite"yi kapat: bölümün adı kalın kalır, kapalıyken de nerede olunduğu belli olur. "Arşiv" ve "Faturalar"
 * basılamaz.
 *
 * `adaptive = false` verildi: sidebar burada bir kutunun içinde durur ve varsayılan hâliyle raya inerdi; bunu
 * "Kendiliğinden daralır" örneği gösterir. Kutunun boyu 480dp: sidebar bulunduğu yerin boyu kadardır.
 */
@DemoExample(DemoComponent.Sidebar, "Gruplar ve bölümler", uses = ["SidebarFrame", "OpenPage", "GROUPS"])
@Composable
internal fun SidebarGroupsAndSections() {
    var where by rememberSaveable { mutableStateOf("overview") }
    var open by rememberSaveable { mutableStateOf(listOf("quality")) }
    SidebarFrame(height = 480.dp) {
        PantrixSidebar(
            groups = GROUPS,
            selected = where,
            onSelect = { where = it },
            expanded = open.toSet(),
            onExpandedChange = { open = it.toList() },
            adaptive = false,
            tagKey = "plain"
        )
        OpenPage(where)
    }
}

/**
 * `singleExpanded = false`: bir bölümü açmak ötekini kapatmaz. "Sürümler"i aç: "Kalite" de açık kalır.
 *
 * Sidebar, satırları kutusuna sığmadığında onları kendi içinde kaydırır: telefonda iki bölüm birden açılınca 480dp'lik
 * kutuda böyle olur.
 */
@DemoExample(DemoComponent.Sidebar, "Birden çok bölüm açık kalabilir")
@Composable
internal fun SidebarManySections() {
    var where by rememberSaveable { mutableStateOf("overview") }
    var open by rememberSaveable { mutableStateOf(listOf("quality")) }
    SidebarFrame(height = 480.dp) {
        PantrixSidebar(
            groups = GROUPS,
            selected = where,
            onSelect = { where = it },
            expanded = open.toSet(),
            onExpandedChange = { open = it.toList() },
            adaptive = false,
            singleExpanded = false,
            tagKey = "many"
        )
        OpenPage(where)
    }
}

/**
 * Bir grubun adı satırlarının üstünde durur: `SidebarGroup(items, title = "Rehberler")`. Ad küçük, büyük harflerle ve
 * sessiz renkte yazılır, TalkBack onu bir başlık olarak duyar: bir belgelemenin "Başlarken" ve "Rehberler" bölümleri
 * gibi. Adı olmayan bir grup yalnızca bir çizgiyle ayrılır.
 *
 * Rayda adlara yer yoktur: "Raya çevir"e bas, gruplar yine bir çizgiyle ayrılır.
 */
@DemoExample(DemoComponent.Sidebar, "Adı olan gruplar", uses = ["SidebarFrame", "OpenPage", "TITLED"])
@Composable
internal fun SidebarTitledGroups() {
    var rail by rememberSaveable { mutableStateOf(false) }
    var where by rememberSaveable { mutableStateOf("installation") }
    PantrixButton(
        text = if (rail) "Sütuna çevir" else "Raya çevir",
        onClick = { rail = !rail },
        variant = ButtonVariant.Outline,
        size = ButtonSize.Small,
        tagKey = "titled_shape"
    )
    SidebarFrame(height = 400.dp) {
        PantrixSidebar(
            groups = TITLED,
            selected = where,
            onSelect = { where = it },
            expanded = emptySet(),
            onExpandedChange = {},
            collapsed = rail,
            adaptive = false,
            tagKey = "titled"
        )
        OpenPage(where)
    }
}

/**
 * `enabled = false` satırı temanın devre dışı yazı rengiyle yazar; satır basış almaz. "Faturalar" basılamayan bir
 * hedeftir.
 *
 * "Raporlar" basılamayan bir bölümdür: açılıp kapanmaz, `expanded` ne diyorsa öyle kalır; burada açık. İçindeki
 * hedeflerin her biri kendi `enabled`'ına bakar: "Haftalık" basılır, "Aylık" basılmaz.
 */
@DemoExample(DemoComponent.Sidebar, "Basılamayan satırlar")
@Composable
internal fun SidebarDisabledRows() {
    var where by rememberSaveable { mutableStateOf("overview") }
    SidebarFrame(height = 320.dp) {
        PantrixSidebar(
            groups = listOf(
                SidebarGroup(
                    SidebarItem(key = "overview", label = "Genel bakış", icon = PantrixIcons.Star),
                    SidebarItem(key = "invoices", label = "Faturalar", icon = PantrixIcons.Person, enabled = false),
                    SidebarItem(
                        key = "reports",
                        label = "Raporlar",
                        icon = PantrixIcons.Calendar,
                        children = listOf(
                            SidebarItem(key = "weekly", label = "Haftalık"),
                            SidebarItem(key = "monthly", label = "Aylık", enabled = false)
                        ),
                        enabled = false
                    )
                )
            ),
            selected = where,
            onSelect = { where = it },
            expanded = setOf("reports"),
            onExpandedChange = {},
            adaptive = false,
            tagKey = "disabled"
        )
        PantrixVerticalDivider()
        PantrixText(
            text = "Seçili hedefin anahtarı: $where",
            modifier = Modifier.padding(PantrixTheme.spacing.md),
            color = PantrixTheme.colors.textSecondary
        )
    }
}

/**
 * `header` satırların üstünde durur ve kaymaz: uygulamanın işareti, bir çalışma alanı seçici. `footerItems` satırların
 * altına sabitlenen hedeflerdir: ayarlar, yardım. Bölüm olamazlar: çocuğu olan biri reddedilir. `footer` en altta
 * durur: bir hesap, bir plan. Her biri bir çizgiyle ayrılır; aradaki satırlar kalan yeri alır.
 *
 * Başlık ve alt bilgi çağıranındır. İçlerindeki yazı, kendi rengini söylemedikçe, sidebar'ın yazı rengindedir. İkisi
 * de `SidebarSlotScope` içinde çizilir ve sidebar'ın hangi hâlde olduğunu `collapsed` ile öğrenir: burada sütunda ad,
 * rayda yalnızca baş harfler. Rayı bir sonraki örnek gösterir.
 */
@DemoExample(
    DemoComponent.Sidebar,
    "Başlık, sabit hedefler ve alt bilgi",
    uses = ["WorkspaceHeader", "AccountFooter", "RailLetters", "PINNED"]
)
@Composable
internal fun SidebarHeaderAndFooter() {
    var where by rememberSaveable { mutableStateOf("overview") }
    var open by rememberSaveable { mutableStateOf(listOf("quality")) }
    SidebarFrame(height = 740.dp) {
        PantrixSidebar(
            groups = GROUPS,
            selected = where,
            onSelect = { where = it },
            expanded = open.toSet(),
            onExpandedChange = { open = it.toList() },
            adaptive = false,
            header = { WorkspaceHeader() },
            footerItems = PINNED,
            footer = { AccountFooter() },
            tagKey = "main"
        )
        OpenPage(where)
    }
}

/**
 * `collapsed` sidebar'ı ikonlardan bir raya indirir. Bir hedefin adını ikonu taşır: uzun basış, klavye odağı ya da
 * üzerinde bekleyen bir fare adını bir tooltip'te gösterir. Bir bölüm içindekileri rayın yanında açar;
 * `SidebarFlyout.Popup` ile bu bir karttır. Parmakla, klavyeyle ya da TalkBack'le basınca açılır ve kapatılana kadar
 * kalır; bir fare bölümün üzerinde durunca gelir, gidince gider. İçinden bir hedef seçilince kapanır.
 *
 * Bir satırın `detail`'i ("87 açık") yalnızca burada, yer olan yerde yazılır; bölümünki ("3 uyarı") kartın başında,
 * adının yanındadır. Sütunda yazılmaz: sütun gidilecek yerlerin listesidir, yanından aşağı inen rakamlar veri gibi
 * okunurdu.
 *
 * "Sütuna çevir" aynı sidebar'ı sütuna çevirir: biçim hemen değişir, genişlik temanın hareketiyle onu izler ve
 * yanındaki sayfa onunla birlikte kayar. Başlık ve alt bilgi rayda yalnızca bir iki harf çizer.
 */
@DemoExample(
    DemoComponent.Sidebar,
    "İkon rayı: bölüm yanında bir kart açar",
    uses = ["WorkspaceHeader", "AccountFooter", "RailLetters"]
)
@Composable
internal fun SidebarRail() {
    var rail by rememberSaveable { mutableStateOf(true) }
    var where by rememberSaveable { mutableStateOf("overview") }
    var open by rememberSaveable { mutableStateOf(listOf("quality")) }
    PantrixButton(
        text = if (rail) "Sütuna çevir" else "Raya çevir",
        onClick = { rail = !rail },
        variant = ButtonVariant.Outline,
        size = ButtonSize.Small,
        tagKey = "sidebar_shape"
    )
    SidebarFrame(height = 740.dp) {
        PantrixSidebar(
            groups = GROUPS,
            selected = where,
            onSelect = { where = it },
            expanded = open.toSet(),
            onExpandedChange = { open = it.toList() },
            collapsed = rail,
            adaptive = false,
            flyout = SidebarFlyout.Popup,
            header = { WorkspaceHeader() },
            footerItems = PINNED,
            footer = { AccountFooter() },
            tagKey = "rail"
        )
        OpenPage(where)
    }
}

/**
 * `SidebarFlyout.Panel` ile bölümün hedefleri rayın yanında, kendi sütununda açılır: sütunun genişliğinde ve rayın
 * boyunda. Sidebar o kadar genişler; sayfa örtülmez, yana itilir.
 *
 * "Kalite"ye bas. Sütun bir basışla açılır, bir fare geçerken açılmaz. Bölüme yeniden basmak, bir hedef seçmek, geri
 * hareketi ve Escape onu kapatır; başka bir bölüme basmak onunkini gösterir. Klavyeyle açıldığında odak sütunun ilk
 * hedefine gider, kapanınca bölümün satırına döner.
 */
@DemoExample(DemoComponent.Sidebar, "İkon rayı: bölüm yanında bir sütun açar")
@Composable
internal fun SidebarPanel() {
    var where by rememberSaveable { mutableStateOf("overview") }
    var open by rememberSaveable { mutableStateOf(listOf("quality")) }
    SidebarFrame(height = 480.dp) {
        PantrixSidebar(
            groups = GROUPS,
            selected = where,
            onSelect = { where = it },
            expanded = open.toSet(),
            onExpandedChange = { open = it.toList() },
            collapsed = true,
            adaptive = false,
            flyout = SidebarFlyout.Panel,
            tagKey = "panel"
        )
        OpenPage(where)
    }
}

/**
 * `adaptive`, ki varsayılanı true'dur, sidebar'ı sütunu sayfayı sıkıştıracağı yerde kendiliğinden raya indirir:
 * kendisine verilen genişlikten sütunun 248dp'si çıkınca geriye 840dp kalmıyorsa. 840dp, altında bir sayfada iki
 * bölmeye yer olmayan genişliktir. Yani sidebar'a 1088dp'den az yer düşüyorsa ray, düşmüyorsa sütun görünür.
 *
 * Seçici, sidebar'ın durduğu kutunun genişliğini değiştirir: 1200dp'lik kutuda sütun, 700dp'lik kutuda ray görünür.
 * Sidebar pencereye değil kendisine verilen yere bakar: pencere aynı kalır, yalnızca kutu daralır ve sidebar raya
 * iner. Kutu ekrana sığmadığında yana kayar.
 *
 * Uygulamanın kendi yan menüsü de `adaptive` bir `PantrixSidebar`'dır: bir tablette uygulamayı bölünmüş ekranda
 * daralt, raya iner; 600dp'nin altında yerini alt kenardaki bar alır.
 *
 * Öteki örneklerde `adaptive = false`: biçimi yalnızca `collapsed` belirler. Bir çekmecenin içindeki sidebar için de
 * doğrusu budur: çekmece sayfayı örter, sıkıştırmaz. `adaptive` bir sidebar kendisine verilen yeri ölçer; boyutunu
 * `IntrinsicSize` ile soran bir üst öğenin altında kapatılmalıdır.
 */
@DemoExample(
    DemoComponent.Sidebar,
    "Kendiliğinden daralır: dar yerde ray, geniş yerde sütun",
    uses = ["ROOMS", "SidebarFrame"]
)
@Composable
internal fun SidebarAdaptive() {
    var where by rememberSaveable { mutableStateOf("overview") }
    var open by rememberSaveable { mutableStateOf(listOf("quality")) }
    var room by rememberSaveable { mutableIntStateOf(1200) }
    PantrixSegmentButton(
        options = ROOMS,
        selected = room,
        onSelect = { room = it },
        fullWidth = false,
        tagKey = "room"
    )
    HorizontalScrollFrame(tagKey = "adaptive") {
        SidebarFrame(height = 480.dp, width = room.dp) {
            PantrixSidebar(
                groups = GROUPS,
                selected = where,
                onSelect = { where = it },
                expanded = open.toSet(),
                onExpandedChange = { open = it.toList() },
                adaptive = true,
                tagKey = "adaptive"
            )
            OpenPage(where)
        }
    }
}

/**
 * Yalnızca seçili satırın dolgusu verildi: `selectedContainer`. Temanın bir rolünün rengi olduğu için üstünde neyin
 * okunduğunu tema bilir: `selectedContent` verilmeden rolün eşlenik rengi gelir. Verilmeyen her renk temanınki kalır.
 */
@DemoExample(DemoComponent.Sidebar, "Seçili satır bir rolün renginde")
@Composable
internal fun SidebarRoleColors() {
    var where by rememberSaveable { mutableStateOf("overview") }
    var open by rememberSaveable { mutableStateOf(listOf("quality")) }
    SidebarFrame(height = 480.dp) {
        PantrixSidebar(
            groups = GROUPS,
            selected = where,
            onSelect = { where = it },
            expanded = open.toSet(),
            onExpandedChange = { open = it.toList() },
            adaptive = false,
            colors = SidebarColors(selectedContainer = PantrixTheme.colors.success.container),
            tagKey = "role"
        )
        OpenPage(where)
    }
}

/**
 * Uygulamanın kendi rengiyle dolu bir sidebar. Tema bu rengi tanımaz ve üstünde neyin okunduğunu bilemez: dolguyla
 * (`container`) birlikte yazının (`content`), seçili satırın dolgusunun ve yazısının rengi de verilir.
 *
 * Çizgiler verilmedi: dolgunun üstünde yazının renginden bir pay olarak çizilirler. Basılamayan satırlar da o rengin
 * bir payıyla yazılır. Bir rayın açtığı kart ve sütun da aynı renklerle çizilir.
 */
@DemoExample(DemoComponent.Sidebar, "Kendi renkleriyle")
@Composable
internal fun SidebarOwnColors() {
    val own = ownColors()
    var where by rememberSaveable { mutableStateOf("overview") }
    var open by rememberSaveable { mutableStateOf(listOf("quality")) }
    SidebarFrame(height = 480.dp) {
        PantrixSidebar(
            groups = GROUPS,
            selected = where,
            onSelect = { where = it },
            expanded = open.toSet(),
            onExpandedChange = { open = it.toList() },
            adaptive = false,
            colors = SidebarColors(
                container = own.color,
                content = own.onColor,
                selectedContainer = own.container,
                selectedContent = own.onContainer
            ),
            tagKey = "own"
        )
        OpenPage(where)
    }
}

/**
 * `style` sidebar'ın geometrisini değiştirir; yalnızca verilen alanlar değişir, gerisi temanın hazır stilinden gelir.
 * Burada sütun 216dp, satırlar 52dp, bölümün içindeki satırlar 48dp ve satırın dolgusunun köşeleri tam yuvarlak.
 *
 * Hazır stilde sütun 248dp, satırlar 44dp, bölümün içindekiler 40dp'dir. Bir satır hiçbir zaman 48dp'lik dokunma
 * hedefinden alçak olmaz. Renkler stilin parçası değildir: onları tema ve `SidebarColors` verir.
 *
 * Başlığın altındaki çizgi de stilindir: `headerDivider = false` onu kaldırır, sabitlenen satırların ve alttaki alanın
 * çizgileri kalır.
 */
@DemoExample(DemoComponent.Sidebar, "Stil: genişlik, satırlar ve köşeler")
@Composable
internal fun SidebarStyles() {
    var where by rememberSaveable { mutableStateOf("overview") }
    var open by rememberSaveable { mutableStateOf(listOf("quality")) }
    SidebarFrame(height = 540.dp) {
        PantrixSidebar(
            groups = GROUPS,
            selected = where,
            onSelect = { where = it },
            expanded = open.toSet(),
            onExpandedChange = { open = it.toList() },
            adaptive = false,
            style = SidebarStyle(
                width = 216.dp,
                rowHeight = 52.dp,
                childRowHeight = 48.dp,
                shape = ShapeRole.Full,
                headerDivider = false
            ),
            header = {
                PantrixText(
                    text = "Pantrix",
                    modifier = Modifier.padding(PantrixTheme.spacing.lg),
                    style = PantrixTheme.typography.title
                )
            },
            tagKey = "styled"
        )
        OpenPage(where)
    }
}

/**
 * Kendi yazısıyla: satırlar temanın `body` yazısıyla, yarı kalın (`textStyle`), grup başlıkları `footnote` ile, çok
 * kalın (`titleTextStyle`). Bulunulan hedef verilen yazıdan bir kademe kalın yazılır; yazıların rengi satırındır.
 */
@DemoExample(DemoComponent.Sidebar, "Kendi yazısıyla", uses = ["SidebarFrame", "OpenPage", "TITLED"])
@Composable
internal fun SidebarOwnText() {
    var where by rememberSaveable { mutableStateOf("installation") }
    SidebarFrame(height = 360.dp) {
        PantrixSidebar(
            groups = TITLED,
            selected = where,
            onSelect = { where = it },
            expanded = emptySet(),
            onExpandedChange = {},
            adaptive = false,
            textStyle = PantrixTheme.typography.body.copy(fontWeight = FontWeight.SemiBold),
            titleTextStyle = PantrixTheme.typography.footnote.copy(fontWeight = FontWeight.ExtraBold),
            tagKey = "own_text"
        )
        OpenPage(where)
    }
}

/**
 * `insets` sidebar'ın kenarlarında boş bıraktığı paydır: dolgu payın arkasına uzanır, başlık ve satırlar payın dışında
 * kalır. Gerçek bir ekranda payı `PantrixScaffold` yan çubuğuna verir (`sideBar = { insets -> … }`) ve satırlar sistem
 * çubuklarının dışında durur. Uygulamanın kendi yan menüsü de payını scaffold'dan alır.
 *
 * Burada scaffold yok: üstteki 24dp'lik şerit durum çubuğunun yerini tutuyor. Sidebar'ın dolgusu şeridin arkasında
 * sürer, başlığı şeridin altında başlar.
 */
@DemoExample(DemoComponent.Sidebar, "Sistem çubuklarının arkasında")
@Composable
internal fun SidebarInsets() {
    var where by rememberSaveable { mutableStateOf("overview") }
    var open by rememberSaveable { mutableStateOf(listOf("quality")) }
    Box(modifier = Modifier.clip(PantrixTheme.shapes.md)) {
        SidebarFrame(height = 480.dp) {
            PantrixSidebar(
                groups = GROUPS,
                selected = where,
                onSelect = { where = it },
                expanded = open.toSet(),
                onExpandedChange = { open = it.toList() },
                adaptive = false,
                header = { WorkspaceHeader() },
                insets = PaddingValues(top = 24.dp),
                tagKey = "insets"
            )
            OpenPage(where)
        }
        // Durum çubuğunun yerinde bir şerit: sidebar'ın dolgusu arkasında sürer.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .background(PantrixTheme.colors.textSecondary.copy(alpha = 0.16f))
        )
    }
}

/**
 * Bir sidebar ve yanındaki sayfa, kenarlı ve boyu belli bir kutuda: sidebar kutunun boyu kadardır. Kutu bulunduğu
 * yerin genişliğindedir; [width] verilirse o genişliktedir.
 */
@Composable
private fun SidebarFrame(
    height: Dp,
    width: Dp = Dp.Unspecified,
    content: @Composable RowScope.() -> Unit
) {
    val shape = PantrixTheme.shapes.md
    Row(
        modifier = (if (width.isSpecified) Modifier.width(width) else Modifier.fillMaxWidth())
            .height(height)
            .clip(shape)
            .border(1.dp, PantrixTheme.colors.border, shape),
        content = content
    )
}

/** Sidebar'ın yanındaki sayfa: bir çizgi ve açık olan hedefin adı. */
@Composable
private fun OpenPage(where: String) {
    PantrixVerticalDivider()
    PantrixText(
        text = "Açık sayfa: ${NAMES.getValue(where)}",
        modifier = Modifier.padding(PantrixTheme.spacing.md),
        color = PantrixTheme.colors.textSecondary
    )
}

/**
 * Çalışma alanının adı: başlık çağıranındır ve sidebar'ın yazı renginde yazılır. Rayda yalnızca adın ilk harfi
 * çizilir: başlık hangi hâlde olduğunu `collapsed` ile öğrenir.
 */
@Composable
private fun SidebarSlotScope.WorkspaceHeader() {
    if (collapsed) {
        RailLetters("A")
    } else {
        Column(Modifier.padding(PantrixTheme.spacing.lg)) {
            PantrixText(text = "Acme", style = PantrixTheme.typography.title)
            PantrixText(text = "Üretim ortamı", style = PantrixTheme.typography.caption)
        }
    }
}

/** Oturumu açık olan kişi: alt bilgi de çağıranındır. Rayda adın baş harfleri kalır. */
@Composable
private fun SidebarSlotScope.AccountFooter() {
    if (collapsed) {
        RailLetters("AL")
    } else {
        Column(Modifier.padding(PantrixTheme.spacing.lg)) {
            PantrixText(text = "Ada Lovelace", style = PantrixTheme.typography.label)
            PantrixText(
                text = "ada@acme.example",
                style = PantrixTheme.typography.caption,
                color = PantrixTheme.colors.textSecondary
            )
        }
    }
}

/** Başlığın ve alt bilginin raydaki hâli: rayın ortasında bir iki harf. */
@Composable
private fun ColumnScope.RailLetters(text: String) {
    PantrixText(
        text = text,
        modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = PantrixTheme.spacing.lg),
        style = PantrixTheme.typography.label
    )
}

/** "Kendiliğinden daralır" örneğinde sidebar'a verilen yer, dp: sütunun sığdığı ve sığmadığı iki genişlik. */
private val ROOMS = listOf(
    SegmentOption(value = 1200, label = "Geniş yer · 1200dp", tagKey = "wide"),
    SegmentOption(value = 700, label = "Dar yer · 700dp", tagKey = "narrow")
)

private val GROUPS = listOf(
    SidebarGroup(
        SidebarItem("overview", "Genel bakış", PantrixIcons.Star),
        SidebarItem("projects", "Projeler", PantrixIcons.Folder),
        SidebarItem("inbox", "Gelen kutusu", PantrixIcons.Inbox)
    ),
    SidebarGroup(
        SidebarItem(
            key = "quality",
            label = "Kalite",
            icon = PantrixIcons.Search,
            children = listOf(
                SidebarItem("crashes", "Çökmeler", detail = "87 açık"),
                SidebarItem("networks", "Ağ istekleri", detail = "48,2 Mn"),
                SidebarItem("archive", "Arşiv", enabled = false)
            ),
            detail = "3 uyarı"
        ),
        SidebarItem(
            key = "releases",
            label = "Sürümler",
            icon = PantrixIcons.Calendar,
            children = listOf(SidebarItem("planned", "Planlanan"), SidebarItem("shipped", "Yayınlanan"))
        ),
        SidebarItem("billing", "Faturalar", PantrixIcons.Person, enabled = false)
    )
)

/** "Adı olan gruplar" örneğinin bir belgelemeninki gibi iki grubu: her birinin üstünde adı. */
private val TITLED = listOf(
    SidebarGroup(
        items = listOf(
            SidebarItem("installation", "Kurulum", PantrixIcons.Download),
            SidebarItem("theming", "Tema", PantrixIcons.Star)
        ),
        title = "Başlarken"
    ),
    SidebarGroup(
        items = listOf(
            SidebarItem("forms", "Formlar", PantrixIcons.File),
            SidebarItem("testing", "Test etmek", PantrixIcons.Check)
        ),
        title = "Rehberler"
    )
)

private val PINNED = listOf(
    SidebarItem("settings", "Ayarlar", PantrixIcons.Menu),
    SidebarItem("help", "Yardım", PantrixIcons.Info)
)

/** Hedeflerin anahtarlarından adlarına: yandaki alan seçilen hedefin adını buradan yazar. */
private val NAMES: Map<String, String> = ((GROUPS + TITLED).flatMap { it.items } + PINNED)
    .flatMap { listOf(it) + it.children }
    .associate { it.key to it.label }

/**
 * Bir satırın sayısı (`SidebarItem.badge`, bir `ItemBadge`): sütunda satırın sonunda, rayda ikonunun köşesinde.
 * Ekran okuyucu onu satırla birlikte, açıklamasıyla duyar.
 */
@DemoExample(DemoComponent.Sidebar, "Satırın sayısı")
@Composable
internal fun SidebarBadges() {
    var selected by rememberSaveable { mutableStateOf("overview") }
    PantrixSidebar(
        groups = listOf(
            SidebarGroup(
                SidebarItem("overview", "Genel bakış", PantrixIcons.Inbox),
                SidebarItem("crashes", "Çökmeler", PantrixIcons.Warning, badge = ItemBadge("87 yeni çökme", 87)),
                SidebarItem(
                    key = "network",
                    label = "Ağ",
                    icon = PantrixIcons.Refresh,
                    badge = ItemBadge("12 yeni hata", 12, compact = true)
                )
            )
        ),
        selected = selected,
        onSelect = { selected = it },
        expanded = emptySet(),
        onExpandedChange = {},
        modifier = Modifier.height(240.dp),
        tagKey = "badged"
    )
}

package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.container.page.PageAction
import com.pantrixui.android.components.container.page.PageScaffoldColors
import com.pantrixui.android.components.container.page.PageScaffoldStyle
import com.pantrixui.android.components.container.page.PageScroll
import com.pantrixui.android.components.container.page.PageTitlePlacement
import com.pantrixui.android.components.container.page.PageWidth
import com.pantrixui.android.components.container.page.PantrixLazyPageScaffold
import com.pantrixui.android.components.container.page.PantrixPageScaffold
import com.pantrixui.android.components.container.scaffold.LocalPantrixScaffoldPadding
import com.pantrixui.android.components.container.scaffold.PantrixScaffold
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.container.tab.PantrixTabs
import com.pantrixui.android.components.container.tab.TabItem
import com.pantrixui.android.components.data.tag.PantrixTag
import com.pantrixui.android.components.data.tag.TagTone
import com.pantrixui.android.components.elements.avatar.PantrixAvatar
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.components.navigation.breadcrumb.BreadcrumbItem
import com.pantrixui.android.components.navigation.breadcrumb.BreadcrumbSeparator
import com.pantrixui.android.components.navigation.breadcrumb.BreadcrumbStyle
import com.pantrixui.android.components.navigation.breadcrumb.PantrixBreadcrumb
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.a11y.scrollPadding
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Bir uygulamanın kabuğunun içindeki bir ekran: başında adı ve yapabildikleri, altında gösterdiği. Kabuk bir kez bir
 * `PantrixScaffold` ile kurulur, gezinmesi dar pencerede altta, geniş pencerede yanda; her ekranı bu çerçeveler. Bu
 * sayfadaki sayfalar kenarlı bir yüzeyin içindedir: sınırları böyle görünür. Kartın pencere seçicisiyle aynı sayfanın
 * dar ve geniş hâli görülür.
 *
 * - **Bar.** Sayfa kendi `PantrixTopBar`'ını çizer, scaffold çizmez: sayfa değişirken başlık da sayfayla gider. Bar'da
 *   `title`, `subtitle`, `onBack` verilince bir geri düğmesi ve eylemler durur. Bar'ın başlığı içerikle aynı hizadan,
 *   sayfanın kenar boşluğundan başlar. İçerik bar'ın altına kayınca bar'ın alt kenarına bir çizgi çekilir.
 * - **Geniş sayfada başlık.** `titlePlacement = PageTitlePlacement.Adaptive` ile Expanded'dan itibaren bar yoktur:
 *   başlık içeriğin başında büyük yazılır, altında alt başlık, yanında eylemler etiketli düğmelerdir. Daha dar sayfada
 *   bar'dadırlar. `PageTitlePlacement.Content` ile başlık her genişlikte içeriktedir ve sayfanın hiç barı yoktur: kendi
 *   barını çizen bir kabuğun sayfası.
 * - **Büyük başlık.** `largeTitle` ile başlık bar'ın altında büyük yazılır ve içerik kaydıkça bar'a çıkar.
 * - **Başlığın üstündeki.** `overline` başlığın üstünde, alt başlık kadar uzağında durur: sayfanın açıldığı yere dönen
 *   iz, sayfanın neye ait olduğu. Başlık bar'dayken içeriğin başında, `header`'ın üstündedir.
 * - **Sayfanın kendi başlığı.** `heading`, başlık içerikteyken başlığın ve alt başlığın yerinde durur: bir projenin
 *   adının önünde işareti, yanında durumu, altında ayrıntı satırları. `overline` üstünde, geri düğmesi önünde, eylemler
 *   arkasında kalır. `title` sayfayı yine adlandırır: TalkBack ve olay için; başlık kendi adını `TextRole.Heading` ile
 *   sayfanın başlığı yapar. Başlık bar'dayken bar `title`'ı yazar, `heading` çizilmez.
 * - **Başın zemini.** `colors`'ın `head`'i, barı olmayan bir sayfanın üstünde duran kısmın kenardan kenara zeminidir:
 *   kendisi kayan bir içeriğin üstündeki başlık ve `header` (`PageScroll.None`) ile yapışkan başlık. Verilmezse sayfanın
 *   zemini.
 * - **Başlığın altındakiler.** `header` başlığın altında içerikle birlikte kayar: bir açıklama, bir uyarı.
 *   `stickyHeader` bar'ın altında durur: sekmeler, arama, süzgeçler. Çizgi o zaman onun altındadır.
 * - **Eylemler.** `actions` yere göre dizilir: geniş sayfada etiketli düğmeler, birincil olan dolu; Compact'ta ikonlar,
 *   adları tooltip'te ve TalkBack'te. Sığmayan, Compact'ta ikonu olmayan, verildiği sırayla "…" menüsündedir.
 *   `onAction` basılanın anahtarını alır. `trailing` her zaman onların arkasındadır: uygulamanın kendi düğmeleri.
 * - **Kaydırma.** `PageScroll.Page` ile başlık, `header` ve içerik birlikte kayar. `PageScroll.None` ile içerik bar'ın
 *   altındaki yeri doldurur ve kendisi kayar, bırakacağı payı `contentPadding` ile alır. Bir listenin sayfası
 *   `PantrixLazyPageScaffold`'dur: başlığı ve `header`'ı listenin ilk satırlarıdır, satırları listenin payını
 *   `contentPadding`'den okur (`LazyPageScope`).
 * - **Genişlik.** Sayfa varsayılan olarak (`PageWidth.Full`) geniş pencerede de bütün genişliği alır: kartlar, bir
 *   tablo, bir pano. `PageWidth.Content` okunan bir sayfayı temanın içerik genişliğinde, başlığın hizasında tutar.
 * - **Paylar ve klavye.** Sayfa çevresindeki `PantrixScaffold`'un payını kendisi okur (`LocalPantrixScaffoldPadding`)
 *   ve içindekilere geçirmez: bir sayfanın içindeki sayfa aynı payı bir daha bırakmaz. Sayfa klavyenin üstünde biter;
 *   odak alan bir alan alt bar'ın arkasında kalmaz.
 * - **TalkBack, olay ve etiketler.** Başlık sayfanın başlığı ve bölmenin adıdır: TalkBack sayfa göründüğünde onu
 *   söyler. `tagKey` verilen sayfa her açılışında bir `show` olayı bildirir, başlığını değil etiketini; içine konanlar
 *   `TestScope(tagKey)` içindedir.
 */
@DemoPage(
    DemoComponent.PageScaffold,
    api = [
        "PantrixPageScaffold",
        "PantrixLazyPageScaffold",
        "PageAction",
        "PageTitlePlacement",
        "PageWidth",
        "PageScroll",
        "PageScaffoldScope",
        "LazyPageScope",
        "PageScaffoldStyle",
        "PageScaffoldColors",
        "LocalPantrixScaffoldPadding"
    ]
)
internal object PageScaffoldDemo

/**
 * Bir yönetim panelinin siparişler sayfası. `titlePlacement = PageTitlePlacement.Adaptive`: kartın seçicisinde
 * "Geniş"e geç, başlık ve eylemler içeriğin başına iner ve bar kalkar; "Dar"da bar'dadırlar ve eylemler ikonlara döner.
 * "Arşivle"nin ikonu yoktur: dar sayfada "…" menüsündedir. Basılan eylemin anahtarı sayfanın içinde yazar.
 */
@DemoExample(DemoComponent.PageScaffold, "Bir yönetim sayfası", windowed = true)
@Composable
internal fun PageScaffoldOrders() {
    var pressed by rememberSaveable { mutableStateOf<String?>(null) }
    PageExampleFrame {
        PantrixPageScaffold(
            title = "Siparişler",
            subtitle = "12 açık",
            actions = listOf(
                PageAction(key = "new", label = "Yeni sipariş", icon = PantrixIcons.Plus, primary = true),
                PageAction(key = "export", label = "Dışa aktar", icon = PantrixIcons.Download),
                PageAction(key = "archive", label = "Arşivle")
            ),
            onAction = { pressed = it },
            header = {
                PantrixText("Son 30 günün siparişleri", color = PantrixTheme.colors.textSecondary)
            },
            titlePlacement = PageTitlePlacement.Adaptive,
            tagKey = "orders"
        ) {
            PantrixText(pressed?.let { "Son basılan: $it" } ?: "Henüz bir eyleme basılmadı")
            repeat(5) { index ->
                PantrixCard(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    PantrixText("Sipariş #${1040 + index}", modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}

/**
 * Sekmeler bar'ın altında durur (`stickyHeader`), liste kendisi kayar (`scroll = PageScroll.None`) ve sayfanın bıraktığı
 * payı `contentPadding` ile alır: son satırı payın içinde, kenar boşluğu satırların içinde. Listeyi kaydır: çizgi
 * sekmelerin altında belirir. Geri düğmesine basınca alt başlık sayar.
 */
@DemoExample(DemoComponent.PageScaffold, "Bar'ın altında sekmeler, kendi kayan bir liste", windowed = true)
@Composable
internal fun PageScaffoldProducts() {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var backs by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf(TabItem("Tümü"), TabItem("Satışta"), TabItem("Tükendi"))
    PageExampleFrame {
        PantrixPageScaffold(
            title = "Ürünler",
            subtitle = if (backs == 0) null else "Geri'ye $backs kez basıldı",
            onBack = { backs++ },
            stickyHeader = { PantrixTabs(tabs = tabs, selectedIndex = tab, onSelect = { tab = it }, tagKey = "stock") },
            scroll = PageScroll.None,
            tagKey = "products"
        ) {
            LazyColumn(contentPadding = contentPadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(List(20) { "${tabs[tab].label}: ürün ${it + 1}" }) { product -> PantrixText(product) }
            }
        }
    }
}

/**
 * Bir listenin sayfası: `PantrixLazyPageScaffold`. Satırlar göründükçe kurulur; `header` listenin ilk satırıdır.
 * `largeTitle = true`: başlık bar'ın altında büyük yazılır, liste kaydıkça bar'a çıkar. `trailing` bar'ın sonuna
 * uygulamanın kendi düğmesini koyar. `width = PageWidth.Content`: okunan bir liste geniş pencerede temanın içerik
 * genişliğinde kalır. `contentPadding` listenin kenarlarında bıraktığı paydır: her satır onu `Modifier.scrollPadding`
 * ile söyler, ve klavyeyle odağı alan bir satır alttaki bir bar'ın arkasında kalmaz.
 */
@DemoExample(DemoComponent.PageScaffold, "Büyük başlık ve bir liste")
@Composable
internal fun PageScaffoldInbox() {
    PageExampleFrame {
        PantrixLazyPageScaffold(
            title = "Gelen kutusu",
            trailing = {
                PantrixIconButton(PantrixIcons.Search, contentDescription = "Ara", onClick = {}, tagKey = "search")
            },
            header = { PantrixText("4 okunmamış ileti", color = PantrixTheme.colors.textSecondary) },
            largeTitle = true,
            width = PageWidth.Content,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            tagKey = "inbox"
        ) {
            val shown = Modifier.scrollPadding(contentPadding)
            items(List(30) { "İleti ${it + 1}" }) { message -> PantrixText(message, modifier = shown) }
        }
    }
}

/**
 * Kabuğun içinde bir sayfa: `PantrixScaffold`'un alt bar'ı var, sayfa onun payını kendisi okur ve son satırını
 * bar'ın üstünde bırakır. `padding` verilmese de odur (`LocalPantrixScaffoldPadding.current`); burada açıkça
 * yazılı. `style` sayfanın kenar boşluğunu ve bölümlerin arasını değiştirir.
 */
@DemoExample(DemoComponent.PageScaffold, "Kabuğun içinde, kendi ölçüleriyle")
@Composable
internal fun PageScaffoldInShell() {
    PageExampleFrame {
        PantrixScaffold(
            bottomBar = { insets ->
                PantrixSurface(modifier = Modifier.fillMaxWidth().padding(insets).height(56.dp)) {
                    PantrixText("Alt bar", modifier = Modifier.align(Alignment.Center))
                }
            }
        ) {
            PantrixPageScaffold(
                title = "Ayarlar",
                header = { PantrixText("Kenar boşluğu 24 dp, bölümlerin arası 8 dp") },
                padding = LocalPantrixScaffoldPadding.current,
                style = PageScaffoldStyle(horizontalPadding = 24.dp, sectionGap = 8.dp),
                tagKey = "settings"
            ) {
                repeat(12) { index -> PantrixText("Ayar ${index + 1}", modifier = Modifier.padding(vertical = 8.dp)) }
            }
        }
    }
}

/**
 * Kendi barını çizen bir kabuğun içinde bir sayfa: kabuğun barında uygulamanın adı ve belgelerin sekmeleri var, sayfanın
 * ikinci bir barı olmaz. `titlePlacement = PageTitlePlacement.Content`: başlık her genişlikte içeriğin başında, büyük
 * yazıyla, eylemi yanında bir düğmedir; bölmenin adı, `show` olayı ve klavyeden kaçış sayfanınkiler olarak kalır.
 * Geniş pencerede başlık `titleStyle` ile temanın display yazısında, altındaki satır `subtitleStyle` ile callout'ta
 * durur, bir açılış ekranı gibi. `PageWidth.Centered`: sayfa temanın içerik genişliğinde, başlığıyla birlikte ortada
 * durur; bunu yalnızca bir Large pencere gösterir, içerik genişliği oradan sınırlanır. `PageScaffoldStyle`'ın
 * `headingGap`'i başlıkla altındaki satırın arasına 8 dp koyar, `subtitleMaxWidth` o satırı en çok 720 dp tutar.
 * Kartın seçicisinde "Dar"a geç: başlık yine içeriktedir, temanın headline'ında.
 */
@DemoExample(DemoComponent.PageScaffold, "Kendi barı olan bir kabuğun içinde", windowed = true)
@Composable
internal fun PageScaffoldTitleInContent() {
    PageExampleFrame {
        val wide = PantrixTheme.window.widthClass != WindowWidthClass.Compact
        PantrixScaffold(
            topBar = { insets ->
                PantrixSurface(modifier = Modifier.fillMaxWidth().padding(insets).height(48.dp)) {
                    PantrixText("Uygulamanın kendi barı", modifier = Modifier.align(Alignment.Center))
                }
            }
        ) {
            PantrixPageScaffold(
                title = "Bir şey yapıştırın",
                subtitle = "JSON, CSV, YAML ya da düz metin",
                actions = listOf(PageAction(key = "open", label = "Dosya aç", icon = PantrixIcons.Folder, primary = true)),
                titlePlacement = PageTitlePlacement.Content,
                titleStyle = if (wide) PantrixTheme.typography.display else null,
                subtitleStyle = if (wide) PantrixTheme.typography.callout else null,
                width = PageWidth.Centered,
                style = PageScaffoldStyle(headingGap = 8.dp, subtitleMaxWidth = 720.dp),
                tagKey = "start"
            ) {
                PantrixText("Yapıştırılan metin burada okunur.", color = PantrixTheme.colors.textSecondary)
            }
        }
    }
}

/**
 * Bir listeden açılan bir form: başlığının üstünde, açıldığı yere dönen bir iz durur (`overline`). İz başlıkla aynı
 * hizadan başlar ve başlıktan alt başlık kadar uzaktadır: ikisinin arası `PageScaffoldStyle`'ın `headingGap`'idir.
 * Başlık içerikteyken (`PageTitlePlacement.Content`) iz başlığın üstündedir; başlık bar'dayken içeriğin başında
 * durur. `overline`'a konan sayfanın `TestScope`'undadır: izin etiketi `new_project.Breadcrumb_trail`'dir.
 *
 * İzdeki "Projeler"e bas: sayfa kaç kez geri dönüldüğünü yazar. Kartın seçicisinde "Dar"a geç: başlık yine
 * içeriktedir, iz de onun üstünde.
 */
@DemoExample(DemoComponent.PageScaffold, "Başlığının üstünde geri dönüş yolu olan bir form", windowed = true)
@Composable
internal fun PageScaffoldWayBack() {
    var backs by rememberSaveable { mutableIntStateOf(0) }
    PageExampleFrame {
        PantrixPageScaffold(
            title = "Yeni proje",
            subtitle = "Bir proje, bir uygulamanın topladığı veridir",
            titlePlacement = PageTitlePlacement.Content,
            style = PageScaffoldStyle(headingGap = 4.dp),
            overline = {
                PantrixBreadcrumb(
                    items = listOf(
                        BreadcrumbItem(key = "projects", label = "Projeler"),
                        BreadcrumbItem(key = "new", label = "Yeni proje")
                    ),
                    onSelect = { backs++ },
                    textStyle = PantrixTheme.typography.footnote,
                    style = BreadcrumbStyle(
                        separatorSize = 12.dp,
                        minHeight = 20.dp,
                        separator = BreadcrumbSeparator.Slash
                    ),
                    tagKey = "trail"
                )
            },
            tagKey = "new_project"
        ) {
            PantrixText(if (backs == 0) "Henüz geri dönülmedi" else "Projelere $backs kez dönüldü")
        }
    }
}

/**
 * Kendi sütun genişliği olan bir form: `width = PageWidth.Centered` sütunu sayfanın ortasına koyar,
 * `PageScaffoldStyle`'ın `maxContentWidth`'i de onun en çok ne kadar geniş olacağını söyler; burada temanın içerik
 * genişliği yerine 480dp. Başlık sütunla birlikte ortada durur. Oda sütundan darsa sütun odayı alır ve sayfanın kenar
 * payları çevresinde kalır.
 *
 * Kartın seçicisinde "Geniş"e geç: kart 480dp'de kalır ve ortalanır; "Dar"da sayfanın genişliğini alır.
 */
@DemoExample(DemoComponent.PageScaffold, "Kendi sütun genişliği olan bir form", windowed = true)
@Composable
internal fun PageScaffoldColumnWidth() {
    PageExampleFrame {
        PantrixPageScaffold(
            title = "Profil",
            subtitle = "Adın ve e-posta adresin",
            titlePlacement = PageTitlePlacement.Content,
            width = PageWidth.Centered,
            style = PageScaffoldStyle(maxContentWidth = 480.dp),
            tagKey = "profile"
        ) {
            PantrixCard(modifier = Modifier.fillMaxWidth(), tagKey = "form") {
                PantrixText("Ada Lovelace")
                PantrixText("ada@example.com", color = PantrixTheme.colors.textSecondary)
            }
        }
    }
}

/**
 * Bir projenin sayfası, kendi başlığıyla (`heading`): adının önünde işareti, yanında durumu, altında uygulama kimliği
 * ve platformu. Başlık, düz bir başlığın ve alt başlığın yerinde durur; eylem arkasında kalır. Sayfanın adı yine
 * `title`'dır, TalkBack onu duyurur; başlıktaki ad `TextRole.Heading` ile sayfanın başlığıdır. Başlığa konan
 * sayfanın `TestScope`'undadır: durumun etiketi `project.Tag_status`'tur. İçerik kendisi kayar (`PageScroll.None`),
 * başlık üstünde durur; başın zemini kartların yüzeyidir (`PageScaffoldColors`), altındaki zeminden ayrılır.
 *
 * Durumun etiketine bas: proje etkinle pasif arasında değişir.
 */
@DemoExample(DemoComponent.PageScaffold, "Kendi başlığı olan bir sayfa", windowed = true)
@Composable
internal fun PageScaffoldOwnHeading() {
    var active by rememberSaveable { mutableStateOf(true) }
    PageExampleFrame {
        PantrixPageScaffold(
            title = "Pantrix Pay",
            actions = listOf(PageAction(key = "key", label = "Yeni anahtar", icon = PantrixIcons.Plus, primary = true)),
            titlePlacement = PageTitlePlacement.Content,
            scroll = PageScroll.None,
            colors = PageScaffoldColors(head = PantrixTheme.colors.surface),
            heading = {
                Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
                    PantrixAvatar(contentDescription = null, initials = "P", size = 40.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
                        ) {
                            PantrixText(
                                text = "Pantrix Pay",
                                style = PantrixTheme.typography.headline,
                                role = TextRole.Heading(level = 1)
                            )
                            PantrixTag(
                                text = if (active) "Etkin" else "Pasif",
                                tone = if (active) TagTone.Success else TagTone.Neutral,
                                dot = true,
                                onClick = { active = !active },
                                tagKey = "status"
                            )
                        }
                        PantrixText(
                            text = "io.pantrix.pay · Android",
                            style = PantrixTheme.typography.footnote,
                            color = PantrixTheme.colors.textSecondary
                        )
                    }
                }
            },
            tagKey = "project"
        ) {
            PantrixText(
                text = if (active) "Proje veri alıyor" else "Proje veri almıyor",
                modifier = Modifier.padding(contentPadding)
            )
        }
    }
}

/** Bir örnek sayfanın yeri: kenarlı bir yüzey, sayfanın kendisi gibi sınırlı bir yükseklikte. */
@Composable
private fun PageExampleFrame(content: @Composable () -> Unit) {
    PantrixSurface(
        modifier = Modifier.fillMaxWidth().height(PAGE_EXAMPLE_HEIGHT),
        border = PantrixTheme.colors.divider
    ) {
        Box { content() }
    }
}

/** Bir örnek sayfanın yüksekliği: bar'ı, başlığı ve birkaç satırı gösterecek kadar. */
private val PAGE_EXAMPLE_HEIGHT = 420.dp

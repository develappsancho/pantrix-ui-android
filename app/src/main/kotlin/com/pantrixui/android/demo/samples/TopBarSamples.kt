package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.scaffold.PantrixScaffold
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.container.topbar.BackButtonIcon
import com.pantrixui.android.components.container.topbar.PantrixBackButton
import com.pantrixui.android.components.container.topbar.PantrixTopBar
import com.pantrixui.android.components.container.topbar.TopBarColors
import com.pantrixui.android.components.container.topbar.TopBarStyle
import com.pantrixui.android.components.container.topbar.TopBarTitleAlignment
import com.pantrixui.android.components.container.topbar.rememberPantrixTopBarState
import com.pantrixui.android.components.container.topbar.topBarScroll
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.launch

/**
 * Ekranın üstündeki bar: ekranın adı, başında bir gezinme ikonu, sonunda eylemler.
 *
 * Bar bulunduğu yerin genişliğindedir ve stilinin söylediği yüksekliktedir; yalnızca içindeki gerektirdiğinde uzar,
 * daha büyük yazılmış bir başlıkta olduğu gibi. Bir ekranda çoğunlukla `PantrixScaffold`'un `topBar` yuvasında durur.
 * Bu sayfadaki bar'lar ekranın üst kenarında durmadığı için kenarlı bir yüzeyin içindedir: sınırları böyle görünür.
 *
 * - **Başlık ve alt başlık.** `title` ekranın adıdır ve tek satırdır; `subtitle` altında, daha küçük yazılır: bir sayı,
 *   bir durum. İkisi de gezinme ikonu ile eylemlerin arasındaki yere sığmadığında kısaltılır, onların altına girmez.
 *   Yazı stilleri `titleStyle` ve `subtitleStyle` ile verilir; verilmezse temanın `title` ve `footnote` stilleridir.
 * - **Yeri ve boyu.** Başlık bar'ın başında durur, Material 3'teki gibi; stilin `titleAlignment`'ı onu ortaya alır.
 *   Ortadaki başlık sığdığı sürece bar'ın tam ortasındadır; sığmayınca geniş olan yandan uzaklaşır. Bar 54dp
 *   yüksekliğindedir.
 * - **Gezinme ikonu ve eylemler.** `navigationIcon` başlığın önünde durur: bir geri düğmesi ya da bir menüyü açan
 *   düğme. `actions` başlığın arkasında bir satırdır: ekranın yapabildikleri için ikon düğmeleri, en çok kullanılan
 *   başta.
 * - **Geri düğmesi.** `PantrixBackButton` stilin ikonunu çizer: varsayılan ok, istenirse ok başı; ikisi de sağdan
 *   sola düzende döner. TalkBack ona temanın dilinde "Geri" der.
 * - **Kayan içeriğin çizgisi.** `scrolled` true iken bar'ın alt kenarında bir çizgi çizilir. Çizgi bar'ın yüksekliğinin
 *   içindedir; belirip kaybolurken hiçbir şey yerinden oynamaz.
 * - **Çöken başlık.** `state` verilen bar açıkken başlığı, satırın altındaki bir bantta büyük yazar; içerik yukarı
 *   kaydıkça bant kapanır ve başlık satıra geçer. İçerik kaydırmasını bar'a `Modifier.topBarScroll(state)` ile verir.
 * - **Başlığın yerinde.** `title` bir metin yerine bir slot da alır: bir logo, bir arama, bir seçici başlığın yerinde
 *   durur; bar yüksekliğini, payını ve çizgisini korur.
 * - **Paylar.** `insets` bar'ın kenarlarında açık bıraktığı yerdir: durum çubuğunun ve kamera kesiğinin payı. Bar'ın
 *   dolgusu onların arkasına uzanır.
 * - **Renk.** Bar temanın `surface`'ındadır, başlık `textPrimary`, alt başlık `textSecondary` ile yazılır.
 *   `TopBarColors` dolguyu, içeriğin rengini ve çizgiyi verir; dolgulu bir bar'da hepsi tek renkle yazılır.
 * - **Okuma sırası.** TalkBack ve takılı bir klavyenin Tab tuşu bar'ı okunduğu sırayla gezer: gezinme ikonu, başlık ve
 *   altındaki alt başlık, eylemler. Başlık TalkBack için ekranın başlığıdır.
 * - **Otomasyon.** `tagKey` ile bar `TopBar_<tagKey>`, çöken bar'ın büyük başlığı `TopBar_<tagKey>.Title_large` olur.
 *   Geri düğmesi bir ikon düğmesidir: `IconButton_<tagKey>` etiketini taşır ve basışı öyle bildirilir.
 */
@DemoPage(
    DemoComponent.TopBar,
    api = [
        "PantrixTopBar",
        "PantrixBackButton",
        "rememberPantrixTopBarState",
        "PantrixTopBarState",
        "Modifier.topBarScroll",
        "TopBarTitleAlignment",
        "BackButtonIcon",
        "TopBarStyle",
        "TopBarColors"
    ]
)
internal object TopBarDemo

/**
 * En az yazılan hâli: yalnızca `title`. Gezinme ikonu olmadığında başta duran başlık bar'ın kendi iç boşluğundan
 * başlar.
 */
@DemoExample(DemoComponent.TopBar, "Yalnızca başlık")
@Composable
internal fun TopBarPlain() {
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        PantrixTopBar(title = "Gelen Kutusu", tagKey = "plain")
    }
}

/**
 * Bir konuşma ekranı: geri düğmesi, iki eylem ve bar'ın altında kayan bir liste. `navigationIcon` başlığın önüne bir
 * `PantrixBackButton` koyar; geri düğmesine kaç kez basıldığı alt başlıkta yazar. `actions` başlığın arkasına iki ikon
 * düğmesi koyar: kendi hâlleriyle, markanın renginde.
 *
 * Listeyi kaydır: liste başından ayrılınca bar'ın alt kenarında bir çizgi belirir (`scrolled`) ve liste geri
 * kayabildiği sürece görünür. Çizgi bar'ın yüksekliğinin içindedir; belirip kaybolurken hiçbir şey yerinden oynamaz.
 */
@DemoExample(DemoComponent.TopBar, "Geri düğmesi, eylemler ve altında kayan içerik")
@Composable
internal fun TopBarConversation() {
    val list = rememberLazyListState()
    var back by rememberSaveable { mutableIntStateOf(0) }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        Column(modifier = Modifier.height(220.dp)) {
            PantrixTopBar(
                title = "Konuşma",
                subtitle = if (back == 0) null else "Geri'ye $back kez basıldı",
                navigationIcon = { PantrixBackButton(onClick = { back++ }, tagKey = "back") },
                actions = {
                    PantrixIconButton(
                        imageVector = PantrixIcons.Search,
                        contentDescription = "Ara",
                        onClick = {},
                        tagKey = "search"
                    )
                    PantrixIconButton(
                        imageVector = PantrixIcons.MoreHorizontal,
                        contentDescription = "Diğer",
                        onClick = {},
                        tagKey = "more"
                    )
                },
                scrolled = list.canScrollBackward,
                tagKey = "conversation"
            )
            LazyColumn(
                // Liste bar kadar geniştir: dar kalsaydı yanındaki boşluğa basan parmak listeyi değil sayfayı
                // kaydırırdı.
                modifier = Modifier.fillMaxWidth(),
                state = list,
                contentPadding = PaddingValues(PantrixTheme.spacing.lg),
                verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
            ) {
                items(12) { index -> PantrixText(text = "Mesaj ${index + 1}") }
            }
        }
    }
}

/**
 * `subtitle` başlığın altına daha küçük yazılan bir satır koyar: bir sayı, bir durum. Gezinme ikonu burada bir geri
 * düğmesi değil, bir menüyü açan ikon düğmesidir.
 */
@DemoExample(DemoComponent.TopBar, "Alt başlık")
@Composable
internal fun TopBarSubtitle() {
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        PantrixTopBar(
            title = "Projeler",
            subtitle = "12 açık",
            navigationIcon = {
                PantrixIconButton(
                    imageVector = PantrixIcons.Menu,
                    contentDescription = "Menüyü aç",
                    onClick = {},
                    tagKey = "menu"
                )
            },
            tagKey = "subtitle"
        )
    }
}

/**
 * Başlığın ve alt başlığın yazı stili verilebilir: `titleStyle` ve `subtitleStyle`. Verilmezse temanın `title` ve
 * `footnote` stilleridir; burada `callout` ve `caption` verildi. Stilin kendi rengi yoksa yazı bar'ın renginde
 * kalır. Daha büyük bir stil bar'ı satırının gerektirdiği kadar uzatır.
 */
@DemoExample(DemoComponent.TopBar, "Başlık ve alt başlık kendi yazı stilleriyle")
@Composable
internal fun TopBarOwnType() {
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        PantrixTopBar(
            title = "Projeler",
            subtitle = "12 açık",
            titleStyle = PantrixTheme.typography.callout,
            subtitleStyle = PantrixTheme.typography.caption,
            navigationIcon = {
                PantrixIconButton(
                    imageVector = PantrixIcons.Menu,
                    contentDescription = "Menüyü aç",
                    onClick = {},
                    tagKey = "type_menu"
                )
            },
            tagKey = "own_type"
        )
    }
}

/**
 * Başlık gezinme ikonunun ve eylemlerin altına girmez: aralarında kalan yere sığmayan başlık kısaltılır. Bar burada
 * en fazla 360dp genişliğindedir; başlık geri düğmesi ile yıldızın arasına sığmaz ve sonu kesilir.
 */
@DemoExample(DemoComponent.TopBar, "Sığmayan başlık kısaltılır")
@Composable
internal fun TopBarLongTitle() {
    PantrixSurface(modifier = Modifier.widthIn(max = 360.dp), border = PantrixTheme.colors.divider) {
        PantrixTopBar(
            title = "Üçüncü çeyreğin raporları, yönetim kuruluna gönderildiği hâliyle",
            navigationIcon = { PantrixBackButton(onClick = {}, tagKey = "long_back") },
            actions = {
                PantrixIconButton(
                    imageVector = PantrixIcons.Star,
                    contentDescription = "Favorilere ekle",
                    onClick = {},
                    tagKey = "favourite"
                )
            },
            tagKey = "long"
        )
    }
}

/**
 * Başlık bar'ın başında durur, Material 3'teki gibi. Ortadaki başlık `style` ile istenir:
 * `TopBarStyle(titleAlignment = TopBarTitleAlignment.Center)`. Burada aynı bar iki kez çizildi: biri başta, biri
 * ortada.
 *
 * Ortadaki başlık, yanında ne durursa dursun bar'ın ortasındadır: geri düğmesi onu yana itmez.
 */
@DemoExample(DemoComponent.TopBar, "Başlığın yeri: başta ve ortada")
@Composable
internal fun TopBarTitlePlaces() {
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        PantrixTopBar(
            title = "Ayarlar",
            navigationIcon = { PantrixBackButton(onClick = {}, tagKey = "start_back") },
            style = TopBarStyle(titleAlignment = TopBarTitleAlignment.Start),
            tagKey = "start"
        )
    }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        PantrixTopBar(
            title = "Ayarlar",
            navigationIcon = { PantrixBackButton(onClick = {}, tagKey = "center_back") },
            style = TopBarStyle(titleAlignment = TopBarTitleAlignment.Center),
            tagKey = "center"
        )
    }
}

/**
 * `PantrixBackButton` hangi ikonu çizeceğini bar'ın stilinden alır: `TopBarStyle.backIcon`. Varsayılanı oktur,
 * Material 3'ün geri ikonu. Burada iki bar'a `style` ile birer ikon verildi; bir bar'ın `navigationIcon`'ındaki geri
 * düğmesi o bar'a verilen stili kullanır.
 *
 * İkisi de sağdan sola düzende döner: uygulamanın üst bar'ındaki "Yazı tipi ve yön" menüsünden yazı yönünü çevirip
 * bak.
 */
@DemoExample(DemoComponent.TopBar, "Geri düğmesinin ikonu")
@Composable
internal fun TopBarBackIcons() {
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        PantrixTopBar(
            title = "Ok",
            navigationIcon = { PantrixBackButton(onClick = {}, tagKey = "arrow_back") },
            style = TopBarStyle(backIcon = BackButtonIcon.Arrow),
            tagKey = "arrow"
        )
    }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        PantrixTopBar(
            title = "Ok başı",
            navigationIcon = { PantrixBackButton(onClick = {}, tagKey = "chevron_back") },
            style = TopBarStyle(backIcon = BackButtonIcon.Chevron),
            tagKey = "chevron"
        )
    }
}

/**
 * Bir akışın ilk ekranında dönülecek yer yoktur: `PantrixBackButton`'ın `enabled`'ı false olur ve düğme basılamaz.
 * Sondaki düğmeyle ilerle: geri düğmesi ikinci adımdan itibaren açılır.
 */
@DemoExample(DemoComponent.TopBar, "Dönülecek yer yokken")
@Composable
internal fun TopBarBackDisabled() {
    var step by rememberSaveable { mutableIntStateOf(0) }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        PantrixTopBar(
            title = "Adım ${step + 1} / 3",
            navigationIcon = { PantrixBackButton(onClick = { step -= 1 }, enabled = step > 0, tagKey = "step_back") },
            actions = {
                PantrixIconButton(
                    imageVector = PantrixIcons.ArrowForward,
                    contentDescription = "Sonraki adım",
                    onClick = { step += 1 },
                    enabled = step < 2,
                    tagKey = "step_next"
                )
            },
            tagKey = "steps"
        )
    }
}

/**
 * Çöken başlık: durum uygulamanındır ve `rememberPantrixTopBarState()` ile tutulur; liste kaydırmasını bar'a
 * `Modifier.topBarScroll(state)` ile verir. Bar açıkken başlık, satırın altındaki bir bantta büyük yazılır:
 * temanın `headline` stiliyle, ya da `expandedTitleStyle` ne verirse onunla; burada kalın verildi. Büyük başlık her
 * zaman bar'ın başında durur; satırdaki başlık stilin yerinde.
 *
 * Listeyi yukarı kaydır: önce bant kapanır, başlık satıra geçer, liste ancak ondan sonra kayar. Bar yeniden yalnızca
 * liste başına dönünce açılır. Bir parmak onu iki yüksekliğin arasında bırakırsa yakın olana gider; bir farenin
 * tekerleğinden sonra tekerleğin son çevrildiği yöne gider. TalkBack satırdaki başlığı okur: o hep oradadır ve başlık
 * iki kez okunmaz.
 *
 * Bar ile liste bir scaffold'un içindedir, bir uygulamada olduğu gibi: liste scaffold'un tamamını doldurur ve bar'ın
 * yüksekliği ona üst pay olarak gelir. Bar kapanıp açılırken listenin kendisi yerinde durur, yalnızca payı değişir.
 * Alttaki düğme listeyi başa alır ve `collapsedFraction`'ı sıfırlayarak bar'ı açar.
 */
@DemoExample(DemoComponent.TopBar, "Liste kaydıkça çöken büyük başlık")
@Composable
internal fun TopBarCollapsing() {
    val topBar = rememberPantrixTopBarState()
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val spacing = PantrixTheme.spacing
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        PantrixScaffold(
            modifier = Modifier.height(320.dp),
            topBar = { insets ->
                PantrixTopBar(
                    title = "Gelen Kutusu",
                    subtitle = "3 okunmamış",
                    navigationIcon = { PantrixBackButton(onClick = {}, tagKey = "collapsing_back") },
                    actions = {
                        PantrixIconButton(
                            imageVector = PantrixIcons.Search,
                            contentDescription = "Ara",
                            onClick = {},
                            tagKey = "collapsing_search"
                        )
                    },
                    scrolled = list.canScrollBackward,
                    state = topBar,
                    insets = insets,
                    expandedTitleStyle = PantrixTheme.typography.headline.copy(fontWeight = FontWeight.Bold),
                    tagKey = "collapsing"
                )
            },
            containerColor = PantrixTheme.colors.surface,
            // Sayfanın içindeki bir kutu: sistem çubukları sayfanın scaffold'undadır, bunun payı yoktur.
            windowInsets = WindowInsets(0, 0, 0, 0)
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().topBarScroll(topBar),
                state = list,
                contentPadding = PaddingValues(
                    start = spacing.lg,
                    top = padding.calculateTopPadding() + spacing.lg,
                    end = spacing.lg,
                    bottom = spacing.lg
                ),
                verticalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                items(24) { index -> PantrixText(text = "Konuşma ${index + 1}") }
            }
        }
    }
    PantrixButton(
        text = "Başa dön ve bar'ı aç",
        onClick = {
            scope.launch {
                list.scrollToItem(0)
                topBar.collapsedFraction = 0f
            }
        },
        variant = ButtonVariant.Outline,
        size = ButtonSize.Small,
        tagKey = "collapsing_to_top"
    )
}

/**
 * `insets` bar'ın kenarlarında açık bıraktığı paydır: durum çubuğunun ve kamera kesiğinin yeri. Bir `PantrixScaffold`
 * bunu üst bar'ına kendisi verir; burada elle 28dp'lik bir üst pay verildi. Bar'ın dolgusu payın arkasına uzanır,
 * başlık ve geri düğmesi payın altında kalır: bar, stilinin yüksekliğine ek olarak pay kadar uzundur.
 */
@DemoExample(DemoComponent.TopBar, "Bar'ın açık bıraktığı pay")
@Composable
internal fun TopBarInsets() {
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        PantrixTopBar(
            title = "Ayarlar",
            navigationIcon = { PantrixBackButton(onClick = {}, tagKey = "insets_back") },
            colors = TopBarColors(container = PantrixTheme.colors.primary.container),
            insets = PaddingValues(top = 28.dp),
            tagKey = "insets"
        )
    }
}

/**
 * `colors` bar'a temanın değil, verilen renkleri verir. İlk bar'ın dolgusu temanın bir rolünün rengi ve yalnızca o
 * verildi: başlığın, alt başlığın ve geri düğmesinin rengini tema eşleştirir.
 *
 * İkinci bar temada olmayan bir renkte, uygulamanın kendi morunda: üstünde okunan renk `content` ile verilir. Başlık,
 * alt başlık ve geri düğmesi `content` rengini alır. İkon düğmesinin kendi renkleri vardır: dolgunun üstünde okunan
 * renk ona ayrıca verilir.
 */
@DemoExample(DemoComponent.TopBar, "Kendi renkleriyle")
@Composable
internal fun TopBarOwnColors() {
    val own = ownColors()
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        PantrixTopBar(
            title = "Gelen Kutusu",
            subtitle = "Yalnızca dolgu verildi",
            navigationIcon = { PantrixBackButton(onClick = {}, tagKey = "role_back") },
            colors = TopBarColors(container = PantrixTheme.colors.primary.color),
            tagKey = "role"
        )
    }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        PantrixTopBar(
            title = "Gelen Kutusu",
            subtitle = "3 okunmamış",
            navigationIcon = { PantrixBackButton(onClick = {}, tagKey = "own_back") },
            actions = {
                PantrixIconButton(
                    imageVector = PantrixIcons.Search,
                    contentDescription = "Ara",
                    onClick = {},
                    colors = ButtonColors(container = Color.Transparent, content = own.onColor),
                    tagKey = "own_search"
                )
            },
            colors = TopBarColors(container = own.color, content = own.onColor),
            tagKey = "own"
        )
    }
}

/**
 * Başlığın yerinde uygulamanın kendi içeriği: bir logo, bir komut paletini açan arama ya da bir çalışma alanı seçicisi.
 * `title` bir metin yerine bir slot alır; içerik başlığın durduğu yerde, gezinme ikonuyla eylemlerin arasında durur ve
 * bar yüksekliğini, payını ve çizgisini korur. Kendi rengini vermeyen içerik başlığın rengini alır. TalkBack'e
 * kendini içerik söyler: burada ikon bir süs, adı yanındaki yazı.
 */
@DemoExample(DemoComponent.TopBar, "Başlığın yerinde kendi içeriği")
@Composable
internal fun TopBarOwnTitle() {
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        PantrixTopBar(
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
                ) {
                    PantrixIcon(imageVector = PantrixIcons.Star, contentDescription = null)
                    PantrixText(
                        text = "Pantrix",
                        style = PantrixTheme.typography.title.copy(fontWeight = FontWeight.Bold)
                    )
                }
            },
            actions = {
                PantrixIconButton(
                    imageVector = PantrixIcons.Search,
                    contentDescription = "Ara",
                    onClick = {},
                    tagKey = "brand_search"
                )
            },
            scrolled = true,
            tagKey = "brand"
        )
    }
}

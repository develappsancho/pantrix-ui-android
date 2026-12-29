package com.pantrixui.android.demo.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.avatar.PantrixAvatar
import com.pantrixui.android.components.elements.badge.BadgeTone
import com.pantrixui.android.components.elements.badge.ItemBadge
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.navigation.common.NavigationColors
import com.pantrixui.android.components.navigation.common.NavigationIndicator
import com.pantrixui.android.components.navigation.common.NavigationItem
import com.pantrixui.android.components.navigation.common.NavigationLabels
import com.pantrixui.android.components.navigation.navigationrail.NavigationRailStyle
import com.pantrixui.android.components.navigation.navigationrail.PantrixNavigationRail
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.shape.ShapeRole

/**
 * Uygulamanın üst düzey hedefleri, geniş bir pencerenin başlangıç kenarında, alt alta: navigation bar'ın tablette, açık
 * katlanır telefonda ve yatay tutulan büyük bir telefonda yeri. Ray, bar'ın hedeflerini ve renklerini alır: dar
 * pencerede bar'ı, geniş pencerede rayı gösteren bir ekran ikisine de aynı listeyi verir.
 *
 * Burada raylar sayfanın içinde, boyu belli ve kenarlı bir çerçevede durur. Gerçek bir ekranda ray `PantrixScaffold`'un
 * yan bar'ıdır: pencerenin boyu kadardır, dolgusu sistem çubuklarının arkasına uzanır.
 *
 * - **Bar ile aynı hedefler.** `items` bir `NavigationItem` listesidir: ikon, etiket, rozet, seçiliyken başka ikon ve
 *   basılamayan hedef bar'daki gibidir. Bir ray üç ile yedi hedef taşır.
 * - **Durum ekranındır.** `selected` bulunulan hedefin anahtarıdır, `onSelect` basılanınkini bildirir; bulunulan hedefe
 *   yeniden basmak da bildirilir. `selected` null ise hiçbir hedef işaretlenmez.
 * - **Başlık.** `header` hedeflerin üstünde, rayın ortasında durur: menüyü açan bir düğme ya da ekranın ana işi.
 * - **Alt yuva.** `footer` rayın dibinde durur: uygulamanın bir hedefi olmayan şey, ayarları ya da oturum açan kişi.
 * - **Hiza.** `alignment` hedeflerin, başlıkla alt yuvanın arasındaki yerin üstünde mi, ortasında mı, altında mı
 *   duracağını söyler.
 * - **Etiketler.** `labels = NavigationLabels.Selected` yalnızca bulunulan hedefin adını yazar, `Never` hiçbirininkini.
 * - **Klavye.** Takılı bir klavyede her hedef Tab'ın bir durağıdır; yukarı ve aşağı oklar odağı hedeften hedefe taşır,
 *   bir şey seçmez.
 * - **Kayan hedefler.** Hedefler raydan uzunsa kendi içinde kayar; başlık ve alt yuva yerinde kalır.
 * - **Boy.** Ray kendisine verilen yerin boyu kadardır ve o yerin bir sonu olmalıdır: bir scaffold'un yan bar'ının
 *   vardır, kayan bir sayfanın içinde boyu belli bir kutu gerekir.
 * - **Hap ya da yalnızca renk.** Bulunulan hedef ikonunun arkasındaki hapla işaretlenir; `NavigationRailStyle`'ın
 *   `indicator` alanı `NavigationIndicator.None` ise yalnızca rengiyle.
 * - **Ölçüler.** 80dp genişliğinde, bitiş kenarında ince bir çizgi; hedefler 56dp yüksekliğinde ve 4dp arayla, hapı ve
 *   ikonu bar'ınkiler gibi. Ölçüleri `style`, etiketin yazısını `labelStyle` değiştirir.
 * - **Renkler.** `NavigationColors` bar'ınkiyle aynı sınıftır: iki bileşeni de tek bir renk kümesi boyar.
 * - **Sistem çubukları.** `insets` rayın üstte, altta ve başlangıç kenarında boş bıraktığı paydır: dolgu arkasına
 *   uzanır, hedefler dışında kalır.
 * - **Ekran okuyucu ve sağdan sola.** Bir hedef sekme olarak okunur: adı, rozetinin söylediği ve seçili olup olmadığı.
 *   Sağdan sola okunan dillerde ray sağ kenardadır ve çizgisi sol kenarına geçer.
 */
@DemoPage(
    DemoComponent.NavigationRail,
    api = [
        "PantrixNavigationRail",
        "NavigationItem",
        "ItemBadge",
        "NavigationIndicator",
        "NavigationRailStyle",
        "NavigationLabels",
        "NavigationColors"
    ]
)
internal object NavigationRailDemo

/**
 * En yalın hâli: hedeflerin listesi (`items`), bulunulan hedefin anahtarı (`selected`) ve basılan hedefin anahtarını
 * alan `onSelect`. Hedefler üstten başlayarak alt alta durur; her biri ray kadar geniştir, ikonun yanına basmak da
 * hedefe basmaktır.
 *
 * Ray, çerçevenin boyu kadardır (240dp): boyu olmayan bir yerde, kayan bir sayfanın içinde, ona bir boy vermek
 * gerekir.
 */
@DemoExample(DemoComponent.NavigationRail, "Üç hedef")
@Composable
internal fun NavigationRailThreeDestinations() {
    val destinations = listOf(
        NavigationItem(key = "files", label = "Dosyalar", icon = PantrixIcons.Folder),
        NavigationItem(key = "search", label = "Ara", icon = PantrixIcons.Search),
        NavigationItem(key = "profile", label = "Profil", icon = PantrixIcons.Person)
    )
    var where by rememberSaveable { mutableStateOf("files") }
    PantrixSurface(modifier = Modifier.fillMaxWidth().height(240.dp), border = PantrixTheme.colors.divider) {
        Row {
            PantrixNavigationRail(
                items = destinations,
                selected = where,
                onSelect = { where = it },
                tagKey = "plain"
            )
            PantrixText(
                text = "Açık hedef: ${destinations.first { it.key == where }.label}",
                modifier = Modifier.padding(PantrixTheme.spacing.lg),
                color = PantrixTheme.colors.textSecondary
            )
        }
    }
}

/**
 * `header` hedeflerin üstünde, rayın ortasında durur: burada menüyü açan bir düğme. Basınca yandaki alan sayar.
 *
 * Hedefler bir posta uygulamasınındır. "Gelen"deki rozet okunmamışları sayar: hedef açılınca sayı sıfırlanır ve rozet
 * kalkar. TalkBack rozeti hedefin adından sonra okur: "Gelen, 3 okunmamış".
 */
@DemoExample(DemoComponent.NavigationRail, "Menü düğmesinin altında üç hedef")
@Composable
internal fun NavigationRailHeader() {
    var where by rememberSaveable { mutableStateOf("starred") }
    var unread by rememberSaveable { mutableIntStateOf(3) }
    var menus by rememberSaveable { mutableIntStateOf(0) }
    PantrixSurface(modifier = Modifier.fillMaxWidth().height(440.dp), border = PantrixTheme.colors.divider) {
        Row {
            PantrixNavigationRail(
                items = listOf(
                    NavigationItem(key = "starred", label = "Yıldızlı", icon = PantrixIcons.Star),
                    NavigationItem(
                        key = "inbox",
                        label = "Gelen",
                        icon = PantrixIcons.Inbox,
                        badge = if (unread > 0) ItemBadge("$unread okunmamış", count = unread) else null
                    ),
                    NavigationItem(key = "profile", label = "Profil", icon = PantrixIcons.Person)
                ),
                selected = where,
                onSelect = { key ->
                    where = key
                    if (key == "inbox") unread = 0
                },
                header = {
                    PantrixIconButton(
                        imageVector = PantrixIcons.Menu,
                        contentDescription = "Menüyü aç",
                        onClick = { menus++ },
                        tagKey = "rail_menu"
                    )
                },
                tagKey = "mail"
            )
            PantrixText(
                text = when (where) {
                    "starred" -> "Yıldızlı iletiler"
                    "inbox" -> "Gelen kutusu: okunmamış kalmadı"
                    else -> "Profil ve ayarlar"
                } + if (menus > 0) "\nMenü $menus kez açıldı" else "",
                modifier = Modifier.padding(PantrixTheme.spacing.lg),
                color = PantrixTheme.colors.textSecondary
            )
        }
    }
}

/**
 * `footer` rayın dibinde durur: burada oturum açan kişi. `alignment` hedefleri aradaki yerin ortasına ya da altına
 * koyar: bir tableti iki elle tutan birinin başparmağına yakın. Yukarıdaki düğmelerle yerlerini değiştir; başlık ve alt
 * yuva yerinde kalır.
 *
 * `labels = NavigationLabels.Selected` ile yalnızca bulunulan hedefin adı yazılır. Ötekine uzun bas: adı rayın
 * yanındaki bir tooltip'te görünür.
 */
@DemoExample(DemoComponent.NavigationRail, "Ortada duran hedefler ve alt yuva")
@Composable
internal fun NavigationRailFooter() {
    var where by rememberSaveable { mutableStateOf("home") }
    var alignment by remember { mutableStateOf(Alignment.CenterVertically) }
    PantrixSegmentButton(
        options = listOf(
            SegmentOption(value = Alignment.Top, label = "Üstte", tagKey = "top"),
            SegmentOption(value = Alignment.CenterVertically, label = "Ortada", tagKey = "center"),
            SegmentOption(value = Alignment.Bottom, label = "Altta", tagKey = "bottom")
        ),
        selected = alignment,
        onSelect = { alignment = it },
        tagKey = "rail_alignment"
    )
    PantrixSurface(modifier = Modifier.fillMaxWidth().height(440.dp), border = PantrixTheme.colors.divider) {
        PantrixNavigationRail(
            items = listOf(
                NavigationItem("home", "Ana sayfa", PantrixIcons.Home, selectedIcon = PantrixIcons.HomeFilled),
                NavigationItem("alerts", "Bildirim", PantrixIcons.Bell, selectedIcon = PantrixIcons.BellFilled),
                NavigationItem("files", "Dosyalar", PantrixIcons.Folder, selectedIcon = PantrixIcons.FolderFilled)
            ),
            selected = where,
            onSelect = { where = it },
            footer = { PantrixAvatar(contentDescription = "Ada Yılmaz", initials = "Ada Yılmaz") },
            alignment = alignment,
            labels = NavigationLabels.Selected,
            tagKey = "footer"
        )
    }
}

/**
 * Yedi hedef, 220dp'lik bir rayda: bir rayın taşıdığı en çok hedef, hepsini gösteremeyecek kadar kısa bir yerde.
 * Hedefler kendi içinde kayar; başlıktaki düğme kaymaz, yerinde kalır. Rayı yukarı kaydır: "Hakkında"ya kadar iner.
 *
 * "Yıldızlı"nın rozeti `compact = true` ile sayıyı temanın dilinde binlerle kısaltır: "18.4K", Türkçede "18,4 B".
 * "Klasörler"deki rozet bir noktadır, "Profil"deki 128 "99+" olur, "Gelen"in rozeti `maxCount = 999` ile 142'yi tam
 * yazar, "Takvim" basılamaz.
 */
@DemoExample(DemoComponent.NavigationRail, "Kısa bir rayda hedefler kayar", uses = ["SEVEN"])
@Composable
internal fun NavigationRailScrolls() {
    var where by rememberSaveable { mutableStateOf("search") }
    PantrixSurface(modifier = Modifier.fillMaxWidth().height(220.dp), border = PantrixTheme.colors.divider) {
        Row {
            PantrixNavigationRail(
                items = SEVEN,
                selected = where,
                onSelect = { where = it },
                header = {
                    PantrixIconButton(
                        imageVector = PantrixIcons.Menu,
                        contentDescription = "Menüyü aç",
                        onClick = {},
                        tagKey = "short_menu"
                    )
                },
                tagKey = "short"
            )
        }
    }
}

/**
 * `NavigationIndicator.None` ile hap çizilmez: bulunulan hedefin ikonu ve etiketi temanın `primary` rengindedir,
 * ötekiler ikincil yazı renginde. Basış ve odak halkası yine hapın yerinde çizilir.
 *
 * Çerçeve 440dp: yedi hedef hazır ölçüleriyle sığar ve ray kaymaz.
 */
@DemoExample(DemoComponent.NavigationRail, "Yalnızca renk ile")
@Composable
internal fun NavigationRailTint() {
    var where by rememberSaveable { mutableStateOf("search") }
    PantrixSurface(modifier = Modifier.fillMaxWidth().height(440.dp), border = PantrixTheme.colors.divider) {
        Row {
            PantrixNavigationRail(
                items = SEVEN,
                selected = where,
                onSelect = { where = it },
                style = NavigationRailStyle(indicator = NavigationIndicator.None),
                tagKey = "tint"
            )
        }
    }
}

/**
 * `style` rayın ölçülerini, `labelStyle` etiketlerin yazı stilini değiştirir; yalnızca verilen alanlar değişir. İlk ray
 * hazır hâlidir: 80dp genişliğinde, hedefleri 56dp ve 4dp arayla. İkincisi 96dp genişliğinde, hedefleri 64dp ve 12dp
 * arayla, üstten ve alttan 16dp içeride; etiketleri `caption` ile yazılı.
 *
 * İkinci rayın bitiş kenarında çizgi de yok: `divider = false`. Üçüncüsünde hap ikonu ve etiketi birlikte sarar
 * (`indicatorHoldsLabel = true`), köşeleri de temanın orta yuvarlağıdır (`indicatorShape`): etiket hapın üstünde okunan
 * renge döner.
 */
@DemoExample(DemoComponent.NavigationRail, "Stil: genişlik, aralıklar ve etiket yazısı")
@Composable
internal fun NavigationRailStyles() {
    val destinations = SEVEN.take(4)
    var where by rememberSaveable { mutableStateOf("search") }
    PantrixSurface(modifier = Modifier.fillMaxWidth().height(340.dp), border = PantrixTheme.colors.divider) {
        Row {
            PantrixNavigationRail(
                items = destinations,
                selected = where,
                onSelect = { where = it },
                tagKey = "usual"
            )
            PantrixNavigationRail(
                items = destinations,
                selected = where,
                onSelect = { where = it },
                labelStyle = PantrixTheme.typography.caption,
                style = NavigationRailStyle(
                    width = 96.dp,
                    itemMinHeight = 64.dp,
                    itemSpacing = 12.dp,
                    verticalPadding = 16.dp,
                    divider = false
                ),
                tagKey = "wide"
            )
            PantrixNavigationRail(
                items = destinations,
                selected = where,
                onSelect = { where = it },
                style = NavigationRailStyle(
                    width = 88.dp,
                    indicatorWidth = 72.dp,
                    indicatorHeight = 52.dp,
                    indicatorShape = ShapeRole.Medium,
                    indicatorHoldsLabel = true
                ),
                tagKey = "held"
            )
        }
    }
}

/**
 * `container` temanın bir rolünün rengi olduğunda üstünde neyin okunduğunu tema bilir: `content` verilmedi, hedefler
 * rolün eşlenik rengiyle yazıldı. Basılamayan hedef o rengin bir payıyla yazılır, kenardaki çizgi de ondan çıkar.
 *
 * Başlıktaki ikon ve yazı da renk söylemiyor: temanın kendi dolgusunda kendi varsayılan renklerinde olurlardı, burada
 * rayın üstüne yazılan renktedirler.
 */
@DemoExample(DemoComponent.NavigationRail, "Bir rolün dolgusunda, başlığıyla")
@Composable
internal fun NavigationRailOnARole() {
    var where by rememberSaveable { mutableStateOf("search") }
    PantrixSurface(modifier = Modifier.fillMaxWidth().height(340.dp), border = PantrixTheme.colors.divider) {
        Row {
            PantrixNavigationRail(
                items = SEVEN.take(4),
                selected = where,
                onSelect = { where = it },
                colors = NavigationColors(container = PantrixTheme.colors.primary.color),
                header = {
                    PantrixIcon(imageVector = PantrixIcons.Star, contentDescription = null)
                    PantrixText(text = "Acme", style = PantrixTheme.typography.footnote)
                },
                tagKey = "role"
            )
        }
    }
}

/**
 * Temada olmayan bir renkte ray: uygulamanın kendi moru. Dolgu (`container`) ve üstünde okunan renk (`content`)
 * birlikte verilir; öteki hedefler, basılamayan hedef ve kenardaki çizgi o renkten çıkar. Hap ve üstündeki ikon da
 * ayrıca verildi (`selectedContainer`, `selectedContent`).
 *
 * Aynı `NavigationColors` bir `PantrixNavigationBar`'a da verilebilir: bar ile ray tek bir renk kümesiyle boyanır.
 */
@DemoExample(DemoComponent.NavigationRail, "Kendi renkleriyle")
@Composable
internal fun NavigationRailOwnColors() {
    val own = ownColors()
    var where by rememberSaveable { mutableStateOf("search") }
    PantrixSurface(modifier = Modifier.fillMaxWidth().height(440.dp), border = PantrixTheme.colors.divider) {
        Row {
            PantrixNavigationRail(
                items = SEVEN,
                selected = where,
                onSelect = { where = it },
                colors = NavigationColors(
                    container = own.color,
                    content = own.onColor,
                    selectedContainer = own.container,
                    selectedContent = own.onContainer
                ),
                tagKey = "own"
            )
        }
    }
}

/**
 * `insets` rayın üstte, altta ve başlangıç kenarında boş bıraktığı paydır: dolgu payın arkasına uzanır, başlık ve
 * hedefler payın dışında kalır. Gerçek bir ekranda payı `PantrixScaffold` yan bar'ına verir ve ray sistem çubuklarının
 * arkasına uzanır.
 *
 * Burada scaffold yok: üstteki 24dp'lik şerit durum çubuğunun yerini tutuyor. Rayın dolgusu şeridin arkasında sürer,
 * menü düğmesi şeridin altında başlar.
 */
@DemoExample(DemoComponent.NavigationRail, "Sistem çubuklarının arkasında")
@Composable
internal fun NavigationRailInsets() {
    var where by rememberSaveable { mutableStateOf("search") }
    PantrixSurface(modifier = Modifier.fillMaxWidth().height(340.dp), border = PantrixTheme.colors.divider) {
        Row {
            PantrixNavigationRail(
                items = SEVEN.take(4),
                selected = where,
                onSelect = { where = it },
                header = {
                    PantrixIconButton(
                        imageVector = PantrixIcons.Menu,
                        contentDescription = "Menüyü aç",
                        onClick = {},
                        tagKey = "menu"
                    )
                },
                insets = PaddingValues(top = 24.dp),
                tagKey = "insets"
            )
        }
        // Durum çubuğunun yerinde bir şerit: rayın dolgusu arkasında sürer.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .background(PantrixTheme.colors.textSecondary.copy(alpha = 0.16f))
        )
    }
}

/**
 * Yedi hedefli bir ray: kısaltılan bir sayı, bir nokta, yazılan en büyük sayıyı aşan bir sayı, sınırı yükseltilmiş bir
 * sayı ve basılamayan bir hedef.
 */
private val SEVEN = listOf(
    NavigationItem(
        key = "starred",
        label = "Yıldızlı",
        icon = PantrixIcons.Star,
        badge = ItemBadge(
            contentDescription = "18.400 yıldızlı ileti",
            count = 18_400L,
            tone = BadgeTone.Neutral,
            compact = true
        )
    ),
    NavigationItem(
        key = "folders",
        label = "Klasörler",
        icon = PantrixIcons.Folder,
        badge = ItemBadge(contentDescription = "Yeni dosyalar var")
    ),
    NavigationItem(key = "search", label = "Ara", icon = PantrixIcons.Search),
    NavigationItem(key = "calendar", label = "Takvim", icon = PantrixIcons.Calendar, enabled = false),
    NavigationItem(
        key = "profile",
        label = "Profil",
        icon = PantrixIcons.Person,
        badge = ItemBadge(contentDescription = "128 bildirim", count = 128)
    ),
    NavigationItem(
        key = "inbox",
        label = "Gelen",
        icon = PantrixIcons.Inbox,
        badge = ItemBadge(
            contentDescription = "142 okunmamış",
            count = 142,
            tone = BadgeTone.Info,
            maxCount = 999
        )
    ),
    NavigationItem(key = "info", label = "Hakkında", icon = PantrixIcons.Info)
)

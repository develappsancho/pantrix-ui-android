package com.pantrixui.android.demo.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.badge.ItemBadge
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.navigation.common.NavigationColors
import com.pantrixui.android.components.navigation.common.NavigationIndicator
import com.pantrixui.android.components.navigation.common.NavigationItem
import com.pantrixui.android.components.navigation.common.NavigationLabels
import com.pantrixui.android.components.navigation.navigationbar.NavigationBarStyle
import com.pantrixui.android.components.navigation.navigationbar.PantrixNavigationBar
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole

/**
 * Uygulamanın üst düzey hedefleri, ekranın alt kenarında: üç ile beş hedef, biri uygulamanın o an bulunduğu yer.
 * Telefonun ve dar pencerenin gezinmesidir. Bu uygulamanın kendi gezinmesi de 600dp'den dar bir pencerede bir
 * `PantrixNavigationBar`'dır.
 *
 * Burada bar'lar sayfanın içinde, kenarlı bir çerçevede durur. Gerçek bir ekranda bar `PantrixScaffold`'un alt
 * çubuğudur: scaffold'un verdiği boşlukları alır, dolgusu sistemin gezinme çubuğunun arkasına uzanır.
 *
 * - **Durum ekranındır.** Bar'a bulunulan hedefin anahtarı verilir (`selected`), bir hedefe basılınca anahtarı geri
 *   bildirilir (`onSelect`). Bulunulan hedefe yeniden basmak da bildirilir: uygulama o hedefi genellikle başına
 *   döndürür. `selected` null ise hiçbir hedef işaretlenmez.
 * - **Hap ya da yalnızca renk.** Bulunulan hedef ikonunun arkasındaki bir hapla işaretlenir; `NavigationBarStyle`'ın
 *   `indicator` alanı `NavigationIndicator.None` ise yalnızca rengiyle.
 * - **Rozet.** `ItemBadge` hedefin ikonuna bir sayı ya da bir nokta koyar. Rozetin üstü ikonun üstüyle aynı
 *   hizadadır: bar'ın dışına taşmaz. Sayı bir rozetinki gibi sınırlanır: "99+".
 * - **Seçiliyken başka ikon.** `NavigationItem.selectedIcon` uygulama o hedefteyken `icon`'un yerine çizilir.
 * - **Basılamayan hedef.** `enabled = false` hedefi temanın devre dışı yazı rengiyle çizer; hedef basış almaz.
 * - **Ölçüler.** 64dp yüksekliğinde, üstünde ince bir çizgi; 56×28dp'lik hap, 20dp'lik ikon ve `footnote` ile yazılan
 *   etiket. Material 3'ün kendi bar'ı 80dp'dir ve hapı daha büyüktür; hazır stil o değildir, bir stil onu isteyebilir.
 *   Ölçüleri `style`, etiketin yazısını `labelStyle` değiştirir.
 * - **Renkler.** `NavigationColors` dolguyu, üstündeki yazıyı, hapı, hapın üstündeki ikonu ve hap yokken işaretleyen
 *   rengi ayrı ayrı alır. `PantrixNavigationRail` aynı renkleri ve aynı hedef listesini alır.
 * - **Sistem çubuğu.** `insets` bar'ın alt kenarda ve yanlarda boş bıraktığı paydır: dolgu payın arkasına uzanır,
 *   hedefler dışında kalır.
 * - **Etiketler.** `labels` hangi hedefin adını yazdığını söyler: verilmezse hepsi (`NavigationLabels.Always`).
 *   `Selected` yalnızca bulunulan hedefin adını yazar; ötekiler ikonlarıyla durur, hiçbir hedefin yeri değişmez. `Never`
 *   ikonları yalnız bırakır.
 * - **Etiketsiz hedef.** Adı TalkBack'e söylenir ve bir fare üstünde beklerken, klavyenin odağındayken ya da uzun
 *   basınca bar'ın üstünde bir tooltip'te görünür.
 * - **Klavye.** Takılı bir klavyede her hedef Tab'ın bir durağıdır. Sol ve sağ oklar odağı hedeften hedefe taşır ve bir
 *   şey seçmez: seçen Enter ya da boşluk tuşudur.
 * - **Ekran okuyucu.** Bir hedef sekme olarak okunur: adı, rozetinin söylediği ve seçili olup olmadığı. "Gelen kutusu,
 *   3 okunmamış".
 * - **Otomasyon.** `tagKey` verilen bar'ın hedefleri onun içinde adlandırılır: `NavigationBar_main.Item_inbox`.
 */
@DemoPage(
    DemoComponent.NavigationBar,
    api = [
        "PantrixNavigationBar",
        "NavigationItem",
        "ItemBadge",
        "NavigationIndicator",
        "NavigationBarStyle",
        "NavigationLabels",
        "NavigationColors"
    ]
)
internal object NavigationBarDemo

/**
 * En yalın hâli: hedeflerin listesi (`items`), bulunulan hedefin anahtarı (`selected`) ve basılan hedefin anahtarını
 * alan `onSelect`. Bar kendiliğinden bir şey seçmez; nerede olunduğunu ekran tutar. Hedefler bar'ın genişliğini
 * paylaşır.
 *
 * Bir hedefe bas, sonra aynı hedefe yeniden bas: o da bildirilir. Üstteki satır bunu sayar; gerçek bir uygulama o
 * hedefi başına döndürür.
 */
@DemoExample(DemoComponent.NavigationBar, "Üç hedef")
@Composable
internal fun NavigationBarThreeDestinations() {
    val destinations = listOf(
        NavigationItem(key = "files", label = "Dosyalar", icon = PantrixIcons.Folder),
        NavigationItem(key = "search", label = "Ara", icon = PantrixIcons.Search),
        NavigationItem(key = "profile", label = "Profil", icon = PantrixIcons.Person)
    )
    var where by rememberSaveable { mutableStateOf("files") }
    var pressedAgain by rememberSaveable { mutableIntStateOf(0) }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        Column {
            PantrixText(
                text = "Açık hedef: ${destinations.first { it.key == where }.label}. " +
                    "Aynı hedefe yeniden basıldı: $pressedAgain kez.",
                modifier = Modifier.padding(PantrixTheme.spacing.lg),
                color = PantrixTheme.colors.textSecondary
            )
            PantrixNavigationBar(
                items = destinations,
                selected = where,
                onSelect = { key -> if (key == where) pressedAgain++ else where = key },
                tagKey = "plain"
            )
        }
    }
}

/**
 * Posta uygulamasının üç hedefi. "Gelen kutusu"ndaki rozet okunmamışları sayar: `ItemBadge(contentDescription,
 * count)`. Hedef açılınca sayı sıfırlanır ve rozet kalkar: sayacak bir şey kalmadığında `badge` null verilir.
 * "Yıldızlı"nın `selectedIcon`'u vardır: seçiliyken yıldızın yerine o çizilir. Bir uygulama oraya ikonun dolu hâlini
 * verir; `PantrixIcons`'ta dolu hâller olmadığı için burada başka bir ikon duruyor.
 *
 * Rozetin `contentDescription`'ı zorunludur ve hedefin adından sonra okunur: "Gelen kutusu, 3 okunmamış". Tek başına
 * bir sayı neyi saydığını söylemez; null vermek, adın bunu zaten söylediği yerde verilen bir karardır.
 */
@DemoExample(DemoComponent.NavigationBar, "Üç hedef, birinde sayı")
@Composable
internal fun NavigationBarBadge() {
    var where by rememberSaveable { mutableStateOf("starred") }
    var unread by rememberSaveable { mutableIntStateOf(3) }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        Column {
            PantrixText(
                text = when (where) {
                    "starred" -> "Yıldızlı iletiler"
                    "inbox" -> "Gelen kutusu: okunmamış kalmadı"
                    else -> "Profil ve ayarlar"
                },
                modifier = Modifier.padding(PantrixTheme.spacing.lg),
                color = PantrixTheme.colors.textSecondary
            )
            PantrixNavigationBar(
                items = listOf(
                    NavigationItem(
                        key = "starred",
                        label = "Yıldızlı",
                        icon = PantrixIcons.Star,
                        selectedIcon = PantrixIcons.Success
                    ),
                    NavigationItem(
                        key = "inbox",
                        label = "Gelen kutusu",
                        icon = PantrixIcons.Inbox,
                        badge = if (unread > 0) {
                            ItemBadge(contentDescription = "$unread okunmamış", count = unread)
                        } else {
                            null
                        }
                    ),
                    NavigationItem(key = "profile", label = "Profil", icon = PantrixIcons.Person)
                ),
                selected = where,
                onSelect = { key ->
                    where = key
                    if (key == "inbox") unread = 0
                },
                tagKey = "mail"
            )
        }
    }
}

/**
 * Beş hedef: bir bar'ın taşıdığı en çok hedef. Bulunulan hedef ikonunun arkasındaki hapla işaretlenir
 * (`NavigationIndicator.Pill`): varsayılan budur, burada açıkça yazıldı. Basış ve odak halkası da hapın yerinde
 * çizilir, hedefin tamamında değil.
 *
 * "Klasörler"deki rozet bir noktadır (`count` verilmedi); "Profil"deki 128, yazılan en büyük sayıyı aşar ve "99+"
 * olur. "Takvim" basılamaz: `enabled = false`.
 */
@DemoExample(DemoComponent.NavigationBar, "Hap ile: beş hedef, biri basılamaz", uses = ["FIVE"])
@Composable
internal fun NavigationBarPill() {
    var where by rememberSaveable { mutableStateOf("search") }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        PantrixNavigationBar(
            items = FIVE,
            selected = where,
            onSelect = { where = it },
            style = NavigationBarStyle(indicator = NavigationIndicator.Pill),
            tagKey = "pill"
        )
    }
}

/**
 * Aynı bar, `NavigationIndicator.None` ile: hap çizilmez, bulunulan hedefin ikonu ve etiketi temanın `primary`
 * rengindedir, ötekiler ikincil yazı renginde. Hazır stil bunu seçmez; hapsız, sade bir bar isteyen ürün stil verir.
 */
@DemoExample(DemoComponent.NavigationBar, "Yalnızca renk ile")
@Composable
internal fun NavigationBarTint() {
    var where by rememberSaveable { mutableStateOf("search") }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        PantrixNavigationBar(
            items = FIVE,
            selected = where,
            onSelect = { where = it },
            style = NavigationBarStyle(indicator = NavigationIndicator.None),
            tagKey = "tint"
        )
    }
}

/**
 * `style` bar'ın ölçülerini değiştirir, `labelStyle` etiketlerin yazı stilini. Hazır bar 64dp'dir; Material 3'ün kendi
 * bar'ı 80dp ve hapı daha büyüktür. O hazır stil değildir, ama bir stil onu isteyebilir.
 *
 * Üstteki bar Material 3'ünki: 80dp, hapı 64×32dp, ikonu 24dp. Alttaki 56dp, hapsız, etiketleri `caption` ile yazılı
 * ve ikonla etiketin arası daha dar (`labelGap = 2.dp`). Yalnızca verilen alanlar değişir. Bir hedef hiçbir zaman
 * 48dp'lik dokunma hedefinden alçak olmaz.
 */
@DemoExample(DemoComponent.NavigationBar, "Stil: başka ölçüler ve etiket yazısı")
@Composable
internal fun NavigationBarStyles() {
    var where by rememberSaveable { mutableStateOf("search") }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        PantrixNavigationBar(
            items = FIVE,
            selected = where,
            onSelect = { where = it },
            style = NavigationBarStyle(
                height = 80.dp,
                indicatorWidth = 64.dp,
                indicatorHeight = 32.dp,
                iconSize = IconSizeRole.ExtraLarge
            ),
            tagKey = "tall"
        )
    }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        PantrixNavigationBar(
            items = FIVE,
            selected = where,
            onSelect = { where = it },
            labelStyle = PantrixTheme.typography.caption,
            style = NavigationBarStyle(height = 56.dp, labelGap = 2.dp, indicator = NavigationIndicator.None),
            tagKey = "low"
        )
    }
}

/**
 * Yalnızca bulunulan hedefin rengi değişti, gerisi temanın. `selectedContainer` hapı boyar; temanın bir rolünün rengi
 * verildiğinde üstündeki ikonun rengi de o rolden gelir, `selectedContent` ayrıca verilmedikçe. `selectedTint` hap
 * çizilmeyen stilde hedefi işaretleyen renktir.
 *
 * İkisinin de kendi yeri vardır: biri verilince ötekinin çizildiği yerde bir şey değişmez. Aynı `colors` haplı ve
 * hapsız iki bar'a verildi.
 */
@DemoExample(DemoComponent.NavigationBar, "Bulunulan hedef bir rolün renginde")
@Composable
internal fun NavigationBarRoleColors() {
    val success = PantrixTheme.colors.success
    val colors = NavigationColors(selectedContainer = success.container, selectedTint = success.color)
    var where by rememberSaveable { mutableStateOf("search") }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        PantrixNavigationBar(
            items = FIVE,
            selected = where,
            onSelect = { where = it },
            colors = colors,
            tagKey = "role"
        )
    }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        PantrixNavigationBar(
            items = FIVE,
            selected = where,
            onSelect = { where = it },
            style = NavigationBarStyle(indicator = NavigationIndicator.None),
            colors = colors,
            tagKey = "role_tint"
        )
    }
}

/**
 * Temada olmayan bir renkte bar: uygulamanın kendi moru. Tema bu dolgunun üstünde neyin okunduğunu bilemez; dolguyla
 * (`container`) birlikte üstündeki renk de (`content`) verilir. Öteki hedefler o renkle yazılır, basılamayan hedef
 * onun bir payıyla, üstteki çizgi de ondan çıkar.
 *
 * Hap ve üstündeki ikon ayrıca verildi (`selectedContainer`, `selectedContent`). Hap çizmeyen bir stilde bunlar
 * kullanılmaz: bulunulan hedef bar'ın yazı rengindedir, ötekiler onun bir payında.
 */
@DemoExample(DemoComponent.NavigationBar, "Kendi renkleriyle")
@Composable
internal fun NavigationBarOwnColors() {
    val own = ownColors()
    var where by rememberSaveable { mutableStateOf("folders") }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        PantrixNavigationBar(
            items = FIVE,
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

/**
 * `insets` bar'ın alt kenarda ve yanlarda boş bıraktığı paydır: dolgu payın arkasına uzanır, hedefler payın dışında
 * kalır. Gerçek bir ekranda payı `PantrixScaffold` verir (`bottomBar = { insets -> … }`) ve sistemin gezinme çubuğu
 * bar'ın dolgusunun üstünde durur. Uygulamanın kendi alt bar'ı payını böyle alır.
 *
 * Burada scaffold yok: payın yerini 24dp tutuyor, içindeki çizgi de hareketle gezinmenin tutamacını. Hedefler çizginin
 * üstünde kalır, bar'ın dolgusu altına kadar iner.
 */
@DemoExample(DemoComponent.NavigationBar, "Sistem çubuğunun arkasında")
@Composable
internal fun NavigationBarInsets() {
    var where by rememberSaveable { mutableStateOf("search") }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        Box(contentAlignment = Alignment.BottomCenter) {
            PantrixNavigationBar(
                items = FIVE,
                selected = where,
                onSelect = { where = it },
                insets = PaddingValues(bottom = 24.dp),
                tagKey = "insets"
            )
            // Hareketle gezinmenin tutamacının yerinde bir çizgi: bar'ın dolgusunun üstünde, hedeflerin altında.
            Box(
                modifier = Modifier
                    .padding(bottom = 10.dp)
                    .size(width = 120.dp, height = 4.dp)
                    .background(PantrixTheme.colors.textSecondary, PantrixTheme.shapes.full)
            )
        }
    }
}

/**
 * `labels = NavigationLabels.Never` hedefleri yalnızca ikonlarıyla bırakır: bar yine 64dp'dir, ikonlar ortasında durur.
 * Bir hedefin adı TalkBack'e söylenir; bir hedefe uzun bas, adı bar'ın üstünde bir tooltip'te görünür. Bir fare üstünde
 * beklerken ve klavyenin odağı hedefteyken de görünür.
 *
 * Etiketsiz bir bar, ikonları herkesin tanıdığı hedefler içindir: adını bilmeden tanınmayan bir ikonun yanında etiket
 * kalır.
 */
@DemoExample(DemoComponent.NavigationBar, "Yalnızca ikonlarıyla", uses = ["FIVE"])
@Composable
internal fun NavigationBarIconsOnly() {
    var where by rememberSaveable { mutableStateOf("search") }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        PantrixNavigationBar(
            items = FIVE,
            selected = where,
            onSelect = { where = it },
            labels = NavigationLabels.Never,
            tagKey = "icons_only"
        )
    }
}

/**
 * `labels = NavigationLabels.Selected` yalnızca bulunulan hedefin adını yazar: ikonu yukarı çıkar, adı altında belirir.
 * Ötekiler ikonlarıyla durur; hiçbir hedef büyüyüp küçülmez. Adı yazılmayan bir hedefe uzun bas: adı bir tooltip'te
 * görünür, TalkBack de onu söyler.
 *
 * Bulunulan hedefin ikonu doludur: `selectedIcon`'a `PantrixIcons`'ın dolu biçimleri verildi. Takılı bir klavyeyle bar'a
 * gelip oklarla gez, Enter ile seç.
 */
@DemoExample(DemoComponent.NavigationBar, "Yalnızca bulunulan hedefin adı")
@Composable
internal fun NavigationBarSelectedLabel() {
    var where by rememberSaveable { mutableStateOf("home") }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        PantrixNavigationBar(
            items = listOf(
                NavigationItem("home", "Ana sayfa", PantrixIcons.Home, selectedIcon = PantrixIcons.HomeFilled),
                NavigationItem("all", "Hepsi", PantrixIcons.Grid, selectedIcon = PantrixIcons.GridFilled),
                NavigationItem("alerts", "Bildirimler", PantrixIcons.Bell, selectedIcon = PantrixIcons.BellFilled),
                NavigationItem("profile", "Profil", PantrixIcons.Person, selectedIcon = PantrixIcons.PersonFilled)
            ),
            selected = where,
            onSelect = { where = it },
            labels = NavigationLabels.Selected,
            tagKey = "selected_label"
        )
    }
}

/** Beş hedef: bir nokta, yazılan en büyük sayıyı aşan bir sayı ve basılamayan bir hedef. */
private val FIVE = listOf(
    NavigationItem(key = "starred", label = "Yıldızlı", icon = PantrixIcons.Star),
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
    )
)

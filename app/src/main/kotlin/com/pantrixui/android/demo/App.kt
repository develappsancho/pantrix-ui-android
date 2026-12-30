package com.pantrixui.android.demo

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.pantrixui.android.components.container.page.PageScroll
import com.pantrixui.android.components.container.page.PantrixPageScaffold
import com.pantrixui.android.components.container.scaffold.PantrixScaffold
import com.pantrixui.android.components.overlay.inspector.PantrixDiagnosticsInspector
import com.pantrixui.android.components.overlay.snackbar.PantrixSnackbarHost
import com.pantrixui.android.components.overlay.snackbar.SnackbarColors
import com.pantrixui.android.components.overlay.snackbar.rememberPantrixSnackbarState
import com.pantrixui.android.demo.catalog.here
import com.pantrixui.android.demo.navigation.DemoCategory
import com.pantrixui.android.demo.navigation.DemoLinks
import com.pantrixui.android.demo.navigation.DemoRoute
import com.pantrixui.android.demo.navigation.PageDisplay
import com.pantrixui.android.demo.navigation.PageTransitions
import com.pantrixui.android.demo.navigation.back
import com.pantrixui.android.demo.navigation.demoNavigationConfiguration
import com.pantrixui.android.demo.navigation.demoRouteAtLink
import com.pantrixui.android.demo.navigation.go
import com.pantrixui.android.demo.navigation.inPlace
import com.pantrixui.android.demo.navigation.open
import com.pantrixui.android.demo.navigation.show
import com.pantrixui.android.demo.page.ComponentPage
import com.pantrixui.android.demo.shell.CataloguePage
import com.pantrixui.android.demo.shell.DemoBarButtons
import com.pantrixui.android.demo.shell.DemoCommandPalette
import com.pantrixui.android.demo.shell.DemoNavigation
import com.pantrixui.android.demo.shell.DemoSettings
import com.pantrixui.android.demo.shell.OverviewPage
import com.pantrixui.android.demo.shell.SettingsPage
import com.pantrixui.android.demo.shell.demoCommandRoot
import com.pantrixui.android.demo.shell.rememberDemoSettings
import com.pantrixui.android.demo.theme.AppTheme
import com.pantrixui.android.demo.theme.LocalDemoFindings
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.keyboard.clearFocusOnTap
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Örnek uygulama: kütüphanenin kataloğu. Kabuğu da kütüphanenin kendi bileşenleriyle kuruludur: bir
 * [PantrixScaffold], gezinmesi dar pencerede bir alt bar ve geniş pencerede bir yan menü ([DemoNavigation]), ve içinde
 * Navigation 3 ile gösterilen sayfalar: her biri bir [PantrixPageScaffold], kendi üst bar'ı ve sonunda görünüşü
 * değiştiren düğmelerle ([DemoBarButtons]).
 *
 * Sayfalar bir geri yığınındadır ([DemoRoute]): kökünde genel bakış, üstünde katalog, onun üstünde açılan bileşenin
 * sayfası. Gezinme yığının en üstündeki sayfaya bakar; geri düğmesi, sistemin geri hareketi, bölüm düğmeleri ve yan
 * menü yalnızca yığını değiştirir.
 *
 * @param settings dil, tema, yazı tipi, yoğunluk ve yazı yönü: üst bar'daki düğmelerle ve "Ayarlar"da çalışırken
 *   değiştirilir. Verilmezse uygulama cihazın dilinde açılır; bir test, metinlerine baktığı dili kendisi verir.
 */
@Composable
@Preview
fun App(settings: DemoSettings = rememberDemoSettings(store = null)) {
    AppTheme(settings = settings) {
        // Uygulamanın tamamı tanılamanın inspector'ının altındadır: tanılama açıkken bulduğunun sayısı köşede
        // durur, kapalıyken inspector bir şey göstermez. Hep oradadır: tanılama açılıp kapanınca sayfalar yeniden
        // kurulmaz.
        PantrixDiagnosticsInspector(LocalDemoFindings.current, tagKey = "app") {
            // Uygulamanın tek snackbar kuyruğu. Scaffold onu içeriğin üstünde, bar'ların arasında gösterir ve içindeki
            // her ekrana LocalPantrixSnackbars ile verir: sayfalara parametreyle taşınmaz.
            val snackbars = rememberPantrixSnackbarState()
            // Geri yığını, kökünde genel bakışla. Serileştirilerek saklanır: ekran dönünce ya da süreç sistemce
            // kapatılıp geri gelince açık sayfa, altındakilerle birlikte geri gelir.
            val backStack = rememberNavBackStack(demoNavigationConfiguration, DemoRoute.Overview)
            // Sistemin uygulamaya verdiği bağlantılar (DemoLinks): her biri sayfasını açar.
            LaunchedEffect(backStack) {
                for (link in DemoLinks.opened) backStack.show(demoRouteAtLink(link))
            }
            // Açık sayfa, yığının en üstündekidir.
            val route = backStack.lastOrNull() as? DemoRoute ?: DemoRoute.Overview
            // Kataloğun süzüldüğü bölüm. Katalogdan başka yerlerden de seçilir: genel bakıştaki bir bölüm kartından ve
            // bir sayfanın ekmek kırıntısından.
            var category by rememberSaveable { mutableStateOf<DemoCategory?>(null) }
            // Uygulamanın kendi komut paleti: bağlı bir klavyede Ctrl+K her sayfada açar.
            var commands by rememberSaveable { mutableStateOf(false) }
            PantrixScaffold(
                // Boş bir yere dokunmak odağı bırakır ve klavyeyi kapatır: bir alandan çıkmak için geri hareketine
                // gerek kalmaz.
                modifier = Modifier.demoCommandRoot(onOpen = { commands = true }).clearFocusOnTap(),
                // Yeri scaffold seçer ve gezinmeye söyler: 600dp'den darken alt kenarda, genişken başlangıç kenarında.
                navigation = { placement, insets ->
                    DemoNavigation(
                        route = route,
                        onNavigate = { backStack.go(it) },
                        placement = placement,
                        insets = insets
                    )
                },
                snackbars = snackbars,
                // Scaffold'un kendi sunucusunun yerine, aynı kuyruğu gösteren ve rengi buradan verilen bir sunucu:
                // "Snackbar" sayfasındaki anahtar açıkken snackbar'lar tonlarının değil uygulamanın kendi renginde
                // çizilir.
                snackbarHost = {
                    val own = ownColors()
                    val colors = SnackbarColors(container = own.color, content = own.onColor)
                    PantrixSnackbarHost(state = snackbars, colors = colors.takeIf { settings.ownSnackbarColors })
                }
            ) {
                // Sayfalar scaffold'un payını kendileri okur (LocalPantrixScaffoldPadding): onlara taşınmaz.
                DemoPages(
                    backStack = backStack,
                    onBack = { backStack.back() },
                    category = category,
                    onCategoryChange = { category = it },
                    onBrowse = { chosen ->
                        category = chosen
                        backStack.go(DemoRoute.Components)
                    }
                )
            }
            DemoCommandPalette(
                visible = commands,
                onClose = { commands = false },
                settings = settings,
                onOpen = { backStack.open(it) },
                onGo = { backStack.go(it) }
            )
        }
    }
}

/**
 * Yığının en üstündeki sayfa, Navigation 3'ün `NavDisplay`'i ile ([PageDisplay]).
 *
 * Her sayfa yığında kaldığı sürece kendi durumunu ve kaydırma konumunu korur: bir bileşenin sayfasından dönünce
 * katalog kaldığı yerdedir, "Ayarlar"a gidip dönünce açık sayfa bıraktığın gibidir. Yığından çıkan sayfa durumunu
 * bırakır ve yeniden açıldığında en üstten başlar.
 *
 * Sistemin geri hareketini `NavDisplay` karşılar: Android'in geri tuşu ve kenardan kaydırılan geri hareketi. Kökte
 * devrede değildir; orada geri, uygulamadan çıkar. Hareket de üst bar'daki geri düğmesi de [onBack]'i çağırır.
 *
 * Dar pencerede geçişler Navigation 3'ün Android'deki geçişleridir ([PageTransitions.Default]): sayfa solarak
 * değişir, geri hareketi altındaki sayfayı parmağın ilerleyişiyle gösterir. Yan menü görünürken sayfalar yerinde
 * değişir: menüdeki bir satır yanındaki içeriği değiştirir, üstüne bir sayfa sürmez. Sistem animasyonları kapattığında
 * da hiçbiri oynamaz.
 */
@Composable
private fun DemoPages(
    backStack: NavBackStack<NavKey>,
    onBack: () -> Unit,
    category: DemoCategory?,
    onCategoryChange: (DemoCategory?) -> Unit,
    onBrowse: (DemoCategory?) -> Unit
) {
    // Gezinme alt bar'dayken bir bileşenin sayfasına katalogdan gelinir ve oraya geri düğmesiyle dönülür.
    val compact = PantrixTheme.window.widthClass == WindowWidthClass.Compact
    val still = PantrixTheme.motion.reduceMotion || !compact
    PageDisplay(
        backStack = backStack,
        transitions = if (still) PageTransitions.InPlace else PageTransitions.Default,
        onBack = onBack,
        modifier = Modifier.fillMaxSize(),
        entryProvider = entryProvider {
            entry<DemoRoute.Overview> { page ->
                PantrixPageScaffold(title = page.title.here, trailing = { DemoBarButtons(page.key) }) {
                    OverviewPage(onOpen = { backStack.open(it) }, onBrowse = onBrowse)
                }
            }
            entry<DemoRoute.Components>(metadata = SectionSwitch) { page ->
                // Katalog da kendi tembel listesidir.
                PantrixPageScaffold(
                    title = page.title.here,
                    trailing = { DemoBarButtons(page.key) },
                    scroll = PageScroll.None
                ) {
                    CataloguePage(
                        category = category,
                        onCategoryChange = onCategoryChange,
                        onOpen = { backStack.open(it) },
                        contentPadding = contentPadding
                    )
                }
            }
            entry<DemoRoute.Component> { page ->
                // Sayfa kendi tembel listesidir; iskelet onu kaydırmaz, listeye bırakacağı yeri verir.
                PantrixPageScaffold(
                    title = page.title.here,
                    onBack = onBack.takeIf { compact },
                    trailing = { DemoBarButtons(page.key) },
                    scroll = PageScroll.None
                ) {
                    ComponentPage(
                        component = page.component,
                        onOpenCatalogue = onBrowse,
                        contentPadding = contentPadding
                    )
                }
            }
            entry<DemoRoute.Settings>(metadata = SectionSwitch) { page ->
                PantrixPageScaffold(title = page.title.here, trailing = { DemoBarButtons(page.key) }) { SettingsPage() }
            }
        }
    )
}

/**
 * Katalog ve "Ayarlar" sekme gibi açılır: itilerek gelmez, yerinde belirir. Bir sayfanın geçişini yığına girerken ve
 * çıkarken kendi verisi belirler; bu ikisinin verisi yerinde değişimdir.
 */
private val SectionSwitch: Map<String, Any> =
    NavDisplay.transitionSpec { inPlace() } +
        NavDisplay.popTransitionSpec { inPlace() } +
        NavDisplay.predictivePopTransitionSpec { inPlace() }

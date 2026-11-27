package com.pantrixui.android.demo.samples

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.scaffold.PantrixScaffold
import com.pantrixui.android.components.container.scaffold.ScaffoldNavigationPlacement
import com.pantrixui.android.components.container.scaffold.ScaffoldStyle
import com.pantrixui.android.components.container.topbar.PantrixTopBar
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.navigation.common.NavigationItem
import com.pantrixui.android.components.navigation.navigationbar.PantrixNavigationBar
import com.pantrixui.android.components.navigation.navigationrail.PantrixNavigationRail
import com.pantrixui.android.components.overlay.snackbar.LocalPantrixSnackbars
import com.pantrixui.android.components.overlay.snackbar.rememberPantrixSnackbarState
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.a11y.scrollPadding
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Bir ekranın düzeni: içeriğin çevresinde bir üst bar, bir alt bar ve bir yan bar, içeriğin üstünde uygulamanın
 * snackbar'ları. Bar'ları ve pencerenin paylarını ölçer, içeriğe onlardan kaçınması için gereken boşluğu verir.
 *
 * Sınırlı bir alanı doldurur, çoğunlukla pencereyi: kaydırılan bir kapsayıcının ona verecek yüksekliği yoktur. Bu
 * sayfadaki örnekler bu yüzden yüksekliği verilmiş bir kutudadır ve "Pencerenin payları" dışında hepsinde
 * `windowInsets` sıfırdır: kutu pencere değildir, sistem çubuklarının payı uygulamanın kendi scaffold'undadır. O
 * scaffold da gerçek bir kullanımdır: uygulamanın kabuğu (`App.kt`, `shell/DemoNavigation.kt`) gezinmesini dar
 * pencerede alt bar'a, geniş pencerede yan menüye koyar.
 *
 * - **Üç bar.** `topBar`, `bottomBar` ve `sideBar`. Yan bar scaffold'un tam yüksekliğinde, başlangıç kenarında durur,
 *   sağdan sola düzende sağda; üst ve alt bar kalan genişliğe yayılır.
 * - **İçeriğin payı.** İçerik bar'ların altına kadar uzanır. `content`'e verilen `padding` her kenarda bar'ın boyu ya
 *   da bar'ı olmayan kenarın pencere payıdır, hangisi büyükse. Bir listeye `contentPadding` olarak verilir: liste
 *   bar'ların altından kayar.
 * - **Pencere payları.** Her yuvaya, dokunduğu pencere kenarlarının payı `insets` olarak verilir: bar dolgusunu durum
 *   ve gezinme çubuğunun arkasına uzatır, içeriğini güvenli alanda tutar. Üstteki bir kapsayıcının tükettiği pay
 *   yeniden verilmez.
 * - **Klavye.** `windowInsets` sistem çubukları ve ekran kesiğidir, klavye içinde değildir: metin alanı olan ekran
 *   içeriğine `Modifier.consumeWindowInsets(padding).imePadding()` ekler.
 * - **Odak.** Bar'ın altından kayan içerikte odağı alan öğe kaydırma alanının kenarına getirilir, ve o kenar bar'ın
 *   arkasıdır. İçerik, sonlarında bıraktığı boşluğu `Modifier.scrollPadding` ile söyler: odak bar'ların arasında kalır.
 * - **Uyarlanabilir gezinme.** `navigation` alan ikinci `PantrixScaffold`, gezinmeyi kendi genişliğine göre taşır:
 *   600dp'den darken alt kenarda, o genişlikten itibaren başlangıç kenarında. Eşik `ScaffoldStyle` ile değişir.
 * - **Masadaki katlanır cihaz.** Yarı açık ve katı yatay duran bir cihazda, scaffold katın iki yanına uzanıyorsa,
 *   gezinme genişlik ne olursa olsun altta, başparmağın yanında kalır.
 * - **Snackbar'lar.** `snackbars` verilen scaffold onları içeriğin üstünde, bar'ların arasında gösterir ve içindeki her
 *   şeye `LocalPantrixSnackbars` ile verir.
 * - **Renk.** `containerColor` her şeyin arkasına, sistem çubuklarının da arkasına çizilir. Temanın zeminlerinde
 *   scaffold içerik rengi vermez; bir rolün dolgusunda o dolguyla eşleşen rengi verir.
 * - **Sıra.** Klavye ve TalkBack yan bar'dan üst bar'a, içeriğe, alt bar'a ve snackbar'lara doğru gezer. Bar'lar ve
 *   snackbar'lar içeriğin üstüne çizilir.
 */
@DemoPage(
    DemoComponent.Scaffold,
    api = [
        "PantrixScaffold",
        "ScaffoldNavigationPlacement",
        "ScaffoldStyle",
        "LocalPantrixSnackbars",
        "Modifier.scrollPadding"
    ]
)
internal object ScaffoldDemo

/**
 * Bir üst bar ve altında kayan bir liste. `topBar` bir `insets` alır ve bar'a verir. İçerik scaffold'un tamamını
 * doldurur, bar'ın altını da: `content`'e gelen `padding` listeye `contentPadding` olarak verildi, böylece ilk satır
 * bar'ın altında başlar ve liste kaydıkça bar'ın altından geçer. Liste başından ayrılınca bar alt kenarına bir çizgi
 * çeker (`scrolled`).
 *
 * Scaffold sayfanın içinde olduğu için yüksekliği verildi ve `windowInsets` sıfırlandı; bir ekranda ikisi de yazılmaz.
 */
@DemoExample(DemoComponent.Scaffold, "Üst bar ve içeriğin payı")
@Composable
internal fun ScaffoldTopBar() {
    val list = rememberLazyListState()
    PantrixScaffold(
        modifier = Modifier.height(320.dp).border(1.dp, PantrixTheme.colors.divider),
        topBar = { insets ->
            PantrixTopBar(
                title = "Gelen Kutusu",
                scrolled = list.canScrollBackward,
                insets = insets,
                tagKey = "scaffold_inbox"
            )
        },
        windowInsets = WindowInsets(0)
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize(), state = list, contentPadding = padding) {
            items(20) { index ->
                PantrixText(text = "Konuşma ${index + 1}", modifier = Modifier.padding(PantrixTheme.spacing.lg))
            }
        }
    }
}

/**
 * `bottomBar` içeriğin altında, kalan genişliğe yayılır: burada üç hedefli bir `PantrixNavigationBar`. Hangi hedefte
 * olunduğu ekranın durumudur; bar yalnızca basılanı bildirir.
 *
 * İçerik iki bar'dan da `padding` ile kaçınır: üst pay üst bar'ın, alt pay alt bar'ın yüksekliğidir. Ortadaki satır
 * scaffold'un verdiği değerleri yazar.
 */
@DemoExample(DemoComponent.Scaffold, "Alt bar", uses = ["DESTINATIONS"])
@Composable
internal fun ScaffoldBottomBar() {
    var destination by rememberSaveable { mutableStateOf("inbox") }
    PantrixScaffold(
        modifier = Modifier.height(320.dp).border(1.dp, PantrixTheme.colors.divider),
        topBar = { insets -> PantrixTopBar(title = "Posta", insets = insets) },
        bottomBar = { insets ->
            PantrixNavigationBar(
                items = DESTINATIONS,
                selected = destination,
                onSelect = { destination = it },
                insets = insets,
                tagKey = "scaffold_bottom"
            )
        },
        windowInsets = WindowInsets(0)
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Bar'ın boyu bir ekranda tam bir dp sayısı olmayabilir: en yakın tam sayısı yazılır.
            val top = padding.calculateTopPadding().value.roundToInt()
            val bottom = padding.calculateBottomPadding().value.roundToInt()
            PantrixText(text = "Açık hedef: ${DESTINATIONS.first { it.key == destination }.label}")
            PantrixText(text = "Üst pay ${top}dp, alt pay ${bottom}dp", color = PantrixTheme.colors.textSecondary)
        }
    }
}

/**
 * İçerik bar'ların altından kayarken klavyeyle odaklanan öğe bar'ın arkasında kalmaz. Compose odağı alan öğeyi
 * listenin kenarına getirir, ve liste bar'ların altına uzandığı için o kenar bar'ın arkasıdır. Burada her öğe,
 * listenin sonlarında ne kadar boşluk bıraktığını söyler (`Modifier.scrollPadding`): odağı alan öğe o boşluğun içine,
 * iki bar'ın arasına getirilir.
 *
 * Boşluk scaffold'un verdiği pay ile bir odak halkasının yeridir (`PantrixTheme.platform.focusRingReach`). Bir
 * sütunda halka yerini kendisi ister; lazy bir listede isteyemez, liste o yeri `contentPadding`'ine katar ve aynı
 * değeri öğelerine söyler.
 *
 * Takılı bir klavyeyle Tab'a basarak aşağı, Shift ile Tab'a basarak yukarı gez: her düğme halkasıyla birlikte iki
 * bar'ın arasında görünür.
 */
@DemoExample(DemoComponent.Scaffold, "Bar'ın altından kayan listede odak", uses = ["DESTINATIONS"])
@Composable
internal fun ScaffoldFocusBetweenTheBars() {
    var destination by rememberSaveable { mutableStateOf("inbox") }
    val ring = PantrixTheme.platform.focusRingReach
    PantrixScaffold(
        modifier = Modifier.height(320.dp).border(1.dp, PantrixTheme.colors.divider),
        topBar = { insets -> PantrixTopBar(title = "Etiketler", insets = insets) },
        bottomBar = { insets ->
            PantrixNavigationBar(
                items = DESTINATIONS,
                selected = destination,
                onSelect = { destination = it },
                insets = insets,
                tagKey = "scaffold_focus"
            )
        },
        windowInsets = WindowInsets(0)
    ) { padding ->
        // Bar'ların payı ve, üstünde ve altında, bir halkanın yeri: listenin boşluğu, öğelerinin söylediği.
        val room = padding + PaddingValues(vertical = ring)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = room,
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(12) { index ->
                PantrixButton(
                    text = "Etiket ${index + 1}",
                    onClick = {},
                    modifier = Modifier.scrollPadding(room),
                    variant = ButtonVariant.Outline,
                    tagKey = "scaffold_label_${index + 1}"
                )
            }
        }
    }
}

/**
 * `sideBar` scaffold'un tam yüksekliğinde, başlangıç kenarında durur: burada bir `PantrixNavigationRail`. Üst bar onun
 * yanında kalan genişliğe yayılır, üstüne uzanmaz. Sağdan sola düzende yan bar sağdadır.
 *
 * Klavye ve TalkBack önce yan bar'a, sonra üst bar'a, sonra içeriğe gelir.
 */
@DemoExample(DemoComponent.Scaffold, "Yan bar", uses = ["DESTINATIONS"])
@Composable
internal fun ScaffoldSideBar() {
    var destination by rememberSaveable { mutableStateOf("inbox") }
    PantrixScaffold(
        modifier = Modifier.height(320.dp).border(1.dp, PantrixTheme.colors.divider),
        topBar = { insets -> PantrixTopBar(title = "Posta", insets = insets) },
        sideBar = { insets ->
            PantrixNavigationRail(
                items = DESTINATIONS,
                selected = destination,
                onSelect = { destination = it },
                insets = insets,
                tagKey = "scaffold_side"
            )
        },
        windowInsets = WindowInsets(0)
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            PantrixText(text = "Açık hedef: ${DESTINATIONS.first { it.key == destination }.label}")
        }
    }
}

/**
 * `navigation` alan `PantrixScaffold` gezinmenin yerini kendisi seçer ve gezinmeye söyler (`placement`): 600dp'den
 * darken alt kenarda, o genişlikten itibaren başlangıç kenarında. Gezinme aynı hedefleri altta bir navigation bar,
 * başlangıç kenarında bir ray olarak çizer.
 *
 * Genişlik pencerenin değil scaffold'un kendi genişliğidir: bir kutudaki scaffold kutunun genişliğine bakar. Kutu
 * 600dp'den darsa gezinme altta, değilse başlangıç kenarındadır. "Dar"ı seç: kutu 360dp olur ve gezinme alta iner. Dik
 * tutulan bir telefonda kutu iki seçimde de 600dp'ye ulaşmaz ve gezinme altta kalır; bir tablette ya da yatay tutulan
 * bir telefonda "Geniş"te yana geçer.
 *
 * Gezinme yer değiştirirken içerik aynı kompozisyonda kalır: sayaca bas, sonra genişliği değiştir; sayı yerindedir.
 */
@DemoExample(
    DemoComponent.Scaffold,
    "Genişlikle yer değiştiren gezinme",
    uses = ["ScaffoldDestinations", "DESTINATIONS"]
)
@Composable
internal fun ScaffoldAdaptiveNavigation() {
    var wide by rememberSaveable { mutableStateOf(true) }
    var destination by rememberSaveable { mutableStateOf("inbox") }
    PantrixSegmentButton(
        options = listOf(
            SegmentOption(value = false, label = "Dar", tagKey = "narrow"),
            SegmentOption(value = true, label = "Geniş", tagKey = "wide")
        ),
        selected = wide,
        onSelect = { wide = it },
        fullWidth = false,
        tagKey = "scaffold_width"
    )
    val width = if (wide) Modifier.fillMaxWidth() else Modifier.width(360.dp)
    PantrixScaffold(
        navigation = { placement, insets ->
            ScaffoldDestinations(placement, insets, selected = destination, tagKey = "scaffold_adaptive") {
                destination = it
            }
        },
        modifier = width.height(320.dp).border(1.dp, PantrixTheme.colors.divider),
        topBar = { insets -> PantrixTopBar(title = "Posta", insets = insets) },
        windowInsets = WindowInsets(0)
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            var count by remember { mutableIntStateOf(0) }
            PantrixButton(
                text = "Sayaç: $count",
                onClick = { count += 1 },
                variant = ButtonVariant.Soft,
                tagKey = "scaffold_count"
            )
        }
    }
}

/**
 * Gezinmenin başlangıç kenarına geçtiği genişlik scaffold'un stilindedir: `ScaffoldStyle.sideNavigationMinWidth`,
 * 600dp. Bu scaffold'a `style` ile 280dp verildi: kutu 280dp ya da daha genişse gezinme başlangıç kenarındadır, dik
 * tutulan bir telefonda da.
 */
@DemoExample(
    DemoComponent.Scaffold,
    "Gezinmenin taşındığı genişlik",
    uses = ["ScaffoldDestinations", "DESTINATIONS"]
)
@Composable
internal fun ScaffoldOwnThreshold() {
    var destination by rememberSaveable { mutableStateOf("inbox") }
    PantrixScaffold(
        navigation = { placement, insets ->
            ScaffoldDestinations(placement, insets, selected = destination, tagKey = "scaffold_threshold") {
                destination = it
            }
        },
        modifier = Modifier.height(320.dp).border(1.dp, PantrixTheme.colors.divider),
        windowInsets = WindowInsets(0),
        style = ScaffoldStyle(sideNavigationMinWidth = 280.dp)
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            PantrixText(text = "Açık hedef: ${DESTINATIONS.first { it.key == destination }.label}")
        }
    }
}

/**
 * Yarı açık, katı yatay duran bir telefon masada: ekranın üst yarısı ayakta, alt yarısı masada yatar. Kartın pencere
 * seçicisinden "Masa"yı seç: pencere 701dp genişliğindedir ve genişliğe bakılsa gezinme bir ray olurdu; scaffold
 * katın iki yanına uzandığı için gezinme altta, masada yatan yarıda kalır, başparmağın yanında. "Kitap"ta kat dikeydir
 * ve 841dp'lik pencerede gezinme başlangıç kenarına geçer.
 *
 * Scaffold katın iki yanına uzansın diye 560dp yüksekliğindedir: pencerenin bir yarısına sığan bir scaffold o yarıda
 * duran bir bölme sayılır ve gezinmesini genişliğine göre yerleştirir.
 */
@DemoExample(
    DemoComponent.Scaffold,
    "Masada duran katlanır telefonda",
    uses = ["ScaffoldDestinations", "DESTINATIONS"],
    windowed = true,
    folds = true
)
@Composable
internal fun ScaffoldTabletop() {
    var destination by rememberSaveable { mutableStateOf("inbox") }
    PantrixScaffold(
        navigation = { placement, insets ->
            ScaffoldDestinations(placement, insets, selected = destination, tagKey = "scaffold_tabletop") {
                destination = it
            }
        },
        modifier = Modifier.fillMaxWidth().height(560.dp).border(1.dp, PantrixTheme.colors.divider),
        topBar = { insets -> PantrixTopBar(title = "Posta", insets = insets) },
        windowInsets = WindowInsets(0)
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            PantrixText(text = "Açık hedef: ${DESTINATIONS.first { it.key == destination }.label}")
        }
    }
}

/**
 * `snackbars` verilen scaffold onları içeriğin üstünde ve içeriğe verdiği payın içinde gösterir: bar'ların arasında.
 * Aynı durumu içindeki her şeye `LocalPantrixSnackbars` ile verir; bir ekran snackbar göstermek için durumu
 * parametreyle almaz. Buradaki düğme scaffold'un içinde ayrı bir composable'dır ve durumu oradan okur.
 *
 * "Arşivle"ye bas: snackbar uygulamanın penceresinde değil, bu kutudaki scaffold'un içinde, alt bar'ın üstünde ortada
 * belirir. `snackbars` verilmeyen scaffold çevresindeki düzenin `LocalPantrixSnackbars`'ını korur: öteki örneklerdeki
 * kutular uygulamanınkini görür.
 */
@DemoExample(DemoComponent.Scaffold, "Snackbar'lar", uses = ["ScaffoldArchiveButton", "DESTINATIONS"])
@Composable
internal fun ScaffoldSnackbars() {
    val snackbars = rememberPantrixSnackbarState()
    PantrixScaffold(
        modifier = Modifier.height(320.dp).border(1.dp, PantrixTheme.colors.divider),
        topBar = { insets -> PantrixTopBar(title = "Gelen Kutusu", insets = insets) },
        bottomBar = { insets ->
            PantrixNavigationBar(
                items = DESTINATIONS,
                selected = "inbox",
                onSelect = {},
                insets = insets,
                tagKey = "scaffold_snackbars"
            )
        },
        snackbars = snackbars,
        windowInsets = WindowInsets(0)
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            ScaffoldArchiveButton()
        }
    }
}

/**
 * Bir pencerede `windowInsets` yazılmaz: scaffold durum ve gezinme çubuklarının ve ekran kesiğinin payını kendisi
 * okur. Bu kutunun sistem çubuğu olmadığı için iki pay elle verildi: üstte 28dp, altta 20dp; yerlerinde birer yazı
 * duruyor.
 *
 * Her bar, dokunduğu kenarın payını `insets` olarak alır. Üst bar ve alt bar onu kendi içine boşluk olarak koyar:
 * dolguları payın arkasına uzanır, başlık ve hedefler payın dışında kalır. İçeriğin payı da buna göre büyür: ortadaki
 * satırdaki değerler bar'ın yüksekliği ile pencere payının toplamıdır.
 */
@DemoExample(DemoComponent.Scaffold, "Pencerenin payları", uses = ["DESTINATIONS"])
@Composable
internal fun ScaffoldInsets() {
    val caption = PantrixTheme.typography.caption
    val quiet = PantrixTheme.colors.textSecondary
    Box(modifier = Modifier.height(320.dp).border(1.dp, PantrixTheme.colors.divider)) {
        PantrixScaffold(
            topBar = { insets -> PantrixTopBar(title = "Ayarlar", insets = insets) },
            bottomBar = { insets ->
                PantrixNavigationBar(
                    items = DESTINATIONS,
                    selected = "inbox",
                    onSelect = {},
                    insets = insets,
                    tagKey = "scaffold_insets"
                )
            },
            windowInsets = WindowInsets(top = 28.dp, bottom = 20.dp)
        ) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                val top = padding.calculateTopPadding().value.roundToInt()
                val bottom = padding.calculateBottomPadding().value.roundToInt()
                PantrixText(text = "Üst pay ${top}dp, alt pay ${bottom}dp")
            }
        }
        PantrixText(
            text = "durum çubuğunun yeri",
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp),
            style = caption,
            color = quiet
        )
        PantrixText(
            text = "gezinme çubuğunun yeri",
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp),
            style = caption,
            color = quiet
        )
    }
}

/**
 * `containerColor` scaffold'un zeminidir; varsayılanı temanın `background`'udur. Temanın zeminlerinde scaffold içerik
 * rengi vermez: her bileşen kendi varsayılanıyla çizilir. Üstteki scaffold bir rolün dolgusuyla boyandı ve içindeki
 * yazıya o dolguyla eşleşen rengi kendisi verdi.
 *
 * Alttakinin rengi temada yok, uygulamanın kendi moru: üstünde ne okunacağını tema bilemez, `contentColor` ile verilir.
 */
@DemoExample(DemoComponent.Scaffold, "Zemin ve içerik rengi")
@Composable
internal fun ScaffoldColors() {
    val own = ownColors()
    PantrixScaffold(
        modifier = Modifier.height(96.dp),
        containerColor = PantrixTheme.colors.primary.container,
        windowInsets = WindowInsets(0)
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            PantrixText(text = "Bir rolün dolgusu: içerik rengini scaffold verdi")
        }
    }
    PantrixScaffold(
        modifier = Modifier.height(96.dp),
        containerColor = own.color,
        contentColor = own.onColor,
        windowInsets = WindowInsets(0)
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            PantrixText(text = "Temada olmayan renk: contentColor verildi")
        }
    }
}

/** Aynı hedefler, scaffold'un söylediği yere uyan bileşenle: altta bir navigation bar, başlangıç kenarında bir ray. */
@Composable
private fun ScaffoldDestinations(
    placement: ScaffoldNavigationPlacement,
    insets: PaddingValues,
    selected: String,
    tagKey: String,
    onSelect: (String) -> Unit
) {
    when (placement) {
        ScaffoldNavigationPlacement.Bottom -> {
            PantrixNavigationBar(
                items = DESTINATIONS,
                selected = selected,
                onSelect = onSelect,
                insets = insets,
                tagKey = tagKey
            )
        }

        ScaffoldNavigationPlacement.Start -> {
            PantrixNavigationRail(
                items = DESTINATIONS,
                selected = selected,
                onSelect = onSelect,
                insets = insets,
                tagKey = tagKey
            )
        }
    }
}

/** Scaffold'un içindeki bir ekran: snackbar'ların durumunu parametreyle almaz, çevresindeki scaffold'unkini okur. */
@Composable
private fun ScaffoldArchiveButton() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    PantrixButton(
        text = "Arşivle",
        onClick = { scope.launch { snackbars?.show(message = "Konuşma arşivlendi", tagKey = "scaffold_archived") } },
        tagKey = "scaffold_archive"
    )
}

/** Üç hedef: bir navigation bar'ın ve bir rayın paylaştığı liste. */
private val DESTINATIONS = listOf(
    NavigationItem(key = "inbox", label = "Mesajlar", icon = PantrixIcons.Inbox),
    NavigationItem(key = "starred", label = "Yıldızlı", icon = PantrixIcons.Star),
    NavigationItem(key = "people", label = "Kişiler", icon = PantrixIcons.Person)
)

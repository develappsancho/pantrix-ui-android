package com.pantrixui.android.demo.samples

import android.content.res.Configuration
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.adaptive.LocalPantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.adaptive.isNarrow
import com.pantrixui.android.foundation.adaptive.isShort
import com.pantrixui.android.foundation.adaptive.responsive
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.math.roundToInt

/**
 * Örnek vaka: bir parçanın yalnızca bazı pencerelerde, Android sürümlerinde ya da girdilerde görünmesi. Göstermek ve
 * gizlemek için düz `if` yeter. Dikkat edilecek tek şey durumdur: `if`'in içindeki bir parça gizlenince kompozisyondan
 * çıkar ve hatırladıklarını bırakır.
 *
 * Üç ayrı soru vardır ve karıştırılmamalıdır: pencere ne kadar yer veriyor, cihaz hangi Android sürümünde, uygulama
 * neyle kullanılıyor. Pencereye bakan örneklerin kartında bir pencere seçicisi durur: "Dar", "Orta", "Kısa" ve
 * "Geniş" o örneğe sabit bir pencere verir, "Gerçek" uygulamanınkini; katlanmaya bakan örneklerde "Kitap" ve "Masa"
 * da. Telefonda geniş pencerenin, tablette dar pencerenin, katlanmayan bir cihazda katlanan birinin hâli böylece
 * pencereye dokunmadan görülür.
 *
 * - **Pencere ne kadar yer veriyor?** `window.isNarrow`, `window.isShort`, `window.widthClass >= ...`. Telefonda da,
 *   bölünmüş ekranda daralan bir tablet penceresinde de aynı cevabı verir: "mobil görünüm" çoğu zaman budur.
 * - **Cihaz hangi Android sürümünde?** `Build.VERSION.SDK_INT`. Pencerenin boyutuyla ilgisi yoktur: bildirim izni
 *   Android 13'ten itibaren sorulur, telefonda da tablette de.
 * - **Neyle kullanılıyor?** Android parmakla kullanılır; bir tablete takılan klavye ise kısayolları anlamlı kılar:
 *   `LocalConfiguration.current.hardKeyboardHidden`. Dokunma hedefini tema verir, `PantrixTheme.platform.minTouchTarget`.
 * - **Gizlemek yerine değiştirmek.** Aynı bileşen iki düzende de varsa gizlenip başka bir yerden çağrılmaz; ona
 *   verilen değer değişir. Koşula bağlı bir modifier `Modifier.thenIf` ile yazılır.
 * - **Gizlenenin durumu.** Aynı içerik iki ayrı yerden çağrılırsa Compose onu iki ayrı içerik sayar: pencere sınıf
 *   değiştirince biri gider, öteki sıfırdan başlar. Tek yerden çağrılır, değişen parametreyle verilir.
 * - **Taşımak.** İçeriğin içinde durduğu şey değişmek zorundaysa, dar pencerede alt alta ve genişte yan yana,
 *   `movableContentOf` onu hatırladıklarıyla birlikte taşır.
 * - **Kaydedilen durum.** Kalması gereken durum `rememberSaveable` ile tutulur: Android bir etkinliği yeniden
 *   kurduğunda `remember` ile hatırlanan gider, kaydedilen çağrıldığı yere göre geri gelir.
 * - **Bir parçaya kendi penceresi.** `LocalPantrixWindow` ekranın bir parçasına başka bir pencere verir: bir
 *   önizlemeyi ya da bir testi belli bir boyutta kurmanın yolu, kartlardaki pencere seçicisinin de yaptığı.
 */
@DemoPage(
    DemoComponent.AdaptiveVisibility,
    api = [
        "PantrixWindow.isNarrow",
        "PantrixWindow.isShort",
        "Modifier.thenIf",
        "LocalPantrixWindow",
        "PantrixWindow",
        "WindowWidthClass",
        "PantrixPlatform"
    ]
)
internal object AdaptiveVisibilityDemo

/**
 * Pencerenin verdiği yere göre gelen ve giden parçalar. `isNarrow` yalnızca dar pencerede, `!isNarrow` dar olmayan
 * her pencerede tutar. Sınıflar sıralıdır: `widthClass >= WindowWidthClass.Expanded` bir sınıftan itibaren,
 * `widthClass in Medium..Expanded` iki sınıf arasında tutar. `isShort` yalnızca kısa pencerede. Gizlenen parça
 * kompozisyonda yoktur: yer de tutmaz, okunmaz da.
 *
 * Dikey telefonda yalnızca "dar pencerede" satırı görünür; yatay çevrilince çoğu telefonda öteki dördü. 1200 dp'den
 * geniş bir tablet penceresinde "dar olmayan" ve "Expanded'dan itibaren" satırları kalır.
 *
 * Karttaki pencere seçicisi bu örneğe kendi penceresini verir: "Dar" 360 × 800, "Orta" 768 × 1024, "Kısa" 880 × 400,
 * "Geniş" 1280 × 800 dp'lik sabit bir pencere, "Gerçek" uygulamanınki. Altındaki satır örneğin o an hangi pencereye
 * baktığını söyler. "Orta" dik tutulan bir tablettir ve `Medium`'dur: "dar olmayan" ve "Medium ve Expanded'da"
 * satırları görünür. "Kısa" yatay tutulan bir telefondur, 880 dp ile `Expanded`'dır ve 400 dp ile kısadır: "dar
 * pencerede" dışındaki dört satır da görünür.
 */
@DemoExample(DemoComponent.AdaptiveVisibility, "Pencereye göre", windowed = true)
@Composable
internal fun AdaptiveVisibilityByWindow() {
    val window = PantrixTheme.window
    // Yalnızca dar pencerede: dikey telefon ve daraltılmış her pencere.
    if (window.isNarrow) {
        PantrixText(
            text = "Yalnızca dar pencerede: sayfanın altındaki 'Sepete ekle' bar'ı",
            tagKey = "narrow_only"
        )
    }
    // Dar olmayan her pencerede: yatay telefondan tablete.
    if (!window.isNarrow) {
        PantrixText(text = "Dar olmayan pencerede: eylem başlıktaki düğmedir", tagKey = "not_narrow")
    }
    // Belli bir sınıftan itibaren: sınıflar sıralıdır, karşılaştırılır.
    if (window.widthClass >= WindowWidthClass.Expanded) {
        PantrixText(text = "Expanded'dan itibaren: listenin yanındaki detay paneli", tagKey = "from_expanded")
    }
    // İki sınıf arasında: aralık.
    if (window.widthClass in WindowWidthClass.Medium..WindowWidthClass.Expanded) {
        PantrixText(text = "Yalnızca Medium ve Expanded'da: etiketli ray", tagKey = "medium_to_expanded")
    }
    // Yalnızca kısa pencerede: yatay tutulan telefon.
    if (window.isShort) {
        PantrixText(text = "Yalnızca kısa pencerede: küçültülmüş üst bar", tagKey = "short_only")
    }
}

/**
 * Android sürümüne göre gelen ve giden parçalar: `Build.VERSION.SDK_INT`. Pencerenin boyutuyla ilgisi yoktur: geniş
 * bir tablet de dar bir telefon da aynı sürümde olabilir. "Yeni Android'de görünsün" derken sürüm sorulur, pencere
 * değil.
 *
 * Android 13 ve üstünde bildirim izni uygulamanın kendisi tarafından sorulur: o satır yalnızca orada görünür. Altındaki
 * satır cihazın sürümünü yazar.
 */
@DemoExample(DemoComponent.AdaptiveVisibility, "Android sürümüne göre")
@Composable
internal fun AdaptiveVisibilityByVersion() {
    val sdk = Build.VERSION.SDK_INT
    if (sdk >= Build.VERSION_CODES.TIRAMISU) {
        PantrixText(text = "Android 13 ve üstünde: 'Bildirimlere izin ver' satırı", tagKey = "from_android_13")
    } else {
        PantrixText(text = "Android 13'ten önce: bildirimler izinsiz gelir", tagKey = "before_android_13")
    }
    PantrixText(
        text = "Bu cihaz: Android ${Build.VERSION.RELEASE} (API $sdk)",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary,
        tagKey = "version"
    )
}

/**
 * Bağlı bir klavyeye göre gelen ve giden parçalar: `LocalConfiguration.current.hardKeyboardHidden`. Android parmakla
 * kullanılır; bir tablete ya da katlanan bir telefona takılan klavye ise klavye kısayollarını anlamlı kılar. Klavye
 * takılınca ya da çıkarılınca sistem etkinliği yeniden kurar ve cevap değişir.
 *
 * Klavye bağlıyken kısayollar ipucu, değilken çekerek yenileme ipucu görünür. Dokunma hedefi bundan etkilenmez: tema
 * onu Android'in 48 dp'sinde tutar, bileşenler onu temadan kendileri alır; burada yalnızca gösterilir.
 */
@DemoExample(DemoComponent.AdaptiveVisibility, "Klavyeye göre")
@Composable
internal fun AdaptiveVisibilityByKeyboard() {
    val keyboard = LocalConfiguration.current.hardKeyboardHidden == Configuration.HARDKEYBOARDHIDDEN_NO
    if (keyboard) {
        PantrixText(text = "Klavye bağlıyken: klavye kısayolları ipucu", tagKey = "keyboard_only")
    }
    if (!keyboard) {
        PantrixText(text = "Klavye yokken: çekerek yenile ipucu", tagKey = "touch_only")
    }
    PantrixText(
        text = "Bağlı klavye: ${if (keyboard) "evet" else "hayır"} · " +
            "dokunma hedefi: ${PantrixTheme.platform.minTouchTarget.value.roundToInt()} dp",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary,
        tagKey = "input"
    )
}

/**
 * Gizlenmeyen ama pencereye göre değişen tek bir bileşen: düğme dar pencerede satırı doldurur, genişte kendi
 * genişliğindedir. Bileşen aynı çağrıdır; değişen yalnızca ona verilen değerdir. `Modifier.thenIf`, koşul tutunca
 * bloğu zincire ekler.
 *
 * Karttaki pencere seçicisinden "Dar" ve "Geniş"i dene ya da telefonu çevir: düğme yerinde kalır, genişliği değişir.
 */
@DemoExample(DemoComponent.AdaptiveVisibility, "Aynı bileşen, değişen değer", windowed = true)
@Composable
internal fun AdaptiveVisibilitySameComponent() {
    val window = PantrixTheme.window
    PantrixButton(
        text = "Devam et",
        onClick = {},
        modifier = Modifier.thenIf(window.isNarrow) { fillMaxWidth() },
        tagKey = "continue"
    )
}

/**
 * İki sayaç, aynı iş, iki yazım. İlki dar ve geniş pencere için iki ayrı yerden çağrılır: Compose bunları iki ayrı
 * sayaç sayar, pencere sınıf değiştirince biri gider, öteki sıfırdan başlar. İkincisi tek bir yerden çağrılır ve
 * yalnızca etiketi değişir: sayısı durur.
 *
 * İkisini de artır, sonra karttaki pencere seçicisinden "Dar" ile "Geniş" arasında geç: iki yerden çağrılan sıfırlanır,
 * öteki kalır. Bir ek için, bir ipucu ya da bir afiş gibi, bu sorun değildir; iki düzende de olan içerik tek yerden
 * çağrılır.
 *
 * Sayaç sayısını `rememberSaveable` ile hatırlar: Android bir etkinliği yeniden kurduğunda düz `remember` ile
 * hatırlanan, nereden çağrıldığına bakılmadan gider. Kaydedilen değer de çağrıldığı yere göre geri gelir: tek yerden
 * çağrılan sayaç sayısını hep bulur. İki yerden çağrılan, etkinlik yeniden kurulduğunda pencere dar ise dar, geniş
 * ise geniş kaldıysa bulur: aynı dal kurulur. Dardan genişe ya da genişten dara geçtiyse, dönen bir telefonda olduğu
 * gibi, bulamaz.
 */
@DemoExample(DemoComponent.AdaptiveVisibility, "Gizlenince durum ne olur", uses = ["Counter"], windowed = true)
@Composable
internal fun AdaptiveVisibilityState() {
    val window = PantrixTheme.window
    // Sayaçlar yan yana sığmazsa alt satıra geçer: etiketleri pencereye göre uzar.
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        // YANLIŞ: aynı içerik iki ayrı yerden. Sınıf değişince sayı sıfırlanır.
        if (window.isNarrow) {
            Counter(label = "İki yerden (dar)", tagKey = "two_sites")
        } else {
            Counter(label = "İki yerden (geniş)", tagKey = "two_sites")
        }
        // DOĞRU: tek yerden; değişen etiket parametredir. Sayı korunur.
        Counter(label = if (window.isNarrow) "Tek yerden (dar)" else "Tek yerden (geniş)", tagKey = "one_site")
    }
}

/**
 * Aynı içerik, başka bir dizilimde: dar pencerede alt alta, genişte yan yana. `Column` ile `Row` iki ayrı çağrı
 * yeridir: içerik birinden ötekine düz bir çağrıyla geçseydi hatırladıklarını bırakırdı. `movableContentOf` içeriği
 * taşır: aynı kompozisyon yeni yerine gider, sayaçlar sayılarını korur. Tek bir çağrı yeri yetmediğinde, yani
 * içeriğin içinde durduğu şey değişmek zorunda olduğunda kullanılır.
 *
 * Sayaçları artır, sonra karttaki pencere seçicisinden "Dar" ile "Geniş" arasında geç: dizilim değişir, sayılar kalır.
 */
@DemoExample(DemoComponent.AdaptiveVisibility, "Aynı içerik, başka dizilim", uses = ["Counter"], windowed = true)
@Composable
internal fun AdaptiveVisibilityMovedContent() {
    val window = PantrixTheme.window
    val spacing = PantrixTheme.spacing
    // Bir kez kurulur ve hatırlanır; çağrıldığı yer değişince içerik oraya taşınır.
    val counters = remember {
        movableContentOf {
            Counter(label = "Taşınan A", tagKey = "moved_a")
            Counter(label = "Taşınan B", tagKey = "moved_b")
        }
    }
    if (window.isNarrow) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) { counters() }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.md)) { counters() }
    }
}

/**
 * Kartlardaki pencere seçicisinin yaptığı, en yalın hâliyle: `LocalPantrixWindow` ekranın bir parçasına başka bir
 * pencere verir. İçindeki her `PantrixTheme.window` ve `responsive(...)` o pencereye sorar. Sabit pencere
 * `PantrixWindow(size, breakpoints)` ile kurulur ve gerçeğinin sınırlarıyla sınıflanır: ürün temaya kendi sınırlarını
 * verdiyse o da onlara uyar.
 *
 * İlk satır örneğin gördüğü pencereyi yazar: uygulamanınkini, ya da karttaki seçici bir pencere verdiyse onu. Altındaki
 * iki parçaya birer sabit pencere verildi: biri hep dar, öteki hep geniş düzeni seçer, çevrelerindeki pencere ne
 * olursa olsun. Karttaki pencere seçicisinde "Dar" ve "Geniş"i dene: ilk satır değişir, altındaki ikisi değişmez.
 * Aynı teknik bir önizlemeyi ya da bir testi belli bir boyutta kurmak için de kullanılır. Android'in sürümü ve bağlı
 * klavye bundan etkilenmez.
 */
@DemoExample(DemoComponent.AdaptiveVisibility, "Bir parçaya kendi penceresi", windowed = true)
@Composable
internal fun AdaptiveVisibilityOwnWindow() {
    val real = PantrixTheme.window
    // Sabit iki pencere, gerçeğinin sınırlarıyla sınıflanır.
    val narrow = remember(real) { PantrixWindow(DpSize(360.dp, 800.dp), breakpoints = real.breakpoints) }
    val wide = remember(real) { PantrixWindow(DpSize(1280.dp, 800.dp), breakpoints = real.breakpoints) }
    PantrixText(text = "Örneğin gördüğü pencere: ${real.widthClass.name}", tagKey = "theme_window")
    CompositionLocalProvider(LocalPantrixWindow provides narrow) {
        PantrixText(
            text = "360 × 800 dp verilen parça: ${PantrixTheme.window.widthClass.name}, " +
                responsive(compact = "dar düzen", expanded = "geniş düzen"),
            tagKey = "narrow_part"
        )
    }
    CompositionLocalProvider(LocalPantrixWindow provides wide) {
        PantrixText(
            text = "1280 × 800 dp verilen parça: ${PantrixTheme.window.widthClass.name}, " +
                responsive(compact = "dar düzen", expanded = "geniş düzen"),
            tagKey = "wide_part"
        )
    }
}

/**
 * Basıldıkça artan bir sayaç. Sayısını kendi hatırlar: çağrıldığı yer değişirse sıfırdan başlar.
 *
 * `rememberSaveable` ile hatırlar, çünkü Android bir etkinliği yeniden kurduğunda (tema ya da dil değişince;
 * pencere değişimlerini üstlenmeyen bir uygulamada ekran dönünce ve cihaz katlanınca da) düz `remember` ile
 * hatırlanan her şey, nereden çağrıldığına bakılmadan gider. Kaydedilen değer de çağrıldığı yere göre geri gelir: tek
 * yerden çağrılan sayaç sayısını hep bulur. İki yerden çağrılan, yeniden kurulan etkinlikte aynı dal kurulursa
 * bulur; öteki dal kurulursa bulamaz.
 */
@Composable
private fun Counter(
    label: String,
    tagKey: String
) {
    var count by rememberSaveable { mutableIntStateOf(0) }
    PantrixButton(
        text = "$label: $count",
        onClick = { count++ },
        variant = ButtonVariant.Outline,
        tagKey = tagKey
    )
}

package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.data.jsonview.JsonViewColors
import com.pantrixui.android.components.data.jsonview.JsonViewStyle
import com.pantrixui.android.components.data.jsonview.PantrixJsonView
import com.pantrixui.android.components.data.jsonview.jsonViewPaths
import com.pantrixui.android.components.data.jsonview.jsonViewSearchPaths
import com.pantrixui.android.components.data.jsonview.rememberJsonViewState
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Okunmak için dizilmiş bir JSON metni: her satırda bir değer, her düzey kendisini tutandan içeride, her tür değer
 * kendi renginde. Nesneler ve diziler ilk satırlarının arkasına katlanır. Bir sunucunun yanıtı, bir ayar belgesi, uzun
 * bir dışa aktarım böyle okunur.
 *
 * Açık bir belgenin gösterdiği belgenin kendisidir: adlar ve metin değerleri tırnaklarıyla, parantezler ve virgüller
 * yerinde, bir biçimlendiricinin yazdığı gibi. Bir sayı metinde yazıldığı gibi, son basamağına kadar gösterilir.
 * Katlanmış bir nesne ya da dizi tek satırdır: parantezlerinin arasında bir üç nokta, ardından içinde kaç şey olduğu.
 *
 * Neyin açık olduğunu görünüm kendisi tutar: başta `expandedDepth`'in söylediği kadarı açıktır, sonra okuyucunun
 * katladığı ve açtığı öyle kalır, altındaki metin değişse de. Belgeyi kendi düğmesiyle açan ya da neyin açık olduğunu
 * bir yerde saklayan ekran bu durumu kendisi tutar: `expanded` alan biçimle.
 *
 * - **Katlama.** Katlanan satır bir düğmedir ve başında bir ok durur: satır açıkken aşağıyı, katlanmışken ileriyi
 *   gösterir. Basmak, Enter ve boşluk satırı katlar ve açar; satırların seçildiği görünümde basmak ve Enter seçer.
 * - **Kılavuz çizgileri.** Açık her nesneden ve diziden, okunun altından, içindekilerin sonuna kadar ince bir çizgi
 *   iner: girintinin dar olduğu yerde bir düzeyi ötekinden ayırır. Kalınlığı `JsonViewStyle.guideWidth`, rengi
 *   `JsonViewColors.guide`'dır; kalınlık sıfır verilirse çizilmez.
 * - **Klavye.** Belge Tab için tek bir duraktır: odak en son durduğu satıra gelir ve oradan oklarla gezilir. Aşağı ve
 *   yukarı oklar bir değerin başladığı satırları sırayla gezer, Home ve End ilk ve son satıra gider. Sağ ok katlanmış
 *   satırı açar, açık satırda içindeki ilk şeye girer; sol ok açık satırı katlar, başka her satırda o satırı tutan
 *   değeri açan satıra çıkar. Kopyalama düğmesi Tab'ın bir sonraki durağıdır.
 * - **İlk açılış.** `expandedDepth` başta kaç düzeyin açık olduğunu söyler: `1` metnin kendi değerini açar ve
 *   içindekileri katlanmış bırakır, `2` onları da açar. Verilmezse her düzey açıktır. Başka bir derinlik vermek
 *   görünümü oradan yeniden başlatır.
 * - **Ekranın durumu.** `expanded` alan biçimde açık nesnelerin ve dizilerin yolları ekranın durumudur: bir satıra
 *   basılınca açık olması gereken yeni küme `onExpandedChange` ile bildirilir, görünüm kendiliğinden bir şey
 *   değiştirmez.
 * - **Yollar.** Bir yol bir JSON Pointer'dır (RFC 6901): metnin kendi değeri boş metindir, `user` üyesi `/user`, onun
 *   `tags`'inin ilki `/user/tags/0`. `jsonViewPaths` bir belgeyi istenen derinliğe kadar açan yolları verir.
 * - **Seçim.** `onSelect` verilen görünümde bir değerin başladığı satır seçilir, ağacın satırı gibi: satıra basmak onu
 *   seçer, katlanan satırın başındaki oka ya da biraz ötesine basmak katlar ve açar. Enter odaktaki satırı seçer,
 *   boşluk katlar; oklar seçimsiz görünümdeki gibi gezer ve katlar. `selectedPath`'in satırı baştan sona dolgusuyla,
 *   üstünde okunan tek renkle çizilir, ekran okuyucuya seçili olduğu söylenir ve odak belgeye henüz gelmemişse Tab ona
 *   gelir. Görünüm kendiliğinden bir şey seçmez: seçilen yol `onSelect` ile bildirilir. Dolgu
 *   `JsonViewColors.selectedContainer`, yazı `selectedContent`'tir.
 * - **Bir satıra kaydırma.** `rememberJsonViewState` görünümün durumudur: `scrollToPath(path)` bir değerin satırını en
 *   kısa yoldan ekrana getirir; yukarıdaki satır görünümün üstüne, aşağıdaki altına gelir, ekrandaki yerinde kalır.
 *   Katlanmış bir değerin içindeki satırın yolunu önce açar: neyin açık olduğunu kendisi tutan görünüm kendisi açar,
 *   `expanded` alan görünüm yolu `onExpandedChange` ile ister. Başka biçimlerin ya da uygulamanın kendi kurduğu
 *   düğümlerin ağacı `PantrixLazyTreeView`'indir.
 * - **Arama.** `search` aradığını adlarda ve değerlerde, büyük küçük harfe bakmadan işaretler; içinde aranandan bir
 *   şey olan katlanmış bir değer bütünüyle işaretlenir. Görünüm, kaydığı yerde, bulduklarının ilkini ekrana getirir.
 *   Neyin açık olduğunu kendisi tutan görünüm, içinde aranandan bir şey olan değerleri de açar; okuyucunun katladığı
 *   katlı kalır. `expanded` alan biçimde açmak ekranın işidir: açılacak yolları `jsonViewSearchPaths` verir. İşaretin
 *   dolgusu `JsonViewColors.match`'tir.
 * - **Satır numaraları.** `lineNumbers` her satırın başına numarasını yazar: belge bütünüyle açıkken taşıdığı
 *   numarayı. Katlanmış bir değer açıldığı satırın numarasını korur ve ardındaki satır, katlanan satırların biteceği
 *   yerden sürer. Numaralar seçilmez ve ekran okuyucuya okunmaz.
 * - **Genişlik.** Görünüm kendisine verilen genişliği doldurur; sığmayan satır kendi altında sürer. Bir satır, ne kadar
 *   derinde olursa olsun, görünümün genişliğinin yarısından fazla içeri girmez.
 * - **Bölünmeyen satırlar.** `softWrap = false` her değeri tek satırda tutar: görünüm genişliğini korur ve belge yana
 *   kayar. Bölünmeyen bir satır yarı genişlikte tutulmaz, girintisinin tamamı kadar içeridedir.
 * - **Yükseklik.** Yükseklik verilen görünümde belge o yüksekliğin içinde kayar ve yalnızca ekrandaki satırlar kurulur:
 *   binlerce satırlık bir belge böyle gösterilir. Yükseklik verilmeyen görünüm, kayan bir sayfada, belgenin tamamı
 *   açıkken 300 satırı geçmiyorsa gösterdiği satırlar kadar yüksektir; daha uzun bir belgede pencereden yüksek olmaz
 *   ve onun içinde kayar.
 * - **Kaydırma çubukları.** Kaydığı yerde görünümün kendi kaydırma çubuğu vardır: yan kenarında, yana kayan belgede
 *   alt kenarında da. Çubuk belgenin ne kadarının ekranda olduğunu ve neresinde durulduğunu gösterir. Parmağın altında
 *   yalnızca belge kayarken görünür; bir fare bağlıyken kayacak bir şey oldukça durur ve fareyle sürüklenir.
 * - **Kopyalama ve seçme.** Görünümün sağ üst köşesindeki düğme belgenin tamamını, açık bir görünümün yazdığı gibi
 *   kopyalar: her satırda bir değer, her düzeyde iki boşluk, ekranda ne katlanmış olursa olsun. Kopyalayınca iki
 *   saniye bir onay işareti gösterir ve bunu ekran okuyucuya da söyler; `onCopy` belgenin panoya ulaşıp ulaşmadığını
 *   bildirir. Ekrandaki satırlar da seçilir, uzun basarak ya da fareyle sürükleyerek, ve sistemin kendi yoluyla
 *   kopyalanır: böyle kopyalanan, satırların gösterdiğidir. `copyable = false` düğmeyi kaldırır, `selectable = false`
 *   seçmeyi kapatır.
 * - **Yazı yönü.** Belge her dilde soldan sağa yazılır, kod gibi.
 * - **JSON olmayan metin.** Olduğu gibi gösterilir; üstündeki satır okumanın nerede durduğunu, satır ve sütunla,
 *   temanın dilinde söyler.
 * - **Renk.** Temanın kendi zeminlerinde her tür değerin, temanın rollerinden, kendi rengi vardır: bir sayı,
 *   rakamlardan oluşan bir metin değerinden tırnaklarına bakılmadan ayırt edilir. Temanın bir rol renginin üstünde
 *   belgenin tamamı orada okunan tek renkle yazılır. `JsonViewColors` ile verilen renk kullanılır, verilmeyen
 *   temanınki kalır.
 * - **Satırlar.** Bir satırın yazısının üstünde ve altında 4dp vardır ve satır temanın kod yazısıyla 28dp olur: bir
 *   parmağın basacağı kadar. Bir düzey 12dp içeridedir. Köşeler kartınkilerdir.
 * - **Ekran okuyucu.** Katlanan satırda basışın ne yapacağı sunulur ve satırın açık olup olmadığı söylenir. Satır
 *   adını, katlanmışsa içinde kaç şey olduğunu ve kaçıncı düzeyde olduğunu söyler, son ikisini temanın sözleriyle:
 *   "items, Öğe sayısı: 2, Düzey 2". Metnin kendi değerinin adı yoktur: açıkken yalnızca "Düzey 1" der. Öteki satırlar
 *   yazıldıkları gibi okunur; açık bir değeri kapatan satır okunmaz.
 * - **Otomasyon.** `tagKey` ile görünüm `JsonView_<tagKey>`, bir satırı `JsonView_<tagKey>.Row_<path>` olur: yol
 *   yazıldığı gibidir (`Row_/user/tags/0`), metnin kendi değeri `Row_root`'tur. Açık bir değeri kapatan satır
 *   `JsonView_<tagKey>.End_<path>`, JSON olmayan metnin üstündeki satır `JsonView_<tagKey>.Note_fault`, kopyalama
 *   düğmesi `JsonView_<tagKey>.Button_copy` olur. Bir basış, satırın düzeyiyle, `expand` ya da `collapse` olarak; bir
 *   seçim, satırın düzeyiyle, `select` olarak; bir kopyalama, panoya ulaşıp ulaşmadığıyla, `copy` olarak bildirilir.
 *   Belgeden hiçbir şey bildirilmez.
 */
@DemoPage(
    DemoComponent.JsonView,
    api = [
        "PantrixJsonView",
        "jsonViewPaths",
        "jsonViewSearchPaths",
        "JsonViewState",
        "rememberJsonViewState",
        "JsonViewStyle",
        "JsonViewColors"
    ]
)
internal object JsonViewDemo

/**
 * En yalın hâli: bir JSON metni, bir de otomasyon anahtarı. Görünüm metni okunacak biçimde dizer: her satırda bir
 * değer, her düzey kendisini tutandan içeride. Adlar ve metin değerleri tırnaklarıyla, parantezler ve virgüller
 * yerinde durur: açık bir belgenin gösterdiği belgenin kendisidir. Sayılar metinde yazıldığı gibidir, `249.90` son
 * sıfırını korur.
 *
 * Her tür değer kendi rengindedir: metin değerleri, sayılar, `true`, `false` ve `null`. Nesnelerin ve dizilerin ilk
 * satırı bir düğmedir: `"items"` satırına bas, dizi tek satıra katlanır ve içinde kaç şey olduğunu yazar. Yeniden bas,
 * açılır.
 */
@DemoExample(DemoComponent.JsonView, "Bir yanıt")
@Composable
internal fun JsonViewResponse() {
    PantrixJsonView(json = RESPONSE, tagKey = "response")
}

/**
 * `expandedDepth` belgenin başta kaç düzeyinin açık olduğunu söyler. `1` metnin kendi değerini açar ve içindeki her
 * şeyi katlanmış bırakır; `2` onları da açar; verilmezse her düzey açıktır.
 *
 * Neyin açık olduğunu görünüm kendisi tutar: bir satıra basıp katladığın ya da açtığın öyle kalır. Başka bir derinlik
 * verilince görünüm oradan yeniden başlar: `"customer"` satırına bas, sonra başka bir derinlik seç.
 */
@DemoExample(DemoComponent.JsonView, "İlk açılışta ne kadarı açık")
@Composable
internal fun JsonViewDepth() {
    var depth by rememberSaveable { mutableIntStateOf(1) }
    PantrixSegmentButton(
        options = DEPTHS,
        selected = depth,
        onSelect = { depth = it },
        fullWidth = false,
        tagKey = "depth"
    )
    PantrixJsonView(json = RESPONSE, expandedDepth = depth, tagKey = "by_depth")
}

/**
 * Birkaç yüz satırlık bir belge, 280dp yüksekliğinde bir yerde. Yükseklik görünümün `modifier`'ına verildi: belge o
 * yüksekliğin içinde kayar ve yalnızca ekrandaki satırlar kurulur. Binlerce satırlık bir belge de böyle gösterilir.
 *
 * Yükseklik verilmeseydi görünüm, bu sayfa gibi kayan bir sayfada, 300 satırı geçen bu belgeyle pencerenin
 * yüksekliğini alır ve onun içinde kayardı. 300 satırı geçmeyen bir belgeyle bütün satırları kadar yüksek olurdu:
 * yüksekliği verilmeyen öteki örneklerde öyledir. Metin yalnızca değiştiğinde yeniden okunur; burada bir kez kurulur
 * ve `remember` ile tutulur.
 */
@DemoExample(DemoComponent.JsonView, "Yüksekliği verilen uzun bir belge")
@Composable
internal fun JsonViewLongDocument() {
    val readings = remember { sensorReadings(count = 60) }
    PantrixJsonView(json = readings, modifier = Modifier.height(280.dp), tagKey = "readings")
}

/**
 * `search` aradığını adlarda ve değerlerde bulur, büyük küçük harfe bakmadan, ve üç şey yapar: bulduğunu işaretler,
 * onu tutan değerleri açar ve görünümün kaydığı yerde bulduklarının ilkini ekrana getirir.
 *
 * Belge kırk sekiz siparişlik bir dizidir, 240dp yüksekliğinde bir yerde, ve yalnızca ilk düzeyi açıktır: her sipariş
 * tek satıra katlanmış durur. Alana `returned` yaz: iade edilen dört sipariş açılır, sözcük dördünde de işaretlenir ve
 * görünüm ilkine, on ikinci siparişe kayar. Alanı boşalt: işaretler kalkar ve aramanın açtığı siparişler yeniden
 * katlanır.
 */
@DemoExample(DemoComponent.JsonView, "Arama")
@Composable
internal fun JsonViewSearch() {
    val query = rememberTextFieldState()
    val orders = remember { orderExport(count = 48) }
    PantrixTextField(
        state = query,
        modifier = Modifier.fillMaxWidth(),
        placeholder = "Siparişlerde ara",
        showClearButton = true,
        contentDescription = "Siparişlerde ara",
        tagKey = "order_search"
    )
    PantrixJsonView(
        json = orders,
        modifier = Modifier.height(240.dp),
        expandedDepth = 1,
        search = query.text.toString(),
        tagKey = "orders"
    )
}

/**
 * `lineNumbers` her satırın başına numarasını yazar: belge bütünüyle açıkken taşıdığı numarayı. `"request"` satırına
 * bas: katlanan değer açıldığı satırın numarasını, 4'ü, korur ve ardındaki satır 9'dan sürer.
 *
 * `"signature"` değeri karta sığmayacak kadar uzundur. Başta satır kendi altında sürer ve tek bir numara taşır.
 * Anahtarı kapat: `softWrap = false` her değeri tek satırda tutar, görünüm genişliğini korur ve belge yana kayar.
 */
@DemoExample(DemoComponent.JsonView, "Satır numaraları ve bölünmeyen satırlar")
@Composable
internal fun JsonViewLineNumbers() {
    var wraps by rememberSaveable { mutableStateOf(true) }
    PantrixSwitchButton(
        checked = wraps,
        onCheckedChange = { wraps = it },
        label = "Uzun satır kendi altında sürsün",
        tagKey = "soft_wrap"
    )
    PantrixJsonView(json = WEBHOOK, softWrap = wraps, lineNumbers = true, tagKey = "webhook")
}

/**
 * Görünümün sağ üst köşesindeki düğme belgenin tamamını kopyalar: ekranda katlanmış olanı da, açık bir görünümün
 * yazdığı gibi, her satırda bir değer ve her düzeyde iki boşlukla. Kopyalayınca düğme iki saniye bir onay işareti
 * gösterir.
 *
 * `onCopy` belgenin panoya ulaşıp ulaşmadığını bildirir: burada kartın "Son olay" satırına yazılır. Bunu kullanıcısına
 * söyleyen bir ekran, sistemin kopyalananı kendisi gösterdiği yerde, Android 13 ve üstünde, yalnızca kopyalanamadığında
 * söyler: orada `rememberPantrixClipboard().traits.announcedBySystem` true'dur.
 *
 * Üstteki görünümde ekrandaki satırlar da seçilir, uzun basarak ya da fareyle sürükleyerek, ve sistemin kendi yoluyla
 * kopyalanır. Alttaki görünüm aynı belgedir: `copyable = false` düğmeyi kaldırır, `selectable = false` seçmeyi kapatır.
 */
@DemoExample(DemoComponent.JsonView, "Kopyalama ve seçme")
@Composable
internal fun JsonViewCopy() {
    val report = LocalExampleEvents.current
    PantrixJsonView(
        json = SETTINGS,
        expandedDepth = 1,
        onCopy = { copied -> report(if (copied) "Belge panoya kopyalandı" else "Belge panoya kopyalanamadı") },
        tagKey = "copyable"
    )
    PantrixJsonView(
        json = SETTINGS,
        expandedDepth = 1,
        selectable = false,
        copyable = false,
        tagKey = "not_copyable"
    )
}

/**
 * `expanded` alan biçimde neyin açık olduğunu ekran tutar, bir accordion'ın bölümlerinde olduğu gibi: görünüme açık
 * nesnelerin ve dizilerin yolları verilir, bir satıra basılınca açık olması gereken yeni küme `onExpandedChange` ile
 * bildirilir. Görünüm kendiliğinden hiçbir şeyi değiştirmez.
 *
 * Durum `jsonViewPaths(json, depth = 1)` ile kuruldu: yalnızca metnin kendi değeri açık. "Hepsini aç" belgenin bütün
 * yollarını koyar, "Hepsini kapat" kümeyi boşaltır: açık hiçbir şey kalmaz ve belge tek satıra iner. Her değişiklik,
 * kaç yolun açık olduğuyla birlikte, kartın "Son olay" satırına yazılır.
 *
 * Bir yol bir JSON Pointer'dır: metnin kendi değeri boş metin, `notifications` üyesi `/notifications`, `shortcuts`'un
 * ilki `/shortcuts/0`.
 */
@DemoExample(DemoComponent.JsonView, "Ekranın kendi düğmeleriyle")
@Composable
internal fun JsonViewControlled() {
    val report = LocalExampleEvents.current
    var open by rememberSaveable { mutableStateOf(jsonViewPaths(SETTINGS, depth = 1)) }
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixButton(
            text = "Hepsini aç",
            onClick = {
                open = jsonViewPaths(SETTINGS)
                report("Hepsi açıldı, açık yol: ${open.size}")
            },
            variant = ButtonVariant.Outline,
            size = ButtonSize.Small,
            tagKey = "json_open_all"
        )
        PantrixButton(
            text = "Hepsini kapat",
            onClick = {
                open = emptySet()
                report("Hepsi kapatıldı, açık yol: ${open.size}")
            },
            variant = ButtonVariant.Text,
            size = ButtonSize.Small,
            tagKey = "json_close_all"
        )
    }
    PantrixJsonView(
        json = SETTINGS,
        expanded = open,
        onExpandedChange = { paths ->
            open = paths
            report("Satıra basıldı, açık yol: ${paths.size}")
        },
        tagKey = "settings"
    )
}

/**
 * `expanded` alan biçimde arama yalnızca işaretler; bulduğunu açmak ekranın işidir. `jsonViewSearchPaths` içinde
 * aranandan bir şey olan değerlerin yollarını verir ve ekran onları kendi kümesine ekler.
 *
 * Alana `ctrl` yaz: `shortcuts` dizisi ve içindeki iki nesne açılır, `Ctrl` ikisinde de işaretlenir. Arama sürerken bu
 * satırlar katlanmaz: aramanın yolları kümeye her seferinde yeniden eklenir. Alanı boşalt: açık olan yine yalnızca
 * ekranın kümesidir.
 */
@DemoExample(DemoComponent.JsonView, "Arama, ekranın kendi durumuyla")
@Composable
internal fun JsonViewSearchControlled() {
    val query = rememberTextFieldState()
    var open by rememberSaveable { mutableStateOf(jsonViewPaths(SETTINGS, depth = 1)) }
    // Yalnızca aramanın açtıkları: basılan satır kümeye girer, bunlar girmez.
    val found = jsonViewSearchPaths(SETTINGS, query.text.toString()) - open
    PantrixTextField(
        state = query,
        modifier = Modifier.fillMaxWidth(),
        placeholder = "Ayarlarda ara",
        showClearButton = true,
        contentDescription = "Ayarlarda ara",
        tagKey = "settings_search"
    )
    PantrixJsonView(
        json = SETTINGS,
        expanded = open + found,
        onExpandedChange = { open = it - found },
        search = query.text.toString(),
        tagKey = "searched_settings"
    )
}

/**
 * Seçilen satır ve ona kaydırma: bir görünüm bir metnin yanında böyle yürür. Metnin imlecinin durduğu değer görünümün
 * seçili satırıdır, görünümde seçilen satır da imlecin gideceği yer. Burada metnin yerini iki düğme tutar.
 *
 * Belge kırk siparişlik bir dizidir, 240dp yüksekliğinde bir yerde, ve yalnızca ilk düzeyi açıktır. `/36/status`'a
 * bas: otuz yedinci sipariş açılır, görünüm en kısa yoldan onun `status` satırına kayar ve satır seçili olarak,
 * baştan sona dolgusuyla çizilir. `/7/total`'a bas: yukarıdaki satır görünümün üstüne gelir. Bir satıra basmak onu
 * seçer, satırın başındaki ok katlar ve açar; seçilen yol kartın "Son olay" satırına yazılır.
 */
@DemoExample(DemoComponent.JsonView, "Seçilen satır ve ona kaydırma")
@Composable
internal fun JsonViewSelection() {
    val report = LocalExampleEvents.current
    val orders = remember { orderExport(count = 40) }
    var path by rememberSaveable { mutableStateOf<String?>(null) }
    val view = rememberJsonViewState()
    LaunchedEffect(path) { path?.let { view.scrollToPath(it) } }
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixButton(
            text = "/36/status",
            onClick = { path = "/36/status" },
            variant = ButtonVariant.Outline,
            size = ButtonSize.Small,
            tagKey = "json_go_status"
        )
        PantrixButton(
            text = "/7/total",
            onClick = { path = "/7/total" },
            variant = ButtonVariant.Outline,
            size = ButtonSize.Small,
            tagKey = "json_go_total"
        )
    }
    PantrixJsonView(
        json = orders,
        modifier = Modifier.height(240.dp),
        expandedDepth = 1,
        selectedPath = path,
        onSelect = { selected ->
            path = selected
            report("Seçilen yol: ${selected.ifEmpty { "kök" }}")
        },
        state = view,
        tagKey = "selected_orders"
    )
}

/**
 * Son üyesinden sonra bir virgül kalmış bir metin: JSON değildir. Görünüm okuyamadığı metni saklamaz, olduğu gibi,
 * satır satır gösterir. Üstündeki satır, temanın dilinde, okumanın nerede durduğunu söyler: satır ve sütun, ikisi de
 * birden sayılır.
 *
 * Burada okuma dördüncü satırın ilk karakterinde durur: virgülden sonra bir ad beklenirken kapanış parantezi gelir.
 */
@DemoExample(DemoComponent.JsonView, "JSON olmayan bir metin")
@Composable
internal fun JsonViewNotJson() {
    PantrixJsonView(json = NOT_JSON, tagKey = "not_json")
}

/**
 * Görünümün kendi dolgusu ve kenarı vardır: dolgu temanın `surface`'ı, kenar temanın `divider`'ıdır. İkisi de olan bir
 * kartın içinde `colors` ikisini de saydam verir. Verilen renk kullanılır, verilmeyen temanınki kalır: adlar temanın
 * `textPrimary`'si, parantezler ve virgüller `textSecondary`'sidir; metin değerleri `success`, sayılar `warning`,
 * `true`, `false` ve `null` ise `primary` rolünün rengindedir.
 *
 * `style` görünümün geometrisini değiştirir; yalnızca verilen alanlar değişir. Burada satırlar kartın iç boşluğunun
 * bittiği yerden başlasın diye `horizontalPadding` sıfır verildi, her düzey de 24dp içeride: `indent`.
 */
@DemoExample(DemoComponent.JsonView, "Bir kartın içinde, kendi renkleriyle")
@Composable
internal fun JsonViewInACard() {
    PantrixCard(modifier = Modifier.fillMaxWidth(), variant = CardVariant.Outlined) {
        PantrixText(text = "Son sipariş", style = PantrixTheme.typography.title)
        PantrixJsonView(
            json = RESPONSE,
            style = JsonViewStyle(horizontalPadding = 0.dp, indent = 24.dp),
            colors = JsonViewColors(container = Color.Transparent, border = Color.Transparent),
            tagKey = "in_a_card"
        )
    }
}

private val DEPTHS = listOf(
    SegmentOption(value = 1, label = "1 düzey", tagKey = "one"),
    SegmentOption(value = 2, label = "2 düzey", tagKey = "two"),
    SegmentOption(value = Int.MAX_VALUE, label = "Hepsi", tagKey = "all")
)

/** `count` ölçümlük bir dizi, tek satırda: her ölçüm dört üyeli bir nesnedir ve açıkken altı satır tutar. */
private fun sensorReadings(count: Int): String =
    (1..count).joinToString(separator = ",", prefix = "[", postfix = "]") { n ->
        """{"id": $n, "sensor": "T-${n % 4 + 1}", "celsius": ${18 + n % 7}.${n % 10}, "ok": ${n % 9 != 0}}"""
    }

/**
 * `count` siparişlik bir dizi, tek satırda: her sipariş üç üyeli bir nesnedir ve açıkken beş satır tutar. Her on
 * ikinci sipariş iade edilmiştir.
 */
private fun orderExport(count: Int): String =
    (1..count).joinToString(separator = ",", prefix = "[", postfix = "]") { n ->
        val status = if (n % 12 == 0) "returned" else "shipped"
        """{"id": ${4800 + n}, "status": "$status", "total": ${30 + n * 4}.50}"""
    }

private val RESPONSE =
    """
    {
      "id": 4821,
      "status": "shipped",
      "total": 249.90,
      "paid": true,
      "coupon": null,
      "customer": {
        "name": "Ada Yılmaz",
        "city": "İzmir"
      },
      "items": [
        { "sku": "KB-104", "quantity": 1, "price": 189.90 },
        { "sku": "MS-220", "quantity": 2, "price": 30.00 }
      ]
    }
    """.trimIndent()

private val SETTINGS =
    """
    {
      "theme": "dark",
      "fontScale": 1.15,
      "notifications": {
        "email": true,
        "push": false,
        "quietHours": { "from": "22:00", "to": "07:00" }
      },
      "shortcuts": [
        { "keys": "Ctrl+K", "action": "search" },
        { "keys": "Ctrl+S", "action": "save" }
      ]
    }
    """.trimIndent()

/** Bir webhook teslimatı: imzası, `"signature"`, hiçbir karta sığmayacak kadar uzun tek bir değerdir. */
private val WEBHOOK =
    """
    {
      "event": "payment.failed",
      "order": 4821,
      "request": {
        "method": "POST",
        "url": "https://api.example.com/v2/payments",
        "attempts": 3
      },
      "signature": "${"9f2c41d7a0b35e68".repeat(14)}",
      "handled": false
    }
    """.trimIndent()

private val NOT_JSON =
    """
    {
      "id": 4821,
      "status": "shipped",
    }
    """.trimIndent()

package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.data.pagination.DefaultPageSizes
import com.pantrixui.android.components.data.pagination.PaginationColors
import com.pantrixui.android.components.data.pagination.PaginationLayout
import com.pantrixui.android.components.data.pagination.PaginationStyle
import com.pantrixui.android.components.data.pagination.PantrixPageJump
import com.pantrixui.android.components.data.pagination.PantrixPageSize
import com.pantrixui.android.components.data.pagination.PantrixPagination
import com.pantrixui.android.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.HorizontalScrollFrame
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.shape.ShapeRole

/**
 * Uzun bir listenin ya da bir tablonun sayfaları arasında gezdiren satır: önceki, numaralarıyla sayfalar ve sonraki.
 * Bir arama sonucunun, bir sipariş tablosunun ya da bir arşivin altında durur.
 *
 * Hangi sayfanın ekranda olduğu ekranın durumudur: satıra ekrandaki sayfanın numarası (`page`, birden sayılır) ve kaç
 * sayfa olduğu (`pageCount`) verilir; bir sayfa istenince numarası `onPageChange` ile bildirilir. Satır kendiliğinden
 * hiçbir şeyi değiştirmez: istenen sayfayı, `page` onu söylediğinde gösterir.
 *
 * Numaralar satıra sığdıkça durur. Onlara dar gelen bir yerde satır önce daha az numara gösterir; numaralı hiçbir
 * satırın sığmadığı yerde, dik tutulan bir telefonda ya da bir tablonun dar ayağında, önceki, "Sayfa 3 / 10" ve sonraki
 * olarak dizilir; yeri olduğunda yeniden numaralarıyla.
 *
 * Bir tablonun ayağında iki yardımcısı yanında durur: `PantrixPageSize` bir sayfada kaç satır gösterileceğini seçtirir,
 * `PantrixPageJump` numarası yazılan sayfaya götürür.
 *
 * - **Numaralar ve boşluklar.** İlk ve son `boundaryCount` sayfa ile ekrandaki sayfanın iki yanındaki `siblingCount`
 *   sayfa gösterilir; aradakiler üç noktalı bir boşluğa katlanır. İkisi de verilmezse birdir. Bir boşluk en az iki
 *   sayfanın yerini tutar: arada tek sayfa kaldıysa o sayfanın kendisi gösterilir. Katlanacak kadar sayfa olduğunda
 *   satırda, hangi sayfa ekranda olursa olsun, aynı sayıda öğe vardır: bir uca yakınken o yanda daha çok sayfa durur.
 * - **Dar yerde.** Numaralarına dar gelen satır adım adım katlanır: önce ekrandaki sayfanın yanında daha az sayfa
 *   gösterir, sığdığı kadarını; o da sığmazsa uçlarda daha az sayfa, bire kadar. Numaralı hiçbir satırın sığmadığı
 *   yerde önceki, "Sayfa 3 / 10" ve sonraki olarak dizilir. Yer, satırın en geniş olduğu sayfa için sorulur: satır her
 *   sayfada aynı katlanır ve sayfa değiştikçe düzeni değişmez. Nasıl dizileceğini pencere değil, satıra kalan genişlik
 *   belirler. `PaginationLayout.Compact` kısa satırı her genişlikte ister. Düğmelerinden de dar bir yerde kısa satır
 *   küçülerek çizilir: düğmeleri kesilmez.
 * - **İlk ve son sayfa.** `firstAndLast = true` öncekinin ve sonrakinin dışına birer düğme daha koyar: biri ilk
 *   sayfaya, öteki son sayfaya gider. İlk sayfada baştaki iki düğme, son sayfada sondaki iki düğme basılmaz. Dört düğme
 *   numaralara kalan yeri azaltır.
 * - **Ekrandaki sayfa.** Dolgusuyla ayrılır ve düğme değildir: ona basmak hiçbir şey bildirmez.
 * - **Uçlar.** İlk sayfada önceki, son sayfada sonraki basılmaz. Sayfaların dışında kalan bir `page` en yakın sayfa
 *   sayılır. Birin altındaki bir `pageCount` bir sayılır: içinde hiçbir şey olmayan listenin tek, boş bir sayfası
 *   vardır ve satırın okları basılmaz.
 * - **Basılmayan satır.** `enabled = false` satırın tamamını kapatır: hiçbir parçası basılmaz ve satır temanın devre
 *   dışı renkleriyle çizilir. Klavyenin odağı satırın bir parçasındayken satır kapanırsa odak orada kalır; satır
 *   yeniden açıldığında kaldığı yerden devam edilir.
 * - **Klavye.** Takılı bir klavyede numaralar ve oklar Tab'ın birer durağıdır; Enter ve boşluk basar. Ekrandaki sayfa
 *   da bir duraktır ve klavyenin üstüne koyduğu odağı korur: klavyeyle açılan sayfada odak yerinde kalır. Satır bir
 *   ucuna geldiğinde, artık basılamayan düğmenin odağını ekrandaki sayfa alır; kısa satırda öteki yandaki düğme alır.
 * - **Ölçüler.** `PaginationStyle.itemSize` bir numaranın, öncekinin ve sonrakinin boyudur: 40dp. Ona sığmayan uzun bir
 *   numara öğesini genişletir; önceki ve sonrakinin ikonu öğenin yarısından 4dp büyüktür. `itemShape` köşeleri verir:
 *   tam yuvarlak. `itemGap` iki komşunun arasıdır, 4dp, ve yoğunlukla ölçeklenir. Her öğenin çevresinde 48dp'lik
 *   dokunma hedefi kadar yer ayrılır; satır öğeleri kadar geniş, en az o hedef kadar yüksektir.
 * - **Yazı.** `textStyle` numaraların ve kısa satırın sözlerinin yazı stilidir, verilmezse temanın `label` stili. Stil
 *   öğeyi büyütünce yazı kendiliğinden büyümez: büyük öğeye büyük yazı da verilir.
 * - **Rakamlar.** Numaralar, kısa satırın sözlerindeki sayılar ve ekran okuyucuya söylenen adlardaki sayılar temanın
 *   dilinin rakamlarıyla yazılır (`PantrixStrings.digits`): Arapça pakette Arap rakamlarıyla. `onPageChange` her dilde
 *   aynı sayıyı bildirir.
 * - **Renkler.** `PaginationColors` numaraları ve kısa satırın sözlerini (`content`), önceki, sonraki ve boşluk
 *   işaretlerini (`control`), ekrandaki sayfanın dolgusunu ve numarasını (`selectedContainer`, `selectedContent`)
 *   ayrı ayrı boyar. Bir dolgunun üstünde renk verilmeyen satırın tamamı dolgunun üstüne yazılan renktedir; ekrandaki
 *   sayfa, o rengin bir payı olan dolgusuyla ayrılır.
 * - **Ekran okuyucu.** Bir numara, açtığı sayfayla adlandırılan bir düğmedir: "Sayfa 4". Ekrandaki sayfa düğme değildir
 *   ve TalkBack'e basılacak bir şey sunmaz: "Geçerli sayfa" durumuyla okunur. Boşluklar okunmaz. İlk ve son sayfaya
 *   giden düğmelerin adı "İlk sayfa" ve "Son sayfa"dır. Kısa satırın sözleri her değiştiğinde TalkBack'e söylenir.
 *   Satır "Sayfalama" adlı bir gruptur.
 * - **Sağdan sola.** Sağdan sola okunan dillerde satır sağdan başlar ve oklar döner.
 * - **Sayfa boyu.** `PantrixPageSize` "Sayfa başına" sözleri ve yanında boyların select'idir. Seçilen boy çağıranındır:
 *   `pageSize` ile verilir, başka bir boy seçilince `onPageSizeChange` ile bildirilir; seçili boyu yeniden seçmek bir
 *   şey bildirmez. Boylar verilmezse 10, 25, 50 ve 100'dür (`DefaultPageSizes`); `pageSizes` başkalarını verir.
 *   Boylardan biri olmayan bir `pageSize` da seçili gösterilir ve listede, kendisinden büyük ilk boyun önünde durur.
 *   Select en uzun boyun gerektirdiği kadar geniştir: seçim değiştikçe satır yerinde durur.
 * - **Sayfaya git.** `PantrixPageJump` "Sayfaya git" sözleri ve yanında kısa bir alandır. Enter ya da ekran klavyesinin
 *   eylemi yazılan sayfayı `onPageChange` ile bildirir ve alanı boşaltır; odak alanda kalır. Sayfaların dışında kalan
 *   bir numara en yakın sayfa sayılır; boş alan bir şey bildirmez. Alan yalnızca rakam alır, Batı rakamlarını ve
 *   temanın dilinin rakamlarını, ve son sayfanın numarasındaki kadar hane tutar.
 * - **Yardımcıların sözleri.** İkisinde de sözler kontrolün önünde, satırın başladığı yandadır ve göz içindir: ekran
 *   okuyucuya, adı o sözler olan tek bir kontrol verilir. `label` sözleri değiştirir. Dar yerde sözler kısalır, kontrol
 *   kısalmaz. `enabled = false` sözleri devre dışı yazı rengiyle yazar ve kontrolü kapatır.
 * - **Otomasyon.** `tagKey` verilen satır `Pagination_<tagKey>` olur ve parçaları onun içinde adlandırılır:
 *   `Pagination_orders.Page_4`, `Pagination_orders.Step_previous`, `Pagination_orders.Step_next`,
 *   `Pagination_orders.Step_first`, `Pagination_orders.Step_last`, kısa satırın sözleri
 *   `Pagination_orders.Text_position`. İstenen her sayfa, numarasıyla ve onu neyin istediğiyle (`page`, `previous`,
 *   `next`, `first`, `last`), `select` olarak bildirilir. Yardımcılar `PageSize_<tagKey>` ve `PageJump_<tagKey>` olur;
 *   içlerindeki select `Select_<tagKey>_page_size`, alan `TextField_<tagKey>_page_jump` etiketini taşır.
 */
@DemoPage(
    DemoComponent.Pagination,
    api = [
        "PantrixPagination",
        "PantrixPageSize",
        "PantrixPageJump",
        "PaginationStyle",
        "PaginationLayout",
        "PaginationColors"
    ]
)
internal object PaginationDemo

/**
 * En yalın hâli: ekrandaki sayfa (`page`), kaç sayfa olduğu (`pageCount`) ve bir sayfa istenince ne olacağı
 * (`onPageChange`). Hangi sayfada olunduğu ekranın durumudur; satır onu tutmaz, istenen sayfanın numarasını bildirir ve
 * `page` onu söylediğinde gösterir.
 *
 * Bir numaraya ya da iki uçtaki oklara bas: istenen sayfa kartın "Son olay" satırına yazılır. Ekrandaki sayfa
 * dolguludur ve düğme değildir: ona basınca bir şey bildirilmez. İlk sayfada önceki, son sayfada sonraki basılmaz.
 *
 * On sayfa var: satır ilk ve son sayfayı, ekrandakini ve iki yanındakileri gösterir, aradakileri üç noktalı bir boşluğa
 * katlar. Dik tutulan bir telefonda bu kadarı sığmaz. Satır orada, telefonun genişliğine göre, ya daha az numara
 * gösterir ya da kısa hâlindedir: önceki, "Sayfa 1 / 10" ve sonraki.
 */
@DemoExample(DemoComponent.Pagination, "Sayfalar arasında gezinme")
@Composable
internal fun PaginationPlain() {
    val report = LocalExampleEvents.current
    var page by rememberSaveable { mutableIntStateOf(1) }
    PantrixPagination(
        page = page,
        pageCount = 10,
        onPageChange = { asked ->
            page = asked
            report("$asked. sayfa istendi")
        },
        tagKey = "plain"
    )
}

/**
 * Kırk sekiz siparişlik bir liste, sayfada beş sipariş: on sayfa eder ve sonuncusunda üç sipariş kalır. Sayfa sayısı
 * listenin kendisinden hesaplanır. Satır yalnızca hangi sayfanın istendiğini bildirir; o sayfanın siparişlerini
 * göstermek ekranın işidir.
 *
 * Sonrakine bas, numaraların sığdığı yerde bir numaraya da basabilirsin: liste o sayfanın siparişlerine geçer ve
 * altındaki yazı kaçıncı siparişlerin göründüğünü söyler. Son sayfaya git: orada üç sipariş vardır ve sonraki basılmaz.
 *
 * Liste her sayfada beş sipariş yüksekliğindedir: son sayfada siparişi olmayan iki satır boş durur. Liste kısalsaydı
 * altındaki satır yukarı kayar, basan parmağın altından çıkardı.
 */
@DemoExample(DemoComponent.Pagination, "Sayfa sayfa gösterilen bir liste", uses = ["OrderRows"])
@Composable
internal fun PaginationOrders() {
    var page by rememberSaveable { mutableIntStateOf(1) }
    val first = (page - 1) * ORDERS_PER_PAGE + 1
    val last = minOf(page * ORDERS_PER_PAGE, ORDER_COUNT)
    OrderRows(first = first, last = last, rows = ORDERS_PER_PAGE, tagKey = "order")
    PantrixText(
        text = "$ORDER_COUNT siparişten $first–$last arası",
        color = PantrixTheme.colors.textSecondary,
        tagKey = "orders_shown"
    )
    PantrixPagination(
        page = page,
        pageCount = (ORDER_COUNT + ORDERS_PER_PAGE - 1) / ORDERS_PER_PAGE,
        onPageChange = { page = it },
        tagKey = "orders"
    )
}

/**
 * `siblingCount` ekrandaki sayfanın iki yanında, `boundaryCount` satırın iki ucunda kaç sayfanın gösterileceğini
 * söyler; ikisi de verilmezse birdir. Yirmi sayfalık dört satır aynı sayfayı gösterir: birinde bir sayfaya basınca
 * dördü de oraya gider.
 *
 * İlk satıra ikisi de verilmedi. İkincisi ekrandaki sayfanın iki yanında ikişer, üçüncüsü iki uçta ikişer sayfa
 * gösterir. Sonuncusunda ikisi de sıfırdır: ortada yalnızca ekrandaki sayfa kalır ve ötekilere oklarla gidilir.
 *
 * Bir satırda, hangi sayfa ekranda olursa olsun, aynı sayıda öğe vardır. İlk satırda 1'e bas: bir uca gelince
 * boşluklardan biri kalkar ve yerini o uçtaki sayfalar alır; son satırda ilk sayfanın yanında ikincisi de durur.
 *
 * Satırlar yana kayan bir çerçevededir: orada genişliğin sonu yoktur ve satırlar dar bir ekranda da numaralarıyla
 * durur.
 */
@DemoExample(DemoComponent.Pagination, "Ekrandaki sayfanın yanında ve uçlarda kaç sayfa")
@Composable
internal fun PaginationSiblings() {
    var page by rememberSaveable { mutableIntStateOf(10) }
    val secondary = PantrixTheme.colors.textSecondary
    HorizontalScrollFrame(tagKey = "around") {
        Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
            PantrixText(text = "İkisi de verilmedi: yanlarda birer, uçlarda birer sayfa", color = secondary)
            PantrixPagination(page = page, pageCount = 20, onPageChange = { page = it }, tagKey = "around_usual")
            PantrixText(text = "siblingCount = 2", color = secondary)
            PantrixPagination(
                page = page,
                pageCount = 20,
                onPageChange = { page = it },
                siblingCount = 2,
                tagKey = "around_siblings"
            )
            PantrixText(text = "boundaryCount = 2", color = secondary)
            PantrixPagination(
                page = page,
                pageCount = 20,
                onPageChange = { page = it },
                boundaryCount = 2,
                tagKey = "around_boundaries"
            )
            PantrixText(text = "siblingCount = 0, boundaryCount = 0", color = secondary)
            PantrixPagination(
                page = page,
                pageCount = 20,
                onPageChange = { page = it },
                siblingCount = 0,
                boundaryCount = 0,
                tagKey = "around_none"
            )
        }
    }
}

/**
 * `firstAndLast = true` öncekinin ve sonrakinin dışına birer düğme daha koyar: biri ilk sayfaya, öteki son sayfaya
 * gider. Sayfası çok olan bir listede, bir arşivde, bir ucundan ötekine tek basışla gitmek içindir.
 *
 * Son sayfa düğmesine bas: satır kırkıncı sayfaya gider; orada sonraki de son sayfa düğmesi de basılmaz. İlk sayfa
 * düğmesi birinci sayfaya götürür ve orada baştaki iki düğme basılmaz. İstenen sayfa kartın "Son olay" satırına
 * yazılır.
 *
 * Dört düğme numaralara kalan yeri azaltır: bu satır, aynı genişlikte, iki düğmeli olandan önce katlanır. Dik tutulan
 * bir telefonda kısa hâlindedir: iki düğme, "Sayfa 12 / 40" ve iki düğme. Dört düğmenin yanında sözlere yer kalmayan en
 * dar telefonlarda sözlerin sonu kesilir, düğmeler kesilmez.
 */
@DemoExample(DemoComponent.Pagination, "İlk ve son sayfaya giden düğmelerle")
@Composable
internal fun PaginationFirstLast() {
    val report = LocalExampleEvents.current
    var page by rememberSaveable { mutableIntStateOf(12) }
    PantrixPagination(
        page = page,
        pageCount = 40,
        onPageChange = { asked ->
            page = asked
            report("$asked. sayfa istendi")
        },
        firstAndLast = true,
        tagKey = "ends"
    )
}

/**
 * Aynı satır üç genişlikte: ilki örneğin genişliğinde, ikincisi 440dp'lik, üçüncüsü 320dp'lik bir çerçevede. Satır
 * yerine adım adım uyar. İkinci çerçeve on sayfanın yedi öğesine dar gelir: satır orada ekrandaki sayfanın
 * yanlarındaki sayfalardan vazgeçer ve beş öğeyle durur. Üçüncü çerçeveye o da sığmaz: satır önceki, "Sayfa 3 / 10" ve
 * sonraki olarak dizilir. Bunun için hiçbir şey verilmedi: satır pencereye değil, kendisine kalan genişliğe bakar.
 *
 * Üçü aynı sayfayı gösterir: çerçevelerden birindeki sonrakine bas, üçü de o sayfaya gider. Bir satır her sayfada aynı
 * katlanır: sayfa değiştikçe hiçbirinin düzeni değişmez.
 *
 * Çerçevelerin genişliği öğelerin yerine göre seçildi: her öğe 40dp'dir ve çevresinde 48dp'lik dokunma hedefi kadar yer
 * ayrılır. İki çerçeve yana kayan bir yerdedir: dik tutulan bir telefonda 440dp'lik çerçeve ekrandan geniştir. Üstteki
 * satır dik tutulan bir telefonda, telefonun genişliğine göre, daha az numara gösterir ya da kısa biçimindedir; bir
 * tablette ya da yatay tutulan bir telefonda bütün numaralarıyla durur.
 */
@DemoExample(DemoComponent.Pagination, "Numaralara dar gelen yerde")
@Composable
internal fun PaginationNarrow() {
    var page by rememberSaveable { mutableIntStateOf(3) }
    PantrixPagination(page = page, pageCount = 10, onPageChange = { page = it }, tagKey = "roomy")
    HorizontalScrollFrame(tagKey = "narrow_frames") {
        Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
            PantrixSurface(modifier = Modifier.width(440.dp), border = PantrixTheme.colors.divider) {
                PantrixPagination(
                    page = page,
                    pageCount = 10,
                    onPageChange = { page = it },
                    modifier = Modifier.padding(horizontal = PantrixTheme.spacing.md),
                    tagKey = "fewer"
                )
            }
            PantrixSurface(modifier = Modifier.width(320.dp), border = PantrixTheme.colors.divider) {
                PantrixPagination(
                    page = page,
                    pageCount = 10,
                    onPageChange = { page = it },
                    modifier = Modifier.padding(horizontal = PantrixTheme.spacing.md),
                    tagKey = "narrow"
                )
            }
        }
    }
}

/**
 * `PaginationStyle(layout = PaginationLayout.Compact)` kısa satırı her genişlikte ister: numaraların sığacağı yerde de
 * satır önceki, sayfanın yeri ve sonrakidir. Bir numaraya atlanmayan, sayfadan sayfaya ilerlenen yerde, bir tablonun
 * ayağında kullanılır.
 *
 * Sonrakine bas: sözler "Sayfa 2 / 5" olur; TalkBack'e değişen sözler kendiliğinden söylenir. Beşinci sayfada
 * sonraki, ilk sayfada önceki basılmaz.
 */
@DemoExample(DemoComponent.Pagination, "Her genişlikte kısa satır")
@Composable
internal fun PaginationCompact() {
    var page by rememberSaveable { mutableIntStateOf(1) }
    PantrixPagination(
        page = page,
        pageCount = 5,
        onPageChange = { page = it },
        style = PaginationStyle(layout = PaginationLayout.Compact),
        tagKey = "compact"
    )
}

/**
 * `enabled = false` satırın tamamını kapatır: numaralar, önceki ve sonraki basılmaz ve satır temanın devre dışı
 * renkleriyle çizilir. Bir sayfa yüklenirken ikinci bir sayfa istenmesin diye kullanılır: `enabled = !loading`.
 *
 * Anahtar açıkken liste yükleniyor sayılır: sonrakine ya da, numaraların sığdığı yerde, bir numaraya bas; kartın "Son
 * olay" satırı değişmez. Anahtarı kapat ve yeniden bas: istenen sayfa bildirilir. Ekrandaki sayfa basılmayan satırda da
 * bellidir: numaralı satırda dolgusuyla, kısa satırda sözleriyle.
 *
 * Klavyeyle bir numaranın ya da bir okun üstündeyken liste yüklenmeye başlarsa odak orada kalır: üstünde durulan
 * basılmaz, ama liste gelince klavye kaldığı yerden devam eder.
 */
@DemoExample(DemoComponent.Pagination, "Liste yüklenirken basılmayan satır")
@Composable
internal fun PaginationDisabled() {
    val report = LocalExampleEvents.current
    var loading by rememberSaveable { mutableStateOf(true) }
    var page by rememberSaveable { mutableIntStateOf(4) }
    PantrixSwitchButton(
        checked = loading,
        onCheckedChange = { loading = it },
        label = "Liste yükleniyor",
        tagKey = "list_loading"
    )
    PantrixPagination(
        page = page,
        pageCount = 10,
        onPageChange = { asked ->
            page = asked
            report("$asked. sayfa istendi")
        },
        enabled = !loading,
        tagKey = "while_loading"
    )
}

/**
 * Bir tablonun ayağı: `PantrixPageSize` bir sayfada kaç sipariş gösterileceğini seçtirir, `PantrixPagination` sayfalar
 * arasında gezdirir, `PantrixPageJump` numarası yazılan sayfaya götürür. Üçü bir `FlowRow`'dadır: yeri olan yerde yan
 * yana durur, dar yerde sığmayan alt satıra iner; dik tutulan bir telefonda üçü alt alta durur. Bir `Row` sığmayanı alt
 * satıra indirmez: sonda duranı kalan yere sıkıştırır. Üçünün yüksekliği aynı olmayabilir: `itemVerticalAlignment`
 * onları ortalarından hizalar.
 *
 * Üçü de ekranın durumunu okur ve birbirini bilmez. Sayfa boyunu değiştir: kırk sekiz sipariş üçer üçer on altı, onar
 * onar beş sayfa eder; satırın numaraları ve alanın aldığı hane sayısı yeni sayfa sayısına uyar. Boy değişirken görünen
 * ilk sipariş ekranda kalır: açılan sayfa, o siparişin yeni boyda düştüğü sayfadır. Dördüncü sayfada, 16–20 arası
 * görünürken 10'u seç: ikinci sayfa, 11–20 arası gelir. Kırk sekiz sipariş için boylar küçük: hazır boyların
 * (`DefaultPageSizes`) ilkinden, 10'dan önce 3 ve 5.
 *
 * Alana bir numara yaz ve ekran klavyesinin onay tuşuna bas: o sayfa açılır, alan boşalır ve odak alanda kalır. Son
 * sayfadan büyük bir numara son sayfayı açar; alan rakamdan başkasını almaz. İstenen sayfa, neyle istenirse istensin,
 * kartın "Son olay" satırına yazılır.
 */
@DemoExample(DemoComponent.Pagination, "Bir tablonun ayağında: sayfa boyu ve sayfaya git", uses = ["OrderRows"])
@Composable
internal fun PaginationFoot() {
    val report = LocalExampleEvents.current
    var pageSize by rememberSaveable { mutableIntStateOf(ORDERS_PER_PAGE) }
    var page by rememberSaveable { mutableIntStateOf(1) }
    val pageCount = (ORDER_COUNT + pageSize - 1) / pageSize
    val first = (page - 1) * pageSize + 1
    val last = minOf(page * pageSize, ORDER_COUNT)
    val open: (Int) -> Unit = { asked ->
        page = asked
        report("$asked. sayfa istendi")
    }
    OrderRows(first = first, last = last, rows = pageSize, tagKey = "row")
    PantrixText(
        text = "$ORDER_COUNT siparişten $first–$last arası",
        color = PantrixTheme.colors.textSecondary,
        tagKey = "foot_shown"
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        PantrixPageSize(
            pageSize = pageSize,
            onPageSizeChange = { size ->
                // Görünen ilk sipariş yeni boyda hangi sayfaya düşüyorsa o sayfa açılır: sipariş ekranda kalır.
                val kept = (first - 1) / size + 1
                pageSize = size
                page = kept
                report("Sayfada $size sipariş: $kept. sayfa açıldı")
            },
            pageSizes = listOf(3, 5) + DefaultPageSizes.first(),
            tagKey = "foot"
        )
        PantrixPagination(page = page, pageCount = pageCount, onPageChange = open, tagKey = "foot")
        PantrixPageJump(pageCount = pageCount, onPageChange = open, tagKey = "foot")
    }
}

/**
 * Arapça bir bölümde aynı satır: içteki temaya yalnızca `locale` verildi, `PantrixLocale.Arabic`. Satır sağdan başlar:
 * önceki sağdadır, oklar döner ve numaralar sola doğru büyür. Numaralar Arap rakamlarıyla yazılır: dilin paketi
 * rakamlarını da taşır (`PantrixStrings.digits`). Alttaki, kısa satırdır: sözleri Arapçadır ve sayıları aynı rakamlarla
 * yazılır.
 *
 * Bir sayfaya bas: kartın "Son olay" satırı istenen sayfayı uygulamanın dilinde yazar. Rakamlar yalnızca yazılışı
 * değiştirir: `onPageChange` her dilde aynı sayıyı bildirir. TalkBack'e söylenen adlar da Arapçadır ve aynı rakamlarla
 * yazılır.
 *
 * Dik tutulan bir telefonda üstteki satır da, telefonun genişliğine göre, daha az numara gösterir ya da kısadır.
 */
@DemoExample(DemoComponent.Pagination, "Arapçada: sağdan başlayan satır ve Arap rakamları")
@Composable
internal fun PaginationArabic() {
    val report = LocalExampleEvents.current
    var page by rememberSaveable { mutableIntStateOf(3) }
    val open: (Int) -> Unit = { asked ->
        page = asked
        report("$asked. sayfa istendi")
    }
    PantrixTheme(locale = PantrixLocale.Arabic) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
        ) {
            PantrixPagination(page = page, pageCount = 10, onPageChange = open, tagKey = "arabic")
            PantrixPagination(
                page = page,
                pageCount = 10,
                onPageChange = open,
                style = PaginationStyle(layout = PaginationLayout.Compact),
                tagKey = "arabic_short"
            )
        }
    }
}

/**
 * `colors` numaraların ve kısa satırın sözlerinin (`content`), önceki, sonraki ve boşluk işaretlerinin (`control`),
 * ekrandaki sayfanın dolgusunun ve numarasının (`selectedContainer`, `selectedContent`) rengini ayrı ayrı alır;
 * verilmeyen temanınki kalır. İlk satırda oklar ve ekrandaki sayfanın dolgusu temanın hiçbir rolünde olmayan,
 * uygulamanın kendi morundadır. Tema tanımadığı bir dolgunun üstünde neyin okunduğunu bilemez: numarasının rengi de
 * verildi. Öteki numaralar verilmedi ve temanın yazı renginde kaldı.
 *
 * İkinci satır temanın zemini olmayan bir dolgunun üstündedir ve hiçbir renk verilmedi: dolgu, üstüne ne renkle
 * yazıldığını söyler ve satırın tamamı o renkle yazılır. Ekrandaki sayfa, aynı rengin bir payı olan dolgusuyla ayrılır.
 */
@DemoExample(DemoComponent.Pagination, "Kendi renkleriyle ve bir dolgunun üstünde")
@Composable
internal fun PaginationOwnColors() {
    val own = ownColors()
    var page by rememberSaveable { mutableIntStateOf(2) }
    PantrixPagination(
        page = page,
        pageCount = 3,
        onPageChange = { page = it },
        colors = PaginationColors(control = own.color, selectedContainer = own.color, selectedContent = own.onColor),
        tagKey = "own"
    )
    PantrixSurface(
        modifier = Modifier.fillMaxWidth(),
        color = PantrixTheme.colors.primary.color,
        shape = PantrixTheme.shapes.md
    ) {
        PantrixPagination(
            page = page,
            pageCount = 3,
            onPageChange = { page = it },
            modifier = Modifier.padding(horizontal = PantrixTheme.spacing.md),
            tagKey = "filled"
        )
    }
}

/**
 * `style` satırın ölçülerini verir; yalnızca verilen alanlar değişir. `itemSize` bir numaranın, öncekinin ve sonrakinin
 * boyu, `itemShape` köşeleri, `itemGap` iki komşunun arasıdır. Okların ikonu öğeyle birlikte büyür ve küçülür: öğenin
 * yarısından 4dp büyüktür.
 *
 * Ortadaki satır hiçbir şey verilmemiş hâlidir. Üstteki 24dp'lik, tam yuvarlak öğelerle ve aralarına boşluk konmadan
 * kuruldu; alttaki 48dp'lik öğelerle, orta köşelerle ve 8dp aralıkla. Küçük öğelerin çevresinde de 48dp'lik dokunma
 * hedefi kadar yer ayrılır: öğeler küçülür ama birbirine o hedeften fazla yaklaşmaz.
 *
 * Öğe büyüyünce yazı kendiliğinden büyümez: alttaki satıra `textStyle` ile temanın `title` stili de verildi.
 */
@DemoExample(DemoComponent.Pagination, "Ölçüler ve şekil")
@Composable
internal fun PaginationSizes() {
    var page by rememberSaveable { mutableIntStateOf(2) }
    PantrixPagination(
        page = page,
        pageCount = 3,
        onPageChange = { page = it },
        style = PaginationStyle(itemSize = 24.dp, itemShape = ShapeRole.Full, itemGap = 0.dp),
        tagKey = "small"
    )
    PantrixPagination(page = page, pageCount = 3, onPageChange = { page = it }, tagKey = "usual")
    PantrixPagination(
        page = page,
        pageCount = 3,
        onPageChange = { page = it },
        textStyle = PantrixTheme.typography.title,
        style = PaginationStyle(itemSize = 48.dp, itemShape = ShapeRole.Medium, itemGap = 8.dp),
        tagKey = "large"
    )
}

/**
 * Bir sayfanın siparişleri, `first`'ten `last`'e: her biri bir satır, aralarında birer çizgi. Liste her sayfada `rows`
 * satır yüksekliğindedir: siparişi olmayan satır boş çizilir ve yerini tutar. Son sayfada kısalan bir listenin
 * altındaki her şey yukarı kayardı.
 */
@Composable
private fun OrderRows(
    first: Int,
    last: Int,
    rows: Int,
    tagKey: String
) {
    PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
        Column {
            for (order in first until first + rows) {
                val listed = order <= last
                // Boş satırın çizgisi de yerini tutar, ama çizilmez.
                val line = if (listed) Color.Unspecified else Color.Transparent
                if (order > first) PantrixHorizontalDivider(color = line)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(PantrixTheme.spacing.md),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (listed) {
                        PantrixText(text = "Sipariş #${FIRST_ORDER + order}", tagKey = "${tagKey}_$order")
                        PantrixText(text = "${1 + order % 4} ürün", color = PantrixTheme.colors.textSecondary)
                    } else {
                        // Boş bir yazı da bir satır yüksekliğindedir; ekran okuyucuya söylenecek bir şeyi yoktur.
                        PantrixText(text = "", role = TextRole.Decorative)
                    }
                }
            }
        }
    }
}

/** Listedeki siparişlerin sayısı. */
private const val ORDER_COUNT = 48

/** Bir sayfada gösterilen sipariş: kırk sekiz sipariş on sayfa eder ve sonuncusunda üç sipariş kalır. */
private const val ORDERS_PER_PAGE = 5

/** İlk siparişin numarası bundan bir sonrakidir. */
private const val FIRST_ORDER = 4800

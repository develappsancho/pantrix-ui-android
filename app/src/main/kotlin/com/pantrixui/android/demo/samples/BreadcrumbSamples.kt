package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.navigation.breadcrumb.BreadcrumbColors
import com.pantrixui.android.components.navigation.breadcrumb.BreadcrumbItem
import com.pantrixui.android.components.navigation.breadcrumb.BreadcrumbSeparator
import com.pantrixui.android.components.navigation.breadcrumb.BreadcrumbStyle
import com.pantrixui.android.components.navigation.breadcrumb.PantrixBreadcrumb
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole

/**
 * Ekrandaki sayfanın üstündeki sayfaların izi: her biri oraya dönen bir bağlantı, sonuncusu ekrandaki sayfanın
 * kendisi. Bir klasör yolunda, bir belgenin bölümlerinde ya da bir katalogda okuyana nerede olduğunu ve bir üste nasıl
 * çıkacağını söyler. Bu sayfanın başındaki satır da bir `PantrixBreadcrumb`'dır.
 *
 * İz tek satırdır ve alt satıra geçmez. Satıra sığmadığında kendiliğinden katlanır: ilk sayfadan sonrakiler, gerektiği
 * kadarı, bir düğmenin arkasına geçer ve düğme onları bir menüde açar.
 *
 * - **Bağlantılar ve ekrandaki sayfa.** Üstteki sayfalar altı çizili birer bağlantıdır; birine basılınca `onSelect`
 *   anahtarını bildirir. Son sayfa ekrandaki sayfadır: yazıdır, basılmaz ve anahtarı hiç bildirilmez.
 * - **Kendiliğinden katlanır.** Satır dar geldiğinde iz ilk sayfasını ve son sayfalarını tutar, aradakiler üç noktalı
 *   düğmenin açtığı menüye geçer. İlk ve son sayfa düğmenin yanına da sığmıyorsa uzun adlar aynı genişliğe kesilir,
 *   kısa ad olduğu gibi kalır.
 * - **En çok kaç sayfa.** `maxItems` verilirse satır, yeri olsa da o kadardan çok sayfa göstermez. En az iki olmalıdır:
 *   iz ilk ve son sayfasını her zaman gösterir.
 * - **İkonlar.** `BreadcrumbItem.icon` sayfanın adından önce durur; `iconOnly` ile adının yerine geçer ve sayfa, adını
 *   ekran okuyucuya söyleyen bir düğme olur.
 * - **Yazı ve ölçüler.** `textStyle` adların yazı stilidir, verilmezse temanın `label` stili. `BreadcrumbStyle` adlarla
 *   işaretlerin arasını, işaretin ve ikonun boyunu verir. `minHeight` satırı dokunma hedefinden alçak kurar. `separator`
 *   işaretin ne olduğunu seçer: bir ok ya da bir yolun yazıldığı gibi eğik çizgi.
 * - **Renkler.** `BreadcrumbColors` bağlantıları, ekrandaki sayfayı ve işaretleri ayrı ayrı boyar. Bir dolgunun üstünde
 *   renk verilmeyen izin tamamı, dolgunun üstüne yazılan renktedir.
 * - **Ekran okuyucu.** Satır "Gezinti yolu" adlı bir gruptur, son sayfa "Geçerli sayfa" durumuyla okunur, aradaki
 *   işaretler okunmaz.
 * - **Sağdan sola.** Sağdan sola okunan dillerde iz sağdan başlar ve oklar döner; eğik çizgi her dilde aynıdır.
 * - **Otomasyon.** `tagKey` verilen izin sayfaları ve katlanmış sayfaların düğmesi onun içinde adlandırılır:
 *   `Breadcrumb_docs.Item_components`, `Breadcrumb_docs.More_pages`.
 */
@DemoPage(
    DemoComponent.Breadcrumb,
    api = ["PantrixBreadcrumb", "BreadcrumbItem", "BreadcrumbStyle", "BreadcrumbSeparator", "BreadcrumbColors"]
)
internal object BreadcrumbDemo

/**
 * En yalın hâli: izin sayfaları (`items`) ve birine basılınca ne olacağı (`onSelect`). Hangi sayfada olunduğu ekranın
 * durumudur; iz onu tutmaz, yalnızca basılan sayfanın anahtarını bildirir.
 *
 * Üstteki bir klasöre bas: oraya çıkılır ve iz o klasörde biter. "Alt klasöre in" yolu yeniden uzatır. Son sayfa
 * basılmaz: orası zaten bulunulan yerdir.
 */
@DemoExample(DemoComponent.Breadcrumb, "Klasörlerde gezinme", uses = ["FOLDERS", "FolderControls"])
@Composable
internal fun BreadcrumbFolders() {
    var depth by rememberSaveable { mutableIntStateOf(FOLDERS.size) }
    PantrixBreadcrumb(
        items = FOLDERS.take(depth),
        onSelect = { key -> depth = FOLDERS.indexOfFirst { it.key == key } + 1 },
        tagKey = "folders"
    )
    FolderControls(depth = depth, onDeeper = { depth++ }, tagKey = "folders_deeper")
}

/**
 * `maxItems = 3`: satır, yeri olsa da üçten çok sayfa göstermez. İlk sayfa ve son ikisi kalır; aradakiler üç noktalı
 * düğmenin arkasındadır.
 *
 * Düğmeye bas: katlanan klasörler izdeki sırayla bir menüde açılır. Menüden seçilen klasör de satırdaki gibi
 * `onSelect` ile bildirilir ve oraya çıkılır. Yol üç sayfaya inince düğme kalkar.
 */
@DemoExample(DemoComponent.Breadcrumb, "En çok üç sayfa gösteren bir satır")
@Composable
internal fun BreadcrumbMaxItems() {
    var depth by rememberSaveable { mutableIntStateOf(FOLDERS.size) }
    PantrixBreadcrumb(
        items = FOLDERS.take(depth),
        onSelect = { key -> depth = FOLDERS.indexOfFirst { it.key == key } + 1 },
        maxItems = 3,
        tagKey = "folded"
    )
    FolderControls(depth = depth, onDeeper = { depth++ }, tagKey = "folded_deeper")
}

/**
 * `icon` sayfanın adından önce durur ve adın rengindedir. İkon ile ad tek bir bağlantıdır: ikona basmak ada basmaktır,
 * klavye için ikinci bir durak ve okuyucu için ikinci bir şey değildir.
 *
 * İlk izde ilk sayfa `iconOnly` ile yalnızca ikonuyla gösterilir: adını ekran okuyucuya söyleyen bir düğmedir. İkonu
 * olmayan sayfa, `iconOnly` ne derse desin adıyla yazılır.
 *
 * İkinci izde yalnızca ikonuyla gösterilen iki sayfa katlanmış durumda. Üç noktalı düğmeye bas: menü her sayfanın
 * ikonunun yanına adını da yazar.
 */
@DemoExample(DemoComponent.Breadcrumb, "İkonlar: adın önünde ya da adın yerine")
@Composable
internal fun BreadcrumbIcons() {
    PantrixBreadcrumb(
        items = listOf(
            BreadcrumbItem(key = "files", label = "Dosyalar", icon = PantrixIcons.Folder, iconOnly = true),
            BreadcrumbItem(key = "starred", label = "Yıldızlılar", icon = PantrixIcons.Star),
            BreadcrumbItem(key = "schedule", label = "Takvim", icon = PantrixIcons.Calendar)
        ),
        onSelect = {},
        tagKey = "icons"
    )
    PantrixBreadcrumb(
        items = listOf(
            BreadcrumbItem(key = "files", label = "Dosyalar", icon = PantrixIcons.Folder, iconOnly = true),
            BreadcrumbItem(key = "starred", label = "Yıldızlılar", icon = PantrixIcons.Star, iconOnly = true),
            BreadcrumbItem(key = "schedule", label = "Takvim", icon = PantrixIcons.Calendar, iconOnly = true),
            BreadcrumbItem(key = "today", label = "Bugün")
        ),
        onSelect = {},
        maxItems = 2,
        tagKey = "icons_folded"
    )
}

/**
 * `maxItems` verilmedi: iz, kendisine kalan genişliğe göre katlanır. Önce ilk sayfadan sonrakiler, gerektiği kadarı,
 * düğmenin arkasına geçer; iz başladığı ilk sayfayı ve bulunduğu son sayfaları tutar. İlk ve son sayfa düğmenin yanına
 * da sığmıyorsa uzun adlar aynı genişliğe kesilir, kısa ad olduğu gibi kalır.
 *
 * Aynı yol üç genişlikte: ilki örneğin genişliğinde, ötekiler en çok 480dp ve 240dp genişliğindeki çerçevelerde.
 * Ortadaki çerçevede aradaki sayfa düğmenin arkasındadır; dar çerçevede son sayfanın adı da kesilir. Telefonu dik tut
 * ya da bölünmüş ekranda pencereyi daralt: ilk iz de aynı sırayla katlanır.
 */
@DemoExample(DemoComponent.Breadcrumb, "Satıra sığmayan yol kendiliğinden katlanır", uses = ["LONG_PATH"])
@Composable
internal fun BreadcrumbFoldsByItself() {
    PantrixBreadcrumb(items = LONG_PATH, onSelect = {}, tagKey = "long")
    PantrixSurface(modifier = Modifier.width(480.dp), border = PantrixTheme.colors.divider) {
        PantrixBreadcrumb(
            items = LONG_PATH,
            onSelect = {},
            modifier = Modifier.padding(horizontal = PantrixTheme.spacing.md),
            tagKey = "long_medium"
        )
    }
    PantrixSurface(modifier = Modifier.width(240.dp), border = PantrixTheme.colors.divider) {
        PantrixBreadcrumb(
            items = LONG_PATH,
            onSelect = {},
            modifier = Modifier.padding(horizontal = PantrixTheme.spacing.md),
            tagKey = "long_narrow"
        )
    }
}

/**
 * Temanın zemini olmayan bir dolgunun üstünde iz. Renk verilmedi: dolgu, üstüne ne renkle yazıldığını söyler ve izin
 * tamamı, bağlantılar, ekrandaki sayfa ve işaretler, o renkle yazılır. Temanın bağlantı ve yazı renkleri temanın kendi
 * zeminleri içindir; burada bağlantı, ekrandaki sayfadan altındaki çizgiyle ayrılır.
 */
@DemoExample(DemoComponent.Breadcrumb, "Bir dolgunun üstünde")
@Composable
internal fun BreadcrumbOnAFill() {
    PantrixSurface(
        modifier = Modifier.fillMaxWidth(),
        color = PantrixTheme.colors.primary.color,
        shape = PantrixTheme.shapes.md
    ) {
        PantrixBreadcrumb(
            items = FOLDERS,
            onSelect = {},
            modifier = Modifier.padding(horizontal = PantrixTheme.spacing.md),
            maxItems = 3,
            tagKey = "filled"
        )
    }
}

/**
 * `textStyle` adların yazı stilidir: verilmeyen iz temanın `label` stiliyle yazılır. `style` ise ölçüleri verir:
 * `itemGap` bir adla yanındaki işaretin ve bir ikonla adının arası, `separatorSize` işaretin ve katlanmış sayfaların
 * düğmesinin, `iconSize` sayfanın kendi ikonunun boyu. Yalnızca verilen alanlar değişir.
 *
 * Ortadaki iz hiçbir şey verilmemiş hâlidir: 16dp'lik işaretler ve ikonlar, adlardan 4dp uzakta. Üstündeki küçük,
 * altındaki büyük yazılmış aynı izdir. Üçünün satırı da en az temanın dokunma hedefi kadar yüksektir.
 */
@DemoExample(DemoComponent.Breadcrumb, "Yazı stili ve ölçüler", uses = ["PLACES"])
@Composable
internal fun BreadcrumbTextStyleAndSizes() {
    PantrixBreadcrumb(
        items = PLACES,
        onSelect = {},
        textStyle = PantrixTheme.typography.footnote,
        style = BreadcrumbStyle(itemGap = 2.dp, separatorSize = 12.dp, iconSize = IconSizeRole.ExtraSmall),
        tagKey = "small"
    )
    PantrixBreadcrumb(items = PLACES, onSelect = {}, tagKey = "usual")
    PantrixBreadcrumb(
        items = PLACES,
        onSelect = {},
        textStyle = PantrixTheme.typography.callout,
        style = BreadcrumbStyle(itemGap = 8.dp, separatorSize = 20.dp, iconSize = IconSizeRole.Large),
        tagKey = "large"
    )
}

/**
 * Bir belge sayfasının başlığının üstündeki iz: bir satır yazı kadar alçak. `minHeight` satırın en az yüksekliğidir;
 * verilmezse temanın dokunma hedefidir. Daha alçak bir satırda da bir sayfanın yanına dokunmak ona ulaşır: tema küçük
 * bir hedefe dokunuş için düzende yer kaplamayan bir pay verir.
 *
 * Bağlantıların altı her zaman çizilidir: dokunarak kullanılan bir ekranda bağlantıyı yazıdan ayıran odur.
 */
@DemoExample(DemoComponent.Breadcrumb, "Bir başlığın üstünde, alçak", uses = ["PLACES"])
@Composable
internal fun BreadcrumbOverATitle() {
    Column {
        PantrixBreadcrumb(
            items = PLACES,
            onSelect = {},
            textStyle = PantrixTheme.typography.footnote,
            style = BreadcrumbStyle(minHeight = 20.dp),
            tagKey = "over_a_title"
        )
        PantrixText(text = PLACES.last().label, style = PantrixTheme.typography.headline)
    }
}

/**
 * `separator = BreadcrumbSeparator.Slash`: sayfaların arasında ok yerine, bir yolun yazıldığı gibi eğik çizgi durur.
 * Çizgi izin yazı stiliyle ve işaretlerin renginde yazılır, bir işaretin yerini (`separatorSize`) alır: iz, oklarla
 * katlandığı yerde katlanır. Ekran okuyucu onu da okumaz.
 *
 * Üstteki iz varsayılan oklarla, alttaki aynı sayfalarla eğik çizgilerle yazılmış.
 */
@DemoExample(DemoComponent.Breadcrumb, "Oklar yerine eğik çizgiler")
@Composable
internal fun BreadcrumbSlashes() {
    PantrixBreadcrumb(items = FOLDERS.take(3), onSelect = {}, tagKey = "chevrons")
    PantrixBreadcrumb(
        items = FOLDERS.take(3),
        onSelect = {},
        style = BreadcrumbStyle(separator = BreadcrumbSeparator.Slash),
        tagKey = "slashes"
    )
}

/**
 * `colors` bağlantıların (`link`), ekrandaki sayfanın (`current`) ve işaretlerin (`separator`) rengini ayrı ayrı alır;
 * verilmeyen temanınki kalır. Burada bağlantılar ve işaretler temanın hiçbir rolünde olmayan, uygulamanın kendi
 * morundadır; ekrandaki sayfa verilmedi ve temanın yazı renginde kaldı.
 *
 * Yazı `footnote`, işaretler 12dp ve adlardan 6dp uzakta: renk, yazı stili ve ölçüler birbirinden bağımsız verilir.
 */
@DemoExample(DemoComponent.Breadcrumb, "Kendi renkleri, küçük yazı ve küçük işaretlerle")
@Composable
internal fun BreadcrumbOwnColors() {
    val own = ownColors()
    PantrixBreadcrumb(
        items = FOLDERS.take(3),
        onSelect = {},
        textStyle = PantrixTheme.typography.footnote,
        style = BreadcrumbStyle(itemGap = 6.dp, separatorSize = 12.dp),
        colors = BreadcrumbColors(link = own.color, separator = own.color),
        tagKey = "own"
    )
}

/** İzin altındaki satır: yolu bir klasör uzatan düğme ve bulunulan klasörün adı. */
@Composable
private fun FolderControls(
    depth: Int,
    onDeeper: () -> Unit,
    tagKey: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixButton(
            text = "Alt klasöre in",
            onClick = onDeeper,
            variant = ButtonVariant.Soft,
            size = ButtonSize.Small,
            enabled = depth < FOLDERS.size,
            tagKey = tagKey
        )
        PantrixText(text = "Buradasın: ${FOLDERS[depth - 1].label}", color = PantrixTheme.colors.textSecondary)
    }
}

private val FOLDERS = listOf(
    BreadcrumbItem(key = "home", label = "Ana sayfa"),
    BreadcrumbItem(key = "documents", label = "Belgeler"),
    BreadcrumbItem(key = "projects", label = "Projeler"),
    BreadcrumbItem(key = "pantrix", label = "Pantrix"),
    BreadcrumbItem(key = "design", label = "Tasarım")
)

private val LONG_PATH = listOf(
    BreadcrumbItem(key = "home", label = "Ana sayfa"),
    BreadcrumbItem(key = "systems", label = "Tasarım sistemleri ve bileşen kitaplıkları"),
    BreadcrumbItem(key = "navigation", label = "Geniş ve dar pencereler için gezinme")
)

private val PLACES = listOf(
    BreadcrumbItem(key = "files", label = "Dosyalar", icon = PantrixIcons.Folder),
    BreadcrumbItem(key = "starred", label = "Yıldızlılar", icon = PantrixIcons.Star),
    BreadcrumbItem(key = "schedule", label = "Takvim", icon = PantrixIcons.Calendar)
)

package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.data.treeview.PantrixTreeView
import com.pantrixui.android.components.data.treeview.TreeNode
import com.pantrixui.android.components.data.treeview.TreeSelection
import com.pantrixui.android.components.data.treeview.TreeViewColors
import com.pantrixui.android.components.data.treeview.TreeViewStyle
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.delay

/**
 * Dalları açılıp kapanan bir hiyerarşi: klasörler ve dosyalar, kategoriler, bir belgenin başlıkları.
 *
 * Hangi dalların açık olduğu ekranın durumudur: ağaca açık dalların anahtarları verilir (`expanded`), bir dal
 * açılınca ya da kapanınca açık olması gereken yeni küme geri bildirilir (`onExpandedChange`). Hangi satırların
 * seçili olduğu da öyledir (`selected`, `onSelectionChange`). Ağaç kendiliğinden bir şey değiştirmez.
 *
 * - **Düğümler.** Bir `TreeNode`'un `key`'i her dilde aynıdır ve bir ağaçta iki düğüm aynı anahtarı taşımaz. Satırda
 *   önce `icon`, sonra `label`, sonunda kısa bir yazı (`trailing`: bir sayı, bir dosyanın boyu) durur.
 * - **Seçim.** `TreeSelection.None` satıra basınca dalı açar ya da kapatır. `Single` basılan satırı seçer;
 *   `Checkbox` satırın onay kutusunu işaretler. Seçim varken satırın başındaki ok kendi basışıyla dalı açıp kapatır.
 *   Bir dalın onay kutusu altındaki işaretlenebilen her şeyi işaretler, hepsi işaretliyse temizler; altındakilerin
 *   yalnızca bir kısmı işaretli olan dal bir çizgi gösterir. `onSelectionChange` işaretli bütün düğümleri verir.
 * - **Devre dışı.** `enabled = false` olan düğüm seçilemez ve işaretlenemez, soluk yazılır; dalı yine açılıp kapanır.
 * - **Açınca yükleme.** `hasChildren = true` ve çocukları henüz boş olan düğümün oku çizilir; açılınca ekran
 *   çocuklarını yükler. Anahtarı `loading`'deyken okun yerinde dönen bir gösterge durur.
 * - **Süzme.** `filter` boşluktan fazlasını tutarken ağaç adında onu taşıyan satırları ve onların durduğu dalları
 *   gösterir; bulunan harfler işaretlenir, büyük küçük harf temanın diline göre karşılaştırılır (Türkçede İ ile i, I
 *   ile ı). Bu dallar süzme boyunca açıktır, okuyucu yine kapatabilir. Aranan şeyi taşıyan düğümün altındakilerin
 *   hepsi görünür. Hiçbir şey bulunmazsa ağaç satır göstermez; ne söyleneceği ekranın işidir.
 * - **Kılavuz çizgileri.** `guides` açık her dalın okundan altındakilerin boyunca soluk bir çizgi indirir.
 * - **Klavye.** Takılı bir klavyede ağaç Tab için tek duraktır. Aşağı ve yukarı ok satırdan satıra, Home ve End ilk
 *   ve son satıra gider. Satır yönünde ok dalı açar, açık dalda ilk çocuğa gider; öteki ok açık dalı kapatır, başka bir
 *   satırda üstündeki dala gider. Bir harf o harfle başlayan sonraki satıra gider, `*` yanındaki bütün dalları açar.
 *   Enter ve Space satıra basar.
 * - **TalkBack.** Bir satır adını, sonundaki yazıyı, kapalı bir dalın kaç çocuğu olduğunu ve kaçıncı seviyede
 *   durduğunu temanın sözleriyle söyler; basışın ne yapacağı (seçmek, işaretlemek, açmak ya da kapatmak) sunulur, bir
 *   dal açık olup olmadığını söyler.
 * - **Bir satırın taşıdıkları.** `TreeNode.styledLabel` etiketi kendi biçimleriyle çizer; `TreeViewStyle`'ın
 *   `labelRole`'ü etiketleri başka bir yazıyla yazar; `trailing` her satırın sonuna bir şey çizer. Üçü de `Lazy Tree
 *   View` sayfasında gösterilir.
 * - **Boyut.** Ağaç verilen genişlik kadar geniş, açık satırları kadar uzundur ve kaydırmaz: kaydıran bir sayfada
 *   durur. Açık her satır kompoze edilir; binlerce açık satırı olan bir ağaç `PantrixLazyTreeView`'dür, yalnızca
 *   görünen satırlarını kurar. Bir dalın çocukları temanın hareketiyle gelip gider.
 * - **Ölçüler.** Satır bir liste satırıdır, 48dp: Android'in dokunma hedefinden alçak olmaz, stilde daha alçak
 *   istenen satır da 48dp'dir. Her seviye 24dp içeri girer.
 * - **Renk.** `TreeViewColors` dolguyu, yazıyı, seçili satırı, kılavuz çizgilerini ve bulunan harflerin zeminini
 *   verir. Dolgusu olmayan ağaç arkasındakinin üstünde durur ve bir dolgunun üstünde o dolgunun verdiği renkle yazılır.
 * - **Otomasyon.** `tagKey` ile ağaç `TreeView_<tagKey>`, bir satırı `TreeView_<tagKey>.Node_<key>`, oku
 *   `TreeView_<tagKey>.Twisty_<key>` olur. Basışlar düğümün anahtarıyla `expand`, `collapse`, `select`, `check` ve
 *   `uncheck` olarak bildirilir.
 */
@DemoPage(
    DemoComponent.TreeView,
    api = ["PantrixTreeView", "TreeNode", "TreeSelection", "TreeViewStyle", "TreeViewColors"]
)
internal object TreeViewDemo

/**
 * Bir projenin klasörleri ve dosyaları, biri seçili. Satıra basmak onu seçer; klasörün önündeki ok onu açar ya da
 * kapatır. Her dosyanın boyu satırın sonunda yazar. Açık klasörler ve seçilen dosya ekranın durumudur ve
 * `rememberSaveable` ile tutulur.
 */
@DemoExample(DemoComponent.TreeView, "Klasörler ve dosyalar", uses = ["PROJECT_FILES"])
@Composable
internal fun TreeViewFiles() {
    var open by rememberSaveable { mutableStateOf(setOf("app", "app/src")) }
    var chosen by rememberSaveable { mutableStateOf(setOf("app/src/App.kt")) }
    PantrixTreeView(
        nodes = PROJECT_FILES,
        expanded = open,
        onExpandedChange = { open = it },
        selection = TreeSelection.Single,
        selected = chosen,
        onSelectionChange = { chosen = it },
        tagKey = "files"
    )
    PantrixText(
        text = "Seçilen: ${chosen.firstOrNull() ?: "yok"}",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary
    )
}

/**
 * Onay kutularıyla izinler. Bir dalı işaretlemek altındaki her izni işaretler; altındakilerin bir kısmı işaretli
 * olan dal bir çizgi gösterir. "Kullanıcıları sil" devre dışıdır: işaretlenemez, dalı onu değiştirmez, ve onun
 * yüzünden Kullanıcılar dalı hiçbir zaman tam işaretli olmaz.
 */
@DemoExample(DemoComponent.TreeView, "Onay kutularıyla izinler", uses = ["PERMISSIONS"])
@Composable
internal fun TreeViewPermissions() {
    var open by rememberSaveable { mutableStateOf(setOf("users", "billing")) }
    var granted by rememberSaveable { mutableStateOf(setOf("billing.view")) }
    PantrixTreeView(
        nodes = PERMISSIONS,
        expanded = open,
        onExpandedChange = { open = it },
        selection = TreeSelection.Checkbox,
        selected = granted,
        onSelectionChange = { granted = it },
        tagKey = "permissions"
    )
    PantrixText(
        text = "İşaretli: ${granted.size}",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary
    )
}

/**
 * `filter` alana yazılanı adlarda arar: bulunan satırlar ve durdukları dallar görünür, bulunan harfler işaretlenir.
 * Büyük küçük harf temanın diline göre karşılaştırılır: Türkçede "ı" yazınca "Işıklandırma" bulunur. Kılavuz
 * çizgileri (`guides`) açık dalların altındakileri birbirine bağlar.
 */
@DemoExample(DemoComponent.TreeView, "Süzme ve kılavuz çizgileri", uses = ["CATEGORIES"])
@Composable
internal fun TreeViewFiltered() {
    val query = rememberTextFieldState()
    var open by rememberSaveable { mutableStateOf(setOf("home")) }
    PantrixTextField(
        state = query,
        modifier = Modifier.fillMaxWidth(),
        placeholder = "Kategorilerde ara",
        showClearButton = true,
        contentDescription = "Kategorilerde ara",
        tagKey = "category_search"
    )
    PantrixTreeView(
        nodes = CATEGORIES,
        expanded = open,
        onExpandedChange = { open = it },
        filter = query.text.toString(),
        guides = true,
        tagKey = "categories"
    )
}

/**
 * Açınca yüklenen dallar. Klasörlerin çocukları baştan bilinmez (`hasChildren = true`, `children` boş); bir klasör
 * açılınca ekran onu `loading`'e koyar ve çocuklarını yükler, bu sırada okun yerinde dönen bir gösterge durur. Burada
 * yükleme yarım saniye bekleyerek taklit edilir.
 */
@DemoExample(DemoComponent.TreeView, "Açınca yüklenen dallar", uses = ["lazyFolder"])
@Composable
internal fun TreeViewLazy() {
    var open by rememberSaveable { mutableStateOf(emptySet<String>()) }
    var loaded by rememberSaveable { mutableStateOf(emptyMap<String, Int>()) }
    var loading by rememberSaveable { mutableStateOf(emptySet<String>()) }
    LaunchedEffect(loading) {
        if (loading.isNotEmpty()) {
            delay(500)
            loaded = loaded + loading.associateWith { 3 }
            loading = emptySet()
        }
    }
    PantrixTreeView(
        nodes = listOf("documents" to "Belgeler", "pictures" to "Resimler", "music" to "Müzik").map { (key, label) ->
            lazyFolder(key, label, loaded)
        },
        expanded = open,
        onExpandedChange = { next ->
            loading = loading + (next - open).filter { it !in loaded }
            open = next
        },
        loading = loading,
        tagKey = "lazy"
    )
}

/**
 * Seçimi olmayan bir ağaç, bir belgenin başlıkları: satıra basmak bölümü açar ya da kapatır. Takılı bir klavyeyle
 * ağaca Tab ile gelinir; oklar satırlarda gezer, bir harf o harfle başlayan başlığa gider, `*` yanındaki bütün
 * bölümleri açar.
 */
@DemoExample(DemoComponent.TreeView, "Bir belgenin başlıkları", uses = ["OUTLINE"])
@Composable
internal fun TreeViewOutline() {
    var open by rememberSaveable { mutableStateOf(setOf("setup")) }
    PantrixTreeView(
        nodes = OUTLINE,
        expanded = open,
        onExpandedChange = { open = it },
        guides = true,
        tagKey = "outline"
    )
}

/**
 * Bir dolgunun üstünde ve kendi ölçüleriyle: ağacın dolgusu yoktur, birincil rolün yumuşak dolgusunun üstünde o
 * dolgunun verdiği renkle yazılır. `TreeViewStyle` satırları yükseltir ve girintiyi büyütür: bir satır 56dp, bir
 * seviye 32dp.
 */
@DemoExample(DemoComponent.TreeView, "Bir dolgunun üstünde, kendi ölçüleriyle", uses = ["OUTLINE"])
@Composable
internal fun TreeViewOnAFill() {
    var open by rememberSaveable { mutableStateOf(setOf("setup", "parts")) }
    PantrixSurface(color = PantrixTheme.colors.primary.container) {
        PantrixTreeView(
            nodes = OUTLINE,
            expanded = open,
            onExpandedChange = { open = it },
            guides = true,
            style = TreeViewStyle(rowHeight = 56.dp, indent = 32.dp),
            tagKey = "on_a_fill"
        )
    }
}

/**
 * Kendi renkleriyle: `TreeViewColors` ağacın zeminini, yazısını, seçili satırı, girinti çizgilerini ve aramada bulunan
 * yazıyı boyar. Burada seçili satır markanın değil bilginin rengindedir.
 */
@DemoExample(DemoComponent.TreeView, "Kendi renkleriyle", uses = ["PROJECT_FILES"])
@Composable
internal fun TreeViewOwnColors() {
    var open by rememberSaveable { mutableStateOf(setOf("app")) }
    var chosen by rememberSaveable { mutableStateOf(setOf("app/build.gradle.kts")) }
    PantrixTreeView(
        nodes = PROJECT_FILES,
        expanded = open,
        onExpandedChange = { open = it },
        selection = TreeSelection.Single,
        selected = chosen,
        onSelectionChange = { chosen = it },
        colors = TreeViewColors(
            selectedContainer = PantrixTheme.colors.info.container,
            selectedContent = PantrixTheme.colors.info.onContainer,
            guide = PantrixTheme.colors.info.color
        ),
        guides = true,
        tagKey = "info_files"
    )
}

/** Bir projenin klasörleri ve dosyaları. */
private val PROJECT_FILES = listOf(
    TreeNode(
        key = "app",
        label = "app",
        icon = PantrixIcons.Folder,
        children = listOf(
            TreeNode(
                key = "app/src",
                label = "src",
                icon = PantrixIcons.Folder,
                children = listOf(
                    TreeNode(key = "app/src/App.kt", label = "App.kt", trailing = "4 KB"),
                    TreeNode(key = "app/src/Theme.kt", label = "Theme.kt", trailing = "2 KB"),
                    TreeNode(key = "app/src/Screens.kt", label = "Screens.kt", trailing = "9 KB")
                )
            ),
            TreeNode(
                key = "app/test",
                label = "test",
                icon = PantrixIcons.Folder,
                children = listOf(TreeNode(key = "app/test/AppTest.kt", label = "AppTest.kt", trailing = "3 KB"))
            ),
            TreeNode(key = "app/build.gradle.kts", label = "build.gradle.kts", trailing = "1 KB")
        )
    ),
    TreeNode(
        key = "docs",
        label = "docs",
        icon = PantrixIcons.Folder,
        children = listOf(
            TreeNode(key = "docs/README.md", label = "README.md", trailing = "6 KB"),
            TreeNode(key = "docs/CHANGELOG.md", label = "CHANGELOG.md", trailing = "12 KB")
        )
    ),
    TreeNode(key = "settings.gradle.kts", label = "settings.gradle.kts", trailing = "1 KB")
)

/** Bir yönetim panelinin izinleri; kullanıcı silmek bu hesapta açılamaz. */
private val PERMISSIONS = listOf(
    TreeNode(
        key = "users",
        label = "Kullanıcılar",
        children = listOf(
            TreeNode(key = "users.view", label = "Kullanıcıları görüntüle"),
            TreeNode(key = "users.edit", label = "Kullanıcıları düzenle"),
            TreeNode(key = "users.delete", label = "Kullanıcıları sil", enabled = false)
        )
    ),
    TreeNode(
        key = "billing",
        label = "Faturalar",
        children = listOf(
            TreeNode(key = "billing.view", label = "Faturaları görüntüle"),
            TreeNode(key = "billing.pay", label = "Fatura öde"),
            TreeNode(key = "billing.refund", label = "İade et")
        )
    ),
    TreeNode(
        key = "settings",
        label = "Ayarlar",
        children = listOf(
            TreeNode(key = "settings.general", label = "Genel"),
            TreeNode(key = "settings.security", label = "Güvenlik")
        )
    )
)

/** Bir mağazanın kategorileri, ürün sayılarıyla. */
private val CATEGORIES = listOf(
    TreeNode(
        key = "home",
        label = "Ev ve yaşam",
        children = listOf(
            TreeNode(key = "home.kitchen", label = "Mutfak", trailing = "128"),
            TreeNode(key = "home.light", label = "Işıklandırma", trailing = "64"),
            TreeNode(key = "home.bath", label = "Banyo", trailing = "41")
        )
    ),
    TreeNode(
        key = "tech",
        label = "Elektronik",
        children = listOf(
            TreeNode(key = "tech.phone", label = "Telefon", trailing = "212"),
            TreeNode(
                key = "tech.computer",
                label = "Bilgisayar",
                children = listOf(
                    TreeNode(key = "tech.computer.laptop", label = "Dizüstü", trailing = "96"),
                    TreeNode(key = "tech.computer.desktop", label = "Masaüstü", trailing = "38"),
                    TreeNode(key = "tech.computer.tablet", label = "Tablet", trailing = "57")
                )
            )
        )
    ),
    TreeNode(
        key = "wear",
        label = "Giyim",
        children = listOf(
            TreeNode(key = "wear.women", label = "Kadın", trailing = "340"),
            TreeNode(key = "wear.men", label = "Erkek", trailing = "295"),
            TreeNode(key = "wear.inner", label = "İç giyim", trailing = "87")
        )
    )
)

/** Bir belgenin bölümleri ve alt bölümleri. */
private val OUTLINE = listOf(
    TreeNode(key = "intro", label = "Giriş"),
    TreeNode(
        key = "setup",
        label = "Kurulum",
        children = listOf(
            TreeNode(key = "setup.gradle", label = "Gradle"),
            TreeNode(key = "setup.theme", label = "Tema")
        )
    ),
    TreeNode(
        key = "parts",
        label = "Bileşenler",
        children = listOf(
            TreeNode(key = "parts.buttons", label = "Düğmeler"),
            TreeNode(
                key = "parts.data",
                label = "Veri",
                children = listOf(
                    TreeNode(key = "parts.data.table", label = "Tablo"),
                    TreeNode(key = "parts.data.tree", label = "Ağaç")
                )
            )
        )
    ),
    TreeNode(key = "faq", label = "Sık sorulanlar")
)

/**
 * Çocukları açılınca yüklenen bir klasör: [loaded] onun için kaç dosya yüklendiğini tutuyorsa o kadar dosya, yoksa
 * henüz hiçbir şey.
 */
private fun lazyFolder(
    key: String,
    label: String,
    loaded: Map<String, Int>
): TreeNode = TreeNode(
    key = key,
    label = label,
    icon = PantrixIcons.Folder,
    hasChildren = true,
    children = (1..(loaded[key] ?: 0)).map { TreeNode(key = "$key/$it", label = "$label $it") }
)

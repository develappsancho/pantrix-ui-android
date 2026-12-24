package com.pantrixui.android.demo.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixui.android.components.data.datatable.DataTableColors
import com.pantrixui.android.components.data.datatable.DataTableColumn
import com.pantrixui.android.components.data.datatable.DataTableExpansion
import com.pantrixui.android.components.data.datatable.DataTableLayout
import com.pantrixui.android.components.data.datatable.DataTableSort
import com.pantrixui.android.components.data.datatable.DataTableVariant
import com.pantrixui.android.components.data.datatable.PantrixDataTable
import com.pantrixui.android.components.data.datatable.comparator
import com.pantrixui.android.components.data.tag.PantrixTag
import com.pantrixui.android.components.data.tag.TagColors
import com.pantrixui.android.components.data.tag.TagTone
import com.pantrixui.android.components.data.tag.TagVariant
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Bir ürünün projeleri: her hücre düz yazıdan fazlasıdır. Proje kolonunda harfli bir karo, ad ve eş aralıklı paket
 * adı; cihaz türleri renkli noktalarla; örnekleme ve saklama birer etiketle; tarihin altında yaşı durur. Hücreye
 * herhangi bir içerik konur: `DataTableColumn`'un `cell`'i bir bileşimdir.
 *
 * Başlıklar küçük, aralıklı büyük harflerdir: yazı stili `headerTextStyle` ile verilir, başlıkların kendisi büyük
 * harfle yazılır (tablo bir başlığı kendiliğinden büyük harfe çevirmez: "ı" ile "i" her dilde aynı büyümez). Başlığın
 * arkasındaki şerit `DataTableColors.headerContainer`'dır.
 *
 * Pasif iki proje kapalıdır (`rowEnabled`): satırın gösterdiği her şey soluk çizilir. API anahtarı olmayan projede
 * sayının yanında bir uyarı işareti durur; rengin söylediğini adı da söyler.
 *
 * Dar bir ekranda tablo kayıtların listesine döner ve her proje `listContent` ile verilen kartla çizilir: üstte ad ve
 * durum, altında cihazlar ve anahtarlar, en altta etiketler ve tarih.
 */
@DemoExample(DemoComponent.DataTable, "Projeler: zengin hücreler ve kapalı satırlar")
@Composable
internal fun DataTableProjects() {
    val columns = remember { projectColumns() }
    PantrixDataTable(
        rows = SHOWCASE_PROJECTS,
        columns = columns,
        rowKey = { it.bundle },
        rowLabel = { it.name },
        rowEnabled = { it.active },
        listContent = { ProjectCard(it) },
        variant = DataTableVariant.Bordered,
        headerTextStyle = smallCapitals(),
        colors = DataTableColors(headerContainer = PantrixTheme.colors.surface, container = PantrixTheme.colors.surface),
        tagKey = "projects"
    )
}

/**
 * Bir uygulamanın çökme grupları: çok görülen en üstte. Sayı, kullanıcı ve son görülme kolonları sıralanır; başlıktaki
 * ok büyükten küçüğe aşağıyı, küçükten büyüğe yukarıyı gösterir. Her kolonun en büyük değeri kalın yazılır.
 *
 * Satırın sonundaki oka bas: çökmenin ayrıntısı satırın altında, tablonun genişliğinde açılır. Ok satırın sonunda
 * durur, kolonlar yana kaysa da yerinde kalır; başında durması istenirse stil söyler
 * (`DataTableStyle(expander = DataTableExpander.Start)`). Ayrıntıda yığın izi eş aralıklı bir blokta, yanında ileti
 * ve çökmenin en çok görüldüğü cihazlar vardır; geniş yerde yan yana, dar yerde alt alta dizilirler.
 *
 * Tablonun üstündeki başlık ve "kaç gruptan kaçı" yazısı araç çubuğundadır (`toolbar`). Dar bir ekranda her grup bir
 * karttır: istisnanın adı ve yeri, altında önem ve durum etiketleri, en altta sayılar.
 */
@DemoExample(DemoComponent.DataTable, "Çökme grupları: sıralama ve satırın ayrıntısı")
@Composable
internal fun DataTableCrashGroups() {
    var sort by remember { mutableStateOf(listOf(DataTableSort("count", descending = true))) }
    var open by remember { mutableStateOf(setOf(SHOWCASE_CRASHES.first().id)) }
    val columns = remember { crashColumns() }
    PantrixDataTable(
        rows = remember(sort) { SHOWCASE_CRASHES.sortedWith(sort.comparator(columns)) },
        columns = columns,
        rowKey = { it.id },
        rowLabel = { it.exception },
        sort = sort,
        onSortChange = { sort = it },
        expanded = open,
        onExpandedChange = { open = it },
        rowDetail = { CrashDetail(it) },
        toolbar = {
            ShowcaseTitle(
                title = "Çökme Grupları",
                note = "312 gruptan ${SHOWCASE_CRASHES.size} tanesi gösteriliyor",
                noteAtTheEnd = true
            )
        },
        listContent = { CrashCard(it) },
        variant = DataTableVariant.Bordered,
        headerTextStyle = smallCapitals(),
        colors = DataTableColors(headerContainer = PantrixTheme.colors.surface, container = PantrixTheme.colors.surface),
        tagKey = "crashes"
    )
}

/**
 * Yakalanan ağ istekleri. Durum kodu rengiyle, yöntem bir etiketle, adres eş aralıklı yazıyla durur; uzun adresin
 * başı ve sonu görünür, ortası kesilir. Süre kolonunda değerin yanında bir çubuk vardır: yavaş istek turuncu, hata
 * dönen istek kırmızıdır, ve yavaş olanın adresinin yanında "YAVAŞ" yazar.
 *
 * Araç çubuğundaki "Tablo" ve "Kartlar" düğmeleri düzeni seçer (`layout`): tablo her genişlikte tablodur ve
 * sığmayınca yana kayar; kartlar her genişlikte kayıtların listesidir. Dar bir pencerede örnek kartlarla açılır.
 *
 * Kartlarda her isteği `listContent` çizer: üstte durum kodu, yöntem ve sonuç; altında adres; onun altında boyut, ağ
 * ve zaman, sonda süre; en altta kaydın genişliğinde süre çubuğu. Kayıtların çerçevesi, aralarındaki çizgi, sondaki
 * ok ve açılan ayrıntı tablonundur: iki düzen aynı `rowDetail`'i gösterir, ve birinde açılan istek ötekinde de
 * açıktır.
 *
 * İstekler duruma, süreye, boyuta ve zamana göre sıralanır: başlığa basınca o kolona göre dizilirler, bir daha
 * basınca sıra ters döner, üçüncüsünde kalkar. Kartlarda başlık yoktur; sıralayan kolonların adları kayıtların
 * üstündeki şeritte durur ve aynı düğmelerdir. Bunu tablo yapar, örnek yalnızca `sort` ile `onSortChange`'i ve
 * kolonların `comparator`'ını verir. Her kolon hücresindeki yazıyla değil arkasındaki sayıyla karşılaştırır: yazı
 * olarak "412 KB", "84,1 KB"den önce gelirdi. Örnek en yeni istek üstte açılır.
 *
 * Şeritte ok yalnızca sıralı kolonun adının yanında durur. Adlar sığmazsa şerit yana kayar, taştığı uca doğru
 * solar ve sıralı olanın adı görünür yere gelir; dar bir telefonda dört ad yan yana sığar. Kaynak kolonu da sıralar,
 * ama yalnızca tabloda: kartlar kaynağı göstermez, ve `showInList = false` ile adı şeritte durmaz.
 *
 * Satırın ya da kaydın sonundaki ok isteğin tanımlayıcılarını ve adresin tamamını açar; adres seçilip kopyalanabilir.
 * Bir istek açılınca açık olan kapanır: `expansion = DataTableExpansion.Single` ile aynı anda tek satır açık durur.
 * Söylenmezse tablo açılan her satırı açık tutar.
 */
@DemoExample(DemoComponent.DataTable, "İstekler: tablo ya da kartlar")
@Composable
internal fun DataTableRequests() {
    val compact = PantrixTheme.window.widthClass == WindowWidthClass.Compact
    var cards by rememberSaveable(compact) { mutableStateOf(compact) }
    var sort by remember { mutableStateOf(listOf(DataTableSort("time", descending = true))) }
    var open by remember { mutableStateOf(setOf(SHOWCASE_REQUESTS.first().id)) }
    val columns = remember { requestColumns() }
    PantrixDataTable(
        rows = remember(sort) { SHOWCASE_REQUESTS.sortedWith(sort.comparator(columns)) },
        columns = columns,
        rowKey = { it.id },
        rowLabel = { it.url },
        sort = sort,
        onSortChange = { sort = it },
        expanded = open,
        onExpandedChange = { open = it },
        expansion = DataTableExpansion.Single,
        rowDetail = { RequestDetail(it) },
        toolbar = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.weight(1f)) {
                    ShowcaseTitle(
                        title = "İstekler",
                        note = "18.402 istekten ${SHOWCASE_REQUESTS.size} tanesi gösteriliyor"
                    )
                }
                PantrixSegmentButton(
                    options = remember {
                        listOf(
                            SegmentOption(value = false, label = "Tablo"),
                            SegmentOption(value = true, label = "Kartlar")
                        )
                    },
                    selected = cards,
                    onSelect = { cards = it },
                    fullWidth = false,
                    tagKey = "view"
                )
            }
        },
        listContent = { RequestCard(it) },
        variant = DataTableVariant.Bordered,
        layout = if (cards) DataTableLayout.List else DataTableLayout.Table,
        headerTextStyle = smallCapitals(),
        colors = DataTableColors(headerContainer = PantrixTheme.colors.surface, container = PantrixTheme.colors.surface),
        tagKey = "requests"
    )
}

// Üç tablonun ortak parçaları.

/** Başlıkların yazısı: küçük, aralıklı, orta kalınlıkta. Başlıklar büyük harfle yazılır. */
@Composable
private fun smallCapitals(): TextStyle =
    PantrixTheme.typography.caption.copy(fontWeight = FontWeight.Medium, letterSpacing = 0.8.sp)

/**
 * Araç çubuğundaki başlık ve sessiz notu: not başlığın yanında durur, ya da [noteAtTheEnd] ile çubuğun sonunda. Dar
 * yerde not başlığın altına iner.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShowcaseTitle(
    title: String,
    note: String,
    noteAtTheEnd: Boolean = false
) {
    FlowRow(
        modifier = Modifier.padding(vertical = 4.dp).then(if (noteAtTheEnd) Modifier.fillMaxWidth() else Modifier),
        horizontalArrangement = if (noteAtTheEnd) Arrangement.SpaceBetween else Arrangement.spacedBy(12.dp),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        PantrixText(text = title, style = PantrixTheme.typography.title)
        PantrixText(text = note, style = PantrixTheme.typography.footnote, color = PantrixTheme.colors.textSecondary)
    }
}

/** Bir ayrıntının bölüm adı: başlıkların yazısıyla. */
@Composable
private fun SectionLabel(text: String) {
    PantrixText(text = text, style = smallCapitals(), color = PantrixTheme.colors.textSecondary)
}

/** Küçük, renkli bir nokta: bir cihaz türü, bir durum. */
@Composable
private fun ShowcaseDot(color: Color) {
    Box(modifier = Modifier.size(8.dp).background(color, CircleShape))
}

/** "4 dk önce", "2 sa önce": bir şeyin ne kadar önce olduğu. */
private fun ago(minutes: Int): String = if (minutes < 60) "$minutes dk önce" else "${minutes / 60} sa önce"

/** Bir sayı, binlikleri bölünmez bir boşlukla ayrılmış: her dilde ve sağdan sola da aynı okunur. 4812, "4 812" olur. */
private fun grouped(number: Int): String =
    number.toString().reversed().chunked(3).joinToString(separator = NO_BREAK_SPACE.toString()).reversed()

/** Sayının parçalarını bir arada tutan boşluk: düz bir boşluk, sağdan sola bir satırda onların yerini değiştirir. */
private const val NO_BREAK_SPACE = '\u00A0'

// Projeler.

/** Bir projenin uygulamasının çalıştığı cihaz türü. */
private enum class ShowcaseDevice(val label: String) {
    Phone("Telefon"),
    Tablet("Tablet"),
    Watch("Saat")
}

/** Bir projenin karosunun rengi: temanın rollerinden biri. */
private enum class ShowcaseTint {
    Blue,
    Green,
    Orange,
    Neutral
}

private data class ShowcaseProject(
    val name: String,
    val bundle: String,
    val devices: List<ShowcaseDevice>,
    val apiKeys: Int,
    val sampling: Int,
    val retentionDays: Int,
    val active: Boolean,
    val created: String,
    val age: String,
    val tint: ShowcaseTint
)

private fun projectColumns(): List<DataTableColumn<ShowcaseProject>> = listOf(
    DataTableColumn(key = "project", header = "PROJE", weight = 2.2f, minWidth = 230.dp) { ProjectName(it) },
    DataTableColumn(key = "device", header = "CİHAZ", weight = 1.2f, minWidth = 160.dp) { Devices(it.devices) },
    DataTableColumn(key = "keys", header = "API ANAHTARI", width = 124.dp, alignment = Alignment.End) {
        ApiKeys(it.apiKeys)
    },
    DataTableColumn(key = "sampling", header = "ÖRNEKLEME VE SAKLAMA", width = 208.dp) { SamplingAndRetention(it) },
    DataTableColumn(key = "status", header = "DURUM", width = 116.dp) { ActivePill(it.active) },
    DataTableColumn(key = "created", header = "OLUŞTURULMA", width = 132.dp, alignment = Alignment.End) { Created(it) }
)

/** Harfli karo, projenin adı ve altında paket adı. */
@Composable
private fun ProjectName(project: ShowcaseProject) {
    val role = when (project.tint) {
        ShowcaseTint.Blue -> PantrixTheme.colors.primary
        ShowcaseTint.Green -> PantrixTheme.colors.success
        ShowcaseTint.Orange -> PantrixTheme.colors.warning
        ShowcaseTint.Neutral -> PantrixTheme.colors.neutral
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(36.dp).background(role.container, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            PantrixText(
                text = project.name.substringAfter(' ').take(1),
                style = PantrixTheme.typography.label.copy(fontWeight = FontWeight.Bold),
                color = role.onContainer
            )
        }
        Column {
            PantrixText(
                text = project.name,
                style = PantrixTheme.typography.label.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1
            )
            PantrixText(
                text = project.bundle,
                style = PantrixTheme.typography.code,
                color = PantrixTheme.colors.textSecondary,
                maxLines = 1
            )
        }
    }
}

/**
 * Projenin cihaz türleri: ikiye kadar her biri noktası ve adıyla, daha çoğu sayısı ve noktalarıyla. Noktaların ne
 * olduğunu ekran okuyucuya adları söyler.
 */
@Composable
private fun Devices(devices: List<ShowcaseDevice>) {
    val names = devices.joinToString { it.label }
    Row(
        modifier = Modifier.semantics { contentDescription = names },
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (devices.size > 2) PantrixText(text = "${devices.size}")
        devices.forEach { device ->
            val color = when (device) {
                ShowcaseDevice.Phone -> PantrixTheme.colors.success.color
                ShowcaseDevice.Tablet -> PantrixTheme.colors.primary.color
                ShowcaseDevice.Watch -> PantrixTheme.colors.warning.color
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                ShowcaseDot(color)
                if (devices.size <= 2) PantrixText(text = device.label, maxLines = 1)
            }
        }
    }
}

/** API anahtarlarının sayısı; hiç yoksa yanında bir uyarı. */
@Composable
private fun ApiKeys(count: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        PantrixText(text = "$count", style = PantrixTheme.typography.label.copy(fontWeight = FontWeight.Bold))
        if (count == 0) {
            PantrixIcon(
                imageVector = PantrixIcons.Warning,
                contentDescription = "Anahtar yok",
                size = 16.dp,
                tint = PantrixTheme.colors.warning.color
            )
        }
    }
}

/** Örnekleme oranı ve saklama süresi: tam örnekleme yeşil, kısmi turuncu; uzun saklama mavi, kısa nötr. */
@Composable
private fun SamplingAndRetention(project: ShowcaseProject) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        PantrixTag(
            text = "%${project.sampling}",
            tone = if (project.sampling == 100) TagTone.Success else TagTone.Warning
        )
        PantrixTag(
            text = "${project.retentionDays} gün",
            tone = if (project.retentionDays >= 90) TagTone.Info else TagTone.Neutral,
            icon = PantrixIcons.Inbox
        )
    }
}

@Composable
private fun ActivePill(active: Boolean) {
    PantrixTag(
        text = if (active) "Aktif" else "Pasif",
        tone = if (active) TagTone.Success else TagTone.Neutral,
        dot = true
    )
}

/** Oluşturulduğu gün ve altında yaşı. */
@Composable
private fun Created(project: ShowcaseProject) {
    Column(horizontalAlignment = Alignment.End) {
        PantrixText(text = project.created, maxLines = 1)
        PantrixText(
            text = project.age,
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary,
            maxLines = 1
        )
    }
}

/** Dar ekranda bir proje: üstte ad ve durum, altında cihazlar ve anahtarlar, en altta etiketler ve tarih. */
@Composable
private fun ProjectCard(project: ShowcaseProject) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.weight(1f)) { ProjectName(project) }
            ActivePill(project.active)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.weight(1f)) { Devices(project.devices) }
            PantrixText(
                text = "API anahtarı",
                style = PantrixTheme.typography.footnote,
                color = PantrixTheme.colors.textSecondary
            )
            ApiKeys(project.apiKeys)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            SamplingAndRetention(project)
            PantrixText(
                text = "${project.created} · ${project.age}",
                modifier = Modifier.weight(1f),
                style = PantrixTheme.typography.footnote,
                color = PantrixTheme.colors.textSecondary,
                textAlign = TextAlign.End,
                maxLines = 1
            )
        }
    }
}

private val SHOWCASE_PROJECTS = listOf(
    ShowcaseProject(
        name = "Pantrix Shop",
        bundle = "io.pantrix.shop",
        devices = listOf(ShowcaseDevice.Phone, ShowcaseDevice.Tablet),
        apiKeys = 4,
        sampling = 100,
        retentionDays = 90,
        active = true,
        created = "12 Mar 2024",
        age = "18 ay",
        tint = ShowcaseTint.Blue
    ),
    ShowcaseProject(
        name = "Pantrix Seller",
        bundle = "io.pantrix.seller",
        devices = listOf(ShowcaseDevice.Phone, ShowcaseDevice.Tablet),
        apiKeys = 3,
        sampling = 100,
        retentionDays = 90,
        active = true,
        created = "4 Haz 2024",
        age = "15 ay",
        tint = ShowcaseTint.Green
    ),
    ShowcaseProject(
        name = "Pantrix Courier",
        bundle = "io.pantrix.courier",
        devices = listOf(ShowcaseDevice.Phone),
        apiKeys = 2,
        sampling = 10,
        retentionDays = 30,
        active = true,
        created = "22 Eyl 2024",
        age = "11 ay",
        tint = ShowcaseTint.Orange
    ),
    ShowcaseProject(
        name = "Pantrix Watch",
        bundle = "io.pantrix.watch",
        devices = listOf(ShowcaseDevice.Watch),
        apiKeys = 2,
        sampling = 100,
        retentionDays = 30,
        active = true,
        created = "8 Oca 2025",
        age = "8 ay",
        tint = ShowcaseTint.Blue
    ),
    ShowcaseProject(
        name = "Pantrix Pay",
        bundle = "io.pantrix.pay",
        devices = listOf(ShowcaseDevice.Phone, ShowcaseDevice.Tablet, ShowcaseDevice.Watch),
        apiKeys = 2,
        sampling = 10,
        retentionDays = 90,
        active = true,
        created = "14 Şub 2025",
        age = "6 ay",
        tint = ShowcaseTint.Blue
    ),
    ShowcaseProject(
        name = "Pantrix Ops Console",
        bundle = "io.pantrix.ops",
        devices = listOf(ShowcaseDevice.Tablet),
        apiKeys = 1,
        sampling = 10,
        retentionDays = 30,
        active = true,
        created = "3 Nis 2025",
        age = "5 ay",
        tint = ShowcaseTint.Blue
    ),
    ShowcaseProject(
        name = "Pantrix Labs Sandbox",
        bundle = "io.pantrix.labs.sandbox",
        devices = listOf(ShowcaseDevice.Phone),
        apiKeys = 0,
        sampling = 10,
        retentionDays = 30,
        active = false,
        created = "27 May 2025",
        age = "3 ay",
        tint = ShowcaseTint.Neutral
    ),
    ShowcaseProject(
        name = "Pantrix Kiosk",
        bundle = "io.pantrix.kiosk",
        devices = listOf(ShowcaseDevice.Tablet),
        apiKeys = 0,
        sampling = 100,
        retentionDays = 30,
        active = false,
        created = "19 Ağu 2025",
        age = "3 hafta",
        tint = ShowcaseTint.Neutral
    )
)

// Çökme grupları.

private enum class ShowcaseSeverity(val label: String) {
    Fatal("Ölümcül"),
    Anr("ANR"),
    NonFatal("Ölümcül değil")
}

private enum class ShowcaseCrashStatus(val label: String) {
    Open("Açık"),
    Investigating("İnceleniyor"),
    Resolved("Çözüldü"),
    Ignored("Yok sayıldı")
}

private data class ShowcaseCrash(
    val id: String,
    val exception: String,
    val location: String,
    val count: Int,
    val users: Int,
    val severity: ShowcaseSeverity,
    val status: ShowcaseCrashStatus,
    val seenMinutes: Int,
    val message: String
)

private fun crashColumns(): List<DataTableColumn<ShowcaseCrash>> {
    val mostCount = SHOWCASE_CRASHES.maxOf { it.count }
    val mostUsers = SHOWCASE_CRASHES.maxOf { it.users }
    return listOf(
        DataTableColumn(key = "exception", header = "İSTİSNA", weight = 3f, minWidth = 300.dp) { CrashName(it) },
        DataTableColumn(
            key = "count",
            header = "SAYI",
            width = 104.dp,
            alignment = Alignment.End,
            comparator = compareBy { it.count }
        ) { Amount(it.count, strong = it.count == mostCount) },
        DataTableColumn(
            key = "users",
            header = "KULLANICI",
            width = 124.dp,
            alignment = Alignment.End,
            comparator = compareBy { it.users }
        ) { Amount(it.users, strong = it.users == mostUsers) },
        DataTableColumn(key = "severity", header = "ÖNEM", width = 136.dp) { SeverityPill(it.severity) },
        DataTableColumn(key = "status", header = "DURUM", width = 148.dp) { CrashStatusPill(it.status) },
        DataTableColumn(
            key = "seen",
            header = "SON GÖRÜLME",
            width = 148.dp,
            alignment = Alignment.End,
            // Son görülen önce: az dakika, "büyük" olandır.
            comparator = compareByDescending { it.seenMinutes }
        ) { PantrixText(text = ago(it.seenMinutes), color = PantrixTheme.colors.textSecondary, maxLines = 1) }
    )
}

/** İstisnanın adı eş aralıklı yazıyla, altında görüldüğü yer. */
@Composable
private fun CrashName(crash: ShowcaseCrash) {
    Column {
        PantrixText(text = crash.exception, style = PantrixTheme.typography.code, maxLines = 1)
        PantrixText(
            text = crash.location,
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary,
            maxLines = 1
        )
    }
}

/** Bir sayı; kolonunun en büyüğüyse kalın. */
@Composable
private fun Amount(
    number: Int,
    strong: Boolean
) {
    PantrixText(
        text = grouped(number),
        style = PantrixTheme.typography.label.copy(fontWeight = if (strong) FontWeight.Bold else FontWeight.Medium),
        maxLines = 1
    )
}

@Composable
private fun SeverityPill(severity: ShowcaseSeverity) {
    val tone = when (severity) {
        ShowcaseSeverity.Fatal -> TagTone.Danger
        ShowcaseSeverity.Anr -> TagTone.Info
        ShowcaseSeverity.NonFatal -> TagTone.Warning
    }
    PantrixTag(text = severity.label, tone = tone)
}

/**
 * Durum: sessiz, çerçeveli bir etiket. Yazısı sayfanın yazısı, çerçevesi ayırıcı çizginin renginde; durumu yalnızca
 * noktanın rengi söyler, kalabalık bir tabloda göze batmasın diye.
 */
@Composable
private fun CrashStatusPill(status: ShowcaseCrashStatus) {
    val colors = PantrixTheme.colors
    val tone = when (status) {
        ShowcaseCrashStatus.Open, ShowcaseCrashStatus.Ignored -> TagTone.Neutral
        ShowcaseCrashStatus.Investigating -> TagTone.Primary
        ShowcaseCrashStatus.Resolved -> TagTone.Success
    }
    PantrixTag(
        text = status.label,
        tone = tone,
        variant = TagVariant.Outline,
        dot = true,
        colors = TagColors(
            content = colors.textPrimary,
            border = colors.divider,
            dot = if (status == ShowcaseCrashStatus.Ignored) colors.disabledContent else Color.Unspecified
        )
    )
}

/**
 * Bir çökmenin ayrıntısı: yığın izi ve yapılacaklar bir yanda, ileti ve cihazlar öteki yanda. İki yan, geniş yerde
 * yan yana, sığmadıklarında alt alta durur.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CrashDetail(crash: ShowcaseCrash) {
    val report = LocalExampleEvents.current
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            modifier = Modifier.weight(1.4f).widthIn(min = 300.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionLabel("YIĞIN İZİ")
            StackFrames(crash)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                PantrixButton(
                    text = "Ayrıntıları göster",
                    onClick = { report("${crash.exception}: ayrıntılar istendi") },
                    variant = ButtonVariant.Outline,
                    size = ButtonSize.Small,
                    tagKey = "details_${crash.id}"
                )
                PantrixButton(
                    text = "Yok say",
                    onClick = { report("${crash.exception}: yok sayıldı") },
                    variant = ButtonVariant.Text,
                    size = ButtonSize.Small,
                    leadingIcon = { PantrixIcon(imageVector = PantrixIcons.EyeOff, contentDescription = null) },
                    tagKey = "ignore_${crash.id}"
                )
            }
        }
        Column(modifier = Modifier.weight(1f).widthIn(min = 260.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionLabel("İLETİ")
            PantrixText(text = crash.message)
            Spacer(Modifier.height(4.dp))
            SectionLabel("CİHAZ")
            SHOWCASE_DEVICES.forEach { (device, share) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PantrixText(text = device, modifier = Modifier.weight(1f), maxLines = 1)
                    PantrixText(text = "%$share", color = PantrixTheme.colors.textSecondary)
                }
            }
        }
    }
}

/** Yığın izinin ilk üç satırı, eş aralıklı yazıyla, kendi yumuşak dolgusunda. */
@Composable
private fun StackFrames(crash: ShowcaseCrash) {
    val colors = PantrixTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.neutral.container, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val owner = crash.location.substringBeforeLast('.').substringAfterLast('.')
        listOf(
            "${crash.location} ($owner.kt:184)",
            "androidx.recyclerview.widget.RecyclerView\$Adapter.bindViewHolder (RecyclerView.java:7532)",
            "com.pantrix.checkout.CartLineAdapter.submitList (CartLineAdapter.kt:61)"
        ).forEach { frame ->
            PantrixText(
                text = "at $frame",
                style = PantrixTheme.typography.code,
                color = colors.neutral.onContainer,
                maxLines = 1
            )
        }
    }
}

/** Dar ekranda bir çökme grubu: adı ve yeri, altında etiketler ve son görülme, en altta sayılar. */
@Composable
private fun CrashCard(crash: ShowcaseCrash) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CrashName(crash)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            SeverityPill(crash.severity)
            CrashStatusPill(crash.status)
            PantrixText(
                text = ago(crash.seenMinutes),
                modifier = Modifier.weight(1f),
                style = PantrixTheme.typography.footnote,
                color = PantrixTheme.colors.textSecondary,
                textAlign = TextAlign.End,
                maxLines = 1
            )
        }
        PantrixText(
            text = "${grouped(crash.count)} çökme · ${grouped(crash.users)} kullanıcı",
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary
        )
    }
}

private val SHOWCASE_DEVICES = listOf(
    "Samsung Galaxy A54 · Android 13" to 41,
    "Xiaomi Redmi Note 12 · Android 12" to 23,
    "Samsung Galaxy S21 · Android 14" to 11
)

private val SHOWCASE_CRASHES = listOf(
    ShowcaseCrash(
        id = "npe",
        exception = "java.lang.NullPointerException",
        location = "com.pantrix.checkout.CartFragment.onBindViewHolder",
        count = 4812,
        users = 1204,
        severity = ShowcaseSeverity.Fatal,
        status = ShowcaseCrashStatus.Open,
        seenMinutes = 4,
        message = "Attempt to invoke virtual method 'java.lang.String com.pantrix.model.CartLine.getSku()' on a " +
            "null object reference"
    ),
    ShowcaseCrash(
        id = "ise",
        exception = "java.lang.IllegalStateException",
        location = "com.pantrix.payment.PaymentSheet.commitTransaction",
        count = 2966,
        users = 884,
        severity = ShowcaseSeverity.Fatal,
        status = ShowcaseCrashStatus.Investigating,
        seenMinutes = 12,
        message = "Can not perform this action after onSaveInstanceState"
    ),
    ShowcaseCrash(
        id = "anr_input",
        exception = "ANR: Input dispatching timed out",
        location = "com.pantrix.home.HomeActivity.onCreate",
        count = 2184,
        users = 1912,
        severity = ShowcaseSeverity.Anr,
        status = ShowcaseCrashStatus.Open,
        seenMinutes = 21,
        message = "Input dispatching timed out: waited 5008ms for MotionEvent"
    ),
    ShowcaseCrash(
        id = "index",
        exception = "java.lang.IndexOutOfBoundsException",
        location = "com.pantrix.gallery.ProductGalleryAdapter.getItem",
        count = 1740,
        users = 662,
        severity = ShowcaseSeverity.Fatal,
        status = ShowcaseCrashStatus.Open,
        seenMinutes = 38,
        message = "Index 5 out of bounds for length 5"
    ),
    ShowcaseCrash(
        id = "cme",
        exception = "java.util.ConcurrentModificationException",
        location = "com.pantrix.sync.OrderSyncWorker.doWork",
        count = 1402,
        users = 517,
        severity = ShowcaseSeverity.NonFatal,
        status = ShowcaseCrashStatus.Investigating,
        seenMinutes = 52,
        message = "java.util.ArrayList\$Itr.checkForComodification"
    ),
    ShowcaseCrash(
        id = "sqlite_full",
        exception = "android.database.sqlite.SQLiteFullException",
        location = "com.pantrix.data.CatalogDao.insertAll",
        count = 1118,
        users = 396,
        severity = ShowcaseSeverity.Fatal,
        status = ShowcaseCrashStatus.Open,
        seenMinutes = 60,
        message = "database or disk is full (code 13 SQLITE_FULL)"
    ),
    ShowcaseCrash(
        id = "oom",
        exception = "java.lang.OutOfMemoryError",
        location = "com.pantrix.media.ImageLoader.decodeBitmap",
        count = 964,
        users = 802,
        severity = ShowcaseSeverity.Fatal,
        status = ShowcaseCrashStatus.Open,
        seenMinutes = 75,
        message = "Failed to allocate a 48771084 byte allocation with 16777216 free bytes"
    ),
    ShowcaseCrash(
        id = "bad_token",
        exception = "android.view.WindowManager\$BadTokenException",
        location = "com.pantrix.checkout.CheckoutDialog.show",
        count = 812,
        users = 254,
        severity = ShowcaseSeverity.Fatal,
        status = ShowcaseCrashStatus.Resolved,
        seenMinutes = 120,
        message = "Unable to add window -- token android.os.BinderProxy is not valid; is your activity running?"
    ),
    ShowcaseCrash(
        id = "http_503",
        exception = "retrofit2.HttpException: HTTP 503",
        location = "com.pantrix.network.ApiClient.execute",
        count = 704,
        users = 611,
        severity = ShowcaseSeverity.NonFatal,
        status = ShowcaseCrashStatus.Investigating,
        seenMinutes = 135,
        message = "HTTP 503 Service Unavailable"
    ),
    ShowcaseCrash(
        id = "anr_broadcast",
        exception = "ANR: Broadcast of Intent",
        location = "com.pantrix.push.NotificationReceiver.onReceive",
        count = 596,
        users = 428,
        severity = ShowcaseSeverity.Anr,
        status = ShowcaseCrashStatus.Open,
        seenMinutes = 180,
        message = "Broadcast of Intent { act=com.google.android.c2dm.intent.RECEIVE } timed out"
    ),
    ShowcaseCrash(
        id = "security",
        exception = "java.lang.SecurityException",
        location = "com.pantrix.location.StorePickerFragment.requestFix",
        count = 431,
        users = 158,
        severity = ShowcaseSeverity.NonFatal,
        status = ShowcaseCrashStatus.Ignored,
        seenMinutes = 300,
        message = "Client must have ACCESS_FINE_LOCATION permission to request PRIORITY_HIGH_ACCURACY locations"
    ),
    ShowcaseCrash(
        id = "kotlin_npe",
        exception = "kotlin.KotlinNullPointerException",
        location = "com.pantrix.profile.AddressBookViewModel.select",
        count = 388,
        users = 141,
        severity = ShowcaseSeverity.Fatal,
        status = ShowcaseCrashStatus.Open,
        seenMinutes = 360,
        message = "Required value was null"
    )
)

// İstekler.

private data class ShowcaseRequest(
    val id: String,
    val status: Int,
    val method: String,
    val url: String,
    val source: String,
    val millis: Int,
    val bytes: Int,
    val minutes: Int,
    val network: String = "Wi-Fi"
) {
    /** İki saniyeden uzun süren istek yavaştır. */
    val slow: Boolean get() = millis >= 2000

    /** 4xx ya da 5xx dönen istek başarısızdır. */
    val failed: Boolean get() = status >= 400
}

/**
 * İsteklerin kolonları. Durum, süre, boyut ve zaman sıralar, her biri kendi sayısıyla: durum koduyla, milisaniyeyle,
 * baytla, dakikayla. Kaynak yazısıyla sıralar ve listede yoktur: kartın göstermediği bir değerle kartlar sıralanmaz.
 * Sıralayan başlık okuna da yer tutar: o kolonlar adları kesilmesin diye biraz geniştir.
 */
private fun requestColumns(): List<DataTableColumn<ShowcaseRequest>> = listOf(
    DataTableColumn(
        key = "status",
        header = "DURUM",
        width = 104.dp,
        comparator = compareBy { it.status }
    ) { StatusCode(it.status) },
    DataTableColumn(key = "request", header = "İSTEK", weight = 3f, minWidth = 280.dp) { RequestLine(it) },
    DataTableColumn.text(
        key = "source",
        header = "KAYNAK",
        width = 164.dp,
        sortable = true,
        showInList = false
    ) { it.source },
    DataTableColumn(
        key = "duration",
        header = "SÜRE",
        width = 168.dp,
        comparator = compareBy { it.millis }
    ) { Duration(it) },
    DataTableColumn.text(
        key = "size",
        header = "BOYUT",
        width = 104.dp,
        alignment = Alignment.End,
        comparator = compareBy { it.bytes }
    ) { size(it) },
    DataTableColumn(
        key = "time",
        header = "ZAMAN",
        width = 112.dp,
        alignment = Alignment.End,
        // Yeni olan "büyük"tür: az dakika önce olan sırada sonra gelir.
        comparator = compareByDescending { it.minutes }
    ) { PantrixText(text = ago(it.minutes), color = PantrixTheme.colors.textSecondary, maxLines = 1) }
)

/** Durum kodu, rengiyle: 2xx yeşil, 4xx turuncu, 5xx kırmızı. */
@Composable
private fun StatusCode(status: Int) {
    val colors = PantrixTheme.colors
    val color = when {
        status >= 500 -> colors.danger.color
        status >= 400 -> colors.warning.color
        else -> colors.success.color
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        ShowcaseDot(color)
        PantrixText(text = "$status", style = PantrixTheme.typography.code, color = color, maxLines = 1)
    }
}

@Composable
private fun MethodPill(method: String) {
    val tone = when (method) {
        "POST" -> TagTone.Success
        "DELETE" -> TagTone.Danger
        else -> TagTone.Info
    }
    PantrixTag(text = method, tone = tone)
}

/** Yöntem, adres ve yavaşsa etiketi. */
@Composable
private fun RequestLine(request: ShowcaseRequest) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        MethodPill(request.method)
        Address(url = request.url, tail = URL_TAIL, modifier = Modifier.weight(1f))
        if (request.slow) PantrixTag(text = "YAVAŞ", tone = TagTone.Warning)
    }
}

/**
 * Bir adres, tek satırda. Sığmayan adres ortasından kesilir: sonundaki [tail] harf her zaman görünür, başı kalan
 * yere sığdığı kadar ve üç noktayla biter. Uzun bir adreste ayırt edici olan çoğu zaman sonundaki sorgudur. Sığan
 * adres olduğu gibi yazılır, ve iki parça ekran okuyucuya tek adres olarak okunur.
 */
@Composable
private fun Address(
    url: String,
    tail: Int,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.semantics(mergeDescendants = true) {}) {
        PantrixText(
            text = url.dropLast(tail),
            modifier = Modifier.weight(1f, fill = false),
            style = PantrixTheme.typography.code,
            maxLines = 1
        )
        PantrixText(text = url.takeLast(tail), style = PantrixTheme.typography.code, maxLines = 1)
    }
}

/** Bir isteğin süresi, yazıyla: bir saniyeden kısaysa milisaniye, uzunsa saniye. */
private fun duration(request: ShowcaseRequest): String = if (request.millis < 1000) {
    "${request.millis} ms"
} else {
    "${request.millis / 1000},${(request.millis % 1000 / 10).toString().padStart(2, '0')} sn"
}

/** Bir isteğin boyutu, yazıyla: yüz kilobaytın altında bir ondalıkla, üstünde tam sayıyla. Boş yanıt "0 B"dir. */
private fun size(request: ShowcaseRequest): String {
    val tenths = request.bytes / 100
    return when {
        request.bytes == 0 -> "0 B"
        tenths < 1000 -> "${tenths / 10},${tenths % 10} KB"
        else -> "${tenths / 10} KB"
    }
}

/** Süre ve yanında çubuğu: tablonun süre hücresi. */
@Composable
private fun Duration(request: ShowcaseRequest) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        PantrixText(
            text = duration(request),
            modifier = Modifier.width(64.dp),
            style = PantrixTheme.typography.label.copy(fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.End,
            maxLines = 1
        )
        DurationBar(request = request, modifier = Modifier.weight(1f))
    }
}

/** En uzun isteğe oranla dolan bir çubuk: yavaş istek turuncu, hata dönen kırmızı, ötekiler mavi. */
@Composable
private fun DurationBar(
    request: ShowcaseRequest,
    modifier: Modifier = Modifier,
    height: Dp = 4.dp
) {
    val colors = PantrixTheme.colors
    val fill = when {
        request.slow -> colors.warning.color
        request.failed -> colors.danger.color
        else -> colors.primary.color
    }
    Box(modifier = modifier.height(height).background(colors.neutral.container, CircleShape)) {
        Box(
            modifier = Modifier
                .fillMaxWidth((request.millis / LONGEST_MILLIS).coerceIn(0.06f, 1f))
                .height(height)
                .background(fill, CircleShape)
        )
    }
}

/**
 * Bir isteğin ayrıntısı: tanımlayıcıları kenarlı bir kutuda, geniş yerde üçer üçer, dar yerde alt alta ve kutunun
 * genişliğinde; altında adresin tamamı, seçilip kopyalanabilir. Tablonun açılan satırı da listenin açılan kaydı da
 * bunu gösterir.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RequestDetail(request: ShowcaseRequest) {
    val colors = PantrixTheme.colors
    val box = RoundedCornerShape(12.dp)
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel("TANIMLAYICILAR")
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.neutral.container, box)
                .border(1.dp, colors.divider, box)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            maxItemsInEachRow = 3
        ) {
            listOf(
                "İstek" to request.id,
                "İz" to "4bf92f3577b34da6",
                "Oturum" to "ses_a3f21c4d",
                "Kullanıcı" to "u_84f21a",
                "Cihaz" to "dev_9c14be",
                "Sürüm" to "4.2.1 (1842)"
            ).forEach { (name, value) ->
                // Bir satır en az 200dp ister: sığdıkları kadarı yan yana durur ve satırı aralarında paylaşır.
                Row(
                    modifier = Modifier.weight(1f).widthIn(min = 200.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PantrixText(
                        text = name,
                        modifier = Modifier.weight(1f),
                        color = colors.neutral.onContainer.copy(alpha = QUIET_ON_A_FILL)
                    )
                    PantrixText(text = value, style = PantrixTheme.typography.code, color = colors.neutral.onContainer)
                }
            }
        }
        PantrixText(
            text = "https://${request.url}",
            style = PantrixTheme.typography.code,
            color = colors.textSecondary,
            selectable = true
        )
    }
}

/**
 * Dar ekranda bir istek, tablonun kaydının içinde: üstte durum kodu, yöntem ve sonucu; altında adres; onun altında
 * boyut, ağ ve zaman, sonda süre; en altta kaydın genişliğinde süre çubuğu. Kaydın çerçevesi, sonundaki ok ve açılan
 * ayrıntı tablonundur.
 */
@Composable
private fun RequestCard(request: ShowcaseRequest) {
    val colors = PantrixTheme.colors
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            StatusCode(request.status)
            MethodPill(request.method)
            Spacer(Modifier.weight(1f))
            PantrixTag(
                text = if (request.failed) "HATA" else "OK",
                tone = if (request.failed) TagTone.Danger else TagTone.Success
            )
        }
        Address(url = request.url, tail = CARD_URL_TAIL, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            PantrixText(
                text = "${size(request)} · ${request.network} · ${ago(request.minutes)}",
                modifier = Modifier.weight(1f),
                style = PantrixTheme.typography.footnote,
                color = colors.textSecondary,
                maxLines = 1
            )
            PantrixText(
                text = duration(request),
                style = PantrixTheme.typography.label.copy(fontWeight = FontWeight.Bold),
                maxLines = 1
            )
        }
        DurationBar(request = request, modifier = Modifier.fillMaxWidth(), height = 6.dp)
    }
}

/** Adresin her zaman görünen sonu, harf olarak: tablonun dar kolonunda ve listenin kaydında. */
private const val URL_TAIL = 14
private const val CARD_URL_TAIL = 18

/** Bir dolgunun üstünde, daha sessiz yazılan bir ad: dolgunun yazı renginin bu kadarı. */
private const val QUIET_ON_A_FILL = 0.7f

/** Çubuğu dolduran süre: en uzun isteğinki. */
private const val LONGEST_MILLIS = 4020f

private val SHOWCASE_REQUESTS = listOf(
    ShowcaseRequest(
        id = "req_n18f4c21",
        status = 200,
        method = "GET",
        url = "api.pantrix.io/v3/catalog/facets?category=grocery&locale=tr-TR&page=2",
        source = "CatalogRepository",
        millis = 284,
        bytes = 38_400,
        minutes = 2
    ),
    ShowcaseRequest(
        id = "req_p27c9d04",
        status = 201,
        method = "POST",
        url = "api.pantrix.io/v3/cart/lines?cartId=8f21ac&source=product-detail",
        source = "CartRepository",
        millis = 412,
        bytes = 1_200,
        minutes = 2
    ),
    ShowcaseRequest(
        id = "req_q51a77be",
        status = 503,
        method = "GET",
        url = "api.pantrix.io/v3/checkout/quote?cartId=8f21ac&promo=WELCOME10",
        source = "QuoteRepository",
        millis = 4020,
        bytes = 400,
        minutes = 2
    ),
    ShowcaseRequest(
        id = "req_i90e3f12",
        status = 200,
        method = "GET",
        url = "cdn.pantrix.io/products/SH-2841/hero@3x.webp?v=1842&fit=cover",
        source = "ImageLoader",
        millis = 1180,
        bytes = 412_000,
        minutes = 3,
        network = "5G"
    ),
    ShowcaseRequest(
        id = "req_a44d0c6a",
        status = 401,
        method = "POST",
        url = "api.pantrix.io/v3/auth/refresh?grant=refresh_token&client=android",
        source = "AuthInterceptor",
        millis = 196,
        bytes = 600,
        minutes = 3
    ),
    ShowcaseRequest(
        id = "req_o73b21d9",
        status = 200,
        method = "GET",
        url = "api.pantrix.io/v3/orders?status=open&limit=25&cursor=eyJpZCI6MTIzfQ",
        source = "OrdersViewModel",
        millis = 642,
        bytes = 84_100,
        minutes = 4,
        network = "4G"
    ),
    ShowcaseRequest(
        id = "req_d08f5a37",
        status = 204,
        method = "DELETE",
        url = "api.pantrix.io/v3/cart/lines/SH-2841?cartId=8f21ac&reason=user",
        source = "CartRepository",
        millis = 231,
        bytes = 0,
        minutes = 4
    ),
    ShowcaseRequest(
        id = "req_s62c18f0",
        status = 200,
        method = "GET",
        url = "api.pantrix.io/v3/search?q=zeytinyagi&facets=brand,price&page=1&sort=relevance",
        source = "SearchViewModel",
        millis = 2280,
        bytes = 56_800,
        minutes = 5,
        network = "5G"
    ),
    ShowcaseRequest(
        id = "req_u15e9b42",
        status = 200,
        method = "GET",
        url = "api.pantrix.io/v3/users/me/addresses?include=default",
        source = "ProfileRepository",
        millis = 158,
        bytes = 2_900,
        minutes = 6
    ),
    ShowcaseRequest(
        id = "req_t39a6c58",
        status = 500,
        method = "POST",
        url = "api.pantrix.io/v3/payments/intents?provider=iyzico&installments=3",
        source = "PaymentRepository",
        millis = 936,
        bytes = 900,
        minutes = 7,
        network = "4G"
    )
)

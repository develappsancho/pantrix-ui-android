package com.pantrixui.android.demo.navigation

import androidx.compose.ui.graphics.vector.ImageVector
import com.pantrixui.android.demo.catalog.Bilingual
import com.pantrixui.android.demo.catalog.PageContent
import com.pantrixui.android.demo.catalog.generatedPages
import com.pantrixui.android.demo.shell.DemoIcons

/**
 * Sayfaların bölümleri: yan menüde her biri açılıp kapanan bir başlık, katalogda bir grup.
 *
 * Kütüphanenin kendi kategorileriyle (`@PantrixComponent`'in `category`'si) aynı değildir. Orada metin alanları ve
 * onay kutuları "elements", Select "overlay"dir; burada bir formda yan yana duranlar bir arada, "Form"dadır. Temeller
 * ve uyarlanabilir örnekler de bir bileşenin değil temanın ve pencerenin sayfalarıdır.
 *
 * @property title bölümün adı.
 * @property summary katalogda bölüm başlığının altında yazan tek satır.
 * @property icon yan menüde, ve menü dar bir şeride indiğinde tek başına görünen ikon.
 */
enum class DemoCategory(
    val title: Bilingual,
    val summary: Bilingual,
    val icon: ImageVector
) {
    Foundations(
        title = Bilingual(tr = "Temeller", en = "Foundations"),
        summary = Bilingual(
            tr = "Renkler, yazı ölçeği ve temanın kendisi: her bileşenin üstünde durduğu zemin.",
            en = "Colours, the type scale and the theme itself: the ground every component stands on."
        ),
        icon = DemoIcons.Layers
    ),
    Elements(
        title = Bilingual(tr = "Öğeler", en = "Elements"),
        summary = Bilingual(
            tr = "Bir ekranın en küçük parçaları: düğme, metin, ikon, rozet.",
            en = "The smallest parts of a screen: button, text, icon, badge."
        ),
        icon = DemoIcons.Element
    ),
    Form(
        title = Bilingual(tr = "Form", en = "Form"),
        summary = Bilingual(
            tr = "Kullanıcıdan bir değer alan her şey: metin alanları, seçim kutuları, anahtarlar.",
            en = "Everything that takes a value from the user: text fields, checkboxes, switches."
        ),
        icon = DemoIcons.Form
    ),
    Date(
        title = Bilingual(tr = "Tarih ve Saat", en = "Date & Time"),
        summary = Bilingual(
            tr = "Bir gün, bir gün aralığı ya da bir saat seçtiren bileşenler.",
            en = "Components that have a day, a stretch of days or a time chosen."
        ),
        icon = DemoIcons.Calendar
    ),
    Containers(
        title = Bilingual(tr = "Kapsayıcılar", en = "Containers"),
        summary = Bilingual(
            tr = "İçeriği toplayan ve düzenleyen yüzeyler: kart, sekme, akordeon, sayfanın ve giriş ekranının " +
                "iskeleti.",
            en = "Surfaces that gather and arrange content: card, tabs, accordion, the scaffolds of a page and of a " +
                "sign-in screen."
        ),
        icon = DemoIcons.Container
    ),
    Navigation(
        title = Bilingual(tr = "Gezinme", en = "Navigation"),
        summary = Bilingual(
            tr = "Uygulamanın neresinde olunduğunu söyleyen ve başka bir yere götüren bileşenler.",
            en = "Components that say where in the app you are and take you somewhere else."
        ),
        icon = DemoIcons.Compass
    ),
    Overlays(
        title = Bilingual(tr = "Katmanlar", en = "Overlays"),
        summary = Bilingual(
            tr = "Sayfanın üstünde açılanlar: diyalog, sheet, menü, ipucu, snackbar.",
            en = "What opens over the page: dialog, sheet, menu, tooltip, snackbar."
        ),
        icon = DemoIcons.Overlay
    ),
    Data(
        title = Bilingual(tr = "Veri", en = "Data"),
        summary = Bilingual(
            tr = "Bir içerik kümesini gösteren bileşenler.",
            en = "Components that show a set of content."
        ),
        icon = DemoIcons.Chart
    ),
    Charts(
        title = Bilingual(tr = "Grafikler", en = "Charts"),
        summary = Bilingual(
            tr = "Sayıları çizgiyle, alanla, aralıkla, çubukla, adımla, mumla, dilimle, göstergeyle, noktayla, " +
                "ağla, hücreyle, karoyla, huniyle, akışla ve zaman çubuğuyla gösteren bileşenler.",
            en = "Components that show numbers as lines, areas, ranges, bars, steps, candles, slices, gauges, " +
                "points, webs, cells, tiles, funnels, flows and bars of time."
        ),
        icon = DemoIcons.Trend
    ),
    Platform(
        title = Bilingual(tr = "Platform ve servisler", en = "Platform & services"),
        summary = Bilingual(
            tr = "Bileşenlerin altındaki servisler: platform, dokunsallar, pano, dosyalar, kısayollar, dil, olaylar.",
            en = "The services under the components: platform, haptics, clipboard, files, shortcuts, language, events."
        ),
        icon = DemoIcons.Code
    ),
    Adaptive(
        title = Bilingual(tr = "Uyarlanabilir", en = "Adaptive"),
        summary = Bilingual(
            tr = "Pencerenin boyutuna göre değişen ekranlar ve onları kuran yardımcılar.",
            en = "Screens that change with the window's size, and the helpers that build them."
        ),
        icon = DemoIcons.Devices
    );

    /** Dilden bağımsız anahtar: yan menüde bölümün, katalogda süzgecinin anahtarı. */
    val key: String get() = "category-${name.lowercase()}"

    /** Bölümün sayfaları, [DemoComponent]'teki sırayla. */
    val components: List<DemoComponent> get() = DemoComponent.entries.filter { it.category == this }
}

/**
 * Uygulamanın sayfaları: her bileşenin, ve temanın ve pencerenin her konusunun, kendi sayfası vardır.
 *
 * Buradaki satır sayfayı gezinmeye, kataloğa, geri yığınına ve onu açan bağlantıya ([DemoRoute.Component]) sokar.
 * Sayfanın içeriği burada yazmaz: özeti, özellikleri, örnekleri ve API'si sayfanın kendi dosyasındaki `@DemoPage` ve
 * `@DemoExample` bildirimlerinden, derleme sırasında yazılır ([page]). Yeni bir sayfa için buraya bir satır, bir de
 * o iki bildirimi taşıyan bir dosya gerekir.
 *
 * Sıra, bölümün içindeki sıradır: en çok kullanılan başta, birbirinin türevi olanlar yan yana.
 *
 * @param title sayfanın Türkçe adı. Bir bileşenin adı kodda yazıldığı gibidir ve çevrilmez.
 * @param english sayfanın İngilizce adı; verilmezse [title]'ın kendisi.
 * @property category sayfanın bölümü.
 */
enum class DemoComponent(
    title: String,
    val category: DemoCategory,
    english: String = title
) {
    Colors(title = "Renkler", category = DemoCategory.Foundations, english = "Colours"),
    Typography(title = "Tipografi", category = DemoCategory.Foundations, english = "Typography"),
    Spacing(title = "Boşluklar", category = DemoCategory.Foundations, english = "Spacing"),
    IconSizes(title = "İkon boyutları", category = DemoCategory.Foundations, english = "Icon sizes"),
    Shapes(title = "Şekiller", category = DemoCategory.Foundations, english = "Shapes"),
    Elevation(title = "Yükselti", category = DemoCategory.Foundations, english = "Elevation"),
    Motion(title = "Hareket", category = DemoCategory.Foundations, english = "Motion"),
    Density(title = "Yoğunluk", category = DemoCategory.Foundations, english = "Density"),
    ComponentStyles(title = "Bileşen stilleri", category = DemoCategory.Foundations, english = "Component styles"),
    ThemeInsideAnother(title = "İç içe tema", category = DemoCategory.Foundations, english = "Nested theme"),

    Button(title = "Button", category = DemoCategory.Elements),
    IconButton(title = "Icon Button", category = DemoCategory.Elements),
    ButtonGroup(title = "Button Group", category = DemoCategory.Elements),
    Link(title = "Link", category = DemoCategory.Elements),
    Text(title = "Text", category = DemoCategory.Elements),
    AutoText(title = "Auto Text", category = DemoCategory.Elements),
    Icon(title = "Icon", category = DemoCategory.Elements),
    Image(title = "Image", category = DemoCategory.Elements),
    Avatar(title = "Avatar", category = DemoCategory.Elements),
    Badge(title = "Badge", category = DemoCategory.Elements),
    Keycaps(title = "Keycaps", category = DemoCategory.Elements),
    Chip(title = "Chip", category = DemoCategory.Elements),
    Divider(title = "Divider", category = DemoCategory.Elements),
    Spinner(title = "Spinner", category = DemoCategory.Elements),
    ProgressCircle(title = "Progress Circle", category = DemoCategory.Elements),
    Skeleton(title = "Skeleton", category = DemoCategory.Elements),

    TextField(title = "Text Field", category = DemoCategory.Form),
    FilledTextField(title = "Filled Text Field", category = DemoCategory.Form),
    SecureTextField(title = "Secure Text Field", category = DemoCategory.Form),
    FilledSecureTextField(title = "Filled Secure Text Field", category = DemoCategory.Form),
    AutoResizeTextField(title = "Auto Resize Text Field", category = DemoCategory.Form),
    FilledAutoResizeTextField(title = "Filled Auto Resize Text Field", category = DemoCategory.Form),
    TextArea(title = "Text Area", category = DemoCategory.Form),
    FilledTextArea(title = "Filled Text Area", category = DemoCategory.Form),
    Checkbox(title = "Checkbox", category = DemoCategory.Form),
    RadioButton(title = "Radio Button", category = DemoCategory.Form),
    SwitchButton(title = "Switch Button", category = DemoCategory.Form),
    SegmentButton(title = "Segment Button", category = DemoCategory.Form),
    Select(title = "Select", category = DemoCategory.Form),
    MultiSelect(title = "Multi Select", category = DemoCategory.Form),
    FileDrop(title = "File Drop", category = DemoCategory.Form),
    Form(title = "Form", category = DemoCategory.Form),
    DatePicker(title = "Date Picker", category = DemoCategory.Date),
    DateTextField(title = "Date Text Field", category = DemoCategory.Date),
    DateFilledTextField(title = "Date Filled Text Field", category = DemoCategory.Date),
    TimePicker(title = "Time Picker", category = DemoCategory.Date),
    TimeTextField(title = "Time Text Field", category = DemoCategory.Date),
    TimeFilledTextField(title = "Time Filled Text Field", category = DemoCategory.Date),
    ElasticDatePicker(title = "Elastic Date Picker", category = DemoCategory.Date),

    Card(title = "Card", category = DemoCategory.Containers),
    Surface(title = "Surface", category = DemoCategory.Containers),
    Scaffold(title = "Scaffold", category = DemoCategory.Containers),
    PageScaffold(title = "Page Scaffold", category = DemoCategory.Containers),
    ShowcaseScaffold(title = "Showcase Scaffold", category = DemoCategory.Containers),
    Accordion(title = "Accordion", category = DemoCategory.Containers),
    Tabs(title = "Tabs", category = DemoCategory.Containers),
    TopBar(title = "Top Bar", category = DemoCategory.Containers),
    Toolbar(title = "Toolbar", category = DemoCategory.Containers),
    StatusBar(title = "Status Bar", category = DemoCategory.Containers),
    Alert(title = "Alert", category = DemoCategory.Containers),
    EmptyState(title = "Empty State", category = DemoCategory.Containers),

    Breadcrumb(title = "Breadcrumb", category = DemoCategory.Navigation),
    NavigationBar(title = "Navigation Bar", category = DemoCategory.Navigation),
    NavigationRail(title = "Navigation Rail", category = DemoCategory.Navigation),
    Sidebar(title = "Sidebar", category = DemoCategory.Navigation),

    Dialog(title = "Dialog", category = DemoCategory.Overlays),
    Modal(title = "Modal", category = DemoCategory.Overlays),
    Sheet(title = "Sheet", category = DemoCategory.Overlays),
    Menu(title = "Menu", category = DemoCategory.Overlays),
    Popover(title = "Popover", category = DemoCategory.Overlays),
    Tooltip(title = "Tooltip", category = DemoCategory.Overlays),
    Snackbar(title = "Snackbar", category = DemoCategory.Overlays),
    CommandPalette(title = "Command Palette", category = DemoCategory.Overlays),
    DiagnosticsInspector(title = "Diagnostics Inspector", category = DemoCategory.Overlays),

    Carousel(title = "Carousel", category = DemoCategory.Data),
    CodeBlock(title = "Code Block", category = DemoCategory.Data),
    CodeEditor(title = "Code Editor", category = DemoCategory.Data),
    DataTable(title = "Data Table", category = DemoCategory.Data),
    DiffView(title = "Diff View", category = DemoCategory.Data),
    Graph(title = "Graph", category = DemoCategory.Data),
    JsonView(title = "JSON View", category = DemoCategory.Data),
    ListItem(title = "List Item", category = DemoCategory.Data),
    Pagination(title = "Pagination", category = DemoCategory.Data),
    TreeView(title = "Tree View", category = DemoCategory.Data),
    LazyTreeView(title = "Lazy Tree View", category = DemoCategory.Data),
    Tag(title = "Tag", category = DemoCategory.Data),

    Chart(title = "Chart", category = DemoCategory.Charts),
    LineChart(title = "Line Chart", category = DemoCategory.Charts),
    AreaChart(title = "Area Chart", category = DemoCategory.Charts),
    RangeChart(title = "Range Chart", category = DemoCategory.Charts),
    BarChart(title = "Bar Chart", category = DemoCategory.Charts),
    WaterfallChart(title = "Waterfall Chart", category = DemoCategory.Charts),
    CandlestickChart(title = "Candlestick Chart", category = DemoCategory.Charts),
    PieChart(title = "Pie Chart", category = DemoCategory.Charts),
    Gauge(title = "Gauge", category = DemoCategory.Charts),
    MeterGroup(title = "Meter Group", category = DemoCategory.Charts),
    StatusTracker(title = "Status Tracker", category = DemoCategory.Charts),
    Sparkline(title = "Sparkline", category = DemoCategory.Charts),
    ScatterChart(title = "Scatter Chart", category = DemoCategory.Charts),
    RadarChart(title = "Radar Chart", category = DemoCategory.Charts),
    PolarChart(title = "Polar Chart", category = DemoCategory.Charts),
    Heatmap(title = "Heatmap", category = DemoCategory.Charts),
    Treemap(title = "Treemap", category = DemoCategory.Charts),
    FunnelChart(title = "Funnel Chart", category = DemoCategory.Charts),
    SankeyChart(title = "Sankey Chart", category = DemoCategory.Charts),
    GanttChart(title = "Gantt Chart", category = DemoCategory.Charts),

    Platform(title = "Platform ve sistem", category = DemoCategory.Platform, english = "Platform and system"),
    Haptics(title = "Dokunsal geri bildirim", category = DemoCategory.Platform, english = "Haptics"),
    Clipboard(title = "Pano", category = DemoCategory.Platform, english = "Clipboard"),
    Files(title = "Dosyalar", category = DemoCategory.Platform, english = "Files"),
    Shortcuts(title = "Klavye kısayolları", category = DemoCategory.Platform, english = "Keyboard shortcuts"),
    Accessibility(title = "Erişilebilirlik", category = DemoCategory.Platform, english = "Accessibility"),
    Language(title = "Dil ve sözler", category = DemoCategory.Platform, english = "Language and words"),
    Analytics(title = "Olaylar", category = DemoCategory.Platform, english = "Analytics"),
    AnalyticsConnector(title = "Analitik bağlayıcı", category = DemoCategory.Platform, english = "Analytics connector"),
    TestTags(title = "Test etiketleri", category = DemoCategory.Platform, english = "Test tags"),
    Diagnostics(title = "Tanılama", category = DemoCategory.Platform, english = "Diagnostics"),
    BuildingBlocks(title = "Yapı taşları", category = DemoCategory.Platform, english = "Building blocks"),

    AdaptiveWindow(title = "Pencere sınıfları", category = DemoCategory.Adaptive, english = "Window classes"),
    AdaptiveVisibility(title = "Göster ve gizle", category = DemoCategory.Adaptive, english = "Show and hide"),
    AdaptiveLogin(title = "Giriş ekranı", category = DemoCategory.Adaptive, english = "Sign-in screen"),
    AdaptiveTable(title = "Tablo", category = DemoCategory.Adaptive, english = "Table"),
    AdaptiveTwoPane(title = "İki panel", category = DemoCategory.Adaptive, english = "Two panes"),
    AdaptiveListDetail(title = "Liste ve ayrıntı", category = DemoCategory.Adaptive, english = "List and detail"),
    AdaptiveSupportingPane(title = "Destek paneli", category = DemoCategory.Adaptive, english = "Supporting pane"),
    AdaptiveTabletop(title = "Masa duruşu", category = DemoCategory.Adaptive, english = "Tabletop"),
    AdaptiveFoldOverlays(title = "Menteşede katmanlar", category = DemoCategory.Adaptive, english = "Overlays on a fold");

    /** Sayfanın adı, iki dilde. */
    val title: Bilingual = Bilingual(tr = title, en = english)

    /**
     * Dilden bağımsız anahtar: sayfayı açan bağlantının, `pantrixui-android://page/<key>`, ve yan menüdeki satırının
     * anahtarı. Adın sözcükleri küçük harfle ve tireyle ayrılır: `AutoResizeTextField` için `auto-resize-text-field`.
     */
    val key: String
        get() = buildString {
            name.forEachIndexed { index, letter ->
                if (letter.isUpperCase() && index > 0) append('-')
                append(letter.lowercaseChar())
            }
        }

    /**
     * Sayfanın içeriği: derleme sırasında kaynaklardan yazılır, sayfa ilk açıldığında kurulur. `@DemoPage` taşıyan bir
     * dosyası olmayan sayfanınki boştur; uygulama düşmez, eksik sayfayı `DemoNavigationTest` söyler.
     */
    val page: PageContent by lazy { generatedPages[this]?.invoke() ?: EmptyPage }
}

private val EmptyPage = PageContent(
    summary = Bilingual.None,
    features = emptyList(),
    examples = emptyList(),
    api = emptyList()
)

package com.pantrixui.android.demo.samples

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.bar.PantrixBarChart
import com.pantrixui.android.components.chart.cartesian.ChartStacking
import com.pantrixui.android.components.chart.cartesian.ChartValue
import com.pantrixui.android.components.container.supportingpane.PantrixSupportingPaneScaffold
import com.pantrixui.android.components.container.supportingpane.SupportingPanePlace
import com.pantrixui.android.components.container.supportingpane.SupportingPanePresentation
import com.pantrixui.android.components.container.supportingpane.SupportingPaneScaffoldStyle
import com.pantrixui.android.components.container.supportingpane.SupportingPaneScope
import com.pantrixui.android.components.container.supportingpane.SupportingPaneSide
import com.pantrixui.android.components.container.supportingpane.rememberSupportingPaneState
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.container.topbar.PantrixBackButton
import com.pantrixui.android.components.container.topbar.PantrixTopBar
import com.pantrixui.android.components.elements.avatar.PantrixAvatar
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.math.roundToInt

/**
 * Ekranın asıl içeriği ve onu destekleyen bir panel: belge ve yorumları, grafik ve filtreleri, harita ve sonuçları.
 * Yer varsa yan yana durur; yoksa destek paneli ana içeriğin üstünde bir sheet'te ya da onun yerinde açılır.
 *
 * `PantrixSupportingPaneScaffold` kendi yerine bakar, pencereye değil. Stilin `besideFrom`'u, söylenmedikçe
 * `Expanded`'dan itibaren, ana içerik stilin `minMainWidth`'inin altına inmeyecekse destek paneli stilin `side`'ında,
 * söylenmedikçe sonda, 360dp genişliğinde durur; ana içerik kalanı alır. Daha dar bir yerde destek paneli kapalıdır,
 * `show()` onu açar.
 *
 * Ne gösterildiğini `SupportingPaneState` tutar: `rememberSupportingPaneState()` ile hatırlanır, döndürmede ve işlem
 * yeniden başlatılınca da kaybolmaz. `show()` ve `hide()` paneli o anki yerine göre açar ve kapatır.
 *
 * - **Yanda.** Geniş bir yerde destek paneli baştan açıktır; `hide()` onu kaldırır, ana içerik bütün yeri alır. Geri
 *   uygulamanındır: iskele dokunmaz.
 * - **Dar yerde sheet.** `presentation` varsayılanı `Sheet`: destek paneli iskelenin kendi yerinde, ana içeriğin
 *   üstünde bir sheet'te açılır. Telefonda (`Compact`) alttan gelir ve tutamacından aşağı sürüklenince kapanır; daha
 *   geniş bir yerde sondan gelir. Başlığı `supportingTitle`, yanında bir kapatma düğmesi durur; scrim'e basmak,
 *   Android'in geri tuşu ve geri hareketi, bağlı bir klavyede Escape de kapatır. Klavyenin odağı sheet'e girer,
 *   kapanınca yerine döner.
 * - **Dar yerde panelin yerinde.** `SupportingPanePresentation.Pane` destek panelini ana içeriğin yerine, sondan
 *   kaydırarak getirir; geri ana içeriğe döndürür, geri hareketi sürerken panel parmakla gider.
 * - **Yer değişince.** Pencere daralınca sheet kendiliğinden açılmaz, ana içeriği örtmez. Üstte açık olan destek
 *   paneli pencere genişleyince yanda kalır.
 * - **Panellere söylenen.** Her panel `SupportingPaneScope` içinde kurulur: `supportingPlace` destek panelinin nerede
 *   olduğunu (`Beside`, `Sheet`, `InPlaceOfMain`), `isSupportingShown` görünüp görünmediğini söyler. Yanda panel
 *   kendi başlığını ve gizle düğmesini çizer; sheet'te başlık iskelenindir.
 * - **Genişliği değişebilir.** `resizable = true` panellerin arasına bir tutamaç koyar: sürüklenir, ok tuşlarıyla
 *   ayarlanır, ekran okuyucu değerini değiştirebilir. Genişlik `SupportingPaneState.supportingWidth`'te kalır.
 * - **Katlanan cihaz.** Kitap gibi tutulunca iki panel her genişlikte kat yerinde buluşur; masaya konunca ana içerik
 *   kat yerinin üstünde, destek paneli altında durur.
 * - **Her panel bir pencere.** Panelin içindeki her şey panelin genişliğini pencere olarak okur.
 * - **Durum korunur.** Destek paneli gizliyken ve bir yerden ötekine geçerken kompozisyonda kalır: yazılan yorum,
 *   seçilen filtre kaybolmaz.
 * - **Başta.** `side = SupportingPaneSide.Start` destek panelini ana içeriğin başına koyar: bir sohbetin konuşmaları
 *   gibi. Yan sheet'i ve yerine kayması da o yandan gelir.
 * - **Okuma yönü.** Sağdan sola bir dilde sondaki destek paneli soldadır, baştaki sağdadır.
 */
@DemoPage(
    DemoComponent.AdaptiveSupportingPane,
    api = [
        "PantrixSupportingPaneScaffold",
        "SupportingPaneState",
        "rememberSupportingPaneState",
        "SupportingPaneScope",
        "SupportingPanePlace",
        "SupportingPanePresentation",
        "SupportingPaneScaffoldStyle",
        "SupportingPaneSide"
    ]
)
internal object AdaptiveSupportingPaneDemo

/**
 * Bir rapor ve yorumları. Geniş bir yerde yorumlar raporun yanında durur; üstündeki "Yorumları gizle" onları
 * kaldırır, rapor bütün yeri alır.
 *
 * Karttaki pencere seçicisinden "Dar"ı seç ve "Yorumlar"a bas: yorumlar alttan açılan bir sheet'te gelir. Tutamacından
 * aşağı sürükle, scrim'e bas ya da kapatma düğmesine bas: kapanır. "Orta"da sheet sondan gelir.
 *
 * Yorum alanına bir şey yaz ve pencereyi değiştir: yazdığın kalır. Destek paneli her yerde aynı kompozisyondur.
 * Yanda dururken başlığını ve gizle düğmesini panel kendisi çizer (`supportingPlace == Beside`); sheet'te başlık ve
 * kapatma düğmesi iskelenindir.
 */
@DemoExample(DemoComponent.AdaptiveSupportingPane, "Belge ve yorumlar", windowed = true)
@Composable
internal fun AdaptiveSupportingPaneDocument() {
    val comments = rememberSupportingPaneState()
    PantrixSupportingPaneScaffold(
        state = comments,
        main = {
            DocumentPane(
                commentsShown = isSupportingShown,
                onComments = { if (isSupportingShown) comments.hide() else comments.show() }
            )
        },
        supporting = {
            CommentsPane(
                // Yanda panel kendi başlığını çizer; sheet'te başlık ve kapatma düğmesi iskelenindir.
                onHide = if (supportingPlace == SupportingPanePlace.Beside) ({ comments.hide() }) else null
            )
        },
        modifier = Modifier.fillMaxWidth().height(SUPPORTING_EXAMPLE_HEIGHT),
        mainTitle = "Çeyrek raporu",
        supportingTitle = "Yorumlar",
        tagKey = "document"
    )
}

/**
 * Bir grafik ve filtreleri. Filtrelerin değeri örnekte tutulur (`channels`, `stacked`): iki panel de onu okur, grafik
 * filtre değişince kendini çizer.
 *
 * `resizable = true`: geniş bir yerde panellerin arasındaki tutamacı sürükle ya da odaklayıp ok tuşlarıyla ayarla;
 * sol ok filtreleri genişletir. Genişlik `supportingWidth`'te kalır, "Dar"a geçip dönünce de yerindedir.
 * `style = SupportingPaneScaffoldStyle(minSupportingWidth = 240.dp)`: tutamaç filtreleri 240dp'den dar yapmaz.
 */
@DemoExample(DemoComponent.AdaptiveSupportingPane, "Grafik ve filtreler: genişliği sürüklenir", windowed = true)
@Composable
internal fun AdaptiveSupportingPaneChart() {
    val filters = rememberSupportingPaneState()
    val channels = remember { mutableStateListOf(*CHANNELS.map { it.key }.toTypedArray()) }
    var stacked by remember { mutableStateOf(false) }
    PantrixSupportingPaneScaffold(
        state = filters,
        main = {
            ChartPane(
                channels = channels,
                stacked = stacked,
                filtersShown = isSupportingShown,
                onFilters = { if (isSupportingShown) filters.hide() else filters.show() }
            )
        },
        supporting = {
            FiltersPane(
                channels = channels,
                onChannel = { key, on -> if (on) channels.add(key) else channels.remove(key) },
                stacked = stacked,
                onStacked = { stacked = it },
                onHide = if (supportingPlace == SupportingPanePlace.Beside) ({ filters.hide() }) else null
            )
        },
        modifier = Modifier.fillMaxWidth().height(SUPPORTING_EXAMPLE_HEIGHT),
        mainTitle = "Satışlar",
        supportingTitle = "Filtreler",
        resizable = true,
        style = SupportingPaneScaffoldStyle(minSupportingWidth = 240.dp),
        tagKey = "sales"
    )
}

/**
 * Bir harita ve sonuçları, `presentation = SupportingPanePresentation.Pane` ile: dar bir yerde sonuçlar sheet'te değil,
 * haritanın yerinde açılır. Başındaki geri düğmesi, Android'in geri tuşu ya da geri hareketi ve bağlı bir klavyede
 * Escape haritaya döndürür; geri düğmesi yalnızca o zaman durur (`supportingPlace == InPlaceOfMain`).
 *
 * Bir sonuca bas: haritadaki işareti büyür. Seçim örnekte tutulur, iki panel de onu okur.
 */
@DemoExample(DemoComponent.AdaptiveSupportingPane, "Harita ve sonuçlar: dar yerde haritanın yerinde", windowed = true)
@Composable
internal fun AdaptiveSupportingPaneMap() {
    val results = rememberSupportingPaneState()
    var chosen by remember { mutableStateOf<String?>(null) }
    PantrixSupportingPaneScaffold(
        state = results,
        main = {
            MapPane(
                chosen = chosen,
                // Yanda sonuçlar zaten görünür: düğme yalnızca dar yerde durur.
                onResults = if (supportingPlace == SupportingPanePlace.Beside) null else ({ results.show() })
            )
        },
        supporting = {
            ResultsPane(
                chosen = chosen,
                onChoose = { chosen = it },
                onBack = if (supportingPlace == SupportingPanePlace.InPlaceOfMain) ({ results.hide() }) else null
            )
        },
        modifier = Modifier.fillMaxWidth().height(SUPPORTING_EXAMPLE_HEIGHT),
        mainTitle = "Harita",
        supportingTitle = "Sonuçlar",
        presentation = SupportingPanePresentation.Pane,
        tagKey = "places"
    )
}

/**
 * Durumun iki yarısı: `isShownBeside` geniş bir yerde, `isOpenOver` dar bir yerde ne gösterildiğini tutar; `isShown`
 * o anki yerinkini okur. İkisi ayrıdır: pencere daralınca sheet kendiliğinden açılmaz.
 *
 * "Geniş"te "Gizle"ye bas, sonra "Dar"a geç ve "Göster"e bas: sheet açılır. "Geniş"e dön: destek paneli yanda
 * durur, `isShownBeside` yeniden "evet" olur. `rememberSupportingPaneState(initiallyShownBeside = false)` geniş bir
 * yerde de kapalı başlatır.
 */
@DemoExample(DemoComponent.AdaptiveSupportingPane, "Yanda gizlemek ve göstermek", windowed = true)
@Composable
internal fun AdaptiveSupportingPaneToggle() {
    val notes = rememberSupportingPaneState()
    PantrixSupportingPaneScaffold(
        state = notes,
        main = {
            PaneSurface {
                Column(
                    modifier = Modifier.padding(PantrixTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
                ) {
                    StateLines(this@PantrixSupportingPaneScaffold)
                    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
                        PantrixButton(text = "Göster", onClick = { notes.show() }, tagKey = "notes_show")
                        PantrixButton(
                            text = "Gizle",
                            onClick = { notes.hide() },
                            variant = ButtonVariant.Outline,
                            tagKey = "notes_hide"
                        )
                    }
                }
            }
        },
        supporting = {
            PaneSurface {
                PantrixText(
                    text = "Notlar",
                    modifier = Modifier.padding(PantrixTheme.spacing.md),
                    style = PantrixTheme.typography.headline,
                    tagKey = "notes_title"
                )
            }
        },
        modifier = Modifier.fillMaxWidth().height(SUPPORTING_EXAMPLE_HEIGHT),
        supportingTitle = "Notlar",
        tagKey = "notes"
    )
}

/**
 * Katlanan bir cihazda iki panel kat yerinde ayrılır. Her panel kendi ölçüsünü ve pencere sınıfını yazar.
 *
 * "Kitap"ı seç: pencere 841dp, kat yeri dikey; ana içerik ve destek paneli kat yerinin iki yanında, kalınlığı olmayan
 * kat yerinde buluşur. "Masa"yı seç: kat yeri yataydır, ana içerik üstte, destek paneli altta. 701dp'lik pencere düz
 * bir telefonda tek panel olurdu; masaya konmuş bir katlanabilirde iki panel olur.
 *
 * İskele kat yerini kendi yerinde arar. "Masa"da kat yeri 841dp'lik pencerenin ortasındadır: örnek orada pencere kadar
 * uzundur ki kat yeri onu kessin. Bir ekranda iskele zaten `Modifier.fillMaxSize()` ile bütün pencereyi alır.
 */
@DemoExample(
    DemoComponent.AdaptiveSupportingPane,
    "Katlanan cihazda: kat yerinde ayrılır",
    windowed = true,
    folds = true
)
@Composable
internal fun AdaptiveSupportingPaneFold() {
    val player = rememberSupportingPaneState()
    val window = PantrixTheme.window
    // Masaya konmuş bir katlanabilirde kat yeri pencerenin ortasındadır: örnek pencere kadar uzun olur.
    val tall = if (window.posture.isTabletop) window.size.height else SUPPORTING_EXAMPLE_HEIGHT
    PantrixSupportingPaneScaffold(
        state = player,
        main = { MeasuredPane(name = "Ana içerik", tagKey = "player_main_size") },
        supporting = { MeasuredPane(name = "Destek paneli", tagKey = "player_supporting_size") },
        modifier = Modifier.fillMaxWidth().height(tall),
        mainTitle = "Video",
        supportingTitle = "Denetimler",
        tagKey = "player"
    )
}

/**
 * Başta duran bir destek paneli: bir sohbetin konuşmaları gibi, ana içeriğin gösterdiklerinin listesi onun başında,
 * solda durur (`side = SupportingPaneSide.Start`). `besideFrom = WindowWidthClass.Medium` onu bir tabletin Medium
 * penceresinde de yanda tutar; "Dar"da konuşmalar bir sheet'te açılır, geniş bir yerde baştan, yandan gelen sheet'te.
 */
@DemoExample(DemoComponent.AdaptiveSupportingPane, "Başta duran konuşmalar", windowed = true)
@Composable
internal fun AdaptiveSupportingPaneAtStart() {
    val conversations = rememberSupportingPaneState()
    PantrixSupportingPaneScaffold(
        state = conversations,
        main = {
            PaneSurface {
                Column(
                    modifier = Modifier.padding(PantrixTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
                ) {
                    StateLines(this@PantrixSupportingPaneScaffold)
                    if (supportingPlace != SupportingPanePlace.Beside) {
                        PantrixButton(text = "Konuşmalar", onClick = { conversations.show() }, tagKey = "chats_show")
                    }
                }
            }
        },
        supporting = {
            PaneSurface {
                Column(
                    modifier = Modifier.padding(PantrixTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
                ) {
                    listOf("Bu haftanın çökmesi", "Ödeme istekleri", "2.3.0 sürümü").forEach { title ->
                        PantrixText(text = title, style = PantrixTheme.typography.callout)
                    }
                }
            }
        },
        modifier = Modifier.fillMaxWidth().height(SUPPORTING_EXAMPLE_HEIGHT),
        supportingTitle = "Konuşmalar",
        style = SupportingPaneScaffoldStyle(
            supportingWidth = 240.dp,
            side = SupportingPaneSide.Start,
            besideFrom = WindowWidthClass.Medium
        ),
        tagKey = "chats"
    )
}

/** Raporun kendisi: başında yorumları açıp kapatan bir düğme. */
@Composable
private fun DocumentPane(
    commentsShown: Boolean,
    onComments: () -> Unit
) {
    PaneSurface {
        Column(modifier = Modifier.fillMaxSize()) {
            PantrixTopBar(
                title = "Çeyrek raporu",
                actions = {
                    PantrixButton(
                        text = if (commentsShown) "Yorumları gizle" else "Yorumlar",
                        onClick = onComments,
                        variant = ButtonVariant.Text,
                        tagKey = "document_comments"
                    )
                },
                tagKey = "document"
            )
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(PantrixTheme.spacing.md),
                verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
            ) {
                PARAGRAPHS.forEach { PantrixText(text = it, style = PantrixTheme.typography.body) }
            }
        }
    }
}

/** Yorumlar ve yeni bir yorumun alanı. [onHide] verilmişse başında bir başlık ve gizle düğmesi durur. */
@Composable
private fun CommentsPane(onHide: (() -> Unit)?) {
    val draft = rememberTextFieldState()
    PaneSurface {
        Column(modifier = Modifier.fillMaxSize()) {
            if (onHide != null) HideBar(title = "Yorumlar", onHide = onHide, tagKey = "comments")
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(PantrixTheme.spacing.md),
                verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
            ) {
                COMMENTS.forEach { comment ->
                    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
                        PantrixAvatar(contentDescription = null, initials = comment.initials)
                        Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
                            PantrixText(text = comment.author, style = PantrixTheme.typography.callout)
                            PantrixText(text = comment.text, style = PantrixTheme.typography.footnote)
                        }
                    }
                }
            }
            PantrixHorizontalDivider()
            PantrixTextField(
                state = draft,
                modifier = Modifier.fillMaxWidth().padding(PantrixTheme.spacing.md),
                label = "Yorum yaz",
                tagKey = "comments_draft"
            )
        }
    }
}

/** Satışların grafiği: yalnızca seçilen kanallar, yan yana ya da üst üste. */
@Composable
private fun ChartPane(
    channels: List<String>,
    stacked: Boolean,
    filtersShown: Boolean,
    onFilters: () -> Unit
) {
    PaneSurface {
        Column(modifier = Modifier.fillMaxSize()) {
            PantrixTopBar(
                title = "Satışlar",
                actions = {
                    PantrixButton(
                        text = if (filtersShown) "Filtreleri gizle" else "Filtreler",
                        onClick = onFilters,
                        variant = ButtonVariant.Text,
                        tagKey = "sales_filters"
                    )
                },
                tagKey = "sales"
            )
            PantrixBarChart(
                data = MONTHS,
                x = { it.month },
                values = CHANNELS.filter { it.key in channels }.map { channel ->
                    ChartValue<MonthSales>(channel.key, channel.name) { channel.of(it) }
                },
                modifier = Modifier.weight(1f).padding(PantrixTheme.spacing.md),
                stacking = if (stacked) ChartStacking.Normal else null,
                description = "Seçilen kanalların aylara göre satışı",
                tagKey = "sales_chart"
            )
        }
    }
}

/** Grafiğin filtreleri: kanallar ve üst üste gösterme. */
@Composable
private fun FiltersPane(
    channels: List<String>,
    onChannel: (key: String, on: Boolean) -> Unit,
    stacked: Boolean,
    onStacked: (Boolean) -> Unit,
    onHide: (() -> Unit)?
) {
    PaneSurface {
        Column(modifier = Modifier.fillMaxSize()) {
            if (onHide != null) HideBar(title = "Filtreler", onHide = onHide, tagKey = "filters")
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(PantrixTheme.spacing.md),
                verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
            ) {
                PantrixText(text = "Kanallar", style = PantrixTheme.typography.callout)
                CHANNELS.forEach { channel ->
                    PantrixCheckbox(
                        checked = channel.key in channels,
                        onCheckedChange = { onChannel(channel.key, it) },
                        label = channel.name,
                        tagKey = "filter_${channel.key}"
                    )
                }
                PantrixHorizontalDivider()
                PantrixSwitchButton(
                    checked = stacked,
                    onCheckedChange = onStacked,
                    label = "Üst üste göster",
                    tagKey = "filter_stacked"
                )
            }
        }
    }
}

/** Haritanın yerine çizilen bir ızgara ve yerlerin işaretleri; seçilen yerin işareti büyür. */
@Composable
private fun MapPane(
    chosen: String?,
    onResults: (() -> Unit)?
) {
    val colors = PantrixTheme.colors
    PaneSurface {
        Column(modifier = Modifier.fillMaxSize()) {
            PantrixTopBar(
                title = "Harita",
                actions = if (onResults != null) {
                    {
                        PantrixButton(
                            text = "Sonuçlar",
                            onClick = onResults,
                            variant = ButtonVariant.Text,
                            tagKey = "places_results"
                        )
                    }
                } else {
                    null
                },
                tagKey = "places_map"
            )
            Canvas(modifier = Modifier.fillMaxWidth().weight(1f).background(colors.neutral.container)) {
                val step = 48.dp.toPx()
                var x = 0f
                while (x < size.width) {
                    drawLine(colors.border, Offset(x, 0f), Offset(x, size.height))
                    x += step
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(colors.border, Offset(0f, y), Offset(size.width, y))
                    y += step
                }
                PLACES.forEach { place ->
                    val big = place.name == chosen
                    drawCircle(
                        color = if (big) colors.primary.color else colors.textSecondary,
                        radius = (if (big) 12.dp else 7.dp).toPx(),
                        center = Offset(place.x * size.width, place.y * size.height)
                    )
                }
            }
        }
    }
}

/** Yerlerin listesi. [onBack] verilmişse başında haritaya döndüren bir geri düğmesi durur. */
@Composable
private fun ResultsPane(
    chosen: String?,
    onChoose: (String) -> Unit,
    onBack: (() -> Unit)?
) {
    val colors = PantrixTheme.colors
    val spacing = PantrixTheme.spacing
    PaneSurface {
        Column(modifier = Modifier.fillMaxSize()) {
            PantrixTopBar(
                title = "Sonuçlar",
                navigationIcon = onBack?.let { back -> { PantrixBackButton(onClick = back, tagKey = "places_back") } },
                tagKey = "places_list"
            )
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                PLACES.forEachIndexed { index, place ->
                    if (index > 0) PantrixHorizontalDivider()
                    val selected = place.name == chosen
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(selected = selected, onClick = { onChoose(place.name) })
                            .background(if (selected) colors.primary.container else Color.Transparent)
                            .padding(spacing.md),
                        verticalArrangement = Arrangement.spacedBy(spacing.xs)
                    ) {
                        PantrixText(
                            text = place.name,
                            style = PantrixTheme.typography.callout,
                            color = if (selected) colors.primary.onContainer else Color.Unspecified,
                            tagKey = "place_$index"
                        )
                        PantrixText(
                            text = place.kind,
                            style = PantrixTheme.typography.footnote,
                            color = if (selected) colors.primary.onContainer else colors.textSecondary
                        )
                    }
                }
            }
        }
    }
}

/** Durumun ve kapsamın söyledikleri, alt alta. */
@Composable
private fun StateLines(scope: SupportingPaneScope) {
    val state = scope.state
    listOf(
        "supportingPlace: ${scope.supportingPlace.name}",
        "isShown: ${yesNo(state.isShown)}",
        "isShownBeside: ${yesNo(state.isShownBeside)}",
        "isOpenOver: ${yesNo(state.isOpenOver)}"
    ).forEach { line ->
        PantrixText(text = line, style = PantrixTheme.typography.footnote, color = PantrixTheme.colors.textSecondary)
    }
}

/** Yanda duran bir destek panelinin başı: adı ve onu gizleyen bir düğme. */
@Composable
private fun HideBar(
    title: String,
    onHide: () -> Unit,
    tagKey: String
) {
    PantrixTopBar(
        title = title,
        actions = {
            PantrixIconButton(
                imageVector = PantrixIcons.Close,
                contentDescription = "$title gizle",
                onClick = onHide,
                tagKey = "${tagKey}_hide"
            )
        },
        tagKey = tagKey
    )
}

/** Bir panelin zemini ve ortasında adı, ölçüsü ve pencere sınıfı. */
@Composable
private fun MeasuredPane(
    name: String,
    tagKey: String
) {
    var size by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current
    val words = with(density) { "${size.width.toDp().value.roundToInt()} × ${size.height.toDp().value.roundToInt()}" }
    PaneSurface(modifier = Modifier.onSizeChanged { size = it }) {
        // Ölçüler soldan sağa yazılır: sağdan sola bir paragrafta genişlik ile yükseklik yer değiştirmiş okunurdu.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            PantrixText(
                // Panel kendi penceresidir: sınıfı panelin genişliğine göredir.
                text = "$name: $words dp · ${PantrixTheme.window.widthClass.name}",
                modifier = Modifier.align(Alignment.Center).padding(PantrixTheme.spacing.md),
                style = PantrixTheme.typography.footnote,
                color = PantrixTheme.colors.textSecondary,
                tagKey = tagKey
            )
        }
    }
}

/** Bir panelin zemini: çerçeveli bir yüzey, panelin bütün yerini alır. */
@Composable
private fun PaneSurface(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    PantrixSurface(modifier = modifier.fillMaxSize(), border = PantrixTheme.colors.border) { content() }
}

/** "evet" ya da "hayır". */
private fun yesNo(value: Boolean): String = if (value) "evet" else "hayır"

/** Bir yorum. */
private class DemoComment(
    val author: String,
    val initials: String,
    val text: String
)

/** Bir satış kanalı: anahtarı, adı ve bir ayın satışından payı. */
private class SalesChannel(
    val key: String,
    val name: String,
    val of: (MonthSales) -> Double
)

/** Bir ayın kanallara göre satışı. */
private class MonthSales(
    val month: String,
    val online: Double,
    val stores: Double,
    val partners: Double
)

/** Haritada bir yer: adı, türü ve haritadaki yeri, haritanın payı olarak. */
private class DemoPlace(
    val name: String,
    val kind: String,
    val x: Float,
    val y: Float
)

private val PARAGRAPHS = listOf(
    "Üçüncü çeyrekte satışlar bir önceki çeyreğe göre yüzde on iki arttı. Artışın çoğu internetten geldi.",
    "Mağazalardaki satış yerinde saydı; iki yeni mağazanın açılışı ekime kaldı.",
    "Bayi kanalında yeni sözleşmeler yürürlüğe girdi. Etkisi dördüncü çeyrekte görülecek.",
    "Gelecek çeyrek için hedef, internet satışlarını korurken mağazalarda yüzde beş büyümek."
)

private val COMMENTS = listOf(
    DemoComment("Ayşe Yılmaz", "AY", "İnternet satışlarının kaynağını ayrıca gösterebilir miyiz?"),
    DemoComment("Mert Kaya", "MK", "Mağaza açılışlarının tarihi kesinleşti mi?"),
    DemoComment("Elif Demir", "ED", "Bayi sözleşmelerinin özeti ekte.")
)

private val CHANNELS = listOf(
    SalesChannel("online", "İnternet") { it.online },
    SalesChannel("stores", "Mağazalar") { it.stores },
    SalesChannel("partners", "Bayiler") { it.partners }
)

private val MONTHS = listOf(
    MonthSales("Tem", online = 42.0, stores = 30.0, partners = 12.0),
    MonthSales("Ağu", online = 48.0, stores = 29.0, partners = 14.0),
    MonthSales("Eyl", online = 55.0, stores = 31.0, partners = 18.0)
)

private val PLACES = listOf(
    DemoPlace("Moda Sahili", "Park", 0.22f, 0.64f),
    DemoPlace("Kadıköy Çarşısı", "Pazar", 0.48f, 0.38f),
    DemoPlace("Haydarpaşa", "Gar", 0.36f, 0.18f),
    DemoPlace("Yeldeğirmeni", "Mahalle", 0.70f, 0.52f),
    DemoPlace("Fenerbahçe Parkı", "Park", 0.82f, 0.82f)
)

private val SUPPORTING_EXAMPLE_HEIGHT = 460.dp

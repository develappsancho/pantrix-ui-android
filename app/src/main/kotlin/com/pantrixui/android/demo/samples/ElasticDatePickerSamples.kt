package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.date.common.DatePickerPresentation
import com.pantrixui.android.components.date.elasticdatepicker.AutoRefreshUnit
import com.pantrixui.android.components.date.elasticdatepicker.ElasticDatePickerColors
import com.pantrixui.android.components.date.elasticdatepicker.ElasticDatePickerLayout
import com.pantrixui.android.components.date.elasticdatepicker.ElasticDatePickerStyle
import com.pantrixui.android.components.date.elasticdatepicker.ElasticDatePickerUpdateButton
import com.pantrixui.android.components.date.elasticdatepicker.ElasticQuickMenuScope
import com.pantrixui.android.components.date.elasticdatepicker.ElasticQuickPanel
import com.pantrixui.android.components.date.elasticdatepicker.ElasticTimeWindowButtons
import com.pantrixui.android.components.date.elasticdatepicker.PantrixAutoRefresh
import com.pantrixui.android.components.date.elasticdatepicker.PantrixElasticDatePicker
import com.pantrixui.android.components.date.elasticdatepicker.PantrixQuickRange
import com.pantrixui.android.components.date.elasticdatepicker.rememberRecentRanges
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.link.PantrixLink
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.date.PantrixTime
import com.pantrixui.android.foundation.date.PantrixTimePoint
import com.pantrixui.android.foundation.date.PantrixTimeRange
import com.pantrixui.android.foundation.date.PantrixTimeUnit
import com.pantrixui.android.foundation.date.rememberToday
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.delay
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

/**
 * Saatle birlikte kayabilen bir zaman aralığı: bir pano onunla süzülür, "son 15 dakika" bir sonraki yenilemede yine
 * son 15 dakikadır. Elastic UI'ın `EuiSuperDatePicker`'ı, Pantrix üzerinde yeniden.
 *
 * - **Alan.** Solda hızlı menünün takvimi, ortada aralığın adı ("Son 15 dakika", "Bugün"), yanında Yenile. Ada basınca
 *   iki uç görünür (başlangıç → bitiş) ve başlangıcın paneli açılır. Adı olmayan bir aralık doğrudan iki uçla görünür.
 * - **Hızlı menü.** Bir birimin son ya da sonraki miktarı, aralığı kendi uzunluğu kadar kaydıran ‹ ve ›,
 *   `commonlyUsed`'ın adıyla sunduğu aralıklar (varsayılan Elastic UI'ın sekizi) ve `recentlyUsed`'ın tuttukları.
 *   Buradaki seçim hemen verilir.
 * - **Bir uç.** Üç sekme: Mutlak (takvim, yarım saatlik saatler ve yazılabilen an), Göreli (miktar, birim, düştüğü an,
 *   birime yuvarlama), Şimdi. Sekmeye geçmek ucu o sekmenin gösterdiğine çevirir. Mutlak ve Göreli'de anın alanının
 *   sonundaki Uygula düzenlemeyi alıp paneli kapatır; Şimdi'nin düğmesi ucu şimdi yapar ve aynısını yapar.
 * - **Bekleyen düzenleme.** Alan başarı renginde boyanır, sonunda bir işaret çıkar ve yandaki düğme Güncelle der.
 *   Başlangıçtan önceki bir son alanı tehlike renginde boyar ve Güncelle hiçbir şey almaz. `updateButton = None` ile
 *   her düzenleme hemen verilir.
 * - **Tek basış.** Bir panel açıkken öteki uca, Güncelle'ye ya da sayfanın başka bir yerine basmak hem paneli kapatır
 *   hem basılanı yapar, Elastic UI'daki gibi. Açık ucun düğmesine basmak panelini kapatır.
 * - **Popover, sheet ya da dialog.** `presentation` her panelin neyde açılacağını söyler. Varsayılan dar bir pencerede
 *   sheet, daha genişte popover'dır. Panellerin üstünde başlık yoktur.
 * - **Sıkı paneller.** Elastic UI'ınkiler gibi: bir ucun paneli takvimi ve yanındaki saatler kadar geniş, hızlı menü
 *   400dp; içlerindeki alanlar, sekmeler ve düğmeler bir formunkinden 8dp alçak.
 * - **Otomatik yenileme.** `autoRefresh` ve `onAutoRefreshChange`: hızlı menüde "Yenileme aralığı", alanın sonunda ne
 *   sıklıkla olduğu; `minAutoRefresh` en kısası. Her tur `onRefresh`'i bekler, hata verirse yenileme durur.
 * - **Zaman penceresi.** `timeWindowButtons`: ‹ ve › aralığı uzunluğu kadar kaydırır, uzaklaştırma ve istenirse
 *   yakınlaştırma onu `zoomFactor` kadar genişletip daraltır.
 * - **Alanın düzeni.** `layout`: aralık, yalnız hızlı menünün düğmesi ya da yalnız otomatik yenileme.
 * - **Hızlı menünün parçaları.** `customQuickPanels` kendi panelleri, `quickMenu` menünün kendi sırası.
 * - **Saat dilimi ve kapalı yazısı.** `utcOffset` anların farkı, `timeZoneName` panellerdeki adı; `disabledText`
 *   seçim almayan bir seçicinin yazısı.
 * - **Ekran okuyucu.** Her uç adı ve sözüyle bir düğmedir ("Başlangıç tarihi, ~ 15 dakika önce"); bekleyen bir
 *   düzenleme kibarca duyurulur.
 * - **Zaman.** Uçlar `PantrixTimePoint`'tir; `PantrixTimeRange.resolve()` onları şimdiye göre iki `Instant` yapar,
 *   `toDateMath()` Elasticsearch'ün tarih matematiğiyle yazar, `PantrixTimePoint.parseDateMath` geri okur.
 */
@DemoPage(
    DemoComponent.ElasticDatePicker,
    api = [
        "PantrixElasticDatePicker",
        "ElasticDatePickerUpdateButton",
        "DatePickerPresentation",
        "ElasticDatePickerStyle",
        "ElasticDatePickerColors",
        "PantrixQuickRange",
        "PantrixRecentRanges",
        "PantrixAutoRefresh",
        "AutoRefreshUnit",
        "ElasticDatePickerLayout",
        "ElasticTimeWindowButtons",
        "ElasticQuickPanel",
        "ElasticQuickMenuScope",
        "PantrixTimeRange",
        "PantrixTimePoint",
        "PantrixTimeUnit"
    ]
)
internal object ElasticDatePickerDemo

/**
 * Bir panonun son 15 dakikası. Seçilen aralıklar hızlı menünün "Son kullanılanlar"ında birikir; Yenile bir yüklemeyi
 * bir saniye sürdürür ve düğme bu sürede döner. Altında aralığın şimdi düştüğü iki an ve son yenilemenin saati.
 */
@DemoExample(DemoComponent.ElasticDatePicker, "Son kullanılanlarla bir pano")
@Composable
internal fun ElasticDatePickerDashboard() {
    var range by remember { mutableStateOf(LAST_QUARTER) }
    var refreshed by remember { mutableStateOf<Instant?>(null) }
    val report = LocalExampleEvents.current
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixElasticDatePicker(
            range = range,
            onRangeChange = {
                range = it
                refreshed = Clock.System.now()
                report("Aralık seçildi")
            },
            recentlyUsed = rememberRecentRanges(),
            onRefresh = {
                delay(LOADING_MILLIS)
                refreshed = Clock.System.now()
                report("Yenilendi")
            },
            tagKey = "dashboard"
        )
        Resolved(range)
        refreshed?.let { PantrixText(text = "Son yenileme: ${moment(it)}", style = PantrixTheme.typography.footnote) }
    }
}

/**
 * Yandaki düğmenin üç hâli. Sözlü düğme bir düzenleme beklerken Güncelle der; yalnız simge aynı işi daha az yerle
 * yapar; düğmesiz seçicide bir uçtaki her düzenleme hemen verilir. Bir ucu değiştirip farkı görün.
 */
@DemoExample(DemoComponent.ElasticDatePicker, "Güncelle düğmesi: sözlü, yalnız simge, düğmesiz")
@Composable
internal fun ElasticDatePickerUpdateButtons() {
    var button by remember { mutableStateOf(ElasticDatePickerUpdateButton.Text) }
    var range by remember { mutableStateOf(LAST_QUARTER) }
    val report = LocalExampleEvents.current
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixSegmentButton(
            options = listOf(
                SegmentOption(ElasticDatePickerUpdateButton.Text, "Sözlü", tagKey = "text"),
                SegmentOption(ElasticDatePickerUpdateButton.Icon, "Yalnız simge", tagKey = "icon"),
                SegmentOption(ElasticDatePickerUpdateButton.None, "Düğmesiz", tagKey = "none")
            ),
            selected = button,
            onSelect = { button = it },
            fullWidth = false,
            tagKey = "update_button"
        )
        PantrixElasticDatePicker(
            range = range,
            onRangeChange = {
                range = it
                report("Aralık verildi")
            },
            updateButton = button,
            tagKey = "update"
        )
        Resolved(range)
    }
}

/**
 * Panellerin neyde açılacağı: `presentation = Popover` ile parçanın yanında bir popover, `presentation = Sheet` ile
 * ekranın kenarından gelen bir sheet, `presentation = Dialog` ile pencerenin ortasında, panel kadar geniş bir dialog.
 * Varsayılan `Adaptive`: dar bir pencerede sheet, daha genişte popover; karttaki pencere seçicisinden "Dar" ile
 * "Geniş" arasında geç. Hiçbirinin üstünde başlık yoktur. Hızlı menü, başlangıç ve bitiş üçü de seçilen biçimde
 * açılır.
 */
@DemoExample(DemoComponent.ElasticDatePicker, "Popover, sheet ya da dialog", windowed = true)
@Composable
internal fun DatePickerPresentations() {
    var presentation by remember { mutableStateOf(DatePickerPresentation.Sheet) }
    val today = PantrixQuickRange.commonlyUsed(PantrixTheme.strings).first().range
    var range by remember { mutableStateOf(today) }
    // Kartın penceresi örnek kadar uzundur: dar bir pencerede açılan sheet'e yer kalsın diye örnek uzun tutulur.
    Column(
        modifier = Modifier.fillMaxWidth().height(480.dp),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixSegmentButton(
            options = listOf(
                SegmentOption(DatePickerPresentation.Popover, "Popover", tagKey = "popover"),
                SegmentOption(DatePickerPresentation.Sheet, "Sheet", tagKey = "sheet"),
                SegmentOption(DatePickerPresentation.Dialog, "Dialog", tagKey = "dialog"),
                SegmentOption(DatePickerPresentation.Adaptive, "Uyarlanır", tagKey = "adaptive")
            ),
            selected = presentation,
            onSelect = { presentation = it },
            fullWidth = false,
            tagKey = "presentation"
        )
        PantrixElasticDatePicker(
            range = range,
            onRangeChange = { range = it },
            presentation = presentation,
            tagKey = "presentation"
        )
    }
}

/**
 * Hızlı menünün aralıkları uygulamanındır: burada Elastic UI'ın sekizi yerine son 15 dakikadan son bir yıla yedi
 * aralık. "Son kullanılanlar"ı açıp kapatmak listeyi gösterir ya da gizler; adı olan bir aralık alanda adıyla durur.
 */
@DemoExample(DemoComponent.ElasticDatePicker, "Hızlı menünün kendi aralıkları")
@Composable
internal fun ElasticDatePickerOwnRanges() {
    val ranges = remember {
        listOf(
            PantrixQuickRange("Son 15 dakika", last(15, PantrixTimeUnit.Minutes)),
            PantrixQuickRange("Son 1 saat", last(1, PantrixTimeUnit.Hours)),
            PantrixQuickRange("Son 24 saat", last(24, PantrixTimeUnit.Hours)),
            PantrixQuickRange("Son 7 gün", last(7, PantrixTimeUnit.Days)),
            PantrixQuickRange("Son 30 gün", last(30, PantrixTimeUnit.Days)),
            PantrixQuickRange("Son 90 gün", last(90, PantrixTimeUnit.Days)),
            PantrixQuickRange("Son 1 yıl", last(1, PantrixTimeUnit.Years))
        )
    }
    var range by remember { mutableStateOf(ranges[4].range) }
    var showRecent by remember { mutableStateOf(true) }
    val recent = rememberRecentRanges(max = 5)
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixSwitchButton(
            checked = showRecent,
            onCheckedChange = { showRecent = it },
            label = "Son kullanılanlar",
            tagKey = "show_recent"
        )
        PantrixElasticDatePicker(
            range = range,
            onRangeChange = { range = it },
            commonlyUsed = ranges,
            recentlyUsed = recent.takeIf { showRecent },
            tagKey = "own_ranges"
        )
    }
}

/**
 * Seçici verilen genişliği style'ın `maxWidth`'ine kadar doldurur (varsayılan 560dp, Elastic UI'ın "restricted"ı).
 * `maxWidth = Dp.Infinity` tam genişlik verir; dar bir yerde yandaki sözlü düğme yalnız simgesine iner; `height`
 * ile alan sıkışık olur. `fillsWidth = false` alanı gösterdiği kadar geniş yapar: hızlı menünün düğmesi ve aralığın
 * adı kadar; bir süzgeç çubuğunun öteki haplarının arasında durur ve adıyla büyüyüp küçülür.
 */
@DemoExample(DemoComponent.ElasticDatePicker, "Genişlik ve boy")
@Composable
internal fun ElasticDatePickerSizes() {
    var range by remember { mutableStateOf(SINCE_YESTERDAY) }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
        PantrixText(text = "Varsayılan (560dp'ye kadar)", style = PantrixTheme.typography.footnote)
        PantrixElasticDatePicker(range = range, onRangeChange = { range = it }, tagKey = "restricted")
        PantrixText(text = "Tam genişlik", style = PantrixTheme.typography.footnote)
        PantrixElasticDatePicker(
            range = range,
            onRangeChange = { range = it },
            style = ElasticDatePickerStyle(maxWidth = Dp.Infinity),
            tagKey = "full"
        )
        PantrixText(text = "Dar bir yerde (320dp)", style = PantrixTheme.typography.footnote)
        PantrixElasticDatePicker(
            range = range,
            onRangeChange = { range = it },
            modifier = Modifier.width(NARROW_WIDTH),
            tagKey = "narrow"
        )
        PantrixText(text = "Gösterdiği kadar", style = PantrixTheme.typography.footnote)
        PantrixElasticDatePicker(
            range = range,
            onRangeChange = { range = it },
            updateButton = ElasticDatePickerUpdateButton.None,
            style = ElasticDatePickerStyle(fillsWidth = false),
            tagKey = "hugging"
        )
        PantrixText(text = "Sıkışık (32dp)", style = PantrixTheme.typography.footnote)
        PantrixElasticDatePicker(
            range = range,
            onRangeChange = { range = it },
            style = ElasticDatePickerStyle(height = COMPRESSED_HEIGHT),
            tagKey = "compressed"
        )
    }
}

/**
 * Bir yükleme ve seçim almayan bir seçici. Yüklenirken yandaki düğme döner ve basılmaz; kapalı bir seçici soluk
 * çizilir ve hiçbir panel açmaz.
 */
@DemoExample(DemoComponent.ElasticDatePicker, "Yükleniyor ve kapalı")
@Composable
internal fun ElasticDatePickerStates() {
    var range by remember { mutableStateOf(LAST_HOUR) }
    var loading by remember { mutableStateOf(true) }
    var enabled by remember { mutableStateOf(true) }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixSwitchButton(
            checked = loading,
            onCheckedChange = { loading = it },
            label = "Yükleniyor",
            tagKey = "loading"
        )
        PantrixSwitchButton(
            checked = enabled,
            onCheckedChange = { enabled = it },
            label = "Etkin",
            tagKey = "enabled"
        )
        PantrixElasticDatePicker(
            range = range,
            onRangeChange = { range = it },
            loading = loading,
            enabled = enabled,
            tagKey = "states"
        )
    }
}

/**
 * Takvim yalnızca bu ayın günlerini sunar (`minDate` ve `maxDate`): bir ucun Mutlak sekmesinde ayın dışındaki günler
 * soluk ve seçilemez. Göreli bir uç sınırlardan etkilenmez.
 */
@DemoExample(DemoComponent.ElasticDatePicker, "Seçilebilen günler")
@Composable
internal fun ElasticDatePickerBounds() {
    val today = rememberToday()
    val first = PantrixDate(today.year, today.month, 1)
    val last = first.plusMonths(1).plusDays(-1)
    var range by remember {
        mutableStateOf(PantrixTimeRange(PantrixTimePoint.Absolute(first.at(PantrixTime(0, 0))), PantrixTimePoint.Now))
    }
    PantrixElasticDatePicker(
        range = range,
        onRangeChange = { range = it },
        minDate = first,
        maxDate = last,
        tagKey = "bounds"
    )
}

/**
 * Anların yazılışı ve okunuşu: 12 ya da 24 saat (`is24Hour`), haftanın ilk günü (`firstDayOfWeek`, `/w` yuvarlamasını
 * da belirler) ve göreli bir ucun en iyi okunan birime konup konmaması (`roundRelativeUnits`: 90 dakika "~ 2 saat
 * önce" ya da "90 dakika önce"). Dil, sayfanın dil düğmesinden.
 */
@DemoExample(DemoComponent.ElasticDatePicker, "Saat düzeni, haftanın başı ve birimler")
@Composable
internal fun ElasticDatePickerClock() {
    var is24Hour by remember { mutableStateOf(true) }
    var mondayFirst by remember { mutableStateOf(true) }
    var roundUnits by remember { mutableStateOf(true) }
    var range by remember { mutableStateOf(NINETY_TO_THIRTY_AGO) }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixSwitchButton(checked = is24Hour, onCheckedChange = { is24Hour = it }, label = "24 saat", tagKey = "clock")
        PantrixSwitchButton(
            checked = mondayFirst,
            onCheckedChange = { mondayFirst = it },
            label = "Hafta pazartesi başlar",
            tagKey = "monday"
        )
        PantrixSwitchButton(
            checked = roundUnits,
            onCheckedChange = { roundUnits = it },
            label = "Birimleri yuvarla",
            tagKey = "round"
        )
        PantrixElasticDatePicker(
            range = range,
            onRangeChange = { range = it },
            roundRelativeUnits = roundUnits,
            firstDayOfWeek = if (mondayFirst) 1 else SUNDAY,
            is24Hour = is24Hour,
            tagKey = "clock"
        )
    }
}

/**
 * Aralık bir adreste tarih matematiği olarak durur: `from` ve `to` her seçimde yeniden yazılır. Alanlara bir uç
 * yazılıp Uygula'ya basılınca aralık oradan okunur; okunamayan bir uç alanı hatalı çizer.
 */
@DemoExample(DemoComponent.ElasticDatePicker, "Adresteki tarih matematiği")
@Composable
internal fun ElasticDatePickerDateMath() {
    var range by remember { mutableStateOf(SINCE_YESTERDAY) }
    val written = range.toDateMath()
    var from by remember(written) { mutableStateOf(written.first) }
    var to by remember(written) { mutableStateOf(written.second) }
    val start = PantrixTimePoint.parseDateMath(from)
    val end = PantrixTimePoint.parseDateMath(to)
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixElasticDatePicker(range = range, onRangeChange = { range = it }, tagKey = "url")
        PantrixText(text = "?from=${written.first}&to=${written.second}", style = PantrixTheme.typography.footnote)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            verticalAlignment = Alignment.Bottom
        ) {
            PantrixTextField(
                value = from,
                onValueChange = { from = it },
                modifier = Modifier.weight(1f),
                label = "from",
                error = start == null,
                showCharacterCount = false,
                tagKey = "from"
            )
            PantrixTextField(
                value = to,
                onValueChange = { to = it },
                modifier = Modifier.weight(1f),
                label = "to",
                error = end == null,
                showCharacterCount = false,
                tagKey = "to"
            )
        }
        PantrixButton(
            text = "Uygula",
            onClick = { if (start != null && end != null) range = PantrixTimeRange(start, end) },
            variant = ButtonVariant.Outline,
            enabled = start != null && end != null,
            tagKey = "read"
        )
    }
}

/**
 * Alanın kendi renkleri: zemin, kenar, sözler ve ikonlar, açık ucun kenarı, bekleyen düzenlemenin ve sırası bozuk
 * uçların renkleri. Verilmeyen her renk temanınkidir. Bir ucu değiştirip bekleyen renge bakın.
 */
@DemoExample(DemoComponent.ElasticDatePicker, "Kendi renkleri")
@Composable
internal fun ElasticDatePickerColorsExample() {
    var range by remember { mutableStateOf(LAST_QUARTER) }
    val colors = PantrixTheme.colors
    PantrixElasticDatePicker(
        range = range,
        onRangeChange = { range = it },
        colors = ElasticDatePickerColors(
            container = colors.neutral.container,
            border = colors.neutral.color,
            active = colors.warning.color,
            pendingContainer = colors.info.container,
            pendingContent = colors.info.onContainer
        ),
        tagKey = "colors"
    )
}

/**
 * Pano kendini her on saniyede yeniler: alanın sonunda ne sıklıkla olduğu kısaca yazar, ona basmak hızlı menüyü açar.
 * Menünün "Yenileme aralığı" bölümü onu açar, kapatır ve sıklığını değiştirir; beş saniyeden kısası alınmaz
 * (`minAutoRefresh`). Her turda `onRefresh` çalışır ve bir sonraki tur onun bitmesini bekler.
 */
@DemoExample(DemoComponent.ElasticDatePicker, "Otomatik yenileme")
@Composable
internal fun ElasticDatePickerRefreshing() {
    var range by remember { mutableStateOf(LAST_QUARTER) }
    var refresh by remember { mutableStateOf(PantrixAutoRefresh(every = 10, paused = false)) }
    var count by remember { mutableIntStateOf(0) }
    val report = LocalExampleEvents.current
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixElasticDatePicker(
            range = range,
            onRangeChange = { range = it },
            onRefresh = {
                count++
                report("Yenilendi")
            },
            autoRefresh = refresh,
            onAutoRefreshChange = {
                refresh = it
                report(if (it.paused) "Otomatik yenileme durdu" else "Otomatik yenileme değişti")
            },
            minAutoRefresh = 5.seconds,
            tagKey = "auto_refresh"
        )
        PantrixText(text = "Yenileme sayısı: $count", style = PantrixTheme.typography.footnote)
    }
}

/**
 * Zaman verisi olmayan bir sayfa için yalnız otomatik yenileme (`layout = AutoRefreshOnly`): alan "Otomatik
 * yenileme" ve ne sıklıkla ya da kapalı olduğunu söyler, basınca yalnız onu ayarlayan menü açılır. Sıklık burada
 * dakikayla verildi (`unit = AutoRefreshUnit.Minutes`): dakikada bir.
 */
@DemoExample(DemoComponent.ElasticDatePicker, "Yalnız otomatik yenileme")
@Composable
internal fun ElasticDatePickerRefreshOnly() {
    var refresh by remember { mutableStateOf(PantrixAutoRefresh(every = 1, unit = AutoRefreshUnit.Minutes)) }
    var count by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixElasticDatePicker(
            range = LAST_QUARTER,
            onRangeChange = { count++ },
            autoRefresh = refresh,
            onAutoRefreshChange = { refresh = it },
            layout = ElasticDatePickerLayout.AutoRefreshOnly,
            tagKey = "auto_refresh_only"
        )
        PantrixText(text = "Yenileme sayısı: $count", style = PantrixTheme.typography.footnote)
    }
}

/**
 * Aralığın başka bir yerde gösterildiği bir sayfa için yalnız hızlı menünün düğmesi ve yanındaki düğme
 * (`layout = QuickSelectOnly`). Seçilen aralık altta yazar.
 */
@DemoExample(DemoComponent.ElasticDatePicker, "Yalnız hızlı seçim")
@Composable
internal fun ElasticDatePickerQuickSelectOnly() {
    var range by remember { mutableStateOf(LAST_QUARTER) }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixElasticDatePicker(
            range = range,
            onRangeChange = { range = it },
            layout = ElasticDatePickerLayout.QuickSelectOnly,
            tagKey = "quick_select_only"
        )
        Resolved(range)
    }
}

/**
 * Alanın yanında Elastic UI'ın zaman penceresi düğmeleri: ‹ ve › aralığı kendi uzunluğu kadar kaydırır,
 * uzaklaştırma onu uzunluğunun `zoomFactor` kadarıyla genişletir, yakınlaştırma aynı kadar daraltır; yakınlaştırma
 * istenmedikçe yoktur. Verdikleri aralık anlardan oluşur.
 */
@DemoExample(DemoComponent.ElasticDatePicker, "Zaman penceresi düğmeleri")
@Composable
internal fun ElasticDatePickerTimeWindow() {
    var range by remember { mutableStateOf(LAST_HOUR) }
    var zoomIn by remember { mutableStateOf(false) }
    var factor by remember { mutableDoubleStateOf(HALF) }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixSwitchButton(checked = zoomIn, onCheckedChange = { zoomIn = it }, label = "Yakınlaştır", tagKey = "zoom_in")
        PantrixSegmentButton(
            options = listOf(
                SegmentOption(HALF, "Yarısı (0.5)", tagKey = "half"),
                SegmentOption(QUARTER, "Çeyreği (0.25)", tagKey = "quarter")
            ),
            selected = factor,
            onSelect = { factor = it },
            fullWidth = false,
            tagKey = "zoom_factor"
        )
        PantrixElasticDatePicker(
            range = range,
            onRangeChange = { range = it },
            timeWindowButtons = ElasticTimeWindowButtons(zoomIn = zoomIn, zoomFactor = factor),
            tagKey = "time_window"
        )
        Resolved(range)
    }
}

/**
 * Hızlı menüde uygulamanın kendi paneli (`customQuickPanels`), varsayılan olarak son kullanılanlardan sonra. "Kendi
 * sıram" menüyü `quickMenu` ile kurar: önce kayıtlı aralıklar, sonra hızlı seçim; adıyla sunulan aralıklar yok.
 * Menünün parçaları `ElasticQuickMenuScope`'tadır: `quickMenu` o kapsamda çağrılır.
 */
@DemoExample(DemoComponent.ElasticDatePicker, "Hızlı menünün kendi panelleri ve sırası")
@Composable
internal fun ElasticDatePickerQuickPanels() {
    var range by remember { mutableStateOf(LAST_QUARTER) }
    var own by remember { mutableStateOf(false) }
    val saved = remember {
        listOf(
            "Gece vardiyası" to PantrixTimeRange(
                PantrixTimePoint.Relative(-1, PantrixTimeUnit.Days, roundTo = PantrixTimeUnit.Days),
                PantrixTimePoint.Relative(-16, PantrixTimeUnit.Hours)
            ),
            "Son dağıtımdan beri" to last(3, PantrixTimeUnit.Hours)
        )
    }
    val panel = ElasticQuickPanel("Kayıtlı aralıklar") {
        Column {
            saved.forEachIndexed { index, (name, kept) ->
                PantrixLink(text = name, onClick = { range = kept }, tagKey = "saved_$index")
            }
        }
    }
    val ownMenu: @Composable ElasticQuickMenuScope.() -> Unit = {
        CustomPanels()
        QuickSelect()
    }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixSegmentButton(
            options = listOf(
                SegmentOption(false, "Elastic UI'ın sırası", tagKey = "elastic"),
                SegmentOption(true, "Kendi sıram", tagKey = "own")
            ),
            selected = own,
            onSelect = { own = it },
            fullWidth = false,
            tagKey = "order"
        )
        PantrixElasticDatePicker(
            range = range,
            onRangeChange = { range = it },
            customQuickPanels = listOf(panel),
            quickMenu = if (own) ownMenu else null,
            tagKey = "quick_panels"
        )
        Resolved(range)
    }
}

/**
 * Anlar seçilen saat diliminin farkıyla okunur ve yazılır (`utcOffset`); uçların panelleri dilimi adıyla ve UTC'den
 * farkıyla söyler (`timeZoneName`). Ad yalnızca söyler, bir şey değiştirmez.
 */
@DemoExample(DemoComponent.ElasticDatePicker, "Saat dilimi")
@Composable
internal fun ElasticDatePickerTimeZone() {
    var range by remember { mutableStateOf(SINCE_YESTERDAY) }
    var zone by remember { mutableStateOf(ZONES.first()) }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixSegmentButton(
            options = ZONES.mapIndexed { index, it -> SegmentOption(it, it.first, tagKey = "zone_$index") },
            selected = zone,
            onSelect = { zone = it },
            fullWidth = false,
            tagKey = "zone"
        )
        PantrixElasticDatePicker(
            range = range,
            onRangeChange = { range = it },
            timeZoneName = zone.first,
            utcOffset = { zone.second },
            tagKey = "time_zone"
        )
    }
}

/**
 * Seçim almayan bir seçici aralığı yerine kendi yazısını gösterebilir (`disabledText`), Elastic UI'ın
 * `isDisabled.display`'i gibi: burada "Tüm zamanlar".
 */
@DemoExample(DemoComponent.ElasticDatePicker, "Kapalı ve kendi yazısı")
@Composable
internal fun ElasticDatePickerDisabledText() {
    var words by remember { mutableStateOf(true) }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixSwitchButton(checked = words, onCheckedChange = { words = it }, label = "Kendi yazısı", tagKey = "words")
        PantrixElasticDatePicker(
            range = LAST_QUARTER,
            onRangeChange = {},
            enabled = false,
            disabledText = if (words) "Tüm zamanlar" else null,
            tagKey = "disabled_text"
        )
    }
}

/**
 * Elastic UI'ın KQL deseni: bir arama alanının yanında seçici. Arama alanı odaktayken seçici hızlı menünün düğmesine
 * küçülür (`layout = QuickSelectOnly`) ve yer sorguya kalır; odak gidince aralık geri gelir.
 */
@DemoExample(DemoComponent.ElasticDatePicker, "KQL deseni")
@Composable
internal fun ElasticDatePickerQueryBar() {
    var range by remember { mutableStateOf(LAST_QUARTER) }
    var query by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.weight(1f).onFocusChanged { searching = it.hasFocus },
            placeholder = "KQL ile ara",
            showCharacterCount = false,
            contentDescription = "Arama sorgusu",
            tagKey = "query"
        )
        PantrixElasticDatePicker(
            range = range,
            onRangeChange = { range = it },
            modifier = if (searching) Modifier else Modifier.weight(PICKER_SHARE),
            updateButton = ElasticDatePickerUpdateButton.Icon,
            layout = if (searching) ElasticDatePickerLayout.QuickSelectOnly else ElasticDatePickerLayout.Full,
            tagKey = "query_range"
        )
    }
}

/** The two moments [range] falls on now, or that it is out of order. */
@Composable
private fun Resolved(range: PantrixTimeRange) {
    val read = range.resolve()
    PantrixText(
        text = read?.let { "${moment(it.start)} – ${moment(it.endInclusive)}" } ?: "Son, başlangıçtan önce",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary
    )
}

/** A moment as a day and a time of the device's clock, to the second. */
@Composable
private fun moment(at: Instant): String {
    val strings = PantrixTheme.strings
    val day = PantrixDate.of(at)
    val time = PantrixTime.of(at)
    return "${strings.date(day.day, day.month, day.year)} ${strings.clock(time.hour, time.minute, time.second)}"
}

private fun last(
    amount: Int,
    unit: PantrixTimeUnit
): PantrixTimeRange = PantrixTimeRange(PantrixTimePoint.Relative(-amount, unit), PantrixTimePoint.Now)

private val LAST_QUARTER = last(15, PantrixTimeUnit.Minutes)
private val LAST_HOUR = last(1, PantrixTimeUnit.Hours)
private val NINETY_TO_THIRTY_AGO = PantrixTimeRange(
    PantrixTimePoint.Relative(-90, PantrixTimeUnit.Minutes),
    PantrixTimePoint.Relative(-30, PantrixTimeUnit.Minutes)
)
private val SINCE_YESTERDAY = PantrixTimeRange(
    PantrixTimePoint.Relative(-1, PantrixTimeUnit.Days, roundTo = PantrixTimeUnit.Days),
    PantrixTimePoint.Now
)
private val NARROW_WIDTH = 320.dp
private val COMPRESSED_HEIGHT = 32.dp
private const val SUNDAY = 7
private const val LOADING_MILLIS = 1000L
private const val HALF = 0.5
private const val QUARTER = 0.25
private const val PICKER_SHARE = 1.4f

/** Three time zones of no summer time, by name and difference from UTC. */
private val ZONES = listOf("Europe/Istanbul" to 3.hours, "Asia/Tokyo" to 9.hours, "UTC" to Duration.ZERO)

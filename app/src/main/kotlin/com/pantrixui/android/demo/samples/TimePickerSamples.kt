package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.date.datepicker.PantrixDatePicker
import com.pantrixui.android.components.date.timepicker.PantrixTimePicker
import com.pantrixui.android.components.date.timepicker.TimePickerColors
import com.pantrixui.android.components.date.timepicker.TimePickerStyle
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.dialog.DialogStyle
import com.pantrixui.android.components.overlay.dialog.PantrixDialog
import com.pantrixui.android.components.overlay.popover.PantrixPopover
import com.pantrixui.android.components.overlay.popover.PopoverAlignment
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.date.PantrixTime
import com.pantrixui.android.foundation.date.rememberToday
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.time.Instant

/**
 * Sütunlardan bir saat seçmek: saatler, dakikalar ve 12 saatlik bir saatte günün yarısı. Seçici seçimin kendisidir:
 * sayfada durur ya da bir popover'ın, bir dialog'un, bir sheet'in içine konur. Seçimi tutmaz; seçilen saat
 * `onSelect`'e gelir.
 *
 * - **Seçim.** Bir değere basmak bütün bir saati verir, öteki sütun olduğu gibi kalır. Henüz seçim yoksa bir saat ilk
 *   izinli dakikasıyla, bir dakika ilk izinli saatle gelir. Seçili değer sütunun ortasına kayar.
 * - **Seçilemeyen saatler.** `minTime` ve `maxTime` dışındaki dakikalar ve hiçbir dakikası arada kalmayan saatler soluk
 *   çizilir ve basılamaz. `maxTime` `minTime`'dan önceyse seçilebilen saatler gece yarısını geçer; 24 saatte saat
 *   sütunu `minTime`'ın saatiyle başlar.
 * - **Dakika adımı.** `minuteStep` dakikaların arasını verir: 15 ile 00, 15, 30 ve 45.
 * - **12 ya da 24 saat.** `is24Hour` seçicinin şeklini verir: `true` iki sütunla 22:00, `false` günün yarısının
 *   sütunuyla 10:00 PM (AM/PM, ÖÖ/ÖS, ص/م). Varsayılan her dilde 24 saattir. Ekranda aynı düzenle yazmak için
 *   `strings.time(saat, dakika, is24Hour = …)`.
 * - **Klavye.** Takılı bir klavyede her sütun bir Tab durağıdır. Oklar bir değer, Page Up ve Page Down altı saat ya da
 *   on beş dakika, Home ve End ilk ve son değeri seçer; rakam yazmak o değere atlar ("1" sonra "4" saat 14). ← ve →
 *   sütunlar arasında gezer.
 * - **TalkBack.** Her sütun adıyla, her değer bir düğme olarak okunur; seçilen saat kibarca duyurulur.
 * - **Ölçüler.** Bir satır Android'in en küçük dokunma hedefi kadardır (48dp), takvimin bir günü gibi. Bir sütun beş
 *   satır gösterir ve gerisini kaydırır.
 * - **Saat türü.** Saatler `PantrixTime`'dır, tarih kütüphanesi gerekmez. `java.time`'ın `LocalTime`'ıyla bir satırda
 *   gidip gelir: `PantrixTime(time.hour, time.minute)` ve `LocalTime.of(at.hour, at.minute)`. Bir gün ve bir saat
 *   `PantrixDate.at` ile cihazın saatinde bir an olur.
 */
@DemoPage(
    DemoComponent.TimePicker,
    api = ["PantrixTimePicker", "TimePickerStyle", "TimePickerColors", "PantrixTime"]
)
internal object TimePickerDemo

/**
 * Bir düğme seçilen saati gösterir ve seçiciyi altında bir popover'da açar. Dakikalar çeyrek saat arayla; popover
 * saat ve dakika seçilirken açık kalır, dışına basınca kapanır.
 */
@DemoExample(DemoComponent.TimePicker, "Popover'da çeyrek saatlik randevu")
@Composable
internal fun TimePickerInPopover() {
    var at by remember { mutableStateOf<PantrixTime?>(null) }
    var open by remember { mutableStateOf(false) }
    val strings = PantrixTheme.strings
    PantrixPopover(
        visible = open,
        onDismissRequest = { open = false },
        anchor = {
            PantrixButton(
                text = at?.let { strings.clock(it.hour, it.minute) } ?: "Randevu saati seçin",
                onClick = { open = !open },
                variant = ButtonVariant.Outline,
                leadingIcon = { PantrixIcon(PantrixIcons.Clock, contentDescription = null) },
                tagKey = "at"
            )
        },
        alignment = PopoverAlignment.Start,
        tagKey = "at"
    ) {
        PantrixTimePicker(
            selected = at,
            onSelect = { at = it },
            minuteStep = QUARTER,
            tagKey = "at"
        )
    }
}

/**
 * Sayfada duran bir seçiciden çalışma saatleri içinde bir saat: 09:00 ile 17:30 arası, yarım saat arayla. Dışarıda
 * kalan saatler soluk; seçilen saat altında yazılır.
 */
@DemoExample(DemoComponent.TimePicker, "Sayfada çalışma saatleri")
@Composable
internal fun TimePickerWorkingHours() {
    var call by remember { mutableStateOf<PantrixTime?>(PantrixTime(OPENS, 0)) }
    val strings = PantrixTheme.strings
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixTimePicker(
            selected = call,
            onSelect = { call = it },
            minTime = PantrixTime(OPENS, 0),
            maxTime = PantrixTime(LAST_CALL, HALF_HOUR),
            minuteStep = HALF_HOUR,
            tagKey = "call"
        )
        PantrixText(
            text = call?.let { "Arama saati: ${strings.clock(it.hour, it.minute)}" } ?: "Bir arama saati seçin",
            style = PantrixTheme.typography.body
        )
    }
}

/**
 * Bir dialog'da bir toplantının günü ve saati. Saat, yer olduğunda takvimin sağında durur; ikisine yetmeyen bir
 * ekranda, bir telefonda olduğu gibi, takvimin altına iner (`FlowRow`). Takvim 360dp, saat 180dp'dir: stilin 560dp'lik
 * dialog'u ikisine dar gelir, bu dialog en çok 600dp'ye genişler (`DialogStyle(maxWidth)`). Takvimdeki ve saatteki
 * seçim bir taslaktır: Tamam ikisini `PantrixDate.at` ile cihazın saatinde bir ana çevirir; o an UTC olarak da yazılır.
 */
@DemoExample(DemoComponent.TimePicker, "Dialog'da gün ve saat birlikte")
@Composable
internal fun TimePickerWithDate() {
    var meeting by remember { mutableStateOf<Instant?>(null) }
    var day by remember { mutableStateOf<PantrixDate?>(null) }
    var time by remember { mutableStateOf<PantrixTime?>(null) }
    var open by remember { mutableStateOf(false) }
    val today = rememberToday()
    val strings = PantrixTheme.strings
    val report = LocalExampleEvents.current
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixButton(
            text = "Toplantı zamanı seçin",
            onClick = { open = true },
            variant = ButtonVariant.Outline,
            tagKey = "meeting"
        )
        meeting?.let { moment ->
            val shown = PantrixDate.of(moment)
            val clock = PantrixTime.of(moment)
            PantrixText(
                text = "Toplantı: ${strings.date(shown.day, shown.month, shown.year)} " +
                    strings.clock(clock.hour, clock.minute),
                style = PantrixTheme.typography.body
            )
            PantrixText(text = "UTC: $moment", style = PantrixTheme.typography.footnote)
        }
    }
    PantrixDialog(
        visible = open,
        onDismissRequest = { open = false },
        title = "Toplantı zamanı",
        actions = {
            PantrixButton(text = "Vazgeç", onClick = { open = false }, variant = ButtonVariant.Text, tagKey = "cancel")
            PantrixButton(
                text = "Tamam",
                onClick = {
                    val chosenDay = day
                    val chosenTime = time
                    if (chosenDay != null && chosenTime != null) meeting = chosenDay.at(chosenTime)
                    open = false
                    report("Toplantı zamanı seçildi")
                },
                enabled = day != null && time != null,
                tagKey = "accept"
            )
        },
        style = DialogStyle(maxWidth = 600.dp),
        tagKey = "meeting"
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
        ) {
            PantrixDatePicker(selected = day, onSelect = { day = it }, minDate = today, tagKey = "meeting")
            PantrixTimePicker(
                selected = time,
                onSelect = { time = it },
                minuteStep = FIVE_MINUTES,
                tagKey = "meeting"
            )
        }
    }
}

/**
 * Bir hatırlatmanın saati, seçilen saat düzeniyle. `is24Hour` seçicinin şeklini verir: `true`
 * iki sütun (00'dan 23'e, 22:00), `false` saatler 12'den 11'e ve günün yarısının sütunu (10:00 PM). Saat yine 24
 * saatlik bir `PantrixTime`'dır; yalnızca gösterimi değişir.
 */
@DemoExample(DemoComponent.TimePicker, "12 ya da 24 saat")
@Composable
internal fun TimePickerTwelveOrTwentyFour() {
    var reminder by remember { mutableStateOf<PantrixTime?>(PantrixTime(REMINDER_HOUR, 0)) }
    var is24Hour by remember { mutableStateOf(true) }
    val strings = PantrixTheme.strings
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixSegmentButton(
            options = listOf(
                SegmentOption(true, "24 saat", tagKey = "twenty_four"),
                SegmentOption(false, "12 saat", tagKey = "twelve")
            ),
            selected = is24Hour,
            onSelect = { is24Hour = it },
            fullWidth = false,
            tagKey = "cycle"
        )
        PantrixTimePicker(
            selected = reminder,
            onSelect = { reminder = it },
            is24Hour = is24Hour,
            tagKey = "reminder"
        )
        PantrixText(
            text = reminder?.let { "Hatırlatma: ${strings.time(it.hour, it.minute, is24Hour = is24Hour)} ($it)" }
                ?: "Bir hatırlatma saati seçin",
            style = PantrixTheme.typography.body
        )
    }
}

/**
 * Bir gece vardiyasının başlangıcı: 22:00 ile 06:00 arası, yarım saat arayla. `maxTime` `minTime`'dan önce olduğu
 * için seçilebilen saatler gece yarısını geçer ve saat sütunu 22'den başlar: 22, 23, sonra 00'dan 06'ya, gecenin
 * saatleri bir arada; ötekiler soluk, sütunun sonunda. Gece yarısından sonraki bir saat ertesi güne düşer, altta öyle
 * yazılır.
 */
@DemoExample(DemoComponent.TimePicker, "Gece yarısını geçen saatler")
@Composable
internal fun TimePickerNightShift() {
    val opens = PantrixTime(NIGHT_STARTS, 0)
    var start by remember { mutableStateOf<PantrixTime?>(opens) }
    val strings = PantrixTheme.strings
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixTimePicker(
            selected = start,
            onSelect = { start = it },
            minTime = opens,
            maxTime = PantrixTime(NIGHT_ENDS, 0),
            minuteStep = HALF_HOUR,
            tagKey = "night"
        )
        PantrixText(
            text = start?.let {
                val clock = strings.clock(it.hour, it.minute)
                if (it < opens) "Vardiya başlangıcı: $clock, ertesi gün" else "Vardiya başlangıcı: $clock"
            } ?: "Vardiyanın başlangıcını seçin",
            style = PantrixTheme.typography.body
        )
    }
}

/**
 * Seçicinin kendi renkleri ve ölçüsü, bir anahtarla devre dışı. Seçili saatin dolgusu ve sütunların adları bilgi
 * renginde; verilmeyen her renk temanındır. Seçicinin kenar boşluğu yok (`padding = 0.dp`): kartın kendi boşluğunda
 * durur. Anahtar kapalıyken seçici soluktur ve basılamaz, seçili saat yerinde kalır.
 */
@DemoExample(DemoComponent.TimePicker, "Kendi renkleri ve devre dışı")
@Composable
internal fun TimePickerColorsAndDisabled() {
    var alarm by remember { mutableStateOf<PantrixTime?>(PantrixTime(ALARM_HOUR, HALF_HOUR)) }
    var enabled by remember { mutableStateOf(true) }
    val colors = PantrixTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixSwitchButton(
            checked = enabled,
            onCheckedChange = { enabled = it },
            label = "Seçilebilir",
            tagKey = "alarm_enabled"
        )
        PantrixTimePicker(
            selected = alarm,
            onSelect = { alarm = it },
            enabled = enabled,
            style = TimePickerStyle(padding = 0.dp),
            colors = TimePickerColors(selectedContainer = colors.info.color, heading = colors.info.color),
            tagKey = "alarm"
        )
    }
}

private const val QUARTER = 15
private const val HALF_HOUR = 30
private const val FIVE_MINUTES = 5
private const val OPENS = 9
private const val LAST_CALL = 17
private const val REMINDER_HOUR = 22
private const val NIGHT_STARTS = 22
private const val NIGHT_ENDS = 6
private const val ALARM_HOUR = 7

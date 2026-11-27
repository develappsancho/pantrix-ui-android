package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.pantrixui.android.components.date.common.rememberTimeTextFieldState
import com.pantrixui.android.components.date.timefilledtextfield.PantrixTimeFilledTextField
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.foundation.date.PantrixTime
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.launch

/**
 * Günün bir saati için dolu bir metin alanı: `PantrixTimeTextField`'ın dolu kutudaki hâli. Etiket kutunun içindedir:
 * alan boş ve odaksızken yazının yerinde durur, odaklanınca yukarı çıkar ve düzen (`SS:DD`) görünür. Rakamlar,
 * yapıştırma, 12 saat, kendi hataları ve seçici `PantrixTimeTextField`'daki gibidir.
 */
@DemoPage(DemoComponent.TimeFilledTextField, api = ["PantrixTimeFilledTextField", "TimeTextFieldState"])
internal object TimeFilledTextFieldDemo

/** Bir toplantının başlangıcı, çeyrek saatlerle: seçicinin dakikaları on beşer dakika arayla gelir. */
@DemoExample(DemoComponent.TimeFilledTextField, "Toplantı başlangıcı, çeyrek saatlerle")
@Composable
internal fun TimeFilledTextFieldMeeting() {
    var start by remember { mutableStateOf<PantrixTime?>(null) }
    val strings = PantrixTheme.strings
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixTimeFilledTextField(
            value = start,
            onValueChange = { start = it },
            label = "Toplantı başlangıcı",
            minuteStep = QUARTER,
            showClearButton = true,
            tagKey = "meeting_start"
        )
        PantrixText(
            text = start?.let { "Başlangıç: ${strings.time(it.hour, it.minute, is24Hour = true)}" }
                ?: "Henüz bir saat yok",
            style = PantrixTheme.typography.body
        )
    }
}

/** Çalışma saatleri içinde bir arama: aralık dışında yazılan bir saat alınmaz ve alan iki ucu söyler. */
@DemoExample(DemoComponent.TimeFilledTextField, "Çalışma saatleri içinde")
@Composable
internal fun TimeFilledTextFieldWorkingHours() {
    var call by remember { mutableStateOf<PantrixTime?>(null) }
    PantrixTimeFilledTextField(
        value = call,
        onValueChange = { call = it },
        label = "Arama saati",
        supportingText = "Hafta içi 09:00 ile 18:00 arası",
        minTime = PantrixTime(OPENS, 0),
        maxTime = PantrixTime(CLOSES, 0),
        tagKey = "call"
    )
}

/** 12 saatlik bir saat: günün yarısı kutuda rakamların yanında durur ve basınca çevrilir. */
@DemoExample(DemoComponent.TimeFilledTextField, "12 saatlik saat")
@Composable
internal fun TimeFilledTextFieldTwelveHours() {
    var alarm by remember { mutableStateOf<PantrixTime?>(PantrixTime(7, 30)) }
    PantrixTimeFilledTextField(
        value = alarm,
        onValueChange = { alarm = it },
        label = "Alarm",
        is24Hour = false,
        tagKey = "alarm"
    )
}

/** Bir formun alanına bağlı: saat boşken "Kaydet" hatayı gösterir ve odağı alana gönderir. */
@DemoExample(DemoComponent.TimeFilledTextField, "Forma bağlı")
@Composable
internal fun TimeFilledTextFieldForm() {
    val form = rememberFormState()
    val scope = rememberCoroutineScope()
    val report = LocalExampleEvents.current
    val start = form.field<PantrixTime?>("shift_start", initial = null, Rules.required("Vardiyanın başlangıcını yazın"))
    PantrixTimeFilledTextField(
        field = start,
        modifier = Modifier.fillMaxWidth(),
        form = form,
        label = "Vardiya başlangıcı",
        minuteStep = QUARTER
    )
    PantrixButton(
        text = "Kaydet",
        onClick = { scope.launch { form.submit { report("Kaydedildi") } } },
        form = form,
        tagKey = "save_shift"
    )
}

/**
 * Bir durumla: `state.time` alanın saati, `state.text` yazılan rakamlar. İkisi birlikte boş alanı yarım yazılmış
 * alandan ayırır. Düğme durumun saatini değiştirir; alan onu kendisi yazar, 12 saatte günün yarısıyla birlikte.
 */
@DemoExample(DemoComponent.TimeFilledTextField, "Bir durumla")
@Composable
internal fun TimeFilledTextFieldOnAState() {
    val state = rememberTimeTextFieldState()
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixTimeFilledTextField(
            state = state,
            label = "Hatırlatma",
            is24Hour = false,
            tagKey = "reminder"
        )
        PantrixText(
            text = when {
                state.time != null -> "Saat: ${state.time}"
                state.text.isEmpty() -> "Alan boş"
                else -> "Yarım: ${state.text}"
            },
            style = PantrixTheme.typography.body
        )
        PantrixButton(
            text = "Şimdiyi yaz",
            onClick = { state.time = PantrixTime.now() },
            variant = ButtonVariant.Outline,
            tagKey = "write_now"
        )
    }
}

private const val QUARTER = 15
private const val OPENS = 9
private const val CLOSES = 18

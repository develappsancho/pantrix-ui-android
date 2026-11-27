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
import com.pantrixui.android.components.date.common.DatePickerPresentation
import com.pantrixui.android.components.date.common.rememberDateTextFieldState
import com.pantrixui.android.components.date.datefilledtextfield.PantrixDateFilledTextField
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
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.date.rememberToday
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.launch

/**
 * Bir gün için dolu bir metin alanı: `PantrixDateTextField`'ın dolu kutudaki hâli. Etiket kutunun içindedir: alan boş
 * ve odaksızken yazının yerinde durur, odaklanınca yukarı çıkar ve düzen (`GG.AA.YYYY`) görünür.
 *
 * - **Aynı alan.** Rakamlar, biçim, kendi hataları, takvim ve üç biçimi (`value`, `state`, `field`)
 *   `PantrixDateTextField`'ınkilerin aynısıdır; yalnız kutusu `PantrixFilledTextField` gibi çizilir.
 * - **Stil ve renkler.** `style` (`FilledTextFieldStyle`) ve `colors` (`FilledTextFieldColors`) kutunun,
 *   `pickerStyle` ve `pickerColors` takvimindir.
 */
@DemoPage(
    DemoComponent.DateFilledTextField,
    api = ["PantrixDateFilledTextField", "DateTextFieldState", "DateFieldFormat", "DatePickerPresentation"]
)
internal object DateFilledTextFieldDemo

/** Bir doğum günü, dolu kutuda: bugünden sonrası alınmaz. Etiket odaklanınca yukarı çıkar, düzen görünür. */
@DemoExample(DemoComponent.DateFilledTextField, "Doğum günü")
@Composable
internal fun DateFilledTextFieldBirthday() {
    var birthday by remember { mutableStateOf<PantrixDate?>(null) }
    PantrixDateFilledTextField(
        value = birthday,
        onValueChange = { birthday = it },
        label = "Doğum günü",
        maxDate = rememberToday(),
        showClearButton = true,
        tagKey = "birthday"
    )
}

/** Hafta içi bir teslim günü; takvim pencerenin ortasında bir dialog'da açılır. */
@DemoExample(DemoComponent.DateFilledTextField, "Takvim bir dialog'da")
@Composable
internal fun DateFilledTextFieldDialog() {
    var delivery by remember { mutableStateOf<PantrixDate?>(null) }
    val today = rememberToday()
    PantrixDateFilledTextField(
        value = delivery,
        onValueChange = { delivery = it },
        label = "Teslim günü",
        minDate = today.plusDays(1),
        maxDate = today.plusMonths(1),
        isDateEnabled = { it.dayOfWeek <= FRIDAY },
        presentation = DatePickerPresentation.Dialog,
        tagKey = "delivery"
    )
}

/** Uygulamanın hatası ve devre dışı bir alan, dolu kutuda. */
@DemoExample(DemoComponent.DateFilledTextField, "Uygulamanın hatası ve devre dışı")
@Composable
internal fun DateFilledTextFieldErrorAndDisabled() {
    var meeting by remember { mutableStateOf<PantrixDate?>(PantrixDate(2026, 11, 2)) }
    val taken = meeting == PantrixDate(2026, 11, 2)
    PantrixDateFilledTextField(
        value = meeting,
        onValueChange = { meeting = it },
        label = "Toplantı günü",
        supportingText = if (taken) "Bu gün dolu, başka bir gün seçin" else "Ofisin açık olduğu bir gün",
        error = taken,
        tagKey = "meeting"
    )
    PantrixDateFilledTextField(
        value = PantrixDate(2026, 10, 1),
        onValueChange = {},
        enabled = false,
        label = "Sözleşme başlangıcı",
        tagKey = "contract"
    )
}

/** Bir formun alanına bağlı, dolu kutuda: gün boşken "Kaydet" hatayı gösterir. */
@DemoExample(DemoComponent.DateFilledTextField, "Forma bağlı")
@Composable
internal fun DateFilledTextFieldForm() {
    val form = rememberFormState()
    val scope = rememberCoroutineScope()
    val report = LocalExampleEvents.current
    val start = form.field<PantrixDate?>("start", initial = null, Rules.required("İşe başlama gününü yazın"))
    PantrixDateFilledTextField(
        field = start,
        modifier = Modifier.fillMaxWidth(),
        form = form,
        label = "İşe başlama günü",
        minDate = rememberToday()
    )
    PantrixButton(
        text = "Kaydet",
        onClick = { scope.launch { form.submit { report("Kaydedildi") } } },
        form = form,
        tagKey = "save_start"
    )
}

/**
 * Bir durumla: `state.date` alanın günü, `state.text` yazılan rakamlar. İkisi birlikte boş alanı yarım yazılmış
 * alandan ayırır. Düğme durumun gününü değiştirir; alan onu kendisi yazar.
 */
@DemoExample(DemoComponent.DateFilledTextField, "Bir durumla")
@Composable
internal fun DateFilledTextFieldOnAState() {
    val state = rememberDateTextFieldState()
    val today = rememberToday()
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixDateFilledTextField(
            state = state,
            label = "Rapor günü",
            tagKey = "report_day"
        )
        PantrixText(
            text = when {
                state.date != null -> "Gün: ${state.date}"
                state.text.isEmpty() -> "Alan boş"
                else -> "Yarım: ${state.text}"
            },
            style = PantrixTheme.typography.body
        )
        PantrixButton(
            text = "Bugünü yaz",
            onClick = { state.date = today },
            variant = ButtonVariant.Outline,
            tagKey = "write_today"
        )
    }
}

private const val FRIDAY = 5

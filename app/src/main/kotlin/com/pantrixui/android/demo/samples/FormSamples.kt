package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.date.datetextfield.PantrixDateTextField
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.components.elements.form.RegisterSubmit
import com.pantrixui.android.components.elements.form.Rule
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.spinner.PantrixSpinner
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.securetextfield.PantrixSecureTextField
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.overlay.select.PantrixSelect
import com.pantrixui.android.components.overlay.select.SelectOption
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.date.rememberToday
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Bir formun alanları, kuralları ve gönderilişi. Bileşenlerin kendisi değil, onları bir arada tutan durumdur: hangi
 * alanın hatalı olduğunu, gönderilirken neyin beklediğini ve Enter'ın ne yaptığını bileşenler tek tek değil, form
 * bilir.
 *
 * - **Alanlar.** `rememberFormState()` bir formun durumunu kurar, `form.field(id, initial, kurallar…)` bir alanını.
 *   Alanın `id`'si formdaki adı ve ona bağlanan bileşenin otomasyon etiketidir: formdaki bileşen `tagKey` istemez.
 * - **Bağlanan bileşenler.** Metin alanları, onay kutusu, radyo grubu, anahtar, Select, MultiSelect, tarih ve saat
 *   alanları bir `field` alır: değeri gösterir, değişince `onValueChange`'i, odaktan çıkınca `onFocusLost`'u çağırır
 *   ve hatayı kutunun altına yazar. Bunlardan biri olmayan bir bileşen alana elle bağlanır.
 * - **Kurallar.** Bir `Rule` değerin hatasını ya da null'u verir. `Rules` en sık olanları taşır: `notBlank`,
 *   `required`, `mustBeTrue`, `minLength`, `maxLength`, `matches` ve başka bir şeye bakan kural için `satisfies`.
 *   Alanın kuralları sırayla denenir; ilk geçmeyen, hatayı verir.
 * - **Hata ne zaman görünür.** Dokunulmamış alan hata göstermez: hata alan odaktan çıkınca ya da form gönderilince
 *   görünür. Dokunulmuş alan her değişiklikte yeniden denetlenir, düzeltilen hata hemen kalkar.
 * - **Gönderme.** `form.submit { … }` önce bütün alanları denetler; geçmeyen varsa ilk hatalı alana odak gider ve blok
 *   çalışmaz. Blok sürerken `isSubmitting` doğrudur: `form` verilen düğme o sürede yükleniyor görünür ve ikinci basışı
 *   almaz.
 * - **Enter.** `form` verilen bir metin alanında klavyenin eylem tuşu formu gönderir: `form` verilen düğmenin işiyle,
 *   ya da `RegisterSubmit` ile verilen işle. Birden çok düğme varsa son kaydolan kazanır.
 * - **Elle.** `validateAll()` bütün alanları denetler ve dokunulmuş sayar, `focusFirstError()` ilk hatalı alana odak
 *   verir, `isValid` hiçbir hata göstermeden formun geçip geçmediğini söyler, `reset()` formu başa döndürür.
 *   `field.reset(değer)` bir alana yeni bir başlangıç değeri verir: sunucudan gelen kayıtlı bir adres gibi.
 */
@DemoPage(
    DemoComponent.Form,
    api = [
        "FormState",
        "rememberFormState",
        "FormState.field",
        "FormField",
        "Rule",
        "Rules",
        "FormState.RegisterSubmit"
    ]
)
internal object FormDemo

/**
 * Bir kayıt formu, `Rules`'ın her kuralıyla: ad boş geçilmez (`notBlank`), e-posta bir desene uyar (`matches`), parola
 * en az sekiz, en çok altmış dört karakterdir (`minLength`, `maxLength`), ikinci parola birinciye bakar (`satisfies`),
 * doğum günü ve ülke seçilmeden geçilmez (`required`), koşullar kabul edilir (`mustBeTrue`).
 *
 * Hiçbir şey yazmadan "Hesap aç"a bas: bütün hatalar birlikte görünür ve odak ilk hatalı alana gider. Bir alanı
 * doldur: hatası yazarken kalkar. Form geçerliyse düğme gönderilirken yükleniyor görünür; son alanda Enter da aynı
 * işi yapar.
 */
@DemoExample(DemoComponent.Form, "Bir kayıt formu", uses = ["COUNTRIES", "EMAIL", "SUBMIT_MILLIS"])
@Composable
internal fun FormSignUp() {
    val report = LocalExampleEvents.current
    val scope = rememberCoroutineScope()
    val form = rememberFormState()
    val name = form.field("name", initial = "", Rules.notBlank("Adınızı yazın"))
    val email = form.field(
        "email",
        initial = "",
        Rules.notBlank("E-posta adresinizi yazın"),
        Rules.matches(EMAIL, "Bu bir e-posta adresi değil")
    )
    val password = form.field(
        "password",
        initial = "",
        Rules.minLength(8, "Parola en az 8 karakter olmalı"),
        Rules.maxLength(64, "Parola en çok 64 karakter olabilir")
    )
    val again = form.field(
        "password_again",
        initial = "",
        Rules.notBlank("Parolayı yeniden yazın"),
        Rules.satisfies<String>("Parolalar aynı değil") { it == password.value }
    )
    val birthday = form.field<PantrixDate?>("birthday", initial = null, Rules.required("Doğum gününüzü yazın"))
    val country = form.field<String?>("country", initial = null, Rules.required("Bir ülke seçin"))
    val terms = form.field("terms", initial = false, Rules.mustBeTrue("Koşulları kabul edin"))
    Column(
        modifier = Modifier.widthIn(max = 400.dp),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        PantrixTextField(field = name, modifier = Modifier.fillMaxWidth(), form = form, label = "Ad")
        PantrixTextField(
            field = email,
            modifier = Modifier.fillMaxWidth(),
            form = form,
            label = "E-posta",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        PantrixSecureTextField(
            field = password,
            modifier = Modifier.fillMaxWidth(),
            form = form,
            label = "Parola",
            supportingText = "En az 8 karakter"
        )
        PantrixSecureTextField(
            field = again,
            modifier = Modifier.fillMaxWidth(),
            form = form,
            label = "Parola, yeniden"
        )
        PantrixDateTextField(field = birthday, form = form, label = "Doğum günü", maxDate = rememberToday())
        PantrixSelect(
            field = country,
            options = COUNTRIES,
            modifier = Modifier.fillMaxWidth(),
            label = "Ülke",
            placeholder = "Seçin"
        )
        PantrixCheckbox(field = terms, label = "Kullanım koşullarını kabul ediyorum")
        PantrixButton(
            text = "Hesap aç",
            onClick = {
                scope.launch {
                    form.submit {
                        delay(SUBMIT_MILLIS)
                        report("Hesap açıldı: ${email.value}")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            form = form,
            tagKey = "sign_up"
        )
    }
}

/**
 * Uygulamanın kendi kuralı: `Rule`, değerin hatasını ya da null'u veren tek bir işlevdir. Burada kullanıcı adının üç
 * kuralı var: en az üç karakter (`Rules.minLength`), yalnız küçük harf, rakam ve alt çizgi (`Rules.matches`), ve
 * uygulamanın kendisi: ad alınmış olmamalı. Kurallar sırayla denenir; ilk geçmeyen hatayı verir.
 *
 * "Denetle" formu elle denetler: `validateAll()` bütün alanları dokunulmuş sayıp denetler, geçmeyen varsa
 * `focusFirstError()` odağı ilk hatalı alana verir. "admin", "pantrix" ya da "destek" yaz ve dene.
 */
@DemoExample(DemoComponent.Form, "Kendi kuralın", uses = ["HANDLE", "FreeHandle", "TAKEN_HANDLES"])
@Composable
internal fun FormOwnRule() {
    val report = LocalExampleEvents.current
    val form = rememberFormState()
    val handle = form.field(
        "handle",
        initial = "",
        Rules.minLength(3, "Kullanıcı adı en az 3 karakter olmalı"),
        Rules.matches(HANDLE, "Yalnız küçük harf, rakam ve alt çizgi"),
        FreeHandle
    )
    Column(
        modifier = Modifier.widthIn(max = 400.dp),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        PantrixTextField(
            field = handle,
            modifier = Modifier.fillMaxWidth(),
            label = "Kullanıcı adı",
            supportingText = "Örneğin ayse_42"
        )
        PantrixButton(
            text = "Denetle",
            onClick = {
                if (form.validateAll()) report("“${handle.value}” boşta") else form.focusFirstError()
            },
            variant = ButtonVariant.Outline,
            tagKey = "check_handle"
        )
    }
}

/**
 * Bir yorum satırı: gönderen, `form` alan bir `PantrixButton` değil, satırın sonundaki ikon düğmesidir.
 * `RegisterSubmit` Enter'ı onun işine bağlar; `form` verilen metin alanında Enter formu o işle gönderir.
 *
 * `isSubmitting` gönderme sürerken doğrudur: ikon düğmesinin yerinde bir spinner durur. İş bitince `reset()` alanı
 * başa döndürür: yeni bir yorum hatasız ve boş başlar. Boş bir yorumu göndermeyi dene: hata görünür, odak alanda kalır.
 */
@DemoExample(DemoComponent.Form, "Enter ve kendi gönderme düğmen", uses = ["SUBMIT_MILLIS"])
@Composable
internal fun FormRegisterSubmit() {
    val report = LocalExampleEvents.current
    val scope = rememberCoroutineScope()
    val form = rememberFormState()
    val comment = form.field(
        "comment",
        initial = "",
        Rules.notBlank("Bir şey yazın"),
        Rules.maxLength(280, "Yorum en çok 280 karakter olabilir")
    )
    val send: () -> Unit = {
        scope.launch {
            form.submit {
                delay(SUBMIT_MILLIS)
                report("Gönderildi: ${comment.value}")
                form.reset()
            }
        }
    }
    form.RegisterSubmit(send)
    Row(
        modifier = Modifier.widthIn(max = 480.dp),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalAlignment = Alignment.Top
    ) {
        PantrixTextField(
            field = comment,
            modifier = Modifier.weight(1f),
            form = form,
            placeholder = "Bir yorum yaz",
            contentDescription = "Yorum"
        )
        if (form.isSubmitting) {
            PantrixSpinner(contentDescription = "Gönderiliyor")
        } else {
            PantrixIconButton(
                imageVector = PantrixIcons.ArrowForward,
                contentDescription = "Gönder",
                onClick = send,
                variant = ButtonVariant.Solid,
                tagKey = "send"
            )
        }
    }
}

/**
 * Formun durumunu okumak: `isValid` hiçbir hata göstermeden formun geçip geçmediğini, `fields` alanlarını söyler; her
 * alanın `isValid()`'i, `touched`'ı ve `error`'u vardır. Alttaki satırlar yazdıkça değişir.
 *
 * "Kayıtlı adresi getir" alanlara `reset(değer)` ile yeni bir başlangıç değeri verir: sunucudan gelen bir kayıt gibi,
 * dokunulmamış ve hatasız. "Baştan başla" `form.reset()` ile her alanı ilk değerine döndürür.
 */
@DemoExample(DemoComponent.Form, "Formun durumu ve başa dönmek", uses = ["POSTCODE", "ADDRESS_LABELS"])
@Composable
internal fun FormStateAndReset() {
    val form = rememberFormState()
    val street = form.field("street", initial = "", Rules.notBlank("Sokağı yazın"))
    val city = form.field("city", initial = "", Rules.notBlank("Şehri yazın"))
    val postcode = form.field("postcode", initial = "", Rules.matches(POSTCODE, "Posta kodu beş rakamdır"))
    Column(
        modifier = Modifier.widthIn(max = 400.dp),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        PantrixTextField(field = street, modifier = Modifier.fillMaxWidth(), label = "Sokak")
        PantrixTextField(field = city, modifier = Modifier.fillMaxWidth(), label = "Şehir")
        PantrixTextField(
            field = postcode,
            modifier = Modifier.fillMaxWidth(),
            label = "Posta kodu",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        val missing = form.fields.filterNot { it.isValid() }.map { ADDRESS_LABELS.getValue(it.id) }
        PantrixText(
            text = if (form.isValid) "Adres tam" else "Eksik: ${missing.joinToString()}",
            style = PantrixTheme.typography.footnote,
            tagKey = "address_state"
        )
        PantrixText(
            text = "Dokunulan alan: ${form.fields.count { it.touched }} / ${form.fields.size}, " +
                "hata gösteren: ${form.fields.count { it.error != null }}",
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
            PantrixButton(
                text = "Kayıtlı adresi getir",
                onClick = {
                    street.reset("Atatürk Bulvarı 12")
                    city.reset("Ankara")
                    postcode.reset("06690")
                },
                variant = ButtonVariant.Outline,
                tagKey = "saved_address"
            )
            PantrixButton(
                text = "Baştan başla",
                onClick = form::reset,
                variant = ButtonVariant.Text,
                tagKey = "start_over"
            )
        }
    }
}

/**
 * Bir `field` almayan bileşen de forma katılır: alanın `value`'sunu gösterir, değişince `onValueChange`'i, odaktan
 * çıkınca `onFocusLost`'u çağırır, `error`'u kendisi yazar. `focusRequester` ona bağlanınca `focusFirstError()` odağı
 * oraya da verebilir. Burada teslimat zamanı bir `PantrixSegmentButton`'dur ve seçilmeden sipariş verilmez.
 *
 * Bir zaman seçmeden "Siparişi ver"e bas: segmentin altında hata görünür ve odak segmente gider.
 */
@DemoExample(DemoComponent.Form, "Elle bağlanan bir bileşen", uses = ["DELIVERY_SLOTS"])
@Composable
internal fun FormBoundByHand() {
    val report = LocalExampleEvents.current
    val form = rememberFormState()
    val slot = form.field<String?>("delivery", initial = null, Rules.required("Bir teslimat zamanı seçin"))
    val note = form.field("note", initial = "", Rules.maxLength(80, "Not en çok 80 karakter olabilir"))
    var hadFocus by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier.widthIn(max = 400.dp),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
            PantrixText(text = "Teslimat zamanı", style = PantrixTheme.typography.footnote)
            PantrixSegmentButton(
                options = DELIVERY_SLOTS,
                selected = slot.value,
                onSelect = slot::onValueChange,
                modifier = Modifier
                    .focusRequester(slot.focusRequester)
                    .onFocusChanged { focus ->
                        if (hadFocus && !focus.hasFocus) slot.onFocusLost()
                        hadFocus = focus.hasFocus
                    },
                tagKey = slot.id
            )
            slot.error?.let { error ->
                PantrixText(
                    text = error,
                    style = PantrixTheme.typography.footnote,
                    color = PantrixTheme.colors.danger.color
                )
            }
        }
        PantrixTextField(field = note, modifier = Modifier.fillMaxWidth(), form = form, label = "Kuryeye not")
        PantrixButton(
            text = "Siparişi ver",
            onClick = {
                val chosen = DELIVERY_SLOTS.first { it.value == slot.value }
                report("Sipariş verildi: ${chosen.label}")
            },
            form = form,
            tagKey = "order"
        )
    }
}

/** Bir e-posta adresinin kabaca biçimi: bir @, öncesinde ve sonrasında boşluksuz bir şey, sonrasında bir nokta. */
private val EMAIL = Regex("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")

/** Kullanıcı adının harfleri: küçük harf, rakam ve alt çizgi. */
private val HANDLE = Regex("[a-z0-9_]+")

/** Alınmış kullanıcı adları. */
private val TAKEN_HANDLES = setOf("admin", "pantrix", "destek")

/** Uygulamanın kendi kuralı: alınmış bir ad geçmez. */
private val FreeHandle = Rule<String> { value -> "“$value” alınmış".takeIf { value.lowercase() in TAKEN_HANDLES } }

/** Beş rakamlı bir posta kodu. */
private val POSTCODE = Regex("[0-9]{5}")

/** Adres alanlarının ekrandaki adları, alanların kimliğine göre. */
private val ADDRESS_LABELS = mapOf("street" to "sokak", "city" to "şehir", "postcode" to "posta kodu")

/** Kayıt formunun ülkeleri. */
private val COUNTRIES = listOf(
    SelectOption("TR", "Türkiye"),
    SelectOption("DE", "Almanya"),
    SelectOption("NL", "Hollanda"),
    SelectOption("GB", "Birleşik Krallık")
)

/** Bir siparişin teslimat zamanları. */
private val DELIVERY_SLOTS = listOf(
    SegmentOption<String?>("morning", "Sabah", tagKey = "morning"),
    SegmentOption<String?>("afternoon", "Öğleden sonra", tagKey = "afternoon"),
    SegmentOption<String?>("evening", "Akşam", tagKey = "evening")
)

/** Bir gönderimin sürdüğü kadar: düğmenin yükleniyor görünmesi için. */
private const val SUBMIT_MILLIS = 1_200L

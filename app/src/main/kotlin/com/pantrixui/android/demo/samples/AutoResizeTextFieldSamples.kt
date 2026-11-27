package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.insert
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.autoresizetextfield.PantrixAutoResizeTextField
import com.pantrixui.android.components.inputs.textfield.TextFieldColors
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.overlay.snackbar.LocalPantrixSnackbars
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.shape.ShapeRole
import kotlinx.coroutines.launch

/**
 * Yazısı görünür kalmak için küçülen metin alanı: bir tutar, bir kart numarası, kısa bir not; bütünü okunan her şey.
 * Yazı kutuya sığdığı sürece stilinin boyutundadır; sığmayınca sığacak kadar küçülür, silindikçe yeniden büyür. Kutu
 * yazıyla birlikte genişlemez.
 *
 * Etiketi, kutusu ve yardım metni `PantrixTextField`'ınkilerdir ve onun `style` ile `colors`'ını alır.
 * `TextFieldState` üstüne kuruludur; `value` ve `onValueChange` alan ve bir formun alanını alan birer biçimi daha
 * vardır.
 *
 * - **Değişmeyen kutu.** Kutunun eni stilindeki en az genişlik ya da çağıranın verdiğidir; uzayan yazı onu
 *   genişletmez, sığacak kadar küçülür.
 * - **En büyük boyut.** `textStyle` yazının en büyük hâlinin stilidir: temanın bir yazı rolü, bir tutar için
 *   `headline` gibi. Verilmezse `body`'dir. Stiline göre kısa kalan kutu, o stilin bir satırını alacak kadar uzar.
 * - **En küçük boyut.** `minFontSize` yazının inebileceği en küçük boyuttur: sp olarak, ya da stilin boyutunun bir
 *   payı olan em olarak. Verilmezse temanın `footnote` boyutudur. O boyutta da sığmayan yazı her alandaki gibi kayar.
 * - **Birkaç satır.** `lineLimits = TextFieldLineLimits.MultiLine(...)` ile yazı satırlara bölünür ve kutu en az satır
 *   sayısından en çoğuna kadar onunla uzar. Oradan sonra kutunun boyu değişmez, yazı satır aralığıyla birlikte küçülür.
 * - **Verilen yükseklik.** Alana verilen yükseklik satır sayısından önce gelir: kutu onu doldurur ve yazı o yüksekliğe
 *   sığdırılır.
 * - **Sığdırılan, gösterilen yazıdır.** `outputTransformation`'ın yalnızca gösterirken eklediği binlik ayırıcılar ve
 *   klavyenin o an yazmakta olduğu da hesaba girer. Yer tutucu yazının stilindedir ve uzunsa o da küçülür.
 * - **Küçülen, yazının boyutudur.** Hiçbir şey olduğundan küçük çizilmez: imleç, seçim ve tutamaçları yazının o anki
 *   boyutundadır.
 * - **Üç biçim.** `state` alan biçimde metin durumdan okunur. `value` ve `onValueChange` alan biçim metni çağıranda
 *   tutar ve satırlarını `singleLine`, `minLines`, `maxLines` ile alır. `field` alan biçim bir formun alanına bağlanır.
 * - **Metin alanından gelenler.** `label`, `placeholder`, `supportingText`, `error`, ikonlar, `showClearButton`,
 *   `maxLength`, klavye ve dönüşümler metin alanındaki gibidir.
 * - **Otomasyon.** `tagKey` ile alan `AutoResizeTextField_<tagKey>`, temizleme düğmesi
 *   `AutoResizeTextFieldClear_<tagKey>` adını alır. Alan odağı aldığını ve temizlendiğini bildirir, metnini asla.
 */
@DemoPage(
    DemoComponent.AutoResizeTextField,
    api = [
        "PantrixAutoResizeTextField",
        "TextFieldStyle",
        "TextFieldColors",
        "rememberFormState",
        "FormState.field",
        "Rules"
    ]
)
internal object AutoResizeTextFieldDemo

/**
 * En az yazılan: bir `TextFieldState` ve bir etiket. Alana genişlik verilmedi: kutu stilindeki en az genişliktedir ve
 * yazıyla birlikte genişlemez. Adres o kutuya sığmayacak kadar uzun, bu yüzden küçülmüş olarak çizilir.
 *
 * Yazmaya devam et: yazı en küçük boyutuna, temanın `footnote` boyutuna kadar küçülür; orada küçülmeyi bırakır ve her
 * alandaki gibi kayar. Sil: yazı yeniden büyür, ama stilinin boyutunu, burada `body`'yi, geçmez.
 */
@DemoExample(DemoComponent.AutoResizeTextField, "En yalın hâli")
@Composable
internal fun AutoResizeTextFieldPlain() {
    PantrixAutoResizeTextField(
        state = rememberTextFieldState("Atatürk Bulvarı No: 125, Daire 14, Çankaya"),
        label = "Adres",
        tagKey = "plain_address"
    )
}

/**
 * Bir havale tutarı, temanın en büyük stilinde: `textStyle = PantrixTheme.typography.display`. Birkaç rakam kutuyu
 * doldurur; sonrakilerle rakamlar kutuya sığacak kadar küçülür, kutunun eni de boyu da aynı kalır. Kutu, bu stilin bir
 * satırını alacak kadar uzundur.
 *
 * Klavyesi ondalık klavyedir, tutar olmayanı bir giriş dönüşümü geri çevirir, binlik noktaları da bir çıkış dönüşümü
 * yalnızca gösterirken koyar. Sığdırılan, çizilen yazıdır: noktalar da hesaba girer.
 *
 * Metin kullanılacağı anda durumdan okunur: düğmeye basılınca `amount.text`. Okunan, yazılan metindir; gösterimde
 * eklenen noktalar onun parçası değildir.
 */
@DemoExample(
    DemoComponent.AutoResizeTextField,
    "Büyük yazılan bir tutar",
    uses = ["AnAmount", "AMOUNT", "GroupedInThousands"]
)
@Composable
internal fun AutoResizeTextFieldAmount() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    val amount = rememberTextFieldState()
    PantrixAutoResizeTextField(
        state = amount,
        modifier = Modifier.fillMaxWidth(),
        label = "Tutar",
        placeholder = "0",
        supportingText = "Yazdıkça küçülür, sildikçe büyür",
        trailingIcon = { PantrixText(text = "TL") },
        showClearButton = true,
        textStyle = PantrixTheme.typography.display,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        inputTransformation = AnAmount,
        outputTransformation = GroupedInThousands,
        tagKey = "transfer_amount"
    )
    PantrixButton(
        text = "Gönder",
        onClick = {
            val entered = amount.text.toString()
            val message = if (entered.isEmpty()) "Bir tutar yazın" else "$entered TL gönderilecek"
            scope.launch { snackbars?.show(message = message, tagKey = "amount_read") }
        },
        tagKey = "send_amount"
    )
}

/**
 * Üç alan da `title` stilinde aynı adresi tutar. Adres hiçbirinin kutusuna sığmaz, bu yüzden her biri kendi en küçük
 * boyutuna inmiştir. İlkinde `minFontSize` verilmedi: yazı temanın `footnote` boyutuna kadar küçülür. İkincide en
 * küçük boyut 14 sp'dir. Üçüncüde em olarak verildi: `0.8.em`, stilin kendi boyutunun onda sekizi.
 *
 * En küçük boyutunda da sığmayan yazı küçülmeyi bırakır ve her alandaki gibi kayar. Stilin kendi boyutunda ya da
 * üstünde bir `minFontSize` yazıyı hiç küçültmez.
 */
@DemoExample(DemoComponent.AutoResizeTextField, "En küçük boyut")
@Composable
internal fun AutoResizeTextFieldSmallestSize() {
    val address = "Atatürk Bulvarı No: 125, Daire 14, Kızılay Mahallesi, Çankaya, Ankara"
    PantrixAutoResizeTextField(
        state = rememberTextFieldState(address),
        label = "Verilmedi: footnote boyutu",
        textStyle = PantrixTheme.typography.title,
        tagKey = "smallest_default"
    )
    PantrixAutoResizeTextField(
        state = rememberTextFieldState(address),
        label = "En küçük 14 sp",
        textStyle = PantrixTheme.typography.title,
        minFontSize = 14.sp,
        tagKey = "smallest_sp"
    )
    PantrixAutoResizeTextField(
        state = rememberTextFieldState(address),
        label = "En küçük 0,8 em",
        textStyle = PantrixTheme.typography.title,
        minFontSize = 0.8.em,
        tagKey = "smallest_em"
    )
}

/**
 * On altı rakamlı bir kart numarası. Çağıran numarayı bir `String` olarak tutar: alan onu gösterir ve her değişikliği
 * sorar, rakam olmayan bir değişiklik alınmadığı için de gösterilmez. Yardım metni o `String`'ten üretilir. Bu biçim
 * satırlarını `singleLine`, `minLines` ve `maxLines` ile alır.
 *
 * Yazı `title` stilindedir ve sığmadığı kutuda küçülür. En küçük boyutu etiket boyutudur
 * (`minFontSize = PantrixTheme.typography.label.fontSize`): numara ondan küçük yazılmaz. Yer tutucu da yazının
 * stilindedir.
 */
@DemoExample(DemoComponent.AutoResizeTextField, "Metnini String olarak tutan alan")
@Composable
internal fun AutoResizeTextFieldCardNumber() {
    var number by rememberSaveable { mutableStateOf("") }
    val missing = 16 - number.length
    PantrixAutoResizeTextField(
        value = number,
        onValueChange = { if (it.all(Char::isDigit)) number = it },
        modifier = Modifier.fillMaxWidth(),
        label = "Kart numarası",
        placeholder = "0000000000000000",
        supportingText = if (missing == 0) "Numara tamam" else "$missing rakam daha",
        maxLength = 16,
        showCharacterCount = false,
        textStyle = PantrixTheme.typography.title,
        minFontSize = PantrixTheme.typography.label.fontSize,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        contentType = ContentType.CreditCardNumber,
        tagKey = "card_number"
    )
}

/**
 * `field` alan biçim değerini, hatasını ve adını formdaki alanından alır: IBAN eksik bırakılıp çıkılırsa kuralın mesajı
 * yardım metninin yerine geçer. `form` verilen alanda klavyenin eylem tuşu formu "IBAN'ı kaydet" düğmesi üzerinden
 * gönderir. Forma bağlı bir alanın metni formdaki alanın değeridir: ayrıca alınması gerekmez.
 *
 * Yirmi altı karakter `callout` stilinde dar bir kutuya sığmaz: yazı küçülür ve IBAN'ın bütünü görünür kalır.
 */
@DemoExample(DemoComponent.AutoResizeTextField, "Forma bağlı bir IBAN", uses = ["IBAN"])
@Composable
internal fun AutoResizeTextFieldIbanForm() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    val form = rememberFormState()
    PantrixAutoResizeTextField(
        field = form.field("iban", initial = "", Rules.matches(IBAN, "TR ile başlayan 26 karakterli bir IBAN yazın")),
        modifier = Modifier.fillMaxWidth(),
        form = form,
        label = "IBAN",
        placeholder = "TR000000000000000000000000",
        supportingText = "Uzun olsa da bütünü görünür",
        showClearButton = true,
        maxLength = 26,
        textStyle = PantrixTheme.typography.callout,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters)
    )
    PantrixButton(
        text = "IBAN'ı kaydet",
        onClick = {
            scope.launch { form.submit { snackbars?.show(message = "IBAN kaydedildi", tagKey = "iban_saved") } }
        },
        form = form,
        tagKey = "save_iban"
    )
}

/**
 * `lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 2, maxHeightInLines = 4)` ile yazı satırlara
 * bölünür: kutu iki satır boyundadır ve yazıyla birlikte dört satıra kadar büyür. Not dört satırı geçince kutu aynı
 * kalır, yazı satır aralığıyla birlikte sığacak kadar küçülür. Enter yeni satır açar.
 *
 * Metin kullanılacağı anda durumdan okunur: düğmeye basılınca `note.text`.
 */
@DemoExample(DemoComponent.AutoResizeTextField, "Birkaç satırlık bir not")
@Composable
internal fun AutoResizeTextFieldCourierNote() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    val note = rememberTextFieldState()
    PantrixAutoResizeTextField(
        state = note,
        modifier = Modifier.fillMaxWidth(),
        label = "Kuryeye not",
        placeholder = "Zili çalmayın, kapıya bırakın",
        supportingText = "Dört satıra kadar büyür, sonra yazı küçülür",
        showClearButton = true,
        maxLength = 280,
        lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 2, maxHeightInLines = 4),
        tagKey = "courier_note"
    )
    PantrixButton(
        text = "Notu kaydet",
        onClick = {
            val written = note.text.toString()
            val message = if (written.isBlank()) "Bir not yazın" else "Not kaydedildi: ${written.length} karakter"
            scope.launch { snackbars?.show(message = message, tagKey = "note_saved") }
        },
        tagKey = "save_note"
    )
}

/**
 * Bir hediye kartına yazılan mesaj, yüksekliği verilen bir alanda: `Modifier.height(180.dp)`. Yükseklik alanın
 * bütününündür: kutu, etiketle yardım metninin bıraktığını doldurur ve mesaj kısayken de aynı boydadır. Yazı `title`
 * stilinde başlar; kutuya sığmayınca bütünü görünecek en büyük boyuta iner, silindikçe yeniden büyür.
 *
 * Satır sınırı verilmemiştir (`TextFieldLineLimits.MultiLine()`): yazının sığacağı yer alanın yüksekliğidir.
 */
@DemoExample(DemoComponent.AutoResizeTextField, "Yüksekliği verilen alan", uses = ["CARD_MESSAGE"])
@Composable
internal fun AutoResizeTextFieldCardMessage() {
    PantrixAutoResizeTextField(
        state = rememberTextFieldState(CARD_MESSAGE),
        modifier = Modifier.fillMaxWidth().height(180.dp),
        label = "Kart mesajı",
        supportingText = "Alanın yüksekliği sabit: yazı sığmak için küçülür",
        showClearButton = true,
        maxLength = 280,
        textStyle = PantrixTheme.typography.title,
        lineLimits = TextFieldLineLimits.MultiLine(),
        tagKey = "card_message"
    )
}

/**
 * `supportingText` kutunun altında durur. `error = true` kenarlığı, etiketi, yardım metnini ve imleci `danger` rolüne
 * çevirir ve mesaj ekran okuyucuya hata olarak bildirilir. Alan hatada başlar: 75.000, günlük limitin üstünde. Bir
 * rakam sil: hata kalkar.
 *
 * Hatayı alan değil çağıran hesaplar; burada `amount.text`'i okuyarak. Okunan, yazılan rakamlardır: binlik noktaları
 * yalnızca çizilir.
 */
@DemoExample(
    DemoComponent.AutoResizeTextField,
    "Yardım metni ve hata",
    uses = ["DigitsOnly", "GroupedInThousands"]
)
@Composable
internal fun AutoResizeTextFieldSupportingTextAndError() {
    val amount = rememberTextFieldState("75000")
    val typed = amount.text.toString().toLongOrNull() ?: 0L
    val overLimit = typed > 50_000
    PantrixAutoResizeTextField(
        state = amount,
        modifier = Modifier.fillMaxWidth(),
        label = "Çekilecek tutar",
        supportingText = if (overLimit) "Günlük limiti aşıyor: en çok 50.000 TL" else "Günlük limit 50.000 TL",
        error = overLimit,
        trailingIcon = { PantrixText(text = "TL") },
        showClearButton = true,
        maxLength = 9,
        showCharacterCount = false,
        textStyle = PantrixTheme.typography.headline,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        inputTransformation = DigitsOnly,
        outputTransformation = GroupedInThousands,
        tagKey = "withdrawal"
    )
}

/**
 * `readOnly = true` alan değiştirilemez, ama odaklanır ve metni seçilip kopyalanır. Bakiye `headline` stilindedir ve
 * binlik noktalarıyla gösterilir; sığmadığı kutuda, yazılabilen bir alandaki gibi küçülür.
 *
 * `enabled = false` alan temanın devre dışı renkleriyle çizilir ve odak almaz. Yazısı yine kutusuna sığdırılır.
 */
@DemoExample(
    DemoComponent.AutoResizeTextField,
    "Salt okunur ve devre dışı",
    uses = ["GroupedInThousands"]
)
@Composable
internal fun AutoResizeTextFieldReadOnlyAndDisabled() {
    PantrixAutoResizeTextField(
        state = rememberTextFieldState("125000000000000,00"),
        modifier = Modifier.fillMaxWidth(),
        readOnly = true,
        label = "Bakiye",
        supportingText = "Salt okunur: headline stilinde, sığmak için küçüldü",
        trailingIcon = { PantrixText(text = "TL") },
        textStyle = PantrixTheme.typography.headline,
        outputTransformation = GroupedInThousands,
        tagKey = "balance"
    )
    PantrixAutoResizeTextField(
        state = rememberTextFieldState("4543 60** **** 0719"),
        modifier = Modifier.fillMaxWidth(),
        enabled = false,
        label = "Kayıtlı kart",
        supportingText = "Devre dışı: bu ödemede değiştirilemez",
        textStyle = PantrixTheme.typography.title,
        tagKey = "saved_card"
    )
}

/**
 * Bu alanın kendi stil ve renk sınıfı yoktur: `PantrixTextField`'ın `TextFieldColors`'ını ve `TextFieldStyle`'ını
 * alır. Metin alanlarını yeniden biçimleyen bir ürün bunu da biçimlemiş olur.
 *
 * İlk alanda yazı, odaktaki kenarlık ve imleç uygulamanın kendi morudur. İkincinin kutusu tam yuvarlaktır:
 * `TextFieldStyle(shape = ShapeRole.Full)`. `textStyle` ile `style` ayrı şeylerdir: ilki yazının, ikincisi kutunun
 * stilidir.
 */
@DemoExample(DemoComponent.AutoResizeTextField, "Kendi renkleri ve stili")
@Composable
internal fun AutoResizeTextFieldOwnColorsAndStyle() {
    val own = ownColors()
    PantrixAutoResizeTextField(
        state = rememberTextFieldState("2026 Bahar Kampanyası"),
        modifier = Modifier.fillMaxWidth(),
        label = "Kampanya adı",
        textStyle = PantrixTheme.typography.title,
        colors = TextFieldColors(focusedBorder = own.color, text = own.color, cursor = own.color),
        tagKey = "own_colors"
    )
    PantrixAutoResizeTextField(
        state = rememberTextFieldState("PX-2026-0914"),
        modifier = Modifier.fillMaxWidth(),
        label = "Takip numarası",
        textStyle = PantrixTheme.typography.title,
        style = TextFieldStyle(shape = ShapeRole.Full),
        tagKey = "pill"
    )
}

/**
 * En çok on iki haneli, virgülden sonra en çok iki haneli bir tutar olmayan değişikliği bütünüyle geri çevirir.
 * Ondalık klavyenin noktasını virgüle çevirir: klavyenin hangisini yazdığı cihazın diline bağlıdır.
 */
private val AnAmount = InputTransformation {
    val typed = asCharSequence().toString()
    val amount = typed.replace('.', ',')
    when {
        !AMOUNT.matches(amount) -> revertAllChanges()
        amount != typed -> replace(0, length, amount)
    }
}

/** Rakamlar, ve istenirse bir virgülle en çok iki ondalık hane. */
private val AMOUNT = Regex("""\d{0,12}(,\d{0,2})?""")

/** Tutarın tam kısmını sağdan üçer üçer noktalarla ayırır. Noktalar yalnızca çizilir, metne girmez. */
private val GroupedInThousands = OutputTransformation {
    val whole = asCharSequence().indexOf(',').let { comma -> if (comma < 0) length else comma }
    // Sağdan sola: sonra eklenen her nokta, önce eklenenlerin solunda kalır ve yerlerini kaydırmaz.
    var at = whole - 3
    while (at > 0) {
        insert(at, ".")
        at -= 3
    }
}

/** Rakam olmayan bir şey içeren değişikliği bütünüyle geri çevirir. */
private val DigitsOnly = InputTransformation {
    if (!asCharSequence().all(Char::isDigit)) revertAllChanges()
}

/** `title` boyutunda kutusuna sığmayacak kadar uzun bir kart mesajı. */
private const val CARD_MESSAGE = "İyi ki doğdun! Yeni yaşın sana sağlık, mutluluk ve bolca neşe getirsin. " +
    "Birlikte geçireceğimiz daha nice güzel yıllara."

/** Bir Türkiye IBAN'ının biçimi: TR ve yirmi dört rakam. */
private val IBAN = Regex("""TR\d{24}""")

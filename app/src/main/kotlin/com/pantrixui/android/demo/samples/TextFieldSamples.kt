package com.pantrixui.android.demo.samples

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.insert
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.inputs.textfield.TextFieldColors
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.overlay.snackbar.LocalPantrixSnackbars
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.platform.numberKeyboardOptions
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.shape.ShapeRole
import kotlinx.coroutines.launch

/**
 * Kullanıcının yazdığı metin: bir ad, bir e-posta adresi, birkaç satırlık bir not. Etiketi kutunun üstünde durur ve
 * yerinden oynamaz: yer tutucuyu örtmez, yazarken de okunur. Kutunun altında yardım metni ya da hatanın mesajı, iki
 * ucunda ikonlar, sonunda alanı boşaltan bir düğme ve altında bir karakter sayacı olabilir.
 *
 * Alan bir `TextFieldState` üstüne kuruludur: metni, seçimi ve klavyenin o an yazmakta olduğunu birlikte tutar. Bu
 * yüzden klavyeye eskimiş bir metin verilmez: bazı klavyelerde harf kaybettiren ve imleci sıçratan budur. Metnini
 * `String` olarak tutan kod için `value` ve `onValueChange` alan, bir formun alanı için `field` alan birer
 * `PantrixTextField` daha vardır.
 *
 * - **Üç biçim.** `state` alan biçimde metin durumdan okunur: kullanılacağı yerde `state.text`, yazıldıkça izlemek
 *   için `snapshotFlow { state.text.toString() }`. `value` ve `onValueChange` alan biçim metni çağıranda tutar ve
 *   süzmeyi `onValueChange` yapar. `field` alan biçim değerini, hatasını ve adını formdaki alanından alır.
 * - **Etiket ve yer tutucu.** `label` kutunun üstünde yazar ve alanın TalkBack'teki adıdır; etikete basmak da imleci
 *   kutuya koyar. `placeholder` alan boşken görünür. Etiketi olmayan alanın adını `contentDescription` söyler.
 * - **Yardım metni ve hata.** `supportingText` kutunun altında yazar. `error` kenarlığı, etiketi, yardım metnini ve
 *   imleci `danger` rolüne çevirir; yardım metni o zaman neyin düzeltileceğini söyleyen mesajdır ve TalkBack'e hata
 *   olarak bildirilir.
 * - **İkonlar ve temizleme düğmesi.** `leadingIcon` metnin önünde, `trailingIcon` arkasında durur. `showClearButton`
 *   alan boş değilken onu boşaltan bir düğme gösterir: düğme imleci alanda bırakır ve Tab durağı değildir.
 * - **Uzunluk sınırı.** `maxLength` sınırı aşacak değişikliği bütünüyle geri çevirir ve kutunun altına sayacı yazar
 *   ("12/120"); `showCharacterCount = false` sayacı gizler.
 * - **Birkaç satır.** `lineLimits = TextFieldLineLimits.MultiLine(...)` ile kutu metniyle birlikte uzar ve Enter yeni
 *   satır açar. Alana yükseklik verilirse kutu onu doldurur ve sığmayan metin kutunun içinde kayar.
 * - **Klavye ve dönüşümler.** `keyboardOptions` klavyenin türünü ve eylem tuşunu seçer, `onKeyboardAction` o tuşa
 *   basılınca çağrılır. Sayı yazılan ve eylemi olan alan klavyesini `numberKeyboardOptions` ile ister: türü ve eylem
 *   tuşunu birlikte verir. `inputTransformation` yazılanı alana girmeden değiştirir ya da geri çevirir;
 *   `outputTransformation` metni değiştirmeden nasıl gösterileceğini söyler. `contentType` Android'e alanın ne
 *   tuttuğunu söyler: otomatik doldurma alanı doldurabilsin diye.
 * - **Odak, devre dışı ve salt okunur.** Odağı kutunun kenarlığı gösterir: `primary` renginde ve daha kalın, ayrıca
 *   bir halka çizilmez. Bir dialog'un ya da sheet'in altında kalan alan odağını korur, ama dinlenirken ve imleçsiz
 *   çizilir. `enabled = false` alan odak almaz; `readOnly` alan odaklanır, metni seçilir ve kopyalanır.
 * - **Stil ve renkler.** `style` (`TextFieldStyle`) kutunun şeklini, ölçülerini ve kenarlığını, `colors`
 *   (`TextFieldColors`) renklerini değiştirir: yalnızca verilen alanlar. Devre dışı alan ne verilirse verilsin temanın
 *   devre dışı renklerindedir.
 * - **Yazının boyu.** Yazılan yazı ve yer tutucu stilin `textRole`'üyle yazılır: `body` (16sp), Material 3'ün bir
 *   alanı yazdığı gibi. Select'in kutusu ve sayfaya atlama alanı da onunla yazar.
 * - **Yazı yönü.** Her paragraf yönünü kendi ilk harfinden alır: Arapça bir formda yazılan e-posta adresi `ada@`
 *   diye okunur, `@ada` diye değil. Metin düzenin yanına hizalanır ve etiketinin tarafında kalır.
 */
@DemoPage(
    DemoComponent.TextField,
    api = [
        "PantrixTextField",
        "TextFieldStyle",
        "TextFieldColors",
        "numberKeyboardOptions",
        "rememberFormState",
        "FormState.field",
        "Rules"
    ]
)
internal object TextFieldDemo

/**
 * En az yazılan: bir `TextFieldState` ve bir etiket. Durum `rememberTextFieldState()` ile kurulur ve yazılan metin
 * ondan okunur; alttaki satır `name.text`'i yazıldıkça gösterir.
 *
 * Etiket kutunun üstünde durur ve yerinden oynamaz; etikete basmak da imleci kutuya koyar. Odağı kutunun kenarlığı
 * gösterir. `tagKey` alanın test etiketini kurar: `TextField_<tagKey>`.
 */
@DemoExample(DemoComponent.TextField, "En yalın hâli")
@Composable
internal fun TextFieldPlain() {
    val name = rememberTextFieldState()
    PantrixTextField(
        state = name,
        modifier = Modifier.fillMaxWidth(),
        label = "Ad",
        tagKey = "name"
    )
    PantrixText(
        text = if (name.text.isEmpty()) "Henüz bir şey yazılmadı" else "Yazılan: ${name.text}",
        color = PantrixTheme.colors.textSecondary
    )
}

/**
 * Etiketi olmayan bir arama alanı: adını TalkBack'e `contentDescription` söyler. Yer tutucu da aynı şeyi söylediği
 * için TalkBack onu ayrıca okumaz: alan boşken adı iki kez söylenmez.
 *
 * `leadingIcon` metnin önünde durur. Yuva içine konanı boyutlandırmaz; ikon, alanın stilindeki boyutu alır:
 * `PantrixTheme.style(TextFieldStyle).iconSize`. `showClearButton` alan boş değilken onu boşaltan düğmeyi gösterir;
 * düğme imleci alanda bırakır.
 *
 * `keyboardOptions` klavyenin eylem tuşunu "Ara" yapar, `onKeyboardAction` o tuşa basılınca çağrılır. Bir şey yazıp
 * klavyenin arama tuşuna ya da takılı bir klavyede Enter'a bas: uygulamanın snackbar'ı arananı söyler.
 */
@DemoExample(DemoComponent.TextField, "Etiketsiz bir arama alanı")
@Composable
internal fun TextFieldSearch() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    val query = rememberTextFieldState()
    PantrixTextField(
        state = query,
        modifier = Modifier.fillMaxWidth(),
        placeholder = "Sipariş ara",
        leadingIcon = {
            PantrixIcon(
                imageVector = PantrixIcons.Search,
                contentDescription = null,
                size = PantrixTheme.style(TextFieldStyle).iconSize
            )
        },
        showClearButton = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        onKeyboardAction = { scope.launch { snackbars?.show(message = "Aranan: ${query.text}", tagKey = "searched") } },
        contentDescription = "Sipariş ara",
        tagKey = "search"
    )
}

/**
 * `leadingIcon` metnin önünde, `trailingIcon` arkasında durur: sağdan sola bir düzende yer değiştirirler. İkisi de
 * ikincil yazı rengini alır; yuvaya konan bir yazı da, ikinci alandaki "kg" gibi, o renkte çizilir.
 *
 * Temizleme düğmesi `trailingIcon`'dan önce durur ve Tab durağı değildir: her alandan sonra bir durak, takılı bir
 * klavyeyle bir formu geçmek için gereken basışı ikiye katlardı. TalkBack düğmeye yine de bir düğme olarak ulaşır.
 */
@DemoExample(DemoComponent.TextField, "Önde ve arkada ikon")
@Composable
internal fun TextFieldIcons() {
    val iconSize = PantrixTheme.style(TextFieldStyle).iconSize
    PantrixTextField(
        state = rememberTextFieldState(),
        modifier = Modifier.fillMaxWidth(),
        label = "Kullanıcı adı",
        leadingIcon = { PantrixIcon(imageVector = PantrixIcons.Person, contentDescription = null, size = iconSize) },
        tagKey = "username"
    )
    PantrixTextField(
        state = rememberTextFieldState("72"),
        modifier = Modifier.fillMaxWidth(),
        label = "Ağırlık",
        trailingIcon = { PantrixText(text = "kg") },
        showClearButton = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        tagKey = "weight"
    )
}

/**
 * `supportingText` kutunun altında, küçük yazıyla durur. `error = true` olunca kenarlık, etiket, yardım metni ve imleç
 * `danger` rolüne döner; yardım metni o zaman neyin düzeltileceğini söyleyen mesajdır ve TalkBack'e hata olarak
 * bildirilir. Birkaç harf yaz: şifre sekiz karakterden kısa kaldıkça alan hatadadır ve kaç karakterin eksik olduğunu
 * söyler.
 *
 * Bu alan metnini `TextFieldState` yerine bir `String` olarak tutar: `value` gösterilir, her değişiklik
 * `onValueChange` ile sorulur. Şifre `visualTransformation` ile nokta nokta çizilir. `remember` ile tutulur,
 * `rememberSaveable` ile değil: kaydedilen durum diske yazılabilir. Metnini gösteren düğmesi olan şifre alanı
 * `PantrixSecureTextField`'dır.
 */
@DemoExample(DemoComponent.TextField, "Yardım metni ve hata")
@Composable
internal fun TextFieldSupportingTextAndError() {
    var password by remember { mutableStateOf("") }
    val missing = 8 - password.length
    val tooShort = password.isNotEmpty() && missing > 0
    PantrixTextField(
        value = password,
        onValueChange = { password = it },
        modifier = Modifier.fillMaxWidth(),
        label = "Şifre",
        supportingText = if (tooShort) "$missing karakter daha" else "En az 8 karakter",
        error = tooShort,
        showClearButton = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        visualTransformation = PasswordVisualTransformation(),
        contentType = ContentType.NewPassword,
        tagKey = "password"
    )
}

/**
 * `value` ve `onValueChange` alan `PantrixTextField`: alan `value`'yu gösterir ve kullanıcının her değişikliğini
 * `onValueChange` ile sorar. Geri çağrının almadığı değişiklik gösterilmez: süzme orada yapılır, bu biçim
 * `inputTransformation` almaz. Sorulan metin bir sonraki kareye kadar `value` olarak geri dönmelidir, yoksa alan eski
 * metni gösterir ve imleç sıçrar: metni, geri çağrının hemen yazdığı bir durumda tut; metin bir akışta yaşıyorsa
 * `state` alan biçimi seç.
 *
 * Bu biçim satırlarını `singleLine`, `minLines` ve `maxLines` ile alır ve söylenmedikçe tek satırdır. Buradaki alana,
 * başka bir yerden yapıştırılmış gibi, iki satırlık bir adres verildi: alan satır sonunu boşluk olarak gösterir ve
 * ikinci satır kesilmez; tutulan metin olduğu gibi kalır.
 */
@DemoExample(DemoComponent.TextField, "Metnini String olarak tutan alan")
@Composable
internal fun TextFieldHeldAsString() {
    var address by remember { mutableStateOf("Bağdat Cad. No: 12\nKat 3, Daire 8") }
    PantrixTextField(
        value = address,
        onValueChange = { address = it },
        modifier = Modifier.fillMaxWidth(),
        label = "Adres (tek satır)",
        supportingText = "Metindeki satır sonu boşluk olarak görünür",
        showClearButton = true,
        tagKey = "address_line"
    )
}

/**
 * Metnini `String` olarak tutan biçim, satırlarını `lineLimits` ile değil `singleLine`, `minLines` ve `maxLines` ile
 * alır. İlk alan iki satır boyundadır ve dört satıra kadar uzar; oradan sonra metni içinde kaydırır.
 *
 * Klavyenin eylem tuşunu da `onKeyboardAction` değil `keyboardActions` karşılar: `keyboardOptions`'ın adlandırdığı
 * eylem için ne yapılacağını söyler. İkinci alana bir şey yazıp klavyenin eylem tuşuna bas: uygulamanın snackbar'ı
 * yazılanı söyler.
 */
@DemoExample(DemoComponent.TextField, "String biçiminde satırlar ve eylem tuşu")
@Composable
internal fun TextFieldValueLinesAndAction() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf("") }
    var nickname by remember { mutableStateOf("") }
    PantrixTextField(
        value = message,
        onValueChange = { message = it },
        modifier = Modifier.fillMaxWidth(),
        label = "Mesaj",
        singleLine = false,
        minLines = 2,
        maxLines = 4,
        tagKey = "message"
    )
    PantrixTextField(
        value = nickname,
        onValueChange = { nickname = it },
        modifier = Modifier.fillMaxWidth(),
        label = "Takma ad",
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(
            onDone = { scope.launch { snackbars?.show(message = "Takma ad: $nickname") } }
        ),
        tagKey = "nickname"
    )
}

/**
 * `lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3)` kutuyu üç satır boyunda başlatır; kutu metniyle
 * birlikte uzar ve Enter yeni satır açar. Takılı bir klavyede Tab bir sekme yazmaz, odağı ilerletir: yoksa klavyeyle
 * alandan ileri çıkılamazdı.
 *
 * `maxLength = 120` sınırı aşacak değişikliği bütünüyle geri çevirir: yazı sınırda durur, sığmayan bir yapıştırma hiç
 * alınmaz. Karakterler `String.length`'in saydığı gibi sayılır, bu yüzden bir emoji iki sayılabilir. Sayaç kutunun
 * altında, yardım metninin karşısında yazar. Kodla verilen metin kesilmez: sınırı aşıyorsa kullanıcı onu yine
 * kısaltabilir.
 */
@DemoExample(DemoComponent.TextField, "Birkaç satır ve karakter sayacı")
@Composable
internal fun TextFieldSeveralLines() {
    PantrixTextField(
        state = rememberTextFieldState(),
        modifier = Modifier.fillMaxWidth(),
        label = "Kurye notu",
        placeholder = "Zil çalışmıyor, kapıyı çalın",
        supportingText = "Kuryeye iletilir",
        maxLength = 120,
        lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3),
        tagKey = "note"
    )
}

/**
 * Alana verilen yükseklik alanın bütününündür: `Modifier.height(160.dp)`. Etiket üstte, yardım metni ve sayaç altta
 * kalır; kutu ikisinin bıraktığı yüksekliği doldurur ve sığmayan metin kutunun içinde kayar. Alanın hiçbir parçası
 * verilen yüksekliğin dışına taşmaz.
 *
 * Temizleme düğmesine bas: metin boşalınca da kutu aynı boydadır.
 */
@DemoExample(DemoComponent.TextField, "Yüksekliği verilen alan", uses = ["INSTRUCTIONS"])
@Composable
internal fun TextFieldFixedHeight() {
    PantrixTextField(
        state = rememberTextFieldState(INSTRUCTIONS),
        modifier = Modifier.fillMaxWidth().height(160.dp),
        label = "Teslimat talimatı",
        supportingText = "Alanın yüksekliği sabit: metin kutunun içinde kayar",
        showClearButton = true,
        maxLength = 400,
        lineLimits = TextFieldLineLimits.MultiLine(),
        tagKey = "instructions"
    )
}

/**
 * `inputTransformation` kullanıcının her değişikliğini alana girmeden görür: buradaki, rakam olmayan bir şey içeren
 * değişikliği bütünüyle geri çevirir. `maxLength` ile birlikte önce dönüşüm çalışır, sınır onun geçirdiğine uygulanır.
 *
 * `outputTransformation` metni değiştirmeden nasıl gösterileceğini söyler: numaranın boşlukları yalnızca çizilir.
 * "5321234567" yaz: kutuda "532 123 45 67" görünür, alttaki satırın okuduğu `phone.text` ise boşluksuzdur.
 */
@DemoExample(
    DemoComponent.TextField,
    "Giriş ve çıkış dönüşümleri",
    uses = ["DigitsOnly", "PhoneSpaces"]
)
@Composable
internal fun TextFieldTransformations() {
    val phone = rememberTextFieldState()
    PantrixTextField(
        state = phone,
        modifier = Modifier.fillMaxWidth(),
        label = "Cep telefonu",
        placeholder = "5XX XXX XX XX",
        supportingText = "Başında sıfır olmadan, on rakam",
        maxLength = 10,
        showCharacterCount = false,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        inputTransformation = DigitsOnly,
        outputTransformation = PhoneSpaces,
        tagKey = "phone"
    )
    PantrixText(text = "Tutulan metin: \"${phone.text}\"", color = PantrixTheme.colors.textSecondary)
}

/**
 * Sayı yazılan ve yazılınca bir şey yapan alan klavyesini `numberKeyboardOptions` ile ister: klavyenin türünü ve eylem
 * tuşunu birlikte verir. Android'in sayı klavyesi eylemi kendi tuşunda gösterir; takılı bir klavye onu Enter ile
 * gönderir.
 *
 * Bir adet yaz ve klavyenin eylem tuşuna ya da Enter'a bas: uygulamanın snackbar'ı adedi söyler. Sayı klavyesinde bir
 * işaret ve bir ayırıcı, takılı bir klavyede bütün harfler de vardır: onları alan geri çevirir
 * (`inputTransformation`).
 */
@DemoExample(DemoComponent.TextField, "Sayı alanı ve eylem tuşu", uses = ["DigitsOnly"])
@Composable
internal fun TextFieldNumberAndAction() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    val quantity = rememberTextFieldState()
    PantrixTextField(
        state = quantity,
        modifier = Modifier.fillMaxWidth(),
        label = "Adet",
        maxLength = 4,
        showCharacterCount = false,
        keyboardOptions = numberKeyboardOptions(ImeAction.Done),
        onKeyboardAction = {
            scope.launch { snackbars?.show(message = "Adet: ${quantity.text}", tagKey = "quantity") }
        },
        inputTransformation = DigitsOnly,
        tagKey = "quantity"
    )
}

/**
 * `field` alan `PantrixTextField` değerini, hatasını ve adını formdaki alanından alır. `tagKey` verilmez: alanın
 * `id`'si otomasyon anahtarıdır (`TextField_<id>`). Boş bir alanın dışına çıkılırsa kuralın mesajı yardım metninin
 * yerine geçer; hata ilk kez o zaman görünür.
 *
 * `form` verilen alanda klavyenin eylem tuşu formu gönderir. İlk alanda "İleri" tuşu odağı sonraki alana taşır;
 * ikincide eylem tuşu formu "Kaydet" düğmesi üzerinden gönderir ve hatalı bir alan varsa odak ona gider. İki alanı da
 * boş bırakıp "Kaydet"e bas.
 */
@DemoExample(DemoComponent.TextField, "Forma bağlı alanlar", uses = ["EMAIL"])
@Composable
internal fun TextFieldProfileForm() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    val form = rememberFormState()
    PantrixTextField(
        field = form.field("full_name", initial = "", Rules.notBlank("Adınızı yazın")),
        modifier = Modifier.fillMaxWidth(),
        form = form,
        label = "Ad soyad",
        supportingText = "Kartınızda yazdığı gibi",
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
        contentType = ContentType.PersonFullName
    )
    PantrixTextField(
        field = form.field("email", initial = "", Rules.matches(EMAIL, "Geçerli bir e-posta adresi yazın")),
        modifier = Modifier.fillMaxWidth(),
        form = form,
        label = "E-posta",
        placeholder = "ad@ornek.com",
        showClearButton = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        contentType = ContentType.EmailAddress
    )
    PantrixButton(
        text = "Kaydet",
        onClick = {
            scope.launch { form.submit { snackbars?.show(message = "Bilgiler kaydedildi", tagKey = "profile_saved") } }
        },
        form = form,
        tagKey = "save_profile"
    )
}

/**
 * `enabled = false` alanı temanın devre dışı renkleriyle çizer: alan odak almaz, yazılamaz ve TalkBack'e devre dışı
 * olduğu söylenir.
 *
 * `readOnly = true` yalnızca değiştirmeyi kapatır: alan odaklanır, metni seçilir ve kopyalanır.
 */
@DemoExample(DemoComponent.TextField, "Devre dışı ve salt okunur")
@Composable
internal fun TextFieldDisabledAndReadOnly() {
    PantrixTextField(
        state = rememberTextFieldState("Pantrix A.Ş."),
        modifier = Modifier.fillMaxWidth(),
        enabled = false,
        label = "Devre dışı",
        supportingText = "Kuruluşunuz belirler",
        tagKey = "company"
    )
    PantrixTextField(
        state = rememberTextFieldState("SIP-2026-0914"),
        modifier = Modifier.fillMaxWidth(),
        readOnly = true,
        label = "Salt okunur",
        supportingText = "Değiştirilemez; seçilip kopyalanabilir",
        tagKey = "order_no"
    )
}

/**
 * `colors` ile verilen renkler kullanılır, verilmeyenler temadaki rolünde kalır. İlk alanın renkleri sabit yazılmaz,
 * temanın `success` rolünden alınır: koyu temada da yerini bulur. Kutunun dolgusu rolün yumuşak tonudur; yazı ve ikon
 * o tonun üstünde okunan renktedir; kenarlık ve imleç rolün kendi rengidir. Etiket, yardım metni ve hata rengi
 * verilmemiştir: temadaki hâlleriyle kalır.
 *
 * İkinci alanda yalnızca iki renk verildi, uygulamanın kendi moru: odaktaki kenarlık ve imleç. Alana bas ve bir şey
 * yazıp seç: seçimin tutamaçları ve zemini de imlecin rengini alır.
 */
@DemoExample(DemoComponent.TextField, "Kendi renkleri")
@Composable
internal fun TextFieldOwnColors() {
    val success = PantrixTheme.colors.success
    PantrixTextField(
        state = rememberTextFieldState("PANTRIX10"),
        modifier = Modifier.fillMaxWidth(),
        label = "İndirim kodu",
        supportingText = "Kod geçerli: %10 indirim",
        leadingIcon = {
            PantrixIcon(
                imageVector = PantrixIcons.Check,
                contentDescription = null,
                size = PantrixTheme.style(TextFieldStyle).iconSize
            )
        },
        showClearButton = true,
        colors = TextFieldColors(
            container = success.container,
            border = success.color,
            hoveredBorder = success.color,
            focusedBorder = success.color,
            text = success.onContainer,
            icon = success.onContainer,
            cursor = success.color
        ),
        tagKey = "coupon"
    )
    val own = ownColors()
    PantrixTextField(
        state = rememberTextFieldState(),
        modifier = Modifier.fillMaxWidth(),
        label = "Davet kodu",
        placeholder = "PX-0000",
        colors = TextFieldColors(focusedBorder = own.color, cursor = own.color),
        tagKey = "own_colors"
    )
}

/**
 * `style` bu çağrının kendi stilidir: yalnızca verdiği alanlar değişir, gerisi temanın stilinden gelir.
 *
 * İlk alan tam yuvarlak bir kutudur: `TextFieldStyle(shape = ShapeRole.Full)`. İkincisi aynı stili alır ama birkaç
 * satırlıdır: tam yuvarlak bir kutunun eğrisi metnin ilk satırına gireceği için alan `ShapeRole.Large` ile çizilir.
 * Üçüncüsünde `height` kutunun en az yüksekliğini büyütür; tek satır kutunun ortasında durur.
 */
@DemoExample(DemoComponent.TextField, "Kendi stili")
@Composable
internal fun TextFieldOwnStyle() {
    PantrixTextField(
        state = rememberTextFieldState(),
        modifier = Modifier.fillMaxWidth(),
        placeholder = "Ürün ara",
        showClearButton = true,
        style = TextFieldStyle(shape = ShapeRole.Full),
        contentDescription = "Ürün ara",
        tagKey = "pill"
    )
    PantrixTextField(
        state = rememberTextFieldState(),
        modifier = Modifier.fillMaxWidth(),
        label = "Yorum",
        lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 2),
        style = TextFieldStyle(shape = ShapeRole.Full),
        tagKey = "pill_comment"
    )
    PantrixTextField(
        state = rememberTextFieldState(),
        modifier = Modifier.fillMaxWidth(),
        label = "Başlık",
        style = TextFieldStyle(height = 56.dp),
        tagKey = "tall"
    )
}

/**
 * `interactionSource` alanın etkileşimlerini dışarı taşır: odağını, üstündeki fareyi ve basışlarını. Verilmezse alan
 * kendi kaynağını tutar. Alttaki satır aynı kaynaktan okur: alana bas; bir fare bağlıysa imleci kutunun üstüne getir.
 *
 * Fareyi kutu bildirir: etiketin ve yardım metninin üstündeki fare sayılmaz.
 */
@DemoExample(DemoComponent.TextField, "Etkileşimleri dışarıdan izlemek")
@Composable
internal fun TextFieldInteractions() {
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val hovered by interactions.collectIsHoveredAsState()
    PantrixTextField(
        state = rememberTextFieldState(),
        modifier = Modifier.fillMaxWidth(),
        label = "Konu",
        supportingText = "Fare yalnızca kutunun üstündeyken sayılır",
        interactionSource = interactions,
        tagKey = "observed"
    )
    PantrixText(
        text = "Odakta: ${if (focused) "evet" else "hayır"} · Fare üstünde: ${if (hovered) "evet" else "hayır"}",
        color = PantrixTheme.colors.textSecondary
    )
}

/** Rakam olmayan bir şey içeren değişikliği bütünüyle geri çevirir. */
private val DigitsOnly = InputTransformation {
    if (!asCharSequence().all(Char::isDigit)) revertAllChanges()
}

/** Numarayı "532 123 45 67" diye boşluklarla ayırır. Boşluklar yalnızca çizilir, metne girmez. */
private val PhoneSpaces = OutputTransformation {
    // Sondan başa: sonra eklenen her boşluk, önce eklenenlerin solunda kalır ve yerlerini kaydırmaz.
    listOf(8, 6, 3).forEach { at -> if (length > at) insert(at, " ") }
}

/** Kutusuna sığmayacak kadar uzun bir teslimat talimatı. */
private const val INSTRUCTIONS = "Apartmanın sokak kapısı kilitli olur: zile iki kez basın.\n" +
    "Kimse açmazsa bekçi kulübesine bırakın.\n" +
    "Koli ağırsa asansörü kullanın, üçüncü kat.\n" +
    "Kapıda köpek var: havlar ama ısırmaz.\n" +
    "Akşam altıdan sonra evde olurum.\n" +
    "Ulaşamazsanız kapıcıyı arayın."

/** Bir ad, bir @ işareti ve noktalı bir alan adı: örnek için yeterli bir e-posta denetimi. */
private val EMAIL = Regex("""\S+@\S+\.\S+""")

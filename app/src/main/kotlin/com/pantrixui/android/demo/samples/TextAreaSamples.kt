package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.common.TextLimit
import com.pantrixui.android.components.inputs.textarea.PantrixTextArea
import com.pantrixui.android.components.inputs.textfield.TextFieldColors
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.overlay.snackbar.LocalPantrixSnackbars
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.keyboard.clearFocusOnTap
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.shape.ShapeRole
import kotlinx.coroutines.launch

/**
 * Birkaç satırlık metin: bir yorum, bir mesaj, bir not. Kutu boşken en az satırı kadardır, yazıldıkça satır satır
 * uzar, en çok satırına varınca metin kutunun içinde kayar ve kutunun sonundaki ince çubuk ne kadar kaydığını
 * gösterir. Etiketi, kutusu ve yardım metni `PantrixTextField`'ınkidir; onun stilini ve renklerini alır.
 *
 * - **Üç biçim.** `state` alan biçim metni bir `TextFieldState`'te tutar. `value` ve `onValueChange` alan biçim metni
 *   çağıranda tutar; altındaki metin alanı ne kadar kaydığını söylemediği için onun kutusunda çubuk yoktur. `field`
 *   alan biçim değerini, hatasını ve adını formdaki alanından alır.
 * - **Satırlar.** `minLines` (varsayılan 3) kutunun en az, `maxLines` (varsayılan 8) en çok kaç satır olduğunu söyler.
 *   Alana `Modifier.height` verilirse satırların yerine o yükseklik geçer ve metin kutunun içinde kayar.
 * - **Enter yeni satırdır.** Ekran klavyesinin eylem tuşu her zaman yeni satırdır: başka bir eylem onun yerini alırdı.
 *   Göndermek `onSubmit`'tir: takılı bir klavyede Ctrl+Enter. Ekran klavyesinde bu tuşlar yoktur; ekran bir gönder
 *   düğmesi de verir. Tab odağı sonraki alana taşır, sekme yazmaz.
 * - **Yumuşak sınır.** `maxLength` aşılabilir (`TextLimit.Allow`): sayaç sınırı geçince ne kadar geçtiğini sözle yazar
 *   ("12 karakter fazla"), sayaç ve kenarlık hata rengine döner. Sığmayan bir yapıştırma bütünüyle alınır, kullanıcı
 *   dilediği yerden kısaltır. Forma bağlı alanda sınırı aşan metinle form gönderilmez. `TextLimit.Block` metin
 *   alanındaki gibi sınırı aşan değişikliği bütünüyle geri çevirir.
 * - **Sayaç ve ekran okuyucu.** Sayaç sınıra kadar "120/500" yazar. TalkBack'e yazma durunca, sınırda ve sınırın
 *   ötesinde söylenir: her tuşta söylenseydi klavyenin kendi harf okumasının üstüne konuşurdu.
 * - **İkonlar ve temizleme düğmesi.** `leadingIcon`, `trailingIcon` ve `showClearButton` ilk satırın hizasında durur,
 *   kutunun ortasında değil.
 * - **Klavyeyi kapatmak.** Ekran klavyesinin eylem tuşu yeni satır olduğundan klavyeyi o kapatmaz. Ekranın kökündeki
 *   `Modifier.clearFocusOnTap()` alanın dışına dokununca odağı bırakır ve klavye kapanır; bu katalog da böyle yapar.
 * - **Stil, renkler ve yön.** `style` (`TextFieldStyle`) ve `colors` (`TextFieldColors`) metin alanınınkilerdir;
 *   çubuk `scrollBar` rengini alır. Sağdan sola bir düzende çubuk kutunun solundadır.
 */
@DemoPage(DemoComponent.TextArea, api = ["PantrixTextArea", "TextLimit", "Modifier.clearFocusOnTap"])
internal object TextAreaDemo

/**
 * Bir yorum alanı: boşken üç satırdır, yazıldıkça satır satır uzar ve sekiz satıra varınca metin kutunun içinde
 * kayar. Kutunun sonundaki ince çubuk metnin ne kadar kaydığını gösterir. Cümle büyük harfle başlar: klavye öyle
 * açılır.
 *
 * `maxLength = 500` sayacı kutunun altına yazar. Alttaki satır `comment.text`'i yazıldıkça okur.
 */
@DemoExample(DemoComponent.TextArea, "Büyüyen bir yorum")
@Composable
internal fun TextAreaComment() {
    val comment = rememberTextFieldState()
    PantrixTextArea(
        state = comment,
        modifier = Modifier.fillMaxWidth(),
        label = "Yorum",
        placeholder = "Ürün hakkında ne düşündünüz?",
        supportingText = "Yorumunuz herkese açık olur",
        maxLength = 500,
        tagKey = "comment"
    )
    PantrixText(
        text = "Satır sayısı: ${comment.text.lines().size}",
        color = PantrixTheme.colors.textSecondary
    )
}

/**
 * Alana verilen yükseklik alanın bütününündür: `Modifier.height(200.dp)`. Kutu, etiketin ve sayacın bıraktığı
 * yüksekliği doldurur; satırlar yerine o yükseklik geçer ve sığmayan metin kutunun içinde kayar.
 *
 * İkinci alana `heightIn(max = 320.dp)` verildi: kutu metniyle büyür ama 320dp'yi geçmez; geçecek metin kutunun içinde
 * kayar.
 */
@DemoExample(DemoComponent.TextArea, "Yüksekliği verilen alan", uses = ["DELIVERY_NOTES"])
@Composable
internal fun TextAreaFixedHeight() {
    PantrixTextArea(
        state = rememberTextFieldState(DELIVERY_NOTES),
        modifier = Modifier.fillMaxWidth().height(200.dp),
        label = "Teslimat talimatı",
        showClearButton = true,
        maxLength = 400,
        tagKey = "instructions"
    )
    PantrixTextArea(
        state = rememberTextFieldState(),
        modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
        label = "Ek not",
        supportingText = "En çok 320dp'ye kadar uzar",
        tagKey = "extra_note"
    )
}

/**
 * Sınır yumuşaktır: metin 140 karakteri geçebilir. Geçince sayaç ne kadar geçtiğini sözle yazar ("6 karakter
 * fazla"), sayaç ve kenarlık hata rengine döner ve alan TalkBack'e "Çok uzun" hatasıyla söylenir. Uzun bir metni
 * yapıştır: bütünüyle alınır, istediğin yerden kısaltabilirsin.
 *
 * TalkBack açıkken yaz ve dur: sayaç, yazma durduktan sonra bir kez söylenir.
 */
@DemoExample(DemoComponent.TextArea, "Yumuşak sınır ve sayaç", uses = ["ALMOST_A_POST"])
@Composable
internal fun TextAreaSoftLimit() {
    PantrixTextArea(
        state = rememberTextFieldState(ALMOST_A_POST),
        modifier = Modifier.fillMaxWidth(),
        label = "Gönderi",
        supportingText = "En çok 140 karakter",
        minLines = 2,
        maxLength = 140,
        // Varsayılan: metin sınırı geçebilir.
        overLimit = TextLimit.Allow,
        tagKey = "post"
    )
}

/**
 * `overLimit = TextLimit.Block` sınırı aşacak değişikliği bütünüyle geri çevirir: yazı sınırda durur, sığmayan bir
 * yapıştırma hiç alınmaz.
 *
 * Bu alan metnini `String` olarak tutar: `value` ve `onValueChange`. Sınırı aşan değişiklik `onValueChange`'e hiç
 * sorulmaz. Altındaki metin alanı ne kadar kaydığını söylemediği için bu biçimin kutusunda çubuk yoktur.
 */
@DemoExample(DemoComponent.TextArea, "Aşılamayan sınır, metni String olan alan")
@Composable
internal fun TextAreaBlockedLimit() {
    var reason by remember { mutableStateOf("") }
    PantrixTextArea(
        value = reason,
        onValueChange = { reason = it },
        modifier = Modifier.fillMaxWidth(),
        label = "İade nedeni",
        placeholder = "Kısaca yazın",
        minLines = 2,
        maxLines = 4,
        maxLength = 80,
        overLimit = TextLimit.Block,
        tagKey = "return_reason"
    )
}

/**
 * `onSubmit` takılı bir klavyede Ctrl+Enter ile çağrılır; Enter tek başına yeni satır açar. Ekran klavyesinde bu
 * tuşlar olmadığı için yanında bir "Gönder" düğmesi de var. Bir mesaj yaz ve Ctrl+Enter'a bas ya da düğmeye dokun:
 * uygulamanın snackbar'ı mesajın gönderildiğini söyler ve alan boşalır.
 *
 * Gönderme olay olarak bildirilir (`submit`); yazılan metin hiç bildirilmez.
 */
@DemoExample(DemoComponent.TextArea, "Ctrl+Enter ile göndermek")
@Composable
internal fun TextAreaSubmit() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    val message = rememberTextFieldState()
    val send = {
        if (message.text.isNotBlank()) {
            scope.launch { snackbars?.show(message = "Mesaj gönderildi", tagKey = "message_sent") }
            message.clearText()
        }
    }
    PantrixTextArea(
        state = message,
        modifier = Modifier.fillMaxWidth(),
        label = "Mesaj",
        placeholder = "Ctrl+Enter ile gönderin",
        minLines = 2,
        maxLines = 6,
        onSubmit = send,
        tagKey = "message"
    )
    PantrixButton(text = "Gönder", onClick = send, tagKey = "send_message")
}

/**
 * `field` alan `PantrixTextArea` değerini, hatasını ve adını formdaki alanından alır: `tagKey` verilmez, alanın
 * `id`'si otomasyon anahtarıdır (`TextArea_<id>`). `form` verilince Ctrl+Enter formu "Kaydet" düğmesi üzerinden
 * gönderir.
 *
 * Sınır yumuşaktır, ama form sınırı aşan metinle gönderilmez: alan "Çok uzun" hatasına düşer, sayaç ne kadar fazla
 * olduğunu söyler ve odak alana gider. Alanı boş bırakıp ya da 160 karakteri geçip "Kaydet"e bas.
 */
@DemoExample(DemoComponent.TextArea, "Forma bağlı alan")
@Composable
internal fun TextAreaForm() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    val form = rememberFormState()
    PantrixTextArea(
        field = form.field("bio", initial = "", Rules.notBlank("Kendinizi birkaç cümleyle anlatın")),
        modifier = Modifier.fillMaxWidth(),
        form = form,
        label = "Hakkımda",
        supportingText = "Profilinizde görünür",
        maxLength = 160
    )
    PantrixButton(
        text = "Kaydet",
        onClick = {
            scope.launch { form.submit { snackbars?.show(message = "Profil kaydedildi", tagKey = "bio_saved") } }
        },
        form = form,
        tagKey = "save_bio"
    )
}

/**
 * `enabled = false` alanı temanın devre dışı renkleriyle çizer: alan odak almaz, yazılamaz ve TalkBack'e devre dışı
 * olduğu söylenir.
 *
 * `readOnly = true` yalnızca değiştirmeyi kapatır: alan odaklanır, metni seçilir, kopyalanır ve kaydırılır.
 */
@DemoExample(DemoComponent.TextArea, "Devre dışı ve salt okunur", uses = ["RETURN_POLICY"])
@Composable
internal fun TextAreaDisabledAndReadOnly() {
    PantrixTextArea(
        state = rememberTextFieldState("Siparişiniz kargoya verildi; not eklenemez."),
        modifier = Modifier.fillMaxWidth(),
        enabled = false,
        label = "Kargo notu",
        minLines = 2,
        tagKey = "shipping_note"
    )
    PantrixTextArea(
        state = rememberTextFieldState(RETURN_POLICY),
        modifier = Modifier.fillMaxWidth(),
        readOnly = true,
        label = "İade koşulları",
        maxLines = 4,
        tagKey = "return_policy"
    )
}

/**
 * `colors` ve `style` metin alanınınkilerdir: `TextFieldColors` ve `TextFieldStyle`. Verilen renkler kullanılır,
 * verilmeyenler temadaki rolünde kalır. İlk alanın kenarlığı, imleci ve kaydırma çubuğu uygulamanın kendi morudur;
 * temizleme düğmesi ikon rengini alır.
 *
 * İkinci alanın stili kutuyu `ShapeRole.Large` ile daha yuvarlak çizer ve iç boşluğunu büyütür.
 */
@DemoExample(DemoComponent.TextArea, "Kendi renkleri ve stili", uses = ["DELIVERY_NOTES"])
@Composable
internal fun TextAreaOwnColorsAndStyle() {
    val own = ownColors()
    PantrixTextArea(
        state = rememberTextFieldState(DELIVERY_NOTES),
        modifier = Modifier.fillMaxWidth(),
        label = "Not",
        showClearButton = true,
        maxLines = 4,
        colors = TextFieldColors(
            focusedBorder = own.color,
            cursor = own.color,
            icon = own.color,
            scrollBar = own.color
        ),
        tagKey = "own_colors"
    )
    PantrixTextArea(
        state = rememberTextFieldState(),
        modifier = Modifier.fillMaxWidth(),
        label = "Açıklama",
        style = TextFieldStyle(shape = ShapeRole.Large, horizontalPadding = 20.dp, verticalPadding = 16.dp),
        tagKey = "own_style"
    )
}

/**
 * Sağdan sola bir düzende ikon ve temizleme düğmesi yer değiştirir ve kaydırma çubuğu kutunun solunda durur: satırın
 * sonu oradadır. Her paragraf yönünü kendi ilk harfinden alır.
 */
@DemoExample(DemoComponent.TextArea, "Sağdan sola", uses = ["ARABIC_NOTE"])
@Composable
internal fun TextAreaRightToLeft() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        PantrixTextArea(
            state = rememberTextFieldState(ARABIC_NOTE),
            modifier = Modifier.fillMaxWidth(),
            label = "ملاحظة",
            leadingIcon = {
                PantrixIcon(
                    imageVector = PantrixIcons.Person,
                    contentDescription = null,
                    size = PantrixTheme.style(TextFieldStyle).iconSize.toDp()
                )
            },
            showClearButton = true,
            maxLines = 3,
            maxLength = 200,
            tagKey = "arabic_note"
        )
    }
}

/**
 * Birkaç satırlık alanın ekran klavyesinde eylem tuşu yeni satırdır, klavyeyi kapatmaz; geri hareketi kapatır ama odak
 * alanda kalır. `Modifier.clearFocusOnTap()` bu sütunun boş bir yerine dokunulunca odağı bırakır ve klavye kapanır.
 * Alana ya da bir düğmeye dokunmak onlarındır: imleç yer değiştirir, düğme işini yapar. Kaydırmak dokunuş sayılmaz.
 *
 * Uygulamanın kökü de aynısını yapar: bu katalogda sayfanın herhangi bir boş yerine dokunmak klavyeyi kapatır.
 */
@DemoExample(DemoComponent.TextArea, "Dışarı dokununca klavye kapanır")
@Composable
internal fun TextAreaTapOutside() {
    Column(
        modifier = Modifier.fillMaxWidth().clearFocusOnTap(),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixTextArea(
            state = rememberTextFieldState(),
            modifier = Modifier.fillMaxWidth(),
            label = "Geri bildirim",
            minLines = 2,
            tagKey = "feedback"
        )
        PantrixText(
            text = "Klavyeyi kapatmak için buraya dokunun",
            color = PantrixTheme.colors.textSecondary
        )
    }
}

/** Kuryeye bırakılan uzun bir not: kutusundan taşar. */
private const val DELIVERY_NOTES =
    "Apartmanın arka kapısını kullanın; ön kapının zili çalışmıyor. Asansör cuma günleri bakımda olur, merdivenden " +
        "üçüncü kata çıkın. Evde yoksam paketi kapıcıya bırakabilirsiniz, adı Hasan Bey. Teşekkürler!"

/** Sınırına yaklaşmış bir gönderi: birkaç sözcük daha yazınca 140'ı geçer. */
private const val ALMOST_A_POST =
    "Yeni sürüm yayında! Karanlık tema, daha hızlı arama ve çevrimdışı mod geldi. Görüşlerinizi bekliyoruz; " +
        "yorumlarınız yol gösterir."

/** Salt okunur alanın uzun metni: kaydırılarak okunur. */
private const val RETURN_POLICY =
    "Ürünü teslim aldığınız günden itibaren 14 gün içinde iade edebilirsiniz. Ürün kullanılmamış, etiketleri " +
        "sökülmemiş ve orijinal ambalajında olmalıdır. İade kargo ücreti tarafımızca karşılanır. Ücretiniz, ürün " +
        "depomuza ulaştıktan sonra 3 iş günü içinde ödeme yaptığınız karta geri yatırılır."

/** Sağdan sola örneğin Arapça notu. */
private const val ARABIC_NOTE = "يرجى ترك الطرد عند البواب إذا لم أكن في المنزل. شكراً لكم!"

package com.pantrixui.android.demo.samples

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
import com.pantrixui.android.components.inputs.filledtextarea.PantrixFilledTextArea
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldColors
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldStyle
import com.pantrixui.android.components.overlay.snackbar.LocalPantrixSnackbars
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.shape.ShapeRole
import kotlinx.coroutines.launch

/**
 * Dolgulu kutuda birkaç satırlık metin: bir yorum, bir mesaj, bir not. Etiket kutunun içindedir: alan boşken ve
 * odakta değilken ilk satırın yerinde durur, alan odak alınca ya da metin yazılınca metnin üstüne çıkar. Kutu boşken
 * en az satırı kadardır, yazıldıkça satır satır uzar, en çok satırına varınca metin kutunun içinde kayar ve kutunun
 * sonundaki ince çubuk ne kadar kaydığını gösterir. Kutusu ve yardım metni `PantrixFilledTextField`'ınkidir; onun
 * stilini ve renklerini alır.
 *
 * - **Üç biçim.** `state` alan biçim metni bir `TextFieldState`'te tutar. `value` ve `onValueChange` alan biçim metni
 *   çağıranda tutar; altındaki metin alanı ne kadar kaydığını söylemediği için onun kutusunda çubuk yoktur. `field`
 *   alan biçim değerini, hatasını ve adını formdaki alanından alır.
 * - **Satırlar.** `minLines` (varsayılan 3) kutunun en az, `maxLines` (varsayılan 8) en çok kaç satır olduğunu söyler.
 *   Alana `Modifier.height` verilirse satırların yerine o yükseklik geçer ve metin kutunun içinde kayar.
 * - **Enter yeni satırdır.** Klavyenin eylem tuşu her zaman yeni satırdır. Göndermek `onSubmit`'tir: bir donanım
 *   klavyesinde Ctrl+Enter. Tab odağı sonraki alana taşır, sekme yazmaz.
 * - **Yumuşak sınır.** `maxLength` aşılabilir (`TextLimit.Allow`): sayaç sınırı geçince ne kadar geçtiğini sözle yazar
 *   ("12 karakter fazla"), sayaç ve çerçeve hata rengine döner. Forma bağlı alanda sınırı aşan metinle form
 *   gönderilmez. `TextLimit.Block` sınırı aşan değişikliği bütünüyle geri çevirir. Ekran okuyucuya sayaç yazma
 *   durunca, sınırda ve sınırın ötesinde söylenir.
 * - **İkonlar ve temizleme düğmesi.** `leadingIcon`, `trailingIcon` ve `showClearButton` ilk satırın hizasında durur.
 * - **Stil, renkler ve yön.** `style` (`FilledTextFieldStyle`) ve `colors` (`FilledTextFieldColors`) dolgulu metin
 *   alanınınkilerdir. Sağdan sola bir düzende ikon ve temizleme düğmesi yer değiştirir.
 */
@DemoPage(DemoComponent.FilledTextArea, api = ["PantrixFilledTextArea", "TextLimit"])
internal object FilledTextAreaDemo

/**
 * Bir yorum alanı: boşken üç satırdır ve etiketi ilk satırın yerinde durur; alana basınca etiket metnin üstüne
 * çıkar ve yer tutucu görünür. Yazıldıkça kutu satır satır uzar, sekiz satıra varınca metin kutunun içinde kayar.
 * Cümle büyük harfle başlar: klavye öyle açılır.
 *
 * `maxLength = 500` sayacı kutunun altına yazar. Alttaki satır `comment.text`'i yazıldıkça okur.
 */
@DemoExample(DemoComponent.FilledTextArea, "Büyüyen bir yorum")
@Composable
internal fun FilledTextAreaComment() {
    val comment = rememberTextFieldState()
    PantrixFilledTextArea(
        state = comment,
        modifier = Modifier.fillMaxWidth(),
        label = "Yorum",
        placeholder = "Ürün hakkında ne düşündünüz?",
        supportingText = "Yorumunuz herkese açık olur",
        maxLength = 500,
        tagKey = "filled_comment"
    )
    PantrixText(
        text = "Satır sayısı: ${comment.text.lines().size}",
        color = PantrixTheme.colors.textSecondary
    )
}

/**
 * Alana verilen yükseklik alanın bütününündür: `Modifier.height(200.dp)`. Kutu, sayacın bıraktığı yüksekliği
 * doldurur; satırlar yerine o yükseklik geçer ve sığmayan metin kutunun içinde kayar.
 *
 * İkinci alana `heightIn(max = 320.dp)` verildi: kutu yazıldıkça satır satır uzar, en çok 320dp'ye kadar; ondan sonra
 * metin kutunun içinde kayar.
 */
@DemoExample(DemoComponent.FilledTextArea, "Yüksekliği verilen alan", uses = ["DELIVERY_NOTES"])
@Composable
internal fun FilledTextAreaFixedHeight() {
    PantrixFilledTextArea(
        state = rememberTextFieldState(DELIVERY_NOTES),
        modifier = Modifier.fillMaxWidth().height(200.dp),
        label = "Teslimat talimatı",
        showClearButton = true,
        maxLength = 400,
        tagKey = "filled_instructions"
    )
    PantrixFilledTextArea(
        state = rememberTextFieldState(),
        modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
        label = "Ek not",
        supportingText = "En çok 320dp'ye kadar uzar",
        tagKey = "filled_extra_note"
    )
}

/**
 * Sınır yumuşaktır: metin 140 karakteri geçebilir. Geçince sayaç ne kadar geçtiğini sözle yazar ("6 karakter
 * fazla"), sayaç ve çerçeve hata rengine döner ve alan ekran okuyucuya "Çok uzun" hatasıyla söylenir. Uzun bir metni
 * yapıştır: bütünüyle alınır, istediğin yerden kısaltabilirsin.
 *
 * TalkBack açıkken yaz ve dur: sayaç, yazma durduktan sonra bir kez söylenir.
 */
@DemoExample(DemoComponent.FilledTextArea, "Yumuşak sınır ve sayaç", uses = ["ALMOST_A_POST"])
@Composable
internal fun FilledTextAreaSoftLimit() {
    PantrixFilledTextArea(
        state = rememberTextFieldState(ALMOST_A_POST),
        modifier = Modifier.fillMaxWidth(),
        label = "Gönderi",
        supportingText = "En çok 140 karakter",
        minLines = 2,
        maxLength = 140,
        // Varsayılan: metin sınırı geçebilir.
        overLimit = TextLimit.Allow,
        tagKey = "filled_post"
    )
}

/**
 * `overLimit = TextLimit.Block` sınırı aşacak değişikliği bütünüyle geri çevirir: yazı sınırda durur, sığmayan bir
 * yapıştırma hiç alınmaz.
 *
 * Bu alan metnini `String` olarak tutar: `value` ve `onValueChange`. Sınırı aşan değişiklik `onValueChange`'e hiç
 * sorulmaz. Altındaki metin alanı ne kadar kaydığını söylemediği için bu biçimin kutusunda çubuk yoktur.
 */
@DemoExample(DemoComponent.FilledTextArea, "Aşılamayan sınır, metni String olan alan")
@Composable
internal fun FilledTextAreaBlockedLimit() {
    var reason by remember { mutableStateOf("") }
    PantrixFilledTextArea(
        value = reason,
        onValueChange = { reason = it },
        modifier = Modifier.fillMaxWidth(),
        label = "İade nedeni",
        placeholder = "Kısaca yazın",
        minLines = 2,
        maxLines = 4,
        maxLength = 80,
        overLimit = TextLimit.Block,
        tagKey = "filled_return_reason"
    )
}

/**
 * `onSubmit` bir donanım klavyesinde Ctrl+Enter ile çağrılır; Enter tek başına yeni satır açar. Ekran klavyesinde bu
 * tuşlar olmadığı için yanında bir "Gönder" düğmesi de var. Bir mesaj yaz ve Ctrl+Enter'a ya da düğmeye bas:
 * uygulamanın snackbar'ı mesajın gönderildiğini söyler ve alan boşalır.
 *
 * Gönderme olay olarak bildirilir (`submit`); yazılan metin hiç bildirilmez.
 */
@DemoExample(DemoComponent.FilledTextArea, "Ctrl+Enter ile göndermek")
@Composable
internal fun FilledTextAreaSubmit() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    val message = rememberTextFieldState()
    val send = {
        if (message.text.isNotBlank()) {
            scope.launch { snackbars?.show(message = "Mesaj gönderildi", tagKey = "filled_message_sent") }
            message.clearText()
        }
    }
    PantrixFilledTextArea(
        state = message,
        modifier = Modifier.fillMaxWidth(),
        label = "Mesaj",
        placeholder = "Ctrl+Enter ile gönderin",
        minLines = 2,
        maxLines = 6,
        onSubmit = send,
        tagKey = "filled_message"
    )
    PantrixButton(text = "Gönder", onClick = send, tagKey = "filled_send_message")
}

/**
 * `field` alan `PantrixFilledTextArea` değerini, hatasını ve adını formdaki alanından alır: `tagKey` verilmez,
 * alanın `id`'si otomasyon anahtarıdır (`FilledTextArea_<id>`). `form` verilince Ctrl+Enter formu "Kaydet" düğmesi
 * üzerinden gönderir.
 *
 * Sınır yumuşaktır, ama form sınırı aşan metinle gönderilmez: alan "Çok uzun" hatasına düşer, sayaç ne kadar fazla
 * olduğunu söyler ve odak alana gider. Alanı boş bırakıp ya da 160 karakteri geçip "Kaydet"e bas.
 */
@DemoExample(DemoComponent.FilledTextArea, "Forma bağlı alan")
@Composable
internal fun FilledTextAreaForm() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    val form = rememberFormState()
    PantrixFilledTextArea(
        field = form.field("filled_bio", initial = "", Rules.notBlank("Kendinizi birkaç cümleyle anlatın")),
        modifier = Modifier.fillMaxWidth(),
        form = form,
        label = "Hakkımda",
        supportingText = "Profilinizde görünür",
        maxLength = 160
    )
    PantrixButton(
        text = "Kaydet",
        onClick = {
            scope.launch { form.submit { snackbars?.show(message = "Profil kaydedildi", tagKey = "filled_bio_saved") } }
        },
        form = form,
        tagKey = "filled_save_bio"
    )
}

/**
 * `enabled = false` alanı temanın devre dışı renkleriyle çizer: alan odak almaz, yazılamaz ve ekran okuyucuya devre
 * dışı olduğu söylenir.
 *
 * `readOnly = true` yalnızca değiştirmeyi kapatır: alan odaklanır, metni seçilir, kopyalanır ve kaydırılarak okunur.
 */
@DemoExample(DemoComponent.FilledTextArea, "Devre dışı ve salt okunur", uses = ["RETURN_POLICY"])
@Composable
internal fun FilledTextAreaDisabledAndReadOnly() {
    PantrixFilledTextArea(
        state = rememberTextFieldState("Siparişiniz kargoya verildi; not eklenemez."),
        modifier = Modifier.fillMaxWidth(),
        enabled = false,
        label = "Kargo notu",
        minLines = 2,
        tagKey = "filled_shipping_note"
    )
    PantrixFilledTextArea(
        state = rememberTextFieldState(RETURN_POLICY),
        modifier = Modifier.fillMaxWidth(),
        readOnly = true,
        label = "İade koşulları",
        maxLines = 4,
        tagKey = "filled_return_policy"
    )
}

/**
 * `colors` ve `style` dolgulu metin alanınınkilerdir: `FilledTextFieldColors` ve `FilledTextFieldStyle`. Verilen
 * renkler kullanılır, verilmeyenler temadaki rolünde kalır. İlk alanın odaktaki çerçevesi, imleci ve kaydırma çubuğu
 * uygulamanın kendi morudur; temizleme düğmesi ikon rengini alır.
 *
 * İkinci alanın stili kutuyu `ShapeRole.Large` ile daha yuvarlak çizer ve iç boşluğunu büyütür.
 */
@DemoExample(DemoComponent.FilledTextArea, "Kendi renkleri ve stili", uses = ["DELIVERY_NOTES"])
@Composable
internal fun FilledTextAreaOwnColorsAndStyle() {
    val own = ownColors()
    PantrixFilledTextArea(
        state = rememberTextFieldState(DELIVERY_NOTES),
        modifier = Modifier.fillMaxWidth(),
        label = "Not",
        showClearButton = true,
        maxLines = 4,
        colors = FilledTextFieldColors(
            focusedOutline = own.color,
            cursor = own.color,
            icon = own.color,
            scrollBar = own.color
        ),
        tagKey = "filled_own_colors"
    )
    PantrixFilledTextArea(
        state = rememberTextFieldState(),
        modifier = Modifier.fillMaxWidth(),
        label = "Açıklama",
        style = FilledTextFieldStyle(shape = ShapeRole.Large, horizontalPadding = 20.dp, verticalPadding = 16.dp),
        tagKey = "filled_own_style"
    )
}

/**
 * Sağdan sola bir düzende ikon ve temizleme düğmesi yer değiştirir ve kaydırma çubuğu kutunun solunda durur: satırın
 * sonu oradadır. Her paragraf yönünü kendi ilk harfinden alır.
 */
@DemoExample(DemoComponent.FilledTextArea, "Sağdan sola", uses = ["ARABIC_NOTE"])
@Composable
internal fun FilledTextAreaRightToLeft() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        PantrixFilledTextArea(
            state = rememberTextFieldState(ARABIC_NOTE),
            modifier = Modifier.fillMaxWidth(),
            label = "ملاحظة",
            leadingIcon = {
                PantrixIcon(
                    imageVector = PantrixIcons.Person,
                    contentDescription = null,
                    size = PantrixTheme.style(FilledTextFieldStyle).iconSize.toDp()
                )
            },
            showClearButton = true,
            maxLines = 3,
            maxLength = 200,
            tagKey = "filled_arabic_note"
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

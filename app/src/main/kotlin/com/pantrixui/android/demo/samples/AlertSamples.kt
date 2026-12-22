package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.alert.AlertActionPlacement
import com.pantrixui.android.components.container.alert.AlertColors
import com.pantrixui.android.components.container.alert.AlertStyle
import com.pantrixui.android.components.container.alert.AlertTone
import com.pantrixui.android.components.container.alert.AlertVariant
import com.pantrixui.android.components.container.alert.PantrixAlert
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.button.buttonColors
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.snackbar.LocalPantrixSnackbars
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import kotlinx.coroutines.launch

/**
 * Kullanıcının o an yaptığı işle ilgili bir mesaj, ilgili olduğu şeyin yanında: az önce gönderilen form, silinmek
 * üzere olan satır, bir kez daha bakılması gereken alan.
 *
 * Alert içeriğin içinde durur, bulunduğu yerin genişliğindedir ve ekran onu kaldırana kadar kalır. Uygulamanın az önce
 * yaptığı bir şeyi birkaç saniyeliğine, bütün ekranın üstünde söyleyen ise snackbar'dır.
 *
 * - **Altı ton.** `tone` alert'in rengini, ikonunu ve nasıl duyurulduğunu seçer. Anlamlı dört ton, `Info`, `Success`,
 *   `Warning` ve `Danger`, işin nasıl gittiğini üç yoldan söyler: renk tek başına onu göremeyene ulaşmaz. `Primary` ve
 *   `Neutral` bunu söylemez ve kendi ikonları yoktur.
 * - **Üç çizim.** `variant`: `Soft` tonun soluk dolgusu, `Outline` dolgusuz bir kenar, `Accent` dolguyla birlikte baş
 *   kenarda bir çubuk: soldan sağa düzende solda, sağdan sola düzende sağda.
 * - **Bağlantılı mesaj.** `message` bir `AnnotatedString` da olabilir: içindeki `LinkAnnotation` alert'in yazı
 *   renginde, altı çizili bir bağlantı olur.
 * - **Başlık ve ikon.** `title` mesajın üstünde, daha kalın bir satırdır. `icon` tonun kendi ikonunun yerine başka bir
 *   ikon koyar ya da null ile ikonu kaldırır.
 * - **Eylem.** `action` mesajın altına, bitiş kenarına bir ya da iki küçük düğme koyar.
 *   `actionPlacement = AlertActionPlacement.End` onları metnin yanına, alert'in sonuna alır: geniş bir pencerede alert
 *   metni kadar yüksek kalır.
 * - **Kapatma.** `onDismiss` verilince bir kapatma düğmesi çıkar. Alert kendiliğinden kaybolmaz: çağıran onu
 *   göstermeyi bırakana kadar durur.
 * - **Ekran okuyucu.** Başlık ve mesaj tek parça okunur, eylem ve kapatma düğmesi onlardan sonra. Alert belirdiğinde
 *   ya da değiştiğinde duyurulur: `Danger` araya girerek, ötekiler sırasını bekleyerek. `announce = false` kapatır.
 * - **İlk satır.** İkon ve kapatma düğmesi, yazı ne kadar büyütülürse büyütülsün, metnin ilk satırında durur. İkonlu
 *   ve ikonsuz alert aynı yüksekliktedir.
 * - **Ölçüler.** Köşeler ortadır; iç boşluk 12dp, çubuk 4dp'dir (`AlertStyle`).
 * - **Yazı.** `textStyle` mesajın yazısını, başlık onun kalınıyla, değiştirir; ikon ve kapatma düğmesi o yazının ilk
 *   satırında durur.
 * - **Kendi renkleri.** `AlertColors` dolguyu, yazının ve tonu işaretleyenlerin rengini, `border` ikondan ayrı bir
 *   kenarın rengini verir; ikonu ve duyurulma biçimini yine ton belirler.
 * - **Otomasyon.** `tagKey` ile alert `Alert_<tagKey>`, kapatma düğmesi `AlertClose_<tagKey>` olur. Bir kapatma, tonu
 *   ve çizimiyle bildirilir; mesajıyla hiçbir zaman.
 */
@DemoPage(
    DemoComponent.Alert,
    api = ["PantrixAlert", "AlertTone", "AlertVariant", "AlertActionPlacement", "AlertStyle", "AlertColors"]
)
internal object AlertDemo

/**
 * En az yazılan hâli yalnızca `message`'dır: ton `Info`, çizim `Soft` olur, ikon tondan gelir. Alert bulunduğu yerin
 * genişliğini doldurur.
 *
 * `title` mesajın üstüne daha kalın yazılan bir satır koyar: alert'in neyle ilgili olduğunu birkaç sözcükle söyler.
 * Ekran okuyucu başlığı ve mesajı tek parça duyar.
 */
@DemoExample(DemoComponent.Alert, "Mesaj ve başlık")
@Composable
internal fun AlertPlain() {
    PantrixAlert(message = "Profil fotoğrafınız güncellendi", tagKey = "plain")
    PantrixAlert(
        message = "Yeni adresinize bir doğrulama bağlantısı gönderdik",
        title = "E-postanızı doğrulayın",
        tagKey = "titled"
    )
}

/**
 * `tone` temanın bir renk rolüdür; alert'in rengini, ikonunu ve ekran okuyucuya nasıl duyurulduğunu birlikte seçer.
 * Anlamlı dört ton üç yoldan ulaşır: renk, ikon ve duyurulma biçimi. `Danger` araya girerek duyurulan tek tondur.
 *
 * `Primary` ve `Neutral` işin nasıl gittiğini söylemez; ikonları yoktur. Onlardaki alert, çevresindeki metinden
 * ayrılmış bir nottur: denenecek bir özellik, gözü çağırmayan bir bilgi.
 */
@DemoExample(DemoComponent.Alert, "Altı ton")
@Composable
internal fun AlertTones() {
    PantrixAlert(message = "Yeni sürüm kurulmaya hazır", tagKey = "info")
    PantrixAlert(message = "Değişiklikleriniz kaydedildi", tone = AlertTone.Success, tagKey = "success")
    PantrixAlert(message = "Depolama alanınız dolmak üzere", tone = AlertTone.Warning, tagKey = "warning")
    PantrixAlert(message = "Mesaj gönderilemedi", tone = AlertTone.Danger, tagKey = "danger")
    PantrixAlert(message = "Yeni düzenleyiciyi deneyin", tone = AlertTone.Primary, tagKey = "primary")
    PantrixAlert(message = "Son açılış: dün", tone = AlertTone.Neutral, tagKey = "neutral")
}

/**
 * `variant` alert'in nasıl çizildiğini seçer: soluk dolgu, yalnızca kenar ya da dolguyla birlikte baş kenarda bir
 * çubuk. `Soft` varsayılandır ve bir sayfanın üstünde istenen odur. `Accent` alt alta duran uyarıları bir bakışta
 * ayırır.
 *
 * `Outline` bir kart ya da bir dialog içindir: soluk bir dolgu onların kendi dolgusunda kaybolurdu. Buradaki, dolgulu
 * bir kartın içinde: kendi dolgusu olmadığı için kartın dolgusu görünür ve yazısı kartın üstünde okunan renkle yazılır.
 * Bu alert'in `announce`'u da false: kullanıcı gelmeden önce orada duran bir not, belirdiğinde duyurulmaz.
 */
@DemoExample(DemoComponent.Alert, "Üç çizim")
@Composable
internal fun AlertVariants() {
    PantrixAlert(
        message = "Soluk dolgu: sayfanın üstünde böyle durur",
        title = "Soft",
        tagKey = "soft"
    )
    PantrixCard(modifier = Modifier.fillMaxWidth(), variant = CardVariant.Filled) {
        PantrixAlert(
            message = "Arşivlenmiş kayıtlar değiştirilemez",
            variant = AlertVariant.Outline,
            title = "Outline: salt okunur",
            // Kullanıcı geldiğinde zaten buradaydı: ekran okuyucu ona sırası gelince ulaşır.
            announce = false,
            tagKey = "outline"
        )
    }
    PantrixAlert(
        message = "Alt alta duran uyarılar bir bakışta ayrılır",
        tone = AlertTone.Success,
        variant = AlertVariant.Accent,
        title = "Accent",
        tagKey = "accent"
    )
}

/**
 * `icon` yazının önündeki işarettir: verilmezse tonun kendi ikonu, null verilirse hiçbiri. `Primary` ve `Neutral` tonun
 * kendi ikonu yoktur; burada ikisine birer ikon verildi. İkon hiçbir zaman okunmaz: neyi anlattığını mesaj söyler.
 *
 * İkonlu ve ikonsuz alert aynı yüksekliktedir: metnin ilk satırı, yanında ikon olsun olmasın bir ikon kadar yer tutar.
 */
@DemoExample(DemoComponent.Alert, "İkonu değiştirmek ve kaldırmak")
@Composable
internal fun AlertIcons() {
    PantrixAlert(message = "İkonu kaldırılmış bir bilgi notu", icon = null, tagKey = "no_icon")
    PantrixAlert(
        message = "Favorilerinize eklendi",
        tone = AlertTone.Primary,
        icon = PantrixIcons.Star,
        tagKey = "star_icon"
    )
    PantrixAlert(
        message = "Toplantı yarın 10.00'da",
        tone = AlertTone.Neutral,
        icon = PantrixIcons.Calendar,
        tagKey = "calendar_icon"
    )
}

/**
 * İki eylemi ve kapatma düğmesi olan uyarı. `action` düğmeleri mesajın altına, bitiş kenarına koyar. Metin düğmesinin
 * kendi rengi markanınkidir; tonun rolünden alınan `buttonColors(ButtonVariant.Text)` onu tonun renginde çizer ve tonun
 * dolgusunda o okunur.
 *
 * `onDismiss` verildiği için bir kapatma düğmesi var. Çarpıya ya da "Sonra"ya bas: alert'i kaldıran alert değil,
 * ekranın durumudur; yerine onu geri getiren düğme gelir. Ekran okuyucu kullanan biri alert'i düğmeyi aramadan, kapatma
 * eylemiyle de kapatır.
 */
@DemoExample(DemoComponent.Alert, "Eylem ve kapatma")
@Composable
internal fun AlertActionAndDismiss() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    var shown by rememberSaveable { mutableStateOf(true) }
    // Metin düğmesinin kendi rengi markanınkidir; uyarının dolgusunda tonun kendi rengi okunur.
    val inTheTone = PantrixTheme.colors.warning.buttonColors(ButtonVariant.Text)
    if (shown) {
        PantrixAlert(
            message = "Yeni fotoğraflar yedeklenemeyebilir",
            tone = AlertTone.Warning,
            variant = AlertVariant.Accent,
            title = "Depolama alanınız dolmak üzere",
            action = {
                PantrixButton(
                    text = "Sonra",
                    onClick = { shown = false },
                    variant = ButtonVariant.Text,
                    size = ButtonSize.Small,
                    colors = inTheTone,
                    tagKey = "storage_later"
                )
                PantrixButton(
                    text = "Yönet",
                    onClick = { scope.launch { snackbars?.show(message = "Depolama açıldı", tagKey = "storage") } },
                    variant = ButtonVariant.Text,
                    size = ButtonSize.Small,
                    colors = inTheTone,
                    tagKey = "storage_manage"
                )
            },
            onDismiss = { shown = false },
            tagKey = "storage"
        )
    } else {
        PantrixButton(
            text = "Uyarıyı yeniden göster",
            onClick = { shown = true },
            variant = ButtonVariant.Outline,
            tagKey = "storage_again"
        )
    }
}

/**
 * `actionPlacement = AlertActionPlacement.End` eylemi mesajın altına değil, alert'in sonuna, metnin yanına koyar; düğme
 * alert'in yüksekliğinin ortasında, kapatma düğmesinden önce durur. Metin, düğmenin bıraktığı yerde satır atlar. Bir
 * iki satırlık bir alert geniş bir pencerede böylece metni kadar yüksek kalır; dar bir pencerede eylem altta daha iyi
 * durur, bu yüzden yerini ekran pencereye göre seçer.
 */
@DemoExample(DemoComponent.Alert, "Eylem sonda")
@Composable
internal fun AlertActionAtTheEnd() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    PantrixAlert(
        message = "Cevap uzun olduğu için yarıda kesildi. Kalanını ayrı bir soruyla isteyebilirsiniz.",
        tone = AlertTone.Warning,
        title = "Cevap kesildi",
        action = {
            PantrixButton(
                text = "Kalanını iste",
                onClick = { scope.launch { snackbars?.show(message = "Kalanı istendi", tagKey = "cut") } },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Small,
                colors = PantrixTheme.colors.warning.buttonColors(ButtonVariant.Outline),
                tagKey = "cut_rest"
            )
        },
        actionPlacement = AlertActionPlacement.End,
        tagKey = "cut"
    )
}

/**
 * Gönderilince hata veren bir form. "Gönder"e bas: hata alert'i o anda düğmenin üstünde belirir. Tonu `Danger` olduğu
 * için ekran okuyucuya hemen, o an söylediğinin arasına girerek duyurulur. Çarpı onu kaldırır.
 */
@DemoExample(DemoComponent.Alert, "Form hatası")
@Composable
internal fun AlertFormError() {
    var failed by rememberSaveable { mutableStateOf(false) }
    if (failed) {
        PantrixAlert(
            message = "Adresi denetleyip birkaç dakika sonra yeniden deneyin",
            tone = AlertTone.Danger,
            title = "Gönderilemedi",
            onDismiss = { failed = false },
            tagKey = "form_error"
        )
    }
    PantrixButton(text = "Gönder", onClick = { failed = true }, tagKey = "form_send")
}

/**
 * Mesaj bir `AnnotatedString` da olabilir: bir sözcüğü kalın yazmak ya da bir bağlantı koymak için. Bağlantı bir
 * `LinkAnnotation`'dır; alert onu yazısının renginde ve altı çizili çizer. `LinkAnnotation.Clickable` basılınca
 * uygulamanın kendi işini yapar, `LinkAnnotation.Url` adresi tarayıcıda açar.
 */
@DemoExample(DemoComponent.Alert, "Bağlantılı mesaj")
@Composable
internal fun AlertWithALink() {
    val report = LocalExampleEvents.current
    PantrixAlert(
        message = buildAnnotatedString {
            append("Bu sayfa bir sonraki sürümde kalkacak. Yerine ")
            withLink(LinkAnnotation.Clickable(tag = "guide") { report("Yeni rehber açıldı") }) {
                append("yeni rehbere")
            }
            append(" bakın.")
        },
        tone = AlertTone.Warning,
        title = "Eski sayfa",
        tagKey = "with_link"
    )
}

/**
 * Dolgusu, yazısı ve işaretlerinin rengi dışarıdan verilen bir alert. `AlertColors` üç renk alır: dolgu (`container`),
 * yazı (`content`) ve tonu işaretleyenler (`accent`): ikon, `Outline`'ın kenarı ve `Accent`'in çubuğu. Verilmeyen renk
 * tonunki kalır. İkonu ve duyurulma biçimi yine tonundan gelir: değişen yalnızca neyle boyandığıdır.
 */
@DemoExample(DemoComponent.Alert, "Kendi renkleriyle")
@Composable
internal fun AlertOwnColors() {
    val own = ownColors()
    PantrixAlert(
        message = "Dolgusu, yazısı ve işaretlerinin rengi dışarıdan verildi",
        variant = AlertVariant.Accent,
        colors = AlertColors(container = own.container, content = own.onContainer, accent = own.color),
        tagKey = "own"
    )
    PantrixText(
        text = "Renkler AlertColors ile verilir; verilmeyen renk tonunki kalır.",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary
    )
}

/**
 * `style` alert'in geometrisini değiştirir: köşeleri, iç boşluğu, parçalarının arasını, `Outline`'ın kenarının ve
 * `Accent`'in çubuğunun kalınlığını. Yalnızca verilen alanlar değişir, gerisi bileşenin kendi stilinden gelir.
 *
 * Üçüncüsü bir not: dolgusu ve ikonu tonun, kenarı onlardan ayrı bir renkte (`AlertColors(border = …)`), iç boşluğu
 * yatayda ve dikeyde ayrı (`horizontalPadding`, `verticalPadding`), yazısı temanın `label`'ı (`textStyle`): ikon ve
 * kapatma düğmesi o yazının ilk satırında durur, rengi yine alert'indir.
 *
 * Dördüncüsü küçük bir yazının alert'i: `iconSize` ikonu ve metnin ilk satırını ikon ölçeğinin bir adımına indirir,
 * böylece ikon küçük yazının yanında büyük durmaz.
 */
@DemoExample(DemoComponent.Alert, "Kendi stiliyle")
@Composable
internal fun AlertOwnStyle() {
    PantrixAlert(
        message = "Köşeli, çubuk 8dp",
        tone = AlertTone.Success,
        variant = AlertVariant.Accent,
        style = AlertStyle(shape = ShapeSpec.Fixed(RectangleShape), accentWidth = 8.dp),
        tagKey = "own_style_accent"
    )
    PantrixAlert(
        message = "İç boşluk 20dp, kenar 2dp",
        tone = AlertTone.Warning,
        variant = AlertVariant.Outline,
        style = AlertStyle(padding = 20.dp, borderWidth = 2.dp),
        tagKey = "own_style_outline"
    )
    PantrixAlert(
        message = "Kenar dolgudan ve ikondan ayrı bir renkte; iç boşluk yatayda 14, dikeyde 10dp; yazı etiket boyunda",
        tone = AlertTone.Warning,
        style = AlertStyle(horizontalPadding = 14.dp, verticalPadding = 10.dp),
        colors = AlertColors(border = PantrixTheme.colors.warning.color.copy(alpha = 0.45f)),
        tagKey = "own_style_note",
        textStyle = PantrixTheme.typography.label
    )
    PantrixAlert(
        message = "Küçük bir yazıda ikon da küçük: ölçeğin orta adımı",
        tone = AlertTone.Info,
        style = AlertStyle(iconSize = IconSizeRole.Medium),
        textStyle = PantrixTheme.typography.footnote,
        tagKey = "own_style_small"
    )
}

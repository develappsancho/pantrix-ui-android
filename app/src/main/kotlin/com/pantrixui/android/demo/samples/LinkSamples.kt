package com.pantrixui.android.demo.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.link.PantrixLink
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.pantrixTextLinkStyles
import com.pantrixui.android.components.overlay.snackbar.LocalPantrixSnackbars
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.analytics.PantrixAnalytics
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Tek başına duran bağlantı: bir cümlenin içindeki bir sözcük değil, kendi başına bir yazı. Bir işi çalıştırır ya da
 * bir web sayfasını açar: bir giriş formunun altındaki "Şifremi unuttum", bir sayfanın altındaki "Gizlilik
 * politikası". Altı çizilidir ve temanın `primary` rengindedir.
 *
 * - **İki biçim.** `onClick` alan bağlantı bir işi çalıştırır. `url` alan, adresi Compose'un `UriHandler`'ıyla açar:
 *   tarayıcıda ya da o adresi karşılayan uygulamada. Cihazda o adresi açacak bir şey yoksa basış bir şey yapmaz.
 * - **Hep altı çizili.** Bağlantı yalnızca rengiyle ayrılmaz: iki rengi ayırt edemeyen biri onu altındaki çizgiden
 *   tanır. Bir parmağın, altını çizdirecek bir işaretçisi de yoktur.
 * - **Kendi rengi.** `color` yazıyı, alt çizgiyi ve klavye odağında ya da basılıyken altında beliren tonu belirler.
 *   Verilmezse temanın `primary` rengidir, bir dolgunun üstünde de: orada okunan rengi çağıran verir.
 * - **Yazı stili.** `style` verilmezse temanın `label` stilidir, stil verilmemiş bir `PantrixText`'in stili: bir
 *   metnin yanındaki bağlantı o metinle aynı boydadır.
 * - **Dokunma hedefi.** Yüksekliği 48dp'den, temanın en küçük dokunma hedefinden az olmaz: yazının üstüne ya da altına
 *   dokunmak da ona ulaşır. Genişliği yazısı kadardır ve üstündeki metinle aynı hizada başlar.
 * - **Devre dışı.** `enabled = false` bağlantıyı temanın devre dışı yazı renginde çizer ve bağlantı basış almaz. Alt
 *   çizgisi kalır: izlenemeyen bir bağlantı olarak okunur, düz bir yazı olarak değil.
 * - **Klavye.** Takılı bir klavyede bağlantı odağı da alır: odaktayken altında, odak halkasının renginde soluk bir ton
 *   belirir. Enter ona basar.
 * - **Analitik.** Her tıklama temanın `analytics`'ine `Link` bileşeninin `click` olayı olarak bildirilir. Olay
 *   bağlantının bir adres açıp açmadığını söyler, adresin kendisini hiçbir zaman.
 * - **Otomasyon.** `tagKey` test etiketini kurar: `tagKey = "forgot_password"` verilen bağlantının etiketi
 *   `Link_forgot_password`'dır.
 */
@DemoPage(DemoComponent.Link, api = ["PantrixLink", "pantrixTextLinkStyles"])
internal object LinkDemo

/**
 * En yalın hâli: bir yazı ve basılınca çalışan `onClick`. Bağlantı temanın `primary` renginde ve altı çizili yazılır.
 * "Şifremi unuttum"a bas: uygulamanın snackbar'ı haber verir.
 *
 * `tagKey` verildi: bu bağlantı otomasyonda `Link_forgot_password` etiketiyle bulunur.
 */
@DemoExample(DemoComponent.Link, "Bir işi çalıştıran bağlantı")
@Composable
internal fun LinkRunsAnAction() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    PantrixLink(
        text = "Şifremi unuttum",
        onClick = { scope.launch { snackbars?.show(message = "Sıfırlama bağlantısı gönderildi") } },
        tagKey = "forgot_password"
    )
}

/**
 * İkinci biçim `onClick` yerine `url` alır. Basılınca adres Compose'un `UriHandler`'ıyla açılır: tarayıcıda ya da o
 * adresi karşılayan uygulamada. Görünüşü ve öteki parametreleri ilk biçimle aynıdır.
 */
@DemoExample(DemoComponent.Link, "Bir adresi açan bağlantı")
@Composable
internal fun LinkOpensAnAddress() {
    PantrixLink(text = "Gizlilik politikası", url = "https://example.com/privacy", tagKey = "privacy_policy")
}

/**
 * `color` bağlantının kendi rengidir: yazısını, alt çizgisini ve basınca altında beliren tonu belirler. İlk
 * bağlantının rengi temanın hiçbir rolünde olmayan, uygulamanın kendi moru; ikincisininki temanın `danger` rolü.
 */
@DemoExample(DemoComponent.Link, "Kendi renginde")
@Composable
internal fun LinkOwnColor() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    val own = ownColors()
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl)) {
        PantrixLink(
            text = "Kampanya koşulları",
            onClick = { scope.launch { snackbars?.show(message = "Kampanya koşulları açıldı") } },
            color = own.color,
            tagKey = "campaign_terms"
        )
        PantrixLink(
            text = "Hesabımı sil",
            onClick = {},
            color = PantrixTheme.colors.danger.color,
            tagKey = "delete_account"
        )
    }
}

/**
 * Bağlantı çevresindeki içerik rengine bakmaz: renk verilmezse bir dolgunun üstünde de temanın `primary`
 * rengindedir. Dolgu `primary`'nin kendisi olduğunda o renk okunmaz; orada okunan rengi `color` ile çağıran verir,
 * burada rolün `onColor`'ını.
 *
 * Yanındaki `PantrixText`'e renk verilmedi: dolgunun içerik rengini kendiliğinden alır.
 */
@DemoExample(DemoComponent.Link, "Bir dolgunun üstünde")
@Composable
internal fun LinkOnAFill() {
    val primary = PantrixTheme.colors.primary
    PantrixSurface(modifier = Modifier.fillMaxWidth(), color = primary.color) {
        Row(
            modifier = Modifier.padding(horizontal = PantrixTheme.spacing.lg),
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixText(text = "Yeni sürüm hazır.")
            PantrixLink(text = "Daha fazla bilgi", onClick = {}, color = primary.onColor, tagKey = "learn_more")
        }
    }
}

/**
 * `style` verilmeyen bağlantı temanın `label` stilindedir, stil verilmemiş bir `PantrixText` gibi: üst satırda ikisi
 * yan yana, aynı boyda durur.
 *
 * Alttaki bağlantıya `style = PantrixTheme.typography.footnote` verildi: bir formun altındaki küçük bağlantı. Yazı
 * küçülse de bağlantının yüksekliği 48dp'den az olmaz; genişliği yazısı kadardır ve üstündeki satırla aynı hizada
 * başlar.
 */
@DemoExample(DemoComponent.Link, "Bir metnin yanında ve yazı stili")
@Composable
internal fun LinkTextStyle() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixText(text = "Hesabın yok mu?")
        PantrixLink(text = "Kayıt ol", onClick = {}, tagKey = "sign_up")
    }
    PantrixLink(
        text = "Kullanım koşulları",
        onClick = {},
        style = PantrixTheme.typography.footnote,
        tagKey = "terms_of_use"
    )
}

/**
 * Bir cümlenin içindeki bağlantı Compose'un kendi bağlantısıdır (`withLink`); ona `PantrixLink`'in görünüşünü
 * `pantrixTextLinkStyles()` verir: rengi, alt çizgisi, basınca ve takılı bir klavyenin odağındayken arkasına gelen ton.
 * Bağlantılara temanınkinden başka bir renk `color` ile verilir.
 */
@DemoExample(DemoComponent.Link, "Bir cümlenin içinde")
@Composable
internal fun LinkInsideASentence() {
    var opened by rememberSaveable { mutableIntStateOf(0) }
    val styles = pantrixTextLinkStyles()
    val sentence = buildAnnotatedString {
        append("Devam ederek ")
        withLink(LinkAnnotation.Clickable(tag = "privacy", styles = styles) { opened++ }) {
            append("gizlilik ilkelerini")
        }
        append(" kabul etmiş olursun.")
    }
    PantrixText(text = sentence, style = PantrixTheme.typography.body, tagKey = "sentence")
    PantrixText(text = "Açıldı: $opened", color = PantrixTheme.colors.textSecondary, tagKey = "sentence_opened")
}

/**
 * Bir cümlenin içinde durmayan bağlantılar: bir sayfanın altındaki satır. Yerleri onları zaten bağlantı diye söylese de
 * altları çizilidir: rengi tek başına onları ayırt edemeyene ulaşmaz ve bir parmak, altlarını çizdirecek bir işaretçi
 * taşımaz.
 */
@DemoExample(DemoComponent.Link, "Bir satırdaki bağlantılar")
@Composable
internal fun LinkRowOfLinks() {
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)) {
        PantrixLink(text = "Gizlilik", onClick = {}, tagKey = "privacy")
        PantrixLink(text = "Koşullar", onClick = {}, tagKey = "terms")
        PantrixLink(text = "İletişim", onClick = {}, tagKey = "contact")
    }
}

/**
 * Bağlantının kapladığı alan burada boyandı. Yüksekliği en az temanın dokunma hedefi, 48dp kadardır. Genişliği yazısı
 * kadardır.
 *
 * İkinci bağlantı `caption` stilinde: yazı küçülür, alanın yüksekliği aynı kalır. Kısa bir bağlantının hemen üstüne ya
 * da altına dokunmak da ona ulaşır.
 */
@DemoExample(DemoComponent.Link, "Dokunma hedefi")
@Composable
internal fun LinkTouchTarget() {
    val area = PantrixTheme.colors.neutral.container
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl)) {
        PantrixLink(text = "Yardım", onClick = {}, modifier = Modifier.background(area), tagKey = "help_body")
        PantrixLink(
            text = "Yardım",
            onClick = {},
            modifier = Modifier.background(area),
            style = PantrixTheme.typography.caption,
            tagKey = "help_caption"
        )
    }
}

/**
 * `enabled = false` bağlantıyı temanın devre dışı yazı renginde çizer ve bağlantı basış almaz. Alt çizgisi kalır:
 * çizgisiz kalsaydı düz bir yazı gibi okunurdu. "Kodu yeniden gönder"e bas: bağlantı beş saniye devre dışı kalır.
 *
 * İkinci bağlantıya `color` da verildi. Devre dışı bir bağlantı, ne verilirse verilsin, temanın devre dışı
 * rengindedir.
 */
@DemoExample(DemoComponent.Link, "Devre dışı")
@Composable
internal fun LinkDisabled() {
    var waiting by remember { mutableStateOf(false) }
    LaunchedEffect(waiting) {
        if (waiting) {
            delay(5_000)
            waiting = false
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl)) {
        PantrixLink(
            text = "Kodu yeniden gönder",
            onClick = { waiting = true },
            enabled = !waiting,
            tagKey = "resend_code"
        )
        PantrixLink(
            text = "Yakında",
            onClick = {},
            color = ownColors().color,
            enabled = false,
            tagKey = "coming_soon"
        )
    }
}

/**
 * Her tıklama temanın `analytics`'ine bir olay olarak bildirilir: bileşeni `Link`, eylemi `click`. Olayın `external`
 * değeri bağlantının bir işi mi çalıştırdığını (`false`), bir adresi mi açtığını (`true`) söyler; adresin kendisi
 * olayda yoktur.
 *
 * Buradaki iki bağlantı, yalnızca `analytics` verilen bir temanın içinde: gelen son olay altlarında yazar. Birine
 * bas.
 */
@DemoExample(DemoComponent.Link, "Tıklamanın bildirimi")
@Composable
internal fun LinkReportsItsClick() {
    var lastEvent by remember { mutableStateOf("Henüz bir olay gelmedi") }
    val analytics = remember {
        PantrixAnalytics { event ->
            val external = event.props["external"]
            lastEvent = "${event.component} · ${event.action} · ${event.testTag} · external=$external"
        }
    }
    PantrixTheme(analytics = analytics) {
        Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl)) {
            PantrixLink(text = "Yardım", onClick = {}, tagKey = "help")
            PantrixLink(text = "Destek sayfası", url = "https://example.com/support", tagKey = "support")
        }
    }
    PantrixText(text = lastEvent, color = PantrixTheme.colors.textSecondary, tagKey = "link_event")
}

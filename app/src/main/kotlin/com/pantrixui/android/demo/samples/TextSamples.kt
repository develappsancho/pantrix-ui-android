package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.components.overlay.snackbar.LocalPantrixSnackbars
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.launch

/**
 * Temanın yazı ölçeğinde bir metin: bir paragraf, bir başlık, bir etiket. `style` metnin nasıl yazıldığını, `role`
 * TalkBack'in onu ne olarak duyurduğunu söyler: ikisi ayrı şeylerdir ve biri ötekinin yerini tutmaz.
 *
 * Metin stilinin boyutunda yazılır; yerine sığmayan kısmı kesilir. Sığmak için küçülmesi gereken metin
 * `PantrixAutoText`'tir.
 *
 * - **Yazı ölçeği.** `style` temanın dokuz stilinden birini alır: büyükten küçüğe `display`'den `caption`'a sekiz
 *   stil, ve eş aralıklı `code`. Stil verilmeyen metin `label` stilinde yazılır.
 * - **Rol.** `role` metnin ne olduğunu söyler: düz yazı (`Paragraph`, varsayılan), başlık (`Heading`), etiket
 *   (`Label`) ya da süs (`Decorative`). Başlık gibi yazılmış ama başlık olarak işaretlenmemiş bir metne, TalkBack'le
 *   başlıktan başlığa gezen kullanıcı uğramaz.
 * - **Renk.** Sırayla: `color`, stilin kendi rengi, metnin durduğu yerin içerik rengi, temanın `textPrimary`'si.
 *   Sayfada, bir yüzeyde ve bir kartta metin `textPrimary` ile yazılır; bir dolgunun üstünde, orada okunan rengi
 *   kendiliğinden alır.
 * - **Satırlar ve taşma.** `maxLines` metnin en çok, `minLines` en az kaç satır tutacağını söyler. Sığmayan kısım
 *   `overflow`'un dediği gibi kesilir: varsayılanı üç noktadır.
 * - **Hizalama.** `textAlign` satırları metnin kendi genişliği içinde hizalar.
 * - **Seçilebilir metin.** `selectable` ile kullanıcı metni seçer ve kopyalar.
 * - **Biçimli metin.** `AnnotatedString` alan ikinci bir `PantrixText` vardır: bir cümlenin içinde kalın, renkli ya
 *   da başka boyda parçalar, bağlantılar, ve `inlineContent` ile satırın içine yerleşen bir ikon.
 * - **Otomasyon.** `tagKey` verilen metin `Text_<tagKey>` etiketini taşır. Anahtar verilmeyen metin etiketlenmez.
 */
@DemoPage(DemoComponent.Text, api = ["PantrixText", "TextRole", "PantrixTypography"])
internal object TextDemo

/**
 * En az yazılan hâli: yalnızca metin. Stil verilmediği için temanın `label` stilinde, renk verilmediği için temanın
 * `textPrimary` rengiyle yazılır. İkinci satır aynı metnin `label` stili açıkça verilmiş hâlidir: ikisi aynıdır.
 *
 * `label` bir kontrolün etiketinin stilidir. Bir paragrafa `body`, bir başlığa `title` ya da `headline` stilini sen
 * verirsin: üçüncü satır `body` ile yazıldı.
 */
@DemoExample(DemoComponent.Text, "Stil verilmeyen metin")
@Composable
internal fun TextWithoutAStyle() {
    PantrixText(text = "Siparişin yola çıktı", tagKey = "no_style")
    PantrixText(text = "Siparişin yola çıktı", style = PantrixTheme.typography.label)
    PantrixText(text = "Siparişin yola çıktı", style = PantrixTheme.typography.body)
}

/**
 * Temanın dokuz stili, büyükten küçüğe: her satır kendi stiliyle yazıldı ve o stilin ne için olduğunu söylüyor. Bir
 * stil yazının boyutunu, satır yüksekliğini, ağırlığını ve harf aralığını birlikte taşır.
 *
 * `code` eş aralıklı bir yazıyla yazılır. Stillerin ölçüleri "Tipografi" sayfasında, temadan okunarak yazar.
 */
@DemoExample(DemoComponent.Text, "Yazı ölçeği")
@Composable
internal fun TextTypeScale() {
    val typography = PantrixTheme.typography
    PantrixText(text = "display: sayfanın başlığı", style = typography.display)
    PantrixText(text = "headline: bölüm başlığı", style = typography.headline)
    PantrixText(text = "title: kartın, panelin, dialog'un başlığı", style = typography.title)
    PantrixText(text = "callout: öne çıkan gövde metni, boş bir ekranın açıklaması", style = typography.callout)
    PantrixText(text = "body: gövde metni, bir paragraf, bir açıklama", style = typography.body)
    PantrixText(text = "label: bir kontrolün etiketi, stil verilmeyen metin", style = typography.label)
    PantrixText(text = "footnote: yardımcı metin, bir alanın altındaki açıklama", style = typography.footnote)
    PantrixText(text = "caption: küçük bilgi, bir saat, bir sayaç", style = typography.caption)
    PantrixText(text = "code: order_id = 8F2A-19C4", style = typography.code)
}

/**
 * `role` metnin ne olduğunu söyler; nasıl göründüğünü `style` söyler. `TextRole.Heading` metni TalkBack'e başlık
 * olarak bildirir: TalkBack'le başlıktan başlığa gezen kullanıcı ona uğrar. `level` başlığın derinliğidir: 1
 * sayfanın başlığı, 2 bölümleri. Büyük ve kalın yazılmış ama rolü verilmemiş bir metin TalkBack için düz yazıdır.
 *
 * `Paragraph` ve `Label` oldukları gibi okunur. `Decorative` metin TalkBack'ten gizlenir ve sözleri hiç okunmaz:
 * başka bir şeyin zaten söylediğini yineleyen metin içindir. Burada büyük "%72", altındaki cümlenin resmidir;
 * TalkBack yalnızca cümleyi okur.
 */
@DemoExample(DemoComponent.Text, "Roller")
@Composable
internal fun TextRoles() {
    val typography = PantrixTheme.typography
    PantrixText(
        text = "Hesap",
        style = typography.headline,
        role = TextRole.Heading(level = 1),
        tagKey = "heading_account"
    )
    PantrixText(
        text = "Depolama",
        style = typography.title,
        role = TextRole.Heading(level = 2),
        tagKey = "heading_storage"
    )
    PantrixText(text = "%72", style = typography.display, role = TextRole.Decorative, tagKey = "share")
    PantrixText(text = "Depolama alanının yüzde 72'si dolu.", style = typography.body)
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixText(text = "Plan", role = TextRole.Label)
        PantrixText(text = "Aylık, 50 GB", color = PantrixTheme.colors.textSecondary)
    }
}

/**
 * Renk verilmeyen metin sayfada temanın `textPrimary` rengiyle yazılır. `color` onu değiştirir: ikincil bir bilgiye
 * `textSecondary`, bir hataya `danger` rolünün rengi.
 *
 * Bir dolgunun üstünde renk yine verilmez. `PantrixSurface` bir rolün rengiyle doldurulunca içindeki metin, o
 * dolgunun üstünde okunan rengi kendiliğinden alır: ilk kutuda `primary.onColor`, ikincisinde
 * `success.onContainer`. Temanın kendi yüzeyi bir dolgu değil, bir zemindir: üçüncü kutudaki metin yine
 * `textPrimary` ile yazılır.
 */
@DemoExample(DemoComponent.Text, "Renk ve durduğu yerin rengi")
@Composable
internal fun TextColours() {
    val colors = PantrixTheme.colors
    val inside = Modifier.padding(PantrixTheme.spacing.md)
    PantrixText(text = "Renk verilmedi")
    PantrixText(text = "Son güncelleme: 2 dakika önce", color = colors.textSecondary)
    PantrixText(text = "Kart numarası geçersiz", color = colors.danger.color, tagKey = "error")
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixSurface(color = colors.primary.color) {
            PantrixText(text = "primary dolgusunda", modifier = inside)
        }
        PantrixSurface(color = colors.success.container) {
            PantrixText(text = "success.container dolgusunda", modifier = inside)
        }
        PantrixSurface(border = colors.divider) {
            PantrixText(text = "Temanın yüzeyinde", modifier = inside)
        }
    }
}

/**
 * Aynı paragraf üç kez, en fazla 320dp genişliğinde bir sütunda. İlki istediği kadar satır tutar. İkincisi
 * `maxLines = 2` ile iki satırda kalır ve sığmayan kısmı üç noktayla biter: `overflow`'un varsayılanı
 * `TextOverflow.Ellipsis`'tir. Üçüncüsü tek satırdır ve `TextOverflow.Clip` ile, üç nokta konmadan kesilir.
 */
@DemoExample(DemoComponent.Text, "En çok satır ve taşma")
@Composable
internal fun TextMaxLinesAndOverflow() {
    val paragraph = "Siparişin kargoya verildi. Teslimat adresine yarın 09:00 ile 18:00 arasında ulaşacak; kurye " +
        "kapıya gelmeden önce seni arayacak."
    Column(
        modifier = Modifier.widthIn(max = 320.dp),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        PantrixText(text = paragraph, style = PantrixTheme.typography.body)
        PantrixText(text = paragraph, style = PantrixTheme.typography.body, maxLines = 2, tagKey = "two_lines")
        PantrixText(
            text = paragraph,
            style = PantrixTheme.typography.body,
            maxLines = 1,
            overflow = TextOverflow.Clip,
            tagKey = "clipped"
        )
    }
}

/**
 * Tek satırlık bir metin sonundan başka bir yerden de kesilebilir: `TextOverflow.MiddleEllipsis` ortasından keser,
 * dosya adının uzantısı görünür kalır; `TextOverflow.StartEllipsis` başından keser, yolun sonundaki klasör kalır.
 * TalkBack metnin tamamını okur.
 *
 * Anahtarı kapat: yer genişleyince metinler bütün olarak yazılır.
 */
@DemoExample(DemoComponent.Text, "Ortasından ve başından kesilen metin")
@Composable
internal fun TextMiddleAndStartEllipsis() {
    var narrow by rememberSaveable { mutableStateOf(true) }
    PantrixSwitchButton(checked = narrow, onCheckedChange = { narrow = it }, label = "Dar yer", tagKey = "narrow_room")
    Column(
        modifier = if (narrow) Modifier.width(200.dp) else Modifier,
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixText(
            text = "Üçüncü çeyrek yönetim kurulu raporu.pdf",
            maxLines = 1,
            overflow = TextOverflow.MiddleEllipsis,
            tagKey = "middle_cut"
        )
        PantrixText(
            text = "projeler/pantrix/belgeler/raporlar",
            maxLines = 1,
            overflow = TextOverflow.StartEllipsis,
            tagKey = "start_cut"
        )
    }
}

/**
 * `minLines` kısa bir metne de o kadar satırlık yer tutturur. Yan yana duran iki kutunun başlıkları `minLines = 2` ve
 * `maxLines = 2` ile yazıldı: biri tek satıra sığar, öteki iki satırdan uzundur, ama ikisi de iki satır yer tutar.
 * Böylece altlarındaki fiyatlar aynı hizada durur ve kutular aynı boydadır.
 */
@DemoExample(DemoComponent.Text, "En az satır")
@Composable
internal fun TextMinLines() {
    val colors = PantrixTheme.colors
    val spacing = PantrixTheme.spacing
    Row(
        modifier = Modifier.widthIn(max = 420.dp),
        horizontalArrangement = Arrangement.spacedBy(spacing.md)
    ) {
        PantrixSurface(modifier = Modifier.weight(1f), border = colors.divider) {
            Column(modifier = Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                PantrixText(text = "Çay", style = PantrixTheme.typography.callout, maxLines = 2, minLines = 2)
                PantrixText(text = "45,00 TL", color = colors.textSecondary)
            }
        }
        PantrixSurface(modifier = Modifier.weight(1f), border = colors.divider) {
            Column(modifier = Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                PantrixText(
                    text = "Soğuk demlenmiş, tarçınlı ve portakallı filtre kahve",
                    style = PantrixTheme.typography.callout,
                    maxLines = 2,
                    minLines = 2
                )
                PantrixText(text = "120,00 TL", color = colors.textSecondary)
            }
        }
    }
}

/**
 * `textAlign` satırları metnin kendi genişliği içinde hizalar. Bu yüzden metinlere `fillMaxWidth()` verildi: yalnızca
 * sözleri kadar geniş bir metnin içinde hizalanacak yer yoktur.
 */
@DemoExample(DemoComponent.Text, "Hizalama")
@Composable
internal fun TextAlignment() {
    PantrixText(text = "Başa hizalı", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
    PantrixText(text = "Ortalanmış", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    PantrixText(text = "Sona hizalı", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End)
}

/**
 * `selectable = true` ile kullanıcı metni seçer ve kopyalar. Başka bir yere taşınacak metin içindir: bir sipariş
 * numarası, bir IBAN, bir hata kodu. TalkBack onu öteki metinler gibi okur.
 *
 * İkinci satırdaki numaraya uzun bas ve seç; üstündeki etiket seçilemez.
 */
@DemoExample(DemoComponent.Text, "Seçilebilir metin")
@Composable
internal fun TextSelectable() {
    PantrixText(text = "Sipariş numarası", style = PantrixTheme.typography.footnote, role = TextRole.Label)
    PantrixText(
        text = "PX-2026-0001-8F2A-19C4",
        style = PantrixTheme.typography.code,
        selectable = true,
        tagKey = "order_number"
    )
}

/**
 * `AnnotatedString` alan `PantrixText`: tek bir metnin içinde ayrı biçimde parçalar. Stili, rengi, satırları ve rolü
 * düz metindekiyle aynıdır.
 *
 * İlk satırda tutarın kuruşu `0.6.em` ile yazıldı: `em`, çevresindeki yazının boyutunun payıdır. İkinci satırda bir
 * parça kalın, bir parça `danger` rolünün renginde. Üçüncü satırda bir bağlantı var; altı çizilidir, çünkü cümlesinden
 * yalnızca renkle ayrılan bir bağlantıyı renkleri ayırt edemeyen göremez. Bağlantıya bas: uygulamanın snackbar'ı haber
 * verir.
 */
@DemoExample(DemoComponent.Text, "Biçimli metin")
@Composable
internal fun TextAnnotated() {
    val colors = PantrixTheme.colors
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    val price = buildAnnotatedString {
        append("1.250")
        withStyle(SpanStyle(fontSize = 0.6.em)) { append(",00 TL") }
    }
    val notice = buildAnnotatedString {
        append("Ödemen ")
        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("28 Ekim") }
        append(" tarihinde alınacak. ")
        withStyle(SpanStyle(color = colors.danger.color)) { append("Kartının süresi dolmak üzere.") }
    }
    val linkStyles = TextLinkStyles(
        style = SpanStyle(color = colors.primary.color, textDecoration = TextDecoration.Underline)
    )
    val terms = buildAnnotatedString {
        append("Devam ederek ")
        withLink(
            LinkAnnotation.Clickable(tag = "terms", styles = linkStyles) {
                scope.launch { snackbars?.show(message = "Kullanım koşulları açıldı") }
            }
        ) {
            append("kullanım koşullarını")
        }
        append(" kabul etmiş olursun.")
    }
    PantrixText(text = price, style = PantrixTheme.typography.headline, tagKey = "price")
    PantrixText(text = notice, style = PantrixTheme.typography.body)
    PantrixText(text = terms, style = PantrixTheme.typography.body, tagKey = "terms")
}

/**
 * `inlineContent` satırın içine metin olmayan bir şey koyar. Metinde `appendInlineContent` ile bir yer ayrılır;
 * `inlineContent` o yerin anahtarına ne çizileceğini ve ne kadar yer tutacağını söyler. Burada cümlenin ortasında bir
 * ikon var: yazıyla aynı satırda durur.
 *
 * `appendInlineContent`'in ikinci değeri o yerin metindeki karşılığıdır: TalkBack ikonu bu sözle okur.
 */
@DemoExample(DemoComponent.Text, "Satırın içinde bir ikon")
@Composable
internal fun TextInlineContent() {
    val hint = buildAnnotatedString {
        append("Bir ürün bulmak için ")
        appendInlineContent(id = "search", alternateText = "arama")
        append(" düğmesine bas.")
    }
    PantrixText(
        text = hint,
        style = PantrixTheme.typography.body,
        inlineContent = mapOf(
            "search" to InlineTextContent(
                placeholder = Placeholder(
                    width = 1.25.em,
                    height = 1.25.em,
                    placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
                )
            ) {
                PantrixIcon(imageVector = PantrixIcons.Search, contentDescription = null, size = 20.dp)
            }
        ),
        tagKey = "hint"
    )
}

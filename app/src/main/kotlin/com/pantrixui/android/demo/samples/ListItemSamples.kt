package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.listitem.ListItemColors
import com.pantrixui.android.components.data.listitem.ListItemControl
import com.pantrixui.android.components.data.listitem.ListItemDivider
import com.pantrixui.android.components.data.listitem.ListItemSize
import com.pantrixui.android.components.data.listitem.ListItemSizeStyle
import com.pantrixui.android.components.data.listitem.ListItemStyle
import com.pantrixui.android.components.data.listitem.PantrixListItem
import com.pantrixui.android.components.data.tag.PantrixTag
import com.pantrixui.android.components.data.tag.TagSize
import com.pantrixui.android.components.data.tag.TagTone
import com.pantrixui.android.components.elements.avatar.PantrixAvatar
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.selection.ControlPosition
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.typography.TypeRole

/**
 * Bir listenin satırı: bir başlık, onu başlatan ve bitiren şey, altında bir iki satır. Bir gelen kutusunun, ayarların
 * ya da arama sonuçlarının satırı.
 *
 * - **Satırlar.** `headline` satırın adıdır; `supportingText` altında daha küçük ve sessiz bir iki satır,
 *   `overline` üstünde kısa bir satır, `trailingText` başlığın satırının sonunda, onun taban çizgisinde kısa bir
 *   yazıdır: bir saat, bir sayı, bir ayarın değeri. Açıklama `supportingMaxLines` satırda kesilir, varsayılanı iki.
 * - **Açıklamanın başı.** `supportingLeading` açıklamanın satırını başlatır: bir etiket, küçük bir ikon, bir nokta.
 *   Açıklamanın ilk satırıyla ortalanır; ikisine yer yetmeyince açıklama kesilir, işaret bütün kalır.
 * - **Başı ve sonu.** `leading` satırı başlatır (ikon, avatar, resim), `trailing` bitirir (rozet, etiket, anahtar).
 *   İkisi de satırın sessiz rengini alır. `chevron` satırın sonuna başka bir ekrana götürdüğünü söyleyen bir ok başı
 *   koyar; sağdan sola düzende döner ve okunmaz.
 * - **Basmak ve seçmek.** `onClick` verilen satır tek bir hedeftir, en az 48dp yüksektir, basışı, bir fare ya da
 *   kalem üstündeyken hafif bir dolguyu ve odak halkasını kendi kenarlarının içinde gösterir. `selected` satırı ana
 *   rolün container rengiyle doldurur ve TalkBack'e seçili olduğunu söyler.
 * - **Tek düğüm.** TalkBack satırı bir bütün olarak duyar: üst satır, başlık, sondaki yazı, açıklama. Sondaki bir
 *   anahtar ya da düğme kendi düğümü olarak kalır.
 * - **Satırın kendisi denetim.** `checked` ve `onCheckedChange` verilen satır bütünüyle bir anahtardır, `control =
 *   ListItemControl.Checkbox` ile bir onay kutusu: neresine basılsa çevrilir, TalkBack'e tek bir denetimdir ve
 *   ötekilerle aynı hizada durur. `controlPosition` denetimi sona ya da başa koyar.
 * - **Çizgi.** `divider` satırın altına çizgi çizer: `Full` boydan boya, `Inset` yazının başladığı yerden, baştaki
 *   sütunu bölmeden.
 * - **Ölçüler.** Satırlar Material 3'ünkilerdir: bir, iki ve üç satırlık satır 56, 72 ve 88dp, yanlarda 16dp. Başlık
 *   gövde yazısıyla, açıklama ve sondaki yazı etiket yazısıyla yazılır; `headlineStyle`, `supportingTextStyle` ve
 *   `trailingTextStyle` onları değiştirir.
 * - **Boyut.** `size` satırın en az yüksekliğini dört adımdan seçer: `ExtraSmall` bir menünün, `Small` bir panelin
 *   eylemlerinin, `Medium` Material 3'ün kendi satırı, `Large` büyük bir işaretle ya da bir sayıyla başlayan satır. Her
 *   adımın yüksekliklerini tema verir (`ListItemStyle`'ın `extraSmall`, `small`, `medium`, `large`'ı).
 */
@DemoPage(
    DemoComponent.ListItem,
    api = [
        "PantrixListItem",
        "ListItemControl",
        "ListItemDivider",
        "ListItemSize",
        "ListItemStyle",
        "ListItemSizeStyle",
        "ListItemColors"
    ]
)
internal object ListItemDemo

/**
 * Bir gelen kutusu: kim yazdı, ne zaman, ne hakkında. Bir satıra basmak onu seçer; seçili satır dolar. Çizgiler
 * avatarların sütununu bölmeden yazının başladığı yerden çizilir.
 */
@DemoExample(DemoComponent.ListItem, "Gelen kutusu", uses = ["InboxMessage", "INBOX"])
@Composable
internal fun ListItemInbox() {
    var open by remember { mutableStateOf("0") }
    Column {
        INBOX.forEachIndexed { index, mail ->
            PantrixListItem(
                headline = mail.from,
                supportingText = mail.subject,
                trailingText = mail.time,
                leading = { PantrixAvatar(contentDescription = null, initials = mail.initials) },
                selected = open == "$index",
                onClick = { open = "$index" },
                divider = ListItemDivider.Inset,
                tagKey = "mail_$index"
            )
        }
    }
}

/**
 * Ayarlar: başka bir ekrana götüren satırların sonunda değerleri ve bir ok başı var. Bildirimlerin satırı basılmaz;
 * sonundaki anahtar kendi başına bir denetimdir. Kapalı bir satır basılmaz ve soluk yazılır.
 */
@DemoExample(DemoComponent.ListItem, "Ayarlar")
@Composable
internal fun ListItemSettings() {
    var notify by remember { mutableStateOf(true) }
    Column {
        PantrixListItem(
            headline = "İndirmeler",
            trailingText = "Yalnızca Wi-Fi",
            leading = { PantrixIcon(PantrixIcons.Download, contentDescription = null) },
            chevron = true,
            onClick = {},
            divider = ListItemDivider.Full,
            tagKey = "downloads"
        )
        PantrixListItem(
            headline = "Bildirimler",
            supportingText = "Yeni bir mesaj gelince",
            leading = { PantrixIcon(PantrixIcons.Inbox, contentDescription = null) },
            trailing = {
                PantrixSwitchButton(
                    checked = notify,
                    onCheckedChange = { notify = it },
                    contentDescription = "Bildirimler",
                    tagKey = "notify"
                )
            },
            divider = ListItemDivider.Full,
            tagKey = "notifications"
        )
        PantrixListItem(
            headline = "Yedekleme",
            supportingText = "Planınızda yok",
            leading = { PantrixIcon(PantrixIcons.Upload, contentDescription = null) },
            chevron = true,
            onClick = {},
            enabled = false,
            tagKey = "backup"
        )
    }
}

/**
 * Üç satır, okunur ve basılmaz: üstte tarih, altta iki satıra kadar açıklama, sonda bir etiket. Üç satırlık satırda
 * baştaki ve sondaki öğe satırın üstünde durur.
 */
@DemoExample(DemoComponent.ListItem, "Üç satır")
@Composable
internal fun ListItemThreeLines() {
    Column {
        PantrixListItem(
            headline = "Sipariş 1042",
            overline = "28 Ekim",
            supportingText = "İki kitap ve bir defter. Kargoya verildi, yarın teslim edilmesi bekleniyor.",
            trailing = { PantrixTag(text = "Yolda", tone = TagTone.Info) },
            divider = ListItemDivider.Full,
            tagKey = "order_1042"
        )
        PantrixListItem(
            headline = "Sipariş 1039",
            overline = "21 Ekim",
            supportingText = "Bir kulaklık.",
            trailing = { PantrixTag(text = "Teslim edildi", tone = TagTone.Success) },
            tagKey = "order_1039"
        )
    }
}

/**
 * Bir arama sonucu: başlıkta aranan söz kalın yazılır (`AnnotatedString` alan aşırı yükleme), açıklama nerede
 * bulunduğunu söyler.
 */
@DemoExample(DemoComponent.ListItem, "Aramanın bulduğu")
@Composable
internal fun ListItemFound() {
    val typed = "Area"
    Column {
        listOf("Text Area", "Filled Text Area").forEachIndexed { index, title ->
            val at = title.indexOf(typed)
            PantrixListItem(
                headline = buildAnnotatedString {
                    append(title.take(at))
                    withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) { append(typed) }
                    append(title.drop(at + typed.length))
                },
                supportingText = "Bileşen · Form",
                leading = { PantrixIcon(PantrixIcons.Search, contentDescription = null) },
                onClick = {},
                tagKey = "found_$index"
            )
        }
    }
}

/**
 * Açıklamanın başında kendi işareti (`supportingLeading`): paylaşılan bir dosyanın durumu bir etiketle, favori
 * olduğu küçük bir ikonla, dosyayı kimin değiştirdiğinden önce. İşaret açıklamanın satırıyla ortalanır; dar bir
 * ekranda önce açıklama kesilir. İkon yalnızca bir resimdir, dediğini açıklama sözle de yazar.
 */
@DemoExample(DemoComponent.ListItem, "Açıklamanın başındaki işaret")
@Composable
internal fun ListItemSupportingMark() {
    Column {
        PantrixListItem(
            headline = "Bütçe 2027",
            supportingText = "Elif Şahin bugün 12:40'ta değiştirdi",
            supportingLeading = { PantrixTag(text = "Taslak", tone = TagTone.Warning, size = TagSize.Small) },
            leading = { PantrixIcon(PantrixIcons.File, contentDescription = null) },
            supportingMaxLines = 1,
            chevron = true,
            onClick = {},
            divider = ListItemDivider.Inset,
            tagKey = "file_budget"
        )
        PantrixListItem(
            headline = "Sözleşme",
            supportingText = "Favori · Mert Kaya dün değiştirdi",
            supportingLeading = {
                PantrixIcon(PantrixIcons.Star, contentDescription = null, size = PantrixTheme.iconSizes.xs)
            },
            leading = { PantrixIcon(PantrixIcons.File, contentDescription = null) },
            supportingMaxLines = 1,
            chevron = true,
            onClick = {},
            tagKey = "file_contract"
        )
    }
}

/**
 * Satırın kendisi bir denetim: ilk ikisi birer anahtar, altındakiler birer onay kutusu, kutuları başta
 * (`controlPosition`). Satırın neresine basarsan bas çevrilir; yazılar, başka bir ekrana götüren üstteki satırınkiyle
 * aynı yerden başlar. Kendi başına basılan bir anahtar için `trailing` kullanılır.
 */
@DemoExample(DemoComponent.ListItem, "Satırın kendisi anahtar")
@Composable
internal fun ListItemControls() {
    var dark by remember { mutableStateOf(true) }
    var saver by remember { mutableStateOf(false) }
    val chosen = remember { mutableStateListOf("Fatura") }
    Column {
        PantrixListItem(headline = "Dil", trailingText = "Türkçe", chevron = true, onClick = {}, tagKey = "language")
        PantrixListItem(
            headline = "Koyu tema",
            checked = dark,
            onCheckedChange = { dark = it },
            supportingText = "Akşamları gözü yormaz",
            tagKey = "dark_theme"
        )
        PantrixListItem(
            headline = "Veri tasarrufu",
            checked = saver,
            onCheckedChange = { saver = it },
            divider = ListItemDivider.Full,
            tagKey = "data_saver"
        )
        listOf("Fatura", "Sözleşme").forEachIndexed { index, file ->
            PantrixListItem(
                headline = file,
                checked = file in chosen,
                onCheckedChange = { if (it) chosen += file else chosen -= file },
                control = ListItemControl.Checkbox,
                controlPosition = ControlPosition.Start,
                tagKey = "choose_$index"
            )
        }
    }
}

/**
 * `size` satırın en az yüksekliğini ailenin bir adımından alır: aynı satır dört boyutta. Bir menünün sık satırı, bir
 * panelin eylemleri, Material 3'ün kendi satırı ve bir sayıyı okuyan uzun satır. Basılan bir satır, hangi adımda olursa
 * olsun, dokunma hedefinden alçak olmaz.
 */
@DemoExample(DemoComponent.ListItem, "Dört boyut")
@Composable
internal fun ListItemSizes() {
    Column {
        listOf(
            ListItemSize.ExtraSmall to "Çok küçük",
            ListItemSize.Small to "Küçük",
            ListItemSize.Medium to "Orta",
            ListItemSize.Large to "Büyük"
        ).forEach { (size, name) ->
            PantrixListItem(
                headline = name,
                leading = { PantrixIcon(imageVector = PantrixIcons.Folder, contentDescription = null) },
                trailingText = size.name,
                divider = ListItemDivider.Inset,
                size = size,
                tagKey = "size_${size.ordinal}"
            )
        }
    }
}

/**
 * Kendi stili ve renkleri: daha sık satırlar (`ListItemStyle`'ın `medium` adımı), başlık temanın `callout` rolüyle,
 * seçili satır bir
 * başarı rengiyle (`ListItemColors`), açıklama `footnote` yazısıyla (`supportingTextStyle`), fiyat kod yazısıyla
 * (`trailingTextStyle`). Satırlar 48dp'nin altına inmez: basılan bir satır dokunma hedefinden kısa olmaz.
 */
@DemoExample(DemoComponent.ListItem, "Kendi stili ve renkleri")
@Composable
internal fun ListItemOwn() {
    val success = PantrixTheme.colors.success
    var chosen by remember { mutableIntStateOf(0) }
    Column {
        listOf("Haftalık" to "29 ₺", "Aylık" to "99 ₺", "Yıllık" to "990 ₺").forEachIndexed { index, (plan, price) ->
            PantrixListItem(
                headline = plan,
                supportingText = if (index == 2) "İki ay bizden" else null,
                trailingText = price,
                selected = chosen == index,
                onClick = { chosen = index },
                style = ListItemStyle(
                    headlineRole = TypeRole.Callout,
                    medium = ListItemSizeStyle(oneLineHeight = 48.dp, twoLineHeight = 60.dp)
                ),
                colors = ListItemColors(selectedContainer = success.container, selectedContent = success.onContainer),
                supportingTextStyle = PantrixTheme.typography.footnote,
                trailingTextStyle = PantrixTheme.typography.code,
                tagKey = "plan_$index"
            )
        }
    }
}

/** Gelen kutusundaki bir mesaj: kimden, baş harfleri, konusu ve saati. */
private class InboxMessage(
    val from: String,
    val initials: String,
    val subject: String,
    val time: String
)

private val INBOX = listOf(
    InboxMessage("Ayşe Demir", "AD", "Pazartesi toplantısının gündemi", "12:40"),
    InboxMessage("Mert Kaya", "MK", "Tasarım dosyaları hazır", "11:05"),
    InboxMessage("Elif Şahin", "EŞ", "Fatura: Ekim", "Dün")
)

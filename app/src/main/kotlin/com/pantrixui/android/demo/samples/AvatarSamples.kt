package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.painter.BrushPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.avatar.AvatarColors
import com.pantrixui.android.components.elements.avatar.AvatarStyle
import com.pantrixui.android.components.elements.avatar.AvatarTone
import com.pantrixui.android.components.elements.avatar.PantrixAvatar
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.image.PantrixImage
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.R
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.shape.ShapeRole

/**
 * Bir kişinin ya da bir şeyin resmi: bir fotoğraf, bir adın baş harfleri ya da ikisinin yerini tutan bir ikon. Bir
 * liste satırında adın yanında, bir yorumun başında, bir profilin tepesinde durur.
 *
 * Avatar çizilir, basılmaz. Bir profili açan avatar, basışı alan şeyin içine konur: bir düğmenin, bir liste satırının.
 *
 * - **Baş harfler, ikon ya da hiçbiri.** `initials` verilirse onlar çizilir; verilmezse `icon`; ikisi de yoksa avatar
 *   tonunun rengiyle dolu, düz bir şekildir.
 * - **Fotoğraf.** Pantrix resim yüklemez. `image` bir yuvadır: uygulama resmi kendi yükleyicisiyle, bir kaynaktan ya
 *   da kendi çizimiyle oraya koyar. Resim baş harflerin üstüne çizilir: yüklenirken ve yüklenemediğinde harfler
 *   görünür.
 * - **Altı ton.** `tone` avatarı temanın bir rolünün rengiyle doldurur; `colors` rol dışı bir renk verir. Ton tek
 *   başına bir şey söylemez: ekran okuyucu rengi değil açıklamayı okur.
 * - **Boyut.** `size` ya da `modifier` avatarın boyutunu verir. Baş harfler ve ikon avatarın bir payıdır: her boyutta
 *   oranını korur. Stildeki boyut 40dp'dir.
 * - **Şekil.** Avatar bir dairedir; `AvatarStyle(shape = ...)` köşelerini değiştirir.
 * - **Kenar ve kalınlık.** `AvatarColors(border = ...)` avatarın çevresine, resminin üstüne bir kenar çizer; kalınlığı
 *   `AvatarStyle.borderWidth`'tir, söylenmedikçe 1dp. Baş harfler temanın `label` kalınlığıyla yazılır;
 *   `AvatarStyle(initialsWeight = ...)` onları bir markanın işaretleri gibi daha kalın yazar.
 * - **Yazıldığı gibi.** Baş harfler büyük harfe çevrilmez. İlk iki harf tutulur, aralarındaki boşluklar atılır.
 * - **Ekran okuyucu.** `contentDescription` verilen avatar o adla, bir görsel olarak okunur. Null verilen gizlenir:
 *   yanında adı yazan avatar için doğrusu budur. Baş harfler hiçbir zaman okunmaz.
 * - **Yazı ölçeği.** Baş harfler sistemin yazı boyutu büyütülünce de payını korur: avatar çevresindeki yazıyla
 *   birlikte büyümez.
 */
@DemoPage(DemoComponent.Avatar, api = ["PantrixAvatar", "AvatarTone", "AvatarStyle", "AvatarColors"])
internal object AvatarDemo

/**
 * En az yazılan hâli: bir açıklama ve baş harfler. Tonu `Neutral`'dır, boyutu stilin boyutu.
 *
 * Tek başına duran avatar adını açıklamasından alır: ekran okuyucu onu "Ayşe Yılmaz" adında bir görsel olarak okur.
 * "AY" harfleri okunmaz; onlar açıklamanın kısaltmasıdır.
 */
@DemoExample(DemoComponent.Avatar, "En yalın hâli")
@Composable
internal fun AvatarPlain() {
    PantrixAvatar(contentDescription = "Ayşe Yılmaz", initials = "AY", tagKey = "ayse")
}

/**
 * Adının yanında duran avatarın açıklaması yoktur: `contentDescription = null`. Ad yanında yazar; ekran okuyucu aynı
 * adı iki kez okumaz ve avatar ondan gizlenir.
 *
 * Baş harfler yazıldığı gibi çizilir, büyük harfe çevrilmez: son satırdaki "ik" küçük kalır.
 */
@DemoExample(DemoComponent.Avatar, "Bir adın yanında", uses = ["ContactRow", "AvatarContact", "CONTACTS"])
@Composable
internal fun AvatarBesideAName() {
    CONTACTS.forEachIndexed { index, contact -> ContactRow(contact = contact, key = "contact_$index") }
}

/**
 * `tone` avatarı temanın bir rolünün rengiyle doldurur ve harfleri o rengin üstünde okunan renkle yazar. Varsayılan
 * `Neutral`'dır: hiçbir anlamı olmayan bir gri.
 *
 * Avatar her tonda rolün dolu rengiyle çizilir, soluk `container` rengiyle değil: o renkte küçük bir daire açık bir
 * sayfada kaybolur. Ton tek başına bir şey söylemez; bir rengin ne anlama geldiği yanındaki sözlerde yazmalıdır.
 */
@DemoExample(DemoComponent.Avatar, "Tonlar")
@Composable
internal fun AvatarTones() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        AvatarTone.entries.forEachIndexed { index, tone ->
            PantrixAvatar(
                contentDescription = "${tone.name} tonunda avatar",
                initials = TONE_INITIALS[index],
                tone = tone,
                tagKey = "tone_${tone.name}"
            )
        }
    }
}

/**
 * `size` avatarın genişliği ve yüksekliğidir: bir yorumda 24dp, sık bir satırda 32dp, bir satırda 40dp, bir kartta
 * 56dp, bir profilde 72dp. Boyut `modifier` ile de verilebilir; o zaman `size`'ın yerine geçer.
 *
 * Baş harfler avatarın onda dördü, ikon onda altısı kadardır: boyut ne olursa olsun oran aynı kalır, ayrı bir stil
 * gerekmez.
 */
@DemoExample(DemoComponent.Avatar, "Boyutlar")
@Composable
internal fun AvatarSizes() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(24, 32, 40, 56, 72).forEach { size ->
            PantrixAvatar(
                contentDescription = null,
                initials = "DK",
                tone = AvatarTone.Primary,
                size = size.dp,
                tagKey = "size_$size"
            )
        }
    }
}

/**
 * Baş harfler yazıldığı gibi çizilir. Büyük harfe çevrilmez: `i` Türkçede `İ`, başka dillerde `I` olur ve avatar bir
 * adı yanlış yazacak yer değildir. İlk avatara "ik" verildi, öyle kaldı.
 *
 * Verilenin ilk iki harfi tutulur, aralarındaki boşluklar atılır: "Ayşe Yılmaz" verilen avatar "Ay", "D K" verilen
 * "DK" yazar. Bir adın nasıl kısaltılacağını avatar değil, uygulama söyler: çizilecek harfleri o verir.
 */
@DemoExample(DemoComponent.Avatar, "Baş harfler")
@Composable
internal fun AvatarInitials() {
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixAvatar(contentDescription = "ilker kaya", initials = "ik", tagKey = "as_written")
        PantrixAvatar(contentDescription = "Ayşe Yılmaz", initials = "Ayşe Yılmaz", tagKey = "first_two")
        PantrixAvatar(contentDescription = "Deniz Kara", initials = "D K", tagKey = "without_spaces")
        PantrixAvatar(contentDescription = "Zeynep", initials = "Z", tagKey = "one_letter")
    }
}

/**
 * Fotoğrafı sonradan gelen bir profil. `image` yuvası avatara baştan verilir, ama "Fotoğrafı yükle"ye basılana kadar
 * hiçbir şey çizmez: o sırada baş harfler görünür. Fotoğraf gelince harflerin üstünü örter. Bir görsel yükleyicinin
 * yüklerken ya da hata verdiğinde yaptığı da budur.
 *
 * Yuva avatarın boyutundadır ve onun şekline kesilir. Buradaki "fotoğraf" kendi boyutu olmayan bir renk geçişidir;
 * kare olmayan bir resim için `ContentScale.Crop` istenir. Resmin kendi açıklaması okunmaz: avatarınki ikisinin
 * yerine geçer.
 */
@DemoExample(DemoComponent.Avatar, "Sonradan gelen fotoğraf", uses = ["Photo"])
@Composable
internal fun AvatarPhoto() {
    var loaded by rememberSaveable { mutableStateOf(false) }
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixAvatar(
            contentDescription = "Deniz Kara'nın profil fotoğrafı",
            initials = "DK",
            tone = AvatarTone.Primary,
            size = 72.dp,
            tagKey = "profile"
        ) {
            if (loaded) Photo()
        }
        Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
            PantrixText(text = "Deniz Kara", style = PantrixTheme.typography.callout)
            PantrixButton(
                text = if (loaded) "Fotoğrafı kaldır" else "Fotoğrafı yükle",
                onClick = { loaded = !loaded },
                variant = ButtonVariant.Outline,
                tagKey = "load_photo"
            )
        }
    }
}

/**
 * Baş harfi olmayan avatar `icon`'unu çizer: bir kişi, bir grup, bir şirket. İkon, harfler gibi, tonun üstünde okunan
 * renkle çizilir.
 *
 * İkincisine ne harf ne ikon verildi: tonunun rengiyle dolu, düz bir dairedir. Adını yine açıklaması söyler.
 */
@DemoExample(DemoComponent.Avatar, "İkonlu ve boş avatar")
@Composable
internal fun AvatarIconAndEmpty() {
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixAvatar(contentDescription = "Ortak hesap", icon = PantrixIcons.Person, tagKey = "shared")
        PantrixAvatar(contentDescription = "Adı bilinmeyen kişi", tagKey = "unknown")
    }
}

/**
 * Avatar bir dairedir. `style` yalnızca bu avatarın stilini değiştirir: `AvatarStyle(shape = ...)` köşeleri temanın
 * şekil ölçeğinin bir basamağına çeker. Burada bir klasörün ve bir şirketin avatarı `ShapeRole.Medium` ile köşeli
 * çizildi.
 *
 * Yalnızca verilen alan değişir: boyut ve harflerin payı temanın stilinden gelir.
 */
@DemoExample(DemoComponent.Avatar, "Köşeli avatar")
@Composable
internal fun AvatarRoundedShape() {
    val rounded = AvatarStyle(shape = ShapeRole.Medium)
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixAvatar(
            contentDescription = "Belgeler",
            icon = PantrixIcons.Folder,
            tone = AvatarTone.Info,
            style = rounded
        )
        PantrixAvatar(
            contentDescription = "Pantrix A.Ş.",
            initials = "PX",
            tone = AvatarTone.Primary,
            style = rounded,
            tagKey = "company"
        )
    }
}

/**
 * Bir yanı saydam olan resim altındakini gösterir. Böyle bir resim tek başına, baş harfsiz ve ikonsuz verilir: bu
 * logonun köşelerinde yalnızca tonun rengi durur. Resim uygulamanın kendi kaynağıdır: `painterResource(R.drawable…)`.
 */
@DemoExample(DemoComponent.Avatar, "Saydam bir logo")
@Composable
internal fun AvatarTransparentLogo() {
    PantrixAvatar(contentDescription = "Pantrix UI", tone = AvatarTone.Primary, tagKey = "logo") {
        PantrixImage(painter = painterResource(R.drawable.pantrix_mark), contentDescription = null)
    }
}

/**
 * Bir projenin işareti: kartın zemininde duran bir logo, kartın kenar renginde bir kenarla yerini bulur. Kenarı
 * `AvatarColors(border = ...)` verir ve resmin üstüne çizilir. Logosu olmayan proje baş harfiyle durur: burada
 * `AvatarStyle(initialsWeight = FontWeight.ExtraBold)` ile, markanın işaretleri gibi kalın. İkisi de `ShapeRole.Small`
 * ile köşelidir.
 */
@DemoExample(DemoComponent.Avatar, "Kenar ve kalın harfler")
@Composable
internal fun AvatarEdgeAndWeight() {
    val mark = AvatarStyle(shape = ShapeRole.Small, initialsWeight = FontWeight.ExtraBold)
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixAvatar(
            contentDescription = "Pantrix",
            colors = AvatarColors(container = PantrixTheme.colors.surface, border = PantrixTheme.colors.border),
            style = mark,
            tagKey = "edged_logo"
        ) {
            PantrixImage(painter = painterResource(R.drawable.pantrix_mark), contentDescription = null)
        }
        PantrixAvatar(
            contentDescription = "Pantrix Mağaza",
            initials = "P",
            tone = AvatarTone.Primary,
            style = mark,
            tagKey = "heavy_mark"
        )
    }
}

/**
 * `colors` avatara bir tonun değil, verilen rengin dolgusunu verir: bir ekibin ya da bir etiketin kendi rengi gibi.
 * İlk avatarın rengi temanın hiçbir rolünde yok; dolgusu da harflerinin rengi de verildi, çünkü temanın tanımadığı
 * bir dolgunun üstünde neyin okunduğunu ancak veren bilir.
 *
 * İkincisine yalnızca dolgu verildi ve o temanın kendi renklerinden biri, `success.container`. Harflerin rengi
 * kendiliğinden temanın o dolguyla eşlediği renk olur.
 */
@DemoExample(DemoComponent.Avatar, "Kendi rengi")
@Composable
internal fun AvatarOwnColors() {
    val own = ownColors()
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixAvatar(
            contentDescription = "Tasarım ekibi",
            initials = "TE",
            colors = AvatarColors(container = own.color, content = own.onColor),
            tagKey = "team"
        )
        PantrixAvatar(
            contentDescription = "Destek ekibi",
            initials = "DE",
            colors = AvatarColors(container = PantrixTheme.colors.success.container),
            tagKey = "support_team"
        )
    }
}

/** Bir kişi: avatarı, adı ve altında son işlemi. Avatar okuyucudan gizlidir, çünkü adı yanında yazar. */
@Composable
private fun ContactRow(
    contact: AvatarContact,
    key: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixAvatar(contentDescription = null, initials = contact.initials, tone = contact.tone, tagKey = key)
        Column {
            PantrixText(text = contact.name, style = PantrixTheme.typography.label)
            PantrixText(
                text = contact.lastTransfer,
                style = PantrixTheme.typography.footnote,
                color = PantrixTheme.colors.textSecondary
            )
        }
    }
}

/** Bir fotoğrafın yerini tutan, kendi boyutu olmayan bir renk geçişi: avatar onu kendi boyutuna getirir ve keser. */
@Composable
private fun Photo() {
    val colors = PantrixTheme.colors
    val gradient = remember(colors) {
        BrushPainter(Brush.linearGradient(listOf(colors.warning.color, colors.danger.color, colors.primary.color)))
    }
    PantrixImage(painter = gradient, contentScale = ContentScale.Crop, contentDescription = null)
}

/** Bir kişi satırında gösterilenler. */
private class AvatarContact(
    val name: String,
    val initials: String,
    val lastTransfer: String,
    val tone: AvatarTone = AvatarTone.Neutral
)

private val CONTACTS = listOf(
    AvatarContact(name = "Ayşe Yılmaz", initials = "AY", lastTransfer = "Dün 250,00 TL gönderildi"),
    AvatarContact(
        name = "İbrahim Öztürk",
        initials = "İÖ",
        lastTransfer = "3 Eylül'de 1.200,00 TL alındı",
        tone = AvatarTone.Info
    ),
    // Baş harfler yazıldığı gibi çizilir: küçük yazılan küçük kalır.
    AvatarContact(name = "ilker kaya", initials = "ik", lastTransfer = "Henüz işlem yok", tone = AvatarTone.Success)
)

/** Her ton için iki harf; Türkçenin üstüne ve altına işaret koyduğu harfler de aralarında. */
private val TONE_INITIALS = listOf("AL", "GH", "KJ", "MR", "ŞÖ", "WY")

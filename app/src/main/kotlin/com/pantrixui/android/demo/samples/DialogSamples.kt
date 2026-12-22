package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.overlay.dialog.DialogColors
import com.pantrixui.android.components.overlay.dialog.DialogStyle
import com.pantrixui.android.components.overlay.dialog.PantrixDialog
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.shape.ShapeRole

/**
 * Uygulamayı durdurup kullanıcıdan bir karar isteyen, ya da görmeden geçilmemesi gereken bir haberi veren pencere.
 * Pencerenin ortasında, bir scrim'in üstünde durur ve modaldır: arkasındaki hiçbir şeye basılamaz, Tab içinden
 * çıkmaz.
 *
 * Dialog kendini kapatmaz. `visible` true olduğu sürece görünür; scrim'e basmak, geri hareketi ve Escape
 * `onDismissRequest`'i çağırır, eylemlerin düğmeleri kendi `onClick`'lerini. Kapatan, `visible`'ı false yapan
 * çağıran koddur.
 *
 * - **Başlık, mesaj, eylemler.** `title` kısa bir soru ya da cümledir, `message` altındaki açıklama. `actions`
 *   sona yaslı düğmelerdir; yan yana sığmadıklarında alt satıra geçerler.
 * - **Güvenli seçenek önce.** Klavyeyle açılan dialog'da odak ilk kontrolde, çoğunlukla ilk eylemde başlar; bu
 *   yüzden "Vazgeç", "Sil"den önce yazılır. Dokunarak açılınca odak yerinde kalır.
 * - **İkon.** `icon` başlığın üstünde durur ve başlığı ortalar. Süstür: ekran okuyucu onu okumaz.
 * - **Kendi içeriği.** `content` mesajın altına bir form alanı ya da bir seçenek listesi koyar.
 * - **Genişlik.** Başlık, mesaj ve eylemlerden oluşan dialog en geniş parçası kadar geniştir, stilin iki genişliği
 *   arasında: kısa bir soru dardır, uzun bir mesaj en geniş hâlinde alt satıra geçer. İçerik taşıyan dialog
 *   olabildiğince geniştir.
 * - **Uzun gövde.** Pencere kısaysa yalnızca mesaj ve içerik kayar; başlık ve eylemler yerinde kalır.
 * - **Kapatılamayan dialog.** `dismissible = false` ile scrim, geri hareketi ve Escape bir şey yapmaz; çıkış yalnızca
 *   eylemlerdir.
 * - **Kapanırken ağaçta kalır.** Kapalı bir dialog hiçbir şey kurmaz: ağaçta `visible = false` ile durur ve temanın
 *   hareketiyle çıkar. Açıkken kompozisyondan çıkarılan dialog hareketsiz, bir anda gider.
 * - **Renk ve stil.** `colors` zemini, başlığı, mesajı, ikonu ve scrim'i değiştirir; `style` köşeleri, genişlikleri,
 *   pencereyle arasındaki boşluğu, gölgeyi ve ikonun boyutunu. Köşeler büyük yuvarlaktır, gölge 6dp.
 * - **Ekran okuyucu.** Başlık dialog açılınca duyurulur ve içindekilerin başlığıdır. TalkBack dialog'un içinde kalır.
 *   Kapatılabilen dialog'da scrim, içerikten sonra okunan tek bir "Kapat" eylemidir.
 */
@DemoPage(
    DemoComponent.Dialog,
    api = ["PantrixDialog", "DialogStyle", "DialogColors"]
)
internal object DialogDemo

/**
 * Geri alınamayan bir işin onayı: bir başlık, bir mesaj ve iki eylem. Dialog kendini kapatmaz: scrim'e basmak, geri
 * hareketi ve Escape `onDismissRequest`'i çağırır, eylemler kendi `onClick`'lerini; üçünde de kapatan `open = false`
 * satırıdır. Kartın "Son olay" satırı en son hangisinin olduğunu söyler.
 *
 * Güvenli seçenek önce gelir: "Vazgeç", `Destructive` "Sil"den önce yazılır. Klavyeyle açılınca odak ondadır.
 */
@DemoExample(DemoComponent.Dialog, "Onay")
@Composable
internal fun DialogConfirm() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    PantrixButton(
        text = "Dosyayı sil…",
        onClick = { open = true },
        variant = ButtonVariant.Outline,
        tagKey = "open_delete"
    )
    PantrixDialog(
        visible = open,
        onDismissRequest = {
            open = false
            report("Silme dialog'u kapatıldı")
        },
        title = "Dosya silinsin mi?",
        message = "Rapor.pdf her cihazdan kaldırılır. Bu işlem geri alınamaz.",
        actions = {
            PantrixButton(
                text = "Vazgeç",
                onClick = {
                    open = false
                    report("Silmekten vazgeçildi")
                },
                variant = ButtonVariant.Text,
                tagKey = "cancel_delete"
            )
            PantrixButton(
                text = "Sil",
                onClick = {
                    open = false
                    report("Dosya silindi")
                },
                variant = ButtonVariant.Destructive,
                tagKey = "confirm_delete"
            )
        },
        tagKey = "delete_file"
    )
}

/**
 * `icon` başlığın üstünde durur ve başlık ortalanır. İkon süstür: anlamı başlık taşır, ekran okuyucu ikonu okumaz.
 *
 * Tek eylemli bir bildirim: araya girecek kadar önemli bir haber. Scrim'e basmak, geri hareketi ve Escape onu da
 * kapatır.
 */
@DemoExample(DemoComponent.Dialog, "İkonlu")
@Composable
internal fun DialogWithIcon() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    PantrixButton(
        text = "Oturumu sonlandır",
        onClick = { open = true },
        variant = ButtonVariant.Outline,
        tagKey = "open_session"
    )
    PantrixDialog(
        visible = open,
        onDismissRequest = {
            open = false
            report("Oturum dialog'u kapatıldı")
        },
        title = "Oturumun süresi doldu",
        message = "Güvenliğin için çıkış yapıldı. Kaldığın yerden devam etmek için yeniden giriş yap.",
        icon = PantrixIcons.Info,
        actions = {
            PantrixButton(
                text = "Yeniden giriş yap",
                onClick = {
                    open = false
                    report("Yeniden giriş yapıldı")
                },
                tagKey = "sign_in_again"
            )
        },
        tagKey = "session"
    )
}

/**
 * `content` mesajın altına çağıranın içeriğini koyar: burada dosyanın yeni adını alan bir alan. İçerik taşıyan dialog,
 * kısa bir başlıkla bile olabildiğince geniştir: alan o yeri doldurur. "Kaydet" ad boşken kapalıdır.
 *
 * Dokunarak açılınca odak alana geçmez: klavye kendiliğinden açılmaz. Klavyeyle açılınca odak ilk kontrolde başlar.
 */
@DemoExample(DemoComponent.Dialog, "Form")
@Composable
internal fun DialogWithForm() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    val name = rememberTextFieldState()
    PantrixButton(
        text = "Yeniden adlandır…",
        onClick = {
            name.setTextAndPlaceCursorAtEnd("Rapor")
            open = true
        },
        variant = ButtonVariant.Outline,
        tagKey = "open_rename"
    )
    PantrixDialog(
        visible = open,
        onDismissRequest = {
            open = false
            report("Yeniden adlandırma kapatıldı")
        },
        title = "Dosyayı yeniden adlandır",
        actions = {
            PantrixButton(
                text = "Vazgeç",
                onClick = {
                    open = false
                    report("Yeniden adlandırmaktan vazgeçildi")
                },
                variant = ButtonVariant.Text,
                tagKey = "cancel_rename"
            )
            PantrixButton(
                text = "Kaydet",
                onClick = {
                    open = false
                    report("Yeni ad: ${name.text}")
                },
                enabled = name.text.isNotBlank(),
                tagKey = "confirm_rename"
            )
        },
        tagKey = "rename_file"
    ) {
        PantrixTextField(state = name, modifier = Modifier.fillMaxWidth(), label = "Dosya adı", tagKey = "file_name")
    }
}

/**
 * `dismissible = false`: scrim, geri hareketi ve Escape bir şey yapmaz, `onDismissRequest` çağrılmaz. Ekran okuyucuya
 * scrim'in "Kapat" eylemi de sunulmaz.
 *
 * Kullanıcı eylemlerden birini seçmek zorundadır; bu yüzden her çıkış için bir eylem bulunur: koşulları kabul
 * etmeyen "Çıkış yap"a basar. Yalnızca kullanıcının seçmesi gereken yerde kullanılır.
 */
@DemoExample(DemoComponent.Dialog, "Seçmek zorunlu")
@Composable
internal fun DialogRequiredChoice() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    PantrixButton(
        text = "Koşulları göster",
        onClick = { open = true },
        variant = ButtonVariant.Outline,
        tagKey = "open_terms"
    )
    PantrixDialog(
        visible = open,
        onDismissRequest = { report("Bu çağrılmaz: dialog kapatılamaz") },
        title = "Koşullar güncellendi",
        message = "Devam etmek için yeni kullanım koşullarını kabul etmen gerekiyor.",
        dismissible = false,
        actions = {
            PantrixButton(
                text = "Çıkış yap",
                onClick = {
                    open = false
                    report("Koşullar reddedildi")
                },
                variant = ButtonVariant.Text,
                tagKey = "decline_terms"
            )
            PantrixButton(
                text = "Kabul et",
                onClick = {
                    open = false
                    report("Koşullar kabul edildi")
                },
                tagKey = "accept_terms"
            )
        },
        tagKey = "terms"
    )
}

/**
 * Pencereye sığmayan bir gövde: kırk satırlık sürüm notları. Yalnızca gövde kayar; başlık ve eylem yerinde, görünür
 * kalır. Mesaj da içerikle birlikte kayar.
 */
@DemoExample(DemoComponent.Dialog, "Uzun içerik", uses = ["RELEASE_NOTES"])
@Composable
internal fun DialogLongBody() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    PantrixButton(
        text = "Sürüm notları",
        onClick = { open = true },
        variant = ButtonVariant.Outline,
        tagKey = "open_notes"
    )
    PantrixDialog(
        visible = open,
        onDismissRequest = {
            open = false
            report("Sürüm notları kapatıldı")
        },
        title = "Sürüm notları",
        message = "Bu sürümle gelen değişiklikler.",
        actions = {
            PantrixButton(
                text = "Tamam",
                onClick = {
                    open = false
                    report("Sürüm notları okundu")
                },
                tagKey = "close_notes"
            )
        },
        tagKey = "release_notes"
    ) {
        RELEASE_NOTES.forEachIndexed { index, note ->
            PantrixText(text = "${index + 1}. $note", tagKey = "note_$index")
        }
    }
}

/**
 * Başlık, mesaj ve eylemlerden oluşan dialog en geniş parçası kadar geniştir, stilin iki genişliği arasında. Kısa
 * bir soru en dar hâlindedir (`DialogStyle.minWidth`); uzun bir mesaj en geniş hâlinde (`maxWidth`) alt satıra geçer.
 *
 * İkisini sırayla aç: fark geniş bir pencerede, bir tablette belirgindir. İlki aynı zamanda en az yazılan dialog'dur:
 * bir başlık ve eylemler.
 */
@DemoExample(DemoComponent.Dialog, "Kısa soru, uzun mesaj")
@Composable
internal fun DialogWidth() {
    var asking by rememberSaveable { mutableStateOf(false) }
    var telling by rememberSaveable { mutableStateOf(false) }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixButton(
            text = "Kısa bir soru",
            onClick = { asking = true },
            variant = ButtonVariant.Outline,
            tagKey = "open_sign_out"
        )
        PantrixButton(
            text = "Uzun bir mesaj",
            onClick = { telling = true },
            variant = ButtonVariant.Outline,
            tagKey = "open_sync_paused"
        )
    }
    PantrixDialog(
        visible = asking,
        onDismissRequest = { asking = false },
        title = "Çıkış yapılsın mı?",
        actions = {
            PantrixButton(text = "Vazgeç", onClick = { asking = false }, variant = ButtonVariant.Text, tagKey = "stay")
            PantrixButton(text = "Çıkış yap", onClick = { asking = false }, tagKey = "sign_out")
        },
        tagKey = "sign_out"
    )
    PantrixDialog(
        visible = telling,
        onDismissRequest = { telling = false },
        title = "Eşitleme duraklatıldı",
        message = "Cihaz mobil veriye geçtiği için dosyaların eşitlenmesi duraklatıldı. Wi-Fi'a bağlanınca kaldığı " +
            "yerden sürer; beklemek istemiyorsan ayarlardan mobil veride eşitlemeyi açabilirsin.",
        actions = {
            PantrixButton(text = "Tamam", onClick = { telling = false }, tagKey = "sync_paused_ok")
        },
        tagKey = "sync_paused"
    )
}

/**
 * `colors` ile verilen renkler değişir, verilmeyen temanın kalır: burada zemin, başlık, mesaj ve ikon uygulamanın
 * kendi morunda, scrim temanın.
 *
 * Bu mor temanın hiçbir rolünde yok; bu yüzden üstünde okunan başlık ve mesaj rengini de çağıran verir. Zemin temanın
 * bir rol rengi olsaydı başlık, mesaj ve ikon o rolle eşlenen rengi kendiliğinden alırdı.
 */
@DemoExample(DemoComponent.Dialog, "Kendi renkleri")
@Composable
internal fun DialogOwnColors() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    val own = ownColors()
    PantrixButton(
        text = "Planı yükselt",
        onClick = { open = true },
        variant = ButtonVariant.Outline,
        tagKey = "open_upgrade"
    )
    PantrixDialog(
        visible = open,
        onDismissRequest = {
            open = false
            report("Yükseltme dialog'u kapatıldı")
        },
        title = "Pro'ya geç",
        message = "Sınırsız proje, paylaşılan klasörler ve öncelikli destek.",
        icon = PantrixIcons.Star,
        colors = DialogColors(
            container = own.container,
            title = own.onContainer,
            message = own.onContainer,
            icon = own.color
        ),
        actions = {
            PantrixButton(
                text = "Şimdi değil",
                onClick = {
                    open = false
                    report("Yükseltme ertelendi")
                },
                variant = ButtonVariant.Text,
                tagKey = "later"
            )
            PantrixButton(
                text = "Yükselt",
                onClick = {
                    open = false
                    report("Plan yükseltildi")
                },
                tagKey = "upgrade"
            )
        },
        tagKey = "upgrade"
    )
}

/**
 * `style` yalnızca bu çağrının geometrisini değiştirir: köşeler temanın en küçük yuvarlaklığında
 * (`ShapeRole.ExtraSmall`), en fazla genişlik 360dp, ikon 40dp. Verilmeyen alanlar, en az genişlik, pencereyle
 * arasındaki boşluk ve gölge, temanın stilinden gelir.
 */
@DemoExample(DemoComponent.Dialog, "Kendi stili")
@Composable
internal fun DialogOwnStyle() {
    var open by rememberSaveable { mutableStateOf(false) }
    PantrixButton(
        text = "Klasörü paylaş…",
        onClick = { open = true },
        variant = ButtonVariant.Outline,
        tagKey = "open_share_folder"
    )
    PantrixDialog(
        visible = open,
        onDismissRequest = { open = false },
        title = "Klasör paylaşılsın mı?",
        message = "Bağlantıyı bilen herkes Raporlar klasöründeki dosyaları görebilir.",
        icon = PantrixIcons.Folder,
        style = DialogStyle(shape = ShapeRole.ExtraSmall, maxWidth = 360.dp, iconSize = IconSizeSpec.Fixed(40.dp)),
        actions = {
            PantrixButton(
                text = "Vazgeç",
                onClick = { open = false },
                variant = ButtonVariant.Text,
                tagKey = "cancel_share_folder"
            )
            PantrixButton(text = "Paylaş", onClick = { open = false }, tagKey = "confirm_share_folder")
        },
        tagKey = "share_folder"
    )
}

/**
 * Sayfanın tersi renkte bir bölüm ve içinden açılan bir dialog. Bölüm ikinci bir temadır
 * (`PantrixTheme(darkTheme = …)`); dialog da o temanın içinde çağrıldığı için onun renklerindedir: açık sayfada koyu,
 * koyu sayfada açık bir dialog açılır.
 */
@DemoExample(DemoComponent.Dialog, "Başka temadaki bir bölümde")
@Composable
internal fun DialogInTheOtherTheme() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    val pageIsDark = PantrixTheme.colors.background.luminance() < 0.5f
    PantrixTheme(darkTheme = !pageIsDark) {
        PantrixSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(PantrixTheme.spacing.md)) {
                PantrixButton(text = "Bu bölümden aç", onClick = { open = true }, tagKey = "open_in_part")
            }
        }
        PantrixDialog(
            visible = open,
            onDismissRequest = {
                open = false
                report("Bölümün dialog'u kapatıldı")
            },
            title = "Değişiklikler kaydedilsin mi?",
            message = "Kaydetmezsen bu bölümde yaptıkların kaybolur.",
            actions = {
                PantrixButton(
                    text = "Kaydetme",
                    onClick = {
                        open = false
                        report("Değişiklikler atıldı")
                    },
                    variant = ButtonVariant.Text,
                    tagKey = "discard"
                )
                PantrixButton(
                    text = "Kaydet",
                    onClick = {
                        open = false
                        report("Değişiklikler kaydedildi")
                    },
                    tagKey = "save"
                )
            },
            tagKey = "save_changes"
        )
    }
}

/**
 * Kapalı bir dialog hiçbir şey kurmaz; bu yüzden ağaçta `visible = false` ile durur ve kapanırken temanın hareketiyle
 * çıkar. İlk dialog böyledir.
 *
 * İkincisi bir `if`'in içindedir: kapanınca kompozisyondan çıkar ve hareketsiz, bir anda gider. Kaybedilen yalnızca
 * çıkış hareketidir. İkisini sırayla kapat ve çıkışlarına bak; hareketin azaltıldığı temada ikisi de bir anda gider.
 */
@DemoExample(DemoComponent.Dialog, "Kapanırken ağaçta kalan dialog")
@Composable
internal fun DialogLeaving() {
    var kept by rememberSaveable { mutableStateOf(false) }
    var removed by rememberSaveable { mutableStateOf(false) }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixButton(
            text = "Ağaçta kalan",
            onClick = { kept = true },
            variant = ButtonVariant.Outline,
            tagKey = "open_kept"
        )
        PantrixButton(
            text = "Ağaçtan çıkarılan",
            onClick = { removed = true },
            variant = ButtonVariant.Outline,
            tagKey = "open_removed"
        )
    }
    PantrixDialog(
        visible = kept,
        onDismissRequest = { kept = false },
        title = "Hareketle çıkar",
        message = "Kapalıyken de ağaçta: visible = false olunca temanın hareketiyle çıkar.",
        actions = { PantrixButton(text = "Kapat", onClick = { kept = false }, tagKey = "close_kept") },
        tagKey = "kept"
    )
    if (removed) {
        PantrixDialog(
            visible = true,
            onDismissRequest = { removed = false },
            title = "Bir anda gider",
            message = "Kapanınca kompozisyondan çıkar: çıkış hareketi oynamaz.",
            actions = { PantrixButton(text = "Kapat", onClick = { removed = false }, tagKey = "close_removed") },
            tagKey = "removed"
        )
    }
}

/** Sürüm notları: pencereye sığmayacak kadar çok satır. */
private val RELEASE_NOTES = List(size = 40) { index ->
    when (index % 4) {
        0 -> "Dosyalar artık sürüklenerek klasörlere taşınıyor."
        1 -> "Paylaşılan klasörlerde kimin ne değiştirdiği görünüyor."
        2 -> "Arama, dosya içindeki metni de buluyor."
        else -> "Çevrimdışıyken yapılan değişiklikler bağlantı gelince eşitleniyor."
    }
}

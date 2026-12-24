package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.link.PantrixLink
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.overlay.common.OverlayPresentation
import com.pantrixui.android.components.overlay.popover.PantrixPopover
import com.pantrixui.android.components.overlay.popover.PopoverAlignment
import com.pantrixui.android.components.overlay.popover.PopoverColors
import com.pantrixui.android.components.overlay.popover.PopoverSide
import com.pantrixui.android.components.overlay.popover.PopoverStyle
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.shadow.ShadowRole
import com.pantrixui.android.foundation.token.shape.ShapeRole

/**
 * Bir öğenin yanında açılan ve o öğe hakkında, öğenin kendisinin gösterebileceğinden fazlasını gösteren katman: bir
 * durumun ne anlama geldiği, bir alanın ne beklediği, bir satır için birkaç kontrol. Scrim yoktur, sayfa çevresinde
 * görünmeye devam eder; popover çapasının (`anchor`) yanında durur ve içerik kaydıkça onunla birlikte yer değiştirir.
 *
 * Popover kendini kapatmaz. Dışına basmak, geri hareketi, Escape ve çapanın kaydırılıp görünmez olması
 * `onDismissRequest`'i çağırır; kapatan, `visible`'ı false yapan çağırandır. Dışarıya ilk basış yalnızca kapatır:
 * altındaki şeye basılmış olmaz, bu yüzden çapaya basmak popover'ı kapatır ve yeniden açmaz.
 *
 * Kapalı bir popover çapasından başka hiçbir şey kurmaz: ağaçta `visible = false` ile durur ve temanın hareketiyle
 * girer ve çıkar. Açıkken kompozisyondan çıkarılan popover hareketsiz, birden gider.
 *
 * - **Başlık.** `title` popover'ın başında durur ve içerik kayarken yerinde kalır. Bir satırdan uzun her popover'a
 *   verilir.
 * - **İçerik.** `content` başlığın altında bir sütundur: bir metin, bir bağlantı, birkaç düğme.
 * - **Yön ve hiza.** `side` popover'ın çapanın hangi yanında açılacağını, `alignment` o yan boyunca nasıl
 *   hizalanacağını söyler: söylenmezse altta açılır ve çapaya ortalanır. İstenen yanda yer yoksa karşı yana geçer.
 * - **Pencerenin içinde.** Pencerenin kenarlarına, sistem çubuklarına ve klavyeye stilin `margin`'inden fazla
 *   yaklaşmaz ve o yerden büyük olmaz: içeriği satır atlar, sığmayan başlığın altında kayar.
 * - **Kapatılamayan popover.** `dismissible = false` ile dışına basmak, geri hareketi ve Escape kapanmasını istemez:
 *   yalnızca içindeki bir şeyin kapattığı popover için.
 * - **Klavye.** Takılı bir klavyeyle açılınca odağı alır: ilk kontrolü, kontrolü yoksa popover'ın kendisi. O zaman ok
 *   tuşları, Page Up ve Page Down, boşluk, Home ve End içeriği kaydırır. Tab içinde kalır; kapanınca odak çapaya, onu
 *   açan kontrole döner.
 * - **Dokunma.** Dokunarak açılınca odak olduğu yerde kalır; klavye devreye girince popover odağı alır. Açıkken
 *   altındaki sayfa odak göstermez.
 * - **Renkler ve stil.** `colors` (`PopoverColors`) dolguyu, başlığın, içindekilerin ve kenar çizgisinin rengini; `style`
 *   (`PopoverStyle`) köşeleri, genişlikleri, en çok yüksekliği, gölgeyi ve çapaya uzaklığı verir. Yalnızca verilen
 *   alanlar değişir, gerisi temanın kalır.
 * - **Ölçüler.** Popover 112 ile 320dp arası genişlikte, en çok 320dp yükseklikte, temanın orta köşesiyle ve
 *   çapasından 8dp uzakta durur.
 * - **Ekran okuyucu.** Popover açılırken başlığı duyurulur; başlık içeriğin başlığıdır. Çevresinde basılacak bir
 *   scrim olmadığı için TalkBack onu kendi kapatma eylemiyle kapatır.
 */
@DemoPage(
    DemoComponent.Popover,
    api = ["PantrixPopover", "PopoverSide", "PopoverAlignment", "PopoverStyle", "PopoverColors", "OverlayPresentation"]
)
internal object PopoverDemo

/**
 * En yalın hâli: bir satırın yanındaki bilgi düğmesi popover'ı açar; içinde satır hakkında daha fazlası ve bir
 * bağlantı var. Popover'ın açık olup olmadığı ekranın durumudur (`visible`). Popover kendini kapatmaz: kapanmak
 * istediğinde `onDismissRequest`'i çağırır, `visible`'ı false yapan bu koddur. İçindeki bir kontrole basmak
 * kapanmasını istemez: bağlantı popover'ı kendi `onClick`'inde kapatır.
 *
 * Dışına basmak, geri hareketi ve Escape kapatır. Klavyeyle açılınca odak bağlantıdadır; kapanınca düğmeye döner.
 * Kartın "Son olay" satırı en son ne olduğunu söyler.
 */
@DemoExample(DemoComponent.Popover, "Bilgi")
@Composable
internal fun PopoverDetails() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        PantrixText(text = "Teslimat: Salı")
        PantrixPopover(
            visible = open,
            onDismissRequest = {
                open = false
                report("Teslimat popover'ı kapatıldı")
            },
            anchor = {
                PantrixIconButton(
                    imageVector = PantrixIcons.Info,
                    contentDescription = "Teslimat ayrıntıları",
                    onClick = { open = true },
                    tagKey = "open_delivery"
                )
            },
            title = "Teslimat",
            tagKey = "delivery"
        ) {
            PantrixText(text = "Salı günü 09.00 ile 12.00 arasında gelir. Kurye on dakika önce arar.")
            PantrixLink(
                text = "Kargoyu izle",
                onClick = {
                    open = false
                    report("Kargo izleme açıldı")
                },
                tagKey = "track"
            )
        }
    }
}

/**
 * `side` popover'ın çapanın hangi yanında açılacağını, `alignment` o yan boyunca nasıl hizalanacağını söyler.
 * Söylenmezse popover altta açılır ve çapaya ortalanır: `PopoverSide.Bottom` ve `PopoverAlignment.Center`.
 *
 * Baş ve Son yazı yönüne göre değişir: soldan sağa bir düzende Baş soldur. Popover çapanın yanındayken (Baş ya da Son)
 * hiza dikeydir: Baş üst kenarları, Son alt kenarları buluşturur.
 *
 * İstenen yanda yer yoksa popover karşı yana geçer: Üst'ü seç ve düğme pencerenin üst kenarına yakınken aç. İki yanda
 * da yer yoksa popover istenen yanda kalır ve pencerenin içine, çapanın üstüne kayar.
 */
@DemoExample(DemoComponent.Popover, "Yön ve hiza", uses = ["SIDES", "ALIGNMENTS"])
@Composable
internal fun PopoverSideAndAlignment() {
    var open by rememberSaveable { mutableStateOf(false) }
    var side by rememberSaveable { mutableStateOf(PopoverSide.Bottom) }
    var alignment by rememberSaveable { mutableStateOf(PopoverAlignment.Center) }
    val report = LocalExampleEvents.current
    PantrixSegmentButton(options = SIDES, selected = side, onSelect = { side = it }, tagKey = "side")
    PantrixSegmentButton(
        options = ALIGNMENTS,
        selected = alignment,
        onSelect = { alignment = it },
        tagKey = "alignment"
    )
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        PantrixPopover(
            visible = open,
            onDismissRequest = {
                open = false
                report("Popover kapatıldı")
            },
            anchor = {
                PantrixButton(
                    text = "Aç",
                    onClick = { open = true },
                    variant = ButtonVariant.Outline,
                    tagKey = "open_placed"
                )
            },
            side = side,
            alignment = alignment,
            tagKey = "placed"
        ) {
            PantrixText(text = "side = ${side.name}, alignment = ${alignment.name}")
        }
    }
}

/**
 * Pencerenin bitiş kenarına yakın bir çapa. Popover çapasına ortalanır; çapa kenara yakınken ortalanan popover
 * pencereden taşardı. Taşmaz: kenardan stilin `margin`'i kadar içeride kalacak şekilde kayar.
 *
 * Popover yerini gerçek pencereye göre seçer, bir kartın pencere seçicisinin örneğine verdiği pencereye göre değil; bu
 * kartta o seçici bu yüzden yoktur. Dik tutulan bir telefonda popover kenardan içeri kayar; bir tablette kartın yanında
 * popover'a yer kalır, orada popover kaymaz, düğmeye ortalanır.
 */
@DemoExample(DemoComponent.Popover, "Kenarda")
@Composable
internal fun PopoverAtTheEdge() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        PantrixPopover(
            visible = open,
            onDismissRequest = {
                open = false
                report("Kenardaki popover kapatıldı")
            },
            anchor = {
                PantrixIconButton(
                    imageVector = PantrixIcons.MoreHorizontal,
                    contentDescription = "Paylaşım ayrıntıları",
                    onClick = { open = true },
                    tagKey = "open_shared"
                )
            },
            title = "Paylaşım",
            tagKey = "shared"
        ) {
            PantrixText(text = "Bu klasörü üç kişi görebiliyor: Ada, Deniz ve Umut.")
        }
    }
}

/**
 * Bir alanın ne beklediğini söyleyen popover. Çapa alanın tamamıdır: popover alanın altında,
 * `alignment = PopoverAlignment.End` ile sonuna hizalı açılır. Açan, alanın sonundaki bilgi düğmesidir.
 *
 * Popover açıkken altındaki sayfa odak göstermez: alana yazarken açarsan, popover açıkken alan durgun çizilir.
 * Kapanınca odak yine çapadadır.
 */
@DemoExample(DemoComponent.Popover, "Alanın yanında")
@Composable
internal fun PopoverBesideAField() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    val iban = rememberTextFieldState()
    PantrixPopover(
        visible = open,
        onDismissRequest = {
            open = false
            report("IBAN yardımı kapatıldı")
        },
        anchor = {
            PantrixTextField(
                state = iban,
                modifier = Modifier.fillMaxWidth(),
                label = "IBAN",
                placeholder = "TR00 0000 0000 0000 0000 0000 00",
                trailingIcon = {
                    PantrixIconButton(
                        imageVector = PantrixIcons.Info,
                        contentDescription = "IBAN nedir?",
                        onClick = { open = true },
                        size = ButtonSize.Small,
                        tagKey = "open_iban_help"
                    )
                },
                tagKey = "iban"
            )
        },
        alignment = PopoverAlignment.End,
        title = "IBAN",
        tagKey = "iban_help"
    ) {
        PantrixText(text = "TR ile başlayan 26 haneli hesap numarası. Banka uygulamanda hesap ayrıntılarında yazar.")
    }
}

/**
 * Küçük bir onay: geniş bir pencerede bir dialog yerine, işin başladığı düğmenin yanında. İçinde bir cümle ve iki
 * düğme var; her düğme popover'ı kendi `onClick`'inde kapatır.
 *
 * Güvenli seçenek önce gelir: klavyeyle açılınca odak ilk kontrolde, "Vazgeç"tedir.
 * `alignment = PopoverAlignment.Start` popover'ı düğmenin başına hizalar.
 */
@DemoExample(DemoComponent.Popover, "Onay")
@Composable
internal fun PopoverConfirm() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    PantrixPopover(
        visible = open,
        onDismissRequest = {
            open = false
            report("Silme onayı kapatıldı")
        },
        anchor = {
            PantrixButton(
                text = "Dosyayı sil…",
                onClick = { open = true },
                variant = ButtonVariant.Outline,
                tagKey = "open_confirm"
            )
        },
        alignment = PopoverAlignment.Start,
        title = "Dosya silinsin mi?",
        tagKey = "delete_file"
    ) {
        PantrixText(text = "Rapor.pdf her cihazdan kaldırılır.")
        Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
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
        }
    }
}

/**
 * `dismissible = false`: dışına basmak, geri hareketi ve Escape bir şey yapmaz, TalkBack'in kapatma eylemi de
 * yoktur. Kapatması gereken şey içindedir: çıkış iki düğmedir. `dismissible` yalnızca böyle, içindeki bir şeyin
 * kapattığı bir popover için false yapılır.
 *
 * `onDismissRequest` boş bırakıldı: bu popover'da hiç çağrılmaz.
 */
@DemoExample(DemoComponent.Popover, "Seçmek zorunlu")
@Composable
internal fun PopoverRequiredChoice() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    PantrixPopover(
        visible = open,
        onDismissRequest = {},
        anchor = {
            PantrixButton(
                text = "Çerez tercihi",
                onClick = { open = true },
                variant = ButtonVariant.Outline,
                tagKey = "open_cookies"
            )
        },
        alignment = PopoverAlignment.Start,
        title = "Çerezler",
        dismissible = false,
        tagKey = "cookies"
    ) {
        PantrixText(text = "Ölçüm çerezlerine izin veriyor musun?")
        Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
            PantrixButton(
                text = "Yalnız gerekli",
                onClick = {
                    open = false
                    report("Yalnız gerekli çerezler")
                },
                variant = ButtonVariant.Text,
                tagKey = "cookies_needed"
            )
            PantrixButton(
                text = "İzin ver",
                onClick = {
                    open = false
                    report("Çerezlere izin verildi")
                },
                tagKey = "cookies_all"
            )
        }
    }
}

/**
 * Otuz satır stilin en çok yüksekliğine (`PopoverStyle.maxHeight`) sığmaz: popover o yükseklikte kalır, başlık
 * yerinde durur ve içerik altında kayar.
 *
 * İçinde odaklanacak bir kontrol yoktur. Bu yüzden klavyede odağı popover'ın kendisi alır ve kaydıran tuşlar içeriği
 * kaydırır: ok tuşları, Page Up ve Page Down, boşluk, Home ve End.
 */
@DemoExample(DemoComponent.Popover, "Uzun içerik")
@Composable
internal fun PopoverLongContent() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    PantrixPopover(
        visible = open,
        onDismissRequest = {
            open = false
            report("Sürüm notları kapatıldı")
        },
        anchor = {
            PantrixButton(
                text = "Sürüm notları",
                onClick = { open = true },
                variant = ButtonVariant.Outline,
                tagKey = "open_notes"
            )
        },
        alignment = PopoverAlignment.Start,
        title = "Sürüm notları",
        tagKey = "notes"
    ) {
        (1..30).forEach { number -> PantrixText(text = "$number. değişiklik: küçük bir düzeltme.") }
    }
}

/**
 * `style` yalnızca bu popover'ın geometrisini değiştirir: `PopoverStyle`'ın verilen alanları değişir, gerisi temanın
 * stilinden gelir. Burada popover en çok 220dp genişliğindedir ve metin o genişlikte satır atlar; köşeleri temanın
 * büyük köşesidir (`ShapeRole.Large`) ve çapasından 16dp uzakta durur.
 *
 * Çapaya uzaklık (`gap`) temanın yoğunluğuyla ölçeklenir; en çok genişlik ve köşeler ölçeklenmez.
 */
@DemoExample(DemoComponent.Popover, "Kendi stili")
@Composable
internal fun PopoverOwnStyle() {
    var open by rememberSaveable { mutableStateOf(false) }
    PantrixPopover(
        visible = open,
        onDismissRequest = { open = false },
        anchor = {
            PantrixButton(
                text = "Kısayollar",
                onClick = { open = true },
                variant = ButtonVariant.Outline,
                tagKey = "open_shortcuts"
            )
        },
        alignment = PopoverAlignment.Start,
        title = "Kısayollar",
        style = PopoverStyle(shape = ShapeRole.Large, maxWidth = 220.dp, gap = 16.dp),
        tagKey = "shortcuts"
    ) {
        PantrixText(text = "Takılı bir klavyede Ctrl+F arar, F5 yeniler. Del seçili dosyayı siler; geri almak için Ctrl+Z.")
    }
}

/**
 * Yan yana birkaç popover açan bir süzgeç satırı: `passesPresses = true` ile dışarı basış popover'ı kapatır ve bastığı
 * şeye de ulaşır. "Tarih" açıkken "Durum"a bas: tek basışta birinden ötekine geçer. Verilmezse ilk basış yalnızca
 * kapatır, ikincisi açar.
 */
@DemoExample(DemoComponent.Popover, "Yan yana popover'lar")
@Composable
internal fun PopoverSideBySide() {
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    val filters = listOf("Tarih" to "Son yedi gün", "Durum" to "Açık olanlar", "Ekip" to "Ödeme")
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        filters.forEachIndexed { index, (name, value) ->
            PantrixPopover(
                visible = open == name,
                onDismissRequest = { if (open == name) open = null },
                anchor = {
                    PantrixButton(
                        text = name,
                        onClick = { open = name },
                        variant = ButtonVariant.Outline,
                        tagKey = "filter_$index"
                    )
                },
                passesPresses = true,
                tagKey = "filter_$index"
            ) {
                PantrixText("$name: $value")
            }
        }
    }
}

/**
 * `colors` popover'a temanın değil, verilen renkleri verir: burada temanın hiçbir rolünde olmayan, uygulamanın kendi
 * moru. `PopoverColors`'ın yalnızca verilen alanları değişir, gerisi temanın kalır.
 *
 * `content` içindekilerin rengidir: rengi olmayan metin ve ikon onunla yazılır, aralarındaki çizgi onun bir payıdır,
 * başlık da başka bir renk verilmedikçe odur. Dolgu temanın bir rolünün rengiyse, `PantrixTheme.colors.info.container`
 * gibi, hepsi kendiliğinden o rolün eş rengini alır.
 */
@DemoExample(DemoComponent.Popover, "Kendi renkleri")
@Composable
internal fun PopoverOwnColors() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    val own = ownColors()
    PantrixPopover(
        visible = open,
        onDismissRequest = {
            open = false
            report("Pro popover'ı kapatıldı")
        },
        anchor = {
            PantrixButton(
                text = "Pro nedir?",
                onClick = { open = true },
                variant = ButtonVariant.Outline,
                tagKey = "open_pro"
            )
        },
        alignment = PopoverAlignment.Start,
        title = "Pro",
        colors = PopoverColors(container = own.container, border = own.color, content = own.onContainer),
        tagKey = "pro"
    ) {
        PantrixText(text = "Sınırsız proje, paylaşılan klasörler ve öncelikli destek.")
    }
}

/**
 * Sayfanın tersi renkte bir bölüm ve içinden açılan bir popover. Bölüm ikinci bir temadır
 * (`PantrixTheme(darkTheme = …)`): açık sayfada koyu, koyu sayfada açık. Popover o temanın içinde çağrıldığı için onun
 * renklerindedir: katmanı pencerenin kökünde kurulsa da çağrıldığı yerin temasını taşır.
 */
@DemoExample(DemoComponent.Popover, "Başka temadaki bir bölümde")
@Composable
internal fun PopoverInTheOtherTheme() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    val pageIsDark = PantrixTheme.colors.background.luminance() < 0.5f
    PantrixTheme(darkTheme = !pageIsDark) {
        PantrixSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(PantrixTheme.spacing.md)) {
                PantrixPopover(
                    visible = open,
                    onDismissRequest = {
                        open = false
                        report("Bölümün popover'ı kapatıldı")
                    },
                    anchor = {
                        PantrixButton(text = "Bu bölümden aç", onClick = { open = true }, tagKey = "open_in_part")
                    },
                    alignment = PopoverAlignment.Start,
                    title = "Bu bölüm",
                    tagKey = "in_part"
                ) {
                    PantrixText(text = "Bölümün temasında açıldı.")
                }
            }
        }
    }
}

/**
 * `presentation = OverlayPresentation.Adaptive`: dar bir pencerede popover alttan bir sheet olur, başlığı sheet'in
 * başlığı, içeriği altında; daha geniş pencerede düğmenin yanında bir popover. Karttaki pencere seçicisinden "Dar" ile
 * "Geniş" arasında geç. Popover'ın varsayılanı her pencerede `Popover`'dır: bir bilgi kutusu çoğu zaman yanında
 * kalmalıdır.
 */
@DemoExample(DemoComponent.Popover, "Dar pencerede sheet", windowed = true)
@Composable
internal fun PopoverAdaptive() {
    var open by rememberSaveable { mutableStateOf(false) }
    // Kartın penceresi örnek kadar uzundur: dar bir pencerede açılan sheet'e yer kalsın diye örnek uzun tutulur.
    Column(Modifier.fillMaxWidth().height(280.dp)) {
        PantrixPopover(
            visible = open,
            onDismissRequest = { open = false },
            anchor = { PantrixButton(text = "Teslimat", onClick = { open = true }, tagKey = "open_adaptive_popover") },
            title = "Teslimat",
            presentation = OverlayPresentation.Adaptive,
            tagKey = "adaptive_popover"
        ) {
            PantrixText("Salı günü dokuz ile on iki arasında gelir; kurye on dakika önce arar.")
            PantrixButton(text = "Kargoyu izle", onClick = { open = false }, tagKey = "adaptive_track")
        }
    }
}

/** Yön seçeneklerinin etiketleri: Baş ve Son, yazı yönüne göre sol ya da sağdır. */
private val SIDES = listOf(
    SegmentOption(value = PopoverSide.Top, label = "Üst", tagKey = "top"),
    SegmentOption(value = PopoverSide.Bottom, label = "Alt", tagKey = "bottom"),
    SegmentOption(value = PopoverSide.Start, label = "Baş", tagKey = "start"),
    SegmentOption(value = PopoverSide.End, label = "Son", tagKey = "end")
)

private val ALIGNMENTS = listOf(
    SegmentOption(value = PopoverAlignment.Start, label = "Baş", tagKey = "start"),
    SegmentOption(value = PopoverAlignment.Center, label = "Orta", tagKey = "center"),
    SegmentOption(value = PopoverAlignment.End, label = "Son", tagKey = "end")
)

/**
 * Popover'ın kendi iç boşluğu ve gölgesi (`PopoverStyle.padding`, `shadow`): burada kenarın içinde 12dp ve temanın
 * gölge ölçeğinin büyük adımı, bir konsolun menüleri ve dialog'ları gibi. İçinde kendi listesi olan bir seçici daha
 * az boşluk ister.
 */
@DemoExample(DemoComponent.Popover, "Kendi boşluğu ve gölgesi")
@Composable
internal fun PopoverOwnRoom() {
    var open by rememberSaveable { mutableStateOf(false) }
    PantrixPopover(
        visible = open,
        onDismissRequest = { open = false },
        anchor = { PantrixButton(text = "Projeler", onClick = { open = true }, tagKey = "open_room_popover") },
        title = "Projeler",
        style = PopoverStyle(padding = 12.dp, shadow = ShadowRole.Large),
        tagKey = "room_popover"
    ) {
        PantrixText("Pantrix Shop")
        PantrixText("Pantrix Console")
    }
}

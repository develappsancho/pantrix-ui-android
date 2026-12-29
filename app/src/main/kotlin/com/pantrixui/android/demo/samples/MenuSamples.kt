package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.divider.PantrixDivider
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.common.OverlayPresentation
import com.pantrixui.android.components.overlay.dialog.PantrixDialog
import com.pantrixui.android.components.overlay.menu.MenuColors
import com.pantrixui.android.components.overlay.menu.MenuStyle
import com.pantrixui.android.components.overlay.menu.PantrixMenu
import com.pantrixui.android.components.overlay.menu.PantrixMenuItem
import com.pantrixui.android.components.overlay.popover.PopoverAlignment
import com.pantrixui.android.components.overlay.popover.PopoverSide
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
 * Bir öğenin eylemlerini o öğenin yanında açılan bir panelde listeler: bir "daha fazla" düğmesinin açtığı liste, bir
 * satırın eylemleri. Scrim yoktur, sayfa çevresinde görünmeye devam eder; panel çapasının (`anchor`) yanında durur
 * ve içerik kaydıkça onunla birlikte yer değiştirir.
 *
 * Menü kendini kapatmaz. Bir satırı seçmek, dışına basmak, geri hareketi, Escape ve çapanın kaydırılıp görünmez olması
 * `onDismissRequest`'i çağırır; kapatan, `visible`'ı false yapan çağırandır. Seçilen satırın `onClick`'i menüden
 * kapanması istendikten sonra çağrılır: satır yalnızca ne yaptığını söyler, menüyü kapatmayı düşünmez. Dışarıya ilk
 * basış yalnızca kapatır: altındaki şeye basılmış olmaz.
 *
 * - **Satırlar.** `PantrixMenuItem` bir etiket, önünde bir simge (`icon`), sonunda bir kısayol (`shortcut`) ve altında
 *   ikinci, daha küçük bir satır (`supportingText`, yazısı `supportingTextStyle`) alır. Grupların arasına bir
 *   `PantrixDivider` konur.
 * - **Silen ve seçilemeyen satır.** `destructive` etiketi ve simgeyi menünün silme renginde çizer: verilmezse temanın
 *   `danger` rengi. `enabled = false` satırı soluk çizer: basılmaz ve odak almaz.
 * - **Yön ve hiza.** `side` panelin çapanın hangi yanında açılacağını, `alignment` o yan boyunca nasıl hizalanacağını
 *   söyler: söylenmezse altta, çapanın başından sarkar. İstenen yanda yer yoksa karşı yana geçer.
 * - **Pencerenin içinde.** Panel pencerenin kenarlarına, sistem çubuklarına ve klavyeye stilin `margin`'inden fazla
 *   yaklaşmaz: kenardaki bir çapada içeri kayar.
 * - **Genişlik ve yükseklik.** Panel en uzun satırı kadar geniştir, stilin en dar ve en geniş genişliği arasında; daha
 *   uzun bir etiket tek satırda kesilir. En çok yüksekliğe sığmayan satırlar panelin içinde kayar.
 * - **Klavye.** Takılı bir klavyeyle açılınca odak ilk satırdadır. Ok tuşları satırlar arasında gezer ve sondan başa
 *   döner, Home ve End ilk ve son satıra gider, Tab da satırları gezer; Enter ve boşluk satırı seçer, Escape kapatır.
 *   Kapanınca odak menüyü açan kontrole döner. Menü açıkken altındaki sayfa odak göstermez.
 * - **Dokunma.** Dokunarak açılınca hiçbir satır odak göstermez; ilk ok tuşu, Home ya da End klavyeyi devreye sokar.
 * - **Renkler ve stil.** `colors` (`MenuColors`) panelin ve satırların rengini, `style` (`MenuStyle`) köşeleri,
 *   genişlikleri, en çok yüksekliği ve satırın ölçülerini verir. Yalnızca verilen alanlar değişir, gerisi temanın
 *   kalır.
 * - **Ölçüler.** Panel Material 3'ün menüsüdür: 112 ile 280dp arası genişlikte, en çok 320dp yükseklikte; satırları
 *   48dp, simgeleri 24dp'dir.
 * - **Ekran okuyucu.** Simge okunmaz, satırı etiketi söyler. Kısayol gösterilir ve okunur, ama bağlanmaz: tuşları
 *   bağlamak uygulamanın işidir.
 * - **Seçili satır.** Her biri tek bir şey seçen satırlar arasında, bir dil ya da bir sıra, geçerli olan
 *   `selected`'dır: sonunda etiketin renginde bir işaret durur ve TalkBack'e seçili olduğu söylenir.
 * - **Başlık.** `title` satırların üstünde soluk bir satırdır, dar pencerede sheet'in başlığı. `titleTrailing` o
 *   satırın sonuna başlığın yazısında ve renginde bir parça koyar: bir sayı.
 * - **Dar pencerede sheet.** `presentation` varsayılanı `OverlayPresentation.Adaptive`: dar (`Compact`) bir pencerede
 *   menü alttan bir sheet'tir, daha geniş pencerede çapanın yanında bir panel. Sheet'te satırlar sheet kadar geniş ve
 *   dokunma hedefi kadar yüksektir, `title` sheet'in başlığıdır, aşağı sürüklemek kapatır; kısayollar yazılmaz.
 *   `Popover` ve `Sheet` her pencerede birini seçer. Menü açılırken seçilir, kapanana kadar değişmez.
 */
@DemoPage(
    DemoComponent.Menu,
    api = [
        "PantrixMenu",
        "PantrixMenuItem",
        "PopoverSide",
        "PopoverAlignment",
        "MenuStyle",
        "MenuColors",
        "OverlayPresentation"
    ]
)
internal object MenuDemo

/**
 * En yalın hâli: bir dosyanın "daha fazla" düğmesi menüyü açar. Menünün açık olup olmadığı ekranın durumudur
 * (`visible`). Menü kendini kapatmaz: kapanmak istediğinde `onDismissRequest`'i çağırır, `visible`'ı false yapan bu
 * koddur. Silen satır bir `PantrixDivider`'ın altındadır ve `destructive` ile temanın `danger` rengindedir.
 *
 * Bir satırı seç: menüden önce kapanması istenir, sonra satırın `onClick`'i çağrılır; kartın "Son olay" satırı en son
 * olanı söyler. Dışına basmak, geri hareketi ve Escape yalnızca kapatır. Klavyeyle açılınca odak ilk satırdadır;
 * kapanınca düğmeye döner.
 *
 * `tagKey` verilen menünün satırları otomasyon için onun içinde adlandırılır: buradaki "Sil" satırının test etiketi
 * `Menu_row_actions.MenuItem_delete`'tir ve başka bir menünün "Sil" satırıyla karışmaz.
 */
@DemoExample(DemoComponent.Menu, "Satır eylemleri")
@Composable
internal fun MenuRowActions() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        PantrixText(text = "Rapor.pdf")
        PantrixMenu(
            visible = open,
            onDismissRequest = {
                open = false
                report("Dosya eylemleri kapatıldı")
            },
            anchor = {
                PantrixIconButton(
                    imageVector = PantrixIcons.MoreHorizontal,
                    contentDescription = "Rapor.pdf için eylemler",
                    onClick = { open = true },
                    tagKey = "open_row_actions"
                )
            },
            tagKey = "row_actions"
        ) {
            PantrixMenuItem(
                text = "Yeniden adlandır",
                onClick = { report("Yeniden adlandır seçildi") },
                tagKey = "rename"
            )
            PantrixMenuItem(text = "Çoğalt", onClick = { report("Çoğalt seçildi") }, tagKey = "duplicate")
            PantrixDivider()
            PantrixMenuItem(text = "Sil", onClick = { report("Sil seçildi") }, destructive = true, tagKey = "delete")
        }
    }
}

/**
 * `icon` etiketin önünde bir simge çizer: etiketin renginde ve stilin simge boyutunda. Simge etiketin söylediğinin
 * resmidir; ekran okuyucu yalnızca etiketi okur. `shortcut` aynı işi yapan tuşları satırın sonunda gösterir: takılı
 * bir klavyede basılacak tuşlar. Kısayol yalnızca gösterilir ve okunur: tuşları bağlamak uygulamanın işidir.
 *
 * `enabled = false` satırı soluk çizer: "Klasöre taşı" basılmaz ve klavyede atlanır. `destructive` etiketi de simgeyi
 * de silme renginde çizer.
 *
 * `presentation = OverlayPresentation.Popover`: kısayollar yalnızca panelde yazılır, bir telefonda da görünsünler diye
 * menü paneldir.
 */
@DemoExample(DemoComponent.Menu, "Simge ve kısayol")
@Composable
internal fun MenuIconsAndShortcuts() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    PantrixMenu(
        visible = open,
        onDismissRequest = {
            open = false
            report("Dosya menüsü kapatıldı")
        },
        anchor = {
            PantrixButton(
                text = "Dosya",
                onClick = { open = true },
                variant = ButtonVariant.Outline,
                tagKey = "open_file"
            )
        },
        presentation = OverlayPresentation.Popover,
        tagKey = "file"
    ) {
        PantrixMenuItem(
            text = "Ara",
            onClick = { report("Ara seçildi") },
            icon = PantrixIcons.Search,
            shortcut = "Ctrl+F",
            tagKey = "search"
        )
        PantrixMenuItem(
            text = "Yenile",
            onClick = { report("Yenile seçildi") },
            icon = PantrixIcons.Refresh,
            shortcut = "F5",
            tagKey = "refresh"
        )
        PantrixMenuItem(
            text = "Klasöre taşı",
            onClick = { report("Klasöre taşı seçildi") },
            icon = PantrixIcons.Folder,
            enabled = false,
            tagKey = "move"
        )
        PantrixDivider()
        PantrixMenuItem(
            text = "Sil",
            onClick = { report("Sil seçildi") },
            icon = PantrixIcons.Close,
            shortcut = "Del",
            destructive = true,
            tagKey = "delete"
        )
    }
}

/**
 * Her satırı tek bir şey seçen bir menü: listenin sırası. Geçerli olan `selected`'dır: sonunda etiketin renginde bir
 * işaret durur, TalkBack'e seçili olduğu söylenir. Başka bir sıra seç: işaret onun satırına geçer, düğme de yeni
 * sırayı yazar.
 */
@DemoExample(DemoComponent.Menu, "Seçili satır")
@Composable
internal fun MenuSelectedRow() {
    var open by rememberSaveable { mutableStateOf(false) }
    var order by rememberSaveable { mutableStateOf("newest") }
    val orders = listOf("newest" to "En yeni önce", "oldest" to "En eski önce", "name" to "Ada göre")
    PantrixMenu(
        visible = open,
        onDismissRequest = { open = false },
        anchor = {
            PantrixButton(
                text = "Sırala: ${orders.first { it.first == order }.second}",
                onClick = { open = true },
                variant = ButtonVariant.Outline,
                tagKey = "open_order"
            )
        },
        tagKey = "order"
    ) {
        orders.forEach { (key, label) ->
            PantrixMenuItem(text = label, onClick = { order = key }, selected = order == key, tagKey = key)
        }
    }
}

/**
 * `supportingText` etiketin altına ikinci, daha küçük bir satır koyar: seçimin neye götürdüğü. Burada her dilin altında
 * sitenin o dildeki adresi, kod yazısıyla (`supportingTextStyle`); rengi satırınkidir. Satır onu taşıyacak kadar uzar;
 * ekran okuyucu ikinci satırı etiketten sonra duyar. İkinci satır en çok iki satırdır, ötesi kesilir.
 */
@DemoExample(DemoComponent.Menu, "İkinci satır", uses = ["LANGUAGES"])
@Composable
internal fun MenuSupportingText() {
    var open by rememberSaveable { mutableStateOf(false) }
    var chosen by rememberSaveable { mutableIntStateOf(0) }
    PantrixMenu(
        visible = open,
        onDismissRequest = { open = false },
        anchor = {
            PantrixButton(
                text = "Dil: ${LANGUAGES[chosen].first}",
                onClick = { open = true },
                variant = ButtonVariant.Outline,
                tagKey = "open_language"
            )
        },
        tagKey = "language"
    ) {
        LANGUAGES.forEachIndexed { index, (name, address) ->
            PantrixMenuItem(
                text = name,
                onClick = { chosen = index },
                selected = index == chosen,
                supportingText = address,
                supportingTextStyle = PantrixTheme.typography.code,
                tagKey = "language_$index"
            )
        }
    }
}

/**
 * `title` menünün en üstünde, satırlardan önce, ne seçildiğini söyleyen soluk bir satırdır; dar bir pencerede menü bir
 * sheet olduğunda sheet'in başlığıdır, ekran okuyucu da menüyü bu adla duyurur. `trailingText` satırın sonunda kısa
 * bir metindir: burada her biçimde kaç belgenin olduğu, kod yazısıyla (`trailingTextStyle`). Kısayoldan farklı
 * olarak sheet'te de yazılır.
 *
 * `titleTrailing` başlığın satırının sonuna uygulamanın kendi parçasını koyar, başlığın yazısında ve renginde: burada
 * kaç biçim olduğu. Sheet'te de başlığın sonundadır ve ekran okuyucu onu başlıktan sonra okur.
 */
@DemoExample(DemoComponent.Menu, "Başlık ve satırın sonunda bir sayı")
@Composable
internal fun MenuTitleAndTrailingText() {
    var open by rememberSaveable { mutableStateOf(false) }
    var format by rememberSaveable { mutableStateOf("JSON") }
    PantrixMenu(
        visible = open,
        onDismissRequest = { open = false },
        anchor = {
            PantrixButton(
                text = "Biçim: $format",
                onClick = { open = true },
                variant = ButtonVariant.Outline,
                tagKey = "open_format"
            )
        },
        title = "Belgenin biçimi",
        titleTrailing = { PantrixText(text = "3 biçim") },
        tagKey = "format"
    ) {
        listOf("JSON" to 12, "CSV" to 3, "YAML" to 0).forEach { (name, count) ->
            PantrixMenuItem(
                text = name,
                onClick = { format = name },
                selected = name == format,
                trailingText = count.toString(),
                trailingTextStyle = PantrixTheme.typography.code,
                tagKey = name.lowercase()
            )
        }
    }
}

/**
 * `side` panelin çapanın hangi yanında açılacağını, `alignment` o yan boyunca nasıl hizalanacağını söyler. Söylenmezse
 * menü altta, çapanın başından sarkar: `PopoverSide.Bottom` ve `PopoverAlignment.Start`. İki enum Popover'ındır; menü
 * onları paylaşır.
 *
 * Baş ve Son yazı yönüne göre değişir: soldan sağa bir düzende Baş soldur. Panel çapanın yanındayken (Baş ya da Son)
 * hiza dikeydir: Baş üst kenarları, Son alt kenarları buluşturur.
 *
 * İstenen yanda yer yoksa menü karşı yana geçer: Üst'ü seç ve düğme pencerenin üst kenarına yakınken aç. İki yanda da
 * yer yoksa menü istenen yanda kalır ve pencerenin içine, çapanın üstüne kayar.
 *
 * `presentation = OverlayPresentation.Popover`: menü dar bir pencerede de bir paneldir, sheet değil; yönü ve hizası
 * telefonda da görünür.
 */
@DemoExample(DemoComponent.Menu, "Yön ve hiza", uses = ["SIDES", "ALIGNMENTS"])
@Composable
internal fun MenuSideAndAlignment() {
    var open by rememberSaveable { mutableStateOf(false) }
    var side by rememberSaveable { mutableStateOf(PopoverSide.Bottom) }
    var alignment by rememberSaveable { mutableStateOf(PopoverAlignment.Start) }
    val report = LocalExampleEvents.current
    PantrixSegmentButton(options = SIDES, selected = side, onSelect = { side = it }, tagKey = "menu_side")
    PantrixSegmentButton(
        options = ALIGNMENTS,
        selected = alignment,
        onSelect = { alignment = it },
        tagKey = "menu_alignment"
    )
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        PantrixMenu(
            visible = open,
            onDismissRequest = {
                open = false
                report("Menü kapatıldı")
            },
            anchor = {
                PantrixButton(
                    text = "Aç",
                    onClick = { open = true },
                    variant = ButtonVariant.Outline,
                    tagKey = "open_placed_menu"
                )
            },
            side = side,
            alignment = alignment,
            presentation = OverlayPresentation.Popover,
            tagKey = "placed_menu"
        ) {
            PantrixMenuItem(text = "side = ${side.name}", onClick = { report("Yön satırı seçildi") }, tagKey = "side")
            PantrixMenuItem(
                text = "alignment = ${alignment.name}",
                onClick = { report("Hiza satırı seçildi") },
                tagKey = "alignment"
            )
        }
    }
}

/**
 * Pencerenin bitiş kenarına yakın bir "daha fazla" düğmesi. Menü çapasının başından sarkar; düğme kenara yakınken
 * panel pencereden taşardı. Taşmaz: kenardan stilin `margin`'i kadar içeride kalacak şekilde kayar. Dar bir pencerede
 * menü bir sheet olurdu; `presentation = OverlayPresentation.Popover` onu her pencerede panel tutar.
 *
 * Menü yerini gerçek pencereye göre seçer, bir kartın pencere seçicisinin örneğine verdiği pencereye göre değil; bu
 * kartta o seçici bu yüzden yoktur. Dik tutulan bir telefonda kartın yanında panele yer kalmaz ve panel kenardan içeri
 * kayar; bir tablette yer kalır, orada panel kaymaz, düğmenin başından sarkar.
 */
@DemoExample(DemoComponent.Menu, "Kenarda")
@Composable
internal fun MenuAtTheEdge() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        PantrixMenu(
            visible = open,
            onDismissRequest = {
                open = false
                report("Kenardaki menü kapatıldı")
            },
            anchor = {
                PantrixIconButton(
                    imageVector = PantrixIcons.MoreHorizontal,
                    contentDescription = "Klasör eylemleri",
                    onClick = { open = true },
                    tagKey = "open_edge"
                )
            },
            presentation = OverlayPresentation.Popover,
            tagKey = "edge"
        ) {
            PantrixMenuItem(
                text = "Klasörü paylaş",
                onClick = { report("Klasörü paylaş seçildi") },
                icon = PantrixIcons.Person,
                tagKey = "share"
            )
            PantrixMenuItem(
                text = "Sık kullanılanlara ekle",
                onClick = { report("Sık kullanılanlara ekle seçildi") },
                icon = PantrixIcons.Star,
                tagKey = "favourite"
            )
        }
    }
}

/**
 * Otuz satır stilin en çok yüksekliğine (`MenuStyle.maxHeight`) sığmaz: panel o yükseklikte kalır, satırlar içinde
 * kayar. Klavyede End son satıra, Home ilk satıra gider; odaklanan satır görünen yere gelir.
 *
 * `presentation = OverlayPresentation.Popover`: dar bir pencerede de panel. Bir sheet'te satırlar sheet'in içinde
 * kayar, sheet en çok pencere kadar yüksektir.
 */
@DemoExample(DemoComponent.Menu, "Uzun liste")
@Composable
internal fun MenuManyRows() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    PantrixMenu(
        visible = open,
        onDismissRequest = {
            open = false
            report("Sürüm menüsü kapatıldı")
        },
        anchor = {
            PantrixButton(
                text = "Sürüm seç",
                onClick = { open = true },
                variant = ButtonVariant.Outline,
                tagKey = "open_versions"
            )
        },
        presentation = OverlayPresentation.Popover,
        tagKey = "versions"
    ) {
        (30 downTo 1).forEach { number ->
            PantrixMenuItem(
                text = "Sürüm $number.0",
                onClick = { report("Sürüm $number.0 seçildi") },
                tagKey = "version_$number"
            )
        }
    }
}

/**
 * Panel en uzun satırı kadar geniştir, stilin en dar ve en geniş genişliği arasında (`MenuStyle.minWidth` ve
 * `maxWidth`). "Kısa" menüsünün etiketleri en dar genişlikten kısadır: panel o genişlikte kalır. "Uzun" menüsünün ilk
 * etiketi en geniş panele sığmaz: tek satırda kesilir.
 *
 * `presentation = OverlayPresentation.Popover`: bir sheet pencere kadar geniştir; panelin genişliği dar bir pencerede
 * de görünsün diye iki menü de paneldir.
 */
@DemoExample(DemoComponent.Menu, "Genişlik")
@Composable
internal fun MenuWidths() {
    var narrow by rememberSaveable { mutableStateOf(false) }
    var wide by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixMenu(
            visible = narrow,
            onDismissRequest = {
                narrow = false
                report("Kısa menüsü kapatıldı")
            },
            anchor = {
                PantrixButton(
                    text = "Kısa",
                    onClick = { narrow = true },
                    variant = ButtonVariant.Outline,
                    tagKey = "open_narrow"
                )
            },
            presentation = OverlayPresentation.Popover,
            tagKey = "narrow"
        ) {
            PantrixMenuItem(text = "Aç", onClick = { report("Aç seçildi") }, tagKey = "open")
            PantrixMenuItem(text = "Sil", onClick = { report("Sil seçildi") }, tagKey = "delete")
        }
        PantrixMenu(
            visible = wide,
            onDismissRequest = {
                wide = false
                report("Uzun menüsü kapatıldı")
            },
            anchor = {
                PantrixButton(
                    text = "Uzun",
                    onClick = { wide = true },
                    variant = ButtonVariant.Outline,
                    tagKey = "open_wide"
                )
            },
            presentation = OverlayPresentation.Popover,
            tagKey = "wide"
        ) {
            PantrixMenuItem(
                text = "Rapor.pdf dosyasını paylaşılan klasördeki herkesle birlikte düzenlemeye aç",
                onClick = { report("Uzun satır seçildi") },
                tagKey = "long"
            )
            PantrixMenuItem(text = "Kopyala", onClick = { report("Kopyala seçildi") }, tagKey = "copy")
        }
    }
}

/**
 * `style` yalnızca bu menünün geometrisini değiştirir: `MenuStyle`'ın verilen alanları değişir, gerisi temanın
 * stilinden gelir. Burada panelin köşeleri temanın büyük köşesidir (`ShapeRole.Large`), panel en az 240dp
 * genişliğindedir, satırları 56dp yüksekliğinde ve simgeleri 28dp'dir.
 *
 * Menüye verilen stil satırlarını da çizer; `PantrixMenuItem` ayrıca stil almaz. Verilen genişlik ve yükseklik temanın
 * yoğunluğuyla ölçeklenir; köşeler ve simgenin boyutu ölçeklenmez.
 *
 * `presentation = OverlayPresentation.Popover`: bir sheet'in köşeleri ve genişliği sheet'indir, panelin stili orada
 * yalnızca satırları çizer; stil dar bir pencerede de görünsün diye menü paneldir.
 */
@DemoExample(DemoComponent.Menu, "Kendi stili")
@Composable
internal fun MenuOwnStyle() {
    var open by rememberSaveable { mutableStateOf(false) }
    PantrixMenu(
        visible = open,
        onDismissRequest = { open = false },
        anchor = {
            PantrixButton(
                text = "Hesap",
                onClick = { open = true },
                variant = ButtonVariant.Outline,
                tagKey = "open_account"
            )
        },
        style = MenuStyle(
            shape = ShapeRole.Large,
            minWidth = 240.dp,
            itemHeight = 56.dp,
            iconSize = IconSizeSpec.Fixed(28.dp)
        ),
        presentation = OverlayPresentation.Popover,
        tagKey = "account"
    ) {
        PantrixMenuItem(text = "Profil", onClick = {}, icon = PantrixIcons.Person, tagKey = "profile")
        PantrixMenuItem(text = "Gelen kutusu", onClick = {}, icon = PantrixIcons.Inbox, tagKey = "inbox")
        PantrixMenuItem(text = "Sık kullanılanlar", onClick = {}, icon = PantrixIcons.Star, tagKey = "favourites")
    }
}

/**
 * `colors` menüye temanın değil, verilen renkleri verir: burada temanın hiçbir rolünde olmayan, uygulamanın kendi moru.
 * `MenuColors`'ın yalnızca verilen alanları değişir, gerisi temanın kalır. Silen satır da (`destructive`) bu dolguda
 * okunan bir renk alır: temanın `danger`'ı yalnızca temanın kendi zeminlerinde okunur.
 *
 * Temanın ikinci ve soluk yazı renkleri yalnızca temanın kendi zeminleri içindir. Bu dolguda kısayol satırın renginde,
 * seçilemeyen satır o rengin bir payında çizilir. Grupların arasındaki çizgiye renk verilmez: dolgunun üstünde o da
 * satırın renginin bir payıdır.
 *
 * Rolü olmayan bir dolguda `content` de verilir: o dolgunun üstünde neyin okunduğunu tema bilmez. Dolgu temanın bir
 * rolünün rengiyse, `PantrixTheme.colors.primary.container` gibi, satırlar kendiliğinden o rolün eş rengini alır.
 */
@DemoExample(DemoComponent.Menu, "Kendi renkleri")
@Composable
internal fun MenuOwnColors() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    val own = ownColors()
    PantrixMenu(
        visible = open,
        onDismissRequest = {
            open = false
            report("Pro menüsü kapatıldı")
        },
        anchor = {
            PantrixButton(
                text = "Pro",
                onClick = { open = true },
                variant = ButtonVariant.Outline,
                tagKey = "open_pro_menu"
            )
        },
        colors = MenuColors(
            container = own.container,
            content = own.onContainer,
            destructive = PantrixTheme.colors.danger.onContainer,
            border = own.color
        ),
        presentation = OverlayPresentation.Popover,
        tagKey = "pro_menu"
    ) {
        PantrixMenuItem(
            text = "Planı yükselt",
            onClick = { report("Planı yükselt seçildi") },
            icon = PantrixIcons.Star,
            shortcut = "Ctrl+U",
            tagKey = "upgrade"
        )
        PantrixMenuItem(
            text = "Faturalar",
            onClick = { report("Faturalar seçildi") },
            icon = PantrixIcons.Folder,
            enabled = false,
            tagKey = "invoices"
        )
        PantrixDivider()
        PantrixMenuItem(
            text = "Aboneliği bitir",
            onClick = { report("Aboneliği bitir seçildi") },
            icon = PantrixIcons.Close,
            destructive = true,
            tagKey = "cancel_plan"
        )
    }
}

/**
 * Sayfanın tersi renkte bir bölüm ve içinden açılan bir menü. Bölüm ikinci bir temadır
 * (`PantrixTheme(darkTheme = …)`): açık sayfada koyu, koyu sayfada açık. Menü o temanın içinde çağrıldığı için onun
 * renklerindedir: paneli pencerenin kökündeki kendi katmanında kurulsa da çağrıldığı yerin temasını taşır.
 */
@DemoExample(DemoComponent.Menu, "Başka temadaki bir bölümde")
@Composable
internal fun MenuInTheOtherTheme() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    val pageIsDark = PantrixTheme.colors.background.luminance() < 0.5f
    PantrixTheme(darkTheme = !pageIsDark) {
        PantrixSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(PantrixTheme.spacing.md)) {
                PantrixMenu(
                    visible = open,
                    onDismissRequest = {
                        open = false
                        report("Bölümün menüsü kapatıldı")
                    },
                    anchor = {
                        PantrixButton(
                            text = "Bu bölümden aç",
                            onClick = { open = true },
                            tagKey = "open_menu_in_part"
                        )
                    },
                    tagKey = "menu_in_part"
                ) {
                    PantrixMenuItem(
                        text = "Bölümü yenile",
                        onClick = { report("Bölümü yenile seçildi") },
                        icon = PantrixIcons.Refresh,
                        tagKey = "refresh_part"
                    )
                    PantrixMenuItem(
                        text = "Bölümü kaldır",
                        onClick = { report("Bölümü kaldır seçildi") },
                        icon = PantrixIcons.Close,
                        destructive = true,
                        tagKey = "remove_part"
                    )
                }
            }
        }
    }
}

/**
 * Bir dialog'un içinden açılan menü. Menü dialog'un üstünde, kendi katmanındadır: geri hareketi ve Escape önce menüyü
 * kapatır, dialog'u bir sonraki kapatır. Menünün dışına, dialog'un içine basmak da yalnızca menüyü kapatır.
 */
@DemoExample(DemoComponent.Menu, "Dialog içinde")
@Composable
internal fun MenuInADialog() {
    var dialog by rememberSaveable { mutableStateOf(false) }
    var menu by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    PantrixButton(
        text = "Dosya ayrıntıları…",
        onClick = { dialog = true },
        variant = ButtonVariant.Outline,
        tagKey = "open_file_dialog"
    )
    PantrixDialog(
        visible = dialog,
        onDismissRequest = {
            dialog = false
            report("Dosya ayrıntıları kapatıldı")
        },
        title = "Rapor.pdf",
        message = "2,4 MB. Dün değiştirildi.",
        actions = {
            PantrixButton(
                text = "Kapat",
                onClick = {
                    dialog = false
                    report("Dosya ayrıntıları kapatıldı")
                },
                variant = ButtonVariant.Text,
                tagKey = "close_file_dialog"
            )
        },
        tagKey = "file_dialog"
    ) {
        PantrixMenu(
            visible = menu,
            onDismissRequest = {
                menu = false
                report("Paylaş menüsü kapatıldı")
            },
            anchor = {
                PantrixButton(
                    text = "Paylaş",
                    onClick = { menu = true },
                    variant = ButtonVariant.Outline,
                    tagKey = "open_share"
                )
            },
            tagKey = "share"
        ) {
            PantrixMenuItem(
                text = "Bağlantıyı kopyala",
                onClick = { report("Bağlantıyı kopyala seçildi") },
                tagKey = "copy_link"
            )
            PantrixMenuItem(
                text = "E-postayla gönder",
                onClick = { report("E-postayla gönder seçildi") },
                tagKey = "send_mail"
            )
        }
    }
}

/**
 * Aynı menü pencerenin genişliğine göre: karttaki pencere seçicisinden "Dar"ı seç, menü alttan bir sheet olarak açılır;
 * "Geniş"te düğmenin yanında bir paneldir. Sheet'te satırlar sheet kadar geniştir, aşağı sürüklemek ya da scrim'e
 * basmak kapatır, "Sil" kırmızı kalır. Kısayollar sheet'te yazılmaz: bir parmağın basacağı tuşları yoktur.
 *
 * Menü açılırken seçilir: açıkken pencere değişse de sheet sheet, panel panel kalır; sonraki açılış yeni pencereye
 * göredir. Varsayılan budur; `presentation = OverlayPresentation.Adaptive` yalnızca görünsün diye yazılı.
 */
@DemoExample(DemoComponent.Menu, "Dar pencerede sheet", windowed = true)
@Composable
internal fun MenuAdaptive() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    // Kartın penceresi örnek kadar uzundur: dar bir pencerede açılan sheet'e yer kalsın diye örnek uzun tutulur.
    Column(Modifier.fillMaxWidth().height(280.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PantrixText(text = "Sunum.pdf")
            PantrixMenu(
                visible = open,
                onDismissRequest = { open = false },
                anchor = {
                    PantrixIconButton(
                        imageVector = PantrixIcons.MoreHorizontal,
                        contentDescription = "Sunum.pdf için eylemler",
                        onClick = { open = true },
                        tagKey = "open_adaptive_menu"
                    )
                },
                presentation = OverlayPresentation.Adaptive,
                tagKey = "adaptive_menu"
            ) {
                PantrixMenuItem(
                    text = "Paylaş",
                    onClick = { report("Paylaş seçildi") },
                    icon = PantrixIcons.Upload,
                    shortcut = "Ctrl+Shift+S",
                    tagKey = "share"
                )
                PantrixMenuItem(
                    text = "Kopyala",
                    onClick = { report("Kopyala seçildi") },
                    icon = PantrixIcons.Copy,
                    shortcut = "Ctrl+C",
                    tagKey = "copy"
                )
                PantrixDivider()
                PantrixMenuItem(
                    text = "Sil",
                    onClick = { report("Sil seçildi") },
                    destructive = true,
                    tagKey = "delete"
                )
            }
        }
    }
}

/** "İkinci satır" örneğinin dilleri: her biri kendi adıyla ve sitenin o dildeki adresiyle. */
private val LANGUAGES = listOf(
    "Türkçe" to "pantrixui.com/tr",
    "English" to "pantrixui.com/en",
    "العربية" to "pantrixui.com/ar"
)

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
 * Menüyü kapatmayan bir satır (`PantrixMenuItem(closes = false)`): "Rolü değiştir" menünün yerinde rolleri açar, bir
 * geri satırıyla. Rol seçilince menü kapanır.
 */
@DemoExample(DemoComponent.Menu, "Menüde kalan bir satır")
@Composable
internal fun MenuStaysOpen() {
    var open by rememberSaveable { mutableStateOf(false) }
    var roles by rememberSaveable { mutableStateOf(false) }
    var role by rememberSaveable { mutableStateOf("Üye") }
    PantrixMenu(
        visible = open,
        onDismissRequest = {
            open = false
            roles = false
        },
        anchor = { PantrixButton(text = "Üye: $role", onClick = { open = true }, tagKey = "open_member") },
        tagKey = "member"
    ) {
        if (roles) {
            PantrixMenuItem(text = "‹ Geri", onClick = { roles = false }, closes = false, tagKey = "back")
            listOf("Yönetici", "Üye", "İzleyici").forEach { name ->
                PantrixMenuItem(
                    text = name,
                    onClick = {
                        role = name
                        roles = false
                    },
                    selected = name == role,
                    tagKey = name
                )
            }
        } else {
            PantrixMenuItem(text = "Rolü değiştir ›", onClick = { roles = true }, closes = false, tagKey = "change_role")
            PantrixMenuItem(text = "Üyelikten çıkar", onClick = {}, destructive = true, tagKey = "remove")
        }
    }
}

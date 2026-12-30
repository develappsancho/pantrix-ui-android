package com.pantrixui.android.demo.samples

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.radiobutton.PantrixRadioGroup
import com.pantrixui.android.components.elements.radiobutton.RadioOption
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.overlay.sheet.PantrixSheet
import com.pantrixui.android.components.overlay.sheet.SheetColors
import com.pantrixui.android.components.overlay.sheet.SheetEdge
import com.pantrixui.android.components.overlay.sheet.SheetStyle
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.shape.ShapeRole

/**
 * O ekrana ait kısa bir iş için uygulamanın üstüne açılan panel: nasıl sıralanacağını seçmek, bir iki alan doldurmak,
 * bir listeden seçmek, basılan şeyin ayrıntılarına bakmak. Alt kenardan açılır ve sürüklenir, ya da son kenardan bir
 * yan sheet olarak açılır. İkisi de modaldır: arkasındaki hiçbir şeye basılamaz, Tab içinden çıkmaz.
 *
 * Sheet kendini kapatmaz. Scrim'e basmak, geri hareketi, Escape, kenarına doğru sürüklemek ve yan sheet'in kapatma
 * düğmesi `onDismissRequest`'i çağırır; kapatan, `visible`'ı false yapan çağıran koddur.
 *
 * - **Alt kenarda.** Varsayılan kenar `SheetEdge.Bottom`'dır: sheet pencere kadar geniştir, stilin `maxWidth`'ine
 *   kadar, ve içeriği kadar yüksektir. Sürüklenir: aşağı sürüklemek kapatır.
 * - **Yan sheet.** `edge = SheetEdge.End` ile sheet son kenarda durur, sağdan sola yazılan dilde solda: pencere boyunca
 *   uzanır, stilin `sideWidth`'i kadar geniştir ve bir kapatma düğmesi vardır. Kenara doğru sürüklemek kapatır.
 *   `SheetEdge.Start` aynı sheet'i baş kenardan açar: dar bir pencerede uygulamanın menüsü.
 * - **Kenardan kenara içerik.** İçerik sheet'in genişliğine yayılır: bir listenin satırları kenarlara uzanır, bir form
 *   kendi yan boşluğunu verir. Sheet'e sığmayan içerik başlığın altında kayar.
 * - **Yarım açık.** `halfOpen` ile içeriği pencerenin yarısından uzun olan sheet önce yarım açılır, üstü pencerenin
 *   ortasında. Yukarı sürüklemek ya da odağın içine girmesi tam açar; yarım açıkken aşağı sürüklemek kapatır.
 * - **Tam ekran.** `fullScreen` ile tam açık sheet, içeriği kısa da olsa pencerenin durum çubuğunun altında kalan
 *   yeri kadar yüksektir. `coverStatusBar` onu durum çubuğunun altına da uzatır.
 * - **Kendi kayan liste.** Uzun bir liste `LazyColumn`'da, `scrollContent = false` ile durur.
 *   `overscrollMovesSheet = false` listenin yalnızca kaymasını sağlar: başına gelen liste sheet'i aşağı çekmez, tutamak
 *   ve başlık yine sürükler.
 * - **Kapatılamayan sheet.** `dismissible = false` ile sürüklemek, scrim, geri hareketi ve Escape bir şey yapmaz; yan
 *   sheet'in kapatma düğmesi, yarım açılmayan sheet'in tutamağı da yoktur. Çıkış içerikteki bir kontroldür.
 * - **Kapanırken ağaçta kalır.** Kapalı bir sheet hiçbir şey kurmaz: ağaçta `visible = false` ile durur ve temanın
 *   hareketiyle çıkar. Açıkken kompozisyondan çıkarılan sheet hareketsiz, bir anda gider.
 * - **Klavye ve ekran okuyucu.** Takılı bir klavyeyle açılınca odak ilk kontrolde başlar; dokunarak açılınca yerinde
 *   kalır. `title` sheet açılınca duyurulur ve içindekilerin başlığıdır. Sürükleyemeyen TalkBack'e, yarım açık sheet'i
 *   tam açan ve geri getiren eylemler sunulur.
 * - **Renk ve stil.** `colors` zemini, başlığı, tutamağı, kapatma ikonunu ve scrim'i değiştirir; `style` uygulamaya
 *   bakan köşeleri, genişlikleri, scrim'e bırakılan payı, gölgeyi ve tutamağı. Köşeler temanın büyük köşesidir, sheet
 *   en çok 640dp, yan sheet 400dp genişliğindedir; tutamak 32dp'ye 4dp.
 */
@DemoPage(
    DemoComponent.Sheet,
    api = ["PantrixSheet", "SheetEdge", "SheetStyle", "SheetColors"]
)
internal object SheetDemo

/**
 * En yalın hâli: bir başlık ve içerik. Bir seçim işin tamamıdır: seçilince sheet kapanır, ayrıca bir "Tamam" düğmesi
 * aranmaz.
 *
 * Sheet kendini kapatmaz: aşağı sürüklemek, scrim'e basmak, geri hareketi ve Escape `onDismissRequest`'i çağırır;
 * hepsinde kapatan `open = false` satırıdır. Kartın "Son olay" satırı en son ne olduğunu söyler.
 */
@DemoExample(DemoComponent.Sheet, "Sıralama", uses = ["SORTS"])
@Composable
internal fun SheetSorting() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    var sort by rememberSaveable { mutableStateOf("name") }
    PantrixButton(
        text = "Sırala: ${SORTS.first { it.value == sort }.label}",
        onClick = { open = true },
        variant = ButtonVariant.Outline,
        tagKey = "open_sort"
    )
    PantrixSheet(
        visible = open,
        onDismissRequest = {
            open = false
            report("Sıralama sheet'i kapatıldı")
        },
        title = "Sırala",
        tagKey = "sort_by"
    ) {
        PantrixRadioGroup(
            options = SORTS,
            selected = sort,
            onSelect = {
                sort = it
                open = false
                report("Sıralama: ${SORTS.first { option -> option.value == it }.label}")
            },
            modifier = Modifier.padding(horizontal = PantrixTheme.spacing.lg),
            tagKey = "sort"
        )
    }
}

/**
 * Bir alan ve bir düğme. İçerik sheet'in kenarlarına kadar uzandığı için formun yan boşluğu kendisindendir:
 * `Modifier.padding(horizontal = …)`. "Kaydet" not boşken kapalıdır.
 *
 * Dokunarak açılınca odak alana geçmez. Alana basınca sheet ekran klavyesinin üstünde kalır.
 */
@DemoExample(DemoComponent.Sheet, "Form")
@Composable
internal fun SheetWithForm() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    val note = rememberTextFieldState()
    PantrixButton(
        text = "Not ekle…",
        onClick = {
            note.clearText()
            open = true
        },
        variant = ButtonVariant.Outline,
        tagKey = "open_note"
    )
    PantrixSheet(
        visible = open,
        onDismissRequest = {
            open = false
            report("Not sheet'i kapatıldı")
        },
        title = "Not ekle",
        tagKey = "note"
    ) {
        Column(
            modifier = Modifier.padding(horizontal = PantrixTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)
        ) {
            PantrixTextField(state = note, modifier = Modifier.fillMaxWidth(), label = "Not", tagKey = "note")
            PantrixButton(
                text = "Kaydet",
                onClick = {
                    open = false
                    report("Not: ${note.text}")
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = note.text.isNotBlank(),
                tagKey = "save_note"
            )
        }
    }
}

/**
 * Sayfadaki bir alanda yazarken açılan sheet. Düğmeye dokunmak odağı almaz: odak yazılan alanda kalır ve sheet
 * kapanınca yine oradadır. Takılı bir klavyeyle düğmeye gidip Enter'a basılırsa odak düğmededir, sheet kapanınca da
 * orada kalır.
 *
 * Sheet açıkken klavyeden yazılan sheet'e gider, alttaki alana değil; alan da o sürede durgun çizilir, imleci yoktur.
 * Ekran klavyesi sheet açılınca kapanır; sheet kapanınca imleç ve klavye alana döner.
 *
 * Önce alana yaz, sonra düğmeye bas: alana yazılan yerinde durur.
 */
@DemoExample(DemoComponent.Sheet, "Klavye açıkken", uses = ["SheetRow"])
@Composable
internal fun SheetOverTheKeyboard() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    val search = rememberTextFieldState()
    PantrixTextField(
        state = search,
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        label = "Ara",
        tagKey = "page_search"
    )
    PantrixButton(
        text = "Süzgeçler…",
        onClick = { open = true },
        variant = ButtonVariant.Outline,
        tagKey = "open_filters"
    )
    PantrixSheet(
        visible = open,
        onDismissRequest = {
            open = false
            report("Süzgeç sheet'i kapatıldı")
        },
        title = "Süzgeçler",
        tagKey = "filters"
    ) {
        FILTERS.forEachIndexed { index, filter ->
            SheetRow(
                text = filter,
                tag = "Row_filter_$index",
                onClick = {
                    open = false
                    report("Süzgeç: $filter")
                }
            )
        }
    }
}

/**
 * Yarım açık başlayan uzun bir liste: başı çoğu zaman yeter. `halfOpen` ile sheet pencerenin ortasına kadar açılır;
 * yukarı sürükleyince, ya da odak içine girince, tam açılır. `fullScreen` tam açık hâlini pencerenin durum çubuğunun
 * altında kalan yeri kadar yüksek yapar.
 *
 * Liste kendi kayar: bir `LazyColumn`'dadır ve `scrollContent = false` sheet'in kendi kaydırma alanını kapatır. Listeye
 * `Modifier.fillMaxWidth()` verilir: yoksa satırlarının yanından sürüklemek onu kaydırmaz.
 * `overscrollMovesSheet = false` ile başına gelen liste sheet'i aşağı çekmez; tutamak ve başlık yine sürükler.
 */
@DemoExample(DemoComponent.Sheet, "Yarım açık liste", uses = ["SheetRow"])
@Composable
internal fun SheetHalfOpenList() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    PantrixButton(
        text = "Ülke seç…",
        onClick = { open = true },
        variant = ButtonVariant.Outline,
        tagKey = "open_countries"
    )
    PantrixSheet(
        visible = open,
        onDismissRequest = {
            open = false
            report("Ülke sheet'i kapatıldı")
        },
        title = "Ülke",
        halfOpen = true,
        fullScreen = true,
        overscrollMovesSheet = false,
        scrollContent = false,
        tagKey = "country"
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().testTag("List_countries"),
            contentPadding = PaddingValues(bottom = PantrixTheme.spacing.lg)
        ) {
            itemsIndexed(COUNTRIES) { index, country ->
                SheetRow(
                    text = country,
                    tag = "Row_country_$index",
                    onClick = {
                        open = false
                        report("Ülke: $country")
                    }
                )
            }
        }
    }
}

/**
 * Kendi başına bir ekran gibi: `fullScreen` ile tam açık sheet, içeriği kısa da olsa pencerenin durum çubuğunun
 * altında kalan yeri kadar yüksektir. `coverStatusBar` ile durum çubuğunun altına da girer ve pencerenin tamamı kadar
 * yüksek olur: üst köşeleri orada düzleşir, tutamağı ve başlığı çubuğun altında kalır.
 *
 * Alana yazdıkça dosyalar süzülür; liste kısalsa da sheet'in yüksekliği değişmez. Arama her açılışta boş başlar.
 */
@DemoExample(DemoComponent.Sheet, "Tam ekran", uses = ["SheetRow"])
@Composable
internal fun SheetFullScreen() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    val query = rememberTextFieldState()
    PantrixButton(
        text = "Dosyalarda ara…",
        onClick = {
            query.clearText()
            open = true
        },
        variant = ButtonVariant.Outline,
        tagKey = "open_search"
    )
    PantrixSheet(
        visible = open,
        onDismissRequest = {
            open = false
            report("Arama sheet'i kapatıldı")
        },
        title = "Dosyalarda ara",
        fullScreen = true,
        coverStatusBar = true,
        tagKey = "search"
    ) {
        PantrixTextField(
            state = query,
            modifier = Modifier.fillMaxWidth().padding(horizontal = PantrixTheme.spacing.lg),
            label = "Ara",
            tagKey = "query"
        )
        FILES.forEachIndexed { index, file ->
            if (query.text.isBlank() || file.contains(query.text, ignoreCase = true)) {
                SheetRow(
                    text = file,
                    tag = "Row_file_$index",
                    onClick = {
                        open = false
                        report("Açılan dosya: $file")
                    }
                )
            }
        }
    }
}

/**
 * `dismissible = false`: tutamak çizilmez; sürüklemek, scrim, geri hareketi ve Escape bir şey yapmaz,
 * `onDismissRequest` çağrılmaz. Çıkış içindeki düğmelerdir; bu yüzden her çıkış için bir düğme bulunur. Yalnızca
 * sheet'i içeriğindeki bir kontrolün kapatması gereken yerde kullanılır.
 */
@DemoExample(DemoComponent.Sheet, "Seçmek zorunlu")
@Composable
internal fun SheetRequiredChoice() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    PantrixButton(
        text = "Bildirim izni",
        onClick = { open = true },
        variant = ButtonVariant.Outline,
        tagKey = "open_permission"
    )
    PantrixSheet(
        visible = open,
        onDismissRequest = { report("Bu çağrılmaz: sheet kapatılamaz") },
        title = "Bildirimlere izin ver",
        dismissible = false,
        tagKey = "permission"
    ) {
        Column(
            modifier = Modifier.padding(horizontal = PantrixTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
        ) {
            PantrixText(text = "Paylaşılan dosyalar değişince haber verelim mi?")
            PantrixButton(
                text = "İzin ver",
                onClick = {
                    open = false
                    report("Bildirimlere izin verildi")
                },
                modifier = Modifier.fillMaxWidth(),
                tagKey = "allow"
            )
            PantrixButton(
                text = "Şimdi değil",
                onClick = {
                    open = false
                    report("Bildirim izni ertelendi")
                },
                modifier = Modifier.fillMaxWidth(),
                variant = ButtonVariant.Text,
                tagKey = "not_now"
            )
        }
    }
}

/**
 * `edge = SheetEdge.End`: sheet pencerenin son kenarından gelir, soldan sağa yazılan dilde sağdan, ve pencere boyunca
 * uzanır. Basılan şeyin ayrıntıları içindir: liste yerinde kalır, ayrıntı yandan gelir.
 *
 * Kapatma düğmesi, scrim, geri hareketi, Escape ve kenara doğru sürüklemek kapatır. Yan sheet yarım açılmaz ve tam
 * ekran olmaz: o parametreler yalnızca alt kenardaki sheet içindir.
 */
@DemoExample(DemoComponent.Sheet, "Yan sheet")
@Composable
internal fun SheetSideDetails() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    PantrixButton(
        text = "Rapor.pdf ayrıntıları",
        onClick = { open = true },
        variant = ButtonVariant.Outline,
        tagKey = "open_details"
    )
    PantrixSheet(
        visible = open,
        onDismissRequest = {
            open = false
            report("Ayrıntı sheet'i kapatıldı")
        },
        title = "Rapor.pdf",
        edge = SheetEdge.End,
        tagKey = "details"
    ) {
        Column(
            modifier = Modifier.padding(horizontal = PantrixTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
        ) {
            DETAILS.forEach { (name, value) ->
                Column {
                    PantrixText(
                        text = name,
                        style = PantrixTheme.typography.footnote,
                        color = PantrixTheme.colors.textSecondary
                    )
                    PantrixText(text = value)
                }
            }
        }
    }
}

/**
 * Geniş pencerede bir formun yeri: sayfa arkada görünür kalır. Klavyeyle açılınca odak ilk alandadır; Tab sheet'in
 * içinde döner. "Kaydet" ad boşken kapalıdır.
 */
@DemoExample(DemoComponent.Sheet, "Yan sheet'te form")
@Composable
internal fun SheetSideForm() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    val name = rememberTextFieldState(initialText = "Ada Yılmaz")
    val title = rememberTextFieldState(initialText = "Tasarımcı")
    PantrixButton(
        text = "Profili düzenle…",
        onClick = { open = true },
        variant = ButtonVariant.Outline,
        tagKey = "open_profile"
    )
    PantrixSheet(
        visible = open,
        onDismissRequest = {
            open = false
            report("Profil sheet'i kapatıldı")
        },
        title = "Profili düzenle",
        edge = SheetEdge.End,
        tagKey = "profile"
    ) {
        Column(
            modifier = Modifier.padding(horizontal = PantrixTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)
        ) {
            PantrixTextField(state = name, modifier = Modifier.fillMaxWidth(), label = "Ad", tagKey = "name")
            PantrixTextField(state = title, modifier = Modifier.fillMaxWidth(), label = "Unvan", tagKey = "title")
            PantrixButton(
                text = "Kaydet",
                onClick = {
                    open = false
                    report("Profil: ${name.text}, ${title.text}")
                },
                enabled = name.text.isNotBlank(),
                tagKey = "save_profile"
            )
        }
    }
}

/**
 * `edge = SheetEdge.Start`: sheet pencerenin baş kenarından gelir, soldan sağa yazılan dilde soldan. Dar bir
 * penceredeki uygulamanın menüsüdür: geniş pencerede yanda duran gezinme, telefonda bir düğmeyle açılır ve bir hedef
 * seçilince kapanır.
 *
 * Yan sheet'in ters yönüdür: pencere boyunca uzanır, kapatma düğmesi vardır, baş kenara doğru sürüklemek kapatır.
 */
@DemoExample(DemoComponent.Sheet, "Baş kenardan menü", uses = ["SheetRow"])
@Composable
internal fun SheetStartMenu() {
    var open by rememberSaveable { mutableStateOf(false) }
    var where by rememberSaveable { mutableStateOf(SECTIONS.first()) }
    PantrixButton(
        text = "Menü",
        onClick = { open = true },
        variant = ButtonVariant.Outline,
        tagKey = "open_menu"
    )
    PantrixText(text = "Açık bölüm: $where", color = PantrixTheme.colors.textSecondary)
    PantrixSheet(
        visible = open,
        onDismissRequest = { open = false },
        title = "Belgeler",
        edge = SheetEdge.Start,
        tagKey = "menu"
    ) {
        Column {
            SECTIONS.forEachIndexed { index, section ->
                SheetRow(text = section, tag = "menu_$index") {
                    where = section
                    open = false
                }
            }
        }
    }
}

/**
 * `colors` ile verilen renkler değişir, verilmeyen temanın kalır: burada zemin, başlık ve tutamak uygulamanın kendi
 * morunda, scrim temanın.
 *
 * Bu mor temanın hiçbir rolünde yok; bu yüzden üstünde okunan rengi de çağıran verir: başlığınki `colors` ile.
 * İçerikteki yazı kendi rengi verilmedikçe başlığınkini alır. Zemin temanın bir rol rengi olsaydı başlık, tutamak ve
 * kapatma ikonu o rolle eşlenen rengi kendiliğinden alırdı.
 */
@DemoExample(DemoComponent.Sheet, "Kendi renkleri")
@Composable
internal fun SheetOwnColors() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    val own = ownColors()
    PantrixButton(
        text = "Pro'nun getirdikleri",
        onClick = { open = true },
        variant = ButtonVariant.Outline,
        tagKey = "open_pro"
    )
    PantrixSheet(
        visible = open,
        onDismissRequest = {
            open = false
            report("Pro sheet'i kapatıldı")
        },
        title = "Pro'ya geç",
        colors = SheetColors(container = own.container, title = own.onContainer, handle = own.color),
        tagKey = "pro"
    ) {
        Column(
            modifier = Modifier.padding(horizontal = PantrixTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
        ) {
            PantrixText(text = "Sınırsız proje, paylaşılan klasörler ve öncelikli destek.")
            PantrixButton(
                text = "Yükselt",
                onClick = {
                    open = false
                    report("Plan yükseltildi")
                },
                tagKey = "upgrade_plan"
            )
        }
    }
}

/**
 * `style` yalnızca bu çağrının geometrisini değiştirir: uygulamaya bakan köşeler temanın en küçük yuvarlaklığında
 * (`ShapeRole.ExtraSmall`), sheet en fazla 420dp genişliğinde, tutamak 56dp'ye 6dp. Pencere 420dp'den genişse sheet alt
 * kenarın ortasında durur. Verilmeyen alanlar temanın stilinden gelir. İkinci düğme bir yan sheet açar: çarpısı orta
 * köşeli, çerçeveli bir düğmenin içindedir (`closeButtonShape`), dolgusu `SheetColors(closeContainer = …)` ile verildi;
 * başlık ve düğme kenarlardan 20dp içeridedir (`horizontalPadding`).
 */
@DemoExample(DemoComponent.Sheet, "Kendi stili", uses = ["SheetRow"])
@Composable
internal fun SheetOwnStyle() {
    var open by rememberSaveable { mutableStateOf(false) }
    PantrixButton(
        text = "Dışa aktar…",
        onClick = { open = true },
        variant = ButtonVariant.Outline,
        tagKey = "open_export"
    )
    PantrixSheet(
        visible = open,
        onDismissRequest = { open = false },
        title = "Dışa aktar",
        style = SheetStyle(
            shape = ShapeRole.ExtraSmall,
            maxWidth = 420.dp,
            handleWidth = 56.dp,
            handleHeight = 6.dp
        ),
        tagKey = "export"
    ) {
        EXPORT_FORMATS.forEachIndexed { index, format ->
            SheetRow(text = format, tag = "Row_export_$index", onClick = { open = false })
        }
    }
    var beside by rememberSaveable { mutableStateOf(false) }
    PantrixButton(
        text = "Yandan aç…",
        onClick = { beside = true },
        variant = ButtonVariant.Outline,
        tagKey = "open_side_export"
    )
    PantrixSheet(
        visible = beside,
        onDismissRequest = { beside = false },
        title = "Dışa aktar",
        edge = SheetEdge.End,
        style = SheetStyle(horizontalPadding = 20.dp, closeButtonShape = ShapeRole.Medium),
        colors = SheetColors(closeContainer = PantrixTheme.colors.neutral.container),
        tagKey = "side_export"
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
        ) {
            EXPORT_FORMATS.forEach { format -> PantrixText(text = format) }
        }
    }
}

/**
 * Sayfanın tersi renkte bir bölüm ve içinden açılan bir sheet. Bölüm ikinci bir temadır
 * (`PantrixTheme(darkTheme = …)`); sheet de o temanın içinde çağrıldığı için onun renklerindedir: bölüm koyuysa o da
 * koyudur.
 */
@DemoExample(DemoComponent.Sheet, "Başka temadaki bir bölümde", uses = ["SheetRow"])
@Composable
internal fun SheetInTheOtherTheme() {
    var open by rememberSaveable { mutableStateOf(false) }
    val report = LocalExampleEvents.current
    val pageIsDark = PantrixTheme.colors.background.luminance() < 0.5f
    PantrixTheme(darkTheme = !pageIsDark) {
        PantrixSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(PantrixTheme.spacing.md)) {
                PantrixButton(text = "Bu bölümden aç", onClick = { open = true }, tagKey = "open_sheet_in_part")
            }
        }
        PantrixSheet(
            visible = open,
            onDismissRequest = {
                open = false
                report("Bölümün sheet'i kapatıldı")
            },
            title = "Paylaş",
            tagKey = "share"
        ) {
            SHARE_TARGETS.forEachIndexed { index, target ->
                SheetRow(
                    text = target,
                    tag = "Row_share_$index",
                    onClick = {
                        open = false
                        report("Paylaşıldı: $target")
                    }
                )
            }
        }
    }
}

/**
 * `edge = SheetEdge.Adaptive`: dar bir pencerede alttan tam ekran bir sheet, daha genişte yan sheet. Bir formun ya da
 * basılanın ayrıntısının yeri: telefonda ekranı doldurur, tablette içeriğin yanında durur. "Dar" ile "Geniş" arasında
 * geç; açıkken pencere değişirse sheet kenarını korur.
 */
@DemoExample(DemoComponent.Sheet, "Pencereye göre kenar", windowed = true)
@Composable
internal fun SheetAdaptiveEdge() {
    var open by rememberSaveable { mutableStateOf(false) }
    // Kartın penceresi örnek kadar uzundur: dar bir pencerede açılan sheet'e yer kalsın diye örnek uzun tutulur.
    Column(Modifier.fillMaxWidth().height(280.dp)) {
        PantrixButton(text = "Sipariş 1042", onClick = { open = true }, tagKey = "open_adaptive_sheet")
        PantrixSheet(
            visible = open,
            onDismissRequest = { open = false },
            title = "Sipariş 1042",
            edge = SheetEdge.Adaptive,
            tagKey = "adaptive_sheet"
        ) {
            Column(
                modifier = Modifier.padding(horizontal = PantrixTheme.spacing.lg),
                verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
            ) {
                PantrixText("Üç ürün, salı günü teslim edilecek.")
                PantrixText("Kargo ücreti alınmadı; fatura e-postayla geldi.")
                PantrixButton(text = "Kapat", onClick = { open = false }, tagKey = "adaptive_sheet_close")
            }
        }
    }
}

/** Sheet'in kenarlarına kadar uzanan, basılabilen bir satır. */
@Composable
private fun SheetRow(
    text: String,
    tag: String,
    onClick: () -> Unit
) {
    val spacing = PantrixTheme.spacing
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
            .clickable(onClick = onClick)
            .padding(horizontal = spacing.lg, vertical = spacing.md)
    ) {
        PantrixText(text = text)
    }
}

/** "Baş kenardan menü" örneğinin bölümleri. */
private val SECTIONS = listOf("Kurulum", "Tema", "Formlar", "Test etmek")

private val SORTS = listOf(
    RadioOption(value = "name", label = "Ad", tagKey = "name"),
    RadioOption(value = "date", label = "Değiştirilme tarihi", tagKey = "date"),
    RadioOption(value = "size", label = "Boyut", tagKey = "size")
)

private val FILTERS = listOf("Yalnız paylaşılanlar", "Son 7 gün", "PDF dosyaları")

private val FILES = listOf("Rapor.pdf", "Bütçe.xlsx", "Sunum.pptx", "Notlar.txt", "Sözleşme.pdf", "Logo.svg")

private val SHARE_TARGETS = listOf("Bağlantıyı kopyala", "E-postayla gönder", "Ekibe aç")

private val EXPORT_FORMATS = listOf("PDF belgesi", "Word belgesi", "Düz metin")

private val DETAILS = listOf(
    "Tür" to "PDF belgesi",
    "Boyut" to "2,4 MB",
    "Değiştirilme" to "3 Ekim 2026",
    "Sahibi" to "Ada Yılmaz",
    "Konum" to "Belgeler / Raporlar"
)

/** Pencereye sığmayacak kadar çok satır: yarım açık sheet'in listesi. */
private val COUNTRIES = (
    "Almanya, Arjantin, Avustralya, Avusturya, Belçika, Brezilya, Bulgaristan, Çekya, Çin, Danimarka, Endonezya, " +
        "Estonya, Fas, Finlandiya, Fransa, Güney Afrika, Güney Kore, Hindistan, Hollanda, İngiltere, İrlanda, " +
        "İspanya, İsveç, İsviçre, İtalya, İzlanda, Japonya, Kanada, Kenya, Kolombiya, Letonya, Litvanya, " +
        "Macaristan, Malezya, Meksika, Mısır, Norveç, Peru, Polonya, Portekiz, Romanya, Şili, Singapur, Slovakya, " +
        "Tayland, Tunus, Türkiye, Ukrayna, Vietnam, Yeni Zelanda, Yunanistan"
).split(", ")

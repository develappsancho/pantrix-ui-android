package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.inputs.textfield.TextFieldColors
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.overlay.multiselect.PantrixMultiSelect
import com.pantrixui.android.components.overlay.select.SelectColors
import com.pantrixui.android.components.overlay.select.SelectOption
import com.pantrixui.android.components.overlay.select.SelectStyle
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.shape.ShapeRole
import kotlinx.coroutines.launch

/**
 * Bir listeden birden çok seçim: bir sayfanın daraltıldığı projeler, bir dükkânın açık olduğu günler. Bir Select'in
 * kutusu ve listesidir; farkı satırlarındadır: her seçenek bir onay kutusudur, basmak işaretler ya da işareti kaldırır
 * ve liste bir sonraki seçim için açık kalır. Dışına basmak, geri hareketi, Escape ve kutunun kaydırılıp görünmez
 * olması listeyi kapatır.
 *
 * Seçim bileşenin değil çağıranındır: `selected` kümesi verilir, `onSelectionChange` yeni kümenin tamamını ister.
 *
 * - **Kutudaki yazı.** Kutu, işaretlilerin etiketlerini seçeneklerin sırasıyla ve aralarında virgülle gösterir;
 *   sığmayanı tek satırda keser. Hiçbiri işaretli değilken `placeholder` görünür.
 * - **Özet.** `valueText` verilirse kutu, bir şey işaretliyken etiketlerin yerine onu yazar: bir sayı ya da hepsi için
 *   tek bir söz.
 * - **Arama.** `searchable` listeye, seçenekleri etiketine göre daraltan bir arama alanı koyar. Odak o alanda kalır:
 *   oklar eşleşen satırlar arasında gezer, klavyenin onay tuşu okların durduğu satırı işaretler ya da işaretini
 *   kaldırır.
 * - **Seçenekler.** Seçenekler Select'in `SelectOption`'ıdır: bir değer, bir etiket, istenirse bir ikon.
 *   `enabled = false` olan seçenek listede kalır ve okunur, ama işaretlenemez.
 * - **Klavye.** Select'inkidir: takılı bir klavyede Enter ya da boşluk listeyi açar, oklar satırlar arasında gezer ve
 *   sondan başa döner, Home ve End ilk ve son satıra gider. Enter ve boşluk işaretler ya da işareti kaldırır.
 * - **Form.** `field` alan `PantrixMultiSelect` seçimlerini, hatasını ve adını formun alanından alır: alanın değeri
 *   işaretlilerin kümesidir.
 * - **Hata ve devre dışı.** `error` ve `enabled` Select'teki gibidir: hata kutunun kenarını, etiketini ve alttaki
 *   metni `danger` rolüne çevirir; devre dışı kutu odak almaz ve liste açılmaz.
 * - **Renkler ve stil.** Select'in stilini ve renklerini paylaşır: `SelectStyle` ve `SelectColors`, kutusu için
 *   `TextFieldStyle` ve `TextFieldColors`. Select'lerini yeniden biçimlendiren bir ürün bunları da biçimlendirmiş olur.
 *   Onay kutuları temanın renginde kalır.
 * - **Otomasyon.** `tagKey` kutuyu `MultiSelect_<tagKey>`, listesini `MultiSelectList_<tagKey>`, arama alanını
 *   `MultiSelectSearch_<tagKey>` diye etiketler. Seçenekler kutunun içinde adlandırılır:
 *   `MultiSelect_projects.MultiSelectOption_compose`.
 */
@DemoPage(
    DemoComponent.MultiSelect,
    api = ["PantrixMultiSelect", "SelectOption", "SelectStyle", "SelectColors", "TextFieldStyle", "TextFieldColors"]
)
internal object MultiSelectDemo

/**
 * Bir listeyi projelere göre daraltan süzgeç. Her satır bir onay kutusudur: basmak işaretler ya da kaldırır ve liste
 * açık kalır. Kutu, işaretlilerin etiketlerini seçeneklerin sırasıyla gösterir; hiçbiri işaretli değilken yer
 * tutucuyu. Burada hiçbiri işaretli değilken bütün projeler gösterilir, kutu da bunu yer tutucusuyla söyler.
 *
 * Etiketi yoktur; adını ekran okuyucuya `contentDescription` söyler. Kartın "Son olay" satırı `onSelectionChange`'in
 * en son ne istediğini yazar; öteki örneklerin çoğunda da aynı satır vardır.
 */
@DemoExample(DemoComponent.MultiSelect, "Projeler", uses = ["PROJECTS"])
@Composable
internal fun MultiSelectProjects() {
    var chosen by rememberSaveable { mutableStateOf(emptySet<String>()) }
    val report = LocalExampleEvents.current
    PantrixMultiSelect(
        options = PROJECTS,
        selected = chosen,
        onSelectionChange = {
            chosen = it
            report(if (it.isEmpty()) "Tüm projeler gösteriliyor" else "${it.size} proje işaretli")
        },
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        placeholder = "Tüm projeler (${PROJECTS.size})",
        contentDescription = "Projeler",
        tagKey = "projects"
    )
}

/**
 * `valueText` verilince kutu, bir şey işaretliyken etiketlerin yerine onu yazar: burada "5 gün". Çok seçenek
 * işaretlenince kutu taşmaz.
 *
 * Hiçbiri işaretli değilken yine yer tutucu görünür: bütün günlerin işaretini kaldır, kutu "Kapalı" yazar.
 */
@DemoExample(DemoComponent.MultiSelect, "Özet metni", uses = ["DAYS"])
@Composable
internal fun MultiSelectSummary() {
    var chosen by rememberSaveable { mutableStateOf(setOf("mon", "tue", "wed", "thu", "fri")) }
    val report = LocalExampleEvents.current
    PantrixMultiSelect(
        options = DAYS,
        selected = chosen,
        onSelectionChange = {
            chosen = it
            report("${it.size} gün işaretli")
        },
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        label = "Açık günler",
        placeholder = "Kapalı",
        valueText = "${chosen.size} gün",
        tagKey = "open_days"
    )
}

/**
 * `searchable = true` listeye bir arama alanı koyar: yazdıkça seçenekler daralır. Odak arama alanında kalır: oklar
 * eşleşen satırlar arasında gezer, klavyenin onay tuşu okların durduğu satırı işaretler ya da işaretini kaldırır ve
 * arama yerinde kalır.
 *
 * Aramada görünmeyen seçenekler işaretini korur: birkaç dil işaretle, sonra başka bir şey ara. Kutudaki etiketler ve
 * kartın "Son olay" satırındaki sayı değişmez.
 */
@DemoExample(DemoComponent.MultiSelect, "Aranabilir", uses = ["SKILLS"])
@Composable
internal fun MultiSelectSearchable() {
    var chosen by rememberSaveable { mutableStateOf(emptySet<String>()) }
    val report = LocalExampleEvents.current
    PantrixMultiSelect(
        options = SKILLS,
        selected = chosen,
        onSelectionChange = {
            chosen = it
            report("${it.size} dil işaretli")
        },
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        label = "Bildiğiniz diller",
        placeholder = "Dil seçin",
        searchable = true,
        searchPlaceholder = "Dil ara…",
        tagKey = "skills"
    )
}

/**
 * `SelectOption(enabled = false)` tek bir seçeneği kapatır: seçenek listede kalır ve okunur, ama basılmaz ve ok tuşları
 * onu atlar. Onay kutusu da devre dışı renklerle çizilir.
 */
@DemoExample(DemoComponent.MultiSelect, "Kısmi devre dışı", uses = ["CHANNELS"])
@Composable
internal fun MultiSelectPartlyDisabled() {
    var chosen by rememberSaveable { mutableStateOf(setOf("mail")) }
    val report = LocalExampleEvents.current
    PantrixMultiSelect(
        options = CHANNELS,
        selected = chosen,
        onSelectionChange = {
            chosen = it
            report("${it.size} bildirim kanalı işaretli")
        },
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        label = "Bildirim kanalları",
        placeholder = "Bildirim yok",
        supportingText = "SMS ve arama bu planda yok.",
        tagKey = "channels"
    )
}

/**
 * `field` alan `PantrixMultiSelect` bir formun alanına bağlıdır: alanın değeri işaretlilerin kümesidir, hatası yardım
 * metninin yerini alır, kimliği otomasyon anahtarıdır (`MultiSelect_roles`). En az birinin işaretlenmesini
 * `Rules.satisfies` ister.
 *
 * Hiçbirini işaretlemeden "Davet et"e bas: kuralın mesajı yardım metninin yerine geçer ve odak buraya gelir. Sonra bir
 * rol işaretle ve işaretini kaldır: son işaret kalkınca hata hemen görünür, çünkü alana artık dokunulmuştur.
 */
@DemoExample(DemoComponent.MultiSelect, "Form alanı", uses = ["ROLES"])
@Composable
internal fun MultiSelectInAForm() {
    val form = rememberFormState()
    val scope = rememberCoroutineScope()
    val roles = form.field(
        "roles",
        initial = emptySet<String>(),
        Rules.satisfies("En az bir rol seçin") { it.isNotEmpty() }
    )
    val report = LocalExampleEvents.current
    PantrixMultiSelect(
        field = roles,
        options = ROLES,
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        label = "Roller",
        placeholder = "Rol seçin",
        supportingText = "Bir kişinin birden çok rolü olabilir."
    )
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixButton(
            text = "Davet et",
            onClick = { scope.launch { form.submit { report("Davet gönderildi: ${roles.value.size} rol") } } },
            form = form,
            tagKey = "submit_roles"
        )
        PantrixButton(
            text = "Sıfırla",
            onClick = {
                form.reset()
                report("Form sıfırlandı")
            },
            variant = ButtonVariant.Text,
            tagKey = "reset_roles"
        )
    }
}

/**
 * `error = true` ve `enabled = false` Select'teki gibidir. Hatalı kutunun kenarı, etiketi ve alttaki metni temanın
 * `danger` rolündedir ve metin ekran okuyucuya hata olarak söylenir. Devre dışı kutu devre dışı renklerle çizilir,
 * odak almaz ve listesi açılmaz; neyin işaretli olduğunu yine gösterir.
 */
@DemoExample(DemoComponent.MultiSelect, "Hata ve devre dışı", uses = ["ROLES"])
@Composable
internal fun MultiSelectErrorAndDisabled() {
    PantrixMultiSelect(
        options = ROLES,
        selected = emptySet(),
        onSelectionChange = {},
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        label = "Roller",
        placeholder = "Rol seçin",
        supportingText = "En az bir rol seçin",
        error = true,
        tagKey = "roles_in_error"
    )
    PantrixMultiSelect(
        options = ROLES,
        selected = setOf("editor", "viewer"),
        onSelectionChange = {},
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        enabled = false,
        label = "Roller",
        supportingText = "Rolleri yalnızca yönetici değiştirebilir.",
        tagKey = "roles_disabled"
    )
}

/**
 * `colors = SelectColors(…)` listenin zeminini, yazısını ve kenarını; `fieldColors = TextFieldColors(…)` kutunun
 * odaklı kenarını değiştirir. Burada liste uygulamanın kendi morunun yumuşak dolgusundadır.
 *
 * Onay kutuları temanın renginde kalır. Seçili satırın dolgusu (`selectedContainer`) burada kullanılmaz: çok seçimli
 * listede seçim onay kutusuyla gösterilir, satır doldurulmaz.
 */
@DemoExample(DemoComponent.MultiSelect, "Kendi renkleri", uses = ["PROJECTS"])
@Composable
internal fun MultiSelectOwnColors() {
    val own = ownColors()
    var chosen by rememberSaveable { mutableStateOf(setOf("compose")) }
    val report = LocalExampleEvents.current
    PantrixMultiSelect(
        options = PROJECTS,
        selected = chosen,
        onSelectionChange = {
            chosen = it
            report("${it.size} proje işaretli")
        },
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        label = "Projeler",
        placeholder = "Tüm projeler (${PROJECTS.size})",
        colors = SelectColors(container = own.container, content = own.onContainer, border = own.color),
        fieldColors = TextFieldColors(focusedBorder = own.color),
        tagKey = "own_projects"
    )
}

/**
 * Stil de Select'inkidir: `style` listenin (`SelectStyle`), `fieldStyle` kutunun (`TextFieldStyle`) geometrisidir.
 * Burada listenin satırları 56dp'dir (`itemHeight`), liste en çok 240dp olur ve sığmayan seçenekler içinde kayar
 * (`maxHeight`). Kutunun köşeleri tam yuvarlaktır: `TextFieldStyle(shape = ShapeRole.Full)`.
 *
 * Yalnızca verilen alanlar değişir; gerisi temanın stilinden gelir.
 */
@DemoExample(DemoComponent.MultiSelect, "Stil", uses = ["DAYS"])
@Composable
internal fun MultiSelectOwnStyle() {
    var chosen by rememberSaveable { mutableStateOf(setOf("sat", "sun")) }
    PantrixMultiSelect(
        options = DAYS,
        selected = chosen,
        onSelectionChange = { chosen = it },
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        label = "Teslimat günleri",
        placeholder = "Gün seçin",
        style = SelectStyle(maxHeight = 240.dp, itemHeight = 56.dp),
        fieldStyle = TextFieldStyle(shape = ShapeRole.Full),
        tagKey = "styled_days"
    )
}

/** Dört proje, her birinin başında bir klasör. */
private val PROJECTS = listOf(
    SelectOption(value = "compose", label = "Rorty Compose Android", icon = PantrixIcons.Folder, tagKey = "compose"),
    SelectOption(value = "android", label = "Rorty Android", icon = PantrixIcons.Folder, tagKey = "android"),
    SelectOption(value = "wear", label = "Rorty Wear OS", icon = PantrixIcons.Folder, tagKey = "wear"),
    SelectOption(value = "tv", label = "Rorty Android TV", icon = PantrixIcons.Folder, tagKey = "tv")
)

private val DAYS = listOf(
    SelectOption(value = "mon", label = "Pazartesi", tagKey = "mon"),
    SelectOption(value = "tue", label = "Salı", tagKey = "tue"),
    SelectOption(value = "wed", label = "Çarşamba", tagKey = "wed"),
    SelectOption(value = "thu", label = "Perşembe", tagKey = "thu"),
    SelectOption(value = "fri", label = "Cuma", tagKey = "fri"),
    SelectOption(value = "sat", label = "Cumartesi", tagKey = "sat"),
    SelectOption(value = "sun", label = "Pazar", tagKey = "sun")
)

/**
 * Aranacak kadar çok dil. Bir seçeneğin otomasyon anahtarı görünen adından türetilmez, ayrıca yazılır: ad başka bir
 * dilde başka yazılabilir, anahtar aynı kalır.
 */
private val SKILLS = listOf(
    SelectOption(value = "Kotlin", label = "Kotlin", tagKey = "kotlin"),
    SelectOption(value = "Java", label = "Java", tagKey = "java"),
    SelectOption(value = "Swift", label = "Swift", tagKey = "swift"),
    SelectOption(value = "Dart", label = "Dart", tagKey = "dart"),
    SelectOption(value = "TypeScript", label = "TypeScript", tagKey = "typescript"),
    SelectOption(value = "JavaScript", label = "JavaScript", tagKey = "javascript"),
    SelectOption(value = "Python", label = "Python", tagKey = "python"),
    SelectOption(value = "Go", label = "Go", tagKey = "go"),
    SelectOption(value = "Rust", label = "Rust", tagKey = "rust"),
    SelectOption(value = "C#", label = "C#", tagKey = "csharp"),
    SelectOption(value = "Ruby", label = "Ruby", tagKey = "ruby")
)

/** Bildirim kanalları: ikisi bu planda yoktur ve işaretlenemez. */
private val CHANNELS = listOf(
    SelectOption(value = "mail", label = "E-posta", tagKey = "mail"),
    SelectOption(value = "sms", label = "SMS", enabled = false, tagKey = "sms"),
    SelectOption(value = "push", label = "Anlık bildirim", tagKey = "push"),
    SelectOption(value = "call", label = "Telefon araması", enabled = false, tagKey = "call")
)

private val ROLES = listOf(
    SelectOption(value = "admin", label = "Yönetici", tagKey = "admin"),
    SelectOption(value = "editor", label = "Düzenleyici", tagKey = "editor"),
    SelectOption(value = "viewer", label = "İzleyici", tagKey = "viewer")
)

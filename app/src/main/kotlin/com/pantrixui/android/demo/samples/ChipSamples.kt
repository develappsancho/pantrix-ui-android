package com.pantrixui.android.demo.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.chip.ChipColors
import com.pantrixui.android.components.elements.chip.ChipStyle
import com.pantrixui.android.components.elements.chip.PantrixChip
import com.pantrixui.android.components.elements.chip.PantrixChoiceChip
import com.pantrixui.android.components.elements.divider.DividerDash
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.shape.ShapeRole

/**
 * Çip küçük bir eylemdir, açılıp kapanan bir süzgeçtir, ya da kullanıcının eklediği ve geri çıkarabildiği bir öğedir:
 * bir alıcı, bir etiket, uygulanmış bir süzgeç.
 *
 * İki `PantrixChip` vardır. `onClick` alan bir eylemdir ya da yalnızca bir değeri gösterir, ve bir çıkarma düğmesi
 * taşıyabilir. `selected` ve `onSelectedChange` alan bir süzgeçtir: açıktır ya da kapalıdır. `PantrixChoiceChip` ise
 * birinin seçildiği bir sıranın çipidir.
 *
 * - **Eylem.** `onClick` verilen çip bir düğmedir ve adı etiketidir. `leadingIcon` etiketin önüne bir ikon koyar.
 * - **Süzgeç.** Açık süzgeç dolgulu çizilir ve ikonun yerinde bir onay işareti taşır: açık olduğunu yalnızca renk
 *   söylemez. Ekran okuyucu seçili ya da değil bir onay kutusu duyar. Çip kendiliğinden değişmez: `selected` ne
 *   diyorsa odur.
 * - **Süzgecin kendi yuvaları.** Süzgeç etiketinin önüne `leading`, ardına `trailing` ile ne konursa onu gösterir:
 *   bir türün renginde bir nokta, o türden kaç tane olduğu. Önündeki, açık da kapalı da, onay işaretinin yerinde
 *   durur: hangi tür olduğunu o, açık olduğunu dolgu ve kenar söyler. İkisi de ikonun renginde çizilir; çip tek bir
 *   hedef kalır ve ekran okuyucu yuvalarda yazanı etiketle birlikte duyar.
 * - **Tek seçim.** `PantrixChoiceChip` bir sıradan birini seçtirir: seçileni dolgulu çizilir, onay işareti taşımaz ve
 *   ekran okuyucu onu bir radyo düğmesi olarak duyar. Etiketin önüne bir ikon ya da `leading` ile kendi renginde bir
 *   işaret, ardına `trailing` ile bir sayı alır; `ChipColors.selectedBorder` seçilene bir kenar verir.
 * - **Çıkarma düğmesi.** `onRemove` çipin sonuna bir çarpı koyar: kendi başına bir hedeftir ve ekran okuyucu onu
 *   etiketle birlikte okur, "Ayşe Yılmaz öğesini kaldır". Çip kendini kaldırmaz; bunu `onRemove` yapar.
 * - **Yalnızca gösteren çip.** `onClick = null` verilen çip bir değeri gösterir, `onSelectedChange = null` verilen
 *   süzgeç salt okunurdur: basış ve odak almazlar, ama ekran okuyucuya adlarını yine söylerler.
 * - **Uzun etiket.** Yerine sığmayan etiket üç noktayla biter; ikon ve çarpı bütün kalır.
 * - **Devre dışı.** `enabled = false` çipi ve çarpısını basılamaz yapar; çip temanın devre dışı renkleriyle çizilir.
 * - **Renkler ve stil.** `colors` yalnızca verdiği renkleri, `style` yalnızca verdiği ölçüleri değiştirir.
 * - **Ölçüler.** Çip 32dp yüksekliğindedir ve köşeleri orta yuvarlaktır. Çevresinde dokunma hedefi kadar (48dp) yer
 *   ayrılır.
 * - **Otomasyon.** `tagKey` verilen çip `Chip_<tagKey>`, çarpısı `ChipRemove_<tagKey>` etiketini taşır. Bir basış
 *   `Chip` olayı olarak bildirilir ve olay etiketin metnini hiçbir zaman taşımaz.
 */
@DemoPage(DemoComponent.Chip, api = ["PantrixChip", "PantrixChoiceChip", "ChipStyle", "ChipColors"])
internal object ChipDemo

/**
 * İlk biçim: `onClick` alan çip basılınca bir iş yapan bir düğmedir ve adı etiketidir. En az yazılan hâli ilk çiptir:
 * bir etiket ve bir `onClick`. İkincisinde `leadingIcon` etiketin önünde durur. Üçüncüsü `enabled = false` ile devre
 * dışıdır: soluk çizilir ve basış almaz.
 *
 * Bir çipe bas: altındaki satır en son hangisine basıldığını söyler.
 */
@DemoExample(DemoComponent.Chip, "Eylem çipi")
@Composable
internal fun ChipActions() {
    var last by rememberSaveable { mutableStateOf<String?>(null) }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixChip(label = "Paylaş", onClick = { last = "Paylaş" }, tagKey = "share")
        PantrixChip(
            label = "Takvime ekle",
            onClick = { last = "Takvime ekle" },
            leadingIcon = PantrixIcons.Calendar,
            tagKey = "calendar"
        )
        PantrixChip(label = "Arşivle", onClick = { last = "Arşivle" }, enabled = false, tagKey = "archive")
    }
    PantrixText(
        text = last?.let { "Son eylem: $it" } ?: "Henüz bir eyleme basılmadı",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary,
        tagKey = "last_action"
    )
}

/**
 * İkinci biçim: `selected` ve `onSelectedChange` alan çip açılıp kapanan bir süzgeçtir. Çip kendiliğinden bir şey
 * değiştirmez: `onSelectedChange` kullanıcının istediği değeri bildirir, açık süzgeçlerin anahtarlarını burada ekranın
 * durumu saklar.
 *
 * Açık olan dolgulu çizilir ve başında bir onay işareti taşır; açık olduğu yalnızca renkten anlaşılmaz. Simgesi olan
 * süzgeçte, "Favoriler"de, işaret simgenin yerini alır ve çipin genişliği değişmez. Süzgeçler yana kayan bir
 * satırdadır; altındaki satır kaçının açık olduğunu söyler.
 */
@DemoExample(DemoComponent.Chip, "Seçilebilir çip: süzgeçler", uses = ["ChipFilter", "FILTERS"])
@Composable
internal fun ChipFilters() {
    var on by rememberSaveable { mutableStateOf(listOf("stock")) }
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        FILTERS.forEach { filter ->
            PantrixChip(
                label = filter.label,
                selected = filter.key in on,
                onSelectedChange = { selected -> on = if (selected) on + filter.key else on - filter.key },
                leadingIcon = filter.icon,
                tagKey = "filter_${filter.key}"
            )
        }
    }
    PantrixText(
        text = if (on.isEmpty()) "Süzgeç yok" else "${on.size} süzgeç açık",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary,
        tagKey = "filters_on"
    )
}

/**
 * Bir olay listesinin tür süzgeçleri: her tür etiketinin önünde kendi renginde bir nokta (`leading`), ardında kaç
 * olayı olduğu (`trailing`) ile durur. Süzgeçtir, tek seçim değil: birkaç tür birden açılır, açık olana yeniden basmak
 * onu kapatır. Nokta açık çipte de onay işaretinin yerinde kalır; açık olduğunu dolgu söyler. Sayı etiketle birlikte
 * okunur, nokta okunmaz.
 *
 * Altındaki satır kaç türün açık olduğunu söyler.
 */
@DemoExample(DemoComponent.Chip, "Noktalı ve sayılı süzgeçler: kendi yuvaları")
@Composable
internal fun ChipDotFilters() {
    var on by rememberSaveable { mutableStateOf(listOf("custom", "screen")) }
    val colors = PantrixTheme.colors
    val types = listOf(
        Triple("custom", "Özel", colors.primary.color),
        Triple("screen", "Ekran", colors.success.color),
        Triple("network", "Ağ", colors.info.color),
        Triple("crash", "Çökme", colors.danger.color)
    )
    val counts = mapOf("custom" to "3,28 Mn", "screen" to "912 B", "network" to "1,4 Mn", "crash" to "86")
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        types.forEach { (key, label, dot) ->
            PantrixChip(
                label = label,
                selected = key in on,
                onSelectedChange = { selected -> on = if (selected) on + key else on - key },
                leading = { Box(Modifier.size(6.dp).background(dot, CircleShape)) },
                trailing = { PantrixText(counts.getValue(key)) },
                tagKey = "type_$key"
            )
        }
    }
    PantrixText(
        text = if (on.isEmpty()) "Tür seçili değil" else "${on.size} tür açık",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary,
        tagKey = "types_on"
    )
}

/**
 * Bir sıradan birini seçtiren çipler: bir listenin durum süzgeci ya da bir sayfanın gün aralığı gibi. Seçilen dolgulu
 * ve kenarlı çizilir, onay işareti taşımaz: birden çok onay işareti birden çok seçim varmış gibi söylerdi. Ekran
 * okuyucu her birini bir radyo düğmesi olarak duyar; sıra `Modifier.selectableGroup()` ile tek bir grup olur. Seçili
 * çipe yeniden basmak bir şey değiştirmez.
 *
 * Her biri etiketin önüne kendi renginde bir nokta (`leading`), ardına kaç tane olduklarını (`trailing`) yazar.
 * Altlarındaki satır hangisinin seçili olduğunu söyler.
 */
@DemoExample(DemoComponent.Chip, "Tek seçim")
@Composable
internal fun ChipChoices() {
    var chosen by rememberSaveable { mutableStateOf("all") }
    val success = PantrixTheme.colors.success.color
    val choices = listOf(
        Triple("all", "Hepsi", PantrixTheme.colors.textSecondary),
        Triple("active", "Etkin", success),
        Triple("paused", "Durdurulmuş", PantrixTheme.colors.warning.color)
    )
    val counts = mapOf("all" to "12", "active" to "9", "paused" to "3")
    Row(
        modifier = Modifier.selectableGroup().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        choices.forEach { (key, label, dot) ->
            PantrixChoiceChip(
                label = label,
                selected = chosen == key,
                onSelect = { chosen = key },
                leading = { Box(Modifier.size(6.dp).background(dot, CircleShape)) },
                trailing = { PantrixText(counts.getValue(key)) },
                colors = ChipColors(selectedBorder = PantrixTheme.colors.primary.color),
                tagKey = "choice_$key"
            )
        }
    }
    PantrixText(
        text = "Seçili: ${choices.first { it.first == chosen }.second}",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary,
        tagKey = "choice_shown"
    )
}

/**
 * `onRemove` çipin sonuna bir çarpı koyar. Çarpı kendi başına bir düğmedir: ekran okuyucu "Ayşe Yılmaz öğesini
 * kaldır" der, yani bir satır çarpı birbirinden ayırt edilir. Çip kendini kaldırmaz; alıcıyı listeden çıkaran
 * buradaki koddur.
 *
 * Çipin kendisine basmak alıcıyı açar, çarpıya basmak açmaz. Alıcılar satıra sığmayınca alt satıra geçer. "Geri
 * getir" hepsini geri koyar.
 */
@DemoExample(DemoComponent.Chip, "Çıkarılabilen çipler: alıcılar", uses = ["ChipRecipient", "PEOPLE"])
@Composable
internal fun ChipRecipients() {
    var kept by rememberSaveable { mutableStateOf(PEOPLE.map { it.key }) }
    var opened by rememberSaveable { mutableStateOf<String?>(null) }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PEOPLE.filter { it.key in kept }.forEach { person ->
            PantrixChip(
                label = person.name,
                onClick = { opened = person.name },
                leadingIcon = PantrixIcons.Person,
                onRemove = {
                    kept = kept - person.key
                    if (opened == person.name) opened = null
                },
                tagKey = "recipient_${person.key}"
            )
        }
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixText(
            text = opened?.let { "Açılan: $it" } ?: "${kept.size} alıcı",
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary,
            tagKey = "recipients"
        )
        PantrixButton(
            text = "Geri getir",
            onClick = { kept = PEOPLE.map { it.key } },
            variant = ButtonVariant.Text,
            size = ButtonSize.Small,
            enabled = kept.size < PEOPLE.size,
            tagKey = "restore"
        )
    }
}

/**
 * Bir adımın süzgeçleri: her biri önünde sessiz bir sözcükle yazılan bir koşul, `koşul device_brand = Samsung`.
 * Çıkarılabilen çipin `leading` yuvası ikonun yerine, ikondan büyük olabilen bir sözcük alır; `trailing` etiketin
 * arkasına, çarpıdan önce bir sayı koyar. İkisi de ikonun sessiz rengini ve bir sayının yazısını alır. Ekran okuyucu
 * sözcükleri etiketle birlikte okur, çarpıyı ayrıca.
 */
@DemoExample(DemoComponent.Chip, "Önünde sessiz bir sözcük: süzgeç koşulları")
@Composable
internal fun ChipConditions() {
    var conditions by rememberSaveable {
        mutableStateOf(listOf("device_brand = Samsung", "os_version ≥ 14", "country = TR"))
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        conditions.forEachIndexed { place, condition ->
            PantrixChip(
                label = condition,
                onClick = null,
                onRemove = { conditions = conditions - condition },
                leading = { PantrixText(text = if (place == 0) "koşul" else "ve") },
                trailing = if (place == 0) ({ PantrixText(text = "12.480") }) else null,
                tagKey = "condition_$place"
            )
        }
    }
}

/**
 * Basılamayan iki çip. "Yalnızca üyeler" bir süzgeçtir ve `onSelectedChange = null` verildi: salt okunurdur, basış ve
 * odak almaz, ama adını ve açık olduğunu ekran okuyucuya yine söyler. "Taslak" `onClick = null` ile yalnızca bir
 * değeri gösterir: ekran okuyucu için tek bir öğedir.
 *
 * İkisi de devre dışı değildir: kendi renkleriyle çizilirler, yalnızca basılacak bir şeyleri yoktur.
 */
@DemoExample(DemoComponent.Chip, "Yalnızca gösteren çipler")
@Composable
internal fun ChipValuesOnly() {
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixChip(label = "Yalnızca üyeler", selected = true, onSelectedChange = null, tagKey = "locked")
        PantrixChip(label = "Taslak", onClick = null, tagKey = "draft")
    }
}

/**
 * Yerine sığmayan etiket üç noktayla biter. İkon ve çarpı yerlerini önce alır, etikete kalan verilir: uzun etiket
 * kısalır, simgesiyle çarpısı bütün kalır. İlk çip basılamaz ama çıkarılabilir: `onClick = null` verilen çip
 * `onRemove` verilince çarpısını yine taşır.
 *
 * İkinci çip gereğinden geniştir, 220dp: simgesi ve etiketi bir düğmedeki gibi ortada, çarpısı sonda durur.
 */
@DemoExample(DemoComponent.Chip, "Uzun etiket ve geniş çip")
@Composable
internal fun ChipLongLabelAndWideChip() {
    PantrixChip(
        label = "Üçüncü çeyreğin kurula gönderildiği hâliyle raporları ve bütün ekleri",
        onClick = null,
        leadingIcon = PantrixIcons.Folder,
        onRemove = {},
        tagKey = "long"
    )
    PantrixChip(
        label = "Kotlin",
        onClick = null,
        modifier = Modifier.width(220.dp),
        leadingIcon = PantrixIcons.Star,
        onRemove = {},
        tagKey = "wide"
    )
}

/**
 * `enabled = false` çipi basılamaz yapar ve bunu ekran okuyucuya da söyler. Devre dışı çip temanın devre dışı
 * renkleriyle çizilir: açık bir süzgeç devre dışı dolguyu alır; dolgusu olmayan çip dolgusuz kalır ve etiketi
 * soluklaşır. Çarpı da çiple birlikte basılamaz olur.
 *
 * Son çipe `colors` verildi, ama o da ötekiler gibi çizildi: devre dışı bir çip, bir üründe her yerde aynı görünsün
 * diye, kendi renklerini değil temanınkileri kullanır.
 */
@DemoExample(DemoComponent.Chip, "Devre dışı çipler")
@Composable
internal fun ChipDisabled() {
    val own = ownColors()
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixChip(label = "Stokta", selected = true, onSelectedChange = {}, enabled = false, tagKey = "disabled_on")
        PantrixChip(label = "İndirimde", selected = false, onSelectedChange = {}, enabled = false, tagKey = "disabled_off")
        PantrixChip(
            label = "Selin Çağlar",
            onClick = {},
            leadingIcon = PantrixIcons.Person,
            onRemove = {},
            enabled = false,
            tagKey = "disabled_recipient"
        )
        PantrixChip(
            label = "Koleksiyonum",
            selected = true,
            onSelectedChange = {},
            enabled = false,
            colors = ChipColors(selectedContainer = own.color, selectedContent = own.onColor),
            tagKey = "disabled_own_colors"
        )
    }
}

/**
 * Renkleri dışarıdan verilen iki çip. İlki dolgulu bir eylemdir: dolgusu, etiketi ve simgesi verildi, kenarı
 * `Color.Transparent` ile kaldırıldı. İkincisi bir süzgeçtir ve yalnızca açıkken çizildiği renkler verildi: kapalıyken
 * temanınkilerle çizilir. Süzgece basıp kapat ve farkı gör.
 *
 * `ChipColors` yalnızca verilen renkleri değiştirir; verilmeyeni temanın rolü belirler.
 */
@DemoExample(DemoComponent.Chip, "Kendi renkleri")
@Composable
internal fun ChipOwnColors() {
    val own = ownColors()
    var inCollection by rememberSaveable { mutableStateOf(true) }
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixChip(
            label = "Yeni sezon",
            onClick = {},
            leadingIcon = PantrixIcons.Star,
            colors = ChipColors(
                container = own.container,
                content = own.onContainer,
                icon = own.onContainer,
                border = Color.Transparent
            ),
            tagKey = "new_season"
        )
        PantrixChip(
            label = "Koleksiyonum",
            selected = inCollection,
            onSelectedChange = { inCollection = it },
            colors = ChipColors(selectedContainer = own.color, selectedContent = own.onColor),
            tagKey = "my_collection"
        )
    }
}

/**
 * `style` yalnızca bu çipin geometrisini değiştirir; verilmeyen alanlar temanın stilinden gelir. İlk çip stilsizdir
 * ve şekli stilinkidir: orta yuvarlak. İkincisinin köşeleri `ShapeRole.Small` ile az yuvarlak, üçüncüsününki
 * `ShapeRole.Full` ile tam yuvarlaktır. Dördüncüsü 40dp yüksekliğindedir ve etiketinin iki yanında 20dp boşluk vardır.
 * Sonuncusunun kenarı `borderDash` ile kesiklidir: bir şey eklemeyi öneren çip, eklediği kuralların ardındaki "+ Kural
 * ekle" gibi, ötekilerden böyle ayrılır.
 */
@DemoExample(DemoComponent.Chip, "Şekil ve stil")
@Composable
internal fun ChipShapeAndStyle() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        PantrixChip(label = "Stilsiz", onClick = {}, tagKey = "plain")
        PantrixChip(label = "Az yuvarlak", onClick = {}, style = ChipStyle(shape = ShapeRole.Small), tagKey = "rounded")
        PantrixChip(label = "Tam yuvarlak", onClick = {}, style = ChipStyle(shape = ShapeRole.Full), tagKey = "pill")
        PantrixChip(
            label = "Yüksek",
            onClick = {},
            style = ChipStyle(height = 40.dp, horizontalPadding = 20.dp),
            tagKey = "tall"
        )
        PantrixChip(
            label = "Kural ekle",
            onClick = {},
            leadingIcon = PantrixIcons.Plus,
            style = ChipStyle(borderDash = DividerDash(dash = 3.dp)),
            tagKey = "add_rule"
        )
    }
}

/** Bir süzgeç: saklanan anahtarı, görünen adı ve varsa simgesi. */
private class ChipFilter(
    val key: String,
    val label: String,
    val icon: ImageVector? = null
)

/** Bir alıcı: otomasyon anahtarı ve görünen adı. Anahtar addan türetilmez, ad çevrilince değişmesin diye. */
private class ChipRecipient(
    val key: String,
    val name: String
)

private val FILTERS = listOf(
    ChipFilter("stock", "Stokta"),
    ChipFilter("sale", "İndirimde"),
    ChipFilter("starred", "Favoriler", PantrixIcons.Star),
    ChipFilter("shipping", "Ücretsiz kargo"),
    ChipFilter("new", "Yeni gelenler"),
    ChipFilter("pickup", "Mağazadan teslim")
)

private val PEOPLE = listOf(
    ChipRecipient("ayse", "Ayşe Yılmaz"),
    ChipRecipient("ibrahim", "İbrahim Öztürk"),
    ChipRecipient("ilker", "İlker Kaya"),
    ChipRecipient("selin", "Selin Çağlar")
)

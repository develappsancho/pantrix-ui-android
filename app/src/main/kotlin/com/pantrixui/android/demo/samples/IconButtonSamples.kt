package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.elements.badge.PantrixBadge
import com.pantrixui.android.components.elements.badge.PantrixBadgedBox
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.button.buttonColors
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.iconbutton.IconButtonSizeStyle
import com.pantrixui.android.components.elements.iconbutton.IconButtonStyle
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole

/**
 * Yalnızca bir ikondan oluşan düğme: kapat, yenile, ara. Karedir, aynı boyuttaki bir `PantrixButton` kadar yüksektir
 * ve varsayılan olarak tam yuvarlaktır. Bir etiketi olmadığı için ne yaptığını `contentDescription` söyler.
 *
 * - **Altı varyant.** `variant` düğmenin renklerini seçer: `PantrixButton`'ın varyantlarıdır. Varsayılanı
 *   `ButtonVariant.Text`'tir: yüzeyi yoktur, bir araç çubuğundaki işler içindir.
 * - **Beş boyut.** `size` düğmenin kenarını ve ikonunun boyutunu birlikte seçer: düğme 24dp'den 56dp'ye, ikonu
 *   16dp'den 32dp'ye.
 * - **Dokunma hedefi.** Düğmenin çevresinde en küçük dokunma hedefi kadar (48dp) yer ayrılır: küçük çizilen düğmeye de
 *   parmakla basılır.
 * - **Şekil.** Tam yuvarlaktır; `shape` temanın şekillerinden birini ya da herhangi bir `Shape`'i verir.
 * - **Açıklama.** `contentDescription` ekran okuyucunun okuduğu addır ve işi söyler, ikonu değil: "Kapat", "çarpı"
 *   değil.
 * - **Açıklamasız düğme.** Null yalnızca, ekran okuyucunun ve klavyenin zaten ulaştığı bir şeyin yaptığını yineleyen
 *   düğmeye verilir. Öyle bir düğme okuyucudan gizlenir ve klavyeyle üstünde durulmaz; parmak ve fare ona yine basar.
 * - **Kendi içeriği.** İkon yerine içerik alan ikinci bir `PantrixIconButton` vardır: rozetli bir ikon, hareketli bir
 *   ikon. Okuyucu yalnızca açıklamayı duyar.
 * - **Renkler.** `colors` varsayılan olarak varyantın `primary` rolündeki renkleridir, `Destructive`'te `danger`
 *   rolündeki; `PantrixColor.buttonColors(variant)` başka bir rolde, `ButtonColors` tamamen kendi renginde verir.
 * - **Devre dışı.** `enabled = false` düğmeyi soluk çizer ve düğme basış almaz. Dolgusu olmayan varyant devre dışıyken
 *   de dolgusuz kalır.
 */
@DemoPage(
    DemoComponent.IconButton,
    api = [
        "PantrixIconButton",
        "ButtonVariant",
        "ButtonSize",
        "ButtonColors",
        "ButtonVariant.colors",
        "PantrixColor.buttonColors",
        "IconButtonStyle",
        "IconButtonSizeStyle"
    ]
)
internal object IconButtonDemo

/**
 * En az yazılan hâli: bir ikon, ne yaptığını söyleyen bir açıklama ve basılınca olacak iş. Varyantı `Text`, boyutu
 * `Medium`'dur: dolgusuz, 40dp'lik yuvarlak bir düğme.
 *
 * Düğmeye bas: altındaki satır kaç kez basıldığını söyler. Dolgusu olmadığı için düğmenin yuvarlağı basılıyken ve
 * klavye odağı üstündeyken görünür.
 */
@DemoExample(DemoComponent.IconButton, "En yalın hâli")
@Composable
internal fun IconButtonPlain() {
    var refreshed by rememberSaveable { mutableIntStateOf(0) }
    PantrixIconButton(
        imageVector = PantrixIcons.Refresh,
        contentDescription = "Yenile",
        onClick = { refreshed += 1 },
        tagKey = "refresh"
    )
    PantrixText(
        text = "$refreshed kez yenilendi",
        color = PantrixTheme.colors.textSecondary,
        tagKey = "refreshed"
    )
}

/**
 * `variant` düğmenin renklerini seçer; altısı da `PantrixButton`'ın varyantlarıdır. `Solid` ekrandaki ana iştir,
 * `Outline`, `Soft` ve `Subtle` ikincil işlerdir, `Destructive` geri alınamayan işi söyler.
 *
 * Varsayılan `Text`'tir: yüzeyi yoktur, yalnızca ikonu çizilir. Bir araç çubuğundaki işler içindir.
 */
@DemoExample(DemoComponent.IconButton, "Varyantlar")
@Composable
internal fun IconButtonVariants() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        ButtonVariant.entries.forEach { variant ->
            PantrixIconButton(
                imageVector = PantrixIcons.Star,
                contentDescription = "${variant.name} varyantında düğme",
                onClick = {},
                variant = variant,
                tagKey = "variant_${variant.name}"
            )
        }
    }
}

/**
 * `size` beş boyuttan birini seçer: düğme 24, 32, 40, 48 ve 56 dp'lik bir karedir, ikonu 16, 20, 24, 28 ve 32 dp.
 * Varsayılan `Medium`'dur. Aynı boyuttaki bir `PantrixButton` ile yan yana durduğunda ikisi aynı yüksekliktedir.
 *
 * Küçük düğmelerin çevresindeki boşluk dokunma hedefidir: düğme küçük çizilir ama en küçük dokunma hedefi kadar,
 * 48dp, yer tutar.
 */
@DemoExample(DemoComponent.IconButton, "Boyutlar")
@Composable
internal fun IconButtonSizes() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        ButtonSize.entries.forEach { size ->
            PantrixIconButton(
                imageVector = PantrixIcons.Plus,
                contentDescription = "${size.name} boyutunda düğme",
                onClick = {},
                variant = ButtonVariant.Soft,
                size = size,
                tagKey = "size_${size.name}"
            )
        }
    }
}

/**
 * İkon düğmesi tam yuvarlaktır. `shape` onu değiştirir: ikinci düğme temanın orta yuvarlaklığında (`shapes.md`),
 * üçüncüsü köşeli (`shapes.none`).
 *
 * `style` düğmenin ölçülerini değiştirir: ikon düğmesinin kendi stili `IconButtonStyle`'dır, metin düğmelerinin
 * `ButtonStyle`'ından ayrı. Son düğme yine `Medium`'dur, ama ikonu ölçeğin `xl`'i (24dp) yerine `md`'si (16dp)
 * çizildi. Yalnızca verilen alan değişir, gerisi temanın stilinden gelir.
 */
@DemoExample(DemoComponent.IconButton, "Şekil ve stil")
@Composable
internal fun IconButtonShapeAndStyle() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixIconButton(
            imageVector = PantrixIcons.Folder,
            contentDescription = "Tam yuvarlak düğme",
            onClick = {},
            variant = ButtonVariant.Soft,
            tagKey = "pill"
        )
        PantrixIconButton(
            imageVector = PantrixIcons.Folder,
            contentDescription = "Az yuvarlak düğme",
            onClick = {},
            variant = ButtonVariant.Soft,
            shape = PantrixTheme.shapes.md,
            tagKey = "rounded"
        )
        PantrixIconButton(
            imageVector = PantrixIcons.Folder,
            contentDescription = "Köşeli düğme",
            onClick = {},
            variant = ButtonVariant.Soft,
            shape = PantrixTheme.shapes.none,
            tagKey = "square"
        )
        PantrixIconButton(
            imageVector = PantrixIcons.Folder,
            contentDescription = "Küçük ikonlu düğme",
            onClick = {},
            variant = ButtonVariant.Soft,
            style = IconButtonStyle(medium = IconButtonSizeStyle(iconSize = IconSizeRole.Medium)),
            tagKey = "small_icon"
        )
    }
}

/**
 * `enabled = false` düğmeyi soluk çizer ve düğme basış almaz. Dolgusu olan varyant temanın devre dışı dolgusunu
 * alır; dolgusu olmayan `Text` ve `Outline` devre dışıyken de dolgusuz kalır, gri bir şekle dönüşmez.
 */
@DemoExample(DemoComponent.IconButton, "Devre dışı")
@Composable
internal fun IconButtonDisabled() {
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        listOf(ButtonVariant.Text, ButtonVariant.Outline, ButtonVariant.Soft, ButtonVariant.Solid).forEach { variant ->
            PantrixIconButton(
                imageVector = PantrixIcons.Calendar,
                contentDescription = "Takvime ekle",
                onClick = {},
                variant = variant,
                enabled = false,
                tagKey = "disabled_${variant.name}"
            )
        }
    }
}

/**
 * Bir varyantın renkleri temanın `primary` rolünden gelir, `Destructive`'inkiler `danger` rolünden.
 * `PantrixColor.buttonColors(variant)` aynı varyantı başka bir rolde verir: ilk iki düğme `success` ve `danger`
 * rolünde.
 *
 * Son düğmenin rengi temanın hiçbir rolünde yok: `ButtonColors` dolguyu ve ikonun rengini doğrudan alır. İkon rengi
 * ayrıca verilmez: düğmenin içerik rengini kendiliğinden alır.
 */
@DemoExample(DemoComponent.IconButton, "Başka bir rolde ve kendi renginde")
@Composable
internal fun IconButtonRolesAndOwnColors() {
    val colors = PantrixTheme.colors
    val own = ownColors()
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixIconButton(
            imageVector = PantrixIcons.Check,
            contentDescription = "Onayla",
            onClick = {},
            colors = colors.success.buttonColors(ButtonVariant.Soft),
            tagKey = "approve"
        )
        PantrixIconButton(
            imageVector = PantrixIcons.Close,
            contentDescription = "Reddet",
            onClick = {},
            colors = colors.danger.buttonColors(ButtonVariant.Outline),
            tagKey = "reject"
        )
        PantrixIconButton(
            imageVector = PantrixIcons.Star,
            contentDescription = "Koleksiyona ekle",
            onClick = {},
            colors = ButtonColors(container = own.color, content = own.onColor),
            tagKey = "own_colors"
        )
    }
}

/**
 * İkon yerine içerik alan `PantrixIconButton`: burada köşesinde rozet olan bir ikon. İçerik düğmenin içerik rengiyle
 * çizilir.
 *
 * Düğmenin içindekiler, açıklamanın söylediği şeyin resmidir: ekran okuyucu yalnızca açıklamayı duyar. Bu yüzden
 * rozetin sayısı açıklamaya yazılır, "Gelen kutusu, 3 okunmamış"; rozetin kendisi okunmaz. "Yeni mesaj" sayıyı
 * artırır, ikon düğmesine basmak sıfırlar.
 */
@DemoExample(DemoComponent.IconButton, "Kendi içeriği: rozetli ikon")
@Composable
internal fun IconButtonOwnContent() {
    var unread by rememberSaveable { mutableIntStateOf(3) }
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixIconButton(
            contentDescription = if (unread > 0) "Gelen kutusu, $unread okunmamış" else "Gelen kutusu",
            onClick = { unread = 0 },
            tagKey = "inbox"
        ) {
            PantrixBadgedBox(badge = { if (unread > 0) PantrixBadge(count = unread) }) {
                PantrixIcon(imageVector = PantrixIcons.Inbox, contentDescription = null)
            }
        }
        PantrixButton(
            text = "Yeni mesaj",
            onClick = { unread += 1 },
            variant = ButtonVariant.Outline,
            size = ButtonSize.Small,
            tagKey = "new_message"
        )
    }
}

/**
 * `contentDescription = null` yalnızca, başka bir şeyin zaten yaptığını yineleyen düğmeye verilir. Burada kartın
 * tamamı basılır ve siparişi açar; sonundaki ok aynı işi yapar ve yalnızca gözle görene bir işarettir.
 *
 * Böyle bir düğme ekran okuyucudan gizlenir ve klavyeyle üstünde durulmaz: okuyucunun hiç okumayacağı bir yerde
 * odağın durması, hiç durmamasından kötüdür. Parmak ve fare ona yine basar. Bir işe giden tek yol olan düğmenin her
 * zaman bir açıklaması olur.
 */
@DemoExample(DemoComponent.IconButton, "Açıklaması olmayan düğme")
@Composable
internal fun IconButtonWithoutADescription() {
    var opened by rememberSaveable { mutableIntStateOf(0) }
    PantrixCard(
        modifier = Modifier.widthIn(max = 360.dp),
        variant = CardVariant.Outlined,
        onClick = { opened += 1 },
        tagKey = "order"
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                PantrixText(text = "Sipariş 8F2A-19C4", style = PantrixTheme.typography.callout)
                PantrixText(text = "Yarın teslim edilecek", color = PantrixTheme.colors.textSecondary)
            }
            PantrixIconButton(
                imageVector = PantrixIcons.ChevronForward,
                contentDescription = null,
                onClick = { opened += 1 },
                tagKey = "open_order"
            )
        }
    }
    PantrixText(
        text = "Sipariş $opened kez açıldı",
        color = PantrixTheme.colors.textSecondary,
        tagKey = "order_opened"
    )
}

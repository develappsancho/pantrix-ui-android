package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonSizeStyle
import com.pantrixui.android.components.elements.button.ButtonStyle
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.button.buttonColors
import com.pantrixui.android.components.elements.divider.DividerDash
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.overlay.snackbar.LocalPantrixSnackbars
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Bir işi başlatan düğme: kaydet, gönder, sil. Bir ekranın en çok basılan bileşenidir ve Android'in ölçüleriyle
 * çizilir: köşeleri tam yuvarlaktır.
 *
 * - **Altı varyant.** `variant` düğmenin ne kadar öne çıktığını söyler: ekrandaki tek ana iş `Solid`, ikincil işler
 *   `Outline`, `Soft` ve `Subtle`, üçüncül işler `Text`, geri alınamayan iş `Destructive`.
 * - **Beş boyut.** `size` yüksekliği, iç boşluğu ve etiketin yazı stilini birlikte seçer: 24dp'den 56dp'ye, 8'er dp
 *   arayla. Yükseklik en az yüksekliktir: sistemin yazı boyutu büyütülünce düğme etiketiyle birlikte uzar. Bir tema her
 *   boyutun etiketini `ButtonSizeStyle`'ın `labelRole`'üyle temanın başka bir basamağına, `labelWeight`'iyle başka bir
 *   kalınlığa taşır.
 * - **İkonlar.** `leadingIcon` etiketin önünde, `trailingIcon` arkasında durur ve etiketin rengini alır.
 * - **Yükleniyor.** `loading` öndeki ikonun yerine bir spinner koyar ve iş bitene kadar basışları durdurur.
 * - **Satır içi.** `inline` düğmeyi bir satırdaki kelimeler kadar alçak, yanlarında boşluksuz çizer: bir kod alanının
 *   altındaki "Yeniden gönder" ya da bir kartın üstündeki "← Geri". Düzende dokunma hedefi ayırmaz; parmak onu
 *   çevresindeki boşluktan bulur.
 * - **Form.** `form` verilen düğmeye basılınca önce form doğrulanır: bir alan geçersizken `onClick` çağrılmaz, o alan
 *   odağı alır. Form gönderilirken düğme kendiliğinden yükleniyor görünür.
 * - **Her rolde.** Varsayılan renk temanın `primary` rolüdür, `Destructive`'te `danger` rolü;
 *   `PantrixColor.buttonColors(variant)` aynı varyantı başka bir rolde, `ButtonColors` tamamen kendi renginde verir.
 * - **Kendi içeriği.** Etiket yerine bir içerik alan ikinci bir `PantrixButton` vardır: bir sayaç, iki satır, bir
 *   rozet. Onda `contentDescription` zorunludur.
 * - **Erişilebilirlik.** `contentDescription` etiketin yerine okunur, ardından değil: yalnızca etiket düğmenin ne
 *   yaptığını söylemiyorsa verilir, "+" gibi.
 */
@DemoPage(
    DemoComponent.Button,
    api = [
        "PantrixButton",
        "ButtonVariant",
        "ButtonSize",
        "ButtonColors",
        "ButtonVariant.colors",
        "PantrixColor.buttonColors",
        "ButtonStyle",
        "ButtonSizeStyle"
    ]
)
internal object ButtonDemo

/**
 * `variant` düğmenin rengini ve ne kadar öne çıktığını seçer. Bir ekranda tek bir `Solid` olur: göz önce ona gider.
 * `Outline`, `Soft` ve `Subtle` ikincil işlerdir; `Text` bir yüzeyi olmayan üçüncül iştir, "Vazgeç" gibi.
 * `Destructive` geri alınamayan işi söyler ve bir dialog'un tek düğmesi olmaz.
 */
@DemoExample(DemoComponent.Button, "Varyantlar")
@Composable
internal fun ButtonVariants() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        ButtonVariant.entries.forEach { variant ->
            PantrixButton(text = variant.name, onClick = {}, variant = variant, tagKey = "variant_${variant.name}")
        }
    }
}

/**
 * `size` beş yükseklikten birini seçer: 24, 32, 40, 48 ve 56 dp. Varsayılan `Medium`'dur. İki uç belirli yerler
 * içindir: `ExtraSmall` sık bir tablo satırında ya da bir alanın yanında, `ExtraLarge` bir telefon ekranının etrafında
 * kurulduğu tek işte.
 *
 * Yükseklik düğmenin en az yüksekliğidir. Sistemin yazı boyutu büyütülünce etiket düğmeden uzun olursa düğme onunla
 * birlikte uzar ve etiket kesilmez.
 */
@DemoExample(DemoComponent.Button, "Boyutlar")
@Composable
internal fun ButtonSizes() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        ButtonSize.entries.forEach { size ->
            PantrixButton(
                text = size.name,
                onClick = {},
                variant = ButtonVariant.Outline,
                size = size,
                tagKey = "size_${size.name}"
            )
        }
    }
}

/**
 * `leadingIcon` etiketin önünde, `trailingIcon` arkasında durur. İkonun rengi verilmez: düğmenin içerik rengini
 * kendiliğinden alır. Süs olduğu için `contentDescription`'ı null'dır; ekran okuyucu yalnızca etiketi okur.
 */
@DemoExample(DemoComponent.Button, "İkonlu düğmeler")
@Composable
internal fun ButtonIcons() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixButton(
            text = "Yeni klasör",
            onClick = {},
            leadingIcon = { PantrixIcon(imageVector = PantrixIcons.Folder, contentDescription = null) },
            tagKey = "new_folder"
        )
        PantrixButton(
            text = "Devam et",
            onClick = {},
            variant = ButtonVariant.Soft,
            trailingIcon = { PantrixIcon(imageVector = PantrixIcons.ArrowForward, contentDescription = null) },
            tagKey = "continue"
        )
        PantrixButton(
            text = "Yenile",
            onClick = {},
            variant = ButtonVariant.Outline,
            leadingIcon = { PantrixIcon(imageVector = PantrixIcons.Refresh, contentDescription = null) },
            tagKey = "refresh"
        )
    }
}

/**
 * `loading` öndeki ikonun yerine bir spinner koyar ve iş bitene kadar basışları durdurur: aynı iş iki kez başlamaz.
 * "Kaydet"e bas: iki saniye yükleniyor görünür, sonra uygulamanın snackbar'ı haber verir.
 *
 * `enabled = false` düğmeyi soluk çizer ve düğme basış almaz. İkisi aynı şey değildir: yüklenen düğme bir işin
 * sürdüğünü, devre dışı olan işin şu an yapılamayacağını söyler.
 */
@DemoExample(DemoComponent.Button, "Yükleniyor ve devre dışı")
@Composable
internal fun ButtonLoadingAndDisabled() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    val save: () -> Unit = {
        scope.launch {
            saving = true
            delay(SAVE_MILLIS)
            saving = false
            snackbars?.show(message = "Kaydedildi")
        }
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixButton(text = "Kaydet", onClick = save, loading = saving, tagKey = "save")
        PantrixButton(text = "Yükleniyor", onClick = {}, variant = ButtonVariant.Outline, loading = true, tagKey = "loading_outline")
        PantrixButton(text = "Devre dışı", onClick = {}, enabled = false, tagKey = "disabled")
        PantrixButton(text = "Devre dışı", onClick = {}, variant = ButtonVariant.Outline, enabled = false, tagKey = "disabled_outline")
    }
}

/**
 * `inline` düğmeyi bir satırdaki kelimeler yapar: etiketi ve ikonu kadar alçaktır, yanlarında boşluk yoktur, böylece
 * kelimeleri yanındaki metnin durduğu yerde durur. Düzende dokunma hedefi ayırmaz, sonraki satırı itmez: Compose, bir
 * parmağın istediğinden küçük bir hedefe çevresindeki dokunuşu da verir. Varyantı bir metin düğmesininkidir, `size`
 * etiketinin yazısını seçer; `loading` onda da çalışır.
 */
@DemoExample(DemoComponent.Button, "Satır içi")
@Composable
internal fun ButtonInline() {
    var sending by remember { mutableStateOf(false) }
    LaunchedEffect(sending) {
        if (sending) {
            delay(SAVE_MILLIS)
            sending = false
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixButton(
            text = "Geri",
            onClick = {},
            variant = ButtonVariant.Text,
            size = ButtonSize.Small,
            leadingIcon = { PantrixIcon(imageVector = PantrixIcons.ArrowBack, contentDescription = null) },
            inline = true,
            tagKey = "inline_back"
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)
        ) {
            PantrixText(text = "Kod gelmedi mi?", style = PantrixTheme.typography.footnote)
            PantrixButton(
                text = "Yeniden gönder",
                onClick = { sending = true },
                variant = ButtonVariant.Text,
                size = ButtonSize.Small,
                loading = sending,
                inline = true,
                tagKey = "inline_resend"
            )
        }
    }
}

/**
 * `fullWidth` düğmeyi bulunduğu yerin genişliğine yayar: bir formun altındaki gönder düğmesi, bir sheet'in iki düğmesi.
 * Burada sütun en fazla 360dp'dir, düğmeler onu doldurur.
 */
@DemoExample(DemoComponent.Button, "Tam genişlik")
@Composable
internal fun ButtonFullWidth() {
    Column(
        modifier = Modifier.widthIn(max = 360.dp),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixButton(text = "Siparişi tamamla", onClick = {}, size = ButtonSize.Large, fullWidth = true, tagKey = "complete_order")
        PantrixButton(text = "Alışverişe dön", onClick = {}, variant = ButtonVariant.Text, fullWidth = true, tagKey = "back_to_shop")
    }
}

/**
 * Bir varyantın renkleri temanın `primary` rolünden gelir, `Destructive`'inkiler `danger` rolünden.
 * `PantrixColor.buttonColors(variant)` aynı varyantı başka bir rolde verir: üst satır `success` rolünde dört varyant.
 *
 * Alt satırdaki düğmenin rengi temanın hiçbir rolünde yok: `ButtonColors` dolguyu, içeriğin rengini ve istenirse
 * kenarı doğrudan alır.
 */
@DemoExample(DemoComponent.Button, "Başka bir rolde ve kendi renginde")
@Composable
internal fun ButtonRolesAndOwnColors() {
    val success = PantrixTheme.colors.success
    val own = ownColors()
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        listOf(ButtonVariant.Solid, ButtonVariant.Soft, ButtonVariant.Outline, ButtonVariant.Text).forEach { variant ->
            PantrixButton(
                text = "Onayla",
                onClick = {},
                colors = success.buttonColors(variant),
                tagKey = "confirm_${variant.name.lowercase()}"
            )
        }
    }
    PantrixButton(
        text = "Kampanyaya katıl",
        onClick = {},
        colors = ButtonColors(container = own.color, content = own.onColor),
        tagKey = "own_colors"
    )
}

/**
 * `shape` tek bir düğmenin köşelerini değiştirir: temanın şekillerinden biri ya da herhangi bir `Shape`. `style` ise
 * düğmenin geometrisini ve etiketinin yazısını değiştirir: burada `pressedScale` ile basılıyken küçülen bir düğme ve
 * `ButtonSizeStyle(labelWeight = FontWeight.Bold)` ile etiketi kalın yazılan bir düğme. Yalnızca verilen alanlar
 * değişir, gerisi temanın ve bileşenin kendi stilinden gelir.
 *
 * `ButtonStyle(borderDash = …)` kenarı olan bir düğmenin kenarını kesik çizer: bir listenin altında yeni bir şey
 * ekleyen, tam genişlikte "Adım ekle" gibi.
 */
@DemoExample(DemoComponent.Button, "Şekil ve stil")
@Composable
internal fun ButtonShapeAndStyle() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixButton(text = "Köşeli", onClick = {}, shape = PantrixTheme.shapes.none, tagKey = "square")
        PantrixButton(text = "Az yuvarlak", onClick = {}, shape = PantrixTheme.shapes.sm, tagKey = "rounded")
        PantrixButton(text = "Tam yuvarlak", onClick = {}, shape = PantrixTheme.shapes.full, tagKey = "pill")
        PantrixButton(
            text = "Basınca küçülür",
            onClick = {},
            variant = ButtonVariant.Soft,
            style = ButtonStyle(pressedScale = 0.94f),
            tagKey = "press_scale"
        )
        PantrixButton(
            text = "Kalın etiket",
            onClick = {},
            variant = ButtonVariant.Outline,
            style = ButtonStyle(medium = ButtonSizeStyle(labelWeight = FontWeight.Bold)),
            tagKey = "bold_label"
        )
    }
    PantrixButton(
        text = "Adım ekle",
        onClick = {},
        variant = ButtonVariant.Outline,
        fullWidth = true,
        style = ButtonStyle(borderDash = DividerDash(dash = 4.dp, gap = 3.dp)),
        tagKey = "add_step"
    )
}

/**
 * Etiket yerine içerik alan `PantrixButton`: içerik bir satırdır (`RowScope`) ve düğmenin içerik rengiyle çizilir.
 * Burada etiketin yanında basıldıkça artan bir sayaç var.
 *
 * Bu biçimde `contentDescription` zorunludur: düğmenin içinde ne olursa olsun ekran okuyucu tek bir cümle okur,
 * "Beğen, 12 beğeni".
 */
@DemoExample(DemoComponent.Button, "Kendi içeriği")
@Composable
internal fun ButtonOwnContent() {
    var likes by rememberSaveable { mutableIntStateOf(12) }
    PantrixButton(
        onClick = { likes += 1 },
        contentDescription = "Beğen, $likes beğeni",
        variant = ButtonVariant.Soft,
        tagKey = "like"
    ) {
        PantrixIcon(imageVector = PantrixIcons.Star, contentDescription = null)
        PantrixText(text = "Beğen")
        PantrixText(text = likes.toString(), style = PantrixTheme.typography.footnote)
    }
}

/**
 * `form` verilen düğme formun gönder düğmesidir. Basılınca önce form doğrulanır: alan boşken `onClick` çağrılmaz,
 * alan hatasını gösterir ve odağı alır. Geçerliyse `form.submit` çalışır ve o sürerken düğme kendiliğinden yükleniyor
 * görünür: `loading` ayrıca verilmez.
 *
 * Alanı boş bırakıp "Davet et"e bas, sonra bir ad yazıp yeniden dene.
 */
@DemoExample(DemoComponent.Button, "Bir formu gönderen düğme")
@Composable
internal fun ButtonSubmitsAForm() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    val form = rememberFormState()
    Column(
        modifier = Modifier.widthIn(max = 360.dp),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        PantrixTextField(
            field = form.field("name", initial = "", Rules.notBlank("Davet edilecek kişinin adını yazın")),
            modifier = Modifier.fillMaxWidth(),
            form = form,
            label = "Ad"
        )
        PantrixButton(
            text = "Davet et",
            onClick = {
                scope.launch {
                    var sent = false
                    form.submit {
                        delay(SAVE_MILLIS)
                        sent = true
                    }
                    // `show` snackbar kapanınca döner: `submit`'in içinde beklenirse düğme o ana kadar yüklenir.
                    if (sent) snackbars?.show(message = "Davet gönderildi")
                }
            },
            form = form,
            tagKey = "invite"
        )
    }
}

private const val SAVE_MILLIS = 2_000L

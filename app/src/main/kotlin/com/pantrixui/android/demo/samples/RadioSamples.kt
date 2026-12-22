package com.pantrixui.android.demo.samples

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.radiobutton.PantrixRadioButton
import com.pantrixui.android.components.elements.radiobutton.PantrixRadioGroup
import com.pantrixui.android.components.elements.radiobutton.RadioColors
import com.pantrixui.android.components.elements.radiobutton.RadioOption
import com.pantrixui.android.components.elements.radiobutton.RadioStyle
import com.pantrixui.android.components.elements.selection.ControlPosition
import com.pantrixui.android.components.overlay.snackbar.LocalPantrixSnackbars
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.launch

/**
 * Birkaç seçenekten biri: bir halka ve yanındaki etiket. Neredeyse her zaman `PantrixRadioGroup` ile kullanılır: grup
 * seçenekleri dizer, ok tuşlarıyla seçimi taşır ve bir formun alanına bağlanır. `PantrixRadioButton` tek başına,
 * grubun kuramayacağı bir düzen içindir: her seçeneğin bir kart olduğu bir liste gibi.
 *
 * Grup kendiliğinden bir şey seçmez: `selected` hangi değeri söylüyorsa o seçilidir. Basış ve ok tuşları, istenen
 * seçeneğin değerini `onSelect` ile bildirir; seçimi çağıran tutar.
 *
 * - **Seçenekler.** Bir seçenek bir `RadioOption`'dır: değeri, etiketi, etiketin altında ne olduğunu söyleyen metni,
 *   seçilebilir olup olmadığı ve otomasyon anahtarı.
 * - **Alt alta ya da yan yana.** `orientation` seçenekleri alt alta (`Orientation.Vertical`, varsayılan) ya da yan
 *   yana dizer (`Orientation.Horizontal`): satıra sığdığı kadarı yan yana durur, kalanı alt satıra geçer.
 * - **Klavye.** Takılı bir klavyede grup Tab için tek duraktır: odak seçili seçeneğe, hiçbiri seçili değilken
 *   seçilebilen ilk seçeneğe gelir. Ok tuşları sonraki ve önceki seçeneği seçer, sondan başa döner ve seçilemeyeni
 *   atlar; sağdan sola düzende sol ve sağ yer değiştirir.
 * - **Tek hedef.** Halka, etiket ve altındaki metin tek bir hedeftir: yazıya basmak da seçer. Halka ne kadar küçük
 *   olursa olsun satır, 48dp'lik dokunma hedefi kadar yer tutar.
 * - **Hata.** `error` halkaları ve grubun altındaki metni temanın `danger` rolüne çevirir; hatayı TalkBack'e grup,
 *   bir kez söyler.
 * - **Form.** `field` alan `PantrixRadioGroup` seçimini, hatasını ve adını formun alanından alır. Yapılması zorunlu
 *   bir seçim, null ile başlayan bir alan ve `Rules.required` ile kurulur.
 * - **Devre dışı ve salt okunur.** `RadioOption(enabled = false)` tek bir seçeneği, grubun `enabled = false`'u hepsini
 *   kapatır. `onClick`'i null olan `PantrixRadioButton` salt okunurdur: basış ve odak almaz, seçili olduğunu söyler.
 * - **Kendi renkleri ve stil.** `RadioColors` seçili ve seçili olmayan halkanın rengini, `RadioStyle` halkanın ve
 *   içindeki noktanın boyunu ve çizgi kalınlığını verir. Halka 20dp, noktası 10dp, çizgisi 2dp'dir.
 * - **Halka sonda.** `controlPosition = ControlPosition.End` halkayı etiketin sonuna koyar; alt alta bir grupta
 *   seçenekler grubun genişliğini alır ve halkalar bir sütunda durur.
 * - **Ekran okuyucu.** Her seçenek, seçili olup olmadığını söyleyen bir radyo düğmesidir; grubun adı `label`'dır. Tek
 *   başına kullanılan düğmeler `Modifier.selectableGroup()` içine alınır ki tek bir seçim olarak duyulsun.
 * - **Hareket.** Seçilen halkanın noktası büyür ve halka onunla birlikte `primary` rengine döner. Hareketin
 *   azaltıldığı temada ikisi de bir anda olur.
 */
@DemoPage(
    DemoComponent.RadioButton,
    api = ["PantrixRadioButton", "PantrixRadioGroup", "RadioOption", "RadioStyle", "RadioColors"]
)
internal object RadioButtonDemo

/**
 * `PantrixRadioGroup` seçenekleri `label`'ın altında alt alta dizer, en altına `supportingText`'i yazar. Her seçenek
 * bir `RadioOption`'dır; burada her birinin altında ne anlama geldiği yazar. "Mağazadan teslim" seçilemez
 * (`enabled = false`): basılmaz ve ok tuşları onu atlar.
 *
 * Takılı bir klavyeyle dene: Tab gruba bir kez girer ve seçili seçenekte durur. Aşağı ve yukarı ok seçimi ve odağı
 * birlikte taşır, sondan başa döner.
 */
@DemoExample(DemoComponent.RadioButton, "Bir grup ve seçenekleri", uses = ["DELIVERIES"])
@Composable
internal fun RadioButtonGroupOfOptions() {
    var delivery by rememberSaveable { mutableStateOf("standard") }
    PantrixRadioGroup(
        options = DELIVERIES,
        selected = delivery,
        onSelect = { delivery = it },
        label = "Teslimat",
        supportingText = "Sipariş kargoya verilene kadar değiştirebilirsiniz",
        tagKey = "delivery"
    )
}

/**
 * `orientation = Orientation.Horizontal` seçenekleri yan yana dizer: satıra sığdığı kadarı yan yana durur, kalanı alt
 * satıra geçer. Halkalar, altlarında bir metin olsun olmasın, etiketlerinin ilk satırında hizalanır.
 *
 * Sol ve sağ ok da seçimi taşır; sağdan sola düzende yönleri değişir. Aşağı ve yukarı ok iki dizilişte de sonraki ve
 * önceki seçenektir.
 */
@DemoExample(DemoComponent.RadioButton, "Yan yana")
@Composable
internal fun RadioButtonSideBySide() {
    var digest by rememberSaveable { mutableStateOf("weekly") }
    PantrixRadioGroup(
        options = listOf(
            RadioOption("daily", "Her gün", tagKey = "daily"),
            RadioOption("weekly", "Haftada bir", tagKey = "weekly"),
            RadioOption("monthly", "Ayda bir", tagKey = "monthly"),
            RadioOption("never", "Hiç", tagKey = "never")
        ),
        selected = digest,
        onSelect = { digest = it },
        orientation = Orientation.Horizontal,
        label = "Özet e-postası",
        tagKey = "digest"
    )
}

/**
 * `field` alan `PantrixRadioGroup` bir formun alanına bağlıdır: seçimini, hatasını ve adını alandan alır. Yapılması
 * zorunlu bir seçim böyle kurulur: alan null ile başlar ve `Rules.required` taşır. Alanın kimliği otomasyon
 * anahtarıdır: grup `RadioGroup_size`'dır, seçenekleri onun içinde adlandırılır.
 *
 * Beden seçmeden "Sepete ekle"ye bas: kuralın mesajı yardım metninin yerine geçer, halkalar hata rengine döner ve odak
 * gruba gider. Bedenler yan yana dizildi; tükenen "XL" seçilemez.
 */
@DemoExample(DemoComponent.RadioButton, "Bir forma bağlı beden seçimi", uses = ["SIZES"])
@Composable
internal fun RadioButtonInAForm() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    val form = rememberFormState()
    PantrixRadioGroup(
        field = form.field<String?>("size", initial = null, Rules.required("Devam etmek için bir beden seçin")),
        options = SIZES,
        orientation = Orientation.Horizontal,
        label = "Beden",
        supportingText = "Kalıbı dardır; arada kaldıysanız bir büyüğünü seçin"
    )
    PantrixButton(
        text = "Sepete ekle",
        onClick = {
            scope.launch { form.submit { snackbars?.show(message = "Sepete eklendi", tagKey = "added_to_cart") } }
        },
        form = form,
        tagKey = "add_to_cart"
    )
}

/**
 * `error` halkaları ve grubun altındaki metni temanın `danger` rolüne çevirir; TalkBack'e girdinin geçersiz olduğunu
 * grup, bir kez söyler. Seçeneklerin altındaki metinler rengini korur: onlar seçeneğin ne olduğunu söyler, neyin
 * yanlış olduğunu değil.
 *
 * Burada hatayı örnek kendisi hesaplar: hiçbiri seçili değilken `error` true'dur. Birini seç: halkalar ve alttaki
 * metin eski hâline döner.
 */
@DemoExample(DemoComponent.RadioButton, "Hata")
@Composable
internal fun RadioButtonError() {
    var invoice by rememberSaveable { mutableStateOf<String?>(null) }
    PantrixRadioGroup(
        options = listOf(
            RadioOption("personal", "Bireysel", supportingText = "Fatura adınıza kesilir", tagKey = "personal"),
            RadioOption("company", "Kurumsal", supportingText = "Vergi numarası istenir", tagKey = "company")
        ),
        selected = invoice,
        onSelect = { invoice = it },
        label = "Fatura türü",
        supportingText = if (invoice == null) "Devam etmek için bir tür seçin" else "Sonradan değiştirebilirsiniz",
        error = invoice == null,
        tagKey = "invoice"
    )
}

/**
 * Grubun `enabled = false`'u her seçeneği kapatır; etiket ve yardım metni de devre dışı yazı rengiyle yazılır. Hangi
 * seçeneğin seçili olduğu yine görünür.
 *
 * `onClick = null` verilen `PantrixRadioButton` salt okunurdur: basış ve odak almaz, renkleri değişmez, adını ve
 * seçili olduğunu yine söyler.
 */
@DemoExample(DemoComponent.RadioButton, "Devre dışı ve salt okunur")
@Composable
internal fun RadioButtonDisabledAndReadOnly() {
    PantrixRadioGroup(
        options = listOf(
            RadioOption("card", "Kart", tagKey = "card"),
            RadioOption("transfer", "Havale", tagKey = "transfer")
        ),
        selected = "card",
        onSelect = {},
        orientation = Orientation.Horizontal,
        enabled = false,
        label = "Ödeme",
        supportingText = "Devre dışı: kayıtlı kartınızla ödenecek",
        tagKey = "payment"
    )
    PantrixRadioButton(
        selected = true,
        onClick = null,
        label = "Salt okunur",
        supportingText = "Basılmaz; yalnızca neyin seçildiğini gösterir",
        tagKey = "read_only"
    )
}

/**
 * `PantrixRadioButton` tek başına, grubun kuramayacağı bir düzen içindir: burada her seçenek bir kartın içindedir.
 * Seçimi çağıran tutar: her düğme seçili olup olmadığını `selected` ile alır, basılınca `onClick` ile sorar.
 *
 * Düğmeler `Modifier.selectableGroup()` taşıyan bir sütunun içindedir: TalkBack onları tek bir seçim olarak duyar. Ok
 * tuşlarıyla gezmek grubun işidir, burada yoktur: her düğme Tab için ayrı bir duraktır.
 */
@DemoExample(DemoComponent.RadioButton, "Tek başına: kartların içinde")
@Composable
internal fun RadioButtonInCards() {
    var plan by rememberSaveable { mutableStateOf("monthly") }
    Column(
        modifier = Modifier.widthIn(max = 360.dp).selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixCard(modifier = Modifier.fillMaxWidth(), variant = CardVariant.Outlined) {
            PantrixRadioButton(
                selected = plan == "monthly",
                onClick = { plan = "monthly" },
                modifier = Modifier.fillMaxWidth(),
                label = "Aylık",
                supportingText = "Her ay yenilenir; istediğiniz zaman bırakabilirsiniz",
                tagKey = "plan_monthly"
            )
        }
        PantrixCard(modifier = Modifier.fillMaxWidth(), variant = CardVariant.Outlined) {
            PantrixRadioButton(
                selected = plan == "yearly",
                onClick = { plan = "yearly" },
                modifier = Modifier.fillMaxWidth(),
                label = "Yıllık",
                supportingText = "Yılda bir kez ödenir",
                tagKey = "plan_yearly"
            )
        }
    }
}

/**
 * `colors` grubun her seçeneğini boyar. Burada yalnızca seçili halkanın rengi verildi (`RadioColors(selected = …)`):
 * seçili halka ve noktası uygulamanın kendi morundadır, ötekiler temanın renginde kalır.
 *
 * Bu renkler seçilebilen ve hatasız bir halkanındır. Devre dışı bir seçenek ve hatalı bir grup, renk verilse de
 * temanın renkleriyle çizilir.
 */
@DemoExample(DemoComponent.RadioButton, "Kendi renkleri")
@Composable
internal fun RadioButtonOwnColors() {
    var wrapping by rememberSaveable { mutableStateOf("gift") }
    PantrixRadioGroup(
        options = listOf(
            RadioOption("plain", "Sade", tagKey = "plain"),
            RadioOption("gift", "Hediye paketi", tagKey = "gift")
        ),
        selected = wrapping,
        onSelect = { wrapping = it },
        orientation = Orientation.Horizontal,
        label = "Paket",
        supportingText = "Seçili halkanın rengi dışarıdan verildi; ötekiler temanın renginde",
        colors = RadioColors(selected = ownColors().color),
        tagKey = "wrapping"
    )
}

/**
 * `style` grubun her seçeneğinin halkasını değiştirir: `size` halkanın, `dotSize` içindeki noktanın boyudur,
 * `strokeWidth` halkanın çizgi kalınlığı. Yalnızca verilen alanlar değişir; gerisi temanın stilinden gelir.
 *
 * Buradaki halka 28dp, noktası 14dp, çizgisi 3dp'dir. Halkanın rengi stilin parçası değildir: o durumdan ve
 * `colors`'tan gelir.
 */
@DemoExample(DemoComponent.RadioButton, "Stil")
@Composable
internal fun RadioButtonOwnStyle() {
    var seat by rememberSaveable { mutableStateOf("window") }
    PantrixRadioGroup(
        options = listOf(
            RadioOption("window", "Cam kenarı", tagKey = "window"),
            RadioOption("aisle", "Koridor", tagKey = "aisle")
        ),
        selected = seat,
        onSelect = { seat = it },
        orientation = Orientation.Horizontal,
        label = "Koltuk",
        style = RadioStyle(size = 28.dp, dotSize = 14.dp, strokeWidth = 3.dp),
        tagKey = "seat"
    )
}

/**
 * Halkalar seçeneklerin sonunda (`controlPosition = ControlPosition.End`): alt alta seçenekler grubun genişliğini alır
 * ve halkalar grubun sonunda bir sütunda durur.
 */
@DemoExample(DemoComponent.RadioButton, "Halkalar sonda", uses = ["DELIVERIES"])
@Composable
internal fun RadioButtonAtTheEnd() {
    var delivery by rememberSaveable { mutableStateOf("standard") }
    PantrixRadioGroup(
        options = DELIVERIES,
        selected = delivery,
        onSelect = { delivery = it },
        modifier = Modifier.widthIn(max = 360.dp),
        label = "Teslimat",
        controlPosition = ControlPosition.End,
        tagKey = "delivery_end"
    )
}

/**
 * `labelStyle` etiketin yazısıdır; verilmezse temanın `label`'ı. Burada seçenekler birer model adıdır ve kodun yazısıyla
 * yazılır, seçili olanın adı `primary` renginde. Halka, yazı ne olursa olsun etiketin ilk satırında durur. Yazının
 * rengi, düğme etkinken etiketin rengidir; devre dışı bir düğme etiketini devre dışı renkte yazar.
 */
@DemoExample(DemoComponent.RadioButton, "Etiketin yazısı", uses = ["MODELS"])
@Composable
internal fun RadioButtonLabelStyle() {
    var model by rememberSaveable { mutableStateOf("sonnet") }
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
        MODELS.forEach { (key, name) ->
            PantrixRadioButton(
                selected = model == key,
                onClick = { model = key },
                label = name,
                labelStyle = PantrixTheme.typography.code.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (model == key) PantrixTheme.colors.primary.color else Color.Unspecified
                ),
                tagKey = key
            )
        }
    }
}

/** Teslimat seçenekleri: her birinin altında süresi yazar, sonuncusu seçilemez. */
private val DELIVERIES = listOf(
    RadioOption("standard", "Standart", supportingText = "Üç ila beş iş günü", tagKey = "standard"),
    RadioOption("express", "Hızlı", supportingText = "Ertesi iş günü", tagKey = "express"),
    RadioOption(
        value = "pickup",
        label = "Mağazadan teslim",
        supportingText = "Şehrinizde henüz yok",
        enabled = false,
        tagKey = "pickup"
    )
)

/** Bedenler: dar bir ekranda ikinci satıra taşacak kadar çok; tükenen beden seçilemez. */
private val SIZES = listOf("XS", "S", "M", "L", "XL", "XXL").map { size ->
    RadioOption(value = size.lowercase(), label = size, enabled = size != "XL", tagKey = size.lowercase())
}

/** Modeller: adları kodun yazısıyla yazılır. */
private val MODELS = listOf("sonnet" to "claude-sonnet-4-6", "haiku" to "claude-haiku-4-5")

/**
 * Yardım metninin kendi rengi (`supportingTextStyle`): saklanamayan bir anahtar isteyen sağlayıcının notu uyarı
 * renginde. Renk, düğme etkinken ve hatada değilken geçerlidir; devre dışı düğme onu devre dışı renkte yazar.
 */
@DemoExample(DemoComponent.RadioButton, "Yardımın rengi")
@Composable
internal fun RadioSupportingColor() {
    var provider by rememberSaveable { mutableStateOf("pantrix") }
    Column(Modifier.selectableGroup()) {
        PantrixRadioButton(
            selected = provider == "pantrix",
            onClick = { provider = "pantrix" },
            label = "Pantrix",
            supportingText = "Sunucunun kendi modeli",
            tagKey = "pantrix"
        )
        PantrixRadioButton(
            selected = provider == "other",
            onClick = { provider = "other" },
            label = "Dış sağlayıcı",
            supportingText = "Bu sunucunun saklayamadığı bir anahtar ister",
            supportingTextStyle = PantrixTheme.typography.footnote.copy(color = PantrixTheme.colors.warning.color),
            tagKey = "other"
        )
    }
}

package com.pantrixui.android.demo.samples

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.avatar.AvatarTone
import com.pantrixui.android.components.elements.avatar.PantrixAvatar
import com.pantrixui.android.components.elements.badge.BadgeTone
import com.pantrixui.android.components.elements.badge.PantrixBadge
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.divider.PantrixDivider
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.inputs.textfield.TextFieldColors
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.overlay.common.OverlayPresentation
import com.pantrixui.android.components.overlay.dialog.PantrixDialog
import com.pantrixui.android.components.overlay.popover.PantrixPopover
import com.pantrixui.android.components.overlay.popover.PopoverAlignment
import com.pantrixui.android.components.overlay.popover.PopoverStyle
import com.pantrixui.android.components.overlay.select.PantrixSelect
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
import com.pantrixui.android.foundation.token.typography.TypeRole
import kotlinx.coroutines.launch

/**
 * Bir listeden tek bir seçim: bir ülke, bir para birimi, bir plan. Kutusu bir metin alanının kutusudur: etiketi
 * üstünde, yardım ya da hata metni altında, sonunda bir ok. Kutuya basınca liste kutunun altında, kutuyla aynı
 * genişlikte açılır.
 *
 * Seçim bileşenin değil çağıranındır: `selected` verilir, `onSelect` yenisini ister. Bir seçeneğe basmak seçer ve
 * listeyi kapatır; dışına basmak, geri hareketi, Escape ve kutunun kaydırılıp görünmez olması yalnızca kapatır.
 *
 * Okunacak kadar kısa ya da aranmaya değer bir liste içindir. Hepsi birden görünmesi gereken iki üç seçenek için radyo
 * grubu ya da segment düğmesi, işler için menü, birden çok değer için `PantrixMultiSelect` kullanılır.
 *
 * - **Bir alanın kutusu.** `label`, `placeholder`, `supportingText` ve `error` bir metin alanındaki gibidir. Liste
 *   açıkken kutu odaklı bir alan gibi çizilir.
 * - **Seçili satır.** Seçili seçenek, satırının dolgusu ve sonundaki onay işaretiyle belli olur: yalnızca bir renkle
 *   değil. Liste, seçili satır görünür hâlde açılır.
 * - **Listenin yeri.** Liste kutunun altında açılır ve orada kalır: altındaki yere sığmıyorsa o yer kadar kısalır ve
 *   içinde kayar. Altında üç satırına yer yoksa kutunun üstünde açılır. Açıldıktan sonra, ekran klavyesi gelip yeri
 *   daraltsa da, bir satırına yer oldukça yerinde kalır.
 * - **Arama.** `searchable` listeye, seçenekleri etiketine göre daraltan bir arama alanı koyar; liste kalan satırlar
 *   kadar kısalır.
 * - **Seçenekler.** Bir `SelectOption` bir değer, bir etiket ve istenirse bir ikon taşır. `enabled = false` olan
 *   seçenek listede kalır ve okunur, ama seçilemez.
 * - **Gruplar ve not.** `SelectOption.group` seçenekleri gruplarının adı altında, listede kaç tane kaldığıyla birlikte
 *   toplar; grubun başı bir başlık olarak okunur ve klavye onu atlar. `footer` listenin altına sessiz renkte bir not
 *   koyar.
 * - **Klavye.** Takılı bir klavyede Enter ya da boşluk listeyi açar ve odak seçili satıra gelir. Oklar satırlar
 *   arasında gezer ve sondan başa döner, Home ve End ilk ve son satıra gider, Enter ve boşluk seçer. Liste kapanınca
 *   odak yine kutudadır.
 * - **Form.** `field` alan `PantrixSelect` seçimini, hatasını ve adını formun alanından alır.
 * - **Renkler ve stil.** Listenin renkleri `colors` (`SelectColors`), kutunun renkleri `fieldColors`
 *   (`TextFieldColors`) ile; listenin stili `style` (`SelectStyle`), kutunun stili `fieldStyle` (`TextFieldStyle`) ile
 *   verilir.
 * - **Ekran okuyucu.** Kutu, kapalı ya da açık bir açılır listedir; etiketi ve yardım metni onunla birlikte okunur.
 *   Etiketi olmayan bir select'in adını `contentDescription` verir.
 * - **Otomasyon.** `tagKey` kutuyu `Select_<tagKey>`, listesini `SelectList_<tagKey>`, arama alanını
 *   `SelectSearch_<tagKey>` diye etiketler. Seçenekler kutunun içinde adlandırılır: `Select_country.SelectOption_tr`.
 */
@DemoPage(
    DemoComponent.Select,
    api = ["PantrixSelect", "SelectOption", "SelectStyle", "SelectColors", "TextFieldStyle", "TextFieldColors"]
)
internal object SelectDemo

/**
 * En yalın hâli: seçenekler, `selected` ve `onSelect`. Kutu seçileni, hiçbir şey seçili değilken `placeholder`'ı
 * gösterir; `label` kutunun üstünde, `supportingText` altındadır.
 *
 * Kutuya bas: liste altında, kutuyla aynı genişlikte açılır ve kutu odaklı bir alan gibi çizilir. Bir seçeneğe basmak
 * seçer ve kapatır; dışına basmak, geri hareketi ve Escape yalnızca kapatır. Kartın "Son olay" satırı `onSelect`'in en
 * son ne istediğini yazar; öteki örneklerin çoğunda da aynı satır vardır.
 */
@DemoExample(DemoComponent.Select, "Tek seçim", uses = ["COUNTRIES"])
@Composable
internal fun SelectOneChoice() {
    var country by rememberSaveable { mutableStateOf<String?>(null) }
    val report = LocalExampleEvents.current
    PantrixSelect(
        options = COUNTRIES,
        selected = country,
        onSelect = { code ->
            country = code
            report("Ülke seçildi: ${COUNTRIES.first { it.value == code }.label}")
        },
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        label = "Ülke",
        placeholder = "Bir ülke seçin",
        supportingText = "Faturanız bu ülkenin vergisiyle kesilir.",
        tagKey = "country"
    )
}

/**
 * `searchable = true` listeye bir arama alanı koyar: yazdıkça seçenekler, etiketinde yazılanı taşıyanlara daralır ve
 * liste kalan satırlar kadar kısalır. `searchPlaceholder` alanın boşken gösterdiği yazıdır.
 *
 * Alan, liste açılınca odağı kendiliğinden almaz: ekran klavyesi alana dokunulunca açılır. Odak arama alanında kalır:
 * oklar eşleşen satırlar arasında bir işareti gezdirir, klavyenin onay tuşu işaretli satırı seçer. Bir şey yazılır
 * yazılmaz işaret ilk eşleşendedir. Klavye açılınca liste kutunun altında kalır ve kısalır.
 */
@DemoExample(DemoComponent.Select, "Aranabilir", uses = ["LANGUAGES"])
@Composable
internal fun SelectSearchable() {
    var language by rememberSaveable { mutableStateOf<String?>(null) }
    val report = LocalExampleEvents.current
    PantrixSelect(
        options = LANGUAGES,
        selected = language,
        onSelect = { name ->
            language = name
            report("Dil seçildi: $name")
        },
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        label = "Dil seçiniz (Aranabilir)",
        placeholder = "Bir dil seçin",
        searchable = true,
        searchPlaceholder = "Dil ara…",
        tagKey = "language"
    )
}

/**
 * Bir adımın olayı: özel olaylar ve ekranlar, her biri kendi grubunda (`SelectOption.group`). Bir grubun seçenekleri
 * art arda verilir ve grubun adının altında durur; başlığın sonunda listede o gruptan kaç seçenek olduğu yazar, arama
 * daralttıkça o da azalır. Başlık bir başlık olarak okunur, klavye onu atlar ve aramada bakılmaz.
 *
 * `footer` listenin altına, aramadan bağımsız, sessiz renkte bir not koyar: burada listenin neyi tuttuğu. Grup
 * başlıkları stilin yazısıyla, kalın yazılır (`SelectStyle.groupRole`, `groupWeight`).
 */
@DemoExample(DemoComponent.Select, "Gruplar ve not")
@Composable
internal fun SelectGroups() {
    var event by rememberSaveable { mutableStateOf<String?>("checkout_started") }
    val events = listOf(
        SelectOption("app_open", "app_open", group = "ÖZEL OLAYLAR", tagKey = "app_open"),
        SelectOption("checkout_started", "checkout_started", group = "ÖZEL OLAYLAR", tagKey = "checkout"),
        SelectOption("payment_failed", "payment_failed", group = "ÖZEL OLAYLAR", tagKey = "payment"),
        SelectOption("home", "Ana sayfa", group = "EKRANLAR", tagKey = "home"),
        SelectOption("cart", "Sepet", group = "EKRANLAR", tagKey = "cart")
    )
    PantrixSelect(
        options = events,
        selected = event,
        onSelect = { event = it },
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        label = "Adımın olayı",
        searchable = true,
        searchPlaceholder = "Olay ara…",
        style = SelectStyle(groupRole = TypeRole.Caption, groupWeight = FontWeight.Bold),
        footer = { PantrixText(text = "Son 30 günde en az bir kez gönderilen olaylar") },
        tagKey = "step_event"
    )
}

/**
 * Bir davetin rolü. Her seçeneğin önünde kendi işareti (`SelectOption.leading`), burada rolün renginde bir nokta,
 * adının altında da ne yapabileceği (`supportingText`) durur. Kutu seçilenin işaretini gösterir; `trailing` onun
 * ardına sessiz bir not koyar.
 *
 * Kutu dar, liste ondan geniştir (`SelectStyle.minListWidth`): rollerin altındaki satırlar sığar. İşaret adın
 * satırında durur.
 *
 * Aramada hiçbir şey kalmazsa `empty` aranan sözcükle kendi sözlerini yazar. "Yükleniyor" açıkken (`loading`) listenin
 * sonunda yer tutucu satırlar durur. Dar pencerede liste bir sayfa olarak açılır (`OverlayPresentation.Adaptive`) ve
 * başlığı alanın etiketi değil `sheetTitle` olur.
 */
@DemoExample(DemoComponent.Select, "İşaret, not ve durumlar")
@Composable
internal fun SelectMarksAndStates() {
    var role by rememberSaveable { mutableStateOf<String?>("member") }
    var loading by rememberSaveable { mutableStateOf(false) }
    val roles = listOf(
        SelectOption(
            value = "admin",
            label = "Yönetici",
            supportingText = "Üyeleri ve faturayı yönetir",
            leading = { PantrixBadge(tone = BadgeTone.Danger) },
            tagKey = "admin"
        ),
        SelectOption(
            value = "member",
            label = "Üye",
            supportingText = "Projeleri açar ve düzenler",
            leading = { PantrixBadge(tone = BadgeTone.Primary) },
            tagKey = "member"
        ),
        SelectOption(
            value = "viewer",
            label = "İzleyici",
            supportingText = "Yalnızca okur",
            leading = { PantrixBadge(tone = BadgeTone.Neutral) },
            tagKey = "viewer"
        )
    )
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
        PantrixSwitchButton(
            checked = loading,
            onCheckedChange = { loading = it },
            label = "Yükleniyor",
            tagKey = "role_loading"
        )
        PantrixSelect(
            options = roles,
            selected = role,
            onSelect = { role = it },
            modifier = Modifier.width(180.dp),
            label = "Rol",
            style = SelectStyle(minListWidth = 280.dp),
            searchable = true,
            presentation = OverlayPresentation.Adaptive,
            trailing = { PantrixText(text = if (role == "admin") "Tam yetki" else "Sınırlı") },
            empty = { query -> PantrixText(text = "“$query” ile eşleşen rol yok") },
            loading = loading,
            sheetTitle = "Davetin rolünü seç",
            tagKey = "invite_role"
        )
    }
}

/**
 * `SelectOption(enabled = false)` tek bir seçeneği kapatır. Seçenek listede kalır ve okunur, ama devre dışı renkle
 * yazılır, basılmaz ve klavye onu atlar: seçilemeyen şey de orada olduğu bilinsin diye listeden çıkarılmaz.
 */
@DemoExample(DemoComponent.Select, "Kısmi devre dışı", uses = ["PARTLY_DISABLED"])
@Composable
internal fun SelectPartlyDisabled() {
    var option by rememberSaveable { mutableStateOf<String?>(null) }
    val report = LocalExampleEvents.current
    PantrixSelect(
        options = PARTLY_DISABLED,
        selected = option,
        onSelect = { value ->
            option = value
            report("Seçildi: ${PARTLY_DISABLED.first { it.value == value }.label}")
        },
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        label = "Seçenek",
        placeholder = "Bir seçenek seçin",
        tagKey = "partly_disabled"
    )
}

/**
 * `SelectOption(icon = …)` seçeneğin başına bir ikon koyar: ikon etiketin rengindedir ve ekran okuyucu onu atlar.
 * Seçili satır dolgusuyla ve sonundaki onay işaretiyle belli olur. Kutu yalnızca seçilenin etiketini yazar.
 */
@DemoExample(DemoComponent.Select, "Simgeli seçenekler", uses = ["FOLDERS"])
@Composable
internal fun SelectWithIcons() {
    var folder by rememberSaveable { mutableStateOf<String?>("documents") }
    val report = LocalExampleEvents.current
    PantrixSelect(
        options = FOLDERS,
        selected = folder,
        onSelect = { value ->
            folder = value
            report("Klasör seçildi: ${FOLDERS.first { it.value == value }.label}")
        },
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        label = "Klasör",
        tagKey = "folder"
    )
}

/**
 * Bu bir `PantrixSelect` değil. `PantrixSelect`'in seçenekleri tek satırlık bir etiket ve bir ikondur; avatar, alt
 * metin ve alttaki eylem satırı gerektiğinde seçici `PantrixPopover` ile kurulur ve bunlar popover'ın içeriği olarak
 * yazılır: `PantrixTextField`, `PantrixAvatar` ve `PantrixDivider` ile.
 *
 * Tetikleyici bir avatar, ad ve plan satırıdır. Açılan panelde bir arama alanı, bir başlık, avatarlı ve alt metinli
 * satırlar, seçili satırın sonunda onay işareti ve en altta yeni bir çalışma alanı açan satır vardır. Bir satıra
 * basmak onu seçer ve paneli kapatır; arama, panel her açıldığında boş başlar.
 */
@DemoExample(
    DemoComponent.Select,
    "Çalışma alanı seçici",
    uses = ["SelectWorkspaceTrigger", "SelectWorkspaceRow", "SelectWorkspaceCreateRow", "SelectWorkspace", "WORKSPACES"]
)
@Composable
internal fun SelectWorkspaceSwitcher() {
    var open by rememberSaveable { mutableStateOf(false) }
    var currentId by rememberSaveable { mutableStateOf(WORKSPACES.first().id) }
    val report = LocalExampleEvents.current
    val query = rememberTextFieldState()
    val current = WORKSPACES.first { it.id == currentId }
    val typed = query.text.toString().trim()
    val shown = WORKSPACES.filter { it.name.contains(typed, ignoreCase = true) }
    PantrixPopover(
        visible = open,
        onDismissRequest = {
            open = false
            report("Çalışma alanı paneli kapatıldı")
        },
        anchor = {
            SelectWorkspaceTrigger(
                workspace = current,
                onClick = {
                    // Arama panel açılırken boşalır, kapanırken değil: panel solarken içindeki liste yerinden oynamaz.
                    query.clearText()
                    open = true
                }
            )
        },
        alignment = PopoverAlignment.Start,
        style = PopoverStyle(minWidth = 280.dp, maxWidth = 280.dp),
        tagKey = "workspace"
    ) {
        PantrixTextField(
            state = query,
            modifier = Modifier.fillMaxWidth(),
            placeholder = "Çalışma alanı ara…",
            contentDescription = "Çalışma alanı ara",
            tagKey = "workspace_search"
        )
        PantrixText(
            text = "Çalışma alanları",
            style = PantrixTheme.typography.label,
            color = PantrixTheme.colors.textSecondary
        )
        if (shown.isEmpty()) {
            PantrixText(text = "Eşleşen çalışma alanı yok", color = PantrixTheme.colors.textSecondary)
        }
        shown.forEach { workspace ->
            SelectWorkspaceRow(workspace = workspace, selected = workspace.id == currentId) {
                currentId = workspace.id
                open = false
                report("Çalışma alanı: ${workspace.name}")
            }
        }
        PantrixDivider()
        SelectWorkspaceCreateRow {
            open = false
            report("Çalışma alanı oluştur'a basıldı")
        }
    }
}

/**
 * `field` alan `PantrixSelect` bir formun alanına bağlıdır: alanın değeri seçimdir, hatası yardım metninin yerini
 * alır, kimliği otomasyon anahtarıdır (`Select_plan`). Yapılması zorunlu bir seçim, null ile başlayan bir alan ve
 * `Rules.required` ile kurulur.
 *
 * Bir şey seçmeden "Gönder"e bas: kuralın mesajı yardım metninin yerine geçer ve odak select'e gelir. Seçim alanı
 * değiştirir ve "dokunuldu" sayar: bir plan seçilince mesaj kalkar. "Sıfırla" formu başa döndürür.
 */
@DemoExample(DemoComponent.Select, "Form alanı", uses = ["PLANS"])
@Composable
internal fun SelectInAForm() {
    val form = rememberFormState()
    val scope = rememberCoroutineScope()
    val plan = form.field<String?>("plan", initial = null, Rules.required("Devam etmek için bir plan seçin"))
    val report = LocalExampleEvents.current
    PantrixSelect(
        field = plan,
        options = PLANS,
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        label = "Plan",
        placeholder = "Bir plan seçin",
        supportingText = "Sonradan değiştirebilirsiniz."
    )
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixButton(
            text = "Gönder",
            onClick = {
                scope.launch {
                    form.submit { report("Form gönderildi: ${PLANS.first { it.value == plan.value }.label}") }
                }
            },
            form = form,
            tagKey = "submit_plan"
        )
        PantrixButton(
            text = "Sıfırla",
            onClick = {
                form.reset()
                report("Form sıfırlandı")
            },
            variant = ButtonVariant.Text,
            tagKey = "reset_plan"
        )
    }
}

/**
 * `error = true` kutunun kenarını, etiketini ve alttaki metni temanın `danger` rolüne çevirir; alttaki metin TalkBack'e
 * hata olarak söylenir. `enabled = false` kutuyu devre dışı renklerle çizer: kutu odak almaz ve liste açılmaz.
 *
 * İkisi de bir metin alanının o hâllerindeki gibi çizilir. Devre dışı select neyin seçili olduğunu yine gösterir.
 */
@DemoExample(DemoComponent.Select, "Hata ve devre dışı", uses = ["PLANS"])
@Composable
internal fun SelectErrorAndDisabled() {
    PantrixSelect(
        options = PLANS,
        selected = null,
        onSelect = {},
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        label = "Plan",
        placeholder = "Bir plan seçin",
        supportingText = "Devam etmek için bir plan seçin",
        error = true,
        tagKey = "plan_in_error"
    )
    PantrixSelect(
        options = PLANS,
        selected = "team",
        onSelect = {},
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        enabled = false,
        label = "Plan",
        supportingText = "Planı yalnızca yönetici değiştirebilir.",
        tagKey = "plan_disabled"
    )
}

/**
 * Seçenekler listenin en çok yüksekliğini aşınca liste içinde kayar. Liste, seçili satır ortasına yakın görünecek
 * biçimde açılır: burada altmış yılın otuz altıncısı seçilidir ve liste oraya kaymış olarak gelir.
 *
 * Klavyeyle açıldığında odak seçili satırdadır. Dokunarak açıldığında hiçbir satır odağı göstermez; ilk ok tuşu seçili
 * satırdan devam eder.
 */
@DemoExample(DemoComponent.Select, "Uzun liste", uses = ["YEARS"])
@Composable
internal fun SelectLongList() {
    var year by rememberSaveable { mutableStateOf<Int?>(1995) }
    val report = LocalExampleEvents.current
    PantrixSelect(
        options = YEARS,
        selected = year,
        onSelect = {
            year = it
            report("Yıl seçildi: $it")
        },
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        label = "Doğum yılı",
        tagKey = "year"
    )
}

/**
 * Genişlik verilmeyen select bir metin alanının en az genişliğindedir: ilk kutu böyledir. Bir satırda
 * `Modifier.weight(1f)` ile satırdaki payı kadar geniş olur: ortadaki iki kutu satırı paylaşır.
 *
 * Alttaki kutuya `Modifier.width(IntrinsicSize.Max)` verildi: select'e ne kadar geniş olacağı sorulur ve select
 * seçeneklerinin gerektirdiğini söyler. Kutu en uzun seçeneği kadar geniştir, daha fazla değil; hangisi seçilirse
 * seçilsin aynı kalır. Bir araç çubuğundaki ya da bir tablonun ayağındaki select böyle kurulur: `PantrixPageSize`'ın
 * select'i de budur. Başka bir para birimi seç: kutu yerinde durur.
 *
 * Liste her zaman kutusu kadardır. Kutuya sığmayan etiket tek satırda kesilir; seçenekleri kadar geniş olan kutuda
 * hiçbir seçenek kesilmez, listedeki satırında da.
 */
@DemoExample(DemoComponent.Select, "Genişlik", uses = ["CURRENCIES"])
@Composable
internal fun SelectWidths() {
    var alone by rememberSaveable { mutableStateOf<String?>("usd") }
    var from by rememberSaveable { mutableStateOf<String?>("try") }
    var to by rememberSaveable { mutableStateOf<String?>("eur") }
    var fitted by rememberSaveable { mutableStateOf<String?>("gbp") }
    val report = LocalExampleEvents.current
    PantrixSelect(
        options = CURRENCIES,
        selected = alone,
        onSelect = { code ->
            alone = code
            report("Para birimi: ${CURRENCIES.first { it.value == code }.label}")
        },
        label = "Para birimi",
        tagKey = "currency"
    )
    Row(
        modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixSelect(
            options = CURRENCIES,
            selected = from,
            onSelect = { code ->
                from = code
                report("Kaynak para birimi: ${CURRENCIES.first { it.value == code }.label}")
            },
            modifier = Modifier.weight(1f),
            label = "Kaynak",
            tagKey = "currency_from"
        )
        PantrixSelect(
            options = CURRENCIES,
            selected = to,
            onSelect = { code ->
                to = code
                report("Hedef para birimi: ${CURRENCIES.first { it.value == code }.label}")
            },
            modifier = Modifier.weight(1f),
            label = "Hedef",
            tagKey = "currency_to"
        )
    }
    PantrixSelect(
        options = CURRENCIES,
        selected = fitted,
        onSelect = { code ->
            fitted = code
            report("Seçenekleri kadar geniş kutuda: ${CURRENCIES.first { it.value == code }.label}")
        },
        modifier = Modifier.width(IntrinsicSize.Max),
        contentDescription = "Para birimi",
        tagKey = "currency_fitted"
    )
}

/**
 * Bir araç çubuğundaki ya da bir listenin başındaki select'in etiketi olmaz. Adını TalkBack'e `contentDescription`
 * söyler; açılan liste de o adla duyurulur.
 *
 * Etiket verilmediğinde kutunun üstünde yer ayrılmaz: select yalnızca kutusu kadar yer tutar.
 */
@DemoExample(DemoComponent.Select, "Etiketsiz")
@Composable
internal fun SelectWithoutALabel() {
    var sort by rememberSaveable { mutableStateOf<String?>("newest") }
    PantrixSelect(
        options = listOf(
            SelectOption(value = "newest", label = "En yeni", tagKey = "newest"),
            SelectOption(value = "cheapest", label = "En ucuz", tagKey = "cheapest"),
            SelectOption(value = "nearest", label = "En yakın", tagKey = "nearest")
        ),
        selected = sort,
        onSelect = { sort = it },
        contentDescription = "Sıralama",
        tagKey = "sort"
    )
}

/**
 * `colors` listenin, `fieldColors` kutunun renkleridir; ikisi de yalnızca verilen alanları değiştirir, verilmeyen
 * temanın kalır. Burada seçili satırın dolgusu ve yazısı (`SelectColors`) ile kutunun odaklı kenarı
 * (`TextFieldColors`) uygulamanın kendi rengindedir.
 *
 * Listeyi aç: kutunun kenarı uygulamanın morundadır, seçili satır da o morun yumuşak dolgusunda. Devre dışı bir
 * select, renk verilse de temanın devre dışı renkleriyle çizilir.
 */
@DemoExample(DemoComponent.Select, "Kendi renkleri", uses = ["PLANS"])
@Composable
internal fun SelectOwnColors() {
    val own = ownColors()
    var plan by rememberSaveable { mutableStateOf<String?>("pro") }
    val report = LocalExampleEvents.current
    PantrixSelect(
        options = PLANS,
        selected = plan,
        onSelect = { value ->
            plan = value
            report("Plan seçildi: ${PLANS.first { it.value == value }.label}")
        },
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        label = "Plan",
        colors = SelectColors(selectedContainer = own.container, selectedContent = own.onContainer),
        fieldColors = TextFieldColors(focusedBorder = own.color),
        tagKey = "own_plan"
    )
}

/**
 * `style` listenin, `fieldStyle` kutunun geometrisidir. Burada listenin satırları 56dp'dir (`itemHeight`), liste en
 * çok 180dp olur ve sığmayan seçenekler içinde kayar (`maxHeight`), kutuyla arasında 12dp boşluk vardır (`gap`).
 * Kutunun köşeleri tam yuvarlaktır: `TextFieldStyle(shape = ShapeRole.Full)`.
 *
 * Yalnızca verilen alanlar değişir; gerisi temanın stilinden gelir. Liste, stil ne derse desin kutusu kadar geniştir ve
 * bir satır 48dp'lik dokunma hedefinden kısa olmaz.
 */
@DemoExample(DemoComponent.Select, "Stil", uses = ["CURRENCIES"])
@Composable
internal fun SelectOwnStyle() {
    var currency by rememberSaveable { mutableStateOf<String?>("try") }
    PantrixSelect(
        options = CURRENCIES,
        selected = currency,
        onSelect = { currency = it },
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        label = "Para birimi",
        style = SelectStyle(maxHeight = 180.dp, gap = 12.dp, itemHeight = 56.dp),
        fieldStyle = TextFieldStyle(shape = ShapeRole.Full),
        tagKey = "styled_currency"
    )
}

/**
 * Bir dialog'un içindeki select: liste dialog'un üstünde açılır. Geri hareketi ve Escape önce listeyi kapatır, dialog
 * açık kalır; dialog ikincisinde kapanır.
 *
 * "Adresi düzenle"ye bas, listeyi aç ve iki kez geri git: önce liste, sonra dialog kapanır. Buradaki select
 * aranabilirdir.
 */
@DemoExample(DemoComponent.Select, "Dialog içinde", uses = ["COUNTRIES"])
@Composable
internal fun SelectInADialog() {
    var dialog by rememberSaveable { mutableStateOf(false) }
    var country by rememberSaveable { mutableStateOf<String?>("tr") }
    val report = LocalExampleEvents.current
    PantrixButton(
        text = "Adresi düzenle",
        onClick = { dialog = true },
        variant = ButtonVariant.Outline,
        tagKey = "open_address_dialog"
    )
    PantrixDialog(
        visible = dialog,
        onDismissRequest = {
            dialog = false
            report("Adres penceresi kapatıldı")
        },
        title = "Teslimat adresi",
        message = "Siparişin gönderileceği ülkeyi seçin.",
        actions = {
            PantrixButton(
                text = "Tamam",
                onClick = {
                    dialog = false
                    report("Adres penceresi kapatıldı")
                },
                variant = ButtonVariant.Text,
                tagKey = "close_address_dialog"
            )
        },
        tagKey = "address_dialog"
    ) {
        PantrixSelect(
            options = COUNTRIES,
            selected = country,
            onSelect = { code ->
                country = code
                report("Teslimat ülkesi: ${COUNTRIES.first { it.value == code }.label}")
            },
            modifier = Modifier.fillMaxWidth(),
            label = "Ülke",
            searchable = true,
            searchPlaceholder = "Ülke ara…",
            tagKey = "delivery_country"
        )
    }
}

/**
 * `presentation = OverlayPresentation.Adaptive`: dar bir pencerede liste alttan bir sheet'tir, başlığı alanın etiketi,
 * satırları sheet kadar geniş; daha geniş pencerede kutunun altında. "Dar"ı seç ve alana bas. Varsayılan her pencerede
 * kutunun altıdır; `PantrixMultiSelect` de aynı parametreyi alır.
 */
@DemoExample(DemoComponent.Select, "Dar pencerede sheet", windowed = true)
@Composable
internal fun SelectAdaptive() {
    var city by rememberSaveable { mutableStateOf<String?>(null) }
    // Kartın penceresi örnek kadar uzundur: dar bir pencerede açılan sheet'e yer kalsın diye örnek uzun tutulur.
    Column(Modifier.fillMaxWidth().height(400.dp)) {
        PantrixSelect(
            options = listOf("İstanbul", "Ankara", "İzmir", "Bursa", "Antalya").map {
                SelectOption(value = it, label = it)
            },
            selected = city,
            onSelect = { city = it },
            modifier = Modifier.fillMaxWidth(),
            label = "Şehir",
            presentation = OverlayPresentation.Adaptive,
            tagKey = "adaptive_city"
        )
    }
}

/**
 * Liste, çağrıldığı temanın renklerindedir. Buradaki bölüm sayfanın tersi renkte ikinci bir temadır
 * (`PantrixTheme(darkTheme = …)`): sayfa açıksa koyu, koyuysa açık. Select o temanın içinde çağrıldığı için kutusu da
 * açılan listesi de onun renklerindedir.
 *
 * Tema bir zemin çizmez: bölümün zemini, temanın içindeki `PantrixSurface`'tir. Bu, sayfanın son örneğidir: altında
 * yer kalmayınca liste kutunun üstünde açılır.
 */
@DemoExample(DemoComponent.Select, "Başka temadaki bir bölümde", uses = ["PLANS"])
@Composable
internal fun SelectInTheOtherTheme() {
    var plan by rememberSaveable { mutableStateOf<String?>(null) }
    val report = LocalExampleEvents.current
    val pageIsDark = PantrixTheme.colors.background.luminance() < 0.5f
    PantrixTheme(darkTheme = !pageIsDark) {
        PantrixSurface(modifier = Modifier.widthIn(max = 392.dp).fillMaxWidth()) {
            Column(modifier = Modifier.padding(PantrixTheme.spacing.md)) {
                PantrixSelect(
                    options = PLANS,
                    selected = plan,
                    onSelect = { value ->
                        plan = value
                        report("Bölümde plan seçildi: ${PLANS.first { it.value == value }.label}")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = "Plan",
                    placeholder = "Bir plan seçin",
                    tagKey = "plan_in_part"
                )
            }
        }
    }
}

/** Tetikleyici: seçili çalışma alanının avatarı, adı ve planı; basınca panel açılır. */
@Composable
private fun SelectWorkspaceTrigger(
    workspace: SelectWorkspace,
    onClick: () -> Unit
) {
    val spacing = PantrixTheme.spacing
    Row(
        modifier = Modifier
            .widthIn(max = 280.dp)
            .fillMaxWidth()
            .clip(PantrixTheme.shapes.md)
            .testTag("workspace_trigger")
            .clickable(role = Role.DropdownList, onClick = onClick)
            .padding(spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixAvatar(contentDescription = null, initials = workspace.initials, tone = AvatarTone.Primary)
        Column(modifier = Modifier.weight(1f)) {
            PantrixText(text = workspace.name, style = PantrixTheme.typography.label, maxLines = 1)
            PantrixText(
                text = workspace.plan,
                style = PantrixTheme.typography.footnote,
                color = PantrixTheme.colors.textSecondary
            )
        }
        PantrixIcon(
            imageVector = PantrixIcons.ChevronDown,
            contentDescription = null,
            tint = PantrixTheme.colors.textSecondary
        )
    }
}

/** Bir çalışma alanı satırı: avatar, ad, proje sayısı ve seçiliyse sonda onay işareti. */
@Composable
private fun SelectWorkspaceRow(
    workspace: SelectWorkspace,
    selected: Boolean,
    onClick: () -> Unit
) {
    val spacing = PantrixTheme.spacing
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(PantrixTheme.shapes.md)
            .testTag("workspace_${workspace.id}")
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixAvatar(contentDescription = null, initials = workspace.initials, tone = AvatarTone.Primary)
        Column(modifier = Modifier.weight(1f)) {
            PantrixText(text = workspace.name, style = PantrixTheme.typography.label, maxLines = 1)
            PantrixText(
                text = "${workspace.projects} proje",
                style = PantrixTheme.typography.footnote,
                color = PantrixTheme.colors.textSecondary
            )
        }
        if (selected) {
            PantrixIcon(
                imageVector = PantrixIcons.Check,
                contentDescription = null,
                tint = PantrixTheme.colors.primary.color
            )
        }
    }
}

/** Panelin altındaki eylem satırı: yeni bir çalışma alanı açar. */
@Composable
private fun SelectWorkspaceCreateRow(onClick: () -> Unit) {
    val spacing = PantrixTheme.spacing
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(PantrixTheme.shapes.md)
            .testTag("workspace_create")
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixIcon(imageVector = PantrixIcons.Plus, contentDescription = null)
        PantrixText(text = "Çalışma alanı oluştur", style = PantrixTheme.typography.label)
    }
}

/** Bir çalışma alanı: adı, baş harfleri, planı ve kaç proje tuttuğu. */
private class SelectWorkspace(
    val id: String,
    val name: String,
    val initials: String,
    val plan: String,
    val projects: Int
)

private val WORKSPACES = listOf(
    SelectWorkspace(id = "rorty_live", name = "Rorty LIVE", initials = "RL", plan = "ücretsiz", projects = 4),
    SelectWorkspace(id = "rorty_staging", name = "Rorty Staging", initials = "RS", plan = "ücretsiz", projects = 2),
    SelectWorkspace(id = "pantrix_labs", name = "Pantrix Labs", initials = "PL", plan = "pro", projects = 7)
)

private val COUNTRIES = listOf(
    SelectOption(value = "tr", label = "Türkiye", tagKey = "tr"),
    SelectOption(value = "de", label = "Almanya", tagKey = "de"),
    SelectOption(value = "gb", label = "Birleşik Krallık", tagKey = "gb"),
    SelectOption(value = "jp", label = "Japonya", tagKey = "jp"),
    SelectOption(value = "us", label = "Amerika Birleşik Devletleri", tagKey = "us")
)

/**
 * Aranacak kadar çok dil: liste en çok yüksekliğini aşar ve kayar. Bir seçeneğin otomasyon anahtarı görünen adından
 * türetilmez, ayrıca yazılır: ad başka bir dilde başka yazılabilir, anahtar aynı kalır.
 */
private val LANGUAGES = listOf(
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

private val PARTLY_DISABLED = listOf(
    SelectOption(value = "active_1", label = "Aktif Seçenek 1", tagKey = "active_1"),
    SelectOption(value = "disabled_1", label = "Devre Dışı Seçenek", enabled = false, tagKey = "disabled_1"),
    SelectOption(value = "active_2", label = "Aktif Seçenek 2", tagKey = "active_2"),
    SelectOption(value = "disabled_2", label = "Devre Dışı Seçenek 2", enabled = false, tagKey = "disabled_2")
)

private val FOLDERS = listOf(
    SelectOption(value = "documents", label = "Belgeler", icon = PantrixIcons.Folder, tagKey = "documents"),
    SelectOption(value = "favourites", label = "Sık kullanılanlar", icon = PantrixIcons.Star, tagKey = "favourites"),
    SelectOption(value = "inbox", label = "Gelen kutusu", icon = PantrixIcons.Inbox, tagKey = "inbox")
)

private val PLANS = listOf(
    SelectOption(value = "free", label = "Ücretsiz", tagKey = "free"),
    SelectOption(value = "pro", label = "Pro", tagKey = "pro"),
    SelectOption(value = "team", label = "Takım", tagKey = "team")
)

private val CURRENCIES = listOf(
    SelectOption(value = "try", label = "Türk lirası", tagKey = "try"),
    SelectOption(value = "eur", label = "Euro", tagKey = "eur"),
    SelectOption(value = "usd", label = "Amerikan doları", tagKey = "usd"),
    SelectOption(value = "gbp", label = "İngiliz sterlini", tagKey = "gbp")
)

/** Altmış yıl: listenin en çok yüksekliğini aşacak kadar. */
private val YEARS = (1960..2019).map { year ->
    SelectOption(value = year, label = year.toString(), tagKey = year.toString())
}

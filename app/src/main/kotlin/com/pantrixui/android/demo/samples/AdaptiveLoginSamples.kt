package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.link.PantrixLink
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.securetextfield.PantrixSecureTextField
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.adaptive.byHeight
import com.pantrixui.android.foundation.adaptive.byWidth
import com.pantrixui.android.foundation.adaptive.isNarrow
import com.pantrixui.android.foundation.adaptive.isShort
import com.pantrixui.android.foundation.adaptive.responsive
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Örnek vaka: solda tanıtım, sağda giriş formu olan bir ekran. Dar pencerede tanıtım gider, form kalır.
 *
 * Bu bir ekrandır, o yüzden pencereye sorar (`PantrixTheme.window`). En önemli kuralı: form tek bir yerden çağrılır.
 * Tanıtım `if` ile gelir ve gider, form ise her düzende aynı `SignInForm()` çağrısıdır. Bu yüzden e-posta alanına
 * yazılan metin, pencere daralıp genişlerken ya da telefon çevrilirken yerinde kalır. Formu dar ve geniş düzen için
 * iki ayrı yerden çağırmak, sınıf değişince yazılanı silerdi.
 *
 * Gerçek bir uygulamada bu ekran pencerenin tamamını kaplar; burada sayfanın içinde, bir çerçevede durur. Kütüphane bu
 * düzeni hazır da verir: `PantrixShowcaseScaffold` ("Showcase Scaffold" sayfası). Bu sayfa onu pencereye sorarak elle
 * kurmayı gösterir.
 *
 * - **Tanıtım yalnızca yer varken.** `if (!window.isNarrow) MarketingPanel()`: tanıtım yalnızca dar olmayan pencerede
 *   gösterilir. Gelip giden, hatırlayacak bir şeyi olmayan bir ek için düz `if` yeter.
 * - **Form tek yerden.** Compose bir composable'ın hatırladıklarını çağrıldığı yere bağlar: form hep aynı yerden
 *   çağrıldığı için tanıtım gelip giderken durumu durur.
 * - **Sınıfa göre pay ve yazı stili.** `window.byWidth(compact = 1f, large = 1.25f)`: tanıtımın payı `Large`'dan
 *   itibaren büyür. Başlığının yazı stili de sınıfa göre seçilen bir değerdir.
 * - **İç boşluk.** `responsive(compact = 16.dp, medium = 24.dp, large = 40.dp)`: iç boşluk sınıfa göre artar.
 *   Pencerenin kendisine ihtiyacı olmayan composable'da `byWidth`'in kısa yazımıdır.
 * - **Kısa pencere.** Tanıtımın maddeleri `if (!window.isShort)` içindedir: `BENEFITS` listesinin her maddesi için
 *   bir `Benefit(...)`. Yatay telefonda genişlik yeter ama yükseklik yetmez; maddelere yer yoktur, başlık kalır.
 * - **Yüksekliğe göre değer.** `window.byHeight(compact = 300.dp, medium = 460.dp)`: ekranın yüksekliği kısa pencerede
 *   küçülür, formun satır aralığı da.
 * - **Form genişlemez.** `widthIn(max = 360.dp)`: form en çok 360 dp'dir ve kendisine ayrılan yerin ortasında durur;
 *   yer kısaysa kendi içinde kayar. Her şey sınıfla çözülmez.
 * - **Kaydedilen durum.** Formun alanları `rememberSaveable` ile hatırlar: Android etkinliği yeniden kurduğunda da
 *   yazılan, çağrı yeri aynı kaldığı için geri gelir.
 */
@DemoPage(
    DemoComponent.AdaptiveLogin,
    api = [
        "PantrixWindow.isNarrow",
        "PantrixWindow.isShort",
        "PantrixWindow.byWidth",
        "PantrixWindow.byHeight",
        "responsive",
        "PantrixWindow",
        "WindowWidthClass",
        "WindowHeightClass"
    ]
)
internal object AdaptiveLoginDemo

/**
 * Ekranın tamamı, bir çerçevede. Dar pencerede yalnızca form vardır. Dar olmayan pencerede tanıtım formun yanına
 * gelir: `Large`'a kadar formla eşit payda, `Large`'dan itibaren daha geniş ve daha büyük bir başlıkla. Kısa pencerede,
 * yani yatay tutulan telefonda, tanıtımın maddeleri gider ve başlık kalır; çerçeve alçalır, formun satırları
 * birbirine yaklaşır.
 *
 * E-postanı yaz, sonra telefonu çevir: tanıtım gelip gider, yazdığın kalır.
 *
 * Karttaki pencere seçicisi aynı şeyi telefonu çevirmeden gösterir: örneğe sabit bir pencere verir. "Dar" 360 × 800
 * dp'lik bir telefon, "Orta" 768 × 1024 dp'lik dik bir tablet, "Kısa" 880 × 400 dp'lik yatay bir telefon, "Geniş" 1280
 * × 800 dp'lik yatay bir tablettir; "Gerçek" uygulamanın penceresidir. Çerçeve seçilen pencerenin genişliğinde
 * kurulur: "Dar" geniş bir ekranda da telefon genişliğindedir. İki panelli düzen dar bir yere sıkıştırılmaz. Karta
 * sığmayan pencere, bir tablette "Geniş" gibi, küçültülerek bütünüyle çizilir ve seçicinin altındaki satır ölçeği
 * söyler; %60'tan küçük çizilmesi gerekiyorsa, telefonda "Geniş" gibi, kendi boyutunda kalır ve yana kayar.
 */
@DemoExample(
    DemoComponent.AdaptiveLogin,
    "Tanıtım ve giriş formu",
    uses = ["SignInScreen", "MarketingPanel", "Benefit", "SignInForm", "BENEFITS"],
    windowed = true
)
@Composable
internal fun AdaptiveLoginScreen() {
    val window = PantrixTheme.window
    SignInScreen(
        modifier = Modifier
            .fillMaxWidth()
            // Çerçevenin yüksekliği de pencereye uyar: yatay telefonda sayfanın kendisi kısadır.
            .height(window.byHeight(compact = 300.dp, medium = 460.dp))
    )
}

/**
 * Bu ekranın asıl dersi, tek bir alanla. Üstteki alan dar ve geniş düzen için iki ayrı yerden çağrılır; Compose
 * bunları iki ayrı alan sayar. Alttaki her düzende aynı çağrıdır: yalnızca yanındaki tanıtım gelir ve gider.
 *
 * İki alana da bir şey yaz, sonra karttaki pencere seçicisinden "Dar" ile "Geniş" arasında geç: iki yerden çağrılan
 * alan boşalır, tek yerden çağrılan yazdığını korur. Kullanıcı için ilki, telefonu çevirdiğinde yazdığı e-postanın
 * silinmesidir.
 */
@DemoExample(
    DemoComponent.AdaptiveLogin,
    "İki yerden ve tek yerden çağrılan alan",
    uses = ["EmailField", "MarketingStub"],
    windowed = true
)
@Composable
internal fun AdaptiveLoginCallSites() {
    val narrow = PantrixTheme.window.isNarrow
    val spacing = PantrixTheme.spacing
    // YANLIŞ: alan iki ayrı yerden çağrılıyor. Pencere sınıf değiştirince yazılan silinir.
    if (narrow) {
        EmailField(label = "İki yerden çağrılan", tagKey = "two_sites_email", modifier = Modifier.fillMaxWidth())
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.md), verticalAlignment = Alignment.Bottom) {
            MarketingStub(modifier = Modifier.weight(1f))
            EmailField(label = "İki yerden çağrılan", tagKey = "two_sites_email", modifier = Modifier.weight(1f))
        }
    }
    // DOĞRU: alan her düzende aynı çağrıdır. Gelip giden, yanındaki tanıtımdır.
    Row(horizontalArrangement = Arrangement.spacedBy(spacing.md), verticalAlignment = Alignment.Bottom) {
        if (!narrow) MarketingStub(modifier = Modifier.weight(1f))
        EmailField(label = "Tek yerden çağrılan", tagKey = "one_site_email", modifier = Modifier.weight(1f))
    }
}

/** Yazılanı kendi hatırlayan bir e-posta alanı: çağrıldığı yer değişirse boş başlar. */
@Composable
private fun EmailField(
    label: String,
    tagKey: String,
    modifier: Modifier = Modifier
) {
    var email by rememberSaveable { mutableStateOf("") }
    PantrixTextField(
        value = email,
        onValueChange = { email = it },
        modifier = modifier,
        label = label,
        tagKey = tagKey
    )
}

/** Tanıtımın yerini tutan bir yüzey: hatırlayacak bir şeyi yoktur. */
@Composable
private fun MarketingStub(modifier: Modifier = Modifier) {
    PantrixSurface(modifier = modifier, color = PantrixTheme.colors.primary.container) {
        PantrixText(text = "Tanıtım", modifier = Modifier.padding(PantrixTheme.spacing.md))
    }
}

/**
 * Giriş ekranı: tanıtım ve form yan yana, dar pencerede yalnızca form.
 *
 * `Row`'un içinde iki çağrı vardır ve ikincisi, form, hiçbir koşula bağlı değildir. Compose bir composable'ın
 * hatırladıklarını çağrıldığı yere bağlar: form hep aynı yerden çağrıldığı için tanıtım gelip giderken durumu durur.
 */
@Composable
internal fun SignInScreen(modifier: Modifier = Modifier) {
    val window = PantrixTheme.window
    PantrixSurface(
        modifier = modifier,
        shape = PantrixTheme.shapes.lg,
        border = PantrixTheme.colors.border
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            // Gelip giden, hatırlayacak bir şeyi olmayan bir ek: düz `if` yeter.
            if (!window.isNarrow) {
                MarketingPanel(
                    modifier = Modifier
                        // Sınıfa göre bir değer: Compact'tan Expanded'a kadar formla eşit pay, Large'dan itibaren
                        // daha geniş. Medium ve Expanded verilmedi, Compact'ın değerini alırlar.
                        .weight(window.byWidth(compact = 1f, large = 1.25f))
                        .fillMaxHeight()
                )
            }
            SignInForm(modifier = Modifier.weight(1f).fillMaxHeight())
        }
    }
}

/** Tanıtım paneli: markanın renginde bir zemin, bir başlık, bir cümle ve yer varsa üç madde. */
@Composable
private fun MarketingPanel(modifier: Modifier = Modifier) {
    val window = PantrixTheme.window
    val typography = PantrixTheme.typography
    // Zemini markanın kabı olan bir yüzey, içindeki yazıya o zeminle eşleşen rengi kendisi verir.
    PantrixSurface(
        modifier = modifier,
        color = PantrixTheme.colors.primary.container,
        shape = PantrixTheme.shapes.none
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                // Pencere elde olmadan tek bir değer: `responsive`, temanın penceresinin `byWidth`'idir.
                .padding(responsive(compact = 16.dp, medium = 24.dp, large = 40.dp)),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md, Alignment.CenterVertically)
        ) {
            PantrixText(
                text = "Ekibinle aynı sayfada ol",
                // Yazı stili de sınıfa göre seçilen bir değerdir.
                style = window.byWidth(compact = typography.title, large = typography.headline),
                tagKey = "marketing_title"
            )
            PantrixText(text = "Siparişleri, stokları ve müşterileri tek yerden yönet.")
            // Kısa pencere, yani yatay tutulan telefon: genişlik yeter ama yükseklik yetmez. Maddeler gider.
            if (!window.isShort) {
                BENEFITS.forEachIndexed { index, benefit -> Benefit(text = benefit, tagKey = "benefit_$index") }
            }
        }
    }
}

/** Tanıtımın bir maddesi: bir onay işareti ve bir cümle. */
@Composable
private fun Benefit(
    text: String,
    tagKey: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixIcon(imageVector = PantrixIcons.Check, contentDescription = null)
        PantrixText(text = text, tagKey = tagKey)
    }
}

/**
 * Giriş formu. Durumu kendi içindedir: e-posta, şifre ve "beni hatırla". Her düzende aynı yerden çağrıldığı için bu
 * durum pencere sınıf değiştirirken korunur; `rememberSaveable` olduğu için telefon çevrilince de geri gelir.
 *
 * Form genişlemez: en çok 360 dp'dir ve kendisine ayrılan yerin ortasında durur. Yer kısaysa kendi içinde kayar.
 */
@Composable
private fun SignInForm(modifier: Modifier = Modifier) {
    val window = PantrixTheme.window
    val spacing = PantrixTheme.spacing
    var email by rememberSaveable { mutableStateOf("") }
    val password = remember { TextFieldState() }
    var keepSignedIn by rememberSaveable { mutableStateOf(true) }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .verticalScroll(rememberScrollState())
                .padding(responsive(compact = 16.dp, medium = 24.dp)),
            // Yüksekliğe göre bir değer: kısa pencerede satırlar birbirine yaklaşır.
            verticalArrangement = Arrangement.spacedBy(window.byHeight(compact = spacing.sm, medium = spacing.md))
        ) {
            PantrixText(text = "Giriş yap", style = PantrixTheme.typography.title)
            PantrixTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                label = "E-posta",
                placeholder = "ad@ornek.com",
                tagKey = "sign_in_email"
            )
            PantrixSecureTextField(
                state = password,
                modifier = Modifier.fillMaxWidth(),
                label = "Şifre",
                tagKey = "sign_in_password"
            )
            PantrixCheckbox(
                checked = keepSignedIn,
                onCheckedChange = { keepSignedIn = it },
                label = "Beni hatırla",
                tagKey = "keep_signed_in"
            )
            PantrixButton(text = "Giriş yap", onClick = {}, fullWidth = true, tagKey = "sign_in")
            PantrixLink(text = "Şifremi unuttum", onClick = {}, tagKey = "forgot_password")
        }
    }
}

private val BENEFITS = listOf("Gerçek zamanlı stok", "Tek tıkla fatura", "Ekip içi notlar")

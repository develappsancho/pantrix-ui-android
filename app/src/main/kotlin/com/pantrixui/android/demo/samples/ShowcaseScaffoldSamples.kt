package com.pantrixui.android.demo.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.showcase.PantrixShowcaseScaffold
import com.pantrixui.android.components.container.showcase.ShowcaseFormLayout
import com.pantrixui.android.components.container.showcase.ShowcaseFrame
import com.pantrixui.android.components.container.showcase.ShowcaseScaffoldColors
import com.pantrixui.android.components.container.showcase.ShowcaseScaffoldStyle
import com.pantrixui.android.components.container.showcase.ShowcaseScrim
import com.pantrixui.android.components.container.showcase.ShowcaseSide
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.data.carousel.PantrixCarousel
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.link.PantrixLink
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.components.inputs.securetextfield.PantrixSecureTextField
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.overlay.menu.PantrixMenu
import com.pantrixui.android.components.overlay.menu.PantrixMenuItem
import com.pantrixui.android.components.overlay.popover.PopoverAlignment
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.catalog.said
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.demo.shell.DemoIcons
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Uygulamanın kabuğunun dışında duran bir ekran: giriş, kayıt, şifre sıfırlama, bir davet, bir karşılama, bulunamayan
 * bir sayfa. Bir yanda vitrin durur, bir resim, bir söz ya da slaytlar; öbür yanda form. Dar bir yerde yalnızca form
 * kalır. Bu sayfadaki ekranlar kenarlı bir yüzeyin içindedir; kartın pencere seçicisiyle aynı ekranın dar ve geniş
 * hâli görülür.
 *
 * - **Vitrin.** `showcase` scaffold `showcaseFrom` kadar genişleyince formun yanında durur, varsayılanı Expanded;
 *   `showcaseSide` hangi yanda duracağını söyler. Daha dar bir yerde hiç kurulmaz: slaytları dönmez, resimleri
 *   yüklenmez. Scaffold pencereye değil kendi genişliğine bakar.
 * - **Vitrinin zemini.** `showcaseBackground` vitrini kenarlarına kadar doldurur, bir resim ya da bir renk geçişi,
 *   sistem çubuklarının altına kadar; `showcase`'in tuttukları onlardan kaçınır. `scrim` zemini, üstündeki yazı okunsun
 *   diye koyulaştırır. Vitrin kendi renkleriyle çizilir (`ShowcaseScaffoldColors`).
 * - **Form.** `content` formdur, tarafının ortasında ve stilin form genişliğinden geniş değil. `header` üstünde durur,
 *   bir başlık; `footer` altında, bir kayıt yolu. `formLayout` üçünü tarafın yüksekliğinin ortasında bir arada ya da
 *   ayrı tutar: başlık yukarıda, alt kısım dipte.
 * - **Bar'lar.** `topBar` form tarafının üstünde boydan boya bir satırdır, başında logo, sonunda dil; `bottomBar`
 *   dibinde bir satır, bir telif satırı. Form aralarında kaydıkça yerlerinde kalırlar. Vitrin gösterilmediğinde her
 *   bar'ı formdan bir çizgi ayırır; içi boş bir bar yer kaplamaz. Hepsi vitrinin gösterilip gösterilmediğini bilir
 *   (`showcaseShown`): vitrinin geniş pencerede taşıdığı logo dar pencerede üst bar'ın başına geçer.
 * - **Çerçeve.** `ShowcaseFrame.Adaptive` ile Large'dan itibaren scaffold, `backdrop`'un ortasında bir karttır;
 *   vitrinsiz bir kart formun genişliğinde ve tuttukları kadar uzundur. Daha dar pencerede ve `ShowcaseFrame.Edge` ile
 *   her genişlikte pencerenin kenarlarına uzanır.
 * - **Katlanabilir.** Dikey bir katlanma yerinde vitrin bir yarıda, form öbür yarıdadır; ikisi katlanma yerinde
 *   buluşur. Yatay bir katlanma yerinde yalnızca form kalır.
 * - **Paylar ve klavye.** Scaffold kabuğun dışında durduğu için durum ve gezinme çubuklarından ve ekranın kesiğinden
 *   kendisi kaçınır (`windowInsets`). Yalnızca form tarafı kayar; ekran klavyesinin üstünde biter, odak alan alan
 *   görünür kalır.
 * - **Hatırladıkları.** Form da vitrin de düzen ne olursa olsun tek bir yerde kurulur: bir alana yazılan, bir
 *   slaytın yeri, telefon yan çevrilince ya da katlanan telefon açılınca yerinde kalır. Pencere seçicide bir alana yaz
 *   ve "Dar"dan "Geniş"e geç.
 * - **TalkBack, olay ve etiketler.** `title` çizilmez: TalkBack'e ekranın adıdır. Form, vitrin nerede durursa dursun
 *   önce okunur ve odak önce ona gelir. `tagKey` verilen ekran her açılışında bir `show` olayı bildirir; içine konanlar
 *   `TestScope(tagKey)` içindedir.
 */
@DemoPage(
    DemoComponent.ShowcaseScaffold,
    api = [
        "PantrixShowcaseScaffold",
        "ShowcaseSide",
        "ShowcaseFrame",
        "ShowcaseFormLayout",
        "ShowcaseScrim",
        "ShowcaseScaffoldScope",
        "ShowcaseBarScope",
        "ShowcaseScaffoldStyle",
        "ShowcaseScaffoldColors"
    ]
)
internal object ShowcaseScaffoldDemo

/**
 * Bir yönetim panelinin giriş ekranı. Vitrin lacivert ve kenardan kenaradır (`frame = ShowcaseFrame.Edge`): üstte
 * logo, ortada bir müşterinin sözü, altta sayılar ve telif satırı. Form tarafının üst bar'ının sonunda dil menüsü
 * durur (`topBar`); seçili dilin yanında bir işaret vardır (`PantrixMenuItem`'ın `selected`'ı). Pencere seçicide
 * "Kısa"ya ya da "Geniş"e geç: vitrin formun yanına gelir. "Dar"da vitrin gider; logo üst bar'ın başına, telif satırı
 * alt bar'a (`bottomBar`) geçer, ikisi de vitrinin gösterilip gösterilmediğine bakar (`showcaseShown`), ve her bar'ı
 * formdan bir çizgi ayırır. "Giriş yap" iki alan da dolunca açılır.
 */
@DemoExample(DemoComponent.ShowcaseScaffold, "Bir yönetim panelinin girişi", windowed = true)
@Composable
internal fun ShowcaseScaffoldAdmin() {
    ShowcaseExampleFrame {
        PantrixShowcaseScaffold(
            showcase = { AdminShowcase() },
            title = "Giriş",
            topBar = {
                if (!showcaseShown) Logo()
                Spacer(Modifier.weight(1f))
                LanguageMenu()
            },
            footer = { SignUpInstead() },
            bottomBar = { if (!showcaseShown) Copyright(inABar = true) },
            frame = ShowcaseFrame.Edge,
            // Örnek bir pencere değil, sayfanın içinde bir kutudur: sistem çubuklarının payı uygulamanındır.
            windowInsets = WindowInsets(0),
            colors = ShowcaseScaffoldColors(showcase = NAVY, showcaseContent = Color.White),
            tagKey = "admin_sign_in"
        ) {
            SignInForm()
        }
    }
}

/**
 * Vitrinde dönen slaytlar (`PantrixCarousel`): her biri bir başlık ve bir cümle. `showcaseFrom =
 * WindowWidthClass.Medium` ile vitrin 600 dp'den itibaren görünür, "Orta"da da. "Kitap"ta vitrin bir yarıda, form öbür
 * yarıdadır ve katlanma yerinde buluşurlar; "Masa"da yalnızca form kalır. "Dar"da vitrin hiç kurulmaz: slaytları
 * dönmez.
 */
@DemoExample(DemoComponent.ShowcaseScaffold, "Slaytlı bir giriş", windowed = true, folds = true)
@Composable
internal fun ShowcaseScaffoldSlides() {
    ShowcaseExampleFrame {
        PantrixShowcaseScaffold(
            showcase = { Highlights() },
            title = "Giriş",
            header = { Logo() },
            showcaseFrom = WindowWidthClass.Medium,
            windowInsets = WindowInsets(0),
            tagKey = "slides_sign_in"
        ) {
            ShortSignIn()
        }
    }
}

/**
 * Bir resmin üstünde kayıt. Resmin yerinde bir renk geçişi durur: vitrinin zemini (`showcaseBackground`) ve kartın
 * arkası (`backdrop`). Vitrin sondadır (`showcaseSide = ShowcaseSide.End`); `scrim = ShowcaseScrim.Bottom` altındaki
 * yazı okunsun diye zemini aşağıya doğru koyulaştırır. Vitrin kartın içinde kendi köşeleriyle durur
 * (`showcaseInset`). "Geniş"te düzen bir karttır, `ShowcaseFrame.Adaptive` onu Large'dan itibaren öyle çizer;
 * "Kısa"da kenardan kenaradır.
 */
@DemoExample(DemoComponent.ShowcaseScaffold, "Bir resmin üstünde kayıt", windowed = true)
@Composable
internal fun ShowcaseScaffoldSignUp() {
    val picture = remember { Brush.linearGradient(SUNSET) }
    ShowcaseExampleFrame {
        PantrixShowcaseScaffold(
            showcase = { PictureCaption() },
            showcaseBackground = { Box(Modifier.fillMaxSize().background(picture)) },
            title = "Kaydol",
            header = { Logo() },
            footer = { SignInInstead() },
            backdrop = { Box(Modifier.fillMaxSize().background(picture)) },
            showcaseSide = ShowcaseSide.End,
            scrim = ShowcaseScrim.Bottom,
            windowInsets = WindowInsets(0),
            colors = ShowcaseScaffoldColors(showcaseContent = Color.White),
            style = ShowcaseScaffoldStyle(showcaseInset = 12.dp),
            tagKey = "sign_up"
        ) {
            SignUpForm()
        }
    }
}

/**
 * Vitrinsiz bir ekran: yalnızca form. "Geniş"te form kendi genişliğinde bir karttır, zeminin ortasında; daha dar
 * pencerede kenardan kenaradır. `footer` girişe dönmenin yoludur.
 */
@DemoExample(DemoComponent.ShowcaseScaffold, "Şifre sıfırlama", windowed = true)
@Composable
internal fun ShowcaseScaffoldReset() {
    ShowcaseExampleFrame {
        PantrixShowcaseScaffold(
            title = "Şifre sıfırlama",
            header = { Logo() },
            footer = {
                PantrixLink(
                    text = "Girişe dön",
                    onClick = {},
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    tagKey = "back_to_sign_in"
                )
            },
            windowInsets = WindowInsets(0),
            tagKey = "reset"
        ) {
            ResetForm()
        }
    }
}

/**
 * Bulunamayan bir sayfa, `formLayout = ShowcaseFormLayout.Spread` ile: logo yukarıda, söz tarafın ortasında, yardım
 * bağlantısı altında ve telif satırı alt bar'da (`bottomBar`). Vitrin temanın nötr renginde büyük bir "404"tür:
 * verilen renk temanınsa, üstündeki yazının rengi de onunla gelir.
 */
@DemoExample(DemoComponent.ShowcaseScaffold, "Bulunamayan bir sayfa", windowed = true)
@Composable
internal fun ShowcaseScaffoldNotFound() {
    ShowcaseExampleFrame {
        PantrixShowcaseScaffold(
            showcase = {
                PantrixText(
                    text = "404",
                    modifier = Modifier.align(Alignment.Center),
                    style = PantrixTheme.typography.display
                )
            },
            title = "Sayfa bulunamadı",
            header = { Logo() },
            footer = { PantrixLink(text = "Yardım merkezi", onClick = {}, tagKey = "help") },
            bottomBar = { Copyright(inABar = true) },
            formLayout = ShowcaseFormLayout.Spread,
            windowInsets = WindowInsets(0),
            colors = ShowcaseScaffoldColors(showcase = PantrixTheme.colors.neutral.container),
            tagKey = "not_found"
        ) {
            PantrixText(
                text = "Aradığın sayfa yok",
                style = PantrixTheme.typography.headline,
                role = TextRole.Heading(level = 1)
            )
            PantrixText(
                text = "Adres yanlış yazılmış ya da sayfa taşınmış olabilir.",
                color = PantrixTheme.colors.textSecondary
            )
        }
    }
}

/** Yönetim panelinin vitrini: logo, bir müşterinin sözü, sayılar ve telif satırı. */
@Composable
private fun AdminShowcase() {
    Column(modifier = Modifier.fillMaxSize()) {
        Logo()
        Spacer(Modifier.weight(1f))
        PantrixText(
            text = "“Pantrix, mobil kullanıcılarımızı anlama biçimimizi değiştirdi. Edindiğimiz içgörüler, üç ayda " +
                "elde tutmayı yüzde 40 artırmamızı sağladı.”",
            style = PantrixTheme.typography.title.copy(fontStyle = FontStyle.Italic)
        )
        PantrixText(text = "— Ürün müdürü, bir oyun stüdyosu", modifier = Modifier.padding(top = 12.dp))
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
            Figure(value = "10M+", label = "İzlenen olay")
            Figure(value = "500+", label = "Etkin proje")
            // Bir yüzdenin yazılışı dile göre değişir; içinde harf olmadığı için çeviri dosyası onu bilmez.
            Figure(value = said(tr = "%99,9", en = "99.9%"), label = "Çalışma süresi")
        }
        Copyright(modifier = Modifier.padding(top = 24.dp))
    }
}

/** Vitrindeki bir sayı ve ne olduğu. */
@Composable
private fun Figure(
    value: String,
    label: String
) {
    Column {
        PantrixText(text = value, style = PantrixTheme.typography.headline)
        PantrixText(text = label, style = PantrixTheme.typography.footnote)
    }
}

/** Uygulamanın logosu: birincil renkte bir karenin içinde bir grafik ve adı. */
@Composable
private fun Logo() {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(PantrixTheme.colors.primary.color, PantrixTheme.shapes.md),
            contentAlignment = Alignment.Center
        ) {
            PantrixIcon(DemoIcons.Chart, contentDescription = null, tint = PantrixTheme.colors.primary.onColor)
        }
        PantrixText(text = "Pantrix", style = PantrixTheme.typography.title)
    }
}

/** Telif satırı; form tarafının bar'ında ikincil yazı renginde ve ortalı, iki satıra bölünse de. */
@Composable
private fun Copyright(
    modifier: Modifier = Modifier,
    inABar: Boolean = false
) {
    PantrixText(
        text = "© 2026 Pantrix. Tüm hakları saklıdır. by @developersancho.",
        modifier = modifier,
        style = PantrixTheme.typography.footnote,
        color = if (inABar) PantrixTheme.colors.textSecondary else Color.Unspecified,
        textAlign = if (inABar) TextAlign.Center else null
    )
}

/** Form tarafının üst ucundaki dil menüsü: seçili dilin yanında bir işaret. */
@Composable
private fun LanguageMenu() {
    var open by remember { mutableStateOf(false) }
    var language by rememberSaveable { mutableStateOf("tr") }
    PantrixMenu(
        visible = open,
        onDismissRequest = { open = false },
        anchor = {
            PantrixIconButton(
                imageVector = DemoIcons.Globe,
                contentDescription = "Dil",
                onClick = { open = true },
                tagKey = "language"
            )
        },
        alignment = PopoverAlignment.End,
        tagKey = "language"
    ) {
        PantrixMenuItem(text = "Türkçe", onClick = { language = "tr" }, selected = language == "tr", tagKey = "tr")
        PantrixMenuItem(text = "English", onClick = { language = "en" }, selected = language == "en", tagKey = "en")
    }
}

/** Yönetim panelinin giriş formu: başlığı, e-posta ve şifre, şifreyi unutanın yolu, "beni hatırla" ve giriş düğmesi. */
@Composable
private fun ColumnScope.SignInForm() {
    val report = LocalExampleEvents.current
    val email = rememberTextFieldState()
    val password = remember { TextFieldState() }
    var keep by rememberSaveable { mutableStateOf(false) }
    Heading(title = "Tekrar hoş geldin", line = "Devam etmek için hesabına giriş yap")
    Spacer(Modifier.height(24.dp))
    PantrixTextField(
        state = email,
        modifier = Modifier.fillMaxWidth(),
        label = "E-posta",
        placeholder = "ad@ornek.com",
        leadingIcon = { PantrixIcon(DemoIcons.Mail, contentDescription = null) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        tagKey = "email"
    )
    Spacer(Modifier.height(16.dp))
    PantrixSecureTextField(
        state = password,
        modifier = Modifier.fillMaxWidth(),
        label = "Şifre",
        leadingIcon = { PantrixIcon(DemoIcons.Lock, contentDescription = null) },
        tagKey = "password"
    )
    PantrixLink(
        text = "Şifreni mi unuttun?",
        onClick = { report("Şifre sıfırlama istendi") },
        modifier = Modifier.align(Alignment.End).padding(vertical = 12.dp),
        tagKey = "forgot"
    )
    PantrixCheckbox(checked = keep, onCheckedChange = { keep = it }, label = "Beni hatırla", tagKey = "remember")
    Spacer(Modifier.height(16.dp))
    PantrixButton(
        text = "Giriş yap",
        onClick = { report("Giriş yapıldı: ${email.text}") },
        enabled = email.text.isNotEmpty() && password.text.isNotEmpty(),
        fullWidth = true,
        shape = PantrixTheme.shapes.full,
        tagKey = "sign_in"
    )
}

/** Formun altındaki kayıt yolu: bir çizgi, üstünde sorusu, altında düğmesi. */
@Composable
private fun SignUpInstead() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PantrixHorizontalDivider(label = "HESABIN YOK MU?")
        PantrixButton(
            text = "Kaydol",
            onClick = {},
            variant = ButtonVariant.Outline,
            fullWidth = true,
            shape = PantrixTheme.shapes.full,
            tagKey = "sign_up"
        )
    }
}

/** Formun altındaki giriş yolu: bir hesabı olan için. */
@Composable
private fun ColumnScope.SignInInstead() {
    PantrixLink(
        text = "Hesabın var mı? Giriş yap",
        onClick = {},
        modifier = Modifier.align(Alignment.CenterHorizontally),
        tagKey = "sign_in_instead"
    )
}

/** Bir formun başı: ortalanmış başlığı ve altında bir satır. */
@Composable
private fun ColumnScope.Heading(
    title: String,
    line: String
) {
    PantrixText(
        text = title,
        modifier = Modifier.align(Alignment.CenterHorizontally),
        style = PantrixTheme.typography.headline,
        role = TextRole.Heading(level = 1)
    )
    PantrixText(
        text = line,
        modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp),
        color = PantrixTheme.colors.textSecondary
    )
}

/** Slaytlı vitrin: kütüphanenin üç özelliği, sırayla. */
@Composable
private fun Highlights() {
    var page by rememberSaveable { mutableIntStateOf(0) }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        PantrixCarousel(
            pageCount = HIGHLIGHTS.size,
            currentPage = page,
            onPageChange = { page = it },
            loop = true,
            autoAdvanceMillis = 5000,
            contentDescription = "Öne çıkanlar",
            tagKey = "highlights"
        ) { index ->
            val (title, line) = HIGHLIGHTS[index]
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                PantrixText(text = title, style = PantrixTheme.typography.headline)
                PantrixText(text = line, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

/** Slaytlı girişin kısa formu: e-posta, şifre ve düğmesi. */
@Composable
private fun ColumnScope.ShortSignIn() {
    val email = rememberTextFieldState()
    val password = remember { TextFieldState() }
    Heading(title = "Giriş yap", line = "Ekibin seni bekliyor")
    Spacer(Modifier.height(24.dp))
    PantrixTextField(state = email, modifier = Modifier.fillMaxWidth(), label = "E-posta", tagKey = "email")
    Spacer(Modifier.height(16.dp))
    PantrixSecureTextField(state = password, modifier = Modifier.fillMaxWidth(), label = "Şifre", tagKey = "password")
    Spacer(Modifier.height(24.dp))
    PantrixButton(text = "Giriş yap", onClick = {}, fullWidth = true, tagKey = "sign_in")
}

/** Resmin üstündeki yazı: vitrinin dibinde bir başlık ve bir satır. */
@Composable
private fun PictureCaption() {
    Column(modifier = Modifier.fillMaxSize()) {
        Spacer(Modifier.weight(1f))
        PantrixText(text = "Ekibini bir araya getir", style = PantrixTheme.typography.headline)
        PantrixText(text = "Ürünün, verin ve ekibin tek bir yerde.", modifier = Modifier.padding(top = 8.dp))
    }
}

/** Kayıt formu: ad, e-posta, şifre ve düğmesi. */
@Composable
private fun ColumnScope.SignUpForm() {
    val name = rememberTextFieldState()
    val email = rememberTextFieldState()
    val password = remember { TextFieldState() }
    Heading(title = "Hesap oluştur", line = "Birkaç adımda başla")
    Spacer(Modifier.height(24.dp))
    PantrixTextField(state = name, modifier = Modifier.fillMaxWidth(), label = "Ad", tagKey = "name")
    Spacer(Modifier.height(16.dp))
    PantrixTextField(state = email, modifier = Modifier.fillMaxWidth(), label = "E-posta", tagKey = "email")
    Spacer(Modifier.height(16.dp))
    PantrixSecureTextField(state = password, modifier = Modifier.fillMaxWidth(), label = "Şifre", tagKey = "password")
    Spacer(Modifier.height(24.dp))
    PantrixButton(text = "Kaydol", onClick = {}, fullWidth = true, tagKey = "sign_up")
}

/** Şifre sıfırlama formu: e-posta ve bağlantıyı gönderen düğme; gönderilince söyler. */
@Composable
private fun ColumnScope.ResetForm() {
    val email = rememberTextFieldState()
    var sent by rememberSaveable { mutableStateOf(false) }
    Heading(title = "Şifreni sıfırla", line = "E-posta adresine bir bağlantı gönderelim")
    Spacer(Modifier.height(24.dp))
    PantrixTextField(state = email, modifier = Modifier.fillMaxWidth(), label = "E-posta", tagKey = "email")
    Spacer(Modifier.height(24.dp))
    PantrixButton(
        text = if (sent) "Bağlantı gönderildi" else "Bağlantıyı gönder",
        onClick = { sent = true },
        enabled = email.text.isNotEmpty() && !sent,
        fullWidth = true,
        tagKey = "send"
    )
}

/** Bir örnek ekranın yeri: kenarlı bir yüzey, bir ekran gibi sınırlı bir yükseklikte. */
@Composable
private fun ShowcaseExampleFrame(content: @Composable () -> Unit) {
    PantrixSurface(
        modifier = Modifier.fillMaxWidth().height(SHOWCASE_EXAMPLE_HEIGHT),
        border = PantrixTheme.colors.divider
    ) {
        Box { content() }
    }
}

/** Bir örnek ekranın yüksekliği: bir giriş formunu bütünüyle gösterecek kadar. */
private val SHOWCASE_EXAMPLE_HEIGHT = 640.dp

/** Yönetim panelinin markasının laciverti. */
private val NAVY = Color(0xFF131F4B)

/** Resmin yerinde duran renk geçişi: bir gün batımı. */
private val SUNSET = listOf(Color(0xFFF59E0B), Color(0xFFDB2777), Color(0xFF4C1D95))

/** Slaytlı vitrinin slaytları: başlığı ve cümlesi. */
private val HIGHLIGHTS = listOf(
    "Her cihazda bir tasarım" to "Telefon, tablet ve katlanan telefon aynı bileşenlerle çizilir.",
    "Pencereye göre düzen" to "Ekranlar dar pencerede sadeleşir, genişledikçe açılır.",
    "Erişilebilir, baştan" to "TalkBack, klavye ve kontrast her bileşenin içinde."
)

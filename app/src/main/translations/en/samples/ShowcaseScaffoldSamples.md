# samples/ShowcaseScaffoldSamples.kt

> Bir yönetim panelinin girişi
Signing in to an admin panel

> Bir yönetim panelinin giriş ekranı. Vitrin lacivert ve kenardan kenaradır (`frame = ShowcaseFrame.Edge`): üstte logo, ortada bir müşterinin sözü, altta sayılar ve telif satırı. Form tarafının üst bar'ının sonunda dil menüsü durur (`topBar`); seçili dilin yanında bir işaret vardır (`PantrixMenuItem`'ın `selected`'ı). Pencere seçicide "Kısa"ya ya da "Geniş"e geç: vitrin formun yanına gelir. "Dar"da vitrin gider; logo üst bar'ın başına, telif satırı alt bar'a (`bottomBar`) geçer, ikisi de vitrinin gösterilip gösterilmediğine bakar (`showcaseShown`), ve her bar'ı formdan bir çizgi ayırır. "Giriş yap" iki alan da dolunca açılır.
An admin panel's sign-in screen. The showcase is navy and reaches the edges (`frame = ShowcaseFrame.Edge`): the logo at the top, a customer's words in the middle, the figures and the copyright line at the bottom. The language menu stands at the end of the form side's top bar (`topBar`); the chosen language has a check beside it (`PantrixMenuItem`'s `selected`). Switch the window picker to "Short" or "Wide": the showcase comes beside the form. In "Narrow" the showcase goes; the logo moves to the start of the top bar and the copyright line into the bottom bar (`bottomBar`), each looking at whether the showcase is shown (`showcaseShown`), and a line parts each bar from the form. "Sign in" is enabled once both fields are filled.

> "Giriş"
"Sign in"

> "Kaydol"
"Sign up"

> "Şifre sıfırlama"
"Password reset"

> "Girişe dön"
"Back to sign in"

> "Sayfa bulunamadı"
"Page not found"

> "Yardım merkezi"
"Help centre"

> "Aradığın sayfa yok"
"The page you are looking for is not here"

> "Adres yanlış yazılmış ya da sayfa taşınmış olabilir."
"The address may be mistyped, or the page may have moved."

> "“Pantrix, mobil kullanıcılarımızı anlama biçimimizi değiştirdi. Edindiğimiz içgörüler, üç ayda "
"“Pantrix changed how we understand our mobile users. The insights we gained helped us increase "

> "elde tutmayı yüzde 40 artırmamızı sağladı.”"
"retention by 40 percent in three months.”"

> "— Ürün müdürü, bir oyun stüdyosu"
"— Head of product, a game studio"

> "10M+"
"10M+"

> "İzlenen olay"
"Events tracked"

> "Etkin proje"
"Active projects"

> "Çalışma süresi"
"Uptime"

> "Pantrix"
"Pantrix"

> "© 2026 Pantrix. Tüm hakları saklıdır. by @developersancho."
"© 2026 Pantrix. All rights reserved. by @developersancho."

> "Dil"
"Language"

> "Türkçe"
"Türkçe"

> "English"
"English"

> "Tekrar hoş geldin"
"Welcome back"

> "Devam etmek için hesabına giriş yap"
"Sign in to your account to continue"

> "E-posta"
"Email"

> "ad@ornek.com"
"name@example.com"

> "Şifre"
"Password"

> "Şifreni mi unuttun?"
"Forgot your password?"

> "Şifre sıfırlama istendi"
"A password reset was asked for"

> "Beni hatırla"
"Remember me"

> "Giriş yap"
"Sign in"

> "Giriş yapıldı: ${email.text}"
"Signed in: ${email.text}"

> "HESABIN YOK MU?"
"DON'T HAVE AN ACCOUNT?"

> "Hesabın var mı? Giriş yap"
"Have an account? Sign in"

> "Öne çıkanlar"
"Highlights"

> "Ekibin seni bekliyor"
"Your team is waiting for you"

> "Ekibini bir araya getir"
"Bring your team together"

> "Ürünün, verin ve ekibin tek bir yerde."
"Your product, your data and your team in one place."

> "Hesap oluştur"
"Create an account"

> "Birkaç adımda başla"
"Get started in a few steps"

> "Ad"
"Name"

> "Şifreni sıfırla"
"Reset your password"

> "E-posta adresine bir bağlantı gönderelim"
"We will send a link to your email address"

> "Bağlantı gönderildi"
"Link sent"

> "Bağlantıyı gönder"
"Send the link"

> "Her cihazda bir tasarım"
"One design on every device"

> "Telefon, tablet ve katlanan telefon aynı bileşenlerle çizilir."
"The phone, the tablet and the folding phone are drawn with the same components."

> "Pencereye göre düzen"
"A layout for the window"

> "Ekranlar dar pencerede sadeleşir, genişledikçe açılır."
"Screens grow simpler in a narrow window and open up as it widens."

> "Erişilebilir, baştan"
"Accessible from the start"

> "TalkBack, klavye ve kontrast her bileşenin içinde."
"TalkBack, the keyboard and contrast are inside every component."

> // Örnek bir pencere değil, sayfanın içinde bir kutudur: sistem çubuklarının payı uygulamanındır.
// The example is not a window but a box in the page: the room of the system's bars is the app's.

> // Bir yüzdenin yazılışı dile göre değişir; içinde harf olmadığı için çeviri dosyası onu bilmez.
// How a percentage is written depends on the language; with no letters in it, the translation file does not know it.

> Slaytlı bir giriş
Signing in beside slides

> Vitrinde dönen slaytlar (`PantrixCarousel`): her biri bir başlık ve bir cümle. `showcaseFrom = WindowWidthClass.Medium` ile vitrin 600 dp'den itibaren görünür, "Orta"da da. "Kitap"ta vitrin bir yarıda, form öbür yarıdadır ve katlanma yerinde buluşurlar; "Masa"da yalnızca form kalır. "Dar"da vitrin hiç kurulmaz: slaytları dönmez.
Slides that turn in the showcase (`PantrixCarousel`): each a heading and a sentence. With `showcaseFrom = WindowWidthClass.Medium` the showcase is shown from 600 dp on, in "Medium" too. In "Book" the showcase is in one half and the form in the other, and they meet at the fold; in "Tabletop" only the form is left. In "Narrow" the showcase is not composed at all: its slides do not turn.

> Bir resmin üstünde kayıt
Signing up on a picture

> Bir resmin üstünde kayıt. Resmin yerinde bir renk geçişi durur: vitrinin zemini (`showcaseBackground`) ve kartın arkası (`backdrop`). Vitrin sondadır (`showcaseSide = ShowcaseSide.End`); `scrim = ShowcaseScrim.Bottom` altındaki yazı okunsun diye zemini aşağıya doğru koyulaştırır. Vitrin kartın içinde kendi köşeleriyle durur (`showcaseInset`). "Geniş"te düzen bir karttır, `ShowcaseFrame.Adaptive` onu Large'dan itibaren öyle çizer; "Kısa"da kenardan kenaradır.
Signing up on a picture. A gradient stands where the picture would: the showcase's background (`showcaseBackground`) and what the card stands on (`backdrop`). The showcase is at the end (`showcaseSide = ShowcaseSide.End`); `scrim = ShowcaseScrim.Bottom` deepens the background towards its foot so that the line at the bottom reads. The showcase stands in the card with corners of its own (`showcaseInset`). In "Wide" the layout is a card, which `ShowcaseFrame.Adaptive` draws from Large on; in "Short" it reaches the edges.

> Şifre sıfırlama
Password reset

> Vitrinsiz bir ekran: yalnızca form. "Geniş"te form kendi genişliğinde bir karttır, zeminin ortasında; daha dar pencerede kenardan kenaradır. `footer` girişe dönmenin yoludur.
A screen with no showcase: the form alone. In "Wide" the form is a card of its own width in the middle of the backdrop; in a narrower window it reaches the edges. `footer` is the way back to signing in.

> Bulunamayan bir sayfa
A page not found

> Bulunamayan bir sayfa, `formLayout = ShowcaseFormLayout.Spread` ile: logo yukarıda, söz tarafın ortasında, yardım bağlantısı altında ve telif satırı alt bar'da (`bottomBar`). Vitrin temanın nötr renginde büyük bir "404"tür: verilen renk temanınsa, üstündeki yazının rengi de onunla gelir.
A page not found, with `formLayout = ShowcaseFormLayout.Spread`: the logo at the top, the words in the middle of the side, the help link under them and the copyright line in the bottom bar (`bottomBar`). The showcase is a large "404" in the theme's neutral colour: a colour that is the theme's brings the colour of what is written on it with it.

> Uygulamanın kabuğunun dışında duran bir ekran: giriş, kayıt, şifre sıfırlama, bir davet, bir karşılama, bulunamayan bir sayfa. Bir yanda vitrin durur, bir resim, bir söz ya da slaytlar; öbür yanda form. Dar bir yerde yalnızca form kalır. Bu sayfadaki ekranlar kenarlı bir yüzeyin içindedir; kartın pencere seçicisiyle aynı ekranın dar ve geniş hâli görülür.
A screen that stands outside the app's shell: sign in, sign up, a password reset, an invitation, a welcome, a page not found. A showcase stands on one side, a picture, a quote or slides, and the form on the other. In a narrow room only the form is left. The screens on this page stand inside a bordered surface; the card's window picker shows the same screen narrow and wide.

> **Vitrin.** `showcase` scaffold `showcaseFrom` kadar genişleyince formun yanında durur, varsayılanı Expanded; `showcaseSide` hangi yanda duracağını söyler. Daha dar bir yerde hiç kurulmaz: slaytları dönmez, resimleri yüklenmez. Scaffold pencereye değil kendi genişliğine bakar.
**Showcase.** `showcase` stands beside the form once the scaffold is as wide as `showcaseFrom`, Expanded by default; `showcaseSide` says which side it stands on. In a narrower room it is not composed at all: its slides do not turn and its pictures are not loaded. The scaffold goes by its own width, not the window's.

> **Vitrinin zemini.** `showcaseBackground` vitrini kenarlarına kadar doldurur, bir resim ya da bir renk geçişi, sistem çubuklarının altına kadar; `showcase`'in tuttukları onlardan kaçınır. `scrim` zemini, üstündeki yazı okunsun diye koyulaştırır. Vitrin kendi renkleriyle çizilir (`ShowcaseScaffoldColors`).
**The showcase's background.** `showcaseBackground` fills the showcase to its edges, a picture or a gradient, under the system's bars; what `showcase` holds keeps clear of them. `scrim` deepens the background so that what is written on it reads. The showcase is drawn in its own colours (`ShowcaseScaffoldColors`).

> **Form.** `content` formdur, tarafının ortasında ve stilin form genişliğinden geniş değil. `header` üstünde durur, bir başlık; `footer` altında, bir kayıt yolu. `formLayout` üçünü tarafın yüksekliğinin ortasında bir arada ya da ayrı tutar: başlık yukarıda, alt kısım dipte.
**Form.** `content` is the form, in the middle of its side and no wider than the style's form width. `header` stands above it, a heading; `footer` under it, a way to sign up. `formLayout` keeps the three together in the middle of the side's height, or apart: the header at the top, the footer at the foot.

> **Bar'lar.** `topBar` form tarafının üstünde boydan boya bir satırdır, başında logo, sonunda dil; `bottomBar` dibinde bir satır, bir telif satırı. Form aralarında kaydıkça yerlerinde kalırlar. Vitrin gösterilmediğinde her bar'ı formdan bir çizgi ayırır; içi boş bir bar yer kaplamaz. Hepsi vitrinin gösterilip gösterilmediğini bilir (`showcaseShown`): vitrinin geniş pencerede taşıdığı logo dar pencerede üst bar'ın başına geçer.
**Bars.** `topBar` is a row across the top of the form's side, a logo at its start and a language at its end; `bottomBar` a row across its foot, a line of copyright. They stay where they are as the form scrolls between them. Where the showcase is not shown, a line parts each bar from the form; a bar with nothing in it takes no room. Each knows whether the showcase is shown (`showcaseShown`): the logo the showcase carries in a wide window moves to the start of the top bar in a narrow one.

> **Çerçeve.** `ShowcaseFrame.Adaptive` ile Large'dan itibaren scaffold, `backdrop`'un ortasında bir karttır; vitrinsiz bir kart formun genişliğinde ve tuttukları kadar uzundur. Daha dar pencerede ve `ShowcaseFrame.Edge` ile her genişlikte pencerenin kenarlarına uzanır.
**Frame.** With `ShowcaseFrame.Adaptive`, from Large on, the scaffold is a card in the middle of `backdrop`; a card with no showcase is the form's width and as tall as what it holds. In a narrower window, and with `ShowcaseFrame.Edge` at every width, it reaches the window's edges.

> **Katlanabilir.** Dikey bir katlanma yerinde vitrin bir yarıda, form öbür yarıdadır; ikisi katlanma yerinde buluşur. Yatay bir katlanma yerinde yalnızca form kalır.
**Foldable.** At an upright fold the showcase is in one half and the form in the other; the two meet at the fold. At a fold lying across only the form is left.

> **Paylar ve klavye.** Scaffold kabuğun dışında durduğu için durum ve gezinme çubuklarından ve ekranın kesiğinden kendisi kaçınır (`windowInsets`). Yalnızca form tarafı kayar; ekran klavyesinin üstünde biter, odak alan alan görünür kalır.
**Room and keyboard.** The scaffold stands outside the shell, so it keeps clear of the status and navigation bars and the display's cut-out itself (`windowInsets`). Only the form's side scrolls; it ends above the on-screen keyboard, and a field that takes the focus stays in view.

> **Hatırladıkları.** Form da vitrin de düzen ne olursa olsun tek bir yerde kurulur: bir alana yazılan, bir slaytın yeri, telefon yan çevrilince ya da katlanan telefon açılınca yerinde kalır. Pencere seçicide bir alana yaz ve "Dar"dan "Geniş"e geç.
**What it remembers.** The form and the showcase are each composed in one place whatever the layout: what is typed in a field and a slide's place stay as a phone is turned on its side or a folding phone is opened. Type in a field and switch the window picker from "Narrow" to "Wide".

> **TalkBack, olay ve etiketler.** `title` çizilmez: TalkBack'e ekranın adıdır. Form, vitrin nerede durursa dursun önce okunur ve odak önce ona gelir. `tagKey` verilen ekran her açılışında bir `show` olayı bildirir; içine konanlar `TestScope(tagKey)` içindedir.
**TalkBack, event and tags.** `title` is not drawn: it is the screen's name for TalkBack. The form is read first, and takes the focus first, wherever the showcase stands. A screen given a `tagKey` reports a `show` event each time it opens; what is put in it is inside `TestScope(tagKey)`.

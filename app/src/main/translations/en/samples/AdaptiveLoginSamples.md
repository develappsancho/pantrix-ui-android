# samples/AdaptiveLoginSamples.kt

> Tanıtım ve giriş formu
Marketing panel and sign-in form

> Ekranın tamamı, bir çerçevede. Dar pencerede yalnızca form vardır. Dar olmayan pencerede tanıtım formun yanına gelir: `Large`'a kadar formla eşit payda, `Large`'dan itibaren daha geniş ve daha büyük bir başlıkla. Kısa pencerede, yani yatay tutulan telefonda, tanıtımın maddeleri gider ve başlık kalır; çerçeve alçalır, formun satırları birbirine yaklaşır.
The whole screen, in a frame. A narrow window has the form alone. In a window that is not narrow the marketing panel comes beside the form: with a share equal to the form's up to `Large`, and from `Large` on wider and with a larger title. In a short window, that is a phone on its side, the marketing panel's items go and its title stays; the frame gets lower and the form's rows draw closer together.

> E-postanı yaz, sonra telefonu çevir: tanıtım gelip gider, yazdığın kalır.
Type your email, then turn the phone: the marketing panel comes and goes, and what you typed stays.

> Karttaki pencere seçicisi aynı şeyi telefonu çevirmeden gösterir: örneğe sabit bir pencere verir. "Dar" 360 × 800 dp'lik bir telefon, "Orta" 768 × 1024 dp'lik dik bir tablet, "Kısa" 880 × 400 dp'lik yatay bir telefon, "Geniş" 1280 × 800 dp'lik yatay bir tablettir; "Gerçek" uygulamanın penceresidir. Çerçeve seçilen pencerenin genişliğinde kurulur: "Dar" geniş bir ekranda da telefon genişliğindedir. İki panelli düzen dar bir yere sıkıştırılmaz. Karta sığmayan pencere, bir tablette "Geniş" gibi, küçültülerek bütünüyle çizilir ve seçicinin altındaki satır ölçeği söyler; %60'tan küçük çizilmesi gerekiyorsa, telefonda "Geniş" gibi, kendi boyutunda kalır ve yana kayar.
The card's window selector shows the same without turning the phone: it gives the example a fixed window. "Narrow" is a phone of 360 × 800 dp, "Medium" a tablet held upright of 768 × 1024 dp, "Short" a phone on its side of 880 × 400 dp and "Wide" a tablet on its side of 1280 × 800 dp; "Real" is the app's window. The frame is laid out as wide as the window that is picked: even on a wide screen "Narrow" is as wide as a phone. The two-pane layout is not squeezed into a narrow room. A window that does not fit the card is drawn smaller and whole, as "Wide" is on a tablet, and the line under the selector says the scale; where it would have to be drawn smaller than 60%, as "Wide" would on a phone, it keeps its own size and scrolls sideways.

> "İki yerden çağrılan"
"Called from two places"

> "Tek yerden çağrılan"
"Called from one place"

> "Tanıtım"
"Marketing"

> "Ekibinle aynı sayfada ol"
"Get on the same page as your team"

> "Siparişleri, stokları ve müşterileri tek yerden yönet."
"Manage orders, stock and customers from one place."

> "Giriş yap"
"Sign in"

> "E-posta"
"Email"

> "ad@ornek.com"
"name@example.com"

> "Şifre"
"Password"

> "Beni hatırla"
"Remember me"

> "Şifremi unuttum"
"Forgot password?"

> "Gerçek zamanlı stok"
"Real-time stock"

> "Tek tıkla fatura"
"One-click invoices"

> "Ekip içi notlar"
"Team notes"

> // Çerçevenin yüksekliği de pencereye uyar: yatay telefonda sayfanın kendisi kısadır.
// The frame's height follows the window too: on a phone on its side the page itself is short.

> // YANLIŞ: alan iki ayrı yerden çağrılıyor. Pencere sınıf değiştirince yazılan silinir.
// WRONG: the field is called from two separate places. What was typed is wiped when the window changes class.

> // DOĞRU: alan her düzende aynı çağrıdır. Gelip giden, yanındaki tanıtımdır.
// RIGHT: the field is the same call in every layout. What comes and goes is the marketing panel beside it.

> // Gelip giden, hatırlayacak bir şeyi olmayan bir ek: düz `if` yeter.
// An extra that comes and goes and has nothing to remember: a plain `if` is enough.

> // Sınıfa göre bir değer: Compact'tan Expanded'a kadar formla eşit pay, Large'dan itibaren
// A value by class: an equal share with the form from Compact to Expanded, wider from Large on.

> // daha geniş. Medium ve Expanded verilmedi, Compact'ın değerini alırlar.
// Medium and Expanded are left out and take Compact's value.

> // Zemini markanın kabı olan bir yüzey, içindeki yazıya o zeminle eşleşen rengi kendisi verir.
// A surface whose ground is the brand's container: it gives its text the colour paired with that ground by itself.

> // Pencere elde olmadan tek bir değer: `responsive`, temanın penceresinin `byWidth`'idir.
// A single value without the window at hand: `responsive` is `byWidth` of the theme's window.

> // Yazı stili de sınıfa göre seçilen bir değerdir.
// The type style is a value picked by class too.

> // Kısa pencere, yani yatay tutulan telefon: genişlik yeter ama yükseklik yetmez. Maddeler gider.
// A short window, that is a phone on its side: enough width, but not enough height. The items go.

> // Yüksekliğe göre bir değer: kısa pencerede satırlar birbirine yaklaşır.
// A value by height: in a short window the rows draw closer together.

> İki yerden ve tek yerden çağrılan alan
A field called from two places and from one

> Bu ekranın asıl dersi, tek bir alanla. Üstteki alan dar ve geniş düzen için iki ayrı yerden çağrılır; Compose bunları iki ayrı alan sayar. Alttaki her düzende aynı çağrıdır: yalnızca yanındaki tanıtım gelir ve gider.
This screen's real lesson, with a single field. The upper field is called from two separate places, one for the narrow layout and one for the wide; Compose counts them as two separate fields. The lower one is the same call in every layout: only the marketing panel beside it comes and goes.

> İki alana da bir şey yaz, sonra karttaki pencere seçicisinden "Dar" ile "Geniş" arasında geç: iki yerden çağrılan alan boşalır, tek yerden çağrılan yazdığını korur. Kullanıcı için ilki, telefonu çevirdiğinde yazdığı e-postanın silinmesidir.
Type something into both fields, then switch between "Narrow" and "Wide" in the card's window selector: the field called from two places is emptied, and the one called from one place keeps what you typed. For a user, the first is the email they typed being wiped when they turn the phone.

> Örnek vaka: solda tanıtım, sağda giriş formu olan bir ekran. Dar pencerede tanıtım gider, form kalır.
Case study: a screen with a marketing panel on the left and a sign-in form on the right. In a narrow window the marketing panel goes and the form stays.

> Bu bir ekrandır, o yüzden pencereye sorar (`PantrixTheme.window`). En önemli kuralı: form tek bir yerden çağrılır. Tanıtım `if` ile gelir ve gider, form ise her düzende aynı `SignInForm()` çağrısıdır. Bu yüzden e-posta alanına yazılan metin, pencere daralıp genişlerken ya da telefon çevrilirken yerinde kalır. Formu dar ve geniş düzen için iki ayrı yerden çağırmak, sınıf değişince yazılanı silerdi.
This is a screen, so it asks the window (`PantrixTheme.window`). Its most important rule: the form is called from a single place. The marketing panel comes and goes with an `if`, while the form is the same `SignInForm()` call in every layout. That is why the text typed into the email field stays where it is as the window narrows and widens, or as the phone is turned. Calling the form from two separate places, for the narrow layout and for the wide one, would wipe what was typed when the class changes.

> Gerçek bir uygulamada bu ekran pencerenin tamamını kaplar; burada sayfanın içinde, bir çerçevede durur. Kütüphane bu düzeni hazır da verir: `PantrixShowcaseScaffold` ("Showcase Scaffold" sayfası). Bu sayfa onu pencereye sorarak elle kurmayı gösterir.
In a real app this screen fills the whole window; here it stands inside the page, in a frame. The library gives this layout ready-made too: `PantrixShowcaseScaffold` (the "Showcase Scaffold" page). This page shows building it by hand, by asking the window.

> **Tanıtım yalnızca yer varken.** `if (!window.isNarrow) MarketingPanel()`: tanıtım yalnızca dar olmayan pencerede gösterilir. Gelip giden, hatırlayacak bir şeyi olmayan bir ek için düz `if` yeter.
**The marketing panel only where there is room.** `if (!window.isNarrow) MarketingPanel()`: the marketing panel is shown only in a window that is not narrow. For an extra that comes and goes and has nothing to remember, a plain `if` is enough.

> **Form tek yerden.** Compose bir composable'ın hatırladıklarını çağrıldığı yere bağlar: form hep aynı yerden çağrıldığı için tanıtım gelip giderken durumu durur.
**The form from one place.** Compose ties what a composable remembers to the place it is called from: since the form is always called from the same place, its state stays while the marketing panel comes and goes.

> **Sınıfa göre pay ve yazı stili.** `window.byWidth(compact = 1f, large = 1.25f)`: tanıtımın payı `Large`'dan itibaren büyür. Başlığının yazı stili de sınıfa göre seçilen bir değerdir.
**Share and type style by class.** `window.byWidth(compact = 1f, large = 1.25f)`: the marketing panel's share grows from `Large` on. The type style of its title is a value picked by class too.

> **İç boşluk.** `responsive(compact = 16.dp, medium = 24.dp, large = 40.dp)`: iç boşluk sınıfa göre artar. Pencerenin kendisine ihtiyacı olmayan composable'da `byWidth`'in kısa yazımıdır.
**Padding.** `responsive(compact = 16.dp, medium = 24.dp, large = 40.dp)`: the padding grows with the class. It is the short form of `byWidth`, for a composable that does not need the window itself.

> **Kısa pencere.** Tanıtımın maddeleri `if (!window.isShort)` içindedir: `BENEFITS` listesinin her maddesi için bir `Benefit(...)`. Yatay telefonda genişlik yeter ama yükseklik yetmez; maddelere yer yoktur, başlık kalır.
**A short window.** The marketing panel's items are inside `if (!window.isShort)`: one `Benefit(...)` for each item of the `BENEFITS` list. A phone on its side has enough width but not enough height; there is no room for the items, and the title stays.

> **Yüksekliğe göre değer.** `window.byHeight(compact = 300.dp, medium = 460.dp)`: ekranın yüksekliği kısa pencerede küçülür, formun satır aralığı da.
**A value by height.** `window.byHeight(compact = 300.dp, medium = 460.dp)`: the screen's height shrinks in a short window, and so does the spacing between the form's rows.

> **Form genişlemez.** `widthIn(max = 360.dp)`: form en çok 360 dp'dir ve kendisine ayrılan yerin ortasında durur; yer kısaysa kendi içinde kayar. Her şey sınıfla çözülmez.
**The form does not widen.** `widthIn(max = 360.dp)`: the form is 360 dp wide at most and stands in the centre of the room set aside for it; where that room is short, it scrolls within itself. Not everything is settled by a class.

> **Kaydedilen durum.** Formun alanları `rememberSaveable` ile hatırlar: Android etkinliği yeniden kurduğunda da yazılan, çağrı yeri aynı kaldığı için geri gelir.
**Saved state.** The form's fields remember with `rememberSaveable`: what was typed comes back when Android builds the activity again too, since the call site has stayed the same.

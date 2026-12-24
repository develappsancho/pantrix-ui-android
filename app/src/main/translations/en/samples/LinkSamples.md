# samples/LinkSamples.kt

> Bir işi çalıştıran bağlantı
A link that runs an action

> En yalın hâli: bir yazı ve basılınca çalışan `onClick`. Bağlantı temanın `primary` renginde ve altı çizili yazılır. "Şifremi unuttum"a bas: uygulamanın snackbar'ı haber verir.
At its plainest: a text and an `onClick` that runs when it is pressed. The link is written underlined, in the theme's `primary` colour. Press "Forgot my password": the app's snackbar lets you know.

> `tagKey` verildi: bu bağlantı otomasyonda `Link_forgot_password` etiketiyle bulunur.
It is given a `tagKey`: automation finds this link by the tag `Link_forgot_password`.

> "Şifremi unuttum"
"Forgot my password"

> "Sıfırlama bağlantısı gönderildi"
"Reset link sent"

> "Gizlilik politikası"
"Privacy policy"

> "https://example.com/privacy"
"https://example.com/privacy"

> "Kampanya koşulları"
"Campaign terms"

> "Kampanya koşulları açıldı"
"Campaign terms opened"

> "Hesabımı sil"
"Delete my account"

> "Yeni sürüm hazır."
"A new version is ready."

> "Daha fazla bilgi"
"Learn more"

> "Hesabın yok mu?"
"Don't have an account?"

> "Kayıt ol"
"Sign up"

> "Kullanım koşulları"
"Terms of use"

> "Devam ederek "
"By continuing you accept "

> "gizlilik ilkelerini"
"the privacy policy"

> " kabul etmiş olursun."
"."

> "Açıldı: $opened"
"Opened: $opened"

> "Gizlilik"
"Privacy"

> "Koşullar"
"Terms"

> "İletişim"
"Contact"

> "Yardım"
"Help"

> "Kodu yeniden gönder"
"Resend code"

> "Yakında"
"Coming soon"

> "Henüz bir olay gelmedi"
"No event yet"

> "${event.component} · ${event.action} · ${event.testTag} · external=$external"
"${event.component} · ${event.action} · ${event.testTag} · external=$external"

> "Destek sayfası"
"Support page"

> "https://example.com/support"
"https://example.com/support"

> Bir adresi açan bağlantı
A link that opens an address

> İkinci biçim `onClick` yerine `url` alır. Basılınca adres Compose'un `UriHandler`'ıyla açılır: tarayıcıda ya da o adresi karşılayan uygulamada. Görünüşü ve öteki parametreleri ilk biçimle aynıdır.
The second overload takes `url` in place of `onClick`. When it is pressed the address is opened with Compose's `UriHandler`: in the browser, or in the app that handles the address. Its look and its other parameters are the same as the first overload's.

> Kendi renginde
In its own colour

> `color` bağlantının kendi rengidir: yazısını, alt çizgisini ve basınca altında beliren tonu belirler. İlk bağlantının rengi temanın hiçbir rolünde olmayan, uygulamanın kendi moru; ikincisininki temanın `danger` rolü.
`color` is the link's own colour: it sets its text, its underline, and the tint that appears under it when it is pressed. The first link's colour is the app's own purple, which is in none of the theme's roles; the second's is the theme's `danger` role.

> Bir dolgunun üstünde
On a fill

> Bağlantı çevresindeki içerik rengine bakmaz: renk verilmezse bir dolgunun üstünde de temanın `primary` rengindedir. Dolgu `primary`'nin kendisi olduğunda o renk okunmaz; orada okunan rengi `color` ile çağıran verir, burada rolün `onColor`'ını.
A link does not look at the content colour around it: given no colour, it is in the theme's `primary` colour on a fill too. Where the fill is `primary` itself, that colour cannot be read; the caller gives the colour that reads there with `color`, here the role's `onColor`.

> Yanındaki `PantrixText`'e renk verilmedi: dolgunun içerik rengini kendiliğinden alır.
The `PantrixText` beside it is given no colour: it takes the fill's content colour by itself.

> Bir metnin yanında ve yazı stili
Beside a text, and its text style

> `style` verilmeyen bağlantı temanın `label` stilindedir, stil verilmemiş bir `PantrixText` gibi: üst satırda ikisi yan yana, aynı boyda durur.
A link given no `style` is in the theme's `label` style, like a `PantrixText` given no style: in the top row the two stand side by side, at the same size.

> Alttaki bağlantıya `style = PantrixTheme.typography.footnote` verildi: bir formun altındaki küçük bağlantı. Yazı küçülse de bağlantının yüksekliği 48dp'den az olmaz; genişliği yazısı kadardır ve üstündeki satırla aynı hizada başlar.
The link below is given `style = PantrixTheme.typography.footnote`: the small link under a form. Though its text is smaller, the link is never shorter than 48dp; it is as wide as its text, and starts where the row above it starts.

> Bir cümlenin içinde
Inside a sentence

> Bir cümlenin içindeki bağlantı Compose'un kendi bağlantısıdır (`withLink`); ona `PantrixLink`'in görünüşünü `pantrixTextLinkStyles()` verir: rengi, alt çizgisi, basınca ve takılı bir klavyenin odağındayken arkasına gelen ton. Bağlantılara temanınkinden başka bir renk `color` ile verilir.
A link inside a sentence is Compose's own link (`withLink`); `pantrixTextLinkStyles()` gives it the look of `PantrixLink`: its colour, its underline, and the tint behind it while it is pressed and while a connected keyboard's focus is on it. A colour other than the theme's is given to the links with `color`.

> Bir satırdaki bağlantılar
Links in a row

> Bir cümlenin içinde durmayan bağlantılar: bir sayfanın altındaki satır. Yerleri onları zaten bağlantı diye söylese de altları çizilidir: rengi tek başına onları ayırt edemeyene ulaşmaz ve bir parmak, altlarını çizdirecek bir işaretçi taşımaz.
Links that do not stand in a sentence: the row at a page's foot. Though where they stand already says they are links, they are underlined: their colour alone does not reach someone who cannot tell it apart, and a finger carries no pointer to bring an underline up.

> Dokunma hedefi
Touch target

> Bağlantının kapladığı alan burada boyandı. Yüksekliği en az temanın dokunma hedefi, 48dp kadardır. Genişliği yazısı kadardır.
The area a link takes up is painted here. It is at least as tall as the theme's touch target, 48dp. It is as wide as its text.

> İkinci bağlantı `caption` stilinde: yazı küçülür, alanın yüksekliği aynı kalır. Kısa bir bağlantının hemen üstüne ya da altına dokunmak da ona ulaşır.
The second link is in the `caption` style: the text is smaller, and the area stays as tall. A touch just above or below a short link reaches it too.

> Devre dışı
Disabled

> `enabled = false` bağlantıyı temanın devre dışı yazı renginde çizer ve bağlantı basış almaz. Alt çizgisi kalır: çizgisiz kalsaydı düz bir yazı gibi okunurdu. "Kodu yeniden gönder"e bas: bağlantı beş saniye devre dışı kalır.
`enabled = false` draws the link in the theme's disabled text colour, and the link takes no press. It keeps its underline: without it, it would read as plain text. Press "Resend code": the link is disabled for five seconds.

> İkinci bağlantıya `color` da verildi. Devre dışı bir bağlantı, ne verilirse verilsin, temanın devre dışı rengindedir.
The second link is given a `color` as well. A disabled link is in the theme's disabled colour whatever is given.

> Tıklamanın bildirimi
Reporting a click

> Her tıklama temanın `analytics`'ine bir olay olarak bildirilir: bileşeni `Link`, eylemi `click`. Olayın `external` değeri bağlantının bir işi mi çalıştırdığını (`false`), bir adresi mi açtığını (`true`) söyler; adresin kendisi olayda yoktur.
Every click is reported to the theme's `analytics` as an event: its component is `Link` and its action `click`. The event's `external` value says whether the link ran an action (`false`) or opened an address (`true`); the address itself is not in the event.

> Buradaki iki bağlantı, yalnızca `analytics` verilen bir temanın içinde: gelen son olay altlarında yazar. Birine bas.
The two links here are inside a theme that is given only `analytics`: the last event to arrive is written under them. Press one.

> Tek başına duran bağlantı: bir cümlenin içindeki bir sözcük değil, kendi başına bir yazı. Bir işi çalıştırır ya da bir web sayfasını açar: bir giriş formunun altındaki "Şifremi unuttum", bir sayfanın altındaki "Gizlilik politikası". Altı çizilidir ve temanın `primary` rengindedir.
A link on its own: not a word inside a sentence, but a text by itself. It runs an action or opens a web page: the "Forgot my password" under a sign-in form, the "Privacy policy" at the bottom of a page. It is underlined, and in the theme's `primary` colour.

> **İki biçim.** `onClick` alan bağlantı bir işi çalıştırır. `url` alan, adresi Compose'un `UriHandler`'ıyla açar: tarayıcıda ya da o adresi karşılayan uygulamada. Cihazda o adresi açacak bir şey yoksa basış bir şey yapmaz.
**Two overloads.** A link that takes `onClick` runs an action. One that takes `url` opens the address with Compose's `UriHandler`: in the browser, or in the app that handles the address. Where nothing on the device opens that address, the press does nothing.

> **Hep altı çizili.** Bağlantı yalnızca rengiyle ayrılmaz: iki rengi ayırt edemeyen biri onu altındaki çizgiden tanır. Bir parmağın, altını çizdirecek bir işaretçisi de yoktur.
**Always underlined.** A link is not told apart by its colour alone: someone who cannot tell the two colours apart knows it by the line under it. A finger has no pointer to bring an underline up, either.

> **Kendi rengi.** `color` yazıyı, alt çizgiyi ve klavye odağında ya da basılıyken altında beliren tonu belirler. Verilmezse temanın `primary` rengidir, bir dolgunun üstünde de: orada okunan rengi çağıran verir.
**Its own colour.** `color` sets the text, the underline, and the tint that appears under the link while it holds the keyboard's focus or is pressed. Left out, it is the theme's `primary` colour, on a fill too: there the caller gives the colour that reads.

> **Yazı stili.** `style` verilmezse temanın `label` stilidir, stil verilmemiş bir `PantrixText`'in stili: bir metnin yanındaki bağlantı o metinle aynı boydadır.
**Text style.** Left out, `style` is the theme's `label` style, the style of a `PantrixText` given none: a link beside a text is as large as that text.

> **Dokunma hedefi.** Yüksekliği 48dp'den, temanın en küçük dokunma hedefinden az olmaz: yazının üstüne ya da altına dokunmak da ona ulaşır. Genişliği yazısı kadardır ve üstündeki metinle aynı hizada başlar.
**Touch target.** It is never shorter than 48dp, the theme's least touch target: a touch above or below the text reaches it too. It is as wide as its text, and starts where a text above it starts.

> **Devre dışı.** `enabled = false` bağlantıyı temanın devre dışı yazı renginde çizer ve bağlantı basış almaz. Alt çizgisi kalır: izlenemeyen bir bağlantı olarak okunur, düz bir yazı olarak değil.
**Disabled.** `enabled = false` draws the link in the theme's disabled text colour, and the link takes no press. It keeps its underline: it reads as a link that cannot be followed, not as plain text.

> **Klavye.** Takılı bir klavyede bağlantı odağı da alır: odaktayken altında, odak halkasının renginde soluk bir ton belirir. Enter ona basar.
**Keyboard.** On a keyboard plugged in the link takes the focus too: with the focus, a faint tint in the focus ring's colour appears under it. Enter presses it.

> **Analitik.** Her tıklama temanın `analytics`'ine `Link` bileşeninin `click` olayı olarak bildirilir. Olay bağlantının bir adres açıp açmadığını söyler, adresin kendisini hiçbir zaman.
**Analytics.** Every click is reported to the theme's `analytics` as the `Link` component's `click` event. The event says whether the link opens an address, and never the address itself.

> **Otomasyon.** `tagKey` test etiketini kurar: `tagKey = "forgot_password"` verilen bağlantının etiketi `Link_forgot_password`'dır.
**Automation.** `tagKey` sets the test tag: a link given `tagKey = "forgot_password"` has the tag `Link_forgot_password`.

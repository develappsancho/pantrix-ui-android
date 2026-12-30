# samples/NavigationRailSamples.kt

> Üç hedef
Three destinations

> En yalın hâli: hedeflerin listesi (`items`), bulunulan hedefin anahtarı (`selected`) ve basılan hedefin anahtarını alan `onSelect`. Hedefler üstten başlayarak alt alta durur; her biri ray kadar geniştir, ikonun yanına basmak da hedefe basmaktır.
At its plainest: the list of destinations (`items`), the key of the current destination (`selected`) and `onSelect`, which is told the key of the destination that is pressed. The destinations stand one under another from the top; each is as wide as the rail, so a press beside the icon is a press on the destination too.

> Ray, çerçevenin boyu kadardır (240dp): boyu olmayan bir yerde, kayan bir sayfanın içinde, ona bir boy vermek gerekir.
The rail is as tall as the frame (240dp): in a place that has no height of its own, inside a page that scrolls, it has to be given one.

> "Dosyalar"
"Files"

> "Ara"
"Search"

> "Profil"
"Profile"

> "Açık hedef: ${destinations.first { it.key == where }.label}"
"Open destination: ${destinations.first { it.key == where }.label}"

> "Yıldızlı"
"Starred"

> "Gelen"
"Inbox"

> "$unread okunmamış"
"$unread unread"

> "Menüyü aç"
"Open menu"

> "Yıldızlı iletiler"
"Starred messages"

> "Gelen kutusu: okunmamış kalmadı"
"Inbox: nothing left unread"

> "Profil ve ayarlar"
"Profile and settings"

> "\nMenü $menus kez açıldı"
"\nTimes the menu was opened: $menus"

> "Üstte"
"Top"

> "Ortada"
"Middle"

> "Altta"
"Bottom"

> "Ana sayfa"
"Home"

> "Bildirim"
"Alerts"

> "Ada Yılmaz"
"Ada Yılmaz"

> "Acme"
"Acme"

> "18.400 yıldızlı ileti"
"18,400 starred messages"

> "Klasörler"
"Folders"

> "Yeni dosyalar var"
"New files"

> "Takvim"
"Calendar"

> "128 bildirim"
"128 notifications"

> "142 okunmamış"
"142 unread"

> "Hakkında"
"About"

> // Durum çubuğunun yerinde bir şerit: rayın dolgusu arkasında sürer.
// A strip in the place of the status bar: the rail's fill goes on behind it.

> Menü düğmesinin altında üç hedef
Three destinations under a menu button

> `header` hedeflerin üstünde, rayın ortasında durur: burada menüyü açan bir düğme. Basınca yandaki alan sayar.
`header` stands over the destinations, in the middle of the rail: here, a button that opens the menu. Press it and the area beside the rail counts.

> Hedefler bir posta uygulamasınındır. "Gelen"deki rozet okunmamışları sayar: hedef açılınca sayı sıfırlanır ve rozet kalkar. TalkBack rozeti hedefin adından sonra okur: "Gelen, 3 okunmamış".
The destinations are a mail app's. The badge on "Inbox" counts the unread: when the destination is opened the count goes to zero and the badge goes away. TalkBack reads the badge after the destination's name: "Inbox, 3 unread".

> Ortada duran hedefler ve alt yuva
Destinations in the middle, and a footer

> `footer` rayın dibinde durur: burada oturum açan kişi. `alignment` hedefleri aradaki yerin ortasına ya da altına koyar: bir tableti iki elle tutan birinin başparmağına yakın. Yukarıdaki düğmelerle yerlerini değiştir; başlık ve alt yuva yerinde kalır.
`footer` stands at the rail's bottom: here the person who is signed in. `alignment` puts the destinations in the middle of the room between, or at its bottom, near the thumb of someone who holds a tablet in two hands. Change their place with the buttons above; the header and the footer stay.

> `labels = NavigationLabels.Selected` ile yalnızca bulunulan hedefin adı yazılır. Ötekine uzun bas: adı rayın yanındaki bir tooltip'te görünür.
With `labels = NavigationLabels.Selected` only the name of the destination the app is at is written. Press another and hold: its name shows in a tooltip beside the rail.

> Kısa bir rayda hedefler kayar
The destinations scroll in a short rail

> Yedi hedef, 220dp'lik bir rayda: bir rayın taşıdığı en çok hedef, hepsini gösteremeyecek kadar kısa bir yerde. Hedefler kendi içinde kayar; başlıktaki düğme kaymaz, yerinde kalır. Rayı yukarı kaydır: "Hakkında"ya kadar iner.
Seven destinations in a rail of 220dp: the most a rail takes, in a place too short to show them all. The destinations scroll by themselves; the button in the header does not scroll, it stays where it is. Scroll the rail up: it goes down as far as "About".

> "Yıldızlı"nın rozeti `compact = true` ile sayıyı temanın dilinde binlerle kısaltır: "18.4K", Türkçede "18,4 B". "Klasörler"deki rozet bir noktadır, "Profil"deki 128 "99+" olur, "Gelen"in rozeti `maxCount = 999` ile 142'yi tam yazar, "Takvim" basılamaz.
The badge on "Starred" writes its count short with `compact = true`, by the thousand, in the theme's language: "18.4K", "18,4 B" in Turkish. The badge on "Folders" is a dot, the 128 on "Profile" becomes "99+", the badge on "Inbox" writes 142 in full with `maxCount = 999`, and "Calendar" cannot be pressed.

> Yalnızca renk ile
By colour alone

> `NavigationIndicator.None` ile hap çizilmez: bulunulan hedefin ikonu ve etiketi temanın `primary` rengindedir, ötekiler ikincil yazı renginde. Basış ve odak halkası yine hapın yerinde çizilir.
With `NavigationIndicator.None` no pill is drawn: the current destination's icon and label are in the theme's `primary` colour, and the others in the secondary text colour. The press and the focus ring are still drawn in the pill's room.

> Çerçeve 440dp: yedi hedef hazır ölçüleriyle sığar ve ray kaymaz.
The frame is 440dp: the seven destinations fit at their preset sizes and the rail does not scroll.

> Stil: genişlik, aralıklar ve etiket yazısı
Style: width, gaps and the label's type

> `style` rayın ölçülerini, `labelStyle` etiketlerin yazı stilini değiştirir; yalnızca verilen alanlar değişir. İlk ray hazır hâlidir: 80dp genişliğinde, hedefleri 56dp ve 4dp arayla. İkincisi 96dp genişliğinde, hedefleri 64dp ve 12dp arayla, üstten ve alttan 16dp içeride; etiketleri `caption` ile yazılı.
`style` changes the rail's sizes, `labelStyle` the type the labels are set in; only the fields that are given change. The first rail is the preset: 80dp wide, its destinations 56dp tall and 4dp apart. The second is 96dp wide, its destinations 64dp tall and 12dp apart, 16dp in from the top and the bottom; its labels are set in `caption`.

> İkinci rayın bitiş kenarında çizgi de yok: `divider = false`. Üçüncüsünde hap ikonu ve etiketi birlikte sarar (`indicatorHoldsLabel = true`), köşeleri de temanın orta yuvarlağıdır (`indicatorShape`): etiket hapın üstünde okunan renge döner.
The second rail has no line along its end edge either: `divider = false`. In the third the pill goes round the icon and the label together (`indicatorHoldsLabel = true`), and its corners are the theme's middle ones (`indicatorShape`): the label takes the colour that reads on the pill.

> Bir rolün dolgusunda, başlığıyla
On a role's fill, with its header

> `container` temanın bir rolünün rengi olduğunda üstünde neyin okunduğunu tema bilir: `content` verilmedi, hedefler rolün eşlenik rengiyle yazıldı. Basılamayan hedef o rengin bir payıyla yazılır, kenardaki çizgi de ondan çıkar.
Where `container` is one of the theme's role colours, the theme knows what reads on it: `content` was not given, and the destinations were written in the colour the theme pairs with the role's. The destination that cannot be pressed is written in a share of that colour, and the line along the edge comes from it too.

> Başlıktaki ikon ve yazı da renk söylemiyor: temanın kendi dolgusunda kendi varsayılan renklerinde olurlardı, burada rayın üstüne yazılan renktedirler.
The icon and the text in the header name no colour either: on the theme's own fill they would be in their own default colours, and here they are in the colour that is written on the rail.

> Kendi renkleriyle
In its own colours

> Temada olmayan bir renkte ray: uygulamanın kendi moru. Dolgu (`container`) ve üstünde okunan renk (`content`) birlikte verilir; öteki hedefler, basılamayan hedef ve kenardaki çizgi o renkten çıkar. Hap ve üstündeki ikon da ayrıca verildi (`selectedContainer`, `selectedContent`).
A rail in a colour the theme does not have: the app's own purple. The fill (`container`) and the colour that reads on it (`content`) are given together; the other destinations, the one that cannot be pressed and the line along the edge come from that colour. The pill and the icon on it were given too (`selectedContainer`, `selectedContent`).

> Aynı `NavigationColors` bir `PantrixNavigationBar`'a da verilebilir: bar ile ray tek bir renk kümesiyle boyanır.
The same `NavigationColors` can be given to a `PantrixNavigationBar` too: the bar and the rail are painted with one set of colours.

> Sistem çubuklarının arkasında
Behind the system bars

> `insets` rayın üstte, altta ve başlangıç kenarında boş bıraktığı paydır: dolgu payın arkasına uzanır, başlık ve hedefler payın dışında kalır. Gerçek bir ekranda payı `PantrixScaffold` yan bar'ına verir ve ray sistem çubuklarının arkasına uzanır.
`insets` is the room the rail keeps clear at its top, its bottom and its start edge: the fill runs behind that room, and the header and the destinations stay out of it. On a real screen `PantrixScaffold` gives the insets to its side bar, and the rail runs behind the system bars.

> Burada scaffold yok: üstteki 24dp'lik şerit durum çubuğunun yerini tutuyor. Rayın dolgusu şeridin arkasında sürer, menü düğmesi şeridin altında başlar.
There is no scaffold here: the 24dp strip at the top stands in for the status bar. The rail's fill goes on behind the strip, and the menu button starts under it.

> Uygulamanın üst düzey hedefleri, geniş bir pencerenin başlangıç kenarında, alt alta: navigation bar'ın tablette, açık katlanır telefonda ve yatay tutulan büyük bir telefonda yeri. Ray, bar'ın hedeflerini ve renklerini alır: dar pencerede bar'ı, geniş pencerede rayı gösteren bir ekran ikisine de aynı listeyi verir.
The app's top-level destinations down the start edge of a wide window, one under another: the navigation bar's place on a tablet, on an open foldable and on a large phone held on its side. The rail takes a bar's destinations and its colours: a screen that shows the bar in a narrow window and the rail in a wide one gives both the same list.

> Burada raylar sayfanın içinde, boyu belli ve kenarlı bir çerçevede durur. Gerçek bir ekranda ray `PantrixScaffold`'un yan bar'ıdır: pencerenin boyu kadardır, dolgusu sistem çubuklarının arkasına uzanır.
Here the rails stand inside the page, in a bordered frame of a set height. On a real screen the rail is the side bar of a `PantrixScaffold`: it is as tall as the window, and its fill runs behind the system bars.

> **Bar ile aynı hedefler.** `items` bir `NavigationItem` listesidir: ikon, etiket, rozet, seçiliyken başka ikon ve basılamayan hedef bar'daki gibidir. Bir ray üç ile yedi hedef taşır.
**The same destinations as a bar.** `items` is a list of `NavigationItem`: the icon, the label, the badge, another icon while selected and a destination that cannot be pressed are as in a bar. A rail takes three to seven destinations.

> **Durum ekranındır.** `selected` bulunulan hedefin anahtarıdır, `onSelect` basılanınkini bildirir; bulunulan hedefe yeniden basmak da bildirilir. `selected` null ise hiçbir hedef işaretlenmez.
**The state is the screen's.** `selected` is the key of the current destination, and `onSelect` reports that of the one that is pressed; a press on the current destination is reported too. With `selected` null, no destination is marked.

> **Başlık.** `header` hedeflerin üstünde, rayın ortasında durur: menüyü açan bir düğme ya da ekranın ana işi.
**Header.** `header` stands over the destinations, in the middle of the rail: a button that opens the menu, or the screen's main action.

> **Alt yuva.** `footer` rayın dibinde durur: uygulamanın bir hedefi olmayan şey, ayarları ya da oturum açan kişi.
**Footer.** `footer` stands at the rail's bottom: what is no destination of the app's, its settings or the person who is signed in.

> **Hiza.** `alignment` hedeflerin, başlıkla alt yuvanın arasındaki yerin üstünde mi, ortasında mı, altında mı duracağını söyler.
**Alignment.** `alignment` says whether the destinations stand at the top, in the middle or at the bottom of the room between the header and the footer.

> **Etiketler.** `labels = NavigationLabels.Selected` yalnızca bulunulan hedefin adını yazar, `Never` hiçbirininkini.
**Labels.** `labels = NavigationLabels.Selected` writes the name of the destination the app is at alone, `Never` none.

> **Klavye.** Takılı bir klavyede her hedef Tab'ın bir durağıdır; yukarı ve aşağı oklar odağı hedeften hedefe taşır, bir şey seçmez.
**Keyboard.** With a connected keyboard each destination is a stop for Tab; the up and down arrows take the focus from destination to destination and choose nothing.

> **Kayan hedefler.** Hedefler raydan uzunsa kendi içinde kayar; başlık ve alt yuva yerinde kalır.
**Destinations that scroll.** Where the destinations are taller than the rail they scroll inside it; the header and the footer stay.

> **Boy.** Ray kendisine verilen yerin boyu kadardır ve o yerin bir sonu olmalıdır: bir scaffold'un yan bar'ının vardır, kayan bir sayfanın içinde boyu belli bir kutu gerekir.
**Height.** The rail is as tall as the room it is given, and that room has to have an end: a scaffold's side bar has one; inside a page that scrolls it takes a box of a set height.

> **Hap ya da yalnızca renk.** Bulunulan hedef ikonunun arkasındaki hapla işaretlenir; `NavigationRailStyle`'ın `indicator` alanı `NavigationIndicator.None` ise yalnızca rengiyle.
**A pill, or colour alone.** The current destination is marked by the pill behind its icon; by its colour alone where the `indicator` field of `NavigationRailStyle` is `NavigationIndicator.None`.

> **Ölçüler.** 80dp genişliğinde, bitiş kenarında ince bir çizgi; hedefler 56dp yüksekliğinde ve 4dp arayla, hapı ve ikonu bar'ınkiler gibi. Ölçüleri `style`, etiketin yazısını `labelStyle` değiştirir.
**Sizes.** 80dp wide, with a hairline along its end edge; the destinations are 56dp tall and 4dp apart, with the bar's pill and icon. `style` changes the sizes, `labelStyle` the label's type.

> **Renkler.** `NavigationColors` bar'ınkiyle aynı sınıftır: iki bileşeni de tek bir renk kümesi boyar.
**Colours.** `NavigationColors` is the same class as the bar's: one set of colours paints both components.

> **Sistem çubukları.** `insets` rayın üstte, altta ve başlangıç kenarında boş bıraktığı paydır: dolgu arkasına uzanır, hedefler dışında kalır.
**System bars.** `insets` is the room the rail keeps clear at its top, its bottom and its start edge: the fill runs behind that room, and the destinations stay out of it.

> **Ekran okuyucu ve sağdan sola.** Bir hedef sekme olarak okunur: adı, rozetinin söylediği ve seçili olup olmadığı. Sağdan sola okunan dillerde ray sağ kenardadır ve çizgisi sol kenarına geçer.
**Screen reader and right to left.** A destination is read as a tab: its name, what its badge says, and whether it is selected. In languages read from right to left the rail is at the right edge, and its line moves to its left edge.

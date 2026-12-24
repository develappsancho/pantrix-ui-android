# samples/NavigationBarSamples.kt

> Üç hedef
Three destinations

> En yalın hâli: hedeflerin listesi (`items`), bulunulan hedefin anahtarı (`selected`) ve basılan hedefin anahtarını alan `onSelect`. Bar kendiliğinden bir şey seçmez; nerede olunduğunu ekran tutar. Hedefler bar'ın genişliğini paylaşır.
At its plainest: the list of destinations (`items`), the key of the current destination (`selected`) and `onSelect`, which is told the key of the destination that is pressed. The bar selects nothing by itself; the screen holds where the app is. The destinations share the bar's width.

> Bir hedefe bas, sonra aynı hedefe yeniden bas: o da bildirilir. Üstteki satır bunu sayar; gerçek bir uygulama o hedefi başına döndürür.
Press a destination, then press the same one again: that is reported too. The line above counts it; a real app takes that destination back to its top.

> "Dosyalar"
"Files"

> "Ara"
"Search"

> "Profil"
"Profile"

> "Açık hedef: ${destinations.first { it.key == where }.label}. "
"Open destination: ${destinations.first { it.key == where }.label}. "

> "Aynı hedefe yeniden basıldı: $pressedAgain kez."
"Times the same destination was pressed again: $pressedAgain."

> "Yıldızlı iletiler"
"Starred messages"

> "Gelen kutusu: okunmamış kalmadı"
"Inbox: nothing left unread"

> "Profil ve ayarlar"
"Profile and settings"

> "Yıldızlı"
"Starred"

> "Gelen kutusu"
"Inbox"

> "$unread okunmamış"
"$unread unread"

> "Ana sayfa"
"Home"

> "Hepsi"
"All"

> "Bildirimler"
"Alerts"

> "Klasörler"
"Folders"

> "Yeni dosyalar var"
"New files"

> "Takvim"
"Calendar"

> "128 bildirim"
"128 notifications"

> // Hareketle gezinmenin tutamacının yerinde bir çizgi: bar'ın dolgusunun üstünde, hedeflerin altında.
// A line in the place of gesture navigation's handle: over the bar's fill, under the destinations.

> Üç hedef, birinde sayı
Three destinations, with a count on one

> Posta uygulamasının üç hedefi. "Gelen kutusu"ndaki rozet okunmamışları sayar: `ItemBadge(contentDescription, count)`. Hedef açılınca sayı sıfırlanır ve rozet kalkar: sayacak bir şey kalmadığında `badge` null verilir. "Yıldızlı"nın `selectedIcon`'u vardır: seçiliyken yıldızın yerine o çizilir. Bir uygulama oraya ikonun dolu hâlini verir; `PantrixIcons`'ta dolu hâller olmadığı için burada başka bir ikon duruyor.
The three destinations of a mail app. The badge on "Inbox" counts the unread: `ItemBadge(contentDescription, count)`. When the destination is opened the count goes to zero and the badge goes away: with nothing left to count, `badge` is given null. "Starred" has a `selectedIcon`: while it is selected, that is drawn in place of the star. An app gives the icon's filled form there; `PantrixIcons` has no filled forms, so another icon stands here.

> Rozetin `contentDescription`'ı zorunludur ve hedefin adından sonra okunur: "Gelen kutusu, 3 okunmamış". Tek başına bir sayı neyi saydığını söylemez; null vermek, adın bunu zaten söylediği yerde verilen bir karardır.
The badge's `contentDescription` is required and is read after the destination's name: "Inbox, 3 unread". A number alone does not say what it counts; giving null is a decision, made where the name says it already.

> Hap ile: beş hedef, biri basılamaz
With a pill: five destinations, one that cannot be pressed

> Beş hedef: bir bar'ın taşıdığı en çok hedef. Bulunulan hedef ikonunun arkasındaki hapla işaretlenir (`NavigationIndicator.Pill`): varsayılan budur, burada açıkça yazıldı. Basış ve odak halkası da hapın yerinde çizilir, hedefin tamamında değil.
Five destinations: the most a bar takes. The current destination is marked by the pill behind its icon (`NavigationIndicator.Pill`): that is the default, written out here. The press and the focus ring are drawn in the pill's room too, not over the whole destination.

> "Klasörler"deki rozet bir noktadır (`count` verilmedi); "Profil"deki 128, yazılan en büyük sayıyı aşar ve "99+" olur. "Takvim" basılamaz: `enabled = false`.
The badge on "Folders" is a dot (`count` was not given); the 128 on "Profile" is more than the largest number that is written, and becomes "99+". "Calendar" cannot be pressed: `enabled = false`.

> Yalnızca renk ile
By colour alone

> Aynı bar, `NavigationIndicator.None` ile: hap çizilmez, bulunulan hedefin ikonu ve etiketi temanın `primary` rengindedir, ötekiler ikincil yazı renginde. Hazır stil bunu seçmez; hapsız, sade bir bar isteyen ürün stil verir.
The same bar with `NavigationIndicator.None`: no pill is drawn, the current destination's icon and label are in the theme's `primary` colour, and the others in the secondary text colour. The preset does not choose it; a product that wants a plain bar without a pill gives a style.

> Stil: başka ölçüler ve etiket yazısı
Style: other sizes and the label's type

> `style` bar'ın ölçülerini değiştirir, `labelStyle` etiketlerin yazı stilini. Hazır bar 64dp'dir; Material 3'ün kendi bar'ı 80dp ve hapı daha büyüktür. O hazır stil değildir, ama bir stil onu isteyebilir.
`style` changes the bar's sizes, `labelStyle` the type the labels are set in. The preset bar is 64dp tall; Material 3's own bar is 80dp with a larger pill. That is not the preset, but a style can ask for it.

> Üstteki bar Material 3'ünki: 80dp, hapı 64×32dp, ikonu 24dp. Alttaki 56dp, hapsız, etiketleri `caption` ile yazılı ve ikonla etiketin arası daha dar (`labelGap = 2.dp`). Yalnızca verilen alanlar değişir. Bir hedef hiçbir zaman 48dp'lik dokunma hedefinden alçak olmaz.
The bar above is Material 3's: 80dp, with a pill of 64×32dp and a 24dp icon. The one below is 56dp, has no pill, has its labels set in `caption` and less room between an icon and its label (`labelGap = 2.dp`). Only the fields that are given change. A destination is never lower than the 48dp touch target.

> Bulunulan hedef bir rolün renginde
The current destination in a role's colours

> Yalnızca bulunulan hedefin rengi değişti, gerisi temanın. `selectedContainer` hapı boyar; temanın bir rolünün rengi verildiğinde üstündeki ikonun rengi de o rolden gelir, `selectedContent` ayrıca verilmedikçe. `selectedTint` hap çizilmeyen stilde hedefi işaretleyen renktir.
Only the current destination's colour has changed; the rest is the theme's. `selectedContainer` paints the pill; given one of the theme's role colours, the colour of the icon on it comes from that role too, unless `selectedContent` is given as well. `selectedTint` is the colour that marks the destination in a style that draws no pill.

> İkisinin de kendi yeri vardır: biri verilince ötekinin çizildiği yerde bir şey değişmez. Aynı `colors` haplı ve hapsız iki bar'a verildi.
Each has its own place: giving the one changes nothing where the other is drawn. The same `colors` were given to two bars, one with a pill and one without.

> Kendi renkleriyle
In its own colours

> Temada olmayan bir renkte bar: uygulamanın kendi moru. Tema bu dolgunun üstünde neyin okunduğunu bilemez; dolguyla (`container`) birlikte üstündeki renk de (`content`) verilir. Öteki hedefler o renkle yazılır, basılamayan hedef onun bir payıyla, üstteki çizgi de ondan çıkar.
A bar in a colour the theme does not have: the app's own purple. The theme cannot know what reads on this fill; with the fill (`container`), the colour on it (`content`) is given too. The other destinations are written in that colour, the one that cannot be pressed in a share of it, and the line along the top comes from it as well.

> Hap ve üstündeki ikon ayrıca verildi (`selectedContainer`, `selectedContent`). Hap çizmeyen bir stilde bunlar kullanılmaz: bulunulan hedef bar'ın yazı rengindedir, ötekiler onun bir payında.
The pill and the icon on it were given too (`selectedContainer`, `selectedContent`). A style that draws no pill does not use them: the current destination is in the bar's text colour, and the others in a share of it.

> Sistem çubuğunun arkasında
Behind the system bar

> `insets` bar'ın alt kenarda ve yanlarda boş bıraktığı paydır: dolgu payın arkasına uzanır, hedefler payın dışında kalır. Gerçek bir ekranda payı `PantrixScaffold` verir (`bottomBar = { insets -> … }`) ve sistemin gezinme çubuğu bar'ın dolgusunun üstünde durur. Uygulamanın kendi alt bar'ı payını böyle alır.
`insets` is the room the bar keeps clear along the bottom edge and at its sides: the fill runs behind that room, and the destinations stay out of it. On a real screen `PantrixScaffold` gives the insets (`bottomBar = { insets -> … }`) and the system's navigation bar sits over the bar's fill. That is how the app's own bottom bar gets its insets.

> Burada scaffold yok: payın yerini 24dp tutuyor, içindeki çizgi de hareketle gezinmenin tutamacını. Hedefler çizginin üstünde kalır, bar'ın dolgusu altına kadar iner.
There is no scaffold here: 24dp stand in for the insets, and the line inside them for gesture navigation's handle. The destinations stay above the line, and the bar's fill goes down under it.

> Yalnızca ikonlarıyla
With their icons alone

> `labels = NavigationLabels.Never` hedefleri yalnızca ikonlarıyla bırakır: bar yine 64dp'dir, ikonlar ortasında durur. Bir hedefin adı TalkBack'e söylenir; bir hedefe uzun bas, adı bar'ın üstünde bir tooltip'te görünür. Bir fare üstünde beklerken ve klavyenin odağı hedefteyken de görünür.
`labels = NavigationLabels.Never` leaves the destinations their icons alone: the bar is 64dp all the same, and the icons stand in its middle. TalkBack is told a destination's name; press a destination and hold, and its name shows in a tooltip above the bar. It shows too while a mouse rests on the destination and while the keyboard's focus is on it.

> Etiketsiz bir bar, ikonları herkesin tanıdığı hedefler içindir: adını bilmeden tanınmayan bir ikonun yanında etiket kalır.
A bar without labels is for destinations whose icons everyone knows: an icon that is not known without its name keeps its label.

> Yalnızca bulunulan hedefin adı
Only the name of the destination the app is at

> `labels = NavigationLabels.Selected` yalnızca bulunulan hedefin adını yazar: ikonu yukarı çıkar, adı altında belirir. Ötekiler ikonlarıyla durur; hiçbir hedef büyüyüp küçülmez. Adı yazılmayan bir hedefe uzun bas: adı bir tooltip'te görünür, TalkBack de onu söyler.
`labels = NavigationLabels.Selected` writes the name of the destination the app is at alone: its icon goes up and its name appears under it. The others stand with their icons; no destination grows or shrinks. Press a destination whose name is not written and hold: its name shows in a tooltip, and TalkBack says it.

> Bulunulan hedefin ikonu doludur: `selectedIcon`'a `PantrixIcons`'ın dolu biçimleri verildi. Takılı bir klavyeyle bar'a gelip oklarla gez, Enter ile seç.
The icon of the destination the app is at is filled: `selectedIcon` was given the filled forms of `PantrixIcons`. Come to the bar with a connected keyboard, go along it with the arrows and choose with Enter.

> Uygulamanın üst düzey hedefleri, ekranın alt kenarında: üç ile beş hedef, biri uygulamanın o an bulunduğu yer. Telefonun ve dar pencerenin gezinmesidir. Bu uygulamanın kendi gezinmesi de 600dp'den dar bir pencerede bir `PantrixNavigationBar`'dır.
The app's top-level destinations along the bottom of the screen: three to five of them, one of them where the app is now. It is the navigation of a phone and of a narrow window. This app's own navigation is a `PantrixNavigationBar` too, in a window narrower than 600dp.

> Burada bar'lar sayfanın içinde, kenarlı bir çerçevede durur. Gerçek bir ekranda bar `PantrixScaffold`'un alt çubuğudur: scaffold'un verdiği boşlukları alır, dolgusu sistemin gezinme çubuğunun arkasına uzanır.
Here the bars stand inside the page, in a bordered frame. On a real screen the bar is the bottom bar of a `PantrixScaffold`: it takes the insets the scaffold gives it, and its fill runs behind the system's navigation bar.

> **Durum ekranındır.** Bar'a bulunulan hedefin anahtarı verilir (`selected`), bir hedefe basılınca anahtarı geri bildirilir (`onSelect`). Bulunulan hedefe yeniden basmak da bildirilir: uygulama o hedefi genellikle başına döndürür. `selected` null ise hiçbir hedef işaretlenmez.
**The state is the screen's.** The bar is given the key of the current destination (`selected`), and reports the key of a destination that is pressed (`onSelect`). A press on the current destination is reported too: an app commonly takes that destination back to its top. With `selected` null, no destination is marked.

> **Hap ya da yalnızca renk.** Bulunulan hedef ikonunun arkasındaki bir hapla işaretlenir; `NavigationBarStyle`'ın `indicator` alanı `NavigationIndicator.None` ise yalnızca rengiyle.
**A pill, or colour alone.** The current destination is marked by a pill behind its icon; by its colour alone where the `indicator` field of `NavigationBarStyle` is `NavigationIndicator.None`.

> **Rozet.** `ItemBadge` hedefin ikonuna bir sayı ya da bir nokta koyar. Rozetin üstü ikonun üstüyle aynı hizadadır: bar'ın dışına taşmaz. Sayı bir rozetinki gibi sınırlanır: "99+".
**Badge.** `ItemBadge` puts a count or a dot on the destination's icon. The badge's top is level with the icon's: it does not run out of the bar. The count is capped as a badge's is: "99+".

> **Seçiliyken başka ikon.** `NavigationItem.selectedIcon` uygulama o hedefteyken `icon`'un yerine çizilir.
**Another icon while selected.** `NavigationItem.selectedIcon` is drawn in place of `icon` while the app is at that destination.

> **Basılamayan hedef.** `enabled = false` hedefi temanın devre dışı yazı rengiyle çizer; hedef basış almaz.
**A destination that cannot be pressed.** `enabled = false` draws the destination in the theme's disabled text colour; the destination takes no press.

> **Ölçüler.** 64dp yüksekliğinde, üstünde ince bir çizgi; 56×28dp'lik hap, 20dp'lik ikon ve `footnote` ile yazılan etiket. Material 3'ün kendi bar'ı 80dp'dir ve hapı daha büyüktür; hazır stil o değildir, bir stil onu isteyebilir. Ölçüleri `style`, etiketin yazısını `labelStyle` değiştirir.
**Sizes.** 64dp tall, under a hairline; a pill of 56×28dp, a 20dp icon and a label set in `footnote`. Material 3's own bar is 80dp with a larger pill; the preset is not that, but a style can ask for it. `style` changes the sizes, `labelStyle` the label's type.

> **Renkler.** `NavigationColors` dolguyu, üstündeki yazıyı, hapı, hapın üstündeki ikonu ve hap yokken işaretleyen rengi ayrı ayrı alır. `PantrixNavigationRail` aynı renkleri ve aynı hedef listesini alır.
**Colours.** `NavigationColors` takes the fill, what is written on it, the pill, the icon on the pill and the colour that marks where there is no pill, each on its own. `PantrixNavigationRail` takes the same colours and the same list of destinations.

> **Sistem çubuğu.** `insets` bar'ın alt kenarda ve yanlarda boş bıraktığı paydır: dolgu payın arkasına uzanır, hedefler dışında kalır.
**System bar.** `insets` is the room the bar keeps clear along the bottom edge and at its sides: the fill runs behind that room, and the destinations stay out of it.

> **Etiketler.** `labels` hangi hedefin adını yazdığını söyler: verilmezse hepsi (`NavigationLabels.Always`). `Selected` yalnızca bulunulan hedefin adını yazar; ötekiler ikonlarıyla durur, hiçbir hedefin yeri değişmez. `Never` ikonları yalnız bırakır.
**Labels.** `labels` says which destinations write their name: every one unless told otherwise (`NavigationLabels.Always`). `Selected` writes the name of the destination the app is at alone; the others stand with their icons, and no destination changes its place. `Never` leaves the icons alone.

> **Etiketsiz hedef.** Adı TalkBack'e söylenir ve bir fare üstünde beklerken, klavyenin odağındayken ya da uzun basınca bar'ın üstünde bir tooltip'te görünür.
**A destination with no label.** Its name is told to TalkBack, and shows in a tooltip above the bar while a mouse rests on it, while the keyboard's focus is on it and after a long press.

> **Klavye.** Takılı bir klavyede her hedef Tab'ın bir durağıdır. Sol ve sağ oklar odağı hedeften hedefe taşır ve bir şey seçmez: seçen Enter ya da boşluk tuşudur.
**Keyboard.** With a connected keyboard each destination is a stop for Tab. The left and right arrows take the focus from destination to destination and choose nothing: Enter or Space does.

> **Ekran okuyucu.** Bir hedef sekme olarak okunur: adı, rozetinin söylediği ve seçili olup olmadığı. "Gelen kutusu, 3 okunmamış".
**Screen reader.** A destination is read as a tab: its name, what its badge says, and whether it is selected. "Inbox, 3 unread".

> **Otomasyon.** `tagKey` verilen bar'ın hedefleri onun içinde adlandırılır: `NavigationBar_main.Item_inbox`.
**Automation.** The destinations of a bar that is given a `tagKey` are named inside it: `NavigationBar_main.Item_inbox`.

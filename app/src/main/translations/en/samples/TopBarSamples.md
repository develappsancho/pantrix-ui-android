# samples/TopBarSamples.kt

> Yalnızca başlık
Title only

> En az yazılan hâli: yalnızca `title`. Gezinme ikonu olmadığında başta duran başlık bar'ın kendi iç boşluğundan başlar.
The least there is to write: `title` alone. With no navigation icon, a title at the start begins at the bar's own inset.

> "Gelen Kutusu"
"Inbox"

> "Konuşma"
"Conversation"

> "Geri'ye $back kez basıldı"
"Back presses: $back"

> "Ara"
"Search"

> "Diğer"
"More"

> "Mesaj ${index + 1}"
"Message ${index + 1}"

> "Projeler"
"Projects"

> "12 açık"
"12 open"

> "Menüyü aç"
"Open menu"

> "Üçüncü çeyreğin raporları, yönetim kuruluna gönderildiği hâliyle"
"Third-quarter reports, as they were sent to the board of directors"

> "Favorilere ekle"
"Add to favourites"

> "Ayarlar"
"Settings"

> "Ok"
"Arrow"

> "Ok başı"
"Chevron"

> "Adım ${step + 1} / 3"
"Step ${step + 1} / 3"

> "Sonraki adım"
"Next step"

> "3 okunmamış"
"3 unread"

> "Konuşma ${index + 1}"
"Conversation ${index + 1}"

> "Başa dön ve bar'ı aç"
"Back to top and open the bar"

> "Yalnızca dolgu verildi"
"Only the fill is given"

> "Pantrix"
"Pantrix"

> // Liste bar kadar geniştir: dar kalsaydı yanındaki boşluğa basan parmak listeyi değil sayfayı
// The list is as wide as the bar: left narrower, a finger on the space beside it would scroll

> // kaydırırdı.
// the page, not the list.

> // Sayfanın içindeki bir kutu: sistem çubukları sayfanın scaffold'undadır, bunun payı yoktur.
// A box inside the page: the system bars are in the page's scaffold, and this one has no insets.

> Geri düğmesi, eylemler ve altında kayan içerik
Back button, actions and content scrolling under the bar

> Bir konuşma ekranı: geri düğmesi, iki eylem ve bar'ın altında kayan bir liste. `navigationIcon` başlığın önüne bir `PantrixBackButton` koyar; geri düğmesine kaç kez basıldığı alt başlıkta yazar. `actions` başlığın arkasına iki ikon düğmesi koyar: kendi hâlleriyle, markanın renginde.
A conversation screen: a back button, two actions and a list that scrolls under the bar. `navigationIcon` puts a `PantrixBackButton` before the title; the subtitle says how many times the back button has been pressed. `actions` puts two icon buttons after the title: drawn as they are, in the brand's colour.

> Listeyi kaydır: liste başından ayrılınca bar'ın alt kenarında bir çizgi belirir (`scrolled`) ve liste geri kayabildiği sürece görünür. Çizgi bar'ın yüksekliğinin içindedir; belirip kaybolurken hiçbir şey yerinden oynamaz.
Scroll the list: as soon as it leaves its top, a line appears along the bar's bottom edge (`scrolled`), and it stays for as long as the list can scroll back. The line is inside the bar's height; nothing moves as it comes and goes.

> Alt başlık
Subtitle

> `subtitle` başlığın altına daha küçük yazılan bir satır koyar: bir sayı, bir durum. Gezinme ikonu burada bir geri düğmesi değil, bir menüyü açan ikon düğmesidir.
`subtitle` puts a line of smaller text under the title: a count, a state. The navigation icon here is not a back button but an icon button that opens a menu.

> Başlık ve alt başlık kendi yazı stilleriyle
Title and subtitle in text styles of their own

> Başlığın ve alt başlığın yazı stili verilebilir: `titleStyle` ve `subtitleStyle`. Verilmezse temanın `title` ve `footnote` stilleridir; burada `callout` ve `caption` verildi. Stilin kendi rengi yoksa yazı bar'ın renginde kalır. Daha büyük bir stil bar'ı satırının gerektirdiği kadar uzatır.
The title and the subtitle can each be given a text style: `titleStyle` and `subtitleStyle`. Unless given, they are the theme's `title` and `footnote` styles; here `callout` and `caption` are given. Where the style has no colour of its own, the text stays in the bar's colour. A larger style makes the bar as tall as its line needs.

> Sığmayan başlık kısaltılır
A title that does not fit is cut short

> Başlık gezinme ikonunun ve eylemlerin altına girmez: aralarında kalan yere sığmayan başlık kısaltılır. Bar burada en fazla 360dp genişliğindedir; başlık geri düğmesi ile yıldızın arasına sığmaz ve sonu kesilir.
The title does not run under the navigation icon or the actions: a title too long for the room left between them is cut short. The bar here is at most 360dp wide; the title does not fit between the back button and the star, and its end is cut off.

> Başlığın yeri: başta ve ortada
Where the title stands: at the start and in the middle

> Başlık bar'ın başında durur, Material 3'teki gibi. Ortadaki başlık `style` ile istenir: `TopBarStyle(titleAlignment = TopBarTitleAlignment.Center)`. Burada aynı bar iki kez çizildi: biri başta, biri ortada.
The title stands at the bar's start, as in Material 3. A title in the middle is asked for with `style`: `TopBarStyle(titleAlignment = TopBarTitleAlignment.Center)`. Here the same bar is drawn twice: once at the start, once in the middle.

> Ortadaki başlık, yanında ne durursa dursun bar'ın ortasındadır: geri düğmesi onu yana itmez.
A title in the middle is in the middle of the bar whatever stands beside it: the back button does not push it aside.

> Geri düğmesinin ikonu
The back button's icon

> `PantrixBackButton` hangi ikonu çizeceğini bar'ın stilinden alır: `TopBarStyle.backIcon`. Varsayılanı oktur, Material 3'ün geri ikonu. Burada iki bar'a `style` ile birer ikon verildi; bir bar'ın `navigationIcon`'ındaki geri düğmesi o bar'a verilen stili kullanır.
`PantrixBackButton` takes the icon it draws from the bar's style: `TopBarStyle.backIcon`. Its default is an arrow, Material 3's back icon. Here each of the two bars is given an icon with `style`; a back button in a bar's `navigationIcon` uses the style that bar was given.

> İkisi de sağdan sola düzende döner: uygulamanın üst bar'ındaki "Yazı tipi ve yön" menüsünden yazı yönünü çevirip bak.
Both turn round in a right-to-left layout: flip the reading direction from the "Typeface and direction" menu in the app's top bar and look.

> Dönülecek yer yokken
With nowhere to go back to

> Bir akışın ilk ekranında dönülecek yer yoktur: `PantrixBackButton`'ın `enabled`'ı false olur ve düğme basılamaz. Sondaki düğmeyle ilerle: geri düğmesi ikinci adımdan itibaren açılır.
On the first screen of a flow there is nowhere to go back to: the `enabled` of `PantrixBackButton` is false and the button cannot be pressed. Move on with the button at the end: the back button is enabled from the second step on.

> Liste kaydıkça çöken büyük başlık
A large title that collapses as the list scrolls

> Çöken başlık: durum uygulamanındır ve `rememberPantrixTopBarState()` ile tutulur; liste kaydırmasını bar'a `Modifier.topBarScroll(state)` ile verir. Bar açıkken başlık, satırın altındaki bir bantta büyük yazılır: temanın `headline` stiliyle, ya da `expandedTitleStyle` ne verirse onunla; burada kalın verildi. Büyük başlık her zaman bar'ın başında durur; satırdaki başlık stilin yerinde.
A collapsing title: the state is the app's and is kept with `rememberPantrixTopBarState()`; the list hands its scroll to the bar with `Modifier.topBarScroll(state)`. While the bar is expanded the title is written large in a band under the row: in the theme's `headline` style, or in whatever `expandedTitleStyle` gives; here it was given bold. The large title always stands at the bar's start; the title in the row stands where the style puts it.

> Listeyi yukarı kaydır: önce bant kapanır, başlık satıra geçer, liste ancak ondan sonra kayar. Bar yeniden yalnızca liste başına dönünce açılır. Bir parmak onu iki yüksekliğin arasında bırakırsa yakın olana gider; bir farenin tekerleğinden sonra tekerleğin son çevrildiği yöne gider. TalkBack satırdaki başlığı okur: o hep oradadır ve başlık iki kez okunmaz.
Scroll the list up: first the band closes and the title comes into the row, and only then does the list scroll. The bar opens again only once the list is back at its top. Left between its two heights by a finger, it goes on to the nearer; after a mouse's wheel it goes on the way the wheel was last turned. TalkBack reads the title in the row: that one is there all the time, and the title is not read twice.

> Bar ile liste bir scaffold'un içindedir, bir uygulamada olduğu gibi: liste scaffold'un tamamını doldurur ve bar'ın yüksekliği ona üst pay olarak gelir. Bar kapanıp açılırken listenin kendisi yerinde durur, yalnızca payı değişir. Alttaki düğme listeyi başa alır ve `collapsedFraction`'ı sıfırlayarak bar'ı açar.
The bar and the list are inside a scaffold, as they would be in an app: the list fills the whole scaffold and is given the bar's height as its top inset. As the bar closes and opens the list itself stays where it is; only its inset changes. The button below takes the list back to its top and opens the bar by setting `collapsedFraction` to zero.

> Bar'ın açık bıraktığı pay
The insets the bar keeps clear

> `insets` bar'ın kenarlarında açık bıraktığı paydır: durum çubuğunun ve kamera kesiğinin yeri. Bir `PantrixScaffold` bunu üst bar'ına kendisi verir; burada elle 28dp'lik bir üst pay verildi. Bar'ın dolgusu payın arkasına uzanır, başlık ve geri düğmesi payın altında kalır: bar, stilinin yüksekliğine ek olarak pay kadar uzundur.
`insets` is the room the bar keeps clear at its edges: room for the status bar and the camera cutout. A `PantrixScaffold` hands it to its top bar itself; here a top inset of 28dp is given by hand. The bar's fill runs behind the inset, and the title and the back button stay below it: the bar is as tall as its style's height plus the inset.

> Kendi renkleriyle
In its own colours

> `colors` bar'a temanın değil, verilen renkleri verir. İlk bar'ın dolgusu temanın bir rolünün rengi ve yalnızca o verildi: başlığın, alt başlığın ve geri düğmesinin rengini tema eşleştirir.
`colors` gives the bar colours of its own in place of the theme's. The first bar's fill is the colour of one of the theme's roles, and that alone is given: the theme pairs the colour of the title, the subtitle and the back button with it.

> İkinci bar temada olmayan bir renkte, uygulamanın kendi morunda: üstünde okunan renk `content` ile verilir. Başlık, alt başlık ve geri düğmesi `content` rengini alır. İkon düğmesinin kendi renkleri vardır: dolgunun üstünde okunan renk ona ayrıca verilir.
The second bar is in a colour the theme does not have, the app's own purple: the colour that reads on it is given with `content`. The title, the subtitle and the back button take the `content` colour. The icon button has colours of its own: the colour that reads on the fill is given to it separately.

> Başlığın yerinde kendi içeriği
Its own content in the title's place

> Başlığın yerinde uygulamanın kendi içeriği: bir logo, bir komut paletini açan arama ya da bir çalışma alanı seçicisi. `title` bir metin yerine bir slot alır; içerik başlığın durduğu yerde, gezinme ikonuyla eylemlerin arasında durur ve bar yüksekliğini, payını ve çizgisini korur. Kendi rengini vermeyen içerik başlığın rengini alır. TalkBack'e kendini içerik söyler: burada ikon bir süs, adı yanındaki yazı.
The app's own content in the title's place: a logo, a search that opens a command palette, or a workspace picker. `title` takes a slot in place of words; the content stands where the title stands, between the navigation icon and the actions, and the bar keeps its height, its insets and its line. Content that gives no colour of its own takes the title's. The content says itself to TalkBack: here the icon is decoration, and the name is the words beside it.

> Ekranın üstündeki bar: ekranın adı, başında bir gezinme ikonu, sonunda eylemler.
The bar at the top of a screen: the screen's name, with a navigation icon at its start and actions at its end.

> Bar bulunduğu yerin genişliğindedir ve stilinin söylediği yüksekliktedir; yalnızca içindeki gerektirdiğinde uzar, daha büyük yazılmış bir başlıkta olduğu gibi. Bir ekranda çoğunlukla `PantrixScaffold`'un `topBar` yuvasında durur. Bu sayfadaki bar'lar ekranın üst kenarında durmadığı için kenarlı bir yüzeyin içindedir: sınırları böyle görünür.
The bar is as wide as what holds it and as tall as its style says; it is taller only where what it holds needs it, as a title set larger does. On a screen it usually stands in the `topBar` slot of `PantrixScaffold`. The bars on this page do not stand at the top edge of a screen, so each is inside a surface with a border: that is how their bounds show.

> **Başlık ve alt başlık.** `title` ekranın adıdır ve tek satırdır; `subtitle` altında, daha küçük yazılır: bir sayı, bir durum. İkisi de gezinme ikonu ile eylemlerin arasındaki yere sığmadığında kısaltılır, onların altına girmez. Yazı stilleri `titleStyle` ve `subtitleStyle` ile verilir; verilmezse temanın `title` ve `footnote` stilleridir.
**Title and subtitle.** `title` is the screen's name, on one line; `subtitle` is written under it, smaller: a count, a state. Either is cut short when it does not fit the room between the navigation icon and the actions, and does not run under them. Their text styles are given with `titleStyle` and `subtitleStyle`; unless given, they are the theme's `title` and `footnote` styles.

> **Yeri ve boyu.** Başlık bar'ın başında durur, Material 3'teki gibi; stilin `titleAlignment`'ı onu ortaya alır. Ortadaki başlık sığdığı sürece bar'ın tam ortasındadır; sığmayınca geniş olan yandan uzaklaşır. Bar 54dp yüksekliğindedir.
**Place and height.** The title stands at the bar's start, as in Material 3; the style's `titleAlignment` takes it to the middle. A title in the middle is in the exact middle of the bar while it fits there; when it does not, it moves away from the wider side. The bar is 54dp tall.

> **Gezinme ikonu ve eylemler.** `navigationIcon` başlığın önünde durur: bir geri düğmesi ya da bir menüyü açan düğme. `actions` başlığın arkasında bir satırdır: ekranın yapabildikleri için ikon düğmeleri, en çok kullanılan başta.
**Navigation icon and actions.** `navigationIcon` stands before the title: a back button, or a button that opens a menu. `actions` is a row after the title: icon buttons for what the screen can do, the most used first.

> **Geri düğmesi.** `PantrixBackButton` stilin ikonunu çizer: varsayılan ok, istenirse ok başı; ikisi de sağdan sola düzende döner. TalkBack ona temanın dilinde "Geri" der.
**Back button.** `PantrixBackButton` draws the style's icon: an arrow by default, a chevron where asked for; both turn round in a right-to-left layout. TalkBack calls it "Back" in the theme's language.

> **Kayan içeriğin çizgisi.** `scrolled` true iken bar'ın alt kenarında bir çizgi çizilir. Çizgi bar'ın yüksekliğinin içindedir; belirip kaybolurken hiçbir şey yerinden oynamaz.
**Line over scrolled content.** While `scrolled` is true a line is drawn along the bar's bottom edge. The line is inside the bar's height; nothing moves as it comes and goes.

> **Çöken başlık.** `state` verilen bar açıkken başlığı, satırın altındaki bir bantta büyük yazar; içerik yukarı kaydıkça bant kapanır ve başlık satıra geçer. İçerik kaydırmasını bar'a `Modifier.topBarScroll(state)` ile verir.
**Collapsing title.** A bar given a `state` writes its title large while it is open, in a band under the row; as the content scrolls up the band closes and the title comes into the row. The content hands the bar its scroll with `Modifier.topBarScroll(state)`.

> **Başlığın yerinde.** `title` bir metin yerine bir slot da alır: bir logo, bir arama, bir seçici başlığın yerinde durur; bar yüksekliğini, payını ve çizgisini korur.
**In the title's place.** `title` takes a slot in place of words too: a logo, a search, a picker stands where the title does; the bar keeps its height, its insets and its line.

> **Paylar.** `insets` bar'ın kenarlarında açık bıraktığı yerdir: durum çubuğunun ve kamera kesiğinin payı. Bar'ın dolgusu onların arkasına uzanır.
**Insets.** `insets` is the room the bar keeps clear at its edges: for the status bar and the camera cutout. The bar's fill runs behind them.

> **Renk.** Bar temanın `surface`'ındadır, başlık `textPrimary`, alt başlık `textSecondary` ile yazılır. `TopBarColors` dolguyu, içeriğin rengini ve çizgiyi verir; dolgulu bir bar'da hepsi tek renkle yazılır.
**Colour.** The bar is the theme's `surface`, with the title in `textPrimary` and the subtitle in `textSecondary`. `TopBarColors` gives the fill, the colour of the content and the line; on a bar with a fill, all of it is written in one colour.

> **Okuma sırası.** TalkBack ve takılı bir klavyenin Tab tuşu bar'ı okunduğu sırayla gezer: gezinme ikonu, başlık ve altındaki alt başlık, eylemler. Başlık TalkBack için ekranın başlığıdır.
**Reading order.** TalkBack and the Tab key of a keyboard plugged in go through the bar in the order it reads: the navigation icon, the title and the subtitle under it, the actions. The title is the screen's heading for TalkBack.

> **Otomasyon.** `tagKey` ile bar `TopBar_<tagKey>`, çöken bar'ın büyük başlığı `TopBar_<tagKey>.Title_large` olur. Geri düğmesi bir ikon düğmesidir: `IconButton_<tagKey>` etiketini taşır ve basışı öyle bildirilir.
**Automation.** With a `tagKey` the bar is tagged `TopBar_<tagKey>`, and the large title of a collapsing bar `TopBar_<tagKey>.Title_large`. The back button is an icon button: it carries the tag `IconButton_<tagKey>`, and its press is reported as an icon button's.

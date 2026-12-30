# samples/SidebarSamples.kt

> Gruplar ve bölümler
Groups and sections

> En yalın hâli: gruplar hâlinde satırlar (`groups`), bulunulan hedefin anahtarı (`selected`), açık bölümlerin anahtarları (`expanded`) ve ikisinin değişmesini isteyen iki geri bildirim. Sidebar kendiliğinden bir şey değiştirmez; durum burada `rememberSaveable` ile tutulur ve ekran dönünce kaybolmaz.
At its plainest: the rows in groups (`groups`), the key of the current destination (`selected`), the keys of the open sections (`expanded`), and two callbacks that ask for those two to change. The sidebar changes nothing by itself; here the state is kept with `rememberSaveable`, and is not lost when the screen rotates.

> "Kalite" ve "Sürümler" birer bölümdür: basılınca yerinde açılır, biri açılınca öteki kapanır. "Çökmeler"i seç ve "Kalite"yi kapat: bölümün adı kalın kalır, kapalıyken de nerede olunduğu belli olur. "Arşiv" ve "Faturalar" basılamaz.
"Quality" and "Releases" are sections: a press opens them in place, and opening one closes the other. Pick "Crashes" and close "Quality": the section's name stays heavier, so even closed it says where the app is. "Archive" and "Invoices" cannot be pressed.

> `adaptive = false` verildi: sidebar burada bir kutunun içinde durur ve varsayılan hâliyle raya inerdi; bunu "Kendiliğinden daralır" örneği gösterir. Kutunun boyu 480dp: sidebar bulunduğu yerin boyu kadardır.
`adaptive = false` is given: the sidebar stands inside a box here, and with the default it would take the rail; the "Narrows by itself" example shows that. The box is 480dp tall: a sidebar is as tall as the room it is given.

> "Sütuna çevir"
"Switch to column"

> "Raya çevir"
"Switch to rail"

> "Genel bakış"
"Overview"

> "Faturalar"
"Invoices"

> "Raporlar"
"Reports"

> "Haftalık"
"Weekly"

> "Aylık"
"Monthly"

> "Seçili hedefin anahtarı: $where"
"Key of the selected destination: $where"

> "Pantrix"
"Pantrix"

> "Açık sayfa: ${NAMES.getValue(where)}"
"Open page: ${NAMES.getValue(where)}"

> "A"
"A"

> "Acme"
"Acme"

> "Üretim ortamı"
"Production environment"

> "AL"
"AL"

> "Ada Lovelace"
"Ada Lovelace"

> "ada@acme.example"
"ada@acme.example"

> "Geniş yer · 1200dp"
"Wide space · 1200dp"

> "Dar yer · 700dp"
"Narrow space · 700dp"

> "Projeler"
"Projects"

> "Gelen kutusu"
"Inbox"

> "Kalite"
"Quality"

> "Çökmeler"
"Crashes"

> "87 açık"
"87 open"

> "Ağ istekleri"
"Network requests"

> "48,2 Mn"
"48,2 Mn"

> "Arşiv"
"Archive"

> "3 uyarı"
"3 warnings"

> "Sürümler"
"Releases"

> "Planlanan"
"Planned"

> "Yayınlanan"
"Shipped"

> "Kurulum"
"Installation"

> "Tema"
"Theme"

> "Başlarken"
"Getting started"

> "Formlar"
"Forms"

> "Test etmek"
"Testing"

> "Rehberler"
"Guides"

> "Ayarlar"
"Settings"

> "Yardım"
"Help"

> "87 yeni çökme"
"87 new crashes"

> "Ağ"
"Network"

> "12 yeni hata"
"12 new errors"

> // Durum çubuğunun yerinde bir şerit: sidebar'ın dolgusu arkasında sürer.
// A strip in place of the status bar: the sidebar's fill runs on behind it.

> Birden çok bölüm açık kalabilir
More than one section can stay open

> `singleExpanded = false`: bir bölümü açmak ötekini kapatmaz. "Sürümler"i aç: "Kalite" de açık kalır.
`singleExpanded = false`: opening one section does not close the other. Open "Releases": "Quality" stays open too.

> Sidebar, satırları kutusuna sığmadığında onları kendi içinde kaydırır: telefonda iki bölüm birden açılınca 480dp'lik kutuda böyle olur.
When its rows do not fit in its box, the sidebar scrolls them inside itself: on a phone that is what happens in the 480dp box once both sections are open.

> Adı olan gruplar
Groups with names

> Bir grubun adı satırlarının üstünde durur: `SidebarGroup(items, title = "Rehberler")`. Ad küçük, büyük harflerle ve sessiz renkte yazılır, TalkBack onu bir başlık olarak duyar: bir belgelemenin "Başlarken" ve "Rehberler" bölümleri gibi. Adı olmayan bir grup yalnızca bir çizgiyle ayrılır.
A group's name stands over its rows: `SidebarGroup(items, title = "Guides")`. The name is written small, in capitals and in the quiet colour, and TalkBack hears it as a heading: as a documentation's "Getting started" and "Guides" sections are. A group without a name is set apart by a line alone.

> Rayda adlara yer yoktur: "Raya çevir"e bas, gruplar yine bir çizgiyle ayrılır.
A rail has no room for names: press "Switch to rail", and the groups are still set apart by a line.

> Basılamayan satırlar
Rows that cannot be pressed

> `enabled = false` satırı temanın devre dışı yazı rengiyle yazar; satır basış almaz. "Faturalar" basılamayan bir hedeftir.
`enabled = false` writes the row in the theme's disabled text colour; the row takes no press. "Invoices" is a destination that cannot be pressed.

> "Raporlar" basılamayan bir bölümdür: açılıp kapanmaz, `expanded` ne diyorsa öyle kalır; burada açık. İçindeki hedeflerin her biri kendi `enabled`'ına bakar: "Haftalık" basılır, "Aylık" basılmaz.
"Reports" is a section that cannot be pressed: it does not open or close, and stays as `expanded` has it; here it is open. Each destination inside it follows its own `enabled`: "Weekly" can be pressed, "Monthly" cannot.

> Başlık, sabit hedefler ve alt bilgi
Header, pinned destinations and footer

> `header` satırların üstünde durur ve kaymaz: uygulamanın işareti, bir çalışma alanı seçici. `footerItems` satırların altına sabitlenen hedeflerdir: ayarlar, yardım. Bölüm olamazlar: çocuğu olan biri reddedilir. `footer` en altta durur: bir hesap, bir plan. Her biri bir çizgiyle ayrılır; aradaki satırlar kalan yeri alır.
`header` stands above the rows and does not scroll: the app's mark, a workspace switcher. `footerItems` are destinations pinned under the rows: settings, help. They are no sections: one that has children is refused. `footer` stands at the very bottom: an account, a plan. A line sets each of them off; the rows in between take the room that is left.

> Başlık ve alt bilgi çağıranındır. İçlerindeki yazı, kendi rengini söylemedikçe, sidebar'ın yazı rengindedir. İkisi de `SidebarSlotScope` içinde çizilir ve sidebar'ın hangi hâlde olduğunu `collapsed` ile öğrenir: burada sütunda ad, rayda yalnızca baş harfler. Rayı bir sonraki örnek gösterir.
The header and the footer are the caller's. The text in them is in the sidebar's text colour unless it gives a colour of its own. Both are drawn in a `SidebarSlotScope`, and learn which shape the sidebar is in through `collapsed`: here a name in the column, and only initials on the rail. The next example shows the rail.

> İkon rayı: bölüm yanında bir kart açar
Icon rail: a section opens a card beside it

> `collapsed` sidebar'ı ikonlardan bir raya indirir. Bir hedefin adını ikonu taşır: uzun basış, klavye odağı ya da üzerinde bekleyen bir fare adını bir tooltip'te gösterir. Bir bölüm içindekileri rayın yanında açar; `SidebarFlyout.Popup` ile bu bir karttır. Parmakla, klavyeyle ya da TalkBack'le basınca açılır ve kapatılana kadar kalır; bir fare bölümün üzerinde durunca gelir, gidince gider. İçinden bir hedef seçilince kapanır.
`collapsed` reduces the sidebar to a rail of icons. A destination's icon carries its name: a long press, keyboard focus or a mouse resting on it shows the name in a tooltip. A section opens what it holds beside the rail; with `SidebarFlyout.Popup` that is a card. A press by a finger, the keyboard or TalkBack opens it, and it stays until it is dismissed; it comes when a mouse rests on the section and goes when the mouse leaves. It closes once a destination in it is chosen.

> Bir satırın `detail`'i ("87 açık") yalnızca burada, yer olan yerde yazılır; bölümünki ("3 uyarı") kartın başında, adının yanındadır. Sütunda yazılmaz: sütun gidilecek yerlerin listesidir, yanından aşağı inen rakamlar veri gibi okunurdu.
A row's `detail` ("87 open") is written only here, where there is room for it; the section's ("3 warnings") is at the top of the card, beside its name. It is not written in the column: the column is a list of places to go, and a run of figures down its side would read as data.

> "Sütuna çevir" aynı sidebar'ı sütuna çevirir: biçim hemen değişir, genişlik temanın hareketiyle onu izler ve yanındaki sayfa onunla birlikte kayar. Başlık ve alt bilgi rayda yalnızca bir iki harf çizer.
"Switch to column" turns the same sidebar into a column: the shape changes at once, the width follows it over the theme's motion, and the page beside it moves with it. On the rail the header and the footer draw only a letter or two.

> İkon rayı: bölüm yanında bir sütun açar
Icon rail: a section opens a column beside it

> `SidebarFlyout.Panel` ile bölümün hedefleri rayın yanında, kendi sütununda açılır: sütunun genişliğinde ve rayın boyunda. Sidebar o kadar genişler; sayfa örtülmez, yana itilir.
With `SidebarFlyout.Panel` the section's destinations open beside the rail, in a column of their own: the column's width and the rail's height. The sidebar grows wider by that much; the page is not covered but moved over.

> "Kalite"ye bas. Sütun bir basışla açılır, bir fare geçerken açılmaz. Bölüme yeniden basmak, bir hedef seçmek, geri hareketi ve Escape onu kapatır; başka bir bölüme basmak onunkini gösterir. Klavyeyle açıldığında odak sütunun ilk hedefine gider, kapanınca bölümün satırına döner.
Press "Quality". The column opens at a press, and not as a mouse passes. Pressing the section again, choosing a destination, the back gesture and Escape close it; pressing another section shows that one's. When it is opened with the keyboard, the focus goes to the column's first destination, and returns to the section's row when it closes.

> Kendiliğinden daralır: dar yerde ray, geniş yerde sütun
Narrows by itself: a rail in a narrow space, a column in a wide one

> `adaptive`, ki varsayılanı true'dur, sidebar'ı sütunu sayfayı sıkıştıracağı yerde kendiliğinden raya indirir: kendisine verilen genişlikten sütunun 248dp'si çıkınca geriye 840dp kalmıyorsa. 840dp, altında bir sayfada iki bölmeye yer olmayan genişliktir. Yani sidebar'a 1088dp'den az yer düşüyorsa ray, düşmüyorsa sütun görünür.
`adaptive`, whose default is true, makes the sidebar take the rail by itself where its column would crowd the page: where the width it is given, less the column's 248dp, is under 840dp. 840dp is the width below which a page has no room for two panes. So where the sidebar gets less than 1088dp the rail shows, and otherwise the column.

> Seçici, sidebar'ın durduğu kutunun genişliğini değiştirir: 1200dp'lik kutuda sütun, 700dp'lik kutuda ray görünür. Sidebar pencereye değil kendisine verilen yere bakar: pencere aynı kalır, yalnızca kutu daralır ve sidebar raya iner. Kutu ekrana sığmadığında yana kayar.
The selector changes the width of the box the sidebar stands in: the 1200dp box shows the column, the 700dp box the rail. The sidebar looks at the room it is given, not at the window: the window stays the same, only the box narrows, and the sidebar takes the rail. When the box does not fit on the screen it scrolls sideways.

> Uygulamanın kendi yan menüsü de `adaptive` bir `PantrixSidebar`'dır: bir tablette uygulamayı bölünmüş ekranda daralt, raya iner; 600dp'nin altında yerini alt kenardaki bar alır.
The app's own side menu is an `adaptive` `PantrixSidebar` too: on a tablet, narrow the app in split screen and it takes the rail; under 600dp the bar along the bottom edge takes its place.

> Öteki örneklerde `adaptive = false`: biçimi yalnızca `collapsed` belirler. Bir çekmecenin içindeki sidebar için de doğrusu budur: çekmece sayfayı örter, sıkıştırmaz. `adaptive` bir sidebar kendisine verilen yeri ölçer; boyutunu `IntrinsicSize` ile soran bir üst öğenin altında kapatılmalıdır.
In the other examples `adaptive = false`: `collapsed` alone decides the shape. That is right for a sidebar in a drawer too: a drawer covers the page and does not crowd it. An `adaptive` sidebar measures the room it is given; it must be turned off under a parent that asks for its size with `IntrinsicSize`.

> Seçili satır bir rolün renginde
The selected row in a role's colour

> Yalnızca seçili satırın dolgusu verildi: `selectedContainer`. Temanın bir rolünün rengi olduğu için üstünde neyin okunduğunu tema bilir: `selectedContent` verilmeden rolün eşlenik rengi gelir. Verilmeyen her renk temanınki kalır.
Only the selected row's fill is given: `selectedContainer`. It is the colour of one of the theme's roles, so the theme knows what reads on it: the role's paired colour comes without `selectedContent` being given. Every colour that is not given stays the theme's.

> Kendi renkleriyle
In its own colours

> Uygulamanın kendi rengiyle dolu bir sidebar. Tema bu rengi tanımaz ve üstünde neyin okunduğunu bilemez: dolguyla (`container`) birlikte yazının (`content`), seçili satırın dolgusunun ve yazısının rengi de verilir.
A sidebar filled with the app's own colour. The theme does not know this colour and cannot tell what reads on it: along with the fill (`container`), the colour of the text (`content`) and the colours of the selected row's fill and text are given too.

> Çizgiler verilmedi: dolgunun üstünde yazının renginden bir pay olarak çizilirler. Basılamayan satırlar da o rengin bir payıyla yazılır. Bir rayın açtığı kart ve sütun da aynı renklerle çizilir.
The lines are not given: on the fill they are drawn as a share of the text's colour. Rows that cannot be pressed are written in a share of that colour too. The card and the column a rail opens are drawn in the same colours.

> Stil: genişlik, satırlar ve köşeler
Style: width, rows and corners

> `style` sidebar'ın geometrisini değiştirir; yalnızca verilen alanlar değişir, gerisi temanın hazır stilinden gelir. Burada sütun 216dp, satırlar 52dp, bölümün içindeki satırlar 48dp ve satırın dolgusunun köşeleri tam yuvarlak.
`style` changes the sidebar's geometry; only the fields that are set change, and the rest come from the theme's preset style. Here the column is 216dp, the rows 52dp, the rows inside a section 48dp, and the corners of a row's fill fully rounded.

> Hazır stilde sütun 248dp, satırlar 44dp, bölümün içindekiler 40dp'dir. Bir satır hiçbir zaman 48dp'lik dokunma hedefinden alçak olmaz. Renkler stilin parçası değildir: onları tema ve `SidebarColors` verir.
In the preset style the column is 248dp, the rows 44dp, and those inside a section 40dp. A row is never lower than the 48dp touch target. The colours are not part of the style: the theme and `SidebarColors` give them.

> Başlığın altındaki çizgi de stilindir: `headerDivider = false` onu kaldırır, sabitlenen satırların ve alttaki alanın çizgileri kalır.
The line under the header is the style's too: `headerDivider = false` takes it away, and the lines of the pinned rows and of the footer stay.

> Kendi yazısıyla
In a type of its own

> Kendi yazısıyla: satırlar temanın `body` yazısıyla, yarı kalın (`textStyle`), grup başlıkları `footnote` ile, çok kalın (`titleTextStyle`). Bulunulan hedef verilen yazıdan bir kademe kalın yazılır; yazıların rengi satırındır.
In a type of its own: the rows in the theme's `body` type, semibold (`textStyle`), the groups' titles in `footnote`, extra bold (`titleTextStyle`). The current destination is set a step heavier than the type given; the text's colour is its row's.

> Sistem çubuklarının arkasında
Behind the system bars

> `insets` sidebar'ın kenarlarında boş bıraktığı paydır: dolgu payın arkasına uzanır, başlık ve satırlar payın dışında kalır. Gerçek bir ekranda payı `PantrixScaffold` yan çubuğuna verir (`sideBar = { insets -> … }`) ve satırlar sistem çubuklarının dışında durur. Uygulamanın kendi yan menüsü de payını scaffold'dan alır.
`insets` is the room the sidebar keeps clear at its edges: the fill runs behind it, while the header and the rows stay clear of it. On a real screen `PantrixScaffold` gives its side bar that room (`sideBar = { insets -> … }`), and the rows stand clear of the system bars. The app's own side menu takes its insets from the scaffold too.

> Burada scaffold yok: üstteki 24dp'lik şerit durum çubuğunun yerini tutuyor. Sidebar'ın dolgusu şeridin arkasında sürer, başlığı şeridin altında başlar.
There is no scaffold here: the 24dp strip at the top stands in for the status bar. The sidebar's fill runs on behind the strip, and its header starts below the strip.

> Satırın sayısı
A row's count

> Bir satırın sayısı (`SidebarItem.badge`, bir `ItemBadge`): sütunda satırın sonunda, rayda ikonunun köşesinde. Ekran okuyucu onu satırla birlikte, açıklamasıyla duyar.
A row's count (`SidebarItem.badge`, a `ItemBadge`): at the row's end in the column, on its icon's corner on the rail. A screen reader hears it with the row, by its description.

> Bir uygulamanın yanındaki hedefler sütunu: gruplar, içinde hedefleri olan bölümler ve yer daraldığında indiği ikon rayı. Geniş bir pencerenin gezinmesidir: bu uygulamanın 600dp'den geniş bir penceredeki yan menüsü de bir `PantrixSidebar`'dır.
The column of destinations down the side of an app: groups, sections with destinations inside them, and the rail of icons it takes when room runs short. It is the navigation of a wide window: this app's own side menu, in a window wider than 600dp, is a `PantrixSidebar` too.

> Sidebar bulunduğu yerin boyu kadardır. Gerçek bir ekranda `PantrixScaffold`'un yan çubuğudur: pencere boyundadır ve scaffold'un verdiği `insets` ile satırlarını sistem çubuklarının dışında tutar. Burada kayan bir sayfanın içinde durduğu için her örnek boyu belli bir kutudadır; yanındaki alan açık olan hedefi yazar.
A sidebar is as tall as the room it is given. On a real screen it is `PantrixScaffold`'s side bar: it is as tall as the window, and keeps its rows clear of the system bars with the `insets` the scaffold gives it. Here it stands inside a page that scrolls, so each example is in a box of a set height; the area beside it says which destination is open.

> **İki düzey.** Satırlar gruplar hâlinde verilir (`SidebarGroup`) ve gruplar arasına bir çizgi çekilir; adı olan bir grubun adı satırlarının üstünde yazar. Çocukları olan satır bir bölümdür, hedef değildir: basılınca yerinde açılır ya da kapanır. Daha derini yoktur: bir çocuğun çocukları çizilmez.
**Two levels.** Rows are given in groups (`SidebarGroup`) and a line is drawn between groups; a group with a name has it written over its rows. A row with children is a section, not a destination: a press opens or closes it in place. There is nothing deeper: a child's children are not drawn.

> **Durum uygulamanındır.** Bulunulan hedef (`selected`) ve açık bölümler (`expanded`) çağıranın durumudur; bir satıra basmak yalnızca ister (`onSelect`, `onExpandedChange`). Kendi durumunu tutan bir sidebar geri hareketiyle, bir bağlantıyla açılan sayfayla ve geri yüklenen bir süreçle çatışırdı.
**The state is the app's.** The current destination (`selected`) and the open sections (`expanded`) are the caller's state; a press on a row only asks (`onSelect`, `onExpandedChange`). A sidebar that kept its own state would fight the back gesture, a page opened by a link and a restored process.

> **Tek bölüm açık.** `singleExpanded` ile, ki varsayılandır, bir bölümü açmak açık olanı kapatır: altı bölümlü bir sidebar altı satır boyunda kalır. false verilince birden çok bölüm açık kalabilir.
**One section open.** With `singleExpanded`, which is the default, opening a section closes the one that was open: a sidebar of six sections stays the height of six rows. Given false, more than one section can stay open.

> **İkon rayı.** `collapsed` sidebar'ı ikonlardan bir raya indirir: bir hedefin adını ikonu taşır ve bir tooltip gösterir. Bir bölüm içindekileri rayın yanında açar (`flyout`): bir kartta ya da sayfayı yana iten bir sütunda. İkonu olmayan bir üst düzey satır rayda adının baş harfiyle durur.
**Icon rail.** `collapsed` reduces the sidebar to a rail of icons: a destination's icon carries its name, and shows a tooltip. A section opens what it holds beside the rail (`flyout`): in a card, or in a column that moves the page over. A top-level row without an icon stands on the rail as the first letter of its name.

> **Kendiliğinden daralır.** `adaptive` ile, ki varsayılandır, sidebar sütununun yanında sayfaya 840dp kalmıyorsa kendiliğinden raya iner.
**Narrows by itself.** With `adaptive`, which is the default, the sidebar takes the rail by itself where its column would leave the page less than 840dp.

> **Başlık, sabit hedefler, alt bilgi.** `header` satırların üstünde, `footerItems` ve `footer` altında durur; hiçbiri kaymaz. Başlık ve alt bilgi hangi hâlde olduklarını `SidebarSlotScope.collapsed` ile öğrenir.
**Header, pinned destinations, footer.** `header` stands above the rows, `footerItems` and `footer` below them; none of them scrolls. The header and the footer learn which shape they are in through `SidebarSlotScope.collapsed`.

> **Nerede olunduğu.** Bulunulan hedef üç yolla belli olur: dolgusu, daha kalın yazısı ve TalkBack için seçili durumu. Onu tutan bölümün adı da kalın yazılır; rayda o bölüm dolguyu ve kenardaki çubuğu taşır.
**Where the app is.** The current destination is told three ways: its fill, its heavier label, and its selected state for TalkBack. The name of the section that holds it is written heavier too; on the rail that section carries the fill and the bar on the edge.

> **Boy ve kaydırma.** Satırlar başlıkla sabit hedeflerin arasında kalan yeri alır ve sığmadığında kendi içinde kayar; kayarken kenarında Pantrix'in kaydırma çubuğu durur. Bir satır 48dp'lik dokunma hedefinden alçak olmaz ve büyüyen yazıyla birlikte uzar.
**Height and scrolling.** The rows take the room left between the header and the pinned destinations, and scroll inside it when they do not fit, with Pantrix's scroll bar along the edge while they scroll. A row is never lower than the 48dp touch target, and grows with a larger type.

> **Renkler ve stil.** `SidebarColors` dolguyu, yazıyı, seçili satırı, çizgileri ve raydaki çubuğu boyar; `SidebarStyle` genişliği, satırları ve köşeleri verir. Sütun 248dp, ray 76dp genişliğindedir. `textStyle` satırların, `titleTextStyle` grup başlıklarının yazısını verir; bulunulan hedef verilen yazıdan bir kademe kalındır.
**Colours and style.** `SidebarColors` paints the fill, the text, the selected row, the lines and the bar on the rail; `SidebarStyle` gives the width, the rows and the corners. The column is 248dp wide and the rail 76dp. `textStyle` gives the rows' type and `titleTextStyle` the groups' titles'; the current destination is a step heavier than the type given.

> **Ekran okuyucu ve klavye.** Bir bölüm açık olup olmadığını söyler; kapalı bir bölüm içindekileri hiç kurmaz. Rayın açtığı sütun geri hareketi ve Escape ile kapanır ve odak bölümün satırına döner.
**Screen reader and keyboard.** A section says whether it is open; a closed one composes nothing of what it holds. The column a rail opens closes with the back gesture and Escape, and the focus returns to the section's row.

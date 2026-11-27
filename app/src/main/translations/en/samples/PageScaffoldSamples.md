# samples/PageScaffoldSamples.kt

> Bir yönetim sayfası
A page of an admin

> Bir yönetim panelinin siparişler sayfası. `titlePlacement = PageTitlePlacement.Adaptive`: kartın seçicisinde "Geniş"e geç, başlık ve eylemler içeriğin başına iner ve bar kalkar; "Dar"da bar'dadırlar ve eylemler ikonlara döner. "Arşivle"nin ikonu yoktur: dar sayfada "…" menüsündedir. Basılan eylemin anahtarı sayfanın içinde yazar.
The orders page of an admin panel. `titlePlacement = PageTitlePlacement.Adaptive`: choose "Wide" in the card's picker, and the title and the actions go down to the top of the content and the bar goes; in "Narrow" they are in the bar and the actions turn into icons. "Archive" has no icon: in a narrow page it is in the "…" menu. The key of the action pressed is written in the page.

> "Siparişler"
"Orders"

> "12 açık"
"12 open"

> "Yeni sipariş"
"New order"

> "Dışa aktar"
"Export"

> "Arşivle"
"Archive"

> "Son 30 günün siparişleri"
"Orders of the last 30 days"

> "Son basılan: $it"
"Last pressed: $it"

> "Henüz bir eyleme basılmadı"
"No action pressed yet"

> "Sipariş #${1040 + index}"
"Order #${1040 + index}"

> "Tümü"
"All"

> "Satışta"
"On sale"

> "Tükendi"
"Sold out"

> "Ürünler"
"Products"

> "Geri'ye $backs kez basıldı"
"Back presses: $backs"

> "${tabs[tab].label}: ürün ${it + 1}"
"${tabs[tab].label}: product ${it + 1}"

> "Gelen kutusu"
"Inbox"

> "Ara"
"Search"

> "4 okunmamış ileti"
"4 unread messages"

> "İleti ${it + 1}"
"Message ${it + 1}"

> "Alt bar"
"Bottom bar"

> "Ayarlar"
"Settings"

> "Kenar boşluğu 24 dp, bölümlerin arası 8 dp"
"A margin of 24 dp, 8 dp between the sections"

> "Ayar ${index + 1}"
"Setting ${index + 1}"

> "Uygulamanın kendi barı"
"The app's own bar"

> "Bir şey yapıştırın"
"Paste anything"

> "JSON, CSV, YAML ya da düz metin"
"JSON, CSV, YAML or plain text"

> "Dosya aç"
"Open a file"

> "Yapıştırılan metin burada okunur."
"The text pasted is read here."

> Bar'ın altında sekmeler, kendi kayan bir liste
Tabs under the bar, a list that scrolls itself

> Sekmeler bar'ın altında durur (`stickyHeader`), liste kendisi kayar (`scroll = PageScroll.None`) ve sayfanın bıraktığı payı `contentPadding` ile alır: son satırı payın içinde, kenar boşluğu satırların içinde. Listeyi kaydır: çizgi sekmelerin altında belirir. Geri düğmesine basınca alt başlık sayar.
The tabs stand under the bar (`stickyHeader`), the list scrolls itself (`scroll = PageScroll.None`) and takes the room the page leaves with `contentPadding`: its last row inside the room, the margin inside the rows. Scroll the list: the line shows under the tabs. Press the back button and the subtitle counts.

> Büyük başlık ve bir liste
A large title and a list

> Bir listenin sayfası: `PantrixLazyPageScaffold`. Satırlar göründükçe kurulur; `header` listenin ilk satırıdır. `largeTitle = true`: başlık bar'ın altında büyük yazılır, liste kaydıkça bar'a çıkar. `trailing` bar'ın sonuna uygulamanın kendi düğmesini koyar. `width = PageWidth.Content`: okunan bir liste geniş pencerede temanın içerik genişliğinde kalır. `contentPadding` listenin kenarlarında bıraktığı paydır: her satır onu `Modifier.scrollPadding` ile söyler, ve klavyeyle odağı alan bir satır alttaki bir bar'ın arkasında kalmaz.
A list's page: `PantrixLazyPageScaffold`. Its rows are composed as they come into view; `header` is the list's first row. `largeTitle = true`: the title is written large under the bar and goes up into it as the list scrolls. `trailing` puts the app's own button at the bar's end. `width = PageWidth.Content`: a list that is read stays at the theme's content width in a wide window. `contentPadding` is the room the list keeps at its edges: each row says it with `Modifier.scrollPadding`, and a row that takes the focus by the keyboard does not stay behind a bar at the bottom.

> Kabuğun içinde, kendi ölçüleriyle
Inside a shell, with measures of its own

> Kabuğun içinde bir sayfa: `PantrixScaffold`'un alt bar'ı var, sayfa onun payını kendisi okur ve son satırını bar'ın üstünde bırakır. `padding` verilmese de odur (`LocalPantrixScaffoldPadding.current`); burada açıkça yazılı. `style` sayfanın kenar boşluğunu ve bölümlerin arasını değiştirir.
A page inside a shell: the `PantrixScaffold` has a bottom bar, the page reads its room itself and leaves its last row above the bar. `padding` is that even when it is not given (`LocalPantrixScaffoldPadding.current`); it is written out here. `style` changes the page's margin and the room between its sections.

> Kendi barı olan bir kabuğun içinde
Inside a shell with a bar of its own

> Kendi barını çizen bir kabuğun içinde bir sayfa: kabuğun barında uygulamanın adı ve belgelerin sekmeleri var, sayfanın ikinci bir barı olmaz. `titlePlacement = PageTitlePlacement.Content`: başlık her genişlikte içeriğin başında, büyük yazıyla, eylemi yanında bir düğmedir; bölmenin adı, `show` olayı ve klavyeden kaçış sayfanınkiler olarak kalır. Geniş pencerede başlık `titleStyle` ile temanın display yazısında, altındaki satır `subtitleStyle` ile callout'ta durur, bir açılış ekranı gibi. `PageWidth.Centered`: sayfa temanın içerik genişliğinde, başlığıyla birlikte ortada durur; bunu yalnızca bir Large pencere gösterir, içerik genişliği oradan sınırlanır. `PageScaffoldStyle`'ın `headingGap`'i başlıkla altındaki satırın arasına 8 dp koyar, `subtitleMaxWidth` o satırı en çok 720 dp tutar. Kartın seçicisinde "Dar"a geç: başlık yine içeriktedir, temanın headline'ında.
A page inside a shell that draws its own bar: the shell's bar holds the app's name and its documents' tabs, and the page has no second bar. `titlePlacement = PageTitlePlacement.Content`: the title is at the top of the content at every width, in a large type, with its action beside it as a button; the pane's name, the `show` event and the escape from the keyboard stay the page's. In a wide window the title stands in the theme's display type with `titleStyle`, and the line under it in callout with `subtitleStyle`, as on a start screen. `PageWidth.Centered`: the page stands at the theme's content width, in the middle with its heading; only a Large window shows it, since the content's width is bounded from there. `PageScaffoldStyle`'s `headingGap` puts 8 dp between the title and the line under it, and `subtitleMaxWidth` keeps that line to 720 dp at the most. Switch to "Narrow" in the card's picker: the title is still in the content, in the theme's headline.

> Bir uygulamanın kabuğunun içindeki bir ekran: başında adı ve yapabildikleri, altında gösterdiği. Kabuk bir kez bir `PantrixScaffold` ile kurulur, gezinmesi dar pencerede altta, geniş pencerede yanda; her ekranı bu çerçeveler. Bu sayfadaki sayfalar kenarlı bir yüzeyin içindedir: sınırları böyle görünür. Kartın pencere seçicisiyle aynı sayfanın dar ve geniş hâli görülür.
A screen inside an app's shell: its name and what it can do at its top, and under them what it shows. The shell is built once with a `PantrixScaffold`, its navigation along the bottom of a narrow window and down the side of a wide one; this frames each of its screens. The pages on this page stand inside a bordered surface, so that their edges show. The card's window picker shows the same page narrow and wide.

> **Bar.** Sayfa kendi `PantrixTopBar`'ını çizer, scaffold çizmez: sayfa değişirken başlık da sayfayla gider. Bar'da `title`, `subtitle`, `onBack` verilince bir geri düğmesi ve eylemler durur. Bar'ın başlığı içerikle aynı hizadan, sayfanın kenar boşluğundan başlar. İçerik bar'ın altına kayınca bar'ın alt kenarına bir çizgi çekilir.
**Bar.** The page draws its own `PantrixTopBar`, the scaffold none: as the page changes, the title goes with it. The bar holds `title`, `subtitle`, a back button where `onBack` is given, and the actions. The bar's title starts where the content does, at the page's margin. When the content scrolls under the bar, a line is drawn along the bar's bottom edge.

> **Geniş sayfada başlık.** `titlePlacement = PageTitlePlacement.Adaptive` ile Expanded'dan itibaren bar yoktur: başlık içeriğin başında büyük yazılır, altında alt başlık, yanında eylemler etiketli düğmelerdir. Daha dar sayfada bar'dadırlar. `PageTitlePlacement.Content` ile başlık her genişlikte içeriktedir ve sayfanın hiç barı yoktur: kendi barını çizen bir kabuğun sayfası.
**The title in a wide page.** With `titlePlacement = PageTitlePlacement.Adaptive` there is no bar from Expanded on: the title is written large at the top of the content, the subtitle under it, and the actions beside it are buttons with their labels. In a narrower page they are in the bar. With `PageTitlePlacement.Content` the title is in the content at every width and the page has no bar at all: a page of a shell that draws its own bar.

> **Büyük başlık.** `largeTitle` ile başlık bar'ın altında büyük yazılır ve içerik kaydıkça bar'a çıkar.
**Large title.** With `largeTitle` the title is written large under the bar, and goes up into the bar as the content scrolls.

> **Başlığın altındakiler.** `header` başlığın altında içerikle birlikte kayar: bir açıklama, bir uyarı. `stickyHeader` bar'ın altında durur: sekmeler, arama, süzgeçler. Çizgi o zaman onun altındadır.
**Under the title.** `header` stands under the title and scrolls with the content: a description, a notice. `stickyHeader` stays under the bar: tabs, a search, filters. The line is under it then.

> **Eylemler.** `actions` yere göre dizilir: geniş sayfada etiketli düğmeler, birincil olan dolu; Compact'ta ikonlar, adları tooltip'te ve TalkBack'te. Sığmayan, Compact'ta ikonu olmayan, verildiği sırayla "…" menüsündedir. `onAction` basılanın anahtarını alır. `trailing` her zaman onların arkasındadır: uygulamanın kendi düğmeleri.
**Actions.** `actions` are laid out by the room: buttons with their labels in a wide page, the primary one filled; icons in a Compact one, their names in a tooltip and in TalkBack. What has no room, and in a Compact page what has no icon, is in the "…" menu, in the order given. `onAction` is told the key of the one pressed. `trailing` stands after them all the time: the app's own buttons.

> **Kaydırma.** `PageScroll.Page` ile başlık, `header` ve içerik birlikte kayar. `PageScroll.None` ile içerik bar'ın altındaki yeri doldurur ve kendisi kayar, bırakacağı payı `contentPadding` ile alır. Bir listenin sayfası `PantrixLazyPageScaffold`'dur: başlığı ve `header`'ı listenin ilk satırlarıdır, satırları listenin payını `contentPadding`'den okur (`LazyPageScope`).
**Scroll.** With `PageScroll.Page` the title, `header` and the content scroll together. With `PageScroll.None` the content fills the room under the bar and scrolls itself, and takes the room it is to keep with `contentPadding`. A list's page is `PantrixLazyPageScaffold`: its title and `header` are the list's first rows, and its rows read the list's room from `contentPadding` (`LazyPageScope`).

> **Genişlik.** Sayfa varsayılan olarak (`PageWidth.Full`) geniş pencerede de bütün genişliği alır: kartlar, bir tablo, bir pano. `PageWidth.Content` okunan bir sayfayı temanın içerik genişliğinde, başlığın hizasında tutar.
**Width.** By default (`PageWidth.Full`) the page takes its whole width, in a wide window too: cards, a table, a dashboard. `PageWidth.Content` keeps a page that is read to the theme's content width, in line with the title.

> **Paylar ve klavye.** Sayfa çevresindeki `PantrixScaffold`'un payını kendisi okur (`LocalPantrixScaffoldPadding`) ve içindekilere geçirmez: bir sayfanın içindeki sayfa aynı payı bir daha bırakmaz. Sayfa klavyenin üstünde biter; odak alan bir alan alt bar'ın arkasında kalmaz.
**Room and keyboard.** The page reads the room of the `PantrixScaffold` around it itself (`LocalPantrixScaffoldPadding`) and hands none of it on: a page inside a page does not leave the same room again. The page ends above the keyboard; a field that takes the focus is not left behind a bottom bar.

> **TalkBack, olay ve etiketler.** Başlık sayfanın başlığı ve bölmenin adıdır: TalkBack sayfa göründüğünde onu söyler. `tagKey` verilen sayfa her açılışında bir `show` olayı bildirir, başlığını değil etiketini; içine konanlar `TestScope(tagKey)` içindedir.
**TalkBack, event and tags.** The title is the page's heading and the pane's name: TalkBack says it as the page comes into view. A page given a `tagKey` reports a `show` event each time it opens, with its tag, not its title; what is put inside it is in `TestScope(tagKey)`.

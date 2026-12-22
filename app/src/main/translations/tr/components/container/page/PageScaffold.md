# components/container/page/PageScaffold.kt

> A screen inside the app's shell: its title and actions at the top, a header, and its content kept clear of the bars and the keyboard, as wide as reads well.
Uygulamanın kabuğunun içinde bir ekran: üstte başlığı ve eylemleri, bir üst bölüm, ve barlardan ve klavyeden uzak tutulan, iyi okunduğu kadar geniş içeriği.

> screen, page layout, page header, app bar, toolbar, screen frame
ekran, sayfa düzeni, sayfa başlığı, uygulama barı, araç çubuğu, ekran çerçevesi

> A screen inside an app's shell: its title and what it can do at its top, and under them what it shows, kept clear of the shell's bars, of the keyboard and of the window's edges. An app lays its shell out once with a `PantrixScaffold`, its navigation along the bottom of a narrow window and down the side of a wide one, and each of its screens with this.
Bir uygulamanın kabuğunun içindeki bir ekran: başında başlığı ve yapabildikleri, altında gösterdiği; kabuğun bar'larından, klavyeden ve pencerenin kenarlarından uzakta. Bir uygulama kabuğunu bir kez bir `PantrixScaffold` ile kurar, gezinmesi dar pencerede altta, geniş pencerede yanda; her ekranını bununla.

> **The bar.** The page draws its own `PantrixTopBar`, the scaffold none: as one page slides over another, the title goes with its page. The bar has the page's `title` and `subtitle`, a back button where `onBack` is given, and the `actions`. Its title starts where the content does, at the page's margin. Where the content is scrolled under it the bar draws a line along its bottom edge.
**Bar.** Sayfa kendi `PantrixTopBar`'ını çizer, scaffold hiçbirini: bir sayfa ötekinin üstüne kayarken başlık kendi sayfasıyla gider. Bar'da sayfanın `title`'ı ve `subtitle`'ı, `onBack` verilmişse bir geri düğmesi ve `actions` durur. Başlığı içeriğin başladığı yerden, sayfanın kenar boşluğundan başlar. İçerik altına kaydığında bar alt kenarına bir çizgi çeker.

> **The title in a wide page.** With `PageTitlePlacement.Adaptive`, from Expanded on, the page has no bar: its title is a heading at the top of its content, in a large type, the subtitle under it and the actions after it as buttons with their labels, and it scrolls with the content. Narrower, it is in the bar. The page goes by its own width, not the window's, as a scaffold does: a page in a part of a window lays itself out for the room it has. With `PageTitlePlacement.Content` the title is that heading at every width, and the page has no bar at all: a page inside a shell that draws its own bar.
**Geniş bir sayfada başlık.** `PageTitlePlacement.Adaptive` ile Expanded'dan itibaren sayfanın barı yoktur: başlığı içeriğinin başında, büyük yazıyla bir başlıktır, alt başlığı altında, eylemleri arkasında etiketli düğmelerdir ve içerikle birlikte kayar. Daha darda bar'dadır. Sayfa, bir scaffold gibi, pencerenin değil kendi genişliğine göre gider: bir pencerenin bir parçasındaki sayfa kendini sahip olduğu yere göre dizer. `PageTitlePlacement.Content` ile başlık her genişlikte o başlıktır ve sayfanın hiç barı yoktur: kendi barını çizen bir kabuğun içindeki sayfa.

> **A large title.** With `largeTitle`, the bar's title stands under it in a large type, and goes up into the bar as the content scrolls.
**Büyük başlık.** `largeTitle` ile bar'ın başlığı altında büyük yazılmış durur ve içerik kaydıkça bar'a çıkar.

> **Overline.** `overline` stands over the title where the title is a heading in the page's content, as far from it as the subtitle under it, the style's `headingGap`: the way back to where the page was opened, a breadcrumb, or what the page belongs to. Where the title is in the bar, it leads the content, over the header. It scrolls with the page.
**Üst satır.** `overline`, başlık sayfanın içeriğinde bir başlıkken başlığın üstünde, altındaki alt başlık kadar, stilin `headingGap`'i kadar uzağında durur: sayfanın açıldığı yere dönen yol, bir ekmek kırıntısı ya da sayfanın neye ait olduğu. Başlık bar'dayken içeriğin başında, üst kısmın üstünde durur. Sayfayla birlikte kayar.

> **A heading of the page's own.** `heading` stands in the place of the title and the subtitle where the title is a heading in the page's content: what a page writes about itself in more than words, such as a project's mark before its name, its status beside it and lines of its details under it. The overline stays over it, the back button before it and the actions after it. `title` still names the page, for TalkBack and the event; the heading marks its own title as the page's heading, with `TextRole.Heading`. Where the title is in the bar, the bar writes `title` and the heading is not drawn.
**Sayfanın kendi başlığı.** `heading`, başlık sayfanın içeriğinde bir başlıkken başlığın ve alt başlığın yerinde durur: bir sayfanın kendisi hakkında kelimelerden fazlasıyla yazdığı; bir projenin adının önündeki işareti, yanındaki durumu ve altındaki ayrıntı satırları gibi. Overline üstünde, geri düğmesi önünde, eylemler arkasında kalır. `title` sayfayı yine adlandırır: TalkBack ve olay için; başlık kendi adını `TextRole.Heading` ile sayfanın başlığı yapar. Başlık bar'dayken bar `title`'ı yazar ve başlık çizilmez.

> **A head of its own ground.** `colors`' `head` is the ground of what stands still at the top of a page with no bar, from the page's edge to its edge: the heading and the header over content that scrolls itself, with `PageScroll.None`, and a sticky header. A page's ground otherwise.
**Kendi zemininde bir baş.** `colors`'ın `head`'i, barı olmayan bir sayfanın üstünde duran kısmın, sayfanın kenarından kenarına zeminidir: `PageScroll.None` ile kendisi kayan bir içeriğin üstündeki başlık ve header, ve yapışkan bir header. Aksi halde sayfanın zemini.

> **Header.** `header` stands under the title and over the content, and scrolls with them: a line of what the page is for, a notice. `stickyHeader` stands under the bar and stays there: tabs, a search, filters. The line of a scrolled page is then under the sticky header.
**Üst kısım.** `header` başlığın altında, içeriğin üstünde durur ve onlarla kayar: sayfanın ne için olduğunu söyleyen bir satır, bir uyarı. `stickyHeader` bar'ın altında durur ve orada kalır: sekmeler, bir arama, süzgeçler. Kaydırılmış sayfanın çizgisi o zaman yapışan üst kısmın altındadır.

> **Actions.** `actions` are laid out by the room: in a wide page each a button with its label, the primary one filled; in a Compact one each its icon, its label in a tooltip and for TalkBack. What there is no room for, and in a Compact page what has no icon, is in a menu behind a "…" button, in the order given. `onAction` is told the key of the one pressed. `trailing` stands after them all the time: the app's own buttons, an account.
**Eylemler.** `actions` yere göre dizilir: geniş bir sayfada her biri etiketli bir düğme, birincil olan dolu; Compact bir sayfada her biri ikonu, etiketi tooltip'te ve TalkBack için. Yeri olmayan, Compact sayfada ikonu da olmayan, verildiği sırayla bir "…" düğmesinin arkasındaki menüdedir. `onAction` basılanın anahtarını alır. `trailing` her zaman onların ardında durur: uygulamanın kendi düğmeleri, bir hesap.

> **Scroll.** With `PageScroll.Page` the heading, its overline, the header and the content scroll together. With `PageScroll.None` the content fills the room under the bar and scrolls itself, a table or a map, and is given the room to keep as `contentPadding`; the bar's line and a large title follow its scroll. A list's page is a `PantrixLazyPageScaffold`.
**Kaydırma.** `PageScroll.Page` ile başlık, üst satırı, üst kısım ve içerik birlikte kayar. `PageScroll.None` ile içerik bar'ın altındaki yeri doldurur ve kendisi kayar, bir tablo ya da bir harita; bırakacağı payı `contentPadding` olarak alır. Bar'ın çizgisi ve büyük başlık onun kaymasını izler. Bir listenin sayfası bir `PantrixLazyPageScaffold`'dur.

> **Width.** With `PageWidth.Full`, the default, what the page shows takes the page's width, in a wide window too. With `PageWidth.Content` it is no wider than the theme's content width, `PantrixTheme.layout.maxContentWidth`, and stands at the start, under the title: a page that is read. With `PageWidth.Centered` it is as wide, in the middle of the page with its heading: a start screen. A page whose design draws a column of its own width, as a form's, gives it as the style's `maxContentWidth`, in place of the theme's.
**Genişlik.** Varsayılan `PageWidth.Full` ile sayfanın gösterdiği, geniş bir pencerede de sayfanın genişliğini alır. `PageWidth.Content` ile temanın içerik genişliğinden, `PantrixTheme.layout.maxContentWidth`'ten geniş olmaz ve başta, başlığın altında durur: okunan bir sayfa. `PageWidth.Centered` ile aynı genişliktedir, başlığıyla birlikte sayfanın ortasında: bir başlangıç ekranı. Tasarımı kendi genişliğinde bir sütun çizen bir sayfa, bir formunki gibi, onu temanınkinin yerine stilin `maxContentWidth`'i olarak verir.

> **Room.** The page keeps clear of what `padding` says, the enclosing `PantrixScaffold`'s by default: its bars and the window's insets, the bar's room at the top and a bar's along the bottom. At its sides it keeps the theme's page margin, which grows with the window's class, and above and below its content the style's room. What it holds is handed none of the scaffold's padding: a page inside it keeps clear of none of it again.
**Pay.** Sayfa `padding`'in söylediğinden uzak durur, verilmezse çevreleyen `PantrixScaffold`'unkinden: bar'larından ve pencerenin paylarından, üstte bar'ın, altta bir bar'ın yerinden. Yanlarında temanın pencerenin sınıfıyla büyüyen sayfa kenar boşluğunu, içeriğinin üstünde ve altında stilin payını bırakır. Tuttuklarına scaffold'un payından hiçbir şey geçirmez: içindeki bir sayfa o payı bir daha bırakmaz.

> **Keyboard and focus.** The page ends above the keyboard, and a field that takes the focus near the bottom is brought up into view over a bar along the bottom, not behind it. The page does not jump as the keyboard shows.
**Klavye ve odak.** Sayfa klavyenin üstünde biter; alta yakın odak alan bir alan alttaki bir bar'ın arkasına değil, üstüne getirilir. Klavye açılırken sayfa sıçramaz.

> **TalkBack.** The title is the page's heading, and the page's name, which TalkBack says as it comes into view.
**TalkBack.** Başlık sayfanın başlığıdır ve sayfanın adıdır; TalkBack sayfa görünüme girerken onu söyler.

> **Reported shown.** A page with a `tagKey` reports a `show` event to the theme's analytics each time it comes into the composition: an app counts its screens' views by it. An activity built anew, as on a turn of the device, comes into the composition again. The title is never in the event.
**Gösterildi bildirimi.** `tagKey`'i olan bir sayfa her kompozisyona girişinde temanın analitiğine bir `show` olayı bildirir: bir uygulama ekranlarının görüntülenmesini onunla sayar. Yeniden kurulan bir activity, cihaz döndüğünde olduğu gibi, kompozisyona yeniden girer. Başlık olayda hiç yoktur.

> **Automation.** The page is tagged `PageScaffold_<tagKey>`, its bar `TopBar_<tagKey>`, an action `PageScaffold_<tagKey>.Action_<key>` and the "…" button `PageScaffold_<tagKey>.More_actions`, whose menu is `Menu_<tagKey>_actions`. What the app puts in the page, its overline, its header, its sticky header, its content and `trailing`, stands in `TestScope(tagKey)`: a button tagged `save` there is `orders.Button_save`, and an event it reports is on the screen `orders`. While one page gives way to another, and while a back gesture is held, the two pages stand together: a button both show, as one in every page's `trailing`, is tagged twice unless each page has a `tagKey` of its own.
**Otomasyon.** Sayfa `PageScaffold_<tagKey>`, bar'ı `TopBar_<tagKey>`, bir eylem `PageScaffold_<tagKey>.Action_<key>` ve "…" düğmesi `PageScaffold_<tagKey>.More_actions` etiketini taşır; menüsü `Menu_<tagKey>_actions`'dır. Uygulamanın sayfaya koyduğu, üst satırı, üst kısmı, yapışan üst kısmı, içeriği ve `trailing`, `TestScope(tagKey)` içindedir: orada `save` etiketli bir düğme `orders.Button_save`'dir ve bildirdiği olay `orders` ekranındadır. Bir sayfa yerini ötekine bırakırken, bir geri hareketi tutulurken de, iki sayfa birlikte durur: ikisinin de gösterdiği bir düğme, her sayfanın `trailing`'indeki gibi, her sayfanın kendi `tagKey`'i yoksa iki kez etiketlenir.

> **Reading direction.** The page is laid out from the start: on the right where the language is read from right to left.
**Okuma yönü.** Sayfa baştan dizilir: dil sağdan sola okunuyorsa sağdan.

> The page takes the room it is given, which is to be bounded both ways: a scaffold's content, or `Modifier.fillMaxSize()`.
Sayfa kendisine verilen yeri alır; o yer iki yönde de sınırlı olmalıdır: bir scaffold'un içeriği ya da `Modifier.fillMaxSize()`.

> what the page is called: in its bar or its heading, and its name for TalkBack.
sayfanın adı: bar'ında ya da başlığında, ve TalkBack için adı.

> the page's modifier.
sayfanın modifier'ı.

> a line under the title, a count or a state, or null for none.
başlığın altında bir satır, bir sayı ya da bir durum; yoksa null.

> where the page goes back to, as its bar's back button; null where there is nowhere to go back to. The system's back, a gesture or a key, is the app's navigation's to hear.
sayfanın geri döndüğü yer, bar'ının geri düğmesi olarak; dönülecek bir yer yoksa null. Sistemin geri hareketini, bir el hareketini ya da bir tuşu uygulamanın gezinmesi dinler.

> what the page can do, the most used first: laid out by the room, the rest in a menu. Each has a key of its own among them.
sayfanın yapabildikleri, en çok kullanılan başta: yere göre dizilir, geri kalanı bir menüdedir. Her birinin aralarında kendine ait bir anahtarı vardır.

> told the key of the action pressed.
basılan eylemin anahtarını alır.

> what stands after the actions all the time, in a row: the app's own buttons.
eylemlerin ardında her zaman duran, bir satırda: uygulamanın kendi düğmeleri.

> what stands under the title and over the content, and scrolls with them.
başlığın altında, içeriğin üstünde duran ve onlarla kayan.

> what stands under the bar and stays there as the page scrolls.
bar'ın altında duran ve sayfa kayarken orada kalan.

> whether the title is in the bar at every width, in the content of a wide page, or in the content at every width.
başlığın her genişlikte bar'da mı, geniş bir sayfanın içeriğinde mi, yoksa her genişlikte içerikte mi olduğu.

> whether the bar's title stands in a large type under it, and goes up into it as the page scrolls.
bar'ın başlığının altında büyük yazılmış durup durmadığı ve sayfa kaydıkça bar'a çıkıp çıkmadığı.

> how wide what the page shows is: the page's, or the content width at the start or in the middle, the style's `maxContentWidth` where it sets one and the theme's otherwise.
Sayfanın gösterdiğinin ne kadar geniş olduğu: sayfanınki ya da başta veya ortada içerik genişliği; stil bir `maxContentWidth` veriyorsa onunki, vermiyorsa temanınki.

> whether the page scrolls, or its content scrolls itself.
sayfanın mı kaydığı, yoksa içeriğinin mi kendisi kaydığı.

> what the page keeps clear of at its edges: the enclosing scaffold's padding by default.
sayfanın kenarlarında uzak durduğu: verilmezse çevreleyen scaffold'un payı.

> the page's geometry, over the theme's.
sayfanın geometrisi, temanınkinin üstünde.

> the type of the title where it is a heading in the page's content, or null for the theme's headline: a start screen's large title. The bar's title keeps the bar's type.
başlığın, sayfanın içeriğinde bir başlık olduğu yerdeki yazısı, ya da temanın headline'ı için null: bir açılış ekranının büyük başlığı. Bar'daki başlık bar'ın yazısında kalır.

> the type of the line under that heading, or null for the theme's body. The line is in the theme's secondary text unless this sets a colour of its own.
o başlığın altındaki satırın yazısı, ya da temanın body'si için null. Bu kendi rengini vermedikçe satır temanın ikincil metninin rengindedir.

> what stands over the title where it is a heading in the page's content, and leads the content where the title is in the bar: the way back to where the page was opened, as a breadcrumb.
başlık sayfanın içeriğinde bir başlıkken onun üstünde duran, başlık bar'dayken içeriğin başında olan: sayfanın açıldığı yere dönen yol, bir ekmek kırıntısı gibi.

> what stands in the place of the title and the subtitle where the title is a heading in the page's content, or null for them: a heading the page draws itself. It is not drawn where the title is in the bar.
başlık sayfanın içeriğinde bir başlıkken başlığın ve alt başlığın yerinde duran, ya da onlar için null: sayfanın kendi çizdiği bir başlık. Başlık bar'dayken çizilmez.

> the page's own colours, or null for the theme's: the ground of a head that stands still.
sayfanın kendi renkleri ya da temanınkiler için null: sabit duran bir başın zemini.

> the page's automation key, the same in every language: what the page and its parts are tagged by, the TestScope of what it holds, and the page its `show` event is of.
sayfanın otomasyon anahtarı, her dilde aynı: sayfanın ve parçalarının etiketlendiği, tuttuklarının TestScope'u ve `show` olayının ait olduğu sayfa.

> what the page shows, in a column; with `PageScroll.None` it is given the room to keep as `PageScaffoldScope.contentPadding`.
sayfanın gösterdiği, bir sütunda; `PageScroll.None` ile bırakacağı payı `PageScaffoldScope.contentPadding` olarak alır.

> A `PantrixPageScaffold` whose content is a list: its rows are composed as they come into view, and its heading and its header are the list's first rows, which scroll with it. Everything else is the page's: the bar, the actions, the sticky header, the room it keeps, the keyboard, the event and the tags. A row that takes the focus is shown above a bar along the bottom where it says the list's room, `LazyPageScope.contentPadding`, with `Modifier.scrollPadding`: the page's own rows do.
İçeriği bir liste olan bir `PantrixPageScaffold`: satırları göründükçe kurulur, başlığı ve üst kısmı listenin ilk satırlarıdır ve onunla birlikte kayar. Gerisi sayfanındır: bar, eylemler, yapışkan üst kısım, bıraktığı pay, klavye, olay ve etiketler. Odağı alan bir satır, listenin payını, `LazyPageScope.contentPadding`'i, `Modifier.scrollPadding` ile söylüyorsa alttaki bir bar'ın üstünde gösterilir: sayfanın kendi satırları söyler.

> where the page goes back to, as its bar's back button; null where there is nowhere to go back to.
sayfanın geri döndüğü yer, bar'ının geri düğmesi olarak; dönülecek bir yer yoksa null.

> what the page can do, the most used first: laid out by the room, the rest in a menu.
sayfanın yapabildikleri, en çok kullanılan başta: yere göre dizilir, geri kalanı bir menüdedir.

> what stands under the title as the list's first row, and scrolls with it.
başlığın altında listenin ilk satırı olarak duran ve onunla kayan.

> what stands under the bar and stays there as the list scrolls.
bar'ın altında duran ve liste kayarken orada kalan.

> whether the bar's title stands in a large type under it, and goes up into it as the list scrolls.
bar'ın başlığının altında büyük yazılmış durup durmadığı ve liste kaydıkça bar'a çıkıp çıkmadığı.

> how wide the rows are: the page's, or the content width, from the start or in the middle, the style's `maxContentWidth` where it sets one and the theme's otherwise. The list scrolls across the page's whole width either way.
Satırların ne kadar geniş olduğu: sayfanınki ya da baştan veya ortada içerik genişliği; stil bir `maxContentWidth` veriyorsa onunki, vermiyorsa temanınki. Liste her iki durumda da sayfanın bütün genişliğinde kayar.

> the list's scroll: kept with `rememberLazyListState`, and read for where the list is.
listenin kayması: `rememberLazyListState` ile tutulur, listenin nerede olduğu ondan okunur.

> how the rows stand along the list: one under another by default.
satırların liste boyunca nasıl durduğu: verilmezse alt alta.

> what stands over the title where it is a heading in the list, and is the list's first row where the title is in the bar.
başlık listede bir başlıkken onun üstünde duran, başlık bar'dayken listenin ilk satırı olan.

> what stands in the place of the title and the subtitle where the title is a heading in the list, or null for them, as `PantrixPageScaffold`'s.
başlık listede bir başlıkken başlığın ve alt başlığın yerinde duran, ya da onlar için null; `PantrixPageScaffold`'unki gibi.

> the page's own colours, or null for the theme's, as `PantrixPageScaffold`'s.
sayfanın kendi renkleri ya da temanınkiler için null; `PantrixPageScaffold`'unki gibi.

> the page's automation key, as `PantrixPageScaffold`'s.
sayfanın otomasyon anahtarı, `PantrixPageScaffold`'unki gibi.

> the list's rows, as a `LazyColumn`'s, given the room the list keeps at its ends: each row says it with `Modifier.scrollPadding`, read before the rows (`LazyPageScope.contentPadding`).
listenin satırları, bir `LazyColumn`'unkiler gibi; listenin uçlarında bıraktığı pay verilir: her satır onu, satırlardan önce okunarak, `Modifier.scrollPadding` ile söyler (`LazyPageScope.contentPadding`).

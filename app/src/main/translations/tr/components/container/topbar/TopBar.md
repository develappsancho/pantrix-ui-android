# components/container/topbar/TopBar.kt

> The bar at the top of a screen: its title, with a navigation icon before it and actions after it; the title at the start or in the middle, as its style has it.
Bir ekranın üstündeki bar: başlığı, önünde bir gezinme ikonu ve arkasında eylemler; başlık, stilinin dediği gibi başta ya da ortada.

> app bar, toolbar, header, title bar, action bar, large title
üst bar, uygulama barı, araç çubuğu, başlık barı, eylem barı, büyük başlık

> The button that goes back to the screen before, for a top bar's navigation icon: an arrow, or the chevron a style asks for, named "Back" in the theme's language.
Önceki ekrana dönen düğme, bir üst barın gezinme ikonu için: bir ok, ya da bir stilin istediği ok başı, temanın dilinde "Geri" adıyla.

> back, navigate up, up button, return, previous screen, back arrow
geri, geri dön, yukarı, önceki ekran, geri oku

> The bar at the top of a screen: the screen's title, with a navigation icon before it and actions after it.
Ekranın üstündeki bar: ekranın başlığı, önünde bir gezinme ikonu ve arkasında eylemler.

> Where the title stands is the style's (`TopBarStyle.titleAlignment`): at the start, as Android's bars have it, or in the middle of the bar. A title in the middle is in the middle of the bar, whatever is beside it, while it fits there; one too wide for that moves over, away from the wider side. Neither kind runs under the navigation icon or the actions: a title that is too long for the room between them is cut short, and so is the `subtitle` under it. The title is the screen's heading for TalkBack.
Başlığın yeri stilindir (`TopBarStyle.titleAlignment`): Android'in bar'larındaki gibi başta, ya da bar'ın ortasında. Ortadaki başlık, yanında ne durursa dursun, sığdığı sürece bar'ın ortasındadır. Oraya sığmayan başlık, geniş olan yandan uzaklaşır. Baştaki başlık da ortadaki başlık da gezinme ikonunun ya da eylemlerin altına girmez: aralarındaki yere sığmayan başlık kısaltılır, altındaki `subtitle` da öyle. Başlık, TalkBack için ekranın başlığıdır.

> The bar is as wide as what holds it, and as tall as its style says under the `insets` it keeps clear. It is taller only where what it holds needs it, as a title in a larger type does: the title's lines keep a little clear of its top and its bottom.
Bar bulunduğu yerin genişliğindedir. Yüksekliği, açık bıraktığı `insets` payının altında stilinin söylediği kadardır. Yalnızca içindeki gerektirdiğinde uzar, daha büyük yazılmış bir başlıkta olduğu gibi: başlığın satırları bar'ın üst ve alt kenarından biraz içeride durur.

> With a `state` the bar has a collapsing title. It starts `TopBarStyle.expandedHeight` tall, with the title in a large type, and the subtitle under it, in a band of their own under the navigation icon and the actions, at the bar's start. As the content under the bar scrolls up the band closes and the bar comes down to `TopBarStyle.height`, the title in the row coming in as the one in the band goes. The content hands the bar its scroll with `Modifier.topBarScroll(state)`. TalkBack reads the title in the row, which is there all the time, and never meets the title twice.
`state` verilen bar'ın başlığı çöker. Bar `TopBarStyle.expandedHeight` yüksekliğinde başlar: büyük yazılan başlık ve altındaki alt başlık, gezinme ikonu ile eylemlerin altında kendi bantlarında, bar'ın başında durur. Bar'ın altındaki içerik yukarı kaydıkça bant kapanır ve bar `TopBarStyle.height` yüksekliğine iner: banttaki başlık giderken satırdaki başlık gelir. İçerik kaydırmasını bar'a `Modifier.topBarScroll(state)` ile verir. TalkBack, hep orada olan satırdaki başlığı okur ve başlıkla iki kez karşılaşmaz.

> TalkBack and the Tab key go through the bar in the order it reads: the navigation icon, the title and the subtitle under it, the actions.
TalkBack ve Tab tuşu bar'ı okunduğu sırayla gezer: gezinme ikonu, başlık ve altındaki alt başlık, eylemler.

> the screen's name, on one line.
Ekranın adı, tek satırda.

> the bar's modifier.
Bar'ın modifier'ı.

> a line under the title in a smaller type, a count or a state, or null for none.
Başlığın altında daha küçük yazılan bir satır: bir sayı, bir durum. Alt başlık yoksa null.

> the type the title is set in, in the row: the theme's `title` unless given. A larger one makes the bar as tall as its line needs. Its colour is the bar's unless the style has one of its own. The large title of a collapsing bar is set in `expandedTitleStyle`, whatever this is.
başlığın satırda yazıldığı stil: verilmedikçe temanın `title`'ı. Daha büyüğü bar'ı, satırının gerektirdiği kadar yükseltir. Stilin kendi rengi yoksa rengi bar'ınkidir. Çöken bir bar'ın büyük başlığı, bu ne olursa olsun, `expandedTitleStyle` ile yazılır.

> the type the subtitle is set in, in the row and in a collapsing bar's band: the theme's `footnote` unless given. Its colour is the bar's unless the style has one of its own.
Alt başlığın satırdaki ve çöken bir bar'ın bandındaki yazı stili: verilmezse temanın `footnote` stilidir. Yazı stilinin kendi rengi yoksa alt başlık bar'ın rengindedir.

> what stands before the title: a `PantrixBackButton`, or a button that opens a drawer. Null for none, and the title then starts at the bar's own inset.
Başlığın önünde duran şey: bir `PantrixBackButton` ya da bir çekmeceyi açan düğme. Gezinme ikonu yoksa null: başlık o zaman bar'ın kendi iç boşluğundan başlar.

> what stands after the title, in a row: icon buttons for what the screen can do, the most used first. A button draws in its own colours, the brand's unless it is given others: on a bar with a fill of its own, give each the colour that reads there.
Başlığın arkasında bir satırda duranlar: ekranın yapabildikleri için ikon düğmeleri, en çok kullanılan başta. Bir düğme kendi renkleriyle çizilir, başka renk verilmezse markanın rengiyle. Kendi dolgusu olan bir bar'da her düğmeye orada okunan renk verilir.

> whether a line is drawn along the bar's bottom edge, to part it from what is scrolled under it: pass whether the content can scroll back, as `listState.canScrollBackward`. The line is inside the bar's height, and nothing moves as it comes and goes.
Bar'ı altında kayan içerikten ayırmak için alt kenarı boyunca bir çizgi çizilip çizilmediği. İçeriğin geri kayıp kayamadığı verilir: `listState.canScrollBackward` gibi. Çizgi bar'ın yüksekliğinin içindedir, belirip kaybolurken hiçbir şey yerinden oynamaz.

> gives the bar a collapsing title: kept with `rememberPantrixTopBarState`, and handed the content's scroll with `Modifier.topBarScroll`. Null is a bar of one height.
Bar'a çöken bir başlık verir. `rememberPantrixTopBarState` ile tutulur, içeriğin kaydırması ona `Modifier.topBarScroll` ile verilir. Null iken bar tek yüksekliktedir.

> this bar's own geometry, which a `PantrixBackButton` in `navigationIcon` draws with too. Only the fields it sets change.
Bu bar'ın kendi geometrisi. `navigationIcon` içindeki bir `PantrixBackButton` da onunla çizilir. Yalnızca verdiği alanlar değişir.

> this bar's own colours, or null for the theme's: its `surface`, with the title in `textPrimary` and the subtitle in `textSecondary`.
Bu bar'ın kendi renkleri. Null iken temanın renkleri kullanılır: bar temanın `surface`'ındadır, başlık `textPrimary`, alt başlık `textSecondary` ile yazılır.

> the room the bar keeps clear at its edges, the status bar's and a cutout's, as a `PantrixScaffold` hands its top bar. The bar's fill runs behind them.
Bar'ın kenarlarında açık bıraktığı pay: durum çubuğunun ve çentiğin yeri, bir `PantrixScaffold`'un üst bar'ına verdiği gibi. Bar'ın dolgusu payın arkasına uzanır.

> the type the large title of a collapsing bar is set in, in the band under the row: the theme's `headline` unless given. The band is as tall as its line needs, and its colour is the bar's unless the style has one of its own. A bar without a `state` has no such title.
çöken bir bar'ın büyük başlığının, satırın altındaki bantta yazıldığı stil: verilmedikçe temanın `headline`'ı. Bant, satırının gerektirdiği kadar yüksektir; stilin kendi rengi yoksa rengi bar'ınkidir. `state` verilmeyen bir bar'ın böyle bir başlığı yoktur.

> the bar's automation key, the same in every language: the bar is tagged `TopBar_<tagKey>`, and the large title of a collapsing one `TopBar_<tagKey>.Title_large`.
Bar'ın otomasyon anahtarı, her dilde aynıdır: bar `TopBar_<tagKey>` olarak, çöken bir bar'ın büyük başlığı `TopBar_<tagKey>.Title_large` olarak etiketlenir.

> The bar with something of the app's own in its title's place: a logo where a screen's name would stand, a search that opens a command palette, a picker of the workspace. It stands where the title does, between the navigation icon and the actions, at the start or in the middle as its style has it, and is cut short where it is wider than the room between them; the bar keeps its height, its insets, its line and its colours.
Başlığın yerinde uygulamanın kendi bir şeyi olan bar: bir ekranın adının duracağı yerde bir logo, bir komut paletini açan bir arama, çalışma alanının seçicisi. Başlığın durduğu yerde, gezinme ikonuyla eylemlerin arasında, stilinin istediği gibi başta ya da ortada durur ve aradaki yerden genişse kısaltılır; bar yüksekliğini, paylarını, çizgisini ve renklerini korur.

> What `title` shows says itself to a screen reader: a logo its description, a search field its name. It is drawn in the bar's title colour where it gives none of its own. A bar with a title of its own has no collapsing band: a large title is words.
`title`'ın gösterdiği, kendini ekran okuyucuya söyler: bir logo açıklamasını, bir arama alanı adını. Kendi rengini vermediği yerde bar'ın başlık renginde çizilir. Kendi başlığı olan bir bar'ın çöken bandı yoktur: büyük bir başlık sözlerdir.

> what stands in the title's place.
başlığın yerinde duran.

> what stands after the title, in a row: icon buttons for what the screen can do, the most used first.
başlığın arkasında, bir satırda duran: ekranın yapabildikleri için ikon düğmeleri, en çok kullanılan başta.

> whether a line is drawn along the bar's bottom edge, to part it from what is under it.
bar'ı altındakinden ayırmak için alt kenarı boyunca bir çizgi çizilip çizilmediği.

> this bar's own geometry. Only the fields it sets change.
bu bar'ın kendi geometrisi. Yalnızca verdiği alanlar değişir.

> this bar's own colours, or null for the theme's.
bu bar'ın kendi renkleri; temanınkiler için null.

> the room the bar keeps clear at its edges, the status bar's and a cutout's.
bar'ın kenarlarında açık bıraktığı yer: durum çubuğununki ve bir çentiğinki.

> the bar's automation key, the same in every language: the bar is tagged `TopBar_<tagKey>`.
bar'ın otomasyon anahtarı, her dilde aynı: bar `TopBar_<tagKey>` olarak etiketlenir.

> A button that goes back to the screen before, for a `PantrixTopBar`'s navigation icon: an icon button TalkBack calls "Back" in the theme's language.
Bir `PantrixTopBar`'ın gezinme ikonu için, önceki ekrana dönen düğme: TalkBack'in temanın dilinde "Geri" dediği bir ikon düğmesi.

> It draws the icon its style says (`TopBarStyle.backIcon`): Android's arrow, unless a style asks for a chevron. Both turn round in a right-to-left layout. In a top bar's `navigationIcon` it takes the style that bar was given.
Stilinin dediği ikonu çizer (`TopBarStyle.backIcon`): bir stil ok başı istemedikçe Android'in oku. İkisi de sağdan sola düzende döner. Bir üst bar'ın `navigationIcon`'ındayken o bar'a verilen stili alır.

> It is a `PantrixIconButton`, and on the theme's grounds it is drawn as one: in the brand's colour. On a fill, and in a bar that was given a colour for what it holds, it is drawn in that colour. It is tagged `IconButton_<tagKey>` and reports an `IconButton` `click`.
Bir `PantrixIconButton`'dır ve temanın zeminlerinde onun gibi çizilir: markanın renginde. Bir dolgunun üstünde ve içindekiler için renk verilmiş bir bar'da o renkle çizilir. `IconButton_<tagKey>` olarak etiketlenir ve bir `IconButton` `click`'i bildirir.

> called at a press: go back to the screen before.
Basıldığında çağrılır: önceki ekrana dönülür.

> the button's modifier.
Düğmenin modifier'ı.

> whether the button can be pressed.
Düğmeye basılıp basılamadığı.

> the button's automation key, the same in every language.
Düğmenin otomasyon anahtarı, her dilde aynıdır.

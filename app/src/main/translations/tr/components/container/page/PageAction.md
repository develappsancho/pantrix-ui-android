# components/container/page/PageAction.kt

> Something a page can do, shown at its top: export, filter, a new order.
Bir sayfanın yapabildiği, başında gösterilen bir şey: dışa aktarmak, süzmek, yeni bir sipariş.

> A page lays its actions out by the room it has. In a wide one each is a button with its `label`, the `primary` one filled; in a narrow one each is its `icon`, with its label as what TalkBack and a tooltip say. What has no room, and in a narrow page what has no icon, is in a menu behind a "…" button, in the order the actions are given: the first one given is the last to fold away.
Sayfa eylemlerini yerine göre dizer. Geniş bir sayfada her biri `label`'ı yazan bir düğmedir, `primary` olan dolu; dar bir sayfada her biri `icon`'udur, etiketi TalkBack'in ve tooltip'in söylediğidir. Yeri olmayan, dar sayfada ikonu da olmayan, bir "…" düğmesinin arkasındaki menüdedir, eylemlerin verildiği sırayla: ilk verilen en son katlanır.

> What the page's `onAction` reports when the action is pressed. It is the same in every language, and the same action has the same key wherever it is shown.
Eyleme basılınca sayfanın `onAction`'ının bildirdiği. Her dilde aynıdır; aynı eylemin anahtarı nerede gösterilirse gösterilsin aynıdır.

> What the action is called: the button's text, and its name for TalkBack.
Eylemin adı: düğmenin metni ve TalkBack için adı.

> What stands for the action where there is room for its icon alone, and before its label in the menu; null for an action that is only ever written, and in a narrow page is in the menu.
Yalnızca ikonuna yer olan yerde eylemin yerini tutan, menüde etiketinin önünde duran; hep yazıyla gösterilen bir eylem için null, o eylem dar sayfada menüdedir.

> Whether this is what the page is mostly for: a filled button in a wide page. One action of a page is primary at most.
Sayfanın asıl bunun için olup olmadığı: geniş sayfada dolu bir düğme. Bir sayfanın en çok bir eylemi birincildir.

> Whether the action can be pressed now. One that cannot is drawn in the disabled text's colour.
Eyleme şimdi basılıp basılamayacağı. Basılamayan, devre dışı metnin rengiyle çizilir.

> Whether the action deletes or undoes something that cannot be had back: drawn in the danger colour.
Eylemin geri alınamayacak bir şeyi silip silmediği ya da bozup bozmadığı: tehlike rengiyle çizilir.

> The action's automation key, the same in every language, where it is to be another than `key`: the action is `Action_<tagKey>`, inside the tag of a page that has a key, as `PageScaffold_orders.Action_export`.
Eylemin otomasyon anahtarı, her dilde aynı, `key`'den başka olacaksa: eylem `Action_<tagKey>`'dir, anahtarı olan bir sayfanın etiketinin içinde, `PageScaffold_orders.Action_export` gibi.

> Where a `PantrixPageScaffold` writes its title, its subtitle and its actions.
Bir `PantrixPageScaffold`'un başlığını, alt başlığını ve eylemlerini yazdığı yer.

> In the page's top bar, whatever its width.
Sayfanın üst bar'ında, genişliği ne olursa olsun.

> In the top bar while the page is narrower than Expanded, and from Expanded on as a heading at the top of its content, in a large type, with no bar: the way a page of an app's admin reads on a tablet or a wide window.
Sayfa Expanded'dan darken üst bar'da; Expanded'dan itibaren içeriğinin başında büyük yazılmış bir başlık olarak, bar olmadan: bir uygulamanın yönetim sayfasının bir tablette ya da geniş bir pencerede okunduğu gibi.

> As a heading at the top of its content at every width, with no bar of the page's own: a page inside a shell that draws its own bar, of the app's name and its documents' tabs, where a second bar would stand under the first.
Her genişlikte içeriğinin başında bir başlık olarak, sayfanın kendi barı olmadan: uygulamanın adını ve belgelerinin sekmelerini taşıyan kendi barını çizen bir kabuğun içindeki sayfa; orada ikinci bir bar birincinin altında dururdu.

> How wide a `PantrixPageScaffold`'s content is.
Bir `PantrixPageScaffold`'un içeriğinin genişliği.

> At most the content width, from the start: the page style's `maxContentWidth`, or else the theme's, `PantrixTheme.layout.maxContentWidth`. A page that is read, since a line that runs across a whole wide window is not.
Baştan, en çok içerik genişliği: sayfa stilinin `maxContentWidth`'i, yoksa temanınki, `PantrixTheme.layout.maxContentWidth`. Okunan bir sayfa; çünkü geniş bir pencerenin tamamı boyunca uzanan bir satır okunmaz.

> As wide as the page, the default: a page of cards, a table or a dashboard uses all the room there is.
Sayfa kadar geniş, varsayılan: kartların sayfası, bir tablo ya da bir pano olan bütün yeri kullanır.

> At most the content width, as `Content`, but in the middle of the page, its heading with it: a start screen, a form whose column is narrower than the theme's pages, or a page that is read in a wide window, whose one column stands where the eye is. A bar of the page's own stays across the whole page.
`Content` gibi en çok içerik genişliği, ama başlığıyla birlikte sayfanın ortasında: bir başlangıç ekranı, sütunu temanın sayfalarından dar bir form ya da geniş bir pencerede okunan, tek sütunu gözün olduğu yerde duran bir sayfa. Sayfanın kendi barı bütün sayfa boyunca kalır.

> What scrolls in a `PantrixPageScaffold`.
Bir `PantrixPageScaffold`'da kayan.

> The page: its heading, its header and its content scroll together under the bar.
Sayfa: başlığı, üst kısmı ve içeriği bar'ın altında birlikte kayar.

> Nothing of the page's own: the content fills the room under the bar and scrolls itself, a table, a map or a list the page does not hold, and is given the room it is to keep with `PageScaffoldScope.contentPadding`.
Sayfanın kendisinden hiçbir şey: içerik bar'ın altındaki yeri doldurur ve kendisi kayar, bir tablo, bir harita ya da sayfanın tutmadığı bir liste; bırakacağı payı `PageScaffoldScope.contentPadding` ile alır.

> What a `PantrixPageScaffold`'s content is given: a column to lay itself out in, and the room it is to keep.
Bir `PantrixPageScaffold`'un içeriğine verilen: içinde dizileceği bir sütun ve bırakacağı pay.

> The room the content keeps clear itself: zero where the page scrolls, since the page keeps it then. With `PageScroll.None` it is the page's margins at the sides, its room above and below, and the room of a bar along the bottom, which a list scrolls its last rows clear of with its own `contentPadding`.
İçeriğin kendisinin bıraktığı pay: sayfa kayıyorsa sıfır, çünkü payı o zaman sayfa bırakır. `PageScroll.None` ile yanlarda sayfanın kenar boşlukları, üstte ve altta sayfanın payı ve alttaki bir bar'ın payıdır; bir liste son satırlarını kendi `contentPadding`'iyle bunun dışına kaydırır.

> What a `PantrixLazyPageScaffold`'s content is given: the list to add its rows to, and the room the list keeps at its ends.
Bir `PantrixLazyPageScaffold`'un içeriğine verilen: satırlarını ekleyeceği liste ve listenin uçlarında bıraktığı pay.

> The room the list keeps at its ends: the page's margins at the sides, its room above and below, and the room of a bar along the bottom, under which the list scrolls. A list brings a row that takes the focus no further than its own edge, which is behind that bar: each row says what the list keeps with `Modifier.scrollPadding`, and is shown above the bar. A row's own scope cannot read this one's (the scopes of a list are a DSL's): it is read before the rows, `val shown = Modifier.scrollPadding(contentPadding)`, and given to each, `items(orders) { OrderRow(it, shown) }`.
Listenin uçlarında bıraktığı pay: sayfanın yanlardaki kenar boşlukları, üstte ve altta bıraktığı yer, ve listenin altından kaydığı, alttaki bir bar'ın yeri. Bir liste odağı alan satırı kendi kenarından öteye getirmez, ve o kenar o bar'ın arkasındadır: her satır listenin bıraktığını `Modifier.scrollPadding` ile söyler ve bar'ın üstünde gösterilir. Bir satırın kendi kapsamı bu kapsamınkini okuyamaz (bir listenin kapsamları bir DSL'inkidir): satırlardan önce okunur, `val shown = Modifier.scrollPadding(contentPadding)`, ve her birine verilir, `items(orders) { OrderRow(it, shown) }`.

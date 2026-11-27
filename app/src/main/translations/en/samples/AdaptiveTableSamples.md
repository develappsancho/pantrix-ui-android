# samples/AdaptiveTableSamples.kt

> Aynı bileşen, iki ayrı yerde
The same component, in two places

> `OrdersTable` iki kez durur: sayfanın genişliğinde ve 280 dp'lik bir kutuda. Bileşen pencereye değil kendi kutusuna sorar (`box.isNarrow`): 600 dp'den dar yerde liste, 600 dp'den itibaren tablodur. Tarih sütunu 840 dp'den itibaren görünür.
`OrdersTable` stands twice: at the page's width and in a 280 dp box. The component asks its own box rather than the window (`box.isNarrow`): it is a list in a room narrower than 600 dp and a table from 600 dp on. The date column appears from 840 dp on.

> Telefonda ikisi de listedir. Telefonu çevirince ya da pencereyi genişletince üstteki, kendisine 600 dp kaldığında tabloya döner; alttaki liste kalır. Karttaki pencere seçicisi aynı şeyi pencereye dokunmadan gösterir: "Dar"da ikisi de listedir, "Geniş"te üstteki tablo, alttaki listedir. "Gerçek"te üstteki, pencere `Medium` okurken de liste olabilir: yan menü ve sayfanın kenarları pencerenin genişliğinden pay alır. Pencereye sorsaydı kalan o dar yere tablo dizerdi.
On a phone both are lists. Turn the phone or widen the window, and the upper one turns into a table once it is left with 600 dp; the lower one stays a list. The card's window selector shows the same without touching the window: in "Narrow" both are lists; in "Wide" the upper one is a table and the lower one a list. In "Real" the upper one may be a list even while the window reads `Medium`: the sidebar and the page's margins take their share of the window's width. Had it asked the window, it would have laid a table out in the narrow room that is left.

> Seçili sipariş bileşenin dışında, iki görünümün üstünde tutulur: içlerinde dursaydı görünüm değişince kaybolurdu. Alttaki listede bir karta bas: aynı sipariş üstteki görünümde de seçilidir.
The selected order is kept outside the component, above the two views: kept inside them, it would be lost when the view changes. Press a card in the lower list: the same order is selected in the upper view too.

> "Sayfanın genişliğinde"
"As wide as the page"

> "Aynı bileşen, 280 dp'lik bir kutuda"
"The same component, in a 280 dp box"

> "Seçili sipariş: ${selectedId?.let { "#$it" } ?: "yok"}"
"Selected order: ${selectedId?.let { "#$it" } ?: "none"}"

> "320 dp"
"320 dp"

> "700 dp"
"700 dp"

> "900 dp"
"900 dp"

> "Pencerenin sınırlarıyla: ${box.widthClass.name}"
"By the window's breakpoints: ${box.widthClass.name}"

> "Medium 200 dp'de başlarsa: ${box.widthClass.name}"
"If Medium begins at 200 dp: ${box.widthClass.name}"

> "Yüksekliği verilmeyen kutu: ${box.heightClass.name}, isShort: "
"A box with no height given: ${box.heightClass.name}, isShort: "

> "evet"
"yes"

> "hayır"
"no"

> "72 dp'lik kutu: ${box.heightClass.name}, isShort: "
"A 72 dp box: ${box.heightClass.name}, isShort: "

> "Pencere: ${window.heightClass.name}, isShort: "
"The window: ${window.heightClass.name}, isShort: "

> "Kutunun sütun arası: ${gutter.value.roundToInt()} dp"
"The box's gutter: ${gutter.value.roundToInt()} dp"

> "Pencerenin sütun arası: ${PantrixTheme.layout.gutter.value.roundToInt()} dp"
"The window's gutter: ${PantrixTheme.layout.gutter.value.roundToInt()} dp"

> "Pencereye sorar: ${responsive(compact = "dar", medium = "geniş")}"
"Asks the window: ${responsive(compact = "narrow", medium = "wide")}"

> "Kutuya sorar: ${responsive(compact = "dar", medium = "geniş")}"
"Asks the box: ${responsive(compact = "narrow", medium = "wide")}"

> "Ortadaki içerik, ${box.widthClass.name} bir kutuda"
"Centred content in a box that reads ${box.widthClass.name}"

> "Kutuyu dolduran içerik, ${box.widthClass.name} bir kutuda"
"Content filling a box that reads ${box.widthClass.name}"

> "Sipariş"
"Order"

> "Müşteri"
"Customer"

> "Tarih"
"Date"

> "Durum"
"Status"

> "Tutar"
"Total"

> "Ayşe Yılmaz"
"Ayşe Yılmaz"

> "Hazırlanıyor"
"Preparing"

> "1.240 TL"
"1.240 TL"

> "Mehmet Demir"
"Mehmet Demir"

> "Kargoda"
"Shipped"

> "380 TL"
"380 TL"

> "Zeynep Kaya"
"Zeynep Kaya"

> "Teslim edildi"
"Delivered"

> "2.915 TL"
"2.915 TL"

> "Can Öztürk"
"Can Öztürk"

> "640 TL"
"640 TL"

> "Elif Şahin"
"Elif Şahin"

> "İptal"
"Cancelled"

> "95 TL"
"95 TL"

> // Bileşenin kendi kutusu, pencere gibi. İçerik kutunun boyutu her değiştiğinde değil, burada okunan genişlik
// The component's own box, as a window. The content is recomposed when the width class read here changes,

> // sınıfı değiştiğinde yeniden kurulur.
// and not each time the box's size does.

> // Orta genişlikte dört sütun; tarih, Expanded'dan itibaren beşinci sütundur.
// Four columns at a medium width; from Expanded on, the date is the fifth column.

> // Seçili kartın zemini dolar: seçim iki görünümde de görünür.
// The selected card's ground is filled: the selection shows in both views.

> // Sütunların satırın genişliğinden aldığı paylar.
// The shares the columns take of the row's width.

> Genişliği seçilen kutu
A box whose width is picked

> Bileşenin üç hâli, pencereye dokunmadan: kutunun genişliği seçilir. 320 dp'de liste, 700 dp'de dört sütunlu tablo, 900 dp'de tarih sütunuyla beş sütun. Kutu ekrandan genişse yana kaydırılır.
The component's three states, without touching the window: the box's width is picked. A list at 320 dp, a table of four columns at 700 dp, five columns with the date column at 900 dp. Where the box is wider than the screen, it scrolls sideways.

> Pencere hiç değişmedi; değişen, bileşene verilen yerdir. Listeyi `box.isNarrow`, tarih sütununu `box.widthClass >= WindowWidthClass.Expanded` seçer. Bir satır seç ve genişliği değiştir: seçim kalır.
The window never changed; what changed is the room the component is given. `box.isNarrow` picks the list, and `box.widthClass >= WindowWidthClass.Expanded` the date column. Pick a row and change the width: the selection stays.

> Kutunun sınırları
The box's breakpoints

> Kutu, temanın penceresi hangi sınırlarla sınıflanıyorsa onlarla sınıflanır: ürün pencereye kendi sınırlarını verdiyse bileşenleri de onlara uyar, bir şey yazmak gerekmez. Bileşenin kendi eşikleri varsa `breakpoints` ile verilir.
The box is classed by the same breakpoints as the theme's window: where a product has given the window breakpoints of its own, its components follow them too, with nothing to write. Where a component has thresholds of its own, they are given with `breakpoints`.

> İki kutu da 240 dp genişliğindedir. İlki pencerenin sınırlarıyla sınıflanır ve `Compact`'tır. İkincisine `Medium`'u 200 dp'de başlayan sınırlar verildi: aynı genişlikte `Medium` okunur ve dar değildir. Pencerenin boyutu ikisini de değiştirmez.
Both boxes are 240 dp wide. The first is classed by the window's breakpoints and is `Compact`. The second is given breakpoints whose `Medium` begins at 200 dp: at the same width it reads `Medium` and is not narrow. The window's size changes neither of them.

> Genişlik kutudan, yükseklik pencereden
Width from the box, height from the window

> Kaydırılan bir sayfanın içinde bir kutunun alabileceği yüksekliğin sonu yoktur: yükseklik sınıfı `Expanded` okunur ve `box.isShort` hiçbir zaman true olmaz. Bu yüzden bileşen genişliği kutusuna, yüksekliği pencereye sorar.
Inside a page that scrolls there is no end to the height a box may take: its height class reads `Expanded` and `box.isShort` is never true. So a component asks its box about the width and the window about the height.

> İlk kutu bu sayfanın içinde, yüksekliği verilmeden durur. İkincisine 72 dp yükseklik verildi: yüksekliği sınırlı bir kutu kendi yüksekliğini söyler ve kısadır. Son satır pencerenin cevabıdır: yatay tutulan bir telefonda ya da 480 dp'den kısa bir pencerede evet yazar. Karttaki pencere seçicisinden "Kısa"yı seç: son satır değişir, iki kutunun cevabı değişmez.
The first box stands in this page with no height given. The second is given a height of 72 dp: a box whose height is bounded tells its own height, and is short. The last line is the window's answer: it says yes on a phone on its side or in a window shorter than 480 dp. Pick "Short" in the card's window selector: the last line changes, and the answers of the two boxes do not.

> Kutunun ölçüleri
The box's measures

> `PantrixTheme.layout` ölçüleri pencerenin sınıfına göre verir. Kendi kutusuna bakan bir bileşen `PantrixTheme.layout(box)` diye sorar ve kutunun sınıfının ölçülerini alır: kutunun yeri pencereninki değildir.
`PantrixTheme.layout` gives the measures by the window's class. A component that looks at its own box asks `PantrixTheme.layout(box)` and takes the measures of the box's class: the box's room is not the window's.

> Kutu 240 dp genişliğindedir, içindeki iki dikdörtgenin arası onun sütun arasıdır. Altındaki satırlar ikisini yan yana yazar: 840 dp'den itibaren pencerenin sütun arası büyür, kutununki aynı kalır. Ondan dar bir pencerede ikisi eşittir. Karttaki pencere seçicisinden "Dar" ve "Geniş"i dene: yalnızca pencereninki değişir.
The box is 240 dp wide, and the gap between the two rectangles inside it is its gutter. The lines under them put the two gutters side by side: from 840 dp on the window's gutter grows and the box's stays the same. In a window narrower than that the two are equal. Try "Narrow" and "Wide" in the card's window selector: only the window's changes.

> Kutuyu içindekilere pencere olarak vermek
Handing the box to its content as a window

> Kutunun içinde `PantrixTheme.window` ve `responsive(...)` yine pencereye sorar. İçteki her şey kutuya sorsun isteniyorsa, içeriği kendi başına bir ekran olan bir panelde olduğu gibi, kutu içeriğe pencere olarak verilir: `CompositionLocalProvider(LocalPantrixWindow provides box)`.
Inside the box `PantrixTheme.window` and `responsive(...)` still ask the window. Where everything inside is to ask the box instead, as in a pane whose content is a screen of its own, the box is given to the content as its window: `CompositionLocalProvider(LocalPantrixWindow provides box)`.

> Kutu 240 dp genişliğindedir. İlk satır `responsive`'i olduğu gibi çağırır: cevabı pencereninkidir. İkincisi kutu verildikten sonra çağırır: cevabı kutununkidir, dar. Dar bir pencerede iki satır aynı şeyi yazar; farkı görmek için karttaki pencere seçicisinden "Geniş"i seç ya da telefonu çevir.
The box is 240 dp wide. The first line calls `responsive` as it is: its answer is the window's. The second calls it after the box has been given: its answer is the box's, which is narrow. In a narrow window the two lines say the same; to see the difference, pick "Wide" in the card's window selector or turn the phone.

> İçeriğin kutudaki yeri
The content's place in the box

> `contentAlignment` kutudan küçük içeriği kutunun içinde yerleştirir: ilk kutuda yazı ortadadır. `propagateMinConstraints` kutunun en küçük boyutunu içeriğe de verir: ikinci kutunun yüksekliği 72 dp'dir ve içindeki yüzey, kendisine bir boyut verilmediği hâlde, kutuyu doldurur.
`contentAlignment` places content that is smaller than the box inside the box: in the first box the text is in the centre. `propagateMinConstraints` gives the content the box's least size too: the second box is 72 dp tall, and the surface inside it fills the box although it is given no size of its own.

> Örnek vaka: bir sipariş tablosu. Yer genişken sütunlu düz bir tablo, dar yerde kartlardan bir liste.
Case study: a table of orders. A plain table with columns where the room is wide, a list of cards where it is narrow.

> Bu bir ekran değil bileşendir, o yüzden pencereye değil kendisine verilen yere bakar. Aynı tablo geniş bir pencerede dar bir panelin içine konabilir; pencereye sorsaydı orada da tablo çizer ve sığmazdı. Bileşen kendi yerini `BoxWithPantrixWindow` ile öğrenir: kutu, içeriğine verilen yeri bir pencere gibi söyler ve bir ekranın pencereye sorduğu her şeyi kutu için cevaplar.
This is a component and not a screen, so it looks at the room it is given and not at the window. The same table may be put inside a narrow pane of a wide window; had it asked the window, it would draw a table there too and would not fit. The component learns its own room from `BoxWithPantrixWindow`: the box tells its content the room it is given, as a window is told, and answers for the box everything a screen asks the window.

> **Kendi yeri.** `BoxWithPantrixWindow(modifier) { box -> ... }` içeriğine alabileceği en fazla yeri söyler: altında `BoxWithConstraints` vardır, söylediği onun `maxWidth` ve `maxHeight`'ıdır.
**Its own room.** `BoxWithPantrixWindow(modifier) { box -> ... }` tells its content the most room it may take: it is `BoxWithConstraints` underneath, and what it tells is that box's `maxWidth` and `maxHeight`.

> **Aynı yardımcılar.** `box` bir `PantrixWindow`'dur: `box.isNarrow`, `box.byWidth(...)`, `box.widthClass >= WindowWidthClass.Expanded`. Ekran pencereye ne soruyorsa bileşen kutusuna onu sorar.
**The same helpers.** `box` is a `PantrixWindow`: `box.isNarrow`, `box.byWidth(...)`, `box.widthClass >= WindowWidthClass.Expanded`. Whatever a screen asks the window, a component asks its box.

> **Pencerenin sınırları.** Kutu, temanın penceresi hangi sınırlarla sınıflanıyorsa onlarla sınıflanır; bileşenin kendi eşikleri `breakpoints` ile verilir.
**The window's breakpoints.** The box is classed by the same breakpoints as the theme's window; a component's own thresholds are given with `breakpoints`.

> **Gereksiz yere kurulmaz.** Kutunun bir sınıfını okuyan içerik o sınıf değişince yeniden kurulur, `BoxWithConstraints`'in içeriği gibi her boyutta değil. `size` okuyan her değişimi izler.
**No needless recomposition.** Content that reads a class of the box is recomposed when that class changes, and not at every size as the content of `BoxWithConstraints` is. A reader of `size` follows every change.

> **Yükseklik pencereden.** Kaydırılan bir sayfada kutunun alabileceği yüksekliğin sonu yoktur: yükseklik sınıfı `Expanded` okunur ve kutu hiçbir zaman kısa değildir. Genişlik kutuya, yükseklik pencereye sorulur.
**Height from the window.** In a page that scrolls there is no end to the height the box may take: its height class reads `Expanded` and the box is never short. Ask the box about the width and the window about the height.

> **Kutu düzdür.** Kat yeri pencerenindir: duruş pencereye sorulur. Kutuyu nerede kestiğini `rememberFoldsInNode()` söyler; "İki panel" sayfası onu anlatır.
**The box is flat.** A fold is the window's: ask the window about the posture. Where it crosses the box, `rememberFoldsInNode()` says; the "Two panes" page tells of it.

> **Kutunun ölçüleri.** `PantrixTheme.layout(box)` kenar boşluğunu ve sütun arasını pencerenin değil kutunun sınıfına göre verir.
**The box's measures.** `PantrixTheme.layout(box)` gives the margin and the gutter by the box's class and not the window's.

> **İçindekilere pencere olarak.** Kutunun içinde `PantrixTheme.window` ve `responsive` yine pencereye sorar; her şey kutuya sorsun istenirse kutu `LocalPantrixWindow` ile içeriğe verilir.
**As a window for its content.** Inside the box `PantrixTheme.window` and `responsive` still ask the window; where everything is to ask the box, the box is given to the content with `LocalPantrixWindow`.

> **İçeriğin yeri.** `contentAlignment` kutudan küçük içeriği yerleştirir; `propagateMinConstraints` içeriği en az kutunun en küçük boyutu kadar yapar.
**The content's place.** `contentAlignment` places content that is smaller than the box; `propagateMinConstraints` makes the content at least as large as the least size of the box.

> **Ölçülürken kurulur.** `BoxWithConstraints` gibi içeriğini ölçülürken kurar: `IntrinsicSize` ile boyutlanan bir satırın ya da sütunun içine konmaz.
**Composed while it is measured.** Like `BoxWithConstraints`, it composes its content while it is measured: it does not go in a row or a column that is sized by `IntrinsicSize`.

# components/chart/treemap/Treemap.kt

> A box cut into tiles, each as large as its value is of the whole, in groups with their names over them, with a tooltip for the tile pointed at and every tile reachable by keys and by a screen reader.
Karolara bölünmüş bir kutu, her karo değerinin bütündeki payı kadar büyük, üstlerinde adları yazan gruplarda: gösterilen karo için bir tooltip; her karoya tuşlarla ve ekran okuyucuyla ulaşılır.

> tree map, nested rectangles, hierarchy chart, space usage, proportions
ağaç haritası, iç içe dikdörtgenler, hiyerarşi grafiği, yer kullanımı, oranlar

> A treemap: a box cut into tiles, each as large as its value is of the whole. It suits a whole of many parts, where a pie would have too many slices to read: the folders of a disk, a budget by its lines, a market by its companies. What is large is seen at once, and the small parts still have their place.
Bir ağaç haritası: karolara bölünmüş bir kutu, her karo değerinin bütüne oranı kadar büyük. Çok parçalı bir bütüne yakışır; bir pastanın okunamayacak kadar çok dilimi olacağı yerde: bir diskin klasörleri, kalemleriyle bir bütçe, şirketleriyle bir pazar. Büyük olan hemen görülür, küçük parçaların da yeri vardır.

> The chart is given its `items`. Each of them is a tile, or a group whose own items are its tiles: a group's tiles lie together in a block, in the group's colour, with the group's name over them where the block has room for it. The blocks are set out the largest first from where lines start, and in each block its tiles the largest first, every tile as near a square as the cutting lets it be. An item that counts for nothing has no tile.
Grafiğe `items` verilir. Her biri bir karodur ya da kendi öğeleri karoları olan bir gruptur: bir grubun karoları bir blokta, grubun renginde, blokta yeri varsa grubun adı üstlerinde olarak birlikte durur. Bloklar, satırların başladığı yerden en büyüğü başta olmak üzere dizilir, her blokta karolar da öyle; her karo, kesimin elverdiği kadar kareye yakındır. Hiçbir şey saymayan öğenin karosu yoktur.

> A tile has its name and its value written in it where it has room for them, in the one of black and white that reads better on its colour; a tile too small for its name has neither, and the `tooltip` and a screen reader still have both.
Bir karoya, yeri varsa, adı ve değeri yazılır, renginin üstünde daha iyi okunan siyah ya da beyazla; adına yer olmayan karoya ikisi de yazılmaz, `tooltip` ve ekran okuyucu ise ikisini de söyler.

> **Shaded by value.** Given a `scale`, every tile is drawn in the shade of its value along it, as a heatmap's cells are, whatever colour its item or its group names: the larger a tile, the further along the scale, so that two tiles of nearly one size, or of two blocks far apart, are still told apart at a glance. The blocks still lie together under their groups' names, a tile keeps its group's texture, and the `legend` shows the scale with its least and its most.
**Değere göre ton.** Bir `scale` verilirse her karo, heatmap'in hücreleri gibi, değerinin ölçekteki tonunda çizilir; öğesinin ya da grubunun söylediği renk ne olursa olsun: karo ne kadar büyükse ölçekte o kadar ileride durur, böylece neredeyse aynı büyüklükteki iki karo, ya da birbirinden uzak iki bloğun karoları da bir bakışta ayırt edilir. Bloklar yine gruplarının adlarının altında birlikte durur, karo grubunun desenini korur ve `legend` ölçeği en küçüğü ve en büyüğüyle gösterir.

> **Pointing at a tile.** A pointer over a tile points at it; a finger does by a tap, and a tap on the tile it points at lets go of it. With the keyboard the chart is one stop for Tab: an arrow goes to the nearest tile the way it points, Home and End to the largest tile and the last, and Escape lets go. The tile is ringed, the tooltip shown for it, and it is told to `state`, as a selection whose `x` is the item's key. A press, Enter or Space on it calls `onSelect`.
**Bir karoyu göstermek.** Bir karonun üstündeki imleç onu gösterir; parmak bir dokunuşla gösterir, gösterdiği karoya bir dokunuş da onu bırakır. Klavyeyle grafik Tab için tek bir duraktır: bir ok, gösterdiği yöndeki en yakın karoya gider; Home ve End en büyük ve son karoya, Escape bırakır. Karo çerçevelenir, tooltip onun için gösterilir ve `state`'e, `x`'i öğenin anahtarı olan bir seçim olarak söylenir. Üstünde bir basış, Enter ya da Space `onSelect`'i çağırır.

> **To a screen reader** the chart is its `description`, then each tile with its group, its name, its value and its share of the whole, the largest block first. A chart of more than two hundred tiles is told by its description alone. What the keys go to is said as they go to it.
**Ekran okuyucu için** grafik `description`'ıdır, sonra en büyük bloktan başlayarak grubu, adı, değeri ve bütündeki payıyla her karo. İki yüzden çok karosu olan bir grafik yalnızca açıklamasıyla anlatılır. Tuşların gittiği yer, gidildikçe söylenir.

> **Its size.** The chart is as wide as it is given room, and as tall as its modifier says or, given no height, as the chart's style says.
**Boyutu.** Grafik kendisine verilen yer kadar geniştir; modifier'ının söylediği kadar, yükseklik verilmezse grafiğin stilinin söylediği kadar yüksektir.

> In a language read from the right the largest tile lies at the right.
Sağdan okunan bir dilde en büyük karo sağda durur.

> the tiles and the groups of tiles. Their keys tell the tiles apart, and two tiles with one key are refused.
karolar ve karo grupları. Anahtarları karoları birbirinden ayırır; aynı anahtarlı iki karo reddedilir.

> the chart's modifier. A height here is the chart's.
grafiğin modifier'ı. Buradaki bir yükseklik grafiğindir.

> what shades the tiles by their values, as a heatmap's scale does its cells: where it names no ends, they are the least and the most of the tiles' values. `null`, each tile has its own colour or its group's.
karoları değerlerine göre tonlayan şey, heatmap'in ölçeğinin hücrelerini tonladığı gibi: uç vermezse uçları karoların değerlerinin en küçüğü ve en büyüğüdür. `null` ise her karo kendi rengindedir ya da grubunun.

> what is written in the tiles: each tile's name, and under it its value, written as `format` says or short where it says nothing. `null` writes nothing in them.
karolara yazılan: her karonun adı ve altında, `format`'ın söylediği gibi ya da bir şey söylemiyorsa kısa yazılan değeri. `null` karolara hiçbir şey yazmaz.

> where the scale of shades stands, where the treemap has a `scale`: without one there is nothing for it to show. `null` shows none.
ton ölçeğinin durduğu yer, treemap'in bir `scale`'i olduğunda: olmadan gösterecek bir şey yoktur. `null` hiç göstermez.

> what is shown for the tile that is pointed at: its group as the heading, where it lies in one, and under it its name and its value with its share of the whole. A tile has no place to share and no line through it: `shared` and `crosshair` are not read. `null` shows none.
gösterilen karo için gösterilen: bir grupta duruyorsa başlık olarak grubu, altında da adı ve bütündeki payıyla değeri. Bir karonun paylaşacağı bir yeri ve içinden geçen bir çizgisi yoktur: `shared` ve `crosshair` okunmaz. `null` hiç göstermez.

> what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such button. The scale of shades stands under the tiles in the file.
grafiği uygulamanın dışına PNG, SVG ya da PDF olarak çıkarmayı sağlayan şey: grafiğin üstündeki bir düğme onun o anki hâlinin dosyasını üretip verir (bkz. `ChartExport`). `null`, grafikte böyle bir düğme yoktur. Renklerin ölçeği dosyada karoların altında durur.

> what the chart shows while it has no value to draw, in the place of the theme's words for it ("No data"), which a screen reader is then not told either. `null` writes the words.
grafiğin çizecek değeri yokken gösterdiği şey: temanın bunun için yazdığı sözün ("Veri yok") yerine; o zaman ekran okuyucuya da o söz söylenmez. `null` sözü yazar.

> what the reader points at: the chart's own where none is given.
okuyucunun gösterdiği yer: verilmezse grafiğin kendisininki.

> what the chart shows, in a few words, for a screen reader: the first thing it says of the chart. Left out, the chart is announced by the names of the items it was given.
grafiğin ne gösterdiği, birkaç sözcükle, ekran okuyucu için: grafik hakkında söylediği ilk şey. Verilmezse grafik kendisine verilen öğelerin adlarıyla duyurulur.

> called with the tile that is pressed: its key is its `series` and its `x`, its name its `name` and its `label`, and its `text` its value with its share of the whole after it.
basılan karoyla çağrılır: anahtarı `series`'i ve `x`'idir, adı `name`'i ve `label`'ı, `text`'i de ardında bütündeki payıyla değeridir.

> this chart's own geometry: the fields set here, with the theme's for the rest. Two tiles are a `sliceGap` apart, and their corners as round as `barRadius` says.
bu grafiğin kendi geometrisi: burada verilen alanlar, gerisi için temanınkiler. İki karonun arası `sliceGap` kadardır, köşeleri de `barRadius`'un söylediği kadar yuvarlaktır.

> this chart's own colours, where they are not the theme's.
bu grafiğin kendi renkleri, temanınkiler olmadıkları yerde.

> the chart's automation key: the chart is `Treemap_<tagKey>`, its tiles together `Treemap_<tagKey>.Plot`, a tile `Treemap_<tagKey>.Tile_<number>`, counted from one as the tiles are laid out, the scale `Treemap_<tagKey>.Legend` and the tooltip `Treemap_<tagKey>.Tooltip`. A press on a tile is reported as a `Treemap` `select` event with the item's key. Nothing of the values is reported.
grafiğin otomasyon anahtarı: grafik `Treemap_<tagKey>`, karolarının tamamı `Treemap_<tagKey>.Plot`, bir karo, karoların dizildiği sırayla birden sayılarak, `Treemap_<tagKey>.Tile_<number>`, ölçek `Treemap_<tagKey>.Legend` ve tooltip `Treemap_<tagKey>.Tooltip` olur. Bir karoya basış, öğenin anahtarıyla bir `Treemap` `select` olayı olarak bildirilir. Değerlerden hiçbir şey bildirilmez.

> One item of a `PantrixTreemap`: a tile with a value, or a group of tiles.
Bir `PantrixTreemap`'in bir öğesi: değeri olan bir karo ya da bir karo grubu.

> An item with no `children` is a tile, as large as its `value` is of all the values. An item with children is a group: its tiles are its children, they lie together under its name, and what it counts for is what they count for together; a value given to a group is not read. A child that has children of its own is one tile, which counts for all of them.
`children`'ı olmayan öğe bir karodur; `value`'su bütün değerlerin ne kadarıysa o kadar büyüktür. Çocukları olan öğe bir gruptur: karoları çocuklarıdır, adının altında birlikte dururlar ve saydığı, onların birlikte saydığıdır; bir gruba verilen değer okunmaz. Kendi çocukları olan bir çocuk tek bir karodur ve hepsinin toplamını sayar.

> Two items are the same item where everything they were built from is the same.
Kuruldukları her şey aynı olan iki öğe aynı öğedir.

> What tells the item from the others, and stays the same while its value changes: what a selection names and what an event reports. Written as a test tag's key is, in small letters and digits.
Öğeyi ötekilerden ayıran ve değeri değişirken aynı kalan şey: bir seçimin adını verdiği ve bir olayın bildirdiği anahtar. Bir test etiketinin anahtarı gibi, küçük harflerle ve rakamlarla yazılır.

> What it is called: in its tile, over its group, in the tooltip and to a screen reader.
Adı: karosunda, grubunun üstünde, tooltip'te ve ekran okuyucuda.

> How much it counts for. An item whose value is no number, or is not over nought, has no tile.
Ne kadar saydığı. Değeri sayı olmayan ya da sıfırın üstünde olmayan öğenin karosu yoktur.

> The colour it is drawn in. Left out, a tile has its group's colour, and an item the treemap was given the theme's chart colour for its place among them: the first of them for the first.
Çizildiği renk. Verilmezse bir karo grubunun rengini alır; ağaç haritasına verilen bir öğe de, verilenler arasındaki yerine düşen tema grafik rengini: ilki için ilkini.

> The tiles of a group.
Bir grubun karoları.

> The texture it is drawn with besides its colour. Left out, a tile has its group's, and an item the treemap was given none, or where the chart's patterns are on (`ChartStyle.patterns`), its turn by its place among them: none for the first.
Renginin yanında çizildiği desen. Verilmezse bir karo grubununkini alır; treemap'e verilen bir öğenin deseni yoktur, grafiğin desenleri açıksa (`ChartStyle.patterns`) aralarındaki yerine göre sırasındaki desen alır: ilkinin hiçbiri.

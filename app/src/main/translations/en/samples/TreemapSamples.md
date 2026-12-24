# samples/TreemapSamples.kt

> Diski dolduranlar
What fills a disk

> Bir diski dolduranlar, gigabayt olarak. Her klasör bir karo: en büyüğü en başta.
What fills a disk, in gigabytes. Each folder is a tile: the largest comes first.

> Bir karoya dokun ya da imleci üstüne getir: tooltip klasörün boyutunu ve diskteki payını yazar.
Touch a tile or move the pointer over it: the tooltip writes the folder's size and its share of the disk.

> "Diski dolduran klasörler"
"The folders that fill the disk"

> "Bölümlere göre bütçe"
"Budget by department"

> "${it.toInt()} GB"
"${it.toInt()} GB"

> "disk"
"disk"

> "Fotoğraflar"
"Photos"

> "Videolar"
"Videos"

> "Uygulamalar"
"Apps"

> "Müzik"
"Music"

> "Belgeler"
"Documents"

> "Posta"
"Mail"

> "Öteki"
"Other"

> "Ürün"
"Product"

> "Mühendislik"
"Engineering"

> "Tasarım"
"Design"

> "Araştırma"
"Research"

> "Büyüme"
"Growth"

> "Reklam"
"Ads"

> "Etkinlik"
"Events"

> "İçerik"
"Content"

> "İşletme"
"Operations"

> "Destek"
"Support"

> "Ofis"
"Office"

> "Hukuk"
"Legal"

> Gruplar
Groups

> Bir bütçe, bölümlere ve bölümlerin kalemlerine göre. Her bölüm bir grup: kalemleri bir blokta, bölümün renginde ve bölümün adı üstlerinde durur.
A budget, by department and by the lines of each department. Each department is a group: its lines lie in one block, in the department's colour, with the department's name over them.

> Değere göre ton
Shaded by value

> Aynı bütçe, karoları değerlerine göre tonlanmış (`scale`): ölçek temanın birincil renginin kabından birincil rengine gider, büyük kalem daha koyu. Ölçek çubuğu grafiğin altında; grupların rengi bu durumda okunmaz.
The same budget, its tiles shaded by their values (`scale`): the scale goes from the theme's primary container colour to its primary colour, a large line darker. The scale bar is under the chart; the groups' colours are not read then.

> Bir karoya basmak
Pressing a tile

> `onSelect`, basılan karoyu verir: bir karoya bas ya da takılı bir klavyeyle bir karoya gidip Enter'a bas, kartın altındaki satır basılanı yazar. Değerler kendi biçimiyle yazılıyor: karolarda `ChartDataLabels(format)`, tooltip'te `ChartTooltip(format)`.
`onSelect` gives the tile that is pressed: press a tile, or go to one with a keyboard plugged in and press Enter, and the line under the card writes what was pressed. The values are written in a way of their own: in the tiles by `ChartDataLabels(format)`, in the tooltip by `ChartTooltip(format)`.

> Dışa aktarma
Export

> `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet" onu Android'in yeni belge penceresiyle kaydettirir.
`export = ChartExport(...)` puts an export button over the chart: press it and choose the kind (PNG, SVG or PDF). The chart makes the file and hands it to `onExport`; below, its name and size show, and a PNG's picture, and "Save the file" has it saved through Android's window for a new document.

> Dosyada karolar ve adları durur; gösterilen karonun tooltip'i dosyada yoktur.
The file has the tiles and their names; the tooltip of the tile that is pointed at is not in it.

> Karolara bölünmüş bir kutu: her karo, değerinin bütüne oranı kadar büyük. Çok parçalı bir bütüne yakışır; pastanın okunamayacak kadar çok dilimi olacağı yerde: bir diskin klasörleri, kalemleriyle bir bütçe, şirketleriyle bir pazar. Büyük olan hemen görülür, küçük parçaların da yeri vardır.
A box cut into tiles: each tile as large as its value is of the whole. It suits a whole of many parts, where a pie would have too many slices to read: the folders of a disk, a budget by its lines, a market by its companies. What is large is seen at once, and the small parts have their place too.

> Grafiğe öğeleri verilir. Her `TreemapItem` bir karodur ya da kendi öğeleri karoları olan bir gruptur (`children`). Bir grubun karoları bir blokta, grubun renginde, yer varsa grubun adı üstlerinde olarak birlikte durur. Bloklar en büyüğünden başlayarak dizilir, her blokta karolar da öyle.
The chart is given its items. Each `TreemapItem` is a tile, or a group whose own items are its tiles (`children`). A group's tiles lie together in a block, in the group's colour, with the group's name over them where there is room. The blocks are set out from the largest on, and so are the tiles in each block.

> **Karodaki yazı.** `labels` ile her karoya adı ve altına değeri yazılır, renginin üstünde daha iyi okunan siyah ya da beyazla. Adına yer olmayan karoya ikisi de yazılmaz; tooltip ve ekran okuyucu ikisini de söyler.
**What is written in a tile.** With `labels` each tile has its name written in it and under it its value, in the one of black and white that reads better on its colour. A tile with no room for its name has neither; the tooltip and a screen reader say both.

> **Gruplar.** `children` veren öğe gruptur: değeri karolarının toplamıdır, kendisine verilen değer okunmaz.
**Groups.** An item that gives `children` is a group: its value is the sum of its tiles, and a value given to it is not read.

> **Renk.** Verilen her öğe temanın grafik renklerinden sırasına düşeni alır; bir grubun karoları grubun rengindedir. `color` ile bir öğeye ya da bir karoya kendi rengi verilir.
**Colour.** Each item given takes the one of the theme's chart colours that falls to its place; a group's tiles are in the group's colour. `color` gives an item or a tile a colour of its own.

> **Değere göre ton.** `scale` verilirse her karo, heatmap'in hücreleri gibi değerinin ölçekteki tonunda çizilir (`ChartColorScale`): büyük karo ölçeğin ucuna daha yakındır. Öğenin ve grubun rengi o zaman okunmaz; bloklar ve grupların adları kalır. Ölçek çubuğu `legend`'ın söylediği yerde durur.
**Shaded by value.** Given a `scale`, every tile is drawn in its value's shade on the scale, as a heatmap's cells are (`ChartColorScale`): a large tile lies nearer the scale's end. The item's and the group's colours are not read then; the blocks and the groups' names stay. The scale bar stands where `legend` says.

> **Gösterilen karo.** Dokunulan ya da imlecin altındaki karo çerçevelenir ve tooltip grubunu, adını, değerini ve bütündeki payını yazar.
**The tile pointed at.** The tile that is touched, or the one under the pointer, is ringed, and the tooltip writes its group, its name, its value and its share of the whole.

> **Klavye.** Grafik, Tab için tek duraktır: bir ok, gösterdiği yöndeki en yakın karoya gider; Home ve End en büyük ve son karoya gider, Escape bırakır, Enter ve boşluk gösterilen karoya basar.
**Keyboard.** The chart is one stop for Tab: an arrow goes to the nearest tile the way it points; Home and End go to the largest tile and the last, Escape lets go, Enter and Space press the tile that is pointed at.

> **Durum ve basmak.** Gösterilen karo `ChartState`'te, `x`'i öğenin anahtarı olan bir seçim olarak durur. `onSelect` basılan karoyu verir.
**State and pressing.** The tile that is pointed at is kept in `ChartState`, as a selection whose `x` is the item's key. `onSelect` gives the tile that is pressed.

> **Ekran okuyucu.** Grafik `description`'ını, ardından en büyük bloktan başlayarak her karoyu grubu, adı, değeri ve payıyla söyler. İki yüzden çok karosu olan grafik yalnızca açıklamasıyla anlatılır.
**Screen reader.** The chart says its `description`, then each tile from the largest block on, with its group, its name, its value and its share. A chart of more than two hundred tiles is told by its description alone.

> **Yön.** Sağdan sola okunan dilde en büyük karo sağda durur.
**Direction.** In a language read from right to left the largest tile lies at the right.

> **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
**Export.** `export` puts a button over the chart: the chart is made, as it is on the screen and without the part that is pointed at or its tooltip, into a PNG, an SVG or a PDF file and handed to the app.

> **Otomasyon.** `Treemap_<tagKey>`; karolar `.Plot`, bir karo `.Tile_<sıra>`, ölçek `.Legend`, tooltip `.Tooltip`.
**Automation.** `Treemap_<tagKey>`; the tiles `.Plot`, a tile `.Tile_<number>`, the scale `.Legend`, the tooltip `.Tooltip`.

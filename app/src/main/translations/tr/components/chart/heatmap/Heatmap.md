# components/chart/heatmap/Heatmap.kt

> A grid of cells shaded by their values, with the names of its columns and rows, a scale of shades, a tooltip for the cell pointed at, and every cell reachable by keys and by a screen reader.
Değerleriyle gölgelenen hücrelerden bir ızgara: sütunlarının ve satırlarının adları, bir gölge ölçeği, gösterilen hücre için bir tooltip; her hücreye tuşlarla ve ekran okuyucuyla ulaşılır.

> heat map, matrix, correlation matrix, grid chart, density
ısı haritası, matris, korelasyon matrisi, ızgara grafik, yoğunluk

> A heatmap: a grid of cells, each in a shade that says how much its value is. It suits what has two names and a number: the hours of the days of a week, the months of several years, one list set against another. What is much and what is little is seen at a glance, where a table of the same numbers would have to be read.
Bir ısı haritası: hücrelerden bir ızgara, her hücre değerinin ne kadar olduğunu söyleyen bir tonda. İki adı ve bir sayısı olan şeye yakışır: haftanın günlerinin saatleri, birkaç yılın ayları, bir listenin ötekiyle karşılaştırılması. Neyin çok, neyin az olduğu bir bakışta görülür; aynı sayıların tablosunu ise okumak gerekir.

> The chart is given its `data` and three ways to read a datum: the column it stands in (`x`), its row (`y`) and its `value`. The columns and the rows are those the data name, each once, in the order it is first named. A datum whose value is no number fills no cell, and a cell that no datum fills is drawn faint; of two that name the same cell, the later is the cell's.
Grafiğe `data` ve bir veriyi okumanın üç yolu verilir: durduğu kolon (`x`), satırı (`y`) ve `value`'su. Kolonlar ve satırlar verinin adlandırdıklarıdır, her biri bir kez, ilk adlandırıldığı sırayla. Değeri sayı olmayan veri hücre doldurmaz ve hiçbir verinin doldurmadığı hücre soluk çizilir; aynı hücreyi adlandıran iki veriden sonraki hücrenindir.

> Around the cells stand the parts a chart has, each given by what describes it and taken away by `null`: the names of the columns and of the rows, the `legend`, which here is the scale of shades with its least and its most, and the `tooltip`, which shows the value of the cell that is pointed at.
Hücrelerin çevresinde bir grafiğin parçaları durur; her biri onu tarif eden değerle verilir ve `null` ile kaldırılır: kolonların ve satırların adları, burada en küçüğü ve en büyüğüyle ton ölçeği olan `legend` ve gösterilen hücrenin değerini gösteren `tooltip`.

> **Pointing at a cell.** A pointer over a cell points at it; a finger does by a tap, and a tap on the cell it points at lets go of it. With the keyboard the chart is one stop for Tab: the arrows go from cell to cell, past the cells that nothing fills, Home and End to the first cell and the last, and Escape lets go. The cell is ringed, the tooltip shown for it, and it is told to `state`, as a selection whose `x` is the datum's place among `data`, counted from nought. A press, Enter or Space on it calls `onSelect`.
**Bir hücreyi göstermek.** Bir hücrenin üstündeki imleç onu gösterir; parmak bir dokunuşla gösterir, gösterdiği hücreye bir dokunuş da onu bırakır. Klavyeyle grafik Tab için tek bir duraktır: oklar hücreden hücreye gider, hiçbir şeyin doldurmadığı hücreleri atlar; Home ve End ilk ve son hücreye, Escape bırakır. Hücre çerçevelenir, tooltip onun için gösterilir ve `state`'e, `x`'i verinin `data` içindeki sıfırdan sayılan yeri olan bir seçim olarak söylenir. Üstünde bir basış, Enter ya da Space `onSelect`'i çağırır.

> **To a screen reader** the chart is its `description`, then each cell with its column, its row and its value, row after row. A chart of more than two hundred cells is told by its description alone.
**Ekran okuyucu için** grafik `description`'ıdır, sonra satır satır, kolonu, satırı ve değeriyle her hücre. İki yüzden çok hücresi olan bir grafik yalnızca açıklamasıyla anlatılır.

> **Its size.** The chart is as wide as it is given room. A height on its modifier is the whole chart's, the scale's with it; given none, the cells are as tall as the chart's style says and a scale above or under them adds its own. Every column is as wide as the next and every row as tall. A name that has no room to be written is left out by a rule, every second, every third.
**Boyutu.** Grafik kendisine verilen yer kadar geniştir. Modifier'ındaki bir yükseklik grafiğin tamamınındır, ölçeğinki de içinde; verilmezse hücreler grafiğin stilinin söylediği kadar yüksektir ve üstlerindeki ya da altlarındaki bir ölçek kendi yüksekliğini ekler. Her kolon bir sonraki kadar geniş, her satır bir sonraki kadar yüksektir. Yazılacak yeri olmayan ad bir kuralla atlanır, her ikincisi, her üçüncüsü.

> In a language read from the right the columns run from the right, and the rows' names are written at the right.
Sağdan okunan bir dilde kolonlar sağdan başlar ve satırların adları sağda yazılır.

> the data, a datum for each cell that has a value.
veri, değeri olan her hücre için bir veri.

> the column a datum stands in: a name, an hour, anything that is equal to itself.
bir verinin durduğu kolon: bir ad, bir saat, kendine eşit olan herhangi bir şey.

> its row, in the same way.
satırı, aynı biçimde.

> its value, or null where it has none.
değeri, yoksa null.

> the chart's modifier. A height here is the chart's, the scale's with it.
grafiğin modifier'ı. Buradaki bir yükseklik grafiğindir, ölçeğinki de içinde.

> the columns: whether their names are written under the cells (`labels`) and how a name is written (`label`). Nothing else of it is read. `null` writes none.
kolonlar: adlarının hücrelerin altına yazılıp yazılmadığı (`labels`) ve bir adın nasıl yazıldığı (`label`). Başka hiçbir şeyi okunmaz. `null` hiç yazmaz.

> the rows: whether their names are written beside the cells, and how. `null` writes none.
satırlar: adlarının hücrelerin yanına yazılıp yazılmadığı ve nasıl yazıldığı. `null` hiç yazmaz.

> how a value becomes a shade.
bir değerin nasıl bir tona dönüştüğü.

> the values written in the cells, each in the one of black and white that reads better on its shade, where the cell has room for it. `null` writes none.
hücrelere yazılan değerler; her biri, hücrede yeri varsa, tonunun üstünde daha iyi okunan siyah ya da beyazla. `null` hiç yazmaz.

> where the scale of shades stands. `null` shows none. A scale has nothing to take out of the chart: only where it stands is read.
ton ölçeğinin durduğu yer. `null` hiç göstermez. Bir ölçeğin grafikten çıkaracağı bir şey yoktur: yalnızca durduğu yer okunur.

> what is shown for the cell that is pointed at: its column as the heading, and under it its row and its value, written as `format` says. A cell has no place to share and no line through it: `shared` and `crosshair` are not read. `null` shows none.
gösterilen hücre için gösterilen: başlık olarak kolonu, altında da satırı ve `format`'ın söylediği gibi yazılan değeri. Bir hücrenin paylaşacağı bir yeri ve içinden geçen bir çizgisi yoktur: `shared` ve `crosshair` okunmaz. `null` hiç göstermez.

> what the chart shows while it has no value to draw, in the place of the theme's words for it ("No data"), which a screen reader is then not told either. `null` writes the words.
grafiğin çizecek değeri yokken gösterdiği şey: temanın bunun için yazdığı sözün ("Veri yok") yerine; o zaman ekran okuyucuya da o söz söylenmez. `null` sözü yazar.

> what the reader points at: the chart's own where none is given.
okuyucunun gösterdiği yer: verilmezse grafiğin kendisininki.

> what the chart shows, in a few words, for a screen reader: the first thing it says of the chart. Left out, the chart is announced by the names of its rows.
grafiğin ne gösterdiği, birkaç sözcükle, ekran okuyucu için: grafik hakkında söylediği ilk şey. Verilmezse grafik satırlarının adlarıyla duyurulur.

> called with the cell that is pressed: its `x` is the datum's place among `data`, counted from nought, its `label` its column, its `name` its row, and its `value` its value.
basılan hücreyle çağrılır: `x`'i verinin `data` içindeki sıfırdan sayılan yeri, `label`'ı kolonu, `name`'i satırı, `value`'su değeridir.

> this chart's own geometry: the fields set here, with the theme's for the rest. Two cells are a `sliceGap` apart, and their corners as round as `barRadius` says.
bu grafiğin kendi geometrisi: burada verilen alanlar, gerisi için temanınkiler. İki hücrenin arası `sliceGap` kadardır, köşeleri de `barRadius`'un söylediği kadar yuvarlaktır.

> this chart's own colours, where they are not the theme's.
bu grafiğin kendi renkleri, temanınkiler olmadıkları yerde.

> what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such button. The scale of shades stands under the cells in the file.
grafiği uygulamanın dışına PNG, SVG ya da PDF olarak çıkarmayı sağlayan şey: grafiğin üstündeki bir düğme onun o anki hâlinin dosyasını üretip verir (bkz. `ChartExport`). `null`, grafikte böyle bir düğme yoktur. Renklerin ölçeği dosyada hücrelerin altında durur.

> the columns whose cells are not shaded, as `x` names them: a figure that is no part of the scale, as how large each cohort of a retention grid was. Their cells stand on what the chart stands on, with their values written in them whether the chart writes its values or not, and their values are left out of the scale's least and most.
hücreleri gölgelenmeyen sütunlar, `x`'in adlandırdığı gibi: ölçeğin parçası olmayan bir rakam, bir elde tutma ızgarasında her kohortun büyüklüğü gibi. Hücreleri grafiğin durduğu zeminde durur, grafik değerlerini yazsın ya da yazmasın değerleri içlerine yazılır ve değerleri ölçeğin en küçüğüne ve en büyüğüne katılmaz.

> the chart's automation key: the chart is `Heatmap_<tagKey>`, its cells together `Heatmap_<tagKey>.Plot`, a cell `Heatmap_<tagKey>.Cell_<number>`, counted from one row after row among the cells that are filled, the scale `Heatmap_<tagKey>.Legend` and the tooltip `Heatmap_<tagKey>.Tooltip`. A press on a cell is reported as a `Heatmap` `select` event with the datum's number. Nothing of the values is reported.
grafiğin otomasyon anahtarı: grafik `Heatmap_<tagKey>`, hücrelerinin tamamı `Heatmap_<tagKey>.Plot`, bir hücre, dolu hücreler arasında satır satır birden sayılarak, `Heatmap_<tagKey>.Cell_<number>`, ölçek `Heatmap_<tagKey>.Legend` ve tooltip `Heatmap_<tagKey>.Tooltip` olur. Bir hücreye basış, verinin sıra numarasıyla bir `Heatmap` `select` olayı olarak bildirilir. Değerlerden hiçbir şey bildirilmez.

> How a `PantrixHeatmap` turns a value into a shade: the two ends of its scale, how many shades it has, and its colours. A PantrixTreemap given one shades its tiles by it.
Bir `PantrixHeatmap`'in bir değeri nasıl tona çevirdiği: ölçeğinin iki ucu, kaç tonu olduğu ve renkleri. Ölçek verilen bir PantrixTreemap de karolarını onunla tonlar.

> A cell is drawn in `color`, the more of it the further its value is along the scale: a little of it for the least, and all of it for the most. The colour lies on what the chart stands on, so that a scale reads in a light theme and in a dark one. Given a `low` colour, the scale goes from it to `color` instead: the two are mixed in Oklab, where each step along looks as large as the next, and the least is drawn in `low` itself. Such a scale is the same in a light theme and a dark one: the two colours are the caller's to choose for both. A value under `min` is drawn as the least, and one over `max` as the most.
Bir hücre `color` ile çizilir; değeri ölçek boyunca ne kadar ilerideyse renkten o kadar çok: en küçük için azı, en büyük için tamamı. Renk grafiğin durduğu zeminin üstünde durur; böylece ölçek açık temada da koyu temada da okunur. Bir `low` rengi verilirse ölçek bunun yerine ondan `color`'a gider: iki renk, her adımın bir öncekiyle aynı ölçüde değiştiği Oklab'da karıştırılır ve en küçük `low`'un kendisiyle çizilir. Böyle bir ölçek açık temada da koyu temada da aynıdır: iki rengi ikisine de uyacak biçimde seçmek çağırana kalır. `min`'in altındaki değer en küçük gibi, `max`'ın üstündeki en büyük gibi çizilir.

> Two scales are the same where all six are.
Altısı da aynı olan iki ölçek aynıdır.

> The value the lightest shade stands for. Left out, it is the least of the chart's values.
En açık tonun karşıladığı değer. Verilmezse grafiğin değerlerinin en küçüğüdür.

> The value the full colour stands for. Left out, it is the most of them.
Rengin tamamının karşıladığı değer. Verilmezse en büyükleridir.

> How many shades the scale has: with five, the scale is cut into five even ranges and every value of a range has that range's shade. Nought, every value has a shade of its own.
Ölçeğin kaç tonu olduğu: beşle ölçek beş eşit aralığa bölünür ve bir aralığın her değeri o aralığın tonunu alır. Sıfırsa her değerin kendi tonu vardır.

> The colour of the most. Left out, it is the first of the theme's chart colours.
En büyüğün rengi. Verilmezse temanın grafik renklerinin ilkidir.

> The colour of the least. Left out, the least is a little of `color` on what the chart stands on.
En küçüğün rengi. Verilmezse en küçük, `color`'ın grafiğin durduğu zeminin üstündeki biraz payıdır.

> Ranges of a colour and a name each, in place of the shades: on target, watch, breach. A value has the colour of the last band whose `HeatmapBand.from` it reaches, and of the first where it reaches none, and the legend writes each band's name by its colour. Given bands, the five above say nothing. Empty for the shades.
Tonların yerine, her birinin bir rengi ve bir adı olan aralıklar: hedefte, izle, aşım. Bir değer, `HeatmapBand.from`'una eriştiği son bandın rengini, hiçbirine erişmiyorsa ilkinin rengini alır; açıklama her bandın adını renginin yanına yazar. Bantlar verilince yukarıdaki beşi bir şey söylemez. Tonlar için boştur.

> A range of a `HeatmapScale` cut into bands: the values from `from` up to the next band's, in `color`, called `name` in the legend. A band's colour is the caller's to choose for the light theme and the dark one, as a project's state is drawn: on target in the success role, watch in the warning role, breach in the danger role.
Bantlara bölünmüş bir `HeatmapScale`'in bir aralığı: `from`'dan bir sonraki bandınkine kadar olan değerler, `color` renginde, açıklamada `name` adıyla. Bandın rengini açık tema ve koyu tema için çağıran seçer, bir projenin durumu çizilirken olduğu gibi: hedefte başarı rolünde, izle uyarı rolünde, aşım tehlike rolünde.

> The least value of the band.
Bandın en küçük değeri.

> What a cell of the band is filled with.
Bandın bir hücresinin dolgusu.

> What the legend calls the band.
Açıklamanın banda verdiği ad.

# components/chart/common/ChartState.kt

> What a reader has done to a chart: the series they have put out of sight from its legend, and the place a pointer, a finger or the keys are on.
Bir okuyucunun bir grafiğe yaptığı: lejantından gözden çıkardığı seriler ve imlecin, parmağın ya da tuşların üstünde olduğu yer.

> A chart keeps one for itself. A screen that wants to know either, or to say them, makes its own with `rememberChartState` and gives it to the chart. Two charts given the same state are one to their reader: a series hidden in the one is hidden in the other, and the place pointed at in the one is marked in both, where both have it.
Bir grafik kendisi için bir tane tutar. İkisinden birini bilmek ya da söylemek isteyen bir ekran, kendisininkini `rememberChartState` ile kurar ve grafiğe verir. Aynı durumu alan iki grafik okuyucusu için tektir: birinde gizlenen seri ötekinde de gizlidir ve birinde gösterilen yer, ikisinde de varsa, ikisinde de işaretlenir.

> A chart with axes that is given a `zoom` keeps the part of its places that is in view here too, as `window`: two such charts given the same state are looked at closer together. A Gantt chart keeps the part of its time there, and a scatter chart the part of its values across in `window` and up its side in `valueWindow`.
`zoom` verilen eksenli bir grafik, yerlerinin görünen kısmını da burada, `window` olarak tutar: aynı durumu alan böyle iki grafiğe birlikte yakından bakılır. Bir Gantt grafiği zamanının görünen kısmını orada, bir scatter grafik değerlerinin yataydaki kısmını `window`'da, dikeydeki kısmını `valueWindow`'da tutar.

> To a pie its slices are what its series are to a chart with axes: a slice is put out of sight by its key, and the slice that is pointed at is the selection whose `x` is that key.
Bir pasta için dilimleri, eksenli bir grafik için serileri neyse odur: bir dilim anahtarıyla gözden çıkarılır ve gösterilen dilim, `x`'i o anahtar olan seçimdir.

> In a scatter chart the point that is pointed at is the selection whose `series` is the key of its series and whose `x` is its place among that series' rows, counted from nought.
Bir saçılım grafiğinde gösterilen nokta, `series`'i serisinin anahtarı, `x`'i de o serinin satırları arasındaki sıfırdan sayılan yeri olan seçimdir.

> the keys of the series that are out of sight to begin with.
baştan gözden çıkarılmış serilerin anahtarları.

> The keys of the series that are not drawn: what the legend's entries turn on and off.
Çizilmeyen serilerin anahtarları: lejantın kayıtlarının açıp kapadığı şey.

> The place that is pointed at, and the tooltip is shown for: null while none is. A pointer over the chart, a finger on it and the arrow keys set it; a pointer that leaves, and Escape, clear it. Where the chart's tooltip pins (`ChartTooltip.pin`), a place pressed, gone to by the keys or set here by the screen stays, its tooltip open, until the reader closes it or presses another.
Gösterilen ve tooltip'i açılan yer: hiçbiri gösterilmiyorken null. Grafiğin üstündeki imleç, ona dokunan parmak ve ok tuşları onu kurar; ayrılan imleç ve Escape onu temizler. Grafiğin tooltip'i sabitleniyorsa (`ChartTooltip.pin`), basılan, tuşlarla gidilen ya da ekranın burada kurduğu yer, okuyucu onu kapatana ya da başka bir yere basana kadar tooltip'i açık durur.

> The part of the chart's places that is in view, from a share of the way along them to another: `0f..1f`, the whole of them, unless the chart is looked at closer. A chart with axes that is given a `zoom` lets its reader change it; a screen changes it with `zoomTo` and `resetZoom`.
Grafiğin yerlerinin görünen kısmı, yerler boyunca bir paydan ötekine: grafiğe yakından bakılmadıkça `0f..1f`, yani hepsi. `zoom` verilen eksenli bir grafik onu okuyucusuna değiştirtir; ekran `zoomTo` ve `resetZoom` ile değiştirir.

> Whether a part of the chart's places, or of its values, is in view, and not all of them.
Grafiğin yerlerinin ya da değerlerinin hepsinin değil, bir kısmının görünüp görünmediği.

> Puts the series with the key `series` out of sight where it is drawn, and back where it is not.
Anahtarı `series` olan seriyi çiziliyorsa gözden çıkarır, çizilmiyorsa geri getirir.

> Brings the part of the places from `start` to `end` into view, each a share of the way along them from nought to one: `zoomTo(0.5f, 1f)` shows the later half. The two are taken in order and kept within the whole, and a part narrower than a thousandth of it is widened to that.
Yerlerin `start`'tan `end`'e kadar olan kısmını görünüme getirir; ikisi de yerler boyunca sıfırdan bire birer paydır: `zoomTo(0.5f, 1f)` sonraki yarıyı gösterir. İkisi sıraya konur ve bütünün içinde tutulur; bütünün binde birinden dar bir kısım o kadara genişletilir.

> Shows all the places, and all the values, again.
Bütün yerleri ve bütün değerleri yeniden gösterir.

> The part of the chart's values that is in view up its side, from a share of the way up them to another: `0f..1f`, all of them, unless the chart is looked at closer. Only a scatter chart given a `zoom` looks closer at its values up its side; a screen changes the part with `zoomValuesTo` and `resetZoom`.
Grafiğin değerlerinin dikeyde görünen kısmı, değerlerin bir payından ötekine: grafiğe yakından bakılmadıkça `0f..1f`, hepsi. Değerlerine dikeyde yakından bakan yalnızca `zoom` verilen scatter grafiktir; ekran kısmı `zoomValuesTo` ve `resetZoom` ile değiştirir.

> Brings the part of the values up the chart's side from `start` to `end` into view, each a share of the way up them from nought to one: `zoomValuesTo(0f, 0.5f)` shows the lower half. The two are taken as `zoomTo` takes its two.
Değerlerin dikeyde `start`'tan `end`'e kadarki kısmını görünüre getirir; ikisi de değerlerin sıfırdan bire bir payıdır: `zoomValuesTo(0f, 0.5f)` alt yarıyı gösterir. İkisi `zoomTo`'nun ikisi gibi alınır.

> A chart's state, kept while the screen is, and its hidden series as long as the screen's saved state is.
Bir grafiğin durumu: ekran durdukça, gizlenen serileri de ekranın saklanan durumu durdukça tutulur.

> A place on a chart that is pointed at.
Bir grafikte gösterilen bir yer.

> The place, as the series' rows name it: what their `x` gave. In a pie, the key of the slice. In a scatter chart, the point's place among its series' rows, counted from nought. In a heatmap, the place among the chart's data of the datum that fills the cell, counted from nought. In a treemap, the key of the tile.
Yer, serilerin satırlarının adlandırdığı gibi: `x`'lerinin verdiği şey. Bir pastada, dilimin anahtarı. Bir saçılım grafiğinde, noktanın serisinin satırları arasındaki sıfırdan sayılan yeri. Bir ısı haritasında, hücreyi dolduran verinin grafiğin verisi içindeki sıfırdan sayılan yeri. Bir ağaç haritasında, karonun anahtarı.

> The key of the series that is pointed at there, where the chart tells them apart, and null where every series at the place is pointed at together, and in a pie.
Orada gösterilen serinin anahtarı, grafik serileri ayırıyorsa; yerdeki bütün seriler birlikte gösteriliyorsa ve bir pastada null.

> A value of a chart, as it is handed to what a screen does with one: a press on it, a tooltip of the screen's own.
Bir grafiğin bir değeri, bir ekranın onunla yaptığı şeye verildiği gibi: üstüne bir basış, ekranın kendi tooltip'i.

> A slice of a pie is handed over as one too: its key is its `series` and its `x`, its name its `name` and its `label`, and its `text` its value with its share of the whole after it.
Bir pastanın bir dilimi de böyle verilir: anahtarı `series`'i ve `x`'idir, adı `name`'i ve `label`'ı, `text`'i de ardında bütündeki payıyla değeri.

> So is a point of a scatter chart: its `x` is its place among its series' rows, counted from nought, its `label` what the point is called, or its series' name where it is called nothing, and its `value` its value up the chart.
Bir saçılım grafiğinin noktası da öyledir: `x`'i serisinin satırları arasındaki sıfırdan sayılan yeri, `label`'ı noktanın adı ya da, bir adı yoksa, serisinin adı, `value`'su da yukarı doğru değeridir.

> So is a cell of a heatmap: its `x` is its datum's place among the chart's data, counted from nought, its `label` its column as the chart writes it and its `name` its row; it is of no series, and its `series` is empty.
Bir ısı haritasının hücresi de öyledir: `x`'i verisinin grafiğin verisi içindeki sıfırdan sayılan yeri, `label`'ı grafiğin yazdığı biçimiyle kolonu, `name`'i satırıdır; hiçbir serinin değildir ve `series`'i boştur.

> And a tile of a treemap: its key is its `series` and its `x`, its name its `name` and its `label`, and its `text` its value with its share of the whole after it.
Bir ağaç haritasının karosu da: anahtarı `series`'i ve `x`'idir, adı `name`'i ve `label`'ı, `text`'i de ardında bütündeki payıyla değeridir.

> A range is handed over as its higher value, with its lower as `from`, and its `text` is the two with a dash between them. A step of a waterfall is what the step adds, with the level it starts from as `from`; its `text` has the step's sign. A total of a waterfall is what it comes to. A candle is handed over as its close, with its opening as `from` and the two ends of its wick as `high` and `low`; its `text` is the four, each called by what it is.
Bir aralık üst değeriyle verilir, alt değeri `from`'undadır; `text`'i ikisini aralarında bir çizgiyle taşır. Bir şelalenin adımı adımın eklediğidir, başladığı seviye `from`'undadır; `text`'i adımın işaretini taşır. Bir şelalenin toplamı vardığı yerdir. Bir mum kapanışıyla verilir, açılışı `from`'unda, fitilinin iki ucu `high`'ında ve `low`'undadır; `text`'i dördünü, her birini adıyla taşır.

> What a stack comes to at a place, which a tooltip of the place writes after the stack's values, is handed to the tooltip's own content as one too: it is of no series, and its `series` is empty; its name is the theme's word for a total, its `value` the sum of the stack's values and its colour unspecified. In a stack that stands as shares, a value's `text` has its share after it.
Bir yığının bir yerdeki toplamı, o yerin tooltip'inin yığının değerlerinden sonra yazdığı, tooltip'in kendi içeriğine de bir nokta olarak verilir: hiçbir serinin değildir ve `series`'i boştur; adı temanın toplam için kullandığı sözcük, `value`'su yığının değerlerinin toplamı, rengi belirsizdir. Paylar olarak duran bir yığında bir değerin `text`'inin ardında payı vardır.

> The key of the series the value is of.
Değerin ait olduğu serinin anahtarı.

> The name of that series.
O serinin adı.

> Where the value stands, as the series' rows name it.
Değerin durduğu yer, serilerin satırlarının adlandırdığı gibi.

> That place as the chart writes it.
O yer, grafiğin yazdığı gibi.

> The value.
Değer.

> The value as the chart writes it.
Değer, grafiğin yazdığı gibi.

> The colour the series is drawn in, and for a step of a waterfall the colour of the way it goes.
Serinin çizildiği renk; bir şelalenin adımında, adımın gittiği yönün rengi.

> Where the value's mark starts, for a value that is drawn neither from nought nor on a stack: the lower value of a range, the level a step of a waterfall starts from, and the opening of a candle. Null for any other value.
Değerin işaretinin başladığı yer: sıfırdan da bir yığının üstünden de çizilmeyen bir değer için. Bir aralığın alt değeri, bir şelale adımının başladığı seviye, ve bir mumun açılışı. Başka her değer için null.

> The highest a candle reached. Null for any other value.
Bir mumun vardığı en yüksek değer. Başka her değer için null.

> The lowest a candle reached. Null for any other value.
Bir mumun vardığı en düşük değer. Başka her değer için null.

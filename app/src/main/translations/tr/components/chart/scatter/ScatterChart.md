# components/chart/scatter/ScatterChart.kt

> Points set out by two values, and bubbles sized by a third, with two axes of values, lines and bands to read them by, a legend that takes series out and brings them back, a tooltip for the point pointed at, and every point reachable by keys and by a screen reader.
İki değerle dizilen noktalar, üçüncüsüyle boyutlanan baloncuklar: iki değer ekseni, onları okumak için çizgiler ve bantlar, serileri çıkarıp geri getiren bir lejant, gösterilen nokta için bir tooltip; her noktaya tuşlarla ve ekran okuyucuyla ulaşılır.

> scatter plot, bubble chart, xy chart, correlation, point cloud
dağılım grafiği, saçılım grafiği, baloncuk grafik, xy grafik, korelasyon, nokta bulutu

> A scatter chart: points set out by two values, one along the chart and one up it, to show how the two go together. With a third value for the size of each point it is a bubble chart.
Bir saçılım grafiği: iki değere göre dizilmiş noktalar, biri grafik boyunca, öteki yukarı doğru; ikisinin birlikte nasıl gittiğini gösterir. Her noktanın büyüklüğü için üçüncü bir değerle bir balon grafiği olur.

> The chart is given its `series`, and each of them carries its own rows: where a row stands along the chart, where up it, and, for bubbles, how large it is. Both of its axes are of values: each goes from a round number under the least of its values to one over the most, and marks round values between. A chart with bubbles keeps room at the ends of its axes for the largest of them, so that none is cut by the plot's edge.
Grafiğe `series` verilir ve her biri kendi satırlarını taşır: bir satırın grafik boyunca nerede durduğu, yukarı doğru nerede durduğu ve, balonlar için, ne kadar büyük olduğu. İki ekseni de değer eksenidir: her biri değerlerinin en küçüğünün altındaki yuvarlak bir sayıdan en büyüğünün üstündekine gider ve aradaki yuvarlak değerleri işaretler. Balonlu bir grafik, eksenlerinin uçlarında en büyük balona yer bırakır; böylece hiçbiri çizim alanının kenarında kesilmez.

> Around the points stand the parts a chart with places has, each given by what describes it and taken away by `null`: the two axes, the `legend`, which lists the series and takes one out of the chart when its entry is pressed, and the `tooltip`, which shows the values of the point that is pointed at.
Noktaların çevresinde, yerleri olan bir grafiğin parçaları durur; her biri onu tarif eden değerle verilir ve `null` ile kaldırılır: iki eksen, serileri listeleyen ve kaydına basılınca bir seriyi grafikten çıkaran `legend` ve gösterilen noktanın değerlerini gösteren `tooltip`.

> **Marks.** A line at a value of either axis, and a band between two, are drawn with the points for them to be read by: an average, a limit, the quarter of the chart that matters. A mark's `x` is here a value of the axis along the chart. See `ChartMark`.
**İşaretler.** İki eksenden birinin bir değerinde bir çizgi ve iki değerin arasında bir bant, noktalar onlara göre okunsun diye noktalarla birlikte çizilir: bir ortalama, bir sınır, grafiğin önemli olan çeyreği. Bir işaretin `x`'i burada grafik boyunca uzanan eksenin bir değeridir. Bkz. `ChartMark`.

> **Pointing at a point.** A pointer over a point, or near it, points at it; a finger does by a tap, and a tap on the point it points at lets go of it. Where points lie on one another, the smallest under the pointer is the one pointed at. With the keyboard the chart is one stop for Tab: the arrows along the chart go from point to point of a series, as they stand along the chart, the arrows up and down go to the series before and after, Home and End to the series' first point and its last, and Escape lets go. The point is marked, the tooltip shown for it, and it is told to `state`, as a selection whose `x` is its place among its series' rows, counted from nought, and whose `series` is its series' key. A press, Enter or Space on it calls `onSelect`.
**Bir noktayı göstermek.** Bir noktanın üstündeki ya da yakınındaki imleç onu gösterir; parmak bir dokunuşla gösterir, gösterdiği noktaya bir dokunuş da onu bırakır. Noktalar üst üste durduğunda imlecin altındakilerin en küçüğü gösterilir. Klavyeyle grafik Tab için tek bir duraktır: grafik boyunca oklar bir serinin noktaları arasında, grafik boyunca durdukları sırayla gider; yukarı ve aşağı oklar önceki ve sonraki seriye, Home ve End serinin ilk ve son noktasına gider, Escape bırakır. Nokta işaretlenir, tooltip onun için gösterilir ve `state`'e, `x`'i serisinin satırları arasındaki sıfırdan sayılan yeri, `series`'i serisinin anahtarı olan bir seçim olarak söylenir. Üstünde bir basış, Enter ya da Space `onSelect`'i çağırır.

> **To a screen reader** the chart is its `description`, then each point with what it is called and its values, series by series; the legend's entries are switches. A chart of more than two hundred points is told by its description alone. What the keys go to is said as they go to it. Looked at closer, the chart says which part of it is in view, and what is out of view is not read.
**Ekran okuyucu için** grafik `description`'ıdır, sonra seri seri, adı ve değerleriyle her nokta; lejantın kayıtları birer anahtardır. İki yüzden çok noktası olan bir grafik yalnızca açıklamasıyla anlatılır. Tuşların gittiği yer, gidildikçe söylenir. Yakından bakılan grafik hangi kısmının göründüğünü söyler; görünmeyen okunmaz.

> **Its size.** The chart is as wide as it is given room. A height on its modifier is the whole chart's, the legend's with it; given none, the plot is as tall as the chart's style says and a legend above or under it adds its own.
**Boyutu.** Grafik kendisine verilen yer kadar geniştir. Modifier'ındaki bir yükseklik grafiğin tamamınındır, lejantınki de içinde; verilmezse çizim alanı grafiğin stilinin söylediği kadar yüksektir ve üstündeki ya da altındaki bir lejant kendi yüksekliğini ekler.

> In a language read from the right the values along the chart run from the right, and those up it are written at the right.
Sağdan sola yazılan bir dilde grafik boyunca değerler sağdan başlar ve yukarı doğru olanlar sağda yazılır.

> the series, in the order they are listed. Their keys tell them apart, and two with one key are refused.
seriler, listelendikleri sırayla. Anahtarları onları birbirinden ayırır; aynı anahtarlı iki seri reddedilir.

> the chart's modifier. A height here is the chart's, the legend's with it.
grafiğin modifier'ı. Buradaki bir yükseklik grafiğindir, lejantınki de içinde.

> the axis of the values along the chart, under it. Its title is what those values are called in the tooltip and to a screen reader. `null` draws nothing of it.
grafik boyunca uzanan değerlerin ekseni, grafiğin altında. Başlığı, o değerlerin tooltip'te ve ekran okuyucuda ne diye anıldığıdır. `null` ondan hiçbir şey çizmez.

> the axis of the values up the chart, beside it. `null` draws nothing of it.
yukarı doğru değerlerin ekseni, grafiğin yanında. `null` ondan hiçbir şey çizmez.

> what the bubbles' sizes measure: what a size is called in the tooltip and to a screen reader, how one is written, and which the largest bubble stands for. `null` leaves all three to the chart.
balonların büyüklüklerinin neyi ölçtüğü: bir büyüklüğün tooltip'te ve ekran okuyucuda ne diye anıldığı, nasıl yazıldığı ve en büyük balonun hangisini karşıladığı. `null` üçünü de grafiğe bırakır.

> the lines and the bands drawn in the plot besides the points.
noktaların yanında çizim alanına çizilen çizgiler ve bantlar.

> where the names of the series stand. `null` shows none.
serilerin adlarının durduğu yer. `null` hiç göstermez.

> what is shown for the point that is pointed at: its heading is what the point is called, and under it a row for each of its values. Its `crosshair` is a line across the plot and one up it through the point, and its `format` writes the value up the chart; a point has no place to share, and `shared` is not read. A tooltip's own `content` is given the point's values, the one along the chart first. `null` shows none.
gösterilen nokta için gösterilen: başlığı noktanın adıdır, altında da değerlerinin her biri için bir satır. `crosshair`'i noktanın içinden çizim alanı boyunca ve yukarı doğru geçen birer çizgidir, `format`'ı yukarı doğru değeri yazar; bir noktanın paylaşacağı bir yeri yoktur, `shared` okunmaz. Tooltip'in kendi `content`'ine noktanın değerleri verilir, önce grafik boyunca olanı. `null` hiç göstermez.

> what lets the reader look closer at a part of the chart's values, across it and up it alike (see `ChartZoom`): a wheel with Ctrl and two fingers look closer about the point between them, plus and minus on the chart about the point that is pointed at, and the buttons about the middle; a drag of the mouse moves what is in view every way, the buttons along it, and the arrows bring the point they go to into view. Both axes are marked anew for the values in view, and what lies past the plot's edges is cut off. The parts are kept in `state`, as its `window` and its `valueWindow`. A scatter chart has no navigator: its `navigator` is not read, nor is its `fitValues`. `null`, the chart shows all its values.
grafiğin değerlerinin bir kısmına, yatayda ve dikeyde birlikte yakından bakmayı sağlayan şey (bkz. `ChartZoom`): Ctrl ile tekerlek ve iki parmak aralarındaki noktaya, grafikteyken artı ve eksi gösterilen noktaya, düğmeler ortaya yakınlaşır; fareyle sürükleme görüneni her yöne, düğmeler yatayda taşır, oklar gittikleri noktayı görünüre getirir. İki eksen görünen değerler için yeniden işaretlenir, çizim alanının kenarlarının dışı kesilir. Kısımlar `state`'te, `window` ve `valueWindow` olarak tutulur. Scatter grafiğin gezgin şeridi yoktur: `navigator` ve `fitValues` okunmaz. `null`, grafik bütün değerlerini gösterir.

> what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such button.
grafiği uygulamanın dışına PNG, SVG ya da PDF olarak çıkarmayı sağlayan şey: grafiğin üstündeki bir düğme onun o anki hâlinin dosyasını üretip verir (bkz. `ChartExport`). `null`, grafikte böyle bir düğme yoktur.

> what the chart shows while it has no value to draw, in the place of the theme's words for it ("No data"), which a screen reader is then not told either. `null` writes the words.
grafiğin çizecek değeri yokken gösterdiği şey: temanın bunun için yazdığı sözün ("Veri yok") yerine; o zaman ekran okuyucuya da o söz söylenmez. `null` sözü yazar.

> what the reader has hidden and what they point at: the chart's own where none is given.
okuyucunun gizledikleri ve gösterdiği yer: verilmezse grafiğin kendisininki.

> what the chart shows, in a few words, for a screen reader: the first thing it says of the chart. Left out, the chart is announced by the names of its series.
grafiğin ne gösterdiği, birkaç sözcükle, ekran okuyucu için: grafik hakkında söylediği ilk şey. Verilmezse grafik serilerinin adlarıyla duyurulur.

> called with the point that is pressed: its `x` is its place among its series' rows, counted from nought, its `label` what it is called, and its `value` its value up the chart.
basılan noktayla çağrılır: `x`'i serisinin satırları arasındaki sıfırdan sayılan yeri, `label`'ı adı, `value`'su yukarı doğru değeridir.

> this chart's own geometry: the fields set here, with the theme's for the rest.
bu grafiğin kendi geometrisi: burada verilen alanlar, gerisi için temanınkiler.

> this chart's own colours, where they are not the theme's.
bu grafiğin kendi renkleri, temanınkiler olmadıkları yerde.

> the chart's automation key: the chart is `ScatterChart_<tagKey>`, its plot `ScatterChart_<tagKey>.Plot`, a point `ScatterChart_<tagKey>.Point_<series' key>_<number>`, the number being its row's counted from one, the legend's entry of a series `ScatterChart_<tagKey>.Legend_<series' key>` and the tooltip `ScatterChart_<tagKey>.Tooltip`. A press on a point is reported as a `ScatterChart` `select` event with the series' key, and a press on a legend's entry as a `toggle` event with the key and whether the series is shown. Nothing of the values is reported.
grafiğin otomasyon anahtarı: grafik `ScatterChart_<tagKey>`, çizim alanı `ScatterChart_<tagKey>.Plot`, bir nokta `ScatterChart_<tagKey>.Point_<series' key>_<number>` (sayı, satırının birden sayılan yeridir), bir serinin lejant kaydı `ScatterChart_<tagKey>.Legend_<series' key>` ve tooltip `ScatterChart_<tagKey>.Tooltip` olur. Bir noktaya basış, serinin anahtarıyla bir `ScatterChart` `select` olayı olarak, bir lejant kaydına basış da anahtarla ve serinin gösterilip gösterilmediğiyle bir `toggle` olayı olarak bildirilir. Değerlerden hiçbir şey bildirilmez.

> One group of points in a `PantrixScatterChart`: the rows it is read from, where each of them stands along the chart and up it, and, for bubbles, how large each is.
Bir `PantrixScatterChart`'taki bir nokta grubu: okunduğu satırlar, her birinin grafik boyunca ve yukarı doğru nerede durduğu ve, balonlar için, her birinin ne kadar büyük olduğu.

> `x` and `y` are numbers, and a row stands where the two put it. A row that has no number for either, or one with no end, has no point. With `size` each point is a bubble: its area is as much of the largest bubble's as its size is of the largest size in the chart, so that a value twice another's is twice its area. `label` is what a point is called, a country, a product: the heading of its tooltip, and what a screen reader says of it.
`x` ve `y` sayıdır ve bir satır ikisinin koyduğu yerde durur. İkisinden biri için sayısı olmayan ya da sonu olmayan bir sayısı olan satırın noktası yoktur. `size` ile her nokta bir balondur: alanı, büyüklüğünün grafikteki en büyük büyüklüğe oranı kadar, en büyük balonun alanından pay alır; böylece bir başkasının iki katı olan değer onun iki katı alandır. `label` bir noktanın adıdır, bir ülke, bir ürün: tooltip'inin başlığı ve ekran okuyucunun onun hakkında söylediği.

> Two series are the same series where everything they were built from is the same, the functions among them: a chart whose caller builds its series anew each time is not drawn anew for it.
Kuruldukları her şey aynı olan iki seri, fonksiyonlar da dahil, aynı seridir: çağıranı serilerini her seferinde yeniden kuran bir grafik bunun için yeniden çizilmez.

> What tells the series from the others of its chart, and stays the same while its rows change: what the legend keeps a hidden series by, what a selection names, and what an event reports. Written as a test tag's key is, in small letters and digits.
Seriyi grafiğinin öteki serilerinden ayıran ve satırları değişirken aynı kalan şey: lejantın gizlenen seriyi onunla tuttuğu, bir seçimin adını verdiği ve bir olayın bildirdiği anahtar. Bir test etiketinin anahtarı gibi, küçük harflerle ve rakamlarla yazılır.

> What the series is called: in the legend, in the tooltip and to a screen reader.
Serinin adı: lejantta, tooltip'te ve ekran okuyucuda.

> The rows.
Satırlar.

> Where a row stands along the chart.
Bir satırın grafik boyunca durduğu yer.

> Where it stands up the chart.
Yukarı doğru durduğu yer.

> How large a row's point is, for a chart of bubbles. Left out, the series' points are marks of one size. A row whose size is no number, or is not over nought, is the smallest bubble.
Bir satırın noktasının büyüklüğü, balonlu bir grafik için. Verilmezse serinin noktaları tek boyda işaretlerdir. Büyüklüğü sayı olmayan ya da sıfırın üstünde olmayan satır en küçük balondur.

> What a row's point is called. Left out, a point goes by its series' name.
Bir satırın noktasının adı. Verilmezse nokta serisinin adıyla anılır.

> The colour the series is drawn in. Left out, it is the theme's chart colour for its place among the series of the chart: the first of them for the first.
Serinin çizildiği renk. Verilmezse, grafiğin serileri arasındaki yerine düşen tema grafik rengidir: ilk seri için ilki.

> What a point of the series is drawn as. Shapes tell series apart where colours alone would not. A bubble is a circle whatever this says. Null, a circle, and where the chart's patterns are on (`ChartStyle.patterns`), a circle, a square, a diamond or a triangle by its place among the chart's series.
Serinin bir noktasının ne olarak çizildiği. Biçimler, renklerin tek başına ayıramayacağı serileri ayırır. Bir balon, bu ne derse desin dairedir. Null ise daire; grafiğin desenleri açıksa (`ChartStyle.patterns`), grafiğin serileri arasındaki yerine göre daire, kare, karo ya da üçgen.

> The texture its bubbles are drawn with besides their colour. Null, none, and where the chart's patterns are on, its turn by its place among the chart's series. A point that is a mark has none.
Balonlarının renklerinin yanında çizildiği desen. Null ise hiçbiri; grafiğin desenleri açıksa, grafiğin serileri arasındaki yerine göre sırasındaki desen. İşaret olan bir noktanın deseni yoktur.

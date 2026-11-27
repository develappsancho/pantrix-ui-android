# components/chart/bar/BarChart.kt

> A bar for each value read from one list of rows, side by side or stacked, for amounts that are compared place by place: the short way to a chart whose series are all bars.
Tek bir satır listesinden okunan her değer için, yer yer karşılaştırılan miktarlar için yan yana ya da üst üste bir çubuk: serilerinin hepsi çubuk olan bir grafiğin kısa yolu.

> column chart, bar graph, histogram, stacked bar, grouped bar
çubuk grafik, sütun grafik, histogram, yığılmış çubuk, gruplu çubuk

> A bar chart of rows that are given once: at each place the rows name, a bar for each of the `values` read from them, side by side, or on one another where they are `stacked`.
Bir kez verilen satırlardan bir çubuk grafiği: satırların adını verdiği her yerde, onlardan okunan `values`'ın her biri için bir çubuk; yan yana, ya da `stacked` ise üst üste.

> It is a `PantrixChart` whose series are all bars read from the same rows, written shorter: it does everything a chart does. Its axis of values starts at nought unless the axis says otherwise: a bar's length is read as an amount. A chart of bars with a line over them, or of bars from different lists, is a `PantrixChart` given a `BarSeries` for each run of bars and a `LineSeries` for the line.
Serilerinin hepsi aynı satırlardan okunan çubuklar olan bir `PantrixChart`'tır, daha kısa yazılmış: bir grafiğin yaptığı her şeyi yapar. Değer ekseni, eksen başka türlü söylemedikçe sıfırdan başlar: bir çubuğun boyu miktar olarak okunur. Çubuklarının üstünde bir çizgi olan ya da çubukları farklı listelerden gelen bir grafik, her çubuk dizisi için bir `BarSeries`, çizgi için bir `LineSeries` alan bir `PantrixChart`'tır.

> Side by side suits a few values that are compared at each place; stacked suits parts that make up a whole, where the whole is read as well. A value under nought goes down from nought, and in a stack under the others that do. Where the parts matter more than the whole, the `stacking` by their shares makes every bar as tall as the others. `horizontal` bars go along the chart from its side, one place under the other: a ranking, or places with long names, each written across in the room of a line.
Yan yana, her yerde karşılaştırılan birkaç değere uyar; yığılı, bütünün de okunduğu, bir bütünü oluşturan parçalara. Sıfırın altındaki değer sıfırdan aşağı iner, bir yığında aşağı inen ötekilerin altına. Parçalar bütünden önemliyse, `stacking` ile paylar olarak yığmak her çubuğu ötekiler kadar yüksek yapar. `horizontal` çubuklar grafiğin yanından boyunca uzanır, bir yer ötekinin altında: bir sıralama ya da uzun adlı yerler için; her ad bir satırlık yerde yatay yazılır.

> the rows.
satırlar.

> where a row stands along the chart: a name, a day, anything that is equal to itself.
bir satırın grafik boyunca nerede durduğu: bir ad, bir gün, kendisine eşit olan herhangi bir şey.

> the series: what each reads from a row, and how it is called and coloured. A bar has neither the dashes nor the mark a value may name.
seriler: her birinin bir satırdan ne okuduğu, nasıl adlandırıldığı ve hangi renkte çizildiği. Bir çubuğun, bir değerin adını verebileceği kesik çizgisi de işareti de yoktur.

> the chart's modifier. A height here is the chart's, the legend's with it.
grafiğin modifier'ı. Buradaki bir yükseklik grafiğindir, lejantınki de içinde.

> whether the bars of a place stand on one another, in the order of `values`, and not side by side.
bir yerin çubuklarının yan yana değil, `values`'ın sırasıyla üst üste durup durmadığı.

> how the stacked bars stand on one another: as their values, or as their shares of the stack. Bars that are not `stacked` have no stack for it to go by.
yığılı çubukların birbirinin üstünde nasıl durduğu: değerleri olarak ya da yığından aldıkları paylar olarak. `stacked` olmayan çubukların buna göre duracak bir yığını yoktur.

> whether the places go down the chart's side and the bars along it, and not along its foot and up.
yerlerin grafiğin altı boyunca dizilip çubukların yukarı uzanması yerine, yanından aşağı dizilip çubukların boyunca uzanıp uzanmadığı.

> the values written at the ends of the bars, or inside the bars of a stack, where they have room. `null` writes none.
değerler, yerleri olduğunda, çubukların ucuna ya da bir yığının çubuklarının içine yazılır. `null` hiçbirini yazmaz.

> the axis of the places, under the chart, or beside it where it is `horizontal`. `null` draws nothing of it.
yerlerin ekseni, grafiğin altında, `horizontal` ise yanında. `null` ondan hiçbir şey çizmez.

> the axis of the values, beside the chart, or under it where it is `horizontal`. `null` draws nothing of it.
değerlerin ekseni, grafiğin yanında, `horizontal` ise altında. `null` ondan hiçbir şey çizmez.

> the second axis of the values, at the chart's other side, or over it where it is `horizontal`: drawn where a value is read by it (`ChartValue.axis`), and not otherwise. `null` draws nothing of it.
grafiğin öbür yanındaki, `horizontal` ise üstündeki ikinci değer ekseni: bir değer onunla okunuyorsa çizilir (`ChartValue.axis`), okunmuyorsa çizilmez. `null` ondan hiçbir şey çizmez.

> the lines and the bands drawn in the plot besides the series: a target, a limit, a stretch of places.
serilerin yanında çizim alanına çizilen çizgiler ve bantlar: bir hedef, bir sınır, bir dizi yer.

> where the names of the series stand. `null` shows none.
serilerin adlarının durduğu yer. `null` hiç göstermez.

> what is shown for the place that is pointed at. `null` shows none.
gösterilen yer için gösterilen şey. `null` hiç göstermez.

> what lets the reader look closer at a part of the places and move along the rest. `null`, which it is unless the chart is given one, shows all the places and no more.
okuyucunun yerlerin bir kısmına yakından bakmasını ve geri kalanı boyunca kaydırmasını sağlayan şey. Grafiğe verilmedikçe `null`'dır; `null` bütün yerleri gösterir, başka bir şey yapmaz.

> what lets the reader take the chart out of the app as a file: a picture, or a drawing that is sharp at any size. `null`, which it is unless the chart is given one, and the chart has no such button.
okuyucunun grafiği uygulamadan bir dosya olarak çıkarmasını sağlayan şey: bir resim, ya da her boyutta keskin bir çizim. Grafiğe verilmedikçe `null`'dır, ve grafiğin böyle bir düğmesi olmaz.

> what the chart shows in its plot while it has no value to draw, in the place of the theme's words for it ("No data"), which a screen reader is then not told either. `null` writes the words. A file the chart is exported as says them.
grafiğin çizecek değeri yokken çizim alanında gösterdiği şey: temanın bunun için yazdığı sözün ("Veri yok") yerine; o zaman ekran okuyucuya da o söz söylenmez. `null` sözü yazar. Grafiğin dışa aktarıldığı dosya sözü yazar.

> what the reader has hidden and what they point at: the chart's own where none is given.
okuyucunun gizledikleri ve gösterdiği yer: verilmezse grafiğin kendisininki.

> what the chart shows, in a few words, for a screen reader.
grafiğin ne gösterdiği, birkaç sözcükle, ekran okuyucu için.

> called with the value that is pressed.
basılan değerle çağrılır.

> this chart's own geometry.
bu grafiğin kendi geometrisi.

> this chart's own colours, where they are not the theme's.
bu grafiğin kendi renkleri, temanınkiler olmadıkları yerde.

> the chart's automation key. The chart is tagged as the `PantrixChart` it is, `Chart_<tagKey>`, and its parts and events are that chart's.
grafiğin otomasyon anahtarı. Grafik, olduğu `PantrixChart` gibi etiketlenir, `Chart_<tagKey>`, ve parçaları ile olayları o grafiğinkilerdir.

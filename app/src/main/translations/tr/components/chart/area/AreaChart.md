# components/chart/area/AreaChart.kt

> A filled line for each value read from one list of rows, for amounts that are read by their height: the short way to a chart whose series are all areas.
Tek bir satır listesinden okunan her değer için, yüksekliğiyle okunan miktarlar için dolgulu bir çizgi: serilerinin hepsi alan olan bir grafiğin kısa yolu.

> area graph, filled line, stacked area, volume, cumulative
alan grafik, dolgulu çizgi, yığılmış alan, hacim, birikimli

> An area chart of rows that are given once: for each of the `values` read from them a line, with the room between it and nought filled.
Bir kez verilen satırlardan bir alan grafiği: onlardan okunan `values`'ın her biri için bir çizgi, çizgiyle sıfırın arası doldurularak.

> It is a `PantrixChart` whose series are all filled lines read from the same rows, written shorter. Its axis of values starts at nought unless the axis says otherwise: the height of a filled area is read as an amount, and an area cut off above nought shows less than there is.
Serilerinin hepsi aynı satırlardan okunan dolgulu çizgiler olan bir `PantrixChart`'tır, daha kısa yazılmış. Değer ekseni, eksen başka türlü söylemedikçe sıfırdan başlar: dolgulu bir alanın yüksekliği miktar olarak okunur ve sıfırın üstünden kesilen bir alan olduğundan azını gösterir.

> Each area is drawn over the one before it, and all of them from nought: a later series covers an earlier one where it is the larger, which the fading `fill` lets through. Give the larger series first. Where the values are parts of a whole they are `stacked`: each area stands on the one before it, and the topmost line is the whole. Stacked by their shares, as `stacking` says, the topmost line is a hundred percent all along, and the areas show how the whole is shared out from place to place.
Her alan bir öncekinin üstüne ve hepsi sıfırdan çizilir: sonraki seri, daha büyük olduğu yerde öncekini örter; solan `fill` alttakini gösterir. Büyük seriyi önce ver. Değerler bir bütünün parçalarıysa `stacked` olurlar: her alan bir öncekinin üstünde durur ve en üstteki çizgi bütündür. `stacking`'in söylediği gibi paylar olarak yığıldığında en üstteki çizgi baştan sona yüzde yüzdür ve alanlar bütünün yerden yere nasıl paylaşıldığını gösterir.

> the rows, in the order the lines go through them.
satırlar, çizgilerin onlardan geçtiği sırayla.

> where a row stands along the chart: a name, a day, anything that is equal to itself.
bir satırın grafik boyunca nerede durduğu: bir ad, bir gün, kendisine eşit olan herhangi bir şey.

> the series: what each reads from a row, and how it is called and drawn.
seriler: her birinin bir satırdan ne okuduğu, nasıl adlandırıldığı ve çizildiği.

> the chart's modifier. A height here is the chart's, the legend's with it.
grafiğin modifier'ı. Buradaki bir yükseklik grafiğindir, lejantınki de içinde.

> how each line goes from a point to the next.
her çizginin bir noktadan ötekine nasıl gittiği.

> what the room under each line is filled with: its colour fading down to nought, or a tint of it.
her çizginin altını neyin doldurduğu: sıfıra doğru solan rengi ya da renginin bir tonu.

> what a line does at a row that has no value.
değeri olmayan bir satırda bir çizginin ne yaptığı.

> whether each area stands on the one before it, in the order of `values`, and not on nought.
her alanın sıfırın üstünde değil, `values`'ın sırasıyla bir öncekinin üstünde durup durmadığı.

> how the stacked areas stand on one another: as their values, or as their shares of the stack. Areas that are not `stacked` have no stack for it to go by.
yığılı alanların birbirinin üstünde nasıl durduğu: değerleri olarak ya da yığından aldıkları paylar olarak. `stacked` olmayan alanların buna göre duracak bir yığını yoktur.

> the values written over the points of every line, where they have room. `null` writes none.
değerler, yerleri olduğunda, her çizginin noktalarının üstüne yazılır. `null` hiçbirini yazmaz.

> the axis of the places, under the chart. `null` draws nothing of it.
yerlerin ekseni, grafiğin altında. `null` ondan hiçbir şey çizmez.

> the axis of the values, beside the chart. `null` draws nothing of it.
değerlerin ekseni, grafiğin yanında. `null` ondan hiçbir şey çizmez.

> the second axis of the values, at the chart's other side: drawn where a value is read by it (`ChartValue.axis`), and not otherwise. `null` draws nothing of it.
grafiğin öbür yanındaki ikinci değer ekseni: bir değer onunla okunuyorsa çizilir (`ChartValue.axis`), okunmuyorsa çizilmez. `null` ondan hiçbir şey çizmez.

> the lines and the bands drawn in the plot besides the series: a target, a limit, a stretch of places.
serilerin yanında çizim alanına çizilen çizgiler ve bantlar: bir hedef, bir sınır, bir dizi yer.

> where the names of the series stand. `null` shows none.
serilerin adlarının durduğu yer. `null` hiç göstermez.

> what is shown for the place that is pointed at. `null` shows none.
gösterilen yer için gösterilen şey. `null` hiç göstermez.

> what lets the reader look closer at a part of the places and move along the rest. `null`, which it is unless the chart is given one, shows all the places and no more.
okuyucunun yerlerin bir kısmına yakından bakmasını ve geri kalanı boyunca kaydırmasını sağlayan şey. Grafiğe verilmedikçe `null`'dır; `null` bütün yerleri gösterir, başka bir şey yapmaz.

> how a line with more points in view than the plot has room for is drawn through fewer of them. `null` draws every point, as many as there are.
görünen noktaları çizim alanının yer bulduğundan çok olan bir çizginin, onların daha azından nasıl çizileceği. `null` her noktayı, kaç tane olursa olsun, çizer.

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

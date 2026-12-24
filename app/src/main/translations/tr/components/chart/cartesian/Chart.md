# components/chart/cartesian/Chart.kt

> Values along a run of places as lines, filled areas and bars, side by side or stacked, with axes, a second axis of values, lines and bands to read the series by, values written at their marks, a legend that takes series out and brings them back, a tooltip for the place pointed at, and every place reachable by keys and by a screen reader.
Bir dizi yer boyunca değerler çizgiler, dolgulu alanlar ve çubuklar olarak, yan yana ya da üst üste: eksenler, ikinci bir değer ekseni, serileri okumak için çizgiler ve bantlar, işaretlerinde yazan değerler, serileri çıkarıp geri getiren bir lejant, gösterilen yer için bir tooltip; her yere tuşlarla ve ekran okuyucuyla ulaşılır.

> graph, plot, combo chart, time series, axis chart, mixed chart
grafik, çizelge, karma grafik, zaman serisi, eksenli grafik, birleşik grafik

> A chart of values along a run of places: lines and filled areas through the values each series has at each place, and bars up to them, with an axis of the places under them and an axis of the values beside them.
Bir dizi yer boyunca değerlerin grafiği: her serinin her yerdeki değerinden geçen çizgiler ve dolgulu alanlar, o değerlere çıkan çubuklar, altlarında yerlerin, yanlarında değerlerin ekseniyle.

> The chart is given its `series`, and each of them carries its own rows: what the series is drawn from, where a row stands and what its value is. The chart sets out every place any of them names, in the order they are first named. Series of different kinds are drawn in one chart, a line over bars, and need not be read from the same rows. The series that name the same `stack` stand on one another: as their values, or, as `stacking` says, as their shares of what the stack comes to at each place, every stack as tall as every other.
Grafiğe `series` verilir ve her biri kendi satırlarını taşır: serinin neyden çizildiğini, bir satırın nerede durduğunu ve değerinin ne olduğunu. Grafik, herhangi birinin adını verdiği her yeri, ilk adlandırıldıkları sırayla dizer. Farklı türden seriler tek grafikte çizilir, çubukların üstünde bir çizgi gibi, ve aynı satırlardan okunmaları gerekmez. Aynı `stack`'i adlandıran seriler birbirinin üstünde durur: değerleri olarak ya da `stacking`'in söylediği gibi, yığının her yerdeki toplamından aldıkları paylar olarak, her yığın ötekiler kadar yüksek.

> Around the series stand the chart's parts, each given by what describes it and taken away by `null`: the two axes, the `legend` and the `tooltip`. Left as they are, the axes write the places and round values with lines across the chart at them, the legend lists the series from the second on, and the tooltip shows the values at the place that is pointed at.
Serilerin çevresinde grafiğin parçaları durur; her biri onu tarif eden değerle verilir ve `null` ile kaldırılır: iki eksen, `legend` ve `tooltip`. Oldukları gibi bırakıldıklarında eksenler yerleri ve yuvarlak değerleri, onlarda grafik boyunca çizgilerle yazar; lejant serileri ikincisinden itibaren listeler; tooltip gösterilen yerdeki değerleri gösterir.

> **A second axis of values.** A series that says it is read by the second axis is set out by a scale of its own, written at the chart's other side: an amount and a share of it, a count and a price, in one chart. Its marks stand on the first axis' lines, so that one grid serves both. Each value is written as its own axis writes it, in the tooltip and to a screen reader too.
**Değerlerin ikinci ekseni.** İkinci eksenle okunduğunu söyleyen bir seri, grafiğin öbür yanında yazılan kendi ölçeğiyle dizilir: bir miktar ve onun bir payı, bir sayı ve bir fiyat, tek grafikte. İşaretleri ilk eksenin çizgilerinde durur; böylece tek bir kılavuz ikisine de yeter. Her değer kendi ekseninin yazdığı gibi yazılır, tooltip'te ve ekran okuyucuda da.

> **Ranges, steps and candles.** A `RangeSeries` has two values at each place and draws what lies between them, as a band from place to place or as a bar that stands on no axis. A `WaterfallSeries` draws each of its values as a step from where the one before it ended, and its totals on nought. A `CandlestickSeries` has four values at each place: what it opened and closed at, and the highest and the lowest between.
**Aralıklar, adımlar ve mumlar.** Bir `RangeSeries`'in her yerde iki değeri vardır ve aralarında kalanı çizer: yerden yere bir bant olarak, ya da hiçbir eksenin üstünde durmayan bir çubuk olarak. Bir `WaterfallSeries` her değerini, bir öncekinin bittiği yerden başlayan bir adım olarak, toplamlarını da sıfırın üstünde çizer. Bir `CandlestickSeries`'in her yerde dört değeri vardır: neyle açılıp neyle kapandığı, ve aradaki en yüksek ile en düşük.

> **Places that are moments.** Where every place of the chart is a `kotlin.time.Instant`, the places are set out by time: in the order of time whatever the order of the rows, as far from each other as their moments are, so that a day with no row is a gap. The axis is marked at round moments, hours, days, months, as many as have room, and a place is written as a date. Both are read by the screen's clock (`LocalPantrixClock`) and written in the theme's language, unless the axis of places says otherwise by its `time`: see `ChartTime`. A name among the moments, and the places are names again, at even steps. Places that are gapless stand at even steps all the same, with no gap for the days a market is closed, and the axis is marked at the first place of each day, week or month.
**An olan yerler.** Grafiğin her yeri bir `kotlin.time.Instant` ise yerler zamana göre dizilir: satırların sırası ne olursa olsun zaman sırasıyla, anları birbirinden ne kadar uzaksa o kadar aralıklı; satırı olmayan bir gün bir boşluk olur. Eksen, yeri olduğu kadar yuvarlak anlara, saatlere, günlere, aylara işaretlenir ve bir yer tarih olarak yazılır. İkisi de, yer ekseni `time`'ıyla başka bir şey söylemedikçe ekranın saatiyle (`LocalPantrixClock`) okunur ve temanın dilinde yazılır: bkz. `ChartTime`. Anların arasında bir ad olursa yerler yine eşit aralıklı adlar olur. Boşluksuz (gapless) yerler de eşit aralıklarla durur, bir borsanın kapalı olduğu günler için boşluk bırakılmaz; eksen her günün, haftanın ya da ayın ilk yerine işaretlenir.

> **Places that are numbers.** Numbers are names like any other, at even steps in the order the rows name them, unless the axis of places is `numeric`: then the places are set out by their numbers, in their order and as far apart as they are, the axis is marked at round numbers that have room, and a mark stands at any number.
**Sayı olan yerler.** Sayılar da her ad gibidir, satırların adlandırdığı sırayla eşit aralıklarla dizilir; yer ekseni `numeric` ise başka: yerler sayılarına göre, sıralarıyla ve birbirlerinden ne kadar uzaklarsa o kadar aralıklı dizilir, eksen yeri olan yuvarlak sayılara işaretlenir ve bir işaret herhangi bir sayıda durur.

> **Marks.** A line at a value or at a place, and a band between two, are drawn with the series for them to be read by: a target, a limit, the weeks of a campaign. In a chart whose places are moments a mark stands at any moment, a row's or not. See `ChartMark`.
**İşaretler.** Bir değerdeki ya da bir yerdeki çizgi, ve ikisinin arasındaki bant, seriler onlara göre okunsun diye serilerle birlikte çizilir: bir hedef, bir sınır, bir kampanyanın haftaları. Yerleri an olan grafikte bir işaret herhangi bir anda durur, bir satırın anı olsun olmasın. Bkz. `ChartMark`.

> **Pointing at a place.** A pointer over the chart points at the place nearest it; a finger does by a tap, or drawn along the chart, and a tap on the place it points at lets go of it. With the keyboard the chart is one stop for Tab: the arrows along the chart go from place to place, Home and End to the first and the last, and Escape lets go. Where the tooltip tells the series apart, the arrows up and down go from one series' value to the next. The place is marked, the tooltip shown for it, and it is told to `state`. A press, Enter or Space on it calls `onSelect`.
**Bir yeri göstermek.** Grafiğin üstündeki imleç en yakın yeri gösterir; parmak bir dokunuşla ya da grafik boyunca sürüklenerek gösterir, gösterdiği yere bir dokunuş da onu bırakır. Klavyeyle grafik Tab için tek bir duraktır: grafik boyunca oklar yerden yere gider, Home ve End ilkine ve sonuncusuna, Escape bırakır. Tooltip serileri ayırıyorsa yukarı ve aşağı oklar bir serinin değerinden ötekine gider. Yer işaretlenir, tooltip onun için gösterilir ve `state`'e söylenir. Üstünde bir basış, Enter ya da Space `onSelect`'i çağırır.

> **To a screen reader** the chart is its `description`, then each place with the values the series have there, in the places' order, which a finger also finds by touching the chart; the legend's entries are switches. A chart of more than two hundred places is told by its description alone. What the keys go to is said as they go to it. Looked at closer, the chart says which part of it is in view, and what is out of view is not read.
**Ekran okuyucu için** grafik `description`'ıdır, sonra serilerin oradaki değerleriyle her yer, yerlerin sırasıyla; bir parmak da onları grafiğe dokunarak bulur. Lejantın kayıtları birer anahtardır. İki yüzden çok yeri olan bir grafik yalnızca açıklamasıyla anlatılır. Tuşların gittiği yer, gidildikçe söylenir. Yakından bakılan grafik hangi kısmının göründüğünü söyler; görünmeyen okunmaz.

> **Its size.** The chart is as wide as it is given room. A height on its modifier is the whole chart's, the legend's with it; given none, the plot is as tall as the chart's style says and a legend above or under it adds its own. The places that have no room to be written are left out by a rule, every second, every third: the chart's values stay where they are.
**Boyutu.** Grafik kendisine verilen yer kadar geniştir. Modifier'ındaki bir yükseklik grafiğin tamamınındır, lejantınki de içinde; verilmezse çizim alanı grafiğin stilinin söylediği kadar yüksektir ve üstündeki ya da altındaki bir lejant kendi yüksekliğini ekler. Yazılacak yeri olmayan yerler bir kuralla atlanır, her ikincisi, her üçüncüsü: grafiğin değerleri oldukları yerde kalır.

> In a language read from the right the places run from the right and the values are written at the right.
Sağdan sola yazılan bir dilde yerler sağdan başlar ve değerler sağda yazılır.

> the series, in the order they are drawn and listed: a later one is drawn over an earlier. Their keys tell them apart, and two with one key are refused.
seriler, çizildikleri ve listelendikleri sırayla: sonraki, öncekinin üstüne çizilir. Anahtarları onları ayırır ve aynı anahtarı taşıyan iki seri geri çevrilir.

> the chart's modifier. A height here is the chart's, the legend's with it.
grafiğin modifier'ı. Buradaki bir yükseklik grafiğindir, lejantınki de içinde.

> the axis of the places, under the chart, or beside it in a horizontal chart. `null` draws nothing of it.
yerlerin ekseni, grafiğin altında, yatay grafikte yanında. `null` ondan hiçbir şey çizmez.

> the axis of the values, beside the chart, or under it in a horizontal chart. `null` draws nothing of it.
değerlerin ekseni, grafiğin yanında, yatay grafikte altında. `null` ondan hiçbir şey çizmez.

> the second axis of the values, at the chart's other side, or over it in a horizontal chart: drawn where a series, or a mark at a value, is read by it, and not otherwise. `null` draws nothing of it, and what is read by it is set out by it all the same.
değerlerin ikinci ekseni, grafiğin öbür yanında, yatay grafikte üstünde: bir seri, ya da bir değerdeki bir işaret, onunla okunuyorsa çizilir, yoksa çizilmez. `null` ondan hiçbir şey çizmez; onunla okunan yine ona göre dizilir.

> the lines and the bands drawn in the plot besides the series.
serilerin yanında çizim alanına çizilen çizgiler ve bantlar.

> how the series of a stack stand on one another: as their values, or as their shares of the stack.
bir yığının serilerinin birbirinin üstünde nasıl durduğu: değerleri olarak ya da yığından aldıkları paylar olarak.

> which way the places go: along the chart's foot, as columns, or down its side, as horizontal bars, each name written across in the room of a line. Horizontal, a chart that is looked at closer moves up and down its places, and its navigator stands beside the plot.
yerlerin hangi yöne gittiği: grafiğin altı boyunca, sütunlar olarak, ya da yanından aşağı, yatay çubuklar olarak; her ad bir satırlık yerde yatay yazılır. Yakından bakılan yatay grafik yerlerinde yukarı ve aşağı gider, gezgin şeridi çizim alanının yanında durur.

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

> what the chart shows, in a few words, for a screen reader: the first thing it says of the chart. Left out, the chart is announced by the names of its series.
grafiğin ne gösterdiği, birkaç sözcükle, ekran okuyucu için: grafik hakkında söylediği ilk şey. Verilmezse grafik serilerinin adlarıyla duyurulur.

> called with the value that is pressed: the one pointed at, or of the series nearest the press where the place's values are pointed at together.
basılan değerle çağrılır: gösterilen değerle, ya da yerin değerleri birlikte gösteriliyorsa basışa en yakın serinin değeriyle.

> this chart's own geometry: the fields set here, with the theme's for the rest.
bu grafiğin kendi geometrisi: burada verilen alanlar, gerisi için temanınkiler.

> this chart's own colours, where they are not the theme's.
bu grafiğin kendi renkleri, temanınkiler olmadıkları yerde.

> the chart's automation key: the chart is `Chart_<tagKey>`, its plot `Chart_<tagKey>.Plot`, a place of it `Chart_<tagKey>.Point_<number>` counted from one, the legend's entry of a series `Chart_<tagKey>.Legend_<series' key>` and the tooltip `Chart_<tagKey>.Tooltip`. A press on a value is reported as a `Chart` `select` event with the series' key, and a press on a legend's entry as a `toggle` event with the key and whether the series is shown. Nothing of the values is reported.
grafiğin otomasyon anahtarı: grafik `Chart_<tagKey>`, çizim alanı `Chart_<tagKey>.Plot`, bir yeri, birden sayılarak, `Chart_<tagKey>.Point_<number>`, bir serinin lejant kaydı `Chart_<tagKey>.Legend_<series' key>` ve tooltip `Chart_<tagKey>.Tooltip` olur. Bir değere basış, serinin anahtarıyla bir `Chart` `select` olayı olarak, bir lejant kaydına basış da anahtarla ve serinin gösterilip gösterilmediğiyle bir `toggle` olayı olarak bildirilir. Değerlerden hiçbir şey bildirilmez.

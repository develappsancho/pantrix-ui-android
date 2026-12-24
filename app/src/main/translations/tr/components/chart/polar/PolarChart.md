# components/chart/polar/PolarChart.kt

> Bars set out round a middle, each as long from the middle out as its value, side by side or stacked, with a legend that takes series out and brings them back, a tooltip for the sector pointed at, and every sector reachable by keys and by a screen reader.
Bir orta çevresinde dizilen çubuklar, her biri ortadan dışarı değeri kadar uzun, yan yana ya da üst üste: serileri çıkarıp geri getiren bir lejant, gösterilen dilim için bir tooltip; her dilime tuşlarla ve ekran okuyucuyla ulaşılır.

> polar area, rose chart, nightingale, radial bar, coxcomb
kutupsal grafik, kutupsal alan, gül grafik, nightingale, dairesel çubuk

> A polar chart: bars set out round a middle, each as long from the middle out as its value: a rose. It suits what comes round again, the hours of a day, the months of a year, the points of a compass, and what is to be compared at a glance by how far each reaches.
Bir polar grafik: bir ortanın çevresine dizilmiş çubuklar, her biri ortadan dışarı değeri kadar uzun: bir gül. Dönüp gelen şeylere yakışır, günün saatleri, yılın ayları, pusulanın yönleri; ve hangisinin ne kadar uzandığı bir bakışta karşılaştırılacak olana.

> The chart is given its `series`, and each of them carries its own rows: the sector a row stands in and its value there. The chart sets out every sector any of them names, in the order they are first named, clockwise from twelve o'clock, each an equal part of the turn. The bars of several series stand side by side in a sector, and the series that name the same `stack` share one bar there. One axis of values goes out from the middle: from nought, unless the axis says otherwise, to a round number over the most of the values. Its rings are round, as the ends of the bars are that are read against them; with a `grid` of polygons they are straight from one sector's side to the next, and so are the bars' ends. With a `hole` the bars start from a ring, and the shortest of them still shows.
Grafiğe `series` verilir ve her biri kendi satırlarını taşır: bir satırın durduğu dilim ve oradaki değeri. Grafik, serilerden herhangi birinin adını verdiği her dilimi, ilk adlandırıldıkları sırayla, saat on ikiden başlayıp saat yönünde dizer; her biri turun eşit bir parçasıdır. Birkaç serinin çubukları bir dilimde yan yana durur ve aynı `stack`'in adını veren seriler orada tek bir çubuğu paylaşır. Tek bir değer ekseni ortadan dışarı gider: eksen başka söylemedikçe sıfırdan, değerlerin en büyüğünün üstündeki yuvarlak bir sayıya. Halkaları yuvarlaktır, onlara göre okunan çubukların uçları gibi; çokgenlerden bir `grid` ile bir dilimin kenarından ötekine düzdürler, çubukların uçları da öyle. Bir `hole` ile çubuklar bir halkadan başlar ve en kısası da görünür.

> Around the bars stand the parts a chart with places has, each given by what describes it and taken away by `null`: the two axes, the `legend`, which lists the series and takes one out of the chart when its entry is pressed, and the `tooltip`, which shows the values in the sector that is pointed at.
Çubukların çevresinde, yerleri olan bir grafiğin parçaları durur; her biri onu tarif eden değerle verilir ve `null` ile kaldırılır: iki eksen, serileri listeleyen ve kaydına basılınca bir seriyi grafikten çıkaran `legend` ve gösterilen dilimdeki değerleri gösteren `tooltip`.

> **Pointing at a sector.** A pointer over a sector points at it; a finger does by a tap, and a tap on the sector it points at lets go of it. With the keyboard the chart is one stop for Tab: the arrows go from sector to sector round the chart, and past the last to the first again, Home and End to the first and the last, and Escape lets go. Where the tooltip tells the series apart, the arrows up and down go from one series' bar to the next. The sector is shaded, the tooltip shown for it, and it is told to `state`. A press, Enter or Space on it calls `onSelect`.
**Bir dilimi göstermek.** Bir dilimin üstündeki imleç onu gösterir; parmak bir dokunuşla gösterir, gösterdiği dilime bir dokunuş da onu bırakır. Klavyeyle grafik Tab için tek bir duraktır: oklar grafiğin çevresinde dilimden dilime gider ve sonuncudan sonra yine ilkine; Home ve End ilkine ve sonuncusuna, Escape bırakır. Tooltip serileri ayırıyorsa yukarı ve aşağı oklar bir serinin çubuğundan ötekine gider. Dilim gölgelenir, tooltip onun için gösterilir ve `state`'e söylenir. Üstünde bir basış, Enter ya da Space `onSelect`'i çağırır.

> **To a screen reader** the chart is its `description`, then each sector with the values the series have there, in the sectors' order; the legend's entries are switches. What the keys go to is said as they go to it.
**Ekran okuyucu için** grafik `description`'ıdır, sonra serilerin oradaki değerleriyle her dilim, dilimlerin sırasıyla. Lejantın kayıtları birer anahtardır. Tuşların gittiği yer, gidildikçe söylenir.

> **Its size.** The chart is as wide as it is given room. A height on its modifier is the whole chart's, the legend's with it; given none, it is as tall as the chart's style says and a legend above or under it adds its own. The rose is the largest that has room in what the legend leaves, with the sectors' names about it.
**Boyutu.** Grafik kendisine verilen yer kadar geniştir. Modifier'ındaki bir yükseklik grafiğin tamamınındır, lejantınki de içinde; verilmezse grafik stilinin söylediği kadar yüksektir ve üstündeki ya da altındaki bir lejant kendi yüksekliğini ekler. Gül, dilimlerin adları çevresinde olmak üzere, lejanttan kalan yere sığan en büyüğüdür.

> The chart turns the same way in a language read from the right; its legend and its tooltip follow the reading direction.
Grafik sağdan okunan bir dilde de aynı yöne döner; lejantı ve tooltip'i okuma yönüne uyar.

> the series, in the order they are drawn and listed. Their keys tell them apart, and two with one key are refused.
seriler, çizildikleri ve listelendikleri sırayla. Anahtarları onları birbirinden ayırır; aynı anahtarlı iki seri reddedilir.

> the chart's modifier. A height here is the chart's, the legend's with it.
grafiğin modifier'ı. Buradaki bir yükseklik grafiğindir, lejantınki de içinde.

> how much of the chart's radius is cut out of its middle: nought for bars that start at the middle. No more than nine tenths.
grafiğin yarıçapının ne kadarının ortasından kesilip çıkarıldığı: ortadan başlayan çubuklar için sıfır. En çok onda dokuz.

> the sectors: whether their names are written about the chart (`labels`), how a name is written (`label`), and whether a line is drawn between one sector and the next (`line`). `null` draws nothing of them.
dilimler: adlarının grafiğin çevresine yazılıp yazılmadığı (`labels`), bir adın nasıl yazıldığı (`label`) ve bir dilim ile sonraki arasına çizgi çizilip çizilmediği (`line`). `null` onlardan hiçbir şey çizmez.

> the axis of the values, out from the chart's middle: its ends, about how many values it marks, how a value is written, whether the marked values are written (`labels`) and whether a ring is drawn at each (`grid`). It starts at nought unless `startFromZero` or `min` says otherwise. `null` draws nothing of it.
değerlerin ekseni, grafiğin ortasından dışarı: uçları, yaklaşık kaç değer işaretlediği, bir değerin nasıl yazıldığı, işaretli değerlerin yazılıp yazılmadığı (`labels`) ve her birinde bir halka çizilip çizilmediği (`grid`). `startFromZero` ya da `min` başka söylemedikçe sıfırdan başlar. `null` ondan hiçbir şey çizmez.

> how the rings are drawn: round, or straight from one side of a sector to the next, a web, whose bars end straight on its lines and are read against them. A chart of fewer than three sectors has round rings either way.
halkaların nasıl çizildiği: yuvarlak, ya da bir dilimin bir kenarından ötekine düz, bir ağ; ağın çubukları onun çizgilerinde düz biter ve onlara göre okunur. Üçten az dilimi olan grafiğin halkaları her iki durumda da yuvarlaktır.

> where the names of the series stand. `null` shows none.
serilerin adlarının durduğu yer. `null` hiç göstermez.

> what is shown for the sector that is pointed at. `null` shows none.
gösterilen dilim için gösterilen. `null` hiç göstermez.

> what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such button.
grafiği uygulamanın dışına PNG, SVG ya da PDF olarak çıkarmayı sağlayan şey: grafiğin üstündeki bir düğme onun o anki hâlinin dosyasını üretip verir (bkz. `ChartExport`). `null`, grafikte böyle bir düğme yoktur.

> what the chart shows while it has no value to draw, in the place of the theme's words for it ("No data"), which a screen reader is then not told either. `null` writes the words.
grafiğin çizecek değeri yokken gösterdiği şey: temanın bunun için yazdığı sözün ("Veri yok") yerine; o zaman ekran okuyucuya da o söz söylenmez. `null` sözü yazar.

> what the reader has hidden and what they point at: the chart's own where none is given.
okuyucunun gizledikleri ve gösterdiği yer: verilmezse grafiğin kendisininki.

> what the chart shows, in a few words, for a screen reader: the first thing it says of the chart. Left out, the chart is announced by the names of its series.
grafiğin ne gösterdiği, birkaç sözcükle, ekran okuyucu için: grafik hakkında söylediği ilk şey. Verilmezse grafik serilerinin adlarıyla duyurulur.

> called with the value that is pressed: the one pointed at, or of the series whose bar is nearest the press where the sector's values are pointed at together.
basılan değerle çağrılır: gösterilen değer, ya da dilimin değerleri birlikte gösteriliyorsa çubuğu basışa en yakın olan serinin değeri.

> this chart's own geometry: the fields set here, with the theme's for the rest.
bu grafiğin kendi geometrisi: burada verilen alanlar, gerisi için temanınkiler.

> this chart's own colours, where they are not the theme's.
bu grafiğin kendi renkleri, temanınkiler olmadıkları yerde.

> the chart's automation key: the chart is `PolarChart_<tagKey>`, its plot `PolarChart_<tagKey>.Plot`, a sector of it `PolarChart_<tagKey>.Point_<number>` counted from one, the legend's entry of a series `PolarChart_<tagKey>.Legend_<series' key>` and the tooltip `PolarChart_<tagKey>.Tooltip`. A press on a value is reported as a `PolarChart` `select` event with the series' key, and a press on a legend's entry as a `toggle` event with the key and whether the series is shown. Nothing of the values is reported.
grafiğin otomasyon anahtarı: grafik `PolarChart_<tagKey>`, çizim alanı `PolarChart_<tagKey>.Plot`, bir dilimi birden sayılarak `PolarChart_<tagKey>.Point_<number>`, bir serinin lejant kaydı `PolarChart_<tagKey>.Legend_<series' key>` ve tooltip `PolarChart_<tagKey>.Tooltip` olur. Bir değere basış, serinin anahtarıyla bir `PolarChart` `select` olayı olarak, bir lejant kaydına basış da anahtarla ve serinin gösterilip gösterilmediğiyle bir `toggle` olayı olarak bildirilir. Değerlerden hiçbir şey bildirilmez.

> One series of bars in a `PantrixPolarChart`: the rows it is read from, the sector each of them stands in and its value there.
Bir `PantrixPolarChart`'taki bir çubuk serisi: okunduğu satırlar, her birinin durduğu dilim ve oradaki değeri.

> `x` says which sector a row stands in: a name, a month, anything that is equal to itself; the chart writes it with its axis' `label`, and as it writes itself where that is left out. `y` is the row's value, and null where it has none: a row with no value has no bar. A value that is no number, or has no end, is taken as none.
`x` bir satırın hangi dilimde durduğunu söyler: bir ad, bir ay, kendine eşit olan herhangi bir şey; grafik onu ekseninin `label`'ıyla, o verilmemişse kendini yazdığı gibi yazar. `y` satırın değeridir, değeri yoksa null: değeri olmayan satırın çubuğu yoktur. Sayı olmayan ya da sonu olmayan bir değer yok sayılır.

> Two series are the same series where everything they were built from is the same, the two functions among them.
Kuruldukları her şey aynı olan iki seri, iki fonksiyon da dahil, aynı seridir.

> What tells the series from the others of its chart, and stays the same while its values change: what the legend keeps a hidden series by, what a selection names, and what an event reports. Written as a test tag's key is, in small letters and digits.
Seriyi grafiğinin öteki serilerinden ayıran ve değerleri değişirken aynı kalan şey: lejantın gizlenen seriyi onunla tuttuğu, bir seçimin adını verdiği ve bir olayın bildirdiği anahtar. Bir test etiketinin anahtarı gibi, küçük harflerle ve rakamlarla yazılır.

> What the series is called: in the legend, in the tooltip and to a screen reader.
Serinin adı: lejantta, tooltip'te ve ekran okuyucuda.

> The rows.
Satırlar.

> The sector a row stands in.
Bir satırın durduğu dilim.

> A row's value, or null where it has none.
Bir satırın değeri, yoksa null.

> The colour the series is drawn in. Left out, it is the theme's chart colour for its place among the series of the chart: the first of them for the first.
Serinin çizildiği renk. Verilmezse, grafiğin serileri arasındaki yerine düşen tema grafik rengidir: ilk seri için ilki.

> What the series is stacked with. The series that name the same stack share one bar in each sector, each further out than the one before it. Null, a series has a bar of its own beside the others'.
Serinin neyle yığıldığı. Aynı yığının adını veren seriler her dilimde tek bir çubuğu paylaşır, her biri bir öncekinin dışında. Null ise serinin ötekilerin yanında kendi çubuğu olur.

> The texture its bars are drawn with besides its colour. Null, none, and where the chart's patterns are on (`ChartStyle.patterns`), its turn by its place among the chart's series.
Çubuklarının renginin yanında çizildiği desen. Null ise hiçbiri; grafiğin desenleri açıksa (`ChartStyle.patterns`), grafiğin serileri arasındaki yerine göre sırasındaki desen.

> How much of its colour its bars are filled with: nought to one, all of it by default. Less lets the rings behind its bars show through them; the legend and the tooltip keep the whole colour.
Çubuklarının renginin ne kadarıyla doldurulduğu: sıfırdan bire, varsayılan olarak tamamı. Daha azı, çubuklarının arkasındaki halkaların içlerinden görünmesini sağlar; lejant ve tooltip rengin tamamını korur.

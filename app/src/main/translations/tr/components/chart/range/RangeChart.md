# components/chart/range/RangeChart.kt

> What lies between two values at each place, as a band between two lines or as a bar from the one to the other: the least and the most of a day, the bounds of a forecast. The short way to a chart of one range.
Her yerde iki değerin arasında kalan şey, iki çizgi arasında bir bant ya da birinden ötekine bir çubuk olarak: bir günün en azı ve en çoğu, bir tahminin sınırları. Tek bir aralığın grafiğinin kısa yolu.

> band chart, range bar, min max, error band, high low, floating bar
bant grafik, aralık çubuğu, en az en çok, hata bandı, yüksek düşük, yüzen çubuk

> A chart of what lies between two values at each place: the coldest and the warmest of a day, the least and the most a price went to, the hours a shift starts and ends at.
Her yerde iki değerin arasında kalanın grafiği: bir günün en soğuğu ve en sıcağı, bir fiyatın gördüğü en az ve en çok, bir vardiyanın başladığı ve bittiği saatler.

> It is a `PantrixChart` with one `RangeSeries`, written shorter: it does everything a chart does. As an Area the range is a band from place to place between two lines; as a Bar it is a bar at each place, from the one value to the other. A band with a line over it, a forecast within the bounds it is trusted within, or two ranges in one chart, is a `PantrixChart` given the series for it. Where the `orientation` is horizontal the places go down the chart's side, one under the other, and the ranges along it: the shifts of a timetable.
Tek bir `RangeSeries` taşıyan bir `PantrixChart`'tır, daha kısa yazılmış: bir grafiğin yaptığı her şeyi yapar. Area olarak aralık, iki çizginin arasında yerden yere giden bir banttır; Bar olarak her yerde bir değerden ötekine giden bir çubuk. Üstünde bir çizgi olan bir bant, güvenildiği sınırların içinde bir tahmin, ya da tek grafikte iki aralık, serileri verilmiş bir `PantrixChart`'tır. `orientation` yataysa yerler grafiğin yanından birbirinin altında aşağı dizilir, aralıklar boyunca uzanır: bir çizelgedeki vardiyalar gibi.

> Its axis of values does not start at nought unless the axis says so: nothing of a range stands on nought, and what is read is how far apart its two values are and where they lie. A row with no `low` or no `high` has neither.
Değer ekseni, eksen öyle söylemedikçe sıfırdan başlamaz: bir aralığın hiçbir yeri sıfırın üstünde durmaz; okunan, iki değerin birbirinden ne kadar uzak olduğu ve nerede durduklarıdır. `low`'u ya da `high`'ı olmayan satırın ikisi de yoktur.

> The tooltip and a screen reader are given both values with a dash between them. A press is handed the higher as the point's `value` and the lower as its `from`.
Tooltip'e ve ekran okuyucuya iki değer aralarında bir çizgiyle verilir. Bir basış, noktanın `value`'sunda üst değeri, `from`'unda alt değeri alır.

> the rows.
satırlar.

> where a row stands along the chart: a name, a day, anything that is equal to itself.
bir satırın grafik boyunca nerede durduğu: bir ad, bir gün, kendisine eşit olan herhangi bir şey.

> a row's lower value, or null where it has none.
bir satırın alt değeri, ya da yoksa null.

> a row's higher value, or null where it has none.
bir satırın üst değeri, ya da yoksa null.

> what the two values are of: what the tooltip calls them, and a screen reader the chart where it has no `description`.
iki değerin neyin değeri olduğu: tooltip'in onlara verdiği ad, ve `description`'ı olmayan grafiğin ekran okuyucudaki adı.

> the chart's modifier. A height here is the chart's.
grafiğin modifier'ı. Buradaki bir yükseklik grafiğindir.

> whether the range is a band from place to place or a bar at each place.
aralığın yerden yere giden bir bant mı, her yerde bir çubuk mu olduğu.

> how the two lines of a band go from a point to the next. A bar has no line.
bir bandın iki çizgisinin bir noktadan ötekine nasıl gittiği. Bir çubuğun çizgisi yoktur.

> whether the two lines of a band are drawn, or the tint between them alone.
bandın iki çizgisinin çizilip çizilmediği, ya da aralarındaki tonun tek başına kalıp kalmadığı.

> whether the two lines are drawn whole, in dashes or in dots. `null` draws them whole, and dashed where the chart's patterns are on (`ChartStyle.patterns`).
iki çizginin bütün mü, kesik mi, noktalı mı çizildiği. `null` onları bütün çizer; grafiğin desenleri açıksa (`ChartStyle.patterns`) kesik.

> the mark drawn on each point of the two lines. None by default.
iki çizginin her noktasına konan işaret. Verilmezse işaret yoktur.

> how much of the range's colour the tint between the lines has, from none to all of it. Left out, about a sixth.
çizgilerin arasındaki tonun aralığın renginden ne kadar aldığı, hiçten tamamına kadar. Verilmezse altıda biri kadar.

> the texture the band or the bars are drawn with besides their colour. `null` draws none, and where the chart's patterns are on, none too: a chart of one range has nothing to tell it from.
bandın ya da çubukların renklerinin yanında çizildiği desen. `null` hiçbirini çizmez; grafiğin desenleri açıkken de: tek aralıklı bir grafikte onu ayırt edecek başka bir şey yoktur.

> the colour the range is drawn in. Left out, it is the first of the chart's colours.
aralığın çizildiği renk. Verilmezse grafiğin renklerinin ilkidir.

> which way the places go: along the chart's foot, with the range up it, or down its side, with the range along it.
yerlerin hangi yöne gittiği: grafiğin altı boyunca, aralık yukarı doğru; ya da yanından aşağı, aralık grafik boyunca.

> the two values written at the range's ends, the higher over it and the lower under it, where they have room. `null` writes none.
aralığın uçlarına yazılan iki değer, üsttekisi üstüne ve alttakisi altına, yerleri olduğunda. `null` hiçbirini yazmaz.

> the axis of the places, under the chart, or beside it where the places go down its side. `null` draws nothing of it.
yerlerin ekseni, grafiğin altında, yerler yanından aşağı gidiyorsa yanında. `null` ondan hiçbir şey çizmez.

> the axis of the values, beside the chart, or under it where the places go down its side. `null` draws nothing of it.
değerlerin ekseni, grafiğin yanında, yerler yanından aşağı gidiyorsa altında. `null` ondan hiçbir şey çizmez.

> the lines and the bands drawn in the plot besides the range: a limit, a stretch of places.
aralığın yanında çizim alanına çizilen çizgiler ve bantlar: bir sınır, bir dizi yer.

> what is shown for the place that is pointed at. `null` shows none.
gösterilen yer için gösterilen şey. `null` hiç göstermez.

> what lets the reader look closer at a part of the places and move along the rest. `null`, which it is unless the chart is given one, shows all the places and no more.
okuyucunun yerlerin bir kısmına yakından bakmasını ve geri kalanı boyunca kaydırmasını sağlayan şey. Grafiğe verilmedikçe `null`'dır; `null` bütün yerleri gösterir, başka bir şey yapmaz.

> what lets the reader take the chart out of the app as a file: a picture, or a drawing that is sharp at any size. `null`, which it is unless the chart is given one, and the chart has no such button.
okuyucunun grafiği uygulamadan bir dosya olarak çıkarmasını sağlayan şey: bir resim, ya da her boyutta keskin bir çizim. Grafiğe verilmedikçe `null`'dır, ve grafiğin böyle bir düğmesi olmaz.

> what the chart shows in its plot while it has no value to draw, in the place of the theme's words for it ("No data"), which a screen reader is then not told either. `null` writes the words. A file the chart is exported as says them.
grafiğin çizecek değeri yokken çizim alanında gösterdiği şey: temanın bunun için yazdığı sözün ("Veri yok") yerine; o zaman ekran okuyucuya da o söz söylenmez. `null` sözü yazar. Grafiğin dışa aktarıldığı dosya sözü yazar.

> what the reader points at: the chart's own where none is given.
okuyucunun gösterdiği yer: verilmezse grafiğin kendisininki.

> what the chart shows, in a few words, for a screen reader.
grafiğin ne gösterdiği, birkaç sözcükle, ekran okuyucu için.

> called with the range that is pressed.
basılan aralıkla çağrılır.

> this chart's own geometry.
bu grafiğin kendi geometrisi.

> this chart's own colours, where they are not the theme's.
bu grafiğin kendi renkleri, temanınkiler olmadıkları yerde.

> the chart's automation key. The chart is tagged as the `PantrixChart` it is, `Chart_<tagKey>`, and its parts and events are that chart's; its one series has the key `range`.
grafiğin otomasyon anahtarı. Grafik, olduğu `PantrixChart` gibi etiketlenir, `Chart_<tagKey>`, ve parçaları ile olayları o grafiğinkilerdir; tek serisinin anahtarı `range`'dir.

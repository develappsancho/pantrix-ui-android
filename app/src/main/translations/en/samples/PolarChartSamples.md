# samples/PolarChartSamples.kt

> Günün saatleri
The hours of a day

> Bir mağazanın günün saatlerine göre ziyaretçisi, ikişer saatlik dilimlerle. Ortada bir boşluk var (`hole`): gece saatlerinin kısa çubukları da görünür.
A shop's visitors by the hour of the day, in parts of two hours. There is a hole in the middle (`hole`): the short bars of the night hours show too.

> Bir dilime dokun: dilim gölgelenir ve tooltip o saatlerin ziyaretçisini yazar.
Touch a sector: the sector is shaded and the tooltip writes the visitors of those hours.

> "Ziyaret"
"Visits"

> "Saatlere göre ziyaret"
"Visits by the hour"

> "Hafta içi"
"Weekdays"

> "Hafta sonu"
"Weekend"

> "Saatlere göre ziyaret, hafta içi ve hafta sonu"
"Visits by the hour, on weekdays and at the weekend"

> "Mağaza"
"Shop"

> "all"
"all"

> "İnternet"
"Online"

> "Saatlere göre ziyaret, mağaza ve internet"
"Visits by the hour, in the shop and online"

> "Hafta sonu, saatlere göre ziyaret"
"Visits by the hour at the weekend"

> "saatler"
"hours"

> Yan yana iki seri
Two series side by side

> Hafta içi ve hafta sonu, her dilimde yan yana: aynı saatlerde iki günün farkı okunur.
Weekdays and the weekend, side by side in each sector: the difference between the two at the same hours is read.

> Üst üste
Stacked

> Aynı `stack`'i söyleyen iki seri her dilimde tek bir çubuğu paylaşır: çubuğun tamamı toplamı, parçaları kimden geldiğini gösterir.
Two series that name the same `stack` share one bar in each sector: the whole bar shows the total, and its parts who it came from.

> Düz halkalar
Straight rings

> Düz halkalar (`RadialGrid.Polygon`): her halka bir dilimin kenarından ötekine düz, çubukların ucu da düz ve halkasının çizgisine oturur. Çubuklar renklerinin yüzde altmışıyla dolu (`fillAlpha`): arkalarındaki halkalar görünür.
Straight rings (`RadialGrid.Polygon`): each ring is straight from one side of a sector to the other, and the bars' ends are straight too and sit on their ring's line. The bars are filled with sixty per cent of their colour (`fillAlpha`): the rings behind them show.

> Kendi görünüşü
A look of its own

> Bir grafiğin kendi görünüşü: çubukların arası daha açık (`sliceGap`), dilimlerin arasında çizgi yok (`xAxis`'in `line`'ı) ve eksen dört değer işaretler (`yAxis`'in `ticks`'i). Verilmeyen alan temanınki kalır.
A chart's own look: more room between the bars (`sliceGap`), no lines between the sectors (the `line` of `xAxis`), and an axis that marks four values (the `ticks` of `yAxis`). A field that is not given stays the theme's.

> Dışa aktarma
Export

> `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet" onu Android'in yeni belge penceresiyle kaydettirir.
`export = ChartExport(...)` puts an export button over the chart: press it and choose the kind (PNG, SVG or PDF). The chart makes the file and hands it to `onExport`; below, its name and size show, and a PNG's picture, and "Save the file" has it saved through Android's window for a new document.

> Dosyada halkalar, saatler ve dilimler durur.
The file has the rings, the hours and the slices.

> Bir ortanın çevresine dizilmiş çubuklar: her biri ortadan dışarı, değeri kadar uzun. Dönüp gelen şeylere yakışır: günün saatleri, yılın ayları, pusulanın yönleri; ve hangisinin ne kadar uzandığı bir bakışta karşılaştırılacak olana.
Bars set out round a middle: each as long from the middle out as its value. It suits what comes round again: the hours of a day, the months of a year, the points of a compass; and what is to be compared at a glance by how far each reaches.

> Grafiğe serileri verilir; her `PolarSeries` kendi satırlarını taşır: satırın durduğu dilim (`x`) ve oradaki değeri (`y`). Dilimler, serilerin adlandırdığı sırayla, saat on ikiden başlayıp saat yönünde dizilir ve turdan eşit pay alır. Değer ekseni ortadan dışarı gider: sıfırdan değerlerin üstündeki yuvarlak bir sayıya.
The chart is given its series; each `PolarSeries` carries its own rows: the sector a row stands in (`x`) and its value there (`y`). The sectors are set out in the order the series name them, clockwise from twelve o'clock, each an equal part of the turn. The axis of values goes out from the middle: from nought to a round number over the values.

> **Yan yana ve üst üste.** Birkaç serinin çubukları bir dilimde yan yana durur; aynı `stack`'i söyleyen seriler orada tek bir çubuğu paylaşır, her biri bir öncekinin dışında.
**Side by side and stacked.** The bars of several series stand side by side in a sector; the series that name the same `stack` share one bar there, each further out than the one before it.

> **Ortadaki boşluk.** `hole` ile çubuklar bir halkadan başlar: en kısası da görünür. En çok yarıçapın onda dokuzu.
**The hole in the middle.** With `hole` the bars start from a ring: the shortest shows too. No more than nine tenths of the radius.

> **Halkalar.** Değer halkaları yuvarlaktır: çubukların ucu da öyledir ve onlara göre okunur. `grid = RadialGrid.Polygon` ile halkalar bir dilimin kenarından ötekine düz çizilir, çubukların ucu da düz olur. İşaretli değerler ilk dilimin başındaki çizginin üstüne, çubukların üzerine yazılır.
**Rings.** The value rings are round: so are the bars' ends, which are read against them. With `grid = RadialGrid.Polygon` the rings are drawn straight from one side of a sector to the other, and the bars' ends are straight too. The marked values are written over the line at the start of the first sector, over the bars.

> **Dolgu.** `fillAlpha`, bir serinin çubuklarının renginin ne kadarıyla doldurulacağını söyler: birden azında arkadaki halkalar görünür. Lejant ve tooltip rengin tamamını gösterir.
**Fill.** `fillAlpha` says how much of its colour a series' bars are filled with: under one, the rings behind show. The legend and the tooltip show the whole colour.

> **Eksenler.** `xAxis` dilimlerdir: adları (`labels`, `label`) ve aralarındaki çizgiler (`line`). `yAxis` değer eksenidir: uçları, işaretlenen değer sayısı, yazımı, değerler (`labels`) ve halkalar (`grid`).
**Axes.** `xAxis` is the sectors: their names (`labels`, `label`) and the lines between them (`line`). `yAxis` is the axis of values: its ends, how many values it marks, how they are written, the values (`labels`) and the rings (`grid`).

> **Gösterilen dilim.** Dokunulan dilim ya da bir fareyle üstüne gelinen dilim gölgelenir ve tooltip serilerin oradaki değerlerini yazar.
**The sector pointed at.** The sector that is touched, or the one a mouse comes over, is shaded, and the tooltip writes the values the series have there.

> **Klavye.** Takılı bir klavyede grafik Tab için tek duraktır: oklar dilimden dilime grafiğin çevresinde döner, sondan sonra başa gelir; Home ve End ilk ve son dilime gider, Escape bırakır, Enter ve boşluk gösterilen değere basar.
**Keyboard.** On a keyboard plugged in the chart is one stop for Tab: the arrows go from sector to sector round the chart, and after the last back to the first; Home and End go to the first and the last sector, Escape lets go, Enter and Space press the value that is pointed at.

> **Ekran okuyucu.** Grafik `description`'ını, ardından her dilimi serilerin oradaki değerleriyle söyler.
**Screen reader.** The chart says its `description`, then each sector with the values the series have there.

> **Yön.** Grafik sağdan sola okunan dilde de aynı yöne döner.
**Direction.** The chart turns the same way in a language read from right to left too.

> **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
**Export.** `export` puts a button over the chart: the chart is made, as it is on the screen and without the part that is pointed at or its tooltip, into a PNG, an SVG or a PDF file and handed to the app.

> **Otomasyon.** `PolarChart_<tagKey>`; çizim alanı `.Plot`, dilimler `.Point_<sıra>`, lejant kayıtları `.Legend_<seri>`, tooltip `.Tooltip`.
**Automation.** `PolarChart_<tagKey>`; the plot is `.Plot`, the sectors `.Point_<number>`, the legend's entries `.Legend_<series>`, the tooltip `.Tooltip`.

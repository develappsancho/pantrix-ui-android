# samples/LineChartSamples.kt

> Aynı satırlardan çizgiler
Lines from the same rows

> En yalın hâli: satırlar, satırın yerini veren `x` ve her seri için bir `ChartValue`. Seri, anahtarını ve adını alır; sondaki blok satırdan değerini okur.
At its plainest: the rows, the `x` that gives a row's place, and a `ChartValue` for each series. A series takes its key and its name; the block at the end reads its value from a row.

> Üç seri temanın ilk üç grafik rengini alır. Lejanttaki bir ada bas: seri çıkar, kalanlar renklerini korur.
Three series take the theme's first three chart colours. Press a name in the legend: its series goes, and the ones that stay keep their colours.

> "Arama"
"Search"

> "Doğrudan"
"Direct"

> "Sosyal"
"Social"

> "Haftanın günlerine göre ziyaretin üç kaynağı"
"Three sources of visits by day of the week"

> "Sayı ekseni"
"Numeric axis"

> "Yükseklik (m)"
"Height (m)"

> "${strings.decimal(it)} km"
"${strings.decimal(it)} km"

> "Zirve"
"Summit"

> "Bir yürüyüş yolunun, yol boyunca ölçülen yüksekliği"
"The height of a hiking trail, measured along the way"

> "Haftanın günlerine göre aramadan gelen ziyaret"
"Visits from search by day of the week"

> "Sipariş"
"Orders"

> "$it. gün"
"Day $it"

> "Son altmış günün günlük sipariş sayısı"
"The number of orders a day over the last sixty days"

> "${strings.decimal(it)} ziyaret"
"${strings.decimal(it)} visits"

> "Pzt"
"Mon"

> "Sal"
"Tue"

> "Çar"
"Wed"

> "Per"
"Thu"

> "Cum"
"Fri"

> "Cmt"
"Sat"

> "Paz"
"Sun"

> "Düz"
"Straight"

> "Yumuşak"
"Smooth"

> "Basamak"
"Step"

> "Önce"
"Before"

> "Sonra"
"After"

> "Sırayla"
"In order"

> "En büyük"
"Largest"

> "En son"
"Latest"

> Sayı ekseni
Numeric axis

> Bir yürüyüş yolunun yüksekliği, yol üzerinde düzensiz aralıklarla ölçülmüş: yerler kilometre olarak birer sayı. `xAxis = ChartAxis(numeric = true)` ile noktalar sayıları kadar aralıklı durur: 0,8 km ile 1,2 km birbirine yakın, 7,5 km ile 11 km uzak; eksen yuvarlak kilometrelere işaretlenir ve yazımını `format` verir. Zirvenin çizgisi 9,6 km'de, yuvarlak kilometrelerin arasında duruyor.
The height of a hiking trail, measured at uneven points along the way: the places are numbers, in kilometres. With `xAxis = ChartAxis(numeric = true)` the points stand as far apart as their numbers: 0.8 km and 1.2 km close together, 7.5 km and 11 km far apart; the axis is marked at round kilometres, written as `format` says. The summit's line stands at 9.6 km, between the round kilometres.

> Anahtarı kapat: sayılar birer ad olur ve eşit aralıklarla dizilir; yolun dikliği yanlış okunur.
Turn the switch off: the numbers become names, set out at even steps, and the trail's steepness reads wrong.

> Çizginin gidişi
How the line goes

> `curve` çizginin bir noktadan ötekine nasıl gittiğini söyler. `Linear` düz gider. `Smooth` noktalardan yuvarlak geçer ama onların arasında kalır: bir tepe ya da çukur uydurmaz. Basamaklı olanlar değeri bir noktadan ötekine düz taşır: `StepAfter` değer değişene kadar yerinde durur, bir stok ya da bir fiyat gibi; `StepBefore` bir sonraki değere önceden geçer; `Step` ikisinin ortasında basamak atar.
`curve` says how the line goes from one point to the next. `Linear` goes straight. `Smooth` goes round through the points but stays between them: it makes up no peak or dip. The stepped ones carry a value level from one point to the next: `StepAfter` holds until the value changes, like a stock or a price; `StepBefore` goes to the next value ahead of it; `Step` steps halfway between the two.

> Renkten fazlasıyla ayrılan seriler
Series told apart by more than colour

> Renk tek başına her okuyucuya yetmez: kırmızıyla yeşili ayırmayan bir göze, siyah beyaz bir çıktıya, çok serili bir grafiğe. Burada her seri renginden fazlasıyla da ayrılıyor: biri düz çizgi ve daire, biri kesik çizgi ve kare, biri noktalı çizgi ve üçgen.
Colour alone is not enough for every reader: for an eye that does not tell red from green, for a black and white printout, for a chart of many series. Here each series is told apart by more than its colour too: one is a solid line with circles, one a dashed line with squares, one a dotted line with triangles.

> Aynı örnek lejantta ve tooltip'te de durur: seri orada da çizgisiyle ve şekliyle tanınır.
The same sample stands in the legend and in the tooltip: a series is known there too by its line and its shape.

> Hangi değer önce yazılır
Which value is written first

> İki ayın günlük siparişleri, değerleriyle. Her günün etiketine yer yok: önce yazılan yerini alır, onun üstüne gelecek olan atlanır. Hangisinin önce yazılacağını etiketlerin `priority`'si söyler.
Two months of daily orders, with their values. Not every day has room for its label: the one written first takes its place, and one that would stand on it is left out. Which are written first is for the labels' `priority` to say.

> Düğmelerden birini seç: "Sırayla" ilk günden başlar ve iki zirvenin değeri komşularının arasında kaybolabilir; "En büyük" en yüksek değerden aşağı iner, zirveler hep okunur; "En son" son günden geriye gider, bugünün değeri hep oradadır.
Choose one of the buttons: "In order" starts at the first day, and the values of the two peaks may be lost among their neighbours; "Largest" goes down from the highest value, and the peaks are always read; "Latest" goes back from the last day, and today's value is always there.

> Eksensiz, küçük bir çizgi
A small line with no axes

> Bir kartın köşesindeki küçük bir çizgi: eksenleri ve lejantı yok (`null`), yüksekliği altmış dp. Değerleri yine yerinde durur: parmakla gösterilen günün değeri tooltip'te okunur, TalkBack günleri tek tek söyler.
A small line in the corner of a card: it has no axes and no legend (`null`), and is sixty dp tall. Its values are still in place: the value of the day pointed at with a finger is read in the tooltip, and TalkBack says the days one by one.

> Ekseni olmayan grafik, değerlerinin nasıl yazılacağını tooltip'ine söyler (`ChartTooltip.format`): burada sayının ardına neyin sayısı olduğu ekleniyor.
A chart with no axis tells its tooltip how its values are written (`ChartTooltip.format`): here what the number counts is added after the number.

> Bir kez verilen satırlardan bir çizgi grafiği: satırlardan okunan her değer (`values`) için bir çizgi, satırların adını verdiği yerler (`x`) boyunca.
A line chart of rows that are given once: a line for each value read from the rows (`values`), along the places the rows name (`x`).

> Serilerinin hepsi çizgi olan ve hepsi aynı satırlardan okunan bir `PantrixChart`'ın kısa yazılışıdır: bir grafiğin yaptığı her şeyi yapar. Eksenler, lejant, tooltip, durum, klavye ve ekran okuyucu "Chart" sayfasında anlatıldığı gibidir.
It is the short way of writing a `PantrixChart` whose series are all lines and all read from the same rows: it does everything a chart does. The axes, the legend, the tooltip, the state, the keyboard and the screen reader are as told on the "Chart" page.

> **Satırlar ve değerler.** `data` satırları, `x` bir satırın yerini verir. Her `ChartValue` bir seridir: anahtarı, adı ve satırdan değerini okuyan fonksiyonu.
**Rows and values.** `data` gives the rows, `x` a row's place. Each `ChartValue` is a series: its key, its name and the function that reads its value from a row.

> **Çizginin gidişi.** `curve` çizginin bir noktadan ötekine nasıl gittiğini söyler: düz, yumuşak ya da basamaklı. Yumuşak çizgi iki noktanın arasında kalır; değerlerin sahip olmadığı bir tepe ya da çukur göstermez.
**How the line goes.** `curve` says how the line goes from one point to the next: straight, smooth or stepped. A smooth line stays between two points; it shows no peak or dip that the values do not have.

> **Renkten fazlası.** Bir serinin `dash`'i çizgisini kesik ya da noktalı çizer, `marker`'ı noktalarına bir şekil koyar. İkisi de lejantta ve tooltip'te serinin örneğinde görünür.
**More than colour.** A series' `dash` draws its line in dashes or in dots, and its `marker` puts a shape on its points. Both show in the series' sample in the legend and in the tooltip.

> **Eksik değerler.** `missing`, değeri olmayan satırda çizginin ne yapacağını söyler: keser, birleştirir ya da sıfır sayar.
**Missing values.** `missing` says what the line does at a row that has no value: it breaks, connects, or counts it as zero.

> **Sayı ekseni.** Yerler sayıysa ve `xAxis = ChartAxis(numeric = true)` ise noktalar sayıları kadar aralıklı durur ve eksen yuvarlak sayılara işaretlenir; verilmezse sayılar da birer addır, eşit aralıklarla dizilir.
**Numeric axis.** Where the places are numbers and `xAxis = ChartAxis(numeric = true)`, the points stand as far apart as their numbers and the axis is marked at round numbers; otherwise numbers are names too, set out at even steps.

> **Değer etiketleri ve işaretler.** `labels` değerleri noktaların üstüne yazar; hepsine yer yoksa hangilerinin önce yazılacağını `priority` söyler. `marks` bir hedef çizgisini ya da bir aralığın bandını çizer.
**Value labels and marks.** `labels` writes the values over the points; where not all of them have room, `priority` says which are written first. `marks` draws a target line or the band of a range.

> **Ne zaman `PantrixChart`.** Serileri farklı listelerden gelen, farklı türden olan ya da ikinci bir eksenle okunan bir grafik için: her seri kendi `LineSeries`'ini alır.
**When `PantrixChart`.** For a chart whose series come from different lists, are of different kinds or are read by a second axis: each series takes its own `LineSeries`.

> **Otomasyon.** Grafik, olduğu `PantrixChart` gibi etiketlenir: `Chart_<tagKey>`.
**Automation.** The chart is tagged as the `PantrixChart` it is: `Chart_<tagKey>`.

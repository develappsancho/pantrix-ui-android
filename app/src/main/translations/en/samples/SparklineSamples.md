# samples/SparklineSamples.kt

> Bir sayının yanında
Beside a number

> En yalın hâli: bir sayının yanında, o sayının son on iki haftadaki gidişi. Sayı ve adı yanında yazdığı için gidişin ekran okuyucuya ayrıca söyleyeceği bir şey yok (`contentDescription = null`).
At its plainest: beside a number, the run of that number over the last twelve weeks. Since the number and its name are written beside it, the run has nothing more to say to a screen reader (`contentDescription = null`).

> "Ziyaret"
"Visits"

> "Ziyaretler, çizgi"
"Visits, line"

> "Ziyaretler, alan"
"Visits, area"

> "Ziyaretler, çubuk"
"Visits, bars"

> "Eksik haftalarıyla ölçüm"
"A measure with missing weeks"

> "Aylık kâr ve zarar"
"Monthly profit and loss"

> "Yükselen ziyaretler"
"Rising visits"

> "Düşen ziyaretler"
"Falling visits"

> "Bugünün sıcaklığı"
"Today's temperature"

> "Bugünün sıcaklığı, basamaklı"
"Today's temperature, in steps"

> "Bu haftanın siparişleri"
"This week's orders"

> "Sunucu A"
"Server A"

> "quiet"
"quiet"

> "Sunucu B"
"Server B"

> "busy"
"busy"

> "$name, işlemci kullanımı"
"$name, processor use"

> "Son on iki haftanın ziyareti"
"Visits of the last twelve weeks"

> "ziyaret"
"visits"

> Çizgi, alan, çubuk
Line, area, bars

> Aynı değerler üç türde: çizgi, altı dolu çizgi ve çubuklar. Çubuklar sıfırdan başlar; çizgi en az değerden.
The same values in three kinds: a line, a line filled under it, and bars. Bars start at nought; a line at the least value.

> Eksik değerler ve sıfırın altı
Missing values and under nought

> Ölçüm gelmeyen haftalar (`null`) çizgide bir boşluktur; öncesi ve sonrası olmayan tek değer bir noktadır. Sıfırın altına inen değerlerin çubukları sıfırdan aşağı iner.
The weeks with no measure (`null`) are a gap in the line; a single value with none before it and none after it is a dot. The bars of values under nought go down from nought.

> Kendi boyutun ve rengin
Your own size and colour

> Boyutu modifier verir, rengi `color`: yükselen bir gidiş başarı renginde, düşen bir gidiş tehlike renginde, daha geniş bir yerde.
The modifier gives the size, `color` the colour: a rising run in the success colour, a falling one in the danger colour, in a wider room.

> Eğri, son değer ve hedef
Curve, last value and target

> `curve` çizginin bir değerden ötekine nasıl gittiğini söyler: `Smooth` değerlerin dışına taşmadan yuvarlar, `StepAfter` her değeri bir sonrakine kadar tutar. `markLast = true` son değeri bir noktayla işaretler; çubuklarda son çubuk tam renkte, ötekiler daha soluk çizilir. `reference` arkaya kesikli bir çizgi çizer: burada sıcaklıkta 20 derece, siparişte günlük hedef.
`curve` says how the line goes from one value to the next: `Smooth` rounds it without going past the values, `StepAfter` holds each value until the next. `markLast = true` marks the last value with a dot; on bars the last bar is drawn in full colour and the others fainter. `reference` draws a dashed line behind: here 20 degrees for the temperature, and the daily target for the orders.

> Ortak ölçek ve kendi stili
A shared scale and your own style

> `min` ve `max` yüksekliğin uçlarını verir: iki sunucunun işlemci kullanımı aynı ölçekte, sıfırdan yüze. Biri az çalışıyor, öteki dolu; uçlar verilmeseydi her çizgi kendi değerleriyle eşiğin arasına yayılır, ikisi yan yana karşılaştırılamazdı. Kesikli çizgi ikisinde de yüzde seksendeki uyarı eşiği (`reference`). `style` çizgiyi kalınlaştırır, son değerin noktasını büyütür.
`min` and `max` give the ends of the height: two servers' processor use on one scale, from nought to a hundred. One is barely working, the other is full; with no ends given each line would spread between its own values and the threshold, and the two could not be compared side by side. The dashed line in both is the warning threshold at eighty percent (`reference`). `style` makes the line thicker and the last value's dot larger.

> Dışa aktarma
Export

> `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet" onu Android'in yeni belge penceresiyle kaydettirir.
`export = ChartExport(...)` puts an export button over the chart: press it and choose the kind (PNG, SVG or PDF). The chart makes the file and hands it to `onExport`; below, its name and size show, and a PNG's picture, and "Save the file" has it saved through Android's window for a new document.

> Küçük bir çizgi de dışa aktarılır: düğme çizginin üstünde durur, dosya yalnızca çizgidir.
A small line is exported too: the button stands over the line, and the file is the line alone.

> Bir sayının gidişi, bir sözcüğün yerinde: ait olduğu sayının yanında durur. Ekseni, lejantı ve gösterilecek bir yeri yoktur: sayının ne yöne gittiğini gösterir, gerisini bir grafik gösterir.
The run of a number in the room of a word: it stands beside the number it belongs to. It has no axes, no legend and nothing to point at: it shows which way the number has gone, and a chart shows the rest.

> **Değerler.** Değerler satırın başından sonuna eşit adımlarla dizilir. Çizgi ve alan, değerlerin en azı ile en çoğu arasında çizilir: gidiş, sahip olduğu yüksekliği doldurur. Çubuklar sıfırdan çizilir.
**Values.** The values are set out at even steps from the start of the line to its end. A line and an area are drawn between the least and the most of the values: the run fills the height it has. Bars are drawn from nought.

> **Uçlar.** `min` yüksekliğin dibindeki, `max` tepesindeki değerdir: birkaç gidiş aynı ölçekte okunur. Uçların dışında kalan değer kutunun kenarında kesilir. Verilmeyen uç değerlerden ve referans çizgisinden gelir.
**Ends.** `min` is the value at the foot of the height and `max` the one at its top: several runs read on one scale. A value past the ends is cut off at the box's edge. An end not given comes from the values and the reference line.

> **Eğri.** `curve` çizginin ve alanın bir değerden ötekine nasıl gittiğini söyler (`ChartCurve`): düz, değerlerin dışına taşmadan yuvarlak ya da basamaklı. Çubukların eğrisi yoktur.
**Curve.** `curve` says how a line and an area go from one value to the next (`ChartCurve`): straight, rounded without going past the values, or in steps. Bars have no curve.

> **Son değer.** `markLast = true` son değeri işaretler: çizgide ve alanda bir nokta, çubuklarda son çubuk tam renkte, ötekiler daha soluk. Son değer, sayı olan son değerdir.
**Last value.** `markLast = true` marks the last value: a dot on a line and an area, and on bars the last bar in full colour and the others fainter. The last value is the last one that is a number.

> **Referans çizgisi.** `reference` değerlerin arkasına, grafiklerin yazı renginde kesikli bir çizgi çizer: bir hedef ya da gidişin başladığı yer.
**Reference line.** `reference` draws a dashed line behind the values, in the colour charts write in: a target, or where the run began.

> **Stil.** `style` temanın ölçülerinin üstüne konur: çizginin kalınlığı (`lineWidth`), çubukların arası (`barGap`), son değerin noktası (`markerSize`), referans çizgisinin kalınlığı (`markLineWidth`).
**Style.** `style` goes over the theme's sizes: the line's width (`lineWidth`), the gap between bars (`barGap`), the last value's dot (`markerSize`) and the reference line's width (`markLineWidth`).

> **Tür.** `SparklineKind.Line` bir çizgi, `Area` altı soluk dolu bir çizgi, `Bar` her değer için bir çubuktur.
**Kind.** `SparklineKind.Line` is a line, `Area` a line faintly filled under it, `Bar` a bar for each value.

> **Eksik değer.** `null` olan ya da sayı olmayan değer çizgide bir boşluk, çubuklarda boş bir yerdir.
**A missing value.** A value that is `null`, or no number, is a gap in a line and an empty place among bars.

> **Boyut ve renk.** Modifier başka söylemedikçe 96dp genişliğinde ve 32dp yüksekliğindedir; `color` ile, verilmezse temanın ilk grafik rengiyle çizilir.
**Size and colour.** It is 96dp wide and 32dp tall unless the modifier says otherwise; it is drawn in `color`, or else in the theme's first chart colour.

> **Ekran okuyucu.** `contentDescription` verilirse o adla bir resimdir; verilmezse hiç okunmaz: aynı şeyi söyleyen bir sayının yanındaki gidiş için uygun olan budur.
**Screen reader.** With a `contentDescription` it is a picture of that name; with none it is not read at all: that suits a run beside a number that says the same.

> **Yön.** Sağdan sola okunan dilde ilk değer sağda durur.
**Direction.** In a language read from right to left the first value stands at the right.

> **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
**Export.** `export` puts a button over the chart: the chart is made, as it is on the screen and without the part that is pointed at or its tooltip, into a PNG, an SVG or a PDF file and handed to the app.

> **Otomasyon.** `Sparkline_<tagKey>`.
**Automation.** `Sparkline_<tagKey>`.

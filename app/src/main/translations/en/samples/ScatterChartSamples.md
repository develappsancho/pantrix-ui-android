# samples/ScatterChartSamples.kt

> İki değer, iki grup
Two values, two groups

> Bir kafenin elli günü: günün sıcaklığı ve o gün satılan soğuk içecek. Hafta içi ve hafta sonu ayrı seriler; noktalar sıcaklıkla birlikte yukarı gidiyor, hafta sonları daha da yukarıda.
Fifty days of a café: the day's temperature and the cold drinks sold that day. Weekdays and weekends are separate series; the points go up with the temperature, and the weekends higher still.

> Bir noktaya dokun: tooltip günün iki değerini eksenlerin başlıklarıyla yazar. Lejanttaki bir kayda basmak o seriyi grafikten çıkarır.
Touch a point: the tooltip writes the day's two values under the titles of the axes. Pressing an entry of the legend takes that series out of the chart.

> "Hafta içi"
"Weekdays"

> "Hafta sonu"
"Weekend"

> "Sıcaklık (°C)"
"Temperature (°C)"

> "Soğuk içecek"
"Cold drinks"

> "Sıcaklığa göre satılan soğuk içecek"
"Cold drinks sold by temperature"

> "Ürünler"
"Products"

> "Fiyat"
"Price"

> "Puan"
"Rating"

> "Satış"
"Sales"

> "${strings.decimal(it)} adet"
"${strings.decimal(it)} sold"

> "Ürünlerin fiyatı, puanı ve satışı"
"Price, rating and sales of the products"

> "Günler"
"Days"

> "Sıcak günler"
"Hot days"

> "Hedef"
"Target"

> "Ortalama"
"Average"

> "Sıcaklığa göre satılan soğuk içecek, hedefle birlikte"
"Cold drinks sold by temperature, with the target"

> "Sıcak içecek"
"Hot drinks"

> "Yiyecek"
"Food"

> "Sıcaklığa göre üç ürün grubunun satışı"
"Sales of three groups of products by temperature"

> "${point.label}: ${products[point.x as Int].sold} adet"
"${point.label}: ${products[point.x as Int].sold} sold"

> "soguk-icecek"
"cold-drinks"

> "Kulaklık"
"Headset"

> "Klavye"
"Keyboard"

> "Fare"
"Mouse"

> "Monitör"
"Monitor"

> "Web kamerası"
"Webcam"

> "Hoparlör"
"Speaker"

> "Mikrofon"
"Microphone"

> "Şarj aleti"
"Charger"

> "Kablo"
"Cable"

> "Tablet kalemi"
"Tablet pen"

> "Laptop standı"
"Laptop stand"

> "Harici disk"
"External disk"

> Balonlar
Bubbles

> Bir mağazanın ürünleri: fiyatı, puanı ve, balonun büyüklüğü olarak, ay içinde satılan adet. Her nokta ürünün adıyla anılıyor (`label`); `sizeAxis` büyüklüğün ne olduğunu söylüyor.
The products of a shop: price, rating and, as the bubble's size, how many were sold in the month. Each point goes by the product's name (`label`); `sizeAxis` says what the size is.

> Alan değere göre büyür: iki katı satan ürünün balonu iki katı alan kaplar, iki katı genişlik değil. Üst üste gelen balonların altındaki görünsün diye balonlar yarı saydam çizilir.
The area grows with the value: the bubble of a product that sold twice as many takes twice the area, not twice the width. Bubbles are drawn half transparent, so that one under another shows through.

> Çizgiler ve bantlar
Lines and bands

> Noktaları okumaya yardım eden işaretler: ortalama sıcaklıkta bir çizgi, günün hedefinde bir çizgi ve en sıcak günlerin üstünde bir bant. Bir işaretin `x`'i burada bir yer adı değil, grafik boyunca uzanan eksenin bir değeridir.
Marks that help read the points: a line at the average temperature, a line at the day's target, and a band over the hottest days. A mark's `x` is here not the name of a place but a value of the axis along the chart.

> Biçimle ayırmak
Telling series apart by shape

> Seriler yalnızca renkle değil biçimle de ayrılır: her seri kendi işaretiyle çizilir (`marker`). Renkleri ayırt edemeyen biri için de, siyah beyaz bir çıktıda da okunur.
Series are told apart by shape as well as by colour: each is drawn with its own mark (`marker`). It reads for someone who cannot tell the colours apart, and on a black and white print.

> Bir noktaya basmak
Pressing a point

> `onSelect`, basılan noktayı verir: `x`'i satırın serisindeki yeridir, `label`'ı noktanın adı. Bir balona bas ya da klavyeyle bir balona gidip Enter'a bas, kartın altındaki satır basılan ürünü yazar.
`onSelect` gives the point that is pressed: its `x` is the row's place in its series, its `label` the point's name. Press a bubble, or go to one with the keyboard and press Enter, and the line under the card writes the product that was pressed.

> Dışa aktarma
Export

> `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet" onu Android'in yeni belge penceresiyle kaydettirir.
`export = ChartExport(...)` puts an export button over the chart: press it and choose the kind (PNG, SVG or PDF). The chart makes the file and hands it to `onExport`; below, its name and size show, and a PNG's picture, and "Save the file" has it saved through Android's window for a new document.

> Dosyada eksenler, noktalar ve altında lejant durur; gösterilen nokta ve tooltip'i dosyada yoktur.
The file has the axes, the points and the legend under them; the point that is pointed at and its tooltip are not in it.

> Yakınlaşma
Looking closer

> `zoom = ChartZoom()` iki değere birden yakından bakmayı sağlar: iki parmak ve Ctrl ile fare tekerleği aralarındaki noktaya, takılı bir klavyede artı ve eksi gösterilen noktaya, düğmeler ortaya yakınlaşır. Sürükleme görüneni her yöne taşır; oklarla gidilen nokta görünüre gelir.
`zoom = ChartZoom()` lets the reader look closer at both values at once: two fingers and a mouse wheel with Ctrl look closer about the point between them, plus and minus on a keyboard plugged in about the point that is pointed at, and the buttons about the middle. A drag moves what is in view every way; the point the arrows go to comes into view.

> İki eksen görünen değerler için yeniden işaretlenir, çizim alanının kenarlarının dışı kesilir. Yataydaki kısım `state.window`, dikeydeki `state.valueWindow`'dur.
Both axes are marked anew for the values in view, and what lies past the plot's edges is cut off. The part across is `state.window`, the part up `state.valueWindow`.

> İki değere göre dizilmiş noktalar: biri grafik boyunca, öteki yukarı doğru. İki şeyin birlikte nasıl gittiğini gösterir: sıcaklık arttıkça satış artıyor mu, fiyatı yüksek olanın puanı da yüksek mi. Her noktaya üçüncü bir değerle bir büyüklük verilirse bir balon grafiği olur.
Points set out by two values: one along the chart, the other up it. It shows how two things go together: do sales rise with the temperature, does what costs more rate higher too. Give each point a size by a third value and it is a bubble chart.

> Grafiğe serileri verilir; her `ScatterSeries` kendi satırlarını taşır: satırın boyuna yeri (`x`), yukarı yeri (`y`) ve, balonlar için, büyüklüğü (`size`). İki eksen de değer eksenidir: her biri değerlerinin altındaki yuvarlak bir sayıdan üstündekine gider ve aradaki yuvarlak değerleri işaretler.
The chart is given its series; each `ScatterSeries` carries its own rows: where a row stands along the chart (`x`), where up it (`y`) and, for bubbles, how large it is (`size`). Both axes are of values: each goes from a round number under its values to one over them, and marks the round values between.

> **Balonlar.** `size` verilen serinin noktaları balondur. Bir balonun alanı, büyüklüğünün grafikteki en büyük büyüklüğe oranı kadardır: iki katı değer iki katı alan. En küçük ve en büyük balonun ölçüsü grafik stilindedir (`bubbleMinSize`, `bubbleMaxSize`). Balonlu grafik, eksenlerinin uçlarında en büyük balona yer bırakır.
**Bubbles.** The points of a series that is given `size` are bubbles. A bubble's area is as much as its size is of the largest size in the chart: twice the value, twice the area. How large the smallest and the largest bubble are is in the chart's style (`bubbleMinSize`, `bubbleMaxSize`). A chart with bubbles keeps room for the largest at the ends of its axes.

> **Noktanın adı.** `label`, bir noktanın ne diye anıldığını söyler: bir ülke, bir ürün. Tooltip'in başlığı ve ekran okuyucunun söylediği odur.
**A point's name.** `label` says what a point is called: a country, a product. It is the tooltip's heading and what a screen reader says.

> **Eksenler.** `xAxis` ve `yAxis`, eksenli grafiğin `ChartAxis`'idir: başlık, biçim, uçlar, kılavuz çizgileri. Başlıklar tooltip'te değerlerin adı olur. `sizeAxis` büyüklüğün adını (`title`), yazımını (`format`) ve en büyük balonun karşıladığı değeri (`max`) söyler; ondan bir şey çizilmez.
**Axes.** `xAxis` and `yAxis` are the `ChartAxis` of a chart with places: title, format, ends, grid lines. The titles are what the values are called in the tooltip. `sizeAxis` says what the size is called (`title`), how it is written (`format`) and the value the largest bubble stands for (`max`); nothing of it is drawn.

> **İşaretler.** `marks` ile bir değerde çizgi ya da iki değer arasında bant çizilir; burada bir işaretin `x`'i grafik boyunca uzanan eksenin bir değeridir.
**Marks.** `marks` draws a line at a value or a band between two; here a mark's `x` is a value of the axis along the chart.

> **Gösterilen nokta.** Parmakla dokunulan ya da bir farenin altındaki ya da yakınındaki nokta gösterilir: çevresinde bir halka, içinden geçen iki çizgi ve değerlerini yazan tooltip. Üst üste duran noktalardan en küçüğü gösterilir.
**The point pointed at.** The point touched by a finger, or the one under or near a mouse, is pointed at: a ring about it, two lines through it and the tooltip that writes its values. Of points that lie on one another, the smallest is pointed at.

> **Klavye.** Takılı bir klavyede grafik Tab için tek duraktır: sağ ve sol oklar serinin noktaları arasında grafik boyunca gider, yukarı ve aşağı oklar önceki ve sonraki seriye geçer, Home ve End serinin ilk ve son noktasına gider, Escape bırakır, Enter ve boşluk gösterilen noktaya basar.
**Keyboard.** On a keyboard plugged in the chart is one stop for Tab: the right and left arrows go along the chart between the points of a series, the up and down arrows to the series before and after, Home and End to the series' first and last point, Escape lets go, Enter and Space press the point that is pointed at.

> **Durum ve basmak.** Gösterilen nokta `ChartState`'te, `x`'i satırın serisindeki yeri ve `series`'i serinin anahtarı olan bir seçim olarak durur. `onSelect` basılan noktayı aynı yerle verir.
**State and pressing.** The point that is pointed at is kept in `ChartState`, as a selection whose `x` is the row's place in its series and whose `series` is the series' key. `onSelect` gives the pressed point with the same place.

> **Ekran okuyucu.** Grafik `description`'ını, ardından seri seri her noktayı adı ve değerleriyle söyler. İki yüzden çok noktası olan grafik yalnızca açıklamasıyla anlatılır.
**Screen reader.** The chart says its `description`, then each point, series by series, with its name and its values. A chart of more than two hundred points is told by its description alone.

> **Yön.** Sağdan sola okunan dilde boyuna değerler sağdan başlar, yukarı değerler sağa yazılır.
**Direction.** In a language read from right to left the values along the chart start from the right, and those up it are written at the right.

> **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
**Export.** `export` puts a button over the chart: the chart is made, as it is on the screen and without the part that is pointed at or its tooltip, into a PNG, an SVG or a PDF file and handed to the app.

> **Yakınlaşma.** `zoom` ile iki değere birden yakından bakılır: iki parmak, Ctrl ile fare tekerleği, artı ve eksi tuşları ve düğmeler yakınlaşır; sürükleme görüneni her yöne taşır.
**Zoom.** With `zoom` the reader looks closer at both values at once: two fingers, a mouse wheel with Ctrl, the plus and minus keys and the buttons look closer; a drag moves what is in view every way.

> **Otomasyon.** `ScatterChart_<tagKey>`; çizim alanı `.Plot`, noktalar `.Point_<seri>_<sıra>`, lejant kayıtları `.Legend_<seri>`, tooltip `.Tooltip`.
**Automation.** `ScatterChart_<tagKey>`; the plot is `.Plot`, the points `.Point_<series>_<number>`, the legend's entries `.Legend_<series>`, the tooltip `.Tooltip`.

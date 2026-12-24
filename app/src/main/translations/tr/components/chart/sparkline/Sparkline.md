# components/chart/sparkline/Sparkline.kt

> The run of a number in the room of a word, as a line, an area or bars, with no axes and nothing to point at.
Bir sayının seyri, bir sözcük kadar yerde, bir çizgi, bir alan ya da çubuklar olarak; eksensiz ve gösterilecek bir şeyi olmadan.

> mini chart, inline chart, trend line, microchart, word-sized chart
mini grafik, satır içi grafik, eğilim çizgisi, küçük grafik, sözcük boyutunda grafik

> A sparkline: the run of a number in the room of a word, beside the number it belongs to. It has no axes, no legend and nothing to point at: it shows which way the number has gone, and a chart shows the rest.
Bir sparkline: bir sayının gidişi, bir sözcüğün yerinde; ait olduğu sayının yanında. Ekseni, lejantı ve gösterilecek bir şeyi yoktur: sayının ne yöne gittiğini gösterir, gerisini bir grafik gösterir.

> The `values` are set out at even steps from where lines start to where they end. Its height goes from `min` up to `max`; where they are not given, a line and an area go from the least of the values to the most, so that the run fills the height it has, and bars from nought, or from the least of them where it is under nought. A `reference` line is taken in too. A value past an end that is given is cut off at the box's edge. A value that is `null`, or no number, is a gap in a line and a place with no bar.
`values` satırın başından sonuna eşit adımlarla dizilir. Yüksekliği `min`'den `max`'a uzanır; bunlar verilmezse çizgi ve alan değerlerin en azından en çoğuna uzanır, böylece gidiş sahip olduğu yüksekliği doldurur; çubuklar sıfırdan, sıfırın altında bir değer varsa en azından. Bir `reference` çizgisi de hesaba katılır. Verilen bir ucun ötesindeki değer kutunun kenarında kesilir. `null` olan ya da sayı olmayan değer çizgide bir boşluk, çubuklarda çubuğu olmayan bir yerdir.

> It is 96dp wide and 32dp tall unless its modifier says otherwise, and is drawn in `color` or in the first of the theme's chart colours, as thick as the `style`'s `lineWidth`. In a language read from the right its first value stands at the right.
Modifier'ı başka söylemedikçe 96dp genişliğinde ve 32dp yüksekliğindedir; `color` ile ya da temanın grafik renklerinin ilkiyle, `style`'ın `lineWidth`'i kalınlığında çizilir. Sağdan okunan bir dilde ilk değeri sağda durur.

> **To a screen reader** it is a picture with `contentDescription` for its name; with none it is not there at all, which suits a sparkline beside a number that says the same.
**Ekran okuyucu için** adı `contentDescription` olan bir resimdir; ad verilmezse hiç orada değildir: aynı şeyi söyleyen bir sayının yanındaki sparkline için uygun olan budur.

> the values, in the order they are read.
değerler, okundukları sırayla.

> the sparkline's modifier. A size here is the sparkline's.
sparkline'ın modifier'ı. Buradaki bir boyut sparkline'ındır.

> whether the values are a line, an area or bars.
değerlerin bir çizgi mi, bir alan mı, çubuklar mı olduğu.

> how a line or an area goes from one value to the next. Bars have none.
çizginin ya da alanın bir değerden ötekine nasıl gittiği. Çubukların eğrisi yoktur.

> the value at the sparkline's foot, or `null` for the least of its values. A number, and less than `max`.
sparkline'ın dibindeki değer, ya da değerlerinin en azı için `null`. Bir sayıdır ve `max`'tan küçüktür.

> the value at its top, or `null` for the most of them.
tepesindeki değer, ya da değerlerinin en çoğu için `null`.

> a value a dashed line is drawn across the sparkline at, behind its values, in the colour charts write in: a target, or where the run began. `null` draws none.
sparkline'ın boyunca, değerlerinin arkasına, grafiklerin yazı renginde kesikli bir çizginin çizildiği değer: bir hedef ya da gidişin başladığı yer. `null` hiçbirini çizmez.

> whether the last value is marked: a dot on a line or an area, as large as the style's `markerSize`, and on bars the last one in `color` and the rest in a quieter share of it. The last value is the last that is a number.
son değerin işaretlenip işaretlenmediği: çizgide ya da alanda stilin `markerSize`'ı büyüklüğünde bir nokta, çubuklarda son çubuk `color` ile, ötekiler onun daha soluk bir payıyla. Son değer, sayı olan son değerdir.

> the colour it is drawn in.
çizildiği renk.

> what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such button.
grafiği uygulamanın dışına PNG, SVG ya da PDF olarak çıkarmayı sağlayan şey: grafiğin üstündeki bir düğme onun o anki hâlinin dosyasını üretip verir (bkz. `ChartExport`). `null`, grafikte böyle bir düğme yoktur.

> what the run is of, in a few words, for a screen reader. `null` leaves it out of what a screen reader reads.
gidişin neyin gidişi olduğu, birkaç sözcükle, ekran okuyucu için. `null` onu ekran okuyucunun okuduklarının dışında bırakır.

> the sizes it is drawn in over the theme's: the line's width (`lineWidth`), the gap between two bars (`barGap`), the mark of the last value (`markerSize`) and the reference line's width (`markLineWidth`).
temanınkilerin üstüne konan, çizildiği ölçüler: çizginin kalınlığı (`lineWidth`), iki çubuğun arası (`barGap`), son değerin işareti (`markerSize`) ve referans çizgisinin kalınlığı (`markLineWidth`).

> the sparkline's automation key: the sparkline is `Sparkline_<tagKey>`.
sparkline'ın otomasyon anahtarı: sparkline `Sparkline_<tagKey>` olur.

> How a `PantrixSparkline` draws its values.
Bir `PantrixSparkline`'ın değerlerini nasıl çizdiği.

> A line through the values.
Değerlerden geçen bir çizgi.

> A line through the values, with what is under it filled in a faint share of its colour.
Değerlerden geçen bir çizgi; altı, renginin soluk bir payıyla doludur.

> A bar for each value, up from nought or down from it.
Her değer için bir çubuk: sıfırdan yukarı ya da sıfırdan aşağı.

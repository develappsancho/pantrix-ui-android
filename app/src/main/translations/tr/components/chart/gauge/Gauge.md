# components/chart/gauge/Gauge.kt

> One reading on a scale, as an arc filled up to it or a needle that points at it, with ranges of the scale in colours of their own and the reading said to a screen reader with the range it is in.
Bir ölçekte tek bir okuma, ona kadar dolan bir yay ya da onu gösteren bir ibre olarak: ölçeğin kendi renklerindeki aralıkları ve ekran okuyucuya bulunduğu aralıkla söylenen okuma.

> dial, meter, speedometer, kpi, needle, arc
gösterge, kadran, ölçer, hız göstergesi, kpi, ibre, yay

> A gauge: one reading on a scale, as how far round an arc it reaches. A speed, a load, a share of a quota: a value that is read against the least and the most it can be.
Bir gösterge: bir ölçekte tek bir değer, bir yayın ne kadarını dolandığıyla. Bir hız, bir yük, bir kotanın payı: olabileceği en aza ve en çoğa göre okunan bir değer.

> The scale runs clockwise round three quarters of a turn, from `min` at the lower left to `max` at the lower right, with both written under its ends. The `value` fills the arc from where the scale begins up to itself, and is written in the middle of the gauge; a value past an end of the scale stands at that end, and is written as it is.
Ölçek, turun dörtte üçü boyunca saat yönünde döner: sol altta `min`'den sağ altta `max`'e; ikisi de uçlarının altına yazılır. `value`, yayı ölçeğin başından kendisine kadar doldurur ve göstergenin ortasına yazılır; ölçeğin bir ucunu aşan değer o uçta durur ve olduğu gibi yazılır.

> **Segments.** `segments` give stretches of the scale a colour and a name: the range that is fine, the range that is too much. The arc is then drawn in the colour of the segment the value has reached, over the segments themselves in a faint shade of their own colours.
**Aralıklar.** `segments`, ölçeğin parçalarına bir renk ve bir ad verir: iyi olan aralık, fazla olan aralık. Yay o zaman değerin ulaştığı aralığın rengiyle çizilir; aralıkların kendisi, kendi renklerinin soluk bir tonuyla altında durur.

> **A needle.** With `needle` a hand points at the value from the middle of the gauge, as on a dial, and the value is written under it, between the arc's two ends. A gauge with a needle and segments shows the segments in their full colours and no filled arc: the hand is read against them.
**İbre.** `needle` ile göstergenin ortasından değere, bir kadrandaki gibi, bir ibre uzanır ve değer onun altına, yayın iki ucunun arasına yazılır. Hem ibresi hem aralıkları olan gösterge aralıkları tam renkleriyle gösterir ve yayı doldurmaz: ibre onlara göre okunur.

> **To a screen reader** the gauge is one thing: its `description`, then the value as it is written, and the name of the segment it is in where the segment has one.
**Ekran okuyucu için** gösterge tek bir şeydir: `description`'ı, sonra yazıldığı gibi değer ve, aralığın adı varsa, içinde olduğu aralığın adı.

> **Its size.** The gauge is as wide as it is given room, and as tall as the chart's style says unless its modifier gives it a height; the arc is the largest that has room in that, in the middle of it. A change of the value moves the arc and the hand to it, unless the system asks for reduced motion.
**Boyutu.** Gösterge kendisine verilen yer kadar geniştir ve, modifier'ı bir yükseklik vermedikçe, grafiğin stilinin söylediği kadar yüksektir; yay bu yere sığan en büyük yaydır ve yerin ortasındadır. Değerdeki bir değişiklik yayı ve ibreyi ona götürür; sistem azaltılmış hareket istiyorsa götürmez.

> The scale runs the same way in a language read from the right: a dial is no line of text.
Ölçek sağdan okunan bir dilde de aynı yöne döner: bir kadran bir yazı satırı değildir.

> the reading. `null`, and what is no number, is no reading: the gauge shows its scale and nothing on it.
ölçüm. `null` ve sayı olmayan şey ölçüm değildir: gösterge ölçeğini gösterir, üstünde hiçbir şey göstermez.

> the gauge's modifier. A height here is the gauge's.
göstergenin modifier'ı. Buradaki bir yükseklik göstergenindir.

> where the scale begins.
ölçeğin başladığı yer.

> where the scale ends: more than `min`.
ölçeğin bittiği yer: `min`'den büyük.

> the stretches of the scale that have a colour and a name, in the order they lie along it; each ends past where the one before it does. None, and the arc is drawn in the first of the chart's colours.
ölçeğin bir rengi ve bir adı olan parçaları, ölçek boyunca durdukları sırayla; her biri bir öncekinin bittiği yerden ötede biter. Hiç yoksa yay grafiğin renklerinin ilkiyle çizilir.

> whether a hand points at the value.
değeri bir ibrenin gösterip göstermediği.

> how a value is written: the reading, and the two ends of the scale. Left out, they are written as numbers in the theme's language.
bir değerin nasıl yazıldığı: ölçüm ve ölçeğin iki ucu. Verilmezse temanın diliyle sayı olarak yazılırlar.

> what stands in the gauge in place of the reading as it is written: the reading with a unit under it, an icon. It has the room the arc leaves in its middle, or the room between the arc's two ends where the gauge has a needle.
göstergede, yazıldığı hâliyle ölçümün yerinde duran: altında birimiyle ölçüm, bir ikon. Yayın ortasında bıraktığı yer onundur; göstergenin ibresi varsa yayın iki ucunun arasındaki yer.

> what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such button. What stands in the middle, `center`, is not in the file; the reading the gauge writes there of itself is.
grafiği uygulamanın dışına PNG, SVG ya da PDF olarak çıkarmayı sağlayan şey: grafiğin üstündeki bir düğme onun o anki hâlinin dosyasını üretip verir (bkz. `ChartExport`). `null`, grafikte böyle bir düğme yoktur. Ortada duran, `center`, dosyada yoktur; göstergenin oraya kendi yazdığı değer vardır.

> what the gauge measures, in a few words, for a screen reader: the first thing it says of the gauge.
göstergenin neyi ölçtüğü, birkaç sözcükle, ekran okuyucu için: gösterge hakkında söylediği ilk şey.

> this gauge's own geometry: the fields set here, with the theme's for the rest.
bu göstergenin kendi geometrisi: burada verilen alanlar, gerisi temanınkiyle.

> this gauge's own colours, where they are not the theme's.
bu göstergenin kendi renkleri, temanınkiler olmadıkları yerde.

> the gauge's automation key: the gauge is `Gauge_<tagKey>`.
göstergenin otomasyon anahtarı: gösterge `Gauge_<tagKey>` olur.

> A stretch of a `PantrixGauge`'s scale that has a colour and a name of its own: the range in which a reading is fine, the one in which it is high.
Bir `PantrixGauge`'ın ölçeğinin, kendi rengi ve adı olan bir parçası: ölçümün iyi olduğu aralık, yüksek olduğu aralık.

> The segments of a gauge are given in the order they lie along its scale: the first begins where the scale does, and each of the others where the one before it ends.
Bir göstergenin aralıkları, ölçeği boyunca durdukları sırayla verilir: ilki ölçeğin başladığı yerden başlar, ötekilerin her biri bir öncekinin bittiği yerden.

> Two are the same segment where everything they were built from is the same; a whole number and the same number with a fraction of nought are one value.
Kuruldukları her şey aynı olan iki aralık aynı aralıktır; bir tam sayı ile kesri sıfır olan aynı sayı tek bir değerdir.

> Where the segment ends: a reading up to this value, the value itself with it, is the segment's.
Aralığın bittiği yer: bu değere kadar olan ölçüm, değerin kendisi de içinde, aralığındır.

> The colour the segment is drawn in. Left out, it is the theme's chart colour for its place among the gauge's segments.
Aralığın çizildiği renk. Verilmezse, göstergenin aralıkları arasındaki yerine düşen tema grafik rengidir.

> What a reading in the segment is called, which a screen reader says after the reading: "Normal", "High". Left out, the reading is said by itself.
Aralıktaki bir ölçümün adı; ekran okuyucu ölçümden sonra söyler: "Olağan", "Yüksek". Verilmezse ölçüm tek başına söylenir.

> The texture the segment is drawn with besides its colour, and the filled arc while it reaches into the segment. Left out, none, and where the gauge's patterns are on (`ChartStyle.patterns`), its turn by its place among the segments: none for the first.
Bölümün, ve dolu yay o bölüme ulaştığı sürece yayın, renginin yanında çizildiği desen. Verilmezse hiçbiri; ölçerin desenleri açıksa (`ChartStyle.patterns`), bölümler arasındaki yerine göre sırasındaki desen: ilkinin hiçbiri.

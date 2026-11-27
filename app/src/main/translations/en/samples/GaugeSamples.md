# samples/GaugeSamples.kt

> Bir ölçekte bir değer
A value on a scale

> En yalın hâli: bir değer ve ölçeğin sonu. Elli gigabaytlık bir depolamanın otuz ikisi dolu; `format` değeri ve ölçeğin iki ucunu birimiyle yazar.
At its plainest: a value and the end of the scale. Thirty-two gigabytes of a storage of fifty are used; `format` writes the value and the two ends of the scale with their unit.

> "${it.toInt()} GB"
"${it.toInt()} GB"

> "Kullanılan depolama"
"Storage used"

> "İşlemci yükü"
"Processor load"

> "Dış sıcaklık"
"Outside temperature"

> "${it.toInt()} km/sa"
"${it.toInt()} km/h"

> "km/sa"
"km/h"

> "Hız"
"Speed"

> "depolama"
"storage"

> "Olağan"
"Normal"

> "Yüksek"
"High"

> "Kritik"
"Critical"

> "low"
"low"

> "high"
"high"

> "critical"
"critical"

> Aralıklar
Ranges

> Ölçeğin üç aralığı var: altmışa kadar olağan, seksen beşe kadar yüksek, ondan sonra kritik. Yay, değerin ulaştığı aralığın rengiyle dolar; aralıklar soluk renkleriyle altında görünür.
The scale has three ranges: normal up to sixty, high up to eighty-five, critical after that. The arc fills in the colour of the range the value has reached; the ranges show under it in their faint colours.

> Bir değer seç: yay oraya gider ve rengi ulaştığı aralığa göre değişir. Ekran okuyucu değerden sonra aralığın adını da söyler: "%72, Yüksek". Değeri `format` temanın diliyle yazıyor (`PantrixTheme.strings.percent`).
Choose a value: the arc goes there and its colour changes with the range it has reached. A screen reader says the range's name after the value too: "72%, High". `format` writes the value in the theme's language (`PantrixTheme.strings.percent`).

> Aralıklar burada renklerini kendileri söylüyor: temanın başarı, uyarı ve tehlike renkleri. Rengi verilmeyen aralık temanın sıradaki grafik rengini alır; o renkler bir anlam taşımaz.
The ranges name their own colours here: the theme's success, warning and danger colours. A range that is given no colour takes the theme's next chart colour; those colours carry no meaning.

> İbre
A needle

> İbreli gösterge: ortadan değere bir ibre uzanır, değer ibrenin altına yazılır. Aralıklar tam renkleriyle çizilir ve yay dolmaz: ibre onlara göre okunur.
A gauge with a needle: a hand reaches from the middle to the value, and the value is written under it. The ranges are drawn in their full colours and the arc is not filled: the hand is read against them.

> Sıfırdan başlamayan ölçek
A scale that does not start at nought

> Aralıksız, ibreli bir gösterge: yay değere kadar dolar ve ibre de değeri gösterir. Ölçek sıfırdan başlamak zorunda değildir: bu termometre eksi yirmiden kırka gider.
A gauge with a needle and no ranges: the arc fills up to the value and the hand points at it too. A scale need not start at nought: this thermometer goes from twenty below to forty.

> Ortada kendi içeriğin
Your own content in the middle

> `center`, değerin yazısının yerine kendi içeriğini koyar: burada değerin altında birimi. İçerik, yayın ortasında bıraktığı yere sığar.
`center` puts your own content in place of the value's writing: here the unit under the value. The content fits the room the arc leaves in its middle.

> Ekran okuyucu değeri göstergenin kendisinden duyar (`description` ve `format`); ortadaki yazılar gözün içindir.
A screen reader hears the value from the gauge itself (`description` and `format`); what is written in the middle is for the eye.

> Kendi ölçülerin
Your own sizes

> Bir göstergenin kendi ölçüleri: yay daha ince (`gaugeWidth`) ve gösterge daha alçak (`height`). Aralıkların arası kapalı (`sliceGap`). Verilmeyen alan temanınki kalır.
A gauge's own sizes: a thinner arc (`gaugeWidth`) and a lower gauge (`height`). No gap between the ranges (`sliceGap`). A field that is not given stays the theme's.

> Dışa aktarma
Export

> `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet" onu Android'in yeni belge penceresiyle kaydettirir.
`export = ChartExport(...)` puts an export button over the chart: press it and choose the kind (PNG, SVG or PDF). The chart makes the file and hands it to `onExport`; below, its name and size show, and a PNG's picture, and "Save the file" has it saved through Android's window for a new document.

> Ortadaki değer dosyada da yazılıdır; ortaya `center` ile konan bir içerik ise dosyaya çıkmaz.
The value in the middle is written in the file too; content put there by `center` is not in the file.

> Bir ölçekte tek bir değer: bir yayın ne kadarını doldurduğuyla okunur. Bir hız, bir yük, bir kotanın kullanılan payı: en azına ve en çoğuna göre okunan bir ölçüm.
One value on a scale: it is read by how much of an arc it fills. A speed, a load, the used share of a quota: a measure read against its least and its most.

> Ölçek, turun dörtte üçü boyunca saat yönünde döner: sol altta `min`, sağ altta `max`; ikisi de uçların altına yazılır. Değer, yayı ölçeğin başından kendisine kadar doldurur ve göstergenin ortasına yazılır.
The scale turns clockwise along three quarters of a turn: `min` at the lower left, `max` at the lower right; both are written under the ends. The value fills the arc from where the scale begins up to itself, and is written in the middle of the gauge.

> **Ölçek.** `min` ve `max` ölçeğin uçlarıdır. Ucu aşan değer o uçta durur ve olduğu gibi yazılır. Değeri olmayan gösterge (`null`) yalnızca ölçeğini gösterir.
**Scale.** `min` and `max` are the ends of the scale. A value past an end stands at that end and is written as it is. A gauge with no value (`null`) shows only its scale.

> **Aralıklar.** `segments`, ölçeğin parçalarına bir renk ve bir ad verir: iyi olan aralık, fazla olan aralık. Her `GaugeSegment` nerede bittiğini söyler (`upTo`); ilki ölçeğin başından başlar, ötekiler bir öncekinin bittiği yerden. Yay, değerin ulaştığı aralığın rengiyle dolar; aralıkların kendisi soluk renkleriyle altında durur.
**Ranges.** `segments` gives parts of the scale a colour and a name: the range that is fine, the range that is too much. Each `GaugeSegment` says where it ends (`upTo`); the first begins where the scale does, the others where the one before ends. The arc fills in the colour of the range the value has reached; the ranges themselves stay under it in their faint colours.

> **İbre.** `needle` ile ortadan değere bir ibre uzanır ve değer ibrenin altına yazılır. Hem ibresi hem aralıkları olan göstergede aralıklar tam renkleriyle çizilir ve yay dolmaz: ibre onlara göre okunur.
**Needle.** With `needle` a hand reaches from the middle to the value, and the value is written under it. In a gauge with both a needle and ranges the ranges are drawn in their full colours and the arc is not filled: the hand is read against them.

> **Yazım.** `format` değerin ve ölçeğin iki ucunun nasıl yazılacağını söyler; verilmezse temanın diliyle sayı olarak yazılırlar. `center` değerin yazısının yerine kendi içeriğini koyar.
**Writing.** `format` says how the value and the two ends of the scale are written; left out, they are written as numbers in the theme's language. `center` puts your own content in place of the value's writing.

> **Ekran okuyucu.** Gösterge tek bir şeydir: `description`'ı, ardından yazıldığı gibi değer ve, adı varsa, içinde olduğu aralığın adı.
**Screen reader.** The gauge is one thing: its `description`, then the value as it is written and, where it has one, the name of the range it is in.

> **Boyut ve hareket.** Gösterge verilen yer kadar geniş, grafik stilinin söylediği kadar yüksektir; yay bu yere sığan en büyük yaydır. Değer değişince yay ve ibre yeni değere gider; sistem azaltılmış hareket istiyorsa gitmez, orada olur.
**Size and motion.** The gauge is as wide as the room it is given and as tall as the chart's style says; the arc is the largest that fits there. When the value changes the arc and the hand go to the new value; where the system asks for reduced motion they do not go, they are there.

> **Yön.** Ölçek sağdan sola okunan dilde de aynı yöne döner.
**Direction.** The scale turns the same way in a language read from right to left too.

> **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
**Export.** `export` puts a button over the chart: the chart is made, as it is on the screen and without the part that is pointed at or its tooltip, into a PNG, an SVG or a PDF file and handed to the app.

> **Otomasyon.** `Gauge_<tagKey>`.
**Automation.** `Gauge_<tagKey>`.

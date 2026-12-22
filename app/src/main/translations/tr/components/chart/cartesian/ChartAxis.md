# components/chart/cartesian/ChartAxis.kt

> An axis of a `PantrixChart`: what is written along it, the lines drawn from it, and, for an axis of values, how far it goes.
Bir `PantrixChart`'ın bir ekseni: boyunca ne yazıldığı, ondan çizilen çizgiler ve, değerlerin ekseni için, nereye kadar gittiği.

> A chart has an axis along which its series stand, the places their rows name, and an axis of the values they have there; a chart whose series are of two kinds of value, an amount and a share of it, has a second axis of values at its other side. Each takes what applies to it and leaves the rest: the places have no least and no most, the values no `label`.
Bir grafiğin, serilerinin boyunca durduğu bir ekseni vardır, satırlarının adını verdiği yerler, bir de orada sahip oldukları değerlerin ekseni; serileri iki türden değer taşıyan bir grafiğin, bir miktar ve onun bir payı, öbür yanında değerlerin ikinci bir ekseni vardır. Her biri kendisine uyanı alır, gerisini bırakır: yerlerin en azı ve en çoğu yoktur, değerlerin `label`'ı.

> `null` in the place of an axis draws nothing of it: no labels, no line, no grid. The series are set out by it all the same.
Bir eksenin yerine `null` verilirse ondan hiçbir şey çizilmez: ne yazı, ne çizgi, ne kılavuz çizgisi. Seriler yine ona göre dizilir.

> What the axis measures, written beside it: under the places, and turned along the side of the values. None where it is left out.
Eksenin neyi ölçtüğü, yanına yazılır: yerlerin altına, ve değerlerin yanı boyunca döndürülerek. Verilmezse başlık yoktur.

> Whether the places, or the values at the grid's lines, are written. Where the places do not all have room, every second, or third, is written, and the same ones as the chart's width changes little.
Yerlerin, ya da kılavuz çizgilerindeki değerlerin, yazılıp yazılmadığı. Yerlerin hepsine yer olmadığında her ikincisi ya da üçüncüsü yazılır; grafiğin genişliği az değiştikçe yine aynıları.

> Whether a line is drawn along the axis. Left out, the places have one, under them, and the values have none.
Eksen boyunca bir çizgi çizilip çizilmediği. Verilmezse yerlerin altında bir çizgi vardır, değerlerin yoktur.

> Whether a line is drawn across the chart at each of the axis' marks. Left out, the values have them and the places do not; a second axis of values has them where the first axis is not drawn, at its own marks.
Eksenin her işaretinde grafik boyunca bir çizgi çizilip çizilmediği. Verilmezse değerlerin vardır, yerlerin yoktur; ikinci değer ekseninin ise ilk eksen çizilmediğinde, kendi işaretlerinde vardır.

> About how many values are marked along an axis of values. They stand at round numbers, and no nearer each other than that many would: there may be fewer. Nought marks as many as have room. A second axis of values has its say in it only where it is marked by itself: where it names an end or is given its `values`. Otherwise its marks stand on the first's lines.
Değerlerin ekseni boyunca yaklaşık kaç değerin işaretlendiği. Yuvarlak sayılarda dururlar ve birbirlerine o kadarının duracağından yakın olmazlar: daha az olabilirler. Sıfır, yer olduğu kadarını işaretler. Değerlerin ikinci ekseninin bunda sözü yalnızca kendi başına işaretlendiğinde vardır: bir ucunu verdiğinde ya da kendi `values`'u olduğunda. Öbür durumda işaretleri ilkinin çizgilerinde durur.

> The values marked along an axis of values, in the place of round steps: `listOf(0.0, 6.0, 12.0, 18.0, 24.0)` for the hours of a day. Those that lie between the axis' ends are marked; an end that is not named goes as far as the farthest of them and of the values the axis shows. `ticks` is not read. A second axis of values that is given its own is marked by itself, and the grid stays the first's. A `numeric` axis of places marks the places it is given in the same way, those the plot covers, each written as `format` says: a window's start and now with even steps between, whatever round numbers lie there.
Bir değer ekseni boyunca, yuvarlak adımların yerine işaretlenen değerler: bir günün saatleri için `listOf(0.0, 6.0, 12.0, 18.0, 24.0)`. Eksenin uçları arasında kalanlar işaretlenir; adı verilmeyen bir uç, bunların ve eksenin gösterdiği değerlerin en uzağına kadar gider. `ticks` okunmaz. Kendi değerleri verilen ikinci bir değer ekseni kendi başına işaretlenir, ızgara birincininki kalır. `numeric` bir yer ekseni de verilen yerleri aynı yolla işaretler: çizimin kapsadıklarını, her birini `format`'ın dediği gibi yazarak; arada hangi yuvarlak sayılar olursa olsun, bir pencerenin başlangıcı ve şimdi, aralarında eşit adımlarla.

> The least value the axis shows. Left out, it is a round number under the least of the values, or nought where `startFromZero` says so. A second axis of values that names an end is marked by itself.
Eksenin gösterdiği en az değer. Verilmezse değerlerin en azının altındaki yuvarlak bir sayıdır, ya da `startFromZero` öyle diyorsa sıfır. Bir ucunu veren ikinci değer ekseni kendi başına işaretlenir.

> The most the axis shows. Left out, it is a round number over the most of the values.
Eksenin gösterdiği en çok değer. Verilmezse değerlerin en çoğunun üstündeki yuvarlak bir sayıdır.

> Whether an axis of values starts at nought though every value is far over it, or ends there though every value is under it. Left out, it does where a series is filled, since the height of a filled area is read as an amount, and does not for lines alone, whose rise and fall is what is read.
Değerlerin ekseninin, her değer çok üstünde olsa da sıfırdan başlayıp başlamadığı, ya da her değer altında olsa da orada bitip bitmediği. Verilmezse bir seri dolguluysa başlar, çünkü dolgulu bir alanın yüksekliği miktar olarak okunur; yalnızca çizgiler varsa başlamaz, çünkü onlarda okunan iniş ve çıkıştır.

> How a value of the axis is written: beside the axis, in the tooltip and to a screen reader. Left out, beside the axis a value is written short from ten thousand on (`12K`), and everywhere else in full, in the theme's language.
Eksenin bir değerinin nasıl yazıldığı: eksenin yanında, tooltip'te ve ekran okuyucuda. Verilmezse eksenin yanında bir değer on binden itibaren kısa yazılır (`12K`), başka her yerde tam, temanın diliyle.

> How a place is written, given what a series' `x` gave for it: under the chart, as the tooltip's heading and to a screen reader. Left out, it is written as it writes itself, and a whole number in the theme's digits. In a chart whose places are moments it says how a place is written in the tooltip and to a screen reader, and the axis' marks are `time`'s to write.
Bir yerin nasıl yazıldığı, bir serinin `x`'inin o yer için verdiği şeyle: grafiğin altında, tooltip'in başlığı olarak ve ekran okuyucuya. Verilmezse kendini yazdığı gibi yazılır, tam sayıysa temanın rakamlarıyla. Yerleri an olan grafikte bir yerin tooltip'te ve ekran okuyucuda nasıl yazıldığını söyler; eksenin işaretlerini yazmak `time`'ındır.

> For a chart whose places are moments, every one a `kotlin.time.Instant`: how they are written and by which clock. Left out, in the theme's language and by the screen's clock (`LocalPantrixClock`). An axis of values reads none of it.
Yerleri an olan, her biri bir `kotlin.time.Instant` olan grafik için: nasıl yazıldıkları ve hangi saate göre okundukları. Verilmezse temanın diliyle ve ekranın saatiyle (`LocalPantrixClock`). Bir değer ekseni bunun hiçbirini okumaz.

> Whether an axis of places whose places are all numbers sets them out by their numbers: in their order, as far apart as they are, with the axis marked at round numbers, each written as `format` says, as the places are too where `label` says nothing; and a mark of the chart at any number between them. Left out, numbers are names like any other, at even steps in the order the rows name them: years, the numbers of the weeks. An axis of values reads none of it.
Yerlerinin hepsi sayı olan bir yer ekseninin onları sayılarına göre dizip dizmediği: sıralarıyla, birbirlerinden ne kadar uzaklarsa o kadar aralıklı; eksen yuvarlak sayılara işaretlenir ve her biri `format`'ın söylediği gibi yazılır, `label` bir şey söylemedikçe yerler de öyle; grafiğin bir işareti de aralarındaki herhangi bir sayıda durur. Verilmezse sayılar da her ad gibidir: satırların adlandırdığı sırayla, eşit aralıklarla dizilir; yıllar, haftaların numaraları gibi. Bir değer ekseni bunun hiçbirini okumaz.

> How a place is written, given what a series' `x` gave for it, where a place's name is more than its words: a colour or a weight of its own, and a second line under it. It is read in the place of `label`. Where the names stand side by side under the plot, the second line stands under the first; where they are turned, or written beside a turned plot, it follows the first on its line. A two-line name is one place: the axis writes every second, or third, of them as it does of names of one line, by the wider of its lines. The tooltip's heading and a screen reader say both lines, and nothing of the colour. In a chart whose places are moments or numbers, the axis' marks are written as they are, and this says how a place is written in the tooltip and to a screen reader. An axis of values reads none of it.
Bir yerin, bir serinin `x`'inin onun için verdiğine göre nasıl yazıldığı; bir yerin adı sözlerinden fazlası olduğunda: kendi rengi ya da kalınlığı ve altında ikinci bir satır. `label`'ın yerine okunur. Adlar grafiğin altında yan yana durduğunda ikinci satır ilkinin altında durur; eğik yazıldıklarında ya da eğik bir grafiğin yanına yazıldıklarında ilkinin ardından aynı satırda gelir. İki satırlı bir ad tek bir yerdir: eksen onların her ikincisini ya da üçüncüsünü, tek satırlı adlarınki gibi, satırlarının genişine göre yazar. Tooltip'in başlığı ve ekran okuyucu iki satırı da söyler, renginden söz etmez. Yerleri an ya da sayı olan grafikte eksenin işaretleri oldukları gibi yazılır; bu, bir yerin tooltip'te ve ekran okuyucuya nasıl yazıldığını söyler. Değerlerin ekseni bunun hiçbirini okumaz.

> How one place of a chart's axis of places is written, where its name is more than its words: what a `ChartAxis`'s `placeLabel` gives for each place.
Bir grafiğin yer ekseninin bir yerinin, adı sözlerinden fazlası olduğunda nasıl yazıldığı: bir `ChartAxis`'in `placeLabel`'ının her yer için verdiği.

> The place's name, as the axis writes it: the line nearest the plot.
Yerin adı, eksenin yazdığı gibi: grafiğe en yakın satır.

> What is written under the name, in a smaller type: a day's number with the name of its weekday under it, a month with its year. Null for a name of one line. Where the names are turned, or written beside a turned plot, it follows the name on its line.
Adın altına daha küçük bir yazıyla yazılan: altında haftanın gününün adıyla bir günün numarası, yılıyla bir ay. Tek satırlı bir ad için null. Adlar eğik yazıldığında ya da eğik bir grafiğin yanına yazıldığında adın ardından aynı satırda gelir.

> What both lines are written in: the axis' own colour unless given, as a design that sets the weekend's days apart in their bars' colour gives it. A colour that reads on the chart's ground is the caller's to choose.
İki satırın da yazıldığı renk: verilmezse eksenin kendi rengi; hafta sonunun günlerini çubuklarının rengiyle ayıran bir tasarım bunu verir. Grafiğin zemininde okunan bir renk seçmek çağıranın işidir.

> How heavy both lines are written: the axis' own weight unless given, as today's place in a week. The axis makes room for a heavier name.
İki satırın ne kadar kalın yazıldığı: verilmezse eksenin kendi kalınlığı; bir haftada bugünün yeri gibi. Eksen daha kalın bir ada yer açar.

> Which of a chart's axes of values a series, or a mark at a value, is read by.
Bir serinin, ya da bir değerdeki bir işaretin, grafiğin değer eksenlerinden hangisiyle okunduğu.

> The chart's axis of values, written where lines start: its `yAxis`.
Grafiğin değer ekseni, satırların başladığı yanda yazılır: `yAxis`'i.

> The chart's second axis of values, written at its other side: its `secondYAxis`.
Grafiğin ikinci değer ekseni, öbür yanında yazılır: `secondYAxis`'i.

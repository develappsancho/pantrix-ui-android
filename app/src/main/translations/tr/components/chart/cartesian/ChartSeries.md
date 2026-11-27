# components/chart/cartesian/ChartSeries.kt

> A series drawn as a bar at each of its places, from nought to its value.
Yerlerinin her birinde, sıfırdan değerine kadar bir çubuk olarak çizilen seri.

> The bars of a chart's series stand side by side at a place, each in its series' colour, and the series that name the same `stack` share one bar there, each on top of the one before it. A bar goes up from nought for a value over it and down for one under it; a row with no value has no bar.
Bir grafiğin serilerinin çubukları bir yerde yan yana durur, her biri serisinin renginde; aynı `stack` adını veren seriler orada tek bir çubuğu paylaşır, her biri bir öncekinin üstünde. Çubuk, sıfırın üstündeki bir değer için sıfırdan yukarı, altındaki için aşağı gider; değeri olmayan satırın çubuğu yoktur.

> A chart that has bars gives each place a band of its width, and a line of the same chart goes through the middles of the bands. Its axis of values starts at nought unless the axis says otherwise: a bar's length is read as an amount, and a bar cut off above nought shows less than there is.
Çubuğu olan bir grafik her yere genişliğinden bir bant verir ve aynı grafiğin bir çizgisi bantların ortasından geçer. Değer ekseni, eksen başka türlü söylemedikçe sıfırdan başlar: bir çubuğun boyu miktar olarak okunur ve sıfırın üstünden kesilen bir çubuk olduğundan azını gösterir.

> A series `behind` the others takes no bar of its own at a place: its bar is as wide as all of the place's bars side by side, and is drawn before every series that is not behind, the volume of a day under its candle. Of two series behind, the one given later is drawn over the other.
Diğerlerinin arkasında (`behind`) duran bir seri, bir yerde kendine ait bir çubuk almaz: çubuğu o yerin yan yana duran bütün çubukları kadar geniştir ve arkada olmayan her seriden önce çizilir; bir günün hacmi, mumunun altında. Arkada duran iki seriden sonra verilen, öbürünün üstüne çizilir.

> Two series are the same series where everything they were built from is the same, the two functions among them.
Kuruldukları her şey aynı olan iki seri, iki fonksiyon da dahil, aynı seridir.

> The rows.
Satırlar.

> Where a row stands along the chart: a name, a day, anything that is equal to itself.
Bir satırın grafik boyunca nerede durduğu: bir ad, bir gün, kendisine eşit olan herhangi bir şey.

> A row's value, or null where it has none.
Bir satırın değeri, yoksa null.

> Whether the series' bars stand behind those of the other series, as wide as all of them, rather than beside them. A series behind is in no `stack`.
Serinin çubuklarının öbür serilerinkinin yanında değil, arkasında, hepsi kadar geniş durup durmadığı. Arkada duran bir seri hiçbir `stack`'te değildir.

> Which of the chart's axes of values the series is read by.
Serinin, grafiğin değer eksenlerinden hangisiyle okunduğu.

> The series' values written at the ends of its bars, and inside the bars of a stack. Null writes none.
Serinin değerleri, çubuklarının ucuna ve bir yığının çubuklarının içine yazılır. Null hiçbirini yazmaz.

> The texture the bars are drawn with besides their colour. Null, none, and where the chart's patterns are on (`ChartStyle.patterns`), its turn by its place among the chart's series.
Çubukların renklerinin yanında çizildiği desen. Null ise hiçbiri; grafiğin desenleri açıksa (`ChartStyle.patterns`), grafiğin serileri arasındaki yerine göre sırasındaki desen.

> One run of values in a `PantrixChart`: what is drawn for it, and the rows it is read from.
Bir `PantrixChart`'taki bir değer dizisi: onun için ne çizildiği ve hangi satırlardan okunduğu.

> A series carries its own rows. Two series of one chart may be read from one list or from two, and need not stand at the same places: the chart sets out every place any of them names, in the order they are first named, and a series has no value where it names none.
Bir seri kendi satırlarını taşır. Bir grafiğin iki serisi tek bir listeden de, iki ayrı listeden de okunabilir ve aynı yerlerde durmak zorunda değildir: grafik, herhangi birinin adını verdiği her yeri ilk verildiği sırayla dizer; bir serinin ad vermediği yerde değeri yoktur.

> The kinds of series are the kinds of mark a chart draws: a `LineSeries`, which is an area too where it is filled, a `BarSeries`, a `RangeSeries` of two values at a place, a `WaterfallSeries` of steps, and a `CandlestickSeries` of four values at a place. Kinds mix in one chart.
Seri türleri, bir grafiğin çizdiği işaret türleridir: dolgulu olduğunda bir alan da olan `LineSeries`, `BarSeries`, bir yerde iki değeri olan `RangeSeries`, adımlardan oluşan `WaterfallSeries` ve bir yerde dört değeri olan `CandlestickSeries`. Türler aynı grafikte karışır.

> What tells the series from the others of its chart, and stays the same while its values change: what the legend keeps a hidden series by, what a selection names, and what an event reports. Written as a test tag's key is, in small letters and digits.
Seriyi grafiğinin öteki serilerinden ayıran ve değerleri değişirken aynı kalan şey: lejantın gizlenen seriyi onunla tuttuğu, bir seçimin adını verdiği ve bir olayın bildirdiği anahtar. Bir test etiketinin anahtarı gibi, küçük harflerle ve rakamlarla yazılır.

> What the series is called: in the legend, in the tooltip and to a screen reader.
Serinin adı: lejantta, tooltip'te ve ekran okuyucuda.

> The colour the series is drawn in. Left out, it is the theme's chart colour for its place among the series of the chart: the first of them for the first.
Serinin çizildiği renk. Verilmezse, grafiğin serileri arasındaki yerine düşen tema grafik rengidir: ilk seri için ilki.

> What the series is stacked with. The series of a chart that name the same stack stand on one another at each place, in the order they are given: the first on nought, and each of the others on the one before it. A value under nought goes down from nought, under the others of its stack that do. Null, a series stands on nought by itself. A stack is of the series of one axis: two that name the same stack and are read by different axes stand apart.
Serinin neyle yığıldığı. Bir grafiğin aynı yığının adını veren serileri her yerde, verildikleri sırayla üst üste durur: ilki sıfırın üstünde, ötekilerin her biri bir öncekinin üstünde. Sıfırın altındaki bir değer sıfırdan aşağı iner, yığınının aşağı inen ötekilerinin altına. Null ise seri sıfırın üstünde tek başına durur. Bir yığın tek bir eksenin serilerinden oluşur: aynı yığının adını verip farklı eksenlerle okunan iki seri ayrı durur.

> Which of the chart's axes of values the series is read by. A series on the second is set out by a scale of its own, written at the chart's other side: for values of another kind than the first axis', or of another size, a share beside an amount.
Serinin, grafiğin değer eksenlerinden hangisiyle okunduğu. İkinci eksendeki seri, grafiğin öbür yanında yazılan kendi ölçeğiyle dizilir: ilk eksenin değerlerinden başka türden ya da başka büyüklükte değerler için, bir miktarın yanında bir pay.

> The series' values written at its marks, where it is given any: none where this is null.
Serinin değerleri, verilmişse, işaretlerinin yanına yazılır: null ise hiçbiri yazılmaz.

> A series drawn as a line through its points, and as an area where the room under the line is filled.
Noktalarından geçen bir çizgi olarak, çizginin altı doldurulduğunda da bir alan olarak çizilen seri.

> `x` says where a row stands along the chart: a name, a day, anything that is equal to itself, as a category; the chart writes it with its axis' `label`, and as it writes itself where that is left out. Where every row of the chart gives a moment, a `kotlin.time.Instant`, the places are set out by time: see `ChartTime`. `y` is the row's value, and null where it has none: what the line does there is `missing`'s to say. A value that is no number, or has no end, is taken as none.
`x` bir satırın grafik boyunca nerede durduğunu söyler: bir ad, bir gün, kendisine eşit olan herhangi bir şey, bir kategori olarak; grafik onu ekseninin `label`'ıyla yazar, o verilmediyse kendini yazdığı gibi. Grafiğin her satırı bir an, bir `kotlin.time.Instant` verdiğinde yerler zamana göre dizilir: bkz. `ChartTime`. `y` satırın değeridir, değeri yoksa null: çizginin orada ne yaptığını `missing` söyler. Sayı olmayan ya da sonu olmayan bir değer yok sayılır.

> Two series are the same series where everything they were built from is the same, the two functions among them: a chart whose caller builds its series anew each time is not drawn anew for it.
Kuruldukları her şey aynı olan iki seri, iki fonksiyon da dahil, aynı seridir: çağıranı serilerini her seferinde yeniden kuran bir grafik bunun için yeniden çizilmez.

> The rows, in the order the line goes through them.
Satırlar, çizginin onlardan geçtiği sırayla.

> Where a row stands along the chart.
Bir satırın grafik boyunca nerede durduğu.

> How the line goes from a point to the next.
Çizginin bir noktadan ötekine nasıl gittiği.

> What the room between the line and nought is filled with: nothing, for a line.
Çizgiyle sıfırın arasını neyin doldurduğu: bir çizgi için hiçbir şey.

> What marks each point. A point with none before it and none after is always marked: a line through one point has nothing to show. Where the chart's patterns are on (`ChartStyle.patterns`), a line that marks its points with none has a mark in turn from the fourth line of its chart on.
Her noktayı neyin işaretlediği. Öncesinde ve sonrasında nokta olmayan bir nokta her zaman işaretlenir: tek bir noktadan geçen çizginin gösterecek bir şeyi yoktur. Grafiğin desenleri açıksa (`ChartStyle.patterns`), noktalarını hiçbir şeyle işaretlemeyen bir çizgi, grafiğinin dördüncü çizgisinden başlayarak sırayla bir işaret alır.

> Whether the line is drawn whole, in dashes or in dots: a way to tell a series by more than its colour, and what a forecast or a target is told from what was measured by. Null, it is drawn whole, and where the chart's patterns are on, whole, dashed or dotted by its place among the chart's series.
Çizginin bütün mü, kesik mi, noktalı mı çizildiği: bir seriyi renginden fazlasıyla ayırmanın bir yolu ve bir tahmini ya da bir hedefi ölçülenden ayıran şey. Null ise bütün çizilir; grafiğin desenleri açıksa, grafiğin serileri arasındaki yerine göre bütün, kesik ya da noktalı.

> What the line does where a row has no value.
Bir satırın değeri olmadığında çizginin ne yaptığı.

> What the series is stacked with: the lines of a stack go through the sums of its values, and where they are filled, each is filled down to the line it stands on.
Serinin neyle yığıldığı: bir yığının çizgileri değerlerinin toplamlarından geçer ve dolgulu olduklarında her biri, üstünde durduğu çizgiye kadar dolar.

> The series' values written over its points. Null writes none.
Serinin değerleri, noktalarının üstüne yazılır. Null hiçbirini yazmaz.

> The texture the room between the line and nought is filled with besides its colour, where it is filled. Null, none, and where the chart's patterns are on, its turn by its place among the chart's series.
Çizgi ile sıfır arasındaki yer doluysa, renginin yanında doldurulduğu desen. Null ise hiçbiri; grafiğin desenleri açıksa, grafiğin serileri arasındaki yerine göre sırasındaki desen.

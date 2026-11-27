# components/chart/cartesian/ChartValue.kt

> One value of the rows a chart is read from, as a series of it: for the charts that take their rows once and name each series by what it reads from a row.
Bir grafiğin okunduğu satırların bir değeri, onun bir serisi olarak: satırlarını bir kez alan ve her seriyi bir satırdan okuduğuyla adlandıran grafikler için.

> What tells the series from the others of its chart, and stays the same while its values change.
Seriyi grafiğinin öteki serilerinden ayıran ve değerleri değişirken aynı kalan şey.

> What the series is called: in the legend, in the tooltip and to a screen reader.
Serinin adı: lejantta, tooltip'te ve ekran okuyucuda.

> The colour the series is drawn in. Left out, it is the theme's chart colour for its place among the chart's series.
Serinin çizildiği renk. Verilmezse, grafiğin serileri arasındaki yerine düşen tema grafik rengidir.

> Whether its line is drawn whole, in dashes or in dots. A bar has no line. Null, whole, and where the chart's patterns are on (`ChartStyle.patterns`), as its turn among the chart's series says.
Çizgisinin bütün mü, kesik mi, noktalı mı çizildiği. Bir çubuğun çizgisi yoktur. Null ise bütün; grafiğin desenleri açıksa (`ChartStyle.patterns`), grafiğin serileri arasındaki sırasının söylediği gibi.

> What marks each of its points. A bar has none.
Noktalarının her birini neyin işaretlediği. Bir çubuğun işareti yoktur.

> Which of the chart's axes of values the series is read by: the second, at the chart's other side, for a value of another kind than the first's, a share beside an amount.
Serinin grafiğin hangi değer ekseniyle okunduğu: ilkinden başka türde bir değer için, bir miktarın yanındaki bir pay için, grafiğin öbür yanındaki ikincisi.

> The texture its bars, or the room under its line where that is filled, are drawn with besides its colour. Null, none, and where the chart's patterns are on, its turn among the chart's series.
Çubuklarının, ya da doluysa çizgisinin altındaki yerin, renginin yanında çizildiği desen. Null ise hiçbiri; grafiğin desenleri açıksa, grafiğin serileri arasındaki sırasındaki desen.

> A row's value, or null where it has none.
Bir satırın değeri, yoksa null.

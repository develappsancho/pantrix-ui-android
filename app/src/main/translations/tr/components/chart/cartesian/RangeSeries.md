# components/chart/cartesian/RangeSeries.kt

> A series of two values at each place, drawn as what lies between them: the least and the most of a day, the bounds a forecast is trusted within, the hours a shift starts and ends at.
Her yerde iki değeri olan ve aralarında kalanla çizilen bir seri: bir günün en azı ve en çoğu, bir tahmine güvenilen sınırlar, bir vardiyanın başladığı ve bittiği saatler.

> As an Area it is a band between two lines, tinted in the series' colour; as a Bar a bar at each place that starts at the one value and ends at the other, round at both of its ends. A line over a band, a forecast within its bounds, is a `LineSeries` given after it in the same chart. A band is drawn as its `lines`, `dash`, `marker` and `fillAlpha` say; a bar reads none of them. Both are drawn with the texture `pattern` says.
Area olarak iki çizginin arasında, serinin renginden bir tonla boyanmış bir banttır; Bar olarak her yerde bir değerde başlayıp ötekinde biten, iki ucu da yuvarlak bir çubuk. Bandın üstünde bir çizgi, sınırlarının içinde bir tahmin, aynı grafikte ondan sonra verilen bir `LineSeries`'tir. Bir bant `lines`, `dash`, `marker` ve `fillAlpha`'nın söylediği gibi çizilir; bir çubuk bunların hiçbirini okumaz. İkisi de `pattern`'ın söylediği desenle çizilir.

> Nothing of a range stands on nought, so its axis does not take nought in for it, and a range does not stack: its `stack` is always null. A row that has no `low` or no `high` has neither: the band stops before it and starts again after it. Which of the two is the greater does not matter to what is drawn.
Bir aralığın hiçbir yeri sıfırın üstünde durmaz; o yüzden ekseni onun için sıfırı içine almaz, ve bir aralık yığılmaz: `stack`'i her zaman null'dır. `low`'u ya da `high`'ı olmayan satırın ikisi de yoktur: bant ondan önce biter ve ondan sonra yeniden başlar. İkisinden hangisinin büyük olduğu çizileni değiştirmez.

> The tooltip and a screen reader are given both values with a dash between them, and a press is handed the higher as the point's `value` and the lower as its `from`.
Tooltip'e ve ekran okuyucuya iki değer aralarında bir çizgiyle verilir; bir basış, noktanın `value`'sunda üst değeri, `from`'unda alt değeri alır.

> Two series are the same series where everything they were built from is the same, the three functions among them.
Kuruldukları her şey aynı olan iki seri, üç fonksiyon da dahil, aynı seridir.

> The rows.
Satırlar.

> Where a row stands along the chart: a name, a day, anything that is equal to itself.
Bir satırın grafik boyunca nerede durduğu: bir ad, bir gün, kendisine eşit olan herhangi bir şey.

> A row's lower value, or null where it has none.
Bir satırın alt değeri, ya da yoksa null.

> A row's higher value, or null where it has none.
Bir satırın üst değeri, ya da yoksa null.

> Whether the range is a band from place to place or a bar at each place.
Aralığın yerden yere giden bir bant mı, her yerde bir çubuk mu olduğu.

> How the two lines of a band go from a point to the next. A bar has no line.
Bir bandın iki çizgisinin bir noktadan ötekine nasıl gittiği. Bir çubuğun çizgisi yoktur.

> Whether the two lines of a band are drawn, or the tint between them alone.
Bandın iki çizgisinin çizilip çizilmediği, ya da aralarındaki tonun tek başına kalıp kalmadığı.

> Whether the two lines are drawn whole, in dashes or in dots. Null, whole, and where the chart's patterns are on (`ChartStyle.patterns`), as its turn among the chart's series says.
İki çizginin bütün mü, kesik mi, noktalı mı çizildiği. Null ise bütün; grafiğin desenleri açıksa (`ChartStyle.patterns`), grafiğin serileri arasındaki sırasının söylediği gibi.

> The mark drawn on each point of the two lines, where they are drawn or not. None by default.
İki çizginin her noktasına konan işaret, çizgiler çizilsin ya da çizilmesin. Verilmezse işaret yoktur.

> How much of the series' colour the tint between the lines has: from none, a band of its lines alone, to all of it. Left out, about a sixth, as a filled line's tint.
Çizgilerin arasındaki tonun serinin renginden ne kadar aldığı: hiç almamaktan, yani yalnız çizgilerden oluşan bir banttan, rengin tamamına kadar. Verilmezse altıda biri kadar, dolu bir çizginin tonu gibi.

> Which of the chart's axes of values the series is read by.
Serinin, grafiğin değer eksenlerinden hangisiyle okunduğu.

> The two values written at the range's ends: the higher over it and the lower under it. Null writes none.
Aralığın uçlarına yazılan iki değer: üsttekisi üstüne, alttakisi altına. Null hiçbirini yazmaz.

> The texture the band or the bars are drawn with besides their colour. Null, none, and where the chart's patterns are on, its turn by its place among the chart's series.
Bandın ya da çubukların renklerinin yanında çizildiği desen. Null ise hiçbiri; grafiğin desenleri açıksa, grafiğin serileri arasındaki yerine göre sırasındaki desen.

> What a `RangeSeries` draws between the two values it has at a place.
Bir `RangeSeries`'in bir yerdeki iki değerinin arasına ne çizdiği.

> A band from place to place, between the line through the lower values and the line through the higher.
Yerden yere giden bir bant: alt değerlerden geçen çizgiyle üst değerlerden geçen çizginin arasında.

> A bar at each place, from its lower value to its higher: a bar that stands on no axis.
Her yerde, alt değerinden üst değerine bir çubuk: hiçbir eksenin üstünde durmayan bir çubuk.

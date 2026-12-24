# samples/RangeChartSamples.kt

> Günün en düşüğü ve en yükseği
The lowest and the highest of the day

> En yalın hâli: satırlar, satırın yerini veren `x`, alt değer (`low`), üst değer (`high`) ve aralığın adı. Bandın iki çizgisi yumuşak gidiyor (`curve`).
At its plainest: the rows, the `x` that gives a row's place, the lower value (`low`), the higher value (`high`) and the range's name. The band's two lines go smoothly (`curve`).

> Bir güne dokun: bandın iki ucu işaretlenir ve tooltip iki değeri birlikte yazar. Eksen sıfırdan başlamıyor: bir aralığın hiçbir yeri sıfırın üstünde durmaz.
Touch a day: the band's two ends are marked and the tooltip writes the two values together. The axis does not start at zero: nothing of a range stands on zero.

> "Sıcaklık"
"Temperature"

> "Haftanın günlerine göre en düşük ve en yüksek sıcaklık"
"The lowest and the highest temperature by day of the week"

> "Çubuk olarak"
"As bars"

> "Vardiya"
"Shift"

> "Öğle arası"
"Lunch break"

> "Ekiplere göre vardiyanın başladığı ve bittiği saat"
"The hour each team's shift starts and ends at"

> "Ekiplere göre vardiyanın başladığı ve bittiği saat, yatay"
"The hours each team's shift starts and ends at, across"

> "Bandın çizgileri"
"The band's lines"

> "Beklenen aralık"
"Expected range"

> "Aylara göre siparişlerin beklenen aralığı, kesik çizgiler ve işaretlerle"
"The expected range of orders by month, with dashed lines and marks"

> "Tahmin"
"Forecast"

> "Aylara göre sipariş tahmini ve beklenen aralığı"
"Order forecast and its expected range by month"

> "${point.label}: ${point.text}, aradaki fark ${wide.toInt()} derece"
"${point.label}: ${point.text}, ${wide.toInt()} degrees apart"

> "Bir güne bas"
"Press a day"

> "Haftanın günlerine göre sıcaklık, ölçülmeyen iki günle"
"Temperature by day of the week, with two days not measured"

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

> "Depo"
"Warehouse"

> "Mağaza"
"Store"

> "Destek"
"Support"

> "Akşam"
"Evening"

> "Tem"
"Jul"

> "Ağu"
"Aug"

> "Eyl"
"Sep"

> "Eki"
"Oct"

> "Kas"
"Nov"

> "Ara"
"Dec"

> Bant ya da çubuk
A band or bars

> Aynı aralık iki türlü çizilir. Anahtarı çevir: bant, her güne alt değerden üst değere giden bir çubuk olur (`RangeKind.Bar`). Çubuğun iki ucu da yuvarlaktır ve her günün, grafiğin genişliğinden bir bandı vardır.
The same range is drawn two ways. Turn the switch: the band becomes a bar for each day, from the lower value to the higher (`RangeKind.Bar`). Both ends of a bar are round, and each day has a band of the chart's width.

> Bant, yerden yere süren bir şeye uyar: gün gün değişen sıcaklık. Çubuk, her yerde ayrı ayrı okunan aralıklara.
A band suits what goes on from place to place: a temperature that changes day by day. Bars suit ranges that are read one by one.

> Değerler iki ucunda
The values at its two ends

> Vardiyaların başladığı ve bittiği saat, her ekip için bir çubuk. İki değer çubuğun iki ucuna yazılır (`labels`): bitiş üstüne, başlangıç altına. Saatler eksende ve etikette aynı biçimde yazılıyor (`format`). Eksen günün altışar saatinde işaretli (`values`): yuvarlak adımlar onu beşer saatte işaretlerdi.
The hours each team's shift starts and ends, a bar for each team. The two values are written at the bar's two ends (`labels`): the end over it, the start under it. The hours are written the same way on the axis and in the labels (`format`). The axis is marked every six hours of the day (`values`): round steps would have marked it every five.

> Çizgi öğle arasını gösteriyor (`marks`): hangi vardiyanın onu içine aldığı okunur.
The line shows the lunch break (`marks`): which shift takes it in is read.

> Yatay vardiyalar
Shifts across

> Aynı vardiyalar yatay (`orientation = ChartOrientation.Horizontal`): ekipler grafiğin yanından aşağı dizilir, her vardiya başladığı saatten bittiği saate soldan sağa uzanır, bir çizelgedeki gibi. Saatler grafiğin altına yazılır; öğle arası çizgisi grafiği yukarıdan aşağı keser.
The same shifts, horizontal (`orientation = ChartOrientation.Horizontal`): the teams are set down the side of the chart, and each shift goes from the left, from the hour it starts at to the hour it ends at, as on a timetable. The hours are written under the chart; the lunch break's line cuts the chart from top to bottom.

> Kesik çizgiler ve işaretler
Dashed lines and marks

> Bandın görünüşü serinin kendisinden: iki çizgisi kesik (`dash`), her noktasında bir işaret (`marker`), aradaki ton her zamankinden koyu (`fillAlpha`). Anahtarı kapat (`lines = false`): çizgiler gider, bant tonu ve işaretleriyle kalır.
The band's look comes from the series itself: its two lines dashed (`dash`), a mark on each of its points (`marker`), the tint between them darker than usual (`fillAlpha`). Turn the switch off (`lines = false`): the lines go, and the band stays with its tint and its marks.

> Tahmin ve sınırları
A forecast and its bounds

> Bandın üstünde bir çizgi isteyen grafik bir `PantrixChart`'tır: tahminin güvenilen sınırları bir `RangeSeries`, tahminin kendisi ondan sonra verilen bir `LineSeries`. Sonra verilen seri öncekinin üstüne çizilir.
A chart that wants a line over the band is a `PantrixChart`: the bounds the forecast is trusted within are a `RangeSeries`, and the forecast itself a `LineSeries` given after it. A series given later is drawn over the one before it.

> Tooltip iki seriyi birlikte yazar: sınırları bir aralık, tahmini tek bir değer olarak. Lejantta aralık bir yama, tahmin kesik bir çizgidir.
The tooltip writes the two series together: the bounds as a range, the forecast as a single value. In the legend the range is a patch and the forecast a dashed line.

> Bir aralığa basmak
Pressing a range

> Bir basış, aralığın iki değerini de alır: noktanın `value`'su üst değer, `from`'u alt değerdir; `text` ikisini grafiğin yazdığı gibi taşır. Bir güne bas: alttaki satır o günün aralığını ve genişliğini yazar.
A press is handed both values of the range: the point's `value` is the higher and its `from` the lower; `text` carries the two as the chart writes them. Press a day: the line below writes that day's range and how wide it is.

> Eksik değerler
Missing values

> Değeri olmayan günler: çarşamba ve cumartesi ölçülmemiş. Bant, değeri olmayan günden önce biter ve sonra yeniden başlar; iki yanında komşusu olmayan gün, alt değerinden üst değerine giden bir çizgidir.
Days with no values: Wednesday and Saturday were not measured. The band stops before a day with no values and starts again after it; a day with no neighbour on either side is a line from its lower value to its higher.

> Her yerde iki değerin arasında kalanı gösteren grafik: bir günün en düşük ve en yüksek sıcaklığı, bir fiyatın gördüğü en az ve en çok, bir vardiyanın başladığı ve bittiği saat.
A chart that shows what lies between two values at each place: the lowest and the highest temperature of a day, the least and the most a price went to, the hour a shift starts and ends at.

> Tek bir `RangeSeries` taşıyan bir `PantrixChart`'ın kısa yazılışıdır. Eksenler, tooltip, durum, klavye ve ekran okuyucu "Chart" sayfasında anlatıldığı gibidir.
It is the short way of writing a `PantrixChart` with a single `RangeSeries`. The axes, the tooltip, the state, the keyboard and the screen reader are as told on the "Chart" page.

> **Bant ya da çubuk.** `RangeKind.Area` aralığı yerden yere giden bir bant olarak çizer: iki çizgi ve aralarında serinin renginden bir ton. `RangeKind.Bar` her yere, alt değerden üst değere giden bir çubuk koyar; çubuğun iki ucu da yuvarlaktır, çünkü hiçbir şeyin üstünde durmaz.
**A band or bars.** `RangeKind.Area` draws the range as a band that goes from place to place: two lines, and a tint of the series' colour between them. `RangeKind.Bar` puts a bar at each place, from the lower value to the higher; both ends of the bar are round, because it stands on nothing.

> **Bandın görünüşü.** `lines = false` iki çizgiyi çizmez, bant yalnız tonuyla kalır; `dash` çizgileri kesik ya da noktalı çizer, `marker` her noktaya bir işaret koyar, `fillAlpha` aradaki tonun serinin renginden ne kadar aldığını söyler (verilmezse altıda biri kadar). Çubuk bunların hiçbirini okumaz.
**The band's look.** `lines = false` does not draw the two lines, and the band stays as its tint alone; `dash` draws the lines dashed or dotted, `marker` puts a mark on each point, and `fillAlpha` says how much of the series' colour the tint between them takes (about a sixth where it is not given). A bar reads none of these.

> **Sıfır.** Aralığın hiçbir yeri sıfırın üstünde durmaz: değer ekseni, eksen söylemedikçe sıfırdan başlamaz ve aralığın değerlerinin çevresinde kurulur. Okunan, iki değerin birbirinden ne kadar uzak olduğu ve nerede durduklarıdır.
**Zero.** Nothing of a range stands on zero: the value axis does not start at zero unless the axis says so, and is set out around the range's values. What is read is how far apart the two values are and where they lie.

> **Eksik değer.** Alt ya da üst değeri olmayan satırın ikisi de yoktur: bant ondan önce biter, sonra yeniden başlar. Tek başına kalan yer, alt değerinden üst değerine bir çizgidir.
**A missing value.** A row with no lower or no higher value has neither: the band stops before it and starts again after it. A place left by itself is a line from its lower value to its higher.

> **Tooltip ve ekran okuyucu.** İki değer aralarında bir çizgiyle yazılır: "9 – 17". Bir basış, noktanın `value`'sunda üst değeri, `from`'unda alt değeri alır.
**Tooltip and screen reader.** The two values are written with a dash between them: "9 – 17". A press is handed the higher value as the point's `value` and the lower as its `from`.

> **Değer etiketleri.** `labels` iki değeri aralığın iki ucuna yazar: üsttekini üstüne, alttakini altına.
**Value labels.** `labels` writes the two values at the two ends of the range: the higher over it, the lower under it.

> **Yatay.** `orientation = ChartOrientation.Horizontal` yerleri grafiğin yanından aşağı dizer, aralıklar boyunca uzanır: bir çizelgedeki vardiyalar gibi. Değerler grafiğin altına yazılır.
**Horizontal.** `orientation = ChartOrientation.Horizontal` sets the places down the side of the chart, and the ranges go along it: like the shifts of a timetable. The values are written under the chart.

> **Başka serilerle.** Bandın üstünde bir çizgi (sınırlarının içinde bir tahmin) ya da tek grafikte iki aralık isteyen grafik bir `PantrixChart`'tır: aralık için bir `RangeSeries`, çizgi için bir `LineSeries` alır.
**With other series.** A chart that wants a line over the band (a forecast within its bounds), or two ranges in one chart, is a `PantrixChart`: it takes a `RangeSeries` for the range and a `LineSeries` for the line.

> **Otomasyon.** Grafik, olduğu `PantrixChart` gibi etiketlenir: `Chart_<tagKey>`. Tek serisinin anahtarı `range`'dir.
**Automation.** The chart is tagged as the `PantrixChart` it is: `Chart_<tagKey>`. Its one series has the key `range`.

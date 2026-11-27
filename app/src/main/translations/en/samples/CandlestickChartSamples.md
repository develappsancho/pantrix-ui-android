# samples/CandlestickChartSamples.kt

> Bir fiyatın üç haftası
Three weeks of a price

> Bir hissenin üç haftası, işlem günü işlem günü. Yukarı kapanan günler bir renkte, aşağı kapananlar öbüründe; on dördüncü gün açıldığı yerde kapanmış ve bir çizgi olarak duruyor.
Three weeks of a share, trading day by trading day. The days that closed higher are in one colour and those that closed lower in the other; the fourteenth day closed where it opened, and stands as a line.

> Bir muma dokun ya da imleci üstüne getir: tooltip dört değeri adlarıyla yazar.
Touch a candle or move the pointer over it: the tooltip writes the four values by their names.

> "Fiyat (TL)"
"Price (TL)"

> "Bir hissenin üç haftalık günlük fiyatı"
"A share's daily price over three weeks"

> "OHLC çubukları"
"OHLC bars"

> "Bir hissenin üç haftalık günlük fiyatı, OHLC çubuklarıyla"
"A share's daily price over three weeks, as OHLC bars"

> "Destek"
"Support"

> "Bir hissenin üç haftalık günlük fiyatı, kendi renkleriyle ve bir destek seviyesiyle"
"A share's daily price over three weeks, in its own colours and with a support level"

> "Üç günlük ortalama"
"Three-day average"

> "Bir hissenin günlük fiyatı ve kapanışlarının üç günlük ortalaması"
"A share's daily price and the three-day average of its closes"

> "İçi boş mumlar"
"Hollow candles"

> "Hacim (bin lot)"
"Volume (thousand lots)"

> "Bir hissenin üç haftalık günlük fiyatı ve işlem hacmi"
"A share's daily price and trading volume over three weeks"

> "Hafta sonları olmadan"
"Without weekends"

> "Bir hissenin Haziran 2026'nın ilk üç haftasındaki günlük fiyatı, takvimdeki günlerinde"
"A share's daily price in the first three weeks of June 2026, on the days of the calendar"

> "${point.label}. gün: ${strings.decimal(swing)} TL oynadı, kapanışta $change TL"
"Day ${point.label}: moved ${strings.decimal(swing)} TL, $change TL at the close"

> "Bir muma bas"
"Press a candle"

> "2026-06-${price.day.padStart(2, '0')}T00:00:00Z"
"2026-06-${price.day.padStart(2, '0')}T00:00:00Z"

> OHLC çubukları
OHLC bars

> Aynı günler OHLC çubuklarıyla: en düşükten en yükseğe bir çizgi, solunda açılışın, sağında kapanışın çentiği. Anahtarı çevir: çubuklar muma döner.
The same days as OHLC bars: a line from the lowest to the highest, with the opening's tick at its left and the close's at its right. Turn the switch: the bars become candles.

> Kendi renklerin ve bir seviye
Your own colours and a level

> İki yönün rengi grafiğin renklerinden gelir (`ChartColors`'ın `rising` ve `falling` alanları), açıldığı yerde kapanan mumun rengi serinin kendisinden (`color`). Bir de fiyatın üç kez dönüp geldiği seviye: bir referans çizgisi.
The colours of the two ways come from the chart's colours (the `rising` and `falling` fields of `ChartColors`), and the colour of a candle that closes where it opened from the series itself (`color`). And the level the price came back to three times: a reference line.

> Renk tek başına anlam taşımamalı: bir mumun yönü tooltip'teki açılış ve kapanış değerlerinden de okunur.
Colour should not carry meaning alone: which way a candle went is read from the opening and the close in the tooltip too.

> Mumlar ve bir ortalama çizgisi
Candles and an average line

> Mumlar bir `PantrixChart`'ın serilerinden biridir ve çizgilerle birlikte durur: burada kapanışların üç günlük ortalaması, kesikli bir çizgi olarak. İki seri olduğu için lejant kendiliğinden gelir; tooltip ikisini birlikte yazar.
Candles are one of the series of a `PantrixChart`, and stand together with lines: here the three-day average of the closes, as a dashed line. Since there are two series the legend comes by itself; the tooltip writes the two together.

> İçi boş mumlar ve hacim
Hollow candles and volume

> Mumların arkasında günün işlem hacmi: `behind = true` olan bir `BarSeries` her yerde mumun arkasında, onun genişliğinde durur, mumlardan sonra verildiği hâlde. İkinci eksene göre okunur (`axis = ChartYAxis.Second`); o eksen hacmin en çoğunun üç katına kadar gider, çubuklar da grafiğin alt üçte birinde kalır.
The day's trading volume behind the candles: a `BarSeries` with `behind = true` stands behind the candle at each place, as wide as it, though it is given after the candles. It is read by the second axis (`axis = ChartYAxis.Second`); that axis goes up to three times the largest volume, and the bars stay in the lower third of the chart.

> Mumlar içi boş (`hollow`): yukarı kapanan günün gövdesi yalnız çerçevesidir. Bir haber günü olan 11'inin mumu kendi renginde (`colorOf`). Lejantta mum serisi iki yarılı bir örnektir: yükselişin ve düşüşün rengi.
The candles are hollow (`hollow`): the body of a day that closed higher is its outline alone. The candle of the 11th, a day of news, is in a colour of its own (`colorOf`). In the legend the series of candles is a sample of two halves: the rising colour and the falling one.

> Takvimdeki günler
Days on the calendar

> Aynı üç hafta, bu kez günleri birer an olarak: Haziran 2026'nın ilk üç haftası. Mumlar takvimdeki yerlerinde durur, iki hafta sonu birer boşluk olarak görünür, ve eksen haftaların başına işaretlenir.
The same three weeks, this time with each day as a moment: the first three weeks of June 2026. The candles stand where they are on the calendar, the two weekends show as gaps, and the axis is marked at the start of each week.

> Anahtarı aç (`ChartTime(gapless = true)`): borsanın kapalı olduğu hafta sonları kapanır, mumlar eşit aralıklarla yan yana durur ve eksen yine günlere ya da haftalara, her birinin ilk mumuna işaretlenir.
Turn the switch on (`ChartTime(gapless = true)`): the weekends, when the market is closed, close up, the candles stand side by side at even steps, and the axis is still marked at days or weeks, at the first candle of each.

> Günler UTC'nin günleri olduğu için eksen de UTC'ye göre okunuyor (`ChartTime`'ın `offset`'i): cihazın saati ne olursa olsun bir mum kendi gününde durur.
The days are days of UTC, so the axis is read by UTC too (the `offset` of `ChartTime`): whatever the device's clock, a candle stands on its own day.

> Bir muma basmak
Pressing a candle

> Bir basış mumu alır: noktanın `value`'su kapanış, `from`'u açılış, `high` ve `low`'u fitilin iki ucudur. Bir muma bas: alttaki satır günün ne kadar oynadığını ve nasıl kapandığını yazar.
A press is handed the candle: the point's `value` is the close, its `from` the opening, and its `high` and `low` the two ends of the wick. Press a candle: the line below writes how much the day moved and how it closed.

> Bir şeyin her yerde neyle açıldığını, neyle kapandığını ve arada vardığı en yüksek ve en düşük değeri gösteren grafik: bir fiyatın işlem günü, bir sıcaklığın günü, bir ölçümün vardiyası.
A chart that shows, at each place, what something opened at, what it closed at, and the highest and the lowest it reached between: a price's trading day, a temperature's day, a measurement's shift.

> Tek bir `CandlestickSeries` taşıyan bir `PantrixChart`'ın kısa yazılışıdır. Eksenler, tooltip, durum, klavye ve ekran okuyucu "Chart" sayfasında anlatıldığı gibidir.
It is the short way to write a `PantrixChart` that has a single `CandlestickSeries`. The axes, the tooltip, the state, the keyboard and the screen reader are as the "Chart" page tells.

> **Mum.** Her yerin açılışından kapanışına bir gövdesi, gövdenin ortasından en düşükten en yükseğe giden ince bir fitili vardır. Açılışının üstünde kapanan mum grafiğin `rising` renginde, altında kapanan `falling` renginde çizilir: temanın `success` ve `danger` renkleri, `colors` başka söylemedikçe. Açıldığı yerde kapanan mum bir yatay çizgidir ve serinin kendi rengindedir (`color`).
**Candle.** Each place has a body from its opening to its close, and a thin wick through the body's middle from the lowest to the highest. A candle that closes over its opening is drawn in the chart's `rising` colour and one that closes under it in its `falling` colour: the theme's `success` and `danger`, unless `colors` says otherwise. A candle that closes where it opened is a line across, in the series' own colour (`color`).

> **OHLC çubuğu.** `kind = CandleKind.Ohlc` gövde yerine bir çizgi çizer: en düşükten en yükseğe, açılışta satırların geldiği yana, kapanışta gittiği yana birer çentikle. Mumların sıkıştığı yerde ayrık kalır.
**OHLC bar.** `kind = CandleKind.Ohlc` draws a line in place of the body: from the lowest to the highest, with a tick at the opening on the side lines come from and one at the close on the side they go to. It stays apart where candles would crowd.

> **İçi boş mum.** `hollow = true` yukarı kapanan mumun gövdesini yalnız çerçevesiyle çizer, fitil gövdenin dışında kalır: yön renksiz de okunur. Aşağı kapanan mum dolu kalır.
**Hollow candle.** `hollow = true` draws the body of a candle that closed higher as its outline alone, with the wick outside the body: the way it went is read without its colour too. A candle that closed lower stays filled.

> **Mumun kendi rengi.** `colorOf` bir satırın mumuna kendi rengini verir (bir haber günü); `Color.Unspecified` veren satırın mumu yönünün renginde kalır.
**A candle's own colour.** `colorOf` gives a row's candle a colour of its own (a day of news); the candle of a row that gives `Color.Unspecified` stays in the colour of its way.

> **Lejant.** Lejantta mum serisi iki yarılı bir örnektir: yükselişin ve düşüşün rengi.
**Legend.** In the legend a series of candles is a sample of two halves: the rising colour and the falling one.

> **Hacim.** `behind = true` olan bir `BarSeries` her yerde mumun arkasında, onun genişliğinde durur: günün işlem hacmi. İkinci eksene göre okunur ve o eksenin üst sınırı çubukları grafiğin altında tutar.
**Volume.** A `BarSeries` with `behind = true` stands behind the candle at each place, as wide as it: the day's trading volume. It is read by the second axis, and that axis' top keeps the bars low in the chart.

> **Dört değer.** Bir satırın dört değeri de vardır ya da mumu yoktur. Fitil gövdeden kısa olmaz: kapanışın altında verilen bir en yüksek, kapanış sayılır.
**Four values.** A row has all four values, or it has no candle. The wick is no shorter than the body: a highest given under the close is taken for the close.

> **Sıfır.** Değer ekseni sıfırı kendiliğinden içine almaz: okunan, değerin büyüklüğü değil hareketidir.
**Nought.** The axis of values does not take nought in by itself: what is read is how the value moves, not how large it is.

> **Tooltip ve ekran okuyucu.** Bir mum dört değeriyle yazılır, her biri temanın dilindeki adıyla: açılış, en yüksek, en düşük, kapanış. Bir basış, noktanın `value`'sunda kapanışı, `from`'unda açılışı, `high` ve `low`'unda fitilin iki ucunu alır.
**Tooltip and screen reader.** A candle is written as its four values, each by its name in the theme's language: open, high, low, close. A press is handed the close in the point's `value`, the opening in its `from`, and the two ends of the wick in its `high` and `low`.

> **Başka serilerle.** Mumlar bir `PantrixChart`'ta çizgilerle birlikte durur: bir hareketli ortalama, bir hedef.
**With other series.** Candles stand together with lines in a `PantrixChart`: a moving average, a target.

> **Zaman ekseni.** Satırların `x`'i bir an (`kotlin.time.Instant`) verdiğinde mumlar anlarının olduğu yerde durur: satırı olmayan gün bir boşluktur, eksen de günlere değil yuvarlak tarihlere işaretlenir.
**Time axis.** When the rows' `x` gives a moment (`kotlin.time.Instant`), the candles stand where their moments are: a day with no row is a gap, and the axis is marked at round dates, not at the days.

> **Otomasyon.** Grafik, olduğu `PantrixChart` gibi etiketlenir: `Chart_<tagKey>`. Tek serisinin anahtarı `candles`'tır.
**Automation.** The chart is tagged as the `PantrixChart` it is: `Chart_<tagKey>`. Its one series has the key `candles`.

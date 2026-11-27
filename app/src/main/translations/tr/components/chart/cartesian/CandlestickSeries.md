# components/chart/cartesian/CandlestickSeries.kt

> A series of four values at a place: what something opened at there and closed at, and the highest and the lowest it reached between the two, as a price does in a day of trading.
Bir yerde dört değeri olan bir seri: bir şeyin orada neyle açıldığı ve neyle kapandığı, bir de ikisinin arasında vardığı en yüksek ve en düşük değer; bir fiyatın bir işlem gününde yaptığı gibi.

> A place has a body from its opening to its close, as wide as a bar, and a thin wick through the body's middle from the lowest to the highest. A candle that closes over its opening is drawn in the chart's `rising` colour and one that closes under it in its `falling` colour, which a chart's `colors` say; one that closes where it opened is a line across, in the series' own `color`. A `hollow` series draws the body of a candle that closes over its opening as its outline alone, with the wick outside it, which tells the two ways apart without their colours. `colorOf` gives a candle a colour of its own, a day of news in another, and the way it went to the others. In the legend a series of candles has a sample of two halves, the rising colour and the falling one.
Bir yerin açılışından kapanışına, bir çubuk kadar geniş bir gövdesi, gövdenin ortasından en düşükten en yükseğe giden ince bir fitili vardır. Açılışının üstünde kapanan mum grafiğin `rising` renginde, altında kapanan `falling` renginde çizilir; bunları grafiğin `colors`'ı söyler. Açıldığı yerde kapanan mum bir yatay çizgidir, serinin kendi `color`'ında. `hollow` bir seri, açılışının üstünde kapanan mumun gövdesini yalnız çerçevesiyle, fitili dışında kalarak çizer; iki yön renkleri olmadan da ayrılır. `colorOf` bir muma kendi rengini verir, bir haber gününü başka bir renkte gösterir, öbürlerini gittikleri yönün renginde bırakır. Lejantta bir mum serisinin örneği iki yarıdır: yükselişin rengi ve düşüşünki.

> A row has all four values or none: where one is missing, or is no number, the place has no candle. The wick reaches at least as far as the body does: a highest under the close is taken for the close.
Bir satırın dört değeri de vardır ya da hiçbiri yoktur: biri eksikse ya da sayı değilse o yerin mumu olmaz. Fitil en az gövde kadar uzanır: kapanışın altındaki bir en yüksek, kapanış sayılır.

> In the tooltip a candle has a row for each of its four values, called by what it is in the theme's language, and a screen reader is told the same. A press is handed the close as the point's `value`, the opening as its `from`, and the two ends of the wick as its `high` and its `low`.
Tooltip'te bir mumun dört değerinin her biri için bir satırı vardır, temanın dilindeki adıyla; ekran okuyucuya da aynısı söylenir. Bir basış, noktanın `value`'sunda kapanışı, `from`'unda açılışı, `high`'ında ve `low`'unda fitilin iki ucunu alır.

> A chart that has candles gives each place a band of its width, as a chart with bars does. Its axis of values does not take nought in by itself: what is read is how the values move, not how large they are. The series is of no stack, and writes no values at its marks.
Mumları olan bir grafik, çubukları olan bir grafik gibi, her yere genişliğinden bir bant verir. Değer ekseni sıfırı kendiliğinden içine almaz: okunan, değerlerin büyüklüğü değil hareketidir. Seri yığılmaz ve işaretlerine değer yazmaz.

> Two series are the same series where everything they were built from is the same, the functions among them.
Kuruldukları her şey aynı olan iki seri, fonksiyonlar da dahil, aynı seridir.

> The rows.
Satırlar.

> Where a row stands along the chart: a moment, a day's name, anything that is equal to itself.
Bir satırın grafik boyunca nerede durduğu: bir an, bir günün adı, kendisine eşit olan herhangi bir şey.

> What the row opened at.
Satırın neyle açıldığı.

> The highest it reached.
Vardığı en yüksek değer.

> The lowest it reached.
Vardığı en düşük değer.

> What it closed at.
Neyle kapandığı.

> The colour of a candle that closes where it opened, and of the series in a legend. Left out, it is the theme's chart colour for the series' place among the series of the chart.
Açıldığı yerde kapanan mumun, ve lejanttaki serinin rengi. Verilmezse, serinin grafiğin serileri arasındaki yerine göre temanın grafik rengidir.

> Whether a place is drawn as a candle or as an OHLC bar.
Bir yerin mum olarak mı, OHLC çubuğu olarak mı çizildiği.

> Whether the body of a candle that closes over its opening is its outline alone. An OHLC bar has no body, and is drawn the same either way.
Açılışının üstünde kapanan mumun gövdesinin yalnız çerçevesi olup olmadığı. Bir OHLC çubuğunun gövdesi yoktur, iki durumda da aynı çizilir.

> The colour of a row's candle, or `Color.Unspecified` for the colour of the way it went. Null gives every candle the colour of its way.
Bir satırın mumunun rengi, ya da gittiği yönün rengi için `Color.Unspecified`. Null her mumu yönünün renginde çizer.

> Which of the chart's axes of values the series is read by.
Serinin, grafiğin değer eksenlerinden hangisiyle okunduğu.

> How a `CandlestickSeries` draws the four values of a place.
Bir `CandlestickSeries`'in bir yerin dört değerini nasıl çizdiği.

> A body from the opening to the close, with a wick through its middle from the lowest to the highest.
Açılıştan kapanışa bir gövde, ortasından en düşükten en yükseğe giden bir fitille.

> A line from the lowest to the highest, with a tick before it at the opening and one after it at the close: an OHLC bar, which stays apart from its neighbours where candles would crowd.
En düşükten en yükseğe bir çizgi, önünde açılışta, ardında kapanışta birer çentikle: mumların sıkışacağı yerde komşularından ayrık duran bir OHLC çubuğu.

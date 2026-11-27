# components/chart/candlestick/CandlestickChart.kt

> What something opened at, closed at, and the highest and the lowest it reached between, at each place: a body with a wick, in the colour of the way it closed, or an OHLC bar. The short way to a chart of one series of candles.
Bir şeyin her yerde neyle açıldığı, neyle kapandığı ve arada ulaştığı en yüksek ve en düşük değer: kapanış yönünün renginde fitilli bir gövde ya da bir OHLC çubuğu. Tek bir mum serisinin grafiğinin kısa yolu.

> ohlc, stock chart, financial chart, price chart, candles
mum grafik, ohlc, borsa grafiği, finans grafiği, fiyat grafiği, mumlar

> A candlestick chart: at each place what something opened at and closed at, and the highest and the lowest it reached between the two, as a price does in a day of trading.
Bir mum grafiği: her yerde bir şeyin neyle açıldığı ve neyle kapandığı, bir de ikisinin arasında vardığı en yüksek ve en düşük değer; bir fiyatın bir işlem gününde yaptığı gibi.

> It is a `PantrixChart` with one `CandlestickSeries`, written shorter: it does everything a chart does. A place has a body from its opening to its close and a thin wick from its lowest to its highest. A candle that closes over its opening is drawn in the chart's `rising` colour and one that closes under it in its `falling` colour, the theme's `success` and `danger` unless `colors` says otherwise; one that closes where it opened is a line across, in `color`.
Tek bir `CandlestickSeries` taşıyan bir `PantrixChart`'tır, daha kısa yazılmış: bir grafiğin yaptığı her şeyi yapar. Bir yerin açılışından kapanışına bir gövdesi, en düşüğünden en yükseğine ince bir fitili vardır. Açılışının üstünde kapanan mum grafiğin `rising` renginde, altında kapanan `falling` renginde çizilir: `colors` başka söylemedikçe temanın `success`'i ve `danger`'ı. Açıldığı yerde kapanan mum bir yatay çizgidir, `color`'da.

> A row has all four values or none: where one is missing, the place has no candle. The axis of values does not take nought in by itself: it goes from a round number under the lowest to one over the highest.
Bir satırın dört değeri de vardır ya da hiçbiri yoktur: biri eksikse o yerin mumu olmaz. Değer ekseni sıfırı kendiliğinden içine almaz: en düşüğün altındaki yuvarlak bir sayıdan en yükseğin üstündekine gider.

> In the tooltip and to a screen reader a candle is its four values, each called by what it is in the theme's language. A press is handed the close as the point's `value`, the opening as its `from`, and the ends of the wick as its `high` and its `low`.
Tooltip'te ve ekran okuyucuda bir mum dört değeridir, her biri temanın dilindeki adıyla. Bir basış, noktanın `value`'sunda kapanışı, `from`'unda açılışı, `high`'ında ve `low`'unda fitilin iki ucunu alır.

> Where every row's `x` is a moment, a `kotlin.time.Instant`, the candles stand where their moments are, and a day with no row is a gap: a weekend between two weeks of trading.
Her satırın `x`'i bir an, bir `kotlin.time.Instant` olduğunda mumlar anlarının olduğu yerde durur ve satırı olmayan gün bir boşluktur: iki işlem haftasının arasındaki hafta sonu.

> the rows.
satırlar.

> where a row stands along the chart: a moment, a day's name, anything that is equal to itself.
bir satırın grafik boyunca nerede durduğu: bir an, bir günün adı, kendisine eşit olan herhangi bir şey.

> what a row opened at, or null where it has no value.
bir satırın neyle açıldığı, ya da değeri yoksa null.

> the highest it reached.
vardığı en yüksek değer.

> the lowest it reached.
vardığı en düşük değer.

> what it closed at.
neyle kapandığı.

> what the values are of: what a screen reader calls the chart where it has no `description`.
değerlerin neyin değeri olduğu: `description`'ı olmayan grafiğin ekran okuyucudaki adı.

> the chart's modifier. A height here is the chart's.
grafiğin modifier'ı. Buradaki bir yükseklik grafiğindir.

> whether a place is drawn as a candle or as an OHLC bar: a line with a tick at each side.
bir yerin mum olarak mı, OHLC çubuğu olarak mı çizildiği: iki yanında birer çentik olan bir çizgi.

> whether the body of a candle that closes over its opening is its outline alone, with the wick outside it. An OHLC bar is drawn the same either way.
açılışının üstünde kapanan mumun gövdesinin yalnız çerçevesi olup olmadığı; fitil gövdenin dışında kalır. Bir OHLC çubuğu iki durumda da aynı çizilir.

> the colour of a candle that closes where it opened. Left out, it is the first of the chart's colours.
açıldığı yerde kapanan mumun rengi. Verilmezse grafiğin renklerinin ilkidir.

> the colour of a row's candle, or `Color.Unspecified` for the colour of the way it went. `null` gives every candle the colour of its way.
bir satırın mumunun rengi, ya da gittiği yönün rengi için `Color.Unspecified`. `null` her mumu yönünün renginde çizer.

> the axis of the places, under the chart. `null` draws nothing of it.
yerlerin ekseni, grafiğin altında. `null` ondan hiçbir şey çizmez.

> the axis of the values, beside the chart. `null` draws nothing of it.
değerlerin ekseni, grafiğin yanında. `null` ondan hiçbir şey çizmez.

> the lines and the bands drawn in the plot besides the candles: a level that held, a target.
mumların yanında çizim alanına çizilen çizgiler ve bantlar: tutunan bir seviye, bir hedef.

> what is shown for the place that is pointed at. `null` shows none.
gösterilen yer için gösterilen şey. `null` hiç göstermez.

> what lets the reader look closer at a part of the places and move along the rest. `null`, which it is unless the chart is given one, shows all the places and no more.
okuyucunun yerlerin bir kısmına yakından bakmasını ve geri kalanı boyunca kaydırmasını sağlayan şey. Grafiğe verilmedikçe `null`'dır; `null` bütün yerleri gösterir, başka bir şey yapmaz.

> what lets the reader take the chart out of the app as a file: a picture, or a drawing that is sharp at any size. `null`, which it is unless the chart is given one, and the chart has no such button.
okuyucunun grafiği uygulamadan bir dosya olarak çıkarmasını sağlayan şey: bir resim, ya da her boyutta keskin bir çizim. Grafiğe verilmedikçe `null`'dır, ve grafiğin böyle bir düğmesi olmaz.

> what the chart shows in its plot while it has no value to draw, in the place of the theme's words for it ("No data"), which a screen reader is then not told either. `null` writes the words. A file the chart is exported as says them.
grafiğin çizecek değeri yokken çizim alanında gösterdiği şey: temanın bunun için yazdığı sözün ("Veri yok") yerine; o zaman ekran okuyucuya da o söz söylenmez. `null` sözü yazar. Grafiğin dışa aktarıldığı dosya sözü yazar.

> what the reader points at: the chart's own where none is given.
okuyucunun gösterdiği yer: verilmezse grafiğin kendisininki.

> what the chart shows, in a few words, for a screen reader.
grafiğin ne gösterdiği, birkaç sözcükle, ekran okuyucu için.

> called with the candle that is pressed.
basılan mumla çağrılır.

> this chart's own geometry: a candle is as wide as a bar, and its wick as thin as the grid's lines.
bu grafiğin kendi geometrisi: bir mum bir çubuk kadar geniştir, fitili de kılavuz çizgileri kadar incedir.

> this chart's own colours, where they are not the theme's: `rising` and `falling` among them.
bu grafiğin kendi renkleri, temanınkiler olmadıkları yerde: `rising` ve `falling` da aralarında.

> the chart's automation key. The chart is tagged as the `PantrixChart` it is, `Chart_<tagKey>`, and its parts and events are that chart's; its one series has the key `candles`.
grafiğin otomasyon anahtarı. Grafik, olduğu `PantrixChart` gibi etiketlenir, `Chart_<tagKey>`, ve parçaları ile olayları o grafiğinkilerdir; tek serisinin anahtarı `candles`'tır.

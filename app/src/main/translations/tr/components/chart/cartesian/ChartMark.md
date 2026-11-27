# components/chart/cartesian/ChartMark.kt

> Something a `PantrixChart` draws in its plot besides its series, for them to be read by: a line at a value or at a place, a band between two.
Bir `PantrixChart`'ın, serilerinin yanında, onlara göre okunsunlar diye çizim alanına çizdiği şey: bir değerde ya da bir yerde bir çizgi, ikisinin arasında bir bant.

> A mark at a value is drawn against the axis of values it names, and that axis goes far enough to show it. A mark at a place that no series of the chart names is not drawn. A mark that has a label is said to a screen reader after the chart's description, with the value or the place it stands at.
Bir değerdeki işaret, adını verdiği değer eksenine göre çizilir ve o eksen onu gösterecek kadar uzar. Grafiğin hiçbir serisinin adını vermediği bir yerdeki işaret çizilmez. Etiketi olan işaret, ekran okuyucuya grafiğin açıklamasından sonra, durduğu değerle ya da yerle söylenir.

> In a chart whose places are moments, each a `kotlin.time.Instant`, a mark at a place stands at any moment, whether a row names it or not, and a band goes from a moment to another: the hour of a release, the days of a holiday. The axis of time goes as far as a mark that stands before the rows or after them, as an axis of values goes as far as a mark at a value; one whose places stand at even steps (`ChartTime.gapless`) does not, and a mark past its rows is not drawn. On a numeric axis of places (`ChartAxis.numeric`) a mark stands at any number in the same way.
Yerleri an, her biri bir `kotlin.time.Instant` olan bir grafikte bir yerdeki işaret, bir satır o anı adlandırsın ya da adlandırmasın, herhangi bir anda durur; bir bant da bir andan ötekine gider: bir sürümün saati, bir tatilin günleri. Zaman ekseni, satırlardan önce ya da sonra duran bir işarete kadar uzar; bir değer ekseninin bir değerdeki işarete kadar uzaması gibi. Yerleri eşit aralıklarla duran eksen (`ChartTime.gapless`) uzamaz ve satırlarının dışındaki işaret çizilmez. Sayı olan bir yer ekseninde (`ChartAxis.numeric`) bir işaret aynı biçimde herhangi bir sayıda durur.

> A scatter chart draws them too. Both of its axes are of values: a mark at a place stands there at a value of the axis along the chart, a number, and that axis goes far enough to show it.
Bir saçılım grafiği de onları çizer. Onun iki ekseni de değer eksenidir: bir yerdeki işaret orada grafik boyunca uzanan eksenin bir değerinde, bir sayıda durur ve o eksen onu gösterecek kadar uzar.

> What is written at the mark, and said of it to a screen reader. Left out, the mark has no words.
İşaretin yanına yazılan ve ekran okuyucuya onun için söylenen şey. Verilmezse işaretin sözü yoktur.

> The colour the mark is drawn in. Left out, it is the colour the axes are written in.
İşaretin çizildiği renk. Verilmezse eksenlerin yazıldığı renktir.

> Which of the chart's axes of values the mark's values are read by. A mark at a place has no use for it.
İşaretin değerlerinin, grafiğin değer eksenlerinden hangisiyle okunduğu. Bir yerdeki işaretin bununla işi yoktur.

> Where the label is written along the mark.
Etiketin işaret boyunca yazıldığı yer.

> Whether the mark is drawn over the series, and not behind them. Its label is written over the series either way, on a plate of the tooltip's colour: so that it reads on a bar and over a line.
İşaretin serilerin arkasına değil üstüne çizilip çizilmediği. Etiketi her iki durumda da serilerin üstüne, tooltip renginde bir zeminin üstüne yazılır: bir çubuğun üstünde ve bir çizginin üzerinde de okunsun diye.

> A line through the plot: across it at the value `y`, or up it at the place `x`, one of the two.
Çizim alanından geçen bir çizgi: `y` değerinde boydan boya, ya da `x` yerinde yukarı doğru; ikisinden biri.

> It is drawn over the series unless it says otherwise, as wide as the style's `markLineWidth`. Its label is written over a line across the plot, or under it where it is too near the plot's top, and beside a line up the plot; at its end unless it says otherwise: at the side lines end at, and at the top of a line up the plot.
Aksi söylenmedikçe serilerin üstüne, stilin `markLineWidth` değeri kadar kalın çizilir. Etiketi, çizim alanı boyunca uzanan bir çizginin üstüne, alanın tepesine çok yakınsa altına; yukarı doğru bir çizginin yanına yazılır. Aksi söylenmedikçe sonunda: çizgilerin bittiği yanda ve yukarı doğru bir çizginin tepesinde.

> Two are the same line where everything they were built from is the same.
Kuruldukları her şey aynıysa iki çizgi aynı çizgidir.

> The value the line stands at.
Çizginin durduğu değer.

> The place the line stands at: what a series' `x` gives for that place.
Çizginin durduğu yer: bir serinin `x`'inin o yer için verdiği şey.

> Whether the line is drawn whole, in dashes or in dots.
Çizginin bütün mü, kesik mi, noktalı mı çizildiği.

> A band of the plot, shaded: across it between the values `y1` and `y2`, or up it between the places `x1` and `x2`, one of the two.
Çizim alanının gölgelenmiş bir bandı: `y1` ile `y2` değerlerinin arasında boydan boya, ya da `x1` ile `x2` yerlerinin arasında yukarı doğru; ikisinden biri.

> A band with one end goes from it to the end of the axis: `y1` alone up to the axis' top and `y2` alone from its foot, `x1` alone on to the last place and `x2` alone from the first. Between two places of a chart with bars it takes in the bars of both.
Tek ucu olan bant oradan eksenin sonuna gider: yalnızca `y1` eksenin tepesine kadar, yalnızca `y2` ayağından başlayarak, yalnızca `x1` son yere kadar, yalnızca `x2` ilk yerden başlayarak. Çubuğu olan bir grafiğin iki yeri arasında ikisinin de çubuklarını içine alır.

> It is drawn behind the series unless it says otherwise, in a tint of its colour, as much of it as the style's `markBandAlpha` says. Its label is written inside it at its top: in its corner at the side lines start at unless it says otherwise.
Aksi söylenmedikçe serilerin arkasına, renginin stilin `markBandAlpha` değerinin söylediği kadarıyla bir tonunda çizilir. Etiketi içine, tepesine yazılır: aksi söylenmedikçe çizgilerin başladığı yandaki köşesine.

> Two are the same band where everything they were built from is the same.
Kuruldukları her şey aynıysa iki bant aynı banttır.

> The value the band starts at.
Bandın başladığı değer.

> The value it ends at.
Bittiği değer.

> The place the band starts at: what a series' `x` gives for that place.
Bandın başladığı yer: bir serinin `x`'inin o yer için verdiği şey.

> The place it ends at.
Bittiği yer.

# components/chart/common/ChartColorScale.kt

> How a chart turns a value into a shade: the two ends of its scale, how many shades it has, and its colours. A heatmap shades its cells by one, and a treemap given one its tiles.
Bir grafiğin bir değeri nasıl tona çevirdiği: ölçeğinin iki ucu, kaç tonu olduğu ve renkleri. Bir ısı haritası hücrelerini, ölçek verilen bir ağaç haritası karolarını onunla tonlar.

> A cell is drawn in `color`, the more of it the further its value is along the scale: a little of it for the least, and all of it for the most. The colour lies on what the chart stands on, so that a scale reads in a light theme and in a dark one. Given a `low` colour, the scale goes from it to `color` instead: the two are mixed in Oklab, where each step along looks as large as the next, and the least is drawn in `low` itself. Such a scale is the same in a light theme and a dark one: the two colours are the caller's to choose for both. A value under `min` is drawn as the least, and one over `max` as the most.
Bir hücre `color` ile çizilir; değeri ölçek boyunca ne kadar ilerideyse renkten o kadar çok: en küçük için azı, en büyük için tamamı. Renk grafiğin durduğu zeminin üstünde durur; böylece ölçek açık temada da koyu temada da okunur. Bir `low` rengi verilirse ölçek bunun yerine ondan `color`'a gider: iki renk, her adımın bir öncekiyle aynı ölçüde değiştiği Oklab'da karıştırılır ve en küçük `low`'un kendisiyle çizilir. Böyle bir ölçek açık temada da koyu temada da aynıdır: iki rengi ikisine de uyacak biçimde seçmek çağırana kalır. `min`'in altındaki değer en küçük gibi, `max`'ın üstündeki en büyük gibi çizilir.

> Two scales are the same where all six are.
Altısı da aynı olan iki ölçek aynıdır.

> The value the lightest shade stands for. Left out, it is the least of the chart's values.
En açık tonun karşıladığı değer. Verilmezse grafiğin değerlerinin en küçüğüdür.

> The value the full colour stands for. Left out, it is the most of them.
Rengin tamamının karşıladığı değer. Verilmezse en büyükleridir.

> How many shades the scale has: with five, the scale is cut into five even ranges and every value of a range has that range's shade. Nought, every value has a shade of its own.
Ölçeğin kaç tonu olduğu: beşle ölçek beş eşit aralığa bölünür ve bir aralığın her değeri o aralığın tonunu alır. Sıfırsa her değerin kendi tonu vardır.

> The colour of the most. Left out, it is the first of the theme's chart colours.
En büyüğün rengi. Verilmezse temanın grafik renklerinin ilkidir.

> The colour of the least. Left out, the least is a little of `color` on what the chart stands on.
En küçüğün rengi. Verilmezse en küçük, `color`'ın grafiğin durduğu zeminin üstündeki biraz payıdır.

> Ranges of a colour and a name each, in place of the shades: on target, watch, breach. A value has the colour of the last band whose `ChartColorBand.from` it reaches, and of the first where it reaches none, and the legend writes each band's name by its colour. Given bands, the five above say nothing. Empty for the shades.
Tonların yerine, her birinin bir rengi ve bir adı olan aralıklar: hedefte, izle, aşım. Bir değer, `ChartColorBand.from`'una eriştiği son bandın rengini, hiçbirine erişmiyorsa ilkinin rengini alır; açıklama her bandın adını renginin yanına yazar. Bantlar verilince yukarıdaki beşi bir şey söylemez. Tonlar için boştur.

> A range of a `ChartColorScale` cut into bands: the values from `from` up to the next band's, in `color`, called `name` in the legend. A band's colour is the caller's to choose for the light theme and the dark one, as a project's state is drawn: on target in the success role, watch in the warning role, breach in the danger role.
Bantlara bölünmüş bir `ChartColorScale`'in bir aralığı: `from`'dan bir sonraki bandınkine kadar olan değerler, `color` renginde, açıklamada `name` adıyla. Bandın rengini açık tema ve koyu tema için çağıran seçer, bir projenin durumu çizilirken olduğu gibi: hedefte başarı rolünde, izle uyarı rolünde, aşım tehlike rolünde.

> The least value of the band.
Bandın en küçük değeri.

> What a cell of the band is filled with.
Bandın bir hücresinin dolgusu.

> What the legend calls the band.
Açıklamanın banda verdiği ad.

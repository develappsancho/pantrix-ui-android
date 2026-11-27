# components/chart/cartesian/WaterfallSeries.kt

> A series whose values are steps: each bar starts where the one before it ended, so that the chart shows how an amount comes about, what was added to it and what was taken from it on the way.
Değerleri adım olan bir seri: her çubuk bir öncekinin bittiği yerden başlar; böylece grafik bir miktarın nasıl oluştuğunu, yolda ona ne eklendiğini ve ondan ne götürüldüğünü gösterir.

> A row's value is what the row adds, and under nought what it takes away. The steps are counted along the chart's places, in their order. A step that adds is drawn in the chart's `rising` colour and one that takes away in its `falling` colour, which a chart's `colors` say; a thin line leads from the end of each bar to where the next begins.
Bir satırın değeri satırın eklediğidir; sıfırın altındaysa götürdüğü. Adımlar grafiğin yerleri boyunca, onların sırasıyla sayılır. Ekleyen adım grafiğin `rising` renginde, götüren adım `falling` renginde çizilir; bunları grafiğin `colors`'ı söyler. Her çubuğun ucundan bir sonrakinin başladığı yere ince bir çizgi gider.

> **Totals.** A row that `total` says is a total stands on nought and shows what the steps before it come to: its own value is not asked for. A total that does have a value is where the count starts again: an opening amount before the first step, or a count taken up again from a known figure. Totals are drawn in the series' own `color`.
**Toplamlar.** `total`'ın toplam dediği satır sıfırın üstünde durur ve kendinden önceki adımların vardığı yeri gösterir: kendi değeri sorulmaz. Değeri olan bir toplam sayımın yeniden başladığı yerdir: ilk adımdan önceki bir açılış tutarı, ya da bilinen bir rakamdan yeniden alınan bir sayım. Toplamlar serinin kendi `color`'ında çizilir.

> A row with no value is a step of nothing, and has no bar. A waterfall does not stack, and its axis takes nought in: its totals stand on it.
Değeri olmayan satır hiçbir şey eklemeyen bir adımdır ve çubuğu yoktur. Bir şelale yığılmaz, ve ekseni sıfırı içine alır: toplamları onun üstünde durur.

> In the tooltip and to a screen reader a step is what it adds, with its sign, and a total what it comes to. A press is handed the step as the point's `value` and the level it starts from as its `from`: what the count has come to after it is the two together.
Tooltip'te ve ekran okuyucuda bir adım eklediğiyle, işaretiyle yazılır; bir toplam vardığı yerle. Bir basış, noktanın `value`'sunda adımı, `from`'unda adımın başladığı seviyeyi alır: sayımın ondan sonra vardığı yer ikisinin toplamıdır.

> Two series are the same series where everything they were built from is the same, the three functions among them.
Kuruldukları her şey aynı olan iki seri, üç fonksiyon da dahil, aynı seridir.

> The rows, in the order their steps are counted.
Satırlar, adımlarının sayıldığı sırayla.

> Where a row stands along the chart: a name, a day, anything that is equal to itself.
Bir satırın grafik boyunca nerede durduğu: bir ad, bir gün, kendisine eşit olan herhangi bir şey.

> What a row adds, under nought what it takes away, or null where it has no value. For a total, the amount the count starts again from, or null for what the steps before it come to.
Bir satırın eklediği, sıfırın altındaysa götürdüğü, ya da değeri yoksa null. Bir toplam için, sayımın yeniden başladığı tutar, ya da kendinden önceki adımların vardığı yer için null.

> Whether a row is a total. Null, the series has none.
Bir satırın toplam olup olmadığı. Null ise serinin toplamı yoktur.

> Whether a line leads from the end of each bar to the next.
Her çubuğun ucundan bir sonrakine bir çizgi gidip gitmediği.

> Which of the chart's axes of values the series is read by.
Serinin, grafiğin değer eksenlerinden hangisiyle okunduğu.

> What each bar stands for written at its end: a step with its sign, a total as it is. Null writes none.
Her çubuğun neyi gösterdiği, ucuna yazılmış: bir adım işaretiyle, bir toplam olduğu gibi. Null hiçbirini yazmaz.

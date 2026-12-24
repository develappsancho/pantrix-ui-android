# components/chart/waterfall/WaterfallChart.kt

> How an amount comes about, step by step: each bar starts where the one before it ended, up for what is added and down for what is taken away, with totals that stand on nought. The short way to a chart of one waterfall.
Bir miktarın adım adım nasıl oluştuğu: her çubuk bir öncekinin bittiği yerden başlar, eklenen için yukarı, çıkarılan için aşağı; toplamlar sıfırın üstünde durur. Tek bir şelalenin grafiğinin kısa yolu.

> bridge chart, cascade, variance, running total, profit and loss
şelale grafik, köprü grafik, basamak, fark, kümülatif toplam, kâr zarar

> A waterfall chart: how an amount comes about, step by step. Each bar starts where the one before it ended, going up for what a row adds and down for what it takes away, and a total stands on nought and shows what the steps before it come to.
Bir şelale grafiği: bir miktarın adım adım nasıl oluştuğu. Her çubuk bir öncekinin bittiği yerden başlar; satırın eklediği kadar yukarı, götürdüğü kadar aşağı gider. Bir toplam sıfırın üstünde durur ve kendinden önceki adımların vardığı yeri gösterir.

> It is a `PantrixChart` with one `WaterfallSeries`, written shorter: it does everything a chart does. A step that adds is drawn in the chart's `rising` colour and one that takes away in its `falling` colour, the theme's `success` and `danger` unless `colors` says otherwise; a total is drawn in `color`. A thin line leads from the end of each bar to where the next begins. Horizontal, as the `orientation` has it, the places go down the chart's side, one under the other, and the bars along it, each starting where the one over it ended.
Tek bir `WaterfallSeries` taşıyan bir `PantrixChart`'tır, daha kısa yazılmış: bir grafiğin yaptığı her şeyi yapar. Ekleyen adım grafiğin `rising` renginde, götüren adım `falling` renginde çizilir: `colors` başka söylemedikçe temanın `success`'i ve `danger`'ı. Bir toplam `color`'da çizilir. Her çubuğun ucundan bir sonrakinin başladığı yere ince bir çizgi gider. `orientation` yataysa yerler grafiğin yanından birbirinin altında aşağı dizilir, çubuklar boyunca uzanır; her biri üstündekinin bittiği yerden başlar.

> **Totals.** A row that `total` says is a total needs no value: it shows the count so far. A total that does have a value is where the count starts again, as an opening amount before the first step is. A row that is no total and has no value is a step of nothing, and has no bar.
**Toplamlar.** `total`'ın toplam dediği satırın değere ihtiyacı yoktur: o ana kadarki sayımı gösterir. Değeri olan bir toplam, sayımın yeniden başladığı yerdir; ilk adımdan önceki bir açılış tutarı böyledir. Toplam olmayan ve değeri olmayan satır hiçbir şey eklemeyen bir adımdır ve çubuğu yoktur.

> In the tooltip and to a screen reader a step is what it adds, with its sign, and a total what it comes to. A press is handed the step as the point's `value` and the level it starts from as its `from`.
Tooltip'te ve ekran okuyucuda bir adım eklediğiyle, işaretiyle yazılır; bir toplam vardığı yerle. Bir basış, noktanın `value`'sunda adımı, `from`'unda adımın başladığı seviyeyi alır.

> the rows, in the order their steps are counted.
satırlar, adımlarının sayıldığı sırayla.

> where a row stands along the chart: a name, a day, anything that is equal to itself.
bir satırın grafik boyunca nerede durduğu: bir ad, bir gün, kendisine eşit olan herhangi bir şey.

> what a row adds, under nought what it takes away, or null where it has no value. For a total, the amount the count starts again from, or null for what the steps before it come to.
bir satırın eklediği, sıfırın altındaysa götürdüğü, ya da değeri yoksa null. Bir toplam için, sayımın yeniden başladığı tutar, ya da kendinden önceki adımların vardığı yer için null.

> what the amounts are of: what the tooltip calls them, and a screen reader the chart where it has no `description`.
tutarların neyin tutarı olduğu: tooltip'in onlara verdiği ad, ve `description`'ı olmayan grafiğin ekran okuyucudaki adı.

> the chart's modifier. A height here is the chart's.
grafiğin modifier'ı. Buradaki bir yükseklik grafiğindir.

> whether a row is a total. `null`, the chart has none.
bir satırın toplam olup olmadığı. `null` ise grafiğin toplamı yoktur.

> whether a line leads from the end of each bar to the next.
her çubuğun ucundan bir sonrakine bir çizgi gidip gitmediği.

> the colour the totals are drawn in. Left out, it is the first of the chart's colours.
toplamların çizildiği renk. Verilmezse grafiğin renklerinin ilkidir.

> which way the places go: along the chart's foot, with the bars standing on it, or down its side, with the bars along it.
yerlerin hangi yöne gittiği: grafiğin altı boyunca, çubuklar onun üstünde; ya da yanından aşağı, çubuklar grafik boyunca.

> what each bar stands for written at its end, a step with its sign and a total as it is, where it has room. `null` writes none.
her çubuğun neyi gösterdiği, ucuna yazılmış: bir adım işaretiyle, bir toplam olduğu gibi, yeri olduğunda. `null` hiçbirini yazmaz.

> the axis of the places, under the chart, or beside it where the places go down its side. `null` draws nothing of it.
yerlerin ekseni, grafiğin altında, yerler yanından aşağı gidiyorsa yanında. `null` ondan hiçbir şey çizmez.

> the axis of the values, beside the chart, or under it where the places go down its side. `null` draws nothing of it.
değerlerin ekseni, grafiğin yanında, yerler yanından aşağı gidiyorsa altında. `null` ondan hiçbir şey çizmez.

> the lines and the bands drawn in the plot besides the steps: a target, a limit.
adımların yanında çizim alanına çizilen çizgiler ve bantlar: bir hedef, bir sınır.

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

> called with the step or the total that is pressed.
basılan adımla ya da toplamla çağrılır.

> this chart's own geometry.
bu grafiğin kendi geometrisi.

> this chart's own colours, where they are not the theme's: `rising` and `falling` among them.
bu grafiğin kendi renkleri, temanınkiler olmadıkları yerde: `rising` ve `falling` da aralarında.

> the chart's automation key. The chart is tagged as the `PantrixChart` it is, `Chart_<tagKey>`, and its parts and events are that chart's; its one series has the key `steps`.
grafiğin otomasyon anahtarı. Grafik, olduğu `PantrixChart` gibi etiketlenir, `Chart_<tagKey>`, ve parçaları ile olayları o grafiğinkilerdir; tek serisinin anahtarı `steps`'tir.

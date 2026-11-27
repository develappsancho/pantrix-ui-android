# samples/WaterfallChartSamples.kt

> Açılıştan kapanışa
From opening to closing

> Bir çeyreğin nakit akışı: açılış tutarı, gelirler, giderler ve kapanış. Açılış, kendi değeri olan bir toplamdır: sayım ondan başlar. Kapanışın değeri yoktur: adımların vardığı yeri gösterir.
A quarter's cash flow: the opening amount, income, expenses and the closing. The opening is a total with a value of its own: the count starts from it. The closing has no value: it shows what the steps come to.

> Bir çubuğa dokun ya da imleci üstüne getir: tooltip adımı işaretiyle yazar. Çubukların arasındaki ince çizgiler her adımın bir öncekinin bittiği yerden başladığını gösterir.
Touch a bar or move the pointer over it: the tooltip writes the step with its sign. The thin lines between the bars show that each step starts where the one before it ended.

> "Nakit (bin TL)"
"Cash (thousand TL)"

> "Bir çeyreğin nakit akışı, açılıştan kapanışa"
"A quarter's cash flow, from opening to closing"

> "Bir yarıyılın aylık nakit değişimi, çeyrek sonlarında ara toplamla"
"Monthly change in cash over half a year, with a subtotal at the end of each quarter"

> "Bir çeyreğin nakit akışı, değerleriyle"
"A quarter's cash flow, with its values"

> "Bir çeyreğin nakit akışı, yatay çubuklarla"
"A quarter's cash flow, in horizontal bars"

> "Bağlantı çizgileri"
"Connecting lines"

> "Bir çeyreğin nakit akışı, kendi renkleriyle"
"A quarter's cash flow, in its own colours"

> "${point.label}: toplam ${point.text}"
"${point.label}: total ${point.text}"

> "${point.label}: ${point.text}, sonrasında ${strings.decimal(start + point.value)}"
"${point.label}: ${point.text}, then ${strings.decimal(start + point.value)}"

> "Bir çeyreğin nakit akışı"
"A quarter's cash flow"

> "Bir çubuğa bas"
"Press a bar"

> "Hedef"
"Target"

> "Bir çeyreğin nakit akışı ve kapanış hedefi, yatay çubuklarla"
"A quarter's cash flow and the closing target, in horizontal bars"

> "Açılış"
"Opening"

> "Satış"
"Sales"

> "Hizmet"
"Services"

> "Maaş"
"Salaries"

> "Kira"
"Rent"

> "Vergi"
"Tax"

> "Kapanış"
"Closing"

> "Oca"
"Jan"

> "Şub"
"Feb"

> "Mar"
"Mar"

> "1. çeyrek"
"Q1"

> "Nis"
"Apr"

> "May"
"May"

> "Haz"
"Jun"

> "2. çeyrek"
"Q2"

> Ara toplamlar
Subtotals

> Yolun ortasında ara toplamlar: her çeyreğin sonunda, o ana kadar varılan yer. Ara toplam sıfırın üstünde durur ve sayım ondan sonra kaldığı yerden sürer.
Subtotals along the way: at the end of each quarter, what has been reached so far. A subtotal stands on zero, and the count goes on after it from where it was.

> Değerler çubukların ucunda
The values at the ends of the bars

> Her çubuğun neyi gösterdiği ucuna yazılır (`labels`): ekleyen adımın üstüne, götüren adımın altına, işaretiyle; toplamın üstüne, olduğu gibi.
What each bar stands for is written at its end (`labels`): over a step that adds and under a step that takes away, with its sign; over a total, as it is.

> Yeri olmayan etiket atlanır; değer tooltip'te ve ekran okuyucuda durur.
A label that has no room is left out; the value stays in the tooltip and for the screen reader.

> Yatay
Horizontal

> Aynı çeyrek yatay (`horizontal = true`): kalemler grafiğin yanından aşağı dizilir ve her çubuk üstündekinin bittiği yerden başlar. Kalemlerin adları uzun ya da kalemler çok olduğunda yatay şelale daha kolay okunur: dar bir telefon ekranında da.
The same quarter, horizontal (`horizontal = true`): the items are set down the side of the chart, and each bar starts where the one above it ended. Where the items have long names, or are many, a horizontal waterfall is easier to read: on a narrow phone screen too.

> Kendi renklerin
Your own colours

> Adımların iki rengi grafiğin renklerinden gelir (`ChartColors`'ın `rising` ve `falling` alanları), toplamların rengi serinin kendisinden (`color`). Anahtarı çevir: çubukların arasındaki çizgiler kalkar (`connectors`).
The two colours of the steps come from the chart's colours (the `rising` and `falling` fields of `ChartColors`), and the totals' colour from the series itself (`color`). Turn the switch: the lines between the bars go away (`connectors`).

> Renk tek başına anlam taşımamalı: bir adımın yönü çubuğun nereden nereye gittiğinden ve değerinin işaretinden de okunur.
Colour should not carry the meaning alone: which way a step goes is also read from where its bar starts and ends, and from the sign of its value.

> Bir adıma basmak
Pressing a step

> Bir basış adımı ve başladığı seviyeyi alır: noktanın `value`'su adımın eklediği, `from`'u adımın başladığı seviyedir; ikisinin toplamı adımdan sonra varılan yerdir. Toplamın `from`'u yoktur. Bir çubuğa bas: alttaki satır basılanı yazar.
A press is handed the step and the level it starts from: the point's `value` is what the step adds and its `from` the level the step starts from; the two together are what is reached after the step. A total has no `from`. Press a bar: the line below writes what was pressed.

> Uzun yazılış
The long form

> Kısa yazılışın açtığı grafik: tek bir `WaterfallSeries` taşıyan bir `PantrixChart`. Kısa yazılışın `horizontal = true`'su uzun yazılışta `orientation = ChartOrientation.Horizontal`'dır; seri anahtarını ve adını kendisi taşır. Şelaleyi başka şeylerle bir arada isteyen ekran bu yazılışı kullanır: burada kapanış hedefini gösteren bir çizgi.
The chart the short form stands for: a `PantrixChart` with one `WaterfallSeries`. The short form's `horizontal = true` is `orientation = ChartOrientation.Horizontal` in the long form, and the series carries its key and its name itself. A screen that wants the waterfall together with other things writes it this way: here a line for the closing target.

> Bir miktarın adım adım nasıl oluştuğunu gösteren grafik: her çubuk bir öncekinin bittiği yerden başlar; satırın eklediği kadar yukarı, götürdüğü kadar aşağı gider. Bir dönemin nakit akışı, bir bütçenin kalemleri, bir stokun giriş ve çıkışları içindir.
A chart that shows how an amount comes about, step by step: each bar starts where the one before it ended, and goes up by what the row adds and down by what it takes away. It is for a period's cash flow, the items of a budget, what comes into a stock and goes out of it.

> Tek bir `WaterfallSeries` taşıyan bir `PantrixChart`'ın kısa yazılışıdır. Eksenler, tooltip, durum, klavye ve ekran okuyucu "Chart" sayfasında anlatıldığı gibidir.
It is the short way of writing a `PantrixChart` with a single `WaterfallSeries`. The axes, the tooltip, the state, the keyboard and the screen reader are as told on the "Chart" page.

> **Adımlar.** Satırın değeri eklediği miktardır; sıfırın altındaysa götürdüğü. Ekleyen adım grafiğin `rising` renginde, götüren adım `falling` renginde çizilir: temanın `success` ve `danger` renkleri, `colors` başka söylemedikçe.
**Steps.** A row's value is the amount it adds; below zero, what it takes away. A step that adds is drawn in the chart's `rising` colour and one that takes away in its `falling` colour: the theme's `success` and `danger` colours, unless `colors` says otherwise.

> **Toplamlar.** `total`'ın toplam dediği satır sıfırın üstünde durur ve kendinden önceki adımların vardığı yeri gösterir; kendi değeri sorulmaz. Kendi değeri olan bir toplam, sayımın yeniden başladığı yerdir: ilk adımdan önceki açılış tutarı gibi. Toplamlar serinin kendi renginde çizilir (`color`).
**Totals.** A row that `total` says is a total stands on zero and shows what the steps before it come to; its own value is not asked for. A total with a value of its own is where the count starts again: like the opening amount before the first step. Totals are drawn in the series' own colour (`color`).

> **Bağlantı çizgileri.** Her çubuğun ucundan bir sonrakinin başladığı yere ince bir çizgi gider (`connectors`).
**Connecting lines.** A thin line goes from the end of each bar to where the next begins (`connectors`).

> **Sıfır.** Değer ekseni sıfırı içine alır: toplamlar onun üstünde durur.
**Zero.** The value axis takes zero in: the totals stand on it.

> **Tooltip ve ekran okuyucu.** Bir adım eklediğiyle, işaretiyle yazılır ("+310"); bir toplam vardığı yerle. Bir basış, noktanın `value`'sunda adımı, `from`'unda adımın başladığı seviyeyi alır.
**Tooltip and screen reader.** A step is written as what it adds, with its sign ("+310"); a total as what it comes to. A press is handed the step as the point's `value` and the level the step starts from as its `from`.

> **Değer etiketleri.** `labels` her çubuğun neyi gösterdiğini ucuna yazar: yukarı gidenin üstüne, aşağı gidenin altına.
**Value labels.** `labels` writes what each bar stands for at its end: over one that goes up, under one that goes down.

> **Yatay.** `horizontal = true` kalemleri grafiğin yanından aşağı dizer; her çubuk üstündekinin bittiği yerden başlar, ekleyen sağa, götüren sola gider (sağdan sola okunan dilde tersi). Değerler grafiğin altına yazılır.
**Horizontal.** `horizontal = true` sets the items down the side of the chart; each bar starts where the one above it ended, and one that adds goes right, one that takes away left (the other way about in a language read from the right). The values are written under the chart.

> **Otomasyon.** Grafik, olduğu `PantrixChart` gibi etiketlenir: `Chart_<tagKey>`. Tek serisinin anahtarı `steps`'tir.
**Automation.** The chart is tagged as the `PantrixChart` it is: `Chart_<tagKey>`. Its one series has the key `steps`.

# components/chart/common/ChartDataLabels.kt

> The values of a series written in the chart, each at its mark: over a point of a line, at the end of a bar, and inside a bar of a stack, in the one of black and white that reads better on the bar's colour.
Bir serinin grafiğe yazılan değerleri, her biri işaretinin yanında: bir çizginin noktasının üstünde, bir çubuğun ucunda ve bir yığının çubuğunun içinde; orada siyahla beyazdan, çubuğun renginde daha iyi okunanıyla.

> A value has its label where the label has room. Placed by itself, one that would stand on another, or reach out of the chart, is written under its point instead, or inside the end of its bar; where it has no room there either it is left out, as is one that a bar is too small to hold. Placed where its `position` says, it has no other place. The tooltip and the screen reader still have the value. A chart of more than two hundred places writes none. Which of two labels that would stand on each other is the one written is its `priority`'s to say.
Bir değerin etiketi, etiketin yeri olan yerde yazılır. Kendi yerini bulan bir etiket, başka birinin üstüne gelecekse ya da grafikten taşacaksa noktasının altına ya da çubuğunun ucunun içine yazılır; orada da yeri yoksa atlanır, bir çubuğun tutamayacağı kadar büyük olan da. `position`'ın söylediği yere yazılanın başka yeri yoktur. Değer tooltip'te ve ekran okuyucuda yine durur. İki yüzden çok yeri olan grafik hiçbirini yazmaz. Üst üste gelecek iki etiketten hangisinin yazılacağını `priority` söyler.

> A line the chart draws to read the values by, through a label, is covered where the label is: the label is written on a plate, of the tooltip's colour past a bar and of the bar's colour inside it.
Grafiğin değerleri okumak için çizdiği bir çizgi bir etiketin içinden geçiyorsa etiketin olduğu yerde örtülür: etiket bir zeminin üstüne yazılır, çubuğun dışında tooltip renginde, içinde çubuğun renginde.

> Its `position`, its `total` and its `priority` are of a chart with axes: a pie and a heatmap write their labels where they do.
`position`, `total` ve `priority` eksenli bir grafiğindir: pasta ve ısı haritası etiketlerini kendi yerlerine yazar.

> Two are the same where they write a value the same way, at the same place.
Bir değeri aynı biçimde, aynı yere yazan iki etiket aynıdır.

> How a value is written. Left out, it is written as the axis the series is read by writes its values, and where that says nothing in the theme's language, short from ten thousand on. In a stack that stands as shares, it is given a value's share, and left out the share is written as a share of a hundred.
Bir değerin nasıl yazılacağı. Verilmezse serinin okunduğu eksenin değerlerini yazdığı gibi, o da bir şey söylemiyorsa temanın dilinde, on binden sonra kısa yazılır. Paylar olarak duran bir yığında bir değerin payı verilir; verilmezse pay yüzde olarak yazılır.

> Where on its bar a value is written. A point of a line has its label over it, or under it where it has no room over it, whatever this says.
Bir değerin çubuğunda nereye yazılacağı. Bir çizginin noktasının etiketi, bu ne derse desin, noktanın üstüne, orada yeri yoksa altına yazılır.

> Whether what a stack of the series comes to at each place is written past its end: over the stack where it comes to nought or more, and under it where it comes to less. It is written as `format` says, but in a stack that stands as shares in the theme's language, for it is no share. One series of the stack asking for it is enough.
Serinin bir yığınının her yerdeki toplamının, yığının ucunun ötesine yazılıp yazılmadığı: toplam sıfır ya da üstündeyse yığının üstüne, altındaysa altına. `format`'ın söylediği gibi yazılır; ama paylar olarak duran bir yığında temanın dilinde, çünkü o bir pay değildir. Yığının bir serisinin istemesi yeter.

> Which of the series' values has its label first where two would stand on each other: the one that comes first in the chart, unless it says the largest or the latest. What a stack comes to is written before the values of any series.
Üst üste gelecek iki etiketten serinin hangi değerininkinin önce yazılacağı: en büyüğü ya da en sonuncuyu söylemiyorsa grafikte önce gelenin. Bir yığının toplamı her serinin değerlerinden önce yazılır.

> Where on its bar a value's label is written. Along a bar, the end is where its value is, and the start where the bar stands: on nought, on the bar of its stack before it, at the lower value of a range.
Bir değerin etiketinin çubuğunda nereye yazıldığı. Bir çubuk boyunca uç değerinin olduğu yer, baş da çubuğun durduğu yerdir: sıfır, yığınındaki bir önceki çubuk, bir aralığın alt değeri.

> Where it has room: past the end of a bar that stands by itself, or inside that end where it has none there; in the middle of a bar of a stack.
Yeri olan yerde: tek başına duran çubuğun ucunun ötesinde, orada yeri yoksa o ucun içinde; bir yığının çubuğunda ortasında.

> Past the end of the bar. In a stack, where the bar of the next value stands, it is written inside the end of its own bar instead.
Çubuğun ucunun ötesinde. Bir yığında, bir sonraki değerin çubuğunun durduğu yerde, onun yerine kendi çubuğunun ucunun içine yazılır.

> Inside the bar, at its end.
Çubuğun içinde, ucunda.

> In the middle of the bar.
Çubuğun ortasında.

> Inside the bar, at its start.
Çubuğun içinde, başında.

> Which values of a series have their labels first where a chart has no room for all of them: what is written first keeps its place, and what would stand on it goes elsewhere or is left out.
Grafikte hepsine yer yoksa bir serinin hangi değerlerinin etiketlerinin önce yazılacağı: önce yazılan yerini korur, onun üstüne gelecek olan başka yere geçer ya da atlanır.

> The series of a chart that ask for the largest are written together, whichever of them a value is of, then those that ask for the latest, and after them the series that ask for neither, one after another as they are given.
Bir grafiğin en büyüğü isteyen serileri, değer hangisinin olursa olsun, birlikte yazılır; ardından en sonuncuyu isteyenler, onlardan sonra da hiçbirini istemeyen seriler, verildikleri sırayla.

> The values as they come: series by series, and in each from its first place to its last.
Değerler geldikleri sırayla: seri seri, her seride ilk yerinden son yerine.

> The value furthest from nought first: what a chart is read for where its peaks matter. Of two series that are read by different axes, the one that goes further along its own axis.
Önce sıfırdan en uzak değer: zirvelerin önemli olduğu yerde bir grafik bunun için okunur. Farklı eksenlerle okunan iki seriden, kendi ekseninde daha ileri giden.

> The value at the last place first: what a chart is read for where the present matters.
Önce son yerin değeri: bugünün önemli olduğu yerde bir grafik bunun için okunur.

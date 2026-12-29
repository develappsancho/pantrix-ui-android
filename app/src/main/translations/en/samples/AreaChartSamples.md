# samples/AreaChartSamples.kt

> Tek bir miktar
A single amount

> Tek bir miktar, aylar boyunca: çizgi yumuşak geçiyor ve altı, rengi sıfıra doğru solarak doluyor. Değer ekseni kendiliğinden sıfırdan başlar; değerlerinin ardına birimleri yazılıyor (`format`).
A single amount over the months: the line goes through smoothly and the room under it is filled, its colour fading towards zero. The value axis starts at zero by itself; its values are written with their unit (`format`).

> Tek serili grafiğin lejantı yoktur: çizginin ne olduğu grafiğin çevresindeki yazıya aittir.
A chart of one series has no legend: what the line is belongs to the words around the chart.

> "Kullanılan alan"
"Space used"

> "${strings.decimal(it)} GB"
"${strings.decimal(it)} GB"

> "Aylara göre kullanılan depolama alanı"
"Storage space used by month"

> "Düz dolgu"
"Solid fill"

> "Yedekler"
"Backups"

> "Aylara göre kullanılan alan ve yedekler"
"Space used and backups by month"

> "Kâr"
"Profit"

> "Aylara göre kâr ve zarar"
"Profit and loss by month"

> "Stok"
"Stock"

> "Haftalara göre depodaki stok"
"Stock in the warehouse by week"

> "Paylar olarak"
"As shares"

> "Arama"
"Search"

> "Doğrudan"
"Direct"

> "Sosyal"
"Social"

> "Aylara göre üç kaynaktan gelen ziyaret, üst üste"
"Visits from three sources by month, stacked"

> "Oca"
"Jan"

> "Şub"
"Feb"

> "Mar"
"Mar"

> "Nis"
"Apr"

> "May"
"May"

> "Haz"
"Jun"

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

> "1. hafta"
"Week 1"

> "2. hafta"
"Week 2"

> "3. hafta"
"Week 3"

> "4. hafta"
"Week 4"

> "5. hafta"
"Week 5"

> "6. hafta"
"Week 6"

> "7. hafta"
"Week 7"

> "8. hafta"
"Week 8"

> İki miktar, iki dolgu
Two amounts, two fills

> İki miktar, büyüğü önce verilerek. `Gradient` ile her alan çizgisinden sıfıra doğru solar ve alttaki alan üsttekinin içinden görünür; `Solid` ile dolgu düz bir tondur. Anahtarı çevir, ikisini karşılaştır.
Two amounts, the larger given first. With `Gradient` each area fades from its line towards zero, and the area underneath shows through the one above; with `Solid` the fill is an even tint. Turn the switch and compare the two.

> Sıfırın altına inen değerler
Values that go below zero

> Sıfırın iki yanında değerler: bir ayın kârı ya da zararı. Alan her zaman sıfıra doğru dolar: kârda aşağı, zararda yukarı. Sıfırda bir çizgi çizilir ve solan dolgu sıfırın iki yanında da en uzak noktada en güçlüdür.
Values on both sides of zero: a month's profit or loss. An area always fills towards zero: downwards in profit, upwards in loss. A line is drawn at zero, and the fading fill is strongest at the farthest point on either side of zero.

> Basamaklı bir alan
A stepped area

> Değişene kadar yerinde duran bir değer: bir deponun stoku. `StepAfter` her değeri bir sonrakine kadar düz taşır ve dolgu basamakların altını doldurur.
A value that holds until it changes: a warehouse's stock. `StepAfter` carries each value level until the next, and the fill fills the room under the steps.

> Yığılı alanlar
Stacked areas

> Bir bütünün parçaları: üç kaynaktan gelen ziyaret, üst üste (`stacking`). Her alan altındakinin çizgisinden başlar ve en üstteki çizgi toplam ziyarettir. Dolgu düz bir ton: yığında hangi alanın nerede bittiği böyle okunur. Tooltip kaynakların ardından ayın toplamını yazar.
The parts of a whole: visits from three sources, stacked (`stacking`). Each area starts at the line of the one under it, and the topmost line is all the visits. The fill is a flat tint: so it reads where each area of the stack ends. The tooltip writes the month's total after the sources.

> Anahtarı çevir: her ay yüzde yüz sayılır (`stacking = ChartStacking.Percent`). Alanlar artık kaynakların payıdır, eksen yüzde yazar; tooltip her değerin yanına payını ekler.
Turn the switch: each month counts as a hundred percent (`stacking = ChartStacking.Percent`). The areas are now the sources' shares and the axis writes percentages; the tooltip adds each value's share beside it.

> Lejanttaki bir ada bas: kaynak çıkar ve üstündekiler onun yerine iner.
Press a name in the legend: the source goes, and the ones over it come down into its place.

> Bir kez verilen satırlardan bir alan grafiği: satırlardan okunan her değer için bir çizgi ve çizgiyle sıfırın arasını dolduran bir alan. Yüksekliğiyle okunan miktarlar içindir: bir gelir, bir trafik, bir stok.
An area chart of rows that are given once: a line for each value read from the rows, and an area that fills the room between the line and zero. It is for amounts read by their height: a revenue, a traffic, a stock.

> Serilerinin hepsi dolgulu çizgi olan ve hepsi aynı satırlardan okunan bir `PantrixChart`'ın kısa yazılışıdır. Eksenler, lejant, tooltip, durum, klavye ve ekran okuyucu "Chart" sayfasında anlatıldığı gibidir.
It is the short way of writing a `PantrixChart` whose series are all filled lines and all read from the same rows. The axes, the legend, the tooltip, the state, the keyboard and the screen reader are as told on the "Chart" page.

> **Dolgu.** `fill` çizginin altını neyin doldurduğunu söyler: `Gradient` serinin renginin çizgiden sıfıra doğru solmasıdır, `Solid` rengin düz bir tonu.
**Fill.** `fill` says what the room under the line is filled with: `Gradient` is the series' colour fading from the line towards zero, `Solid` an even tint of the colour.

> **Sıfır.** Alan grafiğinin değer ekseni sıfırdan başlar: bir alanın yüksekliği miktar olarak okunur ve sıfırın üstünden kesilen bir alan olduğundan azını gösterir. Eksen `startFromZero = false` ile başka türlü söyleyebilir. Sıfırın altına inen değerlerde alan sıfır çizgisinden aşağı dolar.
**Zero.** An area chart's value axis starts at zero: an area's height is read as an amount, and an area cut off above zero shows less than there is. The axis can say otherwise with `startFromZero = false`. Where values go below zero the area fills downwards from the zero line.

> **Üst üste alanlar.** Her alan bir öncekinin üstüne ve hepsi sıfırdan çizilir: sonraki seri, daha büyük olduğu yerde öncekini örter. Solan dolgu alttakini gösterir; büyük seriyi önce ver.
**Areas over one another.** Each area is drawn over the one before it, and all from zero: a later series covers an earlier one where it is larger. The fading fill shows the one underneath; give the larger series first.

> **Yığılı alanlar.** `stacking` verilince her alan bir öncekinin üstünde durur ve en üstteki çizgi toplamdır: bir bütünün parçaları böyle gösterilir. Tooltip her serinin kendi değerini, ardından da toplamı yazar. `stacking = ChartStacking.Percent` ile her yerin toplamı yüzde yüz sayılır ve alanlar payları gösterir.
**Stacked areas.** Given a `stacking`, each area stands on the one before it and the topmost line is the total: this is how the parts of a whole are shown. The tooltip writes each series' own value, and the total after them. With `stacking = ChartStacking.Percent` the total of each place counts as a hundred percent and the areas show the shares.

> **Çizgi.** `curve`, `missing` ve bir serinin `dash`'i ile `marker`'ı çizgi grafiğindeki gibidir.
**Line.** `curve`, `missing`, and a series' `dash` and `marker` are as in the line chart.

> **Otomasyon.** Grafik, olduğu `PantrixChart` gibi etiketlenir: `Chart_<tagKey>`.
**Automation.** The chart is tagged as the `PantrixChart` it is: `Chart_<tagKey>`.

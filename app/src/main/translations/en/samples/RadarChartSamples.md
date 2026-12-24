# samples/RadarChartSamples.kt

> İki ağ
Two webs

> İki kişinin altı becerideki puanı, on üzerinden. İki ağın biçimi kimin nerede güçlü olduğunu gösterir.
Two people's scores in six skills, out of ten. The shapes of the two webs show who is strong where.

> Bir kolun yakınına dokun: tooltip iki kişinin o becerideki puanını yazar. Lejanttaki bir kayda basmak o kişiyi grafikten çıkarır.
Touch near a spoke: the tooltip writes the two people's scores in that skill. A press on an entry of the legend takes that person out of the chart.

> "Ada"
"Ada"

> "Lin"
"Lin"

> "Ada ve Lin'in becerileri"
"The skills of Ada and Lin"

> "Şimdi"
"Now"

> "Hedef"
"Target"

> "Ada'nın becerileri, hedefle birlikte"
"Ada's skills, with the target"

> "Ada'nın becerileri"
"Ada's skills"

> "beceriler"
"skills"

> "Tasarım"
"Design"

> "Kod"
"Code"

> "Test"
"Testing"

> "Yazı"
"Writing"

> "Sunum"
"Presenting"

> "Planlama"
"Planning"

> Hedefe karşı
Against a target

> Ölçülen ile hedef: ölçülen dolu bir ağ, hedef kesikli bir çizgi (`filled = false`, `dash`), işaretsiz. Halkalar burada yuvarlak (`RadialGrid.Circle`).
What was measured and the target: the measured is a filled web, the target a dashed line (`filled = false`, `dash`) with no marks. The rings are round here (`RadialGrid.Circle`).

> Serileri ayrı göstermek
Telling the series apart

> `ChartTooltip(shared = false)` ile tooltip kolun bütün serilerini değil, dokunulan yere en yakın olanı yazar. Klavyede yukarı ve aşağı oklar aynı koldaki serilerden birinden ötekine geçer.
With `ChartTooltip(shared = false)` the tooltip writes not all the series of the spoke but the one nearest the place touched. On the keyboard the up and down arrows go from one series to the next on the same spoke.

> Dolgunun koyuluğu
How dark the fill is

> Ada'nın ağı daha koyu doldurulmuş (`fillAlpha = 0.5f`), Lin'inki daha açık (`0.08f`): biri öne çıkar, öteki arkada kalır. Lin'in çizgisi yine Ada'nın dolgusunun üstünde.
Ada's web is filled darker (`fillAlpha = 0.5f`), Lin's lighter (`0.08f`): one stands out, the other stays behind. Lin's line is still over Ada's fill.

> Bir değere basmak
Pressing a value

> `onSelect`, basılan değeri verir: bir kola bas ya da klavyeyle bir kola gidip Enter'a bas, kartın altındaki satır basılanı yazar.
`onSelect` gives the value that is pressed: press a spoke, or go to one with the keyboard and press Enter, and the line under the card writes what was pressed.

> Dışa aktarma
Export

> `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet" onu Android'in yeni belge penceresiyle kaydettirir.
`export = ChartExport(...)` puts an export button over the chart: press it and choose the kind (PNG, SVG or PDF). The chart makes the file and hands it to `onExport`; below, its name and size show, and a PNG's picture, and "Save the file" has it saved through Android's window for a new document.

> Dosyada halkalar, adlar ve iki ağ durur; lejant altlarındadır.
The file has the rings, the names and the two webs; the legend is under them.

> Bir şeyin birkaç ölçüsü, bir ortanın çevresindeki kollara dizilir ve bir ağ olarak birleştirilir: biçimi bir bakışta okunur, iki şey biçimleriyle ayrılır. İki kişinin becerileri, bir ürün ile rakibi, bu yıl ile geçen yıl.
Several measures of one thing are set out on spokes about a middle and joined into a web: its shape is read at a glance, and two things are told apart by theirs. The skills of two people, a product and its rival, this year and the last.

> Grafiğe serileri verilir; her `RadarSeries` kendi satırlarını taşır: satırın durduğu kol (`x`) ve oradaki değeri (`y`). Kollar, serilerin adlandırdığı sırayla, saat on ikiden başlayıp saat yönünde dizilir. Bütün kollar tek bir değer ekseniyle okunur: ortadan dışarı, sıfırdan değerlerin üstündeki yuvarlak bir sayıya.
The chart is given its series; each `RadarSeries` carries its own rows: the spoke a row stands on (`x`) and its value there (`y`). The spokes are set out in the order the series name them, clockwise from twelve o'clock. All the spokes are read by one axis of values: out from the middle, from nought to a round number over the values.

> **Ağ.** Her seri bir ağdır: çizgisi, renginin bir payıyla dolgusu (`filled`; payı `fillAlpha`, verilmezse beşte bir) ve her değerinde bir işaret (`marker`). Çizgi kesikli ya da noktalı olabilir (`dash`): bir hedefi ölçülenden ayırmak için. Bütün dolgular bütün çizgilerin altında durur.
**Web.** Each series is a web: its line, its fill with a share of its colour (`filled`; the share is `fillAlpha`, a fifth where left out) and a mark at each of its values (`marker`). The line can be dashed or dotted (`dash`): to tell a target from what was measured. Every fill lies under every line.

> **Halkalar.** `grid`, değer halkalarının koldan kola düz mü (ağ gibi) yoksa yuvarlak mı çizileceğini söyler.
**Rings.** `grid` says whether the rings of the values are drawn straight from spoke to spoke (as a web) or round.

> **Eksenler.** `xAxis` kollardır: adları yazılsın mı (`labels`), nasıl yazılsın (`label`), kollar çizilsin mi (`line`). `yAxis` değer eksenidir: uçları, işaretlenen değer sayısı, yazımı, değerler yazılsın mı (`labels`) ve halkalar çizilsin mi (`grid`). Değer ekseni, başka söylenmedikçe sıfırdan başlar.
**Axes.** `xAxis` is the spokes: whether their names are written (`labels`), how they are written (`label`), whether the spokes are drawn (`line`). `yAxis` is the axis of values: its ends, how many values it marks, how they are written, whether the values are written (`labels`) and whether the rings are drawn (`grid`). The axis of values starts at nought unless it is told otherwise.

> **Gösterilen kol.** Dokunulan kol ya da bir fareyle en yakınına gelinen kol gösterilir: kol belirginleşir, üstündeki değerler büyür ve tooltip serilerin oradaki değerlerini yazar. `ChartTooltip(shared = false)` ile tooltip yalnızca dokunulan yere en yakın serinin değerini yazar.
**The spoke pointed at.** The spoke that is touched, or the one a mouse comes nearest, is pointed at: the spoke stands out, the values on it grow, and the tooltip writes the values the series have there. With `ChartTooltip(shared = false)` the tooltip writes only the value of the series nearest the place touched.

> **Klavye.** Takılı bir klavyede grafik Tab için tek duraktır: oklar koldan kola grafiğin çevresinde döner, sondan sonra başa gelir; Home ve End ilk ve son kola gider, Escape bırakır, Enter ve boşluk gösterilen değere basar.
**Keyboard.** On a keyboard plugged in the chart is one stop for Tab: the arrows go from spoke to spoke round the chart, and after the last back to the first; Home and End go to the first and the last spoke, Escape lets go, Enter and Space press the value that is pointed at.

> **Ekran okuyucu.** Grafik `description`'ını, ardından her kolu serilerin oradaki değerleriyle söyler.
**Screen reader.** The chart says its `description`, then each spoke with the values the series have there.

> **Yön.** Grafik sağdan sola okunan dilde de aynı yöne döner.
**Direction.** The chart turns the same way in a language read from right to left too.

> **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
**Export.** `export` puts a button over the chart: the chart is made, as it is on the screen and without the part that is pointed at or its tooltip, into a PNG, an SVG or a PDF file and handed to the app.

> **Otomasyon.** `RadarChart_<tagKey>`; çizim alanı `.Plot`, kollar `.Point_<sıra>`, lejant kayıtları `.Legend_<seri>`, tooltip `.Tooltip`.
**Automation.** `RadarChart_<tagKey>`; the plot is `.Plot`, the spokes `.Point_<number>`, the legend's entries `.Legend_<series>`, the tooltip `.Tooltip`.

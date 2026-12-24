# samples/HeatmapSamples.kt

> Haftanın saatleri
A week by the hour

> Bir mağazanın bir haftalık ziyaretçisi, günlere ve günün dilimlerine göre. Koyu hücre kalabalık saattir.
A shop's visitors over a week, by the day and by the part of the day. A dark cell is a busy hour.

> Bir hücreye dokun ya da imleci üstüne getir: tooltip o günün o saatindeki ziyaretçiyi yazar.
Touch a cell or move the pointer over it: the tooltip writes the visitors of that hour of that day.

> "Güne ve saate göre ziyaret"
"Visits by day and hour"

> "Öğrencilerin derslere göre puanları"
"Students' scores by subject"

> "haftanin-saatleri"
"hours-of-the-week"

> "Aşım"
"Breach"

> "İzle"
"Watch"

> "Hedefte"
"On target"

> "Aylık kohortların haftalar sonra geri dönen payı"
"The share of each month's cohort that came back weeks later"

> "Oca"
"Jan"

> "Şub"
"Feb"

> "Mar"
"Mar"

> "Nis"
"Apr"

> "H$week"
"W$week"

> "Kişi"
"People"

> "Pzt"
"Mon"

> "Sal"
"Tue"

> "Çar"
"Wed"

> "Per"
"Thu"

> "Cum"
"Fri"

> "Cmt"
"Sat"

> "Paz"
"Sun"

> "Matematik"
"Maths"

> "Fizik"
"Physics"

> "Kimya"
"Chemistry"

> "Tarih"
"History"

> "Dil"
"Language"

> "Ada"
"Ada"

> "Lin"
"Lin"

> "Can"
"Can"

> "Ece"
"Ece"

> Beş ton, değerler yazılı
Five shades, with the values written

> Sınav puanları, yüz üzerinden. Ölçeğin beş tonu var (`steps`): her yirmi puan bir ton. Değerler hücrelere yazılı (`labels`) ve ölçek grafiğin yanında duruyor. Sınava girmeyenin hücresi boş.
Exam scores, out of a hundred. The scale has five shades (`steps`): each twenty points are a shade. The values are written in the cells (`labels`), and the scale stands beside the chart. The cell of one who sat no exam is blank.

> İki renkli ölçek
A scale of two colours

> İki renkli bir ölçek, sıcaklık gibi: en az ziyaret `low` renginde (uyarı renginin kabı), en çoğu `color` renginde (tehlike rengi); aradaki tonlar iki rengin Oklab'da karışımı. Renkler temadan alındığı için ölçek açık temada da koyu temada da okunur.
A scale of two colours, like a temperature: the fewest visits in the `low` colour (the warning colour's container), the most in `color` (the danger colour); the shades between are the two colours mixed in Oklab. The colours come from the theme, so the scale reads in a light theme and a dark one.

> Bir hücreye basmak
Pressing a cell

> `onSelect`, basılan hücreyi verir: bir hücreye bas ya da klavyeyle bir hücreye gidip Enter'a bas, kartın altındaki satır basılanı yazar. Ölçeğin kendi rengi var (`ChartColorScale.color`) ve ölçek çubuğu yok (`legend = null`).
`onSelect` gives the cell that is pressed: press a cell, or go to one with the keyboard and press Enter, and the line under the card writes what was pressed. The scale has a colour of its own (`ChartColorScale.color`), and there is no scale bar (`legend = null`).

> Dışa aktarma
Export

> `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet" onu Android'in yeni belge penceresiyle kaydettirir.
`export = ChartExport(...)` puts an export button over the chart: press it and choose the kind (PNG, SVG or PDF). The chart makes the file and hands it to `onExport`; below, its name and size show, and a PNG's picture, and "Save the file" has it saved through Android's window for a new document.

> Dosyada hücreler ve kenarlardaki adlar durur; renk ölçeği, ekranda nerede durursa dursun, dosyada hücrelerin altındadır.
The file has the cells and the names at their sides; the scale of colours stands under the cells in the file, wherever it stands on the screen.

> Eşik bantları ve gölgesiz sütun
Threshold bands and a plain column

> Bir elde tutma ızgarası: her satır bir aylık kohort, ilk sütun kohortun büyüklüğü, sonrakiler haftalar sonra geri dönenlerin payı. `ChartColorScale(bands)` payları üç banda böler, her bandın kendi rengi ve adı var: hedefte, izle, aşım; açıklama bantları adlarıyla yazar. `plainColumns` büyüklük sütununu gölgelemez: hücreleri grafiğin zemininde durur, sayıları yazılır ve ölçeğin en küçüğüne ve en büyüğüne katılmaz.
A retention grid: each row a month's cohort, the first column how large it was, the rest the share that came back weeks later. `ChartColorScale(bands)` cuts the shares into three bands, each with a colour and a name of its own: on target, watch, breach; the legend writes the bands by their names. `plainColumns` leaves the size column unshaded: its cells stand on the chart's ground, their figures written, and they are left out of the scale's least and most.

> Hücrelerden bir ızgara: her hücre, değerinin ne kadar olduğunu söyleyen bir tonda. İki adı ve bir sayısı olan şeye yakışır: haftanın günlerinin saatleri, birkaç yılın ayları, bir listenin ötekiyle karşılaştırılması. Neyin çok, neyin az olduğu bir bakışta görülür; aynı sayıların tablosunu ise okumak gerekir.
A grid of cells: each cell in a shade that says how much its value is. It suits what has two names and a number: the hours of the days of a week, the months of several years, one list set against another. What is much and what is little is seen at a glance; a table of the same numbers has to be read.

> Grafiğe verisi ve bir veriyi okumanın üç yolu verilir: durduğu kolon (`x`), satırı (`y`) ve değeri (`value`). Kolonlar ve satırlar verinin adlandırdıklarıdır, ilk adlandırıldıkları sırayla. Değeri olmayan veri hücre doldurmaz; hiçbir verinin doldurmadığı hücre soluk çizilir.
The chart is given its data and three ways to read a datum: the column it stands in (`x`), its row (`y`) and its value (`value`). The columns and the rows are those the data name, in the order they are first named. A datum with no value fills no cell; a cell that no datum fills is drawn faint.

> **Ölçek.** `ChartColorScale` bir değerin tona nasıl çevrileceğini söyler: iki ucu (`min`, `max`; verilmezse değerlerin en küçüğü ve en büyüğü), kaç tonu olduğu (`steps`; sıfırsa her değerin kendi tonu) ve rengi (`color`). Tek renkte ton, rengin grafiğin durduğu zeminin üstündeki payıdır: açık temada da koyu temada da okunur. `low` verilirse ölçek en küçüğün rengi `low`'dan `color`'a gider; aradaki tonlar iki rengin Oklab'da karışımıdır, her adım bir öncekiyle aynı ölçüde değişir.
**Scale.** `ChartColorScale` says how a value becomes a shade: its two ends (`min`, `max`; left out, the least and the most of the values), how many shades it has (`steps`; at nought each value has its own) and its colour (`color`). With one colour, a shade is a share of the colour on what the chart stands on: it reads in a light theme and a dark one. Given `low`, the scale goes from the least's colour `low` to `color`; the shades between are the two colours mixed in Oklab, each step changing as much as the one before.

> **Bantlar.** `ChartColorScale(bands)` ölçeği adı ve rengi olan bantlara böler (`ChartColorBand`): bir değer, eriştiği son bandın rengini alır; açıklama her bandın adını renginin yanına yazar.
**Bands.** `ChartColorScale(bands)` cuts the scale into bands with a name and a colour (`ChartColorBand`): a value takes the colour of the last band it reaches; the legend writes each band's name beside its colour.

> **Gölgesiz sütun.** `plainColumns`'taki sütunların hücreleri gölgelenmez: zeminde durur, değeri yazılır ve ölçeğe katılmaz; bir elde tutma ızgarasında kohortun büyüklüğü gibi.
**A plain column.** The cells of the columns in `plainColumns` are not shaded: they stand on the ground, their values written, and are no part of the scale, as a cohort's size in a retention grid.

> **Hücredeki değer.** `labels` ile her hücreye değeri yazılır, tonunun üstünde daha iyi okunan siyah ya da beyazla; sığmadığı hücrede yazılmaz.
**The value in a cell.** With `labels` each cell has its value written in it, in the one of black and white that reads better on its shade; it is not written in a cell it has no room in.

> **Ölçek çubuğu.** `legend`, ton ölçeğinin nerede duracağını söyler: uçlarında en küçük ve en büyük değer yazar.
**Scale bar.** `legend` says where the scale of shades stands: the least and the most of the values are written at its ends.

> **Adlar.** `xAxis` kolonların, `yAxis` satırların adlarıdır: yazılsın mı (`labels`), nasıl yazılsın (`label`). Sığmayan ad bir kuralla atlanır.
**Names.** `xAxis` is the names of the columns and `yAxis` of the rows: whether they are written (`labels`) and how (`label`). A name that has no room is left out by a rule.

> **Gösterilen hücre.** Dokunulan ya da imlecin altındaki hücre çerçevelenir ve tooltip kolonunu, satırını ve değerini yazar.
**The cell pointed at.** The cell that is touched, or the one under the pointer, is ringed, and the tooltip writes its column, its row and its value.

> **Klavye.** Grafik, Tab için tek duraktır: oklar hücreden hücreye gider, boş hücreleri atlar; Home ve End ilk ve son hücreye gider, Escape bırakır, Enter ve boşluk gösterilen hücreye basar.
**Keyboard.** The chart is one stop for Tab: the arrows go from cell to cell, past the blank cells; Home and End go to the first and the last cell, Escape lets go, Enter and Space press the cell that is pointed at.

> **Durum ve basmak.** Gösterilen hücre `ChartState`'te, `x`'i verinin listedeki yeri olan bir seçim olarak durur. `onSelect` basılan hücreyi verir: `label` kolonu, `name` satırı, `value` değeri.
**State and pressing.** The cell that is pointed at is kept in `ChartState`, as a selection whose `x` is the datum's place in the list. `onSelect` gives the cell that is pressed: `label` is its column, `name` its row, `value` its value.

> **Ekran okuyucu.** Grafik `description`'ını, ardından satır satır her hücreyi kolonu, satırı ve değeriyle söyler. İki yüzden çok hücresi olan grafik yalnızca açıklamasıyla anlatılır.
**Screen reader.** The chart says its `description`, then each cell, row after row, with its column, its row and its value. A chart of more than two hundred cells is told by its description alone.

> **Yön.** Sağdan sola okunan dilde kolonlar sağdan başlar, satır adları sağa yazılır.
**Direction.** In a language read from right to left the columns start from the right, and the rows' names are written at the right.

> **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
**Export.** `export` puts a button over the chart: the chart is made, as it is on the screen and without the part that is pointed at or its tooltip, into a PNG, an SVG or a PDF file and handed to the app.

> **Otomasyon.** `Heatmap_<tagKey>`; hücreler `.Plot`, bir hücre `.Cell_<sıra>`, ölçek `.Legend`, tooltip `.Tooltip`.
**Automation.** `Heatmap_<tagKey>`; the cells are `.Plot`, a cell `.Cell_<number>`, the scale `.Legend`, the tooltip `.Tooltip`.

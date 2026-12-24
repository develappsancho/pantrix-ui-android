# components/chart/pie/PieChart.kt

> The parts of a whole as the slices of a pie, or of a ring with a total in its middle, with a legend that takes slices out and brings them back, a tooltip for the slice pointed at, and every slice reachable by keys and by a screen reader.
Bir bütünün parçaları bir pastanın ya da ortasında toplamı yazan bir halkanın dilimleri olarak: dilimleri çıkarıp geri getiren bir lejant, gösterilen dilim için bir tooltip; her dilime tuşlarla ve ekran okuyucuyla ulaşılır.

> donut chart, doughnut, ring chart, share, proportion, slices
pasta grafik, halka grafik, simit grafik, pay, oran, dilimler

> A pie chart: the parts of a whole as the slices of a disc, each as much of the turn as its value is of their sum. With a `hole` in its middle it is a ring, a donut, which has room in the hole for a total or a title.
Bir pasta grafiği: bir bütünün parçaları, bir dairenin dilimleri olarak; her biri, değerinin toplamdaki payı kadar dönüş tutar. Ortasında bir `hole` olunca bir halkadır: oyuğunda bir toplam ya da bir başlık için yer vardır.

> The pie is given its `slices`, each with a key, a name and a value. They lie in the order they are given, or the order `sort` says, clockwise from `startAngle`, and take a whole turn or the `sweepAngle` it is given: half of one for a half pie. Each is in the theme's chart colour for its place unless it names its own. A slice whose value is no number, or is not over nought, has no part of the pie, and keeps its place in the legend. Where the pie is given `others`, its smallest slices are gathered into one, last.
Pastaya `slices` verilir; her birinin bir anahtarı, bir adı ve bir değeri vardır. Verildikleri sırayla ya da `sort`'un söylediği sırayla, `startAngle`'dan başlayıp saat yönünde dizilirler ve bütün bir dönüşü ya da verilen `sweepAngle`'ı tutarlar: yarım bir pasta için dönüşün yarısını. Her biri, kendi rengini söylemedikçe, temanın yerine düşen grafik rengiyle çizilir. Değeri sayı olmayan ya da sıfırı aşmayan dilimin pastada payı yoktur, lejanttaki yeri durur. Pastaya `others` verilince en küçük dilimleri sonda tek bir dilimde toplanır.

> Around the pie stand the parts a chart with axes has, each given by what describes it and taken away by `null`: the `legend`, which lists the slices and takes one out of the pie when its entry is pressed, and the `tooltip`, which shows the value of the slice that is pointed at and its share of the whole.
Pastanın çevresinde eksenli bir grafiğin parçaları durur; her biri kendisini tarif eden değerle verilir, `null` ile kaldırılır: dilimleri sayan ve kaydına basılınca dilimi pastadan çıkaran `legend`, ve gösterilen dilimin değerini ve bütündeki payını gösteren `tooltip`.

> **Pointing at a slice.** A pointer over a slice points at it; a finger does by a tap, and a tap on the slice it points at lets go of it. With the keyboard the pie is one stop for Tab: the arrows go from slice to slice round the pie, and past the last to the first again, Home and End to the first and the last, and Escape lets go. The slice stands out past the pie's rim, the tooltip is shown for it, and it is told to `state`. A press, Enter or Space on it calls `onSelect`.
**Bir dilimi göstermek.** Bir dilimin üstündeki imleç onu gösterir; parmak bir dokunuşla gösterir, gösterdiği dilime bir dokunuş da onu bırakır. Klavyeyle pasta Tab için tek bir duraktır: oklar pastanın çevresinde dilimden dilime gider ve sonuncudan sonra yine ilkine; Home ve End ilkine ve sonuncusuna, Escape bırakır. Dilim pastanın kenarından dışarı taşar, tooltip onun için gösterilir ve `state`'e söylenir. Üstünde bir basış, Enter ya da Space `onSelect`'i çağırır.

> **To a screen reader** the pie is its `description`, then each slice with its value and its share, in the slices' order; the legend's entries are switches. What the keys go to is said as they go to it.
**Ekran okuyucu için** pasta `description`'ıdır, sonra değeri ve payıyla her dilim, dilimlerin sırasıyla. Lejantın kayıtları birer anahtardır. Tuşların gittiği yer, gidildikçe söylenir.

> **Its size.** The chart is as wide as it is given room. A height on its modifier is the whole chart's, the legend's with it; given none, it is as tall as the chart's style says and a legend above or under it adds its own. The pie is the largest that has room in what the legend leaves, in the middle of it: of a half pie, the half that is drawn. Where its labels are written outside it, it keeps room for them at its sides, and where that room would leave it less than half as large, it writes on its slices only.
**Boyutu.** Grafik kendisine verilen yer kadar geniştir. Modifier'ındaki bir yükseklik grafiğin tamamınındır, lejantınki de içinde; verilmezse grafik stilinin söylediği kadar yüksektir ve üstündeki ya da altındaki bir lejant kendi yüksekliğini ekler. Pasta, lejanttan kalan yere sığan en büyüğüdür ve o yerin ortasındadır: yarım bir pastanın çizilen yarısı. Etiketleri dışına yazılınca iki yanında onlara yer açar; o yer onu yarısından küçük bırakacaksa yalnızca dilimlerinin üstüne yazar.

> The pie turns the same way in a language read from the right; its legend and its tooltip follow the reading direction.
Pasta sağdan okunan bir dilde de aynı yöne döner; lejantı ve tooltip'i okuma yönüne uyar.

> the slices, in the order they lie in the pie where `sort` keeps it, clockwise from `startAngle`. Their keys tell them apart, and two with one key are refused.
dilimler, `sort` sıralarını koruduğunda pastada durdukları sırayla, `startAngle`'dan başlayıp saat yönünde. Anahtarları onları birbirinden ayırır; aynı anahtarı taşıyan iki dilim reddedilir.

> the chart's modifier. A height here is the chart's, the legend's with it.
grafiğin modifier'ı. Buradaki bir yükseklik grafiğindir, lejantınki de içinde.

> how much of the pie's radius is cut out of its middle: nought for a whole pie, and six tenths for a ring with room to write in. No more than nine tenths.
pastanın yarıçapının ne kadarının ortasından oyulduğu: tam bir pasta için sıfır, içine yazı sığan bir halka için onda altı. Onda dokuzdan çok olamaz.

> where the first slice begins, in degrees clockwise from twelve o'clock: 270 begins at nine o'clock.
ilk dilimin başladığı yer, saat on ikiden saat yönünde derece olarak: 270 saat dokuzdan başlar.

> how many degrees the slices take together: a whole turn, 360, or 180 for a half pie, from over nought up to a whole turn.
dilimlerin birlikte kaç derece tuttuğu: bütün bir dönüş, 360, ya da yarım bir pasta için 180; sıfırın üstünden bütün bir dönüşe kadar.

> the order the slices lie in: as given, the largest first or the smallest first.
dilimlerin dizildiği sıra: verildikleri gibi, en büyüğü önce ya da en küçüğü önce.

> how the smallest slices are gathered into one. `null` gathers none.
en küçük dilimlerin tek bir dilimde nasıl toplandığı. `null` hiçbirini toplamaz.

> what stands in the hole of a ring: a total, a title. It has the largest box the hole holds, of a half ring in the half that is drawn. A whole pie has no place for it.
bir halkanın oyuğunda duran: bir toplam, bir başlık. Oyuğa sığan en büyük kutu onundur; yarım bir halkada çizilen yarının oyuğunda. Tam bir pastada ona yer yoktur.

> what is written about the slices: each slice's share of the whole, or its value as the labels' `format` writes it. On a slice it is written in black or white, whichever reads on the slice; outside it, the slice's name comes before it, with a line in the slice's colour leading to it. Their `position` says where: `Outside` outside every slice, `Auto` on each slice that holds its words and outside the others, and any other on the slices only, where a slice too small to hold its words has none. Words outside stand in a column at each side; where a side has no room for all of them, one under another, the smallest slices there have none. `null` writes nothing about them.
dilimler hakkında yazılan: her dilimin bütündeki payı, ya da etiketlerin `format`'ının yazdığı gibi değeri. Dilimin üstünde siyahla ya da beyazla yazılır, dilimin üstünde hangisi okunuyorsa; dışında dilimin adı önüne gelir ve dilimin renginde bir çizgi ona götürür. Nereye yazılacağını `position`'ları söyler: `Outside` her dilimin dışına, `Auto` yazısını tutan her dilimin üstüne ve ötekilerin dışına, ötekiler yalnızca dilimlerin üstüne; yazısına yeri olmayan küçük dilimin etiketi yoktur. Dıştaki yazılar her yanda bir sütunda durur; bir yanda hepsine alt alta yer yoksa oradaki en küçük dilimlerin yazısı yoktur. `null` dilimler hakkında hiçbir şey yazmaz.

> where the names of the slices stand. `null` shows none.
dilimlerin adlarının durduğu yer. `null` hiçbirini göstermez.

> what is shown for the slice that is pointed at: its value, as the tooltip's `format` writes it or in the theme's language, and its share of the whole. `null` shows none. Whether a tooltip is `shared` and whether it has a `crosshair` say nothing to a pie.
gösterilen dilim için gösterilen: değeri, tooltip'in `format`'ının yazdığı gibi ya da temanın diliyle, ve bütündeki payı. `null` hiçbirini göstermez. Bir tooltip'in `shared` olup olmadığı ve `crosshair`'i olup olmadığı bir pastaya bir şey söylemez.

> what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such button. What stands in the hole, `center`, is not in the file.
grafiği uygulamanın dışına PNG, SVG ya da PDF olarak çıkarmayı sağlayan şey: grafiğin üstündeki bir düğme onun o anki hâlinin dosyasını üretip verir (bkz. `ChartExport`). `null`, grafikte böyle bir düğme yoktur. Delikte duran, `center`, dosyada yoktur.

> what the chart shows while it has no value to draw, in the place of the theme's words for it ("No data"), which a screen reader is then not told either. `null` writes the words.
grafiğin çizecek değeri yokken gösterdiği şey: temanın bunun için yazdığı sözün ("Veri yok") yerine; o zaman ekran okuyucuya da o söz söylenmez. `null` sözü yazar.

> what the reader has hidden and what they point at: the chart's own where none is given. A slice is hidden by its key, and pointed at by a selection whose `x` is its key.
okuyucunun gizlediği ve gösterdiği: verilmezse grafiğin kendisininki. Bir dilim anahtarıyla gizlenir ve `x`'i o anahtar olan bir seçimle gösterilir.

> what the pie shows, in a few words, for a screen reader: the first thing it says of the chart. Left out, the chart is announced by the names of its slices.
pastanın ne gösterdiği, birkaç sözcükle, ekran okuyucu için: grafik hakkında söylediği ilk şey. Verilmezse grafik dilimlerinin adlarıyla duyurulur.

> called with the slice that is pressed: its key as the point's `series` and its `x`, its name, its value, and what the pie writes for it.
basılan dilimle çağrılır: noktanın `series`'i ve `x`'i olarak anahtarı, adı, değeri ve pastanın onun için yazdığı.

> this chart's own geometry: the fields set here, with the theme's for the rest.
bu grafiğin kendi geometrisi: burada verilen alanlar, gerisi temanınkiyle.

> this chart's own colours, where they are not the theme's.
bu grafiğin kendi renkleri, temanınkiler olmadıkları yerde.

> the chart's automation key: the chart is `PieChart_<tagKey>`, the pie `PieChart_<tagKey>.Plot`, a slice `PieChart_<tagKey>.Slice_<number>` counted from one, the legend's entry of a slice `PieChart_<tagKey>.Legend_<slice's key>` and the tooltip `PieChart_<tagKey>.Tooltip`. A press on a slice is reported as a `PieChart` `select` event with the slice's key, and a press on a legend's entry as a `toggle` event with the key and whether the slice is shown. Nothing of the values is reported.
grafiğin otomasyon anahtarı: grafik `PieChart_<tagKey>`, pasta `PieChart_<tagKey>.Plot`, bir dilim, birden sayılarak, `PieChart_<tagKey>.Slice_<number>`, bir dilimin lejant kaydı `PieChart_<tagKey>.Legend_<slice's key>` ve tooltip `PieChart_<tagKey>.Tooltip` olur. Bir dilime basış, dilimin anahtarıyla bir `PieChart` `select` olayı olarak, bir lejant kaydına basış da anahtarla ve dilimin gösterilip gösterilmediğiyle bir `toggle` olayı olarak bildirilir. Değerlerden hiçbir şey bildirilmez.

> A slice of a `PantrixPieChart`: one of the parts of the whole the pie shows.
Bir `PantrixPieChart`'ın bir dilimi: pastanın gösterdiği bütünün parçalarından biri.

> Two are the same slice where everything they were built from is the same; a whole number and the same number with a fraction of nought are one value.
Kuruldukları her şey aynı olan iki dilim aynı dilimdir; bir tam sayı ile kesri sıfır olan aynı sayı tek bir değerdir.

> What tells the slice from the others of its pie, and stays the same while its value changes: what the legend keeps a hidden slice by, what a selection names, and what an event reports. Written as a test tag's key is, in small letters and digits.
Dilimi pastasının öteki dilimlerinden ayıran ve değeri değişirken aynı kalan şey: lejantın gizli bir dilimi onunla tuttuğu, bir seçimin adını verdiği ve bir olayın bildirdiği. Bir test etiketinin anahtarı gibi yazılır, küçük harflerle ve rakamlarla.

> What the slice is called: in the legend, in the tooltip and to a screen reader.
Dilimin adı: lejantta, tooltip'te ve ekran okuyucuda.

> How much the slice is of the whole. A slice whose value is no number, or is not over nought, has no part of the pie: a share of a whole is no less than nothing.
Dilimin bütünün ne kadarı olduğu. Değeri sayı olmayan ya da sıfırı aşmayan dilimin pastada payı yoktur: bir bütünün payı hiçten az olmaz.

> The colour the slice is drawn in. Left out, it is the theme's chart colour for its place among the slices of the pie: the first of them for the first.
Dilimin çizildiği renk. Verilmezse, pastanın dilimleri arasındaki yerine düşen tema grafik rengidir: ilki için ilki.

> The texture the slice is drawn with besides its colour. Left out, none, and where the chart's patterns are on (`ChartStyle.patterns`), its turn by its place among the slices: none for the first.
Dilimin renginin yanında çizildiği desen. Verilmezse hiçbiri; grafiğin desenleri açıksa (`ChartStyle.patterns`), dilimler arasındaki yerine göre sırasındaki desen: ilkinin hiçbiri.

> The order a pie's slices lie in, from where they begin.
Bir pastanın dilimlerinin, başladıkları yerden itibaren dizildiği sıra.

> As they are given.
Verildikleri gibi.

> The largest first.
En büyüğü önce.

> The smallest first.
En küçüğü önce.

> How a pie gathers its smallest slices into one, so that a crowd of slivers is read as one slice: every slice that is less of the whole than `share` goes into a slice after all the others, which the tooltip and a screen reader open into the slices it holds. A single slice that small keeps its own place.
Bir pastanın en küçük dilimlerini tek bir dilimde nasıl topladığı; böylece bir yığın ince dilim tek bir dilim olarak okunur: bütünün `share`'inden daha az olan her dilim, ötekilerin hepsinden sonra gelen bir dilime girer; tooltip ve ekran okuyucu bu dilimi içindeki dilimlere açar. O kadar küçük tek bir dilim kendi yerini korur.

> The gathered slice's key is `others`: a pie that gathers keeps that key for it, and refuses a slice of its own with it. Its legend's entry takes the gathered slices out together.
Toplanan dilimin anahtarı `others`'tır: toplayan bir pasta bu anahtarı ona ayırır ve bu anahtarı taşıyan kendi dilimini reddeder. Lejanttaki kaydı toplanan dilimleri birlikte çıkarır.

> How much of the whole a slice is at the least to stand on its own: three hundredths, and from nought, where none is gathered, to one.
Bir dilimin kendi başına durması için bütünün en az ne kadarı olduğu: yüzde üç; sıfırdan, hiçbiri toplanmazken, bire kadar.

> What the gathered slice is called. Left out, it is the theme's word for it (`PantrixStrings.others`, "Other").
Toplanan dilimin adı. Verilmezse temanın onun için sözcüğüdür (`PantrixStrings.others`, "Other").

> The gathered slice's colour. Left out, it is the theme's chart colour for its place: the last.
Toplanan dilimin rengi. Verilmezse temanın yerine düşen grafik rengidir: sonuncusu.

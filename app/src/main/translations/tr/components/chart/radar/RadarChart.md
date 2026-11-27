# components/chart/radar/RadarChart.kt

> Several measures of one thing on spokes about a middle, joined into a web, with a web for each series, a legend that takes series out and brings them back, a tooltip for the spoke pointed at, and every spoke reachable by keys and by a screen reader.
Bir şeyin birkaç ölçüsü, bir orta çevresindeki kollarda, bir ağa bağlanmış: her seri için bir ağ, serileri çıkarıp geri getiren bir lejant, gösterilen kol için bir tooltip; her kola tuşlarla ve ekran okuyucuyla ulaşılır.

> spider chart, web chart, star chart, polar line, skills chart
radar grafik, örümcek grafik, ağ grafik, yıldız grafik, beceri grafiği

> How the rings of a `PantrixRadarChart` are drawn: the lines that mark its values about its middle.
Bir `PantrixRadarChart`'ın halkalarının nasıl çizildiği: ortasının çevresinde değerlerini işaretleyen çizgiler.

> Straight from one spoke to the next: a web.
Bir koldan sonrakine düz: bir ağ.

> Round.
Yuvarlak.

> A radar chart: several measures of one thing set out on spokes about a middle, and joined into a web, so that its shape is read at a glance and two things are told apart by theirs. The skills of two people, a product against its rival, this year against the last.
Bir radar grafiği: bir şeyin birkaç ölçüsü bir ortanın çevresindeki kollara dizilir ve bir ağ olarak birleştirilir; böylece biçimi bir bakışta okunur ve iki şey biçimleriyle ayrılır. İki kişinin becerileri, bir ürün ile rakibi, bu yıl ile geçen yıl.

> The chart is given its `series`, and each of them carries its own rows: the spoke a row stands on and its value there. The chart sets out every spoke any of them names, in the order they are first named, clockwise from twelve o'clock. All the spokes are read by one axis of values, which goes out from the middle: from nought, unless the axis says otherwise, to a round number over the most of the values.
Grafiğe `series` verilir ve her biri kendi satırlarını taşır: bir satırın durduğu kol ve oradaki değeri. Grafik, serilerden herhangi birinin adını verdiği her kolu, ilk adlandırıldıkları sırayla, saat on ikiden başlayıp saat yönünde dizer. Bütün kollar, ortadan dışarı giden tek bir değer ekseniyle okunur: eksen başka söylemedikçe sıfırdan, değerlerin en büyüğünün üstündeki yuvarlak bir sayıya.

> Around the webs stand the parts a chart with places has, each given by what describes it and taken away by `null`: the two axes, the `legend`, which lists the series and takes one out of the chart when its entry is pressed, and the `tooltip`, which shows the values at the spoke that is pointed at.
Ağların çevresinde, yerleri olan bir grafiğin parçaları durur; her biri onu tarif eden değerle verilir ve `null` ile kaldırılır: iki eksen, serileri listeleyen ve kaydına basılınca bir seriyi grafikten çıkaran `legend` ve gösterilen koldaki değerleri gösteren `tooltip`.

> **Pointing at a spoke.** A pointer over the chart points at the spoke nearest it; a finger does by a tap, and a tap on the spoke it points at lets go of it. With the keyboard the chart is one stop for Tab: the arrows go from spoke to spoke round the chart, and past the last to the first again, Home and End to the first and the last, and Escape lets go. Where the tooltip tells the series apart, the arrows up and down go from one series' value to the next. The spoke is marked, the tooltip shown for it, and it is told to `state`. A press, Enter or Space on it calls `onSelect`.
**Bir kolu göstermek.** Grafiğin üstündeki imleç en yakın kolu gösterir; parmak bir dokunuşla gösterir, gösterdiği kola bir dokunuş da onu bırakır. Klavyeyle grafik Tab için tek bir duraktır: oklar grafiğin çevresinde koldan kola gider ve sonuncudan sonra yine ilkine; Home ve End ilkine ve sonuncusuna, Escape bırakır. Tooltip serileri ayırıyorsa yukarı ve aşağı oklar bir serinin değerinden ötekine gider. Kol işaretlenir, tooltip onun için gösterilir ve `state`'e söylenir. Üstünde bir basış, Enter ya da Space `onSelect`'i çağırır.

> **To a screen reader** the chart is its `description`, then each spoke with the values the series have there, in the spokes' order; the legend's entries are switches.
**Ekran okuyucu için** grafik `description`'ıdır, sonra serilerin oradaki değerleriyle her kol, kolların sırasıyla. Lejantın kayıtları birer anahtardır.

> **Its size.** The chart is as wide as it is given room. A height on its modifier is the whole chart's, the legend's with it; given none, it is as tall as the chart's style says and a legend above or under it adds its own. The web is the largest that has room in what the legend leaves, with the spokes' names about it.
**Boyutu.** Grafik kendisine verilen yer kadar geniştir. Modifier'ındaki bir yükseklik grafiğin tamamınındır, lejantınki de içinde; verilmezse grafik stilinin söylediği kadar yüksektir ve üstündeki ya da altındaki bir lejant kendi yüksekliğini ekler. Ağ, kolların adları çevresinde olmak üzere, lejanttan kalan yere sığan en büyüğüdür.

> The chart turns the same way in a language read from the right; its legend and its tooltip follow the reading direction.
Grafik sağdan okunan bir dilde de aynı yöne döner; lejantı ve tooltip'i okuma yönüne uyar.

> the series, in the order they are drawn and listed: a later one is drawn over an earlier. Their keys tell them apart, and two with one key are refused.
seriler, çizildikleri ve listelendikleri sırayla: sonraki, öncekinin üstüne çizilir. Anahtarları onları birbirinden ayırır; aynı anahtarlı iki seri reddedilir.

> the chart's modifier. A height here is the chart's, the legend's with it.
grafiğin modifier'ı. Buradaki bir yükseklik grafiğindir, lejantınki de içinde.

> the spokes: whether their names are written about the chart (`labels`), how a name is written (`label`), and whether the spokes are drawn (`line`). `null` draws nothing of them.
kollar: adlarının grafiğin çevresine yazılıp yazılmadığı (`labels`), bir adın nasıl yazıldığı (`label`) ve kolların çizilip çizilmediği (`line`). `null` onlardan hiçbir şey çizmez.

> the axis of the values, out from the chart's middle: its ends, about how many values it marks, how a value is written, whether the marked values are written (`labels`) and whether a ring is drawn at each (`grid`). It starts at nought unless `startFromZero` or `min` says otherwise. `null` draws nothing of it.
değerlerin ekseni, grafiğin ortasından dışarı: uçları, yaklaşık kaç değer işaretlediği, bir değerin nasıl yazıldığı, işaretli değerlerin yazılıp yazılmadığı (`labels`) ve her birinde bir halka çizilip çizilmediği (`grid`). `startFromZero` ya da `min` başka söylemedikçe sıfırdan başlar. `null` ondan hiçbir şey çizmez.

> whether a ring goes straight from spoke to spoke, as a web, or round.
bir halkanın koldan kola düz mü, bir ağ gibi, yoksa yuvarlak mı gittiği.

> where the names of the series stand. `null` shows none.
serilerin adlarının durduğu yer. `null` hiç göstermez.

> what is shown for the spoke that is pointed at. `null` shows none.
gösterilen kol için gösterilen. `null` hiç göstermez.

> what the chart shows while it has no value to draw, in the place of the theme's words for it ("No data"), which a screen reader is then not told either. `null` writes the words.
grafiğin çizecek değeri yokken gösterdiği şey: temanın bunun için yazdığı sözün ("Veri yok") yerine; o zaman ekran okuyucuya da o söz söylenmez. `null` sözü yazar.

> what the reader has hidden and what they point at: the chart's own where none is given.
okuyucunun gizledikleri ve gösterdiği yer: verilmezse grafiğin kendisininki.

> what the chart shows, in a few words, for a screen reader: the first thing it says of the chart. Left out, the chart is announced by the names of its series.
grafiğin ne gösterdiği, birkaç sözcükle, ekran okuyucu için: grafik hakkında söylediği ilk şey. Verilmezse grafik serilerinin adlarıyla duyurulur.

> called with the value that is pressed: the one pointed at, or of the series nearest the press where the spoke's values are pointed at together.
basılan değerle çağrılır: gösterilen değer, ya da kolun değerleri birlikte gösteriliyorsa basışa en yakın serinin değeri.

> this chart's own geometry: the fields set here, with the theme's for the rest.
bu grafiğin kendi geometrisi: burada verilen alanlar, gerisi için temanınkiler.

> this chart's own colours, where they are not the theme's.
bu grafiğin kendi renkleri, temanınkiler olmadıkları yerde.

> what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such button.
grafiği uygulamanın dışına PNG, SVG ya da PDF olarak çıkarmayı sağlayan şey: grafiğin üstündeki bir düğme onun o anki hâlinin dosyasını üretip verir (bkz. `ChartExport`). `null`, grafikte böyle bir düğme yoktur.

> the chart's automation key: the chart is `RadarChart_<tagKey>`, its plot `RadarChart_<tagKey>.Plot`, a spoke of it `RadarChart_<tagKey>.Point_<number>` counted from one, the legend's entry of a series `RadarChart_<tagKey>.Legend_<series' key>` and the tooltip `RadarChart_<tagKey>.Tooltip`. A press on a value is reported as a `RadarChart` `select` event with the series' key, and a press on a legend's entry as a `toggle` event with the key and whether the series is shown. Nothing of the values is reported.
grafiğin otomasyon anahtarı: grafik `RadarChart_<tagKey>`, çizim alanı `RadarChart_<tagKey>.Plot`, bir kolu birden sayılarak `RadarChart_<tagKey>.Point_<number>`, bir serinin lejant kaydı `RadarChart_<tagKey>.Legend_<series' key>` ve tooltip `RadarChart_<tagKey>.Tooltip` olur. Bir değere basış, serinin anahtarıyla bir `RadarChart` `select` olayı olarak, bir lejant kaydına basış da anahtarla ve serinin gösterilip gösterilmediğiyle bir `toggle` olayı olarak bildirilir. Değerlerden hiçbir şey bildirilmez.

> One web of a `PantrixRadarChart`: the rows it is read from, the spoke each of them stands on and its value there.
Bir `PantrixRadarChart`'taki bir ağ: okunduğu satırlar, her birinin durduğu kol ve oradaki değeri.

> `x` says which spoke a row stands on: a name, anything that is equal to itself; the chart writes it with its axis' `label`, and as it writes itself where that is left out. `y` is the row's value there, and null where it has none: the web goes from the value before it straight to the one after. A value that is no number, or has no end, is taken as none.
`x` bir satırın hangi kolda durduğunu söyler: bir ad, kendine eşit olan herhangi bir şey; grafik onu ekseninin `label`'ıyla, o verilmemişse kendini yazdığı gibi yazar. `y` satırın oradaki değeridir, değeri yoksa null: ağ, ondan önceki değerden sonrakine dümdüz gider. Sayı olmayan ya da sonu olmayan bir değer yok sayılır.

> Two series are the same series where everything they were built from is the same, the two functions among them.
Kuruldukları her şey aynı olan iki seri, iki fonksiyon da dahil, aynı seridir.

> What tells the series from the others of its chart, and stays the same while its values change: what the legend keeps a hidden series by, what a selection names, and what an event reports. Written as a test tag's key is, in small letters and digits.
Seriyi grafiğinin öteki serilerinden ayıran ve değerleri değişirken aynı kalan şey: lejantın gizlenen seriyi onunla tuttuğu, bir seçimin adını verdiği ve bir olayın bildirdiği anahtar. Bir test etiketinin anahtarı gibi, küçük harflerle ve rakamlarla yazılır.

> What the series is called: in the legend, in the tooltip and to a screen reader.
Serinin adı: lejantta, tooltip'te ve ekran okuyucuda.

> The rows.
Satırlar.

> The spoke a row stands on.
Bir satırın durduğu kol.

> A row's value, or null where it has none.
Bir satırın değeri, yoksa null.

> The colour the series is drawn in. Left out, it is the theme's chart colour for its place among the series of the chart: the first of them for the first.
Serinin çizildiği renk. Verilmezse, grafiğin serileri arasındaki yerine düşen tema grafik rengidir: ilk seri için ilki.

> Whether the web is filled with a share of its colour, or is its outline alone.
Ağın renginin bir payıyla mı dolu olduğu, yoksa yalnızca çizgisi mi olduğu.

> What marks each of its values. Shapes tell series apart where colours alone would not.
Değerlerinin her birini neyin işaretlediği. Biçimler, renklerin tek başına ayıramayacağı serileri ayırır.

> Whether its outline is drawn whole, in dashes or in dots: what a target is told from what was measured by. Null, whole, and where the chart's patterns are on (`ChartStyle.patterns`), as its turn among the chart's series says.
Çizgisinin bütün mü, kesik mi, noktalı mı çizildiği: bir hedefi ölçülenden ayıran şey. Null ise bütün; grafiğin desenleri açıksa (`ChartStyle.patterns`), grafiğin serileri arasındaki sırasının söylediği gibi.

> The texture its fill is hatched with besides its colour, where it is filled. Null, none, and where the chart's patterns are on, its turn among the chart's series.
Doluysa dolgusunun, renginin yanında tarandığı desen. Null ise hiçbiri; grafiğin desenleri açıksa, grafiğin serileri arasındaki sırasındaki desen.

> How much of its colour the web is filled with, where it is filled: nought to one. At a fifth, the default, webs that lie over each other show through each other; more sets a web apart from the rest. Every fill still lies under every outline.
Ağ doldurulduğunda renginin ne kadarıyla doldurulduğu: sıfırdan bire. Varsayılan beşte birde üst üste binen ağlar birbirinin içinden görünür; daha çoğu bir ağı ötekilerden ayırır. Her dolgu yine her çizginin altında durur.

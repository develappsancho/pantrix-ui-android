# samples/PieChartSamples.kt

> Bir bütünün payları
The shares of a whole

> En yalın hâli: dilimler, her biri anahtarı, adı ve değeriyle. İlk dilim saat on ikiden başlar, ötekiler saat yönünde onu izler; lejant grafiğin altında durur.
At its plainest: the slices, each with its key, its name and its value. The first slice starts at twelve o'clock and the others follow it clockwise; the legend stands under the chart.

> Bir dilime dokun: dilim dışarı taşar ve tooltip ziyaret sayısını ve toplamdaki payını yazar. Lejanttaki bir ada bas: dilim çıkar ve kalanlar bütünü yeniden paylaşır.
Touch a slice: the slice stands out and the tooltip writes the number of visits and its share of the total. Press a name in the legend: the slice goes and the others share the whole anew.

> "Kaynaklara göre ziyaret"
"Visits by source"

> "ziyaret"
"visits"

> "Kaynaklara göre ziyaret, ortasında toplamıyla"
"Visits by source, with their total in the middle"

> "Değerleri yaz"
"Write the values"

> "Kaynaklara göre ziyaret, paylarıyla"
"Visits by source, with their shares"

> "Kaynaklara göre ziyaret, yarım halka"
"Visits by source, a half ring"

> "Küçükleri topla"
"Gather the small ones"

> "Tarayıcılara göre ziyaret"
"Visits by browser"

> "Geçen yıl"
"Last year"

> "Geçen yıl kaynaklara göre ziyaret"
"Visits by source last year"

> "Bu yıl kaynaklara göre ziyaret"
"Visits by source this year"

> "Ziyaret"
"Visits"

> "ziyaret-kaynaklari"
"visit-sources"

> "Doğrudan"
"Direct"

> "Arama"
"Search"

> "Sosyal"
"Social"

> "E-posta"
"E-mail"

> "Diğer"
"Other"

> "Safari"
"Safari"

> "Firefox"
"Firefox"

> "Chrome"
"Chrome"

> "Opera"
"Opera"

> "Edge"
"Edge"

> "UC"
"UC"

> "Samsung"
"Samsung"

> "Yandex"
"Yandex"

> "Otomatik"
"Automatic"

> "Dışarıda"
"Outside"

> "İçeride"
"Inside"

> "Üstte"
"Top"

> "Altta"
"Bottom"

> "Başta"
"Start"

> "Sonda"
"End"

> Ortasında toplamı olan halka
A ring with its total in the middle

> Ortası oyulmuş pasta bir halkadır: yarıçapın onda altısı oyuldu (`hole`) ve oyuğa toplam yazıldı (`center`).
A pie with its middle cut out is a ring: six tenths of the radius are cut out (`hole`) and the total is written in the hole (`center`).

> Lejanttan bir dilimi çıkar: ortadaki sayı kalan dilimlerin toplamı olur. Ekran grafiğin durumunu kendisi tutuyor (`rememberChartState`) ve gizlenen dilimleri ondan okuyor.
Take a slice out from the legend: the number in the middle becomes the total of the slices that are left. The screen keeps the chart's state itself (`rememberChartState`) and reads the hidden slices from it.

> Payları dilimlerin üstünde
The shares on the slices

> Paylar dilimlerin üstünde (`labels`): her dilime toplamdaki payı yazılır, dilimin renginde daha iyi okunan siyahla ya da beyazla. Anahtarı çevir: etiketler payı değil değeri yazar (`ChartDataLabels(format = …)`).
The shares are on the slices (`labels`): each slice has its share of the total written on it, in black or white, whichever reads better on the slice's colour. Turn the switch: the labels write the value, not the share (`ChartDataLabels(format = …)`).

> Yazısı dilime sığmayan etiket dışarıya, dilimin adıyla yazılır; bir çizgi onu dilimine bağlar.
A label that does not fit on its slice is written outside it with the slice's name; a line links it to its slice.

> Etiketlerin yeri
Where the labels go

> Etiketlerin yeri (`ChartDataLabels(position = …)`). "Otomatik" (`Auto`) her payı dilimin üstüne, sığmayanı dışarıya yazar; "Dışarıda" (`Outside`) her dilimin adını ve payını pastanın yanına yazar; "İçeride" (`Center`) sığmayanı atlar. Dışarıdaki yazıyı dilimine kendi renginde bir çizgi bağlar ve pasta onlara iki yanında yer açar.
Where the labels go (`ChartDataLabels(position = …)`). "Automatic" (`Auto`) writes each share on its slice and the ones that do not fit outside; "Outside" (`Outside`) writes each slice's name and share beside the pie; "Inside" (`Center`) leaves out the ones that do not fit. A line in the slice's colour links the words outside to their slice, and the pie makes room for them at its two sides.

> Yarım halka
A half ring

> Yarım bir halka: dilimler saat dokuzdan başlar (`startAngle = 270f`) ve dönüşün yarısını tutar (`sweepAngle = 180f`). Halka kutusunun izin verdiği kadar geniştir ve toplam, çizilen yarının oyuğunda durur.
A half ring: the slices begin at nine o'clock (`startAngle = 270f`) and take half a turn (`sweepAngle = 180f`). The ring is as wide as its box allows, and the total stands in the hole of the half that is drawn.

> Sıralama ve küçük dilimler
Order and small slices

> Tarayıcılara göre ziyaret, büyükten küçüğe (`sort = PieSort.Descending`). Bütünün yüzde beşinden küçük dilimler sonda tek bir dilimde toplanır (`others = PieOthers(share = 0.05f)`); adı temanın sözcüğüdür. Toplanan dilime dokun: tooltip içindekileri tek tek yazar. Anahtarı kapat: bütün dilimler görünür.
Visits by browser, largest first (`sort = PieSort.Descending`). The slices smaller than five hundredths of the whole are gathered into one slice at the end (`others = PieOthers(share = 0.05f)`); its name is the theme's word. Touch the gathered slice: the tooltip names each one it holds. Turn the switch off: every slice shows.

> Lejantın yeri
Where the legend stands

> Lejant grafiğin dört yanından birinde durur. Üstte ve altta kayıtlar bir satıra dizilir ve sığmazsa alt satıra geçer; yanlarda alt alta dururlar ve genişliğin onda dördünden fazlasını almazlar. Pasta, lejanttan kalan yerin ortasında, oraya sığan en büyük dairedir.
The legend stands on one of the chart's four sides. Above and under it the entries are set in a row, which goes on to another line where they do not fit; at the sides they stand under one another and take no more than four tenths of the width. The pie is the largest circle that fits in the middle of what the legend leaves.

> Bir dilime basmak
Pressing a slice

> `onSelect`, basılan dilimi verir: anahtarını, adını, değerini ve grafiğin onu nasıl yazdığını. Bir dilime bas ya da klavyeyle bir dilime gidip Enter'a bas: kartın altındaki satır basılanı yazar.
`onSelect` gives the slice that is pressed: its key, its name, its value and how the chart writes it. Press a slice, or go to one with the keyboard and press Enter: the line under the card writes what was pressed.

> Değişen değerler
Values that change

> Değerler değişince dilimler eski yerlerinden yenilerine gider. Anahtarı çevir: grafik geçen yılın ziyaretlerini gösterir. Dilimleri anahtarları eşler: adı ya da değeri değişen dilim aynı dilimdir, rengini ve lejanttaki yerini korur.
When the values change the slices go from where they were to where they are now. Turn the switch: the chart shows last year's visits. The slices are matched by their keys: a slice whose name or value changes is the same slice, and keeps its colour and its place in the legend.

> Kendi renklerin ve ölçülerin
Your own colours and sizes

> Bir grafiğin kendi görünüşü. Her dilim kendi rengini söylüyor (`PieSlice(color = …)`): temanın grafik renkleri yerine paletten tek bir morun tonları. `ChartStyle` ölçüleri verir: dilimlerin arası kapalı (`sliceGap`) ve grafik daha alçak (`height`). Verilmeyen alan temanınki kalır.
A chart's own look. Each slice names its own colour (`PieSlice(color = …)`): shades of one violet from the palette in place of the theme's chart colours. `ChartStyle` gives the sizes: no gap between the slices (`sliceGap`) and a lower chart (`height`). A field that is not given stays the theme's.

> Dışa aktarma
Export

> `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet" onu Android'in yeni belge penceresiyle kaydettirir.
`export = ChartExport(...)` puts an export button over the chart: press it and choose the kind (PNG, SVG or PDF). The chart makes the file and hands it to `onExport`; below, its name and size show, and a PNG's picture, and "Save the file" has it saved through Android's window for a new document.

> Dosyada pasta ekrandaki hâliyle, lejant altında durur; gösterilen dilim ve tooltip'i dosyada yoktur. Deliğe `center` ile konan da dosyaya çıkmaz.
The file has the pie as it is on the screen, the legend under it; the slice that is pointed at and its tooltip are not in it. What stands in the hole by `center` is not in the file either.

> Bir bütünün parçaları, bir dairenin dilimleri olarak: her dilim, değerinin toplamdaki payı kadar yer tutar. Ortası oyulunca (`hole`) bir halka olur ve oyukta bir toplam ya da bir başlık için yer açılır.
The parts of a whole as the slices of a disc: each slice takes as much room as its value is of the total. With its middle cut out (`hole`) it is a ring, and the hole has room for a total or a title.

> Grafik dilimlerini alır: her `PieSlice` bir anahtar, bir ad ve bir değerdir. Dilimler verildikleri sırayla, saat on ikiden başlayıp saat yönünde dizilir; her biri, kendi rengini söylemedikçe, temanın sıradaki grafik rengiyle çizilir. Lejant, tooltip ve durum, eksenli grafiklerle aynı parçalardır ve "Chart" sayfasında anlatıldığı gibi verilir.
The chart is given its slices: each `PieSlice` is a key, a name and a value. The slices lie in the order they are given, clockwise from twelve o'clock; each is drawn in the theme's next chart colour unless it names its own. The legend, the tooltip and the state are the same parts a chart with axes has, and are given as the "Chart" page tells.

> **Açı.** `startAngle` ilk dilimin başladığı yerdir, saat on ikiden saat yönünde derece; `sweepAngle` dilimlerin birlikte tuttuğu dönüştür: 360 tam pasta, 180 yarım pasta. Yarım pasta kutusunun izin verdiği kadar geniştir.
**Angle.** `startAngle` is where the first slice begins, in degrees clockwise from twelve o'clock; `sweepAngle` is how much of a turn the slices take together: 360 a whole pie, 180 a half pie. A half pie is as wide as its box allows.

> **Sıra ve küçük dilimler.** `sort` dilimleri verildikleri gibi, büyükten küçüğe ya da küçükten büyüğe dizer. `others` bütünün bir payından küçük dilimleri sonda tek bir dilimde toplar; o dilimin tooltip'i ve ekran okuyucuya söylenişi içindekileri tek tek yazar.
**Order and small slices.** `sort` lays the slices out as given, largest first or smallest first. `others` gathers the slices smaller than a share of the whole into one slice at the end; that slice's tooltip and what a screen reader hears of it name each one it holds.

> **Değerler.** Bir dilimin değeri bir miktardır; payını grafik hesaplar. Değeri olmayan ya da sıfırı aşmayan dilimin pastada yeri yoktur, lejantta adı durur.
**Values.** A slice's value is an amount; the chart works out its share. A slice with no value, or one that is not over nought, has no place in the pie, and its name stays in the legend.

> **Halka.** `hole` yarıçapın ne kadarının oyulacağını söyler: sıfır tam bir pasta, onda altı içine yazı sığan bir halka. `center` oyuğun içinde, oyuğa sığan en büyük kutuda durur; yarım halkada çizilen yarının oyuğunda.
**Ring.** `hole` says how much of the radius is cut out: nought is a whole pie, six tenths a ring with room to write in. `center` stands in the hole, in the largest box the hole holds; in a half ring, in the hole of the half that is drawn.

> **Gösterilen dilim.** Dokunulan dilim ya da bir fareyle üstüne gelinen dilim pastanın kenarından dışarı taşar ve tooltip değerini ve payını yazar. Gösterilen dilime yeniden dokunmak onu bırakır.
**The slice pointed at.** The slice that is touched, or the one a mouse comes over, stands out past the pie's rim and the tooltip writes its value and its share. Another touch on the slice that is pointed at lets go of it.

> **Klavye.** Takılı bir klavyede pasta Tab için tek duraktır: oklar dilimden dilime geçer ve son dilimden sonra yine ilkine döner; Home ve End ilk ve son dilime gider, Escape bırakır, Enter ve boşluk gösterilen dilime basar.
**Keyboard.** On a keyboard plugged in the pie is one stop for Tab: the arrows go from slice to slice, and after the last slice back to the first; Home and End go to the first and the last slice, Escape lets go, Enter and Space press the slice that is pointed at.

> **Lejant.** Dilimlerin adları, her biri kendi renginin yanında. Bir kayda basmak dilimi pastadan çıkarır; kalan dilimler bütünü yeniden paylaşır.
**Legend.** The names of the slices, each beside its colour. Pressing an entry takes the slice out of the pie; the slices that are left share the whole anew.

> **Etiketler.** `labels` her dilimin payını dilimin üstüne yazar, dilimin renginde daha iyi okunan siyahla ya da beyazla; `format` verilirse değeri. Yazısı sığmayan dilimin etiketi dışarıya, dilimin adıyla yazılır ve dilimin renginde bir çizgi onu dilimine bağlar. `position` bunu değiştirir: `Outside` hepsini dışarıya, `Center` yalnızca içeriye yazar. Pasta dışarıdaki yazılara iki yanında yer açar; o yer pastayı yarısından küçük bırakacaksa yazılar yalnızca içeride kalır.
**Labels.** `labels` writes each slice's share on the slice, in black or white, whichever reads better on its colour; its value, where `format` is given. A label that does not fit on its slice is written outside it with the slice's name, and a line in the slice's colour links it to the slice. `position` changes this: `Outside` writes all of them outside, `Center` only inside. The pie makes room at its two sides for the words outside it; where that room would leave the pie less than half its size, the words stay inside only.

> **Ekran okuyucu.** Grafik önce `description`'ını, ardından her dilimi adı, değeri ve payıyla söyler.
**Screen reader.** The chart says its `description` first, then each slice with its name, its value and its share.

> **Yön.** Pasta sağdan sola okunan dilde de saat yönünde döner; lejantı okuma yönüne uyar.
**Direction.** The pie turns clockwise in a language read from right to left too; its legend follows the reading direction.

> **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
**Export.** `export` puts a button over the chart: the chart is made, as it is on the screen and without the part that is pointed at or its tooltip, into a PNG, an SVG or a PDF file and handed to the app.

> **Otomasyon.** Grafik `PieChart_<tagKey>`; pasta `.Plot`, dilimler `.Slice_<sıra>`, lejantın kayıtları `.Legend_<dilimin anahtarı>`, tooltip `.Tooltip`.
**Automation.** The chart is `PieChart_<tagKey>`; the pie `.Plot`, the slices `.Slice_<number>`, the legend's entries `.Legend_<the slice's key>`, the tooltip `.Tooltip`.

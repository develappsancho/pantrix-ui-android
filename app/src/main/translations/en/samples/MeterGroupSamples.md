# samples/MeterGroupSamples.kt

> Bir bütünü dolduranlar
What fills a whole

> En yalın hâli: altmış dört gigabaytlık bir depolamayı dolduran dört şey. Çubuğun dolmayan ucu boş kalan yeri gösterir; lejant her parçayı değeriyle yazar.
At its plainest: four things that fill a storage of sixty-four gigabytes. The end of the bar that is not filled shows the room that is left; the legend writes each part with its value.

> "${it.toInt()} GB"
"${it.toInt()} GB"

> "Depolama"
"Storage"

> "Bütçenin dağılımı"
"How the budget is spent"

> "Biten"
"Done"

> "Süren"
"In progress"

> "Bekleyen"
"Waiting"

> "İşlerin durumu"
"State of the work"

> "depolama"
"storage"

> "Uygulamalar"
"Apps"

> "Fotoğraflar"
"Photos"

> "Mesajlar"
"Messages"

> "Sistem"
"System"

> "Kira"
"Rent"

> "Mutfak"
"Food"

> "Ulaşım"
"Transport"

> "Birikim"
"Savings"

> Lejant üstte
The legend above

> Lejant çubuğun üstünde ve satırın başında (`ChartLegend(position = Top, alignment = Start)`). Değerler bütünün payı olarak, temanın diliyle yazılıyor.
The legend is above the bar and at the start of the line (`ChartLegend(position = Top, alignment = Start)`). The values are written as shares of the whole, in the theme's language.

> Yalnızca çubuk
The bar alone

> Lejantsız bir çubuk (`legend = null`): bir satırın içinde, yanındaki yazı neyi gösterdiğini zaten söylerken. Ekran okuyucu parçaları çubuğun kendisinden duyar.
A bar with no legend (`legend = null`): inside a row, where the words beside it already say what it shows. A screen reader hears the parts from the bar itself.

> Kendi renklerin ve ölçülerin
Your own colours and sizes

> Bir çubuğun kendi görünüşü: her parça kendi rengini söylüyor, çubuk daha kalın (`meterHeight`), uçları köşeli (`barRadius`) ve parçaların arası kapalı (`sliceGap`). Verilmeyen alan temanınki kalır.
A bar's own look: each part names its own colour, the bar is thicker (`meterHeight`), its ends are square (`barRadius`) and there is no gap between the parts (`sliceGap`). A field that is not given stays the theme's.

> Dışa aktarma
Export

> `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet" onu Android'in yeni belge penceresiyle kaydettirir.
`export = ChartExport(...)` puts an export button over the chart: press it and choose the kind (PNG, SVG or PDF). The chart makes the file and hands it to `onExport`; below, its name and size show, and a PNG's picture, and "Save the file" has it saved through Android's window for a new document.

> Dosyada çubuk ve altında lejant durur: her parçanın adı ve değeri.
The file has the bar and the legend under it: each part's name and value.

> Bir bütünün birkaç miktarı, tek bir çubukta yan yana: bir depolamanın neyle dolduğu, bir bütçenin nereye gittiği. Parçalar birbirine ve kalana göre okunur.
Several amounts of one whole, side by side on one bar: what a storage is filled with, where a budget goes. The parts are read against each other and against what is left.

> Çubuk `max` kadar uzundur. Her `MeterItem` çubuktan değeri kadar yer alır; parçalar satırın başından sırayla dizilir ve her biri, kendi rengini söylemedikçe, temanın sıradaki grafik rengiyle çizilir. Hiçbir parçanın almadığı yer çubuğun izini gösterir.
The bar is as long as `max`. Each `MeterItem` takes as much of the bar as its value; the parts are set out in order from the start of the line, each drawn in the theme's next chart colour unless it names its own. What no part takes shows the bar's track.

> **Değerler.** Bir parçanın değeri `max` ile aynı birimdendir. Değeri olmayan ya da sıfırı aşmayan parça çubukta yer almaz, lejantta adı durur. Parçaların toplamı `max`'i aşarsa fazlası çubuğun ucunda kesilir.
**Values.** A part's value is counted in what `max` is counted in. A part with no value, or one that is not over nought, takes none of the bar, and its name stays in the legend. What the parts come to past `max` is cut off at the bar's end.

> **Lejant.** Her parçanın adını, ardından değerini, renginin yanında yazar. Çubuğun üstünde ya da altında durur: başta duran lejant üstte, sonda duran altta sayılır. Kayıtları burada anahtar değildir: çubuk kendisine verileni gösterir.
**Legend.** It writes each part's name, then its value, beside its colour. It stands above the bar or under it: a legend at the start counts as above, one at the end as under. Its entries are no switches here: the bar shows what it is given.

> **Yazım.** `format` bir değerin lejantta nasıl yazılacağını söyler; verilmezse temanın diliyle sayı olarak yazılır.
**Writing.** `format` says how a value is written in the legend; left out, it is written as a number in the theme's language.

> **Ekran okuyucu.** Çubuk `description`'ıyla bir resimdir; parçaları lejantın kayıtları söyler. Lejantı olmayan çubuk parçalarını kendisi söyler.
**Screen reader.** The bar is a picture with its `description`; the legend's entries say the parts. A bar with no legend says its parts itself.

> **Yön.** Sağdan sola okunan dilde ilk parça sağda durur.
**Direction.** In a language read from right to left the first part stands at the right.

> **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
**Export.** `export` puts a button over the chart: the chart is made, as it is on the screen and without the part that is pointed at or its tooltip, into a PNG, an SVG or a PDF file and handed to the app.

> **Otomasyon.** `MeterGroup_<tagKey>`; çubuk `.Bar`, lejantın kayıtları `.Legend_<parçanın anahtarı>`.
**Automation.** `MeterGroup_<tagKey>`; the bar `.Bar`, the legend's entries `.Legend_<the part's key>`.

# components/chart/metergroup/MeterGroup.kt

> Several amounts of one whole, side by side on one bar, with a legend that writes each amount beside its colour.
Tek bir bütünün birkaç miktarı, tek bir çubukta yan yana; her miktarı renginin yanına yazan bir lejantla.

> stacked progress, usage bar, storage bar, segmented bar, quota
yığılmış ilerleme, kullanım çubuğu, depolama çubuğu, bölümlü çubuk, kota

> A meter group: several amounts of one whole, side by side on one bar. What a storage is filled with, how a budget is spent: the parts are read against each other and against what is left.
Bir ölçüm grubu: bir bütünün birkaç miktarı, tek bir çubukta yan yana. Bir depolamanın neyle dolduğu, bir bütçenin nasıl harcandığı: parçalar birbirine ve kalana göre okunur.

> The bar is as long as `max`. Each of the `items` takes as much of it as its value, one after the other from where lines start, in the theme's chart colour for its place unless it names its own; what no item takes shows the bar's track. What the items come to past `max` is cut off at the bar's end.
Çubuk `max` kadar uzundur. `items`'ın her biri çubuktan değeri kadar yer alır; satırın başından sırayla dizilirler ve her biri, kendi rengini söylemedikçe, temanın yerine düşen grafik rengiyle çizilir. Hiçbir parçanın almadığı yer çubuğun izini gösterir. Parçaların `max`'i aşan toplamı çubuğun ucunda kesilir.

> The `legend` writes each item's name with its value after it, beside a patch of its colour. It stands above the bar or under it: a legend at the start is above, and one at the end under. Its entries are no switches here: a meter group shows what it is given.
`legend` her parçanın adını, ardından değerini, renginin bir örneğinin yanında yazar. Çubuğun üstünde ya da altında durur: başta duran lejant üstte, sonda duran alttadır. Kayıtları burada anahtar değildir: bir ölçüm grubu kendisine verileni gösterir.

> **To a screen reader** the bar is a picture with its `description`, and the legend's entries say the items. A group with no legend says the items with the bar.
**Ekran okuyucu için** çubuk, `description`'ıyla bir resimdir; parçaları lejantın kayıtları söyler. Lejantı olmayan grup parçaları çubukla birlikte söyler.

> In a language read from the right the first item stands at the right.
Sağdan okunan bir dilde ilk parça sağda durur.

> the amounts, in the order they lie on the bar. Their keys tell them apart, and two with one key are refused.
miktarlar, çubukta durdukları sırayla. Anahtarları onları birbirinden ayırır; aynı anahtarı taşıyan iki parça reddedilir.

> the group's modifier.
grubun modifier'ı.

> how much the whole bar is: more than nought.
çubuğun tamamının ne kadar olduğu: sıfırdan büyük.

> how a value is written in the legend. Left out, it is written as a number in the theme's language.
bir değerin lejantta nasıl yazıldığı. Verilmezse temanın diliyle sayı olarak yazılır.

> where the names of the items stand, above the bar or under it. `null` shows none.
parçaların adlarının durduğu yer: çubuğun üstü ya da altı. `null` hiçbirini göstermez.

> what the bar measures, in a few words, for a screen reader.
çubuğun neyi ölçtüğü, birkaç sözcükle, ekran okuyucu için.

> this group's own geometry: the fields set here, with the theme's for the rest.
bu grubun kendi geometrisi: burada verilen alanlar, gerisi temanınkiyle.

> this group's own colours, where they are not the theme's.
bu grubun kendi renkleri, temanınkiler olmadıkları yerde.

> what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such button. The legend stands under the bar in the file.
grafiği uygulamanın dışına PNG, SVG ya da PDF olarak çıkarmayı sağlayan şey: grafiğin üstündeki bir düğme onun o anki hâlinin dosyasını üretip verir (bkz. `ChartExport`). `null`, grafikte böyle bir düğme yoktur. Lejant dosyada çubuğun altında durur.

> the group's automation key: the group is `MeterGroup_<tagKey>`, its bar `MeterGroup_<tagKey>.Bar` and the legend's entry of an item `MeterGroup_<tagKey>.Legend_<item's key>`.
grubun otomasyon anahtarı: grup `MeterGroup_<tagKey>`, çubuğu `MeterGroup_<tagKey>.Bar` ve bir parçanın lejant kaydı `MeterGroup_<tagKey>.Legend_<item's key>` olur.

> One of the amounts a `PantrixMeterGroup` sets side by side on its bar.
Bir `PantrixMeterGroup`'un çubuğunda yan yana koyduğu miktarlardan biri.

> Two are the same item where everything they were built from is the same; a whole number and the same number with a fraction of nought are one value.
Kuruldukları her şey aynı olan iki parça aynı parçadır; bir tam sayı ile kesri sıfır olan aynı sayı tek bir değerdir.

> What tells the item from the others of its group, and stays the same while its value changes. Written as a test tag's key is, in small letters and digits.
Parçayı grubunun ötekilerinden ayıran ve değeri değişirken aynı kalan şey. Bir test etiketinin anahtarı gibi yazılır, küçük harflerle ve rakamlarla.

> What the item is called, in the legend and to a screen reader.
Parçanın adı: lejantta ve ekran okuyucuda.

> How much of the bar the item takes, counted in what the bar's `max` is counted in. An item whose value is no number, or is not over nought, takes none of it, and keeps its name in the legend.
Parçanın çubuktan ne kadar yer aldığı, çubuğun `max`'i neyle sayılıyorsa onunla. Değeri sayı olmayan ya da sıfırı aşmayan parça hiç yer almaz, lejanttaki adı durur.

> The colour the item is drawn in. Left out, it is the theme's chart colour for its place among the group's items.
Parçanın çizildiği renk. Verilmezse, grubun parçaları arasındaki yerine düşen tema grafik rengidir.

> The texture the item is drawn with besides its colour. Left out, none, and where the group's patterns are on (`ChartStyle.patterns`), its turn by its place among the items: none for the first.
Öğenin renginin yanında çizildiği desen. Verilmezse hiçbiri; grubun desenleri açıksa (`ChartStyle.patterns`), öğeler arasındaki yerine göre sırasındaki desen: ilkinin hiçbiri.

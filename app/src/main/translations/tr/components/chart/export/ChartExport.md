# components/chart/export/ChartExport.kt

> What lets a reader take a chart out of the app as a file: given to a chart as its `export`, it puts a button among the chart's own, which makes the file and hands it to `onExport`. A chart that is given none has no such button, and nothing of this is there.
Okuyucunun bir grafiği uygulamadan dosya olarak çıkarmasını sağlayan şey: grafiğe `export` olarak verilir ve grafiğin kendi düğmelerinin arasına bir düğme koyar; düğme dosyayı üretir ve `onExport`'a verir. Verilmeyen grafiğin böyle bir düğmesi olmaz ve bunların hiçbiri orada değildir.

> The chart makes the file and does nothing with it: where a file goes is the app's to say. An app shares it, saves it where the reader chooses, or sends it on: what `onExport` is handed has the file's name, its type and its bytes, which is what each of those ways takes.
Grafik dosyayı üretir ve onunla bir şey yapmaz: bir dosyanın nereye gideceğini uygulama söyler. Uygulama onu paylaşır, okuyucunun seçtiği yere kaydeder ya da bir yere gönderir: `onExport`'a verilen şeyde dosyanın adı, türü ve baytları vardır; bu yolların her birinin aldığı da budur.

> The file shows the chart as it is on the screen, with what the reader has done to it: the series they have taken out are out, and of a chart that is looked at closer it shows the part in view. The place that is pointed at and its tooltip are not in it, nor are the chart's buttons; the legend stands under the plot.
Dosya grafiği ekrandaki hâliyle, okuyucunun ona yaptıklarıyla gösterir: çıkardıkları seriler çıkmıştır, yakından bakılan grafiğin görünen kısmı vardır. Gösterilen yer ve tooltip'i dosyada yoktur, grafiğin düğmeleri de; lejant çizim alanının altında durur.

> The kinds of file the reader chooses from, in the order they are offered. One kind alone is made at the press of the button, with no choice to make.
Okuyucunun aralarından seçtiği dosya türleri, sunuldukları sırayla. Tek bir tür, seçim yapılmadan, düğmeye basılınca üretilir.

> What the file is called, without the ending its kind adds.
Dosyanın adı, türünün eklediği uzantı olmadan.

> How many pixels a PNG has to each dp of the chart: two is twice as sharp as a screen that has one. An SVG and a PDF are as large as the chart is in dp, and sharp at any size.
Bir PNG'nin, grafiğin her dp'si için kaç pikseli olduğu: iki, dp başına bir pikseli olan ekranın iki katı keskindir. Bir SVG ve bir PDF grafiğin dp olarak boyutundadır ve her boyutta keskindir.

> What the file's picture stands on. Unspecified, the theme's `background`: a chart has no fill of its own, and its words are written to be read on the theme's grounds. `Color.Transparent` leaves the picture with nothing under it.
Dosyadaki resmin üstünde durduğu şey. Belirtilmezse temanın `background`'u: bir grafiğin kendi dolgusu yoktur ve yazıları temanın zeminlerinde okunmak üzere yazılır. `Color.Transparent` resmin altında hiçbir şey bırakmaz.

> The room the picture leaves around the chart on every side, in its `background`: a chart's own box ends where its words do, and a picture cut there has them at its very edge. 12dp unless given.
Resmin grafiğin çevresinde, her yanında ve `background`'unda bıraktığı pay: bir grafiğin kendi kutusu yazılarının bittiği yerde biter, ve orada kesilen bir resimde yazılar tam kenarda durur. Verilmezse 12dp.

> Handed the file once it is made.
Dosya üretilince ona verilir.

> A kind of file a chart is taken out of the app as.
Bir grafiğin uygulamadan çıkarıldığı dosya türü.

> A picture of pixels: what every app shows, and no sharper than it was made.
Piksellerden bir resim: her uygulamanın gösterdiği, ve üretildiğinden keskin olmayan şey.

> A picture of lines and shapes, sharp at any size: what a browser and a drawing program open.
Çizgilerden ve şekillerden bir resim, her boyutta keskin: bir tarayıcının ve bir çizim programının açtığı şey.

> A page of lines and shapes, sharp at any size: what is printed and put into a report.
Çizgilerden ve şekillerden bir sayfa, her boyutta keskin: yazdırılan ve bir rapora konan şey.

> A chart as a file.
Dosya olarak bir grafik.

> The file's name, with the ending of its kind: `revenue.svg`.
Dosyanın adı, türünün uzantısıyla: `revenue.svg`.

> Its type as the web names types: `image/png`, `image/svg+xml` or `application/pdf`.
Türü, web'in türleri adlandırdığı gibi: `image/png`, `image/svg+xml` ya da `application/pdf`.

> Its kind.
Dosyanın türü.

> What is in it. An SVG is text, in UTF-8.
İçindekiler. Bir SVG, UTF-8 ile yazılmış metindir.

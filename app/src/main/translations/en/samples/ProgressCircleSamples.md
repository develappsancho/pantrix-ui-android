# samples/ProgressCircleSamples.kt

> Bir bütünün payı
A share of a whole

> En yalın hâli: yüzde yetmiş ikisi tamamlanmış bir iş. `max` verilmezse yüzdür.
At its plainest: a piece of work seventy-two per cent done. `max` is a hundred where it is not given.

> "Yüklenen"
"Uploaded"

> "Kurulum"
"Set-up"

> "Geri"
"Back"

> "İleri"
"Next"

> "Küçük"
"Small"

> "Orta"
"Medium"

> "Büyük"
"Large"

> "Kota"
"Quota"

> "yuklenen"
"uploaded"

> Ortasında payıyla
With its share in the middle

> Pay halkanın ortasına yazılı ve düğmelerle değişiyor: halka yeni değere gider. Ortadaki yazı ekran okuyucudan gizli (`clearAndSetSemantics`): payı halkanın kendisi söylüyor.
The share is written in the middle of the ring and changes with the buttons: the ring goes to the new value. The writing in the middle is hidden from the screen reader (`clearAndSetSemantics`): the ring itself says the share.

> Boyutlar
Sizes

> Üç boy, `ProgressCircleStyle` ile: bir satırın içinde küçük, bir kartta orta, bir özetin başında büyük. Halkanın kalınlığı da boyuyla birlikte verilir.
Three sizes, with `ProgressCircleStyle`: small in a row, medium on a card, large at the head of a summary. The ring's thickness is given with its size.

> Renkler
Colours

> Halkanın rengi neyi gösterdiğini söyleyebilir: az kalan kota uyarı renginde, dolan kota tehlike renginde. Dolu bir yüzeyin üstünde renk verilmeyen halka, yüzeyin içerik rengiyle çizilir.
The ring's colour can say what it shows: a quota that is running low in the warning colour, one that is full in the danger colour. On a filled surface a ring that is given no colour is drawn in the surface's content colour.

> Dışa aktarma
Export

> `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet" onu Android'in yeni belge penceresiyle kaydettirir.
`export = ChartExport(...)` puts an export button over the chart: press it and choose the kind (PNG, SVG or PDF). The chart makes the file and hands it to `onExport`; below, its name and size show, and a PNG's picture, and "Save the file" has it saved through Android's window for a new document.

> Dosyada halka dolduğu kadarıyla çizilir; ortasına `content` ile konan dosyaya çıkmaz. `export` `content`'ten önce gelir: sondaki lambda yine ortadaki içeriktir.
The file draws the ring as far as it is filled; what stands in it by `content` is not in the file. `export` comes before `content`: the trailing lambda is still what stands in the middle.

> Bir iş ilerledikçe dolan bir halka: bir yüklemenin ne kadarının gittiği, bir kurulumun kaç adımının geride kaldığı, bir kotanın ne kadarının kullanıldığı. Sonu bilinen bir bütünün payını gösterir; sonu bilinmeyen iş için spinner vardır.
A ring that fills as a piece of work goes on: how much of an upload has gone, how many steps of a set-up are behind, how much of a quota is used. It shows a share of a whole whose end is known; for work whose end is not known there is the spinner.

> **Değer.** Halka saat on ikiden başlar ve saat yönünde, `value`'nun `max`'e oranı kadar dolar; bütünü soluk bir halka gösterir. Sıfırın altındaki değer sıfır, `max`'i aşan değer bütündür.
**Value.** The ring starts at twelve o'clock and fills clockwise by `value` over `max`; a faint ring shows the whole. A value under nought is nought, and one past `max` is the whole.

> **Ortası.** `content` halkanın ortasında durur: pay bir sayı olarak, bir ikon.
**Middle.** `content` stands in the middle of the ring: the share as a number, an icon.

> **Renk.** Halka `color` ile, verilmezse durduğu yerin içerik rengiyle (dolu bir kartın üstünde olduğu gibi), o da yoksa birincil renkle çizilir; izi aynı rengin soluk bir payıdır (`trackColor` başka söylemedikçe).
**Colour.** The ring is drawn in `color`, or else in the content colour of where it stands (as on a filled card), or else in the primary colour; its track is a faint share of the same colour (unless `trackColor` says otherwise).

> **Ölçüler.** `ProgressCircleStyle` halkanın boyunu ve kalınlığını verir; modifier'daki bir boyut da halkanındır.
**Sizes.** `ProgressCircleStyle` gives the ring's size and thickness; a size on the modifier is the ring's too.

> **Hareket.** Değer değişince halka yeni değere gider; Android animasyonları kaldırmışsa gitmez, orada olur.
**Motion.** When the value changes the ring goes to the new value; where Android has removed animations it does not go, it is there.

> **Ekran okuyucu.** Adı `contentDescription` olan ve ulaştığı payı söyleyen bir ilerleme çubuğudur. Ortasına yazılan sayı da okunur; payı zaten duyan TalkBack'ten gizlenmesi iyidir.
**Screen reader.** It is a progress bar whose name is `contentDescription` and which says the share it has reached. A number written in its middle is read too; it is better hidden from TalkBack, which already hears the share.

> **Yön.** Halka sağdan sola okunan dilde de saat yönünde dolar.
**Direction.** The ring fills clockwise in a language read from right to left too.

> **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
**Export.** `export` puts a button over the chart: the chart is made, as it is on the screen and without the part that is pointed at or its tooltip, into a PNG, an SVG or a PDF file and handed to the app.

> **Otomasyon.** `ProgressCircle_<tagKey>`.
**Automation.** `ProgressCircle_<tagKey>`.

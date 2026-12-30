# samples/StatusTrackerSamples.kt

> Bir hizmetin günleri
The days of a service

> Bir hizmetin son otuz günü: yeşil günlerde ayakta, sarı günlerde yavaş, kırmızı günde kesik; gri günün kaydı yok.
The last thirty days of a service: up on the green days, slow on the yellow ones, down on the red one; the grey day has no record.

> Bir bloğa dokun: günün adı sıranın altına yazılır ve öteki günler solar. Klavyede oklar günden güne gider.
Touch a block: the day's name is written under the row and the other days fade. On the keyboard the arrows go from day to day.

> "Son otuz günün durumu"
"Status of the last thirty days"

> "${day + 1}. gün: 24 yerden $places dolu"
"Day ${day + 1}: $places of 24 places taken"

> "Gelecek iki haftanın doluluğu"
"The next two weeks' places"

> "Bu hafta"
"This week"

> "Gelecek hafta"
"Next week"

> "Son iki haftanın durumu"
"Status of the last two weeks"

> "son-otuz-gun"
"last-thirty-days"

> "${index + 1}. gün"
"Day ${index + 1}"

> "$day: Yavaş"
"$day: Slow"

> "$day: Kesinti"
"$day: Outage"

> "$day: Kayıt yok"
"$day: No record"

> "$day: Sorunsuz"
"$day: No problems"

> Bir bloğa basmak
Pressing a block

> `onSelect`, basılan bloğun yerini verir: bir güne bas ya da klavyeyle bir güne gidip Enter'a bas, kartın altındaki satır basılanı yazar. Burada alttaki ad satırı kapalı (`caption = false`).
`onSelect` gives the place of the block that is pressed: press a day, or go to one with the keyboard and press Enter, and the line under the card writes what was pressed. The line of the name under the row is off here (`caption = false`).

> Yarısı dolu günler ve gösterilen hafta
Days half full, and the week on show

> Gelecek iki haftanın doluluğu: her blok, o gün ne kadar doluysa o kadar yeşildir (`fraction`), boş günler kılavuz renginde. Alttaki çizgi gösterilen haftadır (`highlighted`): düğmelerle haftayı değiştir, çizgi onunla gider.
How full the next two weeks are: each block is green as far up as its day is full (`fraction`), and empty days are in the grid's colour. The line under them is the week on show (`highlighted`): change the week with the buttons, and the line goes with it.

> Kendi ölçülerin
Your own sizes

> Bir sıranın kendi ölçüleri: bloklar daha yüksek (`trackerHeight`), araları daha açık (`barGap`) ve köşeleri keskin (`barRadius`). Verilmeyen alan temanınki kalır.
A row's own sizes: taller blocks (`trackerHeight`), wider gaps between them (`barGap`) and sharp corners (`barRadius`). A field that is not given stays the theme's.

> Dışa aktarma
Export

> `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet" onu Android'in yeni belge penceresiyle kaydettirir.
`export = ChartExport(...)` puts an export button over the chart: press it and choose the kind (PNG, SVG or PDF). The chart makes the file and hands it to `onExport`; below, its name and size show, and a PNG's picture, and "Save the file" has it saved through Android's window for a new document.

> Dosyada blokların satırı durur; altındaki, gösterilen bloğun adını yazan satır dosyada yoktur.
The file has the row of blocks; the line under it, which names the block that is pointed at, is not in it.

> Bir dizi adım, bir sıra blok olarak: her blok, o adımda olanın renginde. Bir hizmetin ayakta olduğu günler, geçen derlemeler: kötü olanların nerede olduğu bir bakışta görülür, hangileri olduğu dokunulunca okunur.
A run of steps as a row of blocks: each block in the colour of what was the case at that step. The days a service was up, the builds that passed: where the bad ones are is seen at a glance, and which they are is read with a touch.

> Her `StatusBlock` bir ad ve bir renktir. Bloklar satırın başından yan yana dizilir ve her biri genişlikten eşit pay alır. Rengi verilmeyen blok grafiğin kılavuz renginde çizilir: hakkında bir şey bilinmeyen adım.
Each `StatusBlock` is a name and a colour. The blocks are set side by side from the start of the line, each with an even share of the width. A block that is given no colour is drawn in the colour of the chart's grid: a step of which nothing is known.

> **Gösterilen blok.** Dokunulan bloğun ya da bir farenin altındakinin adı, renginin yanında, sıranın altına yazılır; ötekiler soluk çizilir. Gösterilen bloğa yeniden dokunmak onu bırakır.
**The block pointed at.** The name of the block that is touched, or of the one under a mouse, is written under the row beside its colour; the others are drawn faint. Another touch on the block that is pointed at lets go of it.

> **Alttaki satır.** `caption` kapatılırsa ad yazılmaz. Satırın yeri, bir blok gösterilse de gösterilmese de tutulur: sıra yerinden oynamaz.
**The line under the row.** With `caption` off the name is not written. The line's room is kept whether a block is pointed at or not: the row does not move.

> **Yarısı dolu.** `StatusBlock`'un `fraction`'ı bloğun ne kadarının kendi renginde olduğudur, altından yukarı; kalanı kılavuz rengindedir. Ne kadar olduğunu adı da söyler: ekran okuyucu yalnızca onu duyar.
**Half full.** `StatusBlock`'s `fraction` is how much of the block is in its own colour, from its foot up; the rest is in the grid's colour. Its name says how much too: a screen reader hears only that.

> **İşaretli aralık.** `highlighted` verilen aralığın bloklarının altına bir çizgi çizer: ekranda gösterilen günler gibi. Gösterilen bloktan bağımsızdır; ekran okuyucu o blokların seçili olduğunu söyler.
**A marked range.** `highlighted` draws a line under the blocks of the range it is given: the days on show, for one. It has nothing to do with the block that is pointed at; a screen reader says that those blocks are selected.

> **Klavye.** Takılı bir klavyede sıra Tab için tek duraktır: oklar bloktan bloğa gider ve uçlarda durur, Home ve End ilk ve son bloğa gider, Escape bırakır, Enter ve boşluk gösterilen bloğa basar.
**Keyboard.** On a keyboard plugged in the row is one stop for Tab: the arrows go from block to block and stop at the ends, Home and End go to the first and the last block, Escape lets go, Enter and Space press the block that is pointed at.

> **Basmak.** `onSelect`, basılan bloğun sıfırdan sayılan yerini verir.
**Pressing.** `onSelect` gives the place of the block that is pressed, counted from nought.

> **Durum.** Gösterilen blok `ChartState`'te, `x`'i bloğun yeri olan bir seçim olarak durur.
**State.** The block that is pointed at is kept in `ChartState`, as a selection whose `x` is the block's place.

> **Ekran okuyucu.** Sıra `description`'ını, ardından her bloğu adıyla söyler. İki yüzden çok bloğu olan sıra yalnızca açıklamasıyla anlatılır.
**Screen reader.** The row says its `description`, then each block by its name. A row of more than two hundred blocks is told by its description alone.

> **Yön.** Sağdan sola okunan dilde ilk blok sağda durur ve oklar gösterdikleri yöne gider.
**Direction.** In a language read from right to left the first block stands at the right, and the arrows go the way they point.

> **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
**Export.** `export` puts a button over the chart: the chart is made, as it is on the screen and without the part that is pointed at or its tooltip, into a PNG, an SVG or a PDF file and handed to the app.

> **Otomasyon.** `StatusTracker_<tagKey>`; sıra `.Blocks`, bloklar `.Block_<sıra>`, alttaki satır `.Caption`.
**Automation.** `StatusTracker_<tagKey>`; the row `.Blocks`, the blocks `.Block_<number>`, the line under the row `.Caption`.

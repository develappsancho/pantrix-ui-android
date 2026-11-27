# components/elements/filedrop/FileDropStyle.kt

> `PantrixFileDrop`'s geometry: the zone, its dashed edge and what stands in it.
`PantrixFileDrop`'un geometrisi: bölge, kesik kenarı ve içinde duranlar.

> Android has no drop zone of its own. The zone is tall enough to be a target from across a screen, for a thumb that presses it; its corners are a card's, and its edge is dashed: a solid edge reads as a card, a dashed one as a place to put something.
Android'in kendi bırakma bölgesi yoktur. Bölge, ekranın öbür ucundan hedef olacak kadar yüksektir, ona basan bir başparmak için. Köşeleri bir kartınkidir, kenarı kesiklidir: düz bir kenar kart gibi, kesik bir kenar bir şey konacak yer gibi okunur.

> The least height, the room inside, the gaps and the dashes' gaps follow the density. The edge's width, the dashes' length, the corners and the icon do not.
En az yükseklik, içteki boşluk, aralar ve kesiklerin arası yoğunluğa uyar. Kenarın kalınlığı, kesiklerin uzunluğu, köşeler ve ikon uymaz.

> The zone's corners: a step of the brand's shape scale, or a fixed shape.
Bölgenin köşeleri: markanın şekil ölçeğinden bir basamak ya da sabit bir şekil.

> The least height of the zone. A larger type makes it taller.
Bölgenin en az yüksekliği. Daha büyük bir yazı onu yükseltir.

> The room between the zone's edge and what stands in it.
Bölgenin kenarı ile içinde duranlar arasındaki boşluk.

> The width of the dashed edge.
Kesik kenarın kalınlığı.

> The length of each of the edge's dashes.
Kenarın her bir kesiğinin uzunluğu.

> The room between two dashes.
İki kesik arasındaki boşluk.

> The width and height of the icon over the zone's words.
Bölgenin sözlerinin üstündeki ikonun genişliği ve yüksekliği.

> Between the icon and the words, and between the two lines of words.
İkon ile sözler arasında ve iki söz satırı arasında.

> What a `PantrixFileDrop` is painted with, in place of the theme's colours: a colour that is set is used, and one that is left out stays the theme's.
Bir `PantrixFileDrop`'un temanın renkleri yerine boyandığı renkler: verilen renk kullanılır, verilmeyen temanın kalır.

> A `container` given here that is one of the theme's role colours brings the colour the theme pairs with it for what is written in the zone, unless `content` is given too, and an `overContainer` brings its pair for the zone something is dragged over, unless `overContent` is given. A fill no role has does not: what reads on it is the caller's to give.
Burada verilen ve temanın rol renklerinden biri olan bir `container`, `content` da verilmedikçe bölgede yazılan için temanın onunla eşlediği rengi getirir; bir `overContainer` da `overContent` verilmedikçe üstünde bir şey sürüklenen bölge için kendi eşini getirir. Hiçbir rolün olmayan bir dolgu getirmez: onun üstünde okunanı vermek çağıranındır.

> The zone's fill. The theme's `surface`.
Bölgenin dolgusu. Temanın `surface`'ı.

> The zone's first line and its icon. The theme's `textPrimary`, or the colour a role's fill given as `container` gives what stands on it.
Bölgenin ilk satırı ve ikonu. Temanın `textPrimary`'si ya da `container` olarak verilen bir rol dolgusunun üstünde durana verdiği renk.

> The second line, the press that opens the picker, as a link is. The primary role's `color` on the theme's own grounds, and `content` on another fill.
İkinci satır, seçiciyi açan basış, bir bağlantı gibi. Temanın kendi zeminlerinde birincil rolün `color`'ı, başka bir dolguda `content`.

> The dashed edge. The theme's `border`, `borderHover` under a pointer, on its own grounds; a share of `content` on another fill, as a line on a fill is.
Kesik kenar. Temanın kendi zeminlerinde `border`'ı, işaretçinin altında `borderHover`'ı; başka bir dolguda, bir dolgu üstündeki çizgi gibi `content`'in bir payı.

> The zone's fill while something is dragged over it. The primary role's `container`.
Üstünde bir şey sürüklenirken bölgenin dolgusu. Birincil rolün `container`'ı.

> What is written in it then. The primary role's `onContainer`.
O sırada içinde yazılan. Birincil rolün `onContainer`'ı.

> The edge then. The primary role's `color`.
O sıradaki kenar. Birincil rolün `color`'ı.

> The edge and the supporting text of a zone that shows an error. The danger role's `color`.
Hata gösteren bir bölgenin kenarı ve yardım metni. Tehlike rolünün `color`'ı.

> The supporting text under the zone. The theme's `textSecondary`.
Bölgenin altındaki yardım metni. Temanın `textSecondary`'si.

> `PantrixFileItem`'s geometry: a row for a file the app took, with its icon, its name and size, and the button that takes it away.
`PantrixFileItem`'ın geometrisi: uygulamanın aldığı bir dosya için ikonu, adı ve boyutu ve onu kaldıran düğmesiyle bir satır.

> The row is a list's row on a phone: 56dp tall, where a thumb presses its button. Its corners and its edge are a card's, a step lower than the zone's.
Satır, bir başparmağın düğmesine bastığı telefonda bir listenin satırıdır: 56dp yüksekliğinde. Köşeleri ve kenarı bir kartınkidir, bölgeninkinden bir basamak aşağı.

> The least height, the room inside, the gap and the progress bar's height follow the density. The edge's width, the corners and the icon do not.
En az yükseklik, içteki boşluk, ara ve ilerleme çubuğunun yüksekliği yoğunluğa uyar. Kenarın kalınlığı, köşeler ve ikon uymaz.

> The row's corners.
Satırın köşeleri.

> The least height of the row. A larger type, a progress bar or an error makes it taller.
Satırın en az yüksekliği. Daha büyük bir yazı, bir ilerleme çubuğu ya da bir hata onu yükseltir.

> The room between the row's sides and what it holds.
Satırın yanları ile tuttukları arasındaki boşluk.

> The room above and below what it holds.
Tuttuklarının üstündeki ve altındaki boşluk.

> The width of the row's edge.
Satırın kenarının kalınlığı.

> The width and height of the file's icon.
Dosyanın ikonunun genişliği ve yüksekliği.

> Between the icon, the words and the button, and between the words and the progress bar.
İkon, sözler ve düğme arasında; sözler ile ilerleme çubuğu arasında.

> The height of the progress bar under the words.
Sözlerin altındaki ilerleme çubuğunun yüksekliği.

# components/date/datepicker/DatePickerStyle.kt

> `PantrixDatePicker`'s geometry: the room of a day, the round mark a chosen day is drawn in, and the room around the month.
`PantrixDatePicker`'ın geometrisi: bir günün yeri, seçili bir günün çizildiği yuvarlak işaret ve ayın çevresindeki boşluk.

> A day's room is as wide as a column of the week and as tall as a row of it, and the days touch: a press anywhere in the room is the day's. It is Android's least touch target, 48dp, so that a month is seven targets wide, 360dp across as a Material calendar is. A place too narrow for the month makes every day's room narrower, and its mark with it, by the same share. A calendar given more width than that, as a sheet gives it with `Modifier.fillMaxWidth()`, widens its columns to fill it, up to `maxCellWidth`, and stands in the middle of what is left; its rows and its marks keep their size.
Bir günün yeri haftanın bir sütunu kadar geniş, bir satırı kadar yüksektir ve günler birbirine değer: yerin herhangi bir noktasına basmak o günündür. Android'in en küçük dokunma hedefi kadardır, 48dp; böylece bir ay yedi hedef genişliğindedir, bir Material takvimi gibi 360dp. Aya dar gelen bir yer her günün yerini, işaretiyle birlikte, aynı oranda daraltır. Bundan geniş bir yer verilen takvim, örneğin bir sheet'te `Modifier.fillMaxWidth()` ile, sütunlarını `maxCellWidth`'e kadar genişleterek o yeri doldurur ve artanın ortasında durur; satırları ve işaretleri boylarını korur.

> The room around the month and the gap under its title follow the density; a day's room, its widest and its mark do not, as a touch target does not.
Ayın çevresindeki boşluk ve başlığın altındaki ara yoğunluğa uyar; bir dokunma hedefi gibi günün yeri, en geniş hâli ve işareti uymaz.

> The width and the height of a day's room: the column and the row. The title and the year's rooms are as tall.
Bir günün yerinin genişliği ve yüksekliği: sütun ve satır. Başlık ve yılların yerleri de bu yükseklikte.

> The width and the height of the round mark a chosen day, today and the day under a pointer are drawn in, in the middle of its room. A stretch of days is a band as tall.
Seçili günün, bugünün ve işaretçinin altındaki günün çizildiği, yerinin ortasındaki yuvarlak işaretin genişliği ve yüksekliği. Bir gün aralığı bu yükseklikte bir şerittir.

> The room between the calendar's edge and what it holds.
Takvimin kenarı ile içindekiler arasındaki boşluk.

> Between the title and the days of the week over the month.
Başlık ile ayın üstündeki haftanın günleri arasındaki ara.

> The widest a column grows to where the calendar is given more width than seven days' rooms: half as wide again as `cellSize`.
Takvime yedi günün yerinden geniş bir yer verildiğinde bir sütunun genişleyebileceği en büyük genişlik: `cellSize`'ın bir buçuk katı.

> What a `PantrixDatePicker` is painted with, in place of the theme's colours: a colour that is set is used, and one that is left out stays the theme's.
Bir `PantrixDatePicker`'ın temanın renkleri yerine boyandığı renkler: verilen renk kullanılır, verilmeyen temanın kalır.

> A `selectedContainer` given here that is one of the theme's role colours brings the colour the theme pairs with it for the chosen day's number, unless `selectedContent` is given too, and a `rangeContainer` brings its pair for the days of a stretch, unless `rangeContent` is given. A fill no role has does not: what reads on it is the caller's to give.
Burada verilen `selectedContainer` temanın rol renklerinden biriyse seçili günün sayısı için temanın onunla eşlediği renk de gelir, `selectedContent` ayrıca verilmedikçe. `rangeContainer` da bir aralığın günleri için eşlenik rengini getirir, `rangeContent` verilmedikçe. Hiçbir rolde olmayan bir dolgu bunu getirmez: üstünde okunan rengi çağıran verir.

> The calendar paints no ground of its own: it stands on what is under it, a popover's, a dialog's, a sheet's or a page's, and its words are the theme's for its grounds.
Takvim kendi zeminini boyamaz: altındakinin, bir popover'ın, bir dialog'un, bir sheet'in ya da bir sayfanın üstünde durur; yazıları temanın kendi zeminleri için olan renklerdir.

> The days' numbers, the title and the arrows. The theme's `textPrimary`.
Günlerin sayıları, başlık ve oklar. Temanın `textPrimary`'si.

> The days of the week over the columns. The theme's `textSecondary`.
Sütunların üstündeki haftanın günleri. Temanın `textSecondary`'si.

> The round mark of a chosen day, and of a stretch's first and last. The primary role's `color`.
Seçili günün ve bir aralığın ilk ve son gününün yuvarlak işareti. `primary` rolünün `color`'ı.

> The number on it. The primary role's `onColor`, or the colour a role's fill given as `selectedContainer` gives what stands on it.
Üstündeki sayı. `primary` rolünün `onColor`'ı, ya da `selectedContainer` olarak verilen bir rol dolgusunun üstünde duran için verdiği renk.

> The band under the days between a stretch's first and last. The primary role's `container`. While the last is being chosen under a pointer, the band to the day under it is drawn in half of it.
Bir aralığın ilk ve son günü arasındaki günlerin altındaki şerit. `primary` rolünün `container`'ı. Son gün işaretçiyle seçilirken altındaki güne kadar olan şerit bu rengin yarısıyla çizilir.

> The numbers on the band. The primary role's `onContainer`.
Şeridin üstündeki sayılar. `primary` rolünün `onContainer`'ı.

> The ring around today, and its number. The primary role's `color`.
Bugünün çevresindeki halka ve sayısı. `primary` rolünün `color`'ı.

> The round mark under a pointer: which day a press would choose. A share of `content`.
İşaretçinin altındaki yuvarlak işaret: bir basışın hangi günü seçeceği. `content`'in bir payı.

> The numbers of the days that cannot be chosen, and everything of a calendar that takes no choice. The theme's `textDisabled`.
Seçilemeyen günlerin sayıları ve seçim almayan bir takvimin her şeyi. Temanın `textDisabled`'ı.

# components/date/timepicker/TimePickerStyle.kt

> `PantrixTimePicker`'s geometry: the room of a value in a column, the pill a chosen value is drawn in, how wide a column is, and the room around the columns.
`PantrixTimePicker`'ın geometrisi: bir sütundaki bir değerin yeri, seçili bir değerin çizildiği hap, bir sütunun genişliği ve sütunların çevresindeki boşluk.

> A value's room is as wide as its column and as tall as a row, and the rows touch: a press anywhere in the room is the value's. A row is Android's least touch target, 48dp, as a calendar's day is. A column shows five rows and scrolls through the rest.
Bir değerin yeri sütunu kadar geniş, bir satır kadar yüksektir ve satırlar birbirine değer: yerin herhangi bir noktasına basmak o değerindir. Bir satır, takvimdeki bir gün gibi, Android'in en küçük dokunma hedefi kadardır, 48dp. Bir sütun beş satır gösterir, kalanına kayar.

> The room around the columns and the gap under their names follow the density; a row, its pill and a column's width do not, as a touch target does not.
Sütunların çevresindeki boşluk ve adlarının altındaki ara yoğunluğa uyar; bir dokunma hedefi gibi satır, hapı ve sütunun genişliği uymaz.

> The height of a value's room: a row.
Bir değerin yerinin yüksekliği: bir satır.

> The height of the pill a chosen value and the value under a pointer are drawn in, in the middle of its room. It is most of the column wide.
Seçili değerin ve işaretçinin altındaki değerin çizildiği, yerinin ortasındaki hapın yüksekliği. Sütunun çoğu kadar geniştir.

> The width of a column of values.
Bir değer sütununun genişliği.

> The room between the picker's edge and its columns.
Seçicinin kenarı ile sütunları arasındaki boşluk.

> Between the columns' names and their values.
Sütunların adları ile değerleri arasındaki ara.

> What a `PantrixTimePicker` is painted with, in place of the theme's colours: a colour that is set is used, and one that is left out stays the theme's.
Bir `PantrixTimePicker`'ın temanın renkleri yerine boyandığı renkler: verilen renk kullanılır, verilmeyen temanın kalır.

> A `selectedContainer` given here that is one of the theme's role colours brings the colour the theme pairs with it for the chosen value's number, unless `selectedContent` is given too. A fill no role has does not: what reads on it is the caller's to give.
Burada verilen `selectedContainer` temanın rol renklerinden biriyse, `selectedContent` de verilmedikçe, seçili değerin sayısı için temanın onunla eşlediği rengi getirir. Hiçbir rolün olmayan bir dolgu getirmez: üstünde okunacak rengi çağıran verir.

> The picker paints no ground of its own: it stands on what is under it, a popover's, a dialog's, a sheet's or a page's.
Seçici kendi zeminini boyamaz: altındakinin üstünde durur, bir popover'ın, dialog'un, sheet'in ya da sayfanın.

> The values' numbers and the mark between the hours and the minutes. The theme's `textPrimary`.
Değerlerin sayıları ve saatler ile dakikalar arasındaki işaret. Temanın `textPrimary`'si.

> The columns' names over them. The theme's `textSecondary`.
Sütunların üstlerindeki adları. Temanın `textSecondary`'si.

> The pill of a chosen value. The primary role's `color`.
Seçili bir değerin hapı. Birincil rolün `color`'ı.

> The number on it. The primary role's `onColor`, or the colour a role's fill given as `selectedContainer` gives what stands on it.
Üstündeki sayı. Birincil rolün `onColor`'ı ya da `selectedContainer` olarak verilen bir rol dolgusunun üstündekine verdiği renk.

> The pill under a pointer: which value a press would choose. A share of `content`.
İşaretçinin altındaki hap: bir basışın hangi değeri seçeceği. `content`'in bir payı.

> The values that cannot be chosen, and everything of a picker that takes no choice. The theme's `textDisabled`.
Seçilemeyen değerler ve seçim almayan bir seçicinin her şeyi. Temanın `textDisabled`'ı.

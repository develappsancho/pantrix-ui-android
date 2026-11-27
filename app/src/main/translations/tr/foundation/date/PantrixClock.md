# foundation/date/PantrixClock.kt

> Where a screen reads the time: the moment it is now, and how far the clock it is shown by is ahead of UTC at a moment. `rememberToday` reads the day from it, the time field the hour its picker opens at, the elastic date picker its ranges and a chart its moments. `System` is the device's; a test or a preview gives one of its own through `LocalPantrixClock`, to see a screen on a day and at an hour it chooses.
Bir ekranın zamanı okuduğu yer: şu anki an ve ekranın gösterildiği saatin bir anda UTC'den ne kadar ileride olduğu. `rememberToday` günü, saat alanı seçicisinin açıldığı saati, elastic date picker aralıklarını ve bir grafik anlarını ondan okur. `System` cihazınkidir; bir test ya da önizleme, bir ekranı seçtiği bir günde ve bir saatte görmek için `LocalPantrixClock` ile kendi saatini verir.

> what the moment is now.
şu anki anın ne olduğu.

> how far the clock is ahead of UTC at a moment: three hours in Istanbul, less than nought west of Greenwich, and summer time where it is kept.
saatin bir anda UTC'den ne kadar ileride olduğu: İstanbul'da üç saat, Greenwich'in batısında sıfırdan az; yaz saatinin uygulandığı yerde yaz saati dahil.

> The day this clock shows now.
Bu saatin şu an gösterdiği gün.

> The time this clock shows now, to the second.
Bu saatin şu an gösterdiği saat, saniyesiyle.

> The device's clock, in the device's time zone.
Cihazın saati, cihazın saat diliminde.

> The clock the screen is read by: `PantrixClock.System` unless a test or a preview gives another.
Ekranın okunduğu saat: bir test ya da önizleme başkasını vermedikçe `PantrixClock.System`.

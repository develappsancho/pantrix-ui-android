# components/date/datepicker/DatePicker.kt

> A calendar to choose a day or a stretch of days from, a month at a time, with the days that cannot be chosen drawn faint and a grid of years to turn it far.
Bir günün ya da bir gün aralığının seçildiği, ay ay ilerleyen bir takvim; seçilemeyen günler soluk çizilir, uzağa gitmek için bir yıl ızgarası vardır.

> calendar, date selector, date range, month view, day picker
takvim, tarih seçici, tarih aralığı, ay görünümü, gün seçici

> A calendar to choose a day from, a month at a time: the month's title between the arrows that turn it, the days of the week over its columns, and its days.
Ay ay gezilen ve bir gün seçtiren bir takvim: ayın başlığı ve iki yanında ayı çeviren oklar, sütunların üstünde haftanın günleri, bir de ayın günleri.

> The calendar is the choice itself, and stands where it is put: in the page, or in a `PantrixPopover`, a `PantrixDialog` or a `PantrixSheet` that a button or a field opens. It paints no ground of its own and holds nothing of the choice: `selected` is the caller's, and a press on a day hands it to `onSelect`. What it keeps is the month on show, which starts at the chosen day's, or today's, and goes to the chosen day's month when the caller chooses one that is not on show.
Takvim seçimin kendisidir ve konduğu yerde durur: sayfada ya da bir düğmenin veya bir alanın açtığı bir `PantrixPopover`, `PantrixDialog` ya da `PantrixSheet` içinde. Kendi zeminini boyamaz ve seçimden bir şey tutmaz: `selected` çağıranındır, bir güne basmak onu `onSelect`'e verir. Kendisinin tuttuğu yalnızca gösterilen aydır: seçili günün ayından, yoksa bugünün ayından başlar ve çağıran gösterilmeyen bir gün seçince o günün ayına geçer.

> The days a calendar cannot take are drawn faint and cannot be chosen: those before `minDate` and after `maxDate`, which the arrows do not turn to either, and those between that `isDateEnabled` leaves out, a weekend, a day that is full. Pressing the title shows the years in place of the days, and choosing one turns the calendar to the same month of that year.
Takvimin alamadığı günler soluk çizilir ve seçilemez: `minDate`'ten önceki ve `maxDate`'ten sonraki günler (oklar da oralara çevirmez) ve aradakilerden `isDateEnabled`'ın dışarıda bıraktıkları: bir hafta sonu, dolu bir gün. Başlığa basmak günlerin yerine yılları gösterir; bir yıl seçmek takvimi o yılın aynı ayına çevirir.

> The calendar is one stop for Tab, on the chosen day, today or the month's first, and its keys walk the days as a calendar's do: the arrows a day or a week, Page Up and Page Down a month, with Shift a year, Home and End the week's first and last day; Enter and Space choose. A screen reader hears each day in full, with the day of the week, and is told politely when the month changes.
Takvim Tab için tek bir duraktır: seçili günde, bugünde ya da ayın ilk gününde. Tuşları günleri bir takvimin tuşları gibi gezer: oklar bir gün ya da bir hafta, Page Up ve Page Down bir ay, Shift ile bir yıl, Home ve End haftanın ilk ve son günü; Enter ve Space seçer. Ekran okuyucu her günü haftanın günüyle tam duyar ve ay değişince kibarca haber alır.

> Days are `PantrixDate`s, with no library of dates: docs/guide/date-time/DATE_TIME_GUIDE.md turns them into an app's own.
Günler `PantrixDate`'tir, bir tarih kütüphanesi gerekmez: docs/guide/date-time/DATE_TIME_GUIDE.md onları bir uygulamanın kendi türüne çevirir.

> `IllegalArgumentException` where `maxDate` is before `minDate`, or `firstDayOfWeek` is not a day of the week.
`IllegalArgumentException`, `maxDate` `minDate`'ten önceyse ya da `firstDayOfWeek` haftanın bir günü değilse.

> the chosen day, or null while none is.
seçili gün; hiçbiri seçili değilken null.

> handed the day a press chose: one that can be chosen.
bir basışın seçtiği günü alır: seçilebilen bir gün.

> the calendar's modifier. The calendar is seven days wide, and narrower where it is given less room. Given a width, as `Modifier.fillMaxWidth()` gives it the width of a sheet, it fills it: its columns grow as far as `DatePickerStyle.maxCellWidth`, and past that it stands in the middle.
takvimin modifier'ı. Takvim yedi gün genişliğindedir; daha az yer verilen yerde daralır. Bir genişlik verilince, örneğin `Modifier.fillMaxWidth()` ona bir sheet'in genişliğini verince, o genişliği doldurur: sütunları `DatePickerStyle.maxCellWidth`'e kadar genişler, ötesinde takvim ortada durur.

> the first day that can be chosen, or null for none so early.
seçilebilen ilk gün; öyle erken bir sınır yoksa null.

> the last day that can be chosen, or null for none so late.
seçilebilen son gün; öyle geç bir sınır yoksa null.

> whether a day between them can be chosen, or null where every one can.
aradaki bir günün seçilip seçilemeyeceği; hepsi seçilebiliyorsa null.

> the day the weeks start on, as ISO 8601 numbers the days: 1 is Monday and 7 is Sunday. Null is the language's, `PantrixLocale.firstDayOfWeek`: Sunday in English, Monday in Turkish, Saturday in Arabic.
haftaların başladığı gün, ISO 8601'in numaralarıyla: 1 Pazartesi, 7 Pazar. Null dilin gününü, `PantrixLocale.firstDayOfWeek`'i kullanır: İngilizcede Pazar, Türkçede Pazartesi, Arapçada Cumartesi.

> whether a day can be chosen at all. A calendar that takes no choice is drawn faint.
bir günün seçilip seçilemeyeceği. Seçim almayan bir takvim soluk çizilir.

> the day marked as today: by default the one the screen's clock shows (`rememberToday`), which turns at midnight. A test gives a day of its own.
bugün olarak işaretlenen gün: varsayılan, ekranın saatinin gösterdiği gün (`rememberToday`), gece yarısı döner. Bir test kendi gününü verir.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this calendar's own colours: the ones it sets, with the theme's for the rest.
bu takvimin kendi renkleri: verdikleri kullanılır, gerisi temanınkidir.

> the calendar's automation key: it is `DatePicker_<tagKey>`, and its days are `DatePicker_<tagKey>.Day_2026_10_17`.
takvimin otomasyon anahtarı: `DatePicker_<tagKey>` olur, günleri de `DatePicker_<tagKey>.Day_2026_10_17`.

> A calendar to choose a stretch of days from: a stay, a leave, the days a report is of. It is the calendar that chooses a day, pressed twice: its first press chooses the first day of the stretch and its second the last.
Bir gün aralığı seçtiren takvim: bir konaklama, bir izin, bir raporun kapsadığı günler. Bir gün seçtiren takvimin kendisidir, iki kez basılır: ilk basış aralığın ilk gününü, ikincisi son gününü seçer.

> The second press ends the stretch on its day, or on the first day again for a stretch of one day, and `onRangeSelect` is handed the stretch; one before the first day starts the stretch again from there. Between the two presses the first day is the calendar's own, and under a pointer the stretch it would make is drawn lighter. A stretch may run over days that cannot be chosen; its first and its last day are ones that can.
İkinci basış aralığı kendi gününde bitirir (tek günlük bir aralık için yine ilk günde) ve aralık `onRangeSelect`'e verilir; ilk günden önceki bir güne basmak aralığı oradan yeniden başlatır. İki basış arasında ilk gün takvimin kendisinindir; işaretçinin altında, çıkacak aralık daha açık çizilir. Bir aralık seçilemeyen günlerin üstünden geçebilir; ilk ve son günü seçilebilen günlerdir.

> `selectedRange` is the caller's: the calendar draws it with its first and last day marked and a band under the days between, and goes to its first day's month when the caller chooses one of which no day is on show.
`selectedRange` çağıranındır: takvim onu ilk ve son günü işaretli, aradaki günlerin altında bir şeritle çizer; çağıran hiçbir günü gösterilmeyen bir aralık seçince ilk gününün ayına geçer.

> the chosen stretch, or null while none is.
seçili aralık; hiçbiri seçili değilken null.

> handed the stretch two presses chose.
iki basışın seçtiği aralığı alır.

> the calendar's modifier. The calendar is seven days wide, and narrower where it is given less room; given a width, it fills it as far as `DatePickerStyle.maxCellWidth` lets its columns grow.
takvimin modifier'ı. Takvim yedi gün genişliğindedir, daha az yer verilen yerde daralır; bir genişlik verilince, sütunları `DatePickerStyle.maxCellWidth`'e kadar genişleyerek o genişliği doldurur.

> whether a day between them can be the first or the last day of a stretch, or null where every one can.
aradaki bir günün bir aralığın ilk ya da son günü olup olamayacağı; hepsi olabiliyorsa null.

> the day the weeks start on, as ISO 8601 numbers the days: 1 is Monday and 7 is Sunday. Null is the language's, `PantrixLocale.firstDayOfWeek`.
haftaların başladığı gün, ISO 8601'in numaralarıyla: 1 Pazartesi, 7 Pazar. Null dilin gününü, `PantrixLocale.firstDayOfWeek`'i kullanır.

> whether a stretch can be chosen at all. A calendar that takes no choice is drawn faint.
bir aralığın seçilip seçilemeyeceği. Seçim almayan bir takvim soluk çizilir.

> this call's own style: over every enclosing one and under the density.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır.

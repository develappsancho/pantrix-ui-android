# samples/DatePickerSamples.kt

> Popover'da tek gün
One day in a popover

> Bir düğme seçilen günü gösterir ve takvimi altında bir popover'da açar; bir gün seçilince popover kapanır. Bugünden önceki günler seçilemez.
A button shows the chosen day and opens the calendar under it in a popover; choosing a day closes the popover. The days before today cannot be chosen.

> "Teslim tarihi seçin"
"Choose a due date"

> "İzin: ${strings.written(it.start)} – ${strings.written(it.end)}"
"Leave: ${strings.written(it.start)} – ${strings.written(it.end)}"

> "İznin ilk ve son gününü seçin"
"Choose the first and the last day of the leave"

> "Randevu: ${strings.written(it)}"
"Appointment: ${strings.written(it)}"

> "Randevu günü seçin"
"Choose the appointment day"

> "Randevu günü"
"Appointment day"

> "Vazgeç"
"Cancel"

> "Tamam"
"OK"

> "Randevu seçildi"
"Appointment chosen"

> "Doğum günü: ${strings.written(it)}"
"Birthday: ${strings.written(it)}"

> "Doğum gününü seçin"
"Choose the birthday"

> "Doğum günü"
"Birthday"

> "Kiritimati"
"Kiritimati"

> "Pago Pago"
"Pago Pago"

> "Otelde bugün ${strings.written(today)} (${hotel.zone})"
"Today at the hotel: ${strings.written(today)} (${hotel.zone})"

> "Varış: ${strings.written(it)}"
"Arrival: ${strings.written(it)}"

> "Varış gününü seçin"
"Choose the day of arrival"

> "Ekranda bugün ${strings.written(today)}, saat ${strings.clock(now.hour, now.minute)}"
"Today on the screen: ${strings.written(today)}, at ${strings.clock(now.hour, now.minute)}"

> "Seçilebilir"
"Can be chosen"

> "UTC+14"
"UTC+14"

> "UTC-11"
"UTC-11"

> Sayfada hafta içi bir aralık
A weekday stretch in the page

> Sayfada duran bir takvimden bir izin aralığı: yalnızca hafta içi günler uç olabilir, hafta her dilde Pazartesi başlar. Seçilen aralık takvimin altında yazılır.
A stretch of leave from a calendar that stands in the page: only weekdays can be its ends, and the week starts on Monday in every language. The chosen stretch is written under the calendar.

> Dialog'da sınırlı günler
Limited days in a dialog

> Bir dialog'da önümüzdeki otuz günden biri. Takvimdeki seçim bir taslaktır: Tamam onu kabul eder, Vazgeç ya da dialog'un dışına basmak bırakır.
One of the next thirty days, in a dialog. The choice in the calendar is a draft: OK takes it, and Cancel or a press outside the dialog leaves it.

> Sheet'te doğum günü, yıllarla
A birthday in a sheet, with the years

> Bir sheet'te doğum günü: bugünden sonrası seçilemez. Uzak bir yıl başlığa basıp yıllardan seçilir; takvim o yılın aynı ayına döner. Takvim sheet'in genişliğini doldurur (`fillMaxWidth`): sütunları genişler, çok geniş bir sheet'te ortada durur.
A birthday in a sheet: no day after today can be chosen. A year far off is chosen from the years the title opens; the calendar turns to the same month of that year. The calendar fills the sheet's width (`fillMaxWidth`): its columns widen, and in a very wide sheet it stands in the middle.

> Başka bir yerin bugünü
Another place's today

> Takvimin bugünü cihazın saatine göre değil, bir otelin saatine göre: `today` bugünün halkasını verir, `minDate` de onunla seçilebilen ilk günü. Kiritimati (UTC+14) ile Pago Pago (UTC-11) arasında 25 saat vardır, ikisinde her an başka bir gündür: yer değişince halka ve ilk gün bir gün kayar. Verilmezse `today` ekranın saatinin günüdür (`rememberToday()`) ve gece yarısı kendiliğinden döner; bu örnek otelin gününü yer seçilince okur.
The calendar's today by a hotel's clock, not the device's: `today` gives the ring of today, and `minDate` with it the first day that can be chosen. Kiritimati (UTC+14) and Pago Pago (UTC-11) are 25 hours apart, so the two are always on different days: as the place changes, the ring and the first day move by a day. Where `today` is not given it is the day of the screen's clock (`rememberToday()`) and turns by itself at midnight; this example reads the hotel's day as the place is chosen.

> Ekranın saati
The screen's clock

> Bütün bir ekranın saati: `LocalPantrixClock` otelin saatini verir ve içindeki her şey onu okur. Takvime `today` verilmedi; halkası, `rememberToday()` ve saatin kendisi otelin saatindedir. Bir önizleme ya da bir test ekranı böyle bir günde ve bir saatte gösterir: `PantrixClock(clock, utcOffset)` bir `Clock`'u da kendisi alır.
A whole screen's clock: `LocalPantrixClock` gives the hotel's clock, and everything inside it reads it. The calendar is given no `today`; its ring, `rememberToday()` and the time itself are by the hotel's clock. A preview or a test shows a screen on a day and at an hour this way: `PantrixClock(clock, utcOffset)` takes a `Clock` of its own as well.

> Kendi renkleri ve devre dışı
Its own colours and disabled

> Takvimin kendi renkleri ve ölçüsü, bir anahtarla devre dışı. Aralığın uçları başarı renginde, arası onun açık dolgusunda, bugünün halkası uyarı renginde; verilmeyen her renk temanındır. Takvimin kenar boşluğu yok (`padding = 0.dp`): kartın kendi boşluğunda durur. Anahtar kapalıyken takvim soluktur: ne gün seçilir ne ay değişir, seçili aralık yerinde kalır.
The calendar's own colours and measure, and a switch that disables it. The ends of a stretch are in the success colour, the days between in its light fill, and the ring of today in the warning colour; every colour not given is the theme's. The calendar has no padding of its own (`padding = 0.dp`): it stands in the card's. With the switch off the calendar is faint: no day is chosen and the month does not turn, and the chosen stretch stays.

> Ay ay gezilen bir takvimden bir gün ya da bir aralık seçmek. Takvim seçimin kendisidir: sayfada durur ya da bir popover'ın, bir dialog'un, bir sheet'in içine konur. Seçimi tutmaz; seçilen gün `onSelect`'e gelir.
Choosing a day or a stretch of days from a calendar turned a month at a time. The calendar is the choice itself: it stands in the page, or is put in a popover, a dialog or a sheet. It does not keep the choice; the chosen day comes to `onSelect`.

> **Gezinme.** Oklar ayı çevirir; başlığa basınca günlerin yerine yıllar açılır, bir yıl seçilince takvim o yılın aynı ayına döner. Seçilen gün ekranda değilse takvim onun ayına gider.
**Navigation.** The arrows turn the month; pressing the title shows the years in place of the days, and choosing a year turns the calendar to the same month of it. Where the chosen day is not on show, the calendar goes to its month.

> **Seçilemeyen günler.** `minDate` ve `maxDate` dışındaki günler ve `isDateEnabled`'ın almadığı günler soluk çizilir ve basılamaz; oklar sınırın ötesine geçmez.
**Days that cannot be chosen.** The days outside `minDate` and `maxDate`, and those `isDateEnabled` leaves out, are drawn faint and cannot be pressed; the arrows do not go past the ends.

> **Aralık.** İlk basış aralığın başını, ikincisi sonunu seçer; baştan önceki bir güne basmak aralığı oradan yeniden başlatır. Uç seçilirken işaretçinin altındaki güne kadar ara açık renkle önizlenir.
**Stretch.** The first press chooses the stretch's first day and the second its last; a press on a day before the first starts the stretch again there. While the last is chosen, the days to the one under the pointer are shown in a lighter colour.

> **Klavye.** Takvim tek bir Tab durağıdır. Oklar bir gün ya da bir hafta, Page Up ve Page Down bir ay, Shift ile bir yıl, Home ve End haftanın ilk ve son günü götürür; Enter ve Boşluk seçer.
**Keyboard.** The calendar is one Tab stop. The arrows walk a day or a week, Page Up and Page Down a month, with Shift a year, Home and End to the week's first and last day; Enter and Space choose.

> **Ekran okuyucu.** Her gün haftanın günüyle tam okunur ("17 Ekim 2026 Cumartesi"); seçili, bugün, aralığın başı, arası ve sonu söylenir. Ay değişince yeni ay kibarca duyurulur.
**Screen reader.** Each day is read in full with the day of the week ("Saturday, October 17, 2026"); chosen, today, and the start, the middle and the end of a stretch are said. When the month changes, the new month is announced politely.

> **Hafta.** Dilin gününden başlar: İngilizcede Pazar, Türkçede Pazartesi, Arapçada Cumartesi; `firstDayOfWeek` ile değişir.
**Week.** It starts on the language's day: Sunday in English, Monday in Turkish, Saturday in Arabic; `firstDayOfWeek` changes it.

> **Bugün.** Halkalı gün ekranın saatinin bugünüdür ve gece yarısı kendiliğinden döner. Ekranın saati `LocalPantrixClock`'tur, varsayılanı cihazınki (`PantrixClock.System`); başka bir yerin günü `today` ile ya da bütün ekran için `LocalPantrixClock` ile verilir.
**Today.** The ringed day is the today of the screen's clock and turns by itself at midnight. The screen's clock is `LocalPantrixClock`, the device's by default (`PantrixClock.System`); another place's day is given by `today`, or for a whole screen by `LocalPantrixClock`.

> **Ölçüler.** Bir günün yeri dokunma hedefi kadardır (48dp). Dar bir yerde günler sığacak kadar küçülür.
**Sizes.** A day's room is as large as the touch target (48dp). In a narrow place the days shrink until they fit.

> **Tarih türü.** Günler `PantrixDate`'tir, tarih kütüphanesi gerekmez. `java.time`'ın `LocalDate`'iyle bir satırda gidip gelir: `PantrixDate(date.year, date.monthValue, date.dayOfMonth)` ve `LocalDate.of(day.year, day.month, day.day)`.
**Date type.** Days are `PantrixDate`s, with no library of dates needed. They go to and from `java.time`'s `LocalDate` in one line: `PantrixDate(date.year, date.monthValue, date.dayOfMonth)` and `LocalDate.of(day.year, day.month, day.day)`.

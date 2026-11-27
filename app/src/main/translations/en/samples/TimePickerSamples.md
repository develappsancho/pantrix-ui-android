# samples/TimePickerSamples.kt

> Popover'da çeyrek saatlik randevu
An appointment on the quarter hour in a popover

> Bir düğme seçilen saati gösterir ve seçiciyi altında bir popover'da açar. Dakikalar çeyrek saat arayla; popover saat ve dakika seçilirken açık kalır, dışına basınca kapanır.
A button shows the chosen time and opens the picker under it in a popover. The minutes are a quarter of an hour apart; the popover stays open while the hour and the minute are chosen, and closes on a press outside it.

> "Randevu saati seçin"
"Choose the appointment time"

> "Arama saati: ${strings.clock(it.hour, it.minute)}"
"Call at: ${strings.clock(it.hour, it.minute)}"

> "Bir arama saati seçin"
"Choose a time for the call"

> "Toplantı zamanı seçin"
"Choose the meeting time"

> "Toplantı: ${strings.date(shown.day, shown.month, shown.year)} "
"Meeting: ${strings.date(shown.day, shown.month, shown.year)} "

> "UTC: $moment"
"UTC: $moment"

> "Toplantı zamanı"
"Meeting time"

> "Vazgeç"
"Cancel"

> "Tamam"
"OK"

> "Toplantı zamanı seçildi"
"Meeting time chosen"

> "24 saat"
"24 hours"

> "12 saat"
"12 hours"

> "Hatırlatma: ${strings.time(it.hour, it.minute, is24Hour = is24Hour)} ($it)"
"Reminder: ${strings.time(it.hour, it.minute, is24Hour = is24Hour)} ($it)"

> "Bir hatırlatma saati seçin"
"Choose a time for the reminder"

> "Vardiya başlangıcı: $clock, ertesi gün"
"Shift starts: $clock, the next day"

> "Vardiya başlangıcı: $clock"
"Shift starts: $clock"

> "Vardiyanın başlangıcını seçin"
"Choose when the shift starts"

> "Seçilebilir"
"Can be chosen"

> Sayfada çalışma saatleri
Working hours on the page

> Sayfada duran bir seçiciden çalışma saatleri içinde bir saat: 09:00 ile 17:30 arası, yarım saat arayla. Dışarıda kalan saatler soluk; seçilen saat altında yazılır.
A time within working hours from a picker on the page: from 09:00 to 17:30, half an hour apart. The times outside them are faint; the chosen time is written under it.

> Dialog'da gün ve saat birlikte
A day and a time together in a dialog

> Bir dialog'da bir toplantının günü ve saati. Saat, yer olduğunda takvimin sağında durur; ikisine yetmeyen bir ekranda, bir telefonda olduğu gibi, takvimin altına iner (`FlowRow`). Takvim 360dp, saat 180dp'dir: stilin 560dp'lik dialog'u ikisine dar gelir, bu dialog en çok 600dp'ye genişler (`DialogStyle(maxWidth)`). Takvimdeki ve saatteki seçim bir taslaktır: Tamam ikisini `PantrixDate.at` ile cihazın saatinde bir ana çevirir; o an UTC olarak da yazılır.
A meeting's day and time in a dialog. Where there is room the time stands to the right of the calendar; on a screen too narrow for the two, as on a phone, it goes under the calendar (`FlowRow`). The calendar is 360dp and the time 180dp: the style's dialog of 560dp is too narrow for the two, and this one grows to 600dp at the most (`DialogStyle(maxWidth)`). What the calendar and the picker show is a draft: OK turns the two into a moment on the device's clock with `PantrixDate.at`; the moment is written in UTC too.

> 12 ya da 24 saat
12 or 24 hours

> Bir hatırlatmanın saati, seçilen saat düzeniyle. `is24Hour` seçicinin şeklini verir: `true` iki sütun (00'dan 23'e, 22:00), `false` saatler 12'den 11'e ve günün yarısının sütunu (10:00 PM). Saat yine 24 saatlik bir `PantrixTime`'dır; yalnızca gösterimi değişir.
A reminder's time by the clock chosen. `is24Hour` gives the picker its shape: `true` two columns (00 to 23, 22:00), `false` the hours from 12 to 11 and a column of the half of the day (10:00 PM). The time is still a `PantrixTime` of 24 hours; only how it is shown changes.

> Gece yarısını geçen saatler
Hours past midnight

> Bir gece vardiyasının başlangıcı: 22:00 ile 06:00 arası, yarım saat arayla. `maxTime` `minTime`'dan önce olduğu için seçilebilen saatler gece yarısını geçer ve saat sütunu 22'den başlar: 22, 23, sonra 00'dan 06'ya, gecenin saatleri bir arada; ötekiler soluk, sütunun sonunda. Gece yarısından sonraki bir saat ertesi güne düşer, altta öyle yazılır.
The start of a night shift: between 22:00 and 06:00, half an hour apart. As `maxTime` is before `minTime`, the hours that can be chosen pass midnight, and the column of the hours starts at 22: 22, 23, then 00 to 06, the night's hours together; the others are faint, at the column's end. An hour after midnight falls on the next day, and the line under it says so.

> Kendi renkleri ve devre dışı
Its own colours and disabled

> Seçicinin kendi renkleri ve ölçüsü, bir anahtarla devre dışı. Seçili saatin dolgusu ve sütunların adları bilgi renginde; verilmeyen her renk temanındır. Seçicinin kenar boşluğu yok (`padding = 0.dp`): kartın kendi boşluğunda durur. Anahtar kapalıyken seçici soluktur ve basılamaz, seçili saat yerinde kalır.
The picker's own colours and measure, and a switch that disables it. The chosen time's fill and the columns' names are in the info colour; every colour not given is the theme's. The picker has no padding of its own (`padding = 0.dp`): it stands in the card's. With the switch off the picker is faint and takes no press, and the chosen time stays.

> Sütunlardan bir saat seçmek: saatler, dakikalar ve 12 saatlik bir saatte günün yarısı. Seçici seçimin kendisidir: sayfada durur ya da bir popover'ın, bir dialog'un, bir sheet'in içine konur. Seçimi tutmaz; seçilen saat `onSelect`'e gelir.
Choosing a time from columns: the hours, the minutes, and by a clock of twelve hours the half of the day. The picker is the choice itself: it stands in the page, or is put in a popover, a dialog or a sheet. It does not hold the choice; the chosen time comes to `onSelect`.

> **Seçim.** Bir değere basmak bütün bir saati verir, öteki sütun olduğu gibi kalır. Henüz seçim yoksa bir saat ilk izinli dakikasıyla, bir dakika ilk izinli saatle gelir. Seçili değer sütunun ortasına kayar.
**Choosing.** A press on a value gives a whole time, and the other column stays as it is. With nothing chosen yet, an hour comes with its first minute that can be chosen, and a minute with the first such hour. The chosen value scrolls to the middle of its column.

> **Seçilemeyen saatler.** `minTime` ve `maxTime` dışındaki dakikalar ve hiçbir dakikası arada kalmayan saatler soluk çizilir ve basılamaz. `maxTime` `minTime`'dan önceyse seçilebilen saatler gece yarısını geçer; 24 saatte saat sütunu `minTime`'ın saatiyle başlar.
**Times that cannot be chosen.** The minutes outside `minTime` and `maxTime`, and the hours none of whose minutes are between them, are drawn faint and cannot be pressed. Where `maxTime` comes before `minTime`, the times that can be chosen run past midnight; by a clock of 24 hours the column of the hours starts at `minTime`'s hour.

> **Dakika adımı.** `minuteStep` dakikaların arasını verir: 15 ile 00, 15, 30 ve 45.
**Minute step.** `minuteStep` sets how far apart the minutes are: with 15, 00, 15, 30 and 45.

> **12 ya da 24 saat.** `is24Hour` seçicinin şeklini verir: `true` iki sütunla 22:00, `false` günün yarısının sütunuyla 10:00 PM (AM/PM, ÖÖ/ÖS, ص/م). Varsayılan her dilde 24 saattir. Ekranda aynı düzenle yazmak için `strings.time(saat, dakika, is24Hour = …)`.
**12 or 24 hours.** `is24Hour` gives the picker its shape: `true` 22:00 with two columns, `false` 10:00 PM with a column of the half of the day (AM/PM, ÖÖ/ÖS, ص/م). It is 24 hours in every language by default. To write the time on a screen by the same clock, `strings.time(hour, minute, is24Hour = …)`.

> **Klavye.** Takılı bir klavyede her sütun bir Tab durağıdır. Oklar bir değer, Page Up ve Page Down altı saat ya da on beş dakika, Home ve End ilk ve son değeri seçer; rakam yazmak o değere atlar ("1" sonra "4" saat 14). ← ve → sütunlar arasında gezer.
**Keyboard.** On a keyboard plugged in each column is one Tab stop. The arrows choose a value on, Page Up and Page Down six hours or fifteen minutes, Home and End the first and the last value; typing digits goes to the value they write ("1" then "4" is hour 14). ← and → move between the columns.

> **TalkBack.** Her sütun adıyla, her değer bir düğme olarak okunur; seçilen saat kibarca duyurulur.
**TalkBack.** Each column is read by its name and each value as a button; the chosen time is announced politely.

> **Ölçüler.** Bir satır Android'in en küçük dokunma hedefi kadardır (48dp), takvimin bir günü gibi. Bir sütun beş satır gösterir ve gerisini kaydırır.
**Sizes.** A row is Android's least touch target (48dp), as a calendar's day is. A column shows five rows and scrolls through the rest.

> **Saat türü.** Saatler `PantrixTime`'dır, tarih kütüphanesi gerekmez. `java.time`'ın `LocalTime`'ıyla bir satırda gidip gelir: `PantrixTime(time.hour, time.minute)` ve `LocalTime.of(at.hour, at.minute)`. Bir gün ve bir saat `PantrixDate.at` ile cihazın saatinde bir an olur.
**Time type.** Times are `PantrixTime`s, with no library of dates needed. They go to and from `java.time`'s `LocalTime` in one line: `PantrixTime(time.hour, time.minute)` and `LocalTime.of(at.hour, at.minute)`. A day and a time become a moment on the device's clock with `PantrixDate.at`.

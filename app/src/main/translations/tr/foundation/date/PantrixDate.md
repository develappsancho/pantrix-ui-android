# foundation/date/PantrixDate.kt

> A day on the calendar: a year, a month and a day of the month, with no time of day and no time zone.
Takvimde bir gün: bir yıl, bir ay ve ayın bir günü; günün saati de saat dilimi de yoktur.

> Pantrix takes no library of dates. A component that spoke one would put it into the API of every app that shows a date, and which one an app uses is not a design system's to choose: this is three numbers, which an app turns into its own type and back in a line, `PantrixDate(date.year, date.monthValue, date.dayOfMonth)` from `java.time`'s `LocalDate` and the same from `kotlinx-datetime`'s. docs/guide/date-time/DATE_TIME_GUIDE.md has the lines for each. It asks for no desugaring of `java.time`, which Android has only from API 26.
Pantrix bir tarih kütüphanesi almaz. Birini kullanan bir bileşen, onu tarih gösteren her uygulamanın API'sine sokardı; bir uygulamanın hangisini kullandığına bir tasarım sistemi karar vermez. Bu tür üç sayıdır, uygulama onu tek satırla kendi türüne çevirir ve geri alır: `java.time`'ın `LocalDate`'inden `PantrixDate(date.year, date.monthValue, date.dayOfMonth)`, `kotlinx-datetime`'ınkinden de aynısı. Her biri için satırlar docs/guide/date-time/DATE_TIME_GUIDE.md'de. Android'in `java.time`'ı ancak API 26'dan itibaren verdiği bir desugaring istemez.

> The calendar is the one in use now, the Gregorian, and is taken back before its start as it is forwards: a year before the first is written as nought, then as less than nought.
Takvim bugün kullanılan miladi takvimdir; başlangıcından öncesine de ileriye uzandığı gibi uzanır: birinci yıldan önceki yıl sıfır, ondan öncekiler sıfırdan küçük yazılır.

> `IllegalArgumentException` where the month or the day is not one of the calendar's.
`IllegalArgumentException`, ay ya da gün takvimdekilerden biri değilse.

> The year, as it is written.
Yıl, yazıldığı gibi.

> The month, 1 for January to 12 for December.
Ay: Ocak için 1, Aralık için 12.

> The day of the month, from 1 to the month's last.
Ayın günü: 1'den ayın son gününe.

> The day of the week this day falls on, as ISO 8601 numbers it: 1 is Monday and 7 is Sunday.
Bu günün haftanın hangi gününe düştüğü, ISO 8601'in numaralarıyla: 1 Pazartesi, 7 Pazar.

> The days from the first of January 1970 to this one: nought on that day, and less than nought before it.
1 Ocak 1970'ten bu güne kadar geçen gün sayısı: o gün sıfır, öncesinde sıfırdan küçük.

> The day `days` after this one, or before it where `days` is less than nought.
Bu günden `days` gün sonraki gün; `days` sıfırdan küçükse önceki.

> The same day `months` months after this one, or before it where `months` is less than nought. Where that month is shorter, its last day: a month after the 31st of January is the last day of February.
`months` ay sonraki aynı gün; `months` sıfırdan küçükse önceki. O ay daha kısaysa ayın son günü: 31 Ocak'tan bir ay sonrası Şubat'ın son günüdür.

> The same day `years` years after this one, or before it: the 29th of February is the 28th in a common year.
`years` yıl sonraki ya da önceki aynı gün: 29 Şubat, artık olmayan bir yılda 28 Şubat olur.

> The moment a clock shows `time` on this day: by default the device's own clock, whose offset from UTC `offsetAt` tells for each moment, as `systemUtcOffset` does, summer time and all.
Bir saatin bu gün `time`'ı gösterdiği an: varsayılan cihazın kendi saatidir; UTC'den farkını her an için `offsetAt` söyler, `systemUtcOffset`'in yaz saatiyle birlikte söylediği gibi.

> Where the clock is put back and shows the time twice, it is the first of the two, as `java.time` takes it. Where it is put forward and never shows the time, it is as far past the hour it skips as the time is into it: half past two on a night that goes from two to three is half past three.
Saat geri alınıp o saati iki kez gösteriyorsa, `java.time`'ın aldığı gibi ikisinden ilkidir. İleri alınıp o saati hiç göstermiyorsa, atladığı saatin o kadar ötesidir: ikiden üçe geçilen bir gecede iki buçuk, üç buçuktur.

> The day `days` days after the first of January 1970, or before it where `days` is less than nought.
1 Ocak 1970'ten `days` gün sonraki gün; `days` sıfırdan küçükse önceki.

> The day a clock `offset` ahead of UTC shows at `moment`: by default the device's own clock, as `systemUtcOffset` tells it.
UTC'den `offset` ileride olan bir saatin `moment` anında gösterdiği gün: varsayılanı cihazın kendi saati, `systemUtcOffset`'in söylediği gibi.

> The day the device's clock shows now. A screen reads `rememberToday` instead: the day the screen's clock shows, asked again at each midnight.
Cihazın saatinin şu an gösterdiği gün. Bir ekran bunun yerine `rememberToday`'i okur: ekranın saatinin gösterdiği gün, her gece yarısı yeniden sorulur.

> The day ISO 8601 writes as `text`: `2026-10-17`, with four digits of year or more and a sign before a year less than nought, as `toString` writes it.
ISO 8601'in `text` olarak yazdığı gün: `2026-10-17`; yıl en az dört haneli, sıfırdan küçük bir yılın önünde işaretiyle, `toString`'in yazdığı gibi.

> `IllegalArgumentException` where `text` is not written so, or is not a day of the calendar.
`IllegalArgumentException`, `text` böyle yazılmamışsa ya da takvimin bir günü değilse.

> How many days the month `month` of `year` has: 28 to 31, the 29th of February in a leap year.
`year` yılının `month` ayının kaç gün olduğu: 28'den 31'e; artık yılda Şubat'ın 29'u da vardır.

> Whether `year` has a 29th of February: every fourth year, but not every hundredth, but every four hundredth.
`year` yılında 29 Şubat olup olmadığı: her dört yılda bir, ama her yüz yılda bir değil, ama her dört yüz yılda bir.

> A stretch of days from `start` to `end`, both of them in it: a stay, a leave, the days a report is of. A stretch of one day starts and ends on it.
`start`'tan `end`'e bir gün aralığı, ikisi de içinde: bir konaklama, bir izin, bir raporun kapsadığı günler. Tek günlük bir aralık o günde başlar ve biter.

> `IllegalArgumentException` where `end` comes before `start`.
`IllegalArgumentException`, `end` `start`'tan önce geliyorsa.

> Whether `date` is one of the stretch's days, its first and its last among them.
`date`'in aralığın günlerinden biri olup olmadığı; ilk ve son günü de bunlara dahildir.

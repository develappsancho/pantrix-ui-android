# foundation/date/PantrixTime.kt

> A time of day: an hour by a clock of twenty-four hours, a minute and a second, with no day and no time zone.
Günün bir saati: 24 saatlik bir saatte bir saat, bir dakika ve bir saniye; günü ve saat dilimi yok.

> As `PantrixDate` is, it is three numbers, which an app turns into its own type and back in a line: `PantrixTime(time.hour, time.minute, time.second)` from `java.time`'s `LocalTime` and the same from `kotlinx-datetime`'s. A day and a time make a moment with `PantrixDate.at`, on the device's clock; docs/guide/date-time/DATE_TIME_GUIDE.md has the lines for each.
`PantrixDate` gibi üç sayıdır; bir uygulama onu tek satırda kendi türüne ve geri çevirir: `java.time`'ın `LocalTime`'ından `PantrixTime(time.hour, time.minute, time.second)`, `kotlinx-datetime`'ınkinden de aynısı. Bir gün ve bir saat `PantrixDate.at` ile cihazın saatinde bir an olur; her biri için satırlar docs/guide/date-time/DATE_TIME_GUIDE.md'de.

> A time is written in twenty-four hours whatever the language: `toString` is what is kept and sent. What a screen shows is the language's, `PantrixStrings.time`, by twelve hours in English.
Bir saat dil ne olursa olsun 24 saatle yazılır: saklanan ve gönderilen `toString`'dir. Ekranın gösterdiği dilin yazımıdır, `PantrixStrings.time`; İngilizcede 12 saatle.

> `IllegalArgumentException` where the hour, the minute or the second is not one of a clock's.
`IllegalArgumentException`, saat, dakika ya da saniye bir saatinkilerden biri değilse.

> The hour, 0 for the one after midnight to 23.
Saat: gece yarısından sonraki için 0'dan 23'e.

> The minute of the hour, 0 to 59.
Saatin dakikası, 0 ile 59.

> The second of the minute, 0 to 59: a clock's own seconds, with no leap second.
Dakikanın saniyesi, 0 ile 59: bir saatin kendi saniyeleri, artık saniye yok.

> The seconds from midnight to this time: nought at midnight, and 86 399 at the day's last second.
Gece yarısından bu saate kadarki saniyeler: gece yarısında sıfır, günün son saniyesinde 86 399.

> The time `seconds` seconds after midnight, 0 to 86 399.
Gece yarısından `seconds` saniye sonraki saat, 0 ile 86 399.

> The time a clock `offset` ahead of UTC shows at `moment`, to the second: by default the device's own clock, as `systemUtcOffset` tells it.
UTC'den `offset` ileride olan bir saatin `moment` anında saniyesine kadar gösterdiği saat: varsayılan cihazın kendi saatidir, `systemUtcOffset`'in söylediği gibi.

> The time the device's clock shows now, to the second.
Cihazın saatinin şu an saniyesine kadar gösterdiği saat.

> The time ISO 8601 writes as `text`: `14:05`, or `14:05:30` with its seconds, each part in two digits, as `toString` writes it.
ISO 8601'in `text` olarak yazdığı saat: `14:05` ya da saniyesiyle `14:05:30`, her parçası iki rakam, `toString`'in yazdığı gibi.

> `IllegalArgumentException` where `text` is not written so, or is not a time of a clock.
`IllegalArgumentException`, `text` böyle yazılmamışsa ya da bir saatin gösterebileceği bir an değilse.

# foundation/date/PantrixTimePoint.kt

> A range of time whose ends can move with the clock: from `now-15m` to `now` is the last 15 minutes whenever it is read. It keeps no order between its ends, since a point that moves has none until it is read: `resolve` says whether they are in order at a moment.
Uçları saatle birlikte kayabilen bir zaman aralığı: `now-15m`'den `now`'a, ne zaman okunursa okunsun son 15 dakikadır. Uçları arasında bir sıra tutmaz, çünkü kayan bir noktanın okunana kadar sırası yoktur: bir anda sırada olup olmadıklarını `resolve` söyler.

> Where the range starts.
Aralığın başladığı yer.

> Where it ends.
Bittiği yer.

> The moments the range runs between, `now` being now, its start rounded down and its end up, on the clock `offsetAt` tells, its weeks starting on `firstDayOfWeek`; or null where its end falls before its start.
Aralığın arasında geçtiği anlar; `now` şimdi, başlangıcı aşağı, sonu yukarı yuvarlanmış, `offsetAt`'in söylediği saatte, haftaları `firstDayOfWeek`'te başlayarak; sonu başlangıcından önce düşüyorsa null.

> tells the clock's offset from UTC at each moment, for an end written as a moment: by default the device's, as `systemUtcOffset` tells it.
saatin her andaki UTC farkını söyler; bir an olarak yazılan bir uç için. Varsayılanı, `systemUtcOffset`'in söylediği gibi cihazınki.

> Both ends as date math: what a URL keeps, and what a range query sends as `gte` and `lte`.
İki uç tarih matematiği olarak: bir adresin tuttuğu ve bir aralık sorgusunun `gte` ve `lte` olarak gönderdiği.

> A point in time that can move with the clock: now, an amount of time from now, or a moment.
Saatle birlikte kayabilen bir zaman noktası: şimdi, şimdiden bir süre ya da bir an.

> "The last 15 minutes" is still the last 15 minutes at the next refresh, so a range a screen is filtered by keeps its points in this form and `resolve`s them each time it is read. Date math, as Elasticsearch and Kibana write it, is their edge: `toDateMath` writes a point as a URL or a query keeps it, `now-15m`, and `parseDateMath` reads it back.
"Son 15 dakika" bir sonraki yenilemede yine son 15 dakikadır; bu yüzden bir ekranı süzen aralık noktalarını bu biçimde tutar ve her okunuşta `resolve` eder. Elasticsearch ve Kibana'nın yazdığı tarih matematiği onların sınırıdır: `toDateMath` bir noktayı bir adresin ya da sorgunun tuttuğu gibi yazar, `now-15m`; `parseDateMath` geri okur.

> The moment this point falls on, `now` being now, on the clock whose offset from UTC `offsetAt` tells for each moment: by default the device's, as `systemUtcOffset` tells it.
Bu noktanın düştüğü an; `now` şimdi, UTC'den farkını her an için `offsetAt`'in söylediği saatte: varsayılan, `systemUtcOffset`'in söylediği cihazın saati.

> Seconds, minutes and hours are time that passes; days and longer are the calendar's, on that clock: a day back from noon is noon. A point rounded to a unit is at the unit's start, or where it ends a range (`asEnd`) at its last millisecond, as a range query's `gte` and `lte` read them: from `now/d` to `now/d` is the whole of today. A week starts on `firstDayOfWeek`, as ISO 8601 numbers the days: 1 is Monday.
Saniyeler, dakikalar ve saatler geçen zamandır; günler ve daha uzunları takvimindir, o saatte: öğleden bir gün geri öğledir. Bir birime yuvarlanan nokta birimin başındadır, bir aralığı bitiriyorsa (`asEnd`) son milisaniyesinde; bir aralık sorgusunun `gte` ve `lte`'yi okuduğu gibi: `now/d`'den `now/d`'ye bugünün tamamıdır. Bir hafta `firstDayOfWeek`'te başlar; günleri ISO 8601 sayar: 1 pazartesidir.

> `IllegalArgumentException` where `firstDayOfWeek` is not a day of the week, or the point falls on no day of the calendar a `PantrixDate` can be.
`IllegalArgumentException`, `firstDayOfWeek` haftanın bir günü değilse ya da an, bir `PantrixDate`'in olabileceği bir güne düşmüyorsa.

> This point as date math: `now`, `now-15m`, `now-15m/m`, `now/d`, and a moment as ISO 8601 writes it on the clock `offsetAt` tells, `2026-10-17T14:15:00+03:00`: by default the device's.
Bu nokta tarih matematiği olarak: `now`, `now-15m`, `now-15m/m`, `now/d`; bir an ise ISO 8601'in yazdığı gibi, `offsetAt`'in söylediği saatte, `2026-10-17T14:15:00+03:00`: varsayılan cihazınki.

> The moment the point is read.
Noktanın okunduğu an.

> How many units from now: less than nought before it.
Şimdiden kaç birim: önceyse sıfırdan küçük.

> What `amount` counts.
`amount`'un saydığı.

> What the point is rounded to, or null for no rounding.
Noktanın yuvarlandığı birim; yuvarlama yoksa null.

> `amount` `unit`s from now, earlier where less than nought, and then rounded to the start of `roundTo`, or to its end where the point ends a range: `Relative(-15, Minutes)` is `now-15m`, and `Relative(-1, Days, roundTo = Days)` is `now-1d/d`, yesterday. With an amount of nought the unit says nothing: `Relative(0, Days, Days)` is `now/d`, today, and with no rounding either the point is now.
Şimdiden `amount` `unit`, sıfırdan küçükse önce; sonra `roundTo`'nun başına, nokta bir aralığı bitiriyorsa sonuna yuvarlanır: `Relative(-15, Minutes)` `now-15m`'dir, `Relative(-1, Days, roundTo = Days)` `now-1d/d`, yani dün. Miktar sıfırken birim bir şey söylemez: `Relative(0, Days, Days)` `now/d`'dir, bugün; yuvarlama da yoksa nokta şimdidir.

> The moment.
An.

> A moment, the same wherever it is read: a reader in another time zone sees it on their own clock.
Bir an; nerede okunursa okunsun aynıdır: başka bir saat dilimindeki okur onu kendi saatinde görür.

> tells the clock's offset from UTC at each moment, for a text that writes none: by default the device's, as `systemUtcOffset` tells it.
farkı yazmayan bir metin için, saatin her andaki UTC'den farkını söyler: verilmedikçe cihazınki, `systemUtcOffset`'in söylediği gibi.

> The point the date math `text` writes, or null where it is not date math these points hold.
Tarih matematiği `text`'in yazdığı nokta; bu noktaların tuttuğu bir tarih matematiği değilse null.

> `now`, and one operation after it: `now-15m` and `now+2h`, the number left out as Kibana allows it, `now-d` for `now-1d`; then a rounding: `now-1d/d`, `now/w`, `/1d` as Elasticsearch allows it.
`now` ve ardından bir işlem: `now-15m` ve `now+2h`; Kibana'nın izin verdiği gibi sayı yazılmayabilir, `now-d` `now-1d`'dir; sonra bir yuvarlama: `now-1d/d`, `now/w`, Elasticsearch'ün izin verdiği gibi `/1d`.

> The units `y M w d h m s`, and `H` for hours as Elasticsearch writes them. Milliseconds are not read.
Birimler `y M w d h m s`, Elasticsearch'ün yazdığı gibi saatler için `H` de. Milisaniyeler okunmaz.

> A moment as ISO 8601 writes one with its offset from UTC or a `Z`: `2026-10-17T14:15:00+03:00`.
ISO 8601'in UTC'den farkıyla ya da bir `Z` ile yazdığı bir an: `2026-10-17T14:15:00+03:00`.

> A moment with no offset, `2026-10-17T14:15:00`, which is one on the clock `offsetAt` tells, and a day alone, `2026-10-17`, which is its first moment there, where Kibana reads the browser's clock. Elasticsearch reads both in UTC: give `{ Duration.ZERO }` for a text it wrote.
UTC'den farkı yazılmayan bir an, `2026-10-17T14:15:00`, `offsetAt`'in söylediği saatteki andır; yalnız bir gün, `2026-10-17`, o günün oradaki ilk anıdır. Kibana da böyle, tarayıcının saatiyle okur. Elasticsearch ikisini de UTC'de okur: onun yazdığı bir metin için `{ Duration.ZERO }` ver.

> Date math these points do not hold, two operations, `now-1d/d+8h`, or a date before `||`, is null.
Bu noktaların tutmadığı tarih matematiği, iki işlem (`now-1d/d+8h`) ya da `||`'den önce bir tarih, null'dır.

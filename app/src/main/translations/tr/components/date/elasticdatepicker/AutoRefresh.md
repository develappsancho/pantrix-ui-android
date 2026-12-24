# components/date/elasticdatepicker/AutoRefresh.kt

> How often an elastic date picker reads its range again by itself, as Elastic UI's refresh interval: every `every` `unit`s while it is not `paused`. The picker counts the time and does what Refresh does at each turn: `onRefresh`, which is waited for before the next turn is counted, or the same range handed over where it has none.
Bir elastic date picker'ın aralığını kendiliğinden ne sıklıkla yeniden okuduğu, Elastic UI'ın yenileme aralığı gibi: `paused` değilken her `every` `unit`'te bir. Seçici zamanı sayar ve her turda Yenile'nin yaptığını yapar: `onRefresh`, bir sonraki tur sayılmadan önce bitmesi beklenir; o yoksa aynı aralığı verir.

> `IllegalArgumentException` where `every` is less than one.
`IllegalArgumentException`, `every` birden küçükse.

> how many `unit`s come between two refreshes; one at least.
iki yenileme arasında kaç `unit` olduğu; en az bir.

> what `every` counts.
`every`'nin saydığı.

> whether it waits: the picker counts nothing.
bekleyip beklemediği: beklerken seçici hiçbir şey saymaz.

> How long the picker waits between two refreshes.
Seçicinin iki yenileme arasında beklediği süre.

> What a refresh by itself is counted in.
Otomatik yenilemenin sayıldığı birim.

> Seconds.
Saniye.

> Minutes.
Dakika.

> Hours.
Saat.

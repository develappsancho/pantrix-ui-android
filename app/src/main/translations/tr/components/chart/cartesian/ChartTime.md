# components/chart/cartesian/ChartTime.kt

> How a chart whose places are moments writes them, and by which clock: what its axis of places is given as its `time`.
Yerleri an olan bir grafiğin onları nasıl yazdığı ve hangi saate göre okuduğu: yerlerin eksenine `time`'ı olarak verilen şey.

> A chart's places are moments where every one of them is a `kotlin.time.Instant`. Such a chart sets its places out where their moments are, in the order of time, whatever the order of its rows: two days apart are twice as far from each other as one, and a day with no row is a gap. Its axis is marked at round moments, each hour, each day, each month, as many as have room, and each mark is written by what it counts in.
Bir grafiğin yerleri, her biri bir `kotlin.time.Instant` olduğunda andır. Böyle bir grafik yerlerini anlarının olduğu yere dizer, satırlarının sırası ne olursa olsun zaman sırasıyla: iki gün arayla duranlar, bir gün arayla duranların iki katı uzaktır, ve satırı olmayan gün bir boşluktur. Ekseni yuvarlak anlara işaretlenir, her saate, her güne, her aya, yeri olduğu kadarına, ve her işaret neyle sayılıyorsa onunla yazılır.

> Nothing needs to be given: left out, moments are written in the theme's language and read by the screen's clock (`LocalPantrixClock`), the device's unless a test or a preview gives another.
Hiçbir şey verilmek zorunda değildir: verilmezse anlar temanın diliyle yazılır ve ekranın saatiyle (`LocalPantrixClock`) okunur; bir test ya da önizleme başkasını vermedikçe cihazınkiyle.

> A market is open on some days and not on others, and a chart of its prices has gaps where it is closed. Places that are `gapless` stand at even steps instead, one after another in the order of time as names would, and the axis is marked at the first place of each round stretch of time, each day, each week, each month, as many as have room.
Bir borsa bazı günler açık, bazı günler kapalıdır ve fiyatlarının grafiğinde kapalı olduğu yerler boşluk olur. `gapless` olan yerler bunun yerine eşit aralıklarla, adlar gibi zaman sırasıyla art arda durur; eksen de her yuvarlak zaman diliminin, her günün, her haftanın, her ayın ilk yerine, yeri olduğu kadar işaretlenir.

> How a moment is written, given the moment and what it is written to: a mark of the axis to the unit its marks are apart by, and a place, in the tooltip and to a screen reader, to the finest unit the chart's places are told apart by. Left out, a mark is written short, an hour as `14:00`, a day as `Oct 13`, a month by its name and a January by its year, and a place in full, `Oct 13, 2026 14:00`, all in the theme's language. An axis' `label` is asked before this for how a place is written.
Bir anın nasıl yazıldığı, anın kendisi ve neye kadar yazıldığıyla: eksenin bir işareti, işaretlerin arasındaki birime kadar; bir yer de, tooltip'te ve ekran okuyucuda, grafiğin yerlerini birbirinden ayıran en ince birime kadar. Verilmezse bir işaret kısa yazılır, bir saat `14:00`, bir gün `13 Eki`, bir ay adıyla ve bir ocak yılıyla; bir yer de tam yazılır, `13 Eki 2026 14:00`; hepsi temanın diliyle. Bir yerin nasıl yazıldığı için önce eksenin `label`'ına sorulur.

> How far the clock the chart is read by is ahead of UTC at a moment: what says which day a moment belongs to, and where a day starts. Left out, it is the screen's clock (`LocalPantrixClock`), the device's unless a test or a preview gives another. For rows that are days of UTC it is `{ Duration.ZERO }`; an app that has a library of time zones asks it for the zone it shows.
Grafiğin okunduğu saatin bir anda UTC'den ne kadar ileride olduğu: bir anın hangi güne ait olduğunu ve bir günün nerede başladığını söyleyen şey. Verilmezse ekranın saatidir (`LocalPantrixClock`), bir test ya da önizleme başkasını vermedikçe cihazınki. Satırları UTC günleri olan veri için `{ Duration.ZERO }`'dur; bir saat dilimi kütüphanesi olan uygulama, gösterdiği dilimi ona sorar.

> Whether the places stand at even steps, with no gap for the time between two of them where the rows have none: the days a market is closed. A mark of the chart at a moment between two places stands between them, as far from each as it is in time; one before the first place or after the last is not drawn.
Yerlerin, satırların bir şey taşımadığı aradaki zaman için boşluk bırakmadan eşit aralıklarla durup durmadığı: bir borsanın kapalı olduğu günler. Grafiğin iki yer arasındaki bir andaki işareti aralarında, zamanda her birine ne kadar uzaksa o kadar uzakta durur; ilk yerden önceki ya da son yerden sonraki işaret çizilmez.

> What a chart's axis of time counts in, where it writes a moment: from the finest to the coarsest.
Bir grafiğin zaman ekseninin, bir anı yazarken neyle saydığı: en inceden en kabaya.

> Seconds, the finest unit the axis counts in.
Saniyeler: eksenin saydığı en ince birim.

> Minutes.
Dakikalar.

> Hours.
Saatler.

> Days.
Günler.

> Months.
Aylar.

> Years, the coarsest unit the axis counts in.
Yıllar: eksenin saydığı en kaba birim.

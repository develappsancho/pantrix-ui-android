# components/chart/statustracker/StatusTracker.kt

> A run of steps as a row of coloured blocks, with the name of the block that is pointed at written under it, reachable by keys and by a screen reader.
Bir adımlar dizisi renkli bloklardan bir satır olarak; gösterilen bloğun adı altında yazar; tuşlarla ve ekran okuyucuyla ulaşılır.

> uptime, status bar, health history, timeline blocks, incident history
çalışma süresi, durum çubuğu, sağlık geçmişi, zaman çizgisi blokları, olay geçmişi

> A status tracker: a run of steps as a row of blocks, each in the colour of what was the case at it. The days a service was up, the builds that passed: where the bad ones are is seen at a glance, and which they were is read by pointing at them.
Bir durum izleyici: bir dizi adım, bir sıra blok olarak; her blok, o adımda olanın renginde. Bir hizmetin ayakta olduğu günler, geçen derlemeler: kötü olanların nerede olduğu bir bakışta görülür, hangileri olduğu gösterilerek okunur.

> The `blocks` stand side by side from where lines start, each as wide as an even share of the row. The name of the block that is pointed at is written under the row, beside a patch of its colour, unless `caption` says otherwise; with a block pointed at, the others are drawn faint.
`blocks` satırın başından yan yana durur; her biri sıranın genişliğinden eşit pay alır. Gösterilen bloğun adı, `caption` başka söylemedikçe, renginin bir örneğinin yanında sıranın altına yazılır; bir blok gösterilirken ötekiler soluk çizilir.

> **Pointing at a block.** A pointer over a block points at it; a finger does by a tap, and a tap on the block it points at lets go of it. With the keyboard the row is one stop for Tab: the arrows go from block to block, Home and End to the first and the last, and Escape lets go. The block is told to `state`, as a selection whose `x` is its place counted from nought. A press, Enter or Space on it calls `onSelect`.
**Bir bloğu göstermek.** Bir bloğun üstündeki imleç onu gösterir; parmak bir dokunuşla gösterir, gösterdiği bloğa bir dokunuş da onu bırakır. Klavyeyle sıra Tab için tek bir duraktır: oklar bloktan bloğa gider, Home ve End ilkine ve sonuncusuna, Escape bırakır. Blok, `x`'i sıfırdan sayılan yeri olan bir seçim olarak `state`'e söylenir. Üstünde bir basış, Enter ya da Space `onSelect`'i çağırır.

> **To a screen reader** the row is its `description`, then each block by its name, in the blocks' order. A row of more than two hundred blocks is told by its description alone. What the keys go to is said as they go to it.
**Ekran okuyucu için** sıra `description`'ıdır, sonra adıyla her blok, blokların sırasıyla. İki yüzden çok bloğu olan bir sıra yalnızca açıklamasıyla anlatılır. Tuşların gittiği yer, gidildikçe söylenir.

> In a language read from the right the first block stands at the right, and the arrows go the way they point.
Sağdan okunan bir dilde ilk blok sağda durur ve oklar gösterdikleri yöne gider.

> the blocks, in the order they are read.
bloklar, okundukları sırayla.

> the tracker's modifier.
izleyicinin modifier'ı.

> whether the name of the block that is pointed at is written under the row. The line's room is kept whether a block is pointed at or not, so that the row does not move.
gösterilen bloğun adının sıranın altına yazılıp yazılmadığı. Satırın yeri, bir blok gösterilse de gösterilmese de tutulur; böylece sıra yerinden oynamaz.

> what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such button. The line under the row is not in it.
grafiği uygulamanın dışına PNG, SVG ya da PDF olarak çıkarmayı sağlayan şey: grafiğin üstündeki bir düğme onun o anki hâlinin dosyasını üretip verir (bkz. `ChartExport`). `null`, grafikte böyle bir düğme yoktur. Blokların altındaki yazı satırı dosyada yoktur.

> what the reader points at: the tracker's own where none is given.
okuyucunun gösterdiği: verilmezse izleyicinin kendisininki.

> what the row shows, in a few words, for a screen reader.
sıranın ne gösterdiği, birkaç sözcükle, ekran okuyucu için.

> called with the place of the block that is pressed, counted from nought.
basılan bloğun sıfırdan sayılan yeriyle çağrılır.

> this tracker's own geometry: the fields set here, with the theme's for the rest.
bu izleyicinin kendi geometrisi: burada verilen alanlar, gerisi temanınkiyle.

> this tracker's own colours, where they are not the theme's.
bu izleyicinin kendi renkleri, temanınkiler olmadıkları yerde.

> the tracker's automation key: the tracker is `StatusTracker_<tagKey>`, its row `StatusTracker_<tagKey>.Blocks`, a block `StatusTracker_<tagKey>.Block_<number>` counted from one and the line under the row `StatusTracker_<tagKey>.Caption`. A press on a block is reported as a `StatusTracker` `select` event with the block's number. Nothing of the names is reported.
izleyicinin otomasyon anahtarı: izleyici `StatusTracker_<tagKey>`, sırası `StatusTracker_<tagKey>.Blocks`, bir blok, birden sayılarak, `StatusTracker_<tagKey>.Block_<number>` ve sıranın altındaki satır `StatusTracker_<tagKey>.Caption` olur. Bir bloğa basış, bloğun numarasıyla bir `StatusTracker` `select` olayı olarak bildirilir. Adlardan hiçbir şey bildirilmez.

> One block of a `PantrixStatusTracker`: what was the case at one step of a run, as a colour and a few words.
Bir `PantrixStatusTracker`'ın bir bloğu: bir dizinin bir adımında ne olduğu, bir renk ve birkaç sözcük olarak.

> Two are the same block where their names and their colours are.
Adları ve renkleri aynı olan iki blok aynı bloktur.

> What the block stands for, in words: its step and what was the case at it. Written under the row when the block is pointed at, and said to a screen reader.
Bloğun neyi gösterdiği, sözcüklerle: adımı ve o adımda ne olduğu. Blok gösterilirken sıranın altına yazılır ve ekran okuyucuya söylenir.

> The colour of the block. Left out, the block is in the colour of a chart's grid: a step of which nothing is known.
Bloğun rengi. Verilmezse blok bir grafiğin kılavuz çizgilerinin rengindedir: hakkında hiçbir şey bilinmeyen bir adım.

> The texture the block is drawn with besides its colour. Left out, none, and where the tracker's patterns are on (`ChartStyle.patterns`), the turn of its colour among the row's colours, in the order they first come: a status is one texture, as it is one colour, and the first status none.
Bloğun renginin yanında çizildiği desen. Verilmezse hiçbiri; izleyicinin desenleri açıksa (`ChartStyle.patterns`), renginin, satırın renkleri arasında ilk görüldükleri sıradaki sırası: bir durum tek bir renk olduğu gibi tek bir desendir, ilk durumun deseni yoktur.

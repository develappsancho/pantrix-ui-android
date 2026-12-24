# components/chart/funnel/Funnel.kt

> The stages of something that fewer and fewer get through, one under another, each as wide as the number that reached it, with its share of the first, a tooltip for the stage pointed at and every stage reachable by keys and by a screen reader.
Gitgide daha azının geçtiği bir şeyin aşamaları, alt alta, her biri ona ulaşan sayı kadar geniş, ilkinin içindeki payıyla: gösterilen aşama için bir tooltip; her aşamaya tuşlarla ve ekran okuyucuyla ulaşılır.

> conversion, sales funnel, pipeline, drop off, stages
huni grafik, dönüşüm, satış hunisi, boru hattı, kayıp, aşamalar

> A funnel: the stages of something that fewer and fewer get through, one under another, each as wide as the number that reached it. It shows where the others were lost: the visitors who signed up, the sign-ups who tried, the trials who paid.
Bir huni: gittikçe daha azının geçtiği bir şeyin aşamaları, alt alta, her biri ona ulaşanların sayısı kadar geniş. Ötekilerin nerede kaybedildiğini gösterir: üye olan ziyaretçiler, deneyen üyeler, ödeyen deneyenler.

> The chart is given its `stages`, in the order they follow one another. The largest is as wide as the chart, and each narrows down to the width of the one after it, so that the stages make one funnel; the last keeps its width. A stage that is larger than the one before it widens instead: the funnel draws what it is given. Drawn as `FunnelShape.Bars`, each stage is a bar as wide as it counts for, and drawn as `FunnelShape.Steps` each bar stands on the chart's edge. A funnel whose `orientation` is horizontal lays its stages side by side from where lines start, each as tall as it counts for. Drawn as bars, a funnel given a `loss` shows what each stage lost against the one before it.
Grafiğe `stages` birbirini izledikleri sırayla verilir. En büyüğü grafik kadar geniştir ve her biri kendinden sonrakinin genişliğine doğru daralır, böylece aşamalar tek bir huni olur; sonuncusu genişliğini korur. Kendinden öncekinden büyük bir aşama daralmaz, genişler: huni kendisine verileni çizer. `FunnelShape.Bars` olarak çizilince her aşama değeri kadar geniş bir çubuktur, `FunnelShape.Steps` olarak çizilince her çubuk grafiğin kenarına oturur. `orientation`'ı yatay olan bir huni aşamalarını satırların başladığı yandan yan yana dizer, her biri değeri kadar yüksektir. Çubuklarla çizilen ve bir `loss` verilen huni her aşamanın bir öncekine göre kaybettiğini gösterir.

> **Around a stage.** `stageHead` and `stageFoot` put what the caller has of a stage at its two ends, outside the chart's plot: over and under its column where the stages stand side by side, as a step's reach over it and its number and name under it, and before and after its row where they go down. The plot gives them the room they ask for. They are the caller's: they are not in the chart's file where it is taken out of the app, and a screen reader reads them where they stand, before and after the stages.
**Bir aşamanın çevresi.** `stageHead` ve `stageFoot` çağıranın bir aşamaya ait parçasını aşamanın iki ucuna, grafiğin çizim alanının dışına koyar: aşamalar yan yanayken sütununun üstüne ve altına, bir adımın erişimini üstüne, numarasını ve adını altına yazar gibi; alt alta dururken satırının önüne ve arkasına. Çizim alanı onlara istedikleri yeri verir. Bunlar çağıranındır: grafik uygulamanın dışına alındığında dosyasında yer almazlar, ekran okuyucu onları durdukları yerde, aşamalardan önce ve sonra okur.

> A stage has its name and its value written in it, the value with its shares after it as `rate` says, in the one of black and white that reads better on its colour. A stage too small for them has them beside it, or under it in a horizontal funnel, the name over the value where its column is too narrow for one line; where they have room in none of these places its name is written by itself, and a stage with no room for that has nothing. The `tooltip` and a screen reader always have both.
Bir aşamanın adı ve değeri içine yazılır, değerin ardında `rate`'in söylediği paylarıyla, renginin üstünde daha iyi okunan siyahla ya da beyazla. Yazısına küçük gelen aşamanın yazısı yanında, yatay bir hunide altında durur; kolonu tek satıra dar geliyorsa ad üstte, değer altta. Bu yerlerin hiçbirinde yeri yoksa adı tek başına yazılır, ona da yeri olmayan aşamaya hiçbir şey yazılmaz. `tooltip` ve ekran okuyucu ikisini de her zaman taşır.

> **Pointing at a stage.** A pointer over a stage's row points at it; a finger does by a tap, and a tap on the stage it points at lets go of it. With the keyboard the chart is one stop for Tab: the arrows go from stage to stage, up and down, or right and left in a horizontal funnel; Home and End go to the first and the last, and Escape lets go. The stage is ringed, the tooltip shown for it, and it is told to `state`, as a selection whose `x` is the stage's key. A press, Enter or Space on it calls `onSelect`.
**Bir aşamayı göstermek.** Bir aşamanın satırının üstündeki imleç onu gösterir; parmak bir dokunuşla gösterir, gösterdiği aşamaya bir dokunuş da onu bırakır. Klavyeyle grafik Tab için tek bir duraktır: oklar aşamadan aşamaya gider, yukarı ve aşağı, yatay bir hunide sağa ve sola; Home ve End ilkine ve sonuncusuna gider, Escape bırakır. Aşama halkalanır, tooltip onun için gösterilir ve `state`'e, `x`'i aşamanın anahtarı olan bir seçim olarak söylenir. Üstünde bir basış, Enter ya da Space `onSelect`'i çağırır.

> **To a screen reader** the chart is its `description`, then each stage with its name, its value and its shares, in their order: a share says which stage it is of, but where the funnel writes the first stage's alone. What the keys go to is said as they go to it.
**Ekran okuyucu için** grafik `description`'ıdır, sonra sırasıyla her aşama, adı, değeri ve paylarıyla: bir pay neye göre olduğunu söyler, huninin yalnızca ilk aşamaya göre payı yazdığı yer dışında. Tuşların gittiği yer, gidildikçe söylenir.

> **Its size.** The chart is as wide as it is given room, and as tall as its modifier says or, given no height, as the chart's style says.
**Boyutu.** Grafik kendisine verilen yer kadar geniştir; modifier'ının söylediği kadar, yükseklik verilmediyse grafiğin stilinin söylediği kadar yüksektir.

> the stages, in the order they follow one another. Their keys tell them apart, and two with one key are refused.
aşamalar, birbirini izledikleri sırayla. Anahtarları onları ayırır; aynı anahtarı taşıyan iki aşama reddedilir.

> the chart's modifier. A height here is the chart's.
grafiğin modifier'ı. Buradaki bir yükseklik grafiğindir.

> how the stages are drawn: as one funnel, or as bars.
aşamaların nasıl çizildiği: tek bir huni olarak ya da çubuklar olarak.

> which way the stages follow one another: down the chart, one under another, or across it, side by side from where lines start.
aşamaların birbirini hangi yönde izlediği: grafikten aşağı, birbirinin altında; ya da grafik boyunca, satırların başladığı yandan yan yana.

> which shares a stage's value is written with: of the first stage, of the stage before it, or both. At a stage they stand in brackets after the value, two of them apart by a dot; to a tooltip and a screen reader one of the stage before it, and each of two, says which it is (`PantrixStrings.shareOfFirst` and `shareOfPrevious`).
bir aşamanın değerinin hangi paylarla yazıldığı: ilk aşamaya göre, kendinden önceki aşamaya göre ya da ikisi. Aşamada değerin ardında ayraç içinde dururlar, ikisi bir noktayla ayrılır; tooltip ve ekran okuyucu için öncekine göre olan pay ve ikisinin her biri neye göre olduğunu söyler (`PantrixStrings.shareOfFirst` ve `shareOfPrevious`).

> how a funnel drawn as bars shows what each stage lost against the one before it, or null for nothing.
Çubuklarla çizilen bir huninin her aşamanın bir öncekine göre kaybettiğini nasıl gösterdiği; hiç göstermemesi için null.

> what is written at the stages: each stage's name and its value, written as `format` says or in the theme's language where it says nothing, with its shares. `null` writes nothing at them.
aşamalara yazılan: her aşamanın adı ve değeri, `format`'ın söylediği gibi ya da o bir şey söylemiyorsa temanın diliyle, paylarıyla. `null` hiçbir şey yazmaz.

> what stands at a stage's start, outside the plot: over its column where the stages stand side by side, its foot on the plot's edge, and before its row, in its middle, where they go down. Given the chart's label colour and the caption type, which it may set otherwise. Null for nothing there.
Bir aşamanın başında, çizim alanının dışında duran: aşamalar yan yanayken sütununun üstünde, ayağı çizim alanının kenarında; alt alta dururken satırının önünde, ortasında. Grafiğin etiket rengini ve caption yazısını alır, isterse başkasını seçer. Orada bir şey olmaması için null.

> what stands at a stage's end, outside the plot: under its column, or after its row. As `stageHead` otherwise.
Bir aşamanın sonunda, çizim alanının dışında duran: sütununun altında ya da satırının arkasında. Gerisi `stageHead` gibidir.

> what is shown for the stage that is pointed at: its name and its value with its shares. With both shares the value stands alone on the stage's row and each share on a row of its own under it, which a tooltip of the caller's own is handed as a point of the stage named by the share, with the share as its value and no text. A stage has no place to share and no line through it: `shared` and `crosshair` are not read. `null` shows none.
gösterilen aşama için gösterilen: adı ve değeri, paylarıyla. İki pay yazılırken değer aşamanın satırında tek başına durur, her pay da altında kendi satırında; çağıranın kendi tooltip'ine bu satırlar, payla adlandırılmış, değeri pay olan ve yazısı olmayan birer aşama noktası olarak verilir. Bir aşamanın paylaşılacak bir yeri ve içinden geçen bir çizgisi yoktur: `shared` ve `crosshair` okunmaz. `null` hiç göstermez.

> what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such button.
grafiği uygulamanın dışına PNG, SVG ya da PDF olarak çıkarmayı sağlayan şey: grafiğin üstündeki bir düğme onun o anki hâlinin dosyasını üretip verir (bkz. `ChartExport`). `null`, grafikte böyle bir düğme yoktur.

> what the chart shows while it has no value to draw, in the place of the theme's words for it ("No data"), which a screen reader is then not told either. `null` writes the words.
grafiğin çizecek değeri yokken gösterdiği şey: temanın bunun için yazdığı sözün ("Veri yok") yerine; o zaman ekran okuyucuya da o söz söylenmez. `null` sözü yazar.

> what the reader points at: the chart's own where none is given.
okuyucunun gösterdiği yer: verilmezse grafiğin kendisininki.

> what the chart shows, in a few words, for a screen reader: the first thing it says of the chart. Left out, the chart is announced by the names of its stages.
grafiğin ne gösterdiği, birkaç sözcükle, ekran okuyucu için: grafik hakkında söylediği ilk şey. Verilmezse grafik aşamalarının adlarıyla duyurulur.

> called with the stage that is pressed: its key is its `series` and its `x`, its name its `name` and its `label`, and its `text` its value with its shares after it.
basılan aşamayla çağrılır: anahtarı `series`'i ve `x`'idir, adı `name`'i ve `label`'ı, `text`'i de ardında paylarıyla değeridir.

> this chart's own geometry: the fields set here, with the theme's for the rest. Two stages are a `sliceGap` apart.
bu grafiğin kendi geometrisi: burada verilen alanlar, gerisi temanınkiyle. İki aşamanın arası bir `sliceGap` kadardır.

> this chart's own colours, where they are not the theme's.
bu grafiğin kendi renkleri, temanınkiler olmadıkları yerde.

> the chart's automation key: the chart is `Funnel_<tagKey>`, its stages together `Funnel_<tagKey>.Plot`, a stage `Funnel_<tagKey>.Stage_<number>`, counted from one, and the tooltip `Funnel_<tagKey>.Tooltip`. A press on a stage is reported as a `Funnel` `select` event with the stage's key. Nothing of the values is reported.
grafiğin otomasyon anahtarı: grafik `Funnel_<tagKey>`, aşamaları birlikte `Funnel_<tagKey>.Plot`, bir aşama birden sayılarak `Funnel_<tagKey>.Stage_<number>`, tooltip `Funnel_<tagKey>.Tooltip`'tir. Bir aşamaya basış, aşamanın anahtarıyla bir `Funnel` `select` olayı olarak bildirilir. Değerlerden hiçbir şey bildirilmez.

> One stage of a `PantrixFunnelChart`: a step of what is followed, and how many reached it.
Bir `PantrixFunnelChart`'ın bir aşaması: izlenen şeyin bir adımı, ve ona kaç kişinin ulaştığı.

> What tells the stage from the others of its funnel, and stays the same while its value changes: what a selection names, and what an event reports. Written as a test tag's key is, in small letters and digits.
Aşamayı hunisinin ötekilerinden ayıran, değeri değişirken aynı kalan şey: bir seçimin söylediği ve bir olayın bildirdiği. Bir test etiketinin anahtarı gibi yazılır: küçük harfler ve rakamlarla.

> What the stage is called: at the stage, in the tooltip and to a screen reader.
Aşamanın adı: aşamanın yanında, tooltip'te ve ekran okuyucuda.

> How many reached the stage. One that is no number, has no end or is under nought counts for nothing.
Aşamaya kaç kişinin ulaştığı. Sayı olmayan, sonu olmayan ya da sıfırın altındaki bir değer hiçbir şey saymaz.

> The colour the stage is drawn in. Left out, it is the theme's chart colour for its place among the stages.
Aşamanın çizildiği renk. Verilmezse, aşamaların arasındaki sırasına göre temanın grafik rengidir.

> The texture the stage is drawn with besides its colour. Left out, none, and where the chart's patterns are on (`ChartStyle.patterns`), its turn by its place among the stages: none for the first.
Aşamanın renginin yanında çizildiği desen. Verilmezse hiçbiri; grafiğin desenleri açıksa (`ChartStyle.patterns`), aşamalar arasındaki yerine göre sırasındaki desen: ilkinin hiçbiri.

> How the stages of a `PantrixFunnelChart` are drawn.
Bir `PantrixFunnelChart`'ın aşamalarının nasıl çizildiği.

> As one funnel: each stage narrows or widens to the size of the stage after it.
Tek bir huni olarak: her aşama kendinden sonraki aşamanın büyüklüğüne doğru daralır ya da genişler.

> As bars, each as large as it counts for all along its row, in the middle of the chart across it.
Çubuklar olarak: her biri satırı boyunca değeri kadar büyük, grafiğin enine ortasında.

> As bars standing on one edge of the chart, each as large as it counts for: on its bottom where the stages stand side by side, and at the edge where lines start where they go down. A product's funnel is read so, each step as tall as its share of those who entered, what it lost since the step before over it (`FunnelLoss`).
Grafiğin bir kenarına oturan çubuklar olarak, her biri değeri kadar büyük: aşamalar yan yanayken altına, alt alta dururken satırların başladığı kenara. Bir ürünün hunisi böyle okunur: her adım girenlerden aldığı pay kadar yüksek, bir önceki adımdan beri kaybettiği üstünde (`FunnelLoss`).

> Which shares a stage's value is written with in a `PantrixFunnelChart`.
Bir `PantrixFunnelChart`'ta bir aşamanın değerinin hangi paylarla yazıldığı.

> Of the first stage: how much of all that was followed reached it.
İlk aşamaya göre: izlenenlerin hepsinden ne kadarının ona ulaştığı.

> Of the stage before it: how much of those that reached that one went on to it. The first stage has none.
Kendinden önceki aşamaya göre: ona ulaşanların ne kadarının bu aşamaya geçtiği. İlk aşamanın böyle bir payı yoktur.

> Of the first stage and of the stage before it.
İlk aşamaya göre ve kendinden öncekine göre.

> How a `PantrixFunnelChart` drawn as bars shows what a stage lost against the stage before it: a box as large as that stage, behind the stage's own bar, so that what the bar does not cover is those who did not go on. In a `FunnelShape.Steps` chart it stands over the bar, and in a `FunnelShape.Bars` one on both of its sides. A funnel drawn as one funnel narrows by itself and draws no box. The first stage has none before it, and a stage larger than the one before it lost nothing.
Çubuklarla çizilen bir `PantrixFunnelChart`'ın bir aşamanın kendinden önceki aşamaya göre kaybettiğini nasıl gösterdiği: aşamanın kendi çubuğunun arkasında o önceki aşama kadar bir kutu; çubuğun örtmediği kısım devam etmeyenlerdir. `FunnelShape.Steps` bir grafikte çubuğun üstünde, `FunnelShape.Bars` bir grafikte iki yanında durur. Tek bir huni olarak çizilen huni kendiliğinden daralır ve kutu çizmez. İlk aşamanın öncesi yoktur; kendinden öncekinden büyük bir aşama hiçbir şey kaybetmemiştir.

> What the box is filled with: the danger role's soft fill, its container, unless given.
Kutunun dolgusu: verilmezse tehlike rolünün soluk dolgusu, container'ı.

> The colour of the box's edge: the danger role's colour unless given. `Color.Transparent` draws no edge.
Kutunun kenarının rengi: verilmezse tehlike rolünün rengi. `Color.Transparent` kenar çizmez.

> How the edge is broken into dashes, or null for a solid edge. Neither length follows the density.
Kenarın kesiklere nasıl bölündüğü; düz bir kenar için null. İki uzunluk da yoğunluğu izlemez.

> Whether how many were lost is written in the box, where the part the bar leaves of it has room for it: at the top of what is left over a standing bar, and in the middle of it beside a bar. The tooltip and a screen reader do not say it: it is the difference of two values they say.
Çubuğun kutudan boş bıraktığı yerde yer varsa kaç tanesinin kaybedildiğinin kutuya yazılıp yazılmadığı: oturan bir çubuğun üstünde kalan yerin tepesine, bir çubuğun yanında ortasına. Tooltip ve ekran okuyucu bunu söylemez: söyledikleri iki değerin farkıdır.

> How the count is written, given how many were lost: short and signed, `−17.4K`, as a product's funnel writes a drop. Left out, as the stages' values are written, or in the theme's whole numbers where the stages write none.
Kaybedilenlerin sayısının nasıl yazıldığı: kısa ve işaretli, `−17,4B`, bir ürünün hunisinin bir düşüşü yazdığı gibi. Verilmezse aşamaların değerleri nasıl yazılıyorsa öyle, aşamalar hiçbir şey yazmıyorsa temanın tam sayılarıyla.

> The colour the count is written in: the chart's label colour unless given, as the danger role's colour for a drop that is to be seen.
Sayının yazıldığı renk: verilmezse grafiğin etiket rengi; görülmesi gereken bir düşüş için tehlike rolünün rengi gibi.

> The weight the count is written in: the chart's type's own unless given.
Sayının yazıldığı kalınlık: verilmezse grafiğin yazısının kendi kalınlığı.

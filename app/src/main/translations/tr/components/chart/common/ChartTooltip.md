# components/chart/common/ChartTooltip.kt

> A chart's tooltip: the values at the place that is pointed at, on a small card beside it.
Bir grafiğin tooltip'i: gösterilen yerdeki değerler, yerin yanındaki küçük bir kartta.

> It comes up under a pointer, where a finger touches the chart or is drawn along it, and at the place the arrow keys have gone to. It goes when the pointer leaves, at a second touch on the place, and at Escape. It stands inside the chart, beside the place and on the side that has room for it. In a chart too narrow to have room on either side it stands over the place, at the end of the plot that the place's values are not at. It takes no press: what is under it is pressed as if it were not there.
İmlecin altında, parmağın grafiğe dokunduğu ya da grafik boyunca sürüklendiği yerde ve ok tuşlarının gittiği yerde açılır. İmleç ayrılınca, yere ikinci kez dokununca ve Escape ile kapanır. Grafiğin içinde, yerin yanında, kendisine yer olan yanda durur. İki yanında da yeri olmayacak kadar dar bir grafikte yerin üstünde, çizim alanının o yerin değerlerinin olmadığı ucunda durur. Basış almaz: altındaki, o orada değilmiş gibi basılır.

> A tooltip that `pin`s stays where a place is pressed: a mouse that moves on or leaves takes it nowhere, a press on another place moves it there, and a close at its head, Escape and a second touch on the place close it. A place the screen sets as the chart state's `selection`, or the keys go to, is held the same way, so that a screen can open a place's figures as it opens. Its close is the one press it takes.
`pin` eden tooltip, basılan yerde kalır: yoluna devam eden ya da ayrılan fare onu bir yere götürmez, başka bir yere basmak onu oraya taşır; başındaki kapatma düğmesi, Escape ve yere ikinci dokunuş onu kapatır. Ekranın grafiğin durumunda `selection` olarak kurduğu ya da tuşların gittiği yer de böyle tutulur: ekran bir yerin rakamlarını açılırken gösterebilir. Aldığı tek basış kapatma düğmesininkidir.

> `null` in its place shows none. The place pointed at is still marked, and still told to the chart's state.
Yerine `null` verilirse hiç gösterilmez. Gösterilen yer yine işaretlenir ve yine grafiğin durumuna söylenir.

> Whether the tooltip is of the place, with the value every series has there, or of the one series nearest the pointer. Together is how a chart is read at a place, and under a finger it asks for no aim; apart suits a chart whose series are read each on its own.
Tooltip'in yerin mi olduğu, her serinin oradaki değeriyle, yoksa imlece en yakın tek serinin mi. Birlikte, bir grafiğin bir yerde nasıl okunduğudur ve parmağın nişan almasını istemez; ayrı ayrı, serileri tek tek okunan bir grafiğe uyar.

> Whether the place is marked across the chart: by a line through it, and in a chart with bars by a shade over its band.
Yerin grafik boyunca işaretlenip işaretlenmediği: içinden geçen bir çizgiyle, çubuğu olan bir grafikte de bandının üstündeki bir gölgeyle.

> How a value is written in the tooltip and to a screen reader, where that is not how the axis writes it: a chart with no axis of values says here what its numbers are. Left out, the axis' `format` writes them, and the theme's language where the axis has none.
Bir değerin tooltip'te ve ekran okuyucuya nasıl yazıldığı, eksenin yazdığı gibi değilse: değer ekseni olmayan bir grafik sayılarının ne olduğunu burada söyler. Verilmezse eksenin `format`'ı yazar, eksenin de yoksa temanın dili.

> Whether a press holds the tooltip open, with a close at its head, until the reader closes it or presses another place: a place whose figures are read at leisure, as a day of a trend opened beside it.
Bir basışın tooltip'i, başında bir kapatma düğmesiyle, okuyucu onu kapatana ya da başka bir yere basana kadar açık tutup tutmadığı: rakamları rahatça okunan bir yer için, bir eğilimin yanında açılan bir gün gibi.

> The card's own content, in the place of the heading and the rows: given the values at the place, the one pointed at where the series are told apart. The card around it stays the chart's.
Kartın kendi içeriği, başlığın ve satırların yerine: yerdeki değerleri alır, seriler ayrılıyorsa gösterileni. Çevresindeki kart grafiğin kalır.

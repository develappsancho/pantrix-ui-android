# components/navigation/navigationrail/NavigationRailStyle.kt

> `PantrixNavigationRail`'s geometry, and how it marks the destination the app is at.
`PantrixNavigationRail`'in geometrisi ve uygulamanın bulunduğu hedefi nasıl işaretlediği.

> The rail's destinations are a navigation bar's: the rail is 80dp wide beside a hairline, with a pill of 56dp by 28dp behind the current destination's icon, an icon of the icon size scale's `lg` and 4dp over the label. The destinations stand one under another from the top, 56dp tall each and 4dp apart, under a header 8dp over them.
Rayın hedefleri bir navigation bar'ın hedefleridir: ray 80dp genişliğindedir ve yanında ince bir çizgi vardır. Bulunulan hedefin ikonunun arkasında 56dp'ye 28dp'lik bir hap, ikon boyutu ölçeğinin `lg`'sinde bir ikon ve etiketin üstünde 4dp boşluk bulunur. Hedefler üstten başlayarak alt alta durur: her biri 56dp yüksekliğinde, 4dp arayla, 8dp üstlerindeki bir başlığın altında.

> The pill's room takes the press and the focus ring, where a pill is drawn and where none is. With `indicatorHoldsLabel` it is the room of the icon and the label together. The width, the heights and the gaps follow the density; the pill and the icon do not.
Basış ve odak halkası, hap çizilen yerde de çizilmeyen yerde de hapın yerinde çizilir. `indicatorHoldsLabel` ile o yer ikonun ve etiketin ortak yeridir. Genişlik, yükseklikler ve aralıklar yoğunlukla ölçeklenir, hap ve ikon ölçeklenmez.

> How wide the rail is, beside the insets it keeps clear.
Rayın, boş bıraktığı payların yanındaki genişliği.

> How wide the pill behind the current destination's icon is, and the room a press is drawn in.
Bulunulan hedefin ikonunun arkasındaki hapın ve bir basışın çizildiği yerin genişliği.

> How tall that pill is.
O hapın yüksekliği.

> A destination's icon.
Bir hedefin ikonu.

> Between the pill's room and the label under it.
Hapın yeriyle altındaki etiketin arası.

> The least a destination is tall. It is never lower than Android's touch target, and grows with a larger type.
Bir hedefin en az yüksekliği. Hedef hiçbir zaman Android'in dokunma hedefinden alçak olmaz ve büyüyen yazıyla birlikte uzar.

> Between one destination and the next.
Bir hedefle sonrakinin arası.

> Between the header and the first destination.
Başlıkla ilk hedefin arası.

> Over the header, or the first destination, and under the last.
Başlığın ya da ilk hedefin üstündeki ve son hedefin altındaki boşluk.

> What marks the current destination.
Bulunulan hedefi neyin işaretlediği.

> Whether a hairline runs along the rail's end edge, inside its width.
Rayın bitiş kenarı boyunca, genişliğinin içinde ince bir çizgi olup olmadığı.

> The pill's shape, and that of the press and the focus ring drawn in its room: fully round unless given.
Hapın, ve onun yerinde çizilen basışla odak halkasının şekli: verilmezse tam yuvarlak.

> Whether the pill goes round the icon and the label under it, and not behind the icon alone. It is then `indicatorWidth` and `indicatorHeight` large at the least, and the label is written in the icon's colour, the one that reads on the pill.
Hapın yalnızca ikonun arkasında durmayıp ikonu ve altındaki etiketi birlikte sarıp sarmadığı. O zaman en az `indicatorWidth` ve `indicatorHeight` kadardır, etiket de ikonun renginde, hapın üstünde okunan renkte yazılır.

# components/navigation/navigationbar/NavigationBarStyle.kt

> `PantrixNavigationBar`'s geometry, and how it marks the destination the app is at.
`PantrixNavigationBar`'ın geometrisi ve uygulamanın bulunduğu hedefi nasıl işaretlediği.

> The bar is 64dp tall under a hairline, with a pill of 56dp by 28dp behind the current destination's icon, an icon of the icon size scale's `lg` and 4dp over the label. A pill, a gap and a line of a label leave 8dp over and under them. Material 3's bar is 80dp with a larger pill; it is not the preset here, and a style of the app's can ask for it.
Bar 64dp yüksekliğindedir ve üst kenarında ince bir çizgi vardır. Bulunulan hedefin ikonunun arkasında 56dp'ye 28dp'lik bir hap, ikon boyutu ölçeğinin `lg`'sinde bir ikon ve etiketin üstünde 4dp boşluk bulunur. Bir hap, bir aralık ve bir satır etiket, üstlerinde ve altlarında 8dp bırakır. Material 3'ün bar'ı 80dp'dir ve hapı daha büyüktür; buradaki hazır stil o değildir, ama uygulamanın bir stili onu isteyebilir.

> The pill's room takes the press and the focus ring, where a pill is drawn and where none is. The height and the gap follow the density; the pill and the icon do not.
Basış ve odak halkası, hap çizilen yerde de çizilmeyen yerde de hapın yerinde çizilir. Yükseklik ve aralık yoğunlukla ölçeklenir, hap ve ikon ölçeklenmez.

> How tall the bar is, over the insets it keeps clear. A destination is never lower than Android's touch target, and grows with a larger type.
Bar'ın, boş bıraktığı payların üstündeki yüksekliği. Bir hedef hiçbir zaman Android'in dokunma hedefinden alçak olmaz ve büyüyen yazıyla birlikte uzar.

> How wide the pill behind the current destination's icon is, and the room a press is drawn in.
Bulunulan hedefin ikonunun arkasındaki hapın ve bir basışın çizildiği yerin genişliği.

> How tall that pill is.
O hapın yüksekliği.

> A destination's icon.
Bir hedefin ikonu.

> Between the pill's room and the label under it.
Hapın yeriyle altındaki etiketin arası.

> What marks the current destination.
Bulunulan hedefi neyin işaretlediği.

> Whether a hairline runs along the bar's top edge, inside its height.
Bar'ın üst kenarı boyunca, yüksekliğinin içinde ince bir çizgi olup olmadığı.

> How wide the line under the current destination's label is, where the `indicator` is `NavigationIndicator.Underline`: unspecified in the preset, which is 24dp.
`indicator` `NavigationIndicator.Underline` olduğunda, geçerli hedefin etiketinin altındaki çizginin genişliği: hazır stilde belirsiz, bu da 24dp'dir.

> How thick that line is, its ends round: unspecified in the preset, which is 3dp.
O çizginin kalınlığı, uçları yuvarlak: hazır stilde belirsiz, bu da 3dp'dir.

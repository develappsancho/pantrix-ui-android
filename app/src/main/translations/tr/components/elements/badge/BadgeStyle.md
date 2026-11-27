# components/elements/badge/BadgeStyle.kt

> `PantrixBadge`'s geometry: a dot where there is nothing to count, and otherwise a pill that grows with its number.
`PantrixBadge`'in geometrisi: sayacak bir şey yoksa bir nokta, varsa sayısıyla birlikte büyüyen bir hap.

> The pill is 16dp tall and the dot 6dp across, as Material 3 has its large and its small badge. The pill is as wide as it is tall at the least, so one digit sits in a circle.
Hap 16dp yüksekliğinde, nokta 6dp çapındadır: Material 3'ün büyük ve küçük rozeti gibi. Hap en az yüksekliği kadar geniştir, bu yüzden tek hane bir dairenin içinde durur.

> The pill's height, its least width and its padding follow the density, since they are the room around the number. The dot does not: it is a mark, and a mark that shrank with a denser screen would be harder to see where there is more to look at.
Hapın yüksekliği, en az genişliği ve iç boşluğu yoğunluğu izler, çünkü bunlar sayının çevresindeki yerdir. Nokta izlemez: o bir işarettir ve daha sık bir ekranla birlikte küçülen bir işaret, bakılacak şeyin daha çok olduğu yerde daha zor görülürdü.

> The dot's width and height.
Noktanın genişliği ve yüksekliği.

> The pill's height. A number set larger than it has room for, at a large font scale, makes the pill taller.
Hapın yüksekliği. Büyük bir yazı ölçeğinde hapa sığmayacak kadar büyük yazılan sayı hapı yükseltir.

> The pill's least width. The pill is never narrower than it is tall, whatever this says.
Hapın en az genişliği. Bu ne derse desin, hap hiçbir zaman yüksekliğinden dar olmaz.

> The room on each side of the number, which is what makes the pill wider than it is tall as the number grows.
Sayının iki yanındaki boşluk. Sayı büyüdükçe hapı yüksekliğinden geniş yapan budur.

> What `PantrixBadge` is painted with, for a badge that does not take its tone's colours: a colour that is set is used, and one that is left out stays the tone's.
Tonunun renklerini almayan bir rozet için `PantrixBadge`'in boyandığı renkler: verilen renk kullanılır, verilmeyen tonun renginde kalır.

> A fill given here that is one of the theme's own colours brings the colour the theme pairs with it for what is drawn on it, unless that is given too. A fill no role has does not: what reads on it is the caller's to give.
Burada verilen dolgu temanın kendi renklerinden biriyse, üstüne çizilenlerin rengi de ayrıca verilmediği sürece, temanın o dolguyla eşleştirdiği rengi getirir. Hiçbir rolde olmayan bir dolgu getirmez: üstünde okunan rengi çağıran verir.

> The badge's fill, and the whole of a dot. The `color` of the tone's role.
Rozetin dolgusu, bir noktanın ise tamamı. Tonun rolünün `color` rengi.

> The number: the colour that reads on `container`. The `onColor` of the tone's role.
Sayı: `container` üstünde okunan renk. Tonun rolünün `onColor` rengi.

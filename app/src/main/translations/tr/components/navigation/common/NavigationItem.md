# components/navigation/common/NavigationItem.kt

> One of the app's top-level destinations: an icon with its label under it. A navigation bar and a navigation rail take the same destinations, so a screen can show one list of them along the bottom of a narrow window and down the side of a wide one.
Uygulamanın üst düzey hedeflerinden biri: bir ikon ve altında etiketi. Navigation bar ile ray aynı hedefleri alır. Böylece bir ekran aynı listeyi dar bir pencerenin alt kenarında, geniş bir pencerenin yanında gösterebilir.

> What the bar's or the rail's `selected` holds and its `onSelect` reports. It is the same in every language, so a translated screen still knows where it is, and the same destination has the same key wherever it is shown.
Bar'ın ya da rayın `selected`'ında tutulan ve `onSelect`'iyle bildirilen değer. Her dilde aynıdır. Böylece çevrilmiş bir ekran da nerede olduğunu bilir ve aynı hedef, nerede gösterilirse gösterilsin, aynı anahtarı taşır.

> The visible text under the icon, and the destination's name for TalkBack.
İkonun altında görünen yazı ve hedefin TalkBack'teki adı.

> Drawn over the label, in the colour of what the destination is. TalkBack passes over it.
Etiketin üstünde, hedefin durumunun renginde çizilir. TalkBack onu okumaz.

> Drawn in place of `icon` while the app is at this destination, a filled form of it, or null for the same icon.
Uygulama bu hedefteyken `icon`'un yerine çizilir: onun dolu bir biçimi. Aynı ikon için null.

> A count or a dot on the icon, or null for none.
İkonun üstünde bir sayı ya da bir nokta; yoksa null.

> Whether the destination can be pressed. One that cannot is drawn in the disabled text's colour.
Hedefe basılıp basılamadığı. Basılamayan hedef devre dışı yazı rengiyle çizilir.

> The destination's automation key, the same in every language, where it is to be another than `key`: the destination is `Item_<tagKey>`, inside the tag of a bar or a rail that has a key, as `NavigationBar_main.Item_inbox`.
Hedefin otomasyon anahtarı. Her dilde aynıdır ve `key`'den başka olması istendiğinde verilir: hedef, anahtarı olan bir bar'ın ya da rayın test etiketinin içinde `Item_<tagKey>` olur, `NavigationBar_main.Item_inbox` gibi.

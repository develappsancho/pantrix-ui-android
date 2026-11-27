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

> A badge on a destination of a navigation bar or a navigation rail: a count, or a dot where there is nothing to count.
Bir navigation bar'ın ya da bir rayın bir hedefindeki rozet: bir sayı, sayacak bir şey yoksa bir nokta.

> The badge is on the destination's icon, at the corner where lines end, with its top level with the icon's: it stays inside a bar. It is a `PantrixBadge`, as large as that is and in its colours, on a destination of any state.
Rozet hedefin ikonunun üstünde, satırların bittiği köşededir ve üstü ikonun üstüyle aynı hizadadır: bir bar'ın içinde kalır. Bir `PantrixBadge`'dir: hedef hangi durumda olursa olsun onun boyunda ve onun renklerindedir.

> TalkBack hears `contentDescription` after the destination's label, as a part of the destination: "Inbox, 3 unread". The badge is over the label, and the destination says the two itself so that the name comes first. A number alone would say nothing of what it counts, so the badge is silent without a description, which is right only where the label says it already. It has no default for that reason: null is a decision.
TalkBack `contentDescription`'ı hedefin etiketinden sonra, hedefin bir parçası olarak okur: "Gelen kutusu, 3 okunmamış". Rozet etiketin üstündedir ve ad önce gelsin diye ikisini hedef kendisi söyler. Tek başına bir sayı neyi saydığını söylemez, bu yüzden açıklaması olmayan rozet sessizdir. Bu, yalnızca etiketin bunu zaten söylediği yerde doğrudur. Bu nedenle varsayılanı yoktur: null bir karardır.

> What TalkBack says of the badge, after the destination's label, or null to say nothing.
TalkBack'in rozet için, hedefin etiketinden sonra söylediği; hiçbir şey söylememesi için null.

> The number to show, or null for a dot. It is capped as a badge's is: `99+`.
Gösterilecek sayı; nokta için null. Bir rozetinki gibi sınırlanır: `99+`.

> The colour role the badge is filled from.
Rozetin dolgusunu aldığı renk rolü.

> The badge's own colours, in place of its tone's: the ones it sets, with the tone's for the rest.
Rozetin, tonunun renkleri yerine kendi renkleri: verdikleri kullanılır, gerisi tonunkidir.

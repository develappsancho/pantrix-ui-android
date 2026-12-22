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

> The number to show, or null for a dot. Above `maxCount` it reads that number and a plus, as a badge's does: `99+` unless told. A Long, as a queue's jobs can pass what an Int holds; the constructor that takes an Int makes the same badge. A count below zero is drawn as `0`.
Gösterilecek sayı; nokta için null. `maxCount`'un üstünde, bir rozetinki gibi, o sayıyı ve bir artıyı yazar: söylenmedikçe `99+`. Bir kuyruğun işleri bir Int'in tuttuğunu aşabildiği için bir Long'dur; Int alan kurucu aynı rozeti kurar. Sıfırın altındaki bir sayı `0` olarak çizilir.

> The colour role the badge is filled from.
Rozetin dolgusunu aldığı renk rolü.

> The badge's own colours, in place of its tone's: the ones it sets, with the tone's for the rest.
Rozetin, tonunun renkleri yerine kendi renkleri: verdikleri kullanılır, gerisi tonunkidir.

> The largest number that is written out, as a `PantrixBadge`'s: a destination whose count runs into the hundreds, as a queue's jobs, raises it to `999` and reads `186` where `99+` would hide how many. It has to be positive, and a `compact` badge has none. A bar's destination is narrow: a count of three digits is as wide as its icon.
Tam yazılan en büyük sayı, bir `PantrixBadge`'inki gibi: sayısı yüzleri bulan bir hedef, bir kuyruğun işleri gibi, onu `999`'a çıkarır ve `99+`'nın kaç olduğunu gizleyeceği yerde `186` yazar. Pozitif olmalıdır; `compact` bir rozetin böyle bir sınırı yoktur. Bir bar'ın hedefi dardır: üç haneli bir sayı ikonu kadar geniştir.

> Whether the count is written short, by the thousand, as a card writes its figure: `884.4K` and `1.2M`, in the theme's language as `PantrixStrings.compact` writes it, `884,4 B` in Turkish. Below a thousand it is written whole, and `maxCount` does not cut it. TalkBack still hears `contentDescription`.
Sayının bir kartın rakamı gibi binlerle kısaltılarak yazılıp yazılmadığı: `884.4K` ve `1.2M`, temanın dilinde `PantrixStrings.compact`'ın yazdığı gibi, Türkçede `884,4 B`. Binin altında tam yazılır ve `maxCount` onu kesmez. TalkBack yine `contentDescription`'ı okur.

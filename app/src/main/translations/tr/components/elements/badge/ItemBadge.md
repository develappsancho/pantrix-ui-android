# components/elements/badge/ItemBadge.kt

> A badge on an item of a component that draws its items itself: a tab, a destination of a navigation bar, a rail or a sidebar. It is a count, or a dot where there is nothing to count.
Öğelerini kendisi çizen bir bileşenin bir öğesindeki rozet: bir sekme; bir navigation bar'ın, bir rayın ya da bir sidebar'ın bir hedefi. Bir sayıdır, sayacak bir şey yoksa bir nokta.

> Where it stands is the component's: after a tab's label, taking its room from the label where the tab is narrow, or on a destination's icon, at the corner where lines end. It is a `PantrixBadge` in every one of them, as large as that is and in its colours, on an item of any state.
Nerede durduğuna bileşen karar verir: bir sekmenin etiketinden sonra, sekme dar kaldığında yerini etiketten alarak; ya da bir hedefin ikonunda, satırların bittiği köşede. Hepsinde bir `PantrixBadge`'dir: öğe hangi durumda olursa olsun onun boyutunda ve onun renklerindedir.

> A screen reader hears `contentDescription` after the item's label, as a part of the item: "Inbox, 3 unread". A number alone would say nothing of what it counts, so the badge is silent without a description, which is right only where the label says it already. It has no default for that reason: null is a decision.
Ekran okuyucu `contentDescription`'ı öğenin etiketinden sonra, öğenin parçası olarak okur: "Gelen kutusu, 3 okunmamış". Tek başına bir sayı neyi saydığını söylemez, bu yüzden açıklaması olmayan rozet sessiz kalır. Bu ancak etiket onu zaten söylüyorsa doğrudur. Varsayılanının olmaması bundandır: null vermek bir karardır.

> What a screen reader says of the badge, after the item's label, or null to say nothing.
Ekran okuyucunun rozet için, öğenin etiketinden sonra söylediği. Hiçbir şey söylememesi için null.

> The number to show, or null for a dot. Above `maxCount` it reads that number and a plus, as a badge's does: `99+` unless told. A Long, as a log's entries can pass what an Int holds; the constructor that takes an Int makes the same badge. A count below zero is drawn as `0`.
Gösterilecek sayı; nokta için null. `maxCount`'un üstünde, bir rozetinki gibi, o sayıyı ve bir artıyı yazar: söylenmedikçe `99+`. Bir günlüğün kayıtları bir Int'in tuttuğunu aşabildiği için bir Long'dur; Int alan kurucu aynı rozeti kurar. Sıfırın altındaki bir sayı `0` olarak çizilir.

> The colour role the badge is filled from.
Rozetin dolgusunu aldığı renk rolü.

> The badge's own colours, in place of its tone's: the ones it sets, with the tone's for the rest.
Rozetin, tonunun renkleri yerine kendi renkleri: verdikleri kullanılır, gerisi tonunkidir.

> The largest number that is written out, as a `PantrixBadge`'s: an item whose count runs into the hundreds, as a queue's jobs, raises it to `999` and reads `186` where `99+` would hide how many. It has to be positive, and a `compact` badge has none. A bar's destination is narrow: a count of three digits is as wide as its icon.
Tam yazılan en büyük sayı, bir `PantrixBadge`'inki gibi: sayısı yüzleri bulan bir öğe, bir kuyruğun işleri gibi, onu `999`'a çıkarır ve `99+`'nın kaç olduğunu gizleyeceği yerde `186` yazar. Pozitif olmalıdır; `compact` bir rozetin böyle bir sınırı yoktur. Bir bar'ın hedefi dardır: üç haneli bir sayı ikonu kadar geniştir.

> Whether the count is written short, by the thousand, as a card writes its figure: `884.4K` and `1.2M`, in the theme's language as `PantrixStrings.compact` writes it, `884,4 B` in Turkish. Below a thousand it is written whole, and `maxCount` does not cut it. A screen reader still hears `contentDescription`.
Sayının bir kartın rakamı gibi binlerle kısaltılarak yazılıp yazılmadığı: `884.4K` ve `1.2M`, temanın dilinde `PantrixStrings.compact`'ın yazdığı gibi, Türkçede `884,4 B`. Binin altında tam yazılır ve `maxCount` onu kesmez. Ekran okuyucu yine `contentDescription`'ı duyar.

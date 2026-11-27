# components/data/jsonview/JsonViewState.kt

> What a `PantrixJsonView` holds from one composition to the next, for a screen that reads it or moves it: where its lines are scrolled to, and the way to bring the line of a value into view.
Bir `PantrixJsonView`'in bir kompozisyondan ötekine tuttuğu, onu okuyan ya da hareket ettiren bir ekran için: satırlarının nereye kaydırıldığı ve bir değerin satırını ekrana getirmenin yolu.

> One state is one view's: two views given the same one would scroll each other.
Bir durum tek bir görünümündür: aynı durum verilen iki görünüm birbirini kaydırır.

> The state of the list the lines scroll in: how far they are scrolled, and which are in view.
Satırların içinde kaydığı listenin durumu: ne kadar kaydırıldıkları ve hangilerinin ekranda olduğu.

> the value's path, as `jsonViewPaths` writes one: the empty string for the text's own value, `/user/tags/0` for the first of `user`'s `tags`.
Değerin yolu, `jsonViewPaths`'in yazdığı gibi: metnin kendi değeri için boş metin, `user`'ın `tags`'inin ilki için `/user/tags/0`.

> Brings the line of the value at `path` into view, by the shorter way and no further than it has to go: a line above comes to the top, one below to the foot, and one in view already stays where it is. A view that is as tall as its lines, in a page that scrolls, asks the page to bring the line into its view, as little as that.
`path`'teki değerin satırını ekrana getirir, kısa yoldan ve gerekenden öteye gitmeden: yukarıdaki satır üste, aşağıdaki alta gelir, ekrandaki satır yerinde kalır. Kayan bir sayfada satırları kadar yüksek olan bir görünüm, satırı ekrana getirmeyi sayfadan ister, yine o kadar az kaydırarak.

> A line folded away inside an object or an array is shown first: the view that keeps what is open by itself opens the way to it, as its reader would; the view that takes `expanded` asks its `onExpandedChange` for the way, with the paths that lead to the value added, as a press asks, and the line is brought once the view is composed with them.
Bir nesnenin ya da dizinin içinde katlanmış bir satır önce gösterilir: neyin açık olduğunu kendisi tutan görünüm, okuyucunun yapacağı gibi, ona giden yolu açar; `expanded` alan görünüm yolu, değere götüren yollar eklenmiş olarak, bir basışın istediği gibi `onExpandedChange`'den ister, ve satır, görünüm onlarla kurulunca getirilir.

> A path asked for before the view was first laid out, from the effect of the screen that first shows it, waits for that.
Görünüm ilk kez yerleşmeden önce, onu ilk gösteren ekranın etkisinden istenen bir yol bunu bekler.

> whether the line is in view: false where `path` leads to nothing in the document, and in a text that is not JSON.
Satırın ekranda olup olmadığı: `path` belgede hiçbir şeye götürmüyorsa ve JSON olmayan bir metinde false.

> A `JsonViewState` that is kept over what a saved state is kept over, as its list's is: a turn of the screen, a visit to another screen and back.
Kaydedilen bir durumun korunduğu şeylerde, listesininki gibi, korunan bir `JsonViewState`: ekranın dönmesi, başka bir ekrana gidip dönmek.

> the state of the list the lines scroll in, for a screen that holds that one itself.
Satırların içinde kaydığı listenin durumu, onu kendisi tutan bir ekran için.

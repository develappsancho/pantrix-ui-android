# components/data/diffview/DiffViewState.kt

> What a `PantrixDiffView` holds from one composition to the next, for a screen that reads it or moves it: the changes it shows, the one that is shown to its reader, and where its rows are scrolled to.
Bir `PantrixDiffView`'in bir kompozisyondan ötekine tuttuğu, onu okuyan ya da hareket ettiren bir ekran için: gösterdiği değişiklikler, okuyucusuna gösterilen, ve satırlarının nereye kaydırıldığı.

> One state is one view's: two views given the same one would scroll each other.
Bir durum tek bir görünümündür: aynı durum verilen iki görünüm birbirini kaydırır.

> The state of the list the rows scroll in: how far they are scrolled, and which are in view.
Satırların içinde kaydığı listenin durumu: ne kadar kaydırıldıkları ve hangilerinin ekranda olduğu.

> The changes of what the view shows now, in their order: none before it has compared its texts.
Görünümün şimdi gösterdiklerinin değişiklikleri, sırayla: metinlerini karşılaştırmadan önce hiçbiri.

> The place among `changes` of the change shown to the reader, drawn with a bar down its start, or null for none. `scrollToChange` sets it, and so do Alt and the down and up arrows in the view; a screen sets it itself to mark a change without moving the view, and to null to take the mark away. A place no change has marks nothing.
Okuyucuya gösterilen değişikliğin `changes` arasındaki sırası, başından inen bir çubukla çizilir, ya da hiçbiri için null. `scrollToChange` onu belirler, görünümdeki Alt ile aşağı ve yukarı oklar da; bir ekran görünümü kaydırmadan bir değişikliği işaretlemek için onu kendisi verir, işareti kaldırmak için null verir. Hiçbir değişikliğin olmadığı bir sıra hiçbir şeyi işaretlemez.

> Shows the change at `index` of `changes` and brings it into view, by the shorter way and no further than it has to go: a change above comes to the top, one below to the foot, one taller than the view with its first row at the top, and one in view already stays where it is. A change asked for before the view has compared its texts and been laid out waits for that.
`changes`'in `index`'teki değişikliğini gösterir ve ekrana getirir, kısa yoldan ve gerekenden öteye gitmeden: yukarıdaki değişiklik üste, aşağıdaki alta, görünümden uzun olan ilk satırı üstte gelir, ekrandaki yerinde kalır. Görünüm metinlerini karşılaştırıp yerleşmeden önce istenen bir değişiklik bunu bekler.

> whether there is such a change: false for a place `changes` has not.
Böyle bir değişikliğin olup olmadığı: `changes`'in tutmadığı bir sıra için false.

> A `DiffViewState` that is kept over what a saved state is kept over, as its list's is: a turn of the screen, a visit to another screen and back. Which change is shown is not kept: the texts may be others by then.
Kaydedilen bir durumun korunduğu şeylerde, listesininki gibi, korunan bir `DiffViewState`: ekranın dönmesi, başka bir ekrana gidip dönmek. Hangi değişikliğin gösterildiği korunmaz: metinler o zamana başka olabilir.

> the state of the list the rows scroll in, for a screen that holds that one itself.
Satırların içinde kaydığı listenin durumu, onu kendisi tutan bir ekran için.

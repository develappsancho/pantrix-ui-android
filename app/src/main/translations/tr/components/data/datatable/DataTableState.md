# components/data/datatable/DataTableState.kt

> What a `PantrixDataTable` holds from one composition to the next, for a screen that reads it, keeps it or changes it: where the rows are scrolled to, how far the columns are scrolled sideways, and the widths the columns were given at the ends of their headers.
Bir `PantrixDataTable`'ın bir bileşimden ötekine tuttuğu, onu okuyan, saklayan ya da değiştiren bir ekran için: satırların nereye kaydırıldığı, kolonların yana ne kadar kaydırıldığı ve kolonlara başlıklarının sonunda verilen genişlikler.

> One state is one table's: two tables given the same one would scroll each other's columns.
Bir durum bir tablonundur: aynı durum verilen iki tablo birbirinin kolonlarını kaydırırdı.

> The state of the list the rows scroll in, where the table is told a height.
Tabloya yükseklik söylendiğinde satırların içinde kaydığı listenin durumu.

> The widths columns were given after the table laid them out, by their keys: by the arrow keys at the end of a resizable column's header, by a screen reader there, or by the screen itself, which may write them. A width kept from the last visit goes in here, and an empty map gives every column back the width the table makes it. A column that is not named is as wide as the table makes it.
Tablo kolonları yerleştirdikten sonra onlara verilen genişlikler, anahtarlarına göre: genişliği değiştirilebilen bir kolonun başlığının sonundaki ok tuşlarıyla, oradaki ekran okuyucuyla ya da ekranın kendisince; ekran bunları yazabilir. Son ziyaretten saklanan bir genişlik buraya konur; boş bir harita her kolona tablonun verdiği genişliği geri verir. Adı geçmeyen kolon tablonun verdiği genişliktedir.

> How far the columns are scrolled from their start, in pixels: nought at rest. Their start is at the right where the table is read from there.
Kolonların başlarından ne kadar kaydırıldığı, piksel olarak: dururken sıfır. Tablo sağdan okunuyorsa başları sağdadır.

> How far the columns can be scrolled, in pixels: nought while every column fits the table.
Kolonların ne kadar kaydırılabildiği, piksel olarak: her kolon tabloya sığarken sıfır.

> Scrolls the columns `pixels` further from their start at once, or back towards it by a negative distance, no further than their two ends. Returns how far they went.
Kolonları bir anda başlarından `pixels` kadar öteye, eksi bir uzaklıkla da başlarına doğru kaydırır; iki uçlarından öteye değil. Ne kadar gittiklerini döner.

> how far the columns scroll, in pixels: further from their start, or back towards it where it is less than nought.
kolonların piksel olarak ne kadar kaydığı: başlangıçlarından uzağa, ya da sıfırdan küçükse başlangıçlarına doğru.

> Scrolls the columns as `scrollColumnsBy` does, with the motion a fling has.
Kolonları `scrollColumnsBy` gibi, bir fırlatmanın hareketiyle kaydırır.

> Brings the column with `columnKey` into view at once, by the shorter way, and no further than it has to go. Nothing happens for a column that is in view already, one that is pinned, or one the table does not have.
`columnKey` anahtarlı kolonu bir anda, kısa yoldan ve gerektiğinden öteye gitmeden görünür yere getirir. Zaten görünen, sabitlenmiş ya da tabloda olmayan bir kolon için hiçbir şey olmaz.

> Brings the column with `columnKey` into view as `scrollToColumn` does, with a motion.
`columnKey` anahtarlı kolonu `scrollToColumn` gibi, bir hareketle görünür yere getirir.

> Keeps how far the columns are scrolled and the widths they were given, for a state that is to come back as it was: `rememberSaveable(saver = DataTableState.saver(listState)) { DataTableState(listState) }`. Where the rows are is `listState`'s own to keep.
Olduğu gibi geri gelecek bir durum için kolonların ne kadar kaydırıldığını ve onlara verilen genişlikleri saklar: `rememberSaveable(saver = DataTableState.saver(listState)) { DataTableState(listState) }`. Satırların nerede olduğunu saklamak `listState`'in kendi işidir.

> A `DataTableState` that is kept over what a saved state is kept over: a turn of the screen, a visit to another screen and back.
Saklanan bir durumun korunduğu her şeyde korunan bir `DataTableState`: ekranın dönmesi, başka bir ekrana gidip geri gelmek.

> the state of the list the rows scroll in, for a screen that holds that one itself.
satırların içinde kaydığı listenin durumu, onu kendisi tutan bir ekran için.

# foundation/adaptive/WindowPosture.kt

> A fold or a hinge in a window: a folding feature of Jetpack WindowManager's.
Penceredeki bir kat yeri ya da menteşe: Jetpack WindowManager'ın bir katlanma özelliği.

> Where it is, in pixels and in the window's coordinates. A fold in one screen has no thickness: its bounds are a line, as wide as zero. A hinge between two screens is as wide as the gap. Two panes split at the fold leave this strip between them, and what is touched keeps clear of it.
Nerede olduğu, piksel cinsinden ve pencerenin koordinatlarında. Tek ekrandaki bir kat yerinin kalınlığı yoktur: sınırları sıfır genişliğinde bir çizgidir. İki ekran arasındaki bir menteşe aradaki boşluk kadar geniştir. Kat yerinde bölünen iki panel aralarında bu şeridi bırakır, dokunulan şeyler de ondan uzak durur.

> Which way it runs.
Hangi yönde uzandığı.

> Whether the device is held partly open, the two halves at an angle. Opened flat, it is not.
Cihaz kısmen açık mı tutuluyor, iki yarı birbirine açılı mı. Düz açılmışsa değildir.

> Whether the window is in two pieces here, with nothing to be laid across: a fold held half open, or a hinge between two screens at any angle. A fold opened flat separates nothing.
Pencere burada, üstüne hiçbir şey yerleştirilemeyecek biçimde iki parça mı: yarı açık tutulan bir kat yeri ya da hangi açıda olursa olsun iki ekran arasındaki bir menteşe böyledir. Düz açılmış bir kat yeri hiçbir şeyi ayırmaz.

> Whether it hides a strip of the window, as a hinge between two screens does.
Pencerenin bir şeridini gizliyor mu: iki ekran arasındaki bir menteşe gizler.

> The folds Jetpack WindowManager reports for the activity's window, followed as the device is folded, opened and turned. Flat on a device with no fold, and for content that is in no activity. An app that reads a fold by its own means gives its posture to `rememberPantrixWindow` instead.
Jetpack WindowManager'ın etkinliğin penceresi için bildirdiği kat yerleri; cihaz katlandıkça, açıldıkça ve döndükçe izlenir. Kat yeri olmayan bir cihazda ve hiçbir etkinlikte olmayan içerik için düzdür. Bir kat yerini kendi yoluyla okuyan bir uygulama onun yerine duruşunu `rememberPantrixWindow`'a verir.

> A device with window extensions 9 or later tells its folds at once, and the first composition has them. An older one is flat in the first composition: its folds come with WindowManager's first report, a moment later.
Pencere uzantıları 9 ya da sonrası olan bir cihaz kat yerlerini hemen söyler ve ilk kompozisyon onlarla kurulur. Daha eskisi ilk kompozisyonda düzdür: kat yerleri WindowManager'ın ilk bildirimiyle, bir an sonra gelir.

> Which way a fold runs across its window.
Bir kat yerinin penceresini hangi yönde kestiği.

> From the top of the window to its bottom: the two halves are side by side.
Pencerenin üstünden altına: iki yarı yan yanadır.

> From one side of the window to the other: one half is above the other.
Pencerenin bir yanından ötekine: yarılardan biri ötekinin üstündedir.

> How the window's device is folded: the folds that cross the window, and none on a device that has none.
Pencerenin cihazının nasıl katlandığı: pencereyi kesen kat yerleri. Kat yeri olmayan cihazda hiçbiri yoktur.

> The two postures a layout is written for are `isBook` and `isTabletop`. A fold opened flat is in `folds` and changes nothing: the screen is one piece.
Bir düzen iki duruş için yazılır: `isBook` ve `isTabletop`. Düz açılmış bir kat yeri `folds`'tadır ve hiçbir şeyi değiştirmez: ekran tek parçadır.

> The folds crossing the window.
Pencereyi kesen kat yerleri.

> Held half open with the fold upright, like a book: two panes side by side, split at the fold, with nothing across it.
Cihaz kitap gibi tutuluyor, yarı açık ve kat yeri dikey: yan yana iki panel, kat yerinden bölünmüş. Kat yerinin üstünden hiçbir şey geçmez.

> Held half open with the fold lying across, like a laptop on a table: what is looked at goes above the fold; controls, forms and the navigation go below it.
Cihaz masadaki bir dizüstü gibi tutuluyor, yarı açık ve kat yeri yatay: bakılacaklar kat yerinin üstüne, kontroller, formlar ve gezinme altına gelir.

> The fold the window is in two pieces at, or null when it is one piece: content keeps clear of this one.
Pencereyi iki parçaya ayıran kat yeri, pencere tek parçaysa null. İçerik bu kat yerinden kaçınır.

> No fold: every phone and tablet that does not fold.
Kat yeri yok: katlanmayan her telefon ve tablet.

# components/container/twopane/TwoPane.kt

> Two panes beside or above each other, meeting at the window's fold where one divides the room.
Yan yana ya da üst üste iki bölme; pencerenin bir katlanması yeri ikiye bölüyorsa orada buluşurlar.

> split view, dual pane, foldable, side by side, split screen
bölünmüş görünüm, çift bölme, katlanabilir, yan yana, bölünmüş ekran

> Two panes in one room: beside each other or one above the other, split at the window's fold where one divides the room.
Aynı yerde iki panel: yan yana ya da alt alta. Pencerenin bir kat yeri bu yeri ayırıyorsa oradan bölünür.

> **Where they meet.** A fold that divides the room the way the panes stand, upright for panes beside each other and lying across for panes one above the other, is where they meet: each pane is on one side of it, and the strip it covers, the fold's `bounds`, is the gap: a hinge's width between two screens, and none for a fold in one screen. Elsewhere `firstSize` says how much the first pane takes and `gap` stands between them.
**Nerede buluşurlar.** Yeri panellerin durduğu yönde ayıran bir kat yeri, yan yana paneller için dikey, alt alta paneller için yatay olanı, panellerin buluştuğu yerdir: her panel onun bir yanındadır ve örttüğü şerit, kat yerinin `bounds`'u, aradaki boşluktur: iki ekran arasında bir menteşe genişliği, tek ekrandaki bir kat yeri için hiç. Başka her yerde birinci panelin ne kadar aldığını `firstSize` söyler ve aralarında `gap` durur.

> **Which fold.** The fold is the window's where it crosses this room, so a pair of panes in part of a window splits at the fold only where the fold runs through it. A foldable held like a book splits panes beside each other; one on a table, panes one above the other.
**Hangi kat yeri.** Kat yeri pencerenindir ve bu yeri kestiği yerde sayılır: pencerenin bir parçasındaki iki panel, kat yeri ancak içlerinden geçiyorsa oradan bölünür. Kitap gibi tutulan bir katlanabilir yan yana panelleri, masaya konan alt alta panelleri böler.

> **Reading direction.** Beside each other, the first pane is at the start: on the right where the language is read from right to left. A fold stays where it is on the screen, and the first pane is on its start side.
**Okuma yönü.** Yan yana iki panelin birincisi baştadır: sağdan sola okunan bir dilde sağda. Kat yeri ekranda olduğu yerde kalır; birinci panel onun baş tarafındadır.

> **Room.** The panes take the whole room across: beside each other, as tall as the room, or as tall as the taller of them where the room's height is not bounded. Along the split the room is to be bounded.
**Yer.** Paneller bölünmeye dik yönde bütün yeri alır: yan yana iki panel yer kadar yüksektir, yerin yüksekliği sınırsızsa uzun olanı kadar. Bölünme yönünde yer sınırlı olmalıdır.

> **Both, always.** The two panes are always shown. A layout that shows one where there is no room for two asks the window first: `PantrixTheme.window.paneCount()`.
**Hep ikisi.** İki panel her zaman gösterilir. İkisine yer olmayan yerde birini gösteren bir düzen önce pencereye sorar: `PantrixTheme.window.paneCount()`.

> **A handle.** Given `onFirstSizeChange`, a handle stands in the gap, by which a finger, a mouse and a keyboard make the first pane larger and smaller: upright between panes beside each other, lying across between panes one above the other. It reports the first pane's size in the kind `firstSize` is given in, a share or a size of its own, and the caller keeps it: the panes move once `firstSize` is the size reported. A drag keeps each pane at least 120dp along the split. TalkBack is told the first pane's share of the room, as a value it can set. Where a fold divides the room there is no handle: the fold places the panes. The handle is as large as a list's handle in a `PantrixListDetailScaffold`, by `ListDetailScaffoldStyle`, and is drawn in `handleColors`. It is caught by a strip a finger wide, which lies over the panes' edges where the gap is narrower: a touch on it reaches the pane under it too, so that a tap there is the pane's and only a drag along the split moves the handle. A mouse on the strip is the handle's alone.
**Tutamak.** `onFirstSizeChange` verilince aradaki boşlukta bir tutamak durur; parmak, fare ve klavye birinci paneli onunla büyütür ve küçültür: yan yana paneller arasında dik, alt alta paneller arasında yatay durur. Birinci panelin boyutunu `firstSize` hangi türle verildiyse, bir pay ya da kendi bir boyut, o türle bildirir; onu çağıran tutar: paneller `firstSize` bildirilen boyut olunca yer değiştirir. Bir sürükleme her paneli bölünme boyunca en az 120dp'de tutar. TalkBack'e birinci panelin yerdeki payı, değiştirebileceği bir değer olarak söylenir. Bir kat yeri yeri ikiye ayırıyorsa tutamak yoktur: panelleri kat yeri dizer. Tutamak, bir `PantrixListDetailScaffold`'daki listenin tutamağı kadardır, `ListDetailScaffoldStyle` ile, ve `handleColors` ile çizilir. Parmak genişliğinde bir şeritten tutulur; boşluk daha darsa şerit panellerin kenarına taşar: üstündeki bir dokunuş alttaki panele de ulaşır, öyle ki orada bir dokunuş panelindir ve tutamağı yalnızca bölünme yönündeki bir sürükleme taşır. Şeritteki bir fare yalnızca tutamağındır.

> **Automation.** The pair is tagged `TwoPane_<tagKey>` and its handle `TwoPaneHandle_<tagKey>`.
**Otomasyon.** Çiftin etiketi `TwoPane_<tagKey>`, tutamağınınki `TwoPaneHandle_<tagKey>`'dir.

> the first pane: at the start beside the second, or above it.
birinci panel: ikincinin yanındayken başta, alt altayken üstte.

> the second pane.
ikinci panel.

> the room the two panes have.
iki panelin paylaştığı yer.

> which way the panes stand.
panellerin hangi yönde durduğu.

> how much the first pane takes where no fold divides the room: half by default.
yeri bir kat yeri ayırmıyorsa birinci panelin ne kadar aldığı: varsayılanı yarısı.

> the room between the panes where no fold divides it: the layout's gutter by default.
yeri bir kat yeri ayırmıyorsa paneller arasındaki boşluk: varsayılanı düzenin sütun arası.

> called with the first pane's size as a drag or a key of the handle makes it, or `null` for no handle: the panes stay as `firstSize` says.
tutamağın bir sürüklemesinin ya da bir tuşunun yaptığı birinci panel boyutuyla çağrılır; `null` ise tutamak yoktur: paneller `firstSize`'ın dediği gibi kalır.

> the colours of the handle's bar, each one left out the theme's.
tutamağın çubuğunun renkleri; verilmeyen her biri temanınki.

> the key of the pair's automation tag.
panel çiftinin otomasyon etiketinin anahtarı.

> Which way two panes stand: beside each other, or one above the other.
İki panelin hangi yönde durduğu: yan yana ya da alt alta.

> The first pane at the start, the second at the end: a list and what is chosen in it.
Birinci panel başta, ikincisi sonda: bir liste ve onda seçilen.

> The first pane above, the second below: what is looked at, and the controls under it.
Birinci panel üstte, ikincisi altta: bakılan ve altında kontrolleri.

> How much of the room the first pane takes, where no fold says where the panes meet. The second pane takes the rest, past the gap.
Panellerin nerede buluşacağını bir kat yeri söylemiyorsa birinci panelin yerden ne kadar aldığı. İkinci panel boşluktan sonra kalanı alır.

> The first pane's share, from 0 to 1.
Birinci panelin payı, 0 ile 1 arasında.

> A share of the room the panes have between them, the gap left out: `0.5f` is half each.
Panellerin paylaştığı yerden, boşluk düşüldükten sonra bir pay: `0.5f` her birine yarısıdır.

> The first pane's width beside the second, or its height above it.
Birinci panelin, ikincinin yanındayken genişliği, üstündeyken yüksekliği.

> A size of its own: a list as wide as 360dp, whatever the window. A room smaller than it and the gap gives the first pane all there is.
Kendine ait bir boyut: pencere ne olursa olsun 360dp genişliğinde bir liste. Yer bu boyut ile boşluktan küçükse birinci panel olanın hepsini alır.

> **Each pane a window.** What a pane holds is told the pane as its window: `PantrixTheme.window`, its classes and `PantrixTheme.layout` answer for the pane's room, so that a list in a narrow pane lays itself out as on a phone. The posture stays the window's, and a fold is found where it crosses a pane. A pair that fills the window tells its panes their rooms at once; in one that takes a part of it, a pane is told its room a frame after it is laid out.
**Her panel bir pencere.** Panelin içindekine panel pencere olarak söylenir: `PantrixTheme.window`, sınıfları ve `PantrixTheme.layout` panelin yerine göre cevap verir; böylece dar bir paneldeki liste kendini bir telefondaki gibi dizer. Duruş pencerenin kalır; kat yeri bir paneli kestiği yerde bulunur. Pencereyi dolduran bir çift panellerine yerlerini hemen söyler; pencerenin bir bölümünü alan bir çiftte panele yeri, yerleştirildikten bir kare sonra söylenir.

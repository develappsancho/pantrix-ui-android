# foundation/adaptive/Panes.kt

> How many panes a layout lays side by side in this window, at most `maxPanes`: one in a Compact window and in a Medium one, two from Expanded on, three from Large on. A window that a fold divides upright, a foldable held like a book or a hinge between two screens, takes two at any width: one on each side of the fold.
Bir düzenin bu pencerede yan yana dizdiği panel sayısı, en çok `maxPanes`: Compact ve Medium bir pencerede bir, Expanded'dan itibaren iki, Large'dan itibaren üç. Dikey bir kat yerinin ayırdığı pencere, kitap gibi tutulan bir katlanabilir ya da iki ekran arasındaki bir menteşe, her genişlikte iki alır: kat yerinin iki yanında birer tane.

> The gap between the panes is the layout's gutter, `PantrixTheme.layout.gutter`, and where a fold divides the window the panes meet at it: the fold's bounds are the gap there.
Paneller arasındaki boşluk düzenin sütun arasıdır, `PantrixTheme.layout.gutter`. Bir kat yeri pencereyi ayırıyorsa paneller orada buluşur: aradaki boşluk kat yerinin sınırlarıdır.

> the most panes the layout has: two for a list and its detail, three with a pane beside them.
düzenin en çok kaç paneli olduğu: bir liste ve detayı için iki, yanlarında bir panel daha varsa üç.

> The folds of `window` where they cross the node `FoldsInNode.modifier` is put on.
`window`'un kat yerleri, `FoldsInNode.modifier`'ın konduğu düğümü kestikleri yerde.

> the window whose folds are asked: the one the content is told of unless given.
kat yerleri sorulan pencere: verilmezse içeriğe bildirilen pencere.

> The window's folds where they cross one node, in the node's own coordinates and in pixels: what a layout that splits its room at a fold measures by. Put `modifier` on the node; `folds` follows the node as it moves and is resized, the window as it changes and the device as it is folded.
Pencerenin kat yerleri, bir düğümü kestikleri yerde, düğümün kendi koordinatlarında ve piksel cinsinden: yerini bir kat yerinden bölen bir düzenin ölçerken baktığı. `modifier`'ı düğüme koyun; `folds` düğüm yer değiştirdikçe ve boyutu değiştikçe, pencere değiştikçe ve cihaz katlandıkça onu izler.

> A node the fold does not cross has none. Until the node is first placed the folds are where they would be in a node that starts at the window's corner, as one filling the window does.
Kat yerinin kesmediği bir düğümün kat yeri yoktur. Düğüm ilk kez yerleştirilene kadar kat yerleri, pencereyi dolduran bir düğüm gibi pencerenin köşesinden başlayan bir düğümde olacakları yerdedir.

> Placed on the node whose folds are asked. It follows where the node is in the window, and so a node a page scrolls past the fold is measured again as it goes.
Kat yerleri sorulan düğüme konur. Düğümün penceredeki yerini izler: bir sayfanın kat yerinin önünden kaydırdığı düğüm, kaydıkça yeniden ölçülür.

> The folds crossing the node, their bounds in its coordinates.
Düğümü kesen kat yerleri; sınırları düğümün koordinatlarında.

> The fold that divides the node, if one does: the first of `folds` that separates.
Düğümü ayıran kat yeri, varsa: `folds`'un ayıran ilki.

> A box that is a window of its own: its content is told `window` as the window it is in, and the folds of `window` are where they are in this box, its top start corner the window's. What a preview of a screen at a size, a frame of a design tool or a catalogue's window picker draws a window in.
Kendi başına bir pencere olan kutu: içeriğine içinde durduğu pencere olarak `window` bildirilir ve `window`'un kat yerleri, kutunun üst baş köşesi pencereninki olarak, bu kutuda yerlerindedir. Bir ekranın belli bir boyuttaki önizlemesi, bir tasarım aracının çerçevesi ya da bir kataloğun pencere seçicisi bir pencereyi bunun içinde çizer.

> The folds of the window the app is in are in that window's coordinates; within a frame they are in the frame's. A layout that splits at a fold finds it with `rememberFoldsInNode`, wherever it is drawn. A frame drawn smaller or larger, in a scaled layer, keeps its content's folds where they are in the content: the fold is scaled with them.
Uygulamanın içinde durduğu pencerenin kat yerleri o pencerenin koordinatlarındadır; bir çerçevenin içinde çerçevenin koordinatlarında. Bir kat yerinden bölen düzen onu, nerede çizilirse çizilsin, `rememberFoldsInNode` ile bulur. Ölçeklenmiş bir katmanda küçük ya da büyük çizilen çerçeve, içeriğinin kat yerlerini içerikte oldukları yerde tutar: kat yeri içerikle birlikte ölçeklenir.

> the window the content is told of; null for the window the box is in, so that a picker offering the real window beside made-up ones keeps the content where it is in the composition, its state with it, whichever is chosen.
içeriğe bildirilen pencere; kutunun içinde durduğu pencere için null. Böylece gerçek pencereyi uydurulmuş pencerelerin yanında sunan bir seçici, hangisi seçilirse seçilsin, içeriği kompozisyondaki yerinde ve durumuyla birlikte tutar.

> the box's modifier. The window's top start corner is where its content starts, inside the modifier's padding and border.
kutunun modifier'ı. Pencerenin üst baş köşesi içeriğinin başladığı yerdir: modifier'ın iç boşluğunun ve kenarlığının içinde.

> what the window holds.
pencerenin içindekiler.

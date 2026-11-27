# components/data/treeview/TreeNode.kt

> One node of a `PantrixTreeView` or a `PantrixLazyTreeView`, and the nodes under it.
Bir `PantrixTreeView`'ün ya da bir `PantrixLazyTreeView`'ün bir düğümü ve onun altındaki düğümler.

> What tells this node from every other one in the tree: what the tree's `expanded` and `selected` hold for it. It is the same in every language, so a translated screen opens and chooses the same nodes, and no two nodes of a tree have one key.
Bu düğümü ağaçtaki her düğümden ayıran şey: ağacın `expanded`'ının ve `selected`'ının onun için tuttuğu. Her dilde aynıdır, böylece çevrilmiş bir ekran aynı düğümleri açar ve seçer; bir ağaçta iki düğüm aynı anahtarı taşımaz.

> What the row says, and the node's name for a screen reader.
Satırın yazdığı ve düğümün ekran okuyucuya söylenen adı.

> The nodes under this one, in the order they are shown. A node with none is a leaf, unless `hasChildren` says that its children are still to come.
Bunun altındaki düğümler, gösterildikleri sırayla. Hiç çocuğu olmayan düğüm bir yapraktır, `hasChildren` çocuklarının daha geleceğini söylemedikçe.

> Drawn before the label, or null for none: a folder, a file's kind. A screen reader passes over it.
Adın önüne çizilen, ya da hiçbiri için null: bir klasör, bir dosyanın türü. Ekran okuyucu onu okumaz.

> A short text at the row's end, or null for none: how many things the node holds, how large a file is. It is read with the label.
Satırın sonunda kısa bir yazı, ya da hiçbiri için null: düğümün kaç şey tuttuğu, bir dosyanın ne kadar büyük olduğu. Adla birlikte okunur.

> Whether the node can be chosen or checked. One that cannot is written in the disabled text's colour, and its branch still opens and closes.
Düğümün seçilip işaretlenebilip işaretlenemeyeceği. Seçilemeyen düğüm devre dışı yazının rengiyle yazılır, dalı yine açılıp kapanır.

> Whether the node is a branch: its twisty is drawn and it opens, even while `children` is still empty, for a tree that loads a level when it is opened.
Düğümün bir dal olup olmadığı: `children` henüz boşken bile oku çizilir ve açılır; açılınca bir seviyesini yükleyen ağaç için.

> `label` in styles of its own, or null to draw it as it is: the colours of a document's syntax, a part in bold. It is `label`'s text and nothing else, so that what a filter finds is marked over its styles; a screen reader and a filter read `label`. The chosen row and a row that cannot be chosen keep its styles but its colours, and write it in their own: the same node serves a row whether it is chosen or not. A style with a `background`, a mark of the app's own, keeps its colour there, the one that reads on its fill.
Kendi biçimleriyle `label`, ya da onu olduğu gibi çizmek için null: bir belgenin sözdizimi renkleri, kalın yazılmış bir parça. Metni `label`'ınkidir, başka bir şey değil; böylece bir süzmenin bulduğu, biçimlerinin üstüne işaretlenir. Ekran okuyucu ve süzme `label`'ı okur. Seçili satır ve seçilemeyen bir satır onun renkleri dışındaki biçimlerini korur ve onu kendi renkleriyle yazar: aynı düğüm, satır seçili olsun olmasın işini görür. `background`'u olan bir biçim, uygulamanın kendi işareti, orada da rengini korur: dolgusunun üstünde okunan renk odur.

> How many children a branch whose children are still to come will have, where the node knows it: what a screen reader is told of the closed row, as it is told the number of the children a branch holds. Null, the default, counts `children`, or what the tree's source holds under the node.
Çocukları henüz gelmemiş bir dalın, düğüm biliyorsa, kaç çocuğu olacağı: ekran okuyucuya kapalı satırda, bir dalın tuttuğu çocukların sayısı gibi söylenen. Null, varsayılan, `children`'ı ya da ağacın kaynağının düğümün altında tuttuğunu sayar.

> The row's automation key, the same in every language, where it is to be another than `key`: the row is `Node_<tagKey>`, inside the tag of a tree that has a key, as `TreeView_files.Node_src`.
Satırın otomasyon anahtarı, her dilde aynı, `key`'den başka olması gerektiğinde: satır, anahtarı olan bir ağacın etiketinin içinde `Node_<tagKey>` olur, `TreeView_files.Node_src` gibi.

> How the rows of a `PantrixTreeView` and a `PantrixLazyTreeView` are chosen.
Bir `PantrixTreeView`'ün ve bir `PantrixLazyTreeView`'ün satırlarının nasıl seçildiği.

> None is chosen: a press on a row opens its branch or closes it.
Hiçbiri seçilmez: bir satıra basmak dalını açar ya da kapatır.

> One row at a time: a press chooses it and lets go of the one chosen before.
Bir seferde bir satır: basmak onu seçer ve önce seçileni bırakır.

> Any number of rows, each by a checkbox: a branch checks everything under it, and shows a dash where only some of what is under it is checked.
İstenildiği kadar satır, her biri bir onay kutusuyla: bir dal altındaki her şeyi işaretler; altındakilerin yalnızca bir kısmı işaretliyse bir çizgi gösterir.

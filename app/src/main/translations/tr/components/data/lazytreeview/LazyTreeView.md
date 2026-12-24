# components/data/lazytreeview/LazyTreeView.kt

> A hierarchy of many rows that scrolls and composes only the rows in view: a document's values, a project's files, brought into view by key.
Yalnızca görünen satırlarını kompoze eden, kayan, çok satırlı bir hiyerarşi: bir belgenin değerleri, bir projenin dosyaları; anahtarıyla görünüme getirilir.

> large tree, lazy tree, virtualized tree, document outline, json tree, scrolling tree
büyük ağaç, tembel ağaç, sanallaştırılmış ağaç, belge taslağı, json ağacı, kayan ağaç

> A hierarchy of many rows that scrolls in a room of its own: a document's values, a project's files, an outline of thousands of headings. Only the rows in view are composed: a tree of a hundred thousand open rows composes what the screen shows. A tree of a few dozen rows that stands in a page that scrolls is a `PantrixTreeView`.
Kendi alanında kayan, çok satırlı bir hiyerarşi: bir belgenin değerleri, bir projenin dosyaları, binlerce başlıklı bir taslak. Yalnızca görünen satırlar kompoze edilir: yüz bin açık satırlı bir ağaç ekranın gösterdiğini kompoze eder. Kaydıran bir sayfada duran birkaç düzine satırlık ağaç bir `PantrixTreeView`'dür.

> It is the `PantrixTreeView`'s sibling, of the same rows: which branches are open and which rows are chosen are the caller's state (`expanded`, `selected`), a press chooses, checks, or opens and closes as the `selection` has it, a branch whose children are still to come shows a spinner while its key is in `loading`, and a `filter` shows what holds it, marked, and the branches it stands in. A node's styled label, the style's type for the labels, what `trailing` draws at each row's end and what `rowAction` does there are the same as there.
`PantrixTreeView`'ün kardeşidir, satırları aynıdır: hangi dalların açık, hangi satırların seçili olduğu çağıranın durumudur (`expanded`, `selected`); bir basış `selection` nasıl diyorsa seçer, işaretler ya da açıp kapatır; çocukları henüz gelmemiş bir dal, anahtarı `loading`'deyken dönen bir gösterge gösterir; `filter` onu taşıyanı işaretleyerek ve durduğu dallarla gösterir. Bir düğümün biçimli etiketi, stilin etiketler için yazısı, `trailing`'in her satırın sonuna çizdiği ve `rowAction`'ın orada yaptığı orada nasılsa öyledir.

> **Scrolling.** `state` holds where the rows are scrolled to: `state.scrollToKey(key)` brings a shown row into view, the one a reader chose in a document's text or a search found. Opened and closed branches come and go with the theme's motion, and the rows under them move up and down with it.
**Kaydırma.** `state` satırların nereye kaydığını tutar: `state.scrollToKey(key)` görünen bir satırı görünüme getirir; okuyucunun bir belgenin metninde seçtiğini ya da bir aramanın bulduğunu. Açılan ve kapanan dallar temanın hareketiyle gelip gider, altlarındaki satırlar onunla aşağı yukarı kayar.

> **With the keyboard** it is one stop for Tab: the row the focus was on last while it is in view, and else the chosen row in view or the first row in view, for the focus is not sent to a row out of sight. The arrows, Home and End, the letters and `*` walk the rows as in its sibling, and the tree scrolls to the row they reach. Enter and Space press the row, and Shift+Enter runs its action.
**Klavyeyle** Tab için tek duraktır: odağın en son durduğu satır görünürdeyse o, değilse görünürdeki seçili satır ya da görünürdeki ilk satır; çünkü odak gözden uzak bir satıra gönderilmez. Oklar, Home ve End, harfler ve `*` satırlarda kardeşindeki gibi gezer, ağaç vardıkları satıra kayar. Enter ve Space satıra basar, Shift+Enter satırın eylemini çalıştırır.

> **To a screen reader** a row is its label, what stands at its end, how many children a closed branch has and how deep it stands, in the theme's words; the tree is a list that scrolls, and its rows are read in the order they stand.
**Ekran okuyucuya** bir satır, temanın sözleriyle etiketi, sonunda duranlar, kapalı bir dalın kaç çocuğu olduğu ve ne kadar derinde durduğudur; ağaç kayan bir listedir ve satırları durdukları sırayla okunur.

> **Its size.** The tree is as wide as the room it is given. It is as tall as its open rows up to the room it is given, or as tall as `modifier` makes it, and its rows scroll inside that; it is given a height of its own in a column that scrolls. A scroll bar stands at the end of its rows.
**Boyutu.** Ağaç kendisine verilen yer kadar geniştir. Verilen yere kadar açık satırları kadar uzun ya da `modifier`'ın verdiği boydadır, satırları onun içinde kayar; kaydıran bir sütunda kendi boyu verilir. Satırlarının sonunda bir kaydırma çubuğu durur.

> the nodes at the top of the tree, in the order they are shown. No two nodes of the tree have one key.
ağacın en üstündeki düğümler, gösterildikleri sırayla. Ağacın iki düğümü aynı anahtarı taşımaz.

> the keys of the branches that are open.
açık dalların anahtarları.

> called with the keys that are to be open after a branch was opened or closed. The tree changes nothing by itself.
bir dal açılınca ya da kapanınca açık olması gereken anahtarlarla çağrılır. Ağaç kendiliğinden bir şey değiştirmez.

> the tree's modifier. The tree is as wide as the room it is given; its height is said above.
ağacın modifier'ı. Ağaç kendisine verilen yer kadar geniştir; boyu yukarıda söylenir.

> where the rows are scrolled to, for a screen that reads it or brings a row into view.
satırların nereye kaydığı; onu okuyan ya da bir satırı görünüme getiren bir ekran için.

> how rows are chosen: not at all, one at a time, or by checkboxes.
satırların nasıl seçildiği: hiç, birer birer ya da onay kutularıyla.

> the keys of the chosen rows, or of the checked ones.
seçili satırların ya da işaretlilerin anahtarları.

> called with the keys that are to be chosen, or checked, after a press. `null` leaves the rows as `selected` has them, and a press on a row opens its branch or closes it.
bir basıştan sonra seçili ya da işaretli olması gereken anahtarlarla çağrılır. `null` satırları `selected`'ın tuttuğu gibi bırakır; bir satıra basmak dalını açar ya da kapatır.

> the keys of the branches whose children are being loaded: a spinner stands in their twisty's place.
çocukları yüklenen dalların anahtarları: oklarının yerinde dönen bir gösterge durur.

> what the rows' labels are to hold for the rows to be shown, or nothing for all of them.
satırların gösterilmesi için etiketlerinin taşıması gereken, ya da hepsi için hiçbir şey.

> whether a faint line runs down from each open branch's twisty along what it holds.
açık her dalın okundan altındakilerin boyunca soluk bir çizginin inip inmediği.

> what each row draws at its end for its node, after the node's own trailing text, or null for nothing. It is read with the row and takes no press of its own.
her satırın kendi düğümü için sonuna, düğümün kendi sondaki yazısından sonra çizdiği, ya da hiçbir şey için null. Satırla birlikte okunur, kendi basışını almaz.

> what the row of a node does besides being chosen, or null for a row that does nothing more: an icon button at its end, which a press runs without choosing the row, tagged `LazyTreeView_<tagKey>.Action_<key>`. Shift+Enter on the row runs it, and a screen reader is offered it among the row's actions.
bir düğümün satırının seçilmekten başka yaptığı iş, ya da başka bir şey yapmayan satır için null: satırın sonunda bir simge düğmesi; bir basış onu satırı seçmeden çalıştırır, etiketi `LazyTreeView_<tagKey>.Action_<key>`'dir. Satırda Shift+Enter onu çalıştırır, ekran okuyucuya satırın eylemleri arasında sunulur.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
bu çağrının kendi stili: çevreleyen her stilin üstünde, yoğunluğun altında. Yalnızca verdiği alanlar değişir.

> this tree's own colours, where they are not the theme's: the ones set here, with the theme's for the rest.
bu ağacın, temanınkilerden ayrı kendi renkleri: burada verilenler, gerisi için temanınkiler.

> the tree's automation key: the tree is `LazyTreeView_<tagKey>`, a row in it `LazyTreeView_<tagKey>.Node_<key>` and its twisty `LazyTreeView_<tagKey>.Twisty_<key>`. What a press does is reported as a `LazyTreeView` event: `expand`, `collapse`, `select`, `check`, `uncheck`, and `action` for a row's action, with the node's key.
ağacın otomasyon anahtarı: ağaç `LazyTreeView_<tagKey>`, içindeki bir satır `LazyTreeView_<tagKey>.Node_<key>`, oku `LazyTreeView_<tagKey>.Twisty_<key>` olur. Bir basışın yaptığı, düğümün anahtarıyla bir `LazyTreeView` olayı olarak bildirilir: `expand`, `collapse`, `select`, `check`, `uncheck` ve bir satırın eylemi için `action`.

> A `PantrixLazyTreeView` that takes its nodes from `source` as it shows them, for a tree too large to be given as a list: a document of a hundred thousand values, a disk's folders. Only the counts of the open branches are asked for as the tree lays itself out, and a node only as its row is about to be shown, so that the rows scrolled past are never made, and a branch of a hundred thousand children costs what the rows on the screen do.
Düğümlerini gösterirken `source`'tan alan bir `PantrixLazyTreeView`, bir liste olarak verilemeyecek kadar büyük bir ağaç için: yüz bin değerli bir belge, bir diskin klasörleri. Ağaç kendini dizerken yalnızca açık dalların sayıları, bir düğüm de yalnızca satırı görünmek üzereyken istenir: kaydırılıp geçilen satırlar hiç kurulmaz, yüz bin çocuklu bir dal ekrandaki satırlar kadar tutar.

> It does what the tree of `TreeNode`s does, save what would read every node: it has no filter, and it chooses its rows one at a time or not at all, for a checkbox says what stands under a branch. A letter typed on a row looks for a label that starts with it among the next two thousand rows. Where a branch opened in `expanded` stands, and a row `TreeViewState.scrollToKey` brings into view, is known from a row that showed it; else the source is asked by its `TreeSource.indexOf`.
`TreeNode`'ların ağacının yaptığını yapar, her düğümü okuyacak olanlar dışında: süzgeci yoktur, satırlarını birer birer seçer ya da hiç seçmez, çünkü bir onay kutusu bir dalın altında duranı söyler. Bir satırda yazılan bir harf, onunla başlayan bir etiketi sonraki iki bin satır arasında arar. `expanded`'da açılan bir dalın ve `TreeViewState.scrollToKey`'in görünüme getirdiği bir satırın nerede durduğu onu gösteren bir satırdan bilinir; yoksa kaynağa `TreeSource.indexOf`'u ile sorulur.

> what the tree takes its nodes from. Another source, one not equal to this one, is a tree laid out afresh: what changes in the nodes is given as another source.
ağacın düğümlerini aldığı yer. Başka bir kaynak, buna eşit olmayan biri, baştan dizilen bir ağaçtır: düğümlerde değişen başka bir kaynak olarak verilir.

> the tree's modifier. The tree is as wide as the room it is given; it is as tall as its open rows up to the room it is given, or as tall as this makes it.
ağacın modifier'ı. Ağaç verilen yer kadar geniştir; verilen yere kadar açık satırları kadar uzun ya da bunun verdiği boydadır.

> how rows are chosen: not at all, or one at a time. `TreeSelection.Checkbox` is refused.
satırların nasıl seçildiği: hiç ya da birer birer. `TreeSelection.Checkbox` reddedilir.

> the keys of the chosen rows.
seçili satırların anahtarları.

> called with the keys that are to be chosen after a press. `null` leaves the rows as `selected` has them, and a press on a row opens its branch or closes it.
bir basıştan sonra seçilecek anahtarlarla çağrılır. `null` satırları `selected`'ın tuttuğu gibi bırakır, bir satıra basmak da dalını açar ya da kapatır.

> what the row of a node does besides being chosen, or null for a row that does nothing more: an icon button at its end, as in the tree of nodes.
bir düğümün satırının seçilmekten başka ne yaptığı, başka bir şey yapmayan bir satır için null: düğüm ağacındaki gibi, sonunda bir ikon düğmesi.

> the tree's automation key: the tree is `LazyTreeView_<tagKey>`, a row in it `LazyTreeView_<tagKey>.Node_<key>` and its twisty `LazyTreeView_<tagKey>.Twisty_<key>`. What a press does is reported as a `LazyTreeView` event, as in the tree of nodes.
ağacın otomasyon anahtarı: ağaç `LazyTreeView_<tagKey>`, içindeki bir satır `LazyTreeView_<tagKey>.Node_<key>`, oku `LazyTreeView_<tagKey>.Twisty_<key>` olur. Bir basışın yaptığı, düğüm ağacındaki gibi, bir `LazyTreeView` olayı olarak bildirilir.

# components/data/treeview/TreeView.kt

> A hierarchy whose branches open and close: rows chosen one at a time or by checkboxes, branches loaded when they open, a filter that keeps what holds it.
Dalları açılıp kapanan bir hiyerarşi: teker teker ya da onay kutularıyla seçilen satırlar, açılınca yüklenen dallar ve aranan şeyi taşıyanları tutan bir süzgeç.

> file tree, hierarchy, nested list, folder tree, outline, expandable list
ağaç görünümü, dosya ağacı, hiyerarşi, iç içe liste, klasör ağacı, açılır liste

> A hierarchy whose branches open and close: folders and files, categories, a document's headings.
Dalları açılıp kapanan bir hiyerarşi: klasörler ve dosyalar, kategoriler, bir belgenin başlıkları.

> Which branches are open is the caller's state, as an accordion's sections are: give `expanded` and act on `onExpandedChange`. So is which rows are chosen: give `selected` and act on `onSelectionChange`. That is what lets a screen open the branch a link points at, keep the tree as it was left across a rotation, or close it all from a button of its own.
Hangi dalların açık olduğu, bir accordion'ın bölümleri gibi, çağıranın durumudur: `expanded` verilir ve `onExpandedChange` ile davranılır. Hangi satırların seçili olduğu da öyledir: `selected` verilir ve `onSelectionChange` ile davranılır. Bir ekranın bir bağlantının gösterdiği dalı açabilmesini, ağacı ekran dönünce bırakıldığı gibi tutabilmesini ya da kendi düğmesiyle hepsini kapatabilmesini sağlayan budur.

> **Choosing.** With `TreeSelection.None` a press on a row opens its branch or closes it. With `TreeSelection.Single` a press chooses the row, and with `TreeSelection.Checkbox` it checks the row's checkbox; the twisty at the row's start is then a press of its own that opens and closes the branch. A branch's checkbox checks everything under it that can be checked, or where all of that is checked, clears it; a branch whose children are not all checked shows a dash, and one all of whose children are is checked itself. What `onSelectionChange` is given in that mode is every node that is checked, branches and all. A node that is not `enabled` cannot be chosen or checked, and its branch still opens and closes.
**Seçmek.** `TreeSelection.None` ile bir satıra basmak dalını açar ya da kapatır. `TreeSelection.Single` ile basmak satırı seçer, `TreeSelection.Checkbox` ile satırın onay kutusunu işaretler; satırın başındaki ok o zaman dalı açıp kapatan kendi basışıdır. Bir dalın onay kutusu altındaki işaretlenebilen her şeyi işaretler, hepsi işaretliyse temizler; çocuklarının hepsi işaretli olmayan dal bir çizgi gösterir, hepsi işaretli olan kendisi de işaretlidir. Bu türde `onSelectionChange`'e verilen, dallarıyla birlikte işaretli her düğümdür. `enabled` olmayan bir düğüm seçilemez ve işaretlenemez, dalı yine açılıp kapanır.

> **Loading a level at a time.** A node whose `hasChildren` is true and whose `children` are still empty has a twisty, and opening it is what tells the caller to load them. While its key is in `loading`, a spinner stands in its twisty's place.
**Seviye seviye yüklemek.** `hasChildren`'ı true olan ve `children`'ı henüz boş olan düğümün oku vardır; onu açmak çağırana çocuklarını yüklemesini söyler. Anahtarı `loading`'deyken okunun yerinde dönen bir gösterge durur.

> **Filtering.** While `filter` holds more than spaces, the tree shows the nodes whose labels hold it, in the theme's language, with the letters that hold it marked, and the branches they stand in, which open while the filter is given: the reader may close one again. Under a node that holds it the tree shows everything, as its own branches are open. A tree in which nothing holds it shows no row; what to say then is the caller's.
**Süzmek.** `filter` boşluklardan fazlasını tutarken ağaç, adı onu temanın dilinde tutan düğümleri, onu tutan harfler işaretlenmiş olarak, ve durdukları dalları gösterir; bu dallar süzme verildikçe açılır, okuyucu birini yine kapatabilir. Onu tutan bir düğümün altında ağaç, kendi dalları açık oldukça her şeyi gösterir. Hiçbir şeyin onu tutmadığı ağaç hiç satır göstermez; o zaman ne söyleneceği çağıranın işidir.

> **With the keyboard** the tree is one stop for Tab, the row the focus was on last, or else the chosen one or the first. The arrows down and up go from row to row, Home and End to the first and the last; the arrow that points away from where lines start opens a branch, and on an open one goes to its first child, and the other closes an open branch, and on any other row goes to the branch it stands in. A letter goes to the next row whose label starts with it, and `*` opens every branch beside the row. Enter and Space press the row, and Shift+Enter runs its action.
**Klavyeyle** ağaç Tab için tek duraktır: odağın en son durduğu satır, yoksa seçili olan ya da ilki. Aşağı ve yukarı ok satırdan satıra, Home ve End ilk ve son satıra gider; satırların başladığı yerin tersini gösteren ok bir dalı açar, açık bir dalda ilk çocuğuna gider, öteki açık bir dalı kapatır, başka bir satırda durduğu dala gider. Bir harf adı onunla başlayan sonraki satıra gider, `*` satırın yanındaki her dalı açar. Enter ve Space satıra basar, Shift+Enter satırın eylemini çalıştırır.

> **To a screen reader** a row is its label, what stands at its end, how many children a closed branch has and how deep the row stands, all in the theme's words. It is offered what pressing it does, to choose it, to check it, or to open or close it, and a branch says whether it is open by that action. The rows are read in the order they stand, whatever their depth does to their bounds.
**Ekran okuyucuya** bir satır, adı, sonundaki yazı, kapalı bir dalın kaç çocuğu olduğu ve satırın ne kadar derinde durduğudur, hepsi temanın sözleriyle. Ona basmanın ne yaptığı sunulur: seçmek, işaretlemek ya da açıp kapatmak; bir dal açık olup olmadığını o eylemle söyler. Satırlar, derinlikleri sınırlarına ne yaparsa yapsın durdukları sırayla okunur.

> **What a row holds.** A node's `TreeNode.styledLabel` draws its label in styles of its own, the colours of a document's syntax, and the style's `TreeViewStyle.labelRole` sets the labels in another type, the code's. What `trailing` draws stands at each row's end, after the node's own trailing text: a badge, a mark of a value's kind. It is read with the row, which is one thing to a screen reader, and takes no press of its own. What a row does besides being chosen, the link it holds opened, is its `rowAction`: an icon button after all that, which a press runs without choosing the row, Shift+Enter on the row runs from the keyboard, and a screen reader is offered among the row's actions.
**Bir satırın taşıdıkları.** Bir düğümün `TreeNode.styledLabel`'ı etiketini kendi biçimleriyle çizer, bir belgenin sözdizimi renkleri gibi; stilin `TreeViewStyle.labelRole`'ü etiketleri başka bir yazıyla, kodunkiyle yazar. `trailing`'in çizdiği her satırın sonunda, düğümün kendi sondaki yazısından sonra durur: bir rozet, bir değerin türünün işareti. Ekran okuyucuya tek bir şey olan satırla birlikte okunur ve kendi basışını almaz. Bir satırın seçilmekten başka yaptığı iş, taşıdığı bağlantıyı açmak gibi, onun `rowAction`'ıdır: bütün bunlardan sonra bir simge düğmesi; bir basış onu satırı seçmeden çalıştırır, klavyede satırda Shift+Enter çalıştırır, ekran okuyucuya satırın eylemleri arasında sunulur.

> **Its size.** The tree is as wide as the room it is given and as tall as its open rows, and does not scroll: it stands in a page that does. Every open row is composed, so a tree of many thousands of open rows is a `PantrixLazyTreeView`, which composes the rows in view. A branch's children come and go with the theme's motion.
**Boyutu.** Ağaç kendisine verilen yer kadar geniş, açık satırları kadar uzundur ve kaydırmaz: kaydıran bir sayfada durur. Açık her satır kompoze edilir; bu yüzden binlerce açık satırı olan bir ağaç, görünen satırlarını kompoze eden bir `PantrixLazyTreeView`'dür. Bir dalın çocukları temanın hareketiyle gelip gider.

> the nodes at the top of the tree, in the order they are shown. No two nodes of the tree have one key.
ağacın en üstündeki düğümler, gösterildikleri sırayla. Ağaçta iki düğüm aynı anahtarı taşımaz.

> the keys of the branches that are open.
açık dalların anahtarları.

> called with the keys that are to be open after a branch was opened or closed. The tree changes nothing by itself.
bir dal açıldıktan ya da kapandıktan sonra açık olması gereken anahtarlarla çağrılır. Ağaç kendiliğinden bir şey değiştirmez.

> the tree's modifier. The tree is as wide as the room it is given and as tall as its open rows.
ağacın modifier'ı. Ağaç kendisine verilen yer kadar geniş, açık satırları kadar uzundur.

> how rows are chosen: not at all, one at a time, or by checkboxes.
satırların nasıl seçildiği: hiç, bir seferde bir tane ya da onay kutularıyla.

> the keys of the chosen rows, or of the checked ones.
seçili satırların, ya da işaretli olanların anahtarları.

> called with the keys that are to be chosen, or checked, after a press. `null` leaves the rows as `selected` has them, and a press on a row opens its branch or closes it.
bir basıştan sonra seçili, ya da işaretli olması gereken anahtarlarla çağrılır. `null` satırları `selected`'ın tuttuğu gibi bırakır ve bir satıra basmak dalını açar ya da kapatır.

> the keys of the branches whose children are being loaded: a spinner stands in their twisty's place.
çocukları yüklenen dalların anahtarları: oklarının yerinde dönen bir gösterge durur.

> what the rows' labels are to hold for the rows to be shown, or nothing for all of them.
satırların gösterilmesi için adlarının tutması gereken, ya da hepsi için hiçbir şey.

> whether a faint line runs down from each open branch's twisty along what it holds.
açık her dalın okundan tuttuklarının boyunca soluk bir çizginin inip inmediği.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
bu çağrının kendi stili: çevreleyen her stilin üstünde, yoğunluğun altında. Yalnızca verdiği alanlar değişir.

> this tree's own colours, where they are not the theme's: the ones set here, with the theme's for the rest.
bu ağacın kendi renkleri, temanınkiler olmadıkları yerde: burada verilenler, gerisi için temanınkiler.

> what each row draws at its end for its node, after the node's own trailing text, or null for nothing.
her satırın kendi düğümü için sonuna, düğümün kendi sondaki yazısından sonra çizdiği, ya da hiçbir şey için null.

> what the row of a node does besides being chosen, or null for a row that does nothing more: an icon button at its end, tagged `TreeView_<tagKey>.Action_<key>`.
bir düğümün satırının seçilmekten başka yaptığı iş, ya da başka bir şey yapmayan satır için null: satırın sonunda `TreeView_<tagKey>.Action_<key>` etiketli bir simge düğmesi.

> the tree's automation key: the tree is `TreeView_<tagKey>`, a row in it `TreeView_<tagKey>.Node_<key>` and its twisty `TreeView_<tagKey>.Twisty_<key>`. What a press does is reported as a `TreeView` event: `expand`, `collapse`, `select`, `check`, `uncheck`, and `action` for a row's action, with the node's key.
ağacın otomasyon anahtarı: ağaç `TreeView_<tagKey>`, içindeki bir satır `TreeView_<tagKey>.Node_<key>` ve oku `TreeView_<tagKey>.Twisty_<key>` olur. Bir basışın ne yaptığı düğümün anahtarıyla bir `TreeView` olayı olarak bildirilir: `expand`, `collapse`, `select`, `check`, `uncheck` ve bir satırın eylemi için `action`.

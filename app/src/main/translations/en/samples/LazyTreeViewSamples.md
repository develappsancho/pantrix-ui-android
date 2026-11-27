# samples/LazyTreeViewSamples.kt

> On bin satırlık bir belge
A document of ten thousand rows

> Yüz siparişin her birinde yüz kalem: on bin satırdan fazlası, yalnızca görünenleri kompoze edilir. "Seçiliye git" seçili kalemi görünüme getirir. "Sipariş 73, kalem 42" o siparişin dalını açar, kalemi seçer ve ağaç onu gösterdikten sonra bir efektle oraya kayar.
A hundred items in each of a hundred orders: more than ten thousand rows, of which only those in view are composed. "Go to the chosen one" brings the chosen item into view. "Order 73, item 42" opens that order's branch, chooses the item, and once the tree shows it scrolls there from an effect.

> "Seçiliye git"
"Go to the chosen one"

> "Sipariş 73, kalem 42"
"Order 73, item 42"

> "order73"
"order73"

> "Seçilen: ${chosen.firstOrNull() ?: "yok"}"
"Chosen: ${chosen.firstOrNull() ?: "none"}"

> "$.address"
"$.address"

> "Bağlantıyı aç"
"Open link"

> "Açılacak bağlantı: ${asked ?: "yok"}"
"Link to open: ${asked ?: "none"}"

> "Kalemlerde ara"
"Search the items"

> "Kayıt 50000'e git"
"Go to record 50000"

> "record/"
"record/"

> "Kayıtlar"
"Records"

> "Arşiv"
"Archive"

> "Kayıt ${index + 1}"
"Record ${index + 1}"

> "ad"
"name"

> "şehir"
"city"

> "tutar"
"amount"

> "order$order.item$item"
"order$order.item$item"

> "Siparişler"
"Orders"

> "Sipariş $order"
"Order $order"

> "Kalem $item"
"Item $item"

> "${(order * item) % 90 + 10} TL"
"${(order * item) % 90 + 10} TL"

> "kişi"
"person"

> "$.name"
"$.name"

> "\"Ada\""
"\"Ada\""

> "$.web"
"$.web"

> "\"https://example.com/ada\""
"\"https://example.com/ada\""

> "$.born"
"$.born"

> "doğum"
"born"

> "adres"
"address"

> "$.address.city"
"$.address.city"

> "\"Londra\""
"\"London\""

> "$.address.zip"
"$.address.zip"

> "posta"
"postcode"

> "\"W1\""
"\"W1\""

> "$.tags"
"$.tags"

> "etiketler"
"tags"

> "$.tags[0]"
"$.tags[0]"

> "\"matematik\""
"\"mathematics\""

> "$.alive"
"$.alive"

> "yaşıyor"
"alive"

> "false"
"false"

> "nesne"
"object"

> "metin"
"string"

> "bağlantı"
"link"

> "sayı"
"number"

> "dizi"
"array"

> "mantıksal"
"boolean"

> "https://example.com/ada"
"https://example.com/ada"

> // Dalı açılan kalem, ağaç onu gösterdikten sonra görünüme getirilir.
// The item whose branch was opened, brought into view once the tree shows it.

> Kod yazısında anahtarlar, sonda türleri
Keys in the code's type, their kinds at the end

> Bir kişinin JSON belgesi: anahtarlar temanın birincil renginde (`styledLabel`), etiketler kodun yazısında (`TreeViewStyle(labelRole = TypeRole.Code)`), her değerin türü satırın sonunda bir etiketle (`trailing`).
A person's JSON document: the keys in the theme's primary colour (`styledLabel`), the labels in the code's type (`TreeViewStyle(labelRole = TypeRole.Code)`), and each value's kind at its row's end in a tag (`trailing`).

> Bir bağlantı olan değerin satırının bir eylemi var (`rowAction`): sondaki düğme bağlantıyı açar ve satırı seçmez. Bir klavyede odaktaki satırda Shift+Enter, TalkBack'te satırın eylemleri aynı işi görür. Örnek bağlantıyı açmaz, açılacak adresi altına yazar.
The row of the value that is a link has an action (`rowAction`): the button at its end opens the link and does not choose the row. On a keyboard Shift+Enter on the row that has the focus does the same, and in TalkBack the row's actions. The example opens no link: it writes the address it would open under the tree.

> On bin satırda süzme
A filter over ten thousand rows

> On bin satırda süzme: alana yazılan, adlarda aranır; bulunan kalemler ve durdukları siparişler görünür, bulunan harfler işaretlenir. "kalem 42" yazınca yüz siparişin her birinden bir kalem kalır.
A filter over ten thousand rows: what is typed in the field is looked for in the labels; the items found and the orders they stand in show, and the letters found are marked. Typing "item 42" leaves one item of each of the hundred orders.

> Bir kaynaktan yüz bin kayıt
A hundred thousand records from a source

> Bir kaynaktan yüz bin kayıt (`source`, `TreeSource`): ağaç her açık dalın kaç çocuğu olduğunu ve sıradaki çocuğunu kaynaktan ister, düğümü yalnızca satırı görünmek üzereyken kurar; kaydırılıp geçilen satırlar hiç kurulmaz. "Kayıt 50000'e git" o kaydın yerini kaynağın anahtardan söylediği sıradan bulur (`TreeSource.indexOf`).
A hundred thousand records from a source (`source`, `TreeSource`): the tree asks the source how many children each open branch has and for each child in turn, and makes a node only as its row is about to be shown; the rows scrolled past are never made. "Go to record 50000" finds where that record stands by the index the source reads from its key (`TreeSource.indexOf`).

> "Arşiv"in çocukları henüz yüklenmedi: düğümü kaç tane olacağını söyler (`TreeNode.childCount`) ve ekran okuyucu kapalı satırda bunu duyar. Açınca yerinde bir yükleme göstergesi döner.
"Archive"'s children are not loaded yet: its node says how many there will be (`TreeNode.childCount`), and a screen reader hears it on the closed row. Opened, a spinner turns in its place.

> Kendi alanında kayan, binlerce satırlık bir hiyerarşi: bir belgenin değerleri, bir projenin dosyaları, binlerce başlıklı bir taslak. Yalnızca görünen satırlar kompoze edilir; yüz bin açık satırlı bir ağaç ekranın gösterdiği kadarını kurar. Kaydıran bir sayfada duran birkaç düzine satırlık ağaç `PantrixTreeView`'dür.
A hierarchy of thousands of rows that scrolls in a room of its own: a document's values, a project's files, an outline of thousands of headings. Only the rows in view are composed; a tree of a hundred thousand open rows builds what the screen shows. A tree of a few dozen rows that stands in a page that scrolls is a `PantrixTreeView`.

> **Kardeşi.** Satırları `PantrixTreeView`'ünkilerle aynıdır: açık dallar ve seçili satırlar ekranın durumudur (`expanded`, `selected`), seçim, onay kutuları, açınca yükleme (`loading`), süzme (`filter`) ve kılavuz çizgileri (`guides`) orada nasılsa burada da öyledir.
**Its sibling.** Its rows are `PantrixTreeView`'s: the open branches and the chosen rows are the screen's state (`expanded`, `selected`), and choosing, checkboxes, loading as a branch opens (`loading`), filtering (`filter`) and guides (`guides`) are here as they are there.

> **Kaydırma.** `rememberTreeViewState()` satırların nereye kaydığını tutar. `state.scrollToKey(key)` görünen bir satırı en kısa yoldan görünüme getirir: aşağıdaki satır alta, yukarıdaki üste gelir, görünendeki yerinde kalır. Kapalı bir dalın içindeki satır, dalı açılıp ağaç yeniden kompoze edildikten sonra getirilir: bunu dalı açan değişikliğin bir efekti yapar, `LaunchedEffect(key) { state.scrollToKey(key) }`.
**Scrolling.** `rememberTreeViewState()` holds where the rows are scrolled to. `state.scrollToKey(key)` brings a shown row into view by the shorter way: a row below comes to the foot, one above to the top, and one in view stays where it is. A row inside a closed branch is brought once the branch is open and the tree composed again: an effect of the change that opens it does that, `LaunchedEffect(key) { state.scrollToKey(key) }`.

> **Bir satırın taşıdıkları.** `TreeNode.styledLabel` etiketi kendi biçimleriyle çizer, bir belgenin sözdizimi renkleri gibi; metni `label`'ınkiyle aynıdır, süzmenin bulduğu harfler onun üstüne işaretlenir. `TreeViewStyle`'ın `labelRole`'ü etiketleri başka bir yazıyla, kodunkiyle yazar. `trailing` her satırın sonuna, düğümün kendi yazısından sonra bir şey çizer: bir etiket, bir değerin türü. Satırla birlikte okunur, kendi basışı yoktur.
**What a row holds.** `TreeNode.styledLabel` draws the label in styles of its own, as a document's syntax colours; its text is `label`'s, and the letters a filter finds are marked over it. `TreeViewStyle`'s `labelRole` sets the labels in another type, the code's. `trailing` draws something at each row's end, after the node's own text: a tag, a value's kind. It is read with the row and has no press of its own.

> **Klavye.** Ağaç Tab için tek duraktır: odağın en son durduğu satır görünürdeyse o, değilse görünürdeki seçili satır ya da görünürdeki ilk satır; odak gözden uzak bir satıra gönderilmez. Oklar, Home, End, harfler ve `*` kardeşindeki gibi gezer, ağaç vardıkları satıra kayar.
**Keyboard.** The tree is one stop for Tab: the row the focus stood on last while it is in view, and else the chosen row in view or the first row in view; the focus is not sent to a row out of sight. The arrows, Home, End, the letters and `*` walk as in its sibling, and the tree scrolls to the row they reach.

> **Hareket.** Açılan ve kapanan dalların satırları temanın hareketiyle gelip gider, altlarındaki satırlar onunla kayar.
**Motion.** The rows of branches that open and close come and go with the theme's motion, and the rows under them move with it.

> **Boyut.** Ağaç verilen genişlik kadar geniştir. Verilen alana kadar açık satırları kadar uzun ya da modifier'ın verdiği boydadır; satırları onun içinde kayar. Kaydıran bir sütunda kendi boyu verilir. Satırların sonunda bir kaydırma çubuğu durur.
**Size.** The tree is as wide as the room it is given. It is as tall as its open rows up to the room it is given, or as tall as its modifier makes it, and its rows scroll inside that. In a column that scrolls it is given a height of its own. A scroll bar stands at the end of the rows.

> **Bir kaynaktan.** Bir liste olarak verilemeyecek kadar büyük bir ağaç `source` alır: bir `TreeSource` her açık dalın kaç çocuğu olduğunu ve sıradaki çocuğunu verir, ağaç yalnızca görünen satırların düğümünü ister. Süzme ve onay kutuları bütün düğümleri okuyacağı için bu biçimde yoktur.
**From a source.** A tree too large to be given as a list takes a `source`: a `TreeSource` gives how many children each open branch has and each child in turn, and the tree asks for the nodes of the rows in view alone. A filter and checkboxes would read every node, so this form has none.

> **Otomasyon.** `tagKey` ile ağaç `LazyTreeView_<tagKey>`, bir satırı `LazyTreeView_<tagKey>.Node_<key>`, oku `LazyTreeView_<tagKey>.Twisty_<key>` olur. Basışlar düğümün anahtarıyla `LazyTreeView` olayı olarak bildirilir.
**Automation.** With `tagKey` the tree is `LazyTreeView_<tagKey>`, a row of it `LazyTreeView_<tagKey>.Node_<key>` and its twisty `LazyTreeView_<tagKey>.Twisty_<key>`. Presses are reported as `LazyTreeView` events with the node's key.

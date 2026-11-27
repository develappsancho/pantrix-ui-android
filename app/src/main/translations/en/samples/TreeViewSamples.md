# samples/TreeViewSamples.kt

> Klasörler ve dosyalar
Folders and files

> Bir projenin klasörleri ve dosyaları, biri seçili. Satıra basmak onu seçer; klasörün önündeki ok onu açar ya da kapatır. Her dosyanın boyu satırın sonunda yazar. Açık klasörler ve seçilen dosya ekranın durumudur ve `rememberSaveable` ile tutulur.
A project's folders and files, one of them chosen. A press on a row chooses it; the chevron before a folder opens it or closes it. Each file's size is written at the row's end. The open folders and the chosen file are the screen's state and are kept with `rememberSaveable`.

> "Seçilen: ${chosen.firstOrNull() ?: "yok"}"
"Chosen: ${chosen.firstOrNull() ?: "none"}"

> "İşaretli: ${granted.size}"
"Checked: ${granted.size}"

> "Kategorilerde ara"
"Search the categories"

> "documents"
"documents"

> "Belgeler"
"Documents"

> "pictures"
"pictures"

> "Resimler"
"Pictures"

> "music"
"music"

> "Müzik"
"Music"

> "src"
"src"

> "App.kt"
"App.kt"

> "4 KB"
"4 KB"

> "Theme.kt"
"Theme.kt"

> "2 KB"
"2 KB"

> "Screens.kt"
"Screens.kt"

> "9 KB"
"9 KB"

> "test"
"test"

> "AppTest.kt"
"AppTest.kt"

> "3 KB"
"3 KB"

> "build.gradle.kts"
"build.gradle.kts"

> "1 KB"
"1 KB"

> "README.md"
"README.md"

> "6 KB"
"6 KB"

> "CHANGELOG.md"
"CHANGELOG.md"

> "12 KB"
"12 KB"

> "Kullanıcılar"
"Users"

> "Kullanıcıları görüntüle"
"View users"

> "Kullanıcıları düzenle"
"Edit users"

> "Kullanıcıları sil"
"Delete users"

> "Faturalar"
"Invoices"

> "Faturaları görüntüle"
"View invoices"

> "Fatura öde"
"Pay an invoice"

> "İade et"
"Refund"

> "Ayarlar"
"Settings"

> "Genel"
"General"

> "Güvenlik"
"Security"

> "Ev ve yaşam"
"Home and living"

> "Mutfak"
"Kitchen"

> "Işıklandırma"
"Lighting"

> "Banyo"
"Bathroom"

> "Elektronik"
"Electronics"

> "Telefon"
"Phones"

> "Bilgisayar"
"Computers"

> "Dizüstü"
"Laptops"

> "Masaüstü"
"Desktops"

> "Tablet"
"Tablets"

> "Giyim"
"Clothing"

> "Kadın"
"Women"

> "Erkek"
"Men"

> "İç giyim"
"Underwear"

> "Giriş"
"Introduction"

> "Kurulum"
"Setup"

> "Gradle"
"Gradle"

> "Tema"
"Theme"

> "Bileşenler"
"Components"

> "Düğmeler"
"Buttons"

> "Veri"
"Data"

> "Tablo"
"Table"

> "Ağaç"
"Tree"

> "Sık sorulanlar"
"Frequently asked"

> Onay kutularıyla izinler
Permissions with checkboxes

> Onay kutularıyla izinler. Bir dalı işaretlemek altındaki her izni işaretler; altındakilerin bir kısmı işaretli olan dal bir çizgi gösterir. "Kullanıcıları sil" devre dışıdır: işaretlenemez, dalı onu değiştirmez, ve onun yüzünden Kullanıcılar dalı hiçbir zaman tam işaretli olmaz.
Permissions with checkboxes. Checking a branch checks every permission under it; a branch with only some of them checked shows a dash. "Delete users" is disabled: it cannot be checked, its branch does not change it, and because of it the Users branch is never wholly checked.

> Süzme ve kılavuz çizgileri
Filtering and guides

> `filter` alana yazılanı adlarda arar: bulunan satırlar ve durdukları dallar görünür, bulunan harfler işaretlenir. Büyük küçük harf temanın diline göre karşılaştırılır: Türkçede "ı" yazınca "Işıklandırma" bulunur. Kılavuz çizgileri (`guides`) açık dalların altındakileri birbirine bağlar.
`filter` looks for what is typed in the field in the labels: the rows found and the branches they stand in show, and the letters found are marked. Capital and small letters are compared in the theme's language: in Turkish, typing "ı" finds "Işıklandırma" (lighting). The guides (`guides`) link what stands under an open branch.

> Açınca yüklenen dallar
Branches loaded when they open

> Açınca yüklenen dallar. Klasörlerin çocukları baştan bilinmez (`hasChildren = true`, `children` boş); bir klasör açılınca ekran onu `loading`'e koyar ve çocuklarını yükler, bu sırada okun yerinde dönen bir gösterge durur. Burada yükleme yarım saniye bekleyerek taklit edilir.
Branches loaded when they open. The folders' children are not known at first (`hasChildren = true`, `children` empty); when a folder is opened the screen puts it in `loading` and loads its children, and meanwhile a spinner stands in its chevron's place. Here the loading is mimicked by waiting half a second.

> Bir belgenin başlıkları
A document's headings

> Seçimi olmayan bir ağaç, bir belgenin başlıkları: satıra basmak bölümü açar ya da kapatır. Takılı bir klavyeyle ağaca Tab ile gelinir; oklar satırlarda gezer, bir harf o harfle başlayan başlığa gider, `*` yanındaki bütün bölümleri açar.
A tree with no choosing, a document's headings: a press on a row opens the section or closes it. With a keyboard plugged in the tree is reached by Tab; the arrows walk the rows, a letter goes to the heading that starts with it, and `*` opens every section beside it.

> Bir dolgunun üstünde, kendi ölçüleriyle
On a fill, with sizes of its own

> Bir dolgunun üstünde ve kendi ölçüleriyle: ağacın dolgusu yoktur, birincil rolün yumuşak dolgusunun üstünde o dolgunun verdiği renkle yazılır. `TreeViewStyle` satırları yükseltir ve girintiyi büyütür: bir satır 56dp, bir seviye 32dp.
On a fill and with sizes of its own: the tree has no fill of its own, and on the primary role's soft fill it is written in the colour that fill gives. `TreeViewStyle` makes the rows taller and the indent larger: a row is 56dp, a level 32dp.

> Kendi renkleriyle
In its own colours

> Kendi renkleriyle: `TreeViewColors` ağacın zeminini, yazısını, seçili satırı, girinti çizgilerini ve aramada bulunan yazıyı boyar. Burada seçili satır markanın değil bilginin rengindedir.
In its own colours: `TreeViewColors` paints the tree's ground, its text, the selected row, the indent guides and the text a search found. Here the selected row is in the colour of information, not the brand's.

> Dalları açılıp kapanan bir hiyerarşi: klasörler ve dosyalar, kategoriler, bir belgenin başlıkları.
A hierarchy whose branches open and close: folders and files, categories, a document's headings.

> Hangi dalların açık olduğu ekranın durumudur: ağaca açık dalların anahtarları verilir (`expanded`), bir dal açılınca ya da kapanınca açık olması gereken yeni küme geri bildirilir (`onExpandedChange`). Hangi satırların seçili olduğu da öyledir (`selected`, `onSelectionChange`). Ağaç kendiliğinden bir şey değiştirmez.
Which branches are open is the screen's state: the tree is given the keys of the open branches (`expanded`), and when a branch is opened or closed it hands back the new set that is to be open (`onExpandedChange`). So is which rows are chosen (`selected`, `onSelectionChange`). The tree changes nothing by itself.

> **Düğümler.** Bir `TreeNode`'un `key`'i her dilde aynıdır ve bir ağaçta iki düğüm aynı anahtarı taşımaz. Satırda önce `icon`, sonra `label`, sonunda kısa bir yazı (`trailing`: bir sayı, bir dosyanın boyu) durur.
**Nodes.** A `TreeNode`'s `key` is the same in every language, and no two nodes of a tree have one key. A row has its `icon` first, then its `label`, and at its end a short text (`trailing`: a number, a file's size).

> **Seçim.** `TreeSelection.None` satıra basınca dalı açar ya da kapatır. `Single` basılan satırı seçer; `Checkbox` satırın onay kutusunu işaretler. Seçim varken satırın başındaki ok kendi basışıyla dalı açıp kapatır. Bir dalın onay kutusu altındaki işaretlenebilen her şeyi işaretler, hepsi işaretliyse temizler; altındakilerin yalnızca bir kısmı işaretli olan dal bir çizgi gösterir. `onSelectionChange` işaretli bütün düğümleri verir.
**Choosing.** `TreeSelection.None` opens or closes a branch when its row is pressed. `Single` chooses the row pressed; `Checkbox` checks the row's checkbox. While rows are chosen, the chevron at a row's start opens and closes the branch by a press of its own. A branch's checkbox checks everything under it that can be checked, and clears it where all of it is checked; a branch with only some of what is under it checked shows a dash. `onSelectionChange` gives every checked node.

> **Devre dışı.** `enabled = false` olan düğüm seçilemez ve işaretlenemez, soluk yazılır; dalı yine açılıp kapanır.
**Disabled.** A node with `enabled = false` cannot be chosen or checked and is written faint; its branch still opens and closes.

> **Açınca yükleme.** `hasChildren = true` ve çocukları henüz boş olan düğümün oku çizilir; açılınca ekran çocuklarını yükler. Anahtarı `loading`'deyken okun yerinde dönen bir gösterge durur.
**Loading when opened.** A node with `hasChildren = true` and no children yet has its chevron drawn; when it is opened, the screen loads its children. While its key is in `loading`, a spinner stands in the chevron's place.

> **Süzme.** `filter` boşluktan fazlasını tutarken ağaç adında onu taşıyan satırları ve onların durduğu dalları gösterir; bulunan harfler işaretlenir, büyük küçük harf temanın diline göre karşılaştırılır (Türkçede İ ile i, I ile ı). Bu dallar süzme boyunca açıktır, okuyucu yine kapatabilir. Aranan şeyi taşıyan düğümün altındakilerin hepsi görünür. Hiçbir şey bulunmazsa ağaç satır göstermez; ne söyleneceği ekranın işidir.
**Filtering.** While `filter` holds more than spaces, the tree shows the rows whose labels hold it and the branches they stand in; the letters found are marked, and capital and small letters are compared in the theme's language (in Turkish İ with i, and I with ı). These branches are open while the filter is given, and the reader can still close them. Everything under a node that holds what is looked for shows. Where nothing is found the tree shows no row; what to say then is the screen's.

> **Kılavuz çizgileri.** `guides` açık her dalın okundan altındakilerin boyunca soluk bir çizgi indirir.
**Guides.** `guides` draws a faint line down from each open branch's chevron along what stands under it.

> **Klavye.** Takılı bir klavyede ağaç Tab için tek duraktır. Aşağı ve yukarı ok satırdan satıra, Home ve End ilk ve son satıra gider. Satır yönünde ok dalı açar, açık dalda ilk çocuğa gider; öteki ok açık dalı kapatır, başka bir satırda üstündeki dala gider. Bir harf o harfle başlayan sonraki satıra gider, `*` yanındaki bütün dalları açar. Enter ve Space satıra basar.
**Keyboard.** On a keyboard plugged in the tree is one stop for Tab. The arrows down and up go from row to row, Home and End to the first and the last row. The arrow along the row opens a branch, and on an open branch goes to its first child; the other arrow closes an open branch, and on another row goes to the branch over it. A letter goes to the next row that starts with it, and `*` opens every branch beside it. Enter and Space press the row.

> **TalkBack.** Bir satır adını, sonundaki yazıyı, kapalı bir dalın kaç çocuğu olduğunu ve kaçıncı seviyede durduğunu temanın sözleriyle söyler; basışın ne yapacağı (seçmek, işaretlemek, açmak ya da kapatmak) sunulur, bir dal açık olup olmadığını söyler.
**TalkBack.** A row says its name, what stands at its end, how many children a closed branch has and at which level it stands, in the theme's words; what a press will do (choose, check, open or close) is offered, and a branch says whether it is open.

> **Bir satırın taşıdıkları.** `TreeNode.styledLabel` etiketi kendi biçimleriyle çizer; `TreeViewStyle`'ın `labelRole`'ü etiketleri başka bir yazıyla yazar; `trailing` her satırın sonuna bir şey çizer. Üçü de `Lazy Tree View` sayfasında gösterilir.
**What a row holds.** `TreeNode.styledLabel` draws the label in styles of its own; `TreeViewStyle`'s `labelRole` sets the labels in another type; `trailing` draws something at each row's end. All three are shown on the `Lazy Tree View` page.

> **Boyut.** Ağaç verilen genişlik kadar geniş, açık satırları kadar uzundur ve kaydırmaz: kaydıran bir sayfada durur. Açık her satır kompoze edilir; binlerce açık satırı olan bir ağaç `PantrixLazyTreeView`'dür, yalnızca görünen satırlarını kurar. Bir dalın çocukları temanın hareketiyle gelip gider.
**Size.** The tree is as wide as the room it is given and as tall as its open rows, and does not scroll: it stands in a page that scrolls. Every open row is composed; a tree with thousands of open rows is a `PantrixLazyTreeView`, which builds only the rows in view. A branch's children come and go with the theme's motion.

> **Ölçüler.** Satır bir liste satırıdır, 48dp: Android'in dokunma hedefinden alçak olmaz, stilde daha alçak istenen satır da 48dp'dir. Her seviye 24dp içeri girer.
**Sizes.** A row is a list row, 48dp: never lower than Android's touch target, and a row asked in the style to be lower is 48dp too. Each level steps in by 24dp.

> **Renk.** `TreeViewColors` dolguyu, yazıyı, seçili satırı, kılavuz çizgilerini ve bulunan harflerin zeminini verir. Dolgusu olmayan ağaç arkasındakinin üstünde durur ve bir dolgunun üstünde o dolgunun verdiği renkle yazılır.
**Colour.** `TreeViewColors` gives the fill, the text, the chosen row, the guides and the ground of the letters found. A tree with no fill stands on what is behind it, and on a fill it is written in the colour that fill gives.

> **Otomasyon.** `tagKey` ile ağaç `TreeView_<tagKey>`, bir satırı `TreeView_<tagKey>.Node_<key>`, oku `TreeView_<tagKey>.Twisty_<key>` olur. Basışlar düğümün anahtarıyla `expand`, `collapse`, `select`, `check` ve `uncheck` olarak bildirilir.
**Automation.** With `tagKey` the tree is `TreeView_<tagKey>`, a row `TreeView_<tagKey>.Node_<key>`, and its chevron `TreeView_<tagKey>.Twisty_<key>`. Presses are reported with the node's key as `expand`, `collapse`, `select`, `check` and `uncheck`.

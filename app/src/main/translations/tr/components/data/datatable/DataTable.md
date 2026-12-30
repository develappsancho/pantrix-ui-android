# components/data/datatable/DataTable.kt

> Rows of records in columns: sorting, selection, rows that open, pinned and resizable columns, sideways scrolling, loading and empty states, and a list of records on a narrow screen.
Sütunlarda kayıt satırları: sıralama, seçim, açılan satırlar, sabitlenen ve boyutu değişen sütunlar, yana kaydırma, yükleniyor ve boş hâller, dar ekranda bir kayıt listesi.

> data grid, grid, records, rows and columns, tabular data, sortable columns
veri tablosu, tablo, ızgara, kayıtlar, satırlar ve sütunlar, sıralanabilir sütunlar

> Rows of records in columns: a header that orders them, boxes that choose them, rows that open, columns that stay in place while the others scroll, and a list of records where there is no room for a table.
Kayıtları satır satır, değerlerini kolon kolon gösterir: satırları sıralayan bir başlık, onları seçtiren kutular, açılan satırlar, ötekiler kayarken yerinde duran kolonlar ve tabloya yer olmayan yerde kayıtların listesi.

> **The rows are the caller's.** The table shows `rows` in the order they are given and changes nothing by itself: a press on a header asks for an order with `onSortChange`, a box for a choice with `onSelectionChange`, a chevron for a row to be opened with `onExpandedChange`. That is what lets one table show rows a screen holds and orders itself, with comparator, and rows a server orders and sends a page at a time. The rows given are the page: the box in the header chooses those, and keeps what was chosen on other pages.
**Satırlar çağıranındır.** Tablo `rows` ile verilen satırları verildikleri sırayla gösterir ve kendiliğinden hiçbir şeyi değiştirmez: bir başlığa basılınca istenen sıra `onSortChange` ile, bir kutuya basılınca seçim `onSelectionChange` ile, bir oka basılınca açılacak satır `onExpandedChange` ile bildirilir. Aynı tablo böylece hem ekranın elinde tuttuğu ve comparator ile kendi sıraladığı satırları, hem de sunucunun sıralayıp sayfa sayfa gönderdiği satırları gösterir. Verilen satırlar sayfadır: başlıktaki kutu onları seçer ve başka sayfalarda seçilmiş olanları tutar.

> **Columns.** A `DataTableColumn` says how wide it is, or shares what is left. Where the columns do not fit at their least widths the table scrolls sideways: by a drag, and by the keyboard, which brings the cell with the focus into view. A column pinned to an edge stays there while the others pass under it. The end of a resizable column's header is moved with the arrow keys once Tab has come to it, and a screen reader sets its width. Which columns there are, and in which order, is the list itself: a screen that lets its reader hide a column or move one gives the table another list.
**Kolonlar.** Bir `DataTableColumn` ne kadar geniş olduğunu söyler ya da kalanı paylaşır. Kolonlar en dar hâlleriyle sığmıyorsa tablo yana kayar: sürükleyerek ve odağı alan hücreyi görünür yere getiren klavyeyle. Bir kenara sabitlenen kolon, ötekiler altından geçerken orada durur. Genişliği değiştirilebilen bir kolonun başlığının sonu, Tab oraya geldiğinde ok tuşlarıyla oynatılır; ekran okuyucu da genişliğini verir. Hangi kolonların, hangi sırayla olduğu listenin kendisidir: okurunun bir kolonu gizlemesine ya da yerini değiştirmesine izin veren ekran tabloya başka bir liste verir.

> **Height.** A table told no height is as tall as its rows and builds them all: that is for a page of rows, in a screen that scrolls, and its header goes up with the page as the rows do. A table told a height keeps its header in place, scrolls its rows under it and builds only the ones in view, so that it holds thousands: a table whose header is to stay is told a height. A height it may not pass is a height too: a table laid straight in a window, with nothing around it that scrolls, is no taller than the window, and one that shares a column with other things is given `Modifier.weight`, as a lazy list is.
**Yükseklik.** Yüksekliği söylenmeyen tablo satırları kadar yüksektir ve hepsini kurar: kayan bir ekrandaki bir sayfa satır içindir, ve başlığı satırlarla birlikte sayfayla yukarı gider. Yüksekliği söylenen tablo başlığını yerinde tutar, satırlarını onun altında kaydırır ve yalnızca görünenleri kurar; böylece binlerce satırı taşır: başlığı yerinde dursun istenen tabloya yükseklik söylenir. Aşamayacağı bir yükseklik de bir yüksekliktir: çevresinde kayan bir şey olmadan doğrudan bir pencereye konan tablo pencereden yüksek olmaz; bir sütunu başka şeylerle paylaşan tabloya da, bir lazy listeye olduğu gibi, `Modifier.weight` verilir.

> **State.** Where the rows are scrolled to, how far the columns are and the widths they were dragged to are kept in a `DataTableState`, which a screen holds itself to read them, to keep them and to scroll to a column.
**Durum.** Satırların nereye kaydırıldığı, kolonların ne kadar kaydırıldığı ve sürüklendikleri genişlikler bir `DataTableState`'te tutulur; ekran onu, bunları okumak, saklamak ve bir kolona kaydırmak için kendisi tutar.

> **Narrow.** A table of `DataTableLayout.Auto` narrower than the style's `compactWidth` is a list of records: each row a block, a column's name before each of its values. The boxes, the chevrons and the order stay: the names of the columns that sort stand in a strip over the list, each the button it is in the header. Where the names do not fit, the strip scrolls sideways, fades towards the end it goes on past, and shows the name of the column the records are ordered by. A column that is not in the list has no name there.
**Dar yerde.** `DataTableLayout.Auto` tablosu, stilin `compactWidth`'inden dar olduğunda kayıtların listesidir: her satır bir blok, her değerin önünde kolonunun adı. Kutular, oklar ve sıra kalır: sıralayan kolonların adları listenin üstünde bir şeritte durur, her biri başlıktaki düğmedir. Adlar sığmazsa şerit yana kayar, taştığı uca doğru solar ve kayıtların sıralandığı kolonun adını gösterir. Listede olmayan kolonun orada adı da yoktur.

> **Keyboard and screen readers.** Tab goes through the headers that sort, the boxes, the chevrons, the rows that can be pressed and whatever the cells hold, and the arrow keys move the focus to the nearest of them that way. A cell that holds nothing to press is no stop: this is a table to read and to act on, and not a grid of cells to walk. A header says that it is one, as a heading, and how its column is ordered; a box says which row it chooses where `rowLabel` names the rows, and a cell which row and column it is in. A cell is read as one thing, all it shows together, and so is a record's line in the list, its column's name with its value; what a cell holds to press is read on its own. So a table of many rows keeps a screen reader's tree small. A test finds a tag given to something inside a cell in the tree that is not merged (`useUnmergedTree = true`).
**Klavye ve ekran okuyucu.** Tab sıralayan başlıklardan, kutulardan, oklardan, basılabilen satırlardan ve hücrelerin içindekilerden geçer; ok tuşları odağı o yöndeki en yakın olana taşır. Basılacak bir şey tutmayan hücre durak değildir: bu, okunan ve üstünde iş yapılan bir tablodur, hücre hücre gezilen bir ızgara değil. Bir başlık, başlık olduğunu, bir "heading" olarak, ve kolonunun nasıl sıralandığını söyler; bir kutu, `rowLabel` satırları adlandırıyorsa, hangi satırı seçtiğini, bir hücre de kaçıncı satırda ve kolonda olduğunu söyler. Bir hücre tek bir şey olarak, gösterdiği her şey birlikte okunur; listedeki bir kaydın satırı da öyle, kolonunun adı değeriyle; bir hücrenin tuttuğu basılacak şey ayrıca okunur. Böylece çok satırlı bir tablo ekran okuyucunun ağacını küçük tutar. Bir test, bir hücrenin içindeki bir şeye verilen etiketi birleştirilmemiş ağaçta bulur (`useUnmergedTree = true`).

> the rows, in the order they are shown.
satırlar, gösterildikleri sırayla.

> the columns, in the order they are shown. No two of them have one key. Keep the list in a `remember`: a table given its columns anew at every composition lays every row out again.
kolonlar, gösterildikleri sırayla. İkisinin anahtarı aynı olamaz. Listeyi bir `remember` içinde tut: her bileşimde kolonları yeniden verilen bir tablo her satırı yeniden yerleştirir.

> the table's modifier. The table is as wide as the room it is given.
tablonun modifier'ı. Tablo kendisine verilen yer kadar geniştir.

> what tells a row from the others, the same while the row is the same: what `selected` and `expanded` hold, and the row's automation key. Rows that are chosen or opened need one. Without it a row is known by its place.
bir satırı ötekilerden ayıran ve satır aynı kaldıkça değişmeyen şey: `selected` ve `expanded` bunları tutar, satırın otomasyon anahtarı da budur. Seçilen ya da açılan satırlara gerekir. Verilmezse satır yeriyle bilinir.

> what a screen reader calls a row by: `Select Ada Lovelace` in place of twenty boxes that all say `Select row`.
ekran okuyucunun bir satırı ne diye çağırdığı: hepsi `Select row` diyen yirmi kutunun yerine `Select Ada Lovelace`.

> whether a row can be chosen and pressed. One that cannot is drawn fainter, its box is closed, and the box in the header neither chooses it nor lets it go. Its chevron opens it all the same, and what its cells hold stays the caller's to close. A table whose every row is closed is given `{ false }`.
bir satırın seçilip basılabildiği. Seçilemeyen satır soluk çizilir, kutusu kapalıdır ve başlıktaki kutu onu ne seçer ne bırakır. Oku onu yine açar; hücrelerinin tuttuklarını kapatmak çağıranın işidir. Her satırı kapalı olan tabloya `{ false }` verilir.

> what a row means, or null for a row like the others: the row lies on the soft fill of the tone's role, over any stripe, and what it shows is written in the colour the theme pairs with that fill.
bir satırın ne anlama geldiği, ya da ötekiler gibi bir satır için null: satır, tonun rolünün yumuşak dolgusuna, varsa şeridin üstüne yatar ve gösterdiği, temanın o dolguyla eşlediği renkte yazılır.

> the order the rows are in: the columns it goes by, the first one first. It is drawn in the headers.
satırların sırası: sıranın baktığı kolonlar, ilki başta. Başlıklarda çizilir.

> called with the order a press on a sortable column's header asks for: smallest first, then largest first, then no order. Null leaves the headers as names.
sıralanabilen bir kolonun başlığına basılınca istenen sırayla çağrılır: önce küçükten büyüğe, sonra büyükten küçüğe, sonra sırasız. Null başlıkları yalnızca ad olarak bırakır.

> whether a press adds its column to the order, to settle the rows the columns before it hold equal, in place of ordering by that column alone.
bir basışın kolonunu sıraya ekleyip eklemediği: yalnızca o kolona göre sıralamak yerine, önceki kolonların eşit saydığı satırları ayırmak için.

> the keys of the rows that are chosen.
seçili satırların anahtarları.

> called with the keys that are to be chosen after a box was pressed. Null leaves the table without boxes.
bir kutuya basıldıktan sonra seçili olması gereken anahtarlarla çağrılır. Null tabloyu kutusuz bırakır.

> whether many rows are chosen or one.
çok satırın mı, tek satırın mı seçildiği.

> the keys of the rows that are open.
açık satırların anahtarları.

> called with the keys that are to be open after a chevron was pressed. Null leaves the rows without chevrons: the rows named in `expanded` are open all the same.
bir oka basıldıktan sonra açık olması gereken anahtarlarla çağrılır. Null satırları oksuz bırakır: `expanded` içinde adı geçen satırlar yine açıktır.

> whether many rows are open at a time or one. Where it is one, a chevron that opens a row asks for that row alone, and the row that was open closes; the rows named in `expanded` are open as they are given.
çok satırın mı, tek satırın mı açık durduğu. Tek olduğunda bir satırı açan ok yalnızca o satırı ister ve açık olan satır kapanır; `expanded` içinde adı geçen satırlar verildiği gibi açıktır.

> what an open row shows under itself, as wide as the table.
açık bir satırın altında, tablonun genişliğinde gösterdiği şey.

> called with a row that was pressed. It makes every row a button.
basılan satırla çağrılır. Her satırı bir düğme yapar.

> whether the rows are still on their way: blocks stand in their place, in the table's columns.
satırların hâlâ yolda olup olmadığı: yerlerinde, tablonun kolonlarında, bloklar durur.

> how many rows of blocks stand there.
orada kaç satır blok durduğu.

> what a table without rows shows in their place, in place of the theme's words for it.
satırı olmayan tablonun onların yerinde, temanın bunun için söylediği sözün yerine gösterdiği şey.

> what stands over the header inside the table's edge: a title, a search field, what is done with the chosen rows.
tablonun kenarının içinde, başlığın üstünde duran şey: bir başlık, bir arama alanı, seçilen satırlarla yapılacak iş.

> what stands under the rows inside the table's edge: a `PantrixPagination`, a count.
tablonun kenarının içinde, satırların altında duran şey: bir `PantrixPagination`, bir sayı.

> what a record of the list shows, in place of its columns' names and values.
listenin bir kaydının, kolonlarının adları ve değerleri yerine gösterdiği şey.

> how much is drawn around the rows.
satırların çevresine ne kadar çizildiği.

> whether every other row is laid on a faint fill, to keep the eye on its line.
gözü satırında tutmak için her iki satırdan birinin soluk bir dolguya yatırılıp yatırılmadığı.

> whether this is a table, a list, or whichever its width has room for.
bunun bir tablo mu, bir liste mi, yoksa genişliğinin el verdiği mi olduğu.

> what the columns' names are written in: the control label's type, a little heavier. A table whose headers are small capitals set apart gives that type here, and writes its headers in capitals.
kolon adlarının yazıldığı yazı stili: kontrol etiketinin stili, biraz daha kalın. Başlıkları küçük, aralıklı büyük harfler olan tablo o stili burada verir ve başlıklarını büyük harfle yazar.

> where the rows and the columns are scrolled to and the widths the columns were dragged to.
satırların ve kolonların nereye kaydırıldığı ve kolonların sürüklendiği genişlikler.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
bu çağrının kendi stili: çevreleyen her stilin üstünde, yoğunluğun altında. Yalnızca verdiği alanlar değişir.

> this table's own colours, where they are not the theme's: the ones set here, with the theme's for the rest.
bu tablonun kendi renkleri, temanınkiler olmadıkları yerde: burada verilenler, gerisi için temanınkiler.

> the one cell that is chosen, by its row's key and its column's, or null for none: the place a reader's caret is at in the text a table shows. It has a frame round the whole of it in the theme's primary colour, and a screen reader is told that it is the chosen one, and reads it on its own where its row is one button; in the list, the record's line of that column has the frame. It is drawn alone, and the arrows do not walk the cells.
seçili tek hücre, satırının ve kolonunun anahtarıyla, hiçbiri için null: bir tablonun gösterdiği metinde okurun imlecinin durduğu yer. Tamamının çevresinde temanın birincil renginde bir çerçeve olur, ekran okuyucuya da seçili olan olduğu söylenir ve satırı tek bir düğme olan yerde onu ayrı okur; listede kaydın o kolonun satırının çerçevesi olur. Yalnızca çizilir, oklar hücreleri dolaşmaz.

> whether a row is drawn fainter, as one closed by `rowEnabled` is, and still chosen and pressed as the others are: a record that stands aside, an inactive project, a paused campaign, that opens all the same.
bir satırın, `rowEnabled`'ın kapattığı bir satır gibi soluk çizilip çizilmediği; yine de ötekiler gibi seçilir ve basılır: bir kenarda duran bir kayıt, pasif bir proje, duraklatılmış bir kampanya, ki yine de açılır.

> the fill a row lies on, or `Color.Unspecified` for the table's own: a record set apart by a fill of the app's own, a device that is no phone, a draft. It takes the stripe's place, the tint of a chosen row is laid over it, and a row with a `rowTone` lies on the tone's fill. What the row shows is written as the table is: a fill it reads on is the caller's to choose.
bir satırın yattığı dolgu, ya da tablonunki için `Color.Unspecified`: uygulamanın kendi dolgusuyla ayrılan bir kayıt, telefon olmayan bir cihaz, bir taslak. Şeridin yerini alır, seçili bir satırın rengi üstüne biner, ve `rowTone`'u olan satır tonun dolgusuna yatar. Satırın gösterdiği tablonunki gibi yazılır: üstünde okunan bir dolgu seçmek çağıranın işidir.

> what the name of a column the rows are in the order of is written in, laid over `headerTextStyle`: only what it sets changes, as a design that sets the sorting column's name heavier gives it.
satırların dizildiği kolonun adının yazısı, `headerTextStyle`'ın üstüne konur: yalnızca onun belirlediği değişir; sıralayan kolonun adını daha kalın yazan bir tasarım bunu verir.

> what the mark at a row's start edge means, or null for a row without one: a thin bar in the tone's role colour down the row's start, before its boxes, as wide and as far from the row's top and foot as the style's `accentWidth` and `accentInset` say. A record of the list has it at its start too, and what an open row shows under it has none. It marks a row narrower than `rowTone` does: a crashed session among the others, the health of each screen. The mark says nothing to someone who cannot see it, and a screen reader is told nothing of it: what it means stands in the row as words too.
satırın baş kenarındaki işaretin ne anlama geldiği, ya da işaretsiz bir satır için null: satırın başında, kutularından önce, tonun rolünün renginde ince bir çizgi; stilin `accentWidth`'i kadar geniş ve `accentInset`'i kadar satırın üstünden ve altından uzak. Listedeki bir kaydın da başında durur; açık bir satırın altında gösterdiğinde yoktur. Bir satırı `rowTone`'dan daha dar işaretler: ötekilerin arasında çöken bir oturum, her ekranın sağlığı. İşaret, onu göremeyene bir şey söylemez ve ekran okuyucuya ondan söz edilmez: ne anlama geldiği satırda sözle de durur.

> the table's automation key: the table is `DataTable_<tagKey>`, and in it a header is `Header_<column>`, a row `Row_<row>`, a cell `Cell_<row>/<column>`, a row's box `Select_<row>`, its chevron `Toggle_<row>`, what it opens `Detail_<row>` and a group's heading `Group_<group>`. A press is reported as a `DataTable` event: `sort`, `select`, `selectAll`, `expand`, `collapse` and `open`.
tablonun otomasyon anahtarı: tablo `DataTable_<tagKey>` olur; içinde bir başlık `Header_<column>`, bir satır `Row_<row>`, bir hücre `Cell_<row>/<column>`, bir satırın kutusu `Select_<row>`, oku `Toggle_<row>`, açtığı şey `Detail_<row>` ve bir grubun başlığı `Group_<group>` olur. Bir basış `DataTable` olayı olarak bildirilir: `sort`, `select`, `selectAll`, `expand`, `collapse` ve `open`.

> **Groups.** Rows that fall into groups, by a state, a day or a level, have a heading over each: `rowGroup` says which `DataTableGroup` a row is in, and the heading stands over the first of the rows that follow one another in it, across the columns. The rows are the caller's to put in order, their groups together first: `rows.sortedWith(compareBy<Alert> { it.closed }.then(sort.comparator(columns)))`. A heading is no row. It is not chosen, pressed, counted or measured for a column that fits its content, and where the rows scroll it stands in the place of the row under it, so that a row's place in `DataTableState.listState` stays its place in `rows`.
**Gruplar.** Bir duruma, bir güne ya da bir düzeye göre gruplara ayrılan satırların her grubunun üstünde bir başlık durur: `rowGroup` bir satırın hangi `DataTableGroup`'ta olduğunu söyler; başlık, o grupta art arda gelen satırların ilkinin üstünde, kolonları boydan boya geçer. Satırları dizmek çağıranın işidir, önce grupları bir arada: `rows.sortedWith(compareBy<Alert> { it.closed }.then(sort.comparator(columns)))`. Başlık bir satır değildir. Seçilmez, basılmaz, sayılmaz, içeriği kadar geniş bir kolon için ölçülmez; satırların kaydığı yerde de altındaki satırın yerinde durur, böylece bir satırın `DataTableState.listState`'teki yeri `rows`'daki yeri olarak kalır.

> the group a row is in, or null for a row in none: each run of rows in one group has the group's heading over it, at least as tall as a row unless the style's `groupMinHeight` says otherwise. Rows in no group stand under no heading of their own, and go first, or they are read as the last group's.
bir satırın içinde olduğu grup, ya da hiçbir grupta olmayan bir satır için null: bir grupta art arda gelen satırların üstünde grubun başlığı durur; stilin `groupMinHeight`'ı başka bir şey demedikçe en az bir satır kadar yüksektir. Hiçbir grupta olmayan satırların kendi başlığı yoktur ve önce gelirler, yoksa son grubunmuş gibi okunurlar.

> what a group's heading shows, in place of the group's name and count: it is given the group and the rows that stand under the heading, and is read as a heading as they are.
grubun adı ve sayısı yerine bir grubun başlığının gösterdiği şey: ona grup ve başlığın altında duran satırlar verilir, ve onlar gibi başlık olarak okunur.

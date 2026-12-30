# samples/DataTableSamples.kt

> "Açık siparişler"
"Open orders"

> "Sonuçlananlar"
"Settled"

> "${orders.sumOf { it.total }} ₺"
"${orders.sumOf { it.total }} ₺"

> Satır grupları
Groups of rows

> Kendi grup başlığı
A group heading of its own

> Siparişler iki gruba ayrılır: açık olanlar ve sonuçlananlar. `rowGroup` her satırın grubunu bir `DataTableGroup` ile söyler: anahtarı (`key`), adı (`header`) ve sayısı (`count`). Tablo, art arda gelen satırların üstüne grubun başlığını kendisi yazar. Sayıyı uygulama verir: gösterilen satırlar bir sayfa olabilir.
The orders fall into two groups: the open ones and the settled ones. `rowGroup` says each row's group with a `DataTableGroup`: its key (`key`), its name (`header`) and its count (`count`). The table writes the group's heading itself, over the rows that follow one another. The count is the app's to give: the rows shown may be one page of them.

> Satırları gruplarına göre dizmek uygulamanın işidir. Burada önce açık olanlar gelir (`compareBy`), grubun içini basılan başlık dizer (`then`): Tutar'a bas, iki grup da kendi içinde sıralanır. Başlıktaki kutu satırları seçer, grupların başlıklarını değil. Dar bir ekranda, kayıtların listesinde de aynı başlıklar durur.
Putting the rows in the order of their groups is the app's work. Here the open ones come first (`compareBy`), and the header that is pressed orders each group inside (`then`): press Total, and each of the two is ordered by itself. The box in the header chooses the rows, and not the groups' headings. On a narrow screen the list of records has the same headings.

> Başlığın içini uygulama çizer (`groupHeader`): güne göre ayrılmış siparişlerin üstünde günün adı ve o günün toplamı durur. Slot grubu ve başlığın altındaki satırları alır; ne çizerse çizsin TalkBack onu başlık olarak okur.
The app draws what the heading holds (`groupHeader`): over orders parted by their day stand the day's name and its total. The slot is given the group and the rows under the heading; whatever it draws, TalkBack reads it as a heading.

> Başlık en az bir satır kadar yüksektir; burada stilin `groupMinHeight`'ı onu alçaltır, satırlar yerinde kalır. Tablonun yüksekliği söylendiği için satırlar tablonun içinde kayar ve grupların başlıkları onlarla birlikte gider.
A heading is at least as tall as a row; here the style's `groupMinHeight` makes it lower, and the rows stay as they are. The table is told a height, so its rows scroll inside it, and the groups' headings go with them.

> **Satır grupları.** `rowGroup` bir satırın hangi grupta olduğunu bir `DataTableGroup` ile söyler: anahtarı, adı ve istenirse sayısı. Art arda gelen satırların üstünde grubun başlığı durur, tabloyu boydan boya geçer. Başlık bir satır değildir: seçilmez, sıralanmaz, sayılmaz; TalkBack onu başlık olarak okur. `groupHeader` başlığın içini uygulamaya çizdirir.
**Groups of rows.** `rowGroup` says which group a row is in with a `DataTableGroup`: its key, its name and, if wanted, its count. Over rows that follow one another stands their group's heading, across the whole table. A heading is no row: it is not chosen, sorted or counted, and TalkBack reads it as a heading. `groupHeader` lets the app draw what the heading holds.

> Satırlar ve kolonlar
Rows and columns

> En yalın hâli: satırlar (`rows`) ve kolonlar (`columns`). Dört kolonun dördü de düz yazıdır ve `DataTableColumn.text` ile yazılır; adet ve tutar sona yaslanır ki basamakları alt alta gelsin.
At its plainest: the rows (`rows`) and the columns (`columns`). All four columns are plain text and are written with `DataTableColumn.text`; the items and the total stand at the end of their columns, so that their digits line up.

> Kolonlara genişlik verilmedi: tablonun genişliğini eşit paylaşırlar. Dar bir ekranda, dik tutulan bir telefonda, tablo kendiliğinden kayıtların listesine döner: her sipariş bir blok olur ve her değerin önünde kolonunun adı yazar.
The columns are given no width: they share the table's width evenly. On a narrow screen, a phone held upright, the table becomes a list of records by itself: each order is a block, and each value has its column's name before it.

> Her başlığın altında, daha küçük yazıyla, kolonun değerlerinin türü yazar: `subtitle`. Ekran okuyucu onu başlıktan sonra okur. Kayıtların listesinde yalnızca başlık yazar.
Under each header, in a smaller type, the kind of the column's values is written: `subtitle`. A screen reader reads it after the header. The list of records writes the header alone.

> "Müşteri"
"Customer"

> "yazı"
"text"

> "Şehir"
"City"

> "Adet"
"Items"

> "sayı"
"number"

> "Tutar"
"Total"

> "para"
"money"

> "Seçili hücrenin kolonu"
"The chosen cell's column"

> "$.orders[${rows.indexOfFirst { it.id == cell.row }}].${cell.column}"
"$.orders[${rows.indexOfFirst { it.id == cell.row }}].${cell.column}"

> "Birden çok kolon"
"Several columns"

> "sıra yok"
"no order"

> "Tek satır"
"One row"

> "${asked.size} satır seçili"
"Rows selected: ${asked.size}"

> "Seçimi bırak"
"Clear selection"

> "Sipariş #${order.id}"
"Order #${order.id}"

> "${order.items} ürün, ${order.city} adresine gönderilecek. Durumu: ${order.status}."
"${order.items} items, to be sent to ${order.city}. Status: ${order.status}."

> "#${it.id} açıldı"
"#${it.id} was opened"

> "Tutar'a kaydır"
"Scroll to Total"

> "Genişlikleri sıfırla"
"Reset the widths"

> "Sipariş"
"Order"

> "Durum"
"Status"

> "Tarih"
"Date"

> "Aç"
"Open"

> "Yüklenirken tut"
"Keep it loading"

> "Bu süzgece uyan sipariş yok"
"No order matches this filter"

> "Süzgeci kaldır"
"Clear the filter"

> "Süzgeç kaldırıldı"
"The filter was cleared"

> "Şeritli"
"Striped"

> "Başlık şeridi"
"Header band"

> "Teslim edildi"
"Delivered"

> "İptal edildi"
"Cancelled"

> "Hazırlanıyor"
"Preparing"

> "Kolonlar"
"Columns"

> "İptal edildi, tutar iade edildi"
"Cancelled, the total refunded"

> "${it.customer} açıldı"
"${it.customer} opened"

> "${it.customer}: ${it.items} ürün, ${it.date}"
"${it.customer}: ${it.items} items, ${it.date}"

> "Deniz Arslan"
"Deniz Arslan"

> "İzmir"
"İzmir"

> "3 Ekim"
"3 October"

> "Elif Kaya"
"Elif Kaya"

> "Ankara"
"Ankara"

> "Yolda"
"On its way"

> "Mert Yıldız"
"Mert Yıldız"

> "İstanbul"
"İstanbul"

> "2 Ekim"
"2 October"

> "Zeynep Demir"
"Zeynep Demir"

> "Bursa"
"Bursa"

> "Can Öztürk"
"Can Öztürk"

> "1 Ekim"
"1 October"

> "Ayşe Şahin"
"Ayşe Şahin"

> "Antalya"
"Antalya"

> "Burak Çelik"
"Burak Çelik"

> "30 Eylül"
"30 September"

> "Selin Aydın"
"Selin Aydın"

> "Emre Koç"
"Emre Koç"

> "Adana"
"Adana"

> "29 Eylül"
"29 September"

> "Naz Polat"
"Naz Polat"

> "Kerem Aksoy"
"Kerem Aksoy"

> "28 Eylül"
"28 September"

> "İpek Güneş"
"İpek Güneş"

> // Sunucunun yerine: istenen sayfa yarım saniye sonra gelir.
// In place of a server: the page that was asked for comes half a second later.

> Seçili hücre
The chosen cell

> Seçili bir hücre (`selectedCell`): bir belgenin metnindeki imlecin tabloda gösterdiği değer, `$.orders[2].total`. Hücrenin tamamı temanın birincil renginde bir çerçeveyle durur, satırının yüksekliğinde; ekran okuyucuya seçili olduğu söylenir. Bir satıra bas: çerçeve o satıra geçer; kolonu üstteki segment seçer. Ok tuşları hücreden hücreye gitmez: tablo okumak içindir, hücreleri dolaşılan bir ızgara değil.
A chosen cell (`selectedCell`): the value a caret in a document's text points at in the table, `$.orders[2].total`. The whole cell stands in a frame of the theme's primary colour, as tall as its row, and a screen reader is told that it is the chosen one. Press a row: the frame moves to it; the segment above chooses the column. The arrow keys do not walk from cell to cell: the table is for reading, not a grid of cells to walk.

> Başlığa basarak sıralama
Sorting by a press on a header

> `sortable = true` olan kolonun başlığı bir düğmedir. Bir başlığa bas: satırlar o kolona göre küçükten büyüğe dizilir ve başlığın yanında yukarıyı gösteren bir ok belirir. Yeniden bas: büyükten küçüğe. Üçüncü basış sırayı kaldırır ve satırlar verildikleri sıraya döner.
The header of a column with `sortable = true` is a button. Press a header: the rows are put in that column's order, smallest first, and an arrow that points up appears beside the header. Press again: largest first. A third press takes the order away, and the rows are as they were given.

> Sıra ekranın durumudur (`sort`); tablo yalnızca istenen sırayı bildirir (`onSortChange`). Satırları sıralamak da ekranın işidir: `sort.comparator(columns)` kolonların karşılaştırıcılarından tek bir karşılaştırıcı kurar. Yazı kolonları yazılarına göre, büyük küçük harf ayırmadan ve dilin alfabesine göre sıralanır (`textOrder`, `rememberTextOrder()`): Müşteri'ye bas, "İpek Güneş" "Emre Koç" ile "Kerem Aksoy" arasına girer; verilmeseydi "İ" ile başladığı için en sona, "Zeynep Demir"den sonraya düşerdi. Adet ve tutar sayıdır ve kendi karşılaştırıcılarını verir: yazı olarak "10", "9"dan önce gelirdi.
The order is the screen's state (`sort`); the table only reports the order that is asked for (`onSortChange`). Ordering the rows is the screen's work too: `sort.comparator(columns)` makes one comparator out of the columns' own. The columns of text are ordered by their text, without regard to case and in the order of the language's alphabet (`textOrder`, `rememberTextOrder()`): press Customer, and "İpek Güneş" stands between "Emre Koç" and "Kerem Aksoy"; without it the name, starting with "İ", would fall to the very end, after "Zeynep Demir". The items and the total are numbers and give comparators of their own: as texts, "10" would come before "9".

> "Birden çok kolon" açıkken basılan kolon sıraya eklenir: önce Şehir'e, sonra Tutar'a bas. Siparişler şehirlere göre dizilir, aynı şehirdekiler tutarlarına göre; başlıklarda kolonun sıradaki yeri yazar.
While "Several columns" is on, a column that is pressed is added to the order: press City, then Total. The orders are put in the order of their cities, and those of one city in the order of their totals; a header shows its column's place in the order.

> Satır seçme ve araç çubuğu
Choosing rows, and a toolbar

> `onSelectionChange` verilen tablonun her satırında bir kutu vardır. Seçili satırların anahtarları ekranın durumudur (`selected`); satırları birbirinden `rowKey` ayırır. Başlıktaki kutu satırların hepsini seçer ya da bırakır; bir kısmı seçiliyken çizgilidir.
A table given `onSelectionChange` has a box in every row. The keys of the chosen rows are the screen's state (`selected`); `rowKey` tells the rows apart. The box in the header chooses every row or lets them all go; it shows a dash while some are chosen.

> Tablonun üstündeki araç çubuğu (`toolbar`) kaç satırın seçildiğini temanın sözleriyle yazar (`PantrixTheme.strings.selectedCount`) ve seçilenleri bırakan bir düğme taşır. `rowLabel` kutuları ekran okuyucuya satırın adıyla okutur: "Deniz Arslan satırını seç".
The toolbar over the table (`toolbar`) writes how many rows are chosen in the theme's words (`PantrixTheme.strings.selectedCount`) and has a button that lets them go. `rowLabel` has a screen reader read the boxes by their rows' names: "Select Deniz Arslan".

> "Tek satır" açıkken kutuların yerini radyo düğmeleri alır (`DataTableSelection.Single`): bir satır seçilince öteki bırakılır ve başlıkta kutu kalmaz.
While "One row" is on, radio buttons take the boxes' place (`DataTableSelection.Single`): choosing a row lets the other go, and no box is left in the header.

> Açılan ve basılan satırlar
Rows that open and rows that are pressed

> `rowDetail` ve `onExpandedChange` verilen tablonun her satırının sonunda bir ok vardır. Oka bas: satırın altında, tablonun genişliğinde ayrıntısı açılır ve ok döner; yeniden basınca kapanır. Açık satırların anahtarları ekranın durumudur (`expanded`): ekran bir satırı kendisi de açabilir.
A table given `rowDetail` and `onExpandedChange` has a chevron at the end of every row. Press a chevron: the row's detail opens under it, as wide as the table, and the chevron turns; another press closes it. The keys of the open rows are the screen's state (`expanded`): the screen can open a row itself.

> `onRowClick` satırın kendisini de bir düğme yapar: satıra basınca hangi siparişin açıldığı kartın "Son olay" satırına yazılır. Ok ve satır ayrı ayrı basılır.
`onRowClick` makes the row itself a button too: a press on a row writes which order was opened on the card's "Last event" line. The chevron and the row are pressed apart.

> Sabit kolonlar ve yana kaydırma
Pinned columns and scrolling sideways

> Yedi kolonun her birine genişlik verildi ve toplamları tablodan geniş: tablo yana kayar. Parmakla sürükle ya da, bir fare bağlıyken, satırların altındaki çubuğu sürükle.
Each of the seven columns is given a width, and together they are wider than the table: the table scrolls sideways. Drag it with a finger or, with a mouse plugged in, drag the bar under the rows.

> Müşteri kolonu başa, düğmenin kolonu sona sabitlendi (`pin`): ötekiler onların altından kayar ve bir şey altlarına girdiğinde kenarlarında birer çizgi belirir. Dik tutulan bir telefonda sabit kolonlar tablonun beşte üçünden çoğunu tutardı: orada onlar da ötekilerle kayar.
The customer's column is pinned at the start and the button's at the end (`pin`): the others scroll under them, and a line appears at their edges while something is under them. On a phone held upright the pinned columns would take more than three fifths of the table: there they scroll with the others.

> Şehir ve Durum kolonlarının başlıklarının sonu fareyle sürüklenir (`resizable`): kolon genişler ya da daralır ve tablo o genişliği tutar. Klavyeyle: Tab ile başlığın sonuna gel, sağ ve sol ok tuşlarıyla genişlet ya da daralt. Tab ile düğmelere git: odağı alan düğme, sabit bir kolonun altında kalmışsa, görünür yere kaydırılır.
The ends of the City and Status headers are dragged with a mouse (`resizable`): the column grows wider or narrower, and the table keeps that width. With the keyboard: come to the header's end with Tab, and make the column wider or narrower with the right and left arrow keys. Go to the buttons with Tab: a button that takes the focus under a pinned column is scrolled into view.

> Tablonun durumunu ekran tutuyor (`rememberDataTableState()`). "Tutar'a kaydır" kolonları o kolon görünene kadar kaydırır (`animateScrollToColumn`); "Genişlikleri sıfırla" sürüklenen genişlikleri bırakır (`columnWidths`).
The screen holds the table's state (`rememberDataTableState()`). "Scroll to Total" scrolls the columns until that column is in view (`animateScrollToColumn`); "Reset the widths" lets the dragged widths go (`columnWidths`).

> Örnek her genişlikte tablodur (`DataTableLayout.Table`): dar ekranda listeye dönmez.
The example is a table at every width (`DataTableLayout.Table`): it does not become a list on a narrow screen.

> Sayfa sayfa, yüklenirken iskeletle
Page by page, with a skeleton while it loads

> Sunucudan sayfa sayfa gelen bir liste: tablo yalnızca ekrandaki sayfanın satırlarını bilir. Ayağında (`footer`) kaç siparişin göründüğü, temanın sözleriyle (`PantrixTheme.strings.rowRange`), ve bir `PantrixPagination` durur.
A list that comes from a server a page at a time: the table knows only the rows of the page on screen. In its footer (`footer`) stand which orders are shown, in the theme's words (`PantrixTheme.strings.rowRange`), and a `PantrixPagination`.

> Başka bir sayfaya git: satırlar gelene kadar tablo yüklenir (`loading`) ve satırların yerinde, tablonun kolonlarında, iskelet satırları durur; başlık ve ayak yerindedir. Burada bekleme yarım saniyelik bir gecikmeyle taklit ediliyor; "Yüklenirken tut" iskeleti bakmak için yerinde tutar.
Go to another page: until the rows come the table is loading (`loading`), and skeleton rows stand in the rows' place, in the table's columns; the header and the footer stay. The waiting is imitated here with a delay of half a second; "Keep it loading" holds the skeleton in place to look at.

> Tablonun yüksekliği söylendi (320dp): başlık yerinde durur, satırlar altında kayar ve yalnızca görünenler kurulur. Son sayfada iki sipariş vardır; tablo aynı yükseklikte kalır ve ayağı yerinden oynamaz.
The table is told a height (320dp): the header stays in place, the rows scroll under it, and only the ones in view are built. The last page has two orders; the table stays as tall, and its footer does not move.

> Satırı olmayan tablo
A table without rows

> Satırı olmayan tablo. İlkine bir şey verilmedi: temanın sözü yazar, "Satır yok". İkincisi kendi içeriğini verir (`empty`): ne olduğunu söyleyen bir yazı ve ne yapılacağını söyleyen bir düğme. İkisinde de başlık yerindedir ve tablo birkaç satır yüksekliğindedir: bir süzgecin boşalttığı tablo başlığına kadar katlanmaz.
A table without rows. The first is given nothing: it writes the theme's words, "No rows". The second gives its own content (`empty`): a text that says what has happened and a button that says what to do. In both the header stays and the table is a few rows tall: a table that a filter has emptied does not fold to its header.

> Başlıktaki kutu, seçilecek satır olmadığı için basılmaz.
The box in the header cannot be pressed, since there is no row to choose.

> Görünümler, şeritler ve renkler
Variants, stripes and colours

> Aynı tablonun üç görünümü. `Plain` satırların arasına birer çizgi çeker ve çevresine bir şey çizmez: bir kartın içindeki tablo için. `Bordered` tablonun çevresine, stilin şekliyle, bir kenar çeker. `Grid` kolonların arasına da çizgi çeker: gözün satır boyunca olduğu kadar kolon boyunca da okuduğu sık bir rapor için.
Three variants of one table. `Plain` draws a line between the rows and nothing around them: for a table inside a card. `Bordered` draws an edge around the table, in the style's shape. `Grid` draws a line between the columns as well: for a dense report the eye reads down as much as along.

> "Şeritli" her iki satırdan birini soluk bir dolguya yatırır (`striped`): geniş bir tabloda göz satırını yitirmez. "Başlık şeridi" başlığın arkasına temanın nötr dolgusunu koyar (`DataTableColors.headerContainer`); başlığın yazısı temanın o dolguyla eşleştirdiği renge döner.
"Striped" lays every other row on a faint fill (`striped`): in a wide table the eye does not lose its row. "Header band" puts the theme's neutral fill behind the header (`DataTableColors.headerContainer`); the header's text turns to the colour the theme pairs with that fill.

> Dar yerde kayıtların listesi
A list of records where it is narrow

> Aynı satırlar, üç düzende. `Auto` tablonun kendi genişliğine bakar: 600dp'den darsa liste, değilse tablo. `Table` her genişlikte tablodur: kolonlar en dar hâllerini korur ve tablo yana kayar. `List` her genişlikte listedir.
The same rows, laid out three ways. `Auto` looks at the table's own width: a list where it is narrower than 600dp, a table otherwise. `Table` is a table at every width: the columns keep their least widths and the table scrolls sideways. `List` is a list at every width.

> Listede her sipariş bir bloktur ve her değerin önünde kolonunun adı yazar. Kutular ve sıralama kalır: listenin üstündeki şeritte hepsini seçen kutu ve sıralanabilen kolonların adları durur.
In the list each order is a block, and each value has its column's name before it. The boxes and the order stay: in the strip over the list stand the box that chooses them all and the names of the columns that sort.

> Düzeni pencere değil, tabloya kalan genişlik belirler: geniş bir ekranın dar bir panelindeki tablo da listedir.
It is the width left to the table that decides the layout, and not the window: a table in a narrow panel of a wide screen is a list too.

> Tonlar ve kapalı satırlar
Tones and closed rows

> `rowTone` bir satırı temanın rollerinden birinin yumuşak dolgusuna yatırır: iptal edilen siparişler tehlike, hazırlananlar uyarı tonundadır, ve satırın yazısı temanın o dolguyla eşlediği renge döner. Ton şeridin üstündedir; seçili satırın boyası tonun da üstüne gelir. Rengin söylediğini Durum kolonu sözle de söyler: renk, görmeyene bir şey söylemez.
`rowTone` lays a row on the soft fill of one of the theme's roles: cancelled orders are in the danger tone and the ones being prepared in the warning tone, and the row's text turns to the colour the theme pairs with that fill. The tone is over the stripe; the fill of a chosen row comes over the tone too. What the colour says, the Status column says in words: a colour says nothing to someone who cannot see it.

> Bir kolonun `tone`'u başlığını boyar: Tutar başlığı bilgi tonundadır.
A column's `tone` paints its header: the Total header is in the info tone.

> Teslim edilen siparişler kapalıdır (`rowEnabled`): soluk çizilirler, kutuları basılmaz ve başlıktaki kutu onları ne seçer ne bırakır. Başlıktaki kutuya bas: yalnızca açık satırlar seçilir.
Delivered orders are closed (`rowEnabled`): they are drawn fainter, their boxes cannot be pressed, and the box in the header neither chooses them nor lets them go. Press the box in the header: only the open rows are chosen.

> Kolonları seçtirme
Letting the reader choose the columns

> Hangi kolonların, hangi sırayla görüneceği `columns` listesinin kendisidir: bir kolonu gizlemek onu listeden çıkarmak, yerini değiştirmek listeyi yeniden dizmektir. Tablo bunun için ayrı bir şey tutmaz.
Which columns are shown, and in which order, is the `columns` list itself: hiding a column is taking it out of the list, and moving one is putting the list in another order. The table keeps nothing of its own for it.

> Üstteki çoklu seçim kutusu gösterilecek kolonları seçtirir; tablo, kolonların tamamından seçilenleri alır. Seçim ekranın durumudur: saklanırsa kullanıcı tabloyu bıraktığı gibi bulur.
The multi-select over the table chooses the columns to show; the table takes the chosen ones out of all its columns. The choice is the screen's state: where it is kept, the reader finds the table as they left it.

> Kendi stiliyle sık satırlar
Dense rows in its own style

> Kendi stiliyle sık bir tablo: `DataTableStyle` satırların ve başlığın en az yüksekliğini, hücrelerin iç boşluğunu ve kutunun köşesini verir. `expander = DataTableExpander.End` açılan satırın okunu satırın sonuna, bir listenin okunun durduğu yere koyar.
A dense table in its own style: `DataTableStyle` gives the least height of the rows and the header, the cells' padding and the box's corners. `expander = DataTableExpander.End` puts an expanding row's arrow at the row's end, where a list's arrow stands.

> Kenar payı, sessiz satırlar ve yayılan hücre
Room at the sides, quiet rows and a spanning cell

> Bir kartın içinde, kenarlarına kolonların arasındaki boşluktan geniş yer bırakan bir tablo: `edgePadding` tablonun iki yanındaki boşluktur, `cellPadding` her hücrenin kendi boşluğu. Başlığın dolgusu ve çizgiler yine kenarlara kadar uzanır. `rowDash` satırların arasındaki çizgiyi kesiklere böler; başlığın çizgisi düz kalır.
A table in a card that leaves more room at its sides than between its columns: `edgePadding` is the room at the table's two sides, and `cellPadding` each cell's own. The header's fill and the lines still run to the sides. `rowDash` breaks the lines between the rows into dashes; the header's line stays solid.

> Teslim edilen siparişler sessizdir (`rowQuiet`): soluk çizilirler ama kapalı değildir, satıra basmak onları da açar. İptal edilen siparişin durum hücresi tutarın kolonuna da yayılır (`span`): tutar yerine neden olmadığını yazar.
Delivered orders are quiet (`rowQuiet`): they are drawn faint but are not closed, and a press on the row opens them too. A cancelled order's status cell spans the total's column too (`span`): it says why there is no total in its place.

> Raporun başlıkları ve dolgulu satırlar
A report's headers and filled rows

> Bir raporun tablosu. Sıralayan her başlık, satırlar ona göre dizili değilken de iki yönlü bir işaret taşır (`sortMark = DataTableSortMark.Always`). Satırların dizildiği kolonun adı ve oku birincil renkte (`sortedHeaderContent`) ve daha kalın (`sortedHeaderTextStyle`) yazılır. Ok, sona yaslanan Adet ve Tutar'da da adın ardında durur (`sortArrowPlace = DataTableSortArrowPlace.AfterName`).
A report's table. Every header that sorts carries a mark of both ways, while the rows are not in its order too (`sortMark = DataTableSortMark.Always`). The name and the arrow of the column the rows are in the order of are written in the primary colour (`sortedHeaderContent`) and heavier (`sortedHeaderTextStyle`). The arrow stands after the name in Items and Total too, which end at their end (`sortArrowPlace = DataTableSortArrowPlace.AfterName`).

> İptal edilen siparişler sayfanın zeminine yatar (`rowFill`): yazıları tablonunki gibi kalır. Satırın başındaki ok satır boyunca bakar ve satır açılınca aşağı döner (`expanderChevron = DataTableChevron.Along`).
The cancelled orders lie on the page's ground (`rowFill`): their text stays the table's. The chevron at a row's start points along the row, and turns down once the row is open (`expanderChevron = DataTableChevron.Along`).

> Adet ve Tutar içerikleri kadar geniştir (`fitsContent = true`): başlıkları, okun yeriyle, ve en geniş değerleri kadar; kalan yer Müşteri, Şehir ve Durum'a kalır.
Items and Total are as wide as what they hold (`fitsContent = true`): their headers, with the arrow's place, and their widest values; the rest is left to Customer, City and Status.

> Satırın başındaki işaret
The mark at a row's start

> Her siparişin durumu satırın başında ince bir çizgiyle de durur (`rowAccent`): iptal edilen kırmızı, hazırlanan turuncu, teslim edilen yeşil; yoldaki siparişin çizgisi yoktur. Çizgi satırın kenarında, seçim kutusundan önce durur ve satırın zeminini değiştirmez: `rowTone` bütün satırı boyar, `rowAccent` yalnızca başını işaretler.
Each order's status stands at its row's start as a thin bar too (`rowAccent`): a cancelled order's is red, one being prepared amber, a delivered one green; an order on its way has none. The bar stands at the row's edge, before the box that chooses it, and leaves the row's ground as it is: `rowTone` paints the whole row, `rowAccent` marks only its start.

> Çizginin genişliği, satırın üstünden ve altından uzaklığı ve kenardan uzak köşelerinin yuvarlaklığı stilden gelir (`accentWidth`, `accentInset`, `accentCorner`); verilmezse 3dp genişliğinde, satır boyunca ve köşesizdir. Dar bir ekranda kayıtların listesinde de her kaydın başında durur, sağdan sola dillerde sağdadır. Çizgi yalnızca çizilir: ne anlama geldiğini satırın Durum hücresi söyler.
The bar's width, how far it stands from the row's top and foot and how round its corners away from the edge are come from the style (`accentWidth`, `accentInset`, `accentCorner`); unless given, it is 3dp wide, runs the row's height and has square corners. On a narrow screen it stands at each record's start in the list of records too, and at the right in languages read from the right. The bar is only drawn: what it means is said by the row's Status cell.

> Kayıtları satır satır, değerlerini kolon kolon gösteren tablo: siparişler, kullanıcılar, faturalar. Başlığı satırları sıralar, kutuları satırları seçtirir, satırları açılır, kolonları yerinde durur ya da yana kayar; dar bir ekranda kayıtların listesine döner.
A table that shows records row by row and their values column by column: orders, users, invoices. Its header orders the rows, its boxes choose them, its rows open, its columns stay in place or scroll sideways; on a narrow screen it becomes a list of records.

> Satırlar çağıranındır. Tablo `rows` ile verilen satırları verildikleri sırayla gösterir ve kendiliğinden hiçbir şeyi değiştirmez: bir başlığa basılınca istenen sıra `onSortChange` ile, bir kutuya basılınca seçilecek satırlar `onSelectionChange` ile, bir oka basılınca açılacak satırlar `onExpandedChange` ile bildirilir. Aynı tablo böylece hem ekranın elinde tuttuğu ve kendi sıraladığı satırları, hem de sunucunun sıralayıp sayfa sayfa gönderdiği satırları gösterir.
The rows are the caller's. The table shows the rows given with `rows` in the order they are given, and changes nothing by itself: a press on a header reports the order that is asked for with `onSortChange`, a press on a box the rows to be chosen with `onSelectionChange`, a press on a chevron the rows to be open with `onExpandedChange`. One table thus shows both the rows a screen holds and orders itself, and the rows a server orders and sends a page at a time.

> **Kolonlar.** Bir kolon `DataTableColumn` ile tanımlanır: anahtarı (`key`), başlığı (`header`) ve bir satırın o kolonda ne gösterdiği (`cell`). Düz yazı gösteren kolon `DataTableColumn.text` ile kısaca yazılır: uzun yazı üç noktayla kesilir. Hücre herhangi bir içerik olabilir: bir rozet, bir düğme, bir avatar.
**Columns.** A column is described with a `DataTableColumn`: its key (`key`), its header (`header`) and what a row shows in that column (`cell`). A column of plain text is written shortly with `DataTableColumn.text`: a long text is cut with an ellipsis. A cell can be any content: a badge, a button, an avatar.

> **Genişlik.** `width` verilen kolon o genişliktedir. Verilmeyenler kalan yeri `weight` paylarına göre bölüşür ve `minWidth`'ten, o da verilmediyse stilin `columnMinWidth`'inden dar olmaz. `alignment` başlığı ve değerleri kolonun bir yanına yaslar: sayılar sona yaslanır ki basamakları alt alta gelsin.
**Width.** A column given a `width` is that wide. Those given none share what is left by their `weight`, and are no narrower than `minWidth` or, where that is not given either, the style's `columnMinWidth`. `alignment` sets the header and the values at one side of the column: numbers stand at its end, so that their digits line up.

> **Yana kaydırma.** Kolonlar en dar hâlleriyle de tabloya sığmıyorsa tablo yana kayar: parmakla sürükleyerek, bir fareyle satırların altındaki çubukla ve klavyeyle: odağı alan hücre görünür yere getirilir.
**Scrolling sideways.** Where the columns do not fit the table even at their least widths, the table scrolls sideways: by a drag of a finger, by the bar under the rows with a mouse, and by the keyboard: the cell that takes the focus is brought into view.

> **Sabit kolonlar.** `pin = DataTablePin.Start` kolonu tablonun başında, `DataTablePin.End` sonunda tutar: ötekiler onların altından kayar. Kayan bir tablonun genişliğinin beşte üçünden çoğu yerinde duracaksa sabit kolonlar da ötekilerle kayar, yalnızca kutular yerinde kalır.
**Pinned columns.** `pin = DataTablePin.Start` keeps a column at the table's start, `DataTablePin.End` at its end: the others scroll under them. Where more than three fifths of a scrolling table's width would stay in place, the pinned columns scroll with the others, and only the boxes stay.

> **Sıralama.** `sortable = true` olan ya da bir `comparator` verilen kolonun başlığı bir düğmedir. İlk basış küçükten büyüğe, ikincisi büyükten küçüğe sıralar, üçüncüsü sırayı kaldırır. Ok yukarıyı gösteriyorsa küçük olan öndedir. `multiSort = true` basılan kolonu sıraya ekler: satırlar ilk kolona göre dizilir, onun eşit saydıklarını sonraki ayırır; başlıklarda kolonun sıradaki yeri yazar. Satırları sıralamak çağıranın işidir: `sort.comparator(columns)` kolonların karşılaştırıcılarından tek bir karşılaştırıcı kurar. Yazı kolonu, dilin alfabesine göre sıralansın diye `textOrder` alır: `rememberTextOrder()` temanın dilininkini verir.
**Sorting.** The header of a column with `sortable = true`, or one given a `comparator`, is a button. The first press orders smallest first, the second largest first, and the third takes the order away. An arrow that points up means the smallest comes first. `multiSort = true` adds the pressed column to the order: the rows are put in the first column's order, and the next settles the ones it holds equal; a header shows its column's place in the order. Ordering the rows is the caller's work: `sort.comparator(columns)` makes one comparator out of the columns' own. A column of text takes a `textOrder` to be ordered by the language's alphabet: `rememberTextOrder()` gives the one of the theme's language.

> **Seçim.** `onSelectionChange` verilen tablonun her satırında bir kutu vardır; seçili satırların anahtarları `selected` ile verilir. Başlıktaki kutu gösterilen satırların hepsini seçer ya da bırakır ve başka sayfalarda seçilmiş olanlara dokunmaz; bir kısmı seçiliyken çizgilidir. `DataTableSelection.Single` kutuların yerine radyo düğmeleri koyar: bir satır seçilince öteki bırakılır.
**Selection.** A table given `onSelectionChange` has a box in every row; the keys of the chosen rows are given with `selected`. The box in the header chooses every row that is shown or lets them all go, and leaves what was chosen on other pages alone; it shows a dash while some are chosen. `DataTableSelection.Single` puts radio buttons in the boxes' place: choosing a row lets the other go.

> **Açılan satırlar.** `rowDetail` ve `onExpandedChange` verilen tablonun her satırında bir ok vardır: basılınca satırın altında, tablonun genişliğinde ayrıntısı açılır. Açık satırların anahtarları `expanded` ile verilir. Ok satırın sonunda durur ve kolonlar kayarken yerinde kalır; `DataTableStyle(expander = DataTableExpander.Start)` onu başa alır.
**Rows that open.** A table given `rowDetail` and `onExpandedChange` has a chevron in every row: a press opens the row's detail under it, as wide as the table. The keys of the open rows are given with `expanded`. The chevron stands at the row's end and stays there while the columns scroll; `DataTableStyle(expander = DataTableExpander.Start)` puts it at the start.

> **Basılan satırlar.** `onRowClick` her satırı tablonun genişliğinde bir düğme yapar.
**Rows that are pressed.** `onRowClick` makes every row a button as wide as the table.

> **Kapalı satırlar.** `rowEnabled` bir satırı kapatır: soluk çizilir, seçilemez ve basılamaz, başlıktaki kutu onu ne seçer ne bırakır. Oku onu yine açar; hücrelerindeki düğmeleri kapatmak çağıranın işidir.
**Closed rows.** `rowEnabled` closes a row: it is drawn fainter, cannot be chosen or pressed, and the box in the header neither chooses it nor lets it go. Its chevron opens it all the same; closing the buttons in its cells is the caller's work.

> **Tonlar.** `rowTone` bir satırı temanın rollerinden birinin yumuşak dolgusuna yatırır ve yazısını o dolguyla eşlenen renge çevirir; bir kolonun `tone`'u başlığını boyar. Rengin söylediği satırda sözle de yazılmalıdır.
**Tones.** `rowTone` lays a row on the soft fill of one of the theme's roles and turns its text to the colour paired with that fill; a column's `tone` paints its header. What the colour says should be written in the row in words too.

> **Yükseklik.** Yüksekliği söylenmeyen tablo satırları kadar yüksektir ve hepsini kurar: kayan bir sayfadaki bir sayfa satır içindir, ve başlığı sayfayla birlikte kayar. Yüksekliği söylenen tablonun başlığı yerinde durur, satırları altında kayar ve yalnızca görünenler kurulur: binlerce satırı taşır. Başlığı yerinde dursun istenen tabloya yükseklik söylenir.
**Height.** A table told no height is as tall as its rows and builds them all: that is for a page of rows, in a page that scrolls, and its header scrolls with the page. A table told a height keeps its header in place, scrolls its rows under it and builds only the ones in view: it holds thousands of rows. A table whose header is to stay in place is told a height.

> **Durum.** Satırların ve kolonların nereye kaydırıldığı ve kolonların sürüklendiği genişlikler bir `DataTableState`'te durur. Ekran onu `rememberDataTableState()` ile kendi tutarsa genişlikleri okur, saklar, sıfırlar (`columnWidths`) ve bir kolona kaydırır (`animateScrollToColumn`).
**State.** Where the rows and the columns are scrolled to and the widths the columns were dragged to are kept in a `DataTableState`. A screen that holds it itself, with `rememberDataTableState()`, reads the widths, keeps them, resets them (`columnWidths`) and scrolls to a column (`animateScrollToColumn`).

> **Dar yerde.** `DataTableLayout.Auto` tablosu, kendi genişliği stilin `compactWidth`'inden (600dp) dar olduğunda kayıtların listesidir: her satır bir blok, her değerin önünde kolonunun adı. Kutular, oklar ve sıralama kalır. `showInList = false` bir kolonu listenin dışında tutar; `listContent` bir kaydı kendi bildiği gibi çizer.
**Narrow.** A table of `DataTableLayout.Auto` is a list of records where its own width is narrower than the style's `compactWidth` (600dp): each row a block, each value with its column's name before it. The boxes, the chevrons and the order stay. `showInList = false` keeps a column out of the list; `listContent` draws a record its own way.

> **Yüklenirken ve boşken.** `loading = true` satırların yerine, tablonun kolonlarında, iskelet satırları koyar. Satırı olmayan tablo temanın "Satır yok" sözünü ya da `empty` ile verileni gösterir.
**Loading and empty.** `loading = true` puts skeleton rows in the rows' place, in the table's columns. A table without rows shows the theme's words, "No rows", or what is given with `empty`.

> **Araç çubuğu ve ayak.** `toolbar` başlığın üstünde, `footer` satırların altında, tablonun kenarının içinde durur: bir başlık ve seçilenlerle yapılacak iş; bir `PantrixPagination`.
**Toolbar and footer.** `toolbar` stands over the header and `footer` under the rows, inside the table's edge: a title and what is done with the chosen rows; a `PantrixPagination`.

> **Görünüm.** `DataTableVariant.Plain` satırların arasına birer çizgi çeker, `Bordered` tablonun çevresine bir kenar daha, `Grid` kolonların arasına da çizgi çeker. `striped = true` her iki satırdan birini soluk bir dolguya yatırır. Stilin `rowDash`'i satırların arasındaki çizgiyi kesikli çizer, `edgePadding`'i tablonun yanlarına hücrelerin arasındakinden başka bir pay bırakır.
**Look.** `DataTableVariant.Plain` draws a line between the rows, `Bordered` an edge around the table as well, and `Grid` lines between the columns too. `striped = true` lays every other row on a faint fill. The style's `rowDash` draws the lines between the rows dashed, and its `edgePadding` leaves room at the table's sides other than between its cells.

> **Sessiz satırlar ve yayılan hücreler.** `rowQuiet` bir satırı kapalı bir satır kadar soluk çizer ama basılır ve açılır. Bir kolonun `span`'i o satırdaki hücresini arkasındaki kolonlara da yayar: bir satırın neden sayısı olmadığını onların yerine yazar.
**Quiet rows and spanning cells.** `rowQuiet` draws a row as faint as a closed one, and it is still pressed and opened. A column's `span` spreads its cell in that row over the columns after it: it writes why a row has no figures in their place.

> **Genişliği değişen kolonlar.** `resizable = true` olan kolonun başlığının sonu fareyle sürüklenir. Klavye oraya kolonun adından sonra Tab ile gelir ve satır boyunca ok tuşları kolonu genişletir ya da daraltır; ekran okuyucuya genişlik, değiştirilebilen bir değer olarak söylenir. Parmak onu sürüklemez, o dar şerit bir parmağın tutacağı yer değildir; telefona ya da tablete bağlanan bir fare sürükler.
**Columns of a changing width.** The end of a header whose column is `resizable = true` is dragged with a mouse. The keyboard comes to it with Tab after the column's name, and the arrow keys along the row make the column wider or narrower; a screen reader is told the width as a value that can be changed. A finger does not drag it, that narrow strip being no place for a finger to hold; a mouse connected to a phone or a tablet does.

> **Kolonları seçtirme.** Hangi kolonların hangi sırayla görüneceği `columns` listesinin kendisidir: bir kolonu gizleyen ya da yerini değiştiren ekran tabloya başka bir liste verir.
**Choosing the columns.** Which columns are shown, and in which order, is the `columns` list itself: a screen that hides a column or moves one gives the table another list.

> **Başlıkların yazısı.** `headerTextStyle` başlıkların yazı stilidir. Başlıklar yazıldıkları gibi yazılır: küçük, aralıklı büyük harfler isteyen tablo stili verir ve başlıklarını büyük harfle yazar.
**The headers' type.** `headerTextStyle` is the type the headers are written in. The headers are written as they are given: a table that wants small capitals set apart gives the type and writes its headers in capitals.

> **Sıralamanın işaretleri.** Stilin `sortMark`'ı sıralayan her başlığa, satırlar ona göre dizili değilken de iki yönlü bir işaret koyar; `sortArrowPlace` oku sona yaslanan kolonlarda da adın ardına alır. Satırların dizildiği kolonun adı `DataTableColors`'ın `sortedHeaderContent`'iyle ve `sortedHeaderTextStyle`'la yazılır.
**The sort's marks.** The style's `sortMark` puts a mark of both ways on every header that sorts, while the rows are not in its order too; `sortArrowPlace` moves the arrow after the name in the columns that end at their end too. The name of the column the rows are in the order of is written in `DataTableColors`' `sortedHeaderContent` and in `sortedHeaderTextStyle`.

> **Satırın dolgusu ve oku.** `rowFill` bir satırı uygulamanın kendi rengine yatırır, yazısını tablonunki gibi bırakır. Stilin `expanderChevron`'ı satırı açan oku satır boyunca baktırır; satır açılınca ok aşağı döner.
**A row's fill and chevron.** `rowFill` lays a row on the app's own colour, and leaves its text the table's. The style's `expanderChevron` points the chevron that opens a row along the row; once the row opens, the chevron turns down.

> **Satırın başındaki işaret.** `rowAccent` satırın başına, seçim kutusundan önce, tonun rolünün renginde ince bir çizgi koyar: bütün satırı boyamadan bir durumu işaretler. Genişliği, satırın üstünden ve altından uzaklığı ve köşeleri stilin `accentWidth`, `accentInset` ve `accentCorner`'ıdır.
**The mark at a row's start.** `rowAccent` puts a thin bar in the tone's role colour at the row's start, before the box that chooses it: it marks a state without painting the whole row. Its width, how far it stands from the row's top and foot, and its corners are the style's `accentWidth`, `accentInset` and `accentCorner`.

> **İçeriği kadar kolonlar.** `fitsContent = true` olan kolon başlığı, okunun yeriyle, ve en geniş hücresi kadar geniştir; kalanı paylaşan kolonlara kalır. Tablo bunun için her satırın hücresini bir kez daha, görünmeden ölçer: bir sayfa satır içindir, binlercesi için değil.
**Columns as wide as what they hold.** A column with `fitsContent = true` is as wide as its header, with its arrow's place, and its widest cell; the rest is left to the columns that share. For this the table measures each row's cell once more, unseen: it is for a page of rows, not thousands.

> **Renkler.** `DataTableColors` tablonun dolgusunu, yazısını, başlığın şeridini ve yazısını, şeridi, seçili satırın dolgusunu ve çizgileri ayrı ayrı boyar; verilmeyen temanınkidir.
**Colours.** `DataTableColors` paints the table's fill, its text, the header's band and its text, the stripe, the fill of a chosen row and the lines one by one; what is not given is the theme's.

> **Klavye.** Tab sıralayan başlıklardan, kutulardan, oklardan, basılan satırlardan ve hücrelerin içindekilerden geçer; ok tuşları odağı o yöndeki en yakın olana taşır. Basılacak bir şey tutmayan hücre durak değildir: bu, okunan ve üstünde iş yapılan bir tablodur, hücre hücre gezilen bir ızgara değil. Bir klavyeyle, tablo kayıyorsa, satırların penceresi de bir duraktır: orada ok tuşları, Page Up, Page Down, Home ve End tabloyu kaydırır.
**Keyboard.** Tab goes through the headers that sort, the boxes, the chevrons, the rows that are pressed and whatever the cells hold; the arrow keys move the focus to the nearest of them that way. A cell that holds nothing to press is no stop: this is a table to read and to act on, and not a grid to walk cell by cell. With a keyboard, while the table scrolls, the rows' window is a stop too: there the arrow keys, Page Up, Page Down, Home and End scroll the table.

> **Ekran okuyucu.** Bir başlık, başlık olduğunu ve kolonuna göre nasıl sıralandığını söyler. `rowLabel` verilirse bir satırın kutusu satırın adıyla okunur: "Ada Lovelace satırını seç". Bir hücre kaçıncı satırda ve kolonda olduğunu söyler.
**Screen reader.** A header says that it is a header and how the rows are ordered by its column. Where `rowLabel` is given a row's box is read by the row's name: "Select Ada Lovelace". A cell says which row and column it is in.

> **Otomasyon.** `tagKey` verilen tablo `DataTable_<tagKey>` olur ve parçaları onun içinde adlandırılır: `Header_<kolon>`, `Row_<satır>`, `Cell_<satır>/<kolon>`, `Select_<satır>`, `Toggle_<satır>`, `Detail_<satır>`, `Group_<grup>`. Basışlar `DataTable` olayı olarak bildirilir: `sort`, `select`, `selectAll`, `expand`, `collapse`, `open`.
**Automation.** A table given a `tagKey` is `DataTable_<tagKey>`, and its parts are named inside it: `Header_<column>`, `Row_<row>`, `Cell_<row>/<column>`, `Select_<row>`, `Toggle_<row>`, `Detail_<row>`, `Group_<group>`. Presses are reported as a `DataTable` event: `sort`, `select`, `selectAll`, `expand`, `collapse`, `open`.

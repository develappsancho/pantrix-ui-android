# components/data/datatable/DataTableColumn.kt

> One column of a `PantrixDataTable`: its header, how wide it is, and what a row shows in it.
Bir `PantrixDataTable`'ın bir kolonu: başlığı, ne kadar geniş olduğu ve bir satırın onda ne gösterdiği.

> A column of plain text is written shorter with `DataTableColumn.text`, which cuts a long text with an ellipsis and orders the rows by it.
Düz yazı gösteren bir kolon `DataTableColumn.text` ile daha kısa yazılır: uzun yazıyı üç noktayla keser ve satırları ona göre sıralar.

> **Width.** A column given a `width` is that wide. One given none shares what the fixed columns leave, by its `weight`, and is no narrower than `minWidth`. One that `fitsContent` is as wide as what it holds: its header, with the place of its order's arrow, and the widest of its rows' cells. Where the columns do not fit the table at their least widths, they keep those and the table scrolls sideways.
**Genişlik.** `width` verilen kolon o genişliktedir. Verilmeyen, sabit kolonların bıraktığını `weight` payına göre paylaşır ve `minWidth`'ten dar olmaz. `fitsContent` olan kolon tuttuğu kadar geniştir: sırasının okunun yeriyle başlığı ve satırlarının hücrelerinin en genişi kadar. Kolonlar en dar hâlleriyle tabloya sığmıyorsa o genişlikleri korurlar ve tablo yana kayar.

> What tells this column from the others, the same in every language: what a `DataTableSort` names, and the column's automation key. No two columns of a table have one key.
Bu kolonu ötekilerden ayıran ve her dilde aynı olan şey: bir `DataTableSort` bunu adlandırır, kolonun otomasyon anahtarı da budur. Bir tablonun iki kolonunun anahtarı aynı olamaz.

> The column's name, written once over the rows and before each value in the list a narrow table becomes. It is written as given: a header is a word of a language before it is a style, and the table does not turn it to capitals.
Kolonun adı: satırların üstünde bir kez, dar bir tablonun dönüştüğü listede ise her değerin önünde yazar. Verildiği gibi yazılır: bir başlık bir stil olmadan önce bir dilin sözüdür ve tablo onu büyük harfe çevirmez.

> A fixed width, or `Dp.Unspecified` for a share of what is left.
Sabit bir genişlik, ya da kalandan bir pay için `Dp.Unspecified`.

> This column's share of what the fixed columns leave, where `width` is unspecified.
`width` verilmediğinde, sabit kolonların bıraktığından bu kolona düşen pay.

> The least width of a column that shares, or `Dp.Unspecified` for the style's `columnMinWidth`.
Paylaşan bir kolonun en dar hâli, ya da stilin `columnMinWidth`'i için `Dp.Unspecified`.

> Where the header and what a row shows stand in the column. Numbers end at its end, so that their digits line up.
Başlığın ve bir satırın gösterdiğinin kolonda nerede durduğu. Sayılar kolonun sonunda biter ki basamakları alt alta gelsin.

> Whether a press on the header asks for the rows in this column's order. A column with a `comparator` is sortable without it. The header of a column that sorts keeps the place of the order's arrow beside its name, whether the rows are in its order or not: a `width` that just fits the name cuts it.
Başlığa basmanın satırları bu kolonun sırasıyla isteyip istemediği. `comparator` verilen kolon bu olmadan da sıralanabilir. Sıralayan kolonun başlığı, satırlar onun sırasında olsun olmasın, adının yanında sıranın okunun yerini tutar: ada ancak yeten bir `width` adı keser.

> How two rows compare by this column, smallest first, for a screen that holds all its rows and orders them itself with comparator. A table whose order is made elsewhere, as by a server, names none.
İki satırın bu kolona göre nasıl karşılaştırıldığı, küçük olan önce: bütün satırlarını elinde tutan ve onları comparator ile kendisi sıralayan bir ekran için. Sırası başka yerde, bir sunucuda olduğu gibi, kurulan tablo bunu vermez.

> Whether the column stays at an edge while the others scroll sideways.
Ötekiler yana kayarken kolonun bir kenarda durup durmadığı.

> Whether the column's width can be changed at the end of its header: by the arrow keys once Tab has come there, and by a screen reader, which sets it. The table keeps the width it was given.
Kolonun genişliğinin başlığının sonunda değiştirilip değiştirilemeyeceği: Tab oraya geldiğinde ok tuşlarıyla ve onu veren ekran okuyucuyla. Tablo verilen genişliği tutar.

> Whether the column is in the list a narrow table becomes: one of a record's lines, and, where it sorts, one of the names over the list that order it. A column that is there for the table's shape, as a row's actions are, is left out. So is one that a record drawn its own way does not show: it sorts in the table, and the list is not ordered by what it does not show.
Kolonun, dar bir tablonun dönüştüğü listede olup olmadığı: bir kaydın satırlarından biri, ve sıralıyorsa listenin üstünde onu sıralayan adlardan biri. Tablonun biçimi için orada duran bir kolon, bir satırın eylemleri gibi, dışarıda bırakılır. Kendi yoluyla çizilen bir kaydın göstermediği kolon da öyle: tabloda sıralar, ve liste göstermediği şeye göre sıralanmaz.

> What the column's header is tinted with, or null for a header like the others: the soft fill of one of the theme's roles behind the column's name, which is written in the colour the theme pairs with it. It marks the header alone. What the rows show under it is `cell`'s to colour.
Kolonun başlığının neyle boyandığı, ya da ötekiler gibi bir başlık için null: kolonun adının arkasında temanın rollerinden birinin yumuşak dolgusu; ad, temanın o dolguyla eşlediği renkte yazılır. Yalnızca başlığı işaretler. Satırların onun altında gösterdiğini boyamak `cell`'in işidir.

> A second, smaller line under the header in the table, or null for none: what kind of values the column holds, as `"date"` or `"number"`. A screen reader reads it after the header. The list a narrow table becomes writes the header alone before each value.
Tabloda başlığın altında ikinci, daha küçük bir satır, ya da yoksa null: kolonun ne tür değerler tuttuğu, `"date"` ya da `"number"` gibi. Ekran okuyucu onu başlıktan sonra okur. Dar bir tablonun dönüştüğü liste her değerin önüne yalnızca başlığı yazar.

> How many columns a row's cell here stands across: itself and the ones drawn after it, or null for one. A row that says why it has no figures writes that across their columns, as a table's `colspan` does; the cells it covers are not drawn in that row, and in the list a narrow table becomes they have no line in its record. A span stays within the columns pinned to the same edge, or within the ones that scroll.
Bir satırın buradaki hücresinin kaç kolona yayıldığı: kendisi ve arkasından çizilenler; bir için null. Neden sayısı olmadığını söyleyen bir satır bunu onların kolonlarına yayarak yazar, bir tablonun `colspan`'i gibi; kapladığı hücreler o satırda çizilmez, dar bir tablonun döndüğü listede de kaydında satırları yoktur. Bir yayılma aynı kenara sabitlenmiş kolonların ya da kayanların içinde kalır.

> Whether the column is as wide as what it holds, in place of a `width` or a share: its header, whether the rows are in its order or not and with the place of its order's arrow where it sorts, and the widest of its rows' cells, with the cell's room at their sides, and no narrower than `minWidth` where that is given. A column of counts and dates is no wider than its words in every language, and leaves the rest to the columns that share. The table composes each row's cell once more to measure it, never placed and hidden from a screen reader, though a test that reads the unmerged tree finds its texts there: a column for a page of rows, not for thousands, whose cells start nothing as they are composed.
Kolonun, bir `width` ya da bir pay yerine tuttuğu kadar geniş olup olmadığı: satırlar onun sırasında olsun olmasın, sıraladığı yerde sırasının okunun yeriyle birlikte başlığı ve yanlarında hücrenin payıyla satırlarının hücrelerinin en genişi kadar; verildiği yerde `minWidth`'ten dar değil. Sayıların ve tarihlerin kolonu her dilde sözcüklerinden geniş olmaz ve kalanı paylaşan kolonlara bırakır. Tablo her satırın hücresini ölçmek için bir kez daha kurar; hiç yerleştirilmez ve ekran okuyucudan gizlidir, ama birleştirilmemiş ağacı okuyan bir test yazılarını orada bulur: binlerce değil bir sayfa satır için, hücreleri kurulurken hiçbir şey başlatmayan bir kolon.

> What a row shows in this column. A screen reader reads it as one thing, apart from what it holds to press.
Bir satırın bu kolonda gösterdiği. Ekran okuyucu onu, basılacak tuttukları dışında, tek bir şey olarak okur.

> what tells this column from the others, the same in every language: what a `DataTableSort` names, and the column's automation key. No two columns of a table have one key.
bu kolonu ötekilerden ayıran ve her dilde aynı olan şey: bir `DataTableSort` bunu adlandırır, kolonun otomasyon anahtarı da budur. Bir tablonun iki kolonunun anahtarı aynı olamaz.

> the column's name, written once over the rows and before each value in the list a narrow table becomes. It is written as given: the table does not turn it to capitals.
kolonun adı: satırların üstünde bir kez, dar bir tablonun dönüştüğü listede ise her değerin önünde yazar. Verildiği gibi yazılır: tablo onu büyük harfe çevirmez.

> a fixed width, or `Dp.Unspecified` for a share of what is left.
sabit bir genişlik, ya da kalandan bir pay için `Dp.Unspecified`.

> this column's share of what the fixed columns leave, where `width` is unspecified.
`width` verilmediğinde, sabit kolonların bıraktığından bu kolona düşen pay.

> the least width of a column that shares, or `Dp.Unspecified` for the style's `columnMinWidth`.
paylaşan bir kolonun en dar hâli, ya da stilin `columnMinWidth`'i için `Dp.Unspecified`.

> where the header and what a row shows stand in the column. Numbers end at its end, so that their digits line up.
başlığın ve bir satırın gösterdiğinin kolonda nerede durduğu. Sayılar kolonun sonunda biter ki basamakları alt alta gelsin.

> whether a press on the header asks for the rows in this column's order. A column with a `comparator` is sortable without it. The header of a column that sorts keeps the place of the order's arrow beside its name: a `width` that just fits the name cuts it.
başlığa basmanın satırları bu kolonun sırasıyla isteyip istemediği. `comparator` verilen kolon bu olmadan da sıralanabilir. Sıralayan kolonun başlığı adının yanında sıranın okunun yerini tutar: ada ancak yeten bir `width` adı keser.

> whether the column stays at an edge while the others scroll sideways.
ötekiler yana kayarken kolonun bir kenarda durup durmadığı.

> whether the column's width can be changed at the end of its header, by the arrow keys and by a screen reader. The table keeps the width it was given.
kolonun genişliğinin başlığının sonunda, ok tuşlarıyla ve ekran okuyucuyla değiştirilip değiştirilemeyeceği. Tablo verilen genişliği tutar.

> whether the column is in the list a narrow table becomes: one of a record's lines, and, where it sorts, one of the names over the list that order it.
kolonun, dar bir tablonun dönüştüğü listede olup olmadığı: bir kaydın satırlarından biri, ve sıralıyorsa listenin üstünde onu sıralayan adlardan biri.

> what the column's header is tinted with, or null for a header like the others: the soft fill of one of the theme's roles behind the column's name, which is written in the colour the theme pairs with it. It marks the header alone.
kolonun başlığının neyle boyandığı, ya da ötekiler gibi bir başlık için null: kolonun adının arkasında temanın rollerinden birinin yumuşak dolgusu; ad, temanın o dolguyla eşlediği renkte yazılır. Yalnızca başlığı işaretler.

> how many lines a row's text has at the most.
bir satırın yazısının en çok kaç satır olduğu.

> how two texts compare, for a column that orders the rows by its text: the order of a language, as `PantrixLocale.textOrder` and `rememberTextOrder` give it.
satırları yazısına göre sıralayan bir kolon için iki yazının nasıl karşılaştırıldığı: bir dilin sırası, `PantrixLocale.textOrder` ve `rememberTextOrder`'ın verdiği gibi.

> a second, smaller line under the header in the table, or null for none: what kind of values the column holds, as `"date"`. A screen reader reads it after the header.
tabloda başlığın altında ikinci, daha küçük bir satır, ya da yoksa null: kolonun ne tür değerler tuttuğu, `"date"` gibi. Ekran okuyucu onu başlıktan sonra okur.

> whether the column is as wide as its header and its widest text, in place of a `width` or a share, as `DataTableColumn.fitsContent` says.
kolonun, bir `width` ya da bir pay yerine başlığı ve en geniş yazısı kadar geniş olup olmadığı; `DataTableColumn.fitsContent`'in söylediği gibi.

> what a row shows in this column.
bir satırın bu kolonda gösterdiği şey.

> A column of plain text: `text` says what a row shows, on `maxLines` lines at the most, cut with an ellipsis where it is longer, in the control label's type.
Düz yazı gösteren bir kolon: `text` bir satırın ne gösterdiğini söyler; yazı en çok `maxLines` satırdır, daha uzunsa üç noktayla kesilir ve kontrol etiketinin yazı stiliyle yazılır.

> Given `sortable = true` and no `comparator`, it orders the rows by that text, without regard to case. A column of numbers written as text names its own `comparator`: as texts, `10` comes before `9`.
`sortable = true` verilir ve `comparator` verilmezse satırları o yazıya göre, büyük küçük harf ayırmadan sıralar. Yazı olarak yazılan sayıların kolonu kendi `comparator`'ını verir: yazı olarak `10`, `9`'dan önce gelir.

> Unless told, the texts are compared letter by letter as Unicode numbers the letters: the same on every device, and not as any language's alphabet has them, so that `ç` comes after `z`. Names that a reader looks up by their alphabet are given the language's own order with `textOrder`:
Söylenmedikçe yazılar harf harf, Unicode'un harflere verdiği sayılarla karşılaştırılır: her cihazda aynıdır ve hiçbir dilin alfabesi değildir; `ç`, `z`'den sonra gelir. Okurun alfabesine göre aradığı adlara dilin kendi sırası `textOrder` ile verilir:

> Which column the rows of a `PantrixDataTable` are in the order of, and which way round.
Bir `PantrixDataTable`'ın satırlarının hangi kolona göre ve hangi yönde sıralandığı.

> The `DataTableColumn.key` of the column.
Kolonun `DataTableColumn.key`'i.

> Whether the largest comes first. Smallest first unless set.
En büyüğün önce gelip gelmediği. Verilmezse en küçük önce gelir.

> Where a column of a `PantrixDataTable` stands while the others scroll sideways.
Bir `PantrixDataTable`'ın bir kolonunun, ötekiler yana kayarken nerede durduğu.

> With the others: it scrolls sideways where the columns do not fit the table.
Ötekilerle birlikte: kolonlar tabloya sığmadığında yana kayar.

> At the table's start, before every column that scrolls: the column that names a row. It stays there while the others scroll under its edge. The right edge in a right-to-left layout.
Tablonun başında, kayan her kolondan önce: bir satırı adlandıran kolon. Ötekiler kenarının altından kayarken orada durur. Sağdan sola düzende sağ kenardır.

> At the table's end, after every column that scrolls: a row's actions.
Tablonun sonunda, kayan her kolondan sonra: bir satırın eylemleri.

> One cell of a `PantrixDataTable`: the value of one row in one column, as a place in a document's text points at `$.orders[2].total`.
Bir `PantrixDataTable`'ın bir hücresi: bir belgenin metnindeki bir yerin `$.orders[2].total`'ı gösterdiği gibi, bir satırın bir kolondaki değeri.

> The key of the row, as the table's `rowKey` gives it.
Satırın, tablonun `rowKey`'inin verdiği biçimde anahtarı.

> How two rows compare in this order: by the first column named, and where that says they are equal by the next. Each column compares by its own `DataTableColumn.comparator`, turned round where the order is descending; a column that has none, or that is not among `columns`, says nothing. With no order at all every two rows are equal, and a sort that keeps equal rows as they were, as `sortedWith` does, leaves the list as it is.
İki satırın bu sırada nasıl karşılaştırıldığı: adı geçen ilk kolona göre, o eşit dediğinde sonrakine göre. Her kolon kendi `DataTableColumn.comparator`'ıyla karşılaştırır; sıra azalansa tersine çevrilir. Karşılaştırıcısı olmayan ya da `columns` arasında bulunmayan bir kolon bir şey söylemez. Hiç sıra yoksa her iki satır eşittir; eşit satırları oldukları gibi bırakan bir sıralama, `sortedWith` gibi, listeyi olduğu gibi bırakır.

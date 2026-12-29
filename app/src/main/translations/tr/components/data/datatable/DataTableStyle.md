# components/data/datatable/DataTableStyle.kt

> How much a `PantrixDataTable` draws around its rows.
Bir `PantrixDataTable`'ın satırlarının çevresine ne kadar çizdiği.

> A line between one row and the next, and nothing around the table: for a table inside a card or on a page.
Bir satırla sonraki arasında bir çizgi; tablonun çevresinde bir şey yok: bir kartın içindeki ya da bir sayfadaki tablo için.

> One edge around the whole table, in the style's shape, with a line between the rows inside it.
Bütün tablonun çevresinde, stilin şekliyle, tek bir kenar; içinde satırların arasında birer çizgi.

> That edge, and a line between the columns as well: for a dense report the eye reads down as much as along.
O kenar, ve kolonların arasında da birer çizgi: gözün satır boyunca olduğu kadar kolon boyunca da okuduğu sık bir rapor için.

> Whether a `PantrixDataTable` is drawn as a table or as a list of records.
Bir `PantrixDataTable`'ın tablo olarak mı, kayıtların listesi olarak mı çizildiği.

> A table where there is room for one, and a list where the table itself is narrower than the style's `compactWidth`: what a table of six columns has to become on a phone.
Yeri olan yerde tablo, tablonun kendisi stilin `compactWidth`'inden dar olduğunda liste: altı kolonlu bir tablonun telefonda dönüşmesi gereken şey.

> Always a table, however narrow its place: its columns keep their least widths and scroll sideways.
Yeri ne kadar dar olursa olsun hep tablo: kolonları en dar hâllerini korur ve yana kayar.

> Always a list: each record a block of its own, a column's header before each of its values.
Hep liste: her kayıt kendi bloğu, her değerin önünde kolonunun başlığı.

> How many rows of a `PantrixDataTable` can be chosen at a time.
Bir `PantrixDataTable`'ın aynı anda kaç satırının seçilebildiği.

> Any number of rows, each by a checkbox of its own, and all of them at once by the checkbox in the header.
İstenildiği kadar satır: her biri kendi onay kutusuyla, hepsi birden başlıktaki onay kutusuyla.

> One row, by a radio button: choosing another lets the first go.
Tek satır, bir radyo düğmesiyle: bir başkasını seçmek ilkini bırakır.

> What a row of a `PantrixDataTable` means, or the header of a column: drawn as the soft fill of one of the theme's roles, written in the colour the theme pairs with it.
Bir `PantrixDataTable` satırının ya da bir kolonun başlığının ne anlama geldiği: temanın rollerinden birinin yumuşak dolgusuyla çizilir, temanın onunla eşlediği renkte yazılır.

> A tint says nothing to someone who cannot see it: what it means stands in the row as words too.
Bir boya, onu göremeyene bir şey söylemez: ne anlama geldiği satırda sözle de yazar.

> Something worth knowing that is neither good nor bad.
İyi ya da kötü olmayan, bilinmeye değer bir şey.

> Something that worked or is well.
İşleyen ya da yolunda olan bir şey.

> Something to look at before it becomes a problem.
Sorun olmadan önce bakılacak bir şey.

> Something that failed, or is overdue.
Başarısız olan ya da gecikmiş bir şey.

> Set apart without a judgement in it: a row of totals, a column of another kind.
İçinde bir yargı olmadan ayrı tutulan: bir toplam satırı, başka türden bir kolon.

> Where the button that opens a row of a `PantrixDataTable` stands.
Bir `PantrixDataTable` satırını açan düğmenin nerede durduğu.

> Before the first column, after the box that chooses the row.
İlk kolondan önce, satırı seçen kutudan sonra.

> After the last column, at the row's end, where a list's row has its chevron. It stays there while the columns scroll.
Son kolondan sonra, satırın sonunda, bir listenin satırında okun durduğu yerde. Kolonlar kayarken orada kalır.

> What the header of a column that sorts shows in a `PantrixDataTable` while the rows are not in its order.
Bir `PantrixDataTable`'da sıralayan bir kolonun başlığının, satırlar onun sırasında değilken gösterdiği.

> Nothing until a pointer or the focus is on it, when the arrow shows faintly which way a press would order.
Bir imleç ya da odak üstüne gelene dek hiçbir şey; o zaman ok, bir basışın hangi yöne sıralayacağını soluk gösterir.

> A mark of both ways, a chevron up over a chevron down, on every header that sorts: a report whose reader is to see at a glance which of its columns order the rows.
Sıralayan her başlıkta iki yönlü bir işaret, aşağıyı gösteren bir okun üstünde yukarıyı gösteren bir ok: okuru kolonlarından hangilerinin satırları sıraladığını bir bakışta görecek bir rapor için.

> Where the arrow of a column's order stands by its name in a `PantrixDataTable`'s header.
Bir `PantrixDataTable`'ın başlığında bir kolonun sırasının okunun adının neresinde durduğu.

> On the side of the name away from the column's edge: after it, and before it in a column that ends at its end, so that the name stands over the column's values.
Adın kolonun kenarından uzak yanında: ardında, sonuna yaslanan bir kolonda ise önünde; böylece ad kolonun değerlerinin üstünde durur.

> After the name in every column, as the name is read: at the end of a column that ends at its end.
Her kolonda, adın okunduğu gibi, adın ardında: sonuna yaslanan bir kolonun sonunda.

> Which way the chevron that opens a row of a `PantrixDataTable` points.
Bir `PantrixDataTable`'ın satırını açan okun hangi yöne baktığı.

> Down while the row is closed, and up once it is open, as a disclosure under a list's row points.
Satır kapalıyken aşağı, açılınca yukarı; bir listenin satırının altındaki bir açıcının baktığı gibi.

> Along the row, towards its end, while it is closed, and down once it is open, as a tree's branch points.
Satır kapalıyken satır boyunca, sonuna doğru, açılınca aşağı; bir ağacın dalının baktığı gibi.

> `PantrixDataTable`'s geometry: how tall a header and a row are at the least, the room a cell has around what it shows, and the edge.
`PantrixDataTable`'ın geometrisi: bir başlığın ve bir satırın en az ne kadar yüksek olduğu, bir hücrenin gösterdiğinin çevresindeki boşluk ve kenar.

> The rows are Material's data table rows, 52dp under a header of 56dp with 16dp at a cell's sides.
Satırlar Material'ın veri tablosunun satırlarıdır: 56dp'lik bir başlığın altında 52dp, bir hücrenin yanlarında 16dp.

> The heights, and the room in a cell, follow the density: a table is where a compact screen earns its name. The sort arrow's size, the line's width, the shape and the widths the layout goes by do not.
Yükseklikler ve hücredeki boşluk yoğunluğu izler: sıkı bir ekran adını en çok tabloda hak eder. Sıralama okunun boyu, çizginin kalınlığı, şekil ve düzenin baktığı genişlikler izlemez.

> The corners of the edge around the table in `DataTableVariant.Bordered` and `DataTableVariant.Grid`: a step of the brand's shape scale, or a fixed shape.
`DataTableVariant.Bordered` ve `DataTableVariant.Grid` tablosunun çevresindeki kenarın köşeleri: markanın şekil ölçeğinin bir adımı ya da sabit bir şekil.

> The least height of the header. A header's name on two lines makes it taller.
Başlığın en az yüksekliği. İki satıra yazılan bir başlık adı onu yükseltir.

> The least height of a row. What a cell shows makes its row taller, and a row that holds a control is no lower than Android's touch target.
Bir satırın en az yüksekliği. Bir hücrenin gösterdiği satırını yükseltir; bir kontrol taşıyan satır da Android'in dokunma hedefinden alçak olmaz.

> The room between a cell's sides and what it shows.
Bir hücrenin yanları ile gösterdiği arasındaki boşluk.

> The room over and under what a cell shows, where that needs more than the least height.
Bir hücrenin gösterdiğinin üstündeki ve altındaki boşluk: gösterdiği, en az yükseklikten çoğuna gerek duyduğunda.

> The least width of a column that shares the table's width and names no least of its own. The columns keep it where the table is too narrow for them, and the table scrolls sideways.
Tablonun genişliğini paylaşan ve kendi en dar hâlini söylemeyen bir kolonun en az genişliği. Tablo kolonlara dar geldiğinde kolonlar bunu korur ve tablo yana kayar.

> The width and height of the arrow beside the header of the column the rows are in the order of.
Satırların sıralandığı kolonun başlığının yanındaki okun eni ve boyu.

> The width of the lines between the rows and the columns, and of the edge. Zero draws none.
Satırların ve kolonların arasındaki çizgilerin ve kenarın kalınlığı. Sıfır hiçbirini çizmez.

> Narrower than this, a table of `DataTableLayout.Auto` is drawn as a list of records.
Bundan dar olan bir `DataTableLayout.Auto` tablosu kayıtların listesi olarak çizilir.

> Where the button that opens a row stands: at the row's end, as a list's chevron does. Null leaves it as it is.
Satırı açan düğmenin nerede durduğu: satırın sonunda, bir listenin okunun durduğu gibi. Null olduğu gibi bırakır.

> How far what a row shows stands from the table's sides: the `cellPadding` of the cells nearest them unless given. A table whose columns stand further apart or closer together than its rows stand from its card's edges gives it, as one inside a card's own room gives none, and its header's fill and its lines still run to the sides.
Bir satırın gösterdiğinin tablonun yanlarından ne kadar uzakta durduğu: verilmedikçe onlara en yakın hücrelerin `cellPadding`'i. Kolonları, satırlarının kartının kenarlarından durduğundan daha uzak ya da daha yakın duran bir tablo onu verir, bir kartın kendi payının içinde duran bir tablonun hiç vermediği gibi; başlığın dolgusu ve çizgileri yine yanlara kadar uzanır.

> How the lines between the rows are broken into dashes, or null for solid lines. The header's line, the lines down the columns and the edge stay solid.
Satırların arasındaki çizgilerin kesiklere nasıl bölündüğü; düz çizgiler için null. Başlığın çizgisi, kolonların arasındaki çizgiler ve kenar düz kalır.

> What the header of a column that sorts shows while the rows are not in its order: nothing until a pointer or the focus is on it unless given.
Sıralayan bir kolonun başlığının, satırlar onun sırasında değilken gösterdiği: verilmezse, bir imleç ya da odak üstüne gelene dek hiçbir şey.

> Where the arrow of a column's order stands by its name: on the side away from the column's edge unless given.
Bir kolonun sırasının okunun adının neresinde durduğu: verilmezse, kolonun kenarından uzak yanda.

> Which way the chevron that opens a row points: down unless given.
Satırı açan okun hangi yöne baktığı: verilmezse aşağı.

> How wide the mark at a row's start edge is, where the table's `rowAccent` gives the row one.
Tablonun `rowAccent`'i satıra bir işaret verdiğinde, satırın baş kenarındaki o işaretin genişliği.

> How far that mark stands from the row's top and from its foot: nought runs it the row's whole height.
O işaretin satırın üstünden ve altından ne kadar uzakta durduğu: sıfır, onu satırın bütün yüksekliği boyunca uzatır.

> How round the mark's two corners away from the edge are: nought keeps them square.
İşaretin kenardan uzak iki köşesinin ne kadar yuvarlak olduğu: sıfır onları köşeli bırakır.

> What a `PantrixDataTable` is painted with, for a table that does not take the theme's colours: a colour that is set is used, and one that is left out stays the theme's.
Temanın renklerini almayan bir `PantrixDataTable`'ın neyle boyandığı: verilen renk kullanılır, verilmeyen temanınki kalır.

> A `container` or a `headerContainer` given here that is one of the theme's role colours brings the colour the theme pairs with it, unless `content` or `headerContent` is given too. A fill no role has does not: what reads on it is the caller's to give.
Burada verilen bir `container` ya da `headerContainer` temanın rol renklerinden biriyse, `content` ya da `headerContent` de verilmedikçe, temanın onunla eşleştirdiği rengi getirir. Hiçbir rolün olmayan bir dolgu getirmez: üstünde neyin okunacağını vermek çağıranın işidir.

> The fill behind the whole table. None unless given: a table stands on what is behind it, a card's surface or a page.
Bütün tablonun arkasındaki dolgu. Verilmezse yoktur: tablo arkasındakinin, bir kartın yüzeyinin ya da bir sayfanın üstünde durur.

> What a cell is given for what it shows, where that gives no colour of its own, and what a row's own marks are drawn in: the chevron that opens it, the mark of a pointer over it. The theme's `textPrimary`, or on a fill that is not the table's, the colour that fill gives what stands on it.
Bir hücreye, gösterdiği kendi rengini vermediğinde verilen renk ve bir satırın kendi işaretlerinin çizildiği renk: onu açan ok, üstündeki imlecin izi. Temanın `textPrimary`'si; tablonun olmayan bir dolgunun üstünde ise o dolgunun üstünde durana verdiği renk.

> The fill behind the header. None unless given.
Başlığın arkasındaki dolgu. Verilmezse yoktur.

> The headers' names and the sort arrow. The theme's `textSecondary` on the theme's own grounds, the colour paired with `headerContainer` where that is a role's, and `content` elsewhere.
Başlıkların adları ve sıralama oku. Temanın kendi zeminlerinde temanın `textSecondary`'si, `headerContainer` bir rolün rengiyse onunla eşleşen renk, başka yerde `content`.

> The fill behind every other row of a striped table: a faint share of `content` unless given.
Şeritli bir tablonun her iki satırından birinin arkasındaki dolgu: verilmezse `content`'in soluk bir payı.

> The fill behind a chosen row: a faint share of the theme's `primary` on the theme's own grounds, and of `content` on a fill.
Seçili bir satırın arkasındaki dolgu: temanın kendi zeminlerinde temanın `primary`'sinin, bir dolgunun üstünde ise `content`'in soluk bir payı.

> The lines between the rows and the columns, and the edge. The theme's `divider` on the theme's own grounds. On a fill, where that line would not read, a share of `content`: the edge a subtle button has.
Satırların ve kolonların arasındaki çizgiler ve kenar. Temanın kendi zeminlerinde temanın `divider`'ı. O çizginin okunmayacağı bir dolgunun üstünde `content`'in bir payı: soluk bir düğmenin kenarı gibi.

> The name and the arrow of the column the rows are in the order of: `headerContent` unless given, as a design that marks the sorting column in its brand's colour gives it. A column with a tone keeps the colour the theme pairs with its fill.
Satırların dizildiği kolonun adı ve oku: verilmezse `headerContent`; sıralayan kolonu markasının rengiyle işaretleyen bir tasarım bunu verir. Tonu olan bir kolon, temanın onun dolgusuyla eşlediği rengi korur.

> The least height of a group's heading, where the table's `rowGroup` gives its rows one: the `rowMinHeight` unless given. A table whose rows are tall gives a lower one, so that the heading does not weigh as much as a row. The `cellVerticalPadding` stands over and under what it holds, as in a cell.
Tablonun `rowGroup`'u satırlarına bir grup verdiğinde grubun başlığının en az yüksekliği: verilmezse `rowMinHeight`. Satırları yüksek olan bir tablo daha alçağını verir ki başlık bir satır kadar ağır durmasın. Tuttuğu şeyin üstünde ve altında, bir hücredeki gibi, `cellVerticalPadding` durur.

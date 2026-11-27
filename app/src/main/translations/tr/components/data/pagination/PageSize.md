# components/data/pagination/PageSize.kt

> Chooses how many rows a page of a list shows, from a select of sizes beside the words that name it: a pagination's companion in a table's foot.
Bir liste sayfasının kaç satır göstereceğini, onu adlandıran sözlerin yanındaki bir boyut seçiminden seçer; bir tablonun altında sayfalamanın eşlikçisi.

> rows per page, items per page, page size select, per page
sayfa başına satır, sayfa başına öğe, sayfa boyutu, sayfa başına

> Chooses how many rows a page of a list shows: the words "Per page" and, beside them, a select of sizes.
Bir listenin bir sayfasında kaç satır gösterileceğini seçtirir: "Sayfa başına" sözleri ve yanında boyların select'i.

> It stands beside a `PantrixPagination` in a table's foot. What is chosen is its caller's and not the control's: it is given `pageSize` and asks for another with `onPageSizeChange`. Choosing the size that is chosen already asks for nothing. A `pageSize` that is none of `pageSizes`, as one kept from an earlier visit may be, is shown as the choice all the same, and is listed with the sizes, before the first of them that is larger.
Bir tablonun ayağında bir `PantrixPagination`'ın yanında durur. Seçilen boy kontrolün değil, çağıranındır: `pageSize` ile verilir ve başka bir boy `onPageSizeChange` ile istenir. Zaten seçili olan boyu seçmek bir şey istemez. `pageSizes`'ın hiçbiri olmayan bir `pageSize`, önceki bir ziyaretten saklanmış bir boy öyle olabilir, yine de seçili gösterilir ve boylarla birlikte, kendisinden büyük ilk boyun önünde listelenir.

> The sizes are written in the digits of the theme's language. The words stand before the select, where the row starts: at the right in a language that is read from the right. They are for the eye. A screen reader is given one control, the select, which is named by the words, and not a text and after it a control without a name.
Boylar temanın dilinin rakamlarıyla yazılır. Sözler select'in önünde, satırın başladığı yanda durur: sağdan okunan bir dilde sağda. Göz içindir. Ekran okuyucuya tek bir kontrol verilir: adı o sözler olan select; bir yazı ve ardından adsız bir kontrol değil.

> The select is as wide as the longest of its sizes needs, in its box and in the rows of its list, so that the row stands still as the choice changes and no size is cut in the list. The row is one line, as tall as the select, and as wide as its words and its select. In a place wider than itself it starts where the place does. In one too narrow for it the words give way and the select does not.
Select, kutusunda da listesinin satırlarında da, en uzun boyunun gerektirdiği kadar geniştir: seçim değiştikçe satır yerinde durur ve listede hiçbir boy kesilmez. Satır tek satırdır; select kadar yüksek, sözleri ve select'i kadar geniştir. Kendisinden geniş bir yerde, yerin başladığı kenardan başlar. Kendisine dar gelen bir yerde sözler yer verir, select vermez.

> how many rows a page shows now.
Bir sayfanın şu an kaç satır gösterdiği.

> told the size that was chosen, where it is another than `pageSize`. The select shows it once `pageSize` says so.
Seçilen boyla çağrılır, o boy `pageSize`'dan başkaysa. Select onu, `pageSize` öyle söylediğinde gösterir.

> applied to the row.
Satıra uygulanır.

> the sizes to choose from, in the order they are listed: `DefaultPageSizes` unless given. A size given twice is listed once. There is one at the least, and each is a row or more: a list that is empty or holds a number under one is refused.
Aralarından seçilecek boylar, listelendikleri sırayla: verilmezse `DefaultPageSizes`. İki kez verilen boy bir kez listelenir. En az bir boy vardır ve her biri en az bir satırdır: boş bir liste ya da birin altında bir sayı içeren liste reddedilir.

> the words before the select, and the select's name for a screen reader: the theme's "Per page" unless given.
Select'in önündeki sözler ve select'in ekran okuyucudaki adı: verilmezse temanın "Sayfa başına" sözleri.

> whether a size can be chosen: a row that cannot be used has its words in the disabled text colour and a select that is disabled, which takes no focus and says so.
Bir boyun seçilip seçilemediği: kullanılamayan satırın sözleri devre dışı yazı rengindedir ve select'i devre dışıdır; odak almaz ve bunu söyler.

> a locale-independent key for automation: the row's tag is `PageSize_<tagKey>` and its words are `PageSize_<tagKey>.Text_label`. The select in it has the key `<tagKey>_page_size`, and is tagged as a select is: `Select_<tagKey>_page_size`, its list `SelectList_<tagKey>_page_size`, and a size in the list `Select_<tagKey>_page_size.SelectOption_<size>`. A key too long for a tag is cut, and `_page_size` is kept whole. A choice is reported as `PageSize`, with the size. That the list of sizes opened is reported as `PageSize` too, with the row's tag: the row is one component, and reports under one name.
Otomasyon için dilden bağımsız bir anahtar. Satırın test etiketi `PageSize_<tagKey>`, sözlerininki `PageSize_<tagKey>.Text_label` olur. İçindeki select'in anahtarı `<tagKey>_page_size`'dır ve bir select gibi etiketlenir: `Select_<tagKey>_page_size`, listesi `SelectList_<tagKey>_page_size`, listedeki bir boy `Select_<tagKey>_page_size.SelectOption_<size>`. Bir etikete sığmayacak kadar uzun bir anahtar kesilir, `_page_size` bütün kalır. Bir seçim, boyuyla birlikte `PageSize` olarak bildirilir. Boyların listesinin açıldığı da satırın etiketiyle `PageSize` olarak bildirilir: satır tek bir bileşendir ve tek bir adla bildirir.

# components/data/pagination/PageJump.kt

> Goes to a page of a long list by its number, typed into a short field beside the words that name it: a pagination's companion in a table's foot.
Uzun bir listenin bir sayfasına numarasıyla gider: onu adlandıran sözlerin yanındaki kısa bir alana yazılır; bir tablonun altında sayfalamanın eşlikçisi.

> go to page, page number input, jump to page, page input
sayfaya git, sayfa numarası, sayfaya atla, sayfa girişi

> Goes to a page of a long list by its number: the words "Go to page" and, beside them, a short field the number is typed in.
Uzun bir listenin bir sayfasına numarasıyla götürür: "Sayfaya git" sözleri ve yanında numaranın yazıldığı kısa bir alan.

> It stands beside a `PantrixPagination` in a table's foot, for a list of more pages than a reader steps through. Enter, or the action of a keyboard on the screen, asks for the page that was typed, with `onPageChange`, and empties the field for the next number. The field keeps the focus, so that a second page is typed without another press. A number that is no page's is taken as the nearest page: nought is the first page, and a number past the last is the last. An empty field asks for nothing.
Bir tablonun ayağında bir `PantrixPagination`'ın yanında durur: sayfaları tek tek ilerlenemeyecek kadar çok olan bir liste içindir. Enter ya da ekran klavyesinin eylemi, yazılan sayfayı `onPageChange` ile ister ve alanı sonraki numara için boşaltır. Odak alanda kalır: ikinci bir sayfa, yeniden basmadan yazılır. Hiçbir sayfanın olmayan bir numara en yakın sayfa sayılır: sıfır ilk sayfadır, sonuncudan büyük bir numara son sayfa. Boş alan bir şey istemez.

> The field takes digits alone: the Western ones and the ones the theme's language writes its numbers with. A sign that is neither is dropped as it is typed, and out of a text that is pasted. It takes no more digits than the last page's number has, so a number is never longer than the field: typing stops there, and a number pasted with more digits is not put in, as a text field turns down a paste that does not fit. It brings up a keyboard of numbers whose action is "go" (`numberKeyboardOptions`).
Alan yalnızca rakam alır: Batı rakamlarını ve temanın dilinin sayılarını yazdığı rakamları. İkisi de olmayan bir işaret yazılırken de, yapıştırılan bir metnin içinden de atılır. Son sayfanın numarasındaki haneden fazlasını almaz, bu yüzden bir numara hiçbir zaman alandan uzun olmaz: yazma orada durur ve daha çok haneli yapıştırılan bir numara alana konmaz; bir metin alanı sığmayan bir yapıştırmayı böyle geri çevirir. Eylemi "git" olan bir sayı klavyesi açar (`numberKeyboardOptions`).

> The field is as wide as the last page's number needs, in the widest of the digits, and a digit more: a few digits, and not a text field's width. It is no narrower than Android's touch target, or than it is tall. The words stand before it, where the row starts: at the right in a language that is read from the right. They are for the eye. A screen reader is given one control, the field, which is named by the words. The row is one line, as tall as the field. In a place wider than itself it starts where the place does. In one too narrow for it the words give way and the field does not.
Alan, son sayfanın numarasının en geniş rakamla gerektirdiği kadar ve bir hane fazlası kadar geniştir: birkaç hane, bir metin alanının genişliği değil. Android'in dokunma hedefinden ve kendi yüksekliğinden dar olmaz. Sözler alanın önünde, satırın başladığı yanda durur: sağdan okunan bir dilde sağda. Göz içindir. Ekran okuyucuya tek bir kontrol verilir: adı o sözler olan alan. Satır tek satırdır ve alan kadar yüksektir. Kendisinden geniş bir yerde, yerin başladığı kenardan başlar. Kendisine dar gelen bir yerde sözler yer verir, alan vermez.

> how many pages there are: the last page a number is taken as, and how many digits the field holds. A count under one is taken as one, as `PantrixPagination` takes it.
Kaç sayfa olduğu: bir numaranın sayılabileceği son sayfa ve alanın tuttuğu hane sayısı. Birin altındaki sayı bir sayılır, `PantrixPagination`'da olduğu gibi.

> told the page that was asked for, by its number, counted from one.
İstenen sayfayla çağrılır: numarasıyla, birden sayılarak.

> applied to the row.
Satıra uygulanır.

> the words before the field, and the field's name for a screen reader: the theme's "Go to page" unless given.
Alanın önündeki sözler ve alanın ekran okuyucudaki adı: verilmezse temanın "Sayfaya git" sözleri.

> whether a number can be typed: a row that cannot be used has its words in the disabled text colour and a field that is disabled, which takes no focus and says so.
Bir numaranın yazılıp yazılamadığı: kullanılamayan satırın sözleri devre dışı yazı rengindedir ve alanı devre dışıdır; odak almaz ve bunu söyler.

> a locale-independent key for automation: the row's tag is `PageJump_<tagKey>` and its words are `PageJump_<tagKey>.Text_label`. The field in it has the key `<tagKey>_page_jump`, and is tagged as a text field is: `TextField_<tagKey>_page_jump`. A key too long for a tag is cut, and `_page_jump` is kept whole. A page that is asked for is reported as `PageJump`, with the page and never with what was typed. That the field took the focus is reported as `PageJump` too, with the row's tag: the row is one component, and reports under one name.
Otomasyon için dilden bağımsız bir anahtar. Satırın test etiketi `PageJump_<tagKey>`, sözlerininki `PageJump_<tagKey>.Text_label` olur. İçindeki alanın anahtarı `<tagKey>_page_jump`'tır ve bir metin alanı gibi etiketlenir: `TextField_<tagKey>_page_jump`. Bir etikete sığmayacak kadar uzun bir anahtar kesilir, `_page_jump` bütün kalır. İstenen sayfa, sayfasıyla birlikte `PageJump` olarak bildirilir; yazılan hiçbir zaman bildirilmez. Alanın odağı aldığı da satırın etiketiyle `PageJump` olarak bildirilir: satır tek bir bileşendir ve tek bir adla bildirir.

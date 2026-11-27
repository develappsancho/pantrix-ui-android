# samples/PaginationSamples.kt

> Sayfalar arasında gezinme
Moving between pages

> En yalın hâli: ekrandaki sayfa (`page`), kaç sayfa olduğu (`pageCount`) ve bir sayfa istenince ne olacağı (`onPageChange`). Hangi sayfada olunduğu ekranın durumudur; satır onu tutmaz, istenen sayfanın numarasını bildirir ve `page` onu söylediğinde gösterir.
At its plainest: the page on screen (`page`), how many pages there are (`pageCount`) and what happens when a page is asked for (`onPageChange`). Which page the app is on is the screen's state; the row does not hold it: it reports the number of the page that was asked for, and shows it once `page` says so.

> Bir numaraya ya da iki uçtaki oklara bas: istenen sayfa kartın "Son olay" satırına yazılır. Ekrandaki sayfa dolguludur ve düğme değildir: ona basınca bir şey bildirilmez. İlk sayfada önceki, son sayfada sonraki basılmaz.
Press a number, or one of the arrows at the two ends: the page that was asked for is written on the card's "Last event" line. The page on screen has a fill and is no button: a press on it reports nothing. Previous cannot be pressed on the first page, nor next on the last.

> On sayfa var: satır ilk ve son sayfayı, ekrandakini ve iki yanındakileri gösterir, aradakileri üç noktalı bir boşluğa katlar. Dik tutulan bir telefonda bu kadarı sığmaz. Satır orada, telefonun genişliğine göre, ya daha az numara gösterir ya da kısa hâlindedir: önceki, "Sayfa 1 / 10" ve sonraki.
There are ten pages: the row shows the first and the last, the one on screen and the ones on its two sides, and folds those between into a gap of three dots. On a phone held upright that much does not fit. There the row, by the phone's width, either shows fewer numbers or is in its short form: previous, "Page 1 of 10" and next.

> "$asked. sayfa istendi"
"Page $asked was asked for"

> "$ORDER_COUNT siparişten $first–$last arası"
"$first–$last of $ORDER_COUNT orders"

> "İkisi de verilmedi: yanlarda birer, uçlarda birer sayfa"
"Neither is given: one page on each side, one at each end"

> "siblingCount = 2"
"siblingCount = 2"

> "boundaryCount = 2"
"boundaryCount = 2"

> "siblingCount = 0, boundaryCount = 0"
"siblingCount = 0, boundaryCount = 0"

> "Liste yükleniyor"
"The list is loading"

> "Sayfada $size sipariş: $kept. sayfa açıldı"
"$size orders to a page: page $kept was opened"

> "Sipariş #${FIRST_ORDER + order}"
"Order #${FIRST_ORDER + order}"

> "${1 + order % 4} ürün"
"Items: ${1 + order % 4}"

> // Görünen ilk sipariş yeni boyda hangi sayfaya düşüyorsa o sayfa açılır: sipariş ekranda kalır.
// The page that is opened is the one the first order shown falls on at the new size: the order stays on screen.

> // Boş satırın çizgisi de yerini tutar, ama çizilmez.
// The line of an empty row keeps its place too, but is not drawn.

> // Boş bir yazı da bir satır yüksekliğindedir; ekran okuyucuya söylenecek bir şeyi yoktur.
// An empty text is a line tall too; it has nothing to say to a screen reader.

> Sayfa sayfa gösterilen bir liste
A list shown a page at a time

> Kırk sekiz siparişlik bir liste, sayfada beş sipariş: on sayfa eder ve sonuncusunda üç sipariş kalır. Sayfa sayısı listenin kendisinden hesaplanır. Satır yalnızca hangi sayfanın istendiğini bildirir; o sayfanın siparişlerini göstermek ekranın işidir.
A list of forty-eight orders, five to a page: that makes ten pages, with three orders left for the last. The number of pages is worked out from the list itself. The row only reports which page was asked for; showing that page's orders is the screen's work.

> Sonrakine bas, numaraların sığdığı yerde bir numaraya da basabilirsin: liste o sayfanın siparişlerine geçer ve altındaki yazı kaçıncı siparişlerin göründüğünü söyler. Son sayfaya git: orada üç sipariş vardır ve sonraki basılmaz.
Press next, or a number where the numbers fit: the list goes to that page's orders, and the text under it says which orders are shown. Go to the last page: there are three orders there, and next cannot be pressed.

> Liste her sayfada beş sipariş yüksekliğindedir: son sayfada siparişi olmayan iki satır boş durur. Liste kısalsaydı altındaki satır yukarı kayar, basan parmağın altından çıkardı.
The list is five orders tall on every page: on the last page the two rows that have no order stand empty. Had the list grown shorter, the row under it would have moved up, out from under the finger that pressed it.

> Ekrandaki sayfanın yanında ve uçlarda kaç sayfa
How many pages beside the one on screen and at the ends

> `siblingCount` ekrandaki sayfanın iki yanında, `boundaryCount` satırın iki ucunda kaç sayfanın gösterileceğini söyler; ikisi de verilmezse birdir. Yirmi sayfalık dört satır aynı sayfayı gösterir: birinde bir sayfaya basınca dördü de oraya gider.
`siblingCount` says how many pages are shown on each side of the page on screen, and `boundaryCount` how many at each end of the row; each is one unless given. Four rows of twenty pages show the same page: press a page in one of them, and all four go there.

> İlk satıra ikisi de verilmedi. İkincisi ekrandaki sayfanın iki yanında ikişer, üçüncüsü iki uçta ikişer sayfa gösterir. Sonuncusunda ikisi de sıfırdır: ortada yalnızca ekrandaki sayfa kalır ve ötekilere oklarla gidilir.
The first row is given neither. The second shows two pages on each side of the page on screen, and the third two pages at each end. In the last one both are zero: only the page on screen is left in the middle, and the others are reached by the arrows.

> Bir satırda, hangi sayfa ekranda olursa olsun, aynı sayıda öğe vardır. İlk satırda 1'e bas: bir uca gelince boşluklardan biri kalkar ve yerini o uçtaki sayfalar alır; son satırda ilk sayfanın yanında ikincisi de durur.
A row has as many items whichever page is on screen. Press 1 in the first row: at an end one of the gaps goes, and the pages at that end take its place; in the last row the second page stands beside the first.

> Satırlar yana kayan bir çerçevededir: orada genişliğin sonu yoktur ve satırlar dar bir ekranda da numaralarıyla durur.
The rows are in a frame that scrolls sideways: there the width has no end, and the rows keep their numbers on a narrow screen too.

> İlk ve son sayfaya giden düğmelerle
With buttons that go to the first and the last page

> `firstAndLast = true` öncekinin ve sonrakinin dışına birer düğme daha koyar: biri ilk sayfaya, öteki son sayfaya gider. Sayfası çok olan bir listede, bir arşivde, bir ucundan ötekine tek basışla gitmek içindir.
`firstAndLast = true` puts one more button outside previous and outside next: one goes to the first page, the other to the last. It is for going from one end to the other in one press, in a list of many pages such as an archive.

> Son sayfa düğmesine bas: satır kırkıncı sayfaya gider; orada sonraki de son sayfa düğmesi de basılmaz. İlk sayfa düğmesi birinci sayfaya götürür ve orada baştaki iki düğme basılmaz. İstenen sayfa kartın "Son olay" satırına yazılır.
Press the last page button: the row goes to the fortieth page; there neither next nor the last page button can be pressed. The first page button goes to the first page, and there the two buttons at the start cannot be pressed. The page that was asked for is written on the card's "Last event" line.

> Dört düğme numaralara kalan yeri azaltır: bu satır, aynı genişlikte, iki düğmeli olandan önce katlanır. Dik tutulan bir telefonda kısa hâlindedir: iki düğme, "Sayfa 12 / 40" ve iki düğme. Dört düğmenin yanında sözlere yer kalmayan en dar telefonlarda sözlerin sonu kesilir, düğmeler kesilmez.
Four buttons leave less room for the numbers: at the same width this row folds before one with two buttons does. On a phone held upright it is in its short form: two buttons, "Page 12 of 40" and two buttons. On the narrowest phones, where four buttons leave no room for the words, the end of the words is cut and the buttons are not.

> Numaralara dar gelen yerde
Where it is too narrow for the numbers

> Aynı satır üç genişlikte: ilki örneğin genişliğinde, ikincisi 440dp'lik, üçüncüsü 320dp'lik bir çerçevede. Satır yerine adım adım uyar. İkinci çerçeve on sayfanın yedi öğesine dar gelir: satır orada ekrandaki sayfanın yanlarındaki sayfalardan vazgeçer ve beş öğeyle durur. Üçüncü çerçeveye o da sığmaz: satır önceki, "Sayfa 3 / 10" ve sonraki olarak dizilir. Bunun için hiçbir şey verilmedi: satır pencereye değil, kendisine kalan genişliğe bakar.
The same row at three widths: the first as wide as the example, the second in a frame of 440dp, the third in one of 320dp. The row fits its place step by step. The second frame is too narrow for the seven items of ten pages: there the row gives up the pages beside the page on screen, and stands with five items. In the third frame that does not fit either: the row is laid out as previous, "Page 3 of 10" and next. Nothing was given for this: the row looks at the width left to it, not at the window.

> Üçü aynı sayfayı gösterir: çerçevelerden birindeki sonrakine bas, üçü de o sayfaya gider. Bir satır her sayfada aynı katlanır: sayfa değiştikçe hiçbirinin düzeni değişmez.
The three show the same page: press next in one of the frames, and all three go to that page. A row folds the same way on every page: none of them changes its layout as the page moves.

> Çerçevelerin genişliği öğelerin yerine göre seçildi: her öğe 40dp'dir ve çevresinde 48dp'lik dokunma hedefi kadar yer ayrılır. İki çerçeve yana kayan bir yerdedir: dik tutulan bir telefonda 440dp'lik çerçeve ekrandan geniştir. Üstteki satır dik tutulan bir telefonda, telefonun genişliğine göre, daha az numara gösterir ya da kısa biçimindedir; bir tablette ya da yatay tutulan bir telefonda bütün numaralarıyla durur.
The frames' widths were chosen by the items' room: each item is 40dp, and as much room as the 48dp touch target is kept around it. The two frames are in a place that scrolls sideways: on a phone held upright the 440dp frame is wider than the screen. On a phone held upright the row at the top, by the phone's width, shows fewer numbers or is in its short form; on a tablet, or on a phone on its side, it stands with all its numbers.

> Her genişlikte kısa satır
The short row at every width

> `PaginationStyle(layout = PaginationLayout.Compact)` kısa satırı her genişlikte ister: numaraların sığacağı yerde de satır önceki, sayfanın yeri ve sonrakidir. Bir numaraya atlanmayan, sayfadan sayfaya ilerlenen yerde, bir tablonun ayağında kullanılır.
`PaginationStyle(layout = PaginationLayout.Compact)` asks for the short row at every width: where the numbers would fit, too, the row is previous, the page's place and next. It is for a place where people step from page to page and do not jump to a number, such as the foot of a table.

> Sonrakine bas: sözler "Sayfa 2 / 5" olur; TalkBack'e değişen sözler kendiliğinden söylenir. Beşinci sayfada sonraki, ilk sayfada önceki basılmaz.
Press next: the words become "Page 2 of 5"; TalkBack is told the changed words without being asked. Next cannot be pressed on the fifth page, nor previous on the first.

> Liste yüklenirken basılmayan satır
A row that cannot be pressed while the list loads

> `enabled = false` satırın tamamını kapatır: numaralar, önceki ve sonraki basılmaz ve satır temanın devre dışı renkleriyle çizilir. Bir sayfa yüklenirken ikinci bir sayfa istenmesin diye kullanılır: `enabled = !loading`.
`enabled = false` turns the whole row off: the numbers, previous and next cannot be pressed, and the row is drawn in the theme's disabled colours. It is used so that a second page is not asked for while one is loading: `enabled = !loading`.

> Anahtar açıkken liste yükleniyor sayılır: sonrakine ya da, numaraların sığdığı yerde, bir numaraya bas; kartın "Son olay" satırı değişmez. Anahtarı kapat ve yeniden bas: istenen sayfa bildirilir. Ekrandaki sayfa basılmayan satırda da bellidir: numaralı satırda dolgusuyla, kısa satırda sözleriyle.
While the switch is on, the list counts as loading: press next or, where the numbers fit, a number; the card's "Last event" line does not change. Turn the switch off and press again: the page that was asked for is reported. The page on screen is told in a row that cannot be pressed too: by its fill in a row of numbers, by its words in the short row.

> Klavyeyle bir numaranın ya da bir okun üstündeyken liste yüklenmeye başlarsa odak orada kalır: üstünde durulan basılmaz, ama liste gelince klavye kaldığı yerden devam eder.
If the list starts loading while the keyboard is on a number or an arrow, the focus stays there: what it is on cannot be pressed, but once the list has come the keyboard goes on from where it was.

> Bir tablonun ayağında: sayfa boyu ve sayfaya git
In a table's foot: page size and go to page

> Bir tablonun ayağı: `PantrixPageSize` bir sayfada kaç sipariş gösterileceğini seçtirir, `PantrixPagination` sayfalar arasında gezdirir, `PantrixPageJump` numarası yazılan sayfaya götürür. Üçü bir `FlowRow`'dadır: yeri olan yerde yan yana durur, dar yerde sığmayan alt satıra iner; dik tutulan bir telefonda üçü alt alta durur. Bir `Row` sığmayanı alt satıra indirmez: sonda duranı kalan yere sıkıştırır. Üçünün yüksekliği aynı olmayabilir: `itemVerticalAlignment` onları ortalarından hizalar.
A table's foot: `PantrixPageSize` chooses how many orders a page shows, `PantrixPagination` moves between the pages, and `PantrixPageJump` goes to the page whose number is typed. The three are in a `FlowRow`: where there is room they stand side by side, and in a narrow place the one that does not fit goes down to the next line; on a phone held upright the three stand one under another. A `Row` does not take what does not fit down a line: it squeezes the last one into the room that is left. The three may not be the same height: `itemVerticalAlignment` lines them up by their middles.

> Üçü de ekranın durumunu okur ve birbirini bilmez. Sayfa boyunu değiştir: kırk sekiz sipariş üçer üçer on altı, onar onar beş sayfa eder; satırın numaraları ve alanın aldığı hane sayısı yeni sayfa sayısına uyar. Boy değişirken görünen ilk sipariş ekranda kalır: açılan sayfa, o siparişin yeni boyda düştüğü sayfadır. Dördüncü sayfada, 16–20 arası görünürken 10'u seç: ikinci sayfa, 11–20 arası gelir. Kırk sekiz sipariş için boylar küçük: hazır boyların (`DefaultPageSizes`) ilkinden, 10'dan önce 3 ve 5.
All three read the screen's state, and none knows of the others. Change the page size: forty-eight orders make sixteen pages three at a time, and five pages ten at a time; the row's numbers and the number of digits the field takes follow the new number of pages. As the size changes the first order shown stays on screen: the page that is opened is the one that order falls on at the new size. On the fourth page, with orders 16–20 shown, choose 10: the second page comes, orders 11–20. For forty-eight orders the sizes are small: 3 and 5, before the first of the ready sizes (`DefaultPageSizes`), 10.

> Alana bir numara yaz ve ekran klavyesinin onay tuşuna bas: o sayfa açılır, alan boşalır ve odak alanda kalır. Son sayfadan büyük bir numara son sayfayı açar; alan rakamdan başkasını almaz. İstenen sayfa, neyle istenirse istensin, kartın "Son olay" satırına yazılır.
Type a number in the field and press the on-screen keyboard's done key: that page is opened, the field is emptied and the focus stays in the field. A number larger than the last page opens the last page; the field takes nothing but digits. The page that was asked for, whatever asked for it, is written on the card's "Last event" line.

> Arapçada: sağdan başlayan satır ve Arap rakamları
In Arabic: a row that starts on the right, and Arabic digits

> Arapça bir bölümde aynı satır: içteki temaya yalnızca `locale` verildi, `PantrixLocale.Arabic`. Satır sağdan başlar: önceki sağdadır, oklar döner ve numaralar sola doğru büyür. Numaralar Arap rakamlarıyla yazılır: dilin paketi rakamlarını da taşır (`PantrixStrings.digits`). Alttaki, kısa satırdır: sözleri Arapçadır ve sayıları aynı rakamlarla yazılır.
The same row in an Arabic section: the inner theme is given `locale` alone, `PantrixLocale.Arabic`. The row starts on the right: previous is on the right, the arrows turn round, and the numbers grow towards the left. The numbers are written in Arabic digits: the language's pack carries its digits too (`PantrixStrings.digits`). The one below is the short row: its words are Arabic, and its numbers are written in the same digits.

> Bir sayfaya bas: kartın "Son olay" satırı istenen sayfayı uygulamanın dilinde yazar. Rakamlar yalnızca yazılışı değiştirir: `onPageChange` her dilde aynı sayıyı bildirir. TalkBack'e söylenen adlar da Arapçadır ve aynı rakamlarla yazılır.
Press a page: the card's "Last event" line writes the page that was asked for in the app's language. The digits change the writing alone: `onPageChange` reports the same number in every language. The names said to TalkBack are Arabic too, and are written in the same digits.

> Dik tutulan bir telefonda üstteki satır da, telefonun genişliğine göre, daha az numara gösterir ya da kısadır.
On a phone held upright the row at the top, by the phone's width, also shows fewer numbers or is short.

> Kendi renkleriyle ve bir dolgunun üstünde
With its own colours, and on a fill

> `colors` numaraların ve kısa satırın sözlerinin (`content`), önceki, sonraki ve boşluk işaretlerinin (`control`), ekrandaki sayfanın dolgusunun ve numarasının (`selectedContainer`, `selectedContent`) rengini ayrı ayrı alır; verilmeyen temanınki kalır. İlk satırda oklar ve ekrandaki sayfanın dolgusu temanın hiçbir rolünde olmayan, uygulamanın kendi morundadır. Tema tanımadığı bir dolgunun üstünde neyin okunduğunu bilemez: numarasının rengi de verildi. Öteki numaralar verilmedi ve temanın yazı renginde kaldı.
`colors` takes the colour of the numbers and of the short row's words (`content`), of previous, next and the gaps' marks (`control`), and of the fill and the number of the page on screen (`selectedContainer`, `selectedContent`) one by one; one that is left out stays the theme's. In the first row the arrows and the fill of the page on screen are in the app's own purple, which is in none of the theme's roles. The theme cannot know what reads on a fill it does not have: the colour of its number is given too. The other numbers are given no colour, and stay in the theme's text colour.

> İkinci satır temanın zemini olmayan bir dolgunun üstündedir ve hiçbir renk verilmedi: dolgu, üstüne ne renkle yazıldığını söyler ve satırın tamamı o renkle yazılır. Ekrandaki sayfa, aynı rengin bir payı olan dolgusuyla ayrılır.
The second row is on a fill that is not one of the theme's grounds, and no colour is given: the fill says what is written on it, and all of the row is written in that colour. The page on screen is told by its fill, a share of the same colour.

> Ölçüler ve şekil
Sizes and shape

> `style` satırın ölçülerini verir; yalnızca verilen alanlar değişir. `itemSize` bir numaranın, öncekinin ve sonrakinin boyu, `itemShape` köşeleri, `itemGap` iki komşunun arasıdır. Okların ikonu öğeyle birlikte büyür ve küçülür: öğenin yarısından 4dp büyüktür.
`style` gives the row's sizes; only the fields that are set change. `itemSize` is the size of a number, of previous and of next, `itemShape` their corners, and `itemGap` the room between two neighbours. The arrows' icon grows and shrinks with its item: it is 4dp more than half of it.

> Ortadaki satır hiçbir şey verilmemiş hâlidir. Üstteki 24dp'lik, tam yuvarlak öğelerle ve aralarına boşluk konmadan kuruldu; alttaki 48dp'lik öğelerle, orta köşelerle ve 8dp aralıkla. Küçük öğelerin çevresinde de 48dp'lik dokunma hedefi kadar yer ayrılır: öğeler küçülür ama birbirine o hedeften fazla yaklaşmaz.
The middle row is as it is with nothing given. The one above it is built with 24dp items, fully round and with no room put between them; the one below it with 48dp items, medium corners and 8dp between them. As much room as the 48dp touch target is kept around the small items too: the items shrink, but come no closer to each other than that target.

> Öğe büyüyünce yazı kendiliğinden büyümez: alttaki satıra `textStyle` ile temanın `title` stili de verildi.
A larger item is not written larger by itself: the bottom row is also given the theme's `title` style, with `textStyle`.

> Uzun bir listenin ya da bir tablonun sayfaları arasında gezdiren satır: önceki, numaralarıyla sayfalar ve sonraki. Bir arama sonucunun, bir sipariş tablosunun ya da bir arşivin altında durur.
The row that moves between the pages of a long list or a table: previous, the pages by their numbers, and next. It stands under the results of a search, a table of orders or an archive.

> Hangi sayfanın ekranda olduğu ekranın durumudur: satıra ekrandaki sayfanın numarası (`page`, birden sayılır) ve kaç sayfa olduğu (`pageCount`) verilir; bir sayfa istenince numarası `onPageChange` ile bildirilir. Satır kendiliğinden hiçbir şeyi değiştirmez: istenen sayfayı, `page` onu söylediğinde gösterir.
Which page is on screen is the screen's state: the row is given the number of the page on screen (`page`, counted from one) and how many pages there are (`pageCount`); when a page is asked for, its number is reported through `onPageChange`. The row changes nothing by itself: it shows the page that was asked for once `page` says so.

> Numaralar satıra sığdıkça durur. Onlara dar gelen bir yerde satır önce daha az numara gösterir; numaralı hiçbir satırın sığmadığı yerde, dik tutulan bir telefonda ya da bir tablonun dar ayağında, önceki, "Sayfa 3 / 10" ve sonraki olarak dizilir; yeri olduğunda yeniden numaralarıyla.
The numbers stay as long as they fit in the row. In a place too narrow for them the row shows fewer numbers first; where no row of numbers fits, on a phone held upright or in a table's narrow foot, it is laid out as previous, "Page 3 of 10" and next; with its numbers again once it has the room.

> Bir tablonun ayağında iki yardımcısı yanında durur: `PantrixPageSize` bir sayfada kaç satır gösterileceğini seçtirir, `PantrixPageJump` numarası yazılan sayfaya götürür.
In a table's foot its two companions stand beside it: `PantrixPageSize` chooses how many rows a page shows, and `PantrixPageJump` goes to the page whose number is typed.

> **Numaralar ve boşluklar.** İlk ve son `boundaryCount` sayfa ile ekrandaki sayfanın iki yanındaki `siblingCount` sayfa gösterilir; aradakiler üç noktalı bir boşluğa katlanır. İkisi de verilmezse birdir. Bir boşluk en az iki sayfanın yerini tutar: arada tek sayfa kaldıysa o sayfanın kendisi gösterilir. Katlanacak kadar sayfa olduğunda satırda, hangi sayfa ekranda olursa olsun, aynı sayıda öğe vardır: bir uca yakınken o yanda daha çok sayfa durur.
**Numbers and gaps.** The first and the last `boundaryCount` pages are shown, and `siblingCount` pages on each side of the page on screen; those between them fold into a gap of three dots. Each is one unless given. A gap stands for two pages at the least: where a single page is left in between, that page itself is shown. Once there are enough pages to fold, the row has as many items whichever page is on screen: near an end, more pages stand on that side.

> **Dar yerde.** Numaralarına dar gelen satır adım adım katlanır: önce ekrandaki sayfanın yanında daha az sayfa gösterir, sığdığı kadarını; o da sığmazsa uçlarda daha az sayfa, bire kadar. Numaralı hiçbir satırın sığmadığı yerde önceki, "Sayfa 3 / 10" ve sonraki olarak dizilir. Yer, satırın en geniş olduğu sayfa için sorulur: satır her sayfada aynı katlanır ve sayfa değiştikçe düzeni değişmez. Nasıl dizileceğini pencere değil, satıra kalan genişlik belirler. `PaginationLayout.Compact` kısa satırı her genişlikte ister. Düğmelerinden de dar bir yerde kısa satır küçülerek çizilir: düğmeleri kesilmez.
**In a narrow place.** A row too narrow for its numbers folds step by step: first it shows fewer pages beside the page on screen, as many as fit; if that does not fit either, fewer pages at its ends, down to one. Where no row of numbers fits it is laid out as previous, "Page 3 of 10" and next. The room is asked for the page on which the row is widest: the row folds the same way on every page, and its layout does not change as the page moves. How it is laid out is decided by the width left to the row, not by the window. `PaginationLayout.Compact` asks for the short row at every width. In a place narrower even than its buttons the short row is drawn smaller: its buttons are not cut.

> **İlk ve son sayfa.** `firstAndLast = true` öncekinin ve sonrakinin dışına birer düğme daha koyar: biri ilk sayfaya, öteki son sayfaya gider. İlk sayfada baştaki iki düğme, son sayfada sondaki iki düğme basılmaz. Dört düğme numaralara kalan yeri azaltır.
**First and last page.** `firstAndLast = true` puts one more button outside previous and outside next: one goes to the first page, the other to the last. On the first page the two buttons at the start cannot be pressed, nor the two at the end on the last page. Four buttons leave less room for the numbers.

> **Ekrandaki sayfa.** Dolgusuyla ayrılır ve düğme değildir: ona basmak hiçbir şey bildirmez.
**The page on screen.** It is told by its fill and is no button: a press on it reports nothing.

> **Uçlar.** İlk sayfada önceki, son sayfada sonraki basılmaz. Sayfaların dışında kalan bir `page` en yakın sayfa sayılır. Birin altındaki bir `pageCount` bir sayılır: içinde hiçbir şey olmayan listenin tek, boş bir sayfası vardır ve satırın okları basılmaz.
**The ends.** Previous cannot be pressed on the first page, nor next on the last. A `page` outside the pages is taken as the nearest page. A `pageCount` under one is taken as one: a list with nothing in it has one page, an empty one, and the row's arrows cannot be pressed.

> **Basılmayan satır.** `enabled = false` satırın tamamını kapatır: hiçbir parçası basılmaz ve satır temanın devre dışı renkleriyle çizilir. Klavyenin odağı satırın bir parçasındayken satır kapanırsa odak orada kalır; satır yeniden açıldığında kaldığı yerden devam edilir.
**A row that cannot be pressed.** `enabled = false` turns the whole row off: no part of it can be pressed, and the row is drawn in the theme's disabled colours. If the row is turned off while a keyboard's focus is on one of its parts, the focus stays there; when the row is turned on again, the keyboard goes on from where it was.

> **Klavye.** Takılı bir klavyede numaralar ve oklar Tab'ın birer durağıdır; Enter ve boşluk basar. Ekrandaki sayfa da bir duraktır ve klavyenin üstüne koyduğu odağı korur: klavyeyle açılan sayfada odak yerinde kalır. Satır bir ucuna geldiğinde, artık basılamayan düğmenin odağını ekrandaki sayfa alır; kısa satırda öteki yandaki düğme alır.
**Keyboard.** On a keyboard plugged in, the numbers and the arrows are each a stop for Tab; Enter and Space press them. The page on screen is a stop too, and keeps the focus a keyboard put on it: on a page opened by the keyboard the focus stays where it is. When the row comes to one of its ends, the page on screen takes the focus of the button that can no longer be pressed; in the short row the button on the other side takes it.

> **Ölçüler.** `PaginationStyle.itemSize` bir numaranın, öncekinin ve sonrakinin boyudur: 40dp. Ona sığmayan uzun bir numara öğesini genişletir; önceki ve sonrakinin ikonu öğenin yarısından 4dp büyüktür. `itemShape` köşeleri verir: tam yuvarlak. `itemGap` iki komşunun arasıdır, 4dp, ve yoğunlukla ölçeklenir. Her öğenin çevresinde 48dp'lik dokunma hedefi kadar yer ayrılır; satır öğeleri kadar geniş, en az o hedef kadar yüksektir.
**Sizes.** `PaginationStyle.itemSize` is the size of a number, of previous and of next: 40dp. A number too long for it makes its item wider; the icon of previous and of next is 4dp more than half the item. `itemShape` gives the corners: fully round. `itemGap` is the room between two neighbours, 4dp, and follows the density. As much room as the 48dp touch target is kept around every item; the row is as wide as its items, and at least as tall as that target.

> **Yazı.** `textStyle` numaraların ve kısa satırın sözlerinin yazı stilidir, verilmezse temanın `label` stili. Stil öğeyi büyütünce yazı kendiliğinden büyümez: büyük öğeye büyük yazı da verilir.
**Type.** `textStyle` is the text style of the numbers and of the short row's words, the theme's `label` style unless given. A style that makes an item larger does not make its text larger: a large item is given a large type too.

> **Rakamlar.** Numaralar, kısa satırın sözlerindeki sayılar ve ekran okuyucuya söylenen adlardaki sayılar temanın dilinin rakamlarıyla yazılır (`PantrixStrings.digits`): Arapça pakette Arap rakamlarıyla. `onPageChange` her dilde aynı sayıyı bildirir.
**Digits.** The numbers, the numbers in the short row's words and the numbers in the names said to a screen reader are written in the digits of the theme's language (`PantrixStrings.digits`): in Arabic digits in the Arabic pack. `onPageChange` reports the same number in every language.

> **Renkler.** `PaginationColors` numaraları ve kısa satırın sözlerini (`content`), önceki, sonraki ve boşluk işaretlerini (`control`), ekrandaki sayfanın dolgusunu ve numarasını (`selectedContainer`, `selectedContent`) ayrı ayrı boyar. Bir dolgunun üstünde renk verilmeyen satırın tamamı dolgunun üstüne yazılan renktedir; ekrandaki sayfa, o rengin bir payı olan dolgusuyla ayrılır.
**Colours.** `PaginationColors` paints the numbers and the short row's words (`content`), previous, next and the gaps' marks (`control`), and the fill and the number of the page on screen (`selectedContainer`, `selectedContent`) one by one. On a fill, all of a row that is given no colour is in the colour that is written on the fill; the page on screen is told by its fill, a share of that colour.

> **Ekran okuyucu.** Bir numara, açtığı sayfayla adlandırılan bir düğmedir: "Sayfa 4". Ekrandaki sayfa düğme değildir ve TalkBack'e basılacak bir şey sunmaz: "Geçerli sayfa" durumuyla okunur. Boşluklar okunmaz. İlk ve son sayfaya giden düğmelerin adı "İlk sayfa" ve "Son sayfa"dır. Kısa satırın sözleri her değiştiğinde TalkBack'e söylenir. Satır "Sayfalama" adlı bir gruptur.
**Screen reader.** A number is a button named by the page it opens: "Page 4". The page on screen is no button and offers TalkBack nothing to press: it is read with the state "Current page". The gaps are not read. The buttons that go to the first and the last page are named "First page" and "Last page". The short row's words are told to TalkBack each time they change. The row is a group named "Pagination".

> **Sağdan sola.** Sağdan sola okunan dillerde satır sağdan başlar ve oklar döner.
**Right to left.** In languages read from right to left the row starts on the right, and the arrows turn round.

> **Sayfa boyu.** `PantrixPageSize` "Sayfa başına" sözleri ve yanında boyların select'idir. Seçilen boy çağıranındır: `pageSize` ile verilir, başka bir boy seçilince `onPageSizeChange` ile bildirilir; seçili boyu yeniden seçmek bir şey bildirmez. Boylar verilmezse 10, 25, 50 ve 100'dür (`DefaultPageSizes`); `pageSizes` başkalarını verir. Boylardan biri olmayan bir `pageSize` da seçili gösterilir ve listede, kendisinden büyük ilk boyun önünde durur. Select en uzun boyun gerektirdiği kadar geniştir: seçim değiştikçe satır yerinde durur.
**Page size.** `PantrixPageSize` is the words "Per page" and, beside them, a select of sizes. The size that is chosen is its caller's: it is given with `pageSize`, and when another size is chosen it is reported through `onPageSizeChange`; choosing the chosen size again reports nothing. The sizes are 10, 25, 50 and 100 unless given (`DefaultPageSizes`); `pageSizes` gives others. A `pageSize` that is none of the sizes is shown as chosen too, and stands in the list before the first size larger than itself. The select is as wide as the longest size needs: the row stands still as the choice changes.

> **Sayfaya git.** `PantrixPageJump` "Sayfaya git" sözleri ve yanında kısa bir alandır. Enter ya da ekran klavyesinin eylemi yazılan sayfayı `onPageChange` ile bildirir ve alanı boşaltır; odak alanda kalır. Sayfaların dışında kalan bir numara en yakın sayfa sayılır; boş alan bir şey bildirmez. Alan yalnızca rakam alır, Batı rakamlarını ve temanın dilinin rakamlarını, ve son sayfanın numarasındaki kadar hane tutar.
**Go to page.** `PantrixPageJump` is the words "Go to page" and, beside them, a short field. Enter, or the action of a keyboard on the screen, reports the page that was typed through `onPageChange` and empties the field; the focus stays in the field. A number outside the pages is taken as the nearest page; an empty field reports nothing. The field takes digits alone, the Western ones and those of the theme's language, and holds as many digits as the last page's number has.

> **Yardımcıların sözleri.** İkisinde de sözler kontrolün önünde, satırın başladığı yandadır ve göz içindir: ekran okuyucuya, adı o sözler olan tek bir kontrol verilir. `label` sözleri değiştirir. Dar yerde sözler kısalır, kontrol kısalmaz. `enabled = false` sözleri devre dışı yazı rengiyle yazar ve kontrolü kapatır.
**The companions' words.** In both the words stand before the control, on the side where the row starts, and are for the eye: a screen reader is given one control, named by those words. `label` changes the words. In a narrow place the words give way and the control does not. `enabled = false` writes the words in the disabled text colour and turns the control off.

> **Otomasyon.** `tagKey` verilen satır `Pagination_<tagKey>` olur ve parçaları onun içinde adlandırılır: `Pagination_orders.Page_4`, `Pagination_orders.Step_previous`, `Pagination_orders.Step_next`, `Pagination_orders.Step_first`, `Pagination_orders.Step_last`, kısa satırın sözleri `Pagination_orders.Text_position`. İstenen her sayfa, numarasıyla ve onu neyin istediğiyle (`page`, `previous`, `next`, `first`, `last`), `select` olarak bildirilir. Yardımcılar `PageSize_<tagKey>` ve `PageJump_<tagKey>` olur; içlerindeki select `Select_<tagKey>_page_size`, alan `TextField_<tagKey>_page_jump` etiketini taşır.
**Automation.** A row given a `tagKey` is `Pagination_<tagKey>`, and its parts are named inside it: `Pagination_orders.Page_4`, `Pagination_orders.Step_previous`, `Pagination_orders.Step_next`, `Pagination_orders.Step_first`, `Pagination_orders.Step_last`, and the short row's words `Pagination_orders.Text_position`. Every page that is asked for is reported as `select`, with its number and with what asked for it (`page`, `previous`, `next`, `first`, `last`). The companions are `PageSize_<tagKey>` and `PageJump_<tagKey>`; the select in one carries the tag `Select_<tagKey>_page_size`, the field in the other `TextField_<tagKey>_page_jump`.

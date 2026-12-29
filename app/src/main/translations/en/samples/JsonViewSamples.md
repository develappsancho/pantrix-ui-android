# samples/JsonViewSamples.kt

> // Yalnızca aramanın açtıkları: basılan satır kümeye girer, bunlar girmez.
// What the search alone opened: a row that is pressed goes into the set, and these do not.

> Bir yanıt
A response

> En yalın hâli: bir JSON metni, bir de otomasyon anahtarı. Görünüm metni okunacak biçimde dizer: her satırda bir değer, her düzey kendisini tutandan içeride. Adlar ve metin değerleri tırnaklarıyla, parantezler ve virgüller yerinde durur: açık bir belgenin gösterdiği belgenin kendisidir. Sayılar metinde yazıldığı gibidir, `249.90` son sıfırını korur.
Its plainest form: a JSON text and an automation key. The view sets the text out to be read: one value to a line, each level set in from the one that holds it. The names and the strings keep their quotes, and the brackets and the commas their places: what an open document shows is the document. Numbers are as the text wrote them, and `249.90` keeps its last zero.

> Her tür değer kendi rengindedir: metin değerleri, sayılar, `true`, `false` ve `null`. Nesnelerin ve dizilerin ilk satırı bir düğmedir: `"items"` satırına bas, dizi tek satıra katlanır ve içinde kaç şey olduğunu yazar. Yeniden bas, açılır.
Each kind of value is in a colour of its own: strings, numbers, and `true`, `false` and `null`. The first line of an object or an array is a button: press the `"items"` line and the array folds onto one line, which says how many things it holds. Press it again and it opens.

> "Siparişlerde ara"
"Search the orders"

> "Uzun satır kendi altında sürsün"
"A long line goes on under itself"

> "Belge panoya kopyalandı"
"Document copied to the clipboard"

> "Belge panoya kopyalanamadı"
"The document could not be copied"

> "Hepsini aç"
"Open all"

> "Hepsi açıldı, açık yol: ${open.size}"
"All opened, open paths: ${open.size}"

> "Hepsini kapat"
"Close all"

> "Hepsi kapatıldı, açık yol: ${open.size}"
"All closed, open paths: ${open.size}"

> "Satıra basıldı, açık yol: ${paths.size}"
"Line pressed, open paths: ${paths.size}"

> "Ayarlarda ara"
"Search the settings"

> "/36/status"
"/36/status"

> "/7/total"
"/7/total"

> "Seçilen yol: ${selected.ifEmpty { "kök" }}"
"Selected path: ${selected.ifEmpty { "root" }}"

> "Son sipariş"
"Last order"

> "1 düzey"
"1 level"

> "2 düzey"
"2 levels"

> "Hepsi"
"All"

> "returned"
"returned"

> "shipped"
"shipped"

> İlk açılışta ne kadarı açık
How much is open at first

> `expandedDepth` belgenin başta kaç düzeyinin açık olduğunu söyler. `1` metnin kendi değerini açar ve içindeki her şeyi katlanmış bırakır; `2` onları da açar; verilmezse her düzey açıktır.
`expandedDepth` says how many levels of the document are open at first. `1` opens the text's own value and leaves everything in it folded; `2` opens those too; without it every level is open.

> Neyin açık olduğunu görünüm kendisi tutar: bir satıra basıp katladığın ya da açtığın öyle kalır. Başka bir derinlik verilince görünüm oradan yeniden başlar: `"customer"` satırına bas, sonra başka bir derinlik seç.
The view keeps what is open by itself: what you fold or unfold by pressing a line stays so. Given another depth, the view starts again from it: press the `"customer"` line, then choose another depth.

> Yüksekliği verilen uzun bir belge
A long document in a height it is given

> Birkaç yüz satırlık bir belge, 280dp yüksekliğinde bir yerde. Yükseklik görünümün `modifier`'ına verildi: belge o yüksekliğin içinde kayar ve yalnızca ekrandaki satırlar kurulur. Binlerce satırlık bir belge de böyle gösterilir.
A document of a few hundred lines, in a room 280dp tall. The height was given to the view's `modifier`: the document scrolls inside that height, and only the lines on the screen are built. A document of thousands of lines is shown this way too.

> Yükseklik verilmeseydi görünüm, bu sayfa gibi kayan bir sayfada, 300 satırı geçen bu belgeyle pencerenin yüksekliğini alır ve onun içinde kayardı. 300 satırı geçmeyen bir belgeyle bütün satırları kadar yüksek olurdu: yüksekliği verilmeyen öteki örneklerde öyledir. Metin yalnızca değiştiğinde yeniden okunur; burada bir kez kurulur ve `remember` ile tutulur.
Given no height, in a page that scrolls as this one does, the view would take the window's height with this document of more than 300 lines, and scroll in it. With a document of no more than 300 lines it would be as tall as all its lines: it is so in the other examples that are given no height. The text is read again only when it changes; here it is built once and kept with `remember`.

> Arama
Search

> `search` aradığını adlarda ve değerlerde bulur, büyük küçük harfe bakmadan, ve üç şey yapar: bulduğunu işaretler, onu tutan değerleri açar ve görünümün kaydığı yerde bulduklarının ilkini ekrana getirir.
`search` finds what it looks for in the names and the values, in capitals or in small letters, and does three things: it marks what it finds, opens the values that hold it, and brings the first of it on the screen where the view scrolls.

> Belge kırk sekiz siparişlik bir dizidir, 240dp yüksekliğinde bir yerde, ve yalnızca ilk düzeyi açıktır: her sipariş tek satıra katlanmış durur. Alana `returned` yaz: iade edilen dört sipariş açılır, sözcük dördünde de işaretlenir ve görünüm ilkine, on ikinci siparişe kayar. Alanı boşalt: işaretler kalkar ve aramanın açtığı siparişler yeniden katlanır.
The document is an array of forty-eight orders, in a room 240dp tall, with its first level alone open: each order is folded onto one line. Type `returned` into the field: the four orders that were returned open, the word is marked in all four, and the view scrolls to the first of them, the twelfth order. Empty the field: the marks go, and the orders the search opened fold again.

> Satır numaraları ve bölünmeyen satırlar
Line numbers, and lines that do not wrap

> `lineNumbers` her satırın başına numarasını yazar: belge bütünüyle açıkken taşıdığı numarayı. `"request"` satırına bas: katlanan değer açıldığı satırın numarasını, 4'ü, korur ve ardındaki satır 9'dan sürer.
`lineNumbers` writes each line's number before it: the number the line has while the whole document is open. Press the `"request"` line: the folded value keeps the number of the line it opens with, 4, and the line after it goes on from 9.

> `"signature"` değeri karta sığmayacak kadar uzundur. Başta satır kendi altında sürer ve tek bir numara taşır. Anahtarı kapat: `softWrap = false` her değeri tek satırda tutar, görünüm genişliğini korur ve belge yana kayar.
The `"signature"` value is too long for the card. At first its line goes on under itself, and carries one number. Turn the switch off: `softWrap = false` keeps every value on one line, the view keeps its width, and the document scrolls sideways.

> Kopyalama ve seçme
Copying and selecting

> Görünümün sağ üst köşesindeki düğme belgenin tamamını kopyalar: ekranda katlanmış olanı da, açık bir görünümün yazdığı gibi, her satırda bir değer ve her düzeyde iki boşlukla. Kopyalayınca düğme iki saniye bir onay işareti gösterir.
The button in the view's top right corner copies the whole document: what is folded on the screen too, as an open view writes it, a value to a line and two spaces a level. After a copy the button shows a tick for two seconds.

> `onCopy` belgenin panoya ulaşıp ulaşmadığını bildirir: burada kartın "Son olay" satırına yazılır. Bunu kullanıcısına söyleyen bir ekran, sistemin kopyalananı kendisi gösterdiği yerde, Android 13 ve üstünde, yalnızca kopyalanamadığında söyler: orada `rememberPantrixClipboard().traits.announcedBySystem` true'dur.
`onCopy` reports whether the document got to the clipboard: here it is written on the card's "Last event" line. Where the system itself shows what was copied, on Android 13 and later, a screen that tells its user says so only when nothing was copied: `rememberPantrixClipboard().traits.announcedBySystem` is true there.

> Üstteki görünümde ekrandaki satırlar da seçilir, uzun basarak ya da fareyle sürükleyerek, ve sistemin kendi yoluyla kopyalanır. Alttaki görünüm aynı belgedir: `copyable = false` düğmeyi kaldırır, `selectable = false` seçmeyi kapatır.
In the upper view the lines on the screen can be selected too, by a long press or by a mouse drawn over them, and copied by the system's own means. The lower view is the same document: `copyable = false` takes the button away, and `selectable = false` turns selecting off.

> Ekranın kendi düğmeleriyle
From the screen's own buttons

> `expanded` alan biçimde neyin açık olduğunu ekran tutar, bir accordion'ın bölümlerinde olduğu gibi: görünüme açık nesnelerin ve dizilerin yolları verilir, bir satıra basılınca açık olması gereken yeni küme `onExpandedChange` ile bildirilir. Görünüm kendiliğinden hiçbir şeyi değiştirmez.
In the form that takes `expanded` the screen holds what is open, as it does an accordion's sections: the view is given the paths of the objects and arrays that are open, and when a line is pressed the new set that is to be open is reported with `onExpandedChange`. The view changes nothing by itself.

> Durum `jsonViewPaths(json, depth = 1)` ile kuruldu: yalnızca metnin kendi değeri açık. "Hepsini aç" belgenin bütün yollarını koyar, "Hepsini kapat" kümeyi boşaltır: açık hiçbir şey kalmaz ve belge tek satıra iner. Her değişiklik, kaç yolun açık olduğuyla birlikte, kartın "Son olay" satırına yazılır.
The state was made with `jsonViewPaths(json, depth = 1)`: the text's own value alone is open. "Open all" puts all the document's paths there, and "Close all" empties the set: nothing is left open, and the document comes down to one line. Each change is written on the card's "Last event" line, with how many paths are open.

> Bir yol bir JSON Pointer'dır: metnin kendi değeri boş metin, `notifications` üyesi `/notifications`, `shortcuts`'un ilki `/shortcuts/0`.
A path is a JSON Pointer: the text's own value is the empty string, its member `notifications` is `/notifications`, and the first of `shortcuts` is `/shortcuts/0`.

> Arama, ekranın kendi durumuyla
Search, with the screen's own state

> `expanded` alan biçimde arama yalnızca işaretler; bulduğunu açmak ekranın işidir. `jsonViewSearchPaths` içinde aranandan bir şey olan değerlerin yollarını verir ve ekran onları kendi kümesine ekler.
In the form that takes `expanded` a search only marks; opening what it finds is the screen's to do. `jsonViewSearchPaths` gives the paths of the values that hold some of what is looked for, and the screen adds them to its own set.

> Alana `ctrl` yaz: `shortcuts` dizisi ve içindeki iki nesne açılır, `Ctrl` ikisinde de işaretlenir. Arama sürerken bu satırlar katlanmaz: aramanın yolları kümeye her seferinde yeniden eklenir. Alanı boşalt: açık olan yine yalnızca ekranın kümesidir.
Type `ctrl` into the field: the `shortcuts` array and the two objects in it open, and `Ctrl` is marked in both. While the search is there these lines do not fold: the search's paths are added to the set again each time. Empty the field: what is open is the screen's set alone again.

> Seçilen satır ve ona kaydırma
The selected line, and scrolling to it

> Seçilen satır ve ona kaydırma: bir görünüm bir metnin yanında böyle yürür. Metnin imlecinin durduğu değer görünümün seçili satırıdır, görünümde seçilen satır da imlecin gideceği yer. Burada metnin yerini iki düğme tutar.
The selected line, and scrolling to it: this is how a view walks beside a text. The value the text's caret stands in is the view's selected line, and the line selected in the view is where the caret goes. Here two buttons stand in for the text.

> Belge kırk siparişlik bir dizidir, 240dp yüksekliğinde bir yerde, ve yalnızca ilk düzeyi açıktır. `/36/status`'a bas: otuz yedinci sipariş açılır, görünüm en kısa yoldan onun `status` satırına kayar ve satır seçili olarak, baştan sona dolgusuyla çizilir. `/7/total`'a bas: yukarıdaki satır görünümün üstüne gelir. Bir satıra basmak onu seçer, satırın başındaki ok katlar ve açar; seçilen yol kartın "Son olay" satırına yazılır.
The document is an array of forty orders, in a room 240dp tall, with only its first level open. Press `/36/status`: the thirty-seventh order opens, the view scrolls the shorter way to its `status` line, and the line is drawn selected, filled from side to side. Press `/7/total`: the line above comes to the view's top. A press on a line selects it, and the chevron at its start folds and unfolds it; the path selected is written on the card's "Last event" line.

> JSON olmayan bir metin
A text that is not JSON

> Son üyesinden sonra bir virgül kalmış bir metin: JSON değildir. Görünüm okuyamadığı metni saklamaz, olduğu gibi, satır satır gösterir. Üstündeki satır, temanın dilinde, okumanın nerede durduğunu söyler: satır ve sütun, ikisi de birden sayılır.
A text with a comma left after its last member: it is not JSON. The view does not keep back a text it could not read: it shows it as it is, line by line. The line over it says, in the theme's language, where the reading stopped: a line and a column, both counted from one.

> Burada okuma dördüncü satırın ilk karakterinde durur: virgülden sonra bir ad beklenirken kapanış parantezi gelir.
Here the reading stops at the first character of the fourth line: after the comma a name is expected, and the closing bracket comes.

> Bir kartın içinde, kendi renkleriyle
In a card, in colours of its own

> Görünümün kendi dolgusu ve kenarı vardır: dolgu temanın `surface`'ı, kenar temanın `divider`'ıdır. İkisi de olan bir kartın içinde `colors` ikisini de saydam verir. Verilen renk kullanılır, verilmeyen temanınki kalır: adlar temanın `textPrimary`'si, parantezler ve virgüller `textSecondary`'sidir; metin değerleri `success`, sayılar `warning`, `true`, `false` ve `null` ise `primary` rolünün rengindedir.
The view has a fill and an edge of its own: the fill is the theme's `surface`, and the edge the theme's `divider`. In a card that has both, `colors` makes the two transparent. A colour that is given is used, and one that is not stays the theme's: the names are the theme's `textPrimary`, and the brackets and the commas its `textSecondary`; strings are in the colour of the `success` role, numbers in that of `warning`, and `true`, `false` and `null` in that of `primary`.

> `style` görünümün geometrisini değiştirir; yalnızca verilen alanlar değişir. Burada satırlar kartın iç boşluğunun bittiği yerden başlasın diye `horizontalPadding` sıfır verildi, her düzey de 24dp içeride: `indent`.
`style` changes the view's geometry; only the fields that are given change. Here `horizontalPadding` is zero, so that the lines start where the card's padding ends, and each level is set in by 24dp: `indent`.

> Okunmak için dizilmiş bir JSON metni: her satırda bir değer, her düzey kendisini tutandan içeride, her tür değer kendi renginde. Nesneler ve diziler ilk satırlarının arkasına katlanır. Bir sunucunun yanıtı, bir ayar belgesi, uzun bir dışa aktarım böyle okunur.
A JSON text set out to be read: one value to a line, each level set in from the one that holds it, each kind of value in a colour of its own. Objects and arrays fold away behind their first lines. A server's response, a document of settings, a long export are read this way.

> Açık bir belgenin gösterdiği belgenin kendisidir: adlar ve metin değerleri tırnaklarıyla, parantezler ve virgüller yerinde, bir biçimlendiricinin yazdığı gibi. Bir sayı metinde yazıldığı gibi, son basamağına kadar gösterilir. Katlanmış bir nesne ya da dizi tek satırdır: parantezlerinin arasında bir üç nokta, ardından içinde kaç şey olduğu.
What an open document shows is the document: the names and the strings in their quotes, the brackets and the commas in their places, as a pretty-printer writes them. A number is shown as the text wrote it, to its last digit. An object or an array that is folded is one line: an ellipsis between its brackets and, after them, how many things it holds.

> Neyin açık olduğunu görünüm kendisi tutar: başta `expandedDepth`'in söylediği kadarı açıktır, sonra okuyucunun katladığı ve açtığı öyle kalır, altındaki metin değişse de. Belgeyi kendi düğmesiyle açan ya da neyin açık olduğunu bir yerde saklayan ekran bu durumu kendisi tutar: `expanded` alan biçimle.
The view keeps what is open by itself: at first as much as `expandedDepth` says, and from then on what its reader folds and unfolds, which stays so while the text changes under it. A screen that opens the document from a button of its own, or keeps what was open somewhere, holds that state itself: with the form that takes `expanded`.

> **Katlama.** Katlanan satır bir düğmedir ve başında bir ok durur: satır açıkken aşağıyı, katlanmışken ileriyi gösterir. Basmak, Enter ve boşluk satırı katlar ve açar; satırların seçildiği görünümde basmak ve Enter seçer.
**Folding.** A line that folds is a button with a chevron before it, which points down while the line is open and forward while it is folded. A press, Enter and the space bar fold and unfold the line; in a view whose lines are selected, a press and Enter select.

> **Kılavuz çizgileri.** Açık her nesneden ve diziden, okunun altından, içindekilerin sonuna kadar ince bir çizgi iner: girintinin dar olduğu yerde bir düzeyi ötekinden ayırır. Kalınlığı `JsonViewStyle.guideWidth`, rengi `JsonViewColors.guide`'dır; kalınlık sıfır verilirse çizilmez.
**Guides.** A thin line runs down from every open object and array, under its chevron, past everything it holds: it tells one level from the next where the indent is narrow. Its width is `JsonViewStyle.guideWidth` and its colour `JsonViewColors.guide`; a width of zero draws none.

> **Klavye.** Belge Tab için tek bir duraktır: odak en son durduğu satıra gelir ve oradan oklarla gezilir. Aşağı ve yukarı oklar bir değerin başladığı satırları sırayla gezer, Home ve End ilk ve son satıra gider. Sağ ok katlanmış satırı açar, açık satırda içindeki ilk şeye girer; sol ok açık satırı katlar, başka her satırda o satırı tutan değeri açan satıra çıkar. Kopyalama düğmesi Tab'ın bir sonraki durağıdır.
**Keyboard.** The document is one stop for Tab: the focus comes to the line it was on last, and the arrows walk from there. The down and up arrows go through the lines a value starts on, one after another, and Home and End go to the first line and the last. The right arrow unfolds a folded line and, on an open one, goes in to the first thing it holds; the left arrow folds an open line and, on any other, goes out to the line that opened what holds it. The button that copies is the next stop for Tab.

> **İlk açılış.** `expandedDepth` başta kaç düzeyin açık olduğunu söyler: `1` metnin kendi değerini açar ve içindekileri katlanmış bırakır, `2` onları da açar. Verilmezse her düzey açıktır. Başka bir derinlik vermek görünümü oradan yeniden başlatır.
**Opening.** `expandedDepth` says how many levels are open at first: `1` opens the text's own value and leaves what is in it folded, and `2` opens those too. Without it every level is open. Giving another depth starts the view again from it.

> **Ekranın durumu.** `expanded` alan biçimde açık nesnelerin ve dizilerin yolları ekranın durumudur: bir satıra basılınca açık olması gereken yeni küme `onExpandedChange` ile bildirilir, görünüm kendiliğinden bir şey değiştirmez.
**The screen's state.** In the form that takes `expanded` the paths of the objects and arrays that are open are the screen's state: when a line is pressed the new set that is to be open is reported with `onExpandedChange`, and the view changes nothing by itself.

> **Yollar.** Bir yol bir JSON Pointer'dır (RFC 6901): metnin kendi değeri boş metindir, `user` üyesi `/user`, onun `tags`'inin ilki `/user/tags/0`. `jsonViewPaths` bir belgeyi istenen derinliğe kadar açan yolları verir.
**Paths.** A path is a JSON Pointer (RFC 6901): the text's own value is the empty string, its member `user` is `/user`, and the first of that one's `tags` is `/user/tags/0`. `jsonViewPaths` gives the paths that open a document down to a depth.

> **Seçim.** `onSelect` verilen görünümde bir değerin başladığı satır seçilir, ağacın satırı gibi: satıra basmak onu seçer, katlanan satırın başındaki oka ya da biraz ötesine basmak katlar ve açar. Enter odaktaki satırı seçer, boşluk katlar; oklar seçimsiz görünümdeki gibi gezer ve katlar. `selectedPath`'in satırı baştan sona dolgusuyla, üstünde okunan tek renkle çizilir, ekran okuyucuya seçili olduğu söylenir ve odak belgeye henüz gelmemişse Tab ona gelir. Görünüm kendiliğinden bir şey seçmez: seçilen yol `onSelect` ile bildirilir. Dolgu `JsonViewColors.selectedContainer`, yazı `selectedContent`'tir.
**Selection.** In a view given `onSelect`, a line where a value starts is selected, as a tree's row is: a press on the line selects it, and a press on the chevron at the start of a line that folds, or a little past it, folds and unfolds it. Enter selects the line the focus is on and the space bar folds it; the arrows walk and fold as in a view that does not select. The line of `selectedPath` is drawn filled from side to side, in the one colour that reads there, a screen reader is told it is selected, and Tab comes to it while the focus has not yet been in the document. The view selects nothing by itself: the path selected is told through `onSelect`. The fill is `JsonViewColors.selectedContainer`, the writing `selectedContent`.

> **Bir satıra kaydırma.** `rememberJsonViewState` görünümün durumudur: `scrollToPath(path)` bir değerin satırını en kısa yoldan ekrana getirir; yukarıdaki satır görünümün üstüne, aşağıdaki altına gelir, ekrandaki yerinde kalır. Katlanmış bir değerin içindeki satırın yolunu önce açar: neyin açık olduğunu kendisi tutan görünüm kendisi açar, `expanded` alan görünüm yolu `onExpandedChange` ile ister. Başka biçimlerin ya da uygulamanın kendi kurduğu düğümlerin ağacı `PantrixLazyTreeView`'indir.
**Scrolling to a line.** `rememberJsonViewState` is the view's state: `scrollToPath(path)` brings the line of a value into view the shorter way; a line above comes to the view's top, one below to its foot, and one in view stays where it is. The way to a line inside a folded value is opened first: the view that keeps what is open opens it itself, and the view that takes `expanded` asks for the way through `onExpandedChange`. A tree of another format, or of nodes an app builds itself, is `PantrixLazyTreeView`'s.

> **Arama.** `search` aradığını adlarda ve değerlerde, büyük küçük harfe bakmadan işaretler; içinde aranandan bir şey olan katlanmış bir değer bütünüyle işaretlenir. Görünüm, kaydığı yerde, bulduklarının ilkini ekrana getirir. Neyin açık olduğunu kendisi tutan görünüm, içinde aranandan bir şey olan değerleri de açar; okuyucunun katladığı katlı kalır. `expanded` alan biçimde açmak ekranın işidir: açılacak yolları `jsonViewSearchPaths` verir. İşaretin dolgusu `JsonViewColors.match`'tir.
**Search.** `search` marks what it looks for in the names and the values, in capitals or in small letters; a folded value that holds some of it is marked whole. Where the view scrolls, it brings the first of what was found on the screen. A view that keeps what is open by itself also opens the values that hold some of it; what its reader folds stays folded. In the form that takes `expanded`, opening is the screen's to do: `jsonViewSearchPaths` gives the paths to open. The fill of a mark is `JsonViewColors.match`.

> **Satır numaraları.** `lineNumbers` her satırın başına numarasını yazar: belge bütünüyle açıkken taşıdığı numarayı. Katlanmış bir değer açıldığı satırın numarasını korur ve ardındaki satır, katlanan satırların biteceği yerden sürer. Numaralar seçilmez ve ekran okuyucuya okunmaz.
**Line numbers.** `lineNumbers` writes each line's number before it: the number the line has while the whole document is open. A folded value keeps the number of the line it opens with, and the line after it goes on from where the folded lines would have ended. The numbers are not selected, and a screen reader passes them over.

> **Genişlik.** Görünüm kendisine verilen genişliği doldurur; sığmayan satır kendi altında sürer. Bir satır, ne kadar derinde olursa olsun, görünümün genişliğinin yarısından fazla içeri girmez.
**Width.** The view fills the width it is given, and a line too long for it goes on under itself. However deep a line is, it is set in by no more than half the view's width.

> **Bölünmeyen satırlar.** `softWrap = false` her değeri tek satırda tutar: görünüm genişliğini korur ve belge yana kayar. Bölünmeyen bir satır yarı genişlikte tutulmaz, girintisinin tamamı kadar içeridedir.
**Lines that do not wrap.** `softWrap = false` keeps every value on one line: the view keeps its width, and the document scrolls sideways. A line that does not wrap is not held back at half the width: it is set in by its whole indent.

> **Yükseklik.** Yükseklik verilen görünümde belge o yüksekliğin içinde kayar ve yalnızca ekrandaki satırlar kurulur: binlerce satırlık bir belge böyle gösterilir. Yükseklik verilmeyen görünüm, kayan bir sayfada, belgenin tamamı açıkken 300 satırı geçmiyorsa gösterdiği satırlar kadar yüksektir; daha uzun bir belgede pencereden yüksek olmaz ve onun içinde kayar.
**Height.** In a view given a height the document scrolls inside it, and only the lines on the screen are built: that is how a document of thousands of lines is shown. A view given none, in a page that scrolls, is as tall as the lines it shows where the document, all open, has no more than 300; with a longer document it is no taller than the window, and scrolls in it.

> **Kaydırma çubukları.** Kaydığı yerde görünümün kendi kaydırma çubuğu vardır: yan kenarında, yana kayan belgede alt kenarında da. Çubuk belgenin ne kadarının ekranda olduğunu ve neresinde durulduğunu gösterir. Parmağın altında yalnızca belge kayarken görünür; bir fare bağlıyken kayacak bir şey oldukça durur ve fareyle sürüklenir.
**Scroll bars.** Where it scrolls, the view has a scroll bar of its own: at its side, and at its foot too where the document scrolls sideways. A bar shows how much of the document is on the screen, and where in it that is. Under a finger it shows only while the document moves; with a mouse plugged in it is there while there is something to scroll, and the mouse can drag it.

> **Kopyalama ve seçme.** Görünümün sağ üst köşesindeki düğme belgenin tamamını, açık bir görünümün yazdığı gibi kopyalar: her satırda bir değer, her düzeyde iki boşluk, ekranda ne katlanmış olursa olsun. Kopyalayınca iki saniye bir onay işareti gösterir ve bunu ekran okuyucuya da söyler; `onCopy` belgenin panoya ulaşıp ulaşmadığını bildirir. Ekrandaki satırlar da seçilir, uzun basarak ya da fareyle sürükleyerek, ve sistemin kendi yoluyla kopyalanır: böyle kopyalanan, satırların gösterdiğidir. `copyable = false` düğmeyi kaldırır, `selectable = false` seçmeyi kapatır.
**Copying and selecting.** The button in the view's top right corner copies the whole document as an open view writes it: a value to a line and two spaces a level, whatever is folded on the screen. After a copy it shows a tick for two seconds, and says so to a screen reader too; `onCopy` reports whether the document got to the clipboard. The lines on the screen can be selected too, by a long press or by a mouse drawn over them, and copied by the system's own means: what is copied so is what the lines show. `copyable = false` takes the button away, and `selectable = false` turns selecting off.

> **Yazı yönü.** Belge her dilde soldan sağa yazılır, kod gibi.
**Reading direction.** A document is written from left to right in every language, as code is.

> **JSON olmayan metin.** Olduğu gibi gösterilir; üstündeki satır okumanın nerede durduğunu, satır ve sütunla, temanın dilinde söyler.
**A text that is not JSON.** It is shown as it is; the line over it says where the reading stopped, by line and column, in the theme's language.

> **Renk.** Temanın kendi zeminlerinde her tür değerin, temanın rollerinden, kendi rengi vardır: bir sayı, rakamlardan oluşan bir metin değerinden tırnaklarına bakılmadan ayırt edilir. Temanın bir rol renginin üstünde belgenin tamamı orada okunan tek renkle yazılır. `JsonViewColors` ile verilen renk kullanılır, verilmeyen temanınki kalır.
**Colour.** On the theme's own grounds each kind of value has a colour of its own, from the theme's roles: a number is told from a string that holds digits before its quotes are read. On one of the theme's role colours the whole document is written in the one colour that reads there. A colour given with `JsonViewColors` is used, and one that is not stays the theme's.

> **Satırlar.** Bir satırın yazısının üstünde ve altında 4dp vardır ve satır temanın kod yazısıyla 28dp olur: bir parmağın basacağı kadar. Bir düzey 12dp içeridedir. Köşeler kartınkilerdir.
**Lines.** A line has 4dp over and under its words, which makes it 28dp tall in the theme's code type: enough for a finger to press. A level is set in by 12dp. The corners are the card's.

> **Ekran okuyucu.** Katlanan satırda basışın ne yapacağı sunulur ve satırın açık olup olmadığı söylenir. Satır adını, katlanmışsa içinde kaç şey olduğunu ve kaçıncı düzeyde olduğunu söyler, son ikisini temanın sözleriyle: "items, Öğe sayısı: 2, Düzey 2". Metnin kendi değerinin adı yoktur: açıkken yalnızca "Düzey 1" der. Öteki satırlar yazıldıkları gibi okunur; açık bir değeri kapatan satır okunmaz.
**Screen reader.** On a line that folds a screen reader is offered what a press does and is told whether the line is open. The line says its name, how many things it holds if it is folded, and how deep it is, the last two in the theme's words: "items, Items: 2, Level 2". The text's own value has no name: open, it says "Level 1" alone. The other lines are read as they are written; the line that closes an open value is passed over.

> **Otomasyon.** `tagKey` ile görünüm `JsonView_<tagKey>`, bir satırı `JsonView_<tagKey>.Row_<path>` olur: yol yazıldığı gibidir (`Row_/user/tags/0`), metnin kendi değeri `Row_root`'tur. Açık bir değeri kapatan satır `JsonView_<tagKey>.End_<path>`, JSON olmayan metnin üstündeki satır `JsonView_<tagKey>.Note_fault`, kopyalama düğmesi `JsonView_<tagKey>.Button_copy` olur. Bir basış, satırın düzeyiyle, `expand` ya da `collapse` olarak; bir seçim, satırın düzeyiyle, `select` olarak; bir kopyalama, panoya ulaşıp ulaşmadığıyla, `copy` olarak bildirilir. Belgeden hiçbir şey bildirilmez.
**Automation.** With `tagKey` the view is `JsonView_<tagKey>` and a line in it `JsonView_<tagKey>.Row_<path>`: the path is as it is written (`Row_/user/tags/0`), and the text's own value is `Row_root`. The line that closes an open value is `JsonView_<tagKey>.End_<path>`, the line over a text that is not JSON `JsonView_<tagKey>.Note_fault`, and the button that copies `JsonView_<tagKey>.Button_copy`. A press is reported as `expand` or `collapse`, with the line's level; a selection as `select`, with the line's level; a copy as `copy`, with whether it got to the clipboard. Nothing of the document is reported.

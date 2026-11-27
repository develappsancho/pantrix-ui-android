# components/data/jsonview/JsonView.kt

> A JSON text set out to be read: a value to a line, coloured by its kind, with objects and arrays that fold, a search, line numbers and a button that copies.
Okunmak için dizilmiş bir JSON metni: satır başına bir değer, türüne göre renkli; katlanan nesneler ve diziler, bir arama, satır numaraları ve kopyalayan bir düğmeyle.

> json tree, pretty print, api response, object viewer, inspector, collapsible json
json ağacı, json görüntüleyici, düzgün yazdır, api yanıtı, nesne görüntüleyici, katlanır json

> A JSON text set out to be read: one value to a line, each level set in from the one that holds it, each kind of value in a colour of its own, and every object and array folding away behind its first line.
Okunmak için dizilmiş bir JSON metni: her satırda bir değer, her düzey kendisini tutandan içeride, her tür değer kendi renginde. Her nesne ve her dizi ilk satırının arkasına katlanır.

> What an open document shows is the document: the names and the strings in their quotes, the brackets and the commas, as a pretty-printer writes them. A number is shown as the text wrote it, to its last digit. An object or an array that is folded is one line, its brackets around an ellipsis and, after them, how many things it holds. A thin line runs down from an open one, under its chevron, past everything it holds.
Açık bir belgenin gösterdiği belgenin kendisidir: adlar ve metin değerleri tırnaklarıyla, parantezler ve virgüller yerinde, bir biçimlendiricinin yazdığı gibi. Bir sayı metinde yazıldığı gibi, son basamağına kadar gösterilir. Katlanmış bir nesne ya da dizi tek satırdır: parantezlerinin arasında bir üç nokta, ardından içinde kaç şey olduğu. Açık olandan ise, okunun altından, içindekilerin sonuna kadar ince bir çizgi iner.

> This view keeps what is open by itself: everything down to `expandedDepth` at first, and from then on what its reader folds and unfolds, which stays as the reader left it while the text changes under it and while a search comes and goes. A screen that opens the document from a button of its own, or keeps what was open somewhere, holds that state itself, with the overload that takes `expanded`.
Bu görünüm neyin açık olduğunu kendisi tutar: başta `expandedDepth`'e kadar olan her şey açıktır, sonra okuyucunun katladığı ve açtığı, okuyucunun bıraktığı gibi kalır: altındaki metin değişse de, bir arama gelip gitse de. Belgeyi kendi düğmesiyle açan ya da neyin açık olduğunu bir yerde saklayan ekran bu durumu kendisi tutar: `expanded` alan overload ile.

> The document is one stop for Tab, as a tree is: the focus comes to the line it was on last, or to the first line on the screen where that one was scrolled away, and the keys walk from there, over the lines a value starts on: the bracket that closes a value says nothing of its own, and is passed. Down and up go to the line after and the line before, Home and End to the first and the last, however far in the document that is. The right arrow unfolds a folded line and, on an open one, goes in to the first thing it holds; the left arrow folds an open line and, on any other, goes out to the line that opened what holds it. A line that folds is a button: a press, Enter and Space fold and unfold it. A screen reader is offered what a press does, is told whether the line is open, and hears its name, how many things a folded one holds and how deep it is, in the theme's words.
Belge Tab için tek bir duraktır, bir ağaç gibi: odak en son durduğu satıra, o satır ekrandan kaydırılmışsa ekrandaki ilk satıra gelir ve oradan tuşlarla gezilir; tuşlar bir değerin başladığı satırlarda durur, bir değeri kapatan parantez kendi başına bir şey söylemez ve geçilir. Aşağı ve yukarı oklar bir sonraki ve bir önceki satıra, Home ve End ilk ve son satıra gider, o satır belgenin neresinde olursa olsun. Sağ ok katlanmış satırı açar, açık satırda içindeki ilk şeye girer; sol ok açık satırı katlar, başka her satırda o satırı tutan değeri açan satıra çıkar. Katlanan satır bir düğmedir: basmak, Enter ve boşluk onu katlar ve açar. Ekran okuyucuya basışın ne yapacağı sunulur ve satırın açık olup olmadığı söylenir; satırın adı, katlanmış bir satırın içinde kaç şey olduğu ve satırın kaçıncı düzeyde olduğu temanın sözleriyle okunur.

> Given `onSelect`, a line where a value starts can be selected, as a tree's row is chosen: a press on the line selects it, and a press on the chevron before a line that folds, or a little past it, folds and unfolds. Enter selects the line the focus is on and Space folds it; the arrows walk and fold as they do without. The line of `selectedPath` is filled from side to side and written in the one colour that reads on that fill, a screen reader is told it is selected, and Tab comes to it before the focus has been in the document. That is how a view walks with a text beside it: the value the text's caret stands in is the view's selected line, the line the reader selects is where the caret goes, and `state` brings the line of a value into view, `state.scrollToPath(path)`, opening the way to it.
`onSelect` verildiğinde bir değerin başladığı satır seçilebilir, bir ağacın satırı gibi: satıra basmak onu seçer, katlanan bir satırın başındaki oka ya da biraz ötesine basmak katlar ve açar. Enter odaktaki satırı seçer, boşluk katlar; oklar seçimsiz görünümdeki gibi gezer ve katlar. `selectedPath`'in satırı baştan sona doldurulur ve o dolgunun üstünde okunan tek renkle yazılır; ekran okuyucuya seçili olduğu söylenir ve odak belgeye henüz gelmemişse Tab ona gelir. Bir görünüm yanındaki bir metinle böyle yürür: metnin imlecinin durduğu değer görünümün seçili satırıdır, okuyucunun seçtiği satır imlecin gideceği yerdir, `state` de bir değerin satırını, yolunu açarak, ekrana getirir: `state.scrollToPath(path)`.

> The view is a JSON text's. A tree of another format, or of nodes an app builds itself, is a `PantrixLazyTreeView`'s, which takes its nodes from outside.
Görünüm bir JSON metninindir. Başka bir biçimin ağacı ya da bir uygulamanın kendi kurduğu düğümlerin ağacı, düğümlerini dışarıdan alan `PantrixLazyTreeView`'indir.

> `search` marks what it looks for wherever a name or a value has it, opens the values that hold some of it, and brings the first of it on the screen where the view scrolls. `lineNumbers` counts the lines as the open document has them: a folded value keeps the number it opens with, and the line after it goes on from where the folded lines would have ended.
`search` aradığını bir adda ya da bir değerde geçtiği her yerde işaretler, içinde aranandan bir şey olan değerleri açar ve görünümün kaydığı yerde bulduklarının ilkini ekrana getirir. `lineNumbers` satırları açık belgedeki sıralarıyla numaralar: katlanmış bir değer açıldığı satırın numarasını korur ve ardındaki satır, katlanan satırların biteceği yerden sürer.

> The text can be taken away. A button in the view's corner copies the whole document as an open view writes it, and what is on the screen can be selected and copied a part at a time.
Metin alınıp götürülebilir. Görünümün köşesindeki düğme belgenin tamamını, açık bir görünümün yazdığı gibi kopyalar; ekrandaki ise seçilir ve parça parça kopyalanır.

> The view fills the width it is given, and a line too long for it goes on under itself; with `softWrap` off no line does, and the document scrolls sideways. Given a height, it scrolls inside it, and only the lines on the screen are built: that is how a document of thousands of lines is shown. With no height, in a page that scrolls, it is as tall as the lines it shows where the document, all open, has no more than three hundred; a longer document is no taller there than the window, and scrolls in it. Where it scrolls, a bar at its edge shows how far, and a mouse can drag it.
Görünüm kendisine verilen genişliği doldurur; sığmayan satır kendi altında sürer. `softWrap` kapalıyken hiçbir satır sürmez ve belge yana kayar. Yükseklik verilirse belge onun içinde kayar ve yalnızca ekrandaki satırlar kurulur: binlerce satırlık bir belge böyle gösterilir. Yükseklik verilmezse, kayan bir sayfada, belgenin tamamı açıkken üç yüz satırı geçmediği yerde görünüm gösterdiği satırlar kadar yüksektir; daha uzun bir belge orada pencereden yüksek olmaz ve onun içinde kayar. Kaydığı yerde kenarındaki bir kaydırma çubuğu ne kadar kaydığını gösterir; çubuk fareyle sürüklenir.

> A document is written from left to right in every language, as code is. A text that is not JSON is shown as it is, under a line that says where the reading stopped.
Belge her dilde soldan sağa yazılır, kod gibi. JSON olmayan bir metin olduğu gibi gösterilir; üstündeki satır okumanın nerede durduğunu söyler.

> the JSON text, as RFC 8259 writes it. It is read again only when it changes: a megabyte takes a phone some tenths of a second.
JSON metni, RFC 8259'un yazdığı gibi. Yalnızca değiştiğinde yeniden okunur: bir megabaytı bir telefon saniyenin onda birkaçında okur.

> the view's modifier. A height given here is the room the document scrolls in.
Görünümün modifier'ı. Burada verilen yükseklik, belgenin içinde kaydığı yerdir.

> how many levels are open at first: `1` shows the text's own value with everything in it folded, `2` opens those too, and every level is open by default. Giving another depth starts again from it.
Başta kaç düzeyin açık olduğu: `1` metnin kendi değerini, içindeki her şey katlanmış olarak gösterir, `2` onları da açar; varsayılan olarak her düzey açıktır. Başka bir derinlik vermek görünümü oradan yeniden başlatır.

> what is looked for in the names and the values, in capitals or in small letters. Nothing by default, which marks nothing. It is looked for as it is given, in the lines as they are written: a name and a string in their quotes, and no space taken off its ends. The whole document is looked through each time it changes: for a text of megabytes, give it when the reader stops typing.
Adlarda ve değerlerde aranan, büyük ya da küçük harfle. Varsayılan olarak boştur ve hiçbir şey işaretlenmez. Verildiği gibi, satırların yazıldığı hâlinde aranır: bir ad ve bir metin değeri tırnaklarıyla; aranan metnin başındaki ve sonundaki boşluk atılmaz. Her değiştiğinde belgenin tamamına bakılır: megabaytlarca bir metinde, okuyan yazmayı bıraktığında ver.

> whether a line too long for the view goes on under itself. False keeps every value on one line and lets the document scroll sideways.
Görünüme sığmayan satırın kendi altında sürüp sürmediği. Değeri false ise her değer tek satırda kalır ve belge yana kayar.

> whether each line carries its number in the open document, before everything else of it.
Her satırın, açık belgedeki numarasını başında, geri kalanından önce taşıyıp taşımadığı.

> whether what the lines say can be selected, by a pointer drawn over it or a finger held on it, and copied by the system's own means. What is copied so is what the lines show, a line to a line: without the room they are set in by, and with a folded value as it is folded. A view that scrolls in its own height has built the lines on its screen and no others, and "select all" there selects those. The button copies the document itself.
Satırların yazdığının seçilip seçilemediği: üstünde bir imleç sürüklenerek ya da parmak basılı tutularak seçilir ve sistemin kendi yoluyla kopyalanır. Böyle kopyalanan, satırların gösterdiğidir, satır satır: girintisi olmadan, katlanmış bir değer de katlandığı gibi. Kendi yüksekliğinde kayan bir görünüm yalnızca ekranındaki satırları kurmuştur; orada "tümünü seç" de onları seçer. Düğme ise belgenin kendisini kopyalar.

> whether the view has the button that copies the document.
Görünümde belgeyi kopyalayan düğmenin olup olmadığı.

> called after that button was pressed, with whether the document got to the clipboard: a screen that says so in its own way listens here. The button itself shows a tick for a moment and tells a screen reader, unless the system shows every copy itself (`PantrixClipboard.traits`): there nothing more is needed.
O düğmeye basıldıktan sonra, belgenin panoya ulaşıp ulaşmadığıyla çağrılır: bunu kendi yoluyla söyleyen ekran burayı dinler. Düğmenin kendisi kısa bir süre bir onay işareti gösterir ve ekran okuyucuya söyler; sistem her kopyayı kendisi gösteriyorsa (`PantrixClipboard.traits`) söylemez: orada başka bir şey gerekmez.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this view's own colours, where they are not the theme's: the ones set here, with the theme's for the rest.
Bu görünümün, temadan gelmeyen kendi renkleri: burada verilenler kullanılır, gerisi temanınki kalır.

> the path of the line that is selected, as `jsonViewPaths` writes one: the empty string for the text's own value. None by default. A path that leads to nothing, or to a value that is folded away, shows nothing selected. The line is shown selected whether or not lines can be selected: a view that follows a text's caret and is not pressed is given this alone.
Seçili satırın yolu, `jsonViewPaths`'in yazdığı gibi: metnin kendi değeri için boş metin. Varsayılanı yok. Hiçbir şeye götürmeyen ya da katlanmış bir değerin içine götüren bir yol hiçbir şeyi seçili göstermez. Satırlar seçilebilse de seçilemese de satır seçili gösterilir: bir metnin imlecini izleyen ve basılmayan bir görünüme yalnızca bu verilir.

> called with the path of the line the reader selected, by a press or by Enter. The view changes nothing by itself: the line is shown selected once `selectedPath` is its path. Null by default, which selects nothing: a press on a line that folds folds it, and a line that does not fold is not pressed.
Okuyucunun bir basışla ya da Enter ile seçtiği satırın yoluyla çağrılır. Görünüm kendiliğinden bir şey değiştirmez: satır, `selectedPath` onun yolu olunca seçili gösterilir. Varsayılanı null'dır ve hiçbir şey seçilmez: katlanan bir satıra basmak onu katlar, katlanmayan bir satıra basılmaz.

> where the lines are scrolled to, and the way to bring the line of a value into view.
Satırların nereye kaydırıldığı ve bir değerin satırını ekrana getirmenin yolu.

> the view's automation key: the view is `JsonView_<tagKey>`, a line in it `JsonView_<tagKey>.Row_<path>` with the path as it is written (`Row_/user/tags/0`, and `Row_root` for the text's own value), the line that closes an open one `JsonView_<tagKey>.End_<path>`, the line over a text that is not JSON `JsonView_<tagKey>.Note_fault`, and the button that copies `JsonView_<tagKey>.Button_copy`. Only two members of one name share a path, and so a tag. A press is reported as a `JsonView` event: `expand` and `collapse` with the line's level, `select` with the level of the line selected, and `copy` with whether it got there. Nothing of the document is reported.
Görünümün otomasyon anahtarı: görünüm `JsonView_<tagKey>`, içindeki bir satır `JsonView_<tagKey>.Row_<path>` olarak etiketlenir; yol yazıldığı gibidir (`Row_/user/tags/0`, metnin kendi değeri için `Row_root`). Açık bir değeri kapatan satır `JsonView_<tagKey>.End_<path>`, JSON olmayan bir metnin üstündeki satır `JsonView_<tagKey>.Note_fault`, kopyalama düğmesi `JsonView_<tagKey>.Button_copy` olarak etiketlenir. Yalnızca aynı adı taşıyan iki üye aynı yolu, dolayısıyla aynı test etiketini paylaşır. Bir basış `JsonView` olayı olarak bildirilir: `expand` ve `collapse` satırın düzeyiyle, `select` seçilen satırın düzeyiyle, `copy` panoya ulaşıp ulaşmadığıyla. Belgeden hiçbir şey bildirilmez.

> `PantrixJsonView` with what is open held by the caller, as an accordion's sections are: give `expanded` and act on `onExpandedChange`. That is what lets a screen open everything from a button of its own, unfold the way to a value a search found, or keep what was open across a visit to another screen.
Neyin açık olduğunu çağıranın tuttuğu `PantrixJsonView`, bir accordion'ın bölümlerinde olduğu gibi: `expanded` verilir, `onExpandedChange`'in bildirdiği uygulanır. Böylece bir ekran kendi düğmesiyle her şeyi açabilir, bir aramanın bulduğu değere giden yolu açabilir ya da başka bir ekrana gidip dönünce açık olanı koruyabilir.

> What a `search` finds is marked here too, and a folded value that holds some of it is marked whole; opening it is the caller's to do, with the paths `jsonViewSearchPaths` gives. `state`'s `scrollToPath` asks `onExpandedChange` for the way to a value that is folded away, as a press asks.
`search`'ün bulduğu burada da işaretlenir; içinde aranandan bir şey olan katlanmış bir değer bütünüyle işaretlenir. Onu açmak çağıranın işidir: `jsonViewSearchPaths`'in verdiği yollarla. `state`'in `scrollToPath`'i katlanmış bir değere giden yolu, bir basışın istediği gibi, `onExpandedChange`'den ister.

> the JSON text, as RFC 8259 writes it. It is read again only when it changes.
JSON metni, RFC 8259'un yazdığı gibi. Yalnızca değiştiğinde yeniden okunur.

> the paths of the objects and arrays that are open, as `jsonViewPaths` writes them: the empty string for the text's own value, `/user` for its member `user`, `/user/tags/0` for the first of that one's `tags`. A path that leads to nothing that folds changes nothing.
Açık nesnelerin ve dizilerin yolları, `jsonViewPaths`'in yazdığı gibi: metnin kendi değeri için boş metin, `user` üyesi için `/user`, onun `tags`'inin ilki için `/user/tags/0`. Katlanan bir şeye götürmeyen yol hiçbir şeyi değiştirmez.

> called with the paths that are to be open after a line was pressed: `expanded` with the line's path added or taken out. The view changes nothing by itself.
Bir satıra basıldığında, bundan sonra açık olması gereken yollarla çağrılır: `expanded`, o satırın yolu eklenmiş ya da çıkarılmış olarak. Görünüm kendiliğinden hiçbir şeyi değiştirmez.

> what is looked for in the names and the values, in capitals or in small letters.
Adlarda ve değerlerde aranan, büyük ya da küçük harfle.

> whether a line too long for the view goes on under itself.
Görünüme sığmayan satırın kendi altında sürüp sürmediği.

> whether each line carries its number in the open document.
Her satırın, açık belgedeki numarasını taşıyıp taşımadığı.

> whether what the lines say can be selected and copied by the system's own means.
Satırların yazdığının seçilip sistemin kendi yoluyla kopyalanıp kopyalanamadığı.

> called after that button was pressed, with whether the document got to the clipboard.
O düğmeye basıldıktan sonra, belgenin panoya ulaşıp ulaşmadığıyla çağrılır.

> the path of the line that is selected, as `jsonViewPaths` writes one, or null for none.
Seçili satırın yolu, `jsonViewPaths`'in yazdığı gibi; hiçbiri için null.

> called with the path of the line the reader selected, by a press or by Enter; null selects nothing.
Okuyucunun bir basışla ya da Enter ile seçtiği satırın yoluyla çağrılır; null hiçbir şey seçmez.

> the view's automation key, as the other overload has it.
Görünümün otomasyon anahtarı, öteki overload'daki gibi.

> The paths of the objects and arrays of `json` that a `PantrixJsonView` can fold, down to `depth` levels: what its `expanded` is given to open a document so far.
`json`'daki, bir `PantrixJsonView`'in katlayabildiği nesnelerin ve dizilerin yolları, `depth` düzeye kadar: bir belgeyi o kadar açmak için `expanded`'a verilen küme.

> A path is a JSON Pointer (RFC 6901): the names and the places that lead to a value from the text's own, each after a slash. The text's own value is the empty string, its member `user` is `/user`, and the first of that one's `tags` is `/user/tags/0`. A slash in a name is written `~1` and a tilde `~0`. An object or an array that holds nothing has nothing to fold, and its path is not among them.
Bir yol bir JSON Pointer'dır (RFC 6901): metnin kendi değerinden bir değere götüren adlar ve sıralar, her biri bir eğik çizgiden sonra. Metnin kendi değeri boş metindir, `user` üyesi `/user`, onun `tags`'inin ilki `/user/tags/0`. Bir addaki eğik çizgi `~1`, tilde `~0` olarak yazılır. İçinde hiçbir şey olmayan bir nesnenin ya da dizinin katlanacak bir şeyi yoktur ve yolu bunların arasında değildir.

> The text is read each time this is called: keep what it gives while the text is the same, as the `remember` above does.
Metin, bu her çağrıldığında yeniden okunur: metin aynı kaldıkça verdiğini sakla, yukarıdaki `remember`'ın yaptığı gibi.

> the text. One that is not JSON has no paths.
Metin. JSON olmayan bir metnin yolu yoktur.

> how many levels are counted: `1` is the text's own value alone, `2` that one and what it holds, and every level by default. Zero and less count none.
Kaç düzeyin sayıldığı: `1` yalnızca metnin kendi değeri, `2` o değer ve içindekiler; varsayılan olarak her düzey. Sıfır ve daha azı hiçbirini saymaz.

> the paths, in the order the text writes them.
Yollar, metinde yazıldıkları sırayla.

> The paths of the objects and arrays of `json` that hold something `search` looks for, in a name or in a value, however deep inside them: what a `PantrixJsonView`'s `expanded` is given, or has added to it, to show everything that was found.
`json`'daki nesnelerden ve dizilerden, içinde `search`'ün aradığından bir şey olanların yolları: aranan bir adda ya da bir değerde, ne kadar derinde olursa olsun. Bulunan her şeyi göstermek için bir `PantrixJsonView`'in `expanded`'ına verilen ya da eklenen küme.

> The text is read each time this is called: keep what it gives while the text and the search are the same.
Metin, bu her çağrıldığında yeniden okunur: metin ve aranan aynı kaldıkça verdiğini sakla.

> what is looked for, in capitals or in small letters. A search of nothing finds nothing.
Aranan, büyük ya da küçük harfle. Boş bir arama hiçbir şey bulmaz.

> the language whose small letters the search compares, the theme's `locale.language` as the view does: in Turkish and Azerbaijani a dotless ı is I's small letter, so "i" finds "İstanbul" and not "Irmak".
Aramanın küçük harflerini karşılaştırdığı dil, görünümün yaptığı gibi temanın `locale.language`'ı: Türkçede ve Azericede noktasız ı, I'nın küçük harfidir; bu yüzden "i" "İstanbul"u bulur, "Irmak"ı bulmaz.

> the paths of the values that are to be open, as `jsonViewPaths` writes a path. A value is among them for what is inside it, not for its own name: the line that carries its name is in what holds it.
Açık olması gereken değerlerin yolları, `jsonViewPaths`'in bir yolu yazdığı gibi. Bir değer bunların arasına içindekiler için girer, kendi adı için değil: adını taşıyan satır onu tutanın içindedir.

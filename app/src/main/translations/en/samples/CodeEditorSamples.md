# samples/CodeEditorSamples.kt

> Bir JSON belgesi
A JSON document

> Yorumlu bir JSON belgesi, uygulamanın kendi okuyucusuyla renklendirilmiş. Sözdizimi JSON'un parantezlerini, tek tırnağını ve satır yorumunu söyler: `{` yazınca `}` hemen gelir, Enter ikisinin arasına girintili bir satır açar, Ctrl+/ satırı yoruma alır.
A JSON document with comments, coloured by the app's own reader. The syntax names JSON's brackets, its one quote and its comments: type `{` and `}` follows at once, Enter opens an indented line between the two, and Ctrl+/ comments the line out.

> Dördüncü satır bir uyarıyla işaretli, uygulamanın adı ise bir hatayla: imleci üstlerine getir ya da fareyle üstlerine gel, mesajları altlarında görünür.
The fourth line is marked with a warning, and the app's name with an error: put the caret on them, or the mouse over them, and their messages show under them.

> Hatanın mesajının altında iki eylem var (`CodeMark.actions`, `CodeMarkAction`): "Adı kısalt" adı düzeltir ve hata kalkar, "Kuralı göster" kuralı söyler. Fare notun üstündeyken not yerinde kalır; bir klavyeyle, imleç hatanın içindeyken Ctrl+. odağı ilk eyleme götürür, Escape metne geri getirir.
There are two actions under the error's message (`CodeMark.actions`, `CodeMarkAction`): "Shorten the name" fixes the name and the error goes, "Show the rule" says the rule. While the mouse is over the note it stays where it is; with a keyboard, with the caret in the error, Ctrl+. takes the focus to the first action, and Escape brings it back to the text.

> "\"Formatico\""
"\"Formatico\""

> "Bu sürüm artık desteklenmiyor."
"This version is no longer supported."

> "Ad en çok 8 harf olabilir."
"A name has at most 8 letters."

> "şema"
"schema"

> "Adı kısalt"
"Shorten the name"

> "\"Formati\""
"\"Formati\""

> "Kuralı göster"
"Show the rule"

> "Şema: name en çok 8 harf"
"Schema: name has 8 letters at most"

> "TODO"
"TODO"

> "Bul"
"Find"

> "Değiştir"
"Replace"

> "DONE"
"DONE"

> "Kapat"
"Close"

> "Sonraki"
"Next"

> "Bitir"
"Finish"

> "Hepsini bitir"
"Finish all"

> "Kalan TODO: ${state.findAll(todo).size}"
"TODOs left: ${state.findAll(todo).size}"

> "$.store.book[*].author"
"$.store.book[*].author"

> "JSONPath sorgusu"
"JSONPath query"

> "Çalışan sorgu: $ran"
"Query run: $ran"

> "Geri al"
"Undo"

> "Yinele"
"Redo"

> "Ayıklama ekle"
"Add debugging"

> "null"
"null"

> ",\n  \"debug\": true"
",\n  \"debug\": true"

> "  // Debugging is on.\n"
"  // Debugging is on.\n"

> "Başa yorum"
"Comment at the top"

> "// Formatico's settings.\n"
"// Formatico's settings.\n"

> "Sıfırla"
"Reset"

> "Satır ${line + 1} / ${state.lineCount}, sütun ${caret - state.lineStart(line) + 1}: "
"Line ${line + 1} of ${state.lineCount}, column ${caret - state.lineStart(line) + 1}: "

> "Önceki fark"
"Previous change"

> "Sonraki fark"
"Next change"

> "Fark ${shown + 1} / ${ORDER_CHANGES.size}: ${ORDER_CHANGES[shown].what}"
"Change ${shown + 1} of ${ORDER_CHANGES.size}: ${ORDER_CHANGES[shown].what}"

> "Uzun satırları kaydır"
"Wrap long lines"

> "durum değişti"
"the status changed"

> "\"delivered\""
"\"delivered\""

> "teslim tarihi eklendi"
"the delivery date was added"

> "takip numarası eklendi"
"the tracking number was added"

> "kupon çıkarıldı"
"the coupon was taken out"

> "kupanın fiyatı değişti"
"the mug's price changed"

> "bir ürün eklendi"
"an item was added"

> "ara toplam değişti"
"the subtotal changed"

> "toplam değişti"
"the total changed"

> "[\n"
"[\n"

> "  {\"id\": "
"  {\"id\": "

> ", \"name\": \"item number "
", \"name\": \"item number "

> "\", \"active\": "
"\", \"active\": "

> ", \"score\": "
", \"score\": "

> "},\n"
"},\n"

> "}\n"
"}\n"

> // İki yer, tek bir geri alınacak adımda: önce sondaki, öndekinin yeri kaymasın diye.
// Two places, in one step to undo: the later one first, so that the earlier one's place does not move.

> // Gösterilen fark kendi bandında kalır, çubuğu birincil renkte; ötekilerin çubuğu yoktur.
// The change shown stays on its own band, with its bar in the brand's colour; the others have no bar.

> // Gösterilen farkın değeri çerçeveli, ötekiler yalnızca dolgulu.
// The shown difference's value is framed, the others only filled.

> Uygulamanın düğmeleriyle bul ve değiştir
Find and replace with the app's buttons

> Bul çubuğunu uygulama da açar: "Bul" yalnızca arama alanını, "Değiştir" değiştirme satırıyla, aranacak `TODO` ve yerine yazılacak `DONE` hazır. Çubuk açıkken bütün eşleşmeler metinde ve kaydırma çubuğunda işaretlidir.
The app opens the find bar too: "Find" with the search field alone, "Replace" with the replace row, `TODO` to look for and `DONE` to put in its place given. While the bar is open, every match is marked in the text and on the scroll bar.

> Aynı işleri durum çubuksuz da yapar: "Sonraki" bir sonraki eşleşmeyi seçer, "Bitir" seçili eşleşmeyi değiştirip sonrakini seçer, "Hepsini bitir" hepsini tek bir geri alınacak adımda değiştirir. Altındaki sayı `findAll`'ındır.
The state does the same without the bar: "Next" selects the next match, "Finish" replaces the selected match and selects the next, and "Finish all" replaces them all in one step to undo. The number under it is `findAll`'s.

> Kendi tuş satırıyla bir sorgu
A query with a row of keys of its own

> Tek satırlık bir sorgu kutusu: satır numarası yok, sorgu yazı durduktan 300 ms sonra çalışır. Editör odaktayken altında sorgunun kendi tuşları durur: JSONPath'in işaretleri, iki ok ve geri al.
A query box of one line: it has no line numbers, and the query runs 300 ms after the typing stops. While the editor has the focus, the query's own keys stand under it: JSONPath's signs, two arrows and undo.

> Durum uygulamanın elinde
The state in the app's hands

> Durum uygulamanın elindedir. "Geri al" ve "Yinele" editörün geçmişini kullanır ve yapılacak bir şey yokken kapalıdır. "Ayıklama ekle" iki yeri tek adımda değiştirir (`edit`), "Başa yorum" bir yere yazar (`replace`), "Sıfırla" metnin tamamını değiştirir (`setText`); üçü de geri alınır.
The state is in the app's hands. "Undo" and "Redo" use the editor's history, and are off while there is nothing to do. "Add debugging" changes two places in one step (`edit`), "Comment at the top" writes in one place (`replace`), and "Reset" changes the whole text (`setText`); all three are undone.

> Altındaki satır imlecin satırını, sütununu ve satırın kendisini söyler: durum bunları satır satır tuttuğu metinden hemen verir.
The line under it says the caret's line and column, and the line itself: the state gives them at once from the text it keeps a line at a time.

> Salt okunur bir dosya
A read-only file

> Okunan ve kopyalanan ama değiştirilmeyen bir dosya: seçilir, aranır (Ctrl+F), kopyalanır. Değiştirme satırı yoktur, tuş satırı da çıkmaz; Tab odağı taşır.
A file that is read and copied but not changed: it is selected, searched (Ctrl+F) and copied. It has no replace row, and no row of keys comes up; Tab moves the focus.

> İki sürümün farkı
The changes between two versions

> Bir siparişin iki sürümünün farkı, tek metinde, okunmak için: değişen satır `Warning`, eklenen `Success`, çıkarılan `Danger` tonunda, oluğunda işaretiyle (`~`, `+`, `−`). Değişen değerin kendisi satırın içinde bir dolguyla durur (`CodeRangeStyle.Highlight`). Gösterilen farkın satırı kendi tonunda kalır, çubuğu birincil renktedir (`bar`); öteki farkların satırları yalnızca bantlarındadır (`showBar`).
The changes between two versions of an order, in one text, to be read: a changed line in the `Warning` tone, an added one in `Success`, one taken out in `Danger`, each with its sign in the gutter (`~`, `+`, `−`). The changed value itself stands on a fill inside its line (`CodeRangeStyle.Highlight`). The line of the change shown stays in its own tone, with its bar in the brand's colour (`bar`); the lines of the other changes are on their bands alone (`showBar`).

> "Sonraki fark" ve "Önceki fark" farkı gösterir: `revealLines` satırlarını ekrana getirir, imleci ve seçimi taşımadan. İmleç işaretli bir satıra gelince satır kendi bandında kalır. Gösterilen farkın değeri ayrıca bir çerçeveyle durur (`CodeRangeStyle.Current`).
"Next difference" and "Previous difference" show a difference: `revealLines` brings its lines onto the screen, without moving the caret or the selection. With the caret on a marked line, the line stays on its own band. The shown difference's value also stands in a frame (`CodeRangeStyle.Current`).

> Oluğun işaretini ekran okuyucu okumaz; her farkın satırı ona `CodeMark.description` ile söylenir: "durum değişti".
A screen reader does not read the gutter's sign; each difference's line is told to it by its `CodeMark.description`: "status changed".

> Uzun satırlar alttan devam eder
Long lines go on under themselves

> Satırları uzun bir dosya: tek satırlık bir JSON ve uzun bir açıklama. Satır kaydırma kapalıyken kod yana kayar; açıkken (`softWrap`) uzun satır editörün genişliğinde alttan devam eder, devamı kodun başladığı yerden başlar ve oluğunda numara olmaz. Yukarı ve Aşağı okları imleci görünen sıra sıra taşır.
A file of long lines: a JSON object on one line and a long description. With wrapping off, the code scrolls sideways; with it on (`softWrap`), a long line goes on under itself as wide as the editor, its rest starting where the code starts, with no number in the gutter. Up and Down move the caret a row at a time as the rows are shown.

> Kendi sözdizimi, renkleri ve stiliyle
With a syntax, colours and a style of its own

> Kendi sözdizimiyle bir INI dosyası: köşeli parantez bölümün adını, `#` yorumu açar; okuyucusu örneğin kendisindedir. Girinti dört boşluktur, yazılan parantez kapanmaz. Tuş satırı Tab'ı, oklarla geri alı tutar ve `=` ekler.
An INI file with a syntax of its own: a square bracket opens a section's name and `#` a comment, and its reader is in the example itself. The indent is four spaces, and a bracket that is typed is not closed. The row of keys keeps Tab, the arrows and undo, and adds `=`.

> Renkleri kendisinin: zemin temanın yumuşak `info` dolgusu, imlecin satırı daha belirgin. Stili köşesiz ve kalın kenarlıdır.
Its colours are its own: the ground is the theme's soft `info` fill, and the caret's line stands out more. Its style has square corners and a thick edge.

> Büyük bir belge
A large document

> Elli bin satırlık bir belge: hemen açılır, kayar ve yazılır. Yalnızca ekrandaki satırlar kurulur; klavyenin yazdığı alan imlecin çevresindeki birkaç yüz satırı tutar, gerisini editör kendisi çizer. Okuyucu satırları arka planda, önce ekrandakileri okur.
A document of fifty thousand lines: it opens, scrolls and is typed in at once. Only the lines on the screen are built; the field the keyboard writes in holds a few hundred lines round the caret, and the editor draws the rest itself. The reader reads the lines in the background, the ones on the screen first.

> Yazılan ve değiştirilen kod: her uzunlukta bir metin, satır satır, her parçası ne olduğunun renginde, satırları numaralı. Bir ayar dosyası, bir sorgu kutusu, bir betik, bir JSON belgesi böyle düzenlenir.
Code to be written and changed: a text of any length, a line at a time, each run of it in the colour of what it is, its lines numbered. A settings file, a query box, a script or a JSON document is edited this way.

> Editör gösterdiği dili bilmez. Kodu renklendiren, çağıranın verdiği okuyucudur (`highlighter`): bir satırı, önceki satırın bittiği durumdan okur ve parçalarını söyler. Bu sayfada çoğu örneği uygulamanın kendi JSON okuyucusu renklendirir.
The editor does not know the language it shows. What colours the code is the reader its caller gives (`highlighter`): it reads a line from the state the line before ended in, and says its runs. On this page the app's own reader of JSON colours most of the examples.

> **Durum.** Metin, seçim ve geçmiş `CodeEditorState`'tedir; onu `rememberCodeEditorState` kurar. Metin satır satır tutulur: megabaytlarca bir metin hemen açılır ve kısa bir metin gibi yazılır. Durum metni (`text`), satır sayısını (`lineCount`), bir satırı (`line`), bir yerin satırını (`lineOf`) ve bir satırın başını (`lineStart`) söyler; `revision` her değişiklikte artar. `revealLines` satırları imleci taşımadan ekrana getirir.
**State.** The text, the selection and the history are in a `CodeEditorState`, which `rememberCodeEditorState` builds. The text is kept a line at a time: a text of megabytes opens at once and is typed in as a short one is. The state says the text (`text`), how many lines it has (`lineCount`), a line (`line`), the line a place is on (`lineOf`) and where a line starts (`lineStart`); `revision` grows with each change. `revealLines` brings lines onto the screen without moving the caret.

> **Uygulamanın değişiklikleri.** `replace` bir yeri değiştirir, `setText` metnin tamamını, `edit` birkaç yeri tek adımda; hepsi geri alınır. `undo` ve `redo` bir sözcüklük yazıyı birden geri alır ve yineler; `canUndo` ve `canRedo` yapılacak bir şey olup olmadığını söyler.
**The app's changes.** `replace` changes one place, `setText` the whole text, and `edit` several places in one step; each is undone. `undo` and `redo` take back and make again a word of typing at a time; `canUndo` and `canRedo` say whether there is anything to do.

> **Okuyucu.** `CodeHighlighter`, bir satırı ve önceki satırın bittiği durumu alır, satırın parçalarını ve bittiği durumu (`CodeHighlight`) verir. Editör satırları ana iş parçacığından uzakta okur; bir değişiklikten sonra yalnızca değişikliğin, sonraki satırın okunduğu durumu değiştirdiği yere kadar.
**Reader.** A `CodeHighlighter` takes a line and the state the line before ended in, and gives the line's runs and the state it ends in (`CodeHighlight`). The editor reads the lines away from the main thread, and after a change only as far as the change altered the state the next line is read from.

> **Sözdizimi.** `CodeSyntax` dilin parantezlerini, tırnaklarını ve yorumlarını söyler: yazılan parantez ve tırnak hemen kapanır (`closesPairs`), editörün koyduğu kapanış yazılınca üstünden geçilir; Ctrl+/ satırları yoruma alır.
**Syntax.** `CodeSyntax` names the language's brackets, quotes and comments: a bracket or a quote that is typed is closed at once (`closesPairs`), and a closing one the editor put in is typed over; Ctrl+/ comments the lines out.

> **Girinti.** `indent` bir girinti adımıdır: iki boşluk ya da bir sekme. Tab girer, Shift+Tab çıkar, bir seçimin satırları birlikte; satır besleme satırın girintisini taşır, açılan bir parantezden sonra bir adım fazlasını.
**Indent.** `indent` is one step of indent: two spaces, or a tab. Tab indents and Shift+Tab outdents, the lines of a selection together; a line feed carries the line's indent on, and one step more after an opening bracket.

> **Satır tuşları.** Bir klavyede Alt+Yukarı ve Alt+Aşağı satırları taşır, Shift ile kopyalar; Ctrl+Shift+K siler; Ctrl+Shift+\ eşleşen paranteze gider.
**Keys for lines.** On a keyboard Alt+Up and Alt+Down move the lines, and with Shift copy them; Ctrl+Shift+K deletes them; Ctrl+Shift+\ goes to the matching bracket.

> **İşaretler.** Bir satırın işareti (`lineMarks`) satırın arkasına tonunun dolgusunu, kenarına bir çubuk çizer; çubuğun kendi tonu (`bar`) olabilir ya da hiç çubuğu olmayabilir (`showBar`), numarasının önünde bir işareti (`gutter`) olabilir. İmleç işaretli bir satıra gelince satır kendi bandında kalır. Bir parçanın işareti (`CodeRangeMark`) altına dalgalı bir çizgi, satırının başına bir nokta koyar, ya da arkasını bir dolguyla boyar (`CodeRangeStyle`); mesajı imleç oradayken ya da fare üstündeyken görünür.
**Marks.** A line's mark (`lineMarks`) draws its tone's fill behind the line and a bar at its edge; the bar can have a tone of its own (`bar`) or be left out (`showBar`), and the number can have a sign before it (`gutter`). With the caret on a marked line, the line stays on its own band. A stretch's mark (`CodeRangeMark`) puts a wavy line under it and a dot at the start of its line, or a fill behind it (`CodeRangeStyle`); its message shows while the caret is there or the mouse is over it.

> **Bul ve değiştir.** Ctrl+F bul çubuğunu açar, Ctrl+H değiştirme satırıyla; büyük-küçük harf, tam sözcük ve düzenli ifade seçilir. Bütün eşleşmeler metinde ve kaydırma çubuğunda işaretlenir. Uygulama çubuğu `find` ile açar, aynı işleri çubuksuz `findNext`, `findAll`, `replaceNext` ve `replaceAll` ile yapar.
**Find and replace.** Ctrl+F opens the find bar, and Ctrl+H opens it with its replace row; matching case, whole words and regular expressions are chosen there. Every match is marked in the text and on the scroll bar. The app opens the bar with `find`, and does the same without it with `findNext`, `findAll`, `replaceNext` and `replaceAll`.

> **Tuş satırı.** Editör odaktayken altında, klavye orayı örtüyorsa klavyenin üst kenarında bir tuş satırı durur: Tab, kod yazılan parantez ve işaretler, geri al, yinele ve oklar. Telefonun klavyesinin bir iki sayfa uzakta tuttuğu şeylerdir. Uygulama kendi satırını `keyRow` ile verir (`CodeKey`).
**Row of keys.** While the editor has the focus a row of keys stands under it, or on the keyboard's top edge where the keyboard covers that place: Tab, the brackets and signs code is written with, undo, redo and the arrows. They are what a phone's keyboard keeps a page or two away. The app gives its own row with `keyRow` (`CodeKey`).

> **Uzun satırlar.** Sığmayan satır bölünmez: kod yana kayar, satır numaraları yerinde durur. `softWrap` ile satır editörün genişliğinde alttan devam eder, numarası ilk sırasının yanında durur. On bin karakterden uzun bir satır oraya kadar gösterilir, sonunda ne kadar kaldığını söyleyen bir işaretle; satır bütün olarak tutulur.
**Long lines.** A line that does not fit is not broken: the code scrolls sideways, and the line numbers stay where they are. With `softWrap` the line goes on under itself as wide as the editor, its number by its first row. A line of more than ten thousand characters is shown that far, with a mark at its end that says how much is left; the line is kept whole.

> **Renk ve stil.** `CodeEditorColors` ile verilen renk kullanılır, verilmeyen temanınki kalır; `CodeEditorStyle` köşeleri, boşlukları ve kenarın kalınlığını değiştirir.
**Colour and style.** A colour given with `CodeEditorColors` is used, and the theme's stays for the rest; `CodeEditorStyle` changes the corners, the spacing and the edge's width.

> **Klavye.** Tab girinti ekler; Escape'ten sonra Tab odağı ileri, Shift+Tab geri taşır: klavye editörden her zaman çıkar.
**Keyboard.** Tab indents; after Escape, Tab moves the focus on and Shift+Tab back, so that the keyboard can always leave the editor.

> **Ekran okuyucu.** Editörün adı `contentDescription`'dır, verilmezse temanın sözü ("Code editor"). Bir işaretin mesajı ve bul çubuğunun sayacı değiştikçe söylenir; satır numaraları okunmaz.
**Screen reader.** The editor's name is `contentDescription`, the theme's word where it is not given ("Code editor"). A mark's message and the find bar's count are said as they change; the line numbers are not read.

> **Otomasyon.** `tagKey` ile editörün alanı `CodeEditor_<tagKey>`, pencerenin dışındaki bir satır `CodeEditor_<tagKey>.Line_<number>`, bir işaretin mesajı `CodeEditor_<tagKey>.Note_<number>`, bul alanı `CodeEditor_<tagKey>.TextField_find` olur.
**Automation.** With `tagKey` the editor's field is `CodeEditor_<tagKey>`, a line outside the window `CodeEditor_<tagKey>.Line_<number>`, a mark's message `CodeEditor_<tagKey>.Note_<number>` and the search field `CodeEditor_<tagKey>.TextField_find`.

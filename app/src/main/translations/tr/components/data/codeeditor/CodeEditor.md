# components/data/codeeditor/CodeEditor.kt

> Code to be written and changed: a text of any length kept a line at a time, coloured by the app's own highlighter, its lines numbered, with an editor's keys and an undo a word at a time.
Yazılan ve değiştirilen kod: satır satır tutulan, her uzunlukta bir metin; uygulamanın kendi okuyucusuyla renklenir, satırları numaralıdır, bir editörün tuşları vardır ve sözcük sözcük geri alınır.

> code editor, source code, syntax highlighting, text editor, json editor, monospace
kod editörü, kod düzenleyici, kaynak kod, söz dizimi renklendirme, metin editörü, json editörü, eş aralıklı

> Code to be written and changed: a text of any length, a line to a line, each run of it in the colour of what it is, its lines numbered, and the line the caret is on marked where it has no mark of the app's.
Yazılan ve değiştirilen kod: her uzunlukta bir metin, her satır kendi satırında, her parçası ne olduğunun renginde, satırları numaralı ve imlecin bulunduğu satır, uygulamanın bir işareti yoksa işaretli.

> The editor does not know the language it shows. What colours the code is the `highlighter` its caller gives, which reads a line at a time from the state the line before ended in; the editor reads the lines away from the main thread, and after an edit only as far as the edit changed what the next line is read from.
Editör gösterdiği dili bilmez. Kodu renklendiren, çağıranın verdiği `highlighter`'dır; o, her satırı önceki satırın bittiği durumdan okur. Editör satırları ana iş parçacığının dışında okur; bir değişiklikten sonra da yalnızca değişikliğin, sonraki satırın okunduğu durumu değiştirdiği yere kadar.

> The text is the `state`'s, kept a line at a time: a text of many megabytes opens at once and is typed in as a short one is. Only the lines on the screen are built, and the text field that takes the keyboard holds a window of lines round the caret, which moves with it; the lines outside it are drawn by the editor. A press on one of them puts the caret there, a press with Shift held selects as far as there, and a drag selects as far as the pointer goes.
Metin `state`'tedir ve satır satır tutulur: megabaytlarca bir metin hemen açılır ve kısa bir metin gibi yazılır. Yalnızca ekrandaki satırlar kurulur; klavyeyi alan metin alanı, imlecin çevresinde onunla birlikte kayan bir satır penceresi tutar, onun dışındaki satırları editör kendisi çizer. Bunlardan birine basmak imleci oraya koyar, Shift basılıyken basmak oraya kadar seçer, sürüklemek de işaretçinin gittiği yere kadar seçer.

> The keys are an editor's: Tab indents by one step of `indent` and Shift+Tab takes it out, the lines of a selection all at once; a line feed carries the line's indent on; undo and redo take a word of typing at a time; Ctrl+Home and Ctrl+End go to the text's two ends. Alt+Up and Alt+Down move the selection's lines, and with Shift copy them; Ctrl+Shift+K takes them out. After Escape, Tab moves the focus on and Shift+Tab back, so that the keyboard can always leave.
Tuşlar bir editörünkilerdir: Tab bir `indent` adımı girinti ekler, Shift+Tab bir adım çıkarır; bir seçim varsa seçimin bütün satırlarında birden. Satır besleme satırın girintisini yeni satıra taşır; geri alma ve yineleme yazılanı sözcük sözcük geri alır ve yineler; Ctrl+Home ve Ctrl+End metnin iki ucuna gider. Alt+Up ve Alt+Down seçimin satırlarını taşır, Shift ile birlikte kopyalar; Ctrl+Shift+K onları siler. Escape'ten sonra Tab odağı ileri, Shift+Tab geri taşır; böylece klavye editörden her zaman çıkabilir.

> What the editor knows of the language is its `syntax`: the brackets and quotes it closes as they are typed and pairs, and the comments Ctrl+/ puts in and takes out.
Editörün dil hakkında bildiği `syntax`'ıdır: yazılırken kapattığı ve eşleştirdiği parantezler ile tırnaklar, bir de Ctrl+/ ile eklenip kaldırılan yorumlar.

> Ctrl+F opens the find bar over the lines, with what is selected as its search, and Ctrl+H with its replace row; the state's `CodeEditorState.find` opens it from an app's own button. While it is open, every match is marked in the text and on the scroll bar; F3 and Ctrl+G go to the next match and with Shift to the one before, from the bar or from the code. The state finds and replaces the same way without the bar: `findNext`, `replaceNext`, `replaceAll` and `findAll`.
Ctrl+F bul çubuğunu satırların üstünde, seçili olanı arayacak biçimde açar; Ctrl+H onu değiştirme satırıyla açar. `CodeEditorState.find` onu uygulamanın kendi düğmesinden açar. Çubuk açıkken her eşleşme metinde ve kaydırma çubuğunda işaretlenir; F3 ve Ctrl+G, çubuktan da koddan da, sonraki eşleşmeye, Shift ile de bir öncekine gider. Durum aynı biçimde çubuk olmadan da bulur ve değiştirir: `findNext`, `replaceNext`, `replaceAll` ve `findAll`.

> A row of keys stands at the editor's foot while it has the focus, or on the keyboard's top edge where the keyboard covers the foot: the `keyRow`, what code is written with and a phone's keyboard keeps a page or two away. Its keys type as the keyboard does, with the editor's help, and never take the focus from the code. In a page that scrolls, the caret is shown with the row's room under it.
Editör odaktayken dibinde bir tuş satırı durur; klavye editörün dibini örtüyorsa satır klavyenin üst kenarında durur: `keyRow`, kodun yazıldığı ve bir telefon klavyesinin bir iki sayfa öteye koyduğu şeyler. Tuşları klavye gibi, editörün yardımıyla yazar ve odağı hiçbir zaman koddan almaz. Kaydırılan bir sayfada imleç, altında satırın payı bırakılarak gösterilir.

> A screen reader reads the lines round the caret as the text field's, and a line outside them, on the screen after a scroll, as one it can press, which puts the caret at its start. It says the message of a mark as the caret comes into the mark, and which match of how many the find bar has selected as it steps; the line numbers it does not read.
Ekran okuyucu imlecin çevresindeki satırları metin alanının satırları olarak okur; bunların dışında kalan, bir kaydırmadan sonra ekrana gelen bir satırı ise basılabilecek bir satır olarak okur: ona basmak imleci satırın başına koyar. İmleç bir işaretin içine girince işaretin mesajını, bul çubuğu eşleşmeden eşleşmeye geçtikçe de kaç eşleşmeden kaçıncısının seçildiğini söyler; satır numaralarını okumaz.

> A line too long for the editor is not broken: the code scrolls sideways, under line numbers that stay where they are. With `softWrap` it goes on under itself instead, a row at a time from where the code starts, with its number by its first row: Up and Down then move the caret a row at a time, and Home and End to the ends of its row. A line of more than ten thousand characters is shown that far, and kept whole.
Editöre sığmayan bir satır bölünmez: kod, yerinde duran satır numaralarının altından yana kayar. `softWrap` ile satır bunun yerine kodun başladığı yerden sıra sıra alttan devam eder, numarası ilk sırasının yanında durur: Yukarı ve Aşağı imleci o zaman bir sıra taşır, Home ve End sıranın uçlarına götürür. On bin karakterden uzun bir satır oraya kadar gösterilir ve bütün olarak tutulur.

> The editor fills the width it is given, and scrolls inside the height it is given. With no height, in a page that scrolls, it is no taller than the window.
Editör kendisine verilen genişliği doldurur ve verilen yüksekliğin içinde kayar. Yükseklik verilmezse, kayan bir sayfada, pencereden yüksek olmaz.

> Code is written from left to right in every language, and so are its lines here.
Kod her dilde soldan sağa yazılır, burada satırları da öyledir.

> An app brings lines onto the screen without moving the caret with `CodeEditorState.revealLines`: a comparison that goes from one difference to the next, marked on its lines, shows it there and leaves the selection as it was.
Bir uygulama satırları imleci taşımadan `CodeEditorState.revealLines` ile ekrana getirir: bir farktan ötekine geçen, farkları satırlarında işaretli bir karşılaştırma farkı orada gösterir ve seçimi olduğu gibi bırakır.

> the text, the selection and the history. Create it with `rememberCodeEditorState`.
Metin, seçim ve geçmiş. Onu `rememberCodeEditorState` ile oluştur.

> the editor's modifier. A height given here is the room the code scrolls in.
Editörün modifier'ı. Burada verilen yükseklik, kodun içinde kaydığı yerdir.

> what colours the code: the runs of each line and what each is. None by default, and the code is written in one colour.
Kodu renklendiren: her satırın parçaları ve her birinin ne olduğu. Verilmezse yoktur ve kod tek renkle yazılır.

> the language's brackets, quotes and comments: round, square and curly brackets and the two quotes by default, and no comments.
Dilin parantezleri, tırnakları ve yorumları: verilmezse normal, köşeli ve süslü parantezler ile iki tırnak; yorum yoktur.

> what is said about whole lines, by the line's place counted from nought: a band behind the line in the soft fill of the mark's tone, a bar down its left edge, the mark's sign before the line's number, and the line written in the one colour the theme pairs with that fill. The mark's message shows while the caret is on the line. A marked line stays on its band with the caret on it: the band of the caret's line is drawn on a line without a mark of its own, and only while the editor has the focus, when the caret is drawn.
Bütün satırlar hakkında söylenen; satırın sıfırdan sayılan yeriyle: satırın arkasında işaretin tonunun yumuşak dolgusunda bir bant, sol kenarından inen bir çubuk, satırın numarasının önünde işaretin işareti ve temanın o dolguyla eşlediği tek renkle yazılan satır. İşaretin mesajı, imleç o satırdayken görünür. İşaretli bir satır imleç üstündeyken de kendi bandında kalır: imlecin satırının bandı, kendi işareti olmayan bir satıra ve yalnızca editör odaktayken, imleç çizilirken çizilir.

> what is said about stretches of the text: a wavy line under each in the colour of its tone and a dot before its line, or a fill behind it, as its `CodeRangeMark.style` says, over the band of the caret's line, and its message while the caret is in it or a mouse is over it. The marks are drawn where they are told: an app that checks the text after each change gives the marks of the new text.
Metnin parçaları hakkında söylenen: `CodeRangeMark.style`'ın dediği gibi her birinin altında tonunun renginde dalgalı bir çizgi ve satırının önünde bir nokta, ya da arkasında bir dolgu, imlecin satırının bandının üstünde; ve imleç içindeyken ya da fare üstündeyken mesajı. İşaretler söylendikleri yere çizilir: metni her değişiklikten sonra denetleyen bir uygulama yeni metnin işaretlerini verir.

> one step of indent: two spaces by default, or as many as the code is indented by, or a tab. A tab is drawn as wide as the type draws one.
Bir girinti adımı: verilmezse iki boşluk; ya da kod kaç boşlukla girintiliyse o kadar boşluk, ya da bir sekme. Sekme, yazının onu çizdiği genişlikte çizilir.

> whether a bracket or a quote that is typed is closed at once, and a closing one the editor put in typed over.
Yazılan bir parantezin ya da tırnağın hemen kapatılıp kapatılmadığı ve editörün koyduğu kapanışın yazılınca üstünden geçilip geçilmediği.

> the keys of the row at the editor's foot while it has the focus: Tab, the brackets and signs code is written with, undo and redo, and the arrows, by default. An empty list shows no row, and neither does an editor whose text cannot be changed.
editör odaktayken dibinde duran satırın tuşları: verilmezse Tab, kodun yazıldığı parantezler ve işaretler, geri al ve yinele, bir de oklar. Boş bir liste satır göstermez; metni değiştirilemeyen bir editör de göstermez.

> whether each line carries its number before the code.
Her satırın, numarasını kodun önünde taşıyıp taşımadığı.

> whether the text can be selected and copied but not changed.
Metnin yalnızca seçilip kopyalanabilir, değiştirilemez olup olmadığı.

> whether the editor takes the focus at all. A disabled editor is written in the theme's colour for what cannot be used.
Editörün odağı hiç alıp almadığı. Devre dışı bir editör, temanın kullanılamayan şeyler için verdiği renkle yazılır.

> what the code is set in: the theme's `code` where it is not given.
Kodun yazıldığı stil: verilmezse temanın `code`'u.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevreleyen her stilin üstünde, yoğunluğun altında. Yalnızca verdiği alanlar değişir.

> this editor's own colours, where they are not the theme's: the ones set here, with the theme's for the rest.
Bu editörün, temadan gelmeyen kendi renkleri: burada verilenler kullanılır, gerisi temanınki kalır.

> what a screen reader calls the editor: "Code editor" in the theme's language where it is not given.
Ekran okuyucunun editöre verdiği ad: verilmezse temanın dilinde "Code editor".

> whether a line too long for the editor goes on under itself, a row at a time, rather than the code scrolling sideways: for a narrow screen, or a text of long lines that is read more than its columns are. A line broken where the room ends loses what its indent says, and its rows start where the code does. Off by default.
Editöre sığmayan bir satırın, kod yana kaymak yerine, sıra sıra alttan devam edip etmediği: dar bir ekran için, ya da sütunlarından çok okunan uzun satırlı bir metin için. Yerin bittiği yerde bölünen bir satır girintisinin söylediğini yitirir; sıraları kodun başladığı yerden başlar. Varsayılan olarak kapalı.

> the editor's automation key: its text field, which takes the keyboard, is `CodeEditor_<tagKey>`, and a line outside the window `CodeEditor_<tagKey>.Line_<number>`. The row's own keys are `CodeEditor_<tagKey>.IconButton_<name>`: `tab`, `undo`, `redo`, `left`, `up`, `down` and `right`; a key of text is `CodeEditor_<tagKey>.Button_text<place>`, by its place in the row counted from nought.
Editörün otomasyon anahtarı: klavyeyi alan metin alanı `CodeEditor_<tagKey>`, pencerenin dışındaki bir satır `CodeEditor_<tagKey>.Line_<number>` olur. Tuş satırının kendi tuşları `CodeEditor_<tagKey>.IconButton_<name>` olur: `tab`, `undo`, `redo`, `left`, `up`, `down` ve `right`; bir metin tuşu ise satırdaki sıfırdan sayılan yeriyle `CodeEditor_<tagKey>.Button_text<place>` olur.

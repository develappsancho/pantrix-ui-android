# components/data/codeeditor/CodeSyntax.kt

> What a `PantrixCodeEditor` knows of the language it shows, for the help it gives while the code is written: the brackets that open and close, the quotes a string stands between, and how a comment is written.
Bir `PantrixCodeEditor`'ın, kod yazılırken verdiği yardım için gösterdiği dil hakkında bildikleri: açılan ve kapanan parantezler, bir metin değerinin arasında durduğu tırnaklar ve bir yorumun nasıl yazıldığı.

> A bracket or a quote that is typed is closed at once where what follows the caret is a space, the line's end or a closing bracket, and a closing one the editor put in is typed over. Typed over a selection, the two go round it. A line feed typed after an opening bracket indents the new line one step more than the line it was typed in, and puts the closing bracket that followed the caret on a line of its own. The caret by a bracket marks the one it pairs with, and Ctrl+Shift+\ goes there.
Yazılan bir parantez ya da tırnak, imleçten sonra bir boşluk, satırın sonu ya da kapanan bir parantez geliyorsa hemen kapatılır; editörün koyduğu bir kapanışın da yazılınca üstünden geçilir. Bir seçimin üstüne yazılınca ikisi seçimi çevreler. Açılan bir parantezden sonra yazılan satır besleme yeni satırı, yazıldığı satırdan bir adım fazla girintiler ve imlecin ardından gelen kapanan parantezi kendi satırına koyar. Bir parantezin yanındaki imleç onun eşini işaretler; Ctrl+Shift+\ oraya gider.

> Ctrl+/ comments the selection's lines out, or in again: with `lineComment` before each, or, where the language has only comments that close, as XML has, with `blockCommentStart` before the first and `blockCommentEnd` after the last.
Ctrl+/ seçimin satırlarını yoruma alır ya da yorumdan geri çıkarır: her birinin önüne `lineComment` koyarak ya da, dilde XML'deki gibi yalnızca kapanan yorumlar varsa, ilkinin önüne `blockCommentStart`, sonuncusunun ardına `blockCommentEnd` koyarak.

> A bracket or a quote in a string or a comment, as the editor's highlighter reads them, is not closed and not paired.
Editörün okuyucusunun okuduğu biçimiyle bir metin değerinin ya da bir yorumun içindeki parantez ya da tırnak kapatılmaz ve eşleştirilmez.

> `IllegalArgumentException` when `brackets` holds an opening bracket without its closing one, or only one of `blockCommentStart` and `blockCommentEnd` is given.
`IllegalArgumentException`, `brackets`'ta açılan bir parantezin kapananı yoksa ya da `blockCommentStart` ile `blockCommentEnd`'den yalnızca biri verilmişse.

> The language's brackets, each opening one followed by the one that closes it: round, square and curly ones by default.
Dilin parantezleri; her açılanın ardından onu kapatan gelir: verilmezse normal, köşeli ve süslü parantezler.

> The characters a string stands between, each closing what it opens: double and single quotes by default. One typed after a letter or a digit, as an apostrophe is, is not closed.
Bir metin değerinin arasında durduğu karakterler; her biri açtığını kapatır: verilmezse çift ve tek tırnak. Bir harften ya da rakamdan sonra, kesme işareti gibi yazılan tırnak kapatılmaz.

> What starts a comment that runs to the line's end, or nothing where the language has none.
Satırın sonuna kadar süren bir yorumu başlatan; dilde böyle bir yorum yoksa hiçbir şey.

> What opens a comment that is closed, or nothing: given with `blockCommentEnd`.
Kapatılan bir yorumu açan ya da hiçbir şey: `blockCommentEnd` ile birlikte verilir.

> What closes a comment that `blockCommentStart` opened.
`blockCommentStart`'ın açtığı bir yorumu kapatan.

# components/data/codeeditor/CodeEditorMarks.kt

> What is said about a stretch of an editor's text: a wavy line under it in the colour of the `mark`'s tone and a dot before its line, or a fill behind it, as its `style` says, and the mark's message, shown while the caret is in the stretch or a pointer is over it.
Bir editörün metninin bir parçası hakkında söylenen: `style`'ının dediği gibi altında `mark`'ın tonunun renginde dalgalı bir çizgi ve satırının önünde bir nokta, ya da arkasında bir dolgu, ve imleç parçanın içindeyken ya da işaretçi üstündeyken gösterilen, işaretin mesajı.

> The places are those of the text the editor shows. A mark is drawn where it is told, and an edit does not move it: an app that checks the text after each change gives the marks of the new text.
Yerler, editörün gösterdiği metnin yerleridir. Bir işaret söylendiği yere çizilir ve bir değişiklik onu kaydırmaz: metni her değişiklikten sonra denetleyen bir uygulama yeni metnin işaretlerini verir.

> The place of the first character of the stretch, counted from nought.
Parçanın ilk karakterinin yeri; sıfırdan sayılır.

> The place after its last character. A stretch of nothing is marked as wide as a character, where something is missing.
Son karakterinden sonraki yer. Boş bir parça, bir şeyin eksik olduğu yerde, bir karakter genişliğinde işaretlenir.

> What the stretch is said to be: its tone, its message and what said so.
Parça hakkında söylenen: tonu, mesajı ve bunu neyin söylediği.

> How the stretch is marked: a wavy line under it by default.
Parçanın nasıl işaretlendiği: varsayılan olarak altında dalgalı bir çizgi.

> How a `CodeRangeMark` marks its stretch of the text.
Bir `CodeRangeMark`'ın metindeki parçasını nasıl işaretlediği.

> A wavy line under the stretch in the colour of its mark's tone, and a dot before its line: what a check found, which the eye is to find in a long text.
Parçanın altında işaretinin tonunun renginde dalgalı bir çizgi ve satırının önünde bir nokta: gözün uzun bir metinde bulacağı, bir denetimin bulduğu şey.

> A fill behind the stretch, a share of the colour of its mark's tone with its corners rounded, which the code reads through, and no dot: the part of a line that is meant, as the value a comparison found changed.
Parçanın arkasında, işaretinin tonunun renginin bir payıyla, köşeleri yuvarlak, kodun içinden okunduğu bir dolgu, nokta yok: bir satırın kastedilen parçası, bir karşılaştırmanın değişmiş bulduğu değer gibi.

> The fill of `Highlight` with a frame around it in the colour of its mark's tone: the one stretch among several highlighted alike that the app is at, as the match of a search it has moved to.
`Highlight`'ın dolgusu, çevresinde işaretinin tonunun renginde bir çerçeveyle: aynı biçimde vurgulanan birkaç parçadan uygulamanın üstünde olduğu, bir aramanın gittiği eşleşme gibi.

# components/data/codeeditor/CodeFind.kt

> The find bar of the editor that shows a `CodeEditorState`: whether it is open, what it looks for, and what it puts in place of a match.
Bir `CodeEditorState`'i gösteren editörün bul çubuğu: açık olup olmadığı, neyi aradığı ve bir eşleşmenin yerine ne koyduğu.

> Ctrl+F opens it and Ctrl+H opens it with its replace row; Escape closes it. An app opens it from a button of its own, as it must on a phone, whose keyboard has no Ctrl:
Ctrl+F onu açar, Ctrl+H değiştirme satırıyla açar; Escape onu kapatır. Bir uygulama onu kendi düğmesinden de açar; klavyesinde Ctrl olmayan bir telefonda böyle açması gerekir:

> While it is open, the editor marks every match in the text and on its scroll bar, and selects the first match from the selection on as the search is typed.
Çubuk açıkken editör her eşleşmeyi metinde ve kaydırma çubuğunda işaretler; arama yazıldıkça da seçimden itibaren ilk eşleşmeyi seçer.

> Whether the bar is open.
Çubuğun açık olup olmadığı.

> Whether the bar shows its replace row: never in an editor whose text cannot be changed.
Çubuğun değiştirme satırını gösterip göstermediği: metni değiştirilemeyen bir editörde hiçbir zaman göstermez.

> What the bar looks for: the text of its search field and its three switches. Setting it writes them.
Çubuğun aradığı: arama alanının metni ve üç anahtarı. Onu ayarlamak bunları yazar.

> What the bar puts in place of a match: the text of its replace field.
Çubuğun bir eşleşmenin yerine koyduğu: değiştirme alanının metni.

> Opens the bar, with its replace row where `replacing` is, and gives its search field the focus.
Çubuğu, `replacing` doğruysa değiştirme satırıyla birlikte açar ve odağı arama alanına verir.

> Closes the bar. The editor stops marking the matches.
Çubuğu kapatır. Editör eşleşmeleri işaretlemeyi bırakır.

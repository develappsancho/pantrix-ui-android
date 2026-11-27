# components/data/codeeditor/CodeKey.kt

> A key of the row a code editor shows at its foot on a phone, over the keyboard, while it has the focus: what code is written with and a phone's keyboard keeps a page or two away, or has not at all.
Bir kod editörünün odaktayken telefonda, altında ve klavyenin üstünde gösterdiği satırın bir tuşu: kodun yazıldığı ve bir telefon klavyesinin bir iki sayfa öteye koyduğu ya da hiç bulundurmadığı şeyler.

> A `Text` key types its text as the keyboard types it, with the editor's help: an opening bracket or a quote is closed, and a closing one the editor put in is typed over. The others are the editor's own: `Tab`, `Undo`, `Redo` and the four arrows, which go on moving the caret while they are held. `DefaultRow` is the row of an editor whose call gives none of its own.
Bir `Text` tuşu metnini, klavyenin yazdığı gibi, editörün yardımıyla yazar: açılan bir parantez ya da tırnak kapatılır, editörün koyduğu bir kapanışın da yazılınca üstünden geçilir. Ötekiler editörün kendi tuşlarıdır: `Tab`, `Undo`, `Redo` ve basılı tutuldukça imleci taşımayı sürdüren dört ok. `DefaultRow`, çağrısı kendi satırını vermeyen bir editörün satırıdır.

> What the key types, and what is written on it.
Tuşun yazdığı ve üstünde yazan.

> A key that types `text` in place of the selection, as the keyboard would.
Klavyenin yapacağı gibi, seçimin yerine `text`'i yazan bir tuş.

> Indents by one step, the lines of a selection all at once, as the keyboard's Tab does.
Klavyenin Tab'ı gibi bir adım girinti ekler; bir seçim varsa seçimin bütün satırlarına birden.

> Takes the last change back.
Son değişikliği geri alır.

> Makes a change taken back again.
Geri alınan bir değişikliği yineler.

> Moves the caret a character to the left, or to the start of the selection.
İmleci bir karakter sola ya da seçimin başına taşır.

> Moves the caret a character to the right, or to the end of the selection.
İmleci bir karakter sağa ya da seçimin sonuna taşır.

> Moves the caret a line up, in the column it was in before where the line is long enough: from the first line, to the text's start.
İmleci bir satır yukarı taşır; satır yeterince uzunsa önceki sütununda kalır. İlk satırdan metnin başına gider.

> Moves the caret a line down, in the column it was in before where the line is long enough: from the last line, to the text's end.
İmleci bir satır aşağı taşır; satır yeterince uzunsa önceki sütununda kalır. Son satırdan metnin sonuna gider.

> The row of an editor whose call gives none of its own: Tab; the brackets, the quote and the signs JSON, XML and most code are written with; undo and redo; and the arrows.
Çağrısı kendi satırını vermeyen bir editörün satırı: Tab; JSON'un, XML'in ve çoğu kodun yazıldığı parantezler, tırnak ve işaretler; geri al ve yinele; bir de oklar.

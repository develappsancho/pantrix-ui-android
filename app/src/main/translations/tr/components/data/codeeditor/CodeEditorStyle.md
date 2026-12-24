# components/data/codeeditor/CodeEditorStyle.kt

> `PantrixCodeEditor`'s geometry: the room around its lines, the room before the code where the lines are numbered, and the edge.
`PantrixCodeEditor`'ın geometrisi: satırlarının çevresindeki boşluk, satırlar numaralıyken kodun önündeki yer ve kenar.

> The lines stand close, as lines of code do, and every line is as tall as every other: a line of the theme's code type is 20dp, with what `linePadding` adds over and under it. A finger places the caret in the line it touches, and the field's own handles move it from there.
Satırlar, kod satırları gibi sık durur ve her satır ötekiler kadar yüksektir: temanın kod yazısıyla bir satır 20dp'dir, üstüne ve altına `linePadding`'in eklediği de gelir. Parmak imleci dokunduğu satıra koyar, alanın kendi tutamaçları da onu oradan taşır.

> The corners are the card's, as a code block's are: medium. The edge is a field's: thicker while the editor has the focus.
Köşeler, bir kod bloğununkiler gibi, kartın köşeleridir: orta. Kenar bir alanın kenarıdır: editör odaktayken kalınlaşır.

> The paddings and the gap follow the density, since they are the room around the words. The widths of the edge and of a mark's bar, the icons' size and the shape do not.
İç boşluklar ve aralık yoğunlukla ölçeklenir, çünkü yazının çevresindeki boşluktur. Kenarın ve bir işaretin çubuğunun kalınlığı, ikonların boyutu ve şekil ölçeklenmez.

> The corners of the editor: a step of the brand's shape scale, or a fixed shape.
Editörün köşeleri: markanın şekil ölçeğinden bir basamak ya da sabit bir şekil.

> The room between the editor's sides and what it holds: the line numbers at the start, the end of the longest line at the end.
Editörün yanları ile içindekiler arasındaki boşluk: başta satır numaraları, sonda en uzun satırın sonu.

> The room over the first line and under the last.
İlk satırın üstündeki ve son satırın altındaki boşluk.

> The room over and under the words of each line.
Her satırın yazısının üstündeki ve altındaki boşluk.

> Between the line numbers and the code.
Satır numaraları ile kod arasındaki aralık.

> The width of the edge around the editor. Zero draws none.
Editörün çevresindeki kenarın kalınlığı. Sıfır verilirse çizilmez.

> The width of the edge while the editor has the focus: the edge is what shows it.
Editör odaktayken kenarın kalınlığı: odağı gösteren kenardır.

> The width of the bar a marked line carries down its left edge. Zero draws none.
İşaretli bir satırın sol kenarı boyunca taşıdığı çubuğun kalınlığı. Sıfır verilirse çizilmez.

> The width and height of the icon before a mark's message.
Bir işaretin mesajının önündeki ikonun eni ve boyu.

> What a `PantrixCodeEditor` is painted with, for an editor that does not take the theme's colours: a colour that is set is used, and one that is left out stays the theme's.
Temanın renklerini almayan bir editör için `PantrixCodeEditor`'ın renkleri: verilen renk kullanılır, verilmeyen temanınki kalır.

> The code is coloured as a `CodeBlockColors` colours it, and by the same rules: on the theme's own grounds each kind of token has a colour of the theme's roles, and on a fill of another colour all the code is written in the one colour that reads there.
Kod, bir `CodeBlockColors`'ın renklendirdiği gibi ve aynı kurallarla renklendirilir: temanın kendi zeminlerinde her tür parçanın temanın rollerinden bir rengi vardır; başka renkte bir dolgunun üstünde ise kodun tamamı orada okunan tek renkle yazılır.

> The fill behind the lines: the theme's `surface`.
Satırların arkasındaki dolgu: temanın `surface`'ı.

> What no token colours. The theme's `textPrimary`.
Hiçbir parçanın boyamadığı yazı. Temanın `textPrimary`'si.

> A comment, which is slanted too. The theme's `textSecondary`.
Yorum; ayrıca eğik yazılır. Temanın `textSecondary`'si.

> A word of the language. The theme's primary role.
Dilin bir sözcüğü. Temanın primary rolü.

> The name of a type. The theme's info role.
Bir türün adı. Temanın info rolü.

> A string. The theme's success role.
Bir metin. Temanın success rolü.

> A number. The theme's warning role.
Bir sayı. Temanın warning rolü.

> Brackets, commas and semicolons. The theme's `textSecondary`.
Parantezler, virgüller ve noktalı virgüller. Temanın `textSecondary`'si.

> A name that says something about what follows it. The theme's `textSecondary`, as a comment's, and upright where a comment is slanted.
Ardından geleni niteleyen bir ad. Yorumunki gibi temanın `textSecondary`'si; yorum eğik, bu dik yazılır.

> The name of a member or a setting. The colour of a `type` where it is not set.
Bir üyenin ya da bir ayarın adı. Verilmediğinde `type`'ın rengi.

> The name of an element of a markup. The colour of a `keyword` where it is not set.
Bir işaretleme dilinde bir öğenin adı. Verilmediğinde `keyword`'ün rengi.

> The line numbers and the mark of a line too long to show whole. The theme's `textSecondary`.
Satır numaraları ve bütünü gösterilemeyecek kadar uzun bir satırın işareti. Temanın `textSecondary`'si.

> The edge around the editor: the theme's `border`, as a field's, and on a fill a share of what is written there.
Editörün çevresindeki kenar: bir alanınki gibi temanın `border`'ı; bir dolgunun üstünde ise orada yazılan rengin bir payı.

> The edge while the editor has the focus. The theme's primary role.
Editör odaktayken kenar. Temanın primary rolü.

> The band behind the line the caret is on, while the editor has the focus: a share of the text's colour, which reads on any fill.
Editör odaktayken imlecin bulunduğu satırın arkasındaki bant: yazı renginin, her dolgunun üstünde okunan bir payı.

> The caret, which the handles of a selection take too. The theme's primary role.
İmleç; bir seçimin tutamaçları da bu rengi alır. Temanın primary rolü.

> The fill behind what is selected: the caret's colour, as faint as the theme's selection.
Seçili olanın arkasındaki dolgu: imlecin rengi, temanın seçimi kadar soluk.

> The edge round the bracket by the caret and round the one it pairs with: a share of the text's colour, which reads on any fill.
İmlecin yanındaki parantezin ve onun eşinin çevresindeki kenar: yazı renginin, her dolgunun üstünde okunan bir payı.

> The fill behind each match of the find bar's search, and, at its full strength, the tick of a line with a match on the scroll bar: a share of the theme's warning role.
Bul çubuğunun aramasının her eşleşmesinin arkasındaki dolgu ve, tam gücüyle, kaydırma çubuğunda eşleşmesi olan bir satırın çentiği: temanın warning rolünün bir payı.

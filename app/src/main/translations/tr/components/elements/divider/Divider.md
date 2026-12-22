# components/elements/divider/Divider.kt

> A line that separates content, across its container or down it; decorative, unless a horizontal one carries a label for a screen reader to read.
İçeriği ayıran bir çizgi, kabının boyunca yatay ya da dikey; süstür, yalnızca yatay olanı ekran okuyucunun okuyacağı bir etiket taşıyabilir.

> separator, line, rule, horizontal rule, hr, vertical divider
ayırıcı, çizgi, yatay çizgi, dikey ayırıcı, bölücü

> A line that separates content: a `PantrixHorizontalDivider` or a `PantrixVerticalDivider`, by `orientation`.
İçeriği ayıran bir çizgi: `orientation`'a göre bir `PantrixHorizontalDivider` ya da bir `PantrixVerticalDivider`.

> `label` and `align` apply to a horizontal divider only.
`label` ve `align` yalnızca yatay çizgide geçerlidir.

> Given no `color`, the line is the theme's `divider` on the theme's own grounds. On a fill, where that line would not read, it is a share of the colour that is written there: a divider on a role's surface, in a filled card or between the rows of a menu in a colour of the caller's is told by what is around it, as a text is. A label is the theme's `textSecondary` on the theme's grounds, and the colour that is written there on a fill.
`color` verilmeyen çizgi, temanın kendi zeminlerinde temanın `divider` rengindedir. Bir dolgunun üstünde, o çizginin okunmayacağı yerde, orada yazılan rengin bir payıdır: bir rolün yüzeyinde, dolu bir kartta ya da çağıranın kendi rengindeki bir menünün satırları arasında duran çizgiye rengini çevresi söyler, bir metne olduğu gibi. Etiket temanın zeminlerinde temanın `textSecondary` rengindedir, bir dolgunun üstünde ise orada yazılan renktedir.

> the divider's modifier: a horizontal one is as wide as it lets it be, and a vertical one as tall.
ayırıcının modifier'ı: yatay bir ayırıcı onun izin verdiği kadar geniş, dikey bir ayırıcı o kadar uzun olur.

> which way the line runs: across its container unless told.
çizginin hangi yönde uzandığı: söylenmedikçe kapsayıcısının enine.

> the line's colour, or else the theme's `divider`, and on a fill a share of what is written there.
çizginin rengi, yoksa temanın `divider`'ı; bir dolgunun üstünde orada yazılanın bir payı.

> what a horizontal line says on itself, which a screen reader reads; null for a line alone.
yatay bir çizginin üstünde söylediği, ekran okuyucunun okuduğu; yalnız bir çizgi için null.

> where a horizontal line's `label` sits along it: in its middle unless told.
yatay bir çizginin `label`'ının çizgi boyunca nerede durduğu: söylenmedikçe ortasında.

> how thick the line is: 1dp unless told.
çizginin ne kadar kalın olduğu: başka bir şey söylenmedikçe 1dp.

> the gap before a horizontal line without a label, or above a vertical one: none unless told.
etiketsiz yatay bir çizginin önündeki ya da dikey bir çizginin üstündeki boşluk: başka bir şey söylenmedikçe yok.

> how the line is broken into dashes, as a dashed rule sets a form's actions apart, or null for a solid line.
çizginin kesiklere nasıl bölündüğü, kesikli bir çizginin bir formun eylemlerini ayırdığı gibi; düz bir çizgi için null.

> A horizontal line as wide as its container and `thickness` tall.
Bulunduğu yer kadar geniş, `thickness` kadar yüksek yatay bir çizgi.

> Without a `label`, the line is decorative, hidden from screen readers, and `startIndent` leaves a gap before it. With one, the label sits on the line where `align` puts it and a screen reader reads it; `startIndent` is not used.
`label` verilmeyen çizgi süstür, ekran okuyucudan gizlenir ve `startIndent` başında bir boşluk bırakır. `label` verilince etiket çizginin üstünde, `align`'ın koyduğu yerde durur ve ekran okuyucu onu okur. O zaman `startIndent` kullanılmaz.

> Given no `color`, it is drawn as a `PantrixDivider` is: in the theme's `divider`, or on a fill in a share of what is written there. Given a `dash`, it is broken into dashes from its start, on both sides of a label.
`color` verilmezse bir `PantrixDivider` gibi çizilir: temanın `divider`'ında, ya da bir dolgunun üstünde orada yazılanın bir payında. Bir `dash` verilirse başından başlayarak, bir etiketin iki yanında da kesiklere bölünür.

> the line's modifier.
çizginin modifier'ı.

> the line's colour, or else the one it takes where it stands.
çizginin rengi, yoksa durduğu yerde aldığı renk.

> what the line says on itself; null for a line alone.
çizginin üstünde söylediği; yalnız bir çizgi için null.

> where the `label` sits along the line.
`label`'ın çizgi boyunca nerede durduğu.

> how thick the line is.
çizginin kalınlığı.

> the gap before a line without a label.
etiketi olmayan bir çizginin önündeki boşluk.

> A vertical line as tall as its container and `thickness` wide, hidden from screen readers. `startIndent` leaves a gap above it.
Bulunduğu yer kadar yüksek, `thickness` kadar geniş dikey bir çizgi. Ekran okuyucudan gizlenir. `startIndent` üstünde bir boşluk bırakır.

> Given no `color`, it is drawn as a `PantrixDivider` is: in the theme's `divider`, or on a fill in a share of what is written there. Given a `dash`, it is broken into dashes from its top.
`color` verilmezse bir `PantrixDivider` gibi çizilir: temanın `divider`'ında, ya da bir dolgunun üstünde orada yazılanın bir payında. Bir `dash` verilirse üstünden başlayarak kesiklere bölünür.

> the gap above the line.
çizginin üstündeki boşluk.

> Which way a `PantrixDivider` runs: across its container, or down it.
Bir `PantrixDivider`'ın hangi yönde uzandığı: bulunduğu yerde enine ya da boyuna.

> Across its container: a `PantrixHorizontalDivider`.
Kapsayıcısı boyunca yatay: bir `PantrixHorizontalDivider`.

> Down its container: a `PantrixVerticalDivider`.
Kapsayıcısı boyunca dikey: bir `PantrixVerticalDivider`.

> Where a horizontal divider's label sits along the line. At the start or the end, a short stretch of line stays on the label's side.
Yatay bir çizginin etiketinin çizgi boyunca nerede durduğu. Başta ya da sonda duran etiketin o yanında kısa bir çizgi parçası kalır.

> Near the start of the line: the left, and the right in a language read from the right.
Çizginin başına yakın: solda, sağdan okunan bir dilde sağda.

> In the middle of the line: where a label sits unless told.
Çizginin ortasında: başka bir şey söylenmedikçe bir etiketin durduğu yer.

> Near the end of the line.
Çizginin sonuna yakın.

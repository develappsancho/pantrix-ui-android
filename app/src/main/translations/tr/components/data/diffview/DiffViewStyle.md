# components/data/diffview/DiffViewStyle.kt

> `PantrixDiffView`'s geometry: the room around its rows and in them, the room before the lines where they are numbered, the edge, the bar of the change shown, and the row of the titles.
`PantrixDiffView`'in geometrisi: satırlarının çevresindeki ve içindeki boşluk, numaralanan satırların önündeki yer, kenar, gösterilen değişikliğin çubuğu ve başlıkların satırı.

> The rows stand close, as lines of code do: a line of the theme's code type is 20dp tall, with 2dp over and under its words. A row of folded lines is pressed, and is as tall as Android's touch target.
Satırlar, kod satırları gibi, sık durur: temanın kod yazısıyla bir satır 20dp'dir, sözcüklerinin üstünde ve altında 2dp ile. Katlanan satırların satırına basılır ve Android'in dokunma hedefi kadar yüksektir.

> The corners of the view: a step of the brand's shape scale, or a fixed shape.
Görünümün köşeleri: markanın şekil ölçeğinden bir adım ya da sabit bir şekil.

> The room between a column's sides and what it holds; the fills of the changes are drawn across it, to the sides.
Bir sütunun kenarlarıyla tuttuğu arasındaki boşluk; değişikliklerin dolguları onun üstünden, kenarlara kadar çizilir.

> The room over the first row and under the last, and over and under the titles.
İlk satırın üstündeki ve son satırın altındaki boşluk, başlıkların üstündeki ve altındaki de.

> The room over and under the words of each line.
Her satırın sözcüklerinin üstündeki ve altındaki boşluk.

> Between a line's number, its sign and its words.
Bir satırın numarası, işareti ve sözcükleri arasındaki boşluk.

> The width of the edge around the view, of the line between its two columns and of the line under its titles. Zero draws none.
Görünümün çevresindeki kenarın, iki sütunu arasındaki çizginin ve başlıklarının altındaki çizginin kalınlığı. Sıfır hiçbirini çizmez.

> The width of the bar down the start of the change shown. Zero draws none.
Gösterilen değişikliğin başından inen çubuğun kalınlığı. Sıfır çizmez.

> The width and height of the icon of a row of folded lines.
Katlanan satırların satırındaki simgenin eni ve boyu.

> What a `PantrixDiffView` is painted with, for a view that does not take the theme's colours: a colour that is set is used, and one that is left out stays the theme's.
Temanın renklerini almayan bir `PantrixDiffView`'in neyle boyandığı: verilen renk kullanılır, verilmeyen temanınki kalır.

> The unchanged lines are drawn as a code block draws its lines, each kind of token in its own colour on the theme's grounds. A line that is taken out or put in is drawn on the soft fill of its role, and all of it is written in the one colour that reads there, as a code block's marked line is; its changed words are laid on a stronger share of the role. A `removed` or an `added` given here that is one of the theme's role colours brings what the theme writes on it, unless `removedContent` or `addedContent` is given too.
Değişmeyen satırlar, bir kod bloğunun satırlarını çizdiği gibi çizilir: temanın zeminlerinde her tür belirtecin kendi rengi vardır. Çıkarılan ya da eklenen bir satır kendi rolünün yumuşak dolgusunda çizilir ve tamamı orada okunan tek renkle yazılır, bir kod bloğunun işaretli satırı gibi; değişen sözcükleri rolün daha güçlü bir payının üstündedir. Burada temanın rol renklerinden biri olarak verilen bir `removed` ya da `added`, `removedContent` ya da `addedContent` de verilmedikçe temanın onun üstüne yazdığını getirir.

> The fill behind the rows: the theme's `surface`.
Satırların arkasındaki dolgu: temanın `surface`'ı.

> What no token colours. The theme's `textPrimary`.
Hiçbir belirtecin boyamadığı. Temanın `textPrimary`'si.

> A comment, which is slanted too. The theme's `textSecondary`.
Bir yorum; eğik de yazılır. Temanın `textSecondary`'si.

> A word of the language. The theme's primary role.
Dilin bir sözcüğü. Temanın primary rolü.

> The name of a type. The theme's info role.
Bir türün adı. Temanın info rolü.

> A string. The theme's success role.
Bir metin değeri. Temanın success rolü.

> A number. The theme's warning role.
Bir sayı. Temanın warning rolü.

> Brackets, commas and semicolons. The theme's `textSecondary`.
Parantezler, virgüller ve noktalı virgüller. Temanın `textSecondary`'si.

> A name that says something about what follows it. The theme's `textSecondary`, as a comment's, and upright where a comment is slanted.
Ardından gelen hakkında bir şey söyleyen bir ad. Yorumunki gibi temanın `textSecondary`'si; yorum eğik, bu dik yazılır.

> The name of a member or a setting. The colour of a `type` where it is not set.
Bir üyenin ya da bir ayarın adı. Verilmediği yerde `type`'ın rengi.

> The name of an element of a markup. The colour of a `keyword` where it is not set.
Bir işaretleme dilindeki bir öğenin adı. Verilmediği yerde `keyword`'ün rengi.

> The line numbers and the signs of the unchanged lines, the titles' summary and the scroll bars. The theme's `textSecondary`.
Satır numaraları ve değişmeyen satırların işaretleri, başlıkların özeti ve kaydırma çubukları. Temanın `textSecondary`'si.

> The edge around the view, the line between its two columns and the line under its titles. The theme's `divider`.
Görünümün çevresindeki kenar, iki sütunu arasındaki çizgi ve başlıklarının altındaki çizgi. Temanın `divider`'ı.

> The fill of a line the text after took out: the danger role's `container`.
Sonraki metnin çıkardığı bir satırın dolgusu: danger rolünün `container`'ı.

> What is written on `removed`: the danger role's `onContainer`.
`removed`'ın üstüne yazılan: danger rolünün `onContainer`'ı.

> What is laid behind the words a changed line took out: a stronger share of the danger role, or on a `removed` of the caller's own a share of what is written there.
Değişen bir satırın çıkardığı sözcüklerin arkasına konan: danger rolünün daha güçlü bir payı; çağıranın kendi `removed`'ının üstünde ise orada yazılanın bir payı.

> The fill of a line the text after put in: the success role's `container`.
Sonraki metnin eklediği bir satırın dolgusu: success rolünün `container`'ı.

> What is written on `added`: the success role's `onContainer`.
`added`'ın üstüne yazılan: success rolünün `onContainer`'ı.

> What is laid behind the words a changed line put in: a stronger share of the success role, or on an `added` of the caller's own a share of what is written there.
Değişen bir satırın eklediği sözcüklerin arkasına konan: success rolünün daha güçlü bir payı; çağıranın kendi `added`'ının üstünde ise orada yazılanın bir payı.

> The lines across the side of a row that one text alone has a line on: the theme's `divider`.
Bir satırın, yalnızca bir metnin satırı olduğu tarafının üstündeki çapraz çizgiler: temanın `divider`'ı.

> The fill of a row of folded lines: the theme's `background`, a step from the view's `surface`.
Katlanan satırların satırının dolgusu: temanın `background`'u, görünümün `surface`'ından bir adım.

> What a row of folded lines says, and its icon: the theme's `textSecondary`.
Katlanan satırların satırının söylediği ve simgesi: temanın `textSecondary`'si.

> The bar down the start of the change shown: the primary role's colour.
Gösterilen değişikliğin başından inen çubuk: primary rolünün rengi.

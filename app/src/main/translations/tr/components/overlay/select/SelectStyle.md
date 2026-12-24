# components/overlay/select/SelectStyle.kt

> The list a `PantrixSelect` opens: the panel it is drawn in, how far that sits from the box it belongs to and from the edges of the window, and its rows.
Bir `PantrixSelect`'in açtığı liste: çizildiği panel, bu panelin ait olduğu kutudan ve pencerenin kenarlarından ne kadar uzakta durduğu ve satırları.

> The box is no part of it: a select's box is a text field's box, and is drawn by `TextFieldStyle`. The list is as wide as the box, or `minListWidth` where that is more. Its corners are its own, `shape`, the ones a text field's box starts with: a box given other corners by its style leaves the list's as they are.
Kutu onun parçası değildir: bir seçicinin kutusu bir metin alanının kutusudur ve `TextFieldStyle` ile çizilir. Liste kutu kadar, `minListWidth` daha fazlaysa o kadar geniştir. Köşeleri kendisinindir, `shape`; başta bir metin alanının kutusununkilerle aynıdır: stiliyle başka köşeler verilen bir kutu listeninkileri olduğu gibi bırakır.

> The air follows density: the gap, the margin, the padding above the first row and below the last, a row's height and the padding and the gap inside it. The tallest height, the corners, the shadow and the icon do not. A row is never shorter than Android's touch target, whatever the density. A list's colours are not part of its style: they are the theme's, and `SelectColors` where a call has its own.
Hava yoğunlukla ölçeklenir: kutuya uzaklık, kenar boşluğu, ilk satırın üstündeki ve son satırın altındaki iç boşluk, bir satırın yüksekliği ile içindeki iç boşluk ve aralık. En çok yükseklik, köşeler, gölge ve ikon ölçeklenmez. Yoğunluk ne olursa olsun bir satır Android'in dokunma hedefinden kısa olmaz. Bir listenin renkleri stilinin parçası değildir: temanındır, kendi renkleri olan bir çağrıda `SelectColors`'tan gelir.

> The panel's corners: medium, as the box's are.
Panelin köşeleri: orta, kutunun köşeleri gibi.

> The tallest the panel gets: more options than fit scroll.
Panelin en çok yüksekliği: sığmayan seçenekler kayar.

> How high the panel floats over the app, which is how large its shadow is.
Panelin uygulamanın üstünde ne kadar yüksekte durduğu, yani gölgesinin ne kadar büyük olduğu.

> Between the box and its list.
Kutu ile listesinin arası.

> Kept clear between the panel and the edges of the window, and of what covers the window there: a system bar, a cutout, the keyboard.
Panel ile pencerenin kenarları arasında, bir de pencereyi orada örten şeylerle arasında boş bırakılan yer: bir sistem çubuğu, bir ekran çentiği, klavye.

> Above the first row and below the last.
İlk satırın üstündeki ve son satırın altındaki boşluk.

> The least a row is tall, where Android's touch target is not taller.
Android'in dokunma hedefi daha yüksek değilse bir satırın en az yüksekliği.

> From the panel's edge to what a row starts with, and from what it ends with to the other edge. The preset has the text field's own, so that an option's label starts where the box's text does.
Panelin kenarından bir satırın başındaki şeye ve satırın sonundaki şeyden öteki kenara kadar olan boşluk. Hazır ayar metin alanının kendi değerini taşır: böylece bir seçeneğin etiketi kutudaki metnin başladığı yerde başlar.

> An option's icon, and the tick beside the chosen one.
Bir seçeneğin ikonu ve seçili olanın yanındaki onay işareti.

> Between a row's parts: its check box, its icon, its label and its tick.
Bir satırın parçalarının arası: onay kutusu, ikonu, etiketi ve onay işareti.

> The least the list is wide, where its box is narrower: a role's list with a line under each name, under a box as wide as a role's name. It lines up with the box's start, and is no wider than the window leaves it. Unspecified, the list is as wide as its box.
Kutusu daha dar olduğunda listenin en az genişliği: bir rolün adı kadar geniş bir kutunun altında, her adın altında bir satırı olan bir rol listesi. Kutunun başıyla hizalanır ve pencerenin bıraktığından geniş olmaz. Belirtilmezse liste kutusu kadar geniştir.

> The role of the type scale a group's head is set in: the theme's `footnote` unless given, as its `caption`.
Bir grup başlığının yazıldığı yazı ölçeğinin rolü: verilmezse temanın `footnote`'u; temanın `caption`'ı gibi.

> The weight of a group's head: its role's own unless given, as a design that writes its groups in bold.
Bir grup başlığının kalınlığı: verilmezse rolünün kendi kalınlığı; gruplarını kalın yazan bir tasarım gibi.

> What the list of a `PantrixSelect` is painted with, for a call that does not take the theme's colours: a colour that is set is used, and one that is left out stays the theme's. The box's colours are `TextFieldColors`.
Temanın renklerini almayan bir çağrı için bir `PantrixSelect`'in listesinin boyandığı renkler: verilen renk kullanılır, verilmeyen temanın kalır. Kutunun renkleri `TextFieldColors`'tır.

> A `container` or a `selectedContainer` given here that is one of the theme's role colours brings the colour the theme pairs with it for what is written on it, unless that is given too. A fill no role has does not: what reads on it is the caller's to give.
Burada verilen bir `container` ya da `selectedContainer` temanın rol renklerinden biriyse üstüne yazılanlar, onlara ayrıca renk verilmedikçe, temanın o renkle eşlediği rengi alır. Hiçbir rolde olmayan bir dolguda bu olmaz: üstünde okunan rengi çağıran verir.

> The panel's fill. The theme's `surface`.
Panelin dolgusu. Temanın `surface`'ı.

> An option's label and icon. The theme's `textPrimary`.
Bir seçeneğin etiketi ve ikonu. Temanın `textPrimary`'si.

> The fill of the chosen option's row, in a select of one choice. The primary role's container. A select of several marks its choices with check boxes, and fills no row.
Tek seçimli bir select'te seçili seçeneğin satırının dolgusu. `primary` rolünün container'ı. Çok seçimli bir select seçimlerini onay kutularıyla gösterir ve hiçbir satırı doldurmaz.

> The chosen option's label, its icon and the tick beside it, in a select of one choice. The primary role's `onContainer`.
Tek seçimli bir select'te seçili seçeneğin etiketi, ikonu ve yanındaki onay işareti. `primary` rolünün `onContainer`'ı.

> The hairline around the panel, which tells it from a surface of its own colour under it, as in the dark theme, where a shadow shows little, and the line between the rows and the field a list is searched by. The theme's `divider` on the theme's own grounds. On a fill, where that line would not read, a share of `content`: the edge a subtle button has. A transparent colour draws none.
Panelin çevresindeki ince çizgi ve satırlar ile listenin arama alanı arasındaki çizgi. Çevredeki çizgi paneli, altında duran kendi rengindeki bir yüzeyden ayırır, gölgenin az göründüğü koyu temada olduğu gibi. Temanın kendi zeminlerinde temanın `divider`'ıdır. Bir dolgunun üstünde, o çizginin okunmayacağı yerde, `content`'in bir payıdır: Subtle bir düğmenin kenarı gibi. Saydam bir renk verilirse çizgi çizilmez.

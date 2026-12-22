# components/overlay/menu/MenuStyle.kt

> `PantrixMenu`'s geometry: the panel it draws, how far that sits from its anchor and from the edges of the window, and the rows in it.
`PantrixMenu`'nün geometrisi: çizdiği panel, bu panelin çapasından ve pencerenin kenarlarından ne kadar uzakta durduğu ve içindeki satırlar.

> The air follows density: the gap, the margin, the padding above the first row, below the last and at the panel's sides, a row's height and the padding and the gap inside it, and the narrowest width. The widest width, the tallest height, the corners, the shadow and the icon do not. A row is never shorter than Android's touch target, whatever the density. A menu's colours are not part of its style: they are the theme's, and `MenuColors` where a call has its own.
Hava yoğunlukla ölçeklenir: çapaya uzaklık, kenar boşluğu, ilk satırın üstündeki, son satırın altındaki ve panelin yanlarındaki iç boşluk, bir satırın yüksekliği ile içindeki iç boşluk ve aralık, bir de en az genişlik. En çok genişlik, en çok yükseklik, köşeler, gölge ve ikon ölçeklenmez. Yoğunluk ne olursa olsun bir satır Android'in dokunma hedefinden kısa olmaz. Menünün renkleri stilinin parçası değildir: temanındır, kendi renkleri olan bir çağrıda `MenuColors`'tan gelir.

> The panel's corners: medium.
Panelin köşeleri: orta.

> The narrowest the panel gets, however short its labels.
Panelin en az genişliği: etiketleri ne kadar kısa olursa olsun bundan dar olmaz.

> The widest the panel gets: a longer label is cut short.
Panelin en çok genişliği: daha uzun bir etiket kesilir.

> The tallest the panel gets: more rows than fit scroll.
Panelin en çok yüksekliği: sığmayan satırlar kayar.

> How high the panel floats over the app, which is how large its shadow is.
Panelin uygulamanın üstünde ne kadar yüksekte durduğu, yani gölgesinin ne kadar büyük olduğu.

> Between the anchor and the panel.
Çapa ile panelin arası.

> Kept clear between the panel and the edges of the window, and of what covers the window there: a system bar, a cutout, the keyboard.
Panel ile pencerenin kenarları arasında, bir de pencereyi orada örten şeylerle arasında boş bırakılan yer: bir sistem çubuğu, bir ekran çentiği, klavye.

> Above the first row and below the last.
İlk satırın üstündeki ve son satırın altındaki boşluk.

> The least a row is tall, where Android's touch target is not taller.
Android'in dokunma hedefi daha yüksek değilse bir satırın en az yüksekliği.

> Inside a row, before its icon and after its shortcut.
Bir satırın içinde, simgesinden önceki ve kısayolundan sonraki boşluk.

> A row's icon.
Bir satırın simgesi.

> Between a row's icon and its label, and between its label and its shortcut.
Bir satırın simgesi ile etiketinin arası ve etiketi ile kısayolunun arası.

> The panel's shadow, drawn as a page draws one, in place of `elevation`. Unspecified keeps the elevation.
Panelin `elevation`'ın yerine bir sayfanın çizdiği gibi çizilen gölgesi. Belirsiz olursa yükseltiyi korur.

> At the panel's sides, between its edge and its rows: none unless given, the rows reaching from one edge to the other. A design whose rows are rounded and stand inside the panel sets it with `itemShape`.
Panelin yanlarında, kenarıyla satırları arasında: verilmedikçe yoktur, satırlar bir kenardan ötekine uzanır. Satırları yuvarlak olan ve panelin içinde duran bir tasarım bunu `itemShape` ile birlikte belirler.

> A row's corners, which its fill when chosen, under a pointer and pressed, and its focus ring, take: square unless given.
Bir satırın köşeleri; seçiliyken, bir imlecin altındayken ve basılıyken dolgusu ile odak halkası bunları alır: verilmedikçe kare.

> The role of the type scale a row's label is set in: the theme's `label` unless given.
Bir satırın etiketinin dizildiği yazı ölçeğindeki rol: verilmezse temanın `label`'ı.

> A row's label's weight: its role's own unless given, as a design whose menus write their rows in semibold.
Bir satırın etiketinin ağırlığı: verilmezse rolünün kendi ağırlığı; örneğin menülerindeki satırları yarı kalın yazan bir tasarımda olduğu gibi.

> Whether a chosen row has a check at its end: it has unless told not to, as a menu whose chosen row is told by its fill alone (`MenuColors.selectedContainer`) is. A screen reader is told it is selected either way.
Seçili bir satırın sonunda bir onay işareti olup olmadığı: aksi söylenmedikçe vardır; seçili satırını yalnızca dolgusuyla (`MenuColors.selectedContainer`) belli eden bir menüde ise yoktur. Ekran okuyucuya her iki durumda da seçili olduğu söylenir.

> What a `PantrixMenu` is painted with, for a call that does not take the theme's colours: a colour that is set is used, and one that is left out stays the theme's.
Temanın renklerini almayan bir çağrı için `PantrixMenu`'nün boyandığı renkler: verilen renk kullanılır, verilmeyen temanın kalır.

> A `container` given here that is one of the theme's role colours brings the colour the theme pairs with it for the rows, unless `content` is given too. A fill no role has does not: what reads on it is the caller's to give, and so is a `destructive` colour that reads on it.
Burada verilen `container` temanın rol renklerinden biriyse satırlar, `content` de verilmedikçe, temanın o renkle eşlediği rengi alır. Hiçbir rolde olmayan bir dolguda bu olmaz: üstünde okunan rengi çağıran verir, üstünde okunan bir `destructive` rengini de.

> The panel's fill. The theme's `surface`.
Panelin dolgusu. Temanın `surface`'ı.

> A row's label and icon. The theme's `textPrimary`. A row's shortcut is the theme's `textSecondary` on the theme's own grounds, and this colour on a fill of the caller's.
Bir satırın etiketi ve simgesi. Temanın `textPrimary`'si. Bir satırın kısayolu temanın kendi zeminlerinde temanın `textSecondary`'sidir, çağıranın verdiği bir dolguda ise bu renktedir.

> The label and icon of a row that deletes or cannot be undone. The theme's `danger` colour.
Silen ya da geri alınamayan bir satırın etiketi ve simgesi. Temanın `danger` rengi.

> The hairline around the panel, which tells it from a surface of its own colour under it, as in the dark theme, where a shadow shows little. The theme's `divider` on the theme's own grounds. On a fill, where that line would not read, a share of `content`: the edge a subtle button has. A transparent colour draws none.
Panelin çevresindeki ince çizgi: paneli, altında duran kendi rengindeki bir yüzeyden ayırır, gölgenin az göründüğü koyu temada olduğu gibi. Temanın kendi zeminlerinde temanın `divider`'ıdır. Bir dolgunun üstünde, o çizginin okunmayacağı yerde, `content`'in bir payıdır: Subtle bir düğmenin kenarı gibi. Saydam bir renk verilirse çizgi çizilmez.

> The fill of the chosen row, in the style's row corners: none unless given, the check at its end telling it.
Seçili satırın dolgusu, stilin satır köşelerinde: verilmezse yoktur, seçimi sonundaki onay işareti belli eder.

> The chosen row's label, icon and check: what the theme pairs with `selectedContainer` where that is a role's colour, and `content` otherwise.
Seçili satırın etiketi, simgesi ve onay işareti: `selectedContainer` bir rolün rengiyse temanın onunla eşlediği renk, değilse `content`.

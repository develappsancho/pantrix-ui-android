# components/overlay/tooltip/TooltipStyle.kt

> `PantrixTooltip`'s geometry: how large the label is, how far it sits from what it names, how close it comes to the edges of the window, and how long a pointer rests on a control before its tooltip appears.
`PantrixTooltip`'in geometrisi: etiketin ne kadar büyük olduğu, adını gösterdiği şeyden ne kadar uzakta durduğu, pencerenin kenarlarına ne kadar yaklaştığı ve işaretçinin, tooltip çıkmadan önce bir kontrolün üzerinde ne kadar durduğu.

> The padding around the text, the gap and the margin follow density. The widest width, the corners, the shadow and the pointer's rest do not. A tooltip's colours are not part of its style: they are the theme's, and `TooltipColors` where a call has its own.
Metnin çevresindeki iç boşluk, aralık ve kenar payı yoğunluğu izler. En çok genişlik, köşeler, gölge ve işaretçinin bekleyişi izlemez. Bir tooltip'in renkleri stilinin parçası değildir: temanın renkleridir, bir çağrının kendi renkleri varsa `TooltipColors`'tan gelir.

> The label's corners.
Etiketin köşeleri.

> Between the text and the label's start and end edges.
Metin ile etiketin baş ve son kenarları arasındaki boşluk.

> Between the text and the label's top and bottom edges.
Metin ile etiketin üst ve alt kenarları arasındaki boşluk.

> The widest the label gets: longer text wraps.
Etiketin en çok genişliği: daha uzun metin satır atlar.

> Between what the tooltip names and the tooltip.
Tooltip'in adını gösterdiği şey ile tooltip arasındaki aralık.

> Kept clear between the tooltip and the edges of the window, and of what covers the window there: a system bar, a cutout, the keyboard.
Tooltip ile pencerenin kenarları arasında, bir de tooltip ile pencereyi orada örten şey arasında açık bırakılan pay: bir sistem çubuğu, bir ekran çentiği, klavye.

> How high the label floats over the app, which is how large its shadow is.
Etiketin, uygulamanın üstünde ne kadar yüksekte durduğu, yani gölgesinin ne kadar büyük olduğu.

> How long a pointer rests on a control before its tooltip appears, in milliseconds. Keyboard focus shows it at once, and a finger's long press as long as Android takes one to be: this is the pointer's wait alone. `null` leaves the value of the style underneath in place.
İşaretçinin, tooltip çıkmadan önce bir kontrolün üzerinde ne kadar durduğu, milisaniye olarak. Klavye odağı tooltip'i hemen gösterir, parmağın uzun basışı ise Android'in uzun basış saydığı sürede: bu yalnızca işaretçinin bekleyişidir. `null`, alttaki stilin değerini yerinde bırakır.

> What a `PantrixTooltip` is painted with, for a call that does not take the theme's colours: a colour that is set is used, and one that is left out stays the theme's.
Temanın renklerini almayan bir çağrı için bir `PantrixTooltip`'in boyandığı renkler: verilen renk kullanılır, verilmeyen temanın kalır.

> A `container` given here that is one of the theme's role colours brings the colour the theme pairs with it for the text, unless a `content` colour is given too. A fill no role has does not: what reads on it is the caller's to give.
Burada verilen `container` temanın rol renklerinden biriyse metin, ayrıca bir `content` rengi verilmedikçe, temanın o renkle eşlediği rengi alır. Hiçbir rolde olmayan bir dolguda bu olmaz: üstünde okunan rengi çağıran verir.

> The label's fill. The theme's `onSurface`: the tone opposite the theme's grounds, so that the label stands out over whatever the page shows under it, in the light theme and the dark.
Etiketin dolgusu. Temanın `onSurface` rengi: temanın zeminlerinin tersi ton. Böylece etiket, sayfa altında ne gösterirse göstersin, açık temada da koyu temada da öne çıkar.

> The label's text. The theme's `textInverse`, which is what reads on that tone.
Etiketin metni. Temanın `textInverse` rengi: o tonun üstünde okunan renk.

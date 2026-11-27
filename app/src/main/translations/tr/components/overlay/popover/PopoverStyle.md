# components/overlay/popover/PopoverStyle.kt

> Which side of its anchor a popover prefers. It takes the opposite side where the window has no room for it.
Bir popover'ın çapasının hangi yanını tercih ettiği. Pencerede orada yer yoksa karşı yana geçer.

> Over the anchor.
Bağlantı noktasının üstünde.

> Under the anchor.
Bağlantı noktasının altında.

> The start edge: the left in a left-to-right layout, the right in a right-to-left one.
Başlangıç kenarı: soldan sağa bir düzende sol, sağdan sola bir düzende sağ.

> The end edge: the right in a left-to-right layout, the left in a right-to-left one.
Bitiş kenarı: soldan sağa bir düzende sağ, sağdan sola bir düzende sol.

> How a popover lines up with its anchor along the side it sits on.
Bir popover'ın, durduğu yan boyunca çapasıyla nasıl hizalandığı.

> Their start edges meet, or their top edges where the popover is beside its anchor.
Başlangıç kenarları buluşur, popover çapasının yanındaysa üst kenarları.

> Centred on the anchor.
Çapaya ortalanır.

> Their end edges meet, or their bottom edges where the popover is beside its anchor.
Bitiş kenarları buluşur, popover çapasının yanındaysa alt kenarları.

> `PantrixPopover`'s geometry: how wide and tall it gets, how far it sits from its anchor and how close it comes to the edges of the window.
`PantrixPopover`'ın geometrisi: ne kadar genişleyip yükseldiği, çapasından ne kadar uzakta durduğu ve pencerenin kenarlarına ne kadar yaklaştığı.

> The padding inside it and the gaps between what it holds come from the theme's spacing, so they follow density, and so do the gap, the margin and the narrowest width. The widest width, the tallest height, the corners and the shadow do not. A popover's colours are not part of its style: they are the theme's, and `PopoverColors` where a call has its own.
Popover'ın iç boşluğu ve içindekilerin arasındaki aralıklar temanın boşluk ölçeğinden gelir, bu yüzden yoğunlukla ölçeklenir. Çapaya uzaklık, kenar boşluğu ve en az genişlik de ölçeklenir. En çok genişlik, en çok yükseklik, köşeler ve gölge ölçeklenmez. Popover'ın renkleri stilinin parçası değildir: temanındır, kendi renkleri olan bir çağrıda `PopoverColors`'tan gelir.

> The popover's corners: medium.
Popover'ın köşeleri: orta.

> The narrowest the popover gets, however little it holds.
Popover'ın en az genişliği: içinde ne kadar az şey olursa olsun bundan dar olmaz.

> The widest the popover gets: longer text wraps.
Popover'ın en çok genişliği: daha uzun metin satır atlar.

> The tallest the popover gets: what it holds scrolls beyond this, under the title.
Popover'ın en çok yüksekliği: bunu aşan içerik başlığın altında kayar.

> How high the popover floats over the app, which is how large its shadow is.
Popover'ın uygulamanın üstünde ne kadar yüksekte durduğu, yani gölgesinin ne kadar büyük olduğu.

> Between the anchor and the popover.
Çapa ile popover'ın arası.

> Kept clear between the popover and the edges of the window, and of what covers the window there: a system bar, a cutout, the keyboard.
Popover ile pencerenin kenarları arasında, bir de pencereyi orada örten şeylerle arasında boş bırakılan yer: bir sistem çubuğu, bir ekran çentiği, klavye.

> What a `PantrixPopover` is painted with, for a call that does not take the theme's colours: a colour that is set is used, and one that is left out stays the theme's.
Temanın renklerini almayan bir çağrı için `PantrixPopover`'ın boyandığı renkler: verilen renk kullanılır, verilmeyen temanın kalır.

> A `container` given here that is one of the theme's role colours brings the colour the theme pairs with it for what the popover holds, and for the title unless a title colour is given too. A fill no role has does not: what reads on it is the caller's to give.
Burada verilen `container` temanın rol renklerinden biriyse, popover'ın içindekiler temanın o renkle eşlediği rengi alır; başlık da, bir başlık rengi verilmedikçe. Hiçbir rolde olmayan bir dolguda bu olmaz: üstünde okunan rengi çağıran verir.

> The popover's fill. The theme's `surface`.
Popover'ın dolgusu. Temanın `surface`'ı.

> The title. The theme's `textPrimary`.
Başlık. Temanın `textPrimary`'si.

> The hairline around the popover, which tells it from a surface of its own colour under it, as in the dark theme, where a shadow shows little. The theme's `divider` on the theme's own grounds. On a fill, where that line would not read, a share of `title`: the edge a subtle button has. A transparent colour draws none.
Popover'ın çevresindeki ince çizgi: popover'ı, altında duran kendi rengindeki bir yüzeyden ayırır, gölgenin az göründüğü koyu temada olduğu gibi. Temanın kendi zeminlerinde temanın `divider`'ıdır. Bir dolgunun üstünde, o çizginin okunmayacağı yerde, `title`'ın bir payıdır: Subtle bir düğmenin kenarı gibi. Saydam bir renk verilirse çizgi çizilmez.

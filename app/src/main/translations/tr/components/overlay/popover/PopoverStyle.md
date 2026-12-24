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

> The gaps between what it holds come from the theme's spacing, so they follow density, and so do the padding inside it, the gap, the margin and the narrowest width. The widest width, the tallest height, the corners and the shadow do not. A popover's colours are not part of its style: they are the theme's, and `PopoverColors` where a call has its own.
Tuttuklarının arasındaki boşluklar temanın aralıklarından gelir, bu yüzden yoğunluğu izler; içindeki boşluk, mesafe, kenar payı ve en dar genişlik de öyle. En geniş genişlik, en uzun boy, köşeler ve gölge izlemez. Bir popover'ın renkleri stilinin parçası değildir: temanınkilerdir, bir çağrının kendi renkleri varsa `PopoverColors`'unkiler.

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

> The room inside the popover's edge, around its title and what it holds: the theme's `lg` where it is unspecified. A popover that holds a list of its own, as a picker of projects, takes less.
Popover'ın kenarının içindeki, başlığının ve tuttuğunun çevresindeki boşluk: belirtilmemişse temanın `lg`'si. Kendi listesini tutan bir popover, bir proje seçici gibi, daha azını alır.

> The popover's shadow, drawn as a page draws one, in place of `elevation`, as a menu's and a sheet's are: a theme whose layers share one shadow gives it here too. Unspecified keeps the elevation.
Popover'ın gölgesi, bir sayfanın çizdiği gibi, `elevation`'ın yerine, bir menününki ve bir sheet'inki gibi: katmanları tek bir gölgeyi paylaşan tema onu burada da verir. Belirtilmemişse yükseklik kalır.

> What a `PantrixPopover` is painted with, for a call that does not take the theme's colours: a colour that is set is used, and one that is left out stays the theme's.
Temanın renklerini almayan bir çağrı için `PantrixPopover`'ın boyandığı renkler: verilen renk kullanılır, verilmeyen temanın kalır.

> A `container` given here that is one of the theme's role colours brings the colour the theme pairs with it for what the popover holds, and for the title unless a title colour is given too. A fill no role has does not: what reads on it is the caller's to give, in `content`.
Burada verilen ve temanın rol renklerinden biri olan bir `container`, popover'ın tuttuğu için ve kendi rengi verilmedikçe başlık için temanın onunla eşlediği rengi getirir. Hiçbir rolün olmayan bir dolgu getirmez: orada neyin okunduğunu çağıran `content` ile verir.

> The popover's fill. The theme's `surface`.
Popover'ın dolgusu. Temanın `surface`'ı.

> The title. The theme's `textPrimary`.
Başlık. Temanın `textPrimary`'si.

> The hairline around the popover, which tells it from a surface of its own colour under it, as in the dark theme, where a shadow shows little. The theme's `divider` on the theme's own grounds. On a fill, where that line would not read, a share of `title`: the edge a subtle button has. A transparent colour draws none.
Popover'ın çevresindeki ince çizgi: popover'ı, altında duran kendi rengindeki bir yüzeyden ayırır, gölgenin az göründüğü koyu temada olduğu gibi. Temanın kendi zeminlerinde temanın `divider`'ıdır. Bir dolgunun üstünde, o çizginin okunmayacağı yerde, `title`'ın bir payıdır: Subtle bir düğmenin kenarı gibi. Saydam bir renk verilirse çizgi çizilmez.

> What the popover holds is written in, where it gives no colour of its own: a text, an icon, and the colour a line between them is a share of. On the theme's own grounds each thing in it keeps the theme's default; on a fill, the colour the theme pairs with it, and the `title`'s where no role has that fill.
Popover'ın tuttuğunun, kendi rengini vermediği yerde yazıldığı renk: bir metin, bir ikon, ve aralarındaki bir çizginin bir payı olduğu renk. Temanın kendi zeminlerinde içindeki her şey temanın varsayılanında kalır; bir dolguda temanın onunla eşlediği renktir, hiçbir rolün olmayan bir dolguda da `title`'ınki.

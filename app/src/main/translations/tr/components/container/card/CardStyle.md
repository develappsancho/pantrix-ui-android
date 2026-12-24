# components/container/card/CardStyle.kt

> `PantrixCard`'s geometry: its corners, and the shadow of its elevated variant.
`PantrixCard`'ın geometrisi: köşeleri ve yükseltilmiş varyantının gölgesi.

> Neither value follows the density: a corner and a shadow are not air. A card's colours are not part of its style: they come from its `CardVariant`, and from `CardColors` where a card has its own.
İki değer de yoğunlukla ölçeklenmez: köşe ve gölge hava değildir. Bir kartın renkleri stilinin parçası değildir: `CardVariant`'ından, kendi renkleri olan bir kartta ise `CardColors`'tan gelir.

> The card's corners: medium.
Kartın köşeleri: orta.

> The shadow under `CardVariant.Elevated`: 2dp. The other variants draw none.
`CardVariant.Elevated`'ın altındaki gölge: 2dp. Öteki varyantlar gölge çizmez.

> A shadow drawn as a page draws one, under an elevated card and under an outlined one, in place of `elevation`: unspecified in the preset, which keeps the elevation. A filled card draws none.
`elevation`'ın yerine, yükseltilmiş bir kartın ve çerçeveli bir kartın altına bir sayfanın çizdiği gibi çizilen bir gölge: hazır stilde belirsiz, bu da yükseltiyi korur. Dolu bir kart hiç çizmez.

> Whether an elevated card has the hairline an outlined one has, the theme's `divider`: unspecified in the preset, which draws none. A design whose cards are set apart by their edge and lifted by their shadow gives true.
Yükseltilmiş bir kartın, çerçeveli bir kartın kıl çizgisine, temanın `divider`'ına sahip olup olmadığı: hazır stilde belirsiz, bu da hiç çizmez. Kartları kenarıyla ayrılan ve gölgesiyle kalkan bir tasarım true verir.

> What `PantrixCard` is painted with, for a card that does not take its variant's colours: a colour that is set is used, and one that is left out stays the variant's.
Varyantının renklerini almayan bir `PantrixCard`'ın boyandığı renkler: verilen renk kullanılır, verilmeyen varyantınki kalır.

> A card with an action it cannot run, one with `onClick` and `enabled` false, still gives its content the theme's disabled colour, whatever `content` is.
Çalıştıramadığı bir eylemi olan kart, yani `onClick`'i olan ve `enabled`'ı false olan kart, `content` ne olursa olsun içeriğine yine temanın devre dışı rengini verir.

> A fill given here that is one of the theme's own colours brings the colour the theme pairs with it for what is drawn on it, unless that is given too. A fill no role has does not: what reads on it is the caller's to give.
Burada verilen dolgu temanın kendi renklerinden biriyse, üstüne çizilenlerin rengi de ayrıca verilmediği sürece, temanın o dolguyla eşleştirdiği rengi getirir. Hiçbir rolde olmayan bir dolgu getirmez: üstünde okunan rengi çağıran verir.

> The card's fill. The theme's `surface`, or the neutral role's `container` in a `CardVariant.Filled` card.
Kartın dolgusu. Temanın `surface`'ıdır; bir `CardVariant.Filled` kartta nötr rolün `container`'ıdır.

> What the card holds is drawn in, where a child sets no colour of its own. Unless given, it is the colour that reads on `container`: none on the theme's `surface`, where each child draws in its own default, a text in `textPrimary`; the neutral role's `onContainer` in a filled card; `textPrimary` on the theme's `background`; on a role's colour the one the theme pairs with it; and `textPrimary` on a fill no role has, of which a line in the card is then a share, as the card's own edge is.
Kartın tuttuğu, bir çocuğu kendi rengini vermediği yerde bununla çizilir. Verilmedikçe `container` üzerinde okunan renktir: temanın `surface`'ında yoktur, orada her çocuk kendi varsayılanıyla, bir metin `textPrimary` ile çizilir; dolgulu bir kartta nötr rolün `onContainer`'ı; temanın `background`'unda `textPrimary`; bir rolün renginde temanın onunla eşlediği renk; hiçbir rolün olmayan bir dolguda da `textPrimary`: karttaki bir çizgi o zaman, kartın kendi kenarı gibi, onun bir payıdır.

> The hairline around the card. The theme's `divider` on a `CardVariant.Outlined` card, and where that card is given a fill that is no ground of the theme's, on which that line would not read, a share of what is written there: the edge a subtle button has. The other variants have none unless one is given here.
Kartın çevresindeki ince kenar. Bir `CardVariant.Outlined` kartta temanın `divider`'ıdır; o karta temanın zeminlerinden olmayan, o çizginin okunmayacağı bir dolgu verildiğinde ise orada yazılan rengin bir payıdır: Subtle düğmenin kenarı gibi. Öteki varyantların, burada verilmedikçe, ince kenarı yoktur.

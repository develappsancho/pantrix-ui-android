# components/elements/avatar/AvatarStyle.kt

> `PantrixAvatar`'s geometry: how large it is, what its corners are, and how much of it the initials or the icon take.
`PantrixAvatar`'ın geometrisi: ne kadar büyük olduğu, köşelerinin nasıl olduğu ve baş harflerin ya da ikonun onun ne kadarını kapladığı.

> An avatar is a circle 40dp across, as Material 3 has it beside a list's row. The initials are four tenths of it and the icon six: an icon fills its box less than a capital letter fills its line, and at these shares the two look alike.
Avatar, Material 3'ün bir liste satırının yanına koyduğu gibi, 40dp çapında bir dairedir. Baş harfler avatarın onda dördü, ikon onda altısıdır: bir ikon kutusunu, büyük bir harfin satırını doldurduğundan daha az doldurur ve bu paylarla ikisi birbirine benzer görünür.

> The two shares are fractions of the avatar and not sizes of their own, so an avatar given a size, a large one at the top of a profile or a small one in a comment, keeps its proportions without a second style.
İki pay kendi başına birer boyut değil, avatarın kesirleridir. Bu yüzden boyut verilen bir avatar, bir profilin tepesindeki büyük bir avatar ya da bir yorumdaki küçük bir avatar, ikinci bir stil gerekmeden oranlarını korur.

> None of them follows the density: an avatar is a row's identity, and a denser row does not make it smaller.
Hiçbiri yoğunluğa uymaz: avatar bir satırın kimliğidir ve daha sık bir satır onu küçültmez.

> The avatar's width and height.
Avatarın genişliği ve yüksekliği.

> The avatar's corners: the round end of the brand's shape scale, a circle, unless a brand or a theme asks for a step of it or a shape of its own.
Avatarın köşeleri: markanın şekil ölçeğinin yuvarlak ucu, bir daire. Bir marka ya da bir tema ölçeğin bir basamağını ya da kendi şeklini isterse o kullanılır.

> The height the initials are set in, as a fraction of the avatar's shorter side.
Baş harflerin yazıldığı yükseklik: avatarın kısa kenarının bir kesri.

> The icon's width and height, as a fraction of the avatar's shorter side.
İkonun genişliği ve yüksekliği: avatarın kısa kenarının bir kesri.

> The width of the edge drawn around an avatar whose `AvatarColors.border` gives it a colour: a picture on a fill of its own, as a logo on the card's ground, stands inside it. 1dp unless given.
`AvatarColors.border`'ın renk verdiği bir avatarın çevresine çizilen kenarın genişliği: kendi dolgusu olan bir resim, kartın zeminindeki bir logo gibi, onun içinde durur. Verilmedikçe 1dp.

> The weight the initials are set in: the theme's `label` weight unless given, as a brand whose marks are heavier gives it.
Baş harflerin yazıldığı kalınlık: verilmedikçe temanın `label` kalınlığı; işaretleri daha kalın olan bir markanın verdiği gibi.

> What `PantrixAvatar` is painted with, for an avatar that does not take its tone's colours: a colour that is set is used, and one that is left out stays the tone's.
Tonunun renklerini almayan bir avatar için `PantrixAvatar`'ın boyandığı renkler: verilen renk kullanılır, verilmeyen tonun renginde kalır.

> A fill given here that is one of the theme's own colours brings the colour the theme pairs with it for what is drawn on it, unless that is given too. A fill no role has does not: what reads on it is the caller's to give.
Burada verilen dolgu temanın kendi renklerinden biriyse, üstüne çizilenlerin rengi de ayrıca verilmediği sürece, temanın o dolguyla eşleştirdiği rengi getirir. Hiçbir rolde olmayan bir dolgu getirmez: üstünde okunan rengi çağıran verir.

> The fill under the initials or the icon, which a picture covers. The `color` of the tone's role.
Baş harflerin ya da ikonun altında duran ve bir resmin örttüğü dolgu. Tonun rolünün `color` rengi.

> The initials or the icon: the colour that reads on `container`. The `onColor` of the tone's role.
Baş harfler ya da ikon: `container` üstünde okunan renk. Tonun rolünün `onColor` rengi.

> The edge around the avatar, over its picture, `AvatarStyle.borderWidth` wide: none unless given.
Avatarın çevresindeki, resminin üstündeki kenar, `AvatarStyle.borderWidth` genişliğinde: verilmedikçe yok.

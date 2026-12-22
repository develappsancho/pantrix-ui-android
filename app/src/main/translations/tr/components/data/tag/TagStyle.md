# components/data/tag/TagStyle.kt

> How large a `PantrixTag` is: its height, the room around its words, its icon and dot, and its words' type.
Bir `PantrixTag`'in ne kadar büyük olduğu: yüksekliği, sözlerinin çevresindeki boşluk, ikonu ve noktası, sözlerinin yazısı.

> `Medium` is a tag in a list's row or a table's cell. `ExtraSmall` and `Small` stand beside a name, a count or a role in a line of their own, and `Large` stands alone, over a pane or beside a page's title.
`Medium` bir listenin satırındaki ya da bir tablonun hücresindeki etikettir. `ExtraSmall` ve `Small` kendi satırlarında bir adın, bir sayının ya da bir rolün yanında durur; `Large` tek başına, bir panelin üstünde ya da bir sayfanın başlığının yanında durur.

> The smallest tag: a state set in capitals beside a name.
En küçük etiket: bir adın yanında büyük harflerle yazılmış bir durum.

> A small tag: a role or a count beside a name.
Küçük bir etiket: bir adın yanında bir rol ya da bir sayı.

> The tag of a row or a cell: what a tag is unless told.
Bir satırın ya da hücrenin etiketi: başka söylenmedikçe bir etiket budur.

> A large tag, which stands alone over a pane or beside a page's title.
Bir panelin üstünde ya da bir sayfanın başlığının yanında tek başına duran büyük bir etiket.

> `PantrixTag`'s geometry: its corners, its edge, and a height, room, icon, dot and type for each `TagSize`.
`PantrixTag`'in geometrisi: köşeleri, kenarı ve her `TagSize` için bir yükseklik, boşluk, ikon, nokta ve yazı.

> A tag is lower than a chip, as a chip is pressed and a tag is read: a `TagSize.Medium` tag is 24dp. Its corners part it from a chip too.
Etiket bir chip'ten alçaktır, çünkü chip'e basılır, etiket okunur: `TagSize.Medium` bir etiket 24dp'dir. Köşeleri de onu chip'ten ayırır.

> Each size's height and room follow the density. The icon, the dot, the type, the edge and the corners do not.
Her boyutun yüksekliği ve boşluğu yoğunluğa uyar. İkon, nokta, yazı, kenar ve köşeler uymaz.

> The tag's corners: a step of the brand's shape scale, or a fixed shape.
Etiketin köşeleri: markanın şekil ölçeğinden bir adım, ya da sabit bir şekil.

> The width of the edge of `TagVariant.Outline`, and of an edge given in `TagColors`.
`TagVariant.Outline`'ın kenarının ve `TagColors`'ta verilen bir kenarın genişliği.

> `TagSize.ExtraSmall`'s geometry and type.
`TagSize.ExtraSmall`'ın geometrisi ve yazısı.

> `TagSize.Small`'s geometry and type.
`TagSize.Small`'ın geometrisi ve yazısı.

> `TagSize.Medium`'s geometry and type.
`TagSize.Medium`'un geometrisi ve yazısı.

> `TagSize.Large`'s geometry and type.
`TagSize.Large`'ın geometrisi ve yazısı.

> How the edge is broken into dashes: a solid edge unless given. A tag that marks what is not quite the real thing, a device that is an emulator, a draft, is drawn dashed where a design sets it apart so. Neither length follows the density, as a divider's dashes do not.
Kenarın nasıl kesiklere bölündüğü: verilmedikçe düz bir kenar. Tam olarak gerçeği olmayan bir şeyi, emülatör olan bir cihazı, bir taslağı işaretleyen etiket, bir tasarım onu böyle ayırdığında kesikli çizilir. Bir ayırıcının kesikleri gibi iki uzunluk da yoğunluğa uymaz.

> One `TagSize`'s geometry and type.
Bir `TagSize`'ın geometrisi ve yazısı.

> The height and the room around the words follow the density. The icon, the dot and the type do not.
Yükseklik ve sözlerin çevresindeki boşluk yoğunluğa uyar. İkon, nokta ve yazı uymaz.

> The least height of a tag. A larger type makes it taller.
Bir etiketin en az yüksekliği. Daha büyük bir yazı onu uzatır.

> The room between the tag's sides and what it holds.
Etiketin kenarlarıyla içindekiler arasındaki boşluk.

> Between the icon or the dot and the words.
İkon ya da nokta ile sözler arasında.

> The width and height of the icon: a step of the icon size scale, or a fixed size.
İkonun genişliği ve yüksekliği: ikon boyutu ölçeğinin bir adımı ya da sabit bir boyut.

> The width and height of the dot.
Noktanın genişliği ve yüksekliği.

> The step of the type scale the words are set in: `caption` at `TagSize.ExtraSmall` and `TagSize.Small`, `footnote` at `TagSize.Medium` and `label` at `TagSize.Large`, unless a brand or a theme gives another.
Sözlerin yazıldığı yazı ölçeğinin basamağı: bir marka ya da tema başkasını vermedikçe `TagSize.ExtraSmall`'da ve `TagSize.Small`'da `caption`, `TagSize.Medium`'da `footnote`, `TagSize.Large`'da `label`.

> The words' weight: their role's own unless given, as a brand whose tags are bold gives it.
Sözlerin kalınlığı: verilmedikçe rollerinin kendi kalınlığı; etiketleri kalın olan bir markanın verdiği gibi.

> What a `PantrixTag` is painted with, in place of its tone's colours: a colour that is set is used, and one that is left out stays the tone's.
Bir `PantrixTag`'in tonunun renkleri yerine boyandığı renkler: verilen bir renk kullanılır, bırakılan tonunki kalır.

> A `container` given here that is one of the theme's role colours brings the colour the theme pairs with it for the words, the icon and the dot, unless those are given too. A fill no role has does not: what reads on it is the caller's to give.
Burada verilen ve temanın rol renklerinden biri olan bir `container`, sözler, ikon ve nokta için temanın onunla eşlediği rengi getirir, onlar da verilmedikçe. Hiçbir rolün sahip olmadığı bir dolgu getirmez: onun üstünde neyin okunacağını vermek çağıranın işidir.

> The tag's fill. The role's `container` in `TagVariant.Soft`, its `color` in `TagVariant.Solid`, and none in `TagVariant.Outline`.
Etiketin dolgusu. `TagVariant.Soft`'ta rolün `container`'ı, `TagVariant.Solid`'de `color`'ı, `TagVariant.Outline`'da yok.

> The words and the icon: the colour that reads on `container`. The role's `onContainer` in `TagVariant.Soft`, its `onColor` in `TagVariant.Solid`, and its `color` in `TagVariant.Outline`, which reads on the theme's grounds. An outlined tag on a fill that is not the theme's ground is written in what is written there.
Sözler ve ikon: `container`'ın üstünde okunan renk. `TagVariant.Soft`'ta rolün `onContainer`'ı, `TagVariant.Solid`'de `onColor`'ı, `TagVariant.Outline`'da temanın zeminlerinde okunan `color`'ı. Temanın zemini olmayan bir dolgunun üstündeki çerçeveli etiket orada yazılan renkte yazılır.

> The tag's edge: that of `TagVariant.Outline`, in `content`. A tag of another variant has one where it is given here.
Etiketin kenarı: `TagVariant.Outline`'ınki, `content` renginde. Başka bir biçimdeki etiketin kenarı, burada verildiyse olur.

> The dot: the role's `color`, and on the role's full colour its `onColor`. On a fill that is not the theme's ground, an outlined tag's dot is in `content`.
Nokta: rolün `color`'ı, rolün dolu rengi üstünde ise onun `onColor`'ı. Temanın zemini olmayan bir dolgunun üstünde çerçeveli etiketin noktası `content` renginde.

# components/data/tag/TagStyle.kt

> `PantrixTag`'s geometry: a label small enough to stand inside a row without taking it over.
`PantrixTag`'in geometrisi: bir satırın içinde, onu ele geçirmeden duracak kadar küçük bir etiket.

> A tag is lower than a chip, as a chip is pressed and a tag is read: 24dp. Its corners part it from a chip too.
Etiket bir chip'ten alçaktır, çünkü chip'e basılır, etiket okunur: 24dp. Köşeleri de onu chip'ten ayırır.

> The height and the room around the words follow the density. The icon, the dot, the edge and the corners do not.
Yükseklik ve sözlerin çevresindeki boşluk yoğunluğa uyar. İkon, nokta, kenar ve köşeler uymaz.

> The tag's corners: a step of the brand's shape scale, or a fixed shape.
Etiketin köşeleri: markanın şekil ölçeğinden bir adım, ya da sabit bir şekil.

> The least height of a tag. A larger type makes it taller.
Bir etiketin en az yüksekliği. Daha büyük bir yazı onu uzatır.

> The room between the tag's sides and what it holds.
Etiketin kenarlarıyla içindekiler arasındaki boşluk.

> Between the icon or the dot and the words.
İkon ya da nokta ile sözler arasında.

> The width and height of the icon.
İkonun genişliği ve yüksekliği.

> The width of the edge of `TagVariant.Outline`, and of an edge given in `TagColors`.
`TagVariant.Outline`'ın kenarının ve `TagColors`'ta verilen bir kenarın genişliği.

> The width and height of the dot.
Noktanın genişliği ve yüksekliği.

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

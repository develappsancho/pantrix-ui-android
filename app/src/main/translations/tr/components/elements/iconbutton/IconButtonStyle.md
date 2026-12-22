# components/elements/iconbutton/IconButtonStyle.kt

> `PantrixIconButton`'s geometry: for each `ButtonSize`, how large the button is and how large its icon, apart from `ButtonStyle`, which a text button reads. A theme can so give its text buttons one look and its icon buttons another: a spinner smaller than an icon, a button narrower than a text button of its height. Its corners are the icon button's `shape`, fully round unless told.
`PantrixIconButton`'ın geometrisi: her `ButtonSize` için düğmenin ve ikonunun ne kadar büyük olduğu; bir metin düğmesinin okuduğu `ButtonStyle`'dan ayrı. Böylece bir tema metin düğmelerine bir görünüş, ikon düğmelerine başka bir görünüş verebilir: bir ikondan küçük bir dönen işaret, kendi yüksekliğindeki bir metin düğmesinden dar bir düğme. Köşeleri ikon düğmesinin `shape`'idir, söylenmedikçe tam yuvarlak.

> An icon button that stands in a row of text buttons, in a button group, a toolbar or a page's actions, takes their `ButtonStyle` instead, so that it is as tall as they are.
Metin düğmelerinden oluşan bir sırada, bir düğme grubunda, bir araç çubuğunda ya da bir sayfanın eylemlerinde duran bir ikon düğmesi, onlar kadar yüksek olsun diye bunun yerine onların `ButtonStyle`'ını alır.

> `ButtonSize.ExtraSmall`'s geometry: 24 wide, its icon the scale's `md`.
`ButtonSize.ExtraSmall`'ın geometrisi: 24 genişliğinde, ikonu ölçeğin `md`'si.

> `ButtonSize.Small`'s geometry: 32 wide, its icon the scale's `lg`.
`ButtonSize.Small`'ın geometrisi: 32 genişliğinde, ikonu ölçeğin `lg`'si.

> `ButtonSize.Medium`'s geometry: 40 wide, its icon the scale's `xl`.
`ButtonSize.Medium`'un geometrisi: 40 genişliğinde, ikonu ölçeğin `xl`'i.

> `ButtonSize.Large`'s geometry: 48 wide, its icon 28, past the scale's largest step.
`ButtonSize.Large`'ın geometrisi: 48 genişliğinde, ikonu ölçeğin en büyük adımının ötesinde 28.

> `ButtonSize.ExtraLarge`'s geometry: 56 wide, its icon 32, past the scale's largest step.
`ButtonSize.ExtraLarge`'ın geometrisi: 56 genişliğinde, ikonu ölçeğin en büyük adımının ötesinde 32.

> One `ButtonSize`'s geometry for an icon button: how large the button is, and how large its icon.
Bir ikon düğmesi için bir `ButtonSize`'ın geometrisi: düğmenin ve ikonunun ne kadar büyük olduğu.

> The button's width and height, which the density scales.
Düğmenin genişliği ve yüksekliği; yoğunluk bunları ölçekler.

> The icon's size: a step of the theme's icon size scale, or a fixed size. The density does not scale it, as it does not scale type.
İkonun boyutu: temanın ikon boyutu ölçeğinin bir adımı ya da sabit bir boyut. Yoğunluk yazıyı ölçeklemediği gibi bunu da ölçeklemez.

# components/elements/icon/Icon.kt

> An icon in one colour, the content colour of where it sits unless tinted, with an explicit decision about what a screen reader hears.
Tek renkli bir ikon: boyanmadıkça durduğu yerin içerik rengindedir ve ekran okuyucunun ne duyacağı açıkça seçilir.

> glyph, symbol, vector, image vector, pictogram
ikon, simge, sembol, vektör, piktogram

> An icon, `size` square and drawn in one colour: `tint`, or else the content colour of where it sits, such as a button's label colour. `contentDescription` names it for screen readers; pass null when a label beside it already says what it means, and the icon is hidden from them.
Bir ikon: kenarı `size` olan bir karedir ve tek renkle çizilir. Bu renk `tint`'tir, o verilmezse ikonun durduğu yerin içerik rengidir, örneğin bir düğmenin etiket rengi. `contentDescription` ekran okuyucu için ikonun adıdır. Yanındaki bir etiket ne anlama geldiğini zaten söylüyorsa null verilir ve ikon ekran okuyucudan gizlenir.

> the icon's picture: one of `PantrixIcons`, or a vector of the app's.
ikonun resmi: `PantrixIcons`'tan biri ya da uygulamanın bir vektörü.

> what a screen reader calls the icon, or null where a label beside it already says what it means, which hides it from them.
ekran okuyucunun ikona verdiği ad, ya da yanındaki bir etiket ne anlama geldiğini zaten söylüyorsa null; o zaman ikon ekran okuyuculardan gizlenir.

> the icon's modifier.
ikonun modifier'ı.

> the icon's width and height: the theme's `IconStyle` unless given, 24dp.
ikonun genişliği ve yüksekliği: verilmezse temanın `IconStyle`'ı, 24dp.

> the icon's colour, or else the content colour of where it sits.
ikonun rengi, yoksa durduğu yerin içerik rengi.

> the icon's automation key: the icon is `Icon_<tagKey>`. Without one it has no tag.
ikonun otomasyon anahtarı: ikon `Icon_<tagKey>`'dır. Anahtar yoksa etiketi olmaz.

> `PantrixIcon` from a bitmap, drawn at `size` and in one colour like the vector form.
Bir bitmap'ten `PantrixIcon`: vektör alan biçim gibi `size` boyutunda ve tek renkle çizilir.

> the icon's picture, a bitmap: it is tinted whole, so a shape of one colour on a clear ground.
ikonun resmi, bir bitmap: bütünüyle boyandığı için saydam bir zemin üstünde tek renkli bir şekil olmalı.

> the icon's width and height: the theme's `IconStyle` unless given.
ikonun genişliği ve yüksekliği: verilmezse temanın `IconStyle`'ı.

> `PantrixIcon` from any painter, drawn at `size` whatever the painter's own size, and in one colour.
Herhangi bir painter'dan `PantrixIcon`: painter'ın kendi boyutu ne olursa olsun `size` boyutunda ve tek renkle çizilir.

> the icon's picture, from any painter: it is tinted whole.
ikonun resmi, herhangi bir painter'dan: bütünüyle boyanır.

# samples/ShapesSamples.kt

> Ölçek
The scale

> Ölçeğin yedi şekli, temanın verdiği gibi: iki ucun arasında markanın beş adımı.
The scale's seven shapes, as the theme gives them: the brand's five steps between the two ends.

> "none"
"none"

> "xs"
"xs"

> "sm"
"sm"

> "md"
"md"

> "lg"
"lg"

> "xl"
"xl"

> "full"
"full"

> "Varsayılan"
"Default"

> "Sharp"
"Sharp"

> "Pill"
"Pill"

> "ShapeRole.Large"
"ShapeRole.Large"

> "ShapeSpec.Fixed"
"ShapeSpec.Fixed"

> "Ara"
"Search"

> "Yeni"
"New"

> Keskin ve hap
Sharp and pill

> Aynı üç bileşen üç ölçekle: kütüphanenin kendisi (`rememberPantrixShapes()`), `PantrixShapes.Sharp` ve `PantrixShapes.Pill`. Bileşenler bir şekil almadı: her biri stilinin söylediği adımı temanın ölçeğinden okur. Kart, metin alanı ve etiket bu yüzden markayla birlikte köşelerini değiştirir.
The same three components on three scales: the library's own (`rememberPantrixShapes()`), `PantrixShapes.Sharp` and `PantrixShapes.Pill`. The components were given no shape: each reads the step its style names from the theme's scale. That is why the card, the text field and the tag change their corners with the brand.

> Bir rolün ve sabit bir şeklin
A role's shape and a fixed one

> Uygulamanın kendi kutusu da ölçekten şekil alır. Bir `ShapeRole` adımın adıdır: `ShapeRole.Large.toShape()` en yakın temanın `lg`'sidir ve marka değişince o da değişir. Ölçeğe uymayan bir şekil `ShapeSpec.Fixed` ile verilir: burada köşeleri kesik bir bilet, her markada aynı. İkisi de bir `ShapeSpec`'tir: bir bileşenin stiline de böyle verilir.
The app's own box takes its shape from the scale too. A `ShapeRole` is a step's name: `ShapeRole.Large.toShape()` is the nearest theme's `lg`, and changes with the brand. A shape off the scale is given with `ShapeSpec.Fixed`: here a ticket with cut corners, the same on every brand. Both are a `ShapeSpec`: a component's style is given one the same way.

> Şekil ölçeği: köşelerin ne kadar yuvarlak olduğu, kareden tam yuvarlağa. Bir bileşenin stili bir şekil değil, ölçeğin bir adımını söyler (`ShapeRole`); adımın ne kadar yuvarlak olduğunu marka verir.
The shape scale: how round the corners are, from square to fully round. A component's style names not a shape but a step of the scale (`ShapeRole`); how round the step is, the brand gives.

> **Adımlar.** `xs` 2, `sm` 4, `md` 8, `lg` 12, `xl` 16dp; iki uç, `none` (kare) ve `full` (tam yuvarlak), her markada aynıdır. `PantrixTheme.shapes` en yakın temanın ölçeğidir.
**Steps.** `xs` 2, `sm` 4, `md` 8, `lg` 12, `xl` 16dp; the two ends, `none` (square) and `full` (fully round), are the same on every brand. `PantrixTheme.shapes` is the nearest theme's scale.

> **Hazır ölçekler.** `PantrixShapes.Sharp` her adımı kareler, `PantrixShapes.Pill` her adımı tam yuvarlak yapar. `rememberPantrixShapes()` kütüphanenin kendi ölçeğidir.
**Ready scales.** `PantrixShapes.Sharp` squares every step off, `PantrixShapes.Pill` makes every step fully round. `rememberPantrixShapes()` is the library's own scale.

> **Rol ve şekil.** `ShapeRole` ölçeğin bir adımıdır; `ShapeSpec.Fixed` ölçeğe uymayan tek bir şekildir. İkisi de bir `ShapeSpec`'tir ve `toShape()` onu en yakın temanın ölçeğinde bir `Shape`'e çevirir.
**Role and shape.** `ShapeRole` is a step of the scale; `ShapeSpec.Fixed` is a single shape off the scale. Both are a `ShapeSpec`, and `toShape()` turns it into a `Shape` on the nearest theme's scale.

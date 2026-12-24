# foundation/token/shape/PantrixShapes.kt

> The brand's corner radii, from square to fully round. A component style names a step through a `ShapeRole`, so the brand decides how round that step is: `Sharp` squares every step off, and `Pill` makes every step fully round.
Markanın köşe yarıçapları, kareden tam yuvarlağa. Bir bileşen stili bir adımı bir `ShapeRole` ile adlandırır; o adımın ne kadar yuvarlak olduğuna marka karar verir: `Sharp` her adımı kareler, `Pill` her adımı tam yuvarlak yapar.

> The two ends of the scale, `none` and `full`, are the same on every brand. They are not parameters, so neither a brand nor `copy` can move them.
Ölçeğin iki ucu, `none` ve `full`, her markada aynıdır. Parametre değildirler; onları ne bir marka ne de `copy` oynatabilir.

> The smallest rounding, 2dp by default: `ShapeRole.ExtraSmall`.
En küçük yuvarlaklık, varsayılanı 2dp: `ShapeRole.ExtraSmall`.

> 4dp by default: `ShapeRole.Small`.
Varsayılanı 4dp: `ShapeRole.Small`.

> 8dp by default: `ShapeRole.Medium`.
Varsayılanı 8dp: `ShapeRole.Medium`.

> 12dp by default: `ShapeRole.Large`.
Varsayılanı 12dp: `ShapeRole.Large`.

> 16dp by default: `ShapeRole.ExtraLarge`.
Varsayılanı 16dp: `ShapeRole.ExtraLarge`.

> Square corners, on every brand.
Kare köşeler, her markada.

> Fully round ends, on every brand: `ShapeRole.Full`, a button's shape.
Tam yuvarlak uçlar, her markada: `ShapeRole.Full`, bir düğmenin şekli.

> Every step squared off. `full` stays round, as it does on every brand.
Her adım karelenmiş. `full` her markada olduğu gibi yuvarlak kalır.

> Every step fully round — pill buttons, circular avatars.
Her adım tam yuvarlak: hap biçimli düğmeler, yuvarlak avatarlar.

> Pantrix's own shape scale, `PantrixShapes` with its defaults.
Pantrix'in kendi şekil ölçeği: varsayılanlarıyla `PantrixShapes`.

> The corner radii in effect, which `PantrixTheme` provides: what `PantrixTheme.shapes` reads. Outside a theme, Pantrix's own.
Geçerli köşe yarıçapları; `PantrixTheme` sağlar ve `PantrixTheme.shapes` bunları okur. Bir temanın dışında Pantrix'in kendileri.

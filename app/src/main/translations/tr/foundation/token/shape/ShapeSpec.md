# foundation/token/shape/ShapeSpec.kt

> A step of `PantrixShapes`, the brand's shape scale.
`PantrixShapes`'in, markanın şekil ölçeğinin bir adımı.

> A component preset stores the step rather than a concrete `Shape`, so one preset serves every brand: Pantrix's `lg` is its own, and so is the neutral brand's.
Bir bileşenin hazır ayarı somut bir `Shape` değil, adımı saklar; böylece tek bir hazır ayar her markaya yeter: Pantrix'in `lg`'si kendisinin, nötr markanınki de onunkidir.

> The brand's smallest rounding, `xs`: 2dp on Pantrix's own scale.
Markanın en küçük yuvarlaklığı, `xs`: Pantrix'in kendi ölçeğinde 2dp.

> The brand's `sm`: 4dp on Pantrix's own scale.
Markanın `sm`'i: Pantrix'in kendi ölçeğinde 4dp.

> The brand's `md`: 8dp on Pantrix's own scale.
Markanın `md`'si: Pantrix'in kendi ölçeğinde 8dp.

> The brand's `lg`: 12dp on Pantrix's own scale.
Markanın `lg`'si: Pantrix'in kendi ölçeğinde 12dp.

> The brand's largest rounding, `xl`: 16dp on Pantrix's own scale.
Markanın en büyük yuvarlaklığı, `xl`: Pantrix'in kendi ölçeğinde 16dp.

> Fully round ends, `full`, the same on every brand.
Tam yuvarlak uçlar, `full`: her markada aynı.

> The shape a component style asks for: a step of the brand's shape scale, or a fixed shape.
Bir bileşen stilinin istediği şekil: markanın şekil ölçeğinin bir adımı ya da sabit bir şekil.

> A component's preset uses a `ShapeRole`, because a preset serves every brand and the brand decides how round each step is. An app that wants a shape off the scale, such as a 10dp corner on its buttons only, gives `Fixed`.
Bir bileşenin hazır ayarı bir `ShapeRole` kullanır: bir hazır ayar her markaya hizmet eder ve her adımın ne kadar yuvarlak olduğuna marka karar verir. Ölçeğin dışında bir şekil isteyen bir uygulama, yalnızca kendi düğmelerinde 10dp'lik bir köşe gibi, `Fixed` verir.

> The concrete shape on `shapes`, the active brand's scale.
Etkin markanın ölçeği `shapes` üstündeki somut şekil.

> The shape, the same on every brand.
Şekil, her markada aynı.

> A shape that does not follow the brand's scale.
Markanın ölçeğine uymayan bir şekil.

> No shape. In a style used as an override it leaves the field to the style underneath. Presets never use it; resolved on its own it gives square corners.
Şekil yok. Ezme olarak kullanılan bir stilde alanı alttaki stile bırakır. Hazır ayarlar onu hiç kullanmaz; tek başına çözülünce kare köşeler verir.

# foundation/token/iconsize/IconSizeSpec.kt

> The size a component style asks for an icon at: a step of the theme's icon size scale, or a fixed size.
Bir bileşen stilinin bir ikonu istediği boyut: temanın ikon boyutu ölçeğinin bir adımı ya da sabit bir boyut.

> Presets use an `IconSizeRole`, because a preset serves every theme and the theme decides how large each step is. A size off the scale, such as the large icon of an empty state, is `Fixed`.
Hazır stiller bir `IconSizeRole` kullanır, çünkü bir hazır stil her temaya hizmet eder ve her adımın ne kadar büyük olduğuna tema karar verir. Ölçeğin dışındaki bir boyut, bir boş durumun büyük ikonu gibi, `Fixed`'dır.

> the icon size scale the step is read from.
adımın okunduğu ikon boyutu ölçeği.

> The concrete size on `sizes`, the theme's scale.
Temanın ölçeği olan `sizes` üzerindeki somut boyut.

> The size, the same in every theme.
Her temada aynı olan boyut.

> A size that does not follow the theme's scale.
Temanın ölçeğini izlemeyen bir boyut.

> No size. In a style used as an override it leaves the field to the style underneath. Presets never use it; resolved on its own it gives `Dp.Unspecified`.
Boyut yok. Üzerine yazan bir stilde alanı alttaki stile bırakır. Preset'ler onu hiç kullanmaz; tek başına çözüldüğünde `Dp.Unspecified` verir.

> A step of `PantrixIconSizes`, the theme's icon size scale.
Temanın ikon boyutu ölçeği olan `PantrixIconSizes`'ın bir adımı.

> A component preset stores the step rather than a concrete size, so one preset serves every theme: an app that draws its icons larger gives the theme a larger scale, and every component's icons follow it.
Bir bileşen preset'i somut bir boyut yerine adımı tutar; böylece tek bir preset her temaya hizmet eder: ikonlarını daha büyük çizen bir uygulama temaya daha büyük bir ölçek verir ve her bileşenin ikonları onu izler.

> The scale's smallest step, `xs`: 12dp on Pantrix's own scale.
Ölçeğin en küçük adımı, `xs`: Pantrix'in kendi ölçeğinde 12dp.

> The scale's `sm`: 14dp on Pantrix's own scale.
Ölçeğin `sm`'si: Pantrix'in kendi ölçeğinde 14dp.

> The scale's `md`: 16dp on Pantrix's own scale.
Ölçeğin `md`'si: Pantrix'in kendi ölçeğinde 16dp.

> The scale's `lg`: 20dp on Pantrix's own scale.
Ölçeğin `lg`'si: Pantrix'in kendi ölçeğinde 20dp.

> The scale's largest step, `xl`: 24dp on Pantrix's own scale.
Ölçeğin en büyük adımı, `xl`: Pantrix'in kendi ölçeğinde 24dp.

> This size, or `block`'s when this one is `IconSizeSpec.Unspecified`.
Bu boyut ya da bu `IconSizeSpec.Unspecified` olduğunda `block`'unki.

> the size to take in this one's place.
bunun yerine alınacak boyut.

> This size on the scale of the theme in effect.
Geçerli temanın ölçeğindeki bu boyut.

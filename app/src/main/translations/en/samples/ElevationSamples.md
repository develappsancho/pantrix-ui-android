# samples/ElevationSamples.kt

> Beş adım
Five steps

> Ölçeğin beş adımı: her kare bir adımın yükseltisinde bir `PantrixSurface`'tir.
The scale's five steps: each square is a `PantrixSurface` at one step's elevation.

> "none"
"none"

> "sm"
"sm"

> "md"
"md"

> "lg"
"lg"

> "xl"
"xl"

> "$name\n${elevation.value.toInt()}dp"
"$name\n${elevation.value.toInt()}dp"

> Kendi ölçeğin
Your own scale

> Aynı iki yüzey iki ölçekle. Yüzeyler yükseltilerini adıyla okur, `md` ve `xl`. Soldakiler kütüphanenin kendi ölçeğindedir (`rememberPantrixElevation()`); sağdaki tema adımları iki katına çıkarır ve yüzeyler daha belirgin ayrılır.
The same two surfaces on two scales. The surfaces read their elevation by name, `md` and `xl`. Those on the left are on the library's own scale (`rememberPantrixElevation()`); the theme on the right doubles the steps, and the surfaces stand out more.

> Yükselti ölçeği: bir yüzeyin altındakinden ne kadar ayrıldığı, gölgesiyle. Bir kart, bir menü, bir dialog bu ölçeğin bir adımında durur; uygulamanın kendi yüzeyi de adımını buradan alır.
The elevation scale: how far a surface stands out from what is under it, by its shadow. A card, a menu, a dialog stands at a step of this scale; the app's own surface takes its step from here too.

> **Adımlar.** `none` 0, `sm` 1, `md` 2, `lg` 4, `xl` 8dp. `PantrixTheme.elevation` en yakın temanın ölçeğidir.
**Steps.** `none` 0, `sm` 1, `md` 2, `lg` 4, `xl` 8dp. `PantrixTheme.elevation` is the nearest theme's scale.

> **Kendi ölçeğin.** `PantrixTheme(elevation = PantrixElevation(…))` adımları değiştirir; verilmeyen adım varsayılanındadır. `rememberPantrixElevation()` kütüphanenin kendi ölçeğidir.
**Your own scale.** `PantrixTheme(elevation = PantrixElevation(…))` changes the steps; a step not given keeps its default. `rememberPantrixElevation()` is the library's own scale.

> **Yoğunluk.** Yoğunluk gölgeleri ölçeklemez: sıkı bir ekran daha az havası olan bir ekrandır, gölgesi daha sığ olan değil.
**Density.** Density does not scale shadows: a compact screen is a screen with less air, not one with shallower shadows.

# samples/SpacingSamples.kt

> Yedi adım
Seven steps

> Ölçeğin yedi adımı, temanın verdiği gibi: her çubuk bir adımın genişliğindedir. Adımları bir yoğunluk ölçekler; "Yoğunluk" sayfasında sıkı ya da geniş bir temanın içinde aynı çubuklar kısalır ya da uzar.
The scale's seven steps, as the theme gives them: each bar is a step wide. A density scales the steps; on the "Density" page the same bars grow shorter or longer inside a compact or a spacious theme.

> "Kütüphanenin ölçeği"
"The library's scale"

> "Kendi ölçeğin"
"Your own scale"

> "İç boşluk ${spacing.lg.written()}, satır arası ${spacing.sm.written()}"
"Padding ${spacing.lg.written()}, line gap ${spacing.sm.written()}"

> "Aç"
"Open"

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

> "xxl"
"xxl"

> "${tenths / 10}dp"
"${tenths / 10}dp"

> "${tenths / 10}.${tenths % 10}dp"
"${tenths / 10}.${tenths % 10}dp"

> Kendi ölçeğin
Your own scale

> Aynı kart iki ölçekle. Kartın kendisi yalnızca ölçeğin adımlarını adıyla okur: iç boşluğu `lg`, satır arası `sm`, düğmesinin önü `md`. Soldaki kütüphanenin kendi ölçeğindedir (`rememberPantrixSpacing()`); sağdaki tema iki adımı değiştirir, `PantrixSpacing(sm = 12.dp, lg = 24.dp)`, ve kart başka bir şey yapmadan ferahlar.
The same card on two scales. The card itself reads only the scale's steps, by name: its padding is `lg`, the gap between its lines `sm`, the space before its button `md`. The left one is on the library's own scale (`rememberPantrixSpacing()`); the theme on the right changes two steps, `PantrixSpacing(sm = 12.dp, lg = 24.dp)`, and the card gets roomier without doing anything else.

> Boşluk ölçeği: bir ekranın aralıkları ve iç boşlukları bu yedi adımdan kurulur. Bileşenlerin kendi boşlukları stillerindedir; ölçek ekranın kendi düzeni içindir: bir kartın iç boşluğu, iki satırın arası, bir sütunun kenarı.
The spacing scale: a screen's gaps and paddings are built from these seven steps. The components' own spacing is in their styles; the scale is for the screen's own layout: a card's padding, the gap between two lines, a column's margin.

> **Adımlar.** `none` 0, `xs` 4, `sm` 8, `md` 12, `lg` 16, `xl` 24, `xxl` 32dp. `PantrixTheme.spacing` en yakın temanın ölçeğidir.
**Steps.** `none` 0, `xs` 4, `sm` 8, `md` 12, `lg` 16, `xl` 24, `xxl` 32dp. `PantrixTheme.spacing` is the nearest theme's scale.

> **Yoğunluk.** Tema ölçeği yoğunlukla çarpar (`scaled`): sıkı yoğunlukta her adım 0,85 katı, geniş yoğunlukta 1,15 katıdır; `none` sıfır kalır.
**Density.** The theme multiplies the scale by the density (`scaled`): at the compact density each step is 0.85 times, at the spacious density 1.15 times; `none` stays nought.

> **Kendi ölçeğin.** `PantrixTheme(spacing = PantrixSpacing(…))` adımların bir kısmını ya da hepsini değiştirir; verilmeyen adım varsayılanındadır. `rememberPantrixSpacing()` kütüphanenin kendi ölçeğidir.
**Your own scale.** `PantrixTheme(spacing = PantrixSpacing(…))` changes some of the steps or all of them; a step not given keeps its default. `rememberPantrixSpacing()` is the library's own scale.

# samples/IconSizesSamples.kt

> Beş adım
Five steps

> Ölçeğin beş adımı, temanın verdiği gibi: her ikon bir adımın boyutundadır. Boyutu verilmeyen bir ikon en büyük adımdadır, `xl`.
The scale's five steps, as the theme gives them: each icon is a step's size. An icon given no size is at the largest step, `xl`.

> "Kütüphanenin ölçeği"
"The library's scale"

> "Kendi ölçeğin"
"Your own scale"

> "Yeni"
"New"

> "Yıldızla"
"Star"

> "Adım"
"Step"

> "Sabit"
"Fixed"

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

> "${tenths / 10}dp"
"${tenths / 10}dp"

> "${tenths / 10}.${tenths % 10}dp"
"${tenths / 10}.${tenths % 10}dp"

> Kendi ölçeğin
Your own scale

> Aynı bileşenler iki ölçekle. Hiçbirine boyut verilmedi: ikon kendi stilinin adımında (`xl`), etiket `sm`'de, küçük ikon düğmesi `lg`'de çizilir. Soldaki kütüphanenin kendi ölçeğindedir (`rememberPantrixIconSizes()`); sağdaki tema üç adımı büyütür, `PantrixIconSizes(sm = 16.dp, lg = 24.dp, xl = 28.dp)`, ve bileşenler başka bir şey yapmadan büyür.
The same components on two scales. None of them is given a size: the icon is drawn at its style's step (`xl`), the tag at `sm`, the small icon button at `lg`. The one on the left is on the library's own scale (`rememberPantrixIconSizes()`); the theme on the right makes three steps larger, `PantrixIconSizes(sm = 16.dp, lg = 24.dp, xl = 28.dp)`, and the components grow without doing anything else.

> Adım ya da sabit
A step or a fixed size

> Bir stilin ikonu bir adımdır ya da sabit bir boyuttur. İlk etiketin stili ikonunu `md` adımında ister, ikincisi ölçeğin dışında 18dp'de; ekranın kendi ikonu `IconSizeRole.Large.toDp()` ile temanın `lg`'sini okur. Stilin vermediği boyut `IconSizeSpec.Unspecified`'dır: `takeOrElse` onun yerine bir başkasını koyar.
A style's icon is a step or a fixed size. The first tag's style asks for its icon at the `md` step, the second at 18dp, off the scale; the screen's own icon reads the theme's `lg` with `IconSizeRole.Large.toDp()`. A size the style does not give is `IconSizeSpec.Unspecified`: `takeOrElse` puts another in its place.

> İkon boyutu ölçeği: ikonlar bu beş adımda çizilir, bir ekranın kendi çizdikleri de bileşenlerin kendileri de. Bileşenler ikonlarını stillerindeki bir adımla (`IconSizeRole`) ister; tema ölçeği değiştirince hepsi onu izler.
The icon size scale: icons are drawn at these five steps, the ones a screen draws itself and the components' own. The components ask for their icons with a step in their styles (`IconSizeRole`); when the theme changes the scale, they all follow it.

> **Adımlar.** `xs` 12, `sm` 14, `md` 16, `lg` 20, `xl` 24dp. `PantrixTheme.iconSizes` en yakın temanın ölçeğidir; boyutu verilmeyen bir ikon `xl`'dedir.
**Steps.** `xs` 12, `sm` 14, `md` 16, `lg` 20, `xl` 24dp. `PantrixTheme.iconSizes` is the nearest theme's scale; an icon given no size is at `xl`.

> **Yoğunluk.** Yoğunluk ölçeği değiştirmez: ikon, yazı gibi, bir kontrolün söylediğinin parçasıdır; daha sıkı bir düzen isteyen daha küçük ikon istememiştir.
**Density.** The density does not change the scale: an icon, like type, is part of what a control says; somebody who asked for a tighter layout has not asked for smaller icons.

> **Adım ya da sabit.** Bir stilin ikonu bir adımdır (`IconSizeRole.Medium`) ya da ölçeğin dışında sabit bir boyuttur (`IconSizeSpec.Fixed(28.dp)`); `toDp()` onu en yakın temanın ölçeğinde okur.
**A step or a fixed size.** A style's icon is a step (`IconSizeRole.Medium`) or a fixed size off the scale (`IconSizeSpec.Fixed(28.dp)`); `toDp()` reads it on the nearest theme's scale.

> **Kendi ölçeğin.** `PantrixTheme(iconSizes = PantrixIconSizes(…))` adımların bir kısmını ya da hepsini değiştirir; verilmeyen adım varsayılanındadır. `rememberPantrixIconSizes()` kütüphanenin kendi ölçeğidir.
**Your own scale.** `PantrixTheme(iconSizes = PantrixIconSizes(…))` changes some of the steps or all of them; a step that is not given stays at its default. `rememberPantrixIconSizes()` is the library's own scale.

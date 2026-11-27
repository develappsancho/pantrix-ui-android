# foundation/token/density/PantrixDensity.kt

> Interface density: `Comfortable` unless the app gives `PantrixTheme` another. `Compact` suits pointer input, since a pointer can hit smaller targets, and `Spacious` a reader who wants more room around what is touched.
Arayüzün yoğunluğu: uygulama `PantrixTheme`'e başkasını vermedikçe `Comfortable`. `Compact` imleçle kullanıma uygundur, çünkü imleç daha küçük hedeflere isabet edebilir; `Spacious` ise dokunduğunun çevresinde daha çok yer isteyen bir okura.

> Less air, 0.85 of it: for pointer input, which hits smaller targets. A touch target never shrinks below Android's 48dp.
Daha az boşluk, 0,85'i: daha küçük hedeflere isabet eden imleçle kullanım için. Bir dokunma hedefi Android'in 48dp'sinin altına hiç inmez.

> The default: every style as it is.
Varsayılan: her stil olduğu gibi.

> More air, 1.15 of it, and touch targets as much larger.
Daha çok boşluk, 1,15'i; dokunma alanları da o kadar büyür.

> What the density multiplies a style's air by: its heights, paddings, gaps and margins. Strokes, borders and icon sizes stay as they are.
Yoğunluğun bir stilin havasını çarptığı sayı: yüksekliklerini, iç boşluklarını, aralıklarını ve kenar boşluklarını. Çizgi kalınlıkları, kenarlar ve ikon boyutları olduğu gibi kalır.

> The default density, `PantrixDensity.Comfortable`.
Varsayılan yoğunluk, `PantrixDensity.Comfortable`.

> The interface density in effect, which `PantrixTheme` provides: what `PantrixTheme.density` reads. Outside a theme, `PantrixDensity.Comfortable`.
Geçerli arayüz yoğunluğu; `PantrixTheme` sağlar ve `PantrixTheme.density` bunu okur. Bir temanın dışında `PantrixDensity.Comfortable`.

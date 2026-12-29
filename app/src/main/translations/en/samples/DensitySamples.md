# samples/DensitySamples.kt

> Üç yoğunluk
Three densities

> Aynı form üç yoğunlukta. Bir yoğunluk seç: içteki tema onu metin alanına, onay kutusuna, düğmelere ve aralarındaki boşluğa birlikte verir. Yazılar ve ikonlar aynı boyda kalır; değişen, aralarındaki havadır.
The same form at three densities. Choose a density: the inner theme gives it to the text field, the checkbox, the buttons and the space between them together. Text and icons stay the same size; what changes is the air between them.

> "${PantrixTheme.density.name}: ölçülerin %${(PantrixTheme.density.scale * 100).roundToInt()}'i"
"${PantrixTheme.density.name}: ${(PantrixTheme.density.scale * 100).roundToInt()}% of the measures"

> "E-posta"
"E-mail"

> "Beni hatırla"
"Remember me"

> "Giriş yap"
"Sign in"

> "Vazgeç"
"Cancel"

> "${PantrixTheme.density.name}\n${height.value.toInt()}dp"
"${PantrixTheme.density.name}\n${height.value.toInt()}dp"

> "Sıkı"
"Compact"

> "Rahat"
"Comfortable"

> "Ferah"
"Spacious"

> Kendi ölçün de
Your own measure too

> Uygulamanın kendi satırı da yoğunluğa uyar: yüksekliği 56dp'dir ve `scaledForDensity(PantrixTheme.density.scale)` onu en yakın temanın yoğunluğuyla çarpar. Ortadaki tema kütüphanenin varsayılanındadır (`rememberPantrixDensity()`); soldaki sıkı, sağdaki geniş.
The app's own row follows the density too: its height is 56dp, and `scaledForDensity(PantrixTheme.density.scale)` multiplies it by the nearest theme's density. The middle theme is at the library's default (`rememberPantrixDensity()`); the left one is compact, the right one spacious.

> Arayüzün yoğunluğu: bir ekranın ne kadar havası olduğu. Yoğunluk bileşenlerin yüksekliklerini, iç boşluklarını ve aralıklarını, temanın boşluk ölçeğini ve sayfa kenarlarını birlikte çarpar; çizgiler, kenarlar, ikonlar ve gölgeler olduğu gibi kalır.
The interface density: how much air a screen has. The density multiplies the components' heights, paddings and gaps, the theme's spacing scale and the page margins together; lines, borders, icons and shadows stay as they are.

> **Üç yoğunluk.** `Compact` 0,85, `Comfortable` 1, `Spacious` 1,15 kat (`scale`). Varsayılanı `Comfortable`'dır (`rememberPantrixDensity()`).
**Three densities.** `Compact` 0.85, `Comfortable` 1, `Spacious` 1.15 times (`scale`). The default is `Comfortable` (`rememberPantrixDensity()`).

> **Bir temanın tamamı.** `PantrixTheme(density = …)` yoğunluğu içindeki her şeye verir: bir ayarlar ekranı ya da bir veri tablosu sıkı, bir karşılama ekranı geniş olabilir. `PantrixTheme.density` en yakın temanınkidir.
**A whole theme.** `PantrixTheme(density = …)` gives the density to everything in it: a settings screen or a data table can be compact, a welcome screen spacious. `PantrixTheme.density` is the nearest theme's.

> **Dokunma alanı.** Geniş yoğunluk dokunma alanını büyütür, sıkı yoğunluk onu küçültmez.
**Touch target.** The spacious density enlarges the touch target; the compact density does not shrink it.

> **Kendi ölçün.** Uygulamanın kendi ölçüsü de yoğunlukla çarpılabilir: `scaledForDensity(scale)`.
**Your own measure.** The app's own measure can be multiplied by the density too: `scaledForDensity(scale)`.

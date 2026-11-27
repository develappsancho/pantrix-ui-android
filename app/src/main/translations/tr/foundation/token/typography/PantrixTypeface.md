# foundation/token/typography/PantrixTypeface.kt

> A typeface, as the font files it is made of.
Bir yazı tipi, onu oluşturan font dosyalarıyla.

> `rememberPantrixTypography(Brand)` is Pantrix's type scale in it, and `rememberPantrixFontFamily` its family alone. Android reads its files where they are asked for, from the first frame, and draws a character none of them has in the system's fonts: an Arabic letter, say.
`rememberPantrixTypography(Brand)` Pantrix'in yazı ölçeğini o yazı tipiyle verir, `rememberPantrixFontFamily` yalnızca ailesini. Android dosyalarını istendikleri yerde, ilk kareden okur; hiçbirinde olmayan bir karakteri, bir Arapça harf gibi, sistemin fontlarıyla çizer.

> Its fonts, each a file with its weight and its style. At least one.
Fontları: her biri ağırlığı ve stiliyle bir dosya. En az bir tane.

> Pantrix's own typeface, Plus Jakarta Sans, from the library's resources: what a theme draws in when it is given no typography.
Pantrix'in kendi yazı tipi, Plus Jakarta Sans, kütüphanenin kaynaklarından: tipografi verilmeyen bir temanın çizdiği yazı tipi.

> One font of a typeface: a file of an app's resources, and the weight and the style a family registers it for.
Bir yazı tipinin bir fontu: uygulamanın kaynaklarından bir dosya, ve bir ailenin onu kaydettiği ağırlık ile stil.

> It is what `Font(resId, weight, style)` of Compose's text takes, kept as a value: one list of fonts makes the family. A variable font is one file, given once for each weight it is to be drawn in.
Compose metninin `Font(resId, weight, style)` fonksiyonunun aldığı şeydir, bir değer olarak tutulur: tek bir font listesi aileyi kurar. Değişken bir font tek dosyadır ve çizileceği her ağırlık için bir kez verilir.

> The weight the file is drawn for.
Dosyanın çizildiği ağırlık.

> Upright or italic.
Dik ya da italik.

> Where on a variable font's axes the font is drawn. What `weight` and `style` say when nothing is given; a font with more axes, a width or an optical size, is given them here. Android applies them from API 26: `rememberPantrixFontFamily` says what is drawn below it.
Fontun, değişken bir fontun eksenlerinde nerede çizildiği. Verilmezse `weight` ve `style` ne diyorsa odur; başka eksenleri olan bir fonta (bir genişlik, bir optik boyut) onlar burada verilir. Android onları API 26'dan itibaren uygular: daha altında neyin çizildiğini `rememberPantrixFontFamily` söyler.

> The family of `typeface`: each of its fonts, read from its file.
`typeface`'in ailesi: fontlarının her biri, dosyasından okunmuş olarak.

> Android applies a variable font's axes from API 26. Below it, a file is drawn as it is, at its default weight, whatever weight it is registered for: a file given for several weights, a variable font, is then registered once, at `FontWeight.Normal`, and Android thickens it for a text of `FontWeight.SemiBold` and heavier, so that a heading still stands out. A lighter weight, or `FontWeight.Medium`, is drawn as the file's own there.
Android değişken bir fontun eksenlerini API 26'dan itibaren uygular. Daha altında bir dosya, hangi ağırlık için kaydedilmiş olursa olsun, olduğu gibi, kendi varsayılan ağırlığında çizilir: birkaç ağırlık için verilen bir dosya, değişken bir font, o zaman bir kez, `FontWeight.Normal` ile kaydedilir ve Android onu `FontWeight.SemiBold` ve daha kalın bir yazı için kalınlaştırır; böylece bir başlık yine öne çıkar. Daha ince bir ağırlık ya da `FontWeight.Medium` orada dosyanın kendi ağırlığıyla çizilir.

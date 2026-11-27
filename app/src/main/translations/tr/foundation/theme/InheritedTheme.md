# foundation/theme/InheritedTheme.kt

> Whether the theme around this call is dark, and whether the system is where no theme is around it: a theme inside a dark one is dark unless it is told otherwise, whatever the system is set to.
Bu çağrının çevresindeki tema koyu mu, çevresinde tema yoksa sistem koyu mu: koyu bir temanın içindeki tema, sistem ne derse desin, aksi söylenmedikçe koyudur.

> The value the theme around this call has, read from the local named first; where no theme is around the call, what the braces give. It is the default of a value a theme hands on as it was given: a theme inside another takes it from the one around it, and a theme that stands alone makes its own.
Bu çağrının çevresindeki temanın değeri, ilk yazılan local'dan okunur; çağrının çevresinde tema yoksa süslü parantezin verdiği. Bir temanın kendisine verildiği gibi aktardığı bir değerin varsayılanıdır: başka bir temanın içindeki tema onu çevresindekinden alır, tek başına duran bir tema kendisininkini kurar.

> What the theme around this call was given for the value named first, before that theme scaled it; where no theme is around the call, what the braces give. It is the default of the spacing, the layout measures and the conventions, which the theme inside scales by its own density.
Bu çağrının çevresindeki temaya, ilk yazılan değer için, tema onu ölçeklemeden önce verilen; çağrının çevresinde tema yoksa süslü parantezin verdiği. Boşlukların, düzen ölçülerinin ve kuralların varsayılanıdır: içteki tema bunları kendi yoğunluğuyla ölçekler.

> The strings of the theme around this call where its language is `locale`, and `locale`'s own where it is another or no theme is around it: strings an app gave its theme are kept inside it, and a theme given another language takes that language's.
Bu çağrının çevresindeki temanın dili `locale` ise o temanın metinleri; dili başkaysa ya da çevresinde tema yoksa `locale`'in kendi metinleri. Bir uygulamanın temasına verdiği metinler temanın içinde korunur, başka bir dil verilen tema ise o dilin metinlerini alır.

> The colours of the theme around this call where they are as dark as `darkTheme` asks. A theme inside another keeps its colours, a brand's among them, unless it is told to be dark in a light one or light in a dark one.
Bu çağrının çevresindeki temanın renkleri `darkTheme`'in istediği kadar koyuysa o renkler. Başka bir temanın içindeki tema, açık bir temada koyu ya da koyu bir temada açık olması söylenmedikçe renklerini korur. Bir markanın renkleri de buna dahildir.

> Told so, it takes the set of that kind from the preset the look around it is built on: a dark part of a brand's light theme is in the brand's dark colours. Where the look is built on no preset, and where no theme is around the call, the set is Pantrix's own.
Öyle söylenirse o türden seti, çevresindeki görünüşün üstüne kurulduğu preset'ten alır: bir markanın açık temasındaki koyu bölüm markanın koyu renklerindedir. Görünüş bir preset üstüne kurulmamışsa ya da çağrının çevresinde tema yoksa set Pantrix'in kendi setidir.

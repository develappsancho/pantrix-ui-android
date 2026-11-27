# components/elements/radiobutton/RadioStyle.kt

> `PantrixRadioButton`'s ring and the dot in it: how large each is, and how thick the ring.
`PantrixRadioButton`'ın halkası ve içindeki nokta: her birinin boyu ve halkanın kalınlığı.

> The ring is 20dp around a 10dp dot, as Android's own radio button has it.
Halka, Android'in kendi radyo düğmesindeki gibi, 10dp'lik bir noktanın çevresinde 20dp'dir.

> None of the three follows the density: a ring, its dot and its line are not air. The space between the ring and its label does, since it comes from the theme's spacing. A radio button's colours are not part of its style: they come from its state, and from `RadioColors` where a radio button has its own.
Üçü de yoğunlukla ölçeklenmez: halka, noktası ve çizgisi hava değildir. Halkayla etiketi arasındaki boşluk ölçeklenir, çünkü temanın boşluk ölçeğinden gelir. Radyo düğmesinin renkleri stilinin parçası değildir: durumundan gelir, kendi renkleri olan bir radyo düğmesinde `RadioColors`'tan da.

> The ring's width and height, its line included.
Halkanın genişliği ve yüksekliği, çizgisiyle birlikte.

> The width and height of the dot in a selected ring.
Seçili bir halkanın içindeki noktanın genişliği ve yüksekliği.

> How thick the ring's line is.
Halkanın çizgisinin kalınlığı.

> What `PantrixRadioButton` and the options of `PantrixRadioGroup` are painted with, for ones that do not take the theme's: a colour that is set is used, and one that is left out stays the theme's role.
Temanın renklerini almayanlar için `PantrixRadioButton`'ın ve `PantrixRadioGroup` seçeneklerinin boyandığı renkler: verilen renk kullanılır, verilmeyen temanın rolünde kalır.

> They are the colours of a radio button that can be selected and is not in error. A disabled one is drawn in the theme's disabled role and one in error in its danger role, whatever is given here.
Bunlar seçilebilen ve hatasız bir radyo düğmesinin renkleridir. Burada ne verilirse verilsin, devre dışı bir düğme temanın devre dışı rolüyle, hatalı bir düğme de temanın danger rolüyle çizilir.

> The ring and the dot of the option that is chosen. The theme's `primary`.
Seçilen seçeneğin halkası ve noktası. Temanın `primary` rengi.

> The ring of an option that is not. The theme's `borderStrong`: an empty ring is nothing but its line.
Seçili olmayan bir seçeneğin halkası. Temanın `borderStrong` rengi: boş bir halka çizgisinden ibarettir.

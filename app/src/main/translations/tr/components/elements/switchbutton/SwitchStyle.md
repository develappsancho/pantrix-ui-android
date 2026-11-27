# components/elements/switchbutton/SwitchStyle.kt

> `PantrixSwitchButton`'s track and its thumb: how large each is, the track's edge, and what the thumb looks like.
`PantrixSwitchButton`'ın izi ve başparmağı: her birinin ne kadar büyük olduğu, izin kenarı ve başparmağın görünüşü.

> The thumb has three sizes. It grows from off to on, and further while it is held, as Android's own switch has it: that change is the switch's own motion. A style that gives the three one size keeps the thumb as it is.
Başparmağın üç boyutu vardır. Kapalıdan açığa büyür, tutulurken daha da büyür, Android'in kendi anahtarındaki gibi: bu değişim anahtarın kendi hareketidir. Üçüne tek bir boyut veren bir stil başparmağı olduğu gibi tutar.

> The thumb sits in the middle of the track's round end, as far from the end as from the sides, at every size: the room around it is what the track's height leaves, and no value of its own.
Başparmak her boyutta izin yuvarlak ucunun ortasında durur: uca uzaklığı, yanlara uzaklığı kadardır. Çevresindeki boşluk izin boyunun bıraktığıdır, kendine ait bir değeri yoktur.

> `strokeWidth` is the edge of a track that is off, in the border colour, which marks where the control is at 3:1 against what it sits on, as Android's own switch draws it.
`strokeWidth` kapalı bir izin kenarıdır. Bu kenar, kenar rengindedir: o renk kontrolün yerini, durduğu zemine karşı 3:1 ile belli eder, Android'in kendi anahtarının çizdiği gibi.

> None of it follows the density: a track, its thumb and its edge are not air. The space between the track and its label does, since it comes from the theme's spacing. A switch's colours are not part of its style: they come from its state, and from `SwitchColors` where a switch has its own.
Bunların hiçbiri yoğunluğu izlemez: iz, başparmağı ve kenarı hava değildir. İz ile etiketi arasındaki boşluk ise izler, çünkü temanın boşluklarından gelir. Anahtarın renkleri stilinin parçası değildir: durumundan, kendi renkleri olan anahtarda da `SwitchColors`'tan gelir.

> The track's width, its edge included.
İzin eni, kenarı dahil.

> The track's height, its edge included. The track's ends are as round as it is tall.
İzin boyu, kenarı dahil. İzin uçları boyu kadar yuvarlaktır.

> The thumb's width and height while the switch is off.
Anahtar kapalıyken başparmağın eni ve boyu.

> The thumb's width and height while the switch is on.
Anahtar açıkken başparmağın eni ve boyu.

> The thumb's width and height while it is pressed or dragged.
Basılıyken ya da sürüklenirken başparmağın eni ve boyu.

> How thick the edge of a track that is off is. Zero draws none.
Kapalı bir izin kenarının kalınlığı. Sıfır verilirse kenar çizilmez.

> True keeps the thumb white whatever the theme and the state, standing out from its track by its shadow. False draws it in the border colour when off and in the colour paired with the track's fill when on, as Android's own switch has it. Null is unspecified.
True, tema ve durum ne olursa olsun başparmağı beyaz tutar; başparmak izinden gölgesiyle ayrılır. False, Android'in kendi anahtarındaki gibi, başparmağı kapalıyken kenar renginde, açıkken izin dolgusuyla eşlenen renkte çizer. Null belirtilmemiş demektir.

> How far the thumb stands above the track: the size of the shadow under it. Zero draws none.
Başparmağın izden ne kadar yüksekte durduğu: altındaki gölgenin boyutu. Sıfır verilirse gölge çizilmez.

> What `PantrixSwitchButton` is painted with, for a switch that does not take the theme's: a colour that is set is used, and one that is left out stays the theme's role.
Temanın renklerini almayan bir anahtarda `PantrixSwitchButton`'ın boyandığı renkler: verilen renk kullanılır, verilmeyen temanın rolünde kalır.

> They are the colours of a switch that can be turned. A disabled one is drawn in the theme's disabled roles whatever is given here. Between off and on the track and the thumb turn from one colour to the other as the thumb moves.
Bunlar çevrilebilen bir anahtarın renkleridir. Devre dışı bir anahtar, burada ne verilirse verilsin temanın devre dışı rolleriyle çizilir. Kapalı ile açık arasında, başparmak ilerledikçe iz ve başparmak bir renkten ötekine döner.

> A track given here that is one of the theme's own colours brings the thumb the theme pairs with it, unless the thumb is given too or the style keeps it light. A track no role has does not: the thumb on it is the caller's to give.
Burada verilen iz rengi temanın kendi renklerinden biriyse, temanın o renkle eşlediği başparmak rengini de getirir. Başparmak rengi de verilmişse ya da stil başparmağı açık renkli tutuyorsa getirmez. Hiçbir rolde olmayan bir iz rengi de getirmez: o izin üstündeki başparmağın rengini çağıran verir.

> The track's fill when the switch is on. The theme's `primary`.
Anahtar açıkken izin dolgusu. Verilmezse temanın `primary` rengidir.

> The thumb when the switch is on: the colour that stands out on `checkedTrack`. The primary role's `onColor`, or white where the style keeps the thumb light.
Anahtar açıkken başparmak: `checkedTrack` üstünde belirgin duran renk. Verilmezse primary rolünün `onColor`'ıdır, stil başparmağı açık renkli tutuyorsa beyazdır.

> The track's fill when the switch is off. A tint of the theme's `borderStrong`.
Anahtar kapalıyken izin dolgusu. Verilmezse temanın `borderStrong` renginin soluk bir tonudur.

> The thumb when the switch is off: the colour that stands out on `uncheckedTrack`. The theme's `borderStrong`, or white where the style keeps the thumb light.
Anahtar kapalıyken başparmak: `uncheckedTrack` üstünde belirgin duran renk. Verilmezse temanın `borderStrong` rengidir, stil başparmağı açık renkli tutuyorsa beyazdır.

> The edge of a track that is off, where the style draws one. The theme's `borderStrong`: a switch that is off is seen by its edge and its thumb.
Stil bir kenar çiziyorsa, kapalı bir izin kenarı. Verilmezse temanın `borderStrong` rengidir: kapalı bir anahtar, kenarı ve başparmağıyla görülür.

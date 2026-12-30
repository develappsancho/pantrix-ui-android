# components/container/listdetail/ListDetailScaffoldStyle.kt

> `PantrixListDetailScaffold`'s geometry: how wide the list and the extra pane are beside the detail, how narrow a drag of the handle may make the list and the detail, and the handle itself.
`PantrixListDetailScaffold`'un ölçüleri: liste ve ekstra panel ayrıntının yanında ne kadar geniştir, tutamacı sürüklemek listeyi ve ayrıntıyı en çok ne kadar daraltabilir, ve tutamacın kendisi.

> The gap between the panes follows density, as the layout's gutter it is by default does; the widths and the handle do not. The panes' colours are not part of the style: each pane is drawn by the app, on what it puts in it.
Paneller arasındaki boşluk, varsayılanı olan düzenin sütun arası gibi yoğunluğa uyar; genişlikler ve tutamaç uymaz. Panellerin renkleri stilin parçası değildir: her paneli, içine koyduğuyla uygulama çizer.

> How wide the list is beside the detail until its handle is dragged: 360dp, a phone's width.
Tutamacı sürüklenene kadar listenin ayrıntının yanındaki genişliği: bir telefonun genişliği, 360dp.

> The narrowest a drag of the handle makes the list.
Tutamacı sürüklemenin listeyi en çok daraltabildiği genişlik.

> The narrowest the detail is let be beside the list: a drag of the handle stops where the detail would be narrower, and so does a list width set on the state.
Ayrıntının listenin yanında en çok daralabildiği genişlik: tutamacın sürüklenmesi ayrıntının daha dar kalacağı yerde durur, durumda ayarlanan bir liste genişliği de.

> How wide the extra pane is beside the detail, where there is room for three panes.
Üç panele yer olduğunda ekstra panelin ayrıntının yanındaki genişliği.

> Between the panes. Unspecified in the preset: the layout's gutter, `PantrixTheme.layout.gutter`, which grows with the window. A brand whose panes meet edge to edge, with a line of their own between them, gives 0dp.
Paneller arasında. Hazır ayarda belirtilmez: düzenin pencereyle büyüyen sütun arası, `PantrixTheme.layout.gutter`. Panelleri kenar kenara buluşan, aralarında kendi çizgisi olan bir marka 0dp verir.

> The mark a resizable list's handle draws in the gap: a short upright bar.
Genişliği değişebilen bir listenin tutamacının boşlukta çizdiği işaret: kısa, dik bir çubuk.

> How tall the handle's upright bar is: `handleWidth` is how thick it is.
Tutamacın dik çubuğunun ne kadar uzun olduğu: ne kadar kalın olduğu `handleWidth`'tir.

> How wide the strip is that a finger, a stylus or a mouse catches the handle by, centred on the gap and over the panes' edges where the gap is narrower: Android's touch target, 48dp.
Bir parmağın, bir kalemin ya da bir farenin tutamacı yakaladığı şeridin genişliği; boşluğun ortasında durur, boşluk daha darsa panellerin kenarlarının üstüne taşar: Android'in dokunma hedefi, 48dp.

> The narrowest width class of the scaffold's room the list and the detail stand side by side in, where the room keeps both at their least: Expanded unless told. A list a tablet's Medium window keeps beside its detail gives Medium, and one that is to stand alone up to a wide window gives Large. A fold in the room stands the two side by side in a narrower one all the same, and the extra pane stands beside them from Large on at the earliest.
İskelenin yerinin, liste ile ayrıntının yan yana durduğu en dar genişlik sınıfı, yer ikisini de en dar hâllerinde tutuyorsa: söylenmedikçe Expanded. Bir tabletin Medium penceresinin de ayrıntısının yanında tuttuğu bir liste Medium, geniş bir pencereye kadar tek başına duracak bir liste Large verir. Yerin içindeki bir kat yeri daha dar bir yerde de ikisini yan yana koyar, ekstra panel de en erken Large'dan itibaren onların yanında durur.

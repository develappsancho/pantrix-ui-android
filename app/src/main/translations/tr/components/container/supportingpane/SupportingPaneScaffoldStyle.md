# components/container/supportingpane/SupportingPaneScaffoldStyle.kt

> `PantrixSupportingPaneScaffold`'s geometry: how wide the supporting pane is beside the main content, how narrow a drag of the handle may make it and the main content, and the handle itself.
`PantrixSupportingPaneScaffold`'un ölçüleri: destek panelinin ana içeriğin yanında ne kadar geniş olduğu, tutamacın sürüklenmesinin onu ve ana içeriği en çok ne kadar daraltabileceği ve tutamacın kendisi.

> The gap between the panes follows density, as the layout's gutter it is by default does; the widths and the handle do not. The panes' colours are not part of the style: each pane is drawn by the app, on what it puts in it. Where the supporting pane is shown in a sheet, the sheet's own style draws it.
Paneller arasındaki boşluk, varsayılanı olan yerleşimin oluğu gibi yoğunluğa uyar; genişlikler ve tutamaç uymaz. Panellerin renkleri stilin parçası değildir: her paneli, içine koyduğunun üstünde uygulama çizer. Destek paneli bir sheet'te gösterildiğinde onu sheet'in kendi stili çizer.

> How wide the supporting pane is beside the main content until its handle is dragged, and the side sheet it is shown in where there is no room beside: 360dp, a phone's width.
Destek panelinin, tutamacı sürüklenene kadar ana içeriğin yanında ve yanında yer yokken gösterildiği yan sheet'te ne kadar geniş olduğu: bir telefonun genişliği, 360dp.

> The narrowest a drag of the handle makes the supporting pane.
Tutamacın sürüklenmesinin destek panelini en çok daraltabileceği genişlik.

> The narrowest the main content is let be beside the supporting pane: a drag of the handle stops where it would be narrower, and a room too narrow for both at their narrowest shows the supporting pane over the main content.
Ana içeriğin destek panelinin yanında en çok ne kadar daralabileceği: tutamacın sürüklenmesi ana içerik daha dar kalacağı yerde durur, ikisinin en dar hâline de yetmeyen bir yer destek panelini ana içeriğin üstünde gösterir.

> Between the panes. Unspecified in the preset: the layout's gutter, `PantrixTheme.layout.gutter`, which grows with the window. A brand whose panes meet edge to edge, with a line of their own between them, gives 0dp.
Paneller arasında. Hazır ayarda belirtilmemiştir: pencereyle büyüyen yerleşim oluğu, `PantrixTheme.layout.gutter`. Panelleri kenar kenara birleşen, aralarında kendi çizgisi olan bir marka 0dp verir.

> The mark a resizable supporting pane's handle draws in the gap: a short upright bar.
Genişliği değişebilen bir destek panelinin tutamacının boşlukta çizdiği işaret: kısa, dik bir çubuk.

> How tall the handle's upright bar is: `handleWidth` is how thick it is.
Tutamacın dik çubuğunun ne kadar uzun olduğu: ne kadar kalın olduğu `handleWidth`'tir.

> How wide the strip is that a finger, a stylus or a mouse catches the handle by, centred on the gap and over the panes' edges where the gap is narrower: Android's touch target, 48dp.
Bir parmağın, bir kalemin ya da bir farenin tutamacı yakaladığı şeridin genişliği; boşluğun ortasında durur, boşluk daha darsa panellerin kenarlarının üstüne taşar: Android'in dokunma hedefi, 48dp.

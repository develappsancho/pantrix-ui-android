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

> Which side of the main content the supporting pane stands at: the end, the right in a language read from the left, unless told. A list of what the main content shows, as a chat's conversations, stands at the start. The pane's side sheet comes from that side too, and in the main content's place it slides in from there.
Destek panelinin ana içeriğin hangi yanında durduğu: söylenmedikçe sonda, soldan okunan bir dilde sağda. Ana içeriğin gösterdiklerinin bir listesi, bir sohbetin konuşmaları gibi, başta durur. Panelin yan sheet'i de o yandan gelir, ana içeriğin yerinde de oradan kayarak girer.

> The narrowest width class of the scaffold's room the supporting pane stands beside the main content in, where the room keeps both at their least: Expanded unless told. A pane a tablet's Medium window keeps beside its main content gives Medium, and one that is to stay over it up to a wide window gives Large. A fold that divides the room stands it beside in a narrower one all the same.
İskelenin yerinin, destek panelinin ana içeriğin yanında durduğu en dar genişlik sınıfı, yer ikisini de en darlarında tuttuğu sürece: söylenmedikçe Expanded. Bir tabletin Medium penceresinin ana içeriğinin yanında tuttuğu bir panel Medium, geniş bir pencereye kadar onun üstünde kalacak bir panel Large verir. Yeri bölen bir kat yeri onu daha dar bir yerde de yanına koyar.

> Which side of the main content a `PantrixSupportingPaneScaffold`'s supporting pane stands at.
Bir `PantrixSupportingPaneScaffold`'un destek panelinin ana içeriğin hangi yanında durduğu.

> Before the main content: the left, and the right in a language read from the right.
Ana içeriğin önünde: solda, sağdan okunan bir dilde sağda.

> After the main content: the right, and the left in a language read from the right.
Ana içeriğin arkasında: sağda, sağdan okunan bir dilde solda.

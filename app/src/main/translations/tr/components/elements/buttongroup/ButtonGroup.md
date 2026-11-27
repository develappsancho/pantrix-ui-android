# components/elements/buttongroup/ButtonGroup.kt

> A few actions of the same rank as one control: attached, with one shape and one edge, or set apart, in a row or a column.
Aynı önemde birkaç eylem tek bir kontrol olarak: bitişik, tek şekil ve tek kenarla, ya da ayrık, bir satırda ya da bir sütunda.

> toolbar, button bar, split button, stepper, attached buttons, action group
düğme grubu, araç çubuğu, bölünmüş düğme, sayaç, bitişik düğmeler, eylem grubu

> A group of buttons: a few actions of the same rank, drawn as one control or set apart at one distance.
Bir düğme grubu: aynı önemde birkaç eylem, tek bir kontrol olarak çizilmiş ya da aralarında aynı boşlukla ayrı duran.

> Attached, which it is unless told otherwise, the buttons touch: the group has one shape, of which each button keeps the corners at its own end, one edge around it where its colours have one, and a line between each two buttons. Apart, they are the same buttons a gap from each other, each with its own shape and edge, as the actions under a dialog are.
Bitişikken, ki aksi söylenmedikçe öyledir, düğmeler birbirine değer: grubun tek bir şekli vardır ve her düğme bu şeklin kendi ucundaki köşelerini taşır. Renklerinde kenar varsa grubun çevresinde tek bir kenar vardır. Her iki düğmenin arasında da bir çizgi durur. Ayrıkken aynı düğmeler aralarında bir boşlukla, her biri kendi şekli ve kenarıyla durur: bir dialog'un altındaki eylemler gibi.

> Each button is a button like any other: it is one stop for Tab, says its own name and role to a screen reader, shows its own focus ring, and reports its own press, as a `Button` or an `IconButton` event. The group reports nothing and chooses nothing: no button stays selected. For a choice of one among several, where one stays chosen, use a segment button, which says which one is.
Her düğme, herhangi bir düğme gibi bir düğmedir: Tab için bir duraktır, ekran okuyucuya kendi adını ve rolünü söyler, kendi odak halkasını gösterir ve kendi basışını bir `Button` ya da `IconButton` olayı olarak bildirir. Grup hiçbir şey bildirmez ve hiçbir şey seçmez: hiçbir düğme seçili kalmaz. Birkaç seçenekten birinin seçili kaldığı bir seçim için segment düğmesi kullanılır: hangisinin seçili olduğunu o söyler.

> In a row the buttons are as wide as what they say. In a room too narrow for that the short ones stay whole and the long ones share what is left; with `equalWidth` they all share the width the group is given. In a column they are all as wide as the widest of them.
Satırda düğmeler söyledikleri kadar geniştir. Buna yetmeyecek kadar dar bir yerde kısa olanlar bütün kalır, uzun olanlar kalan yeri paylaşır. `equalWidth` ile hepsi gruba verilen genişliği paylaşır. Sütunda hepsi en geniş olan kadar geniştir.

> An attached group keeps the theme's touch target around itself, and each of its buttons is at least as long as that along the group: beside its neighbours, a button has no room of its own to be reached in.
Bitişik grup temanın dokunma hedefini kendi çevresinde ayırır ve düğmelerinin her biri grup boyunca en az o kadar uzundur: komşularının yanında bir düğmenin, kendisine ulaşılacak ayrı bir yeri yoktur.

> the buttons, in order. An empty list draws nothing.
Düğmeler, sırasıyla. Boş liste hiçbir şey çizmez.

> the group's modifier, outside the touch target an attached group reserves.
Grubun modifier'ı. Bitişik bir grubun ayırdığı dokunma hedefinin dışında kalır.

> the variant of every button that has none of its own.
Kendi varyantı olmayan her düğmenin varyantı.

> the size of every button, so that they line up.
Bütün düğmelerin boyutu: böylece hepsi aynı hizada durur.

> `Orientation.Horizontal` for a row, `Orientation.Vertical` for a column of actions.
Bir satır için `Orientation.Horizontal`, eylemlerden bir sütun için `Orientation.Vertical`.

> true draws the buttons as one control. False sets them the style's gap apart.
Düğmeler true ile tek bir kontrol olarak çizilir, false ile stilin boşluğu kadar arayla durur.

> true gives every button of a row the same share of the width the group is given; in a room without an end, the width of the widest. A column's buttons are as wide as each other whatever this says.
Bir satırın her düğmesine true ile gruba verilen genişlikten eşit pay düşer. Sonu olmayan bir yerde her düğme en geniş olanın genişliğini alır. Bir sütunun düğmeleri, bu ne derse desin, birbiriyle aynı genişliktedir.

> false disables every button.
Bütün düğmeler false ile devre dışı kalır.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change. The buttons keep the button's own style for their sizes.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir. Düğmeler boyutlarını yine düğmenin kendi stilinden alır.

> the group's shape: attached, the shape of the whole group; apart, of each button.
Grubun şekli: bitişikken grubun bütününün, ayrıkken her düğmenin şekli.

> what the buttons are painted with, each one that has neither colours nor a variant of its own. Attached, the border's colour is the group's one edge, and the colour of the lines between the buttons.
Düğmelerin boyandığı renkler: kendi renkleri de kendi varyantı da olmayan her düğme için. Bitişikken kenarın rengi, grubun tek kenarının ve düğmelerin arasındaki çizgilerin rengidir.

> the group's automation key: the group is `ButtonGroup_<tagKey>`, and its buttons are named inside it, `ButtonGroup_<tagKey>.Button_<key>`, so that two groups with the same actions are told apart.
Grubun otomasyon anahtarı: grup `ButtonGroup_<tagKey>` etiketini taşır ve düğmeleri onun içinde adlandırılır, `ButtonGroup_<tagKey>.Button_<key>`. Böylece aynı eylemleri taşıyan iki grup birbirinden ayırt edilir.

> One button of `PantrixButtonGroup`: what it says, what it does, and a key for automation.
`PantrixButtonGroup`'un bir düğmesi: ne söylediği, ne yaptığı ve otomasyon için bir anahtar.

> It is a label, with or without an icon before it, or it is an icon alone, which then has to be told what it does: each has its own constructor.
Ya bir etikettir, önünde bir ikonla ya da ikonsuz, ya da yalnızca bir ikondur ve o zaman ne yaptığının ayrıca söylenmesi gerekir: her birinin kendi kurucusu vardır.

> The label, or null for a button that is an icon alone.
Etiket. Yalnızca ikon olan düğme için null.

> Before the label, in the label's colour, or the whole of a button without a label. Null for none.
Etiketin önünde, etiketin renginde durur ya da etiketsiz bir düğmenin tamamıdır. İkon yoksa null.

> What a screen reader says for the button: the name of an icon alone, "More" and not what the icon looks like, and for a button with a label, what is read in place of the label where the label does not say what the button does, as a "+" does not. Null for a button named by its label.
Ekran okuyucunun düğme için söylediği. Yalnızca ikon olan düğmede adıdır: ikonun neye benzediği değil, "Daha fazla". Etiketli düğmede, etiket düğmenin ne yaptığını söylemiyorsa, bir "+" gibi, etiketin yerine okunandır. Adını etiketinden alan düğme için null.

> Called when the button is pressed.
Düğmeye basılınca çağrılır.

> Whether the button can be pressed.
Düğmeye basılıp basılamadığı.

> Whether the button shows a spinner in place of its icon and takes no press, while what it began is under way. A button that is an icon alone has none.
Düğmenin, başlattığı iş sürerken ikonunun yerine bir spinner gösterip göstermediği. Spinner gösterirken basış almaz. Yalnızca ikon olan düğmede spinner yoktur.

> The button's own variant, in place of the group's: the one action of a group that deletes.
Düğmenin, grubun varyantı yerine geçen kendi varyantı: bir grubun silen tek eylemi için.

> The button's own colours, in place of the group's and of its own variant's.
Düğmenin kendi renkleri: grubun renklerinin ve kendi varyantının renklerinin yerine geçer.

> The button's automation key, the same in every language: the button is `Button_<tagKey>` or `IconButton_<tagKey>`, or `Button_<index>` and `IconButton_<index>` without one, inside the tag of a group that has a key: `ButtonGroup_clipboard.Button_copy`.
Düğmenin otomasyon anahtarı, her dilde aynıdır: düğme `Button_<tagKey>` ya da `IconButton_<tagKey>`, anahtar verilmezse `Button_<index>` ya da `IconButton_<index>` olur ve anahtarı olan bir grubun etiketinin içinde durur: `ButtonGroup_clipboard.Button_copy`.

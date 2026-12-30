# samples/ButtonGroupSamples.kt

> Bitişik bir araç çubuğu
An attached toolbar

> En az yazılan hâli: bir düğme listesi. Grup bitişiktir ve varyantı `Outline`'dır: çevresinde tek kenar, düğmelerin arasında birer çizgi vardır, köşeler yalnızca grubun iki ucundadır.
Its shortest form: a list of buttons. The group is attached and its variant is `Outline`: there is one edge around it and a line between each two buttons, and the corners are only at the group's two ends.

> İlk düğmenin etiketinin önünde bir ikon var; sonuncusu yalnızca bir ikondur ve ne yaptığını `contentDescription` ile söyler. Her düğme kendi başına bir düğmedir: Tab her birinde durur, ekran okuyucu her birinin adını söyler. Bir düğmeye bas: alttaki satır son eylemi söyler.
The first button has an icon before its label; the last is an icon alone and says what it does with `contentDescription`. Each button is a button in its own right: Tab stops at each of them, and a screen reader says the name of each. Press a button: the line below names the last action.

> "Kopyala"
"Copy"

> "Yapıştır"
"Paste"

> "Diğer eylemler"
"More actions"

> "Son eylem: $it"
"Last action: $it"

> "Henüz bir eyleme basılmadı"
"No action pressed yet"

> "Azalt"
"Decrease"

> "Artır"
"Increase"

> "$count adet"
"Quantity: $count"

> "A-"
"A-"

> "Yazıyı küçült"
"Make text smaller"

> "A+"
"A+"

> "Yazıyı büyüt"
"Make text larger"

> "Yazı boyutu: %$percent"
"Text size: $percent%"

> "Önceki"
"Previous"

> "Sonraki"
"Next"

> "Kes"
"Cut"

> "Yeniden adlandır"
"Rename"

> "Çoğalt"
"Duplicate"

> "Sil"
"Delete"

> "Vazgeç"
"Cancel"

> "Kaydet"
"Save"

> "Kaydetmeden çık ve taslağı sil"
"Exit without saving and delete the draft"

> "Onayla"
"Approve"

> "Tümünü onayla"
"Approve all"

> "Koleksiyona ekle"
"Add to collection"

> "Paylaş"
"Share"

> "Düzenle"
"Edit"

> "Öne çıkar"
"Feature"

> "Yazdır"
"Print"

> "Dışa aktar"
"Export"

> "Geri"
"Back"

> "İleri"
"Forward"

> "Geri al"
"Undo"

> "Yinele"
"Redo"

> Yalnızca ikonlardan bir sayaç
A stepper of icons alone

> Yalnızca ikonlardan oluşan bir sayaç, `Soft` varyantında. Yalnızca ikon olan düğme `GroupButton`'ın ikinci kurucusuyla yazılır ve `contentDescription` orada zorunludur: bir düğme hiçbir zaman süs değildir.
A stepper made of icons alone, in the `Soft` variant. A button that is an icon alone is written with the second constructor of `GroupButton`, and there `contentDescription` is required: a button is never decoration.

> `enabled` her düğmede ayrı verilir: alt sınırda eksi düğmesi basılamaz, artı basılır.
`enabled` is given to each button separately: at the lower limit the minus button cannot be pressed, and the plus button can.

> Açıklamasıyla okunan etiketler
Labels read by their description

> Yazı boyutunu değiştiren iki düğme. Etiketleri "A-" ve "A+": görene yeter, ama ekran okuyucuda bir anlam taşımaz. Bu yüzden her birinin bir `contentDescription`'ı vardır ve okuyucu etiketi değil yalnızca açıklamayı okur: "Yazıyı küçült", "Yazıyı büyüt".
Two buttons that change the text size. Their labels are "A-" and "A+": enough for someone who sees them, but they mean nothing in a screen reader. So each has a `contentDescription`, and the screen reader reads the description alone, not the label: "Make text smaller", "Make text larger".

> Varyantlar
Variants

> `variant` kendi varyantı olmayan her düğmenin varyantıdır; verilmezse `Outline`. Kenarı olan varyantlarda, `Outline` ve `Subtle`'da, grubun çevresinde tek bir kenar vardır ve aradaki çizgiler o renktedir. Kenarı olmayanlarda yalnızca düğmelerin arasındaki çizgiler çizilir.
`variant` is the variant of every button that has none of its own; when it is not given, it is `Outline`. In the variants that have an edge, `Outline` and `Subtle`, there is one edge around the group and the lines between the buttons are in its colour. In those without an edge, only the lines between the buttons are drawn.

> Boyutlar
Sizes

> `size` gruptaki bütün düğmelerin boyutudur, böylece hepsi aynı hizada durur: burada `Small`, `Medium` ve `Large`. Verilmezse `Medium`'dur.
`size` is the size of every button in the group, so that they all line up: here `Small`, `Medium` and `Large`. When it is not given, it is `Medium`.

> Alt alta eylemler
A column of actions

> `orientation = Orientation.Vertical` düğmeleri alt alta dizer: hepsi en geniş olan kadar geniştir. Bitişik bir sütunda köşeler grubun üstünde ve altındadır, çizgiler düğmelerin arasında yatay durur.
`orientation = Orientation.Vertical` lays the buttons out one under another: they are all as wide as the widest. In an attached column the corners are at the top and the bottom of the group, and the lines between the buttons are horizontal.

> Silen eylem kendi varyantını taşır: `GroupButton`'ın `variant`'ı o düğmede grubunkinin yerine geçer.
The action that deletes carries its own variant: on that button the `variant` of `GroupButton` takes the place of the group's.

> Ayrık ve eşit genişlikte
Apart and of equal width

> Bir dialog'un altındaki iki eylem. `attached = false` ile ayrık dururlar: her biri kendi şekli ve kenarıyla, stilin boşluğu kadar arayla. `equalWidth = true` ile grubun genişliğini eşit paylaşırlar; grup burada en fazla 360dp genişliğindedir.
The two actions under a dialog. With `attached = false` they stand apart, each with its own shape and edge, with the style's gap between them. With `equalWidth = true` they share the group's width equally; here the group is 360dp wide at most.

> `loading` düğmenin kendi hâlidir: "Sil" basılınca kısa bir süre yükleniyor görünür ve o sırada basılamaz. "Vazgeç" yüklemeyi durdurur.
`loading` is the button's own state: when "Delete" is pressed it shows as loading for a short while and cannot be pressed in the meantime. "Cancel" stops the loading.

> Dar bir yerde
In a narrow space

> Aynı üç düğme, 280dp'lik bir yerde iki kez. Satırda her düğme söylediği kadar geniştir; yer yetmeyince kısa olanlar bütün kalır ve uzun olan kalan yeri alır, etiketi üç noktayla kesilir.
The same three buttons, twice, in a space 280dp wide. In a row each button is as wide as what it says; where there is not enough room the short ones stay whole and the long one takes what is left, its label cut off with an ellipsis.

> İkinci grupta `equalWidth = true`: üç düğme genişliği eşit paylaşır, uzun etiket daha erken kesilir.
The second group has `equalWidth = true`: the three buttons share the width equally, and the long label is cut off sooner.

> Bir rolün renklerinde
In a role's colours

> `colors` grubun düğmelerini bir varyantın `primary` renkleri yerine verilen renklerle çizer. Burada `PantrixColor.buttonColors(ButtonVariant.Outline)` ile `success` rolünün çerçeveli düğme renkleri verildi. Bitişik grupta kenarın rengi grubun tek kenarının ve aradaki çizgilerin rengidir.
`colors` draws the group's buttons in the given colours instead of a variant's `primary` colours. Here `PantrixColor.buttonColors(ButtonVariant.Outline)` gives the outlined button colours of the `success` role. In an attached group the colour given for the edge is the colour of the group's one edge and of the lines between the buttons.

> Kendi renginde
In its own colour

> İlk grubun rengi temanın hiçbir rolünde yok: `ButtonColors` dolguyu, içeriğin rengini ve kenarı doğrudan alır.
The first group's colour is in none of the theme's roles: `ButtonColors` takes the fill, the content's colour and the edge directly.

> İkinci grupta yalnızca bir düğmenin kendi rengi var. `GroupButton`'ın `colors`'ı o düğmede grubun renklerinin ve kendi varyantının yerine geçer; düğme yine grubun kenarının içinde durur.
In the second group only one button has a colour of its own. On that button the `colors` of `GroupButton` take the place of the group's colours and of its own variant; the button still stands inside the group's edge.

> Şekil ve stil
Shape and style

> `shape` bitişik grupta grubun bütününün şeklidir: her düğme yalnızca kendi ucundaki köşeleri taşır. Ayrık grupta her düğmenin şeklidir. İlk grup temanın az yuvarlak şekliyle (`shapes.sm`) çizildi.
In an attached group `shape` is the shape of the whole group: each button carries only the corners at its own end. In a group whose buttons stand apart it is the shape of each button. The first group was drawn in the theme's slightly rounded shape (`shapes.sm`).

> `style` grubun geometrisini değiştirir: ikinci grupta `ButtonGroupStyle(gap = 16.dp)` ayrık düğmelerin arasını açar. Düğmelerin boyutları grubun stilinden değil, düğmenin kendi stilinden gelir.
`style` changes the group's geometry: in the second group `ButtonGroupStyle(gap = 16.dp)` widens the gap between the buttons that stand apart. The buttons' sizes come from the button's own style, not from the group's.

> Devre dışı grup
A disabled group

> Grubun `enabled = false` değeri bütün düğmeleri devre dışı bırakır: hiçbiri basış almaz, etiketleri ve grubun kenarı soluk çizilir.
The group's `enabled = false` disables every button: none of them takes a press, and their labels and the group's edge are drawn faded.

> Aynı önemde birkaç eylem, tek bir kontrol gibi çizilmiş ya da aralarında aynı boşlukla yan yana: bir araç çubuğu, bir sayaç, bir dialog'un altındaki iki düğme.
A few actions of the same rank, drawn as one control or side by side with the same gap between them: a toolbar, a stepper, the two buttons under a dialog.

> Grup hiçbir şey seçmez ve hiçbir düğmesi seçili kalmaz. Birkaç seçenekten birinin seçili kaldığı yerde segment düğmesi kullanılır: hangisinin seçili olduğunu o söyler.
The group chooses nothing and none of its buttons stays selected. Where one of several options stays selected, use a segment button: it says which one is selected.

> **Bitişik ya da ayrık.** `attached` açıkken, ki varsayılanı budur, düğmeler birbirine değer: grubun tek bir şekli, çevresinde tek bir kenarı ve düğmelerin arasında birer çizgisi vardır. Kapalıyken aynı düğmeler aralarında bir boşlukla, her biri kendi şekli ve kenarıyla durur.
**Attached or apart.** With `attached` on, which is its default, the buttons touch: the group has one shape, one edge around it and a line between each two buttons. With it off, the same buttons stand with a gap between them, each with its own shape and edge.

> **Satır ya da sütun.** `orientation` düğmeleri yan yana ya da alt alta dizer. Sütunda hepsi en geniş olan kadar geniştir.
**Row or column.** `orientation` lays the buttons out side by side or one under another. In a column they are all as wide as the widest.

> **Genişlik.** Satırda her düğme söylediği kadar geniştir. Dar bir yerde kısa olanlar bütün kalır, uzun olanlar kalan yeri paylaşır; `equalWidth` ile hepsi grubun genişliğini eşit paylaşır.
**Width.** In a row each button is as wide as what it says. In a narrow space the short ones stay whole and the long ones share what is left; with `equalWidth` they all share the group's width equally.

> **Etiketli ya da yalnızca ikon.** `GroupButton`'ın iki kurucusu vardır: bir etiket, önünde bir ikonla ya da ikonsuz; ya da yalnızca bir ikon. Yalnızca ikon olan düğmede `contentDescription` zorunludur.
**A label or an icon alone.** `GroupButton` has two constructors: a label, with or without an icon before it; or an icon alone. For a button that is an icon alone, `contentDescription` is required.

> **Her düğme bir düğmedir.** Tab her birinde durur, ekran okuyucu her birinin adını ve rolünü söyler, her biri kendi odak halkasını çizer ve kendi basışını bildirir.
**Each button is a button.** Tab stops at each of them, a screen reader says the name and the role of each, and each draws its own focus ring and reports its own press.

> **Düğmenin kendi hâli.** `enabled`, `loading`, `variant` ve `colors` her `GroupButton`'da ayrı verilebilir. Grubun `variant`, `size`, `colors` ve `enabled` değerleri bütün düğmeler içindir.
**A button's own state.** `enabled`, `loading`, `variant` and `colors` can be given to each `GroupButton` separately. The group's `variant`, `size`, `colors` and `enabled` are for all the buttons.

> **Dokunma hedefi.** Bitişik grup temanın dokunma hedefini bir kez, kendi çevresinde ayırır; düğmelerinin her biri grup boyunca en az o kadar uzundur.
**Touch target.** An attached group reserves the theme's touch target once, around itself; each of its buttons is at least that long along the group.

> **Otomasyon.** Düğmeler grubun test etiketi içinde adlandırılır: `ButtonGroup_clipboard.Button_copy`. Yalnızca ikon olan düğme `IconButton` olarak, anahtarı olmayan düğme sırasıyla etiketlenir.
**Automation.** The buttons are named inside the group's tag: `ButtonGroup_clipboard.Button_copy`. A button that is an icon alone is tagged as an `IconButton`, and a button without a key by its index.

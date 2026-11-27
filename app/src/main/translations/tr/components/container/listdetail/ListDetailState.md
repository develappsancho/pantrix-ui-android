# components/container/listdetail/ListDetailState.kt

> What a `PantrixListDetailScaffold` shows: which item of the list is open, whether its extra pane is shown, and how wide the list was dragged. An app reads it, changes it, and keeps it across a change of configuration and a process's death: `rememberListDetailState` saves it.
Bir `PantrixListDetailScaffold`'un gösterdiği: listenin hangi öğesinin açık olduğu, ekstra panelinin gösterilip gösterilmediği ve listenin ne kadar genişletildiği. Uygulama onu okur, değiştirir ve yapılandırma değişikliğinde, işlemin ölümünde de korur: `rememberListDetailState` onu kaydeder.

> An item is named by a key the app gives it: a string, the same in every language, that can be saved.
Bir öğe, uygulamanın verdiği bir anahtarla anılır: her dilde aynı kalan, kaydedilebilen bir dize.

> the item open at first, or none.
başta açık olan öğe, ya da hiçbiri.

> The key of the item open in the detail pane, or null while none is.
Ayrıntı panelinde açık olan öğenin anahtarı; hiçbiri açık değilken null.

> Whether the extra pane is shown, the one beside the detail. A scaffold given no extra pane shows none whatever this says.
Ekstra panelin, ayrıntının yanındakinin, gösterilip gösterilmediği. Ekstra paneli verilmemiş bir scaffold bu ne derse desin göstermez.

> How wide the list was made by its handle, or `Dp.Unspecified` while it is as wide as the scaffold's style says. Kept with the rest of the state, and set by an app that remembers a reader's width itself.
Listenin tutamacıyla ne kadar genişletildiği; scaffold'un stilinin dediği kadar genişken `Dp.Unspecified`. Durumun geri kalanıyla birlikte saklanır; okuyanın genişliğini kendisi hatırlayan bir uygulama da onu ayarlar.

> Opens the item `key` in the detail pane: in one pane at a time, the detail takes the list's place.
`key` öğesini ayrıntı panelinde açar: bir seferde tek panelde ayrıntı listenin yerini alır.

> Goes back to the list: closes the detail and the extra pane, and no item is open. What the back button, the back gesture and Escape do while the scaffold shows one pane at a time.
Listeye döner: ayrıntıyı ve ekstra paneli kapatır, hiçbir öğe açık kalmaz. Scaffold bir seferde tek panel gösterirken geri tuşu, geri hareketi ve Escape bunu yapar.

> Shows the extra pane: beside the detail where there is room for three panes, in a side sheet elsewhere.
Ekstra paneli gösterir: üç panele yer varsa ayrıntının yanında, yoksa bir yan sheet'te.

> Hides the extra pane.
Ekstra paneli gizler.

> What `rememberListDetailState` saves a state with.
`rememberListDetailState`'in bir durumu kaydettiği.

> A `ListDetailState` remembered and saved, so that the open item, the extra pane and the list's width come back after a change of configuration and a process's death.
Hatırlanan ve kaydedilen bir `ListDetailState`: açık öğe, ekstra panel ve listenin genişliği yapılandırma değişikliğinden ve işlemin ölümünden sonra geri gelir.

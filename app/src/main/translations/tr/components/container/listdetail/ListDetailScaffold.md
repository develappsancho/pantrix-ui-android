# components/container/listdetail/ListDetailScaffold.kt

> A list and the detail of its open item: side by side where there is room, one at a time where not.
Bir liste ve açık öğesinin ayrıntısı: yer varsa yan yana, yoksa teker teker.

> master detail, split view, list and detail, two pane, inbox layout
liste ayrıntı, ana ayrıntı, bölünmüş görünüm, iki bölme, gelen kutusu düzeni

> A list and the detail of the item opened in it: side by side where the room has space for both, the detail in the list's place where it has not, and an extra pane beside the detail, or over it in a side sheet of the scaffold's.
Bir liste ve içinde açılan öğenin ayrıntısı: yerde ikisine yer varsa yan yana, yoksa ayrıntı listenin yerinde; ayrıca ayrıntının yanında ya da üstünde, scaffold'un kendi yan sheet'inde ekstra bir panel.

> **How many panes.** The scaffold counts its own room, not the window's: one pane in a Compact or Medium room, two from Expanded on, three from Large on where an `extra` pane is given. The style's `besideFrom` starts the two from another class: a narrower one, where each has its least width, or a wider one, up to which there is one pane. A fold that divides the room upright, a foldable held like a book, makes two panes at any width, and the list and the detail meet at the fold. One that lies flat, a foldable opened all the way, makes two where each has its least width, the style's `minListWidth` and `minDetailWidth`: beside a rail such a screen leaves the scaffold less than an Expanded room.
**Kaç panel.** Scaffold pencerenin değil kendi yerinin büyüklüğüne bakar: Compact ya da Medium bir yerde bir panel, Expanded'dan itibaren iki, Large'dan itibaren `extra` paneli verilmişse üç. Stilin `besideFrom`'u ikisini başka bir sınıftan başlatır: her birine en az genişliği kalıyorsa daha dar bir sınıftan, ya da o sınıfa kadar tek panel duran daha geniş bir sınıftan. Yeri dikey ayıran bir kat yeri, kitap gibi tutulan bir katlanabilir, her genişlikte iki panel yapar; liste ve ayrıntı kat yerinde buluşur. Düz duran bir kat yeri, sonuna kadar açılmış bir katlanabilir, her birine en az genişliği, stilin `minListWidth` ve `minDetailWidth`'i kalıyorsa iki panel yapar: yanında bir ray duran böyle bir ekran scaffold'a Expanded bir yerden az bırakır.

> **One pane.** No item open shows the list; `ListDetailState.select` opens the detail in its place, sliding in from the end. The back button, the back gesture and Escape call `ListDetailState.back`: the detail slides away, following the back gesture's progress as the finger moves, and the list comes back. Of several scaffolds on one screen, back closes the detail opened last. A keyboard's focus goes with the pane shown: into the detail an item opened from the list, and back to that item. While the detail slides it is drawn on the theme's background, so that it covers the list under it.
**Tek panel.** Açık bir öğe yokken liste görünür; `ListDetailState.select` ayrıntıyı onun yerinde açar, sondan kayarak gelir. Geri tuşu, geri hareketi ve Escape `ListDetailState.back`'i çağırır: ayrıntı kayarak gider, geri hareketinde parmağın ilerleyişini izleyerek, ve liste geri gelir. Bir ekrandaki birkaç scaffold'dan geri, en son açılan ayrıntıyı kapatır. Klavyenin odağı gösterilen panelle gider: listeden açılan öğenin ayrıntısına, geri dönünce de o öğeye. Ayrıntı kayarken temanın arka zemininin üstüne çizilir; böylece altındaki listeyi örter.

> **Two panes.** The list is the style's `listWidth` wide at the start, the detail takes the rest past the gap, and back is the app's: the scaffold leaves it alone. With no item open the detail pane shows `emptyDetail`.
**İki panel.** Liste baştadır ve stilin `listWidth`'i kadar geniştir, ayrıntı boşluğun ötesindeki yerin geri kalanını alır; geri uygulamanındır, scaffold ona dokunmaz. Açık bir öğe yokken ayrıntı panelinde `emptyDetail` görünür.

> **Resizable.** With `resizable` a handle stands in the gap: a drag, the arrow keys and TalkBack's adjusting make the list wider and narrower, between the style's `minListWidth` and where the detail would be narrower than `minDetailWidth`. A mouse over it shows a pointer that resizes (`PantrixPointerIcons.ResizeHorizontal`). The width is kept in `ListDetailState.listWidth`. A fold places the panes itself, and there is no handle then. The handle's bar is drawn in `handleColors`. Its strip is a finger wide and lies over the panes' edges where the gap is narrower: a touch on it reaches the pane under it too, so that a tap there is the pane's and only a drag moves the handle. A mouse on the strip is the handle's alone.
**Genişliği değişebilir.** `resizable` ile boşlukta bir tutamaç durur: sürüklemek, ok tuşları ve TalkBack'in ayarlaması listeyi, stilin `minListWidth`'i ile ayrıntının `minDetailWidth`'ten daha dar kalacağı yer arasında genişletip daraltır. Üstündeki bir fare boyutlandırma imlecini gösterir (`PantrixPointerIcons.ResizeHorizontal`). Genişlik `ListDetailState.listWidth`'te saklanır. Bir kat yeri panelleri kendisi yerleştirir; o zaman tutamaç yoktur. Tutamacın çubuğu `handleColors` ile çizilir. Şeridi parmak genişliğindedir ve boşluk daha darsa panellerin kenarına taşar: üstündeki bir dokunuş alttaki panele de ulaşır, öyle ki orada bir dokunuş panelindir ve tutamacı yalnızca bir sürükleme taşır. Şeritteki bir fare yalnızca tutamacındır.

> **Extra pane.** `ListDetailState.showExtra` shows `extra` beside the detail where there is room for three panes. Elsewhere it slides in from the end over the detail, in a side sheet drawn in the scaffold's own room: under `extraTitle` and a close button, over a scrim that a press closes, as back and Escape do. A keyboard's focus moves into it and stays there until it closes. In both places it is given a bounded height and scrolls what it holds itself, and it is one composition: what it remembers is kept as the room changes from one to the other.
**Ekstra panel.** `ListDetailState.showExtra` `extra`'yı üç panele yer varsa ayrıntının yanında gösterir. Başka yerde, scaffold'un kendi yerinde çizilen bir yan sheet'te ayrıntının üstüne sondan kayarak gelir: `extraTitle` ve bir kapatma düğmesinin altında, basınca kapanan bir scrim'in üstünde; geri tuşu ve Escape de kapatır. Klavyenin odağı içine girer ve o kapanana kadar orada kalır. İki yerde de ona sınırlı bir yükseklik verilir ve içindekini kendisi kaydırır; tek bir kompozisyondur: yer birinden ötekine değişince hatırladığı kalır.

> **Each pane a window.** What a pane holds is told the pane as its window: `PantrixTheme.window`, its classes and `PantrixTheme.layout` answer for the pane's room, so that a list in a narrow pane lays itself out as on a phone. The posture stays the window's, and a fold is found where it crosses a pane.
**Her panel bir pencere.** Panelin içindekine panel pencere olarak söylenir: `PantrixTheme.window`, sınıfları ve `PantrixTheme.layout` panelin yerine göre cevap verir; böylece dar bir paneldeki liste kendini bir telefondaki gibi dizer. Duruş pencerenin kalır; kat yeri bir paneli kestiği yerde bulunur.

> **TalkBack.** Each pane is read as one group. `listTitle`, `detailTitle` and `extraTitle` name the panes, which TalkBack says as they come into view.
**TalkBack.** Her panel tek bir grup olarak okunur. `listTitle`, `detailTitle` ve `extraTitle` panelleri adlandırır; TalkBack bu adları paneller görünür oldukça söyler.

> **Kept state.** The list and the detail stay where they are in the composition as the room changes between one pane and two: a list's scroll and a detail's text are kept. A pane that is not shown is not placed, so a keyboard and TalkBack skip it.
**Korunan durum.** Yer bir panelle iki panel arasında değişirken liste ve ayrıntı kompozisyonda yerinde kalır: listenin kaydırma yeri ve ayrıntının metni korunur. Gösterilmeyen bir panel yerleştirilmez; bu yüzden klavye de TalkBack de onu atlar.

> **Reduced motion.** The detail appears and leaves at once.
**Azaltılmış hareket.** Ayrıntı bir anda açılır ve gider.

> **Reading direction.** The list is at the start, on the right where the language is read from right to left, and the detail slides in from the left there.
**Okuma yönü.** Liste baştadır, sağdan sola okunan bir dilde sağda; ayrıntı orada soldan kayarak gelir.

> **Automation.** The scaffold is tagged `ListDetailScaffold_<tagKey>`, its panes `ListDetailList_<tagKey>`, `ListDetailDetail_<tagKey>` and `ListDetailExtra_<tagKey>`, the handle `ListDetailHandle_<tagKey>`, and the side sheet's scrim and close button `ListDetailScrim_<tagKey>` and `ListDetailClose_<tagKey>`.
**Otomasyon.** Scaffold'un etiketi `ListDetailScaffold_<tagKey>`'dir, panellerinin `ListDetailList_<tagKey>`, `ListDetailDetail_<tagKey>` ve `ListDetailExtra_<tagKey>`, tutamacın `ListDetailHandle_<tagKey>`, yan sheet'in scrim'inin ve kapatma düğmesinin `ListDetailScrim_<tagKey>` ve `ListDetailClose_<tagKey>`.

> The scaffold takes the room it is given, which is to be bounded both ways: `Modifier.fillMaxSize()` on a screen.
Scaffold kendisine verilen yeri alır; bu yer iki yönde de sınırlı olmalıdır: bir ekranda `Modifier.fillMaxSize()`.

> what is open: `rememberListDetailState` keeps it across a change of configuration.
açık olan: `rememberListDetailState` onu yapılandırma değişikliğinde korur.

> the list. It opens an item with `ListDetailState.select`.
liste. Bir öğeyi `ListDetailState.select` ile açar.

> the detail of the item whose key it is given. A new key composes it anew.
anahtarı verilen öğenin ayrıntısı. Yeni bir anahtar onu yeniden kurar.

> the room the panes have.
panellerin paylaştığı yer.

> shown in the detail pane beside the list while no item is open: "Choose a message". Nothing is shown there without it.
açık bir öğe yokken listenin yanındaki ayrıntı panelinde gösterilen: "Bir ileti seçin". Verilmezse orada bir şey gösterilmez.

> a third pane for the open item, beside its detail: the contact's history, a file's properties. Shown once `ListDetailState.showExtra` is called.
açık öğe için ayrıntısının yanında üçüncü bir panel: kişinin geçmişi, bir dosyanın özellikleri. `ListDetailState.showExtra` çağrılınca gösterilir.

> what the list is called, for TalkBack as it comes into view: "Inbox".
listenin adı, görünür olurken TalkBack için: "Gelen kutusu".

> what the detail of the item whose key it is given is called, for TalkBack as it comes into view: the message's subject.
anahtarı verilen öğenin ayrıntısının adı, görünür olurken TalkBack için: iletinin konusu.

> what the extra pane is called: the title of the side sheet it is shown in over the detail, and for TalkBack as it comes into view.
ekstra panelin adı: ayrıntının üstünde gösterildiği yan sheet'in başlığı, ve görünür olurken TalkBack için.

> whether a handle between the list and the detail makes the list wider and narrower.
liste ile ayrıntı arasında listeyi genişletip daraltan bir tutamaç olup olmadığı.

> the scaffold's widths, on top of the theme's.
scaffold'un genişlikleri, temanınkilerin üstünde.

> the colours of the handle's bar where the scaffold is `resizable`, each one left out the theme's.
iskelet `resizable` olduğunda tutamacın çubuğunun renkleri; verilmeyen her biri temanınki.

> the key of the scaffold's automation tags.
scaffold'un otomasyon etiketlerinin anahtarı.

> What each pane of a `PantrixListDetailScaffold` is told of the scaffold it is in.
Bir `PantrixListDetailScaffold`'un her paneline içinde bulunduğu scaffold hakkında söylenenler.

> The scaffold's state: what a pane opens an item, shows the extra pane and goes back with.
Scaffold'un durumu: bir panelin bir öğeyi açtığı, ekstra paneli gösterdiği ve geri döndüğü.

> How many panes the scaffold has room for side by side: one, two, or three where it was given an extra pane and its room is Large or wider.
Scaffold'da yan yana kaç panele yer olduğu: bir, iki, ya da ekstra paneli verilmişse ve yeri Large ya da daha genişse üç.

> Whether the scaffold shows one pane at a time, the detail in the list's place: then the detail's own bar shows a back button that calls `ListDetailState.back`.
Scaffold'un bir seferde tek panel, listenin yerinde ayrıntıyı gösterip göstermediği: öyleyse ayrıntının kendi bar'ı `ListDetailState.back`'i çağıran bir geri düğmesi gösterir.

> Whether the extra pane is shown over the detail, in the scaffold's side sheet with a title and a close button of its own, and not beside it: an extra pane that draws its own header leaves it out then.
Ekstra panelin ayrıntının yanında değil, ayrıntının üstünde, scaffold'un kendi başlığı ve kapatma düğmesi olan yan sheet'inde gösterilip gösterilmediği: kendi başlığını çizen bir ekstra panel o zaman onu çizmez.

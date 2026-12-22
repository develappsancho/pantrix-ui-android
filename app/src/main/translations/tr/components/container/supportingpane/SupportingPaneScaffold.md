# components/container/supportingpane/SupportingPaneScaffold.kt

> Main content and a pane that supports it: side by side where there is room, over it where not.
Ana içerik ve onu destekleyen bir bölme: yer varsa yan yana, yoksa onun üstünde.

> side panel, secondary pane, inspector panel, comments panel, split view
yan panel, destek bölmesi, ikincil bölme, denetçi paneli, yorumlar paneli, bölünmüş görünüm

> A screen's main content and a pane that supports it: a document and its comments, a chart and its filters, a map and its results. Side by side where the room has space for both; over the main content, or in its place, where it has not.
Bir ekranın ana içeriği ve onu destekleyen bir panel: bir belge ve yorumları, bir grafik ve filtreleri, bir harita ve sonuçları. Yerde ikisine de yer varsa yan yana; yoksa ana içeriğin üstünde ya da yerinde.

> **Beside.** The scaffold counts its own room, not the window's: from the style's `besideFrom` on, Expanded unless told, and where the main content keeps the style's `minMainWidth`, the supporting pane is the style's `supportingWidth` wide at its `side`, the end unless told, the main content takes the rest past the gap, and back is the app's. The supporting pane stands there from the start; `SupportingPaneState.hide` puts it away, and the main content takes the whole room.
**Yanda.** İskele pencerenin değil, kendi yerinin hesabını yapar: stilin `besideFrom`'undan, söylenmedikçe Expanded'dan itibaren ve ana içerik stilin `minMainWidth`'ini koruduğu yerde, destek paneli stilin `supportingWidth`'i genişliğinde, stilin `side`'ında, söylenmedikçe sonda durur; ana içerik boşluğun ötesinde kalanı alır ve geri uygulamanındır. Destek paneli baştan orada durur; `SupportingPaneState.hide` onu kaldırır ve ana içerik bütün yeri alır.

> **Narrow room.** Where there is no room beside, the supporting pane is closed until `SupportingPaneState.show`. With `SupportingPanePresentation.Sheet` it opens in a sheet drawn in the scaffold's own room, over a scrim that a press closes: from the bottom in a Compact room, where a drag of its handle pulls it closed, and from its side in a wider one, under `supportingTitle` and a close button. A keyboard's focus moves into it and stays there until it closes. With `SupportingPanePresentation.Pane` it slides in from its side in the main content's place, following the back gesture's progress as the finger moves. The back button, the back gesture and Escape close it in both.
**Dar yer.** Yanında yer olmadığında destek paneli `SupportingPaneState.show`'a kadar kapalıdır. `SupportingPanePresentation.Sheet` ile iskelenin kendi yerinde çizilen bir sheet'te, basılınca kapanan bir scrim'in üstünde açılır: `Compact` bir yerde alttan gelir ve tutamacı sürüklenince kapanır, daha geniş bir yerde kendi yanından gelir; `supportingTitle`'ın ve bir kapatma düğmesinin altında. Klavyenin odağı içine girer ve sheet kapanana kadar orada kalır. `SupportingPanePresentation.Pane` ile ana içeriğin yerine kendi yanından kayarak gelir ve geri hareketi ilerledikçe parmakla gider. İkisinde de geri tuşu, geri hareketi ve Escape kapatır.

> **The room changes.** A window made narrower does not open the supporting pane over the main content; a supporting pane open over it stays in view, beside, as the window is made wider.
**Yer değişince.** Daralan bir pencere destek panelini ana içeriğin üstünde açmaz; ana içeriğin üstünde açık olan destek paneli pencere genişleyince yanında görünür kalır.

> **Resizable.** With `resizable` a handle stands in the gap: a drag, the arrow keys and TalkBack's adjusting make the supporting pane wider and narrower, between the style's `minSupportingWidth` and where the main content would be narrower than `minMainWidth`. A mouse over it shows a pointer that resizes (`PantrixPointerIcons.ResizeHorizontal`). The width is kept in `SupportingPaneState.supportingWidth`. The handle's bar is drawn in `handleColors`. Its strip is a finger wide and lies over the panes' edges where the gap is narrower: a touch on it reaches the pane under it too, so that a tap there is the pane's and only a drag moves the handle. A mouse on the strip is the handle's alone.
**Genişliği değişebilir.** `resizable` ile boşlukta bir tutamaç durur: sürüklemek, ok tuşları ve TalkBack'in ayarlaması destek panelini, stilin `minSupportingWidth`'i ile ana içeriğin `minMainWidth`'ten daha dar kalacağı yer arasında genişletip daraltır. Üstündeki bir fare boyutlandırma imlecini gösterir (`PantrixPointerIcons.ResizeHorizontal`). Genişlik `SupportingPaneState.supportingWidth`'te saklanır. Tutamacın çubuğu `handleColors` ile çizilir. Şeridi parmak genişliğindedir ve boşluk daha darsa panellerin kenarına taşar: üstündeki bir dokunuş alttaki panele de ulaşır, öyle ki orada bir dokunuş panelindir ve tutamacı yalnızca bir sürükleme taşır. Şeritteki bir fare yalnızca tutamacındır.

> **Folds.** A foldable held like a book shows both at any width, meeting at the fold; one laid on a table shows the main content above the fold and the supporting pane below it. A fold places the panes itself, and there is no handle then.
**Kat yerleri.** Kitap gibi tutulan bir katlanabilir ikisini her genişlikte gösterir, kat yerinde buluşurlar; masaya konmuş olanı ana içeriği kat yerinin üstünde, destek panelini altında gösterir. Kat yeri panelleri kendisi yerleştirir; o zaman tutamaç yoktur.

> **Each pane a window.** What a pane holds is told the pane as its window: `PantrixTheme.window`, its classes and `PantrixTheme.layout` answer for the pane's room. The posture stays the window's.
**Her panel bir pencere.** Bir panelin içindekine o panel pencere olarak söylenir: `PantrixTheme.window`, sınıfları ve `PantrixTheme.layout` panelin yerine göre cevap verir. Duruş pencerenin kalır.

> **TalkBack.** Each pane is read as one group. `mainTitle` and `supportingTitle` name the panes, which TalkBack says as they come into view. The scrim is not read: the sheet's close button closes it.
**TalkBack.** Her panel bir grup olarak okunur. `mainTitle` ve `supportingTitle` panelleri adlandırır; TalkBack bu adları paneller görünür oldukça söyler. Scrim okunmaz: sheet'i kapatma düğmesi kapatır.

> **Kept state.** Both panes stay where they are in the composition as the room changes, and the supporting pane while it is hidden: what they remember is kept. A pane that is not shown is not placed, so a keyboard and TalkBack skip it.
**Korunan durum.** Yer değişirken iki panel de kompozisyonda yerinde kalır, destek paneli gizliyken de: hatırladıkları korunur. Gösterilmeyen bir panel yerleştirilmez; klavye ve TalkBack onu atlar.

> **Reduced motion.** The supporting pane appears and leaves at once.
**Hareketi azalt.** Destek paneli bir anda gelir ve gider.

> **Reading direction.** The supporting pane at the end is on the left where the language is read from right to left, and slides in from the left there; one at the start is on the right there.
**Okuma yönü.** Sondaki destek paneli, dilin sağdan sola okunduğu yerde soldadır ve oraya soldan kayarak girer; baştaki ise orada sağdadır.

> **Automation.** The scaffold is tagged `SupportingPaneScaffold_<tagKey>`, its panes `SupportingPaneMain_<tagKey>` and `SupportingPaneSupporting_<tagKey>`, the handle `SupportingPaneHandle_<tagKey>`, and the sheet's scrim and close button `SupportingPaneScrim_<tagKey>` and `SupportingPaneClose_<tagKey>`.
**Otomasyon.** İskelenin etiketi `SupportingPaneScaffold_<tagKey>`, panellerinki `SupportingPaneMain_<tagKey>` ve `SupportingPaneSupporting_<tagKey>`, tutamacınki `SupportingPaneHandle_<tagKey>`, sheet'in scrim'i ve kapatma düğmesininki `SupportingPaneScrim_<tagKey>` ve `SupportingPaneClose_<tagKey>`'dir.

> The scaffold takes the room it is given, which is to be bounded both ways: `Modifier.fillMaxSize()` on a screen.
İskele kendisine verilen yeri alır; bu yer iki yönde de sınırlı olmalıdır: bir ekranda `Modifier.fillMaxSize()`.

> whether the supporting pane is shown, and its width: `rememberSupportingPaneState` keeps it across a change of configuration.
destek panelinin gösterilip gösterilmediği ve genişliği: `rememberSupportingPaneState` onu yapılandırma değişince de korur.

> the screen's main content.
ekranın ana içeriği.

> what supports it.
onu destekleyen.

> the room the panes have.
panellerin yeri.

> what the main content is called, for TalkBack as it comes into view: "Report".
ana içeriğin adı; görünür olurken TalkBack için: "Rapor".

> what the supporting pane is called: the title of the sheet it is shown in, and for TalkBack as it comes into view: "Comments".
destek panelinin adı: gösterildiği sheet'in başlığı ve görünür olurken TalkBack için: "Yorumlar".

> how the supporting pane is shown where there is no room beside the main content.
ana içeriğin yanında yer olmadığında destek panelinin nasıl gösterildiği.

> whether a handle between the main content and the supporting pane makes the supporting pane wider and narrower.
ana içerik ile destek paneli arasındaki bir tutamacın destek panelini genişletip daraltmadığı.

> the scaffold's widths, on top of the theme's.
iskelenin genişlikleri, temanınkilerin üstüne.

> the colours of the handle's bar where the scaffold is `resizable`, each one left out the theme's.
iskelet `resizable` olduğunda tutamacın çubuğunun renkleri; verilmeyen her biri temanınki.

> the key of the scaffold's automation tags.
iskelenin otomasyon etiketlerinin anahtarı.

> What each pane of a `PantrixSupportingPaneScaffold` is told of the scaffold it is in.
Bir `PantrixSupportingPaneScaffold`'un her paneline içinde durduğu iskele hakkında söylenen.

> The scaffold's state: what a pane shows and hides the supporting pane with.
İskelenin durumu: bir panelin destek panelini gösterip gizlediği.

> Where the supporting pane is as the room stands: beside the main content, in a sheet over it, or instead.
İskelenin yeri neyse ona göre destek panelinin nerede olduğu: ana içeriğin yanında, üstünde bir sheet'te ya da onun yerine.

> Whether the supporting pane is in view where it is: what a button that shows and hides it says.
Destek panelinin bulunduğu yerde görünür olup olmadığı: onu gösterip gizleyen bir düğmenin söylediği.

> Where a `PantrixSupportingPaneScaffold`'s supporting pane is, as the scaffold's room stands.
İskelenin yeri neyse ona göre bir `PantrixSupportingPaneScaffold`'un destek panelinin nerede olduğu.

> Beside the main content, or under it at the fold of a foldable laid on a table: a pane of its own, that the app hides and shows with a button of its own.
Ana içeriğin yanında, ya da masaya konmuş bir katlanabilirin kat yerinde onun altında: uygulamanın kendi bir düğmesiyle gizleyip gösterdiği, kendine ait bir panel.

> Over the main content, in the scaffold's sheet under its title and close button: it draws no header itself.
Ana içeriğin üstünde, iskelenin sheet'inde, başlığının ve kapatma düğmesinin altında: kendisi bir başlık çizmez.

> In the main content's place: its own bar has a back button that calls `SupportingPaneState.hide`.
Ana içeriğin yerinde: kendi barında `SupportingPaneState.hide`'ı çağıran bir geri düğmesi durur.

> How a `PantrixSupportingPaneScaffold` shows its supporting pane where there is no room beside the main content.
Bir `PantrixSupportingPaneScaffold`'un, ana içeriğin yanında yer olmadığında destek panelini nasıl gösterdiği.

> In a sheet the scaffold draws over the main content, under the supporting pane's title and a close button: from the bottom in a Compact room, where a drag of its handle pulls it closed, and from the pane's side in a wider one.
İskelenin ana içeriğin üstüne çizdiği bir sheet'te, destek panelinin başlığının ve bir kapatma düğmesinin altında: Compact bir yerde alttan, tutamacının bir sürüklemesi onu kapatır; daha geniş bir yerde panelin yanından.

> In the main content's place, sliding in from the end over it: back brings the main content back, and the supporting pane's own bar has a back button that calls `SupportingPaneState.hide`.
Ana içeriğin yerinde, üstüne sondan kayarak: geri ana içeriği geri getirir; destek panelinin kendi barında `SupportingPaneState.hide`'ı çağıran bir geri düğmesi durur.

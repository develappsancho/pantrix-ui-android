# components/container/supportingpane/SupportingPaneState.kt

> What a `PantrixSupportingPaneScaffold` shows: whether its supporting pane stands beside the main content, whether it is open over the main content where there is no room beside it, and how wide it was dragged. An app reads it, changes it, and keeps it across a change of configuration and a process's death: `rememberSupportingPaneState` saves it.
Bir `PantrixSupportingPaneScaffold`'un gösterdiği: destek panelinin ana içeriğin yanında durup durmadığı, yanında yer yokken ana içeriğin üstünde açık olup olmadığı ve ne kadar genişletildiği. Uygulama onu okur, değiştirir, yapılandırma değişince ve işlem sonlanınca da saklar: `rememberSupportingPaneState` kaydeder.

> The two are kept apart. Where the room has space for both, the supporting pane stands beside the main content from the start, until `hide` puts it away. Where it has not, the supporting pane is closed until `show` opens it. So a window made narrower does not open a sheet over the main content by itself, and a supporting pane open over the main content stays in view, beside it, as the window is made wider.
İkisi ayrı tutulur. Yerde ikisine de yer varsa destek paneli baştan ana içeriğin yanında durur, `hide` onu kaldırana kadar. Yer yoksa destek paneli `show` onu açana kadar kapalıdır. Böylece daralan bir pencere ana içeriğin üstünde kendiliğinden bir sheet açmaz, ana içeriğin üstünde açık olan destek paneli de pencere genişleyince yanında görünür kalır.

> whether the supporting pane stands beside the main content at first, where there is room for both.
destek panelinin başta, ikisine de yer olduğunda ana içeriğin yanında durup durmadığı.

> Whether the supporting pane stands beside the main content where the room has space for both.
Yerde ikisine de yer olduğunda destek panelinin ana içeriğin yanında durup durmadığı.

> Whether the supporting pane is open where there is no room beside the main content: in a sheet over it, or in its place, as the scaffold's presentation says. Closed at first.
Ana içeriğin yanında yer olmadığında destek panelinin açık olup olmadığı: iskelenin sunumunun dediği gibi, üstünde bir sheet'te ya da yerinde. Başta kapalıdır.

> How wide the supporting pane was made by its handle beside the main content, or `Dp.Unspecified` while it is as wide as the scaffold's style says. Kept with the rest of the state, and set by an app that remembers a reader's width itself.
Destek panelinin ana içeriğin yanında tutamacıyla ne kadar genişletildiği, ya da iskelenin stilinin dediği genişlikteyken `Dp.Unspecified`. Durumun geri kalanıyla saklanır; okurun genişliğini kendisi hatırlayan bir uygulama da onu ayarlar.

> Whether the supporting pane is in view as the scaffold's room stands: beside the main content, or over it. Before the scaffold has laid out its room, whether it is to be in view wherever the room puts it.
İskelenin yeri neyse ona göre destek panelinin görünüp görünmediği: ana içeriğin yanında ya da üstünde. İskele yerini ölçmeden önce, yer onu nereye koyarsa orada görünüp görünmeyeceği.

> Shows the supporting pane: beside the main content where there is room, over it where there is not. Called before the scaffold has laid out its room, as at a screen's start, it shows the pane wherever the room puts it.
Destek panelini gösterir: yer varsa ana içeriğin yanında, yoksa üstünde. İskele yerini ölçmeden önce çağrılırsa, bir ekranın başındaki gibi, paneli yer onu nereye koyarsa orada gösterir.

> Hides the supporting pane: beside the main content where there is room, and closes it over the main content where there is not. What the back button, the back gesture and Escape do while it is open over the main content. Called before the scaffold has laid out its room, it hides the pane wherever the room puts it.
Destek panelini gizler: yer varsa ana içeriğin yanında, yoksa ana içeriğin üstünde kapatır. Ana içeriğin üstünde açıkken geri tuşu, geri hareketi ve Escape de bunu yapar. İskele yerini ölçmeden önce çağrılırsa paneli yer onu nereye koyarsa orada gizler.

> What `rememberSupportingPaneState` saves a state with.
`rememberSupportingPaneState`'in bir durumu kaydettiği.

> A `SupportingPaneState` remembered and saved, so that whether the supporting pane is shown, and its width, come back after a change of configuration and a process's death.
Hatırlanan ve kaydedilen bir `SupportingPaneState`: destek panelinin gösterilip gösterilmediği ve genişliği, yapılandırma değişince ve işlem sonlanınca geri gelir.

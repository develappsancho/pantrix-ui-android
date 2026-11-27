# samples/BuildingBlocksSamples.kt

> Kendi katmanın
Your own layer

> Kendi katmanın: düğme pencerenin ortasında bir `Popup` açar. Popup'ın içi bir modal katmandır (`PantrixModalLayer`) ve Escape'i kendi içinde duyar (`pantrixTransientsRoot()`). Katman açıkken altındaki sayfanın odak halkaları görünmez: düğmenin altındaki satır sayfanın bir modalın altında olduğunu (`PantrixTheme.isUnderModal`) yazar. Katmanın kendi içi onun altında değildir.
Your own layer: the button opens a `Popup` in the middle of the window. The popup's content is a modal layer (`PantrixModalLayer`), and it hears Escape inside itself (`pantrixTransientsRoot()`). While the layer is open the page's focus rings under it are not shown: the line under the button writes that the page is under a modal (`PantrixTheme.isUnderModal`). The layer's own content is not under it.

> Android'de popup kendi başına bir penceredir: temanın etiketleri otomasyona açan işareti oraya ulaşmaz. Katmanın kökü bunu kendisi söyler (`pantrixAutomationRoot()`): "Kapat" düğmesini bir Maestro akışı `Button_close_layer` diye bulur.
On Android the popup is a window of its own: the theme's mark that opens the tags to automation does not reach it. The layer's root says so itself (`pantrixAutomationRoot()`): a Maestro flow finds the "Close" button as `Button_close_layer`.

> "Katmanı aç"
"Open the layer"

> "Sayfa bir modalın altında mı: ${if (PantrixTheme.isUnderModal) "evet" else "hayır"}"
"Is the page under a modal: ${if (PantrixTheme.isUnderModal) "yes" else "no"}"

> "Uygulamanın kendi katmanı"
"The app's own layer"

> "Geri hareketi, Escape ya da dışarı basmak katmanı kapatır."
"The back gesture, Escape or a press outside closes the layer."

> "Kapat"
"Close"

> "İpucunu gizle"
"Hide the hint"

> "İpucunu göster"
"Show the hint"

> "Escape'e bas: ipucu kalkar."
"Press Escape: the hint goes."

> "Paragraf ${index + 1}: kaydırma çubuğu bu sütunun penceresinin kenarında durur."
"Paragraph ${index + 1}: the scroll bar stands at the edge of this column's window."

> "Sipariş ${index + 1}"
"Order ${index + 1}"

> Kendiliğinden çıkan bir ipucu
A hint that comes up by itself

> Kendiliğinden çıkan bir ipucu. "İpucunu göster" bir ipucu çıkarır ve `PantrixTransient` onun çıktığını pencereye söyler: bağlı bir klavyede Escape'e bas, odak nerede olursa olsun ipucu kalkar ve tuş başka bir şeye gitmez.
A hint that comes up by itself. "Show the hint" brings up a hint, and `PantrixTransient` tells the window it is up: on a keyboard plugged in press Escape, the hint goes wherever the focus is, and the key goes to nothing else.

> Basış göstergeleri ve koşullu bir değiştirici
Press indications and a conditional modifier

> Basış göstergeleri ve koşullu bir kenar. Üç kare üç göstergeyle basılır: içerik renginde (`pantrixPressIndication()`), markanın renginde (`pantrixPressIndicationWithColor`) ve elle kurulmuş bir `PantrixPressIndication` ile, kırmızı ve daha koyu. Bir kareye bas: seçilir ve kenarı `thenIfElse` ile kalınlaşır.
Press indications and a conditional border. The three squares are pressed with three indications: in the content colour (`pantrixPressIndication()`), in the brand's colour (`pantrixPressIndicationWithColor`), and with a `PantrixPressIndication` built by hand, red and stronger. Press a square: it is selected and its border thickens with `thenIfElse`.

> Kaydırma çubuğu olan bir sütun
A column with a scroll bar

> Penceresinden uzun bir sütun: bir sayfanın metni, bir ayarlar ekranı. `Modifier.pantrixVerticalScroll(state)` `verticalScroll` gibi kaydırır ve yanına Pantrix'in kaydırma çubuğunu koyar: kendi belge görünümlerinin çizdiği çubuk. Tutamağı ekrandaki payın uzunluğundadır ve o payın yerinde durur.
A column taller than its window: a page's text, a settings screen. `Modifier.pantrixVerticalScroll(state)` scrolls it as `verticalScroll` does, and puts Pantrix's scroll bar beside it: the bar Pantrix's own views of documents draw. Its thumb is as long as the share on the screen, and stands where that share is.

> Çubuk içerik kayarken görünür, sonra solar: içeriği parmak kaydırır. Bağlı bir fare üstüne gelince koyulaşır ve onu sürükler. İçeriğin üstüne çizilir: içerik genişliğini korur.
The bar shows while the content scrolls, then fades: a finger scrolls the content. A mouse plugged in darkens it as it comes over it, and drags it. It is drawn over the content: the content keeps its width.

> Kaydırma çubuğu olan bir liste
A list with a scroll bar

> Tembel bir liste kendi durumuyla kendisi kayar; çubuğunu kendi değiştiricisinde alır: `Modifier.pantrixScrollBar(listState)`. Liste ekrandaki satırları ve kaç satır olduğunu bilir, ötekilerin boyunu bilmez: tutamak onları gördükleri kadar uzun sayar.
A lazy list scrolls itself, by its own state, and takes its bar on its own modifier: `Modifier.pantrixScrollBar(listState)`. The list knows the rows on the screen and how many there are, not how tall the others are: the thumb takes them to be as tall as the ones it sees.

> Kütüphanenin bileşenlerinin kurulduğu yapı taşları: kendi katmanını, kendi ipucunu ya da kendi kontrolünü yazan bir uygulama da onları kullanır.
The building blocks the library's components are built on: an app that writes its own layer, its own hint or its own control uses them too.

> **Modal katman.** `PantrixModalLayer { … }` içindekinin, kapanana kadar tuşları ve basışları alan bir katman olduğunu söyler: altındaki odak halkaları gizlenir (`PantrixTheme.isUnderModal`).
**Modal layer.** `PantrixModalLayer { … }` says its content is a layer that takes the keys and the presses until it closes: the focus rings under it are hidden (`PantrixTheme.isUnderModal`).

> **Kendiliğinden çıkan.** `PantrixTransient(shown, onDismiss)` bir şeyin kimse açmadan çıktığını söyler, bir ipucu gibi: Escape onu, odak nerede olursa olsun kaldırır. Bir katman kendi içinde Escape'i `pantrixTransientsRoot()` ile duyar.
**Comes up by itself.** `PantrixTransient(shown, onDismiss)` says something came up that no one opened, as a hint does: Escape puts it away wherever the focus is. A layer hears Escape inside itself with `pantrixTransientsRoot()`.

> **Otomasyon kökü.** `Modifier.pantrixAutomationRoot()` altındaki etiketleri Android'in otomasyonuna açar. Tema bunu uygulamanın penceresi için, Pantrix'in katmanları kendi pencereleri için yapar; kendi başına bir pencere olan kendi `Popup`'ın ya da `Dialog`'un kökü de bunu taşır.
**Automation root.** `Modifier.pantrixAutomationRoot()` opens the tags under it to Android's automation. The theme does so for the app's window, and Pantrix's overlays for their own windows; the root of a `Popup` or a `Dialog` of your own, a window of its own, carries it too.

> **Basış göstergesi.** `pantrixPressIndication()` basılınca içerik renginde hafif bir örtü çizer, `pantrixPressIndicationWithColor(color)` verilen renkte; ikisi de bir `PantrixPressIndication`'dır.
**Press indication.** `pantrixPressIndication()` draws a light veil in the content colour while pressed, `pantrixPressIndicationWithColor(color)` in the colour given; both are a `PantrixPressIndication`.

> **Koşullu değiştirici.** `thenIfElse(condition, ifTrue, ifFalse)` bir değiştirici zincirini koşula göre sürdürür.
**Conditional modifier.** `thenIfElse(condition, ifTrue, ifFalse)` goes on with a modifier chain by a condition.

> **Kaydırma çubuğu.** `Modifier.pantrixVerticalScroll(state)` bir sütunu Pantrix'in kaydırma çubuğuyla kaydırır, `Modifier.pantrixScrollBar(listState)` tembel bir listeye çubuğunu verir.
**Scroll bar.** `Modifier.pantrixVerticalScroll(state)` scrolls a column with Pantrix's scroll bar, and `Modifier.pantrixScrollBar(listState)` gives a lazy list its bar.

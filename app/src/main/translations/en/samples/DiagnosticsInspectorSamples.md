# samples/DiagnosticsInspectorSamples.kt

> Bir ekranın üstünde
Over a screen

> Bir ekran, iki bulgusuyla: soluk renkli bir düğme ve adı boş bir ikon düğmesi. Sağ alttaki düğmeye bas, listeden bir bulgu seç: düğümü çerçevelenir.
A screen with two findings: a button in a pale colour and an icon button with a blank name. Press the button at the bottom right, and choose a finding in the list: its node is outlined.

> "Siparişler"
"Orders"

> "Üç sipariş gönderilmeyi bekliyor."
"Three orders are waiting to be sent."

> "Gönder"
"Send"

> Düğmesi üstte
Its button at the top

> Düğme üstte, bir bar'ın eylemlerinin yanında durabileceği yerde.
The button at the top, where it can stand beside a bar's actions.

> Temanın tanılamasının bulduğu, uygulamanın üstünde: bulguların sayısını gösteren bir düğme, basınca bir liste; listeden seçilen bulgunun düğümü ekranda çerçevelenir. Bu uygulamanın kendisi de onun altındadır: sağ alttaki düğme, uygulamanın kendi bulgularınındır.
What the theme's diagnostics have found, over the app: a button with the number of findings, and on its press a list; the node of the finding chosen in the list is outlined on the screen. This app is under one too: the button at the bottom right is for the app's own findings.

> **Uygulamayı sarar.** `PantrixDiagnosticsInspector(findings) { App() }`: içerik onsuz nasılsa öyle yerleşir ve her basışı alır.
**It wraps the app.** `PantrixDiagnosticsInspector(findings) { App() }`: the content is laid out as it would be without it, and gets every press.

> **Bulgu yokken görünmez.** Düğme ilk bulguyla gelir, liste temizlenince gider.
**Unseen while nothing is found.** The button comes with the first finding and goes when the list is cleared.

> **Çerçeve.** Listeden seçilen bulgunun düğümü, ekrana bir sonraki basışa kadar çerçevelenir; düğümü olmayan bir bulgu ekranda olmadığını söyler.
**Outline.** The node of the finding chosen in the list is outlined until the screen is next pressed; a finding without a node says that it is not on the screen.

> **Yeri.** `alignment` düğmenin köşesini seçer; varsayılan bitiş kenarının altı.
**Where it stands.** `alignment` chooses the button's corner; the default is the bottom of the end edge.

# samples/AnalyticsSamples.kt

> Bileşenlerin olayları
The components' events

> Bileşenlerin olayları. İçteki tema olayları bir listeye verir: düğmeye bas ve anahtarı çevir, son olaylar altta yazar, en yenisi üstte. Olayda bileşenin adı, ne olduğu ve test etiketi vardır; düğmenin türü ve anahtarın açılıp açılmadığı gibi Pantrix'in kendi değerleri de.
The components' events. The inner theme gives the events to a list: press the button and turn the switch, the last events are written underneath, the newest on top. An event has the component's name, what happened and the test tag, and Pantrix's own values too, such as the button's variant and whether the switch was turned on.

> "Kaydet"
"Save"

> "Bildirimler"
"Notifications"

> "Bağlantıyı paylaş"
"Share the link"

> "ShareSheet"
"ShareSheet"

> "Product"
"Product"

> "channel"
"channel"

> "link"
"link"

> "Henüz olay yok"
"No events yet"

> Uygulamanın kendi olayı
The app's own event

> Uygulamanın kendi olayı. Paylaş düğmesi temanın olay yerini `LocalPantrixAnalytics.current` ile okur ve kendi olayını oraya gönderir: bileşeni, ne olduğu, ekranı ve bir de `props`. Bileşenlerin olaylarıyla aynı yere gider.
The app's own event. The share button reads the theme's event sink with `LocalPantrixAnalytics.current` and sends its own event there: its component, what happened, its screen and some `props`. It goes to the same place as the components' events.

> Bileşenlerin olayları: bir basış, bir değişim, açılan bir menü. Olay kimliğiyle anlatılır, içeriğiyle değil: hangi bileşen, ne oldu, test etiketi, ekranın adı. Yazılan ya da okunan bir metin olaya girmez; seçilen bir şey, uygulamanın ona verdiği anahtarla girer.
The components' events: a press, a change, a menu that opened. An event is told by identity, not by content: which component, what happened, the test tag, the screen's name. A text typed or read does not go into the event; something chosen goes in by the key the app gave it.

> **Olay.** `PantrixUiEvent`'in `component`'i, `action`'ı, `testTag`'i, `screen`'i ve isteğe bağlı `props`'u vardır.
**Event.** A `PantrixUiEvent` has a `component`, an `action`, a `testTag`, a `screen` and optional `props`.

> **Gittiği yer.** `PantrixTheme(analytics = PantrixAnalytics { event -> … })` olayları bir yere verir: uygulamanın analitik kitaplığına, bir günlüğe. Verilmezse olaylar atılır (`PantrixAnalytics.NoOp`).
**Where it goes.** `PantrixTheme(analytics = PantrixAnalytics { event -> … })` gives the events somewhere: to the app's analytics library, to a log. Left out, the events are dropped (`PantrixAnalytics.NoOp`).

> **Uygulamanın kendi olayı.** `LocalPantrixAnalytics.current` aynı yeri verir: uygulama kendi olayını da oraya gönderir.
**The app's own event.** `LocalPantrixAnalytics.current` gives the same place: the app sends its own event there too.

> **Uygulamanın anahtarları.** Bir tablonun satırı, bir seçeneğin değeri, bir ağacın düğümü olaya anahtarıyla girer: anahtar kişisel veri olmamalı. Hangi bileşenin hangi anahtarı gönderdiği docs/guide/analytics/ANALYTICS_GUIDE.md'de.
**The app's keys.** A table's row, an option's value, a tree's node goes into the event by its key: the key must not be personal data. Which component sends which key is in docs/guide/analytics/ANALYTICS_GUIDE.md.

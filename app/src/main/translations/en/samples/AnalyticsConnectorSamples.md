# samples/AnalyticsConnectorSamples.kt

> İzleme planı
Tracking plan

> Planın adlandırdığı olaylar. Öde düğmesinin basışı `checkout_pay_tapped` olur ve yalnızca düğmenin türünü taşır. Kargo seçimi `shipping_chosen` olur ve seçilen kargonun anahtarını taşır: plan onun kişisel veri olmadığını söyler. Bir seçim yap ya da düğmeye bas: altta ürünün duyduğu olaylar yazar, en yenisi üstte.
The events the plan names. A press of the pay button becomes `checkout_pay_tapped` and carries only the button's variant. A choice of shipping becomes `shipping_chosen` and carries the key of the shipping chosen: the plan says it is no personal data. Make a choice or press the button: the events the product heard are written underneath, the newest on top.

> "Button"
"Button"

> "Checkout"
"Checkout"

> "click"
"click"

> "checkout_pay_tapped"
"checkout_pay_tapped"

> "variant"
"variant"

> "SegmentButton"
"SegmentButton"

> "select"
"select"

> "shipping_chosen"
"shipping_chosen"

> "segment"
"segment"

> "Öde"
"Pay"

> "Cart"
"Cart"

> "Hediye paketi"
"Gift wrap"

> "UntaggedControl"
"UntaggedControl"

> "Alışverişe dön"
"Back to shopping"

> "Analitiğe izin"
"Allow analytics"

> "Beğen"
"Like"

> "Şimdi gönder"
"Send now"

> "Ağ"
"Network"

> "Paylaş"
"Share"

> "Standart"
"Standard"

> "Hızlı"
"Express"

> "Ürün henüz bir şey duymadı"
"The product has heard nothing yet"

> "Bekleyen: $waiting"
"Waiting: $waiting"

> "toplanmadı · ${event.component} ${event.action} · izin yok"
"not collected · ${event.component} ${event.action} · no consent"

> "bekliyor · ${event.name}"
"waiting · ${event.name}"

> "gönderildi · ${batch.size} olay"
"sent · events: ${batch.size}"

> "gönderilemedi · $size olay · $retryIn sonra yeniden"
"not sent · events: $size · again in $retryIn"

> "atıldı · kuyruk dolu, en eskisi"
"dropped · the queue is full, the oldest"

> "atıldı · $count olay · izin geri alındı"
"dropped · events: $count · consent taken back"

> // Bilerek tagKey'siz: örnek, etiketinin olaya girmediğini gösteriyor.
// No tagKey on purpose: the example shows that its tag stays out of the event.

> Genel olay
The generic event

> Planın adlandırmadığı her olay `ui_interaction` olarak gider: bileşeni, eylemi, ekranı, etiketi ve Pantrix'in kendi değerleriyle, anahtarın açık olup olmadığı gibi. Plan boş: kargo seçiminin anahtarı girmez, uygulamanın anahtarıdır ve kişisel veri olabilir. `tagKey`'i olmayan düğmenin etiketi de girmez: çağrının yerinden kurulmuştur, kod değişince değişir.
Every event the plan does not name goes as `ui_interaction`: with its component, its action, its screen, its tag and Pantrix's own values, such as whether the switch is on. The plan is empty: the shipping choice's key does not go in, as it is the app's key and may be personal data. Nor does the tag of the button with no `tagKey`: it is built from where the button is called, and changes when the code does.

> İzin
Consent

> Kullanıcı evet demeden bağlayıcı hiçbir olayı toplamaz. Evet deyince olaylar kuyrukta bekler ve beşi dolunca ya da "Şimdi gönder"le gider. İzin geri alınınca bekleyenler atılır. Altta bağlayıcının günlüğü, en yenisi üstte.
Until the user says yes, the connector collects no event. Once they do, the events wait in the queue and go when five of them wait, or with "Send now". When consent is taken back, what waits is dropped. Underneath is the connector's log, the newest on top.

> Ağ yokken
Offline

> Ağ kapalı başlar. Düğmeye birkaç kez bas: üç olayda bir gönderim denenir, başaramaz ve bir, iki, dört saniye sonra yeniden denenir. Kuyruk altı olay tutar, dolunca en eskisi atılır. Ağı aç: bekleyenler bir sonraki denemede, oldukları sırayla gider.
The network is off to begin with. Press the button a few times: a send is tried every three events, fails, and is tried again after one, two, four seconds. The queue keeps six events; when it is full the oldest is dropped. Turn the network on: what waits goes at the next try, in the order it happened.

> Bir uygulamanın Pantrix'in olaylarını analitik ürününe bağladığı sınıf: `PantrixTheme(analytics = …)`'ya verilen bağlayıcı. Olayların hangi adla gittiği, ne zaman gönderildiği, ağ yokken ne olduğu ve içlerinde neyin asla bulunmadığı onun kararlarıdır. Bu sayfadaki bağlayıcı, samples/pantrix-analytics örneğinin `ProductAnalytics`'idir.
The class with which an app connects Pantrix's events to its analytics product: the connector given to `PantrixTheme(analytics = …)`. Under which name the events go, when they are sent, what happens while there is no network and what is never in them are its decisions. The connector on this page is `ProductAnalytics`, from the samples/pantrix-analytics sample.

> **İzleme planı.** `TrackingPlan`, bir bileşenin etiketiyle ve eylemiyle anlatılan olaylara ürünün adlarını verir ve her birinin hangi değerleri taşıdığını söyler.
**Tracking plan.** `TrackingPlan` gives the product's names to the events told by a component's tag and action, and says which values each of them carries.

> **Genel olay.** Planın adlandırmadığı her olay tek bir `ui_interaction` olarak gider: bileşeni, eylemi, ekranı, anahtardan kurulmuş etiketi ve Pantrix'in kendi değerleriyle. Uygulamanın anahtarları ve çağrının yerinden kurulan etiketler girmez.
**Generic event.** Every event the plan does not name goes as one `ui_interaction`: with its component, its action, its screen, the tag built from its key and Pantrix's own values. The app's keys and the tags built from where a component is called do not go in.

> **İzin.** Kullanıcı evet demeden hiçbir olay toplanmaz; izin geri alınınca bekleyenler atılır.
**Consent.** Until the user says yes, no event is collected; when consent is taken back, what waits is dropped.

> **Gönderim.** `track` olayı kuyruğa koyar ve döner. Olaylar paket paket ve UI iş parçacığının dışında gider: paket dolunca, ilk olayı yeterince bekleyince ya da uygulama `flush()` deyince.
**Sending.** `track` puts the event in the queue and returns. The events go in batches and off the UI thread: when a batch is full, when its first event has waited long enough, or when the app calls `flush()`.

> **Ağ yokken.** Olaylar bekler; gönderim gittikçe uzayan aralıklarla yeniden denenir ve olaylar ürüne oldukları sırayla varır. Kuyruk dolunca en eskisi atılır.
**Offline.** The events wait; the send is tried again at ever longer intervals, and the events reach the product in the order they happened. When the queue is full the oldest is dropped.

> **Metin yok.** Yazılan bir metin hiçbir Pantrix olayına girmez, bağlayıcının gönderdiği hiçbir şeye de. Örneğin anlatımı samples/pantrix-analytics/README.md'de, olayların hepsi docs/guide/analytics/ANALYTICS_GUIDE.md'de.
**No text.** A text that was typed goes into no Pantrix event, nor into anything the connector sends. The sample is described in samples/pantrix-analytics/README.md, and every event in docs/guide/analytics/ANALYTICS_GUIDE.md.

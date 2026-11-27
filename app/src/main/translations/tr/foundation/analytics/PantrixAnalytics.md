# foundation/analytics/PantrixAnalytics.kt

> Sink for `PantrixUiEvent`.
`PantrixUiEvent`'lerin gittiği yer.

> Defaults to a no-op, so the cost of components emitting events unconditionally is one virtual call into an empty body. Products wire their own SDK in through `PantrixTheme(analytics = ...)`; Pantrix itself depends on no analytics vendor.
Varsayılanı hiçbir şey yapmaz. Böylece bileşenlerin olaylarını koşulsuz bildirmesinin maliyeti, boş bir gövdeye yapılan tek bir sanal çağrıdır. Ürünler kendi SDK'larını `PantrixTheme(analytics = ...)` ile bağlar. Pantrix'in kendisi hiçbir analitik sağlayıcısına bağımlı değildir.

> A component built on a Pantrix control, as a field of dates on two text fields, hears that control's events beside its own, and one press is counted twice. It gives the control a sink of its own with `LocalPantrixAnalytics`, which drops what the component reports itself and hands the rest on under the component's name: `PantrixPageSize` does so with the select it is built on.
Bir Pantrix kontrolünün üstüne kurulan bir bileşen, iki metin alanı üstüne kurulan bir tarih alanı gibi, o kontrolün olaylarını kendi olaylarının yanında duyar ve tek bir basış iki kez sayılır. Bileşen kontrole `LocalPantrixAnalytics` ile kendi alıcısını verir: bu alıcı bileşenin kendi bildirdiğini atar, kalanını bileşenin adıyla iletir. `PantrixPageSize`, üstüne kurulduğu select ile böyle yapar.

> Called with each `event` a component emits, as it happens, on the UI thread. A sink hands the event on and returns: what takes time, sending above all, is done off this thread.
Bir bileşenin bildirdiği her `event` ile, bildirildiği anda ve UI thread'inde çağrılır. Olayların gittiği yer olayı iletir ve döner: zaman alan iş, en başta göndermek, bu thread'in dışında yapılır.

> The sink that drops every event: where a theme reports to unless it is given one.
Her olayı bırakan alıcı: kendisine bir alıcı verilmeyen bir temanın bildirdiği yer.

> A UI interaction, described by identity rather than content: which component it was, what happened, and on which screen.
Arayüzdeki bir etkileşim, içeriğiyle değil kimliğiyle tarif edilir: hangi bileşen olduğu, ne olduğu ve hangi ekranda olduğu.

> **Text the user typed or read never goes in here.** A field reports that it took the focus or was cleared, never what it holds, and a test of every component that takes text holds that. A value out of a closed set does go in: a selection is reported by the key of what was selected, a page by its number. Some of `props` are the app's own keys, and an app whose keys are personal data sends that data with them: `docs/guide/analytics/ANALYTICS_GUIDE.md` names the components that report them.
**Kullanıcının yazdığı ya da okuduğu metin buraya asla girmez.** Bir alan odağı aldığını ya da temizlendiğini bildirir, içinde ne olduğunu asla; metin alan her bileşenin bir testi bunu tutar. Kapalı bir kümeden gelen bir değer girer: bir seçim, seçilenin anahtarıyla, bir sayfa numarasıyla bildirilir. `props`'un bir kısmı uygulamanın kendi anahtarlarıdır; anahtarları kişisel veri olan bir uygulama o veriyi onlarla gönderir: onları bildiren bileşenleri `docs/guide/analytics/ANALYTICS_GUIDE.md` sayar.

> Component name, e.g. `Button`.
Bileşenin adı, örneğin `Button`.

> What happened, in the component's own word: `click`, `toggle`, `select`, `open`, `dismiss`, `focus`, `expand`, and others the guide lists by component.
Ne olduğu, bileşenin kendi sözcüğüyle: `click`, `toggle`, `select`, `open`, `dismiss`, `focus`, `expand` ve rehberin bileşen bileşen saydığı ötekiler.

> The component's automation tag, the same identity tests bind to, whatever the `TestTagPolicy`: built from its `tagKey`, or, where it has none, from the place it was called from, which changes with the code around it. Null for an event an app reports without one.
Bileşenin otomasyon etiketi, yani testlerin bağlandığı kimliğin aynısı, `TestTagPolicy` ne olursa olsun: `tagKey`'inden, yoksa çağrıldığı yerden kurulur; o yer de çevresindeki kodla değişir. Bir uygulamanın etiketsiz bildirdiği bir olayda null.

> The enclosing `TestScope` chain, e.g. `Checkout.PaymentForm`, or null outside one.
Çevresindeki `TestScope` zinciri, örneğin `Checkout.PaymentForm`. Bir `TestScope`'un dışındaysa null.

> The event's values, of three kinds: Pantrix's own words and yes-or-no values, such as `variant`, `via` and `state`; numbers, such as `index`, `page` and `count`; and keys the app gave the component, such as `row`, `option` and `destination`.
Olayın değerleri, üç türde: Pantrix'in kendi sözcükleri ve evet ya da hayır değerleri, `variant`, `via` ve `state` gibi; sayılar, `index`, `page` ve `count` gibi; uygulamanın bileşene verdiği anahtarlar, `row`, `option` ve `destination` gibi.

> Where the components here report their events: `PantrixTheme(analytics = …)`. An app's own code reads it to report its own events to the same place.
Buradaki bileşenlerin olaylarını bildirdiği yer: `PantrixTheme(analytics = …)`. Uygulamanın kendi kodu da kendi olaylarını aynı yere bildirmek için onu okur.

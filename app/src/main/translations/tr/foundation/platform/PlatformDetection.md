# foundation/platform/PlatformDetection.kt

> Whether animations are off system-wide: the animator duration scale set to zero, Android's nearest thing to a "reduce motion" setting.
Animasyonların sistem genelinde kapalı olup olmadığı: sıfıra indirilmiş animasyon süresi ölçeği, Android'in "hareketi azalt" ayarına en yakın şeyi.

> Feeds `PantrixMotion.reduceMotion`, which collapses every duration to zero. Components never check this themselves; they ask `motion.duration(...)`, so honouring the setting is one decision instead of a rule each component has to remember.
Her süreyi sıfıra indiren `PantrixMotion.reduceMotion`'ı besler. Bileşenler bunu hiçbir zaman kendileri denetlemez; `motion.duration(...)`'a sorarlar; böylece ayara uymak, her bileşenin hatırlaması gereken bir kural değil tek bir karardır.

> Android's "high contrast text" accessibility setting, read from the secure settings: what thickens the focus ring.
Android'in "yüksek karşıtlıklı metin" erişilebilirlik ayarı, güvenli ayarlardan okunur: odak halkasını kalınlaştıran.

> Dark mode is deliberately absent from this file: Compose already provides `isSystemInDarkTheme()`, and reimplementing it would be a worse copy of something maintained upstream.
Koyu tema bu dosyada bilerek yoktur: Compose `isSystemInDarkTheme()`'i zaten verir ve onu yeniden yazmak, kaynağında bakımı yapılan bir şeyin daha kötü bir kopyası olurdu.

> Whether the system is set to tell things apart by more than their colour: the colour correction a colour-blind user turns on, read from the secure settings.
Sistemin şeyleri renklerinden fazlasıyla ayırmaya ayarlı olup olmadığı: renk körü bir kullanıcının açtığı renk düzeltmesi, güvenli ayarlardan okunur.

> Feeds a chart's patterns, where its style leaves them to the system: a series that colour alone tells apart from the next is told by a texture too.
Stili onları sisteme bıraktığında bir grafiğin desenlerini besler: bir sonrakinden yalnızca rengiyle ayrılan bir seri bir dokuyla da ayrılır.

> The system's locale, including writing direction: the configuration's first locale, followed when it changes.
Sistemin yerel ayarı, yazı yönü de içinde: yapılandırmanın ilk yerel ayarı, değiştikçe izlenir.

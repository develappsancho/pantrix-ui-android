# components/overlay/inspector/DiagnosticsInspector.kt

> What a theme's diagnostics have found, shown over the app: a button with their number, a list of them, and an outline around the node of the one chosen.
Bir temanın teşhislerinin bulduğu, uygulamanın üstünde gösterilir: sayılarını taşıyan bir düğme, bir listesi ve seçilenin düğümünün çevresinde bir çerçeve.

> debug overlay, accessibility checker, findings list, dev tools, audit
hata ayıklama katmanı, erişilebilirlik denetleyicisi, bulgular listesi, geliştirici araçları, denetim

> Shows over an app what its theme's diagnostics have found: a button with the number of findings, and on its press a sheet that lists them, each with its check, where it was found and what puts it right. A finding chosen in the list is outlined where its node stands, until the screen is next pressed. While nothing has been found, nothing is shown.
Bir uygulamanın üstünde, temasının tanılamasının bulduğunu gösterir: bulguların sayısıyla bir düğme ve basınca onları listeleyen bir sheet; her bulgu denetimiyle, bulunduğu yerle ve onu neyin düzelttiğiyle. Listede seçilen bir bulgu, ekrana bir sonraki basışa kadar düğümünün durduğu yerde çerçevelenir. Hiçbir şey bulunmamışken hiçbir şey gösterilmez.

> It holds the app's screen: `content` is laid out as it would be without it, and gets every press, the one that takes an outline away among them. A release build leaves it out, as it leaves the diagnostics off.
Uygulamanın ekranını tutar: `content` onsuz nasıl yerleşecekse öyle yerleşir ve her basışı alır, bir çerçeveyi kaldıran basış da bunlardandır. Bir yayın sürümü, tanılamayı kapalı bıraktığı gibi onu da dışarıda bırakır.

> what the theme's diagnostics have found: the `diagnostics` of the theme around `content`.
temanın tanılamasının bulduğu: `content`'in çevresindeki temanın `diagnostics`'i.

> applied to the box that holds `content` and the inspector over it.
`content`'i ve üstündeki inspector'ı tutan kutuya uygulanır.

> where the button stands over `content`.
düğmenin `content`'in üstünde durduğu yer.

> a locale-independent key for automation: the inspector's tag is `DiagnosticsInspector_<tagKey>`, and its button's, its list's and its findings' are made from the key.
dilden bağımsız bir otomasyon anahtarı: inspector'ın etiketi `DiagnosticsInspector_<tagKey>`'dir; düğmesininki, listesininki ve bulgularınınki bu anahtardan yapılır.

> the app's screen.
uygulamanın ekranı.

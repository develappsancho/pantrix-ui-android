# foundation/diagnostics/GraphCycle.kt

> Tells the theme's diagnostics, while they are on, of the links of a graph drawn by `component` that close a circle: any in `cycles` is reported as `PantrixCheck.GraphCycle`, with each written as the app would name it, `a → b`. None is reported for an empty list.
Temanın tanılamasına, açıkken, `component`'in çizdiği bir grafiğin döngüyü kapatan bağlarını söyler: `cycles`'taki her bağ `PantrixCheck.GraphCycle` olarak bildirilir, her biri uygulamanın andığı gibi, `a → b` diye yazılır. Boş bir liste için hiçbir şey bildirilmez.

> The component's name in a finding, e.g. `Graph`.
Bileşenin bir bulgudaki adı, örneğin `Graph`.

> The links that close a circle, each as `from → to`.
Döngüyü kapatan bağlar, her biri `from → to` diye.

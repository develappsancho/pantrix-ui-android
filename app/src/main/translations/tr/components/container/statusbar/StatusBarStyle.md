# components/container/statusbar/StatusBarStyle.kt

> `PantrixStatusBar`'s geometry: how tall the bar is, the room at its two ends and the room between two items. Its buttons are pressed past it, up to Android's touch target, rather than made taller.
`PantrixStatusBar`'ın geometrisi: barın boyu, iki ucundaki yer ve iki öğenin arasındaki yer. Düğmeleri uzatılmaz, Android'in dokunma hedefine kadar barın dışından basılır.

> How tall the bar is, under its line: 32dp.
Barın, çizgisinin altındaki boyu: 32dp.

> The room at the bar's start and its end.
Barın başındaki ve sonundaki yer.

> The room between two items. A button is pressed in half of it on either side, where it is narrower than the touch target.
İki öğenin arasındaki yer. Dokunma hedefinden dar bir düğme, iki yanında bu yerin yarısında da basılır.

> A `PantrixStatusBar`'s own colours, where they are not the theme's.
Bir `PantrixStatusBar`'ın temanınkiler olmadığı yerde kendi renkleri.

> The bar's fill: the theme's `background`, a step from the `surface` of the panes over it.
Barın dolgusu: temanın `background`'u, üstündeki bölmelerin `surface`'inden bir adım ayrı.

> The line over the bar: the theme's `divider`.
Barın üstündeki çizgi: temanın `divider`'ı.

> Its words, a button's among them: the theme's `textSecondary`, quieter than a pane's.
Sözcükleri, bir düğmeninkiler de: temanın `textSecondary`'si, bir bölmeninkinden sessiz.

> The words of a button that is selected, as one that shows a pane while the pane is shown: the theme's `primary` colour.
Seçili bir düğmenin sözcükleri, bir bölmeyi gösteren düğmenin bölme gösterilirkenki gibi: temanın `primary` rengi.

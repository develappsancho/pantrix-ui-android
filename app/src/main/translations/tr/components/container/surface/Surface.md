# components/container/surface/Surface.kt

> A themed background that gives everything inside it the content colour that reads on it.
İçindeki her şeye üstünde okunan içerik rengini veren, temalı bir zemin.

> background, container, paper, box, themed background
yüzey, zemin, arka plan, kap, temalı arka plan

> A container that paints `color` in `shape` and clips its content to it, with an optional one-dp `border` and a shadow of `elevation`.
`color` rengini `shape` şeklinin içine boyayan ve içeriğini o şekle kırpan bir kapsayıcı. İstenirse `border` ile 1dp'lik bir kenarı, `elevation` ile bir gölgesi olur.

> What it holds draws in `contentColor`, or else in the colour that reads on `color` where that is a role's fill: a `PantrixText` or a `PantrixIcon` inside takes it without being told. On the theme's `surface`, on its `background` and on a colour the theme does not have, the surface gives none, whatever it stands on itself: each component inside draws in its own default, a text in `textPrimary` and an icon in `onSurface`.
İçindekiler `contentColor` ile çizilir. O verilmezse, `color` bir rolün dolgusu olduğunda onun üstünde okunan renkle çizilir: içindeki bir `PantrixText` ya da `PantrixIcon` bu rengi kendisine söylenmeden alır. Temanın `surface`'ı ve `background`'u üstünde, bir de temada olmayan bir renkte yüzey içerik rengi vermez, kendisi neyin üstünde durursa dursun: içindeki her bileşen kendi varsayılanıyla çizilir, yazı `textPrimary`, ikon `onSurface` ile.

> the surface's modifier: its size and its place.
yüzeyin modifier'ı: boyutu ve yeri.

> the fill painted in `shape`: the theme's `surface` by default.
`shape` içinde boyanan dolgu: varsayılanı temanın `surface`'ı.

> the colour what the surface holds draws in; unspecified for the one that reads on `color`.
yüzeyin tuttuklarının çizildiği renk; `color`'ın üstünde okunan renk için belirtilmemiş.

> the shape the fill is painted in and the content clipped to.
dolgunun boyandığı ve içeriğin kırpıldığı şekil.

> the colour of a one-dp border around `shape`; unspecified for none.
`shape`'in çevresindeki bir dp'lik kenarlığın rengi; kenarlık olmasın diye belirtilmemiş.

> how high the surface stands: the height its shadow is drawn from.
yüzeyin ne kadar yüksekte durduğu: gölgesinin çizildiği yükseklik.

> a shadow drawn as a page draws one, offset, blurred and coloured, under the surface: none unless given. It goes with `elevation` or in its place, as the design writes its shadows.
yüzeyin altına, bir sayfanın çizdiği gibi kaydırılmış, bulanıklaştırılmış ve renklendirilmiş çizilen bir gölge: verilmezse yok. Tasarımın gölgelerini yazdığı gibi `elevation` ile birlikte ya da onun yerine gelir.

> what the surface holds, drawn in its content colour and clipped to `shape`.
yüzeyin taşıdığı içerik; içerik renginde çizilir ve `shape`'e kırpılır.

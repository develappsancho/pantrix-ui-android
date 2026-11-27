# components/container/showcase/ShowcaseScaffoldStyle.kt

> `PantrixShowcaseScaffold`'s geometry: how the room is shared between the showcase and the form, how wide the form is, the rooms inside each side, and the card it stands as in a wide window.
`PantrixShowcaseScaffold`'un geometrisi: yerin vitrinle form arasında nasıl paylaşıldığı, formun ne kadar geniş olduğu, her tarafın içindeki boşluklar ve geniş pencerede durduğu kart.

> The rooms follow the density; the widths, the corners and the shadow do not. Its colours are not part of its style: they are `ShowcaseScaffoldColors`.
Boşluklar yoğunluğa uyar; genişlikler, köşeler ve gölge uymaz. Renkleri stilinin parçası değildir: onlar `ShowcaseScaffoldColors`'tır.

> How much of the room the showcase takes beside the form, more than nought and less than one: half. A fold that divides the room shares it instead.
Vitrinin formun yanında yerin ne kadarını aldığı, sıfırdan çok ve birden az: yarısı. Yeri ikiye bölen bir katlanma yeri olduğunda yeri o paylaştırır.

> How wide the form, its header and its footer are at the most, in the middle of their side: 440dp.
Formun, üst kısmının ve alt kısmının, taraflarının ortasında en fazla ne kadar geniş olduğu: 440dp.

> The room between the edges of the form's side and what it holds: 24dp.
Form tarafının kenarlarıyla tuttukları arasındaki boşluk: 24dp.

> The room between the header, the form and the footer: 24dp.
Üst kısım, form ve alt kısım arasındaki boşluk: 24dp.

> The room between the edges of the showcase and what it holds: 24dp. The showcase's background runs to its edges.
Vitrinin kenarlarıyla tuttukları arasındaki boşluk: 24dp. Vitrinin zemini kenarlarına kadar uzanır.

> The room around the showcase, inside its side, where it stands as a panel of its own: none, so that it reaches its side's edges.
Vitrin kendi başına bir panel olarak durduğunda, tarafının içinde çevresindeki boşluk: yok, vitrin tarafının kenarlarına uzansın diye.

> The showcase's corners where it is inset: large. Not inset, it has the corners of what it stands in.
İçeriden durduğunda vitrinin köşeleri: büyük. İçeriden durmadığında içinde durduğunun köşelerini alır.

> How wide the card the scaffold stands as in a wide window is at the most: 1120dp.
Scaffold'un geniş pencerede durduğu kartın en fazla ne kadar geniş olduğu: 1120dp.

> How tall that card is at the most: 760dp. A card with no showcase is as tall as its form.
O kartın en fazla ne kadar uzun olduğu: 760dp. Vitrinsiz bir kart formu kadar uzundur.

> The room between that card and the window's edges, past the system's bars: 32dp.
O kartla pencerenin kenarları arasındaki, sistem çubuklarından sonraki boşluk: 32dp.

> That card's corners: large.
O kartın köşeleri: büyük.

> The shadow under that card: 2dp.
O kartın altındaki gölge: 2dp.

> The room above and below what a bar of the form's side holds: 12dp.
Form tarafındaki bir bar'ın tuttuklarının üstündeki ve altındaki boşluk: 12dp.

> What `PantrixShowcaseScaffold` is painted with: a colour that is set is used, and one that is left out is the theme's.
`PantrixShowcaseScaffold`'un boyandığı renkler: verilen bir renk kullanılır, verilmeyen temanınkidir.

> The showcase's fill, under its background: the theme's primary colour.
Vitrinin dolgusu, zemininin altında: temanın birincil rengi.

> What the showcase holds is drawn in, unless a child sets a colour of its own: the colour the theme pairs with `showcase` where that is one of its own, and the one on its primary colour otherwise. A fill the theme does not have is to be given its content too.
Bir çocuğu kendi rengini vermedikçe vitrinin tuttuklarının çizildiği renk: `showcase` temanın kendi renklerinden biriyse temanın onunla eşlediği renk, değilse birincil rengin üstündeki. Temada olmayan bir dolguya içeriğinin rengi de verilmelidir.

> The form's side: the theme's surface, as a card's.
Formun tarafı: bir kartınki gibi temanın yüzeyi.

> What the card stands on in a wide window, under the backdrop the scaffold is given: the theme's background.
Geniş pencerede kartın üstünde durduğu, scaffold'a verilen zeminin altında: temanın arka planı.

> The shade laid over the showcase's background with a `ShowcaseScrim`: the theme's scrim.
Bir `ShowcaseScrim` ile vitrinin zemininin üstüne serilen gölge: temanın scrim'i.

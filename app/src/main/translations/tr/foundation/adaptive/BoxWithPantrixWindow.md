# foundation/adaptive/BoxWithPantrixWindow.kt

> A box that tells its content the room it is given, as a window is told: for a component that changes with the room it has and not with the window. A table that is a list where it is narrow asks its own box, since inside a narrow pane of a wide window the window is still wide:
İçeriğine, kendisine verilen yeri bir pencere gibi söyleyen kutu: pencereye göre değil, kendi yerine göre değişen bir bileşen içindir. Dar yerde liste olan bir tablo kendi kutusuna sorar, çünkü geniş bir pencerenin dar bir panelinde pencere yine geniştir:

> The box is `BoxWithConstraints` underneath, and what it tells is the most room it may take: its `maxWidth` and `maxHeight`. Whatever a screen asks the window, the `content` asks the window it is given: `isNarrow`, `byWidth`, `widthClass >= …`.
Kutunun altında `BoxWithConstraints` vardır ve söylediği, alabileceği en fazla yerdir: onun `maxWidth` ve `maxHeight`'ı. Bir ekran pencereye ne soruyorsa `content` de kendisine verilen pencereye onu sorar: `isNarrow`, `byWidth`, `widthClass >= …`.

> The box is classed by `breakpoints`, which are those of the window in effect unless given: a product that classes its window by bounds of its own has its components classed by the same.
Kutu `breakpoints` ile sınıflanır; verilmezse bunlar geçerli pencerenin sınırlarıdır: penceresini kendi sınırlarıyla sınıflayan bir ürünün bileşenleri de aynı sınırlarla sınıflanır.

> A reader of a class of the box is composed again when that class changes, and not at every size as the content of `BoxWithConstraints` is. A reader of its `size` follows every change. The box is one object while its room changes.
Kutunun bir sınıfını okuyan, o sınıf değişince yeniden kurulur; `BoxWithConstraints`'in içeriği gibi her boyutta değil. `size`'ını okuyan her değişimi izler. Yeri değişirken kutu aynı nesnedir.

> Inside a page that scrolls there is no end to the height a box may take: its height class is Expanded and it is never short. Ask the box about the width and the window about the height.
Kaydırılan bir sayfanın içinde bir kutunun alabileceği yüksekliğin sonu yoktur: yükseklik sınıfı Expanded'dır ve kutu hiçbir zaman kısa değildir. Genişlik kutuya, yükseklik pencereye sorulur.

> The box is flat. A fold is the window's, and where it crosses the box is not known here: ask the window.
Kutu düzdür. Kat yeri pencerenindir ve kutuyu nerede kestiği burada bilinmez: pencereye sorulur.

> `PantrixTheme.window` and `responsive` inside the box still ask the window. Where everything inside is to ask the box instead, a pane whose content is a screen of its own, hand the box on: `CompositionLocalProvider(LocalPantrixWindow provides box) { … }`.
Kutunun içinde `PantrixTheme.window` ve `responsive` yine pencereye sorar. İçteki her şeyin kutuya sorması isteniyorsa, içeriği kendi başına bir ekran olan bir panelde olduğu gibi, kutu içeridekilere aktarılır: `CompositionLocalProvider(LocalPantrixWindow provides box) { … }`.

> Like `BoxWithConstraints`, the box composes its content while it is measured, so it cannot be asked its intrinsic size: it does not go in a row or a column that is sized by `IntrinsicSize`.
`BoxWithConstraints` gibi kutu da içeriğini ölçülürken kurar, bu yüzden ona intrinsic boyutu sorulamaz: `IntrinsicSize` ile boyutlanan bir satırın ya da sütunun içine konmaz.

> The box's own modifier. The room it tells is the room this leaves it.
Kutunun kendi modifier'ı. Kutunun söylediği yer, bu modifier'ın ona bıraktığı yerdir.

> Where the content is placed in the box when it is smaller than the box.
İçerik kutudan küçükse kutunun içinde nereye yerleştirildiği.

> Whether the content is to be at least as large as the least size of the box.
İçeriğin en az kutunun en küçük boyutu kadar büyük olup olmayacağı.

> The bounds the box is classed by.
Kutunun sınıflandığı sınırlar.

> The box's content, given the room as a window.
Kutunun içeriği; yer ona bir pencere olarak verilir.

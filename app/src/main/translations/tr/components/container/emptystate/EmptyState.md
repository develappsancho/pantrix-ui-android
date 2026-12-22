# components/container/emptystate/EmptyState.kt

> What a place shows while it has nothing to show: an icon, a title, a line of what to do there and an action, in the middle of its room.
Bir yerin gösterecek bir şeyi yokken gösterdiği: bir ikon, bir başlık, orada ne yapılacağını söyleyen bir satır ve bir eylem, yerinin ortasında.

> empty state, no results, nothing here, blank slate, zero state, placeholder
boş hâl, sonuç yok, burada bir şey yok, boş sayfa, sıfır hâl, yer tutucu

> What a place shows while it has nothing to show: a list before its first item, a search that found nothing, a pane that waits for a document. It says what the place is for and what to do there, and gives the way to do it.
Bir yerin gösterecek bir şeyi yokken gösterdiği: ilk öğesinden önceki bir liste, hiçbir şey bulamayan bir arama, bir belge bekleyen bir bölme. Yerin ne için olduğunu ve orada ne yapılacağını söyler, yapmanın yolunu da verir.

> **Its parts.** An `icon` on the theme's neutral fill, in a circle unless the style gives a tile, a `title` in the title's type, a `description` under it in the callout's, unless the style gives other roles or weights, and an `action` under them all: the app's own button, which it tags and whose press it hears. Only the title is needed.
**Parçaları.** Temanın nötr dolgusunda, stil köşeli bir kutu vermedikçe bir dairede `icon`; stil başka roller ya da kalınlıklar vermedikçe title yazısında `title`, altında callout yazısında `description`; hepsinin altında `action`: uygulamanın kendi düğmesi, onun etiketlediği ve basışını duyduğu. Yalnızca başlık gerekir.

> **Its place.** It fills the width it is given, and stands in the middle of it: the title and the description run no wider than the style's `maxTextWidth`, centred. Its height is what it holds: a screen centres it in a taller room by the box it puts it in.
**Yeri.** Verilen genişliği doldurur ve ortasında durur: başlık ve açıklama stilin `maxTextWidth`'inden geniş akmaz, ortalıdır. Yüksekliği tuttuğu kadardır: bir ekran onu daha yüksek bir yerde, içine koyduğu kutuyla ortalar.

> **To a screen reader** the title and the description are one thing, read as they come; the action is read after them, as the button it is. The icon is not read: the title says what it shows.
**Ekran okuyucuya** başlık ve açıklama tek bir şeydir, geldikleri gibi okunur; eylem onlardan sonra, olduğu düğme olarak okunur. İkon okunmaz: ne gösterdiğini başlık söyler.

> what the place has none of, or what it waits for: `Nothing opened yet`.
yerin neyi olmadığı ya da neyi beklediği: `Henüz bir şey açılmadı`.

> the empty state's modifier. It fills the width it is given.
boş hâlin modifier'ı. Verilen genişliği doldurur.

> what to do there, in a line or two, or null for the title alone.
orada ne yapılacağı, bir iki satırda; yalnızca başlık için null.

> what the place holds when it is not empty, drawn over the title in a circle, or in the shape the style's `iconShape` gives, or null for none.
yer boş değilken neyi tuttuğu, başlığın üstünde bir dairede ya da stilin `iconShape`'inin verdiği şekilde çizilir; hiçbiri için null.

> what is done about it, under the words: the app's own button, `PantrixButton`, which is tagged by the app. Null for none.
bunun için ne yapılacağı, sözlerin altında: uygulamanın kendi düğmesi, `PantrixButton`; onu uygulama etiketler. Hiçbiri için null.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
bu çağrının kendi stili: kapsayan her stilin üstünde, yoğunluğun altında. Yalnızca verdiği alanlar değişir.

> this empty state's own colours, where they are not the theme's: the ones set here, with the theme's for the rest.
bu boş hâlin, temanınkiler olmadığı yerdeki kendi renkleri: burada verilenler, gerisi temanınkiler.

> the empty state's automation key: it is `EmptyState_<tagKey>`.
boş hâlin otomasyon anahtarı: boş hâl `EmptyState_<tagKey>` olur.

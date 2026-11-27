# foundation/a11y/ScrollPadding.kt

> Says what the content of a scroller keeps free at its ends, so that what is asked to be shown is shown inside it: clear of a bar the content scrolls beneath, and not at the scroller's very edge.
Bir kaydırıcının içeriğinin sonlarında ne kadar boşluk bıraktığını söyler; böylece gösterilmesi istenen şey o boşluğun içinde gösterilir: içeriğin altından kaydığı bar'ın üstünde, kaydırıcının tam kenarında değil.

> Whatever scrolls an element brings it into view when it takes the focus, and no further than the scroller's own edge. Where the content scrolls beneath a bar, as a scaffold's content does that is padded by the bars' share, that edge is behind the bar: the focus of a keyboard goes where it cannot be seen, and the page fails WCAG 2.2's 2.4.11, Focus Not Obscured. With this on the content, every asking to show something in it, the focus's own and any other, is made larger by `padding` as it passes, and the scroller shows the element that far from its edge: above the bar.
Bir öğeyi kaydıran her şey, öğe odağı alınca onu görünür alana getirir, ama kaydırıcının kendi kenarından öteye değil. İçerik bir bar'ın altından kayıyorsa, bar'ların payı kadar boşluk verilen bir scaffold içeriğinde olduğu gibi, o kenar bar'ın arkasıdır: klavyenin odağı görünmeyen bir yere gider ve sayfa WCAG 2.2'nin 2.4.11 ölçütünü (Focus Not Obscured) karşılamaz. Bu modifier içeriğin üstündeyken, içindeki bir şeyi gösterme isteklerinin her biri, odağınki de başkası da, geçerken `padding` kadar büyütülür ve kaydırıcı öğeyi kenarından o kadar içeride gösterir: bar'ın üstünde.

> It goes on what is scrolled, inside the scroller, and adds no padding of its own: it says what the content has.
Kaydırılanın üstüne, kaydırıcının içine konur ve kendisi boşluk eklemez: içeriğin bıraktığı boşluğu söyler.

> On the content of a row or a column that scrolls, after the scroll and before the padding it speaks of: `Modifier.verticalScroll(state).scrollPadding(padding).padding(padding)`.
Kayan bir satırın ya da sütunun içeriğinde, kaydırmadan sonra ve sözünü ettiği boşluktan önce: `Modifier.verticalScroll(state).scrollPadding(padding).padding(padding)`.

> On each item of a lazy list or grid whose `contentPadding` is `padding`.
`contentPadding`'i `padding` olan bir lazy listenin ya da ızgaranın her öğesinde.

> A scroller that is asked for more than it holds scrolls nothing and hands the rest on as a drag of the user's, which moves a sheet it stands in. So in a row or a column no more is asked for than the content reaches: what is scrolled is found by its size, larger than its place, and the last element is shown as far from the edge as there is content after it. In a lazy list, and where the content fits its scroller, how far the content goes cannot be told, and all of `padding` is asked for: the content has to have that much at its ends, as it does where it was given the same padding. A scroller inside is not touched by this: it shows the element as it does by itself, and what is asked of the one around it comes through here.
Kendisinde olandan fazlası istenen bir kaydırıcı hiçbir şeyi kaydırmaz ve artanı kullanıcının bir sürüklemesi olarak üstündekine geçirir; bu, içinde durduğu bir sheet'i oynatır. Bu yüzden bir satırda ya da sütunda içeriğin uzandığından fazlası istenmez: kaydırılan içerik boyundan bulunur, yerinden büyüktür, ve en sondaki öğe kenardan, ardında ne kadar içerik varsa o kadar içeride gösterilir. Lazy bir listede ve içeriğin kaydırıcısına sığdığı yerde içeriğin nereye kadar uzandığı bilinemez ve `padding`'in tamamı istenir: içeriğin sonlarında o kadar boşluk olmalıdır; aynı boşluk verildiyse vardır. İçerideki bir kaydırıcıya dokunulmaz: öğeyi kendi başına gösterdiği gibi gösterir, çevresindekinden istenen ise buradan geçer.

> A focus ring asks for its own room where the content reaches that far (`focusRing`). In a lazy list it cannot: there the list's content padding and this have the ring's room in them, `PantrixPlatform.focusRingReach`.
Odak halkası, içerik o kadar uzanıyorsa kendi yerini kendisi ister (`focusRing`). Lazy bir listede isteyemez: orada listenin içerik boşluğu ve bu değer halkanın yerini de içerir, `PantrixPlatform.focusRingReach`.

> docs/guide/scroll-padding/SCROLL_PADDING_GUIDE.md has the whole of it, and the same for a project without this library.
Bütünü docs/guide/scroll-padding/SCROLL_PADDING_GUIDE.md'dedir; bu kütüphaneyi kullanmayan bir proje için aynısı da orada.

> what the content has at each end, inside the scroller: the bars' share a scaffold hands its content, a lazy list's `contentPadding`. Start and end follow the layout's direction. Where the scroller itself ends above the keyboard, as with `imePadding`, a bar at its foot is behind the keyboard and covers none of it: there the keyboard's inset is taken off, `padding - WindowInsets.ime.asPaddingValues()`, or what is typed is shown a bar's height too high.
İçeriğin her kenarda, kaydırıcının içinde bıraktığı boşluk: bir scaffold'un içeriğine verdiği bar payı, bir lazy listenin `contentPadding`'i. Baş ve son, düzenin yönünü izler. Kaydırıcının kendisi klavyenin üstünde bitiyorsa, `imePadding` ile olduğu gibi, altındaki bar klavyenin arkasındadır ve kaydırıcının hiçbir yerini örtmez: orada klavyenin payı düşülür, `padding - WindowInsets.ime.asPaddingValues()`, yoksa yazılan şey bir bar boyu fazla yukarıda gösterilir.

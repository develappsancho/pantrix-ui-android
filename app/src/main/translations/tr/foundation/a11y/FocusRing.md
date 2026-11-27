# foundation/a11y/FocusRing.kt

> Draws the focus ring around the element, outside its bounds.
Odak halkasını öğenin çevresine, sınırlarının dışına çizer.

> The ring is `width` wide and leaves a gap as wide between itself and the element, so it stays apart from the element's own fill and border: a button filled in the ring's colour is still told apart from its ring. Its corners follow `shape`, grown by the gap and the ring, so a rounded element gets a ring with the same centre of curvature. A `width` of nothing draws no ring.
Halka `width` genişliğindedir ve öğeyle arasında o genişlikte bir boşluk bırakır; böylece öğenin kendi dolgusundan ve kenarından ayrı kalır: halkanın renginde dolu bir düğme de halkasından ayırt edilir. Köşeleri boşluk ve halka kadar büyütülmüş `shape`'i izler; yuvarlak bir öğe aynı eğrilik merkezli bir halka alır. Genişliği sıfır olan `width` halka çizmez.

> The ring is drawn, not laid out, so it takes no space. Put the modifier before any `clip` or layer in the element's own chain, which would cut it off, and leave the element room: an ancestor that clips cuts it off as well. `inset` draws it inside the bounds instead, for an element as wide or as tall as its container — a list row, a pane divider — whose ring outside would run past the container's edges.
Halka çizilir, yerleştirilmez; yer kaplamaz. Değiştiriciyi öğenin kendi zincirindeki her `clip`'ten ya da katmandan önce koy, yoksa onlar halkayı keser; öğeye yer bırak: kırpan bir üst öğe de onu keser. `inset` onu sınırların içine çizer: kabı kadar geniş ya da uzun bir öğe için, bir liste satırı ya da bir panel ayırıcısı gibi, dışarıdaki halkası kabın kenarlarını aşacak olan.

> Whatever scrolls the element brings it into view when it takes the focus, and no further than its own edge. As the ring appears it asks for the room it is drawn in as well, so that a row or a column that scrolls shows the ring whole and not the element with a side of its ring cut. Only what can be scrolled to is asked for: at the very end of what a scroller holds there is nothing past the element, and the scroller's content needs that room as padding, the ring and its gap, twice `width` (`PantrixPlatform.focusRingReach`). A lazy list is asked for the element alone: how far its items go on cannot be told from an item. There the room is the list's content padding, and each item says so with `scrollPadding`.
Öğeyi kaydıran ne varsa, öğe odağı alınca onu görünüre getirir, kendi kenarından ötesine değil. Halka belirirken çizildiği yeri de ister; böylece kayan bir satır ya da sütun halkayı bütün gösterir, halkasının bir yanı kesik bir öğe değil. Yalnızca kaydırılabilecek kadarı istenir: bir kaydırıcının tuttuğunun en sonunda öğenin ötesinde bir şey yoktur ve kaydırıcının içeriği o yeri iç boşluk olarak ister, halka ve boşluğu, `width`'in iki katı (`PantrixPlatform.focusRingReach`). Tembel bir listeden yalnızca öğe istenir: öğelerinin ne kadar sürdüğü bir öğeden anlaşılamaz. Orada yer listenin içerik boşluğudur ve her öğe bunu `scrollPadding` ile söyler.

> the element's interaction source, whose focus decides whether the ring is drawn.
öğenin etkileşim kaynağı; halkanın çizilip çizilmeyeceğini onun odağı belirler.

> the ring's colour: the theme's `focusRing`, or on a fill what is written on that fill, so that the ring reads there as the text does.
halkanın rengi: temanın `focusRing`'i, ya da bir dolgunun üstünde o dolgunun üstüne yazılan renk; böylece halka orada yazı gibi okunur.

> Whether a focus ring should be visible right now: the element is focused, no modal overlay is shown over it, and the focus came by the keyboard, or the theme shows the ring for every focus (`PantrixPlatform.showFocusRingOnlyForKeyboard`).
Bir odak halkasının şu an görünüp görünmeyeceği: öğe odakta, üstünde gösterilen bir modal yok, ve odak klavyeden geldi ya da tema halkayı her odakta gösteriyor (`PantrixPlatform.showFocusRingOnlyForKeyboard`).

> How the focus came is Compose's own `androidx.compose.ui.input.InputMode`, Touch or Keyboard: a key press puts the window in keyboard mode and a touch takes it out. It says nothing of how precise the pointing device is.
Odağın nasıl geldiği Compose'un kendi `androidx.compose.ui.input.InputMode`'udur, Touch ya da Keyboard: bir tuş basışı pencereyi klavye kipine sokar, bir dokunuş çıkarır. İşaret aygıtının ne kadar kesin olduğundan bir şey söylemez.

> Under a modal overlay the focus stays where it was, to be there again when the overlay closes, but no key reaches it: the ring is not shown there until the overlay has closed (`PantrixModalLayer`).
Bir modalın altında odak, modal kapanınca yine orada olmak için olduğu yerde kalır, ama ona hiçbir tuş ulaşmaz: halka orada modal kapanana kadar gösterilmez (`PantrixModalLayer`).

> the element's interaction source: the ring follows the focus it reports.
öğenin etkileşim kaynağı: halka onun bildirdiği odağı izler.

# components/navigation/navigationbar/NavigationBar.kt

> The app's top-level destinations along the bottom of the screen, one of them marked as where the app is: by a pill behind its icon, or by its colour alone where the style says so.
Uygulamanın üst düzey hedefleri ekranın altı boyunca, biri uygulamanın bulunduğu yer olarak işaretli: ikonunun arkasındaki bir hapla, ya da stil öyle diyorsa yalnızca rengiyle.

> bottom navigation, tab bar, bottom bar, bottom tabs, destinations
alt gezinme, sekme barı, alt bar, alt sekmeler, hedefler, gezinme barı

> The app's top-level destinations along the bottom of the screen, three to five of them, with the one the app is at marked.
Uygulamanın üst düzey hedefleri, ekranın alt kenarında: üç ile beş hedef, uygulamanın bulunduğu hedef işaretli olarak.

> Which destination the app is at is the screen's state: the bar is given its key in `selected`, and reports a press in `onSelect`. A press on the current destination is reported too: an app commonly takes that destination back to its top.
Uygulamanın hangi hedefte olduğu ekranın durumudur: bar'a o hedefin anahtarı `selected` ile verilir, bar da bir basışı `onSelect` ile bildirir. Bulunulan hedefe basılması da bildirilir: bir uygulama o hedefi çoğunlukla başına döndürür.

> The destinations share the bar's width. What marks the current one is the style's `NavigationBarStyle.indicator`: a pill behind its icon, or its colour alone where the style says so. A destination is a tab to TalkBack, which says its label, then what its badge says, and whether it is the one selected.
Hedefler bar'ın genişliğini paylaşır. Bulunulan hedefi neyin işaretlediğini stilin `NavigationBarStyle.indicator`'ı söyler: ikonunun arkasında bir hap, stil öyle diyorsa yalnızca rengi. TalkBack için bir hedef sekmedir: TalkBack etiketini, sonra rozetinin söylediğini ve seçili olup olmadığını söyler.

> A `PantrixNavigationRail` takes the same destinations and the same colours: a screen that shows the bar in a narrow window and the rail in a wide one gives both the one list.
`PantrixNavigationRail` aynı hedefleri ve aynı renkleri alır: dar pencerede bar'ı, geniş pencerede rayı gösteren bir ekran ikisine de aynı listeyi verir.

> In a `PantrixScaffold`'s bottom bar the bar is given the scaffold's `insets`: its fill runs behind the system's navigation bar, and its destinations stay clear of it.
`PantrixScaffold`'un alt bar'ında bar'a scaffold'un `insets`'i verilir: dolgusu sistemin gezinme çubuğunun arkasına uzanır, hedefleri çubuğun dışında kalır.

> **Labels.** `labels` say which destinations write their label under their icon: every one unless told otherwise. With `NavigationLabels.Selected` only the destination the app is at does. One that writes none is named by its label for TalkBack, and a tooltip shows it above the bar while a mouse rests on the icon, while the keyboard's focus is on it and after a long press.
**Etiketler.** `labels` hangi hedeflerin etiketini ikonunun altına yazacağını söyler: başka bir şey söylenmedikçe hepsi. `NavigationLabels.Selected` ile yalnızca uygulamanın bulunduğu hedef yazar. Yazmayanın adı TalkBack için yine etiketidir; bir fare ikonun üstünde beklerken, klavyenin odağı ondayken ve uzun basınca bar'ın üstünde bir tooltip onu gösterir.

> **Keyboard.** Each destination is a stop of Tab's, and the arrow keys take the focus from one to the next, along the bar, without choosing it: Enter or Space does.
**Klavye.** Her hedef Tab'ın bir durağıdır; ok tuşları odağı bar boyunca bir hedeften ötekine taşır ve onu seçmez: seçen Enter ya da boşluk tuşudur.

> the destinations, in order: three to five of them is what a bar is made for, though nothing counts them.
Hedefler, sırasıyla: bir bar üç ile beş hedef için yapılmıştır, ama onları hiçbir şey saymaz.

> the key of the destination the app is at, or null where it is at none of them.
Uygulamanın bulunduğu hedefin anahtarı; uygulama hiçbirinde değilse null.

> told the key of a destination that is pressed, the current one's too.
Basılan hedefin anahtarıyla çağrılır, bulunulan hedefe basılınca da.

> applied to the bar.
Bar'a uygulanır.

> which destinations write their label under their icon: every one unless told otherwise.
hangi hedeflerin etiketini ikonunun altına yazacağı: başka bir şey söylenmedikçe hepsi.

> the type the labels are set in: the theme's `footnote` unless given. Their colour is the bar's.
Etiketlerin yazı stili: verilmezse temanın `footnote` stili. Renklerini bar verir.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this call's own colours. Only the ones it sets change; the rest stay the theme's.
Bu çağrının kendi renkleri. Yalnızca verdikleri değişir, gerisi temanınki kalır.

> the room the bar keeps clear along the bottom edge and at its sides, with its fill behind it: what a scaffold gives its bottom bar.
bar'ın alt kenarda ve yanlarında boş tuttuğu yer, dolgusu arkasında: bir scaffold'un alt bar'ına verdiği.

> a locale-independent key for automation: the bar's tag is `NavigationBar_<tagKey>`, and its destinations are named inside it, `NavigationBar_<tagKey>.Item_<destination's key>`.
Otomasyon için, dilden bağımsız bir anahtar: bar'ın test etiketi `NavigationBar_<tagKey>` olur, hedefleri de onun içinde adlandırılır: `NavigationBar_<tagKey>.Item_<destination's key>`.

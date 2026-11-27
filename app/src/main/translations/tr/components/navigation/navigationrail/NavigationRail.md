# components/navigation/navigationrail/NavigationRail.kt

> The app's top-level destinations down the start edge of a wide window, one of them marked as where the app is, under an optional header: a navigation bar's destinations, stood on their side.
Geniş bir pencerenin baş kenarı boyunca uygulamanın üst düzey hedefleri, biri uygulamanın bulunduğu yer olarak işaretli, isteğe bağlı bir üst bölümün altında: yan yatırılmış bir gezinme barının hedefleri.

> side navigation, rail, vertical navigation, tablet navigation, nav rail
yan gezinme, ray, gezinme rayı, dikey gezinme, tablet gezinmesi

> The app's top-level destinations down the start edge of a wide window, with the one the app is at marked: the navigation bar's place on a tablet, an open foldable or a wide window of its own.
Uygulamanın üst düzey hedefleri, geniş bir pencerenin başlangıç kenarında alt alta, uygulamanın bulunduğu hedef işaretli olarak: tablette, açık bir katlanır telefonda ya da geniş bir pencerede navigation bar'ın yerini tutar.

> It takes a bar's destinations and is told where the app is as a bar is: the key of the current destination in `selected`, and a press reported in `onSelect`, the current destination's too. A screen that shows a bar in a narrow window and a rail in a wide one gives both the one list, and the one set of colours.
Bir bar'ın hedeflerini alır ve uygulamanın nerede olduğunu bar gibi öğrenir: bulunulan hedefin anahtarı `selected` ile verilir, bir basış `onSelect` ile bildirilir, bulunulan hedefe basılması da. Dar pencerede bar, geniş pencerede ray gösteren bir ekran ikisine de aynı listeyi ve aynı renk kümesini verir.

> The destinations stand one under another from the top, under an optional `header`: a button that opens a menu, or the screen's main action. Where they are taller than the rail they scroll, and the header stays. A destination is a tab to TalkBack, which says its label, then what its badge says, and whether it is the one selected.
Hedefler üstten başlayarak alt alta durur, isteğe bağlı bir `header`'ın altında: menüyü açan bir düğme ya da ekranın ana işi. Raydan uzun olduklarında kayarlar, başlık yerinde kalır. TalkBack için bir hedef sekmedir: TalkBack etiketini, sonra rozetinin söylediğini ve seçili olup olmadığını söyler.

> The rail is as tall as the room it is given, which has to have an end: a scaffold's side bar has. There it is given the scaffold's `insets`: its fill runs behind the system's bars, and what it holds stays clear of them.
Ray kendisine verilen yerin boyu kadardır ve o yerin bir sonu olmalıdır: bir scaffold'un yan bar'ının vardır. Orada raya scaffold'un `insets`'i verilir: dolgusu sistem çubuklarının arkasına uzanır, içindekiler çubukların dışında kalır.

> the destinations, in order: three to seven of them is what a rail is made for, though nothing counts them.
Hedefler, sırasıyla: bir ray üç ile yedi hedef için yapılmıştır, ama onları hiçbir şey saymaz.

> the key of the destination the app is at, or null where it is at none of them.
Uygulamanın bulunduğu hedefin anahtarı; uygulama hiçbirinde değilse null.

> told the key of a destination that is pressed, the current one's too.
Basılan hedefin anahtarıyla çağrılır, bulunulan hedefe basılınca da.

> applied to the rail.
Raya uygulanır.

> the type the labels are set in: the theme's `footnote` unless given. Their colour is the rail's.
Etiketlerin yazı stili: verilmezse temanın `footnote` stili. Renklerini ray verir.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this call's own colours. Only the ones it sets change; the rest stay the theme's.
Bu çağrının kendi renkleri. Yalnızca verdikleri değişir, gerisi temanınki kalır.

> over the destinations, in the middle of the rail's width. A text or an icon in it that names no colour of its own has its own default on the theme's fill, and what is written on the rail on a fill of the caller's.
Hedeflerin üstünde, rayın genişliğinin ortasında durur. İçindeki bir yazı ya da ikon kendi rengini söylemiyorsa temanın dolgusunda kendi varsayılan rengindedir, çağıranın dolgusunda ise rayın üstüne yazılan renkte.

> the room the rail keeps clear at its top, its bottom and its start, with its fill behind it: what a scaffold gives its side bar.
Rayın üstte, altta ve başlangıç kenarında boş bıraktığı pay. Dolgusu bu payın arkasına uzanır. Bir scaffold'un yan bar'ına verdiği paydır.

> a locale-independent key for automation: the rail's tag is `NavigationRail_<tagKey>`, and its destinations are named inside it, `NavigationRail_<tagKey>.Item_<destination's key>`.
Otomasyon için, dilden bağımsız bir anahtar: rayın test etiketi `NavigationRail_<tagKey>` olur, hedefleri de onun içinde adlandırılır: `NavigationRail_<tagKey>.Item_<destination's key>`.

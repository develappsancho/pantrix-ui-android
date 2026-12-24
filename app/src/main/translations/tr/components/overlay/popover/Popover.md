# components/overlay/popover/Popover.kt

> A layer beside an element with more about it, closed by a press outside, Escape or back; anchored to the element rather than modal.
Bir öğenin yanında, onun hakkında daha fazlasını gösteren bir katman; dışarıya basmak, Escape ya da geri onu kapatır; modal değil, öğeye bağlıdır.

> popup, floating panel, flyout, dropdown panel, overlay, info panel
açılır panel, yüzen panel, bilgi paneli, katman, açılır kutu

> A layer beside an element, holding more about it than the element itself can show: what a status means, what a field expects, a few controls for one row.
Bir öğenin yanında duran ve o öğe hakkında, öğenin kendisinin gösterebileceğinden fazlasını taşıyan katman: bir durumun ne anlama geldiği, bir alanın ne beklediği, bir satır için birkaç kontrol.

> It is anchored, not modal: nothing is dimmed, the app stays in view around it, and the popover follows its anchor as the content moves. It sits on `side` of the anchor while the window has room for it there and on the opposite side otherwise, lined up as `alignment` says, and never closer than the style's margin to the edges of the window, its system bars or the keyboard. It is no larger than that room either: what it holds wraps, and scrolls under the title.
Bir çapaya bağlıdır, modal değildir: scrim yoktur, uygulama çevresinde görünmeye devam eder ve içerik kaydıkça popover çapasıyla birlikte yer değiştirir. Pencerede orada yer oldukça çapanın `side` ile verilen yanında, yer yoksa karşı yanında durur ve `alignment`'ın söylediği gibi hizalanır. Pencerenin kenarlarına, sistem çubuklarına ve klavyeye stilin kenar boşluğundan fazla yaklaşmaz. O yerden büyük de olmaz: içindekiler satır atlar ve başlığın altında kayar.

> The popover never hides itself. A press outside it, Escape and back call `onDismissRequest` unless `dismissible` is false, and the caller sets `visible` to false. The first press outside only asks to close: what is under it is not pressed, so a press on the anchor closes the popover and does not open it again. Once it is told to close it is in no one's way: a press while it fades is the app's.
Popover kendini hiçbir zaman kapatmaz. `dismissible` false olmadıkça dışına basmak, Escape ve geri tuşu `onDismissRequest`'i çağırır. `visible`'ı false yapan çağırandır. Dışarıya ilk basış yalnızca kapanmasını ister: altındaki şeye basılmış olmaz, bu yüzden çapaya basmak popover'ı kapatır ve yeniden açmaz. Kapanması söylendikten sonra kimseye engel olmaz: solarken yapılan bir basış uygulamaya gider.

> Opened by the keyboard it takes the focus: its first control does, or the popover itself where it holds none, and then the arrows, Page Up and Page Down, the space bar, Home and End scroll what it holds. Opened by a touch or a click it leaves the focus where it was, and takes it once the keyboard comes into use. Tab stays inside it, and once it has closed the focus is on the anchor: on the control that opened it. While it is shown the app under it shows no focus, as under a dialog.
Klavyeyle açılınca odağı alır: ilk kontrolü alır, kontrolü yoksa popover'ın kendisi. O zaman ok tuşları, Page Up ve Page Down, boşluk, Home ve End içindekileri kaydırır. Dokunarak ya da tıklayarak açılınca odağı olduğu yerde bırakır, klavye devreye girince alır. Tab içinde kalır. Kapanınca odak çapadadır: onu açan kontrolde. Popover açıkken altındaki uygulama, bir dialog'un altındaki gibi, odak göstermez.

> **Close it to see it leave.** A popover that has closed composes nothing but its anchor, so leaving it in the tree with `visible = false` is free, and it leaves with the theme's motion. An open one that is taken out of the composition is gone without it, and that is all it costs: its layer is a window of its own, and closes with it.
**Çıkışının görünmesi için kapatılır.** Kapalı bir popover çapasından başka hiçbir şey kurmaz. Bu yüzden onu ağaçta `visible = false` ile bırakmanın bedeli yoktur ve popover temanın hareketiyle çıkar. Açıkken kompozisyondan çıkarılan popover bu hareket olmadan gider, bedeli de yalnızca budur: katmanı kendi başına bir penceredir ve onunla birlikte kapanır.

> Its corners, its widths and its shadow are its style's (`PopoverStyle`).
Köşeleri, genişlikleri ve gölgesi stilinindir (`PopoverStyle`).

> whether the popover is shown. It enters and leaves with the theme's motion.
Popover'ın görünüp görünmediği. Temanın hareketiyle girer ve çıkar.

> called for a press outside, Escape, back and an anchor that is scrolled out of view, while `dismissible`. The popover stays until `visible` is false.
`dismissible` açıkken dışına basılınca, Escape'e ya da geri tuşuna basılınca ve çapası kaydırılıp görünmez olunca çağrılır. Popover, `visible` false olana kadar kalır.

> what the popover is placed beside: the control that opens it, laid out where this is called and as that place asks. The popover is placed against its layout box, the room of its touch target included.
Popover'ın yanında durduğu şey: onu açan kontrol. Bu kontrol, popover'ın çağrıldığı yerde ve o yerin istediği gibi yerleşir. Popover onun yerleşim kutusuna göre konumlanır, dokunma hedefinin kapladığı yer de bu kutunun içindedir.

> applied to the popover itself, inside its layer. Not to the anchor.
Popover'ın kendisine, katmanının içinde uygulanır. Çapaya uygulanmaz.

> the side of the anchor the popover prefers. `PopoverSide.Start` and `PopoverSide.End` follow the layout direction.
Popover'ın çapanın hangi yanını tercih ettiği. `PopoverSide.Start` ve `PopoverSide.End` yazı yönünü izler.

> how the popover lines up with the anchor along that side.
Popover'ın o yan boyunca çapayla nasıl hizalanacağı.

> a heading at the top of the popover, which stays in view while what is under it scrolls, and what a screen reader announces as the popover appears. Give one to a popover of more than a line.
Popover'ın en üstündeki başlık. Altındakiler kayarken görünür kalır ve popover açılırken ekran okuyucu onu duyurur. Bir satırdan uzun her popover'a verilir.

> whether a press outside, Escape, back, a screen reader's dismiss action and an anchor scrolled out of view ask to close. Turn it off only for a popover that something in `content` closes.
dışına basmanın, Escape'in, geri tuşunun, ekran okuyucunun kapatma eyleminin ve kaydırılıp görünmez olan bir çapanın kapanmasını isteyip istemediği. Yalnızca `content` içindeki bir şeyin kapattığı bir popover için kapatın.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this call's own colours. Only the ones it sets change; the rest stay the theme's.
Bu çağrının kendi renkleri. Yalnızca verdikleri değişir, gerisi temanınki kalır.

> how the popover is shown: beside its anchor, by default; as a sheet from the bottom of the window, the `title` its heading and `content` under it with the popover's own padding at its sides; or the one in a narrow window and the other in a wider one. Chosen as it opens, it stays until it has closed.
popover'ın nasıl gösterildiği: varsayılan çapanının yanında; pencerenin altından bir sheet olarak, başlığı `title`, altında `content`, yanlarında popover'ın kendi boşluğuyla; ya da dar bir pencerede biri, daha geniş pencerede öteki. Açılırken seçilir, kapanana kadar kalır.

> whether a press outside the popover goes on to what it lands on as well as asking to close, as it does outside a layer of a web page: with several popovers side by side, a filter bar's, one press goes from one to the next. False keeps the press: the first one outside only closes. Shown as a sheet, a popover passes none: a sheet is modal.
popover'ın dışına basmanın, kapanmayı istemekle birlikte bastığı şeye de ulaşıp ulaşmadığı, bir web sayfasının katmanının dışında olduğu gibi: yan yana birkaç popover varken, bir süzgeç satırında, tek basış birinden ötekine geçer. False basışı tutar: dışarıdaki ilk basış yalnızca kapatır. Sheet olarak gösterilen bir popover hiçbirini geçirmez: sheet modaldır.

> a locale-independent key for automation: the popover's tag is `Popover_<tagKey>`, on the popover as it is drawn, and on the sheet where it is shown as one.
otomasyon için yerele bağlı olmayan bir anahtar: popover'ın etiketi `Popover_<tagKey>`'dir, çizildiği hâliyle popover'ın üstünde, sheet olarak gösterildiğinde de sheet'in üstünde.

> what the popover holds, in a column under the title. A text in it that is given no style is set in the theme's `body`.
Popover'ın içindekiler, başlığın altında bir sütun hâlinde. İçindeki, stili verilmeyen bir metin temanın `body`'siyle yazılır.

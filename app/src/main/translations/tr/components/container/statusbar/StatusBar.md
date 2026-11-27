# components/container/statusbar/StatusBar.kt

> A short bar at the bottom of a window or a pane that says how things stand, in words, buttons and things of the app's own, whose buttons are pressed past it and whose items fold into a menu.
Bir pencerenin ya da bir bölmenin altında işlerin nasıl durduğunu sözcüklerle, düğmelerle ve uygulamanın kendi öğeleriyle söyleyen kısa bir bar; düğmeleri barın dışından da basılır, öğeleri bir menüye katlanır.

> status bar, footer bar, editor status, caret position, dense bar, bottom bar
status bar, footer bar, editor status, caret position, dense bar, bottom bar

> The bar at the bottom of a window or of a pane that says how things stand: a document's validity and size at its start, the caret's line and column and the text's encoding at its end. Its buttons keep its height, short as it is, and are pressed past it.
Bir pencerenin ya da bir bölmenin altında işlerin nasıl durduğunu söyleyen bar: başında bir belgenin geçerliliği ve boyutu, sonunda imlecin satırı ve sütunu, metnin kodlaması. Düğmeleri, kısa da olsa barın boyunda kalır ve barın dışından da basılır.

> `start` stands at the bar's start and `end` at its end, each written as the items of a `StatusBarScope`, in order. Where the bar is too narrow for them all, the lowest priority goes into the menu behind a "…" button at its end first, and of two alike the later one; in the menu each is a row, a button's pressed as in the bar.
`start` barın başında, `end` sonunda durur; ikisi de bir `StatusBarScope`'un öğeleriyle, sırasıyla yazılır. Bar hepsine dar geldiğinde, önce en düşük öncelik, eşitlerden sondaki, sonundaki bir "…" düğmesinin arkasındaki menüye gider; menüde her biri bir satırdır, bir düğmeninki barda olduğu gibi basılır.

> The bar is 32dp tall, its buttons 24dp. A button narrower or shorter than Android's touch target is pressed past what it draws, up to that target: above and under the bar, and into half of the room on either side of it. Its press therefore reaches a few dp over what stands above the bar, which a press there gives to the button; the diagnostics measure that reach, and report a button whose neighbours leave it less than the target (PantrixCheck.SmallTouchTarget). The "…" button, an icon alone, is drawn wide enough that half of the room on either side of it makes up the target: 32dp.
Bar 32dp yüksekliğindedir, düğmeleri 24dp. Android'in dokunma hedefinden dar ya da kısa bir düğme, o hedefe kadar çizdiğinin dışından basılır: barın üstünde ve altında, iki yanındaki yerin yarısında. Basışı bu yüzden barın üstündekinin birkaç dp'sine taşar ve oradaki bir basış düğmeye gider; tanılama bu alanı ölçer ve komşuları hedeften az yer bırakan bir düğmeyi bildirir (PantrixCheck.SmallTouchTarget). Yalnızca bir simge olan "…" düğmesi, iki yanındaki yerin yarısıyla hedefi dolduracak genişlikte çizilir: 32dp.

> TalkBack hears the bar as one group, named `contentDescription` or the theme's words for a status bar, and its items one by one; words given `live` are said again each time they change.
TalkBack barı, `contentDescription` ya da temanın durum barı sözüyle adlanan tek bir grup olarak, öğelerini de tek tek duyar; `live` verilen sözcükler her değiştiğinde yeniden söylenir.

> the items at the bar's start.
barın başındaki öğeler.

> the bar's modifier. The bar is as wide as it may be.
barın modifier'ı. Bar olabildiği kadar geniştir.

> the items at the bar's end, before the "…" button.
barın sonundaki, "…" düğmesinden önceki öğeler.

> what TalkBack calls the bar, or null for the theme's words for a status bar.
TalkBack'in bara verdiği ad, ya da temanın durum barı sözü için null.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
bu çağrının kendi stili: kapsayan her stilin üstünde, yoğunluğun altında. Yalnızca verdiği alanlar değişir.

> this call's own colours, where they are not the theme's.
bu çağrının, temanınkiler olmadığı yerde kendi renkleri.

> the bar's automation key: it is `StatusBar_<tagKey>`, its items `Item_<key>` inside it and its "…" button `More_items`.
barın otomasyon anahtarı: bar `StatusBar_<tagKey>` olur, öğeleri onun içinde `Item_<key>`, "…" düğmesi `More_items`.

> What one end of a `PantrixStatusBar` holds, item by item, in the order they are given: words, buttons, and things of the app's own. Each has a key, the same in every language and one to a bar, and a priority: where the bar is too narrow, the lowest goes into the menu behind the bar's "…" button first, and of two alike the later one.
Bir `PantrixStatusBar`'ın bir ucunun tuttukları, öğe öğe, verildikleri sırayla: sözcükler, düğmeler ve uygulamanın kendi öğeleri. Her birinin her dilde aynı ve bir barda bir tane olan bir anahtarı ve bir önceliği vardır: bar dar geldiğinde önce en düşüğü, eşitlerden sondaki, barın "…" düğmesinin arkasındaki menüye gider.

> An item is `Item_<tagKey>` inside the bar's tag, its `key` where it is given no tag key, in the bar and in the menu alike.
Bir öğe barda da menüde de barın etiketinin içinde `Item_<tagKey>` olur; otomasyon anahtarı verilmezse `key`'i.

> what names the item.
öğeyi adlandıran.

> its words.
sözcükleri.

> how long it stays in the bar as room runs short.
yer daraldıkça barda ne kadar kaldığı.

> whether TalkBack is told the words each time they change: for what the reader waits on, not for a caret's position, which changes with every key.
sözcüklerin her değiştiğinde TalkBack'e söylenip söylenmediği: okuyucunun beklediği bir şey için, her tuşta değişen imlecin konumu için değil.

> its automation key, where it is to be another than `key`.
`key`'den başka olacaksa otomasyon anahtarı.

> Words that say how something stands: a caret's line and column, a text's encoding. In the menu they are a row that is read and not pressed.
Bir şeyin nasıl durduğunu söyleyen sözcükler: imlecin satırı ve sütunu, bir metnin kodlaması. Menüde basılmayan, okunan bir satırdır.

> called when it is pressed, in the bar or in the menu.
barda ya da menüde basılınca çağrılır.

> what stands before the words.
sözcüklerin önünde duran.

> whether what it shows is shown now: its words are in the selected colour, and TalkBack is told it is selected.
gösterdiğinin şimdi gösterilip gösterilmediği: sözcükleri seçili renktedir, TalkBack'e seçili olduğu söylenir.

> whether it can be pressed now.
şimdi basılıp basılamayacağı.

> what TalkBack calls it, where its words alone do not say what it does.
sözcükleri tek başına ne yaptığını söylemiyorsa TalkBack'in ona verdiği ad.

> A button with words, and an `icon` before them: a document's size that shows its summary. It keeps the bar's height and is pressed past it, up to Android's touch target.
Sözcüklü bir düğme, önünde bir `icon`: özetini gösteren bir belgenin boyutu gibi. Barın boyunda kalır ve Android'in dokunma hedefine kadar barın dışından da basılır.

> what it says, in words, where it is folded into the menu.
menüye katlandığında sözcüklerle söylediği.

> what the bar draws.
barın çizdiği.

> Something of the app's own, as a tag that says a document is valid. In the menu it is a row with its `label`, read and not pressed.
Uygulamanın kendi öğesi, bir belgenin geçerli olduğunu söyleyen bir etiket gibi. Menüde `label`'ıyla basılmayan, okunan bir satırdır.

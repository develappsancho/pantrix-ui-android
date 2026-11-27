# samples/AdaptiveVisibilitySamples.kt

> Pencereye göre
By window

> Pencerenin verdiği yere göre gelen ve giden parçalar. `isNarrow` yalnızca dar pencerede, `!isNarrow` dar olmayan her pencerede tutar. Sınıflar sıralıdır: `widthClass >= WindowWidthClass.Expanded` bir sınıftan itibaren, `widthClass in Medium..Expanded` iki sınıf arasında tutar. `isShort` yalnızca kısa pencerede. Gizlenen parça kompozisyonda yoktur: yer de tutmaz, okunmaz da.
Parts that come and go with the room the window gives. `isNarrow` holds only in a narrow window, `!isNarrow` in every window that is not narrow. The classes are in order: `widthClass >= WindowWidthClass.Expanded` holds from a class on, `widthClass in Medium..Expanded` between two classes. `isShort` holds only in a short window. A hidden part is not in the composition: it takes no room and is not read.

> Dikey telefonda yalnızca "dar pencerede" satırı görünür; yatay çevrilince çoğu telefonda öteki dördü. 1200 dp'den geniş bir tablet penceresinde "dar olmayan" ve "Expanded'dan itibaren" satırları kalır.
On a phone held upright only the "in a narrow window" line appears; on most phones turned on their side, the other four do. In a tablet window wider than 1200 dp the "not narrow" and "From Expanded on" lines remain.

> Karttaki pencere seçicisi bu örneğe kendi penceresini verir: "Dar" 360 × 800, "Orta" 768 × 1024, "Kısa" 880 × 400, "Geniş" 1280 × 800 dp'lik sabit bir pencere, "Gerçek" uygulamanınki. Altındaki satır örneğin o an hangi pencereye baktığını söyler. "Orta" dik tutulan bir tablettir ve `Medium`'dur: "dar olmayan" ve "Medium ve Expanded'da" satırları görünür. "Kısa" yatay tutulan bir telefondur, 880 dp ile `Expanded`'dır ve 400 dp ile kısadır: "dar pencerede" dışındaki dört satır da görünür.
The card's window selector gives this example a window of its own: "Narrow" is a fixed window of 360 × 800 dp, "Medium" one of 768 × 1024, "Short" one of 880 × 400 and "Wide" one of 1280 × 800; "Real" is the app's. The line under it says which window the example is looking at right now. "Medium" is a tablet held upright and is `Medium`: the "not narrow" and "in Medium and Expanded" lines appear. "Short" is a phone on its side, `Expanded` at 880 dp and short at 400 dp: all four lines but the "in a narrow window" one appear.

> "Yalnızca dar pencerede: sayfanın altındaki 'Sepete ekle' bar'ı"
"Only in a narrow window: the 'Add to cart' bar at the bottom of the page"

> "Dar olmayan pencerede: eylem başlıktaki düğmedir"
"In a window that is not narrow: the action is the button in the header"

> "Expanded'dan itibaren: listenin yanındaki detay paneli"
"From Expanded on: the detail pane beside the list"

> "Yalnızca Medium ve Expanded'da: etiketli ray"
"Only in Medium and Expanded: the labelled rail"

> "Yalnızca kısa pencerede: küçültülmüş üst bar"
"Only in a short window: the smaller top bar"

> "Android 13 ve üstünde: 'Bildirimlere izin ver' satırı"
"On Android 13 and later: the 'Allow notifications' line"

> "Android 13'ten önce: bildirimler izinsiz gelir"
"Before Android 13: notifications come without permission"

> "Bu cihaz: Android ${Build.VERSION.RELEASE} (API $sdk)"
"This device: Android ${Build.VERSION.RELEASE} (API $sdk)"

> "Klavye bağlıyken: klavye kısayolları ipucu"
"With a keyboard plugged in: the keyboard shortcuts hint"

> "Klavye yokken: çekerek yenile ipucu"
"With no keyboard: the pull-to-refresh hint"

> "Bağlı klavye: ${if (keyboard) "evet" else "hayır"} · "
"Keyboard plugged in: ${if (keyboard) "yes" else "no"} · "

> "dokunma hedefi: ${PantrixTheme.platform.minTouchTarget.value.roundToInt()} dp"
"touch target: ${PantrixTheme.platform.minTouchTarget.value.roundToInt()} dp"

> "Devam et"
"Continue"

> "İki yerden (dar)"
"From two places (narrow)"

> "İki yerden (geniş)"
"From two places (wide)"

> "Tek yerden (dar)"
"From one place (narrow)"

> "Tek yerden (geniş)"
"From one place (wide)"

> "Taşınan A"
"Moved A"

> "Taşınan B"
"Moved B"

> "Örneğin gördüğü pencere: ${real.widthClass.name}"
"The window the example sees: ${real.widthClass.name}"

> "360 × 800 dp verilen parça: ${PantrixTheme.window.widthClass.name}, "
"A part given 360 × 800 dp: ${PantrixTheme.window.widthClass.name}, "

> "dar düzen"
"narrow layout"

> "geniş düzen"
"wide layout"

> "1280 × 800 dp verilen parça: ${PantrixTheme.window.widthClass.name}, "
"A part given 1280 × 800 dp: ${PantrixTheme.window.widthClass.name}, "

> // Yalnızca dar pencerede: dikey telefon ve daraltılmış her pencere.
// Only in a narrow window: a phone held upright and every narrowed window.

> // Dar olmayan her pencerede: yatay telefondan tablete.
// In every window that is not narrow: from a phone on its side to a tablet.

> // Belli bir sınıftan itibaren: sınıflar sıralıdır, karşılaştırılır.
// From a given class on: the classes are in order, so they can be compared.

> // İki sınıf arasında: aralık.
// Between two classes: a range.

> // Yalnızca kısa pencerede: yatay tutulan telefon.
// Only in a short window: a phone on its side.

> // Sayaçlar yan yana sığmazsa alt satıra geçer: etiketleri pencereye göre uzar.
// Counters that do not fit side by side go onto the next line: their labels change length with the window.

> // YANLIŞ: aynı içerik iki ayrı yerden. Sınıf değişince sayı sıfırlanır.
// WRONG: the same content from two separate places. The count goes back to zero when the class changes.

> // DOĞRU: tek yerden; değişen etiket parametredir. Sayı korunur.
// RIGHT: from one place; the label that changes is a parameter. The count is kept.

> // Bir kez kurulur ve hatırlanır; çağrıldığı yer değişince içerik oraya taşınır.
// Made once and remembered; when the place it is called from changes, the content moves there.

> // Sabit iki pencere, gerçeğinin sınırlarıyla sınıflanır.
// Two fixed windows, classed by the real one's breakpoints.

> Android sürümüne göre
By Android version

> Android sürümüne göre gelen ve giden parçalar: `Build.VERSION.SDK_INT`. Pencerenin boyutuyla ilgisi yoktur: geniş bir tablet de dar bir telefon da aynı sürümde olabilir. "Yeni Android'de görünsün" derken sürüm sorulur, pencere değil.
Parts that come and go with the Android version: `Build.VERSION.SDK_INT`. It has nothing to do with the window's size: a wide tablet and a narrow phone can run the same version. "Show it on newer Android" asks for the version, not the window.

> Android 13 ve üstünde bildirim izni uygulamanın kendisi tarafından sorulur: o satır yalnızca orada görünür. Altındaki satır cihazın sürümünü yazar.
From Android 13 the notification permission is asked for by the app itself: that line shows only there. The line under it writes the device's version.

> Klavyeye göre
By keyboard

> Bağlı bir klavyeye göre gelen ve giden parçalar: `LocalConfiguration.current.hardKeyboardHidden`. Android parmakla kullanılır; bir tablete ya da katlanan bir telefona takılan klavye ise klavye kısayollarını anlamlı kılar. Klavye takılınca ya da çıkarılınca sistem etkinliği yeniden kurar ve cevap değişir.
Parts that come and go with a keyboard plugged in: `LocalConfiguration.current.hardKeyboardHidden`. Android is used by touch; a keyboard plugged into a tablet or a folding phone makes keyboard shortcuts worth showing. When a keyboard is plugged in or taken out, the system builds the activity again and the answer changes.

> Klavye bağlıyken kısayollar ipucu, değilken çekerek yenileme ipucu görünür. Dokunma hedefi bundan etkilenmez: tema onu Android'in 48 dp'sinde tutar, bileşenler onu temadan kendileri alır; burada yalnızca gösterilir.
With a keyboard plugged in the shortcuts hint appears, and without one the pull-to-refresh hint. The touch target does not depend on it: the theme keeps it at Android's 48 dp, and the components take it from the theme themselves; here it is only shown.

> Aynı bileşen, değişen değer
The same component, a value that changes

> Gizlenmeyen ama pencereye göre değişen tek bir bileşen: düğme dar pencerede satırı doldurur, genişte kendi genişliğindedir. Bileşen aynı çağrıdır; değişen yalnızca ona verilen değerdir. `Modifier.thenIf`, koşul tutunca bloğu zincire ekler.
A single component that is not hidden but changes with the window: the button fills the row in a narrow window and keeps its own width in a wide one. The component is the same call; only the value it is given changes. `Modifier.thenIf` adds its block to the chain when the condition holds.

> Karttaki pencere seçicisinden "Dar" ve "Geniş"i dene ya da telefonu çevir: düğme yerinde kalır, genişliği değişir.
Try "Narrow" and "Wide" in the card's window selector, or turn the phone: the button stays where it is and its width changes.

> Gizlenince durum ne olur
What happens to state when a part is hidden

> İki sayaç, aynı iş, iki yazım. İlki dar ve geniş pencere için iki ayrı yerden çağrılır: Compose bunları iki ayrı sayaç sayar, pencere sınıf değiştirince biri gider, öteki sıfırdan başlar. İkincisi tek bir yerden çağrılır ve yalnızca etiketi değişir: sayısı durur.
Two counters, the same job, written two ways. The first is called from two separate places, one for a narrow window and one for a wide one: Compose counts them as two separate counters, and when the window changes class one goes and the other starts from zero. The second is called from a single place and only its label changes: its count stays.

> İkisini de artır, sonra karttaki pencere seçicisinden "Dar" ile "Geniş" arasında geç: iki yerden çağrılan sıfırlanır, öteki kalır. Bir ek için, bir ipucu ya da bir afiş gibi, bu sorun değildir; iki düzende de olan içerik tek yerden çağrılır.
Increase both, then switch between "Narrow" and "Wide" in the card's window selector: the one called from two places goes back to zero, and the other stays. For an extra, such as a hint or a banner, that is no problem; content that is in both layouts is called from one place.

> Sayaç sayısını `rememberSaveable` ile hatırlar: Android bir etkinliği yeniden kurduğunda düz `remember` ile hatırlanan, nereden çağrıldığına bakılmadan gider. Kaydedilen değer de çağrıldığı yere göre geri gelir: tek yerden çağrılan sayaç sayısını hep bulur. İki yerden çağrılan, etkinlik yeniden kurulduğunda pencere dar ise dar, geniş ise geniş kaldıysa bulur: aynı dal kurulur. Dardan genişe ya da genişten dara geçtiyse, dönen bir telefonda olduğu gibi, bulamaz.
The counter remembers its count with `rememberSaveable`: when Android builds an activity again, what a plain `remember` held is gone, wherever it was called from. A saved value, too, comes back by the place it is called from: the counter called from one place always finds its count. The one called from two finds it where the window is still narrow, or still wide, when the activity is built again: the same branch is composed. Where it has gone from narrow to wide or from wide to narrow, as on a phone that is turned, it does not.

> Aynı içerik, başka dizilim
The same content, another arrangement

> Aynı içerik, başka bir dizilimde: dar pencerede alt alta, genişte yan yana. `Column` ile `Row` iki ayrı çağrı yeridir: içerik birinden ötekine düz bir çağrıyla geçseydi hatırladıklarını bırakırdı. `movableContentOf` içeriği taşır: aynı kompozisyon yeni yerine gider, sayaçlar sayılarını korur. Tek bir çağrı yeri yetmediğinde, yani içeriğin içinde durduğu şey değişmek zorunda olduğunda kullanılır.
The same content in another arrangement: one under another in a narrow window, side by side in a wide one. `Column` and `Row` are two separate call sites: had the content passed from one to the other by a plain call, it would have dropped what it remembers. `movableContentOf` moves the content: the same composition goes to its new place, and the counters keep their counts. It is for when a single call site is not enough, that is, when what the content stands in has to change.

> Sayaçları artır, sonra karttaki pencere seçicisinden "Dar" ile "Geniş" arasında geç: dizilim değişir, sayılar kalır.
Increase the counters, then switch between "Narrow" and "Wide" in the card's window selector: the arrangement changes, the counts stay.

> Bir parçaya kendi penceresi
A window of its own for a part

> Kartlardaki pencere seçicisinin yaptığı, en yalın hâliyle: `LocalPantrixWindow` ekranın bir parçasına başka bir pencere verir. İçindeki her `PantrixTheme.window` ve `responsive(...)` o pencereye sorar. Sabit pencere `PantrixWindow(size, breakpoints)` ile kurulur ve gerçeğinin sınırlarıyla sınıflanır: ürün temaya kendi sınırlarını verdiyse o da onlara uyar.
What the cards' window selector does, in its plainest form: `LocalPantrixWindow` gives a part of the screen another window. Every `PantrixTheme.window` and `responsive(...)` inside it asks that window. A fixed window is made with `PantrixWindow(size, breakpoints)` and is classed by the real one's breakpoints: where a product has given the theme breakpoints of its own, it follows them too.

> İlk satır örneğin gördüğü pencereyi yazar: uygulamanınkini, ya da karttaki seçici bir pencere verdiyse onu. Altındaki iki parçaya birer sabit pencere verildi: biri hep dar, öteki hep geniş düzeni seçer, çevrelerindeki pencere ne olursa olsun. Karttaki pencere seçicisinde "Dar" ve "Geniş"i dene: ilk satır değişir, altındaki ikisi değişmez. Aynı teknik bir önizlemeyi ya da bir testi belli bir boyutta kurmak için de kullanılır. Android'in sürümü ve bağlı klavye bundan etkilenmez.
The first line shows the window the example sees: the app's, or the one the card's selector has given it. Each of the two parts under it is given a fixed window: one always picks the narrow layout and the other always the wide one, whatever the window around them. Try "Narrow" and "Wide" in the card's window selector: the first line changes, the two under it do not. The same technique is also used to set up a preview or a test at a given size. The Android version and a keyboard plugged in are not affected by it.

> Örnek vaka: bir parçanın yalnızca bazı pencerelerde, Android sürümlerinde ya da girdilerde görünmesi. Göstermek ve gizlemek için düz `if` yeter. Dikkat edilecek tek şey durumdur: `if`'in içindeki bir parça gizlenince kompozisyondan çıkar ve hatırladıklarını bırakır.
Case study: a part that shows only in some windows, on some Android versions or with some inputs. A plain `if` is enough to show and to hide. The one thing to watch is state: a part inside an `if` leaves the composition when it is hidden, and drops what it remembers.

> Üç ayrı soru vardır ve karıştırılmamalıdır: pencere ne kadar yer veriyor, cihaz hangi Android sürümünde, uygulama neyle kullanılıyor. Pencereye bakan örneklerin kartında bir pencere seçicisi durur: "Dar", "Orta", "Kısa" ve "Geniş" o örneğe sabit bir pencere verir, "Gerçek" uygulamanınkini; katlanmaya bakan örneklerde "Kitap" ve "Masa" da. Telefonda geniş pencerenin, tablette dar pencerenin, katlanmayan bir cihazda katlanan birinin hâli böylece pencereye dokunmadan görülür.
There are three separate questions, and they are not to be mixed up: how much room the window gives, which Android version the device runs, and what the app is used with. The card of an example that looks at the window has a window selector: "Narrow", "Medium", "Short" and "Wide" give that example a fixed window, and "Real" the app's; on examples that look at the fold, "Book" and "Table" too. That is how a wide window is seen on a phone, a narrow one on a tablet, and a foldable one on a device that does not fold, without touching the window.

> **Pencere ne kadar yer veriyor?** `window.isNarrow`, `window.isShort`, `window.widthClass >= ...`. Telefonda da, bölünmüş ekranda daralan bir tablet penceresinde de aynı cevabı verir: "mobil görünüm" çoğu zaman budur.
**How much room does the window give?** `window.isNarrow`, `window.isShort`, `window.widthClass >= ...`. The answer is the same on a phone and in a tablet window narrowed by split screen: this is what "the mobile view" most often is.

> **Cihaz hangi Android sürümünde?** `Build.VERSION.SDK_INT`. Pencerenin boyutuyla ilgisi yoktur: bildirim izni Android 13'ten itibaren sorulur, telefonda da tablette de.
**Which Android version does the device run?** `Build.VERSION.SDK_INT`. It has nothing to do with the window's size: the notification permission is asked for from Android 13 on, on a phone and on a tablet alike.

> **Neyle kullanılıyor?** Android parmakla kullanılır; bir tablete takılan klavye ise kısayolları anlamlı kılar: `LocalConfiguration.current.hardKeyboardHidden`. Dokunma hedefini tema verir, `PantrixTheme.platform.minTouchTarget`.
**What is it used with?** Android is used by touch; a keyboard plugged into a tablet makes shortcuts worth showing: `LocalConfiguration.current.hardKeyboardHidden`. The theme gives the touch target, `PantrixTheme.platform.minTouchTarget`.

> **Gizlemek yerine değiştirmek.** Aynı bileşen iki düzende de varsa gizlenip başka bir yerden çağrılmaz; ona verilen değer değişir. Koşula bağlı bir modifier `Modifier.thenIf` ile yazılır.
**Changing instead of hiding.** Where the same component is in both layouts, it is not hidden and called from another place; the value it is given changes. A modifier that depends on a condition is written with `Modifier.thenIf`.

> **Gizlenenin durumu.** Aynı içerik iki ayrı yerden çağrılırsa Compose onu iki ayrı içerik sayar: pencere sınıf değiştirince biri gider, öteki sıfırdan başlar. Tek yerden çağrılır, değişen parametreyle verilir.
**The state of what is hidden.** Where the same content is called from two separate places, Compose counts it as two separate contents: when the window changes class, one goes and the other starts from zero. Call it from one place, and give what changes as a parameter.

> **Taşımak.** İçeriğin içinde durduğu şey değişmek zorundaysa, dar pencerede alt alta ve genişte yan yana, `movableContentOf` onu hatırladıklarıyla birlikte taşır.
**Moving.** Where what the content stands in has to change, one under another in a narrow window and side by side in a wide one, `movableContentOf` moves it together with what it remembers.

> **Kaydedilen durum.** Kalması gereken durum `rememberSaveable` ile tutulur: Android bir etkinliği yeniden kurduğunda `remember` ile hatırlanan gider, kaydedilen çağrıldığı yere göre geri gelir.
**Saved state.** State that has to stay is kept with `rememberSaveable`: when Android builds an activity again, what `remember` held is gone, and what was saved comes back by the place it is called from.

> **Bir parçaya kendi penceresi.** `LocalPantrixWindow` ekranın bir parçasına başka bir pencere verir: bir önizlemeyi ya da bir testi belli bir boyutta kurmanın yolu, kartlardaki pencere seçicisinin de yaptığı.
**A window of its own for a part.** `LocalPantrixWindow` gives a part of the screen another window: the way to set up a preview or a test at a given size, and what the cards' window selector does too.

# samples/ScaffoldSamples.kt

> Üst bar ve içeriğin payı
Top bar and the content's padding

> Bir üst bar ve altında kayan bir liste. `topBar` bir `insets` alır ve bar'a verir. İçerik scaffold'un tamamını doldurur, bar'ın altını da: `content`'e gelen `padding` listeye `contentPadding` olarak verildi, böylece ilk satır bar'ın altında başlar ve liste kaydıkça bar'ın altından geçer. Liste başından ayrılınca bar alt kenarına bir çizgi çeker (`scrolled`).
A top bar and a list that scrolls under it. `topBar` is given `insets` and passes them on to the bar. The content fills the whole scaffold, the space under the bar too: the `padding` that comes to `content` was passed to the list as `contentPadding`, so the first row starts below the bar and the list passes under the bar as it scrolls. Once the list has left its start, the bar draws a line along its bottom edge (`scrolled`).

> Scaffold sayfanın içinde olduğu için yüksekliği verildi ve `windowInsets` sıfırlandı; bir ekranda ikisi de yazılmaz.
The scaffold is inside the page, so it was given a height and `windowInsets` was set to zero; on a screen neither is written.

> "Gelen Kutusu"
"Inbox"

> "Konuşma ${index + 1}"
"Conversation ${index + 1}"

> "Posta"
"Mail"

> "Açık hedef: ${DESTINATIONS.first { it.key == destination }.label}"
"Current destination: ${DESTINATIONS.first { it.key == destination }.label}"

> "Üst pay ${top}dp, alt pay ${bottom}dp"
"Top padding ${top}dp, bottom padding ${bottom}dp"

> "Etiketler"
"Labels"

> "Etiket ${index + 1}"
"Label ${index + 1}"

> "Dar"
"Narrow"

> "Geniş"
"Wide"

> "Sayaç: $count"
"Counter: $count"

> "Ayarlar"
"Settings"

> "durum çubuğunun yeri"
"where the status bar would be"

> "gezinme çubuğunun yeri"
"where the navigation bar would be"

> "Bir rolün dolgusu: içerik rengini scaffold verdi"
"A role's fill: the scaffold gave the content colour"

> "Temada olmayan renk: contentColor verildi"
"A colour the theme does not have: contentColor was given"

> "Arşivle"
"Archive"

> "Konuşma arşivlendi"
"Conversation archived"

> "Mesajlar"
"Messages"

> "Yıldızlı"
"Starred"

> "Kişiler"
"People"

> // Bar'ın boyu bir ekranda tam bir dp sayısı olmayabilir: en yakın tam sayısı yazılır.
// A bar's height may be no whole number of dp on a screen: the nearest whole number is written.

> // Bar'ların payı ve, üstünde ve altında, bir halkanın yeri: listenin boşluğu, öğelerinin söylediği.
// The bars' share and, over it and under it, the room of a ring: the list's padding, and what its items tell of.

> Alt bar
Bottom bar

> `bottomBar` içeriğin altında, kalan genişliğe yayılır: burada üç hedefli bir `PantrixNavigationBar`. Hangi hedefte olunduğu ekranın durumudur; bar yalnızca basılanı bildirir.
`bottomBar` spans the remaining width below the content: here it is a `PantrixNavigationBar` with three destinations. Which destination is open is the screen's state; the bar only reports the one that was pressed.

> İçerik iki bar'dan da `padding` ile kaçınır: üst pay üst bar'ın, alt pay alt bar'ın yüksekliğidir. Ortadaki satır scaffold'un verdiği değerleri yazar.
The content keeps clear of both bars with `padding`: the top padding is the height of the top bar, and the bottom padding that of the bottom bar. The line in the middle shows the values the scaffold gave.

> Bar'ın altından kayan listede odak
Focus in a list that scrolls beneath the bars

> İçerik bar'ların altından kayarken klavyeyle odaklanan öğe bar'ın arkasında kalmaz. Compose odağı alan öğeyi listenin kenarına getirir, ve liste bar'ların altına uzandığı için o kenar bar'ın arkasıdır. Burada her öğe, listenin sonlarında ne kadar boşluk bıraktığını söyler (`Modifier.scrollPadding`): odağı alan öğe o boşluğun içine, iki bar'ın arasına getirilir.
While the content scrolls beneath the bars, what takes the focus by the keyboard does not stay behind a bar. Compose brings what takes the focus to the list's edge, and since the list reaches under the bars that edge is behind a bar. Here every item says how much the list keeps free at its ends (`Modifier.scrollPadding`): what takes the focus is brought inside that, between the two bars.

> Boşluk scaffold'un verdiği pay ile bir odak halkasının yeridir (`PantrixTheme.platform.focusRingReach`). Bir sütunda halka yerini kendisi ister; lazy bir listede isteyemez, liste o yeri `contentPadding`'ine katar ve aynı değeri öğelerine söyler.
The padding is the share the scaffold gave and the room of a focus ring (`PantrixTheme.platform.focusRingReach`). In a column the ring asks for its own room; in a lazy list it cannot, so the list adds that room to its `contentPadding` and tells its items the same value.

> Takılı bir klavyeyle Tab'a basarak aşağı, Shift ile Tab'a basarak yukarı gez: her düğme halkasıyla birlikte iki bar'ın arasında görünür.
Move down by pressing Tab on a keyboard plugged in, and up by pressing Shift with Tab: every button is shown with its ring between the two bars.

> Yan bar
Side bar

> `sideBar` scaffold'un tam yüksekliğinde, başlangıç kenarında durur: burada bir `PantrixNavigationRail`. Üst bar onun yanında kalan genişliğe yayılır, üstüne uzanmaz. Sağdan sola düzende yan bar sağdadır.
`sideBar` runs the scaffold's full height along the start edge: here it is a `PantrixNavigationRail`. The top bar spans the width that is left beside it and does not reach over it. In a right-to-left layout the side bar is on the right.

> Klavye ve TalkBack önce yan bar'a, sonra üst bar'a, sonra içeriğe gelir.
The keyboard and TalkBack come to the side bar first, then to the top bar, then to the content.

> Genişlikle yer değiştiren gezinme
Navigation that moves with the width

> `navigation` alan `PantrixScaffold` gezinmenin yerini kendisi seçer ve gezinmeye söyler (`placement`): 600dp'den darken alt kenarda, o genişlikten itibaren başlangıç kenarında. Gezinme aynı hedefleri altta bir navigation bar, başlangıç kenarında bir ray olarak çizer.
The `PantrixScaffold` that takes `navigation` chooses the place of the navigation itself, and tells the navigation where it is (`placement`): along the bottom edge while the scaffold is narrower than 600dp, and along the start edge from that width on. The navigation draws the same destinations as a navigation bar at the bottom and as a rail along the start edge.

> Genişlik pencerenin değil scaffold'un kendi genişliğidir: bir kutudaki scaffold kutunun genişliğine bakar. Kutu 600dp'den darsa gezinme altta, değilse başlangıç kenarındadır. "Dar"ı seç: kutu 360dp olur ve gezinme alta iner. Dik tutulan bir telefonda kutu iki seçimde de 600dp'ye ulaşmaz ve gezinme altta kalır; bir tablette ya da yatay tutulan bir telefonda "Geniş"te yana geçer.
The width is the scaffold's own, not the window's: a scaffold in a box goes by the width of the box. If the box is narrower than 600dp the navigation is at the bottom; otherwise it is along the start edge. Pick "Narrow": the box becomes 360dp wide and the navigation moves down to the bottom. On a phone held upright the box does not reach 600dp whichever is picked, and the navigation stays at the bottom; on a tablet, or a phone on its side, it moves to the side in "Wide".

> Gezinme yer değiştirirken içerik aynı kompozisyonda kalır: sayaca bas, sonra genişliği değiştir; sayı yerindedir.
The content stays in the same composition while the navigation moves: press the counter, then change the width; the number is still there.

> Gezinmenin taşındığı genişlik
The width at which the navigation moves

> Gezinmenin başlangıç kenarına geçtiği genişlik scaffold'un stilindedir: `ScaffoldStyle.sideNavigationMinWidth`, 600dp. Bu scaffold'a `style` ile 280dp verildi: kutu 280dp ya da daha genişse gezinme başlangıç kenarındadır, dik tutulan bir telefonda da.
The width at which the navigation moves to the start edge is in the scaffold's style: `ScaffoldStyle.sideNavigationMinWidth`, 600dp. This scaffold was given 280dp through `style`: if the box is 280dp or wider the navigation is along the start edge, on a phone held upright too.

> Masada duran katlanır telefonda
On a foldable standing on a table

> Yarı açık, katı yatay duran bir telefon masada: ekranın üst yarısı ayakta, alt yarısı masada yatar. Kartın pencere seçicisinden "Masa"yı seç: pencere 701dp genişliğindedir ve genişliğe bakılsa gezinme bir ray olurdu; scaffold katın iki yanına uzandığı için gezinme altta, masada yatan yarıda kalır, başparmağın yanında. "Kitap"ta kat dikeydir ve 841dp'lik pencerede gezinme başlangıç kenarına geçer.
A phone half open with its fold lying across, on a table: the screen's upper half stands up and its lower half lies on the table. Pick "Table" in the card's window selector: the window is 701dp wide, and by its width the navigation would be a rail; as the scaffold reaches across both sides of the fold, the navigation stays at the bottom, in the half that lies on the table, beside the thumb. In "Book" the fold is upright, and in the 841dp window the navigation moves to the start edge.

> Scaffold katın iki yanına uzansın diye 560dp yüksekliğindedir: pencerenin bir yarısına sığan bir scaffold o yarıda duran bir bölme sayılır ve gezinmesini genişliğine göre yerleştirir.
The scaffold is 560dp tall so that it reaches across both sides of the fold: a scaffold that fits in one half of the window counts as a pane standing in that half, and places its navigation by its width.

> Snackbar'lar
Snackbars

> `snackbars` verilen scaffold onları içeriğin üstünde ve içeriğe verdiği payın içinde gösterir: bar'ların arasında. Aynı durumu içindeki her şeye `LocalPantrixSnackbars` ile verir; bir ekran snackbar göstermek için durumu parametreyle almaz. Buradaki düğme scaffold'un içinde ayrı bir composable'dır ve durumu oradan okur.
A scaffold given `snackbars` shows them over the content and inside the padding it gives the content: between the bars. It provides the same state to everything inside it as `LocalPantrixSnackbars`; a screen does not take the state as a parameter to show a snackbar. The button here is a separate composable inside the scaffold, and reads the state from there.

> "Arşivle"ye bas: snackbar uygulamanın penceresinde değil, bu kutudaki scaffold'un içinde, alt bar'ın üstünde ortada belirir. `snackbars` verilmeyen scaffold çevresindeki düzenin `LocalPantrixSnackbars`'ını korur: öteki örneklerdeki kutular uygulamanınkini görür.
Press "Archive": the snackbar appears inside the scaffold in this box, in the middle above the bottom bar, not in the app's window. A scaffold given no `snackbars` keeps the `LocalPantrixSnackbars` of the layout around it: the boxes in the other examples see the app's.

> Pencerenin payları
The window's insets

> Bir pencerede `windowInsets` yazılmaz: scaffold durum ve gezinme çubuklarının ve ekran kesiğinin payını kendisi okur. Bu kutunun sistem çubuğu olmadığı için iki pay elle verildi: üstte 28dp, altta 20dp; yerlerinde birer yazı duruyor.
In a window `windowInsets` is not written: the scaffold reads the insets of the status and navigation bars and the display cutout itself. This box has no system bar, so two insets were given by hand: 28dp at the top and 20dp at the bottom; a caption stands where each bar would be.

> Her bar, dokunduğu kenarın payını `insets` olarak alır. Üst bar ve alt bar onu kendi içine boşluk olarak koyar: dolguları payın arkasına uzanır, başlık ve hedefler payın dışında kalır. İçeriğin payı da buna göre büyür: ortadaki satırdaki değerler bar'ın yüksekliği ile pencere payının toplamıdır.
Each bar is given the inset of the edge it touches as `insets`. The top bar and the bottom bar pad their content by it: their fill reaches behind the inset, and the title and the destinations stay clear of it. The content's padding grows to match: the values in the line in the middle are the bar's height plus the window's inset.

> Zemin ve içerik rengi
Ground and content colour

> `containerColor` scaffold'un zeminidir; varsayılanı temanın `background`'udur. Temanın zeminlerinde scaffold içerik rengi vermez: her bileşen kendi varsayılanıyla çizilir. Üstteki scaffold bir rolün dolgusuyla boyandı ve içindeki yazıya o dolguyla eşleşen rengi kendisi verdi.
`containerColor` is the scaffold's ground; its default is the theme's `background`. On the theme's own grounds the scaffold provides no content colour: each component draws in its own default. The upper scaffold was painted with a role's fill, and itself gave the text inside it the colour paired with that fill.

> Alttakinin rengi temada yok, uygulamanın kendi moru: üstünde ne okunacağını tema bilemez, `contentColor` ile verilir.
The colour of the lower one is not in the theme but is the app's own purple: the theme cannot know what reads on it, so that is given with `contentColor`.

> Bir ekranın düzeni: içeriğin çevresinde bir üst bar, bir alt bar ve bir yan bar, içeriğin üstünde uygulamanın snackbar'ları. Bar'ları ve pencerenin paylarını ölçer, içeriğe onlardan kaçınması için gereken boşluğu verir.
The layout of a screen: a top bar, a bottom bar and a side bar around the content, and the app's snackbars over the content. It measures the bars and the window's insets, and gives the content the padding it needs to keep clear of them.

> Sınırlı bir alanı doldurur, çoğunlukla pencereyi: kaydırılan bir kapsayıcının ona verecek yüksekliği yoktur. Bu sayfadaki örnekler bu yüzden yüksekliği verilmiş bir kutudadır ve "Pencerenin payları" dışında hepsinde `windowInsets` sıfırdır: kutu pencere değildir, sistem çubuklarının payı uygulamanın kendi scaffold'undadır. O scaffold da gerçek bir kullanımdır: uygulamanın kabuğu (`App.kt`, `shell/DemoNavigation.kt`) gezinmesini dar pencerede alt bar'a, geniş pencerede yan menüye koyar.
It fills a bounded space, usually the window: a scrolling parent has no height to give it. That is why each example on this page is in a box of a given height, and all but "The window's insets" have `windowInsets` at zero: the box is not the window, and the insets of the system bars are in the app's own scaffold. That scaffold is a real use too: the app's shell (`App.kt`, `shell/DemoNavigation.kt`) puts its navigation in a bottom bar in a narrow window and in a sidebar in a wide one.

> **Üç bar.** `topBar`, `bottomBar` ve `sideBar`. Yan bar scaffold'un tam yüksekliğinde, başlangıç kenarında durur, sağdan sola düzende sağda; üst ve alt bar kalan genişliğe yayılır.
**Three bars.** `topBar`, `bottomBar` and `sideBar`. The side bar runs the scaffold's full height along the start edge, on the right in a right-to-left layout; the top and the bottom bar span the remaining width.

> **İçeriğin payı.** İçerik bar'ların altına kadar uzanır. `content`'e verilen `padding` her kenarda bar'ın boyu ya da bar'ı olmayan kenarın pencere payıdır, hangisi büyükse. Bir listeye `contentPadding` olarak verilir: liste bar'ların altından kayar.
**The content's padding.** The content reaches under the bars. The `padding` given to `content` is, on each edge, the bar's size or the window inset of an edge without a bar, whichever is larger. It is passed to a list as `contentPadding`: the list scrolls under the bars.

> **Pencere payları.** Her yuvaya, dokunduğu pencere kenarlarının payı `insets` olarak verilir: bar dolgusunu durum ve gezinme çubuğunun arkasına uzatır, içeriğini güvenli alanda tutar. Üstteki bir kapsayıcının tükettiği pay yeniden verilmez.
**Window insets.** Each slot is given, as `insets`, the insets of the window edges it touches: a bar extends its fill behind the status and navigation bars and keeps its content in the safe area. Insets a parent has consumed are not given again.

> **Klavye.** `windowInsets` sistem çubukları ve ekran kesiğidir, klavye içinde değildir: metin alanı olan ekran içeriğine `Modifier.consumeWindowInsets(padding).imePadding()` ekler.
**Keyboard.** `windowInsets` is the system bars and the display cutout, and the keyboard is not among them: a screen with text fields adds `Modifier.consumeWindowInsets(padding).imePadding()` to its content.

> **Odak.** Bar'ın altından kayan içerikte odağı alan öğe kaydırma alanının kenarına getirilir, ve o kenar bar'ın arkasıdır. İçerik, sonlarında bıraktığı boşluğu `Modifier.scrollPadding` ile söyler: odak bar'ların arasında kalır.
**Focus.** In content that scrolls beneath a bar, what takes the focus is brought to the edge of the scrolling area, and that edge is behind the bar. The content says what it keeps free at its ends with `Modifier.scrollPadding`: the focus stays between the bars.

> **Uyarlanabilir gezinme.** `navigation` alan ikinci `PantrixScaffold`, gezinmeyi kendi genişliğine göre taşır: 600dp'den darken alt kenarda, o genişlikten itibaren başlangıç kenarında. Eşik `ScaffoldStyle` ile değişir.
**Adaptive navigation.** The second `PantrixScaffold`, the one that takes `navigation`, moves the navigation according to its own width: along the bottom edge while the scaffold is narrower than 600dp, and along the start edge from that width on. The threshold is changed with `ScaffoldStyle`.

> **Masadaki katlanır cihaz.** Yarı açık ve katı yatay duran bir cihazda, scaffold katın iki yanına uzanıyorsa, gezinme genişlik ne olursa olsun altta, başparmağın yanında kalır.
**A foldable on a table.** On a device held half open with its fold lying across, where the scaffold reaches across both sides of the fold, the navigation stays at the bottom whatever the width, beside the thumb.

> **Snackbar'lar.** `snackbars` verilen scaffold onları içeriğin üstünde, bar'ların arasında gösterir ve içindeki her şeye `LocalPantrixSnackbars` ile verir.
**Snackbars.** A scaffold given `snackbars` shows them over the content, between the bars, and provides them to everything inside it as `LocalPantrixSnackbars`.

> **Renk.** `containerColor` her şeyin arkasına, sistem çubuklarının da arkasına çizilir. Temanın zeminlerinde scaffold içerik rengi vermez; bir rolün dolgusunda o dolguyla eşleşen rengi verir.
**Colour.** `containerColor` is drawn behind everything, the system bars included. On the theme's own grounds the scaffold provides no content colour; on a role's fill it provides the colour paired with that fill.

> **Sıra.** Klavye ve TalkBack yan bar'dan üst bar'a, içeriğe, alt bar'a ve snackbar'lara doğru gezer. Bar'lar ve snackbar'lar içeriğin üstüne çizilir.
**Order.** The keyboard and TalkBack go from the side bar to the top bar, the content, the bottom bar and the snackbars. The bars and the snackbars are drawn over the content.

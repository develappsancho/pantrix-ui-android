# components/container/scaffold/Scaffold.kt

> The layout of a screen: bars around the content, navigation that can move with the width, and the app's snackbars over the content.
Bir ekranın düzeni: içeriğin çevresinde barlar, genişlikle değişebilen gezinme ve içeriğin üstünde uygulamanın snackbar'ları.

> screen layout, page layout, app shell, frame, app structure
ekran düzeni, sayfa düzeni, uygulama kabuğu, iskele, uygulama yapısı

> The padding the enclosing `PantrixScaffold` gives its content, as its `content` is handed it: what keeps a screen clear of the bars and the insets. A screen deep inside the scaffold, a `PantrixPageScaffold` among them, reads it here rather than being handed it down. Zero outside a scaffold.
Çevreleyen `PantrixScaffold`'un içeriğine verdiği pay, `content`'ine verildiği gibi: bir ekranı bar'lardan ve paylardan uzak tutan. Scaffold'un derinindeki bir ekran, aralarında bir `PantrixPageScaffold`, onu kendisine aşağı taşınmasını beklemeden burada okur. Bir scaffold'un dışında sıfırdır.

> The layout of a screen: a top bar, a bottom bar and a side bar around the content, and the app's snackbars over the content.
Bir ekranın düzeni: içeriğin çevresinde bir üst bar, bir alt bar ve bir yan bar, içeriğin üstünde uygulamanın snackbar'ları.

> The side bar runs the scaffold's full height along the start edge, the right edge in a right-to-left layout, and the top bar and the bottom bar span the rest. The content fills that rest too, under the bars, so a list scrolls beneath them: pass `content`'s padding to the list as its content padding. The scaffold draws `containerColor` edge to edge, behind the window's system bars.
Yan bar başlangıç kenarında, scaffold'un tam yüksekliğinde durur, sağdan sola düzende sağ kenarda; üst bar ve alt bar kalan genişliğe yayılır. İçerik de o kalan yeri doldurur ve bar'ların altına kadar uzanır; böylece bir liste bar'ların altından kayar: `content`'e verilen pay listeye içerik payı olarak verilir. Scaffold `containerColor`'ı kenardan kenara, pencerenin sistem çubuklarının arkasına da çizer.

> **Insets.** Each slot is given, as padding, the insets of the window edges it touches: the side bar its start, top and bottom insets; the top bar its top inset and the bottom bar its bottom inset, each with the end inset, and the start inset too when there is no side bar. A bar that pads its content by them draws its background behind the system bar and keeps its content in the safe area. A bar can apply the insets itself instead, with `Modifier.windowInsetsPadding`: the scaffold consumes the insets of the edges a slot does not touch, so the bar gets only its own. The `content`'s padding is each bar's height, or the inset of an edge without a bar, whichever is larger. Insets a parent has already consumed, with `consumeWindowInsets` or a `windowInsetsPadding`, are left out. The scaffold does not consume them for its content, as Material's does not: content that holds another scaffold, a snackbar host or anything else that pads by the window's insets consumes what it is given, with `Modifier.padding(padding).consumeWindowInsets(padding)`, or those insets are added again inside it.
**Pencere payları.** Her yuvaya, dokunduğu pencere kenarlarının payları boşluk olarak verilir: yan bar'a başlangıç, üst ve alt pay; üst bar'a üst pay, alt bar'a alt pay, ikisine de bitiş payı, yan bar yoksa başlangıç payı da. Bu payları içeriğinin çevresine boşluk olarak koyan bir bar, dolgusunu sistem çubuğunun arkasına çizer ve içeriğini güvenli alanda tutar. Bir bar bunun yerine payları kendisi de uygulayabilir, `Modifier.windowInsetsPadding` ile: scaffold bir yuvanın dokunmadığı kenarların paylarını tüketir, böylece bar yalnızca kendi paylarını alır. `content`'e verilen pay her kenarda bar'ın yüksekliği ya da bar'ı olmayan kenarın pencere payıdır, hangisi büyükse. Üstteki bir kapsayıcının `consumeWindowInsets` ya da bir `windowInsetsPadding` ile zaten tükettiği paylar hesaba katılmaz. Scaffold, Material'ınki gibi, içeriği için payları tüketmez: içinde başka bir scaffold, bir snackbar yeri ya da pencere paylarıyla boşluk bırakan başka bir şey tutan içerik, kendisine verileni `Modifier.padding(padding).consumeWindowInsets(padding)` ile tüketir; yoksa o paylar içeride ikinci kez eklenir.

> **Snackbars.** Given `snackbars`, the scaffold shows them in a `PantrixSnackbarHost` over the content and inside the padding the content is given: between the bars, beside the side bar and clear of the window's insets. It also provides them to everything inside it as `LocalPantrixSnackbars`, so a screen shows a snackbar without the state being passed down to it. `snackbarHost` puts the app's own host in that place instead.
**Snackbar'lar.** `snackbars` verilen scaffold onları bir `PantrixSnackbarHost` içinde, içeriğin üstünde ve içeriğe verilen payın içinde gösterir: bar'ların arasında, yan bar'ın yanında ve pencere paylarının dışında. Onları içindeki her şeye `LocalPantrixSnackbars` olarak da verir; böylece bir ekran, durumu parametreyle almadan snackbar gösterir. `snackbarHost` o yere bunun yerine uygulamanın kendi sunucusunu koyar.

> **Colour.** On the theme's own grounds, its background, which is the default, and its surface, the scaffold provides no content colour: there each component draws in its own default, text in `textPrimary` and a spinner in the brand's colour. On a role's fill it provides the colour paired with that fill.
**Renk.** Temanın kendi zeminlerinde, yani varsayılan olan arka zemininde ve yüzeyinde, scaffold içerik rengi vermez: orada her bileşen kendi varsayılanıyla çizilir, metin `textPrimary` ile, spinner markanın rengiyle. Bir rolün dolgusunda o dolguyla eşleşen rengi verir.

> **Order.** A keyboard user moves, and TalkBack reads, from the side bar to the top bar, the content, the bottom bar and the snackbars. The bars and the snackbars are drawn over the content.
**Sıra.** Klavye kullanan biri yan bar'dan üst bar'a, içeriğe, alt bar'a ve snackbar'lara doğru gezer, TalkBack de bu sırayla okur. Bar'lar ve snackbar'lar içeriğin üstüne çizilir.

> **Focus.** A list that scrolls beneath a bar brings what takes the focus to its own edge, and that edge is behind the bar. The list's content says what it keeps free at its ends with `Modifier.scrollPadding`, on a column's content or on each item of a lazy list, and what takes the focus is shown between the bars.
**Odak.** Bir bar'ın altından kayan bir liste, odağı alan öğeyi kendi kenarına getirir, ve o kenar bar'ın arkasıdır. Listenin içeriği, sonlarında bıraktığı boşluğu `Modifier.scrollPadding` ile söyler, bir sütunun içeriğinde ya da lazy bir listenin her öğesinde, ve odağı alan öğe bar'ların arasında gösterilir.

> The scaffold fills a bounded space, usually the window: a scrolling parent has no height to give it.
Scaffold sınırlı bir alanı doldurur, çoğunlukla pencereyi: kaydırılan bir kapsayıcının ona verecek yüksekliği yoktur.

> the scaffold's modifier. The scaffold fills the space it is given.
Scaffold'un modifier'ı. Scaffold kendisine verilen alanı doldurur.

> the bar above the content, given the insets of the edges it touches.
İçeriğin üstündeki bar; dokunduğu kenarların pencere payları ona verilir.

> the bar below the content, given the insets of the edges it touches.
İçeriğin altındaki bar; dokunduğu kenarların pencere payları ona verilir.

> the bar along the start edge, the scaffold's full height, given the insets of the edges it touches.
Başlangıç kenarındaki bar; scaffold'un tam yüksekliğindedir ve dokunduğu kenarların pencere payları ona verilir.

> the app's snackbars: shown over the content, and provided to everything inside as `LocalPantrixSnackbars`. Without them, a scaffold shows no snackbars of its own and keeps the `LocalPantrixSnackbars` of the layout around it.
Uygulamanın snackbar'ları: içeriğin üstünde gösterilir ve içerideki her şeye `LocalPantrixSnackbars` olarak verilir. Verilmezse scaffold kendi snackbar'larını göstermez ve çevresindeki düzenin `LocalPantrixSnackbars`'ını korur.

> what shows the snackbars over the content: by default a `PantrixSnackbarHost` of `snackbars`.
Snackbar'ları içeriğin üstünde gösteren şey: varsayılanı `snackbars` için bir `PantrixSnackbarHost`'tur.

> drawn behind everything, the window's system bars included.
Her şeyin arkasına, pencerenin sistem çubuklarının da arkasına çizilir.

> the colour of text and icons that set none. By default the one paired with `containerColor` when that is a role's fill, and none on the theme's background, on its surface or on a colour the theme does not know: pass one with such a colour when the components' own defaults do not read on it.
Kendi rengini vermeyen metnin ve ikonların rengi. Varsayılanı, `containerColor` bir rolün dolgusuysa onunla eşleşen renktir; temanın arka zemininde, yüzeyinde ya da temanın tanımadığı bir renkte ise hiçbiri. Böyle bir renkle birlikte, bileşenlerin kendi varsayılanları üstünde okunmuyorsa, bir içerik rengi de verilir.

> the insets the scaffold hands to its slots and keeps the content and the snackbars clear of, by default the system bars and the display cutout; any a parent has already consumed are left out. The keyboard is not among them: a screen with text fields adds `Modifier.consumeWindowInsets(padding).imePadding()` to its content.
Scaffold'un yuvalarına verdiği, içeriği ve snackbar'ları da dışında tuttuğu pencere payları: varsayılanı sistem çubukları ve ekran çentiğidir; üstteki bir kapsayıcının zaten tükettiği paylar hesaba katılmaz. Klavye bunların içinde değildir: metin alanı olan bir ekran içeriğine `Modifier.consumeWindowInsets(padding).imePadding()` ekler.

> the screen, given the padding that keeps it clear of the bars and the insets.
Ekran; ona bar'lardan ve pencere paylarından kaçınması için gereken pay verilir.

> The layout of a screen whose navigation moves with its width: along the bottom edge while the scaffold is narrower than `ScaffoldStyle.sideNavigationMinWidth`, 600dp by default, and along the start edge from that width on.
Gezinmesi genişliğiyle birlikte yer değiştiren bir ekranın düzeni: scaffold, varsayılanı 600dp olan `ScaffoldStyle.sideNavigationMinWidth`'ten darken gezinme alt kenardadır, o genişlikten itibaren başlangıç kenarında.

> `navigation` is told where it is, so it can draw the same destinations as a navigation bar at the bottom and as a rail or a sidebar at the start. At the start it runs the scaffold's full height and `topBar` spans the rest; at the bottom it spans the width below the content. The width is the scaffold's own, not the window's, so a scaffold in part of a window decides by the space it has. The navigation stays one composition as it moves, and so does the content: what they remember, a selection or a scroll position, is still there after the window is resized, and what they save comes back where a turned device builds the screen anew.
`navigation`'a nerede olduğu söylenir; böylece aynı hedefleri altta bir navigation bar, başlangıç kenarında bir ray ya da bir sidebar olarak çizebilir. Başlangıç kenarında scaffold'un tam yüksekliğinde durur ve `topBar` kalan genişliğe yayılır; altta ise içeriğin altında, genişlik boyunca uzanır. Genişlik pencerenin değil, scaffold'un kendi genişliğidir: pencerenin bir bölümündeki scaffold kendi alanına göre karar verir. Gezinme yer değiştirirken tek bir kompozisyon olarak kalır, içerik de öyle: hatırladıkları, bir seçim ya da bir kaydırma konumu, pencere yeniden boyutlandırıldıktan sonra da yerindedir. Kaydettikleri ise, cihaz çevrilince ekranın baştan kurulduğu yerde geri gelir.

> **On a table.** A foldable held half open with its fold lying across, like a laptop on a table, keeps the navigation along the bottom edge whatever the width: the lower half is where the hands are, and a column along the start edge would run across the fold. The posture is the window's, `PantrixTheme.window`. A scaffold short enough to fit in one half of that window is taken to be a pane there, and follows its width.
**Masada.** Masadaki bir dizüstü gibi yarı açık tutulan, katı yatay duran katlanır bir cihazda gezinme, genişlik ne olursa olsun alt kenarda kalır: eller alt yarıdadır ve başlangıç kenarındaki bir sütun katın üstünden geçerdi. Duruş pencerenindir: `PantrixTheme.window`. O pencerenin bir yarısına sığacak kadar kısa bir scaffold orada bir bölme sayılır ve genişliğine göre davranır.

> Insets, snackbars, colour and order work as in the `PantrixScaffold` with separate bars: the navigation is given the insets of the edges it touches where it is, and is read and reached where it is, first at the start and after the content at the bottom.
Paylar, snackbar'lar, renk ve sıra ayrı bar'lı `PantrixScaffold`'daki gibi çalışır: gezinmeye, bulunduğu yerde dokunduğu kenarların payları verilir; bulunduğu yerde okunur ve ulaşılır: başlangıçta ilk, altta içerikten sonra.

> the app's destinations, given where they are and the insets of the edges they touch there.
Uygulamanın hedefleri; onlara nerede oldukları söylenir ve orada dokundukları kenarların pencere payları verilir.

> the colour of text and icons that set none. By default the one paired with `containerColor` when that is a role's fill, and none on the theme's background, on its surface or on a colour the theme does not know.
Kendi rengini vermeyen metnin ve ikonların rengi. Varsayılanı, `containerColor` bir rolün dolgusuysa onunla eşleşen renktir; temanın arka zemininde, yüzeyinde ya da temanın tanımadığı bir renkte ise hiçbiri.

> the insets the scaffold hands to its slots and keeps the content and the snackbars clear of, by default the system bars and the display cutout, without the keyboard; any a parent has already consumed are left out.
Scaffold'un yuvalarına verdiği, içeriği ve snackbar'ları da dışında tuttuğu pencere payları: varsayılanı sistem çubukları ve ekran çentiğidir, klavye içinde değildir; üstteki bir kapsayıcının zaten tükettiği paylar hesaba katılmaz.

> this call's own style, which says from what width the navigation moves to the start edge: over every enclosing one. Only the fields it sets change.
Bu çağrının kendi stili; gezinmenin hangi genişlikten itibaren başlangıç kenarına geçtiğini söyler ve çevresindeki her stili ezer. Yalnızca verdiği alanlar değişir.

> Where a `PantrixScaffold` with adaptive navigation puts it.
Uyarlanabilir gezinmesi olan bir `PantrixScaffold`'un gezinmeyi koyduğu yer.

> Along the bottom edge, below the content: a navigation bar. Where the scaffold is narrow, and on a foldable held like a laptop on a table.
Alt kenarda, içeriğin altında: bir navigation bar. Scaffold'un dar olduğu yerde ve masadaki bir dizüstü gibi tutulan katlanır bir cihazda.

> Along the start edge, the scaffold's full height: a navigation rail or a sidebar. The right edge in a right-to-left layout.
Başlangıç kenarında, scaffold'un tam yüksekliğinde: bir ray ya da bir sidebar. Sağdan sola düzende sağ kenarda.

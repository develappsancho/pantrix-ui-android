# foundation/adaptive/PantrixWindow.kt

> Whether the window is narrow: its width class is `WindowWidthClass.Compact`, as a phone held upright is. The layout of one pane, with its navigation along the bottom.
Pencere dar mı: genişlik sınıfı `WindowWidthClass.Compact` mı. Dikey tutulan telefon böyledir. Tek panelli ve gezinmesi altta olan düzenin sorusudur.

> A name for `widthClass == WindowWidthClass.Compact`, for code that reads as the rule it follows: `if (window.isNarrow) BottomBar()`. For "from this width on", compare the class: `widthClass >= Expanded`.
`widthClass == WindowWidthClass.Compact` için bir addır, kod uyduğu kural gibi okunsun diye: `if (window.isNarrow) BottomBar()`. "Şu genişlikten itibaren" için sınıf karşılaştırılır: `widthClass >= Expanded`.

> Whether the window is short: its height class is `WindowHeightClass.Compact`, as a phone on its side is. Such a window is often wide, Medium or Expanded by its width, and has no height to stack bars in: the main action goes to the header and not to a bar along the bottom, and nothing opens from the bottom edge.
Pencere kısa mı: yükseklik sınıfı `WindowHeightClass.Compact` mı. Yatay tutulan telefon böyledir. Böyle bir pencere çoğu zaman geniştir, genişliğine göre Medium ya da Expanded'dır, ama bar'ları üst üste dizecek yüksekliği yoktur: ana eylem alttaki bir bar'a değil başlığa gider ve alt kenardan hiçbir şey açılmaz.

> A name for `heightClass == WindowHeightClass.Compact`:
`heightClass == WindowHeightClass.Compact` için bir addır:

> The value of this window's width class. A class left out takes the value of the class below it, so a layout names only the widths it changes at:
Bu pencerenin genişlik sınıfı için verilen değer. Verilmeyen sınıf bir küçüğünün değerini alır, bu yüzden bir düzen yalnızca değiştiği genişlikleri yazar:

> the value in a Compact window, the narrowest class.
Compact bir pencerede, en dar sınıfta değer.

> the value in a Medium window; `compact`'s where it is left out.
Medium bir pencerede değer; verilmezse `compact`'ınki.

> the value in an Expanded window; `medium`'s where it is left out.
Expanded bir pencerede değer; verilmezse `medium`'unki.

> the value in a Large window; `expanded`'s where it is left out.
Large bir pencerede değer; verilmezse `expanded`'ınki.

> the value in an ExtraLarge window, the widest class; `large`'s where it is left out.
ExtraLarge bir pencerede, en geniş sınıfta değer; verilmezse `large`'ınki.

> The value of this window's height class. A class left out takes the value of the class below it:
Bu pencerenin yükseklik sınıfı için verilen değer. Verilmeyen sınıf bir küçüğünün değerini alır:

> the value in a Compact window, the shortest class: a phone held sideways.
Compact bir pencerede, en kısa sınıfta değer: yan tutulan bir telefon.

> the value in an Expanded window, the tallest class; `medium`'s where it is left out.
Expanded bir pencerede, en uzun sınıfta değer; verilmezse `medium`'unki.

> The value of the width class of the window in effect: `byWidth` of `PantrixTheme.window` in one word, for a composable that needs a value and not the window. A class left out takes the value of the class below it:
Geçerli pencerenin genişlik sınıfı için verilen değer: `PantrixTheme.window`'un `byWidth`'i, tek sözcükle. Pencereye değil bir değere ihtiyacı olan composable içindir. Verilmeyen sınıf bir küçüğünün değerini alır:

> The page's margin and the gutter between its columns need no picking: `PantrixTheme.layout` has them by class. The caller is composed again when the class changes and not as the window is resized within it. It goes by the width alone; for the height, and outside a composable, ask the window: `byHeight`, `byWidth`.
Sayfanın kenar boşluğu ve sütun arası elle seçilmez: `PantrixTheme.layout` onları sınıfa göre verir. Çağıran, sınıf değişince yeniden kurulur; pencere sınıfın içinde boyut değiştirirken kurulmaz. Yalnızca genişliğe bakar. Yükseklik için ve bir composable'ın dışında pencereye sorulur: `byHeight`, `byWidth`.

> The window the content is drawn in, as a layout needs to know it: how wide and how tall it is, and how its device is folded. `PantrixTheme` provides it, and `PantrixTheme.window` reads it: nothing is set up for it.
İçeriğin çizildiği pencere, bir düzenin bilmesi gereken hâliyle: ne kadar geniş ve ne kadar yüksek olduğu, cihazının nasıl katlandığı. `PantrixTheme` onu sağlar, `PantrixTheme.window` okur: kurulumu yoktur.

> It is the window, not the device and not the screen: an app in half of a split screen, or in a window of its own on a tablet, is as wide as that. A layout asks the class rather than the size:
Cihaz ya da ekran değil, penceredir: bölünmüş ekranın yarısındaki ya da bir tablette kendi penceresindeki uygulama o kadar geniştir. Bir düzen boyuta değil sınıfa sorar:

> The window is one object for as long as the theme stands, and its values are read when asked. Whoever reads `widthClass` or `heightClass` is composed again when the class changes and not before; whoever reads `size` follows every change, each frame of a rotation and each pixel of a resized window.
Tema durduğu sürece pencere tek bir nesnedir ve değerleri sorulduğunda okunur. `widthClass` ya da `heightClass` okuyan, sınıf değişince yeniden kurulur, daha önce değil. `size` okuyan her değişimi izler: bir dönüşün her karesini, boyutu değişen bir pencerenin her pikselini.

> A component that is a pane of its own, a scaffold or a sheet, measures the room it is given rather than asking the window: inside a narrow pane the window is still wide. `BoxWithPantrixWindow` tells a component that room as a window.
Kendi başına bir panel olan bileşen, bir scaffold ya da bir sheet, pencereye sormaz, kendisine verilen yeri ölçer: dar bir panelin içinde pencere yine geniştir. `BoxWithPantrixWindow` bir bileşene o yeri bir pencere olarak söyler.

> The window's size, with its system bars: what Compose tells of the window from the first composition.
Pencerenin boyutu, sistem çubuklarıyla birlikte: Compose'un ilk kompozisyondan pencere hakkında söylediği.

> The class of the window's width: what the layout is chosen by.
Pencerenin genişlik sınıfı: düzen buna göre seçilir.

> The class of the window's height: `WindowHeightClass.Compact` is a phone on its side.
Pencerenin yükseklik sınıfı: `WindowHeightClass.Compact` yatay tutulan bir telefondur.

> How the window's device is folded; `WindowPosture.Flat` where there is no fold.
Pencerenin cihazının nasıl katlandığı. Kat yeri olmayan yerde `WindowPosture.Flat`'tir.

> Where this window's classes begin: the bounds it is classed by. A size classed by hand goes by the same bounds, as `BoxWithPantrixWindow` classes the room a component is given:
Bu pencerenin sınıflarının başladığı yer: pencerenin sınıflandığı sınırlar. Elle sınıflanan bir boyut da aynı sınırlara uyar, `BoxWithPantrixWindow`'un bir bileşene verilen yeri sınıflaması gibi:

> A window of fixed values, for where the real one is not the answer: a test or a preview of a layout at a size, and Compose embedded in a part of a screen of views, where the room is that part's.
Değerleri sabit bir pencere, gerçeğinin doğru cevabı vermediği yerler için: bir düzenin belli bir boyuttaki testi ya da önizlemesi ve view'lardan oluşan bir ekranın bir parçasına gömülen Compose. Orada yer o parçanındır.

> the window's size, which its width and height classes come from.
pencerenin boyutu; genişlik ve yükseklik sınıfları ondan gelir.

> how the window's device is folded: flat, as every device with no fold is, unless a fold is given.
pencerenin cihazının nasıl katlandığı: bir kat verilmedikçe düz, katı olmayan her cihaz gibi.

> the widths and heights each class starts at: Android's window size classes unless the product has its own.
her sınıfın başladığı genişlikler ve yükseklikler: ürünün kendi sınırları yoksa Android'in pencere boyutu sınıfları.

> The window in effect: the one the nearest `PantrixTheme` provides. With no theme around, the one Compose reports, classed by the default breakpoints and flat.
Geçerli pencere: en yakın `PantrixTheme`'in sağladığı pencere. Çevrede tema yoksa Compose'un bildirdiği penceredir, varsayılan sınırlarla sınıflanır ve düzdür.

> `PantrixTheme.window` reads it. Provide it to give a part of the screen a window of its own without a second theme: a pane whose content is to answer to the pane's width.
`PantrixTheme.window` onu okur. Ekranın bir parçasına ikinci bir tema olmadan kendi penceresini vermek için sağlanır: içeriği panelin genişliğine bakması gereken bir panele.

> The value of this window's posture: `book` while the device is held half open like a book, its fold upright; `tabletop` while it is held like a laptop on a table, its fold lying across; `flat` the rest of the time, which is every device with no fold and a foldable opened flat. A posture left out takes `flat`'s value, so a layout names only the postures it changes in:
Bu pencerenin duruşu için verilen değer: cihaz kitap gibi yarı açık ve kat yeri dikey tutulurken `book`, masadaki bir dizüstü gibi kat yeri yatay tutulurken `tabletop`, geri kalan zamanda `flat`. Bu da kat yeri olmayan her cihaz ve düz açılmış bir katlanabilir demektir. Verilmeyen duruş `flat`'in değerini alır, bu yüzden bir düzen yalnızca değiştiği duruşları yazar:

> A device folded both ways at once is taken as a book. The third of a family with `byWidth` and `byHeight`.
Aynı anda iki yönde de katlanmış bir cihaz kitap sayılır. `byWidth` ve `byHeight` ile aynı ailenin üçüncüsüdür.

> Whether the window in effect is at least `width` wide: for a layout that changes at a width none of the classes begins at.
Geçerli pencere en az `width` genişliğinde mi: hiçbir sınıfın başlamadığı bir genişlikte değişen düzen içindir.

> The caller is composed again when the window crosses `width`, either way, and not while it is resized on one side of it. `PantrixTheme.window.size.width >= width` asks the same, and its reader is composed again at every size: each frame of a rotation, each pixel of a resized window.
Çağıran, pencere `width`'i hangi yönde olursa olsun geçerken yeniden kurulur; pencere onun bir yanında boyut değiştirirken kurulmaz. `PantrixTheme.window.size.width >= width` aynı şeyi sorar ve onu okuyan her boyutta yeniden kurulur: bir dönüşün her karesinde, boyutu değişen bir pencerenin her pikselinde.

> A width that is not known counts as zero, so the answer is false. Where every layout of a product changes at the same widths, give the window those instead: `PantrixBreakpoints`.
Bilinmeyen bir genişlik sıfır sayılır, yani cevap false'tur. Bir ürünün bütün düzenleri aynı genişliklerde değişiyorsa bunun yerine o genişlikler pencereye verilir: `PantrixBreakpoints`.

> The window Compose reports, classed by `breakpoints` and folded as `posture` says: what `PantrixTheme` provides when it is given none.
Compose'un bildirdiği pencere; `breakpoints` ile sınıflanır ve `posture`'ın dediği gibi katlanır: `PantrixTheme`'in kendisine pencere verilmediğinde sağladığı.

> Give it to the theme to class by breakpoints of the product's own, or to tell a fold the system does not:
Ürünün kendi sınırlarıyla sınıflamak ya da sistemin bildirmediği bir katlanmayı bildirmek için temaya verilir:

> The window stays the same object while `posture` changes; it is replaced when `breakpoints` are.
Pencere, `posture` değişirken aynı nesne kalır; `breakpoints` değiştiğinde yenisi kurulur.

> The window a theme or a provider around this call has given, or null when there is none: what a theme inside another takes when it is given no window of its own, so that a window pinned by a test is not lost in it.
Bu çağrının çevresindeki bir temanın ya da bir sağlayıcının verdiği pencere, yoksa null. Başka bir temanın içindeki tema, kendisine pencere verilmediğinde bunu alır: böylece bir testin sabitlediği pencere içteki temada kaybolmaz.

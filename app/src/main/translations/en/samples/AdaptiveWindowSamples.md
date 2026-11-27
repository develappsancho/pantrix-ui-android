# samples/AdaptiveWindowSamples.kt

> Genişlik ve yükseklik sınıfı
Width class and height class

> `PantrixTheme.window` pencereyi verir; bir düzen onun sınıfına sorar. Dikey tutulan bir telefonda genişlik `Compact`'tır; yatay çevrilince çoğu telefonda genişlik `Expanded`, yükseklik `Compact` olur. Yatay tutulan büyük bir tablet 1200 dp'den itibaren `Large`'dır: bölünmüş ekranın ayırıcısını sürükleyince sınıflar sırayla değişir. Karttaki pencere seçicisinde "Dar" `Compact`, "Orta" `Medium`, "Kısa" `Expanded`, "Geniş" `Large` genişlik yazar; yükseklik "Kısa"da `Compact`, "Orta"da `Expanded`, öteki ikisinde `Medium`'dur.
`PantrixTheme.window` gives the window; a layout asks its class. On a phone held upright the width is `Compact`; on most phones turned on their side the width becomes `Expanded` and the height `Compact`. A large tablet on its side is `Large` from 1200 dp: drag the divider of split screen, and the classes change one after another. In the card's window selector "Narrow" shows a `Compact` width, "Medium" a `Medium` one, "Short" an `Expanded` one and "Wide" a `Large` one; the height is `Compact` in "Short", `Expanded` in "Medium" and `Medium` in the other two.

> Sınıfı okuyan composable yalnızca sınıf değişince yeniden kurulur: pencere bir sınıfın içinde büyüyüp küçülürken bu örnek yerinde durur. Son satır yükseklik sınıfına bakar: `WindowHeightClass.Compact` bir pencerede altta bir bar için yer yoktur.
A composable that reads the class is composed again only when the class changes: while the window grows and shrinks inside a class, this example stays as it is. The last line looks at the height class: a `WindowHeightClass.Compact` window has no room for a bar at the bottom.

> "Genişlik sınıfı: ${window.widthClass.name}"
"Width class: ${window.widthClass.name}"

> "Yükseklik sınıfı: ${window.heightClass.name}"
"Height class: ${window.heightClass.name}"

> "alta bar dizilmez"
"no bar at the bottom"

> "alta bar dizilir"
"a bar at the bottom"

> "Yüksekliğe göre: $bars"
"By the height: $bars"

> "isNarrow: ${if (window.isNarrow) "evet" else "hayır"}"
"isNarrow: ${if (window.isNarrow) "yes" else "no"}"

> "isShort: ${if (window.isShort) "evet" else "hayır"}"
"isShort: ${if (window.isShort) "yes" else "no"}"

> "byHeight: ${barHeight.value.roundToInt()} dp yüksekliğinde bar"
"byHeight: a bar ${barHeight.value.roundToInt()} dp tall"

> "responsive: $formColumns sütunlu form"
"responsive: a $formColumns-column form"

> "layout.margin: ${layout.margin.value.roundToInt()} dp sayfa kenar boşluğu"
"layout.margin: ${layout.margin.value.roundToInt()} dp at the page's sides"

> "layout.gutter: ${layout.gutter.value.roundToInt()} dp sütun arası"
"layout.gutter: ${layout.gutter.value.roundToInt()} dp between columns"

> "layout.columns: ${layout.columns} sütunluk ızgara"
"layout.columns: a grid of ${layout.columns} columns"

> "layout.maxContentWidth: "
"layout.maxContentWidth: "

> "sınırsız"
"no bound"

> "${layout.maxContentWidth.value.roundToInt()} dp"
"${layout.maxContentWidth.value.roundToInt()} dp"

> "${PantrixTheme.window.widthClass.name}: ${layout.columns} sütun, aralarında "
"${PantrixTheme.window.widthClass.name}: ${layout.columns} columns, "

> "${layout.gutter.value.roundToInt()} dp"
"${layout.gutter.value.roundToInt()} dp between them"

> "Makale"
"Article"

> "Bağlantılar"
"Links"

> "$span sütun · ${width.value.roundToInt()} dp"
"$span columns · ${width.value.roundToInt()} dp"

> "Başta"
"At the start"

> "Ortada"
"In the middle"

> "Bir paragraf tabletin yatay ekranı boyunca uzanırsa göz satırın sonundan bir sonrakinin "
"A paragraph that runs across a tablet's screen on its side loses the eye on its way back from the end of a line to the "

> "başına dönerken yolunu kaybeder. İçerik bir genişlikte durur, pencerenin geri kalanı "
"start of the next. The content stops at a width, and the rest of the window is left empty beside "

> "yanında boş kalır."
"it."

> "${PantrixTheme.window.widthClass.name}: en fazla "
"${PantrixTheme.window.widthClass.name}: at the most "

> "${widest.value.roundToInt()} dp"
"${widest.value.roundToInt()} dp"

> "rememberWindowIsAtLeast(1000.dp): ${if (threeColumns) "evet, üç sütun" else "hayır, iki sütun"}"
"rememberWindowIsAtLeast(1000.dp): ${if (threeColumns) "yes, three columns" else "no, two columns"}"

> "Boyut: ${size.width.value.roundToInt()} × ${size.height.value.roundToInt()} dp"
"Size: ${size.width.value.roundToInt()} × ${size.height.value.roundToInt()} dp"

> "Kitap (yarı açık, kat yeri dikey)"
"Book (half open, fold upright)"

> "Masa (yarı açık, kat yeri yatay)"
"Tabletop (half open, fold lying across)"

> "Düz, iki ekran (menteşe pencereyi ayırıyor)"
"Flat, two screens (the hinge separates the window)"

> "Düz (kat yeri var, ekran tek parça)"
"Flat (there is a fold, the screen is one piece)"

> "Düz"
"Flat"

> "tek parça"
"one piece"

> "yan yana iki yarı"
"two halves side by side"

> "alt alta iki yarı"
"two halves, one above the other"

> "Duruş: $named"
"Posture: $named"

> "byPosture: $halves"
"byPosture: $halves"

> "Kat yeri: ${fold.orientation.name}, yarı açık: ${if (fold.isHalfOpened) "evet" else "hayır"}, "
"Fold: ${fold.orientation.name}, half open: ${if (fold.isHalfOpened) "yes" else "no"}, "

> "ayırıyor: ${if (fold.isSeparating) "evet" else "hayır"}, örtüyor: ${if (fold.isOccluding) "evet" else "hayır"}"
"separating: ${if (fold.isSeparating) "yes" else "no"}, occluding: ${if (fold.isOccluding) "yes" else "no"}"

> "Sistemin söylediği kat yeri sayısı: ${systemWindowPosture().folds.size}"
"Folds the system reports: ${systemWindowPosture().folds.size}"

> "Alt yarıda sekme bar'ı"
"Tab bar in the lower half"

> "Altta sekme bar'ı"
"Tab bar at the bottom"

> "Yanda ray, beş öğeyle (kısa pencere)"
"Rail at the side, with five items (short window)"

> "Sidebar ve üst bar"
"Sidebar and top bar"

> "Yanda etiketli ray"
"Labelled rail at the side"

> "İki panel, kat yerinden bölünmüş"
"Two panes, split at the fold"

> "Tek panel; detay üstüne açılır"
"One pane; the detail opens over it"

> "Tek, geniş panel"
"One wide pane"

> "Liste (340 dp) ve detay yan yana"
"List (340 dp) and detail side by side"

> "Çok sütunlu pano"
"Dashboard of several columns"

> "Üst yarı bakılacaklar, alt yarı kontroller"
"What is looked at in the upper half, controls in the lower"

> "Altta sabit bar"
"Fixed bar at the bottom"

> "Başlıktaki düğme"
"Button in the header"

> "Gezinme: $navigation"
"Navigation: $navigation"

> "Paneller: $panes"
"Panes: $panes"

> "Ana eylem: $mainAction"
"Main action: $mainAction"

> "Temanın sınırlarıyla: ${window.widthClass.name}"
"By the theme's breakpoints: ${window.widthClass.name}"

> "Medium 360 dp'de başlarsa: ${own.widthClassOf(window.size.width).name}"
"If Medium begins at 360 dp: ${own.widthClassOf(window.size.width).name}"

> "Genişlik sınıfı: ${PantrixTheme.window.widthClass.name}"
"Width class: ${PantrixTheme.window.widthClass.name}"

> "Sayfanın kenarı: ${PantrixTheme.layout.margin.value.roundToInt()} dp"
"The page's margin: ${PantrixTheme.layout.margin.value.roundToInt()} dp"

> "Kütüphanenin Medium kenarı: ${library.medium.margin.value.roundToInt()} dp · bu temanın: "
"The library's Medium margin: ${library.medium.margin.value.roundToInt()} dp · this theme's: "

> "${LocalPantrixLayouts.current.medium.margin.value.roundToInt()} dp"
"${LocalPantrixLayouts.current.medium.margin.value.roundToInt()} dp"

> "Uygulama"
"Apps"

> "Build"
"Builds"

> "Testçi"
"Testers"

> "Davet"
"Invites"

> // Sayfanın yeri: içerik onun içinde en fazla genişliğe kadar uzanır.
// The page's room: the content reaches across it up to its widest.

> // İki yarının dizilişi duruşa göre: kitapta yan yana, masada alt alta, öteki her durumda tek parça.
// How the two halves lie, by posture: side by side in a book, one above the other on a table, one piece otherwise.

> // Masa duruşunda alt yarı kontrollerin yeridir. Kısa pencerede ray yanda kalır ama sekme bar'ının beş öğesini
// In the tabletop posture the lower half is where the controls go. In a short window the rail stays at the side

> // taşır: daha fazlası o yüksekliğe sığmaz.
// but carries the tab bar's five items: more than that do not fit in that height.

> // Panel sayısı: önce duruşa, düz pencerede genişliğe göre. İki yardımcı iç içe: `byPosture`'ın `flat` değerini
// The number of panes: by posture first, and by width in a flat window. Two helpers, one inside the other:

> // `byWidth` seçer.
// `byWidth` picks the `flat` value of `byPosture`.

> // Ana eylem yalnızca dikey telefonda altta sabit durur.
// The main action stays fixed at the bottom only on a phone held upright.

> // Elle sınıflamak boyutu okur: bu örnek pencerenin her boyutunda yeniden kurulur. Bir ürün bunu yapmaz, sınırlarını
// Classing by hand reads the size: this example is recomposed at every size of the window. A product does not

> // temaya verir.
// do this: it gives its breakpoints to the theme.

> Dar mı, kısa mı
Is it narrow, is it short?

> `isNarrow` genişlik sınıfının `Compact` olduğunu söyler: dikey tutulan telefon böyledir, tek panelli ve gezinmesi altta olan düzenin sorusudur. `isShort` yükseklik sınıfının `Compact` olduğunu söyler: yatay tutulan telefon böyledir; çoğu zaman geniştir ama alta bar dizecek yüksekliği yoktur.
`isNarrow` says the width class is `Compact`, as a phone held upright is: it is the question of the layout of one pane, with its navigation along the bottom. `isShort` says the height class is `Compact`, as a phone on its side is; such a window is often wide, but has no height to stack bars in along the bottom.

> Dikey telefonda ilki evet, ikincisi hayır yazar; telefonu yatay çevirince çoğu telefonda tersi olur. Bölünmüş ekranda pencereyi 600 dp'den dar ya da 480 dp'den kısa yapınca cevap değişir. Karttaki pencere seçicisinde "Dar" ilkine, "Kısa" ikincisine evet yazar; "Orta" ve "Geniş" ikisine de hayır. "Şu genişlikten itibaren" için sınıf karşılaştırılır: `widthClass >= WindowWidthClass.Expanded`.
On a phone held upright the first says yes and the second no; turn the phone on its side and on most phones it is the other way round. In split screen the answer changes when the window is made narrower than 600 dp or shorter than 480 dp. In the card's window selector "Narrow" says yes to the first and "Short" to the second; "Medium" and "Wide" say no to both. For "from this width on", compare the class: `widthClass >= WindowWidthClass.Expanded`.

> Sınıfa göre sütun sayısı
Number of columns by class

> `byWidth` pencerenin genişlik sınıfına göre bir değer seçer. Burada sütun sayısı: `byWidth(compact = 2, medium = 4)` ile dar pencerede kutular ikişer, 600 dp'den itibaren dördü yan yana durur. Verilmeyen sınıf bir küçüğünün değerini alır: `Expanded` ve sonrası da 4'tür. Karttaki pencere seçicisinden "Dar" ve "Geniş"i dene ya da telefonu çevir: dizilim değişir.
`byWidth` picks a value by the window's width class. Here it is the number of columns: with `byWidth(compact = 2, medium = 4)` the boxes stand two to a row in a narrow window, and all four side by side from 600 dp on. A class left out takes the value of the class below it: `Expanded` and those after it are 4 too. Try "Narrow" and "Wide" in the card's window selector or turn the phone: the arrangement changes.

> Kutuların arası, yanlarda da altta da, temanın sütun arasıdır: `PantrixTheme.layout.gutter`.
The gap between the boxes, at their sides and under them alike, is the theme's gutter: `PantrixTheme.layout.gutter`.

> Yüksekliğe göre değer
A value by height

> `byHeight` aynı işi yükseklik sınıfıyla yapar: yüksekliğin kıt olduğu yerde bir değeri küçültür. Burada bir barın yüksekliği: kısa pencerede 44 dp, ötekilerde 56 dp. Karttaki pencere seçicisinden "Kısa"yı seçince ya da telefonu yatay çevirince bar alçalır.
`byHeight` does the same with the height class: it makes a value smaller where height is scarce. Here it is a bar's height: 44 dp in a short window, 56 dp in the others. Pick "Short" in the card's window selector or turn the phone on its side, and the bar gets lower.

> Kısa yazım: responsive
The short form: responsive

> `responsive(...)`, temanın penceresinin `byWidth`'idir, tek sözcükle: pencerenin kendisi gerekmeyen, tek bir değer isteyen composable'da kullanılır. Burada bir formun sütun sayısı: `Compact`'ta 1, `Medium`'dan itibaren 2, `Large`'dan itibaren 3. `Expanded` verilmedi, `Medium`'un değerini alır; `ExtraLarge` da `Large`'ınkini. Karttaki pencere seçicisinde "Dar" 1, "Orta" ve "Kısa" 2, "Geniş" 3 sütun yazar.
`responsive(...)` is `byWidth` of the theme's window, in one word: it is for a composable that wants a single value and does not need the window itself. Here it is the number of columns of a form: 1 in `Compact`, 2 from `Medium` on, 3 from `Large` on. `Expanded` is left out and takes the value of `Medium`, and `ExtraLarge` that of `Large`. In the card's window selector "Narrow" says 1 column, "Medium" and "Short" 2, and "Wide" 3.

> Yalnızca genişliğe bakar ve yalnızca bir composable'ın içinde çağrılır; yükseklik için pencereye sorulur. Çağıran, sınıf değişince yeniden kurulur; pencere sınıfın içinde boyut değiştirirken kurulmaz.
It goes by the width alone and is called only inside a composable; for the height, ask the window. The caller is recomposed when the class changes, and not as the window is resized within it.

> Düzen ölçüleri
Layout measures

> `PantrixTheme.layout` sayfanın ölçülerini bu pencerenin sınıfı için verir; elle seçilmez. `margin` sayfanın yanlardaki boşluğudur: telefonda 16, 600 dp'den itibaren 24, 1200 dp'den itibaren 32 dp. Bu uygulamanın her sayfası içeriğini onunla içeri alır; pencere büyüdükçe sayfanın kenarları açılır. `gutter` sütunların ve yan yana panellerin arasındaki boşluktur: 16, 840 dp'den itibaren 24 dp. `columns` ızgaranın sütun sayısıdır: 4, 600 dp'den itibaren 8, 840 dp'den itibaren 12. `maxContentWidth` içeriğin en fazla genişliğidir: 1200 dp'ye kadar sınırsız, sonra 1040 dp. Karttaki pencere seçicisinden "Dar" ve "Geniş"i dene: sayılar büyür.
`PantrixTheme.layout` gives the page's measures for this window's class; they are not chosen by hand. `margin` is the room at the page's sides: 16 on a phone, 24 from 600 dp, 32 from 1200 dp. Every page of this app pads its content by it; as the window grows, the page's edges open. `gutter` is the room between columns and between panes side by side: 16, and 24 from 840 dp. `columns` is how many columns the grid has: 4, 8 from 600 dp, 12 from 840 dp. `maxContentWidth` is how wide the content grows at the most: without a bound up to 1200 dp, then 1040 dp. Try "Narrow" and "Wide" in the card's window picker: the numbers grow.

> Kenar boşluğu ile sütun arası boşluktur: temanın yoğunluğu onları boşluk ölçeğiyle birlikte ölçekler. Sütun sayısı bir sayı, en fazla genişlik içeriğin ölçüsüdür; yoğunluk onları değiştirmez. "Ayarlar"dan yoğunluğu değiştir: ilk iki sayı değişir. Okuyan, pencerenin sınıfı değişince yeniden kurulur.
The margin and the gutter are air: the theme's density scales them with the spacing scale. The columns are a count and the widest is a measure of the content; the density does not change them. Change the density in "Settings": the first two numbers change. The reader is composed again when the window's class changes.

> Sütun ızgarası
A grid of columns

> Sayfanın ızgarası: her şerit bir sütun, aralarında temanın sütun arası. `layout.columns` telefonda 4, 600 dp'den itibaren 8, 840 dp'den itibaren 12'dir; sütunlar sayfanın kenar boşluğunun içindeki yeri paylaşır. Karttaki pencere seçicisinden "Dar", "Orta" ve "Geniş"i dene: şeritlerin sayısı değişir.
The page's grid: each strip a column, the theme's gutter between them. `layout.columns` is 4 on a phone, 8 from 600 dp and 12 from 840 dp; the columns share the room inside the page's margins. Try "Narrow", "Medium" and "Wide" in the card's window picker: the number of strips changes.

> Sütunlara yayılan parçalar
Parts spanning columns

> `layout.spanWidth(available, span)` birkaç sütunluk bir parçanın genişliğini verir: sütunları ve aralarındaki sütun aralarıyla birlikte. Burada bir makale ve yanındaki bağlantılar. Telefonda ikisi de 4 sütundur, alt alta durur; 600 dp'den itibaren 5 ve 3 sütun, 840 dp'den itibaren 8 ve 4 sütun yan yana. Yan yana iki parça ve aralarındaki sütun arası satırı tam doldurur. Hangi parçanın kaç sütun olduğunu `byWidth` seçer.
`layout.spanWidth(available, span)` gives the width of a part a few columns wide: its columns, and the gutters between them. Here an article and the links beside it. On a phone both are 4 columns, one above the other; from 600 dp 5 and 3 columns, and from 840 dp 8 and 4 columns, side by side. Two parts side by side and the gutter between them fill the row exactly. `byWidth` chooses how many columns each part has.

> İçeriğin en fazla genişliği
The content's widest

> `Modifier.maxContentWidth()` içeriği temanın en fazla genişliğinde tutar: 1200 dp'den geniş bir pencerede 1040 dp, daha darında sınırsız. Bir tabletin yatay ekranı boyunca uzanan bir satır okunmaz; geri kalan yer içeriğin yanında boş kalır. İçerik başa ya da ortaya hizalanır: başta, başlığıyla aynı hizada; ortada, iki yanında eşit boşlukla. Karttaki pencere seçicisinden "Geniş"i seç: yazı 1040 dp'de durur, çerçeve onun ötesine uzanır. "Orta"da yazı çerçeve kadar geniştir.
`Modifier.maxContentWidth()` keeps content to the theme's widest: 1040 dp in a window wider than 1200 dp, and no bound in a narrower one. A line that runs across a tablet's screen on its side is not read; the rest of the room is left empty beside the content. The content is aligned at the start or in the middle: at the start, in line with its title; in the middle, with as much room on either side. Pick "Wide" in the card's window picker: the text stops at 1040 dp and the frame reaches past it. In "Medium" the text is as wide as the frame.

> Sınıflara uymayan bir eşik
A threshold that fits none of the classes

> `rememberWindowIsAtLeast(1000.dp)`: pencere en az 1000 dp geniş mi. 840'ta başlayan `Expanded`'ın da 1200'de başlayan `Large`'ın da karşılamadığı, bir ekrana özgü eşik içindir. Bir tablette bölünmüş ekranın ayırıcısını 1000 dp'nin iki yanına sürükle: cevap orada değişir. Karttaki pencere seçicisinde "Dar", "Orta" ve "Kısa" hayır, "Geniş" evet yazar.
`rememberWindowIsAtLeast(1000.dp)`: whether the window is at least 1000 dp wide. It is for a threshold of one screen's own, which neither `Expanded`, beginning at 840, nor `Large`, beginning at 1200, meets. On a tablet, drag the divider of split screen to either side of 1000 dp: that is where the answer changes. In the card's window selector "Narrow", "Medium" and "Short" say no, and "Wide" says yes.

> Bu composable yalnızca pencere 1000 dp'yi geçerken yeniden kurulur; aynı soruyu `window.size.width >= 1000.dp` diye sormak onu her boyutta yeniden kurardı.
This composable is recomposed only when the window crosses 1000 dp; asking the same as `window.size.width >= 1000.dp` would recompose it at every size.

> Pencerenin boyutu
The window's size

> `size` pencerenin boyutudur. Onu okuyan her değişimi izler: bir dönüşün her karesinde, bölünmüş ekranın sürüklenen ayırıcısının her pikselinde yeniden kurulur. Bu yüzden bir düzen kararı için okunmaz. Burada yalnızca gösterilir; bu örnek kendi composable'ında okuduğu için sayfanın gerisi pencere değişirken yerinde durur.
`size` is the window's size. Whoever reads it follows every change: it is recomposed at each frame of a rotation and at each pixel of split screen's dragged divider. So it is not read for a layout decision. Here it is only shown; since this example reads it in a composable of its own, the rest of the page stays where it is while the window changes.

> Android pencerenin boyutunu ilk kompozisyondan söyler: bir karar onu beklemeden verilir.
Android tells the window's size from the first composition: a decision is made without waiting for it.

> Karttaki pencere seçicisinin "Dar", "Orta", "Kısa" ve "Geniş" pencereleri sabit birer boyuttur: burada o boyut yazar.
The "Narrow", "Medium", "Short" and "Wide" windows of the card's window selector are fixed sizes: here that size is shown.

> Katlanma duruşu
Fold posture

> `posture` cihazın nasıl katlandığını söyler. Düzen iki duruş için yazılır: `isBook` yarı açık ve kat yeri dikey (yan yana iki panel, kat yerinden bölünmüş), `isTabletop` yarı açık ve kat yeri yatay (bakılacaklar üstte, kontroller altta). Düz açılmış tek ekranlı bir katlanabilirde kat yeri vardır ama hiçbir şeyi ayırmaz; iki ekranlı bir cihazın menteşesi düz açıkken de pencereyi ayırır (`separatingFold`).
`posture` says how the device is folded. A layout is written for two postures: `isBook` is half open with the fold upright (two panes side by side, split at the fold), `isTabletop` is half open with the fold lying across (what is looked at above, controls below). A single-screen foldable opened flat has a fold, but it separates nothing; the hinge of a two-screen device separates the window even when it is opened flat (`separatingFold`).

> `byPosture` duruşa göre bir değer seçer; verilmeyen duruş `flat`'in değerini alır, yani katlanmayan cihazda hiçbir şey değişmez. Katlanmayan bir telefonda burada "Düz" ve "tek parça" yazar; ötekiler katlanabilir bir cihazda ya da Android Emulator'ün katlanan cihazında görülür. Karttaki pencere seçicisinden "Kitap" ile "Masa"yı seç: ikisi de yarı açık bir kat yeri olan sabit bir penceredir. Son satır yine gerçeği yazar: sistemin söylediği, örneğe verilen pencereden bağımsızdır.
`byPosture` picks a value by posture; a posture left out takes the value of `flat`, so nothing changes on a device that does not fold. On a phone that does not fold it says "Flat" and "one piece" here; the others are seen on a foldable device or on a folding device of the Android Emulator. Pick "Book" and "Table" in the card's window selector: both are fixed windows with a fold held half open. The last line still says what is real: what the system says does not depend on the window the example is given.

> Her kat yeri bir `WindowFold`'dur: yönü, yarı açık olup olmadığı, pencereyi ayırıp ayırmadığı, bir şeyi örtüp örtmediği. Temanın penceresi duruşu sistemden okur, `systemWindowPosture()`; son satır onu doğrudan sorar.
Each fold is a `WindowFold`: its orientation, whether it is half open, whether it separates the window, whether it occludes something. The theme's window reads the posture from the system, `systemWindowPosture()`; the last line asks it directly.

> Bu pencerede bir düzenin seçeceği
What a layout would pick in this window

> Yardımcılar bir araya gelince: bir düzen bu pencerede neyi seçerdi. Gezinmenin yeri, panel sayısı ve ana eylemin yeri. Kurallar bu örneğin kodundadır ve bir ürünün düzeni için örnektir; kütüphanenin kuralı değildir.
The helpers put together: what a layout would pick in this window. Where the navigation goes, how many panes there are and where the main action goes. The rules are in this example's code and are an example for a product's layout; they are not the library's rule.

> Dikey telefonda altta sekme bar'ı, tek panel ve altta sabit bir eylem bar'ı yazar. Yatay çevrilince gezinme yana geçer ve eylem başlığa çıkar: kısa pencerede alta bar dizilmez. 840 dp'den itibaren liste ve detay yan yana gelir; 1200 dp'den itibaren gezinme bir sidebar, düzen çok sütunlu bir pano olur. Karttaki pencere seçicisinden "Dar", "Orta", "Kısa" ve "Geniş"i dene: dördünde de başka bir düzen yazar. Kitap duruşunda iki panel tam kat yerinden ayrılır; iki ekranlı bir cihazın dikey menteşesi düz açıkken de panelleri orada ayırır.
On a phone held upright the answer is a tab bar at the bottom, one pane and a fixed action bar at the bottom. With the phone on its side the navigation moves to the side and the action goes up into the header: in a short window no bars are stacked along the bottom. From 840 dp the list and the detail come side by side; from 1200 dp the navigation becomes a sidebar and the layout a dashboard of several columns. Try "Narrow", "Medium", "Short" and "Wide" in the card's window selector: each of the four gives a different layout. In the book posture the two panes part exactly at the fold; the upright hinge of a two-screen device parts the panes there even when it is opened flat.

> Kendi sınırlarıyla sınıflanan pencere
A window classed by breakpoints of its own

> Sınıfların sınırları `PantrixBreakpoints`'tir. Varsayılanı Android'in pencere boyutu sınıflarıdır: genişlikte 600, 840, 1200 ve 1600 dp, yükseklikte 480 ve 900 dp. Düzenleri başka genişliklerde değişen bir ürün kendi sınırlarını temaya verir, `PantrixTheme(window = rememberPantrixWindow(breakpoints = ...))`, ve her yardımcı onlara uyar.
The breakpoints of the classes are `PantrixBreakpoints`. The default is Android's window size classes: 600, 840, 1200 and 1600 dp in width, 480 and 900 dp in height. A product whose layouts change at other widths gives the theme its own breakpoints, `PantrixTheme(window = rememberPantrixWindow(breakpoints = ...))`, and every helper follows them.

> Burada aynı genişlik iki sınırla sınıflanır: temanın penceresininkilerle ve `Medium`'u 360 dp'de başlayan bir ürününkilerle. Dikey tutulan, en az 360 dp genişliğindeki bir telefon ilkinde `Compact`, ikincisinde `Medium`'dur; 600 dp'den itibaren ikisi aynı cevabı verir. Karttaki pencere seçicisinde "Dar" böyle bir telefondur; "Geniş"te iki satır da `Large` yazar.
Here the same width is classed by two sets of breakpoints: those of the theme's window, and those of a product whose `Medium` begins at 360 dp. A phone held upright that is at least 360 dp wide is `Compact` by the first and `Medium` by the second; from 600 dp on the two give the same answer. In the card's window selector "Narrow" is such a phone; in "Wide" both lines say `Large`.

> Kendi sınırların ve düzen ölçülerin
Your own breakpoints and layout measures

> Bir ürünün kendi sınırları ve kendi düzen ölçüleri, bir temada. İçteki temaya `rememberPantrixWindow(breakpoints = …)` ile `Medium`'u 360 dp'de başlayan bir pencere ve `PantrixLayouts(…)` ile kendi kenar boşlukları verildi: 360 dp'lik bir telefon orada `Medium`'dur ve sayfanın kenarı 28 dp'dir. Son satır kütüphanenin kendi ölçülerini (`rememberPantrixLayouts()`) ve temanın ölçülerini doğrudan (`LocalPantrixLayouts`) okur.
A product's own breakpoints and own layout measures, in a theme. The inner theme was given a window whose `Medium` starts at 360 dp, with `rememberPantrixWindow(breakpoints = …)`, and margins of its own with `PantrixLayouts(…)`: a 360 dp phone is `Medium` there, and the page's margin is 28 dp. The last line reads the library's own measures (`rememberPantrixLayouts()`) and the theme's measures directly (`LocalPantrixLayouts`).

> Bu örneğin kartında pencere seçicisi yoktur: içteki tema pencereyi kendisi, cihazdan okur.
This example's card has no window picker: the inner theme reads the window itself, from the device.

> Temanın verdiği pencere: içeriğin çizildiği pencerenin genişlik ve yükseklik sınıfı, boyutu ve cihazının katlanma duruşu. Kurulumu yoktur: `PantrixTheme` onu sağlar, temanın içindeki her composable `PantrixTheme.window` ile okur.
The window the theme gives: the width class and the height class of the window the content is drawn in, its size and how its device is folded. Nothing is set up for it: `PantrixTheme` provides it, and every composable inside the theme reads it with `PantrixTheme.window`.

> Cihaz ya da ekran değil, penceredir: bölünmüş ekranın yarısındaki ya da serbest biçimli bir penceredeki uygulama o kadar geniştir. Bir düzen boyuta değil sınıfa sorar. Bu sayfadaki örnekler pencerenin o anki cevabını yazar: telefonu çevirince, bölünmüş ekranda pencereyi daraltıp genişletince değerler değişir. Çoğu örneğin kartındaki pencere seçicisi aynı cevapları pencereye dokunmadan gösterir: "Dar", "Orta", "Kısa" ve "Geniş" o örneğe sabit bir pencere verir, "Gerçek" uygulamanınkini. Dördü dört ayrı genişlik sınıfındadır: `Compact`, `Medium`, `Expanded` ve `Large`. Katlanmaya bakan örneklerin seçicisinde "Kitap" ile "Masa" da durur: yarı açık tutulan, katlanan bir telefonun iç ekranı; kat yeri birinde dikey, ötekinde yataydır.
It is the window, not the device and not the screen: an app in half of a split screen or in a free-form window is as wide as that. A layout asks the class rather than the size. The examples on this page show the window's answer as it is now: the values change when you turn the phone, or narrow and widen the window in split screen. The window selector in the card of most examples shows the same answers without touching the window: "Narrow", "Medium", "Short" and "Wide" give that example a fixed window, and "Real" the app's. The four are in four different width classes: `Compact`, `Medium`, `Expanded` and `Large`. On the selector of the examples that look at the fold, "Book" and "Table" stand too: the inner screen of a phone that folds, held half open; the fold is upright in one and lying across in the other.

> **Beş genişlik sınıfı.** `widthClass`: `Compact` 600 dp'den dar, `Medium` 600, `Expanded` 840, `Large` 1200, `ExtraLarge` 1600 dp'den itibaren. Sınıflar sıralıdır: "şu genişlikten itibaren" bir karşılaştırmadır, `widthClass >= WindowWidthClass.Expanded`.
**Five width classes.** `widthClass`: `Compact` is narrower than 600 dp, `Medium` is from 600 dp, `Expanded` from 840, `Large` from 1200 and `ExtraLarge` from 1600. The classes are in order: "from this width on" is a comparison, `widthClass >= WindowWidthClass.Expanded`.

> **Üç yükseklik sınıfı.** `heightClass`: `Compact` 480 dp'den kısa, `Medium` 480, `Expanded` 900 dp'den itibaren. Düzen önce genişliğe bakar; yükseklik, üst üste dizecek yer kalmadığını söyler.
**Three height classes.** `heightClass`: `Compact` is shorter than 480 dp, `Medium` is from 480 dp and `Expanded` from 900. A layout follows the width first; the height says when there is no room left to stack things.

> **Evet ya da hayır.** `isNarrow` genişlik sınıfının, `isShort` yükseklik sınıfının `Compact` olduğunu söyler: dikey tutulan telefon dardır, yatay tutulan kısadır.
**Yes or no.** `isNarrow` says the width class is `Compact`, and `isShort` that the height class is: a phone held upright is narrow, one on its side is short.

> **Sınıfa göre değer.** `byWidth`, `byHeight` ve `byPosture` pencerenin sınıfına ya da duruşuna göre bir değer seçer: sütun sayısı, boşluk, yazı stili. Verilmeyen sınıf bir küçüğünün değerini alır.
**A value by class.** `byWidth`, `byHeight` and `byPosture` pick a value by the window's class or its posture: a number of columns, a spacing, a type style. A class left out takes the value of the class below it.

> **Kısa yazım.** `responsive(...)` temanın penceresinin `byWidth`'idir: pencerenin kendisi gerekmeyen composable'da tek sözcük.
**The short form.** `responsive(...)` is `byWidth` of the theme's window: one word, for a composable that does not need the window itself.

> **Sayfanın ölçüleri.** `PantrixTheme.layout` sayfanın kenar boşluğunu (`margin`), sütun arasını (`gutter`), ızgarasının sütun sayısını (`columns`) ve içeriğin en fazla genişliğini (`maxContentWidth`) pencerenin sınıfına göre verir; temanın yoğunluğu boşlukları ölçekler, sütun sayısını ve en fazla genişliği değil.
**The page's measures.** `PantrixTheme.layout` gives the page's margin (`margin`), the gutter between columns (`gutter`), how many columns its grid has (`columns`) and how wide its content grows at the most (`maxContentWidth`) by the window's class; the theme's density scales the air, and neither the columns nor the widest.

> **Sütunlara yayılmak.** `layout.spanWidth(available, span)` birkaç sütunluk bir parçanın genişliğidir; `Modifier.maxContentWidth()` içeriği temanın en fazla genişliğinde tutar, başta ya da ortada.
**Spanning columns.** `layout.spanWidth(available, span)` is the width of a part a few columns wide; `Modifier.maxContentWidth()` keeps content to the theme's widest, at the start or in the middle.

> **Kendi eşiğin.** `rememberWindowIsAtLeast(width)` sınıfların başlamadığı bir genişliği sorar ve yalnızca pencere o genişliği geçerken yeniden kurar.
**A threshold of your own.** `rememberWindowIsAtLeast(width)` asks about a width none of the classes begins at, and recomposes only when the window crosses that width.

> **Yeniden kurulma.** Sınıfı okuyan yalnızca sınıf değişince yeniden kurulur; `size` okuyan her değişimde.
**Recomposition.** Whoever reads the class is recomposed only when the class changes; whoever reads `size`, at every change.

> **Katlanma duruşu.** `posture` cihazın nasıl katlandığını söyler: kitap gibi (`isBook`), masadaki bir dizüstü gibi (`isTabletop`) ya da düz. Jetpack WindowManager'dan okunur; katlanmayan bir cihazda duruş düzdür.
**Fold posture.** `posture` says how the device is folded: like a book (`isBook`), like a laptop on a table (`isTabletop`), or flat. It is read from Jetpack WindowManager; on a device that does not fold the posture is flat.

> **Kendi sınırların.** Sınıfların başladığı yer `PantrixBreakpoints`'tir; varsayılanı Android'in pencere boyutu sınıflarıdır. Ürün kendi sınırlarını `rememberPantrixWindow(breakpoints = ...)` ile temaya verir.
**Breakpoints of your own.** Where the classes begin is `PantrixBreakpoints`; the default is Android's window size classes. A product gives the theme its own breakpoints with `rememberPantrixWindow(breakpoints = ...)`.

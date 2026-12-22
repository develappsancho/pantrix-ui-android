# components/navigation/common/NavigationColors.kt

> What marks the destination the app is at, in a navigation bar or a navigation rail.
Bir navigation bar'da ya da bir rayda uygulamanın bulunduğu hedefi neyin işaretlediği.

> A pill behind the destination's icon, in the primary role's container: Android's own bar and rail.
Hedefin ikonunun arkasında, `primary` rolünün container renginde bir hap: Android'in kendi bar'ı ve rayı böyledir.

> No shape: the destination's icon and its label are in the brand's colour alone. A style that asks for it gets it; Android's own bar and rail mark the destination with a pill.
Şekil yok: hedefin ikonu ve etiketi yalnızca markanın rengindedir. Bunu isteyen stil alır; Android'in kendi bar'ı ve rayı hedefi bir haple işaretler.

> No shape behind the icon, as with `None`, and a short line under the current destination's label in the same colour, as a design that marks its tabs with a bar under them does: a bar's alone, which a rail draws as `None`.
`None`'daki gibi ikonun arkasında biçim yok ve geçerli hedefin etiketinin altında aynı renkte kısa bir çizgi, sekmelerini altlarındaki bir çubukla işaretleyen bir tasarımın yaptığı gibi: yalnızca bir çubuğun; bir ray bunu `None` olarak çizer.

> What a navigation bar or a navigation rail is painted with, where it does not take the theme's colours: a colour that is set is used, and one that is left out stays the theme's. The two take the same colours, so a screen that shows one or the other by the window's width paints both with one set.
Temanın renklerini almadığı yerde bir navigation bar'ın ya da bir rayın renkleri: verilen renk kullanılır, verilmeyen temanınki kalır. İkisi aynı renkleri alır. Böylece pencerenin genişliğine göre birini ya da ötekini gösteren bir ekran ikisini de tek bir renk kümesiyle boyar.

> A `container` given here that is one of the theme's role colours brings the colour the theme pairs with it for the destinations, unless `content` is given too, and a `selectedContainer` brings its pair for the icon on it, unless `selectedContent` is given. A fill no role has does not: what reads on it is the caller's to give.
Burada verilen `container` temanın rol renklerinden biriyse hedefler için temanın onunla eşlediği renk de gelir, `content` ayrıca verilmedikçe. `selectedContainer` da üstündeki ikon için eşlenik rengini getirir, `selectedContent` verilmedikçe. Hiçbir rolde olmayan bir dolgu bunu getirmez: üstünde okunan rengi çağıran verir.

> The current destination is marked with a pill, or by colour alone where the style says so, and each has its own colours here: `selectedContainer` and `selectedContent` are the pill and what is on it, and `selectedTint` the colour where there is no pill. Giving the one changes nothing where the other is drawn.
Bulunulan hedef bir hapla, stil öyle diyorsa yalnızca renkle işaretlenir ve burada ikisinin de kendi renkleri vardır: `selectedContainer` ile `selectedContent` hap ve üstündekidir, `selectedTint` ise hap olmayan yerdeki renk. Biri verilince ötekinin çizildiği yerde bir şey değişmez.

> The fill, which runs behind the insets that are kept clear. The theme's `surface`.
Dolgu. Boş bırakılan payların arkasına da uzanır. Temanın `surface` rengi.

> What is written on the fill: the label of the destination the app is at, under its pill, and the icons and labels of the others. On the theme's own fill the first is the theme's `textPrimary` and the others its `textSecondary`. On a fill of the caller's, and where this is given, all of them are this colour, and where no pill marks the current destination, the others are a share of it.
Dolgunun üstüne yazılanlar: uygulamanın bulunduğu hedefin, hapının altındaki etiketi ve öteki hedeflerin ikonlarıyla etiketleri. Temanın kendi dolgusunda ilki temanın `textPrimary`, ötekiler `textSecondary` rengindedir. Çağıranın dolgusunda ve bu renk verildiğinde hepsi bu renktedir. Bulunulan hedefi bir hap işaretlemiyorsa ötekiler bu rengin bir payındadır.

> The pill behind the current destination's icon, where the style draws one. The primary role's `container`.
Stil hap çiziyorsa, bulunulan hedefin ikonunun arkasındaki hap. `primary` rolünün `container`'ı.

> The current destination's icon on its pill: the colour that reads on `selectedContainer`. The primary role's `onContainer`.
Bulunulan hedefin, hapının üstündeki ikonu: `selectedContainer`'ın üstünde okunan renk. `primary` rolünün `onContainer`'ı.

> The current destination's icon and its label where the style draws no pill, and colour alone marks it: a colour that reads on `container`. The primary role's `color` on the theme's own fill where no `content` is given, and `content` where it is given or on a fill of the caller's, where nothing says that the brand's colour reads.
Stilin hap çizmediği, hedefi yalnızca rengin işaretlediği yerde bulunulan hedefin ikonu ve etiketi: `container`'ın üstünde okunan bir renk. `content` verilmemişse temanın kendi dolgusunda `primary` rolünün `color`'ı; `content` verilmişse ya da dolgu çağıranınsa `content`: orada marka renginin okunduğunu söyleyen bir şey yoktur.

> The hairline along a bar's top edge or a rail's end edge, where the style draws one. The theme's `divider` on the theme's own grounds. On a fill, where that line would not read, a share of `content`: the edge a subtle button has.
Stil çizgi çiziyorsa, bir bar'ın üst kenarı ya da bir rayın bitiş kenarı boyunca uzanan ince çizgi. Temanın kendi zeminlerinde temanın `divider` rengi. Bir dolgunun üstünde, o çizginin okunmayacağı yerde, `content`'in bir payı: Subtle bir düğmenin kenarı gibi.

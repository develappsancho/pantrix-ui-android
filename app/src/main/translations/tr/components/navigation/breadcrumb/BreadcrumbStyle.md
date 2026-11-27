# components/navigation/breadcrumb/BreadcrumbStyle.kt

> `PantrixBreadcrumb`'s geometry: the room between a page and the mark beside it, how large that mark is, and how large a page's own icon is. A trail of pages is a line of text, with 16dp marks and icons 4dp from the words. The room follows the density; the mark and the icon do not. The pages above the one on screen are underlined, as every link on Android is.
`PantrixBreadcrumb`'ın geometrisi: bir sayfayla yanındaki işaretin arası, o işaretin boyu ve sayfanın kendi ikonunun boyu. Sayfaların izi bir satır yazıdır, işaretleri ve ikonları 16dp'dir ve adlardan 4dp uzakta durur. Aradaki boşluk yoğunlukla ölçeklenir, işaret ve ikon ölçeklenmez. Ekrandaki sayfanın üstündeki sayfaların altı, Android'deki her bağlantı gibi, çizilidir.

> Between a page's name and the mark that parts it from the next, and between a page's icon and its name.
Bir sayfanın adıyla onu sonrakinden ayıran işaretin arası ve bir sayfanın ikonuyla adının arası.

> The mark between two pages, and the button that stands for the pages a trail has folded.
İki sayfa arasındaki işaret ve izin katladığı sayfaların yerinde duran düğme.

> A page's own icon, before its name or in its place.
Sayfanın kendi ikonu: adından önce ya da adının yerinde.

> The least height of the trail's row: Android's touch target where it is not set, so that nothing else lies under a touch beside a page. A lower one fits a trail to a line of text over a page's title; a touch beside a page still reaches it, as the theme gives a small target its room for a touch without room in the layout.
İzin satırının en az yüksekliği: verilmezse Android'in dokunma hedefi; böylece bir sayfanın yanındaki dokunuşun altında başka bir şey kalmaz. Daha alçak bir değer izi bir sayfa başlığının üstündeki bir satır yazıya uydurur; tema küçük bir hedefe düzende yer kaplamayan bir dokunma payı verdiği için bir sayfanın yanına dokunmak yine ona ulaşır.

> What a `PantrixBreadcrumb` is painted with, for a trail that does not take the theme's colours: a colour that is set is used, and one that is left out stays the theme's.
Temanın renklerini almayan bir iz için `PantrixBreadcrumb`'ın renkleri: verilen renk kullanılır, verilmeyen temanınki kalır.

> A trail has no fill of its own and stands on what is behind it. On a fill, which says what is written on it, all of the trail is written in that: the theme's link, its texts and its marks are colours for the theme's own grounds. A link is told from the page on screen by its underline there.
İzin kendi dolgusu yoktur, arkasında ne varsa onun üstünde durur. Bir dolgu, üstüne ne renkle yazıldığını söyler ve dolgunun üstündeki izin tamamı o renkle yazılır: temanın bağlantı, yazı ve işaret renkleri temanın kendi zeminleri içindir. Orada bağlantı, ekrandaki sayfadan altındaki çizgiyle ayrılır.

> The pages above the one on screen, which are links, and their icons. The primary role's `color`.
Ekrandaki sayfanın üstündeki, bağlantı olan sayfalar ve ikonları. `primary` rolünün `color`'ı.

> The page on screen, the trail's last, and its icon. The theme's `textPrimary`.
Ekrandaki sayfa, yani izin son sayfası, ve ikonu. Temanın `textPrimary` rengi.

> The marks between two pages, and the button that shows the pages a long trail has folded away. The theme's `textSecondary`.
İki sayfa arasındaki işaretler ve uzun bir izin katladığı sayfaları gösteren düğme. Temanın `textSecondary` rengi.

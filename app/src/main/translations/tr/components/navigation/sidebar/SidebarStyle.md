# components/navigation/sidebar/SidebarStyle.kt

> `PantrixSidebar`'s geometry: its width as a column and as a rail, its rows at both levels, and the line that says a section's destinations are inside it.
`PantrixSidebar`'ın geometrisi: sütun ve ray olarak genişliği, iki düzeydeki satırları ve bir bölümün hedeflerinin onun içinde olduğunu söyleyen çizgi.

> The column is 248dp wide: a sidebar that changed its width would move the app's whole layout with it. The rows and the room in them follow the density; the widths, the icons, the indent, the corners, the line and the mark do not. A sidebar's colours are not part of its style: they are the theme's, and `SidebarColors` where a sidebar has its own.
Sütun 248dp genişliğindedir: genişliğini değiştiren bir sidebar uygulamanın bütün düzenini kendisiyle birlikte oynatırdı. Satırlar ve içlerindeki boşluk yoğunlukla ölçeklenir; genişlikler, ikonlar, girinti, köşeler, çizgi ve çubuk ölçeklenmez. Bir sidebar'ın renkleri stilinin parçası değildir: renkleri tema verir, kendi renkleri olan bir sidebar'da ise `SidebarColors`.

> How wide the sidebar is as a column, and how wide the column a rail's section opens beside it: 248dp.
Sidebar'ın sütun olarak genişliği ve bir rayın bölümünün yanında açtığı sütunun genişliği: 248dp.

> How wide the sidebar is as a rail of icons: 76dp.
Sidebar'ın ikon rayı olarak genişliği: 76dp.

> The least height of a top-level row, a destination's or a section's: 44dp. A row is never lower than Android's touch target.
Üst düzey bir satırın, bir hedefin ya da bir bölümün, en az yüksekliği: 44dp. Bir satır hiçbir zaman Android'in dokunma hedefinden alçak olmaz.

> The least height of a destination inside a section: 40dp. It is never lower than Android's touch target either.
Bir bölümün içindeki hedefin en az yüksekliği: 40dp. O da hiçbir zaman Android'in dokunma hedefinden alçak olmaz.

> The corners of a row's fill: medium.
Bir satırın dolgusunun köşeleri: orta.

> The room between the sidebar's edge and a row's fill, and again between the fill's edge and what the row holds: 12dp.
Sidebar'ın kenarıyla bir satırın dolgusu arasındaki, bir de dolgunun kenarıyla satırın içindekiler arasındaki boşluk: 12dp.

> A row's icon, and a section's chevron: the icon size scale's `lg`.
Bir satırın ikonu ve bir bölümün oku: ikon boyutu ölçeğinin `lg`'si.

> A row's icon on the rail, where the icon is the row: the icon size scale's `xl`.
İkonun satırın kendisi olduğu rayda bir satırın ikonu: ikon boyutu ölçeğinin `xl`'i.

> The room between a row's icon and its label: 12dp.
Bir satırın ikonuyla etiketinin arası: 12dp.

> How far a destination inside a section starts in from where its section does: 32dp.
Bir bölümün içindeki hedefin, bölümünün başladığı yere göre ne kadar içeriden başladığı: 32dp.

> How thick the line down an open section's destinations is: 1dp.
Açık bir bölümün hedefleri boyunca inen çizginin kalınlığı: 1dp.

> How thick the bar on the rail's edge is, beside the row the app is at: 4dp.
Rayın kenarında, uygulamanın bulunduğu satırın yanındaki çubuğun kalınlığı: 4dp.

> Whether the column marks the row the app is at with that bar on its edge too, besides the row's fill, as a design that draws the bar at both widths does: unspecified in the preset, which is no.
Sütunun, uygulamanın bulunduğu satırı satırın dolgusunun yanında kendi kenarındaki o çubukla da işaretleyip işaretlemediği; çubuğu iki genişlikte de çizen bir tasarımın yaptığı gibi: hazır stilde belirsiz, bu da hayır demektir.

> What a `PantrixSidebar` is painted with, for a sidebar that does not take the theme's colours: a colour that is set is used, and one that is left out stays the theme's.
Temanın renklerini almayan bir sidebar için `PantrixSidebar`'ın renkleri: verilen renk kullanılır, verilmeyen temanınki kalır.

> A `container` given here that is one of the theme's role colours brings the colour the theme pairs with it for the rows, unless `content` is given too, and a `selectedContainer` brings its pair for the current destination, unless `selectedContent` is given. A fill no role has does not: what reads on it is the caller's to give.
Burada verilen `container` temanın rol renklerinden biriyse satırlar için temanın onunla eşlediği renk de gelir, `content` ayrıca verilmedikçe. `selectedContainer` da bulunulan hedef için eşlenik rengini getirir, `selectedContent` verilmedikçe. Hiçbir rolde olmayan bir dolgu bunu getirmez: üstünde okunan rengi çağıran verir.

> The sidebar's fill. The theme's `surface`.
Sidebar'ın dolgusu. Temanın `surface` rengi.

> A section's icon and name, and what the header and the footer hold where they give no colour of their own. The theme's `textPrimary`. A destination that is not the current one, and a section's chevron, are the theme's `textSecondary` on the theme's own fill, and this colour on a fill of the caller's.
Bir bölümün ikonu ve adı, bir de başlıkla alt bilginin içindekilerden kendi rengini vermeyenler. Temanın `textPrimary` rengi. Bulunulan hedefin dışındaki hedefler ve bir bölümün oku, temanın kendi dolgusunda temanın `textSecondary` rengindedir, çağıranın dolgusunda ise bu renkte.

> The fill behind the current destination. The primary role's `container`.
Bulunulan hedefin arkasındaki dolgu. `primary` rolünün `container`'ı.

> The current destination's icon and label: the colour that reads on `selectedContainer`. The primary role's `onContainer`.
Bulunulan hedefin ikonu ve etiketi: `selectedContainer`'ın üstünde okunan renk. `primary` rolünün `onContainer`'ı.

> The lines between the header, the groups, the pinned destinations and the footer, the line down an open section's destinations, and the edge of what a rail's section opens. The theme's `divider` on the theme's own grounds. On a fill, where that line would not read, a share of `content`: the edge a subtle button has.
Başlığın, grupların, sabit hedeflerin ve alt bilginin arasındaki çizgiler, açık bir bölümün hedefleri boyunca inen çizgi ve bir rayın bölümünün açtığı kartın ya da sütunun kenarı. Temanın kendi zeminlerinde temanın `divider` rengi. Bir dolgunun üstünde, o çizginin okunmayacağı yerde, `content`'in bir payı: Subtle bir düğmenin kenarı gibi.

> The bar on the rail's edge beside the row the app is at. The primary role's `color` on the theme's own fill, and `content` on a fill of the caller's.
Rayın kenarında, uygulamanın bulunduğu satırın yanındaki çubuk. Temanın kendi dolgusunda `primary` rolünün `color`'ı, çağıranın dolgusunda `content`.

> Whether a line parts the header from the rows under it, on the column and on the rail: unspecified in the preset, which is yes. A design whose header stands over the rows with nothing between them says no; the lines over the pinned destinations and the footer are not told by it.
Sütunda ve rayda başlığı altındaki satırlardan bir çizginin ayırıp ayırmadığı: hazır stilde verilmemiştir, yani ayırır. Başlığı satırların üstünde aralarında hiçbir şey olmadan duran bir tasarım hayır der; sabitlenen hedeflerin ve alt bölümün üstündeki çizgileri bu alan söylemez.

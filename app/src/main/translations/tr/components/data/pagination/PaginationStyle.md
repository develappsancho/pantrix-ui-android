# components/data/pagination/PaginationStyle.kt

> `PantrixPagination`'s layout and geometry.
`PantrixPagination`'ın dizilişi ve geometrisi.

> Each item, a page's number, previous and next, is `itemSize` square at the least, in `itemShape`, and `itemGap` from the one beside it; around it Android's touch target is kept free. The gap follows the density; the items do not.
Her öğe, yani bir sayfanın numarası, önceki ve sonraki, en az `itemSize` boyunda bir karedir, `itemShape` şeklindedir ve yanındakinden `itemGap` uzakta durur; çevresinde Android'in dokunma hedefi kadar yer boş tutulur. Aradaki boşluk yoğunlukla ölçeklenir, öğeler ölçeklenmez.

> How the pages are laid out: by their numbers, in a row that has the room.
Sayfaların nasıl dizildiği: yeri olan bir satırda numaralarıyla.

> A page's number, previous and next: 40dp. A number too long for it makes its item wider. The icons in previous and next are half of it and 4dp.
Bir sayfanın numarası, önceki ve sonraki: 40dp. Ona sığmayan uzun bir numara öğesini genişletir. Önceki ve sonrakinin ikonları bunun yarısından 4dp büyüktür.

> The corners of an item, of its fill where it is the page on screen and of its ring: round.
Bir öğenin, ekrandaki sayfa olduğunda dolgusunun ve odak halkasının köşeleri: yuvarlak.

> Between two neighbours of the row.
Satırdaki iki komşunun arası.

> How a `PantrixPagination` lays out its pages.
Bir `PantrixPagination`'ın sayfalarını nasıl dizdiği.

> Previous, the pages by their numbers with the far ones folded into gaps, and next: where people jump between pages. A row too narrow for it is laid out as `Compact`.
Önceki, uzaktakileri boşluklara katlanmış olarak numaralarıyla sayfalar ve sonraki: sayfalar arasında atlanan yerler için. Buna dar gelen bir satır `Compact` olarak dizilir.

> Previous, "Page 3 of 10", and next: where people step from one page to the one after it.
Önceki, "Sayfa 3 / 10" ve sonraki: bir sayfadan ardındakine ilerlenen yerler için.

> What a `PantrixPagination` is painted with, for a row that does not take the theme's colours: a colour that is set is used, and one that is left out stays the theme's.
Temanın renklerini almayan bir satır için `PantrixPagination`'ın renkleri: verilen renk kullanılır, verilmeyen temanınki kalır.

> A row has no fill of its own and stands on what is behind it. On a fill, which says what is written on it, all of the row is written in that: the theme's texts and its brand's fill are colours for the theme's own grounds. The page on screen is told there by a fill that is a share of the same colour.
Satırın kendi dolgusu yoktur, arkasında ne varsa onun üstünde durur. Bir dolgu, üstüne ne renkle yazıldığını söyler ve dolgunun üstündeki satırın tamamı o renkle yazılır: temanın yazı renkleri ve markasının dolgusu temanın kendi zeminleri içindir. Orada ekrandaki sayfa, aynı rengin bir payı olan bir dolguyla ayrılır.

> The numbers of the pages that are not on screen, and the words of a row that has no room for numbers. The theme's `textPrimary`.
Ekranda olmayan sayfaların numaraları ve numaralara yeri olmayan bir satırın sözleri. Temanın `textPrimary` rengi.

> Previous and next, and the marks that stand for the pages folded away. The theme's `textSecondary`.
Önceki ve sonraki, bir de katlanan sayfaların yerinde duran işaretler. Temanın `textSecondary` rengi.

> The fill of the page on screen. The primary role's `container`.
Ekrandaki sayfanın dolgusu. `primary` rolünün `container`'ı.

> The number of the page on screen: what the theme pairs with `selectedContainer`, which is the primary role's `onContainer` on the fill the row has by itself. The theme has no pair for a fill that is none of its roles' and writes on it as on the row's own: give such a fill its number too.
Ekrandaki sayfanın numarası: temanın `selectedContainer` ile eşlediği renk. Satırın kendiliğinden aldığı dolgunun üstünde bu, `primary` rolünün `onContainer`'ıdır. Temanın hiçbir rolünde olmayan bir dolgunun eşi yoktur ve tema onun üstüne satırın kendi dolgusundaki gibi yazar: böyle bir dolguya numarasının rengini de verin.

# components/data/treeview/TreeViewStyle.kt

> `PantrixTreeView`'s geometry, and a `PantrixLazyTreeView`'s: how tall a row is, how far each level steps in, how large the twisty is, and the type the labels are set in.
`PantrixTreeView`'ün ve bir `PantrixLazyTreeView`'ün geometrisi: bir satırın ne kadar yüksek olduğu, her seviyenin ne kadar içeri girdiği, okun ne kadar büyük olduğu ve etiketlerin hangi yazıyla yazıldığı.

> A row is a row of Android's own list, which is what a tree is made of: 48dp, the least a finger is given. A row is never lower than Android's touch target.
Bir satır, ağacın yapıldığı şey olan Android'in kendi listesinin satırıdır: 48dp, bir parmağa verilenin en azı. Satır hiçbir zaman Android'in dokunma hedefinden alçak olmaz.

> The row's height, the gap and the padding follow the density, as the room around the words. The indent, the icon's size, the guides' width, the shape and the labels' type do not.
Satırın yüksekliği, ara ve iç boşluk yoğunluğu izler, sözcüklerin çevresindeki yer olarak. Girinti, ikonun boyu, kılavuzların kalınlığı, şekil ve etiketlerin yazısı izlemez.

> The corners of a chosen row's fill: a step of the brand's shape scale, or a fixed shape.
Seçili bir satırın dolgusunun köşeleri: markanın şekil ölçeğinden bir adım ya da sabit bir şekil.

> The least height of a row. It is raised to Android's touch target where it is lower: a row asked to be 36dp tall is 48dp. A larger type makes it taller.
Bir satırın en az yüksekliği. Android'in dokunma hedefinden düşükse ona çıkarılır: 36dp istenen bir satır 48dp'dir. Daha büyük bir yazı onu uzatır.

> How far a level steps in from the one it stands under.
Bir seviyenin altında durduğu seviyeden ne kadar içeri girdiği.

> The width and height of the twisty, of a node's own icon and of the spinner of a branch that loads.
Okun, bir düğümün kendi ikonunun ve yüklenen bir dalın dönen göstergesinin genişliği ve yüksekliği.

> Between the twisty, the checkbox, the icon, the label and what stands at the row's end.
Ok, onay kutusu, ikon, ad ve satırın sonundaki yazı arasında.

> The room between a row's sides and what it holds.
Bir satırın kenarlarıyla tuttuğu şeyler arasındaki yer.

> The width of the lines that run down from an open branch where the tree draws them.
Ağaç onları çiziyorsa açık bir daldan aşağı inen çizgilerin kalınlığı.

> The type the rows' labels are set in: the body, and the code's for the keys of a document, which stand under one another letter by letter.
Satırların etiketlerinin yazıldığı yazı: gövde yazısı; bir belgenin anahtarları için harf harf alt alta duran kod yazısı.

> What a `PantrixTreeView` or a `PantrixLazyTreeView` is painted with, for a tree that does not take the theme's colours: a colour that is set is used, and one that is left out stays the theme's.
Temanın renklerini almayan bir ağaç için bir `PantrixTreeView`'ün ya da bir `PantrixLazyTreeView`'ün neyle boyandığı: verilen renk kullanılır, verilmeyen temanınki kalır.

> A `container` given here that is one of the theme's role colours brings the colour the theme pairs with it for the rows, unless `content` is given too, and a `selectedContainer` brings its pair for the chosen row, unless `selectedContent` is given. A fill no role has does not: what reads on it is the caller's to give.
Burada verilen ve temanın rol renklerinden biri olan bir `container`, `content` de verilmedikçe satırlar için temanın onunla eşlediği rengi getirir; bir `selectedContainer` da `selectedContent` verilmedikçe seçili satır için kendi eşini getirir. Hiçbir rolün olmayan bir dolgu getirmez: onun üstünde neyin okunacağını çağıran verir.

> The fill behind the rows. None: the tree stands on what is behind it.
Satırların arkasındaki dolgu. Yok: ağaç arkasındakinin üstünde durur.

> A row's label and its icon. The theme's `textPrimary`, or on a fill that is not the tree's, the colour that fill gives what stands on it. The twisty and what stands at a row's end are the theme's `textSecondary` on the theme's own grounds, and this colour elsewhere and where it is given.
Bir satırın adı ve ikonu. Temanın `textPrimary`'si, ya da ağacın olmayan bir dolgunun üstünde o dolgunun üstündekilere verdiği renk. Ok ve satırın sonundaki yazı temanın kendi zeminlerinde temanın `textSecondary`'si, başka yerde ve bu renk verildiğinde bu renktir.

> The fill behind the chosen row. The primary role's `container`.
Seçili satırın arkasındaki dolgu. Birincil rolün `container`'ı.

> The chosen row's label, icon and twisty: the colour that reads on `selectedContainer`. The primary role's `onContainer`.
Seçili satırın adı, ikonu ve oku: `selectedContainer`'ın üstünde okunan renk. Birincil rolün `onContainer`'ı.

> The lines that run down from an open branch. The theme's `divider` on the theme's own grounds. On a fill, where that line would not read, a share of `content`.
Açık bir daldan aşağı inen çizgiler. Temanın kendi zeminlerinde temanın `divider`'ı. Bir dolgunun üstünde, o çizginin okunmayacağı yerde, `content`'in bir payı.

> What is laid behind the letters a filter found. The theme's warning role softened, written in what the theme pairs with it; on a fill a share of what is written there, under letters that keep their colour. A row that cannot be chosen lays a share of it under letters that keep the row's faint colour.
Süzmenin bulduğu harflerin arkasına konan. Temanın uyarı rolü yumuşatılmış, temanın onunla eşlediğiyle yazılır; bir dolgunun üstünde orada yazılanın bir payı, rengini koruyan harflerin altında. Seçilemeyen bir satır bunun bir payını, satırın soluk rengini koruyan harflerin altına koyar.

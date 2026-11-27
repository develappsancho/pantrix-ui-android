# components/data/jsonview/JsonViewStyle.kt

> `PantrixJsonView`'s geometry: the room around its lines, how far a level is set in, and the edge.
`PantrixJsonView`'in geometrisi: satırlarının çevresindeki boşluk, bir düzeyin ne kadar içeride durduğu ve kenar.

> The lines are a document's and not a list's rows: they stand close, as lines of code do. A line has 4dp over and under its words, for a finger, which makes it 28dp tall in the theme's code type. A level is set in by a letter and a half of that type, since a phone's line is short.
Satırlar bir listenin değil bir belgenin satırlarıdır: kod satırları gibi sık durur. Bir satırın yazısının üstünde ve altında, parmak için, 4dp vardır ve satır temanın kod yazısıyla 28dp olur. Bir düzey o yazının bir buçuk harfi kadar içeride durur, çünkü bir telefonun satırı kısadır.

> The corners are the card's: medium.
Köşeler kartınkilerdir: orta.

> The paddings, the indent and the gap follow the density, since they are the room around the words. The chevron's size, the widths of the edge and of the guides, and the shape do not.
İç boşluklar, girinti ve aralık yoğunlukla ölçeklenir, çünkü yazının çevresindeki boşluktur. Okun boyutu, kenarın ve kılavuz çizgilerinin kalınlığı ve şekil ölçeklenmez.

> The corners of the view: a step of the brand's shape scale, or a fixed shape.
Görünümün köşeleri: markanın şekil ölçeğinden bir basamak ya da sabit bir şekil.

> The room between the view's sides and its lines. A pointer's mark and a press are drawn across it, to the sides.
Görünümün yan kenarları ile satırları arasındaki boşluk. İmlecin altındaki iz ve basış bu boşluğun da üstüne, yan kenarlara kadar çizilir.

> The room over the first line and under the last.
İlk satırın üstündeki ve son satırın altındaki boşluk.

> The room over and under the words of each line.
Her satırın yazısının üstündeki ve altındaki boşluk.

> How far each level is set in from the one that holds it. Where lines go on under themselves, a line is set in by no more than half the room it has, however deep it is.
Her düzeyin, kendisini tutandan ne kadar içeride durduğu. Satırların kendi altında sürdüğü yerde bir satır, ne kadar derinde olursa olsun, kendisine kalan yerin yarısından fazla içeri girmez.

> The width and height of the chevron before a line that folds.
Katlanan bir satırın başındaki okun genişliği ve yüksekliği.

> Between that chevron and the line's words. Every line leaves the chevron's room, so that the names of one level start under one another.
O ok ile satırın yazısı arasındaki aralık. Her satır okun yerini boş bırakır: böylece bir düzeyin adları alt alta başlar.

> The width of the edge around the view. Zero draws none.
Görünümün çevresindeki kenarın kalınlığı. Sıfır verilirse kenar çizilmez.

> The width of the lines that run down from an open object or array, under its chevron, past everything it holds: what tells one level from the next where the indent is narrow. Zero draws none.
Açık bir nesneden ya da diziden, okunun altından, içindekilerin sonuna kadar inen çizgilerin kalınlığı: girintinin dar olduğu yerde bir düzeyi ötekinden ayıran bunlardır. Sıfır verilirse çizgi çizilmez.

> What a `PantrixJsonView` is painted with, for a view that does not take the theme's colours: a colour that is set is used, and one that is left out stays the theme's.
Temanın renklerini almayan bir görünüm için `PantrixJsonView`'in renkleri: verilen renk kullanılır, verilmeyen temanınki kalır.

> On the theme's own grounds each kind of value has a colour of its own, from the theme's roles, so that a number is told from a string that holds digits before its quotes are read. On another fill those colours are not known to read. A `container` that is one of the theme's role colours, and a transparent one on a fill that gives what stands on it a colour, write the whole document in the one colour that reads there; a fill the theme does not have writes it in the theme's text colour. Each colour given here is used wherever the view stands.
Temanın kendi zeminlerinde her tür değerin, temanın rollerinden, kendi rengi vardır: böylece bir sayı, rakamlardan oluşan bir metin değerinden tırnaklarına bakılmadan ayırt edilir. Başka bir dolgunun üstünde o renklerin okunup okunmayacağı bilinmez. Temanın rol renklerinden biri olan bir `container` da, üstünde duranlara renk veren bir dolgunun üstündeki saydam bir dolgu da belgenin tamamını orada okunan tek renkle yazar; temada olmayan bir dolgu ise onu temanın yazı rengiyle yazar. Burada verilen her renk, görünüm nerede durursa dursun kullanılır.

> The fill behind the lines: the theme's `surface`. `Color.Transparent` leaves what is behind the view to show.
Satırların arkasındaki dolgu: temanın `surface`'ı. `Color.Transparent` verilirse görünümün arkasındaki görünür.

> A member's name. A pointer's mark and a press on a line that folds are drawn in it too. The theme's `textPrimary`.
Bir üyenin adı. Katlanan bir satırda imlecin altındaki iz ve basış da bu renkle çizilir. Temanın `textPrimary`'si.

> A string. The theme's success role.
Bir metin değeri. Temanın `success` rolü.

> A number. The theme's warning role.
Bir sayı. Temanın `warning` rolü.

> `true`, `false` and `null`. The theme's primary role.
`true`, `false` ve `null`. Temanın `primary` rolü.

> The brackets, the colons and the commas, the ellipsis of what is folded and how many things it holds, the chevron before a line that folds, and a text that is not JSON. The theme's `textSecondary`.
Parantezler, iki noktalar ve virgüller, katlanmış olanın üç noktası ile içinde kaç şey olduğu, katlanan bir satırın başındaki ok ve JSON olmayan bir metin. Temanın `textSecondary`'si.

> The edge around the view. The theme's `divider` on the theme's own grounds, and on a fill, where that line would not read, a share of what is written there.
Görünümün çevresindeki kenar. Temanın kendi zeminlerinde temanın `divider`'ıdır; o çizginin okunmayacağı bir dolgunun üstünde ise orada yazılan rengin bir payıdır.

> The lines that run down from an open object or array. The theme's `divider` on the theme's own grounds, and on a fill a share of what is written there. That is what `border` is too where it is given nothing, but the two are apart: a colour given to `border` does not change the guides.
Açık bir nesneden ya da diziden inen çizgiler. Temanın kendi zeminlerinde temanın `divider`'ıdır; bir dolgunun üstünde ise orada yazılan rengin bir payıdır. `border` da, kendisine bir şey verilmediğinde budur; ama ikisi ayrıdır: `border`'a verilen renk kılavuz çizgilerini değiştirmez.

> What is laid behind the letters a search found. The theme's warning role softened, written in what the theme pairs with it; on a fill a share of what is written there, under letters that keep their colour. A colour given here that is one of the theme's role colours brings its pair too.
Bir aramanın bulduğu harflerin arkasına konan dolgu. Temanın `warning` rolünün yumuşatılmış hâlidir ve üstündeki harfler temanın onunla eşlediği renkle yazılır; bir dolgunun üstünde ise orada yazılan rengin bir payıdır ve harfler kendi renklerini korur. Burada verilen renk temanın rol renklerinden biriyse eşini de getirir.

> The fill of the line that is selected, from side to side, as a tree's chosen row has it: the primary role's `container`.
Seçili satırın dolgusu, baştan sona, bir ağacın seçili satırındaki gibi: primary rolünün `container`'ı.

> Everything written on the selected line, its name and its value, its brackets, its chevron and its number, in the one colour that reads on `selectedContainer`: the primary role's `onContainer`. A `selectedContainer` given here that is one of the theme's role colours brings its pair, unless this is given.
Seçili satırda yazan her şey, adı ve değeri, parantezleri, oku ve numarası, `selectedContainer`'ın üstünde okunan tek renkte: primary rolünün `onContainer`'ı. Burada temanın rol renklerinden biri olarak verilen bir `selectedContainer` çiftini de getirir, bu verilmedikçe.

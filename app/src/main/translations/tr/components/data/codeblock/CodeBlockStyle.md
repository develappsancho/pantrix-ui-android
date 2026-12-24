# components/data/codeblock/CodeBlockStyle.kt

> `PantrixCodeBlock`'s geometry: the room around its lines, its header, the room before the code where the lines are numbered, and the edge.
`PantrixCodeBlock`'un geometrisi: satırlarının çevresindeki boşluk, başlığı, satırlar numaralıyken kodun önündeki yer ve kenar.

> The lines stand close, as lines of code do: nothing in them is pressed, and they need no room for a finger. A line of the theme's code type is 20dp tall, with 2dp over and under its words.
Satırlar, kod satırları gibi sık durur: içlerinde basılan bir şey yoktur ve parmak için yer gerekmez. Temanın kod yazısıyla bir satır 20dp'dir, yazısının üstünde ve altında 2dp bırakır.

> The corners are the card's: medium.
Köşeler kartınkilerdir: orta.

> The paddings, the header's height and the gap follow the density, since they are the room around the words. The icons' size, the widths of the edge and of a mark's bar, and the shape do not.
İç boşluklar, başlığın yüksekliği ve aralık yoğunlukla ölçeklenir, çünkü yazının çevresindeki boşluktur. İkonların boyutu, kenarın ve bir işaretin çubuğunun kalınlığı ve şekil ölçeklenmez.

> The corners of the block: a step of the brand's shape scale, or a fixed shape.
Bloğun köşeleri: markanın şekil ölçeğinden bir basamak ya da sabit bir şekil.

> The room between the block's sides and what it holds: the header's words, the lines, a message under a line. A mark's band is drawn across it, to the sides.
Bloğun yanları ile içindekiler arasındaki boşluk: başlığın yazısı, satırlar, bir satırın altındaki mesaj. Bir işaretin bandı bu boşluğun üstünden, yanlara kadar çizilir.

> The room over the first line and under the last, and under a message. A message has half of it over its words.
İlk satırın üstündeki ve son satırın altındaki, bir de bir mesajın altındaki boşluk. Bir mesajın yazısının üstünde bunun yarısı vardır.

> The room over and under the words of each line.
Her satırın yazısının üstündeki ve altındaki boşluk.

> The least the header is tall. It grows with what stands in it. A block that has nothing in its header but the button that copies has no header: the button's strip is as tall as the button.
Başlığın en az yüksekliği. İçinde durana göre büyür. Başlığında kopyalama düğmesinden başka bir şey olmayan bloğun başlığı yoktur: düğmenin şeridi düğme kadar yüksektir.

> Between the line numbers and the code, where the lines are numbered.
Satırlar numaralıyken, satır numaraları ile kod arasındaki aralık.

> The width and height of the header's icon, of the icon of the button that copies, and of the one before a message.
Başlıktaki ikonun, kopyalama düğmesinin ikonunun ve bir mesajın önündeki ikonun eni ve boyu.

> The width of the edge around the block, and of the line under its header where `headerLineWidth` is not set. Zero draws none.
Bloğun çevresindeki kenarın ve, `headerLineWidth` verilmediğinde, başlığının altındaki çizginin kalınlığı. Sıfır hiçbirini çizmez.

> The width of the bar down the left edge of a line with a mark. Zero draws none.
İşaretli bir satırın sol kenarından inen çubuğun kalınlığı. Sıfır verilirse çizilmez.

> The width of the line under the header: `borderWidth` where it is not set, so that a block without an edge can still have its header ruled off. Zero draws none.
Başlığın altındaki çizginin kalınlığı: verilmezse `borderWidth`; böylece kenarı olmayan bir bloğun başlığı da bir çizgiyle ayrılabilir. Sıfır hiçbirini çizmez.

> The room between the block's sides and what its header holds: `horizontalPadding` where it is not set. Tabs at the header's start stand nearer the side than the lines do.
Bloğun yanlarıyla başlığındakiler arasındaki boşluk: verilmezse `horizontalPadding`. Başlığın başındaki sekmeler kenara satırlardan daha yakın durur.

> What a `PantrixCodeBlock` is painted with, for a block that does not take the theme's colours: a colour that is set is used, and one that is left out stays the theme's.
Temanın renklerini almayan bir blok için `PantrixCodeBlock`'un renkleri: verilen renk kullanılır, verilmeyen temanınki kalır.

> On the theme's own grounds each kind of token has a colour of its own, from the theme's roles. On another fill those colours are not known to read. A `container` that is one of the theme's role colours, and a transparent one on a fill that gives what stands on it a colour, write all the code in the one colour that reads there; a fill the theme does not have writes it in the theme's text colour. Each colour given here is used wherever the block stands.
Temanın kendi zeminlerinde her tür parçanın, temanın rollerinden, kendi rengi vardır. Başka bir dolgunun üstünde o renklerin okunup okunmayacağı bilinmez. Temanın rol renklerinden biri olan bir `container` da, üstünde duranlara renk veren bir dolgunun üstündeki saydam bir dolgu da kodun tamamını orada okunan tek renkle yazar; temada olmayan bir dolgu ise onu temanın yazı rengiyle yazar. Burada verilen her renk, blok nerede durursa dursun kullanılır.

> A line with a mark is drawn on the soft fill of its tone's role, and all of it is written in the one colour the theme pairs with that fill, as a toned row of a table is: the colours of the kinds are for the theme's grounds, and are not known to read on a role's fill. A comment is still slanted there.
İşaretli bir satır, tonunun rolünün yumuşak dolgusu üstüne çizilir ve tamamı, bir tablonun tonlu satırı gibi, temanın o dolguyla eşlediği tek renkle yazılır: parça türlerinin renkleri temanın zeminleri içindir ve bir rolün dolgusu üstünde okunup okunmayacağı bilinmez. Yorum orada da eğik yazılır.

> The fill behind the header and the lines: the theme's `surface`. `Color.Transparent` leaves what is behind the block to show.
Başlığın ve satırların arkasındaki dolgu: temanın `surface`'ı. `Color.Transparent` verilirse bloğun arkasındaki görünür.

> What no token colours, and the header's title. The theme's `textPrimary`.
Hiçbir parçanın boyamadığı yazı ve başlıktaki ad. Temanın `textPrimary`'si.

> A comment, which is slanted too. The theme's `textSecondary`.
Yorum; ayrıca eğik yazılır. Temanın `textSecondary`'si.

> A word of the language. The theme's primary role.
Dilin bir sözcüğü. Temanın primary rolü.

> The name of a type. The theme's info role.
Bir türün adı. Temanın info rolü.

> A string. The theme's success role.
Bir metin. Temanın success rolü.

> A number. The theme's warning role.
Bir sayı. Temanın warning rolü.

> Brackets, commas and semicolons. The theme's `textSecondary`.
Parantezler, virgüller ve noktalı virgüller. Temanın `textSecondary`'si.

> A name that says something about what follows it. The theme's `textSecondary`, as a comment's, and upright where a comment is slanted.
Ardından geleni niteleyen bir ad. Yorumunki gibi temanın `textSecondary`'si; yorum eğik, bu dik yazılır.

> The line numbers, the header's language and its icon, the icon of the button that copies, and the scroll bars. The theme's `textSecondary`.
Satır numaraları, başlıktaki dil ve ikon, kopyalama düğmesinin ikonu ve kaydırma çubukları. Temanın `textSecondary`'si.

> The edge around the block and the line under its header. The theme's `divider` on the theme's own grounds, and on a fill, where that line would not read, a share of what is written there.
Bloğun çevresindeki kenar ve başlığının altındaki çizgi. Temanın kendi zeminlerinde temanın `divider`'ıdır; o çizginin okunmayacağı bir dolgunun üstünde ise orada yazılan rengin bir payıdır.

> The name of a member or a setting: a key of a JSON object, an attribute. The colour of a `type` where it is not set.
Bir üyenin ya da bir ayarın adı: bir JSON nesnesinin anahtarı, bir nitelik. Verilmediğinde `type`'ın rengi.

> The name of an element of a markup. The colour of a `keyword` where it is not set.
Bir işaretleme dilinde bir öğenin adı. Verilmediğinde `keyword`'ün rengi.

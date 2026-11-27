# components/container/accordion/AccordionStyle.kt

> `PantrixAccordion`'s geometry: the room in a section's header and around what the header opens, and the edge.
`PantrixAccordion`'ın geometrisi: bir bölümün başlığındaki ve başlığın açtığı içeriğin çevresindeki boşluklar, bir de kenar.

> A header is a row of a list: Material 3's one-line list item, 56dp tall with 16dp at its sides. The corners are the card's, medium, since a section of `AccordionVariant.Separated` is a card.
Başlık bir liste satırıdır: Material 3'ün tek satırlık liste öğesi, 56dp yüksekliğinde ve yanlarında 16dp. Köşeler kartınkilerdir, orta: `AccordionVariant.Separated`'ın bir bölümü bir karttır.

> The header's height, the paddings and the gaps follow the density, since they are the room around the words. The icon's size, the edge's width and the shape do not.
Başlığın yüksekliği, iç boşluklar ve aralıklar yoğunlukla ölçeklenir, çünkü bunlar sözcüklerin çevresindeki boşluktur. İkonun boyutu, kenarın kalınlığı ve şekil ölçeklenmez.

> The corners of the edge around the set in `AccordionVariant.Bordered`, and around each section in `AccordionVariant.Separated`: a step of the brand's shape scale, or a fixed shape.
`AccordionVariant.Bordered`'da hepsinin çevresindeki kenarın, `AccordionVariant.Separated`'da her bölümün çevresindeki kenarın köşeleri: markanın şekil ölçeğinden bir basamak ya da sabit bir şekil.

> The least height of a header. A title on two lines, a subtitle or a larger type makes it taller, and Android's touch target is its floor.
Bir başlığın en az yüksekliği. İki satır tutan bir başlık metni, bir alt satır ya da daha büyük yazı başlığı uzatır; alt sınırı Android'in dokunma hedefidir.

> The room between a header's sides and what it holds.
Bir başlığın yan kenarları ile içindekiler arasındaki boşluk.

> The room over and under a header's lines, where they need more than the least height.
Satırları en az yüksekliğe sığmayan bir başlıkta, satırların üstündeki ve altındaki boşluk.

> The room at the sides of what an open section shows, and under it.
Açık bir bölümün içeriğinin yanlarındaki ve altındaki boşluk.

> Between a header's icon, its title, what it has at its end and its chevron.
Bir başlığın ikonu, metni, sonunda duranı ve oku arasındaki aralık.

> The width and height of a header's icon and of its chevron.
Bir başlığın ikonunun ve okunun genişliği ve yüksekliği.

> The width of the lines between sections, and of the edges. Zero draws none.
Bölümlerin arasındaki çizgilerin ve kenarların kalınlığı. Sıfır verilirse hiçbiri çizilmez.

> Between one section and the next in `AccordionVariant.Separated`.
`AccordionVariant.Separated`'da bir bölüm ile sonraki arasındaki boşluk.

> What a `PantrixAccordion` is painted with, for an accordion that does not take the theme's colours: a colour that is set is used, and one that is left out stays the theme's.
Temanın renklerini almayan bir `PantrixAccordion`'ın boyandığı renkler: verilen renk kullanılır, verilmeyen temanınki kalır.

> A `container` given here that is one of the theme's role colours brings the colour the theme pairs with it, unless `content` is given too. A fill no role has does not: what reads on it is the caller's to give.
Burada verilen `container` temanın rol renklerinden biriyse, `content` de verilmediği sürece, temanın onunla eşleştirdiği rengi getirir. Hiçbir rolde olmayan bir dolgu getirmez: üstünde okunan rengi çağıran verir.

> The fill behind the sections. None in `AccordionVariant.Plain` and `AccordionVariant.Bordered`, which stand on what is behind them, and the theme's `surface` under each section of `AccordionVariant.Separated`.
Bölümlerin arkasındaki dolgu. `AccordionVariant.Plain` ve `AccordionVariant.Bordered`'da yoktur: ikisi de arkalarındakinin üstünde durur. `AccordionVariant.Separated`'ın her bölümünün altında temanın `surface`'ıdır.

> A header's title and its icon, and what a section shows where that gives no colour of its own. The theme's `textPrimary`, or on a fill that is not the accordion's, the colour that fill gives what stands on it. A subtitle and a chevron are the theme's `textSecondary` on the theme's own grounds, and this colour elsewhere and where it is given.
Bir başlığın metni ve ikonu, bir de bölümün gösterdiklerinden kendi rengini vermeyenler. Temanın `textPrimary`'sidir; accordion kendi dolgusu olmayan bir dolgunun üstündeyse, o dolgunun üstünde duranlara verdiği renktir. Alt satır ve ok, temanın kendi zeminlerinde temanın `textSecondary`'sidir; başka yerde ve bu renk verildiğinde bu renktedir.

> The lines between sections, and the edges. The theme's `divider` on the theme's own grounds. On a fill, where that line would not read, a share of `content`: the edge a subtle button has.
Bölümlerin arasındaki çizgiler ve kenarlar. Temanın kendi zeminlerinde temanın `divider`'ıdır. Bir dolgunun üstünde, o çizginin okunmayacağı yerde, `content`'in bir payıdır: Subtle düğmenin kenarı gibi.

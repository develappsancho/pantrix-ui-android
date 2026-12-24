# components/container/card/CardSkeleton.kt

> A card whose content has not arrived: the card's own surface with bars in place of its header, body and actions, announced once.
İçeriği henüz gelmemiş bir kart: başlığının, gövdesinin ve eylemlerinin yerinde çubuklarla kartın kendi yüzeyi; bir kez duyurulur.

> card placeholder, loading card, shimmer card, skeleton card
kart yer tutucusu, yüklenen kart, iskelet kart, parıltılı kart

> A `PantrixCard` whose content has not arrived: the card's own surface, with bars where its header, its body and its actions will be.
İçeriği henüz gelmemiş bir `PantrixCard`: kartın kendi yüzeyi, başlığının, gövdesinin ve eylemlerinin geleceği yerde çubuklarla.

> It is built from the card's own shape, fill, shadow, padding and spacing rather than drawn to look like one, so the frame the data arrives in is already there. Its bars take the room of what they stand for: the header's of a line of the theme's title, the body's of `lines` lines of text in the type a `PantrixText` has by itself, the theme's label, the footer's of medium buttons. A card with that content is as tall as its skeleton, and nothing below it moves when the data arrives. The skeleton cannot know what a card holds: match `showHeader`, `lines`, `footerButtons` and `mediaHeight` to the card it replaces.
Bir karta benzetilerek çizilmez; kartın kendi şekli, dolgusu, gölgesi, iç boşluğu ve aralıklarıyla kurulur. Böylece verinin içine geleceği çerçeve baştan yerindedir. Çubukları, yerini tuttukları şey kadar yer kaplar: başlığın çubuğu temanın title stilinde bir satır kadar, gövdenin çubukları bir `PantrixText`'in stil verilmediğinde yazıldığı stilde, yani temanın label stilinde `lines` satır metin kadar, eylemlerin çubukları orta boy düğmeler kadar. O içeriği taşıyan bir kart iskeletiyle aynı yüksekliktedir ve veri geldiğinde altındaki hiçbir şey yerinden oynamaz. İskelet bir kartın içinde ne olduğunu bilemez: `showHeader`, `lines`, `footerButtons` ve `mediaHeight` yerine geçtiği karta göre verilir.

> It is announced once, for the whole card. A dozen bars that each said they were loading would make a loading list unusable with a screen reader. It fills the width it is given: a bar has no width of its own.
Bir kez, kartın tamamı için duyurulur. Her biri yüklendiğini söyleyen bir düzine çubuk, yüklenen bir listeyi ekran okuyucuyla kullanılmaz hâle getirirdi. Kendisine verilen genişliği doldurur: bir çubuğun kendi genişliği yoktur.

> the skeleton's modifier.
İskeletin modifier'ı.

> the variant of the card it replaces: the same fill, shadow and edge.
Yerine geçtiği kartın varyantı: aynı dolgu, gölge ve kenar.

> this call's own `CardStyle`: over every enclosing one and under the density. The footer's bars keep the theme's button shape.
Bu çağrının kendi `CardStyle`'ı: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Eylemlerin çubukları temanın düğme şeklini korur.

> the card's corners: by default the resolved style's. Given here, it wins over `style`'s.
Kartın köşeleri: varsayılanı, geçerli stilin köşeleridir. Burada verilen şekil, `style`'ın köşelerinin önüne geçer.

> the colours of the card it replaces, where that card has its own: the same fill and edge.
Yerine geçtiği kartın renkleri, o kartın kendi renkleri varsa: aynı dolgu ve kenar.

> the bars' own colours, where they are not the theme's.
Çubukların, temadan gelmeyen kendi renkleri.

> the room around the bars, as around a card's content.
Çubukların çevresindeki boşluk; bir kartın içeriğinin çevresindeki gibidir.

> whether a bar stands in for the header: a line of the theme's title.
Başlığın yerini bir çubuğun tutup tutmayacağı: temanın title stilinde bir satır kadar.

> how many lines of text the bars stand in for, in the theme's `body`, as a text in a card is that is given no style.
Çubukların kaç satır metnin yerini tuttuğu; metin, bir kartın içinde stili verilmeyen bir yazı gibi temanın `body`'siyledir.

> how many buttons the footer's bars stand in for.
Eylemlerin çubuklarının kaç düğmenin yerini tuttuğu.

> the height of the media the card will show above its content, or null for a card without any.
Kartın, içeriğinin üstünde göstereceği görselin yüksekliği; görseli olmayan bir kart için null.

> what a screen reader says for the whole skeleton, or null inside something that already says it is loading.
Ekran okuyucunun iskeletin tamamı için söylediği; zaten yüklendiğini söyleyen bir şeyin içinde null.

> the skeleton's automation key: it is `CardSkeleton_<tagKey>`, and its bars have no tags of their own. Without one it has no tag.
iskeletin otomasyon anahtarı: iskelet `CardSkeleton_<tagKey>`'dır, çubuklarının kendi etiketleri yoktur. Anahtar yoksa etiketi olmaz.

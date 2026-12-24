# components/data/carousel/CarouselStyle.kt

> `PantrixCarousel`'s geometry and what it shows under its slides. The rooms follow the density; a dot does not.
`PantrixCarousel`'in geometrisi ve slaytlarının altında ne gösterdiği. Boşluklar yoğunlukla ölçeklenir, nokta ölçeklenmez.

> Between two slides, seen while one gives way to the next and beside a slide whose neighbours `peek`.
İki slaydın arasındaki boşluk. Bir slayt yerini sonrakine bırakırken ve komşuları `peek` ile görünen bir slaydın yanında görünür.

> How much room is kept at each side of the current slide, in which its neighbours show.
Ekrandaki slaydın iki yanında bırakılan yer: komşuları bu yerde görünür.

> A dot of the indicator.
Göstergenin bir noktası.

> Between two dots.
İki noktanın arası.

> Between the slides and what is under them. Where that stands over the slides, between it and the slides' edges.
Slaytlarla altındakilerin arası. Altındakiler slaytların üstünde duruyorsa onlarla slaytların kenarlarının arası.

> What says where the carousel is.
Carousel'in nerede olduğunu neyin söylediği.

> Where the two buttons are shown: while the carousel is not used by touch, unless told otherwise.
İki düğmenin ne zaman göründüğü: başka bir şey söylenmedikçe, carousel dokunarak kullanılmadığı sürece.

> Whether those stand under the slides or over them.
Bunların slaytların altında mı, üstünde mi durduğu.

> What says where a carousel is, under its slides.
Bir carousel'in nerede olduğunu slaytlarının altında neyin söylediği.

> A dot for each slide, the current one in the brand's colour. A press before the dots' middle asks for the slide before, and one after it for the slide after. More slides than a row of dots tells at a glance, more than ten, are counted instead, as `Count` counts them.
Her slayt için bir nokta, ekrandaki slaydınki markanın renginde. Noktaların ortasından öncesine basmak önceki slaydı, sonrasına basmak sonraki slaydı ister. Bir nokta dizisinin bir bakışta söyleyebileceğinden çok slayt varsa, yani ondan fazlaysa, slaytlar noktalar yerine `Count`'taki gibi sayılır.

> The slide's number and how many there are, as `3 / 12`.
Slaydın numarası ve kaç slayt olduğu, `3 / 12` gibi.

> Nothing. The slides say where they are themselves, or what the caller puts beside them does.
Hiçbir şey. Nerede olunduğunu slaytlar kendisi söyler ya da çağıranın yanlarına koyduğu şey söyler.

> Where a carousel shows its two buttons, which turn it back a slide and on a slide.
Bir carousel'in iki düğmesini nerede gösterdiği. Bu düğmeler onu bir slayt geri ve bir slayt ileri çevirir.

> Always, beside what says where the carousel is.
Her zaman, carousel'in nerede olduğunu söyleyenin yanında.

> While the carousel is not used by touch, the default: with a mouse, which has no swipe, the buttons are how the slides are turned. A phone or a tablet shows them while a mouse points at the carousel, or while a keyboard that is connected to it is what was used last.
Carousel dokunarak kullanılmadığı sürece; varsayılan budur. Kaydırması olmayan bir fareyle slaytları düğmeler çevirir. Bir telefon ya da tablet onları, bir fare carousel'i gösterirken ya da en son takılı bir klavye kullanıldıysa gösterir.

> Nowhere: the slides are turned by a swipe, by the arrow keys, and by what the caller puts beside them.
Hiçbir yerde: slaytlar kaydırmayla, ok tuşlarıyla ve çağıranın yanlarına koyduğu şeyle çevrilir.

> Where what says where a carousel is, and its buttons, stand.
Carousel'in nerede olduğunu söyleyen şeyin ve düğmelerinin nerede durduğu.

> Under the slides, in a row of their own.
Slaytların altında, kendi satırlarında.

> Over the slides, as on a gallery of pictures: the two buttons at the slides' sides, half way up, and what says where the carousel is at their foot. Each stands on a fill of the carousel's own, so that it reads on whatever the slide shows, and takes no room of its own: the carousel is as tall as its slides.
Slaytların üstünde, bir resim galerisindeki gibi: iki düğme slaytların iki yanında, yüksekliğin ortasında durur, carousel'in nerede olduğunu söyleyen şey de slaytların dibinde. Her biri carousel'in kendi dolgusunun üstünde durur, böylece slayt ne gösterirse göstersin okunur. Hiçbiri yer kaplamaz: carousel slaytları kadar yüksektir.

> What a `PantrixCarousel` is painted with under its slides, for a carousel that does not take the theme's colours: a colour that is set is used, and one that is left out stays the theme's. The slides are the caller's own.
Temanın renklerini almayan bir carousel için `PantrixCarousel`'in slaytlarının altında neyle boyandığı: verilen renk kullanılır, verilmeyen temanınki olarak kalır. Slaytlar çağıranın kendisinindir.

> A carousel has no fill of its own and stands on what is behind it. On a fill, which says what is written on it, the current dot and the buttons are written in that, and the other dots in a share of it: the brand's colour and the theme's border are colours for the theme's own grounds. So is the theme's disabled colour: a button at the end it would turn past is drawn in that on the theme's grounds, and in a share of the buttons' colour on a fill and where the buttons are given a colour.
Carousel'in kendi dolgusu yoktur, arkasında ne varsa onun üstünde durur. Bir dolgu, üstüne ne renkle yazıldığını söyler: bir dolgunun üstünde ekrandaki slaydın noktası ve düğmeler o renkle, öteki noktalar onun bir payıyla çizilir. Markanın rengi ve temanın kenar rengi temanın kendi zeminleri içindir. Temanın devre dışı rengi de öyledir: çevirdiği yöndeki uca varılmış bir düğme temanın zeminlerinde o renkle çizilir, bir dolgunun üstünde ve düğmelere renk verildiğinde ise düğmelerin renginin bir payıyla.

> Over the slides, where a style puts them, the dots and the buttons do have a fill of their own, `overlay`, and are written in what reads on it, as on any other fill.
Bir stil onları slaytların üstüne koyduğunda noktaların ve düğmelerin kendi dolgusu olur: `overlay`. Her dolguda olduğu gibi, onun üstünde okunan renkle çizilirler.

> The dot of the current slide. The primary role's `color`.
Ekrandaki slaydın noktası. `primary` rolünün `color`'ı.

> The dots of the other slides. The theme's `borderStrong`, which is told from a ground as a control's own mark is.
Öteki slaytların noktaları. Temanın `borderStrong`'u: bir kontrolün kendi işareti gibi zeminden ayırt edilir.

> The buttons. The theme's `onSurface`, an icon's colour.
Düğmeler. Temanın `onSurface`'ı, bir ikonun rengi.

> The fill behind the dots and behind each button where they stand over the slides. The theme's `onSurface`, the tone opposite the theme's grounds, thinned so that the slide shows through it. One of the theme's role colours given here brings the colour the theme pairs with it for what is written on it.
Slaytların üstünde durduklarında noktaların ve her düğmenin arkasındaki dolgu. Temanın `onSurface`'ı: temanın zeminlerinin ters tonu, slayt arkasından görünsün diye saydamlaştırılmış. Buraya temanın rol renklerinden biri verilirse, üstüne yazılanlar için temanın onunla eşleştirdiği renk de gelir.

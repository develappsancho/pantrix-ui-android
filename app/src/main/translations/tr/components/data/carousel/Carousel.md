# components/data/carousel/Carousel.kt

> Slides one beside another, turned by a swipe, by two buttons or by the arrow keys, round and round and by themselves where that is asked for, with dots that say where the carousel is.
Yan yana slaytlar: kaydırmayla, iki düğmeyle ya da ok tuşlarıyla çevrilir, istenirse dönerek ve kendiliğinden; carousel'in nerede olduğunu söyleyen noktalarla.

> slider, slideshow, gallery, pager, swipe, onboarding
karusel, kaydırıcı, slayt gösterisi, galeri, sayfalayıcı, kaydırma

> Slides one beside another, one of them on screen: pictures, cards, the steps of an introduction. A swipe turns them; what is under them says where the carousel is, and turns them for a reader with no finger on the screen.
Yan yana duran slaytlar, biri ekranda: resimler, kartlar, bir tanıtımın adımları. Kaydırmak onları çevirir. Altındakiler carousel'in nerede olduğunu söyler ve ekrana dokunamayan okuyucu için slaytları çevirir.

> Which slide is on screen is the screen's state: the carousel shows `currentPage` and goes to another when that changes, turning there, or at once where the theme's motion is reduced. A swipe turns the slides by itself and tells `onPageChange` where it ended; a press on a button or on the dots, and an arrow key, ask `onPageChange` for a slide and turn nothing by themselves. A caller that keeps a slide the reader swiped away from is asked once, and the carousel stays where the reader left it until `currentPage` changes. The carousel keeps no slide of its own beyond that: one that comes back to the screen is on `currentPage`.
Hangi slaydın ekranda olduğu ekranın durumudur: carousel `currentPage`'i gösterir ve o değişince yeni slayda döner, temanın hareketi azaltılmışsa oraya hemen geçer. Kaydırma slaytları kendisi çevirir ve nerede bittiğini `onPageChange`'e bildirir. Bir düğmeye ya da noktalara basmak ve bir ok tuşu ise `onPageChange` ile bir slayt ister, kendiliğinden bir şey çevirmez. Çağıran, okuyucunun kaydırarak ayrıldığı slaydı tutmaya devam ederse ona bir kez bildirilir ve carousel, `currentPage` değişene kadar okuyucunun bıraktığı yerde kalır. Carousel bunun dışında kendi slaydını tutmaz: ekrana geri gelen carousel `currentPage`'dedir.

> Under the slides a dot stands for each of them; a style counts the slides instead, or shows nothing. A dot is too small a thing to touch, and the dots are one thing to press, as large as Android's touch target: a press before their middle asks for the slide before, and one after it for the slide after. Where a style shows them, two buttons turn the slides back and on: a press while the carousel is turning goes on from the slide it is heading for, so two quick presses turn two slides. The slides take the keyboard's focus as one stop: the arrow keys turn them, mirrored where the reading runs from the right, and Home and End go to the first and the last. A button at the end it turns to cannot be pressed, and the focus it had goes to the slides; so does the focus of what is in a slide that an arrow turns away. Of what is in the slides, Tab stops at what is in the one on screen alone.
Slaytların altında her slayt için bir nokta durur. Bir stil bunun yerine slaytları sayar ya da hiçbir şey göstermez. Bir nokta dokunulamayacak kadar küçüktür: noktalar tek bir hedeftir, Android'in dokunma hedefi büyüklüğünde. Ortalarından öncesine basmak önceki slaydı, sonrasına basmak sonraki slaydı ister. Bir stilin gösterdiği yerde iki düğme slaytları geri ve ileri çevirir: carousel bir slayda giderken yapılan basış, gittiği slayttan devam eder, böylece art arda iki hızlı basış iki slayt çevirir. Slaytlar klavye odağını tek bir durak olarak alır: ok tuşları onları çevirir, sağdan sola düzende ters yönde. Home ve End ilk ve son slayda götürür. Bir düğme, çevirdiği yöndeki uca varıldığında basılamaz ve üstündeki odak slaytlara geçer. Bir ok tuşunun ekrandan götürdüğü slaydın içindeki odak da slaytlara geçer. Tab, slaytların içindekilerden yalnızca ekrandaki slaydın içindekilerde durur.

> With `loop` the slides go round: the last goes on to the first and the first back to the last, by a swipe, a button or an arrow, and neither button is ever at an end.
`loop` ile slaytlar döner: kaydırmayla, düğmeyle ya da ok tuşuyla sonuncudan ilkine, ilkinden geriye sonuncuya geçilir. İki düğme de hiçbir zaman bir uçta değildir.

> With `autoAdvanceMillis` the carousel turns by itself: so long after it came to a slide, it asks `onPageChange` for the slide after, and for the first after the last. It waits while the reader holds a slide, while a pointer is over the carousel and while the focus is in it by the keyboard: the focus that a click leaves on a button does not hold it once the pointer has gone. Beside the dots it has a button that stops it and lets it turn again, and that button is the reader's last word: stopped, the carousel turns only when it is turned, and let to turn again it does so with the focus on that button. Where the theme's motion is reduced the carousel does not turn by itself at all, and has no such button.
`autoAdvanceMillis` ile carousel kendiliğinden ilerler: bir slayda geldikten bu kadar süre sonra `onPageChange` ile bir sonraki slaydı ister, sonuncudan sonra da ilkini. Okuyucu bir slaydı tutarken, fare carousel'in üstündeyken ve klavyeyle gelinen odak içindeyken bekler: bir tıklamanın bir düğmede bıraktığı odak, fare gidince onu bekletmez. Noktaların yanında onu durduran ve yeniden başlatan bir düğme vardır ve son sözü okuyucu bu düğmeyle söyler: durdurulan carousel yalnızca çevrilince ilerler, yeniden başlatılan carousel odak o düğmedeyken de ilerler. Temanın hareketi azaltılmışsa carousel kendiliğinden hiç ilerlemez ve bu düğme de olmaz.

> A screen reader is told the carousel's name, where it is given one, and where the carousel is whenever that changes, as "Slide 2 of 5" in the theme's language; a carousel that is turning by itself does not break in at every turn, and where it is can be read when the reader asks.
Ekran okuyucuya, verilmişse carousel'in adı söylenir. Carousel'in nerede olduğu da her değiştiğinde söylenir, temanın dilinde "Slide 2 of 5" gibi. Kendiliğinden ilerleyen carousel her geçişte araya girmez, nerede olduğu okuyucu sorduğunda okunabilir.

> The slides are as tall as the carousel is told to be, less what is under them, and a slide lower than that stands at their top. Told nothing, as on a page that scrolls, the carousel is as tall as the slide on screen, and on the way from a slide to a taller or a lower one as tall as the way between the two is far gone. A slide is as wide as the carousel, less the style's `peek` at each side. A style puts the dots and the buttons over the slides instead, as on a gallery of pictures, where they take no room of their own.
Slaytlar, carousel'e verilen yükseklikten altındakilerin yeri çıkınca kalan kadar yüksektir. Bundan alçak bir slayt üstte durur. Yükseklik verilmezse, kayan bir sayfada olduğu gibi, carousel ekrandaki slaydın yüksekliğindedir. Bir slayttan daha yüksek ya da daha alçak bir slayda geçerken, geçiş ne kadar ilerlediyse yüksekliği de ikisinin arasında o kadar ilerlemiştir. Bir slayt carousel kadar geniştir, iki yanda stilin `peek`'i kadar eksiğiyle. Bir stil noktaları ve düğmeleri slaytların altına değil üstüne koyar, bir resim galerisindeki gibi: orada yer kaplamazlar.

> how many slides there are.
Kaç slayt olduğu.

> the slide on screen, counted from zero, as a pager's is. One past either end is the nearest slide. A `PantrixPagination` counts its pages from one, as it writes them: its page is this and one.
Ekrandaki slayt, bir sayfalayıcınınki gibi sıfırdan sayılır. Uçlardan birinin ötesindeki değer en yakın slayt sayılır. `PantrixPagination` sayfalarını, yazdığı gibi, birden sayar: onun sayfası bunun bir fazlasıdır.

> told the slide a swipe ended on, and the slide a button, the dots or a key asks for, or the carousel itself when it turns by itself.
Bir kaydırmanın bittiği slayt ve bir düğmenin, noktaların, bir tuşun ya da kendiliğinden ilerlerken carousel'in istediği slayt bildirilir.

> applied to the carousel: the slides and what is under them.
Carousel'e uygulanır: slaytlara ve altındakilere.

> what the carousel holds, for a screen reader: "Featured products".
Ekran okuyucu için carousel'in içinde ne olduğu: "Öne çıkan ürünler".

> whether a swipe turns the slides. An introduction that goes on by its own button turns it off.
Kaydırmanın slaytları çevirip çevirmediği. Kendi düğmesiyle ilerleyen bir tanıtım bunu kapatır.

> whether the slides go round, the last on to the first. A carousel of one slide has nowhere to go.
Slaytların dönüp dönmediği: sonuncudan ilkine geçilir. Tek slaytlı bir carousel'in gidecek yeri yoktur.

> how long the carousel stays on a slide before it turns to the next by itself, or 0, the default, for a carousel that is turned by its reader alone. Long enough to read a slide in: five seconds or more.
Carousel'in kendiliğinden sonrakine geçmeden önce bir slaytta ne kadar kaldığı; yalnızca okuyucusunun çevirdiği bir carousel için varsayılan 0. Bir slaydı okumaya yetecek kadar uzun verilir: beş saniye ya da daha fazla.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this call's own colours for what is under the slides. Only the ones it sets change.
Bu çağrının, slaytların altındakiler için kendi renkleri. Yalnızca verdiği renkler değişir.

> a locale-independent key for automation: the carousel's tag is `Carousel_<tagKey>`, and its parts are named inside it: `Carousel_<tagKey>.Slides_view`, which takes the keyboard's focus, `.Page_<index>`, `.Control_previous`, `.Control_next`, `.Control_pause` and `.Indicator_position`. Where the slides go round and a slide's neighbours show, a carousel of two slides has the same slide at both sides, twice under one tag.
Otomasyon için dilden bağımsız bir anahtar: carousel'in etiketi `Carousel_<tagKey>` olur ve parçaları onun içinde adlandırılır: klavye odağını alan `Carousel_<tagKey>.Slides_view`, `.Page_<index>`, `.Control_previous`, `.Control_next`, `.Control_pause` ve `.Indicator_position`. Slaytların döndüğü ve komşu slaytların göründüğü yerde iki slaytlı bir carousel'de aynı slayt iki yanda birden durur: aynı etiketle iki kez.

> a slide, by its index.
Sırasına göre bir slayt.

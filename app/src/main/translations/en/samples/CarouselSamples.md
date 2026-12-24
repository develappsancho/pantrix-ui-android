# samples/CarouselSamples.kt

> Öne çıkanlar: noktalarla
Featured: with dots

> En yalın hâli: dört slayt ve altında noktalar. Slaydın sırası ekranın durumudur; carousel onu `currentPage` ile alır ve kaydırma bittiğinde `onPageChange` ile geri bildirir. Altındaki satır aynı durumu okur.
Its plainest form: four slides with dots under them. The slide's index is the screen's state; the carousel takes it with `currentPage` and reports it back with `onPageChange` when a swipe ends. The line below reads the same state.

> Yükseklik carousel'e verildi (180dp): slaytlar, noktalardan kalan yeri doldurur. Düğme yok: kaydırmak ya da noktaların bir yarısına dokunmak yeter.
The height was given to the carousel (180dp): the slides fill the room the dots leave. There are no buttons: a swipe, or a touch on one half of the dots, is enough.

> "Öne çıkanlar"
"Featured"

> "Ekranda: ${TITLES[slide]}"
"On screen: ${TITLES[slide]}"

> "Teklifler"
"Offers"

> "Tanıtım"
"Introduction"

> "Baştan"
"Start over"

> "Devam"
"Continue"

> "Adım ${step + 1} / ${STEPS.size}"
"Step ${step + 1} of ${STEPS.size}"

> "Dolgu üstünde"
"On a fill"

> "Galeri"
"Gallery"

> "Notlar"
"Notes"

> "Bu satır, slaytların yüksekliğiyle birlikte yer değiştirir."
"This line moves with the height of the slides."

> "Yeni gelenler"
"New arrivals"

> "Haftanın seçimi"
"Pick of the week"

> "İndirimdekiler"
"On sale"

> "Son fırsat"
"Last chance"

> "Kısa bir not."
"A short note."

> "Daha uzun bir not: birkaç satır sürer, çünkü anlatacak daha çok şeyi vardır. Carousel bu slayda gelirken "
"A longer note: it runs to several lines, because it has more to say. As the carousel comes to this slide, "

> "yüksekliği de yavaş yavaş artar; altındaki satır aşağı kayar."
"its height grows gradually too; the line below moves down."

> "Orta boy bir not, iki satır kadar tutar ve öncekinden kısadır."
"A medium-sized note: it takes about two lines and is shorter than the one before."

> "Pantrix'e hoş geldin. Bu tanıtım üç adım sürer."
"Welcome to Pantrix. This introduction takes three steps."

> "Bileşenler telefonda, tablette ve katlanan telefonda aynı tasarım dilini konuşur."
"The components speak the same design language on the phone, the tablet and the folding phone."

> "Hazırsın: bileşen listesine dönüp birini açabilirsin."
"You are ready: you can go back to the list of components and open one."

> Komşuları görünen kartlar, sayaçla ve düğmelerle
Cards whose neighbours show, with a count and buttons

> `peek = 24.dp` ile slaytların iki yanında komşuları görünür: bir kaydırmayla gelecek olan şimdiden bellidir. `indicator = CarouselIndicator.Count` noktaların yerine bir sayaç yazar; `controls = CarouselControls.Always` sayacın iki yanına önceki ve sonraki düğmelerini koyar.
With `peek = 24.dp` a slide's neighbours show at its two sides: what a swipe will bring is already in sight. `indicator = CarouselIndicator.Count` writes a count in place of the dots; `controls = CarouselControls.Always` puts the previous and next buttons at the two sides of the count.

> Kendi düğmesiyle ilerleyen tanıtım
An introduction that goes on by its own button

> Kaydırılmayan bir tanıtım: `swipeEnabled = false`, gösterge ve düğmeler de kapalı. Adımlar yalnızca "Devam" ile ilerler. Hangi adımda olunduğu ekranın kendi durumudur; düğme onu bir artırır, carousel oraya döner.
An introduction that cannot be swiped: `swipeEnabled = false`, with the indicator and the buttons off too. The steps go on only with "Continue". Which step it is on is the screen's own state; the button adds one to it, and the carousel turns there.

> Bir dolgunun üstünde
On a fill

> Temanın zemini olmayan bir dolgunun üstünde carousel. Renk verilmedi: dolgu, üstüne ne renkle yazıldığını söyler. Ekrandaki slaydın noktası ve düğmeler o renkte, öteki noktalar onun bir payındadır.
A carousel on a fill that is not one of the theme's grounds. No colour was given: the fill says what colour is written on it. The dot of the slide on screen and the buttons are in that colour, and the other dots in a share of it.

> Kendiliğinden dönen galeri
A gallery that goes round by itself

> Resim galerisi gibi: `loop` ile slaytlar döner, `autoAdvanceMillis` ile altı saniyede bir kendiliğinden ilerler. `placement = CarouselPlacement.Overlaid` düğmeleri ve noktaları slaydın üstüne, carousel'in kendi dolgusuna koyar (açık temada koyu, koyu temada açık); yer kaplamazlar.
Like a picture gallery: with `loop` the slides go round, and with `autoAdvanceMillis` the carousel turns by itself every six seconds. `placement = CarouselPlacement.Overlaid` puts the buttons and the dots over the slide, on the carousel's own fill (dark in the light theme, light in the dark one); they take no room.

> Noktaların yanındaki düğme dönmeyi durdurur ve yeniden başlatır. Bir slaydı tutarken, fare üstündeyken ve klavyeyle gelinen odak içindeyken carousel kendiliğinden bekler; bir basışın bir düğmede bıraktığı odak onu bekletmez.
The button beside the dots stops the turning and starts it again. While a slide is held, while a mouse is over it and while the focus a keyboard brought is in it, the carousel waits by itself; the focus a press leaves on a button does not hold it.

> Farklı yükseklikte slaytlar
Slides of different heights

> Slaytların yüksekliği birbirinden farklı ve carousel'e yükseklik verilmemiş. Carousel ekrandaki slaydın yüksekliğindedir; bir slayttan ötekine geçerken yüksekliği de onunla birlikte, sıçramadan değişir. Altındaki satır bunu gösterir: slaytla birlikte aşağı ve yukarı kayar.
The slides differ in height, and the carousel was given no height. The carousel is as tall as the slide on screen; on the way from one slide to another its height changes along with it, without a jump. The line below shows this: it moves down and up with the slide.

> Kendi renkleriyle
In its own colours

> Kendi renkleriyle: `CarouselColors` noktaları, noktaların izini, düğmeleri ve slaytın üstündeki örtüyü boyar. Burada noktalar markanın değil başarının rengindedir; verilmeyen her renk temanınkidir.
In its own colours: `CarouselColors` paints the dots, the dots' track, the buttons and the scrim over the slide. Here the dots are in the colour of success, not the brand's; every colour not given is the theme's.

> Yan yana duran slaytlar, biri ekranda: öne çıkanlar, bir resim galerisi, adım adım bir tanıtım. Kaydırmak slaydı çevirir; altındaki noktalar nerede olunduğunu söyler.
Slides one beside another, one of them on screen: featured items, a picture gallery, a step-by-step introduction. A swipe turns the slide; the dots under it say where the carousel is.

> Hangi slaydın ekranda olduğu ekranın durumudur: carousel'e slaydın sırası verilir (`currentPage`), kaydırma nerede bittiğini geri bildirir (`onPageChange`). Düğmeler, noktalar ve ok tuşları kendiliğinden bir şey çevirmez; istenen slaydı bildirir.
Which slide is on screen is the screen's state: the carousel is given the slide's index (`currentPage`), and a swipe reports back where it ended (`onPageChange`). The buttons, the dots and the arrow keys turn nothing by themselves; they report the slide that is asked for.

> **Göstergeler.** Altında noktalar, bir sayaç ("2 / 4") ya da hiçbiri: `CarouselStyle.indicator`.
**Indicators.** Dots under the slides, a count ("2 / 4") or nothing: `CarouselStyle.indicator`.

> **Önceki ve sonraki düğmeleri.** Parmakla slaytları kaydırmak çevirir ve düğmeler görünmez. Bir fare carousel'in üstündeyken ya da ekran takılı bir klavyeyle kullanılırken göstergenin iki yanında dururlar. `CarouselStyle.controls` onları hep gösterir (`CarouselControls.Always`) ya da hiç göstermez.
**The previous and next buttons.** Under a finger a swipe turns the slides and the buttons are not shown. While a mouse is over the carousel, or while the screen is used with a connected keyboard, they stand at the two sides of the indicator. `CarouselStyle.controls` shows them always (`CarouselControls.Always`) or never.

> **Komşu slaytlar.** `peek` ile iki yandaki slaytların kenarı görünür: bir kaydırmayla gelecek olan şimdiden bellidir.
**Neighbouring slides.** With `peek` the edges of the slides at the two sides show: what a swipe will bring is already in sight.

> **Dönen slaytlar.** `loop` ile sondan sonra ilki gelir.
**Slides that go round.** With `loop` the first comes after the last.

> **Kendiliğinden ilerleme.** `autoAdvanceMillis` ile carousel kendiliğinden ilerler; okuyucu bir slaydı tutarken, fare üstündeyken ve klavyeyle gelinen odak içindeyken bekler. Noktaların yanındaki düğme onu durdurur ve yeniden başlatır. Hareketin azaltıldığı temada kendiliğinden ilerlemez.
**Turning by itself.** With `autoAdvanceMillis` the carousel turns by itself; it waits while the reader holds a slide, while the mouse is over it and while the focus is in it by the keyboard. The button beside the dots stops it and starts it again. Where the theme's motion is reduced it does not turn by itself.

> **Slaydın üstünde.** `CarouselPlacement.Overlaid` düğmeleri ve noktaları slaydın üstüne, kendi dolgusuna koyar: bir galeride yer kaplamazlar.
**Over the slide.** `CarouselPlacement.Overlaid` puts the buttons and the dots over the slide, on a fill of their own: in a gallery they take no room.

> **Yükseklik.** Yükseklik verilen carousel'in slaytları noktalardan kalan yeri doldurur. Verilmeyen, ekrandaki slaydın yüksekliğindedir ve bir slayttan ötekine geçerken sıçramadan değişir.
**Height.** In a carousel given a height, the slides fill the room the dots leave. A carousel given none is as tall as the slide on screen, and its height changes without a jump on the way from one slide to another.

> **Klavye.** Slaytlar tek bir duraktır: ok tuşları çevirir, Home ve End başa ve sona götürür.
**Keyboard.** The slides are one stop: the arrow keys turn them, and Home and End go to the first and the last.

> **Dokunma.** Noktalar parmak için tek bir hedeftir: sol yarısı bir geri, sağ yarısı bir ileri götürür; sağdan sola düzende yarılar yer değiştirir.
**Touch.** For a finger the dots are one target: its left half goes one slide back and its right half one slide forward; in a right-to-left layout the halves change places.

> **Ekran okuyucu.** Nerede olunduğunu her değişimde söyler: "Slayt 2 / 4". Kendiliğinden ilerleyen carousel her geçişte araya girmez.
**Screen reader.** It says where the carousel is at every change: "Slide 2 of 4". A carousel that turns by itself does not break in at every turn.

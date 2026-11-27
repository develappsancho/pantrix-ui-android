# components/container/accordion/Accordion.kt

> Sections whose content folds away under their headers: three ways of telling them apart, one or many open at a time.
İçeriği başlıklarının altına katlanan bölümler: onları ayırmanın üç yolu, bir seferde biri ya da birkaçı açık.

> collapse, expandable, disclosure, expansion panel, faq, collapsible section
akordeon, katlanır, açılır kapanır, genişleyen panel, sss, katlanır bölüm

> Sections whose content folds away under their headers, so that a long page can be read a part at a time.
İçeriği başlığının altında açılıp kapanan bölümler: uzun bir sayfa böylece parça parça okunur.

> Which sections are open is the caller's state, as a sidebar's is: give `expanded` and act on `onExpandedChange`. That is what lets a screen open the section a link points at, keep what was open across a rotation, or close everything from a button of its own.
Hangi bölümlerin açık olduğu, sidebar'da olduğu gibi, çağıranın durumudur: `expanded` verilir, `onExpandedChange`'in bildirdiği uygulanır. Böylece bir ekran, bir bağlantının gösterdiği bölümü açabilir, ekran dönünce açık olanı koruyabilir ya da kendi düğmesiyle hepsini kapatabilir.

> A header is a button and a heading that carries its section's name. A screen reader is offered what a press does, to expand the section or to collapse it, and is told by that action whether the section is open. The chevron is a picture of that, and is passed over. A header is never lower than Android's touch target, and grows with a longer title and a larger type.
Başlık bir düğmedir ve bölümünün adını taşıyan bir başlıktır. Ekran okuyucuya basışın ne yapacağı sunulur: bölümü genişletmek ya da daraltmak; bölümün açık olup olmadığı da o eylemle söylenir. Ok bunun resmidir, ekran okuyucu onu atlar. Başlık hiçbir zaman Android'in dokunma hedefinden alçak olmaz; daha uzun bir başlık metniyle ve daha büyük yazıyla uzar.

> What a section shows is composed only while the section is open. What it kept with `rememberSaveable` is there again when the section is opened again. The accordion fills the width it is given and does not scroll: it stands in a page that does.
Bir bölümün içeriği yalnızca bölüm açıkken kurulur. `rememberSaveable` ile tuttuğu şey, bölüm yeniden açıldığında yerindedir. Accordion kendisine verilen genişliği doldurur ve kaymaz: kayan bir sayfanın içinde durur.

> the sections, in the order they are shown. No two of them have one key.
Bölümler, gösterildikleri sırayla. İki bölüm aynı anahtarı taşımaz.

> the keys of the sections that are open.
Açık bölümlerin anahtarları.

> called with the keys that are to be open after a header was pressed. The accordion changes nothing by itself.
Bir başlığa basıldığında, bundan sonra açık olması gereken bölümlerin anahtarlarıyla çağrılır. Accordion kendiliğinden hiçbir şeyi değiştirmez.

> the accordion's modifier. The accordion is as wide as the room it is given and as tall as its headers and what the open ones show.
Accordion'ın modifier'ı. Accordion kendisine verilen yer kadar geniştir; yüksekliği başlıkları ile açık bölümlerin içeriği kadardır.

> how the sections are told apart: by a line between them, by an edge around the set, or each as a card of its own.
Bölümlerin nasıl ayrıldığı: aralarında bir çizgiyle, hepsinin çevresinde tek bir kenarla ya da her biri kendi kartı olarak.

> whether opening a section closes whichever was open: for a page where two open sections would push the rest off the screen.
Bir bölümü açmanın açık olanı kapatıp kapatmayacağı: iki açık bölümün gerisini ekranın dışına iteceği sayfalar içindir.

> whether the headers can be pressed. False holds every section as it is, and a section says the same of itself alone.
Başlıklara basılıp basılamayacağı. Değeri false ise her bölüm olduğu gibi kalır; tek bir bölüm aynı şeyi yalnızca kendisi için söyler.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this accordion's own colours, where they are not the theme's: the ones set here, with the theme's for the rest.
Bu accordion'ın, temadan gelmeyen kendi renkleri: burada verilenler kullanılır, gerisi temanınki kalır.

> the accordion's automation key: the accordion is `Accordion_<tagKey>`, a header in it `Accordion_<tagKey>.Header_<key>` and what it opens `Accordion_<tagKey>.Content_<key>`. A press is reported as an `Accordion` event: `expand` and `collapse`, with the section's key.
Accordion'ın otomasyon anahtarı: accordion `Accordion_<tagKey>`, içindeki bir başlık `Accordion_<tagKey>.Header_<key>`, o başlığın açtığı içerik `Accordion_<tagKey>.Content_<key>` olarak etiketlenir. Bir basış `Accordion` olayı olarak bildirilir: `expand` ya da `collapse`, bölümün anahtarıyla.

# components/navigation/breadcrumb/Breadcrumb.kt

> The trail of pages above the one on screen, each a link back to it, ending in the page on screen; a trail too long for its row folds its middle into a menu.
Ekrandakinin üstündeki sayfaların izi: her biri ona dönen bir bağlantı, sonda ekrandaki sayfa; satırına sığmayacak kadar uzun bir iz ortasını bir menüye katlar.

> breadcrumbs, trail, path, location, hierarchy navigation, crumbs
içerik haritası, ekmek kırıntısı, iz, yol, konum, hiyerarşi

> The trail of pages above the one on screen, each a link back to it, ending in the page on screen.
Ekrandaki sayfanın üstündeki sayfaların izi: her biri oraya dönen bir bağlantıdır ve iz ekrandaki sayfayla biter.

> The pages above are links, underlined and announced as links; the last one is the page on screen, a text whose state TalkBack says is the current page. A page may have an icon before its name, or in its place: a page shown by its icon alone is a button named by the page. The marks between the pages point the way the trail is read, and say nothing to TalkBack: arrows, or slashes where the style's `separator` chooses them. The row is one group, named a breadcrumb in the theme's language.
Üstteki sayfalar altı çizili bağlantılardır ve bağlantı olarak duyurulur. Sonuncusu ekrandaki sayfadır: durumunu TalkBack'in geçerli sayfa diye söylediği bir yazı. Bir sayfanın adından önce ya da adının yerine bir ikonu olabilir: yalnızca ikonuyla gösterilen sayfa, adını sayfadan alan bir düğmedir. Sayfaların arasındaki işaretler izin okunduğu yönü gösterir ve TalkBack'e bir şey söylemez: oklar ya da stilin `separator`'ı onları seçtiğinde eğik çizgiler. Satır tek bir gruptur ve temanın dilinde gezinti yolu diye adlandırılır.

> A trail is one line, as tall as Android's touch target at the least, and as wide as its pages: it starts where the text under it starts. It never wraps. Where the row is too narrow for all of it, the pages after the first fold away, as few of them as it takes, into a button that opens them as a menu: the trail keeps its first page, where it began, and its last ones, where it is. Where the first page and the last do not fit beside that button either, the longest names are cut to one width, and a short one keeps all of its own. The trail asks for that folded form as its least width; where a parent gives it less even so, as a row does to a child it weighs, the names give way first and the trail is cut at its own end: it never draws over what stands beside it.
İz tek satırdır, en az Android'in dokunma hedefi kadar yüksek ve sayfaları kadar geniştir: altındaki metnin başladığı yerde başlar. Alt satıra hiç geçmez. Satır izin tamamına dar geldiğinde ilk sayfadan sonrakiler, gerektiği kadarı, onları bir menüde açan bir düğmenin arkasına katlanır: iz, başladığı yer olan ilk sayfasını ve bulunduğu yer olan son sayfalarını tutar. İlk ve son sayfa o düğmenin yanına da sığmıyorsa en uzun adlar aynı genişliğe kesilir, kısa bir ad ise olduğu gibi kalır. İz bu katlanmış hâlini en küçük genişliği olarak ister; bir üst öğe ona yine de daha az yer verirse, bir satırın ağırlık verdiği çocuğa verebildiği gibi, önce adlar yer açar ve iz kendi sonunda kesilir: yanında durana hiç taşmaz.

> `maxItems` folds a trail that would fit, too: a row never shows more pages than that. A page chosen in the menu is reported as one pressed in the row is.
`maxItems` sığacak bir izi de katlar: satır hiçbir zaman ondan çok sayfa göstermez. Menüden seçilen bir sayfa, satırda basılan bir sayfa gibi bildirilir.

> the trail from its top, ending in the page on screen.
En üstteki sayfadan başlayıp ekrandaki sayfayla biten iz.

> told the key of a page that is pressed, in the row or in the menu: never the last one's, which is where the app is.
Satırda ya da menüde basılan sayfanın anahtarıyla çağrılır. Son sayfanınkiyle hiç çağrılmaz: uygulama zaten oradadır.

> applied to the row.
Satıra uygulanır.

> the most pages the row shows, whatever room it has: at least two.
Satırın, ne kadar yeri olursa olsun, en çok kaç sayfa gösterdiği: en az iki.

> the type the pages are set in: the theme's `label` unless given.
Sayfaların yazıldığı yazı stili: verilmezse temanın `label` stili.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this call's own colours. Only the ones it sets change; the rest stay the theme's.
Bu çağrının kendi renkleri. Yalnızca verdikleri değişir, gerisi temanınki kalır.

> a locale-independent key for automation: the row's tag is `Breadcrumb_<tagKey>`, and its pages and the button that shows the folded ones are named inside it, `Breadcrumb_<tagKey>.Item_<page's key>` and `Breadcrumb_<tagKey>.More_pages`. The menu is `Menu_<tagKey>_more`, with a row for each folded page.
Otomasyon için dilden bağımsız bir anahtar. Satırın test etiketi `Breadcrumb_<tagKey>` olur. Sayfaları da, katlanmış sayfaları gösteren düğme de onun içinde adlandırılır: `Breadcrumb_<tagKey>.Item_<page's key>` ve `Breadcrumb_<tagKey>.More_pages`. Menü `Menu_<tagKey>_more` olur ve katlanmış her sayfa için bir satırı vardır.

> One page of a `PantrixBreadcrumb`'s trail.
Bir `PantrixBreadcrumb`'ın izindeki bir sayfa.

> What the trail's `onSelect` reports when the page is pressed. It is the same in every language, so a translated screen still knows which page was asked for.
Sayfaya basılınca izin `onSelect`'inin bildirdiği değer. Her dilde aynıdır: böylece çevrilmiş bir ekran da hangi sayfanın istendiğini bilir.

> The page's name, as it is written and as TalkBack says it.
Sayfanın adı: yazıldığı ve TalkBack'in söylediği hâliyle.

> A picture of the page before its name, as a house before the first page of a trail.
Sayfanın, adından önce duran resmi: bir izin ilk sayfasının önündeki ev gibi.

> Whether the page is shown by its `icon` alone. Its `label` is then what TalkBack says of it, and what the menu of folded pages writes beside the icon. A page without an icon is written whatever this says.
Sayfanın yalnızca `icon`'uyla gösterilip gösterilmediği. O zaman TalkBack sayfa için `label`'ını söyler, katlanmış sayfaların menüsü de ikonun yanına onu yazar. İkonu olmayan bir sayfa, bu ne derse desin adıyla yazılır.

> The page's automation key, the same in every language, where it is to be another than `key`: the page is `Item_<tagKey>`, inside the tag of a trail that has a key, as `Breadcrumb_docs.Item_components`.
Sayfanın, her dilde aynı olan otomasyon anahtarı: `key`'den başka bir anahtar olması istendiğinde verilir. Sayfa, anahtarı olan bir izin test etiketinin içinde `Item_<tagKey>` olur: `Breadcrumb_docs.Item_components` gibi.

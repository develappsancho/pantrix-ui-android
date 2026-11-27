# components/container/accordion/AccordionSection.kt

> One section of a `PantrixAccordion`: its header, and what the header opens.
Bir `PantrixAccordion`'ın tek bir bölümü: başlığı ve başlığın açtığı içerik.

> What the accordion's `expanded` holds for this section. It is the same in every language, so a translated screen opens the same section, and no two sections of an accordion have one key.
Accordion'ın `expanded`'ında bu bölüm için tutulan değer. Her dilde aynıdır, böylece çevrilmiş bir ekran da aynı bölümü açar; bir accordion'da iki bölüm aynı anahtarı taşımaz.

> The header's text, and the section's name for a screen reader.
Başlığın metni ve bölümün ekran okuyucudaki adı.

> A second line under the title, or null for none.
Başlık metninin altında ikinci bir satır; yoksa null.

> Drawn before the title, in the title's colour, or null for none. A screen reader passes over it.
Başlık metninin önüne, onun rengiyle çizilir; yoksa null. Ekran okuyucu onu atlar.

> Whether the header can be pressed. One that cannot is written in the disabled text's colour, and its section stays open or closed as the accordion's `expanded` has it.
Başlığa basılıp basılamayacağı. Basılamayan başlık devre dışı yazının rengiyle yazılır; bölümü de accordion'ın `expanded`'ı ne diyorsa öyle kalır, açık ya da kapalı.

> What stands between the title and the chevron, or null for nothing: a count, a badge. It is a part of the header's button and is read with it: a control of its own does not belong there.
Başlık metni ile ok arasında duran şey: bir sayı, bir rozet. Bir şey durmayacaksa null. Başlığın düğmesinin parçasıdır ve onunla birlikte okunur: kendi başına bir kontrol oraya konmaz.

> The section's automation key, the same in every language, where it is to be another than `key`: the header is `Header_<tagKey>` and what it opens `Content_<tagKey>`, inside the tag of an accordion that has a key, as `Accordion_faq.Header_delivery`.
Bölümün otomasyon anahtarı; her dilde aynıdır ve `key`'den başka bir şey olması istendiğinde verilir: başlık `Header_<tagKey>`, başlığın açtığı içerik `Content_<tagKey>` olarak etiketlenir. Anahtarı olan bir accordion'da bu etiket accordion'ın etiketinin içinde durur: `Accordion_faq.Header_delivery` gibi.

> What the section shows while it is open, one thing under another with the theme's small spacing between them, as in a card. A closed section composes none of it.
Bölümün açıkken gösterdiği içerik; bir kartta olduğu gibi alt alta durur, aralarında temanın küçük boşluğu vardır. Kapalı bir bölüm bunların hiçbirini kurmaz.

> How the sections of a `PantrixAccordion` are told apart.
Bir `PantrixAccordion`'ın bölümlerinin nasıl ayrıldığı.

> A line between one section and the next, and nothing around the set: for a page's own column.
Bölümlerin arasında bir çizgi, çevrelerinde hiçbir şey: sayfanın kendi sütunu içindir.

> One edge around the whole set, with a line between the sections inside it.
Hepsinin çevresinde tek bir kenar, içindeki bölümlerin arasında bir çizgi.

> Each section a card of its own, with a gap between one and the next.
Her bölüm kendi kartıdır, aralarında bir boşluk vardır.

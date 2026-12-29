# samples/TagSamples.kt

> Tonlar ve biçimler
Tones and variants

> Her satırda bir biçim, her biçimde altı ton: `Soft`, `Solid` ve `Outline`. Her etiketin sözü, tonun ne anlattığını söyler; renk onu yalnızca destekler.
One variant to a row, six tones in each: `Soft`, `Solid` and `Outline`. Each tag's words say what its tone means; the colour only backs them up.

> "Doğrulandı"
"Verified"

> "Beta"
"Beta"

> "Az stok"
"Low stock"

> "Öne çıkan"
"Featured"

> "Çevrimiçi"
"Online"

> "Kesinti"
"Outage"

> "Çevrimdışı"
"Offline"

> "Aktif"
"Active"

> "PASİF"
"INACTIVE"

> "Sahip"
"Owner"

> "Ödendi"
"Paid"

> "Yayında"
"Published"

> "Jetpack Compose'da tema"
"Theming in Jetpack Compose"

> "Onay bekleyen üç değişiklik var"
"Three changes are waiting for review"

> "Yeni"
"New"

> "Sınırlı"
"Limited"

> "Sürüm 2.4"
"Version 2.4"

> "Canlı"
"Live"

> "Kampanya"
"Campaign"

> "Gecikmiş"
"Overdue"

> "Ödeme durumu: gecikmiş"
"Payment status: overdue"

> "Taslak"
"Draft"

> "Kaldırıldı"
"Removed"

> "Durum"
"Status"

> "Bakımda"
"Under maintenance"

> "Emülatör"
"Emulator"

> "Vadesi yakın"
"Due soon"

> "Fatura #1042"
"Invoice #1042"

> "Fatura #1043"
"Invoice #1043"

> "Fatura #1044"
"Invoice #1044"

> "Fatura #1045"
"Invoice #1045"

> "Bilgi"
"Info"

> "Süresi doluyor"
"Expiring"

> "Kotlin"
"Kotlin"

> "Tasarım"
"Design"

> "Erişilebilirlik"
"Accessibility"

> "Pantrix Shop"
"Pantrix Shop"

> "PS"
"PS"

> İkon ve nokta
Icon and dot

> İkon yazının önünde, yazının renginde durur ve ekran okuyucuya bir şey söylemez. Nokta rolün dolu rengindedir ve bir durumu söyler: çevrimiçi, kesinti, çevrimdışı. İkisi birden verildiğinde ikon çizilir.
The icon stands before the words, in their colour, and says nothing to a screen reader. The dot is in the role's full colour and tells a state: online, outage, offline. Where both are given, the icon is drawn.

> Boyutlar
Sizes

> Dört boyut: bir adın yanındaki büyük harfli durum `ExtraSmall`, bir rol ya da sayı `Small`, bir satırın etiketi `Medium`, bir panelin üstünde tek başına duran `Large`. Her boyut kendi yüksekliğini, ikonunu, noktasını ve yazısını getirir: küçüklerde temanın `caption`'ı, `Medium`'da `footnote`'u, `Large`'da `label`'ı.
Four sizes: a state in capitals beside a name is `ExtraSmall`, a role or a count `Small`, a row's tag `Medium`, and one that stands alone over a pane `Large`. Each size brings its own height, icon, dot and type: the theme's `caption` in the small ones, its `footnote` in `Medium` and its `label` in `Large`.

> Bir satırın durumu
The state of a row

> Etiketin asıl yeri bir satırın sonu: faturanın durumu. Satır etiket kadar alçalmaz; etiket satırın içinde, satırı ele geçirmeden durur ve ona basılmaz. Satıra basmak bir şey yapacaksa onu satır yapar.
A tag's own place is at the end of a row: an invoice's state. The row does not shrink to the tag; the tag stands inside it without taking it over, and is not pressed. Where a press on the row does something, the row does it.

> Bir başlığın yanında
Beside a title

> Bir yazının konuları, başlığının yanında: dolgusuz etiketler, renkli bir sayfada göze batmaz. Sığmayan etiketler alt satıra geçer; bunu `FlowRow` yapar, etiket değil. En alttaki etiketin yeri dardır ve sözü "…" ile kesilir.
An article's topics, beside its title: tags with no fill, which do not shout on a page in colour. The tags that do not fit go to the next line; `FlowRow` does that, not the tag. The last tag has little room, and its words are cut with "…".

> Bir dolgunun üstünde
On a fill

> Temanın zemini olmayan bir dolgunun üstünde, burada birincil rolün dolu renginde: `Soft` ve `Solid` kendi zeminlerini getirir, rolün renkleriyle çizilir. Dolgusuz `Outline` ise orada yazılan renkte, burada beyazdır: rolün kendi rengi o dolgunun üstünde okunmayabilir.
On a fill that is not the theme's ground, here the primary role's full colour: `Soft` and `Solid` bring their own grounds and are drawn in their role's colours. The `Outline`, with no fill, is written in what is written there, white here: the role's own colour may not read on that fill.

> Kendi renkleri ve kendi açıklaması
Colours of its own and a description of its own

> `colors`, temanın hiçbir rolünde olmayan bir renk verir: burada uygulamanın kendi moru. Verilmeyen renkler tonun kalır. Son etiketin `contentDescription`'ı vardır: TalkBack "Gecikmiş" yerine "Ödeme durumu: gecikmiş" der.
`colors` gives a colour none of the theme's roles has: here the app's own violet. The colours not given stay the tone's. The last tag has a `contentDescription`: TalkBack says "Payment status: overdue" in place of "Overdue".

> Menü açan bir durum
A status that opens a menu

> Basılan bir durum: `onClick` etiketi bir düğme yapar, `trailingIcon` sonuna bir ok koyar. Burada durumu değiştiren bir menüyü açar. Etiket küçük kalır, basılan yeri 48dp'lik dokunma hedefi kadardır; klavye odağında bir halkası olur ve TalkBack onu bir düğme olarak, durumu ile okur.
A status that is pressed: `onClick` makes the tag a button, and `trailingIcon` puts a chevron at its end. Here it opens a menu that changes the status. The tag stays small, and the place it is pressed in is as large as the 48dp touch target; it has a ring with the keyboard's focus, and TalkBack reads it as a button, with its status.

> Kendi stiliyle
In its own style

> Kendi stiliyle: `TagStyle` etiketin köşesini, her boyutunun da yüksekliğini, iç boşluğunu, noktasını ve yazısını verir. Burada `Medium` etiketler hap biçiminde, 32dp yüksekliğinde, 10dp'lik noktalı ve temanın `label`'ıyla, kalın yazılır; verilmeyen her alan temanın ön ayarıdır. Bir tema aynı stili `TagStyle.override` ile bütün etiketlerine verir.
In its own style: `TagStyle` gives a tag's corners, and each of its sizes' height, padding, dot and type. Here the `Medium` tags are pill-shaped, 32dp high, with a 10dp dot, and set in the theme's `label`, in bold; every field not given is the theme's preset. A theme gives the same style to all its tags with `TagStyle.override`.

> `borderDash` etiketin kenarını kesiklere böler: gerçeğinin yerine duran bir şeyi, bir emülatörü ya da bir taslağı işaretleyen etiket böyle ayrılır.
`borderDash` breaks the tag's edge into dashes: a tag that marks what stands in for the real thing, an emulator or a draft, is set apart so.

> Kendi işareti ve canlı nokta
A mark of its own and a live dot

> Etiketin kendi işareti (`leading`): bir çalışma alanının baş harfleri küçük bir karonun üstünde. Canlı bir durumun noktası atar (`pulse`): noktadan büyüyüp solan bir halka. Sistem daha az hareket isterse nokta durur.
The tag's own mark (`leading`): a workspace's initials on a small tile. The dot of a live state pulses (`pulse`): a ring that grows out of the dot and fades. Where the system asks for less motion the dot stands still.

> Bir verinin üstündeki kısa bir etiket: bir durum, bir kategori, bir sürüm. Etiket okunur; kaldırılan ya da seçilen şey bir chip'tir, başka bir öğenin üstündeki sayı ya da nokta bir rozettir.
A short label on a piece of data: a status, a category, a version. A tag is read; something that is removed or chosen is a chip, and a count or a dot on another element is a badge.

> **Altı ton.** `tone` etiketi temanın bir rolüyle çizer: `Primary`, `Info`, `Success`, `Warning`, `Danger` ve varsayılan `Neutral`. Marka rengi değişince bütün etiketler onunla değişir.
**Six tones.** `tone` draws the tag in one of the theme's roles: `Primary`, `Info`, `Success`, `Warning`, `Danger` and the default `Neutral`. When the brand's colour changes, every tag changes with it.

> **Üç biçim.** `Soft` rolün soluk dolgusudur ve varsayılandır; `Solid` rolün dolu rengidir, bir satırın asıl durumu için; `Outline` dolgusuzdur, kenarı ve yazısı rolün dolu rengindedir. Tema o rengi iki modunda da zeminlerinde okunacak biçimde seçer.
**Three variants.** `Soft` is the role's pale fill and the default; `Solid` is the role's full colour, for the state a row is about; `Outline` has no fill, and its edge and its words are in the role's full colour. The theme picks that colour to read on its grounds in both of its modes.

> **İkon ve nokta.** `icon` yazının önünde, yazının renginde durur. `dot` yazının önüne rolün dolu renginde küçük bir daire koyar: bir satırın içinde bulunduğu durum. İkon verildiyse nokta çizilmez.
**Icon and dot.** `icon` stands before the words, in their colour. `dot` puts a small disc in the role's full colour before the words: the state a row is in. Where an icon is given, no dot is drawn.

> **Sözler, renk değil.** Anlamı yazı taşır: kırmızı bir "Gecikmiş", kırmızıyı göremeyen birine de aynı şeyi söyler. Ekran okuyucu etiketi tek bir şey olarak, sözleriyle duyar; `contentDescription` onların yerine geçer.
**Words, not colour.** The words carry the meaning: a red "Overdue" says the same to someone who cannot see red. A screen reader hears the tag as one thing, its words; `contentDescription` takes their place.

> **Kendiliğinden basılmaz.** Etiket odak almaz, dokunma hedefi yoktur ve bir chip'ten alçaktır: bir satırın içinde satırı ele geçirmeden durur. `onClick` verilen etiket bir düğmedir: menüsünü açan bir durum gibi.
**Not pressed by itself.** A tag takes no focus, has no touch target and is lower than a chip: it stands inside a row without taking it over. Given an `onClick` it is a button: a status that opens its menu.

> **Dört boyut.** `size` etiketin yüksekliğini, iç boşluğunu, ikonunu, noktasını ve yazısını seçer: `Medium` bir satırın ya da hücrenin etiketidir ve varsayılandır; `ExtraSmall` ve `Small` bir adın, sayının ya da rolün yanında, `Large` bir panelin üstünde tek başına durur. Her boyutun ölçüleri ve yazısı `TagStyle`'dadır.
**Four sizes.** `size` picks the tag's height, padding, icon, dot and type: `Medium` is a row's or a cell's tag and the default; `ExtraSmall` and `Small` stand beside a name, a count or a role, and `Large` stands alone over a pane. Each size's measures and type are in `TagStyle`.

> **Yazı.** Sözler tek satırdır, boyutunun yazısıyla, `Medium`'da temanın `footnote`'uyla yazılır ve yer bittiği yerde "…" ile kesilir. `textStyle` verilirse onun üstüne gelir: verdiği alanlar boyutun yazısının yerine geçer. Yazı büyüyünce etiket de uzar; rengi her zaman etiketinkidir.
**Type.** The words are one line, set in their size's type, the theme's `footnote` in `Medium`, and are cut with "…" where the room ends. A `textStyle` given goes over it: the fields it sets take the place of the size's. A larger type makes the tag taller; their colour is always the tag's.

> **Dolgunun üstünde.** `Soft` ve `Solid` kendi zeminlerini getirir, her yerde rolün renkleriyle çizilir. Temanın zemini olmayan bir dolgunun üstünde `Outline`'ın kenarı ve yazısı orada yazılan renktedir.
**On a fill.** `Soft` and `Solid` bring their own grounds and are drawn in their role's colours everywhere. On a fill that is not the theme's ground, an `Outline`'s edge and words are in what is written there.

> **Kendi renkleri.** `colors` tonun renklerinin yerine geçer: verilen kullanılır, verilmeyen tonun kalır. Bir rolün dolgusu verilince temanın onunla eşlediği renk de gelir.
**Colours of its own.** `colors` takes the place of the tone's colours: those given are used, the rest stay the tone's. A role's fill given brings the colour the theme pairs with it.

> **Ölçüler.** `Medium` bir etiket 24dp yüksekliğindedir ve köşeleri az yuvarlaktır: onu tam yuvarlak uçlu chip'ten ayıran budur.
**Sizes.** A `Medium` tag is 24dp tall with slightly rounded corners: that is what sets it apart from a chip with fully rounded ends.

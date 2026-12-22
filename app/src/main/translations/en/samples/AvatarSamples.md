# samples/AvatarSamples.kt

> En yalın hâli
At its plainest

> En az yazılan hâli: bir açıklama ve baş harfler. Tonu `Neutral`'dır, boyutu stilin boyutu.
The least it takes: a description and initials. Its tone is `Neutral`, and its size the style's.

> Tek başına duran avatar adını açıklamasından alır: ekran okuyucu onu "Ayşe Yılmaz" adında bir görsel olarak okur. "AY" harfleri okunmaz; onlar açıklamanın kısaltmasıdır.
An avatar that stands alone takes its name from its description: a screen reader reads it as an image named "Ayşe Yılmaz". The letters "AY" are not read out; they are what the description shortens.

> "Ayşe Yılmaz"
"Ayşe Yılmaz"

> "AY"
"AY"

> "${tone.name} tonunda avatar"
"Avatar in the ${tone.name} tone"

> "DK"
"DK"

> "ilker kaya"
"ilker kaya"

> "ik"
"ik"

> "Deniz Kara"
"Deniz Kara"

> "D K"
"D K"

> "Zeynep"
"Zeynep"

> "Z"
"Z"

> "Deniz Kara'nın profil fotoğrafı"
"Deniz Kara's profile photo"

> "Fotoğrafı kaldır"
"Remove photo"

> "Fotoğrafı yükle"
"Load photo"

> "Ortak hesap"
"Shared account"

> "Adı bilinmeyen kişi"
"Unknown person"

> "Belgeler"
"Documents"

> "Pantrix A.Ş."
"Pantrix A.Ş."

> "PX"
"PX"

> "Pantrix UI"
"Pantrix UI"

> "Pantrix"
"Pantrix"

> "Pantrix Mağaza"
"Pantrix Store"

> "P"
"P"

> "Tasarım ekibi"
"Design team"

> "TE"
"DT"

> "Destek ekibi"
"Support team"

> "DE"
"ST"

> "Dün 250,00 TL gönderildi"
"Sent yesterday: 250,00 TL"

> "İbrahim Öztürk"
"İbrahim Öztürk"

> "İÖ"
"İÖ"

> "3 Eylül'de 1.200,00 TL alındı"
"Received on 3 September: 1.200,00 TL"

> "Henüz işlem yok"
"No transactions yet"

> "AL"
"AL"

> "GH"
"GH"

> "KJ"
"KJ"

> "MR"
"MR"

> "ŞÖ"
"ŞÖ"

> "WY"
"WY"

> // Baş harfler yazıldığı gibi çizilir: küçük yazılan küçük kalır.
// Initials are drawn as they are written: lower case stays lower case.

> Bir adın yanında
Beside a name

> Adının yanında duran avatarın açıklaması yoktur: `contentDescription = null`. Ad yanında yazar; ekran okuyucu aynı adı iki kez okumaz ve avatar ondan gizlenir.
An avatar that stands beside its name has no description: `contentDescription = null`. The name is written beside it; a screen reader does not read the same name twice, and the avatar is hidden from it.

> Baş harfler yazıldığı gibi çizilir, büyük harfe çevrilmez: son satırdaki "ik" küçük kalır.
Initials are drawn as they are written, and are not put in upper case: the "ik" in the last row stays in lower case.

> Tonlar
Tones

> `tone` avatarı temanın bir rolünün rengiyle doldurur ve harfleri o rengin üstünde okunan renkle yazar. Varsayılan `Neutral`'dır: hiçbir anlamı olmayan bir gri.
`tone` fills the avatar with the colour of one of the theme's roles, and writes the letters in the colour that reads on it. The default is `Neutral`: a grey with no meaning at all.

> Avatar her tonda rolün dolu rengiyle çizilir, soluk `container` rengiyle değil: o renkte küçük bir daire açık bir sayfada kaybolur. Ton tek başına bir şey söylemez; bir rengin ne anlama geldiği yanındaki sözlerde yazmalıdır.
In every tone the avatar is drawn in the role's solid colour, not in its pale `container`: a small circle of that colour is lost on a light page. A tone says nothing by itself; what a colour is to mean has to be in the words beside it.

> Boyutlar
Sizes

> `size` avatarın genişliği ve yüksekliğidir: bir yorumda 24dp, sık bir satırda 32dp, bir satırda 40dp, bir kartta 56dp, bir profilde 72dp. Boyut `modifier` ile de verilebilir; o zaman `size`'ın yerine geçer.
`size` is the avatar's width and height: 24dp in a comment, 32dp in a dense row, 40dp in a row, 56dp on a card, 72dp on a profile. The size can be given by `modifier` too; it then takes the place of `size`.

> Baş harfler avatarın onda dördü, ikon onda altısı kadardır: boyut ne olursa olsun oran aynı kalır, ayrı bir stil gerekmez.
The initials are four tenths of the avatar and the icon six tenths: the proportion stays the same whatever the size, and no second style is needed.

> Baş harfler
Initials

> Baş harfler yazıldığı gibi çizilir. Büyük harfe çevrilmez: `i` Türkçede `İ`, başka dillerde `I` olur ve avatar bir adı yanlış yazacak yer değildir. İlk avatara "ik" verildi, öyle kaldı.
Initials are drawn as they are written. They are not put in upper case: `i` becomes `İ` in Turkish and `I` in other languages, and an avatar is not the place to get a name wrong. The first avatar was given "ik", and so it stayed.

> Verilenin ilk iki harfi tutulur, aralarındaki boşluklar atılır: "Ayşe Yılmaz" verilen avatar "Ay", "D K" verilen "DK" yazar. Bir adın nasıl kısaltılacağını avatar değil, uygulama söyler: çizilecek harfleri o verir.
The first two letters of what is given are kept, without the spaces between them: the avatar given "Ayşe Yılmaz" writes "Ay", and the one given "D K" writes "DK". How a name is shortened is the app's to say, not the avatar's: the app gives the letters to draw.

> Sonradan gelen fotoğraf
A photograph that comes later

> Fotoğrafı sonradan gelen bir profil. `image` yuvası avatara baştan verilir, ama "Fotoğrafı yükle"ye basılana kadar hiçbir şey çizmez: o sırada baş harfler görünür. Fotoğraf gelince harflerin üstünü örter. Bir görsel yükleyicinin yüklerken ya da hata verdiğinde yaptığı da budur.
A profile whose photograph comes later. The avatar is given its `image` slot from the start, but the slot draws nothing until "Load photo" is pressed: until then the initials show. When the photograph comes it covers the letters. An image loader does the same while it loads, or when it fails.

> Yuva avatarın boyutundadır ve onun şekline kesilir. Buradaki "fotoğraf" kendi boyutu olmayan bir renk geçişidir; kare olmayan bir resim için `ContentScale.Crop` istenir. Resmin kendi açıklaması okunmaz: avatarınki ikisinin yerine geçer.
The slot is as large as the avatar and is cut to its shape. The "photograph" here is a gradient with no size of its own; for a picture that is not square, ask for `ContentScale.Crop`. What the picture says of itself is not read: the avatar's description stands for both.

> İkonlu ve boş avatar
An avatar with an icon, and an empty one

> Baş harfi olmayan avatar `icon`'unu çizer: bir kişi, bir grup, bir şirket. İkon, harfler gibi, tonun üstünde okunan renkle çizilir.
An avatar without initials draws its `icon`: a person, a group, a company. Like the letters, the icon is drawn in the colour that reads on the tone.

> İkincisine ne harf ne ikon verildi: tonunun rengiyle dolu, düz bir dairedir. Adını yine açıklaması söyler.
The second is given neither letters nor an icon: it is a plain circle filled with its tone's colour. Its description still says its name.

> Köşeli avatar
An avatar with corners

> Avatar bir dairedir. `style` yalnızca bu avatarın stilini değiştirir: `AvatarStyle(shape = ...)` köşeleri temanın şekil ölçeğinin bir basamağına çeker. Burada bir klasörün ve bir şirketin avatarı `ShapeRole.Medium` ile köşeli çizildi.
An avatar is a circle. `style` changes the style of this avatar alone: `AvatarStyle(shape = ...)` takes the corners to a step of the theme's shape scale. Here a folder's avatar and a company's are drawn with corners, by `ShapeRole.Medium`.

> Yalnızca verilen alan değişir: boyut ve harflerin payı temanın stilinden gelir.
Only the field that is set changes: the size and the letters' share come from the theme's style.

> Saydam bir logo
A transparent logo

> Bir yanı saydam olan resim altındakini gösterir. Böyle bir resim tek başına, baş harfsiz ve ikonsuz verilir: bu logonun köşelerinde yalnızca tonun rengi durur. Resim uygulamanın kendi kaynağıdır: `painterResource(R.drawable…)`.
A picture that is transparent in places shows what is under it. Such a picture is given alone, without initials or an icon: in this logo's corners there is only the tone's colour. The picture is the app's own resource: `painterResource(R.drawable…)`.

> Kenar ve kalın harfler
An edge and heavy letters

> Bir projenin işareti: kartın zemininde duran bir logo, kartın kenar renginde bir kenarla yerini bulur. Kenarı `AvatarColors(border = ...)` verir ve resmin üstüne çizilir. Logosu olmayan proje baş harfiyle durur: burada `AvatarStyle(initialsWeight = FontWeight.ExtraBold)` ile, markanın işaretleri gibi kalın. İkisi de `ShapeRole.Small` ile köşelidir.
A project's mark: a logo on the card's ground finds its place with an edge in the card's border colour. `AvatarColors(border = ...)` gives the edge, which is drawn over the picture. A project with no logo stands as its initial: here with `AvatarStyle(initialsWeight = FontWeight.ExtraBold)`, heavy as a brand's marks are. Both have the corners of `ShapeRole.Small`.

> Kendi rengi
A colour of its own

> `colors` avatara bir tonun değil, verilen rengin dolgusunu verir: bir ekibin ya da bir etiketin kendi rengi gibi. İlk avatarın rengi temanın hiçbir rolünde yok; dolgusu da harflerinin rengi de verildi, çünkü temanın tanımadığı bir dolgunun üstünde neyin okunduğunu ancak veren bilir.
`colors` gives the avatar a fill of the given colour, not of a tone: a team's own colour, say, or a label's. The first avatar's colour is in none of the theme's roles; both its fill and the colour of its letters are given, because only whoever gives a fill the theme does not know can tell what reads on it.

> İkincisine yalnızca dolgu verildi ve o temanın kendi renklerinden biri, `success.container`. Harflerin rengi kendiliğinden temanın o dolguyla eşlediği renk olur.
The second is given a fill alone, and that fill is one of the theme's own colours, `success.container`. The letters take the colour the theme pairs with that fill, without it being given.

> Bir kişinin ya da bir şeyin resmi: bir fotoğraf, bir adın baş harfleri ya da ikisinin yerini tutan bir ikon. Bir liste satırında adın yanında, bir yorumun başında, bir profilin tepesinde durur.
The picture of a person or a thing: a photograph, the initials of a name, or an icon standing for either. It stands beside the name in a list's row, at the start of a comment, at the top of a profile.

> Avatar çizilir, basılmaz. Bir profili açan avatar, basışı alan şeyin içine konur: bir düğmenin, bir liste satırının.
An avatar is drawn and not pressed. One that opens a profile goes inside what takes the press: a button, a list's row.

> **Baş harfler, ikon ya da hiçbiri.** `initials` verilirse onlar çizilir; verilmezse `icon`; ikisi de yoksa avatar tonunun rengiyle dolu, düz bir şekildir.
**Initials, an icon or neither.** Where `initials` are given they are drawn; where they are not, the `icon` is; with neither, the avatar is a plain shape filled with its tone's colour.

> **Fotoğraf.** Pantrix resim yüklemez. `image` bir yuvadır: uygulama resmi kendi yükleyicisiyle, bir kaynaktan ya da kendi çizimiyle oraya koyar. Resim baş harflerin üstüne çizilir: yüklenirken ve yüklenemediğinde harfler görünür.
**Photograph.** Pantrix loads no pictures. `image` is a slot: the app puts the picture there with its own loader, from a resource, or as a drawing of its own. The picture is drawn over the initials: the letters show while it loads and when it cannot be loaded.

> **Altı ton.** `tone` avatarı temanın bir rolünün rengiyle doldurur; `colors` rol dışı bir renk verir. Ton tek başına bir şey söylemez: ekran okuyucu rengi değil açıklamayı okur.
**Six tones.** `tone` fills the avatar with the colour of one of the theme's roles; `colors` gives a colour that no role has. A tone says nothing by itself: a screen reader reads the description, not the colour.

> **Boyut.** `size` ya da `modifier` avatarın boyutunu verir. Baş harfler ve ikon avatarın bir payıdır: her boyutta oranını korur. Stildeki boyut 40dp'dir.
**Size.** `size` or `modifier` gives the avatar its size. The initials and the icon are a share of the avatar: they keep their proportion at every size. The style's size is 40dp.

> **Şekil.** Avatar bir dairedir; `AvatarStyle(shape = ...)` köşelerini değiştirir.
**Shape.** An avatar is a circle; `AvatarStyle(shape = ...)` changes its corners.

> **Kenar ve kalınlık.** `AvatarColors(border = ...)` avatarın çevresine, resminin üstüne bir kenar çizer; kalınlığı `AvatarStyle.borderWidth`'tir, söylenmedikçe 1dp. Baş harfler temanın `label` kalınlığıyla yazılır; `AvatarStyle(initialsWeight = ...)` onları bir markanın işaretleri gibi daha kalın yazar.
**An edge and a weight.** `AvatarColors(border = ...)` draws an edge around the avatar, over its picture; its width is `AvatarStyle.borderWidth`, 1dp unless told. The initials are set in the theme's `label` weight; `AvatarStyle(initialsWeight = ...)` sets them heavier, as a brand's marks are.

> **Yazıldığı gibi.** Baş harfler büyük harfe çevrilmez. İlk iki harf tutulur, aralarındaki boşluklar atılır.
**As written.** Initials are not put in upper case. The first two letters are kept, without the spaces between them.

> **Ekran okuyucu.** `contentDescription` verilen avatar o adla, bir görsel olarak okunur. Null verilen gizlenir: yanında adı yazan avatar için doğrusu budur. Baş harfler hiçbir zaman okunmaz.
**Screen reader.** With a `contentDescription` the avatar is read as an image by that name. Given null, it is hidden: that is right for an avatar with its name written beside it. The initials are never read out.

> **Yazı ölçeği.** Baş harfler sistemin yazı boyutu büyütülünce de payını korur: avatar çevresindeki yazıyla birlikte büyümez.
**Font scale.** The initials keep their share when the system's text size is made larger, too: an avatar does not grow with the text around it.

# components/elements/avatar/Avatar.kt

> The picture of a person or a thing: a photograph the app loads, over the initials of a name or an icon that stand in for it.
Bir kişinin ya da bir şeyin resmi: uygulamanın yüklediği bir fotoğraf, altında onun yerini tutan bir adın baş harfleri ya da bir ikon.

> profile picture, user image, initials, user photo, account
profil resmi, kullanıcı resmi, baş harfler, kullanıcı fotoğrafı, hesap

> The picture of a person or a thing: a photograph, the initials of a name, or an icon standing for either.
Bir kişinin ya da bir şeyin resmi: bir fotoğraf, bir adın baş harfleri ya da ikisinin yerini tutan bir ikon.

> The avatar draws its `initials`, or its `icon` where it has none, on its `tone`. With neither it is the plain shape in its tone. A picture is drawn over them, so the initials show while it loads and where it fails, and are covered once it is there. A picture with parts that can be seen through shows what is under them: give such a picture alone, without initials or an icon.
Avatar `initials`'ını, o yoksa `icon`'unu, `tone`'unun üstüne çizer. İkisi de yoksa tonunun rengiyle dolu, düz bir şekildir. Resim bunların üstüne çizilir. Bu yüzden resim yüklenirken ve yüklenemediğinde baş harfler görünür, resim gelince üstleri örtülür. Saydam yerleri olan bir resim, o yerlerin altındakini gösterir: böyle bir resim tek başına, baş harfsiz ve ikonsuz verilir.

> Pantrix loads no pictures. `image` is a slot, so an app draws one with whatever it already uses: an image loader, a `PantrixImage` of a resource, a canvas of its own. The slot is as large as the avatar and cut to its shape. A picture that is not square is fitted by its own rule, so ask for `ContentScale.Crop`.
Pantrix resim yüklemez. `image` bir yuvadır, böylece uygulama resmi zaten kullandığı şeyle çizer: bir görsel yükleyiciyle, bir kaynağı gösteren bir `PantrixImage` ile ya da kendi çizimiyle. Yuva avatarın boyutundadır ve onun şekline kesilir. Kare olmayan bir resim kendi kuralına göre sığdırılır, bu yüzden `ContentScale.Crop` istenir.

> Initials are drawn as they are written. They are not put in upper case: `i` becomes `İ` in Turkish and `I` everywhere else, and an avatar is not the place to get a name wrong. Pass what should be drawn. Two letters of it are kept, without the spaces between them. How a name is shortened is the app's to say, and its language's.
Baş harfler yazıldığı gibi çizilir. Büyük harfe çevrilmez: `i` Türkçede `İ`, başka her yerde `I` olur ve avatar bir adı yanlış yazacak yer değildir. Ne çizilecekse o verilir. Verilenin iki harfi tutulur, aralarındaki boşluklar atılır. Bir adın nasıl kısaltılacağını söylemek uygulamanın ve dilinin işidir.

> The initials and the icon are a share of the avatar, so one of any size keeps its proportions, whether the size is given as `size` or by `modifier`. The initials keep that share at every font scale: an avatar does not grow with the text around it, and letters that grew would leave it.
Baş harfler ve ikon avatarın bir payıdır. Bu yüzden avatar, boyutu `size` ile de `modifier` ile de verilse, her boyutta oranlarını korur. Baş harfler bu payı her yazı ölçeğinde korur: avatar çevresindeki yazıyla birlikte büyümez, büyüyen harfler ise dışına taşardı.

> With a `contentDescription` the avatar is announced as an image by that name. Without one it is hidden from screen readers, which is right beside a name they already read. The initials are never read out: they are what the description shortens. An avatar is drawn and not pressed. One that opens a profile goes inside what takes the press, a button or a list's row.
`contentDescription` verilen avatar o adla, bir görsel olarak okunur. Verilmeyen avatar ekran okuyucudan gizlenir: okuyucunun zaten okuduğu bir adın yanında doğrusu budur. Baş harfler hiçbir zaman okunmaz: onlar açıklamanın kısaltmasıdır. Avatar çizilir, basılmaz. Bir profili açan avatar, basışı alan şeyin içine konur: bir düğmenin ya da bir liste satırının.

> what a screen reader says for the avatar, usually the name it stands for, or null to hide the avatar from it.
Ekran okuyucunun avatar için söylediği: çoğunlukla avatarın yerini tuttuğu ad. Avatarı okuyucudan gizlemek için null.

> the avatar's modifier. A size given here goes over `size`.
Avatarın modifier'ı. Burada verilen boyut `size`'ın yerine geçer.

> the letters to draw, usually one or two. More than two are cut, and none leaves the `icon`.
Çizilecek harfler, çoğunlukla bir ya da iki tane. İkiden fazlası kesilir, hiç harf yoksa `icon` kalır.

> what is drawn where there are no initials: a person, a group, a company.
Baş harf olmadığında çizilen: bir kişi, bir grup, bir şirket.

> the colour under the initials or the icon, and theirs. A picture covers it.
Baş harflerin ya da ikonun altındaki renk ve onların kendi rengi. Bir resim onu örter.

> this avatar's own colours, in place of its tone's: the ones it sets, with the tone's for the rest, and an edge around it where `AvatarColors.border` gives one.
bu avatarın tonununkilerin yerine kendi renkleri: verdikleri, geri kalanlar için tonunkiler; `AvatarColors.border` bir kenar verirse çevresinde o kenar.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> the avatar's width and height: the style's unless given.
Avatarın genişliği ve yüksekliği: verilmezse stilin boyutu.

> the avatar's automation key: it is `Avatar_<tagKey>`, and is tagged only when given one.
Avatarın otomasyon anahtarı: avatar `Avatar_<tagKey>` etiketini taşır ve yalnızca anahtar verildiğinde etiketlenir.

> a picture that fills the avatar, over the initials or the icon. What it says of itself is not read: the avatar's description stands for both.
Avatarı dolduran, baş harflerin ya da ikonun üstüne gelen resim. Resmin kendi açıklaması okunmaz: avatarın açıklaması ikisinin yerine geçer.

> How an avatar is coloured where no picture covers it: one of the theme's colour roles, so a brand changes every avatar at once.
Bir resmin örtmediği yerde avatarın nasıl renklendiği: temanın renk rollerinden biriyle. Böylece bir marka bütün avatarları birden değiştirir.

> An avatar is filled in every tone, from the role's `color` and `onColor`, as initials on a solid circle are drawn everywhere else. The role's pale `container` is chosen for an area as wide as the screen, and a circle of it 32dp across is lost on a white page.
Avatar her tonda rolün `color` ve `onColor` renkleriyle dolu çizilir: dolu bir dairenin üstündeki baş harfler başka her yerde de böyle çizilir. Rolün soluk `container` rengi ekran genişliğinde bir alan için seçilmiştir ve bu renkte 32dp çapında bir daire beyaz bir sayfada kaybolur.

> A tone says nothing by itself: a screen reader hears the avatar's description and not its colour, so what a colour is to mean has to be in the words beside it.
Ton tek başına bir şey söylemez: ekran okuyucu avatarın rengini değil açıklamasını duyar. Bu yüzden bir rengin ne anlama geldiği yanındaki sözlerde yazmalıdır.

> The brand's colour: the person using the app.
Markanın rengi: uygulamayı kullanan kişi.

> A distinction with no judgement in it: a guest, a group, an account that is not a person.
Yargı taşımayan bir ayrım: bir konuk, bir grup, kişi olmayan bir hesap.

> Someone or something in good standing.
Durumu iyi olan biri ya da bir şey.

> Someone or something to look at.
Bakılması gereken biri ya da bir şey.

> Someone or something that failed or is blocked.
Başarısız olmuş ya da engellenmiş biri ya da bir şey.

> No meaning at all: a grey for the initials to sit on. The default.
Hiçbir anlamı yok: baş harflerin üstünde duracağı bir gri. Varsayılan.

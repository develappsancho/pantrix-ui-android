# components/container/showcase/ShowcaseScaffold.kt

> A screen outside the app's shell, sign in or sign up: a showcase on one side and the form on the other, only the form in a narrow room.
Uygulamanın kabuğunun dışında bir ekran, giriş ya da kayıt: bir yanda bir vitrin, öbür yanda form; dar bir yerde yalnızca form.

> sign in, login, sign up, auth screen, onboarding, split screen, marketing
giriş, oturum aç, kayıt ol, üye ol, giriş ekranı, karşılama, bölünmüş ekran

> A screen that stands outside the app's shell: sign in, sign up, a password reset, an invitation, a welcome, a page not found. A showcase stands on one side, a picture, a quote or slides, and the form on the other; in a narrow room only the form is left.
Uygulamanın kabuğunun dışında duran bir ekran: giriş, kayıt, şifre sıfırlama, bir davet, bir karşılama, bulunamayan bir sayfa. Bir yanda vitrin durur, bir resim, bir söz ya da slaytlar; öbür yanda form. Dar bir yerde yalnızca form kalır.

> **Showcase.** `showcase` stands beside the form once the scaffold is as wide as `showcaseFrom`, Expanded by default, on the side `showcaseSide` says. Narrower, it is not composed at all: its slides do not turn and its pictures are not loaded. The scaffold goes by its own width, not the window's. `showcaseBackground` fills the showcase to its edges, a picture or a gradient, under the system's bars, while what `showcase` holds keeps clear of them; `scrim` shades the background under what is written on it. The showcase is drawn in its own colours.
**Vitrin.** `showcase`, scaffold `showcaseFrom` kadar genişleyince formun yanında, `showcaseSide`'ın söylediği tarafta durur; varsayılanı Expanded. Daha darda hiç kurulmaz: slaytları dönmez, resimleri yüklenmez. Scaffold pencereye değil kendi genişliğine bakar. `showcaseBackground` vitrini kenarlarına kadar doldurur, bir resim ya da bir renk geçişi, sistem çubuklarının altına kadar; `showcase`'in tuttukları onlardan kaçınır. `scrim` zemini üstüne yazılanın arkasında koyulaştırır. Vitrin kendi renkleriyle çizilir.

> **Form.** `content` is the form, no wider than the style's form width, in the middle of its side. `header` stands above it, a heading, and `footer` under it, a way to sign up instead. `formLayout` puts the header, the form and the footer together in the middle of the side's height, or apart: the header at the top and the footer at the foot.
**Form.** `content` formdur, stilin form genişliğinden geniş değil, tarafının ortasında. `header` üstünde durur, bir başlık; `footer` altında, onun yerine kaydolmanın yolu. `formLayout` üst kısmı, formu ve alt kısmı tarafın yüksekliğinin ortasında bir arada ya da ayrı tutar: üst kısım yukarıda, alt kısım dipte.

> **Bars.** `topBar` is a row across the top of the form's side, a logo at its start and a language at its end; `bottomBar` is a row across its foot, a line of copyright. They stay where they are as the form scrolls between them. Where the showcase is not shown, a line parts each bar from the form; a bar with nothing in it takes no room. The bars and the form's parts are each told whether the showcase is shown, so that the logo the showcase carries in a wide window can stand in the top bar of a narrow one.
**Bar'lar.** `topBar` form tarafının üstünde boydan boya bir satırdır, başında bir logo, sonunda bir dil; `bottomBar` dibinde boydan boya bir satır, bir telif satırı. Form aralarında kaydıkça yerlerinde kalırlar. Vitrin gösterilmediğinde her bar'ı formdan bir çizgi ayırır; içi boş bir bar yer kaplamaz. Bar'lara da formun parçalarına da vitrinin gösterilip gösterilmediği söylenir: vitrinin geniş pencerede taşıdığı logo dar pencerede üst bar'da durabilsin diye.

> **Frame.** With `ShowcaseFrame.Adaptive`, from the Large class on, the scaffold is a card in the middle of the window, no wider and no taller than its style says, on its `backdrop`; a card with no showcase is the form's width and as tall as what it holds. Narrower, and with `ShowcaseFrame.Edge` at every width, it reaches the window's edges.
**Çerçeve.** `ShowcaseFrame.Adaptive` ile Large sınıfından itibaren scaffold pencerenin ortasında, `backdrop`'un üstünde, stilinin söylediğinden geniş ve uzun olmayan bir karttır; vitrinsiz bir kart formun genişliğinde ve tuttukları kadar uzundur. Daha darda, ve `ShowcaseFrame.Edge` ile her genişlikte, pencerenin kenarlarına uzanır.

> **Folds.** Where a fold upright divides the room, a device held like a book, the showcase is in one half and the form in the other, and they meet at the fold. A fold across the room, a device on a table, leaves only the form.
**Katlanma.** Dikey bir katlanma yeri yeri ikiye böldüğünde, kitap gibi tutulan bir cihazda, vitrin bir yarıda, form öbür yarıdadır ve katlanma yerinde buluşurlar. Yeri enine bölen bir katlanma yeri, masaya konmuş bir cihaz, yalnızca formu bırakır.

> **Room.** The scaffold keeps clear of the system's bars and the display's cut-out itself, as `windowInsets` says: it stands outside the app's shell, where nothing else does. Only the form's side scrolls; it ends above the keyboard, and a field that takes the focus is brought into view.
**Paylar.** Scaffold sistem çubuklarından ve ekranın kesiğinden `windowInsets`'in söylediği gibi kendisi kaçınır: uygulamanın kabuğunun dışında durur, orada bunu yapan başka bir şey yoktur. Yalnızca form tarafı kayar; klavyenin üstünde biter, odak alan bir alan görünür kılınır.

> **What it remembers.** The form and the showcase are each composed in one place whatever the layout: what they remember, a typed address or a slide's place, stays as the room changes, a phone turned on its side or a window widened into a card. A showcase a narrow room hides forgets, as it is not composed there.
**Hatırladıkları.** Form da vitrin de düzen ne olursa olsun tek bir yerde kurulur: hatırladıkları, yazılan bir adres ya da bir slaytın yeri, yer değişirken kalır; telefon yan çevrilince ya da pencere bir karta dönecek kadar genişleyince. Dar bir yerin gizlediği vitrin unutur, çünkü orada kurulmaz.

> **TalkBack and focus.** The form is read first, and takes the focus first, wherever the showcase stands; the showcase is read after it, as one group. The `title` is the screen's name as it comes into view, which TalkBack says. It is not drawn: the form has its own heading.
**TalkBack ve odak.** Vitrin nerede durursa dursun önce form okunur ve odak önce ona gelir; vitrin ondan sonra, tek bir grup olarak okunur. `title` ekran görünür olurken onun adıdır; TalkBack onu söyler. Çizilmez: formun kendi başlığı vardır.

> **Reported shown.** A scaffold with a `tagKey` reports a `show` event to the theme's analytics each time it comes into the composition.
**Gösterildiğini bildirir.** `tagKey`'i olan scaffold her kompozisyona girişinde temanın analitiğine bir `show` olayı bildirir.

> **Automation.** The scaffold is tagged `ShowcaseScaffold_<tagKey>`, its sides `ShowcaseScaffold_<tagKey>.Pane_form` and `ShowcaseScaffold_<tagKey>.Pane_showcase`. What the app puts in it stands in `TestScope(tagKey)`: a button tagged `sign_in` there is `sign_in.Button_sign_in` on a scaffold keyed `sign_in`.
**Otomasyon.** Scaffold `ShowcaseScaffold_<tagKey>`, tarafları `ShowcaseScaffold_<tagKey>.Pane_form` ve `ShowcaseScaffold_<tagKey>.Pane_showcase` etiketini taşır. Uygulamanın içine koyduğu `TestScope(tagKey)` içindedir: anahtarı `sign_in` olan bir scaffold'da `sign_in` etiketli bir düğme `sign_in.Button_sign_in`'dir.

> **Reading direction.** The start and the end are the language's: `ShowcaseSide.Start` is on the right where the language is read from right to left.
**Okuma yönü.** Baş ve son dilin başı ve sonudur: dil sağdan sola okunuyorsa `ShowcaseSide.Start` sağdadır.

> The scaffold takes the room it is given, which is to be bounded both ways: the window, or `Modifier.fillMaxSize()`.
Scaffold kendisine verilen yeri alır; o yer iki yönde de sınırlı olmalıdır: pencere ya da `Modifier.fillMaxSize()`.

> the scaffold's modifier.
scaffold'un modifier'ı.

> what stands beside the form in a wide room: a quote, a picture's caption, slides. Null for a screen with only its form.
geniş bir yerde formun yanında duran: bir söz, bir resmin yazısı, slaytlar. Yalnızca formu olan bir ekran için null.

> what fills the showcase to its edges, under what it holds: a picture or a gradient.
vitrini, tuttuklarının arkasında kenarlarına kadar dolduran: bir resim ya da bir renk geçişi.

> the screen's name for TalkBack. Not drawn.
TalkBack için ekranın adı. Çizilmez.

> the row across the top of the form's side: a logo, a language, a way back.
form tarafının üstünü boydan boya geçen satır: bir logo, bir dil, bir geri dönüş yolu.

> what stands above the form: a heading.
formun üstünde duran: bir başlık.

> what stands under the form: another way in, as signing up instead.
formun altında duran: içeri girmenin başka bir yolu, onun yerine kaydolmak gibi.

> the row across the foot of the form's side: a line of copyright, the terms.
form tarafının dibini boydan boya geçen satır: bir telif satırı, koşullar.

> what the card stands on in a wide window, with `ShowcaseFrame.Adaptive`: a picture or a gradient.
geniş pencerede, `ShowcaseFrame.Adaptive` ile kartın üstünde durduğu: bir resim ya da bir renk geçişi.

> which side the showcase stands on: the start or the end.
vitrinin hangi tarafta durduğu: başta ya da sonda.

> the narrowest class of width the showcase is shown in.
vitrinin gösterildiği en dar genişlik sınıfı.

> whether the scaffold is a card on its backdrop in a wide window, or reaches the window's edges.
scaffold'un geniş pencerede zemininin üstünde bir kart mı olduğu, yoksa pencerenin kenarlarına mı uzandığı.

> whether the header, the form and the footer stand together or apart.
üst kısmın, formun ve alt kısmın bir arada mı yoksa ayrı mı durduğu.

> what shades the showcase's background, so that what is written on it reads.
üstüne yazılan okunsun diye vitrinin zeminini koyulaştıran.

> what the scaffold keeps clear of: the system's bars and the display's cut-out by default.
scaffold'un kaçındığı: varsayılan olarak sistem çubukları ve ekranın kesiği.

> what the scaffold is painted with, over the theme's.
scaffold'un boyandığı renkler, temanınkilerin üstünde.

> the scaffold's geometry, over the theme's.
scaffold'un geometrisi, temanınkinin üstünde.

> the screen's automation key, the same in every language: what the scaffold and its sides are tagged by, the TestScope of what it holds, and the screen its `show` event is of.
ekranın her dilde aynı olan otomasyon anahtarı: scaffold'un ve taraflarının etiketlendiği, tuttuklarının TestScope'u ve `show` olayının ait olduğu ekran.

> the form, in a column.
form, bir sütunda.

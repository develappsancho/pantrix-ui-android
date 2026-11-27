# components/overlay/snackbar/Snackbar.kt

> A short message about what the app has just done, with at most one action; one at a time, it leaves on its own and never takes focus.
Uygulamanın az önce yaptığı şeyi söyleyen kısa bir mesaj, en fazla bir eylemle; teker teker gelir, kendiliğinden gider ve odağı hiç almaz.

> toast, notification, undo, flash message, status message
bildirim, geri al, kısa mesaj, durum mesajı, anlık mesaj, uyarı mesajı

> The snackbars of the layout around this composable, or null where nothing provides them.
Bu composable'ın çevresindeki düzenin snackbar'ları; onları veren bir şey yoksa null.

> A layout that puts a `PantrixSnackbarHost` over its content provides the host's state here, so a screen inside it shows a snackbar without the state being passed down to it: `LocalPantrixSnackbars.current?.show(...)`, in a coroutine. `PantrixScaffold`, given its `snackbars`, provides them.
İçeriğinin üstüne bir `PantrixSnackbarHost` koyan düzen, sunucunun durumunu burada verir. Böylece içindeki bir ekran, durum kendisine geçirilmeden snackbar gösterir: bir coroutine içinde `LocalPantrixSnackbars.current?.show(...)`. `snackbars` verilen bir `PantrixScaffold` onları verir.

> Puts the snackbars of `state` on screen: short messages about what the app has just done, each with at most one action, in a neutral, primary or semantic tone, one at a time.
`state`'in snackbar'larını ekrana teker teker getirir: uygulamanın az önce yaptığı şeyi söyleyen kısa mesajlar, her biri en fazla bir eylemle ve nötr, birincil ya da anlam taşıyan bir tonda.

> Put the host over the app, as the last child of a `Box` that fills the window, so snackbars appear above the content; `PantrixScaffold`, given the state, does that itself, between its bars. The host fills the space it is given and places each snackbar by `SnackbarStyle.placement` inside the window's safe area: in the middle of the bottom edge, unless a style places it elsewhere. A snackbar belongs to the app, not to a dialog or a sheet, and one of those opened over the host covers its snackbars.
Sunucu uygulamanın üstüne, pencereyi dolduran bir `Box`'ın son çocuğu olarak konur; böylece snackbar'lar içeriğin üstünde belirir. Durum verilen bir `PantrixScaffold` bunu kendisi yapar, bar'larının arasında. Sunucu kendisine verilen yeri doldurur ve her snackbar'ı pencerenin güvenli alanı içinde `SnackbarStyle.placement`'a göre yerleştirir: bir stil başka bir yere koymadıkça alt kenarın ortasına. Snackbar uygulamanındır, bir dialog'un ya da bir sheet'in değil: sunucunun üstüne açılan bir dialog ya da sheet onun snackbar'larını örter.

> Beside an upright fold, a foldable held like a book or a hinge between two screens, a snackbar keeps to a half and never lies across the fold: one in the bottom end corner to the end half, every other one to the start half, in the middle of it or in its corner as it is placed. A snackbar as wide as a phone's window, in a corner too, would reach past the fold otherwise.
Dik bir kat yerinin yanında, kitap gibi tutulan bir katlanabilirde ya da iki ekran arasındaki bir menteşede, snackbar bir yarıda kalır ve kat yerinin üstüne hiç düşmez: alttaki son köşedeki son yarıda, öteki her biri başlangıç yarısında, yerleştirildiği gibi ortasında ya da köşesinde. Yoksa telefonun penceresi kadar geniş bir snackbar köşede de kat yerini aşardı.

> A snackbar never takes focus and never blocks the app; a screen reader announces it without interrupting, and one in the `SnackbarTone.Danger` tone assertively. It leaves after its `SnackbarDuration`, which waits while the pointer is over it, focus is inside it or it is being dragged, and then starts again, or when the user presses its action or its close button, swipes it sideways, presses Escape with focus inside it, or uses a screen reader's dismiss action.
Snackbar hiçbir zaman odağı almaz ve uygulamayı durdurmaz. Ekran okuyucu onu, okuduğunu kesmeden duyurur; `SnackbarTone.Danger` tonundakini ise araya girerek. Snackbar `SnackbarDuration`'ı dolunca gider: süre, fare üstündeyken, odak içindeyken ya da sürüklenirken bekler, sonra baştan başlar. Kullanıcı eylemine ya da kapatma düğmesine basınca, onu yana kaydırınca, odak içindeyken Escape'e basınca ya da ekran okuyucunun kapatma eylemini kullanınca da gider.

> the snackbars to show; `PantrixSnackbarState.show` asks for one.
Gösterilecek snackbar'lar; `PantrixSnackbarState.show` bir tane ister.

> the host's modifier. The host fills the space it is given.
Sunucunun modifier'ı. Sunucu kendisine verilen yeri doldurur.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> the colours of every snackbar this host shows, where they are not their tones': the ones set here, with the tone's for the rest.
Bu sunucunun gösterdiği her snackbar'ın renkleri, tonlarınınki kullanılmayacaksa: burada verilenler kullanılır, gerisi tonun kalır.

> The snackbars an app asks for: one on screen at a time, the others waiting their turn in the order they were asked for.
Bir uygulamanın istediği snackbar'lar: ekranda bir seferde biri durur, ötekiler istendikleri sırayla sıralarını bekler.

> A `PantrixSnackbarHost` puts them on screen. Keep one state for the part of the app one host covers, usually the whole app, so snackbars from any screen queue behind each other.
Onları ekrana bir `PantrixSnackbarHost` getirir. Bir sunucunun kapsadığı uygulama parçası için, çoğunlukla da uygulamanın tamamı için, tek bir durum tutulur: böylece hangi ekrandan istenirse istensin snackbar'lar birbirinin arkasında sıraya girer.

> The snackbar on screen, or null.
Ekrandaki snackbar, yoksa null.

> what happened, in a short sentence: "Conversation archived".
ne olduğu, kısa bir cümleyle: "Konuşma arşivlendi".

> a short verb for the one thing the user can do about it: "Undo".
kullanıcının bu konuda yapabileceği tek şey için kısa bir fiil: "Geri al".

> how long the snackbar stays when nobody acts on it. A snackbar with an action stays until the user acts on it or closes it: a few seconds are too few for some people to reach the action.
kimse bir şey yapmadığında snackbar'ın ne kadar kaldığı. Eylemi olan bir snackbar, kullanıcı ona bir şey yapana ya da onu kapatana dek kalır: birkaç saniye, bazıları için eyleme ulaşmaya yetmez.

> whether the snackbar has a close button. A snackbar that stays until it is dismissed has one.
snackbar'ın kapatma düğmesi var mı. Kapatılana dek kalan bir snackbar'ın vardır.

> what the snackbar is telling the user: its colours, an icon for a semantic tone, and for an error an assertive announcement.
snackbar'ın kullanıcıya ne söylediği: renkleri, anlamlı bir ton için bir ikon, ve bir hata için araya giren bir duyuru.

> the snackbar's automation key: the snackbar is `Snackbar_<tagKey>`, its action `SnackbarAction_<tagKey>` and its close button `SnackbarClose_<tagKey>`.
snackbar'ın otomasyon anahtarı: snackbar `Snackbar_<tagKey>`, eylemi `SnackbarAction_<tagKey>` ve kapatma düğmesi `SnackbarClose_<tagKey>` olur.

> Shows a snackbar once the snackbars asked for before it have left, and returns how it left.
Kendisinden önce istenen snackbar'lar gidince bir snackbar gösterir ve onun nasıl gittiğini döndürür.

> Cancelling the coroutine that called it takes the snackbar away, or drops it before its turn.
Onu çağıran coroutine iptal edilirse snackbar ekrandan kalkar; sırası gelmemişse hiç gösterilmez.

> A `PantrixSnackbarState` that lives as long as the composition that remembers it.
Onu hatırlayan kompozisyon kadar yaşayan bir `PantrixSnackbarState`.

> A snackbar on screen or waiting for its turn: what it says, and a way for the app to take it away.
Ekrandaki ya da sırasını bekleyen bir snackbar: ne söylediği ve uygulamanın onu kaldırmasının yolu.

> What the snackbar says.
Snackbar'ın söylediği.

> The action's label, or null for a snackbar without an action.
Eylemin etiketi; eylemsiz bir snackbar için null.

> How long it stays when nobody acts on it.
Kimse bir şey yapmadığında ne kadar kaldığı.

> Whether it has a close button.
Kapatma düğmesinin olup olmadığı.

> What it is telling the user: its colours, its icon and how it is announced.
Kullanıcıya ne söylediği: renkleri, ikonu ve nasıl duyurulduğu.

> Its automation key: the snackbar is `Snackbar_<tagKey>`, its action `SnackbarAction_<tagKey>`, its close button `SnackbarClose_<tagKey>`.
Otomasyon anahtarı: snackbar `Snackbar_<tagKey>`, eylemi `SnackbarAction_<tagKey>`, kapatma düğmesi `SnackbarClose_<tagKey>` diye etiketlenir.

> Takes the snackbar away, and `PantrixSnackbarState.show` returns `SnackbarResult.Dismissed`. Does nothing once it has left.
Snackbar'ı kaldırır ve `PantrixSnackbarState.show`, `SnackbarResult.Dismissed` döndürür. Snackbar gittikten sonra bir şey yapmaz.

> What a snackbar is telling the user: one of the theme's colour roles, which also decides its icon and how it is announced.
Bir snackbar'ın kullanıcıya ne söylediği: temanın renk rollerinden biri. İkonunu ve nasıl duyurulduğunu da o belirler.

> The semantic tones, `Info`, `Success`, `Warning` and `Danger`, reach the user as colour and as an icon, because colour alone fails anyone who cannot see it. `Primary` and `Neutral` carry no meaning of their own, and have no icon.
Anlam taşıyan tonlar, `Info`, `Success`, `Warning` ve `Danger`, kullanıcıya hem renk hem ikon olarak ulaşır, çünkü tek başına renk, onu göremeyen kimseye ulaşmaz. `Primary` ve `Neutral` kendi başlarına bir anlam taşımaz ve ikonları yoktur.

> A snackbar is filled in every tone, from the role's `color` and `onColor` rather than its pale `container`: it floats over the app's own content for a few seconds, and a pale bar would read as one more card on the page. `Primary` takes the brand's `primary` role. `Neutral` takes the `neutral` role, a grey with no hue of its own, which Pantrix's colours keep darker than the page in the light theme and lighter than it in the dark one.
Snackbar her tonda dolu çizilir: rolün soluk `container`'ı ile değil, `color` ve `onColor`'ı ile. Çünkü birkaç saniyeliğine uygulamanın kendi içeriğinin üstünde durur ve soluk bir bar sayfadaki bir kart daha gibi görünürdü. `Primary` markanın `primary` rolünü alır. `Neutral`, `neutral` rolünü alır: kendi renk tonu olmayan bu griyi Pantrix'in renkleri açık temada sayfadan koyu, koyu temada sayfadan açık tutar.

> Something worth knowing that is neither good nor bad.
Bilinmeye değer, ne iyi ne kötü bir şey.

> Something that worked: saved, sent, uploaded.
Başarılı olan bir şey: kaydedildi, gönderildi, yüklendi.

> Something to look at before it becomes a problem.
Soruna dönüşmeden önce bakılması gereken bir şey.

> Something that failed. The one tone announced assertively: it interrupts what a screen reader is saying.
Başarısız olan bir şey. Araya girerek duyurulan tek tondur: ekran okuyucunun o an söylediğini keser.

> Something the app wants noticed, in the brand's colour, without an icon: a new version ready to install, a feature to try.
Uygulamanın fark edilmesini istediği bir şey, markanın renginde ve ikonsuz: kurulmaya hazır yeni bir sürüm, denenecek bir özellik.

> Something the app did: a grey bar, without an icon. The default.
Uygulamanın yaptığı bir şey: gri, ikonsuz bir bar. Varsayılan budur.

> How long a snackbar stays when the user does nothing with it.
Kullanıcı bir şey yapmadığında bir snackbar'ın ne kadar kaldığı.

> Four seconds, or longer where Android's accessibility settings ask for more time for its user.
Dört saniye; Android'in erişilebilirlik ayarları kullanıcısı için daha fazla zaman istiyorsa daha uzun.

> Ten seconds, or longer where Android's accessibility settings ask for more time for its user.
On saniye; Android'in erişilebilirlik ayarları kullanıcısı için daha fazla zaman istiyorsa daha uzun.

> Until the user acts on it or closes it, or the app dismisses it.
Kullanıcı eylemine basana ya da onu kapatana, ya da uygulama onu kaldırana kadar.

> How a snackbar left.
Bir snackbar'ın nasıl gittiği.

> The user pressed its action.
Kullanıcı eylemine bastı.

> Its time ran out, the user closed it, or the app dismissed it.
Süresi doldu, kullanıcı onu kapattı ya da uygulama onu kaldırdı.

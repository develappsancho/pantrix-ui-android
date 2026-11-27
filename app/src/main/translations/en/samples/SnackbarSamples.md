# samples/SnackbarSamples.kt

> Bir mesaj
A message

> En az yazılan: bir mesaj. Kuyruk buraya parametreyle gelmez; scaffold onu `LocalPantrixSnackbars` ile içindeki her ekrana verir. `show` askıda bekleyen bir fonksiyondur, bu yüzden bir coroutine'in içinde çağrılır. Eylemsiz snackbar dört saniyede kendiliğinden gider.
The least there is to write: a message. The queue does not come here as a parameter; the scaffold provides it to every screen inside it through `LocalPantrixSnackbars`. `show` is a suspending function, so it is called in a coroutine. A snackbar without an action leaves by itself after four seconds.

> Scope bu örneğindir (`rememberCoroutineScope`): sayfadan çıkılınca iptal olur ve ekrandaki snackbar'ı da götürür. Ekran değişse de kalması gereken bir snackbar, ekrandan uzun yaşayan bir scope'ta istenir. Scaffold'un dışında, kuyruğu veren kimse yokken, `LocalPantrixSnackbars.current` null'dır ve düğme bir şey yapmaz.
The scope is this example's (`rememberCoroutineScope`): it is cancelled when the page is left, and takes the snackbar on screen with it. A snackbar that must stay even when the screen changes is asked for in a scope that outlives the screen. Outside a scaffold, where nothing provides the queue, `LocalPantrixSnackbars.current` is null and the button does nothing.

> "Taslağı kaydet"
"Save draft"

> "Taslak kaydedildi"
"Draft saved"

> "Son snackbar → $result"
"Last snackbar → $result"

> "Bir konuşmayı arşivle"
"Archive a conversation"

> "Konuşma arşivlendi"
"Conversation archived"

> "Geri al"
"Undo"

> "Gelen kutusu: $inbox konuşma"
"Conversations in the inbox: $inbox"

> "Short"
"Short"

> "Bağlantı kopyalandı"
"Link copied"

> "Long"
"Long"

> "Dışa aktarma tamamlandı: dosya İndirilenler klasöründe"
"Export complete: the file is in the Downloads folder"

> "UntilDismissed"
"UntilDismissed"

> "Güncelleme indirildi: yeniden başlatınca kurulacak"
"Update downloaded: it will be installed on restart"

> "Short, kapatma düğmesiyle"
"Short, with a close button"

> "Dosya çöp kutusuna taşındı"
"File moved to the bin"

> "Üç dosya yükle"
"Upload three files"

> "Rapor.pdf"
"Report.pdf"

> "Bütçe.xlsx"
"Budget.xlsx"

> "Sunum.pptx"
"Slides.pptx"

> "$file yüklendi"
"$file uploaded"

> "Kalanlardan vazgeç"
"Cancel the rest"

> "Bağlantıyı kes"
"Go offline"

> "Çevrimdışısın: değişiklikler bağlantı gelince eşitlenecek"
"You're offline: changes will sync when the connection is back"

> "Bağlantı geldi"
"Back online"

> "Yedeklemeyi bitir"
"Finish the backup"

> "Yedekleme tamamlandı"
"Backup complete"

> "Bu kutuda göster"
"Show in this box"

> "Kutunun kendi snackbar'ı"
"The box's own snackbar"

> "Kutuda: ${it.message}"
"In the box: ${it.message}"

> "Kutuda snackbar yok"
"No snackbar in the box"

> "Kaldır"
"Remove"

> "Uygulamanın kendi renginde"
"In the app's own colour"

> "Açıkken snackbar'lar tonlarının değil, sunucularına verilen rengin dolgusuyla çizilir"
"When on, snackbars are filled with the colour given to their host, not with their tone's"

> "Yeni sürüm hazır"
"A new version is ready"

> "Güncelle"
"Update"

> "Mobil veride senkronizasyon duraklar"
"Sync pauses on mobile data"

> "Değişiklikler kaydedildi"
"Changes saved"

> "Depolama alanı dolmak üzere"
"Storage is almost full"

> "Yönet"
"Manage"

> "Yükleme başarısız oldu"
"Upload failed"

> "Tekrar dene"
"Retry"

> "Üst"
"Top"

> "Alt baş"
"Bottom start"

> "Alt orta"
"Bottom centre"

> "Alt son"
"Bottom end"

> Tonlar
Tones

> Snackbar'ın altı tonu: her düğme uygulamanın kuyruğundan o tonda bir snackbar ister. `tone` temanın bir rolünün rengini, anlam taşıyan dört tonda bir ikonu ve duyuruluşu seçer: `Danger` TalkBack'in o an okuduğunu keser, ötekiler kesmeden duyurulur. Snackbar her tonda dolu çizilir: rolün soluk `container`'ı ile değil, `color` ve `onColor`'ı ile.
The snackbar's six tones: each button asks the app's queue for a snackbar in that tone. `tone` picks the colour of one of the theme's roles, an icon in the four semantic tones, and how the snackbar is announced: `Danger` interrupts what TalkBack is saying, and the others are announced without interrupting. A snackbar is filled in every tone: from the role's `color` and `onColor`, not its pale `container`.

> Eylemli olanlar eylem yapılana ya da kapatılana kadar kalır, eylemsizler dört saniyede kendiliğinden gider. Art arda basılan düğmelerin snackbar'ları sırayla, teker teker gelir. Her birinin nasıl gittiği düğmelerin altına yazılır.
Those with an action stay until the action is taken or they are closed; those without one leave by themselves after four seconds. The snackbars of buttons pressed one after another come in turn, one at a time. How each one left is written under the buttons.

> Eylem ve sonucu
An action and its result

> `actionLabel` snackbar'a tek bir eylem koyar. `show`, snackbar gidince nasıl gittiğini döndürür: eyleme basıldıysa `SnackbarResult.ActionPerformed`; süresi dolduysa, kapatıldıysa ya da uygulama onu kaldırdıysa `Dismissed`. "Geri al"a basılınca konuşma gelen kutusuna döner.
`actionLabel` gives the snackbar a single action. Once the snackbar has left, `show` returns how it left: `SnackbarResult.ActionPerformed` if the action was pressed; `Dismissed` if its time ran out, it was closed or the app dismissed it. Pressing "Undo" puts the conversation back in the inbox.

> Eylemli snackbar kendiliğinden gitmez: birkaç saniye, bazı kullanıcıların eyleme ulaşmasına yetmez. Varsayılan süresi bu yüzden `UntilDismissed`'dır ve bir kapatma düğmesi taşır.
A snackbar with an action does not leave by itself: a few seconds are not enough for some users to reach the action. That is why its default duration is `UntilDismissed`, and it has a close button.

> Süre ve kapatma düğmesi
Duration and close button

> `duration`, kimse bir şey yapmadığında snackbar'ın ne kadar kalacağını söyler: `Short` dört, `Long` on saniye; `UntilDismissed` kapatılana kadar. Erişilebilirlik ayarlarındaki "İşlem yapma süresi", daha çok zamana ihtiyacı olan kullanıcı için süreyi uzatır. Kapatılana kadar kalan snackbar bir kapatma düğmesi taşır; `closeButton = true` onu kısa bir snackbar'a da koyar.
`duration` says how long the snackbar stays when nobody acts on it: `Short` is four seconds, `Long` ten; `UntilDismissed` is until it is closed. "Time to take action" in the accessibility settings makes it longer for a user who needs more time. A snackbar that stays until it is closed has a close button; `closeButton = true` puts one on a short snackbar too.

> Snackbar'ı yana doğru sürüklemeye başla ve bırakma: süre bekler, bırakınca baştan başlar. Klavye odağı içindeyken de bekler. Snackbar'ı yana kaydırıp bırakmak onu süresini beklemeden gönderir.
Start dragging the snackbar sideways and do not let go: its time waits, and starts again once you let go. It waits while the keyboard's focus is inside it too. Swiping the snackbar sideways and letting go sends it away without waiting for its time.

> Sırayla gelen snackbar'lar
Snackbars that come in turn

> Üç snackbar art arda istenir; ekrana istendikleri sırayla, teker teker gelirler. `show` kendi sırası gelene kadar askıda bekler. Sırayı uygulamanın tek kuyruğu tutar: başka bir örneğin istediği snackbar da aynı sıraya girer.
Three snackbars are asked for one after another; they come on screen in the order they were asked for, one at a time. `show` suspends until its own turn comes. The app's single queue keeps the order: a snackbar that another example asks for waits in the same line.

> "Kalanlardan vazgeç" bu örneğin coroutine'lerini iptal eder: `show`'u çağıran coroutine iptal edilince ekrandaki snackbar gider, sırası gelmemiş olanlar hiç gösterilmez.
"Cancel the rest" cancels this example's coroutines: when the coroutine that called `show` is cancelled, the snackbar on screen leaves, and those whose turn has not come are never shown.

> Uygulamanın kaldırdığı snackbar
A snackbar the app dismisses

> Kimi snackbar'ı kullanıcı değil uygulama kaldırır: bağlantı geri geldiğinde "Çevrimdışısın" demenin anlamı kalmaz. `PantrixSnackbarState.current` ekrandaki snackbar'dır, yoksa null; `dismiss()` onu götürür ve `show`, `SnackbarResult.Dismissed` döndürür. "Bağlantı geldi" yalnızca bu örneğin snackbar'ı ekrandayken açıktır.
Some snackbars are dismissed by the app, not the user: once the connection is back there is no point in saying "You're offline". `PantrixSnackbarState.current` is the snackbar on screen, or null; `dismiss()` takes it away, and `show` returns `SnackbarResult.Dismissed`. "Back online" is enabled only while this example's snackbar is on screen.

> Bu snackbar kapatılana kadar kalır ve kapatma düğmesi yoktur (`closeButton = false`); yana kaydırmak onu yine de gönderir.
This snackbar stays until it is dismissed and has no close button (`closeButton = false`); swiping it sideways still sends it away.

> Sunucuya verilen renk
A colour given to the host

> Renk snackbar'a değil, onu gösteren sunucuya verilir: `PantrixSnackbarHost(state, colors = SnackbarColors(container = …, content = …))`. Uygulamanın sunucusu kökte durduğu için anahtarın durumu da oradadır, uygulamanın ayarlarında; sunucu ona bakar. Açıkken her snackbar aynı dolguyla çizilir; ikonu ve nasıl duyurulduğu yine tonundan gelir.
The colour is given not to the snackbar but to the host that shows it: `PantrixSnackbarHost(state, colors = SnackbarColors(container = …, content = …))`. The app's host stands at the root, so the switch's state is there too, in the app's settings; the host reads it. While it is on, every snackbar is drawn with the same fill; its icon and the way it is announced still come from its tone.

> Anahtarı çevir, sonra buradan ya da "Tonlar"dan bir snackbar iste. Anahtar, snackbar'ın çıktığı kenardan uzak uçta durur: snackbar altta çıktığı için düğmenin üstünde; üstte çıkan bir sunucuda düğmenin altında olurdu.
Flip the switch, then ask for a snackbar from here or from "Tones". The switch stands at the end away from the edge the snackbar appears at: above the button, as the snackbar appears at the bottom; in a host that shows it at the top it would be below the button.

> Kendi sunucusu: yer, stil ve renk
A host of its own: placement, style and colour

> Sunucu çoğunlukla uygulamanın kökünde tek bir tanedir. Burada, parametrelerinin ne yaptığını göstermek için, bir kutunun içinde kendi kuyruğuyla ikinci bir sunucu var: `rememberPantrixSnackbarState` kuyruğu verir, `PantrixSnackbarHost` onu gösterir. Sunucu kutunun son çocuğudur: verilen yeri doldurur ve içeriğin üstünde durur.
There is usually a single host, at the root of the app. Here, to show what its parameters do, there is a second host in a box, with a queue of its own: `rememberPantrixSnackbarState` gives the queue, and `PantrixSnackbarHost` shows it. The host is the box's last child: it fills the space it is given and stands above the content.

> `style` yeri ve geometriyi değiştirir: `placement` dört yerden birini seçer, `maxWidth` snackbar'ı 320dp'de tutar. Dar bir kutuda snackbar kutuyu doldurur; baş, orta ve son yalnızca geniş bir kutuda, bir tablette ayrılır. `colors` bu sunucunun her snackbar'ını boyar: dolgu uygulamanın kendi moru, ikon yine tonun.
`style` changes the placement and the geometry: `placement` picks one of four places, and `maxWidth` keeps the snackbar to 320dp. In a narrow box the snackbar fills the box; start, centre and end only differ in a wide one, on a tablet. `colors` paints every snackbar of this host: the fill is the app's own purple, and the icon is still the tone's.

> Sunucu pencerenin güvenli alanının içinde kalır. Bu kutu pencerenin ortasında durduğu için o payları kendisi tüketir (`consumeWindowInsets`); kökteki bir sunucuda buna gerek yoktur.
The host stays inside the window's safe area. This box stands in the middle of the window, so it consumes those insets itself (`consumeWindowInsets`); a host at the root does not need to.

> Kuyruğun gösterdiği snackbar `current`'tır (`SnackbarData`): kutunun altındaki satır mesajını yazar ve "Kaldır" onu `dismiss()` ile kapatır, süresini beklemeden.
The snackbar the queue shows is its `current` (`SnackbarData`): the line under the box writes its message, and "Remove" closes it with `dismiss()`, without waiting out its time.

> Uygulamanın az önce yaptığı bir şeyi söyleyen kısa bir mesaj: "Konuşma arşivlendi", "Değişiklikler kaydedildi". En fazla bir eylemi vardır, odağı almaz ve uygulamayı durdurmaz.
A short message about something the app has just done: "Conversation archived", "Changes saved". It has at most one action, never takes focus and never blocks the app.

> Bir snackbar çizilmez, istenir: `PantrixSnackbarState.show` onu kuyruğa koyar, bir `PantrixSnackbarHost` da sırası gelince ekrana getirir. Sunucu çoğunlukla uygulamanın kökünde tek bir tanedir; kuyruğu verilen `PantrixScaffold` onu kendisi kurar ve kuyruğu içindeki her ekrana `LocalPantrixSnackbars` ile verir.
A snackbar is not drawn, it is asked for: `PantrixSnackbarState.show` puts it in the queue, and a `PantrixSnackbarHost` puts it on screen when its turn comes. There is usually a single host, at the root of the app; a `PantrixScaffold` that is given the queue sets the host up itself, and provides the queue to every screen inside it through `LocalPantrixSnackbars`.

> **Sırayla, teker teker.** Ekranda tek bir snackbar olur; ötekiler istendikleri sırayla bekler. `show` askıda bekleyen bir fonksiyondur: snackbar gidince, nasıl gittiğini döndürür.
**In turn, one at a time.** One snackbar is on screen at a time; the others wait in the order they were asked for. `show` is a suspending function: once the snackbar has left, it returns how it left.

> **Bir eylem.** `actionLabel` snackbar'a tek bir eylem koyar: "Geri al". Sonuç, eyleme basıldıysa `SnackbarResult.ActionPerformed`, değilse `Dismissed` olur.
**One action.** `actionLabel` gives the snackbar a single action: "Undo". The result is `SnackbarResult.ActionPerformed` if the action was pressed, and `Dismissed` if not.

> **Süre.** Eylemsiz snackbar dört saniyede gider (`Short`); `Long` on saniyedir. Eylemli olan, eylem yapılana ya da kapatılana kadar kalır (`UntilDismissed`) ve bir kapatma düğmesi taşır. Sürüklenirken, odak içindeyken ve bir fare üstündeyken süre bekler, sonra baştan başlar. Erişilebilirlik ayarlarındaki "İşlem yapma süresi" süreyi uzatır.
**Duration.** A snackbar without an action leaves after four seconds (`Short`); `Long` is ten. One with an action stays until the action is taken or it is closed (`UntilDismissed`), and has a close button. The time waits while it is dragged, while the focus is inside it and while a mouse is over it, and then starts again. "Time to take action" in the accessibility settings makes it longer.

> **Altı ton.** `tone` rengi, ikonu ve duyuruluşu birlikte seçer. Anlam taşıyan dört tonun (`Info`, `Success`, `Warning`, `Danger`) ikonu vardır; `Primary` ve varsayılan `Neutral` ikonsuzdur.
**Six tones.** `tone` picks the colour, the icon and the way it is announced together. The four semantic tones (`Info`, `Success`, `Warning`, `Danger`) have an icon; `Primary` and the default, `Neutral`, have none.

> **Gitmenin yolları.** Süresi dolar, eylemine ya da kapatma düğmesine basılır, yana kaydırılır, odak içindeyken Escape'e basılır, TalkBack'in kapatma eylemi kullanılır ya da uygulama onu kaldırır (`SnackbarData.dismiss`).
**Ways to leave.** Its time runs out, its action or its close button is pressed, it is swiped sideways, Escape is pressed with the focus inside it, TalkBack's dismiss action is used, or the app dismisses it (`SnackbarData.dismiss`).

> **Yeri.** Alt kenarın ortasında çıkar: `SnackbarStyle.placement`. Pencerenin güvenli alanının içinde, gezinme çubuğunun ve ekran klavyesinin üstünde kalır.
**Its place.** It appears in the middle of the bottom edge: `SnackbarStyle.placement`. It stays inside the window's safe area, above the navigation bar and the on-screen keyboard.

> **Renk sunucunundur.** `SnackbarColors` snackbar'a değil sunucuya verilir ve o sunucunun her snackbar'ını boyar; ikon ve duyuruluş yine tondan gelir.
**The colour is the host's.** `SnackbarColors` is given to the host, not to the snackbar, and paints every snackbar of that host; the icon and the way it is announced still come from the tone.

> **Ekran okuyucu.** Snackbar, okunanı kesmeden duyurulur; yalnızca `Danger` tonu araya girer.
**Screen reader.** A snackbar is announced without interrupting what is being read; only the `Danger` tone interrupts.

> **Dialog ve sheet'in altında.** Snackbar uygulamanındır: sunucunun üstüne açılan bir dialog ya da sheet onu örter.
**Under a dialog and a sheet.** A snackbar belongs to the app: a dialog or a sheet opened over the host covers it.

# components/container/tabletop/TabletopLayout.kt

> Content and its controls: halves at a fold laid on a table, the controls below or over it flat.
İçerik ve kontrolleri: masaya konmuş bir katlanmanın yarılarında, düz durunca kontroller altında ya da üstünde.

> foldable, tabletop posture, half folded, flex mode, laptop posture
katlanabilir, masa duruşu, yarı katlı, esnek kip, dizüstü duruşu

> Content that is looked at and the controls that are touched, laid out for how a foldable is held: on a table, half open with the fold lying across, the content fills the half above the fold and the controls the half below, where the hands are; held like a book, the two stand at each side of the fold; and on a screen that does not fold, the controls are below the content or over it, as `flatControls` says. A video and its player's buttons, a video call and its buttons, a camera's view and its shutter.
Bakılan bir içerik ve dokunulan denetimler, bir katlanabilirin nasıl tutulduğuna göre yerleştirilir: bir masada, menteşe yatay ve yarı açıkken içerik kat yerinin üstündeki yarıyı, denetimler ellerin olduğu alttaki yarıyı doldurur; kitap gibi tutulunca ikisi kat yerinin iki yanında durur; katlanmayan bir ekranda denetimler, `flatControls`'ın dediği gibi içeriğin altında ya da üstündedir. Bir video ve oynatıcısının düğmeleri, görüntülü bir görüşme ve düğmeleri, bir kameranın görüntüsü ve deklanşörü.

> **Its own room.** The layout looks for the fold where it crosses its own room, not the window: a layout that lies wholly on one side of the fold is laid out flat.
**Kendi yeri.** Düzen kat yerini pencerede değil, kendi yerini kestiği yerde arar: tamamen kat yerinin bir yanında kalan bir düzen düz yerleşir.

> **The fold's strip.** On a table and like a book, nothing is laid on the strip the fold covers, a hinge's width between two screens, and a strip in the middle of the room leaves both halves as large as each other.
**Kat yerinin şeridi.** Masada ve kitap gibi tutulunca kat yerinin örttüğü şeride, iki ekran arasında bir menteşe genişliğine, hiçbir şey konmaz; yerin ortasındaki bir şerit iki yarıyı eşit bırakır.

> **Kept state.** The two parts stay where they are in the composition as the posture changes, at once and with no motion: a video goes on playing, and what the controls remember is kept.
**Korunan durum.** Duruş değişirken iki parça kompozisyonda yerinde kalır, bir anda ve hareketsiz: bir video oynamayı sürdürür, denetimlerin hatırladığı korunur.

> **Each part a window.** What a part holds is told the part's room as its window: `PantrixTheme.window`, its classes and `PantrixTheme.layout` answer for the part. The posture stays the window's.
**Her parça bir pencere.** Bir parçanın içindekine o parçanın yeri pencere olarak söylenir: `PantrixTheme.window`, sınıfları ve `PantrixTheme.layout` parçaya göre cevap verir. Duruş pencerenin kalır.

> **TalkBack.** Each part is read as one group, the content first and the controls after it.
**TalkBack.** Her parça bir grup olarak okunur: önce içerik, sonra denetimler.

> **Reading direction.** Held like a book, the content is at the start of the fold: on the right where the language is read from right to left.
**Okuma yönü.** Kitap gibi tutulunca içerik kat yerinin başındadır: sağdan sola okunan bir dilde sağında.

> **Automation.** The layout is tagged `TabletopLayout_<tagKey>`, its parts `TabletopContent_<tagKey>` and `TabletopControls_<tagKey>`.
**Otomasyon.** Düzenin etiketi `TabletopLayout_<tagKey>`, parçalarınki `TabletopContent_<tagKey>` ve `TabletopControls_<tagKey>`'dir.

> The layout takes the room it is given, which is to be bounded both ways: `Modifier.fillMaxSize()` on a screen.
Düzen kendisine verilen yeri alır; bu yer iki yönde de sınırlı olmalıdır: bir ekranda `Modifier.fillMaxSize()`.

> what is looked at: a video, the people of a call, a camera's view.
bakılan: bir video, bir görüşmenin kişileri, bir kameranın görüntüsü.

> what is touched: a player's buttons and its progress, a call's buttons, a shutter.
dokunulan: bir oynatıcının düğmeleri ve ilerleyişi, bir görüşmenin düğmeleri, bir deklanşör.

> the room the two parts have.
iki parçanın yeri.

> where the controls are while no fold divides the room.
hiçbir kat yeri yeri bölmüyorken denetimlerin nerede olduğu.

> the key of the layout's automation tags.
düzenin otomasyon etiketlerinin anahtarı.

> What both parts of a `PantrixTabletopLayout` are told of the layout they are in.
Bir `PantrixTabletopLayout`'un iki parçasına içinde durdukları düzen hakkında söylenen.

> How the layout lays its parts out: controls drawn larger on a table, where they have half the screen, or a video that knows the controls are over it.
Düzenin parçalarını nasıl yerleştirdiği: ekranın yarısı onların olduğu için masada daha büyük çizilen denetimler, ya da denetimlerin üstünde durduğunu bilen bir video.

> How a `PantrixTabletopLayout` lays out its two parts, as the fold of its room has it.
Bir `PantrixTabletopLayout`'un, yerinin kat yeri neyse ona göre iki parçasını nasıl yerleştirdiği.

> No fold divides the room: the controls are below the content, or over it.
Hiçbir kat yeri yeri bölmüyor: denetimler içeriğin altında ya da üstünde.

> A foldable laid on a table: the content fills the half above the fold, the controls the half below.
Masaya konmuş bir katlanabilir: içerik kat yerinin üstündeki yarıyı, denetimler alttaki yarıyı doldurur.

> A foldable held like a book: the content at the start of the fold, the controls past it.
Kitap gibi tutulan bir katlanabilir: içerik kat yerinin başında, denetimler öbür yanında.

> Where a `PantrixTabletopLayout`'s controls are while no fold divides its room.
Hiçbir kat yeri yerini bölmüyorken bir `PantrixTabletopLayout`'un denetimlerinin nerede olduğu.

> Under the content, as tall as they are: the content takes the rest of the room.
İçeriğin altında, kendi yüksekliklerinde: içerik yerin geri kalanını alır.

> Over the content, at its bottom, as tall as they are: the content takes the whole room, as a video's does.
İçeriğin üstünde, altında, kendi yüksekliklerinde: içerik bir videonunki gibi bütün yeri alır.

# components/overlay/sheet/Sheet.kt

> A panel for a short task over the app: along the bottom edge, where a drag moves it, or along the end edge as a side sheet; modal until it closes.
Uygulamanın üstünde kısa bir iş için panel: alt kenar boyunca, bir sürüklemenin taşıdığı, ya da yan sheet olarak son kenar boyunca; kapanana kadar modal.

> bottom sheet, side sheet, drawer, action sheet, modal panel, half sheet
alt sheet, alt panel, yan panel, çekmece, eylem paneli, yarım panel

> A panel over the app for a short task that belongs to the current screen: choosing how to sort, where to share, a field or two, a list to pick from, the details of what was pressed.
O anki ekrana ait kısa bir iş için uygulamanın üstüne açılan panel: nasıl sıralanacağını, nerede paylaşılacağını seçmek, bir iki alan, içinden seçilecek bir liste, basılan şeyin ayrıntıları.

> It lies along the `edge` it is given. Along the bottom edge it is as wide as the window up to the style's `maxWidth` and as tall as what it holds, and a drag moves it. Along the end edge it is a side sheet: as tall as the window and the style's `sideWidth` wide, with a button to close it, and a drag towards the edge closes it. It is modal either way: nothing behind it takes a click, Tab never leaves it, and TalkBack stays inside it. It is shown while `visible` is true and enters and leaves with the theme's motion; it never hides itself. Back, Escape, a click on the scrim, a drag towards its edge and the side sheet's close button call `onDismissRequest` unless `dismissible` is false, and so does a screen reader's dismiss action on a full-screen sheet, which can cover the scrim.
`edge` ile verilen kenar boyunca durur. Alt kenarda pencere kadar, en çok da stilin `maxWidth`'i kadar geniştir, içeriği kadar yüksektir ve sürüklenince hareket eder. Son kenarda bir yan sheet'tir: pencere kadar yüksek, stilin `sideWidth`'i kadar geniştir, bir kapatma düğmesi vardır ve kenara doğru sürüklemek onu kapatır. İkisinde de modaldır: arkasındaki hiçbir şeye basılamaz, Tab içinden çıkmaz, TalkBack de içinde kalır. `visible` true olduğu sürece gösterilir, temanın hareketiyle girer ve çıkar; kendini hiçbir zaman gizlemez. Geri tuşu, Escape, scrim'e basmak, kenarına doğru sürüklemek ve yan sheet'in kapatma düğmesi, `dismissible` false olmadıkça `onDismissRequest`'i çağırır. Scrim'i örtebilen tam ekran bir sheet'te ekran okuyucunun kapatma eylemi de onu çağırır.

> The content spans the sheet's width, so the rows of a list reach its edges; give a form its own horizontal padding. It scrolls under the title when the sheet is too short for it. A long list belongs in a `LazyColumn`, with `scrollContent` off.
İçerik sheet'in genişliğine yayılır, bu yüzden bir listenin satırları sheet'in kenarlarına kadar uzanır; bir forma ise yatay iç boşluğu ayrıca verilir. Sheet'e sığmayan içerik başlığın altında kayar. Uzun bir liste bir `LazyColumn`'a konur, `scrollContent` da false yapılır.

> **Close it to see it leave.** A sheet that has closed composes nothing, so leaving it in the tree with `visible = false` is free, and it leaves with the theme's motion. An open one that is taken out of the composition is gone without it, and that is all it costs: its window closes with it.
**Çıkışı görünsün diye kapatılır.** Kapanmış bir sheet hiçbir şey kurmaz: onu ağaçta `visible = false` ile bırakmak hiçbir şeye mal olmaz ve sheet temanın hareketiyle çıkar. Açıkken kompozisyondan çıkarılan sheet ise bu hareket olmadan gider, bütün bedeli de budur: penceresi de onunla birlikte kapanır.

> whether the sheet is shown. It enters and leaves with the theme's motion.
Sheet'in gösterilip gösterilmediği. Temanın hareketiyle girer ve çıkar.

> called for back, Escape, a click on the scrim, a drag towards the edge and the side sheet's close button while `dismissible`. The sheet stays until `visible` is false.
`dismissible` true iken geri tuşu, Escape, scrim'e basmak, kenara doğru sürüklemek ve yan sheet'in kapatma düğmesi için çağrılır. Sheet, `visible` false olana kadar kalır.

> applied to the sheet itself. The strip of scrim kept clear beside it is no part of it.
Sheet'in kendisine uygulanır. Yanında açık bırakılan scrim şeridi sheet'in parçası değildir.

> what the sheet is for, as a short label: "Sort by". It is announced when the sheet appears and is its heading. Null or blank for none: no line is kept for it, the content starts under the handle, and a screen reader announces no name when the sheet appears. A side sheet's close button still stands at its top.
Sheet'in ne için olduğu, kısa bir etiket olarak: "Sırala". Sheet açılınca duyurulur ve onun başlığıdır. Olmayacaksa null ya da boş: ona satır ayrılmaz, içerik tutamağın altından başlar ve sheet açılınca ekran okuyucu bir ad duyurmaz. Yan sheet'in kapatma düğmesi yine üstünde durur.

> the edge of the window the sheet lies along: the bottom, the end, the start, or by the window's width (`SheetEdge.Adaptive`), full screen from the bottom in a narrow one. `halfOpen`, `fullScreen`, `coverStatusBar` and `overscrollMovesSheet` count for an adaptive sheet where it comes from the bottom.
sheet'in pencerenin hangi kenarı boyunca durduğu: alt, son, baş ya da pencerenin genişliğine göre (`SheetEdge.Adaptive`), dar bir pencerede alttan tam ekran. `halfOpen`, `fullScreen`, `coverStatusBar` ve `overscrollMovesSheet` uyarlanır bir sheet'te alttan geldiğinde sayılır.

> whether back, Escape, a click on the scrim, a drag towards the edge, the side sheet's close button and a screen reader's dismiss action ask to close. Turn it off only when a control in `content` must close the sheet.
Geri tuşunun, Escape'in, scrim'e basmanın, kenara doğru sürüklemenin, yan sheet'in kapatma düğmesinin ve ekran okuyucunun kapatma eyleminin kapanmayı isteyip istemediği. Yalnızca sheet'i `content` içindeki bir kontrolün kapatması gerektiğinde false yapılır.

> whether the sheet first opens half open, its top at the middle of the window, when what it holds is taller than that. A drag up opens it fully, and so does focus moving into it; a drag down from half open closes it. Along the bottom edge only.
İçeriği pencerenin yarısından uzun olan sheet'in önce yarım açılıp açılmadığı; yarım açıkken üstü pencerenin ortasındadır. Yukarı sürüklemek de odağın içine girmesi de onu tam açar, yarım açıkken aşağı sürüklemek ise kapatır. Yalnızca alt kenarda.

> whether the fully open sheet is as tall as the window under the status bar however short its content, with no scrim above it. Like every sheet along the bottom edge it reaches the window's bottom edge, under the system's navigation bar, and keeps what it holds above that bar. Along the bottom edge only.
Tam açık sheet'in, içeriği ne kadar kısa olursa olsun, üstünde scrim kalmadan pencerenin durum çubuğunun altında kalan yeri kadar yüksek olup olmadığı. Alt kenardaki her sheet gibi pencerenin alt kenarına, sistemin gezinme çubuğunun altına kadar iner ve içindekileri o çubuğun üstünde tutar. Yalnızca alt kenarda.

> whether a `fullScreen` sheet reaches under the status bar too, fully open as tall as the whole window. Its top corners square off as it slides under the bar, its handle and title stay below the bar, and the bar's icons turn to read against the sheet where it is as wide as the window. Along the bottom edge and with `fullScreen` only.
`fullScreen` olan bir sheet'in durum çubuğunun altına da uzanıp uzanmadığı: o zaman tam açıkken pencerenin tamamı kadar yüksektir. Çubuğun altına girerken üst köşeleri düzleşir, tutamağı ve başlığı çubuğun altında kalır; sheet'in pencere kadar geniş olduğu yerde çubuğun ikonları sheet'in üstünde okunacak renge döner. Yalnızca alt kenarda ve `fullScreen` ile.

> whether a drag down on content that is already at its top goes on to move the sheet down: to half open, then closed. Turn it off for a list that should only scroll; the handle and the title still drag the sheet, and a drag up on the content still opens a half-open sheet. Along the bottom edge only.
Zaten başında olan içeriği aşağı sürüklemenin, devam edip sheet'i de aşağı indirip indirmediği: önce yarım açık hâle, sonra kapalı hâle. Yalnızca kayması gereken bir liste için false yapılır; tutamak ve başlık sheet'i yine sürükler, içeriği yukarı sürüklemek de yarım açık sheet'i yine açar. Yalnızca alt kenarda.

> whether the sheet puts `content` in a scroll area under the title. Turn it off for content that scrolls itself, such as a `LazyColumn`, which cannot sit in a scroll area: `content` then gets the height left under the title, and its scrolling still opens a half-open sheet and moves the sheet down past its top. Give a `LazyColumn` `Modifier.fillMaxWidth()`: a list is only as wide as the rows on screen, and a drag beside them would not scroll it.
Sheet'in `content`'i başlığın altında bir kaydırma alanına koyup koymadığı. Kendi kayan içerik için, örneğin bir kaydırma alanının içinde duramayan bir `LazyColumn` için false yapılır. O zaman `content` başlığın altında kalan yüksekliği alır; kayması yarım açık sheet'i yine açar, başına geldikten sonra da sheet'i aşağı indirir. Bir `LazyColumn`'a `Modifier.fillMaxWidth()` verilir: liste yalnızca ekrandaki satırları kadar geniştir ve satırların yanından sürüklemek onu kaydırmazdı.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this call's own colours. Only the ones it sets change; the rest stay the theme's.
Bu çağrının kendi renkleri. Yalnızca verdikleri değişir, gerisi temanınki kalır.

> a locale-independent key for automation: the sheet's tag is `Sheet_<tagKey>`, on the sheet as it is drawn, and the side sheet's close button is `SheetClose_<tagKey>`.
Otomasyon için dilden bağımsız bir anahtar: sheet'in etiketi `Sheet_<tagKey>`'dir ve çizildiği hâliyle sheet'in üstünde durur, yan sheet'in kapatma düğmesininki `SheetClose_<tagKey>`'dir.

> what the sheet holds, under the title.
Sheet'in, başlığın altındaki içeriği.

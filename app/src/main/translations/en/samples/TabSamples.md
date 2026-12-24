# samples/TabSamples.kt

> Bir profilin görünümleri
Views of a profile

> En yalın hâli: satırın genişliğini eşit paylaşan üç sekme ve altında seçilen görünüm. Seçili sekmenin sırası ekranın durumudur; `rememberSaveable` ile tutulur ve ekran dönünce kaybolmaz.
At its plainest: three tabs that share the row's width equally, and the selected view below them. The selected tab's index is the screen's state; it is kept with `rememberSaveable`, and is not lost when the screen rotates.

> Görünümü sekmeler çizmez: altındaki metin burada, `when` ile seçilir. Varsayılan işaret seçili sekmenin altındaki çizgidir.
The tabs do not draw the view: the text below them is chosen here, with `when`. The default indicator is the line under the selected tab.

> "Genel"
"General"

> "Güvenlik"
"Security"

> "Bildirimler"
"Notifications"

> "Ad, e-posta ve dil"
"Name, email and language"

> "Parola ve iki adımlı doğrulama"
"Password and two-step verification"

> "Hangi bildirimlerin geleceği"
"Which notifications you get"

> "Özet"
"Overview"

> "Hareketler"
"Activity"

> "$unseen yeni hareket"
"$unseen new transactions"

> "Ayarlar"
"Settings"

> "Güncelleme var"
"Update available"

> "Hesabın özeti: bakiye ve son hareketler"
"Account overview: balance and recent transactions"

> "Son otuz günün hareketleri"
"Transactions of the last thirty days"

> "Bildirimler, dil ve gizlilik"
"Notifications, language and privacy"

> "Underline"
"Underline"

> "Top"
"Top"

> "Pill"
"Pill"

> "None"
"None"

> "Fotoğraflar"
"Photos"

> "Videolar"
"Videos"

> "Belgeler"
"Documents"

> "248 fotoğraf"
"248 photos"

> "12 video"
"12 videos"

> "37 belge"
"37 documents"

> "Akış"
"Feed"

> "Keşfet"
"Explore"

> "Kayıtlar"
"Saved"

> "Arama sonuçlarını aç"
"Open search results"

> "Arama sonuçları açık: hiçbir sekme seçili değil"
"Search results are open: no tab is selected"

> "Bir sekmenin görünümü açık"
"A tab's view is open"

> "Bekleyen"
"Pending"

> "2 bekleyen sipariş"
"2 pending orders"

> "Kargoda"
"Shipped"

> "Teslim edildi"
"Delivered"

> "Belge $number"
"Document $number"

> "Yeni belge"
"New document"

> "Gün"
"Day"

> "Hafta"
"Week"

> "Ay"
"Month"

> "Gelen kutusu"
"Inbox"

> "99'dan fazla okunmamış ileti"
"More than 99 unread messages"

> "Yıldızlı"
"Starred"

> "142 yıldızlı ileti"
"142 starred messages"

> "Günlük"
"Log"

> "884.400 kayıt"
"884,400 entries"

> "Klasörler"
"Folders"

> "Kişiler"
"People"

> "Takvim"
"Calendar"

> "Arama"
"Search"

> "Arşiv"
"Archive"

> "Genel bakış"
"Overview"

> "Geçmiş"
"History"

> "Sohbet"
"Chat"

> "Yeni"
"New"

> "Yayın"
"Live"

> Rozetli sekmeler
Tabs with badges

> `TabItem.badge` etiketin arkasına bir `ItemBadge` koyar: `count` verilirse bir sayı, verilmezse bir nokta. "Hareketler" sekmesi görülmemiş hareketlerin sayısını gösterir; sekme açılınca sayı sıfırlanır ve rozet kalkar. "Ayarlar"daki nokta bekleyen bir güncellemeyi söyler.
`TabItem.badge` puts a `ItemBadge` after the label: a number where `count` is given, a dot where it is not. The "Activity" tab shows the number of unseen transactions; when the tab is opened the number goes to zero and the badge goes away. The dot on "Settings" says an update is waiting.

> TalkBack rozetin `contentDescription`'ını sekmenin adından sonra okur: "Hareketler, 3 yeni hareket". Tek başına bir sayı neyi saydığını söylemez; bu yüzden açıklamanın varsayılanı yoktur, null vermek bir karardır.
TalkBack reads the badge's `contentDescription` after the tab's name: "Activity, 3 new transactions". A number alone says nothing of what it counts; that is why the description has no default, and giving null is a decision.

> Seçili sekmenin işareti
The selected tab's indicator

> Seçili sekmeyi neyin işaretlediğini stil söyler: `TabsStyle(indicator = ...)`. Dört satır aynı seçimi gösterir ve her birinin üstünde işaretinin adı yazar; birinde başka bir sekmeye bas, dördü birlikte değişir.
The style says what marks the selected tab: `TabsStyle(indicator = ...)`. The four rows show the same selection, each with the name of its indicator written above it; press another tab in one of them, and all four change together.

> `Underline` varsayılandır: seçili sekmenin alt kenarında bir çizgi. `Top` aynı çizgiyi üst kenara koyar, değiştirdiği içeriğin altında duran bir satır için. `Pill` seçili sekmenin arkasına `primary` rolünün soluk dolgusunda bir hap koyar ve satırın altındaki ince çizgiyi çizmez: bir segment düğmesine benzer, burada bir grafiğin dönemini seçer. `None` işaret çizmez; seçili sekmeyi yalnızca rengi söyler.
`Underline` is the default: a line along the selected tab's bottom edge. `Top` puts the same line along the top edge, for a row that sits below what it switches. `Pill` puts a pill in the primary role's pale fill behind the selected tab, and does not draw the hairline under the row: it looks like a segment button, and here it picks a chart's period. `None` draws no indicator; the selected tab is marked by its colour alone.

> Yana kayan, ikonlu kategoriler
Categories with icons in a row that scrolls

> Satıra sığmayacak kadar çok kategori, her biri ikonuyla. `scrollable = true` ile her sekme etiketi kadar geniştir ve satır yana kayar. Seçilen sekme satırın ortasına gelir, böylece iki yanındaki sekmeler de görünür ve basılır.
More categories than the row has room for, each with its icon. With `scrollable = true` each tab is as wide as its label and the row scrolls sideways. The selected tab comes to the middle of the row, so that the tabs on both sides of it can be seen and pressed.

> "Gelen kutusu"ndaki sayı yazılan en büyük sayıyı aşar: "99+". "Yıldızlı"nın rozeti `maxCount = 999` ile yüzlerce iletiyi tam yazar: "142". "Günlük"ün rozeti `compact = true` ile sayıyı bir kartın rakamı gibi binlerle kısaltır, temanın dilinde: İngilizcede "884.4K", Türkçede "884,4 B". Sayı bir Long da olabilir. Son kategori devre dışıdır: basılamaz ve ok tuşları onu atlar.
The count on "Inbox" is over the largest number that is written: "99+". The badge on "Starred" writes hundreds of messages in full with `maxCount = 999`: "142". The badge on "Log" writes its count short with `compact = true`, by the thousand as a card writes its figure, in the theme's language: "884.4K" in English, "884,4 B" in Turkish. The count may be a Long too. The last category is disabled: it cannot be pressed, and the arrow keys skip it.

> Kaydırılan sayfalarla birlikte
With pages that are swiped

> Seçimi kullanıcı kadar uygulama da değiştirir. Burada seçili sekme bir pager'ın sayfasıdır: sayfayı yana kaydır, işaret yeni sekmeye kayar. Bir sekmeye basıldığında sekmeler yalnızca basılanı bildirir; sayfayı çeviren `onSelect`'teki koddur.
The app changes the selection as much as the user does. Here the selected tab is a pager's page: swipe the page sideways, and the indicator slides to the new tab. When a tab is pressed the tabs only report which one; it is the code in `onSelect` that turns the page.

> Seçili sekme olmadan
With no tab selected

> `selectedIndex` sekmelerin dışında bir sıra olduğunda hiçbir sekme seçili değildir ve işaret çizilmez: uygulama, sekmelerden hiçbirinin görünümü olmayan bir yerdedir. Düğmeye bas: seçim kalkar. Bir sekmeye bas: geri gelir.
When `selectedIndex` is an index outside the tabs, no tab is selected and no indicator is drawn: the app is in a place that is no tab's view. Press the button: the selection goes. Press a tab: it comes back.

> Kendi renkleriyle
In its own colours

> `colors` satıra temanın değil, verilen renkleri verir. İlk satıra seçili sekmenin ve çizginin rengi verildi; seçili olmayanlar ve alttaki ince çizgi temanın renginde kalır. "Bekleyen" sekmesinin rozeti de tonunun değil, kendisine verilen rengin dolgusuyla çizilir.
With `colors` the row takes the colours it is given, not the theme's. The first row is given the colour of the selected tab and of the line; the tabs that are not selected and the hairline below stay in the theme's colours. The badge of the "Pending" tab, too, is filled with the colour it is given and not with its tone's.

> İkinci satır bir hap satırı ve yalnızca hapın dolgusu verildi. O dolgu temanın bir rolünün rengi olduğu için seçili etiketin rengini tema eşleştirir. Hiçbir rolde olmayan bir dolguda `selectedContent` de verilir.
The second row is a row of pills, and only the pill's fill is given. That fill is the colour of one of the theme's roles, so the theme pairs the selected label's colour with it. On a fill no role has, `selectedContent` is given as well.

> Kapatılan sekmeler ve sonlarında bir düğme
Tabs that close, and a button after them

> Belgelerin sekmeleri: her biri `onClose` ile kapatılır, son sekmenin ardındaki "+" (`trailing`) yeni bir belge açar ve onu seçer. Çarpı odak almaz ve ayrıca okunmaz: odaktaki sekme Delete ile, TalkBack'te "Kapat" eylemiyle kapanır. Tek kalan sekmenin çarpısı yoktur. Satırın altında ince çizgi yok: `TabsStyle(dividerWidth = 0.dp)`. Kaydedilmemiş bir belgenin (`unsaved`) çarpısının yerinde bir nokta durur: noktaya basmak da sekmeyi kapatır; bir fare üstüne gelince ya da sekme klavyenin odağındayken nokta çarpıya döner. "Belge 2" ve yeni açılanlar kaydedilmemiştir.
Documents' tabs: each closes by its `onClose`, and the "+" after the last tab (`trailing`) opens a new document and chooses it. The cross takes no focus and is not read apart: the tab that has the focus closes with Delete, and with the "Close" action in TalkBack. The one tab left has no cross. No hairline under the row: `TabsStyle(dividerWidth = 0.dp)`. An unsaved document (`unsaved`) has a dot in its cross's place: a press on the dot closes the tab too; the dot turns into the cross while a mouse is over it or while the tab has the keyboard's focus. "Belge 2" and the ones newly opened are unsaved.

> Etiket kadar alt çizgi
An underline as wide as the label

> Alt çizgi yalnızca etiket kadar (`TabsStyle.indicatorWidth = TabIndicatorWidth.Content`): sekmenin iç boşluğu çizginin dışında kalır. Etiketler stilin yazısıyla yazılır (`labelRole`), seçili olan kalın (`selectedLabelWeight`), ötekiler yarı kalın (`labelWeight`). Sekmelerin iç boşluğu yok, aralarında `gap` kadar boşluk var: ilk etiket satırın kenarından başlar, etiketler 18dp aralıklı durur.
The underline only as wide as the label (`TabsStyle.indicatorWidth = TabIndicatorWidth.Content`): the tab's padding stays outside the line. The labels are set in the style's type (`labelRole`), the selected one in bold (`selectedLabelWeight`), the others in semibold (`labelWeight`). The tabs have no padding and stand `gap` apart: the first label starts at the row's edge, and the labels stand 18dp apart.

> Etiketin yanında bir söz
A word beside the label

> Bir sekme etiketinin yanında kendi içeriğini taşıyabilir: `trailing` etiketin ardından, `leading` ikonun yerinde durur. İçindeki yazı ve ikon, kendi rengi yoksa sekmenin durumunun rengini alır. Burada bir sekmenin yeni olduğunu küçük bir `PantrixTag` söyler, ötekinin başında durumunu gösteren bir nokta var. Ekran okuyucu etiketten sonra yuvadaki sözü de okur.
A tab can carry something of its own beside its label: `trailing` stands after the label, `leading` in the icon's place. A text and an icon in it take the colour of the tab's state where they have none of their own. Here a small `PantrixTag` says that one tab is new, and another has a dot before it that shows its state. A screen reader reads the slot's words after the label.

> Aynı içeriğin görünümleri arasında geçen bir sekme satırı: biri seçilidir ve bir işaret, bir sonraki seçilene kayar.
A row of tabs that switches between views of the same content: one is selected, and an indicator slides to the one selected next.

> Sekmeler yalnızca satırdır; seçilen görünümü uygulama, satırın altında kendisi çizer. Hangi sekmenin seçili olduğu da ekranın durumudur: satıra sırası verilir (`selectedIndex`), kullanıcının seçtiği geri bildirilir (`onSelect`). Satır kendiliğinden bir şey seçmez.
The tabs are only the row; the app draws the selected view itself, below the row. Which tab is selected is the screen's state too: the row is given its index (`selectedIndex`), and reports back the one the user chose (`onSelect`). The row selects nothing by itself.

> **İşaret.** Seçili sekmeyi stilin `indicator`'ı işaretler: altında bir çizgi, üstünde bir çizgi, arkasında bir hap ya da yalnızca rengi. İşaret seçim değişince kayar; hareketin azaltıldığı temada yerine hemen geçer.
**Indicator.** The style's `indicator` marks the selected tab: a line under it, a line over it, a pill behind it, or its colour alone. The indicator slides when the selection changes; in a theme with reduced motion it takes its place at once.

> **Paylaşılan ya da kayan satır.** Sekmeler satırın genişliğini paylaşır. `scrollable` ile her biri etiketi kadar geniştir ve satır yana kayar: seçili sekmede açılır, sonra seçileni ortasına getirir.
**A shared row, or one that scrolls.** The tabs share the row's width. With `scrollable` each is as wide as its label and the row scrolls sideways: it opens on the selected tab, and brings each tab selected after that to its middle.

> **İkon ve rozet.** `TabItem.icon` etiketin önünde, `TabItem.badge` arkasında durur: bir sayı ya da bir nokta. Sekme dar kaldığında kısaltılan etikettir, rozet bütün kalır. Rozet 99'u aşan sayıyı "99+" diye yazar; `ItemBadge.maxCount` bu sınırı yükseltir, `ItemBadge.compact` sayıyı temanın dilinde binlerle kısaltır.
**Icon and badge.** `TabItem.icon` stands before the label and `TabItem.badge` after it: a count or a dot. Where the tab is narrow it is the label that is cut, and the badge stays whole. The badge writes a count over 99 as "99+"; `ItemBadge.maxCount` raises that cap, and `ItemBadge.compact` writes the count short, by the thousand, in the theme's language.

> **Devre dışı sekme.** `enabled`'ı false olan sekmeye basmak bir şey yapmaz, ok tuşları onu atlar ve hangi renk verilirse verilsin temanın devre dışı yazı rengiyle çizilir.
**Disabled tab.** A press does nothing on a tab whose `enabled` is false, the arrow keys skip it, and it is drawn in the theme's disabled text colour whatever colour is given.

> **Klavye.** Takılı bir klavyede satır Tab tuşu için tek bir duraktır, seçili sekmenin üstünde. Ok tuşları sonraki ve önceki sekmeyi seçer, sağdan sola düzende ters yönde; Home ve End ilkini ve sonuncuyu. Bir sekme odaktayken odak seçimle birlikte gider.
**Keyboard.** On a keyboard plugged in the row is one stop for the Tab key, on the selected tab. The arrow keys select the next and the previous tab, the other way round in a right-to-left layout; Home and End the first and the last. While a tab has the focus, the focus goes with the selection.

> **Ekran okuyucu.** Her sekme, seçili olup olmadığını söyleyen bir sekmedir ve hepsi tek bir gruptur. Rozetin açıklaması etiketten sonra, sekmenin parçası olarak okunur.
**Screen reader.** Each tab is a tab that says whether it is selected, and together they are one group. The badge's description is read after the label, as a part of the tab.

> **Ölçüler.** Bir sekme 48dp yüksekliğindedir ve hiçbir zaman dokunma hedefinden alçak olmaz; işaret 3dp kalınlığındadır.
**Sizes.** A tab is 48dp tall and never lower than the touch target; the indicator is 3dp thick.

> **Renk.** Satırın kendi dolgusu yoktur: sayfanın ya da bir yüzeyin üstünde durur. `TabsColors` seçili ve seçili olmayan sekmelerin, işaretin ve alttaki ince çizginin rengini verir.
**Colour.** The row has no fill of its own: it sits on the page or on a surface. `TabsColors` gives the colours of the selected tab and of the others, of the indicator, and of the hairline below.

> **Kapatılan sekme.** `TabItem.onClose` verilen sekmenin sonunda bir çarpı durur; Delete tuşu ve TalkBack'in "Kapat" eylemi de onu kapatır. `trailing` son sekmenin hemen ardına bir düğme koyar: yeni bir sekme açan "+".
**A tab that closes.** A tab given `TabItem.onClose` has a cross at its end; the Delete key and TalkBack's "Close" action close it too. `trailing` puts a button right after the last tab: a "+" that opens a new tab.

> **Otomasyon.** `tagKey` ile satır `Tabs_<tagKey>`, sekmeleri `Tabs_<tagKey>.Tab_<key>` olur. Bir seçim, sekmenin sırasıyla ve basışla mı tuşla mı yapıldığıyla bildirilir; etiketiyle hiçbir zaman.
**Automation.** With a `tagKey` the row is `Tabs_<tagKey>` and its tabs are `Tabs_<tagKey>.Tab_<key>`. A selection is reported with the tab's index and whether a press or a key made it; never with its label.

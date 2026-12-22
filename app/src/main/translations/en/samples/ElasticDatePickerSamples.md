# samples/ElasticDatePickerSamples.kt

> Son kullanılanlarla bir pano
A dashboard with the ranges used lately

> Bir panonun son 15 dakikası. Seçilen aralıklar hızlı menünün "Son kullanılanlar"ında birikir; Yenile bir yüklemeyi bir saniye sürdürür ve düğme bu sürede döner. Altında aralığın şimdi düştüğü iki an ve son yenilemenin saati.
The last 15 minutes of a dashboard. The ranges chosen gather under the quick menu's "Recently used"; Refresh keeps a load going for a second, and the button spins meanwhile. Under it, the two moments the range falls on now and the time of the last refresh.

> "Aralık seçildi"
"Range chosen"

> "Yenilendi"
"Refreshed"

> "Son yenileme: ${moment(it)}"
"Last refresh: ${moment(it)}"

> "Sözlü"
"In words"

> "Yalnız simge"
"Icon alone"

> "Düğmesiz"
"No button"

> "Aralık verildi"
"Range handed over"

> "Popover"
"Popover"

> "Sheet"
"Sheet"

> "Dialog"
"Dialog"

> "Uyarlanır"
"Adaptive"

> "Son 15 dakika"
"Last 15 minutes"

> "Son 1 saat"
"Last 1 hour"

> "Son 24 saat"
"Last 24 hours"

> "Son 7 gün"
"Last 7 days"

> "Son 30 gün"
"Last 30 days"

> "Son 90 gün"
"Last 90 days"

> "Son 1 yıl"
"Last 1 year"

> "Son kullanılanlar"
"Recently used"

> "Varsayılan (560dp'ye kadar)"
"Default (up to 560dp)"

> "Tam genişlik"
"Full width"

> "Dar bir yerde (320dp)"
"In a narrow place (320dp)"

> "Gösterdiği kadar"
"As wide as what it shows"

> "Sıkışık (32dp)"
"Compressed (32dp)"

> "Yükleniyor"
"Loading"

> "Etkin"
"Enabled"

> "24 saat"
"24 hours"

> "Hafta pazartesi başlar"
"The week starts on Monday"

> "Birimleri yuvarla"
"Round the units"

> "?from=${written.first}&to=${written.second}"
"?from=${written.first}&to=${written.second}"

> "Uygula"
"Apply"

> "Otomatik yenileme durdu"
"Auto refresh stopped"

> "Otomatik yenileme değişti"
"Auto refresh changed"

> "Yenileme sayısı: $count"
"Refreshes: $count"

> "Yakınlaştır"
"Zoom in"

> "Yarısı (0.5)"
"Half (0.5)"

> "Çeyreği (0.25)"
"A quarter (0.25)"

> "Gece vardiyası"
"Night shift"

> "Son dağıtımdan beri"
"Since the last deploy"

> "Kayıtlı aralıklar"
"Saved ranges"

> "Elastic UI'ın sırası"
"Elastic UI's order"

> "Kendi sıram"
"My own order"

> "Kendi yazısı"
"Its own words"

> "Tüm zamanlar"
"All time"

> "KQL ile ara"
"Search with KQL"

> "Arama sorgusu"
"Search query"

> "Son, başlangıçtan önce"
"The end comes before the start"

> "Europe/Istanbul"
"Europe/Istanbul"

> "Asia/Tokyo"
"Asia/Tokyo"

> "UTC"
"UTC"

> // Kartın penceresi örnek kadar uzundur: dar bir pencerede açılan sheet'e yer kalsın diye örnek uzun tutulur.
// The card's window is as tall as the example: the example is kept tall so that a sheet opened in a narrow window has room.

> Güncelle düğmesi: sözlü, yalnız simge, düğmesiz
Update button: in words, icon alone, none

> Yandaki düğmenin üç hâli. Sözlü düğme bir düzenleme beklerken Güncelle der; yalnız simge aynı işi daha az yerle yapar; düğmesiz seçicide bir uçtaki her düzenleme hemen verilir. Bir ucu değiştirip farkı görün.
The button beside the field three ways. In words it says Update while an edit waits; the icon alone does the same in less room; with no button each edit in an end is handed over at once. Change an end and see the difference.

> Popover, sheet ya da dialog
Popover, sheet or dialog

> Panellerin neyde açılacağı: `presentation = Popover` ile parçanın yanında bir popover, `presentation = Sheet` ile ekranın kenarından gelen bir sheet, `presentation = Dialog` ile pencerenin ortasında, panel kadar geniş bir dialog. Varsayılan `Adaptive`: dar bir pencerede sheet, daha genişte popover; karttaki pencere seçicisinden "Dar" ile "Geniş" arasında geç. Hiçbirinin üstünde başlık yoktur. Hızlı menü, başlangıç ve bitiş üçü de seçilen biçimde açılır.
Where the panels open: with `presentation = Popover` a popover beside the part, with `presentation = Sheet` a sheet from the edge of the screen, with `presentation = Dialog` a dialog in the middle of the window, as wide as the panel. The default is `Adaptive`: a sheet in a narrow window, a popover in a wider one; switch between "Narrow" and "Wide" in the card's window selector. None has a title over it. The quick menu, the start and the end all open the way chosen.

> Hızlı menünün kendi aralıkları
The quick menu's own ranges

> Hızlı menünün aralıkları uygulamanındır: burada Elastic UI'ın sekizi yerine son 15 dakikadan son bir yıla yedi aralık. "Son kullanılanlar"ı açıp kapatmak listeyi gösterir ya da gizler; adı olan bir aralık alanda adıyla durur.
The quick menu's ranges are the app's: here seven ranges from the last 15 minutes to the last year in place of Elastic UI's eight. Switching "Recently used" shows or hides the list; a range with a name stands in the field by it.

> Genişlik ve boy
Width and height

> Seçici verilen genişliği style'ın `maxWidth`'ine kadar doldurur (varsayılan 560dp, Elastic UI'ın "restricted"ı). `maxWidth = Dp.Infinity` tam genişlik verir; dar bir yerde yandaki sözlü düğme yalnız simgesine iner; `height` ile alan sıkışık olur. `fillsWidth = false` alanı gösterdiği kadar geniş yapar: hızlı menünün düğmesi ve aralığın adı kadar; bir süzgeç çubuğunun öteki haplarının arasında durur ve adıyla büyüyüp küçülür.
The picker fills the width it is given up to the style's `maxWidth` (560dp by default, Elastic UI's "restricted"). `maxWidth = Dp.Infinity` gives the full width; in a narrow place the button in words is its icon alone; `height` makes the field compressed. `fillsWidth = false` makes the field as wide as what it shows: the quick menu's button and the range's name; it stands among a filter bar's other pills, and grows and shrinks with its name.

> Yükleniyor ve kapalı
Loading and disabled

> Bir yükleme ve seçim almayan bir seçici. Yüklenirken yandaki düğme döner ve basılmaz; kapalı bir seçici soluk çizilir ve hiçbir panel açmaz.
A load and a picker that takes no choice. While loading, the button beside the field spins and takes no press; a disabled picker is drawn faint and opens no panel.

> Seçilebilen günler
The days that can be chosen

> Takvim yalnızca bu ayın günlerini sunar (`minDate` ve `maxDate`): bir ucun Mutlak sekmesinde ayın dışındaki günler soluk ve seçilemez. Göreli bir uç sınırlardan etkilenmez.
The calendar offers this month's days alone (`minDate` and `maxDate`): on an end's Absolute tab the days outside the month are faint and cannot be chosen. A relative end is not bound by them.

> Saat düzeni, haftanın başı ve birimler
Clock, start of the week and units

> Anların yazılışı ve okunuşu: 12 ya da 24 saat (`is24Hour`), haftanın ilk günü (`firstDayOfWeek`, `/w` yuvarlamasını da belirler) ve göreli bir ucun en iyi okunan birime konup konmaması (`roundRelativeUnits`: 90 dakika "~ 2 saat önce" ya da "90 dakika önce"). Dil, sayfanın dil düğmesinden.
How moments are written and read: 12 or 24 hours (`is24Hour`), the first day of the week (`firstDayOfWeek`, which sets the `/w` rounding too), and whether a relative end is put in the unit that reads best (`roundRelativeUnits`: 90 minutes "~ 2 hours ago" or "90 minutes ago"). The language comes from the page's language button.

> Adresteki tarih matematiği
Date math in an address

> Aralık bir adreste tarih matematiği olarak durur: `from` ve `to` her seçimde yeniden yazılır. Alanlara bir uç yazılıp Uygula'ya basılınca aralık oradan okunur; okunamayan bir uç alanı hatalı çizer.
The range stands in an address as date math: `from` and `to` are written again at each choice. With an end typed into the fields and Apply pressed, the range is read from them; an end that cannot be read draws its field as wrong.

> Kendi renkleri
Colours of its own

> Alanın kendi renkleri: zemin, kenar, sözler ve ikonlar, açık ucun kenarı, bekleyen düzenlemenin ve sırası bozuk uçların renkleri. Verilmeyen her renk temanınkidir. Bir ucu değiştirip bekleyen renge bakın.
The field's own colours: its ground, edge, words and icons, the open end's edge, and the colours of an edit that waits and of ends out of order. Each colour not given is the theme's. Change an end and look at the waiting colour.

> Otomatik yenileme
Auto refresh

> Pano kendini her on saniyede yeniler: alanın sonunda ne sıklıkla olduğu kısaca yazar, ona basmak hızlı menüyü açar. Menünün "Yenileme aralığı" bölümü onu açar, kapatır ve sıklığını değiştirir; beş saniyeden kısası alınmaz (`minAutoRefresh`). Her turda `onRefresh` çalışır ve bir sonraki tur onun bitmesini bekler.
The dashboard refreshes itself every ten seconds: the field ends in how often, written short, and a press on it opens the quick menu. The menu's "Refresh every" part turns it on and off and changes how often; nothing shorter than five seconds is taken (`minAutoRefresh`). `onRefresh` runs at each turn, and the next turn waits for it to end.

> Yalnız otomatik yenileme
Auto refresh only

> Zaman verisi olmayan bir sayfa için yalnız otomatik yenileme (`layout = AutoRefreshOnly`): alan "Otomatik yenileme" ve ne sıklıkla ya da kapalı olduğunu söyler, basınca yalnız onu ayarlayan menü açılır. Sıklık burada dakikayla verildi (`unit = AutoRefreshUnit.Minutes`): dakikada bir.
Auto refresh alone, for a page with no time data (`layout = AutoRefreshOnly`): the field says "Auto refresh" and how often or off, and a press opens the menu that sets it alone. How often is given in minutes here (`unit = AutoRefreshUnit.Minutes`): once a minute.

> Yalnız hızlı seçim
Quick select only

> Aralığın başka bir yerde gösterildiği bir sayfa için yalnız hızlı menünün düğmesi ve yanındaki düğme (`layout = QuickSelectOnly`). Seçilen aralık altta yazar.
For a page that shows the range somewhere else, the quick menu's button alone with the button beside it (`layout = QuickSelectOnly`). The range chosen is written under it.

> Zaman penceresi düğmeleri
Time window buttons

> Alanın yanında Elastic UI'ın zaman penceresi düğmeleri: ‹ ve › aralığı kendi uzunluğu kadar kaydırır, uzaklaştırma onu uzunluğunun `zoomFactor` kadarıyla genişletir, yakınlaştırma aynı kadar daraltır; yakınlaştırma istenmedikçe yoktur. Verdikleri aralık anlardan oluşur.
Elastic UI's time window buttons beside the field: ‹ and › move the range by its own length, zoom out widens it by `zoomFactor` of its length and zoom in narrows it by as much; zoom in is there only when it is asked for. The range they hand over is of moments.

> Hızlı menünün kendi panelleri ve sırası
The quick menu's own panels and order

> Hızlı menüde uygulamanın kendi paneli (`customQuickPanels`), varsayılan olarak son kullanılanlardan sonra. "Kendi sıram" menüyü `quickMenu` ile kurar: önce kayıtlı aralıklar, sonra hızlı seçim; adıyla sunulan aralıklar yok. Menünün parçaları `ElasticQuickMenuScope`'tadır: `quickMenu` o kapsamda çağrılır.
A panel of the app's own in the quick menu (`customQuickPanels`), after the ranges used lately by default. "My own order" builds the menu with `quickMenu`: the saved ranges first, then the quick select, and no ranges offered by name. The menu's parts are in `ElasticQuickMenuScope`: `quickMenu` is called in that scope.

> Saat dilimi
Time zone

> Anlar seçilen saat diliminin farkıyla okunur ve yazılır (`utcOffset`); uçların panelleri dilimi adıyla ve UTC'den farkıyla söyler (`timeZoneName`). Ad yalnızca söyler, bir şey değiştirmez.
The moments are read and written in the chosen time zone's difference (`utcOffset`); the ends' panels name the zone with its difference from UTC (`timeZoneName`). The name only names, and changes nothing.

> Kapalı ve kendi yazısı
Disabled, with its own words

> Seçim almayan bir seçici aralığı yerine kendi yazısını gösterebilir (`disabledText`), Elastic UI'ın `isDisabled.display`'i gibi: burada "Tüm zamanlar".
A picker that takes no choice can show its own words in the place of its range (`disabledText`), as Elastic UI's `isDisabled.display` does: here "All time".

> KQL deseni
The KQL pattern

> Elastic UI'ın KQL deseni: bir arama alanının yanında seçici. Arama alanı odaktayken seçici hızlı menünün düğmesine küçülür (`layout = QuickSelectOnly`) ve yer sorguya kalır; odak gidince aralık geri gelir.
Elastic UI's KQL pattern: the picker beside a search field. While the search field has the focus the picker shrinks to the quick menu's button (`layout = QuickSelectOnly`) and the room is the query's; when the focus leaves, the range comes back.

> Saatle birlikte kayabilen bir zaman aralığı: bir pano onunla süzülür, "son 15 dakika" bir sonraki yenilemede yine son 15 dakikadır. Elastic UI'ın `EuiSuperDatePicker`'ı, Pantrix üzerinde yeniden.
A range of time that can move with the clock: a dashboard is filtered by it, and "the last 15 minutes" is still the last 15 minutes at the next refresh. Elastic UI's `EuiSuperDatePicker`, built again on Pantrix.

> **Alan.** Solda hızlı menünün takvimi, ortada aralığın adı ("Son 15 dakika", "Bugün"), yanında Yenile. Ada basınca iki uç görünür (başlangıç → bitiş) ve başlangıcın paneli açılır. Adı olmayan bir aralık doğrudan iki uçla görünür.
**Field.** The quick menu's calendar at the start, the range's name in the middle ("Last 15 minutes", "Today"), Refresh beside it. A press on the name shows the two ends (start → end) and opens the start's panel. A range with no name shows its two ends straight away.

> **Hızlı menü.** Bir birimin son ya da sonraki miktarı, aralığı kendi uzunluğu kadar kaydıran ‹ ve ›, `commonlyUsed`'ın adıyla sunduğu aralıklar (varsayılan Elastic UI'ın sekizi) ve `recentlyUsed`'ın tuttukları. Buradaki seçim hemen verilir.
**Quick menu.** The last or the next amount of a unit, ‹ and › that move the range by its own length, the ranges `commonlyUsed` offers by name (by default Elastic UI's eight) and those `recentlyUsed` holds. A choice there is handed over at once.

> **Bir uç.** Üç sekme: Mutlak (takvim, yarım saatlik saatler ve yazılabilen an), Göreli (miktar, birim, düştüğü an, birime yuvarlama), Şimdi. Sekmeye geçmek ucu o sekmenin gösterdiğine çevirir. Mutlak ve Göreli'de anın alanının sonundaki Uygula düzenlemeyi alıp paneli kapatır; Şimdi'nin düğmesi ucu şimdi yapar ve aynısını yapar.
**An end.** Three tabs: Absolute (a calendar, the times by the half hour and a moment to type), Relative (an amount, a unit, the moment it falls on, rounding to the unit), Now. Moving to a tab makes the end what that tab shows. Apply at the end of the moment's field on Absolute and Relative takes the edit and closes the panel; Now's button makes the end now and does the same.

> **Bekleyen düzenleme.** Alan başarı renginde boyanır, sonunda bir işaret çıkar ve yandaki düğme Güncelle der. Başlangıçtan önceki bir son alanı tehlike renginde boyar ve Güncelle hiçbir şey almaz. `updateButton = None` ile her düzenleme hemen verilir.
**An edit that waits.** The field is painted in the success colour, a mark appears at its end and the button beside it says Update. An end before the start paints the field in the danger colour and Update takes nothing. With `updateButton = None` each edit is handed over at once.

> **Tek basış.** Bir panel açıkken öteki uca, Güncelle'ye ya da sayfanın başka bir yerine basmak hem paneli kapatır hem basılanı yapar, Elastic UI'daki gibi. Açık ucun düğmesine basmak panelini kapatır.
**One press.** With a panel open, a press on the other end, on Update or anywhere else on the page closes the panel and does what it presses, as in Elastic UI. A press on the open end's button closes its panel.

> **Popover, sheet ya da dialog.** `presentation` her panelin neyde açılacağını söyler. Varsayılan dar bir pencerede sheet, daha genişte popover'dır. Panellerin üstünde başlık yoktur.
**Popover, sheet or dialog.** `presentation` says what each panel opens in. The default is a sheet in a narrow window and a popover in a wider one. The panels have no title over them.

> **Sıkı paneller.** Elastic UI'ınkiler gibi: bir ucun paneli takvimi ve yanındaki saatler kadar geniş, hızlı menü 400dp; içlerindeki alanlar, sekmeler ve düğmeler bir formunkinden 8dp alçak.
**Close-set panels.** As Elastic UI's: an end's panel is as wide as its calendar and the times beside it, the quick menu 400dp; the fields, tabs and buttons in them are 8dp lower than a form's.

> **Otomatik yenileme.** `autoRefresh` ve `onAutoRefreshChange`: hızlı menüde "Yenileme aralığı", alanın sonunda ne sıklıkla olduğu; `minAutoRefresh` en kısası. Her tur `onRefresh`'i bekler, hata verirse yenileme durur.
**Auto refresh.** `autoRefresh` and `onAutoRefreshChange`: "Refresh every" in the quick menu, and how often at the field's end; `minAutoRefresh` the shortest. Each turn waits for `onRefresh`, and one that fails stops the refresh.

> **Zaman penceresi.** `timeWindowButtons`: ‹ ve › aralığı uzunluğu kadar kaydırır, uzaklaştırma ve istenirse yakınlaştırma onu `zoomFactor` kadar genişletip daraltır.
**Time window.** `timeWindowButtons`: ‹ and › move the range by its length, and zoom out, and zoom in where asked for, widen and narrow it by `zoomFactor`.

> **Alanın düzeni.** `layout`: aralık, yalnız hızlı menünün düğmesi ya da yalnız otomatik yenileme.
**The field's layout.** `layout`: the range, the quick menu's button alone, or auto refresh alone.

> **Hızlı menünün parçaları.** `customQuickPanels` kendi panelleri, `quickMenu` menünün kendi sırası.
**The quick menu's parts.** `customQuickPanels` for panels of its own, `quickMenu` for an order of its own.

> **Saat dilimi ve kapalı yazısı.** `utcOffset` anların farkı, `timeZoneName` panellerdeki adı; `disabledText` seçim almayan bir seçicinin yazısı.
**Time zone and disabled words.** `utcOffset` is the moments' difference, `timeZoneName` the name in the panels; `disabledText` the words of a picker that takes no choice.

> **Ekran okuyucu.** Her uç adı ve sözüyle bir düğmedir ("Başlangıç tarihi, ~ 15 dakika önce"); bekleyen bir düzenleme kibarca duyurulur.
**Screen reader.** Each end is a button by its name and its words ("Start date, ~ 15 minutes ago"); an edit that waits is announced politely.

> **Zaman.** Uçlar `PantrixTimePoint`'tir; `PantrixTimeRange.resolve()` onları şimdiye göre iki `Instant` yapar, `toDateMath()` Elasticsearch'ün tarih matematiğiyle yazar, `PantrixTimePoint.parseDateMath` geri okur.
**Time.** The ends are `PantrixTimePoint`s; `PantrixTimeRange.resolve()` makes them two `Instant`s by now, `toDateMath()` writes them in Elasticsearch's date math, and `PantrixTimePoint.parseDateMath` reads them back.

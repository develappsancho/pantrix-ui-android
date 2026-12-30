# components/date/elasticdatepicker/ElasticDatePicker.kt

> A range of time that can move with the clock, chosen from a quick menu or end by end, as a moment, an amount of time from now or now, in a popover, a sheet or a dialog, with a button that refreshes it or takes an edit.
Saatle birlikte kayabilen bir zaman aralığı: hızlı bir menüden ya da ucu ucuna seçilir, bir an, şimdiden bir süre ya da şimdi olarak; bir popover'da, bir sheet'te ya da bir dialog'da, onu yenileyen ya da bir düzenlemeyi alan bir düğmeyle.

> date range picker, relative time, quick select, time range, last 24 hours, time filter
tarih aralığı seçici, göreli zaman, hızlı seçim, zaman aralığı, son 24 saat, zaman süzgeci

> A range of time that can move with the clock, as a dashboard is filtered by: "the last 15 minutes" is still the last 15 minutes at the next refresh. Elastic UI's `EuiSuperDatePicker`, built again on Pantrix.
Saatle birlikte kayabilen bir zaman aralığı; bir pano onunla süzülür: "son 15 dakika" bir sonraki yenilemede yine son 15 dakikadır. Elastic UI'ın `EuiSuperDatePicker`'ı, Pantrix üzerinde yeniden.

> A field holds the range and a button beside it refreshes it or takes an edit. Every part opens a panel, a popover by default, or a sheet or a dialog where `presentation` asks for one:
Bir alan aralığı tutar, yanındaki düğme onu yeniler ya da bir düzenlemesini alır. Her parça bir panel açar; varsayılan bir popover, `presentation` isterse bir sheet ya da bir dialog:

> **The quick menu's button**, the calendar at the field's start, opens the last or the next amount of a unit, ‹ and › to move the range by its own length, the ranges `commonlyUsed` offers by name, and those `recentlyUsed` holds. A choice there is handed over at once.
**Hızlı menünün düğmesi**, alanın başındaki takvim: bir birimin son ya da sonraki miktarını, aralığı kendi uzunluğu kadar kaydıran ‹ ve ›'yi, `commonlyUsed`'ın adıyla sunduğu aralıkları ve `recentlyUsed`'ın tuttuklarını açar. Oradaki seçim hemen verilir.

> **The range's name**, "Last 15 minutes" or "Today", stands in the field while the range has one. A press on it shows the two ends, start → end, and opens the start's panel.
**Aralığın adı**, "Son 15 dakika" ya da "Bugün", aralığın bir adı olduğu sürece alanda durur. Ona basmak iki ucu gösterir, başlangıç → bitiş, ve başlangıcın panelini açar.

> **An end** opens its tabs: a moment on a calendar, with the times of the day by the half hour and the moment to type; an amount of time from now, with the moment it falls on and a switch that rounds it; or now itself. Moving to a tab makes the end what that tab shows. An edit waits: the field is painted in the success colour with a mark at its end, and the button beside it says Update, which hands the range over. An end before the start paints the field in the danger colour, and Update takes nothing. With `updateButton` `None` each edit is handed over at once. Apply at the end of the moment's field on the calendar's and the relative tab takes the edit and closes the panel, and the button of now's tab makes the end now and does the same.
**Bir uç** sekmelerini açar: takvimde bir an, yarım saatlik saatler ve yazılabilen anla; şimdiden bir süre, düştüğü an ve onu yuvarlayan bir anahtarla; ya da şimdinin kendisi. Bir sekmeye geçmek ucu o sekmenin gösterdiğine çevirir. Bir düzenleme bekler: alan başarı renginde boyanır, sonunda bir işaret çıkar ve yanındaki düğme Güncelle der; Güncelle aralığı verir. Başlangıçtan önceki bir son alanı tehlike renginde boyar ve Güncelle hiçbir şey almaz. `updateButton` `None` ise her düzenleme hemen verilir. Takvimin ve göreli sekmenin anı gösteren alanının sonundaki Uygula düzenlemeyi alır ve paneli kapatır; şimdi sekmesinin düğmesi ucu şimdi yapar ve aynısını yapar.

> **Refresh** reads the range again where no edit waits: `onRefresh` where it is given, and `onRangeChange` with the same range where not.
**Yenile**, bir düzenleme beklemezken aralığı yeniden okur: verildiyse `onRefresh`, verilmediyse aynı aralıkla `onRangeChange`.

> A press outside an open popover goes on to what it lands on, as in Elastic UI: one press on the other end opens that end's panel, one on Update takes the edit, and one on the open end's button closes its panel. A sheet and a dialog stand over a scrim, and a press on it closes them alone.
Açık bir popover'ın dışına basış, Elastic UI'daki gibi altındakine de gider: öteki uca bir basış o ucun panelini açar, Güncelle'ye bir basış düzenlemeyi alır, açık ucun düğmesine bir basış panelini kapatır. Bir sheet ve bir dialog bir scrim'in üstünde durur; ona basmak yalnızca onları kapatır.

> The panels are set close, as Elastic UI's are: an end's popover is as wide as its calendar and the times beside it, the quick menu's 400dp, and the text fields, selects, tabs and buttons in them are 8 lower than a form's: 40dp.
Paneller Elastic UI'ınkiler gibi sıkıdır: bir ucun popover'ı takvimi ve yanındaki saatler kadar geniştir, hızlı menü 400dp'dir; içlerindeki metin alanları, select'ler, sekmeler ve düğmeler bir formunkinden 8 alçaktır: 40dp.

> The range is the caller's: a new `range` drops an edit that waits. Where the field has less room than its words and its button need, the button beside it is its icon alone.
Aralık çağıranındır: yeni bir `range` bekleyen düzenlemeyi bırakır. Alanın yeri sözlerine ve düğmesine yetmediğinde yanındaki düğme yalnız simgesidir.

> `IllegalArgumentException` where `firstDayOfWeek` is not a day of the week.
`IllegalArgumentException`, `firstDayOfWeek` haftanın bir günü değilse.

> the range on show. Its ends can be relative to now.
gösterilen aralık. Uçları şimdiye göre olabilir.

> handed the range the reader chose from the quick menu or updated after an edit, or the same range on a refresh without `onRefresh`.
okurun hızlı menüden seçtiği ya da bir düzenlemeden sonra güncellediği aralığı, `onRefresh` yokken bir yenilemede aynı aralığı alır.

> the picker's modifier. The picker fills the width it is given, up to the style's `maxWidth`, unless the style's `fillsWidth` makes it as wide as what it shows.
seçicinin modifier'ı. Seçici verilen genişliği style'ın `maxWidth`'ine kadar doldurur; style'ın `fillsWidth`'i onu gösterdiği kadar geniş yapmadıkça.

> the ranges the quick menu offers by name: by default Elastic UI's eight, in the theme's language. A range on show that is one of these is called by its name.
hızlı menünün adıyla sunduğu aralıklar: varsayılan Elastic UI'ın sekizi, temanın dilinde. Gösterilen aralık bunlardan biriyse adıyla anılır.

> the ranges the reader chose lately, which the quick menu lists and each range the reader applies is recorded in; null for none. `rememberRecentRanges()` keeps them across a configuration change.
okurun son seçtiği aralıklar; hızlı menü onları listeler ve okurun uyguladığı her aralık onlara kaydedilir; hiçbiri için null. `rememberRecentRanges()` onları bir yapılandırma değişikliğinde korur.

> the button beside the field: its words and icon, its icon alone, or none, every edit then handed over at once.
alanın yanındaki düğme: sözü ve simgesi, yalnız simgesi ya da hiç; o zaman her düzenleme hemen verilir.

> what the panels open in: by default a sheet in a narrow window and a popover beside the part pressed in a wider one, chosen as a panel opens; or always a popover, a sheet or a dialog.
panellerin neyde açıldığı: varsayılan dar bir pencerede bir sheet, daha geniş pencerede basılan parçanın yanında bir popover, bir panel açılırken seçilir; ya da her zaman bir popover, bir sheet ya da bir dialog.

> whether what the range filters loads: the button beside the field spins and takes no press.
aralığın süzdüğünün yüklenip yüklenmediği: alanın yanındaki düğme döner ve basılmaz.

> whether the picker takes a choice at all. One that takes none is drawn faint and opens nothing.
seçicinin bir seçim alıp almadığı. Almayan soluk çizilir ve hiçbir şey açmaz.

> the first day an end's calendar offers, or null for none so early.
bir ucun takviminin sunduğu ilk gün; o kadar erken bir sınır yoksa null.

> the last day it offers, or null for none so late.
sunduğu son gün; o kadar geç bir sınır yoksa null.

> what Refresh does where no edit waits, the button spinning while it runs; null to hand the same range to `onRangeChange`. What it throws stops the spinning and goes no further: what went wrong is the caller's to tell, as it is when a turn of `autoRefresh` fails.
bir düzenleme beklemezken Yenile'nin yaptığı; bu sürerken düğme döner; aynı aralığı `onRangeChange`'e vermek için null. Onun fırlattığı bir hata dönmeyi durdurur ve öteye gitmez: neyin yanlış gittiğini söylemek, `autoRefresh`'in bir turu başarısız olduğunda olduğu gibi, çağırana kalır.

> whether an end that is an amount from now is put in the unit that reads best, "~ 2 hours ago" for 90 minutes, or keeps its own.
şimdiden bir süre olan bir ucun en iyi okunan birime konup konmadığı, 90 dakika için "~ 2 saat önce", ya da kendi birimini koruyup korumadığı.

> the day the calendar's weeks start on and a week is rounded to, as ISO 8601 numbers the days: 1 is Monday. Null is the language's, `PantrixLocale.firstDayOfWeek`.
takvimin haftalarının başladığı ve bir haftanın yuvarlandığı gün; günleri ISO 8601 sayar: 1 pazartesidir. Null dilinkidir, `PantrixLocale.firstDayOfWeek`.

> whether a moment is written and chosen by a clock of twenty-four hours, `22:00`, or of twelve, `10:00 PM`.
bir anın 24 saatlik bir saatle mi, `22:00`, yoksa 12 saatlikle mi, `10:00 PM`, yazılıp seçildiği.

> this call's own style of the field: over every enclosing one and under the density.
alanın bu çağrıya ait stili: kapsayan her stilin üstünde, yoğunluğun altında.

> the field's own colours: the ones it sets, with the theme's for the rest.
alanın kendi renkleri: verdikleri, kalanı için temanınkiler.

> how often the range is read again by itself, or null for never. While it is not paused the field ends in how often, written short, and Refresh is done at each turn: `onRefresh`, waited for before the next turn is counted, or the same range handed to `onRangeChange`. An `onRefresh` that fails pauses it, and says so through `onAutoRefreshChange`.
aralığın kendiliğinden ne sıklıkla yeniden okunduğu; hiç için null. Duraklatılmamışken alan ne sıklıkla olduğunu kısaca yazarak biter ve her turda Yenile yapılır: bir sonraki tur sayılmadan önce bitmesi beklenen `onRefresh`, o yoksa aynı aralıkla `onRangeChange`. Başarısız olan bir `onRefresh` onu duraklatır ve bunu `onAutoRefreshChange` ile söyler.

> handed the refresh by itself as the reader sets it in the quick menu, where it has a part of its own; null for no such part.
okur hızlı menüde ayarladıkça otomatik yenilemeyi alır; menüde bunun için kendi bölümü olur; böyle bir bölüm olmaması için null.

> the shortest refresh by itself the reader can set: a shorter one draws its amount as wrong.
okurun ayarlayabileceği en kısa otomatik yenileme: daha kısası miktarını yanlış çizer.

> what the field shows: the range, the quick menu's button alone, or the refresh by itself alone.
alanın ne gösterdiği: aralığı, yalnız hızlı menünün düğmesini ya da yalnız otomatik yenilemeyi.

> Elastic UI's buttons that move the range by its length and zoom it, beside the field or under a narrow one, or null for none.
Elastic UI'ın, aralığı uzunluğu kadar kaydıran ve yakınlaştırıp uzaklaştıran düğmeleri, alanın yanında ya da dar bir alanın altında; hiçbiri için null.

> panels of the caller's own in the quick menu, after the ranges used lately.
hızlı menüde çağıranın kendi panelleri, son kullanılan aralıklardan sonra.

> the quick menu's parts in an order of the caller's own, some left out or panels of its own put in among them; null for Elastic UI's order.
hızlı menünün parçaları çağıranın kendi sırasında, bazıları dışarıda bırakılmış ya da aralarına kendi panelleri konmuş; Elastic UI'ın sırası için null.

> the time zone the moments are in, named in the ends' panels with its difference from UTC: "Time zone: Europe/Istanbul (UTC+03:00)". It names, and changes nothing; null for no such line.
anların bulunduğu saat dilimi; uçların panellerinde UTC'den farkıyla adlandırılır: "Saat dilimi: Europe/Istanbul (UTC+03:00)". Yalnızca adlandırır, bir şey değiştirmez; böyle bir satır olmaması için null.

> the difference from UTC the moments are read and written in at a moment; null for the screen's clock's (`LocalPantrixClock`), the device's unless a test or a preview gives another.
anların bir anda okunup yazıldığı UTC farkı; ekranın saatininki (`LocalPantrixClock`) için null, bir test ya da önizleme başkasını vermedikçe cihazınki.

> what a picker that takes no choice shows in the place of its range; null for the range.
seçim almayan bir seçicinin aralığının yerinde gösterdiği yazı; aralık için null.

> the picker's automation key: it is `ElasticDatePicker_<tagKey>`, its parts `.Button_quick_menu`, `.Button_name`, `.Button_start`, `.Button_end`, `.Button_auto_refresh`, the time window buttons `.Button_window_previous`, `.Button_window_zoom_in`, `.Button_window_zoom_out` and `.Button_window_next`, and the button beside the field `Button_<tagKey>_update`, or `IconButton_<tagKey>_update` where the picker is narrower than 400dp and the button is its icon alone.
seçicinin otomasyon anahtarı: `ElasticDatePicker_<tagKey>` olur, parçaları `.Button_quick_menu`, `.Button_name`, `.Button_start`, `.Button_end`, `.Button_auto_refresh`, zaman penceresi düğmeleri `.Button_window_previous`, `.Button_window_zoom_in`, `.Button_window_zoom_out` ve `.Button_window_next`, alanın yanındaki düğme `Button_<tagKey>_update`, seçicinin 400dp'den dar olduğu ve düğmenin yalnızca ikonu olduğu yerde `IconButton_<tagKey>_update`.

> The button beside an elastic date picker's field.
Bir elastic date picker'ın alanının yanındaki düğme.

> Refresh, or Update while an edit waits, in words with an icon; its icon alone where the field is narrow.
Yenile, bir düzenleme beklerken Güncelle; sözle ve bir simgeyle; alan darken yalnız simgesi.

> The icon alone, named for a screen reader.
Yalnız simge, ekran okuyucu için adlandırılmış.

> No button: every edit is handed over at once.
Düğme yok: her düzenleme hemen verilir.

> What an elastic date picker's field shows, after Elastic UI's quick select only and auto refresh only.
Bir elastic date picker'ın alanının ne gösterdiği, Elastic UI'ın yalnız hızlı seçim ve yalnız otomatik yenileme hâllerine göre.

> The quick menu's button, the range and the button beside it.
Hızlı menünün düğmesi, aralık ve yanındaki düğme.

> The quick menu's button alone, with the button beside it: the range is shown somewhere else.
Yalnız hızlı menünün düğmesi ve yanındaki düğme: aralık başka bir yerde gösterilir.

> The refresh by itself alone, "Auto refresh" and how often or off, which opens a menu that sets it.
Yalnız otomatik yenileme, "Otomatik yenileme" ve ne sıklıkla ya da kapalı; onu ayarlayan bir menü açar.

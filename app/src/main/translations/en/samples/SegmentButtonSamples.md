# samples/SegmentButtonSamples.kt

> Genişliği eşit paylaşan segmentler
Segments that share the width equally

> En yalın hâli: seçenekler, seçili değer ve `onSelect`. Kontrol verilen genişliğe yayılır ve üç segment onu eşit paylaşır (`fullWidth`, varsayılan). Seçim hemen uygulanır: altındaki satır seçilenle birlikte değişir.
At its plainest: the options, the selected value and `onSelect`. The control spans the width it is given and the three segments share it equally (`fullWidth`, the default). The choice is applied at once: the line under the control changes with what is chosen.

> Seçili segmentin altındaki hap oraya kayar ve etiketi `primary` renginde yazılır. Klavyede kontrol tek bir Tab durağıdır; ok tuşları seçimi bir sonrakine ya da bir öncekine taşır.
The pill slides under the segment that is selected, and that segment's label is written in the `primary` colour. With a keyboard the control is one Tab stop; the arrow keys move the selection to the next segment or to the previous one.

> "Sıralama: ${SORTS.first { it.value == sort }.label}"
"Sort order: ${SORTS.first { it.value == sort }.label}"

> "Gösterilen: son ${SPANS.first { it.value == span }.label.lowercase()}"
"Showing: the last ${SPANS.first { it.value == span }.label.lowercase()}"

> "Liste"
"List"

> "Ara"
"Search"

> "Klasörler"
"Folders"

> "Görünüm"
"View"

> "all"
"all"

> "2xx"
"2xx"

> "4xx"
"4xx"

> "5xx"
"5xx"

> "Tümü"
"All"

> "Durum kodları"
"Status codes"

> "Bu sayfa işinize yaradı mı?"
"Was this page helpful?"

> "Cevabınız kaydedildi"
"Your answer was saved"

> "Evet"
"Yes"

> "Hayır"
"No"

> "Küçük"
"Small"

> "Orta"
"Medium"

> "Büyük"
"Large"

> "Açık"
"Light"

> "Koyu"
"Dark"

> "Sistem"
"System"

> "En yeni"
"Newest"

> "En ucuz"
"Cheapest"

> "En yakın"
"Nearest"

> "Gün"
"Day"

> "Hafta"
"Week"

> "Ay"
"Month"

> "Yıl"
"Year"

> "Telefon"
"Phone"

> "Tablet"
"Tablet"

> "Saat"
"Watch"

> Etiketleri kadar geniş
As wide as its labels

> `fullWidth = false` her segmenti etiketi kadar geniş yapar: bir araç çubuğunda ya da bir başlığın yanında kontrol yalnızca gerektiği kadar yer tutar. Yer hepsine yetmezse kısa etiketler bütün kalır, uzun olanlar kalanı paylaşır.
`fullWidth = false` makes each segment as wide as its label: in a toolbar or beside a heading the control takes only the room it needs. If there is not room for them all, the short labels stay whole and the long ones share what is left.

> İki kontrol de böyledir: dört seçenekli bir zaman aralığı ve üç seçenekli bir cihaz seçimi.
Both controls are like this: a time span with four options and a choice of device with three.

> İkonlar ve seçilemeyen bir segment
Icons and a segment that cannot be selected

> `SegmentOption(icon = …)` etiketin önüne bir ikon koyar: ikon etiketin rengindedir ve ekran okuyucu onu atlar.
`SegmentOption(icon = …)` puts an icon before the label: the icon is in the label's colour, and a screen reader passes over it.

> "Klasörler" henüz açık değil (`enabled = false`): devre dışı renkle yazılır, basılmaz ve ok tuşları onu atlar.
"Folders" is not open yet (`enabled = false`): it is written in the disabled colour, a press on it does nothing and the arrow keys skip it.

> `contentDescription` grubun adıdır: TalkBack segmentlerden önce "Görünüm" der, hangi seçimin yapıldığını.
`contentDescription` is the group's name: before the segments TalkBack says "View", what the choice is of.

> Sayılar ve renkli noktalar
Counts and coloured dots

> `SegmentOption`'ın iki yuvası etiketin iki yanına uygulamanın kendi parçasını koyar: `leading` önüne, ikonun yerine ve bir ikondan büyük olmadan; `trailing` arkasına. İkisine de segmentin durumundaki etiket rengi ve yazısı verilir: buradaki sayılar seçili segmentte ana renkte, ötekilerde sessiz renktedir. Bir yuva kendi rengini seçebilir: her durum grubunun noktası kendi rengindedir.
`SegmentOption`'s two slots put a piece of the app's own on either side of the label: `leading` before it, in place of the icon and no larger than one; `trailing` after it. Both are given the label's colour of the segment's state and its type: the counts here are in the primary colour on the chosen segment and quiet on the others. A slot may choose its own colour: each status group's dot is in its own.

> Segmentin adı yine etiketidir; ekran okuyucu sayıyı ondan sonra okur: "4xx, 30". Seçenekler `remember` içinde kurulur: iki seçenek yuvaları aynı lambdaysa eşittir.
The segment is still named by its label; a screen reader reads the count after it: "4xx, 30". The options are built in a `remember`: two options are equal when their slots are the same lambdas.

> Hiçbiri seçili değilken
With none selected

> `selected` hiçbir seçeneğin değeri değilse hiçbir segment seçili değildir ve hap çizilmez; null da böyle bir değerdir. Bir cevabın önceden seçilmemesi gereken yerde kullanılır.
If `selected` is not the value of any option, no segment is selected and no pill is drawn; null is such a value too. It is used where an answer must not be chosen in advance.

> Birine bas: hap orada belirir. Bundan sonra seçim iki segment arasında kayar; kontrol seçimi kendiliğinden kaldırmaz.
Press one: the pill appears there. From then on the selection slides between the two segments; the control does not clear the selection by itself.

> Kendi renkleri
Its own colours

> `colors` yalnızca verilen alanları değiştirir: burada hap uygulamanın kendi morundadır (`pill`), üstündeki etiket o morun üstünde okunan renktedir (`selectedContent`); iz ve seçili olmayan etiketler temanın renginde kalır.
`colors` changes only the fields that are given: here the pill is in the app's own purple (`pill`), and the label on it in the colour that reads on that purple (`selectedContent`); the track and the unselected labels stay in the theme's colour.

> Uygulamanın moru temanın hiçbir rolünde yok: böyle bir hapın üstünde okunan rengi de çağıran verir. Devre dışı bir kontrolün izi ve seçilemeyen bir segment, renk verilse de temanın renkleriyle çizilir.
The app's purple is in none of the theme's roles: the colour that reads on such a pill is the caller's to give too. A disabled control's track and a segment that cannot be selected are drawn in the theme's colours, even when colours are given.

> Devre dışı
Disabled

> `enabled = false` her segmenti kapatır: iz ve etiketler devre dışı renklerle çizilir, kontrol basış ve odak almaz. Hap yerinde kalır: hangi seçeneğin seçili olduğu yine okunur.
`enabled = false` disables every segment: the track and the labels are drawn in the disabled colours, and the control takes no press and no focus. The pill stays where it is: which option is selected can still be read.

> Bu kontrolün seçenekleri ilk örnektekilerle aynıdır. Segmentler kontrolün test etiketi içinde adlandırıldığı için çakışmazlar: oradaki `SegmentButton_sort.Segment_newest`, buradaki `SegmentButton_locked.Segment_newest`'tir.
This control's options are the same as those of the first example. The segments are named inside the control's test tag, so they do not clash: the one there is `SegmentButton_sort.Segment_newest`, and the one here `SegmentButton_locked.Segment_newest`.

> Stil
Style

> `style` tek bir kontrolün geometrisini değiştirir: izin şekli (`shape`) ve yüksekliği (`height`), izin kenarıyla hap arasındaki boşluk (`trackPadding`), etiketin iki yanındaki boşluk (`segmentPadding`). Yalnızca verilen alanlar değişir; gerisi temanın stilinden gelir.
`style` changes the geometry of a single control: the track's shape (`shape`) and its height (`height`), the room between the track's edge and the pill (`trackPadding`), and the room on each side of a label (`segmentPadding`). Only the fields that are given change; the rest comes from the theme's style.

> Hapın kendi şekli yoktur: izin şeklidir, her köşesi `trackPadding` kadar küçültülmüş. Böylece ikisinin köşeleri aynı merkezin çevresinde döner.
The pill has no shape of its own: it is the track's shape, with each corner made smaller by `trackPadding`. That way the corners of the two curve around the same centre.

> Kendi yazısıyla
In a type of its own

> Dar bir sütunda kendi yazısıyla: üç seçenek temanın `footnote` yazısıyla (`labelStyle`) sığar. Yazının rengi segmentindir: seçili olanınki ana renk, ötekilerinki sessiz.
In a narrow column, in a type of its own: three options fit in the theme's `footnote` type (`labelStyle`). The colour is the segment's: the chosen one's the primary colour, the others' quieter.

> Yan yana duran birkaç seçenek tek bir kontrolde, biri seçili. Tek bir kontrol olarak çizilmiş bir radyo grubudur ve seçim, çevresindeki ekranı hemen değiştirir: bir listenin sırasını, bir grafiğin aralığını, bir haritanın katmanını.
A few options side by side in one control, one of them selected. It is a radio group drawn as one control, and a choice changes the screen around it at once: a list's order, a chart's span, a map's layer.

> Bir iki sözcüklük, iki ila beş seçenek içindir. Daha çok ya da daha uzun seçenek için radyo grubu, bir seçim değil de işler için düğmeler kullanılır. Kontrol kendiliğinden bir şey seçmez: `selected` hangi değeri söylüyorsa o seçilidir; basış ve ok tuşları istenen değeri `onSelect` ile bildirir.
It is for two to five options of a word or two. For more options, or longer ones, a radio group is used; for actions rather than a choice, buttons. The control selects nothing by itself: whichever value `selected` says is the one selected; a press and the arrow keys report the wanted value through `onSelect`.

> **Kayan hap.** Seçili segmentin altındaki hap oraya kayar ve etiketi `primary` renginde yazılır. Seçili segmente yeniden basmak bir şey yapmaz.
**The sliding pill.** The pill slides under the segment that is selected, and that segment's label is written in the `primary` colour. Pressing the selected segment again does nothing.

> **Genişlik.** `fullWidth` (varsayılan) kontrolü verilen genişliğe yayar ve segmentlere eşit pay verir: etiketler başka bir dilde ne derse desin segmentler yerinde kalır. `fullWidth = false` her segmenti etiketi kadar yapar.
**Width.** `fullWidth` (the default) spans the control across the width it is given and gives the segments equal shares: the segments stay where they are whatever their labels say in another language. `fullWidth = false` makes each segment as wide as its label.

> **İkonlar.** `SegmentOption(icon = …)` etiketin önüne, etiketin renginde bir ikon koyar; ekran okuyucu onu atlar.
**Icons.** `SegmentOption(icon = …)` puts an icon before the label, in the label's colour; a screen reader passes over it.

> **Yuvalar.** `leading` ikonun yerine, `trailing` etiketin arkasına uygulamanın kendi parçasını koyar: bir sayı, renkli bir nokta. İkisi de etiketin rengini ve yazısını alır; segmentin adı yine etiketidir.
**Slots.** `leading` puts a piece of the app's own in place of the icon, and `trailing` after the label: a count, a coloured dot. Both take the label's colour and type; the segment is still named by its label.

> **Seçilemeyen segment.** `SegmentOption(enabled = false)` tek bir segmenti kapatır: basılmaz ve ok tuşları onu atlar. Kontrolün `enabled = false`'u hepsini kapatır; hap yerinde kalır ve seçim okunmaya devam eder.
**A segment that cannot be selected.** `SegmentOption(enabled = false)` disables a single segment: a press on it does nothing and the arrow keys skip it. The control's `enabled = false` disables them all; the pill stays where it is and the selection can still be read.

> **Hiçbiri seçili değilken.** `selected` hiçbir seçeneğin değeri değilse, null da öyledir, hiçbir segment seçili değildir ve hap çizilmez.
**With none selected.** If `selected` is not the value of any option, and null is such a value, no segment is selected and no pill is drawn.

> **Klavye.** Takılı bir klavyede kontrol Tab için tek duraktır, seçili segmentte. Ok tuşları sonraki ya da önceki segmenti seçer, sondan başa döner ve seçilemeyeni atlar; sağdan sola düzende yönler değişir.
**Keyboard.** On a keyboard plugged in the control is one stop for Tab, on the selected segment. The arrow keys select the next or the previous segment, go round from the last to the first and skip one that cannot be selected; in a right-to-left layout the directions swap.

> **Ekran okuyucu.** Bir radyo düğmeleri grubu okunur: her segment etiketiyle adlandırılır, biri seçilidir.
**Screen reader.** It is read as a group of radio buttons: each segment is named by its label, and one of them is selected.

> **Ölçüler.** 40dp yüksekliğinde, tam yuvarlak bir haptır; hap izin kenarından 4dp içeride, etiketin iki yanında 12dp boşluk durur.
**Sizes.** It is a fully round pill 40dp tall; the pill stands 4dp in from the track's edge, with 12dp of room on each side of the label.

> **Kendi renkleri ve stil.** `SegmentButtonColors` izin, hapın ve seçili ile seçili olmayan etiketlerin rengini, `SegmentButtonStyle` izin şeklini, yüksekliğini ve iç boşluklarını verir. `labelStyle` etiketlerin yazısını değiştirir; renkleri segmentin durumundan gelir.
**Its own colours and style.** `SegmentButtonColors` gives the colour of the track, of the pill, and of the selected and the unselected labels; `SegmentButtonStyle` gives the track's shape, its height and its paddings. `labelStyle` changes the labels' type; their colours come from the segment's state.

> **Yazı ölçeği.** İz stilin dediği yüksekliktedir ve çevresinde 48dp'lik dokunma hedefi kadar yer ayrılır. Sistemin yazı boyutu büyütülünce izden uzun olan etiket izi de uzatır.
**Font scale.** The track is as tall as the style says, and as much room as the 48dp touch target is reserved around it. When the system's font size is made larger, a label taller than the track makes the track taller too.

# samples/ChipSamples.kt

> Eylem çipi
An action chip

> İlk biçim: `onClick` alan çip basılınca bir iş yapan bir düğmedir ve adı etiketidir. En az yazılan hâli ilk çiptir: bir etiket ve bir `onClick`. İkincisinde `leadingIcon` etiketin önünde durur. Üçüncüsü `enabled = false` ile devre dışıdır: soluk çizilir ve basış almaz.
The first form: a chip that takes `onClick` is a button that does something when it is pressed, and its name is its label. Its shortest form is the first chip: a label and an `onClick`. In the second, `leadingIcon` stands before the label. The third is disabled with `enabled = false`: it is drawn faded and takes no press.

> Bir çipe bas: altındaki satır en son hangisine basıldığını söyler.
Press a chip: the line below says which one was pressed last.

> "Paylaş"
"Share"

> "Takvime ekle"
"Add to calendar"

> "Arşivle"
"Archive"

> "Son eylem: $it"
"Last action: $it"

> "Henüz bir eyleme basılmadı"
"No action pressed yet"

> "Süzgeç yok"
"No filters"

> "${on.size} süzgeç açık"
"Filters on: ${on.size}"

> "custom"
"custom"

> "screen"
"screen"

> "Özel"
"Custom"

> "Ekran"
"Screen"

> "network"
"network"

> "Ağ"
"Network"

> "crash"
"crash"

> "Çökme"
"Crash"

> "3,28 Mn"
"3.28M"

> "912 B"
"912K"

> "1,4 Mn"
"1.4M"

> "Tür seçili değil"
"No type is on"

> "${on.size} tür açık"
"${on.size} types on"

> "all"
"all"

> "Hepsi"
"All"

> "active"
"active"

> "Etkin"
"Active"

> "paused"
"paused"

> "Durdurulmuş"
"Paused"

> "Seçili: ${choices.first { it.first == chosen }.second}"
"Chosen: ${choices.first { it.first == chosen }.second}"

> "Açılan: $it"
"Opened: $it"

> "${kept.size} alıcı"
"Recipients: ${kept.size}"

> "Geri getir"
"Restore"

> "device_brand = Samsung"
"device_brand = Samsung"

> "os_version ≥ 14"
"os_version ≥ 14"

> "country = TR"
"country = TR"

> "koşul"
"where"

> "ve"
"and"

> "Yalnızca üyeler"
"Members only"

> "Taslak"
"Draft"

> "Üçüncü çeyreğin kurula gönderildiği hâliyle raporları ve bütün ekleri"
"Third-quarter reports as they were sent to the board, with all their attachments"

> "Kotlin"
"Kotlin"

> "Stokta"
"In stock"

> "İndirimde"
"On sale"

> "Selin Çağlar"
"Selin Çağlar"

> "Koleksiyonum"
"My collection"

> "Yeni sezon"
"New season"

> "Stilsiz"
"No style"

> "Az yuvarlak"
"Slightly rounded"

> "Tam yuvarlak"
"Fully rounded"

> "Yüksek"
"Tall"

> "Kural ekle"
"Add rule"

> "Favoriler"
"Favourites"

> "Ücretsiz kargo"
"Free shipping"

> "Yeni gelenler"
"New arrivals"

> "Mağazadan teslim"
"Store pickup"

> "Ayşe Yılmaz"
"Ayşe Yılmaz"

> "İbrahim Öztürk"
"İbrahim Öztürk"

> "İlker Kaya"
"İlker Kaya"

> Seçilebilir çip: süzgeçler
A selectable chip: filters

> İkinci biçim: `selected` ve `onSelectedChange` alan çip açılıp kapanan bir süzgeçtir. Çip kendiliğinden bir şey değiştirmez: `onSelectedChange` kullanıcının istediği değeri bildirir, açık süzgeçlerin anahtarlarını burada ekranın durumu saklar.
The second form: a chip that takes `selected` and `onSelectedChange` is a filter that goes on and off. The chip changes nothing by itself: `onSelectedChange` reports the value the user asks for, and here the screen's state keeps the keys of the filters that are on.

> Açık olan dolgulu çizilir ve başında bir onay işareti taşır; açık olduğu yalnızca renkten anlaşılmaz. Simgesi olan süzgeçte, "Favoriler"de, işaret simgenin yerini alır ve çipin genişliği değişmez. Süzgeçler yana kayan bir satırdadır; altındaki satır kaçının açık olduğunu söyler.
A filter that is on is drawn filled and carries a tick at its start; it is not colour alone that shows it is on. In the filter that has an icon, "Favourites", the tick takes the icon's place and the chip's width does not change. The filters are in a row that scrolls sideways; the line below says how many are on.

> Noktalı ve sayılı süzgeçler: kendi yuvaları
Filters with a dot and a count: their own slots

> Bir olay listesinin tür süzgeçleri: her tür etiketinin önünde kendi renginde bir nokta (`leading`), ardında kaç olayı olduğu (`trailing`) ile durur. Süzgeçtir, tek seçim değil: birkaç tür birden açılır, açık olana yeniden basmak onu kapatır. Nokta açık çipte de onay işaretinin yerinde kalır; açık olduğunu dolgu söyler. Sayı etiketle birlikte okunur, nokta okunmaz.
An event list's type filters: each type stands with a dot in its own colour before its label (`leading`) and how many events it has after it (`trailing`). They are filters, not a single choice: several types are on at once, and a press on one that is on turns it off. On a chip that is on the dot stays in the tick's place; the fill says that it is on. The count is read with the label; the dot is not.

> Altındaki satır kaç türün açık olduğunu söyler.
The line under them says how many types are on.

> Tek seçim
One choice

> Bir sıradan birini seçtiren çipler: bir listenin durum süzgeci ya da bir sayfanın gün aralığı gibi. Seçilen dolgulu ve kenarlı çizilir, onay işareti taşımaz: birden çok onay işareti birden çok seçim varmış gibi söylerdi. Ekran okuyucu her birini bir radyo düğmesi olarak duyar; sıra `Modifier.selectableGroup()` ile tek bir grup olur. Seçili çipe yeniden basmak bir şey değiştirmez.
Chips that choose one of a row: a list's status filter, or a page's range of days. The chosen one is drawn filled and outlined, with no tick: several ticks would say that several are chosen. A screen reader hears each as a radio button; `Modifier.selectableGroup()` makes the row one group. Pressing the chosen chip again changes nothing.

> Çipler etiketin önüne kendi renginde bir nokta (`leading`), ardına kaç tane olduklarını (`trailing`) yazar. Altındaki satır hangisinin seçili olduğunu söyler.
The chips write a dot of their own colour before the label (`leading`) and how many there are after it (`trailing`). The line under them says which one is chosen.

> Çıkarılabilen çipler: alıcılar
Removable chips: recipients

> `onRemove` çipin sonuna bir çarpı koyar. Çarpı kendi başına bir düğmedir: ekran okuyucu "Ayşe Yılmaz öğesini kaldır" der, yani bir satır çarpı birbirinden ayırt edilir. Çip kendini kaldırmaz; alıcıyı listeden çıkaran buradaki koddur.
`onRemove` puts a cross at the chip's end. The cross is a button in its own right: a screen reader says "Remove Ayşe Yılmaz", so the crosses of a row can be told apart. The chip does not take itself out; it is the code here that takes the recipient out of the list.

> Çipin kendisine basmak alıcıyı açar, çarpıya basmak açmaz. Alıcılar satıra sığmayınca alt satıra geçer. "Geri getir" hepsini geri koyar.
A press on the chip itself opens the recipient; a press on the cross does not. Recipients that do not fit in the row go on to the next one. "Restore" puts them all back.

> Önünde sessiz bir sözcük: süzgeç koşulları
A quieter word before it: filter conditions

> Bir adımın süzgeçleri: her biri önünde sessiz bir sözcükle yazılan bir koşul, `koşul device_brand = Samsung`. Çıkarılabilen çipin `leading` yuvası ikonun yerine, ikondan büyük olabilen bir sözcük alır; `trailing` etiketin arkasına, çarpıdan önce bir sayı koyar. İkisi de ikonun sessiz rengini ve bir sayının yazısını alır. Ekran okuyucu sözcükleri etiketle birlikte okur, çarpıyı ayrıca.
A step's filters: each a condition written with a quieter word before it, `where device_brand = Samsung`. A removable chip's `leading` slot takes a word in the icon's place, which may be larger than an icon; `trailing` puts a count after the label, before the cross. Both take the icon's quiet colour and a count's type. A screen reader reads the words with the label, and the cross by itself.

> Yalnızca gösteren çipler
Chips that only show a value

> Basılamayan iki çip. "Yalnızca üyeler" bir süzgeçtir ve `onSelectedChange = null` verildi: salt okunurdur, basış ve odak almaz, ama adını ve açık olduğunu ekran okuyucuya yine söyler. "Taslak" `onClick = null` ile yalnızca bir değeri gösterir: ekran okuyucu için tek bir öğedir.
Two chips that cannot be pressed. "Members only" is a filter and was given `onSelectedChange = null`: it is read-only and takes no press and no focus, but still tells a screen reader its name and that it is on. With `onClick = null`, "Draft" only shows a value: it is one item for a screen reader.

> İkisi de devre dışı değildir: kendi renkleriyle çizilirler, yalnızca basılacak bir şeyleri yoktur.
Neither of them is disabled: they are drawn in their own colours, and simply have nothing to press.

> Uzun etiket ve geniş çip
A long label and a wide chip

> Yerine sığmayan etiket üç noktayla biter. İkon ve çarpı yerlerini önce alır, etikete kalan verilir: uzun etiket kısalır, simgesiyle çarpısı bütün kalır. İlk çip basılamaz ama çıkarılabilir: `onClick = null` verilen çip `onRemove` verilince çarpısını yine taşır.
A label too long for its room ends in an ellipsis. The icon and the cross take their room first and the label is given what is left: a long label gets shorter, while its icon and its cross stay whole. The first chip cannot be pressed but can be removed: a chip given `onClick = null` still carries its cross when `onRemove` is given.

> İkinci çip gereğinden geniştir, 220dp: simgesi ve etiketi bir düğmedeki gibi ortada, çarpısı sonda durur.
The second chip is wider than it needs to be, 220dp: its icon and its label are in the middle, as in a button, and its cross is at the end.

> Devre dışı çipler
Disabled chips

> `enabled = false` çipi basılamaz yapar ve bunu ekran okuyucuya da söyler. Devre dışı çip temanın devre dışı renkleriyle çizilir: açık bir süzgeç devre dışı dolguyu alır; dolgusu olmayan çip dolgusuz kalır ve etiketi soluklaşır. Çarpı da çiple birlikte basılamaz olur.
With `enabled = false` the chip cannot be pressed, and it says so to a screen reader too. A disabled chip is drawn in the theme's disabled colours: a filter that is on takes the disabled fill; a chip without a fill stays without one, and its label fades. Along with the chip, its cross cannot be pressed either.

> Son çipe `colors` verildi, ama o da ötekiler gibi çizildi: devre dışı bir çip, bir üründe her yerde aynı görünsün diye, kendi renklerini değil temanınkileri kullanır.
The last chip was given `colors`, but it was drawn like the others all the same: so that a disabled chip looks the same everywhere in a product, it uses the theme's colours and not its own.

> Kendi renkleri
Its own colours

> Renkleri dışarıdan verilen iki çip. İlki dolgulu bir eylemdir: dolgusu, etiketi ve simgesi verildi, kenarı `Color.Transparent` ile kaldırıldı. İkincisi bir süzgeçtir ve yalnızca açıkken çizildiği renkler verildi: kapalıyken temanınkilerle çizilir. Süzgece basıp kapat ve farkı gör.
Two chips whose colours were given by the caller. The first is a filled action: its fill, its label and its icon were given, and its edge was removed with `Color.Transparent`. The second is a filter, and only the colours it is drawn in while it is on were given: while it is off it is drawn in the theme's. Press the filter to turn it off and see the difference.

> `ChipColors` yalnızca verilen renkleri değiştirir; verilmeyeni temanın rolü belirler.
`ChipColors` changes only the colours that are given; one that is left out is decided by the theme's role.

> Şekil ve stil
Shape and style

> `style` yalnızca bu çipin geometrisini değiştirir; verilmeyen alanlar temanın stilinden gelir. İlk çip stilsizdir ve şekli stilinkidir: orta yuvarlak. İkincisinin köşeleri `ShapeRole.Small` ile az yuvarlak, üçüncüsününki `ShapeRole.Full` ile tam yuvarlaktır. Dördüncüsü 40dp yüksekliğindedir ve etiketinin iki yanında 20dp boşluk vardır. Sonuncusunun kenarı `borderDash` ile kesiklidir: bir şey eklemeyi öneren çip, eklediği kuralların ardındaki "+ Kural ekle" gibi, ötekilerden böyle ayrılır.
`style` changes this chip's geometry alone; the fields it leaves out come from the theme's style. The first chip has no style and the preset's shape: medium corners. The second's corners are slightly rounded with `ShapeRole.Small`, the third's fully with `ShapeRole.Full`. The fourth is 40dp tall with 20dp beside its label. The last one's edge is dashed with `borderDash`: a chip that offers to add something, as "+ Add rule" after the rules it adds to, is set apart from the others so.

> Çip küçük bir eylemdir, açılıp kapanan bir süzgeçtir, ya da kullanıcının eklediği ve geri çıkarabildiği bir öğedir: bir alıcı, bir etiket, uygulanmış bir süzgeç.
A chip is a compact action, a filter that goes on and off, or an item the user put in and can take out again: a recipient, a tag, an applied filter.

> İki `PantrixChip` vardır. `onClick` alan bir eylemdir ya da yalnızca bir değeri gösterir, ve bir çıkarma düğmesi taşıyabilir. `selected` ve `onSelectedChange` alan bir süzgeçtir: açıktır ya da kapalıdır. `PantrixChoiceChip` ise birinin seçildiği bir sıranın çipidir.
There are two `PantrixChip`s. The one that takes `onClick` is an action or shows a value alone, and can carry a remove button. The one that takes `selected` and `onSelectedChange` is a filter: it is on or off. `PantrixChoiceChip` is a chip of a row in which one is chosen.

> **Eylem.** `onClick` verilen çip bir düğmedir ve adı etiketidir. `leadingIcon` etiketin önüne bir ikon koyar.
**Action.** A chip given `onClick` is a button, and its name is its label. `leadingIcon` puts an icon before the label.

> **Süzgeç.** Açık süzgeç dolgulu çizilir ve ikonun yerinde bir onay işareti taşır: açık olduğunu yalnızca renk söylemez. Ekran okuyucu seçili ya da değil bir onay kutusu duyar. Çip kendiliğinden değişmez: `selected` ne diyorsa odur.
**Filter.** A filter that is on is drawn filled and carries a tick in the icon's place: it is not colour alone that says it is on. A screen reader hears a checkbox that is selected or not. The chip does not change by itself: it is whatever `selected` says.

> **Süzgecin kendi yuvaları.** Süzgeç etiketinin önüne `leading`, ardına `trailing` ile ne konursa onu gösterir: bir türün renginde bir nokta, o türden kaç tane olduğu. Önündeki, açık da kapalı da, onay işaretinin yerinde durur: hangi tür olduğunu o, açık olduğunu dolgu ve kenar söyler. İkisi de ikonun renginde çizilir; çip tek bir hedef kalır ve ekran okuyucu yuvalarda yazanı etiketle birlikte duyar.
**A filter's own slots.** A filter shows whatever is put before its label with `leading` and after it with `trailing`: a dot in a type's colour, how many there are of that type. What stands before it is in the tick's place, on and off alike: it says which type the chip is, and the fill and the edge that it is on. Both are drawn in the icon's colour; the chip stays one target, and a screen reader hears what the slots write with the label.

> **Tek seçim.** `PantrixChoiceChip` bir sıradan birini seçtirir: seçileni dolgulu çizilir, onay işareti taşımaz ve ekran okuyucu onu bir radyo düğmesi olarak duyar. Etiketin önüne bir ikon ya da `leading` ile kendi renginde bir işaret, ardına `trailing` ile bir sayı alır; `ChipColors.selectedBorder` seçilene bir kenar verir.
**A single choice.** `PantrixChoiceChip` has one of a row chosen: the chosen one is drawn filled, carries no tick, and a screen reader hears it as a radio button. It takes an icon, or a mark of its own colour with `leading`, before its label and a count with `trailing` after it; `ChipColors.selectedBorder` gives the chosen one an edge.

> **Çıkarma düğmesi.** `onRemove` çipin sonuna bir çarpı koyar: kendi başına bir hedeftir ve ekran okuyucu onu etiketle birlikte okur, "Ayşe Yılmaz öğesini kaldır". Çip kendini kaldırmaz; bunu `onRemove` yapar.
**Remove button.** `onRemove` puts a cross at the chip's end: it is a target of its own, and a screen reader reads it with the label, "Remove Ayşe Yılmaz". The chip does not take itself out; `onRemove` does.

> **Yalnızca gösteren çip.** `onClick = null` verilen çip bir değeri gösterir, `onSelectedChange = null` verilen süzgeç salt okunurdur: basış ve odak almazlar, ama ekran okuyucuya adlarını yine söylerler.
**A chip that only shows a value.** A chip given `onClick = null` shows a value, and a filter given `onSelectedChange = null` is read-only: they take no press and no focus, but still tell a screen reader their names.

> **Uzun etiket.** Yerine sığmayan etiket üç noktayla biter; ikon ve çarpı bütün kalır.
**Long label.** A label too long for its room ends in an ellipsis; the icon and the cross stay whole.

> **Devre dışı.** `enabled = false` çipi ve çarpısını basılamaz yapar; çip temanın devre dışı renkleriyle çizilir.
**Disabled.** With `enabled = false` neither the chip nor its cross can be pressed; the chip is drawn in the theme's disabled colours.

> **Renkler ve stil.** `colors` yalnızca verdiği renkleri, `style` yalnızca verdiği ölçüleri değiştirir.
**Colours and style.** `colors` changes only the colours it gives, and `style` only the dimensions it gives.

> **Ölçüler.** Çip 32dp yüksekliğindedir ve köşeleri orta yuvarlaktır. Çevresinde dokunma hedefi kadar (48dp) yer ayrılır.
**Sizes.** A chip is 32dp tall with medium rounded corners. As much room as the touch target (48dp) is reserved around it.

> **Otomasyon.** `tagKey` verilen çip `Chip_<tagKey>`, çarpısı `ChipRemove_<tagKey>` etiketini taşır. Bir basış `Chip` olayı olarak bildirilir ve olay etiketin metnini hiçbir zaman taşımaz.
**Automation.** A chip given a `tagKey` carries the tag `Chip_<tagKey>`, and its cross `ChipRemove_<tagKey>`. A press is reported as a `Chip` event, and the event never carries the label's text.

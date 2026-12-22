# components/elements/chip/Chip.kt

> A compact action, a filter that is on or off, or an item with a remove button, in Material 3's geometry.
Küçük bir eylem, açık ya da kapalı bir süzgeç, ya da kaldırma düğmeli bir öğe; Material 3'ün ölçüleriyle.

> pill, filter chip, input chip, token, removable tag, choice chip
çip, hap, süzgeç, filtre, kaldırılabilir etiket, seçim çipi

> A chip: a compact action, or an item the user put in and can take out again, such as a recipient, a tag or an applied filter.
Bir çip: küçük bir eylem, ya da kullanıcının eklediği ve geri çıkarabildiği bir öğe, örneğin bir alıcı, bir etiket ya da uygulanmış bir süzgeç.

> It is as tall as its style says and as wide as its icon, its label and its remove button need, with the theme's touch target reserved around it. A label too long for the room the chip is given ends in an ellipsis, and the remove button stays whole beside it. A label set larger than the chip, at a large font scale, makes the chip taller. In a chip made wider than it needs, the icon and the label are in the middle, as a button's are, and the remove button is at the end.
Yüksekliği stilinin dediği kadardır, genişliği ikonunun, etiketinin ve çıkarma düğmesinin gerektirdiği kadar. Çevresinde temanın dokunma hedefi kadar yer ayrılır. Çipe verilen yere sığmayan etiket üç noktayla biter, yanındaki çıkarma düğmesi bütün kalır. Büyük bir yazı ölçeğinde çipten büyük yazılan etiket çipi yükseltir. Gereğinden geniş yapılan bir çipte ikon ve etiket bir düğmedeki gibi ortada, çıkarma düğmesi sonda durur.

> With `onClick` the chip is a button, named by its label. Without, it only shows a value: one item for a screen reader, which takes no press and no focus, and keeps its remove button when `onRemove` is given.
`onClick` verilen çip bir düğmedir ve adı etiketidir. `onClick` olmadan yalnızca bir değeri gösterir: ekran okuyucu için tek bir öğedir, basış ve odak almaz, `onRemove` verilmişse çıkarma düğmesini korur.

> `onRemove` puts a remove button at the chip's end: a target of its own, as tall as the chip, that a screen reader hears with the label, "Remove Kotlin", so that the buttons of a row can be told apart. The chip does not take itself out: the callback does.
`onRemove` çipin sonuna bir çıkarma düğmesi koyar: çip kadar yüksek, kendi başına bir hedeftir ve ekran okuyucu onu etiketle birlikte duyar, "Kotlin öğesini kaldır". Böylece bir satırdaki düğmeler birbirinden ayırt edilir. Çip kendini kaldırmaz: bunu geri çağrı yapar.

> A chip can show what is its own before and after its label: `leading` in the icon's place, as a quieter word before an applied filter, `where device_brand = Samsung`, and `trailing` after the label, before the remove button. Both are given the icon's colour, the quieter one, and text in them a count's type. A screen reader hears what they write with the label.
Bir çip etiketinin önünde ve arkasında kendine ait olanı gösterebilir: ikonun yerinde `leading`, uygulanmış bir süzgecin önündeki sessiz bir sözcük gibi, `where device_brand = Samsung`; etiketin arkasında, çıkarma düğmesinden önce `trailing`. İkisi de ikonun daha sessiz rengini, içlerindeki yazı da bir sayının yazısını alır. Ekran okuyucu yazdıklarını etiketle birlikte duyar.

> the chip's text, and its name for a screen reader.
Çipin metni ve ekran okuyucu için adı.

> called when the chip is pressed. Null makes a chip that only shows a value.
Çipe basılınca çağrılır. Null verilirse çip yalnızca bir değeri gösterir.

> the chip's modifier, outside the touch target it reserves.
Çipin modifier'ı. Çipin ayırdığı dokunma hedefinin dışına uygulanır.

> an icon before the label, in the style's icon size.
Etiketin önündeki ikon. Stilin ikon boyutunda çizilir.

> called when the remove button is pressed. Null leaves the button out.
Çıkarma düğmesine basılınca çağrılır. Null verilirse düğme konmaz.

> whether the chip and its remove button can be pressed. A chip that cannot is drawn in the disabled colours and says so.
Çipe ve çıkarma düğmesine basılıp basılamayacağı. Basılamayan çip devre dışı renklerle çizilir ve devre dışı olduğunu söyler.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this chip's own colours: the ones it sets, with the theme's for the rest. A disabled chip keeps the theme's.
Bu çipin kendi renkleri: verdiği renkler kullanılır, gerisi temanınkilerdir. Devre dışı bir çip temanın renklerinde kalır.

> the chip's interactions, hoisted. It keeps a source of its own when this is null, and the remove button always has its own.
Çipin dışarı taşınan etkileşimleri. Null ise çip kendi kaynağını tutar. Çıkarma düğmesinin her zaman kendi kaynağı vardır.

> what stands before the label in place of `leadingIcon`, with the icon's room on both of its sides, in the icon's colour: a mark, or a word as wide as it is. Null leaves the icon as it is.
Etiketin önünde `leadingIcon`'un yerinde, iki yanında ikonun boşluğuyla, ikonun renginde duran: bir işaret ya da kendi genişliğinde bir sözcük. Null ikonu olduğu gibi bırakır.

> what follows the label at the icon's distance, before the remove button, in the icon's colour and a count's type. It takes its room before the label, which gives way where the chip is narrow.
Etiketin ardından ikonun uzaklığında, çıkarma düğmesinden önce, ikonun renginde ve bir sayının yazısında gelen. Yerini etiketten önce alır; çip dar kaldığında kısalan etikettir.

> the chip's automation key: the chip is `Chip_<tagKey>` and its remove button `ChipRemove_<tagKey>`. A press is reported as a `Chip` event, `click` or `remove`, which never carries the label.
Çipin otomasyon anahtarı: çip `Chip_<tagKey>`, çıkarma düğmesi `ChipRemove_<tagKey>`'dir. Bir basış `Chip` olayı olarak bildirilir: `click` ya da `remove`. Olay etiketin metnini hiçbir zaman taşımaz.

> A filter: a chip that is on or off.
Bir süzgeç: açık ya da kapalı olan bir çip.

> Selected, it is filled in the primary role's container and shows a tick in place of `leadingIcon`. The tick, and not the fill alone, says it is on, for whoever cannot tell the two colours apart. A screen reader hears a checkbox that is selected or not. A change is felt, as a switch's is.
Seçiliyken primary rolünün container rengiyle doldurulur ve `leadingIcon` yerine bir onay işareti gösterir. Açık olduğunu yalnızca dolgu değil, onay işareti de söyler: iki rengi ayırt edemeyenler için. Ekran okuyucu seçili ya da seçili olmayan bir onay kutusu duyar. Değişiklik, bir anahtardaki gibi, dokunsal geri bildirimle hissedilir.

> A filter can show what is its own before and after its label. `leading` stands where the icon would, in place of the tick, on and off alike: a mark of the kind the filter keeps, such as a dot in an event type's colour, while the fill and the edge say that it is on. `trailing` follows the label, as how many there are of that kind. Both are given the icon's colour, and text in them a count's type. The chip stays one target: a screen reader hears what the slots write with the label, and nothing of a mark that says nothing.
Bir süzgeç etiketinin önünde ve ardında kendine ait olanı gösterebilir. `leading` ikonun duracağı yerde, onay işaretinin yerinde durur, açıkken de kapalıyken de: süzgecin tuttuğu türün bir işareti, bir olay türünün renginde bir nokta gibi; açık olduğunu dolgu ve kenar söyler. `trailing` etiketin ardından gelir, o türden kaç tane olduğu gibi. İkisine de ikonun rengi, içlerindeki yazıya da bir sayının yazısı verilir. Çip tek bir hedef kalır: ekran okuyucu yuvalarda yazanı etiketle birlikte duyar, hiçbir şey söylemeyen bir işaretten söz etmez.

> Without `onSelectedChange` the filter is read-only: it takes no press and no focus, and still says its name and whether it is on.
`onSelectedChange` olmadan süzgeç salt okunurdur: basış ve odak almaz, adını ve açık olup olmadığını yine söyler.

> whether the filter is on.
Süzgecin açık olup olmadığı.

> called with the value the user asks for, the opposite of `selected`. The chip changes nothing by itself: it is on when `selected` says so. Null makes it read-only.
Kullanıcının istediği değerle, yani `selected`'ın tersiyle çağrılır. Çip kendiliğinden bir şey değiştirmez: `selected` ne diyorsa odur. Null verilirse çip salt okunur olur.

> an icon before the label, in the style's icon size. A selected chip shows a tick in its place. `leading` stands in its place where both are given.
Etiketin önündeki ikon. Stilin ikon boyutunda çizilir. Seçili bir çip onun yerinde bir onay işareti gösterir. İkisi birden verilirse onun yerinde `leading` durur.

> whether the chip can be pressed. A chip that cannot is drawn in the disabled colours and says so.
Çipe basılıp basılamayacağı. Basılamayan çip devre dışı renklerle çizilir ve devre dışı olduğunu söyler.

> the chip's interactions, hoisted. It keeps a source of its own when this is null.
Çipin dışarı taşınan etkileşimleri. Null ise çip kendi kaynağını tutar.

> what stands before the label in place of `leadingIcon` and of the tick, on and off alike: no larger than the style's icon size, with the icon's room on both of its sides, in the icon's colour. Null leaves the icon and the tick as they are.
Etiketin önünde, `leadingIcon`'un ve onay işaretinin yerinde duran, açıkken de kapalıyken de: stilin ikon boyutundan büyük olmaz, iki yanında ikonun boşluğu vardır, ikonun renginde çizilir. Null verilirse ikon ve onay işareti oldukları gibi kalır.

> what follows the label at the icon's distance, as large as it is, in the icon's colour and a count's type: how many there are of what the filter keeps. It takes its room before the label, which gives way where the chip is narrow.
Etiketin ardından ikonun uzaklığında gelen; kendi boyunda, ikonun renginde ve bir sayının yazısıyla: süzgecin tuttuğundan kaç tane olduğu. Yerini etiketten önce alır; çip darsa yer veren etikettir.

> the chip's automation key: the chip is `Chip_<tagKey>`. A change is reported as a `Chip` event, `toggle`, which carries the value asked for and never the label.
Çipin otomasyon anahtarı: çip `Chip_<tagKey>`'dir. Bir değişiklik `Chip` olayı olarak bildirilir: `toggle`. Olay istenen değeri taşır, etiketin metnini hiçbir zaman taşımaz.

> A choice: one chip of a row in which one is chosen, as a list's filters offer a status or a platform, or a page its range of days.
Bir seçim: birinin seçildiği bir sıranın bir çipi; bir listenin süzgeçlerinin bir durum ya da bir platform, bir sayfanın gün aralığını sunduğu gibi.

> Chosen, it is filled in the primary role's container, inside the edge `ChipColors.selectedBorder` gives where one is given, and shows no tick: it is no filter that is on, and a row of ticks would say that several are. A screen reader hears a radio button, chosen or not, one of the row's when the row is a `selectableGroup`. A press on the chosen chip does nothing; one on another chooses it, and is felt as a radio button's is.
Seçildiğinde ana rolün container renginde, verildiyse `ChipColors.selectedBorder`'ın verdiği kenarın içinde doldurulur ve onay işareti göstermez: açık bir süzgeç değildir, bir sıra onay işareti de birkaçının seçili olduğunu söylerdi. Ekran okuyucu seçili ya da değil bir radyo düğmesi duyar; sıra bir `selectableGroup` olduğunda o sıranın biri olarak. Seçili çipe basmak bir şey yapmaz; bir başkasına basmak onu seçer ve bir radyo düğmesininki gibi hissedilir.

> Before its label the chip shows `leadingIcon`, or what the caller puts in `leading`: a mark of a colour of its own, a platform's, a state's. After its label, `trailing` says what the caller puts there, as how many there are of what the choice keeps. Both are given the icon's quieter colour, and text in them a count's type. The chip stays one target: a screen reader hears what the slots write with the label, and nothing of a mark that says nothing.
Çip etiketinin önünde `leadingIcon`'u ya da çağıranın `leading`'e koyduğunu gösterir: kendi renginde bir işaret, bir platformun, bir durumun. Etiketinin ardında `trailing` çağıranın oraya koyduğunu söyler, seçimin tuttuğundan kaç tane olduğu gibi. İkisine de ikonun daha sessiz rengi, içlerindeki yazıya da bir sayının yazısı verilir. Çip tek bir hedef kalır: ekran okuyucu yuvalarda yazanı etiketle birlikte duyar, hiçbir şey söylemeyen bir işaretten söz etmez.

> The chips of a row are laid out by the caller, in a `Row` that scrolls or a `FlowRow` that wraps, which takes `Modifier.selectableGroup()` so that a screen reader hears them as one group.
Bir sıranın çiplerini çağıran dizer: kayan bir `Row`'da ya da satır atlayan bir `FlowRow`'da; ekran okuyucu onları tek bir grup olarak duysun diye o sıra `Modifier.selectableGroup()` alır.

> whether the chip is the one chosen.
Çipin seçili olan olup olmadığı.

> called when the chip is pressed while it is not chosen. The chip changes nothing by itself: it is chosen when `selected` says so. Null makes it read-only: it takes no press and no focus, and still says its name and whether it is chosen.
Çip seçili değilken basıldığında çağrılır. Çip kendiliğinden bir şey değiştirmez: `selected` ne diyorsa o zaman seçilidir. Null onu salt okunur yapar: basış ve odak almaz, ama adını ve seçili olup olmadığını yine söyler.

> an icon before the label, in the style's icon size. `leading` stands in its place where both are given.
Etiketin önündeki ikon. Stilin ikon boyutunda çizilir. İkisi birden verilirse onun yerinde `leading` durur.

> what stands before the label in place of `leadingIcon`: no larger than the style's icon size, with the icon's room on both of its sides, in the icon's colour. Null leaves the icon as it is.
Etiketin önünde, `leadingIcon`'un yerinde duran: stilin ikon boyutundan büyük olmaz, iki yanında ikonun boşluğu vardır, ikonun renginde çizilir. Null verilirse ikon olduğu gibi kalır.

> what follows the label at the icon's distance, as large as it is, in the icon's colour and a count's type: how many there are of what the choice keeps. It takes its room before the label, which gives way where the chip is narrow.
Etiketin ardından ikonun uzaklığında gelen; kendi boyunda, ikonun renginde ve bir sayının yazısıyla: seçimin tuttuğundan kaç tane olduğu. Yerini etiketten önce alır; çip darsa yer veren etikettir.

> the chip's automation key: the chip is `Chip_<tagKey>`. A choice is reported as a `Chip` event, `select`, which never carries the label.
Çipin otomasyon anahtarı: çip `Chip_<tagKey>` olur. Bir seçim `Chip` olayı, `select`, olarak bildirilir; olay etiketi hiçbir zaman taşımaz.

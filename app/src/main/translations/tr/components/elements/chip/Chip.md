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

> the chip's automation key: the chip is `Chip_<tagKey>` and its remove button `ChipRemove_<tagKey>`. A press is reported as a `Chip` event, `click` or `remove`, which never carries the label.
Çipin otomasyon anahtarı: çip `Chip_<tagKey>`, çıkarma düğmesi `ChipRemove_<tagKey>`'dir. Bir basış `Chip` olayı olarak bildirilir: `click` ya da `remove`. Olay etiketin metnini hiçbir zaman taşımaz.

> A filter: a chip that is on or off.
Bir süzgeç: açık ya da kapalı olan bir çip.

> Selected, it is filled in the primary role's container and shows a tick in place of `leadingIcon`. The tick, and not the fill alone, says it is on, for whoever cannot tell the two colours apart. A screen reader hears a checkbox that is selected or not. A change is felt, as a switch's is.
Seçiliyken primary rolünün container rengiyle doldurulur ve `leadingIcon` yerine bir onay işareti gösterir. Açık olduğunu yalnızca dolgu değil, onay işareti de söyler: iki rengi ayırt edemeyenler için. Ekran okuyucu seçili ya da seçili olmayan bir onay kutusu duyar. Değişiklik, bir anahtardaki gibi, dokunsal geri bildirimle hissedilir.

> Without `onSelectedChange` the filter is read-only: it takes no press and no focus, and still says its name and whether it is on.
`onSelectedChange` olmadan süzgeç salt okunurdur: basış ve odak almaz, adını ve açık olup olmadığını yine söyler.

> whether the filter is on.
Süzgecin açık olup olmadığı.

> called with the value the user asks for, the opposite of `selected`. The chip changes nothing by itself: it is on when `selected` says so. Null makes it read-only.
Kullanıcının istediği değerle, yani `selected`'ın tersiyle çağrılır. Çip kendiliğinden bir şey değiştirmez: `selected` ne diyorsa odur. Null verilirse çip salt okunur olur.

> an icon before the label, in the style's icon size. A selected chip shows a tick in its place.
Etiketin önündeki ikon. Stilin ikon boyutunda çizilir. Seçili bir çip onun yerinde bir onay işareti gösterir.

> whether the chip can be pressed. A chip that cannot is drawn in the disabled colours and says so.
Çipe basılıp basılamayacağı. Basılamayan çip devre dışı renklerle çizilir ve devre dışı olduğunu söyler.

> the chip's interactions, hoisted. It keeps a source of its own when this is null.
Çipin dışarı taşınan etkileşimleri. Null ise çip kendi kaynağını tutar.

> the chip's automation key: the chip is `Chip_<tagKey>`. A change is reported as a `Chip` event, `toggle`, which carries the value asked for and never the label.
Çipin otomasyon anahtarı: çip `Chip_<tagKey>`'dir. Bir değişiklik `Chip` olayı olarak bildirilir: `toggle`. Olay istenen değeri taşır, etiketin metnini hiçbir zaman taşımaz.

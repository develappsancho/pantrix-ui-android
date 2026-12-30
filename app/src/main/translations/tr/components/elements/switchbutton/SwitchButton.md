# components/elements/switchbutton/SwitchButton.kt

> An on/off setting that takes effect at once, with a label, supporting text and a thumb that can be dragged, controlled or bound to a form's field.
Hemen etki eden açık ya da kapalı bir ayar: etiketi, yardım metni ve sürüklenebilen bir topuzu olur; denetimli ya da bir formun alanına bağlı.

> toggle, on off, setting, preference, flag
anahtar, aç kapa, açık kapalı, ayar, tercih

> A switch: a setting that is on or off and takes effect at once, and the label it is the switch of.
Bir anahtar: açık ya da kapalı olan ve hemen uygulanan bir ayar ile neyin anahtarı olduğunu söyleyen etiketi.

> The track, the label and the supporting text are one target. A press anywhere on them turns the switch, since on a phone the words are most of what a finger can hit, and a screen reader hears one switch, named by its label, that says whether it is on. The track stands on the label's first line, however many lines the label and the supporting text run to. The row takes the theme's touch target, small as the track is.
İz, etiket ve yardım metni tek bir hedeftir. Üstlerinde herhangi bir yere basmak anahtarı çevirir, çünkü telefonda parmağın basabileceği yerin çoğu yazıdır. Ekran okuyucu da tek bir anahtar okur: adı etiketidir ve açık olup olmadığını söyler. Etiket ile yardım metni kaç satır tutarsa tutsun, iz etiketin ilk satırının hizasında durur. İz ne kadar küçük olursa olsun satır, temanın dokunma hedefi kadar yer tutar.

> The thumb can be dragged as well. Let go past the middle of the track, it turns the switch on, and short of the middle it turns it off: a thumb let go on the side it started from settles back and nothing is reported. The drag runs with the reading direction, so right to left the on end is the left one, the end a press sends the thumb to. A press, a key and a drag change the switch in one way, with one haptic and one event.
Başparmak sürüklenebilir de. İzin ortasını geçip bırakılırsa anahtarı açar, ortaya varmadan bırakılırsa kapatır: başladığı yanda bırakılan başparmak yerine geri kayar ve hiçbir şey bildirilmez. Sürükleme okuma yönüyle gider: sağdan sola düzende açık uç soldaki uçtur, yani bir basışın başparmağı gönderdiği uç. Basış, tuş ve sürükleme anahtarı aynı yoldan değiştirir: tek bir dokunsal geri bildirim ve tek bir olayla.

> The thumb slides, and the track turns to the primary role's colour with it, wherever the thumb is: under a finger that drags it too. Both happen at once under reduced motion.
Başparmak kayar. İz de onunla birlikte, başparmak nerede olursa olsun, primary rolünün rengine döner: onu sürükleyen bir parmağın altındayken de. Azaltılmış harekette ikisi de bir anda olur.

> Without `onCheckedChange` the switch is read-only: it takes no press, no drag, no focus and no touch target, and still says its name and its state. `error` turns the supporting text to the danger role and is announced. The switch itself keeps its colours: a switch is a setting, and an answer that can be wrong belongs to a checkbox.
`onCheckedChange` olmadan anahtar salt okunurdur: basış, sürükleme ve odak almaz, dokunma hedefi ayırmaz, adını ve durumunu yine söyler. `error` yardım metnini danger rolüne çevirir ve duyurulur. Anahtarın kendisi renklerini korur: anahtar bir ayardır, yanlış olabilen bir cevap ise onay kutusunun işidir.

> whether the switch is on.
Anahtarın açık olup olmadığı.

> called with the value the user asks for, the opposite of `checked`. The switch changes nothing by itself: it is on when `checked` says so. Null makes it read-only.
Kullanıcının istediği değerle, yani `checked`'in tersiyle çağrılır. Anahtar kendiliğinden bir şey değiştirmez: `checked` ne diyorsa odur. Null verilirse anahtar salt okunurdur.

> the row's modifier.
Satırın modifier'ı.

> whether the switch can be turned. One that cannot is drawn in the disabled colours and says so.
Anahtarın çevrilip çevrilemeyeceği. Çevrilemeyen anahtar devre dışı renklerle çizilir ve devre dışı olduğunu söyler.

> the text beside the track: part of the target, and the switch's name for a screen reader.
İzin yanındaki metin: hedefin parçasıdır ve ekran okuyucu için anahtarın adıdır.

> help under the label, in a smaller type: the message, while `error` is true.
Etiketin altında, daha küçük bir yazıyla duran yardım. `error` true iken mesajın kendisidir.

> whether the value is wrong: the supporting text turns to the danger role, and a screen reader is told the input is invalid.
Değerin yanlış olup olmadığı: yardım metni danger rolüne döner ve ekran okuyucuya girdinin geçersiz olduğu söylenir.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this switch's own colours: the ones it sets, with the theme's for the rest. A disabled switch keeps the theme's.
Bu anahtarın kendi renkleri: verilenler kullanılır, gerisi temanın renklerinde kalır. Devre dışı bir anahtar temanın renklerini korur.

> what a screen reader says for the switch: its name where it has no `label`, as in a row of the app's own that has the words elsewhere, or in place of the label.
Ekran okuyucunun anahtar için söylediği. `label` verilmeyen anahtarın adıdır: sözcükleri başka bir yerinde duran, uygulamanın kendi satırında olduğu gibi. Etiket varsa onun yerine söylenir.

> the switch's interactions, hoisted: its presses, its drags and its focus. It keeps a source of its own when this is null.
Anahtarın dışarı taşınan etkileşimleri: basışları, sürüklemeleri ve odağı. Null verilirse anahtar kendi kaynağını tutar.

> the type the label is set in: the theme's `label` unless given. The track stands on its first line at any size. A colour in it is the label's while the switch is enabled; a disabled switch writes it in the disabled colour.
etiketin yazı stili: verilmezse temanın `label` stili. İz, her boyda onun ilk satırında durur. İçindeki bir renk, anahtar etkinken etiketin rengidir; devre dışı bir anahtar etiketi devre dışı renkle yazar.

> where the track stands: before the label, or after it, as a settings screen has it. After it, the track is at the end of the width the row is given, `Modifier.fillMaxWidth()` lining it up with the others, or right after the label where the row is given none; the label wraps in what the track leaves.
izin durduğu yer: etiketin önü ya da bir ayarlar ekranındaki gibi arkası. Arkasındaysa iz satıra verilen genişliğin sonunda durur, `Modifier.fillMaxWidth()` onu ötekilerle hizalar; satıra genişlik verilmemişse etiketin hemen ardındadır. Etiket izin bıraktığı yerde sarar.

> the switch's automation key: the row is `SwitchButton_<tagKey>`. A change is reported as a `SwitchButton` event that carries the new value, and never its label.
Anahtarın otomasyon anahtarı: satır `SwitchButton_<tagKey>` diye etiketlenir. Bir değişiklik, yeni değeri taşıyan bir `SwitchButton` olayı olarak bildirilir. Olay, anahtarın etiket metnini asla taşımaz.

> A switch bound to a form's field: its value, its error and its name come from `field`.
Bir formun alanına bağlı anahtar: değeri, hatası ve adı `field`'dan gelir.

> A change sets the field and marks it touched, so a rule's message shows after the first change, or when the form is submitted, and not on a form nobody has touched. While the field is in error the message takes the place of `supportingText`, rather than standing beside it. The field's id is the switch's automation key, `SwitchButton_<id>`, and the form can send the focus here when it is submitted with this field in error.
Bir değişiklik alanın değerini kurar ve alanı dokunulmuş olarak işaretler. Böylece bir kuralın mesajı ilk değişiklikten sonra ya da form gönderildiğinde görünür, kimsenin dokunmadığı bir formda görünmez. Alan hatadayken mesaj `supportingText`'in yanında durmaz, onun yerine geçer. Alanın kimliği anahtarın otomasyon anahtarıdır: `SwitchButton_<id>`. Form bu alan hatadayken gönderilirse odağı buraya gönderebilir.

> It is an overload of its own and not a parameter of the controlled form, so that a value and a field cannot both be given.
Kontrollü biçimin bir parametresi değil, ayrı bir overload'dur: böylece bir değer ile bir alan birlikte verilemez.

> the field the switch shows and changes.
Anahtarın gösterdiği ve değiştirdiği alan.

> whether the switch can be turned.
Anahtarın çevrilip çevrilemeyeceği.

> help under the label, while the field has no error to show there.
Alanın orada gösterecek bir hatası yokken etiketin altında duran yardım.

> what a screen reader says for the switch where it has no `label`, or in place of it.
`label` verilmeyen anahtar için, ya da etiketin yerine, ekran okuyucunun söylediği.

> the type the label is set in: the theme's `label` unless given.
etiketin yazı stili: verilmezse temanın `label` stili.

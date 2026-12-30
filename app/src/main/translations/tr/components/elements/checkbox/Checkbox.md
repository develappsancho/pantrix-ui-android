# components/elements/checkbox/Checkbox.kt

> A two-state checkbox with a label, supporting text and an error state, controlled or bound to a form's field.
Etiketi, yardım metni ve hata hâli olan iki durumlu bir onay kutusu; denetimli ya da bir formun alanına bağlı.

> tick, agree, opt in, consent, boolean, terms
onay kutusu, işaret kutusu, kabul ediyorum, onay, izin, evet hayır, koşullar

> A checkbox that can also be indeterminate, for a select-all over rows that are partly selected.
Belirsiz de olabilen bir onay kutusu: satırları kısmen seçili bir “tümünü seç” için.

> indeterminate, select all, partial selection, mixed state, tri-state
belirsiz, tümünü seç, kısmi seçim, karışık durum, üç durumlu

> A checkbox: a box that is checked or not, and the label it is the box of.
Bir onay kutusu: işaretli ya da boş bir kutu ve o kutunun etiketi.

> The box, the label and the supporting text are one target. A press anywhere on them toggles the box, since on a phone the words are most of what a finger can hit, and a screen reader hears one checkbox, named by its label, that says whether it is checked. The box stands on the label's first line, however many lines the label and the supporting text run to. The row takes the theme's touch target, small as the box is.
Kutu, etiket ve yardım metni tek bir hedeftir. Üstlerinde herhangi bir yere basmak kutuyu değiştirir, çünkü telefonda parmağın basabildiği yerin çoğu yazıdır. Ekran okuyucu da tek bir onay kutusu duyar: adı etiketidir ve işaretli olup olmadığını söyler. Kutu, etiket ve yardım metni kaç satır sürerse sürsün, etiketin ilk satırında durur. Kutu ne kadar küçük olursa olsun satır, temanın dokunma hedefi kadar yer tutar.

> Without `onCheckedChange` the checkbox is read-only: it takes no press, no focus and no touch target, and still says its name and its state. `error` turns the box and the supporting text to the danger role and is announced. Checking and unchecking draw the tick on and off while the fill fades in and out: at once under reduced motion.
`onCheckedChange` verilmeyen onay kutusu salt okunurdur: basış ve odak almaz, dokunma hedefi ayırmaz, adını ve durumunu yine söyler. `error` kutuyu ve yardım metnini danger rolüne çevirir ve duyurulur. Kutu işaretlenirken ve boşaltılırken işaret çizilerek gelir ve gider, dolgu da o sırada belirir ve solar: azaltılmış harekette bir anda.

> whether the box is checked.
Kutunun işaretli olup olmadığı.

> called with the value the user asks for, the opposite of `checked`. The checkbox changes nothing by itself: it is checked when `checked` says so. Null makes it read-only.
Kullanıcının istediği değerle, `checked`'in tersiyle çağrılır. Onay kutusu kendiliğinden bir şey değiştirmez: `checked` öyle diyorsa işaretlidir. Null onu salt okunur yapar.

> the row's modifier.
Satırın modifier'ı.

> whether the checkbox can be toggled. One that cannot is drawn in the disabled colours and says so.
Onay kutusunun değiştirilip değiştirilemediği. Değiştirilemeyen kutu devre dışı renklerle çizilir ve devre dışı olduğunu söyler.

> the text beside the box: part of the target, and the checkbox's name for a screen reader.
Kutunun yanındaki yazı: hedefin bir parçasıdır ve ekran okuyucu için onay kutusunun adıdır.

> help under the label, in a smaller type: the message, while `error` is true.
Etiketin altında, daha küçük bir yazıyla duran yardım. `error` true iken mesajın kendisidir.

> whether the value is wrong: the box and the supporting text turn to the danger role, and a screen reader is told the input is invalid.
Değerin yanlış olup olmadığı. Yanlışsa kutu ve yardım metni danger rolüne döner, ekran okuyucuya girdinin geçersiz olduğu söylenir.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this checkbox's own colours: the ones it sets, with the theme's for the rest. A disabled box and one in error keep the theme's.
Bu onay kutusunun kendi renkleri. Verdiği renkler kullanılır, gerisi temadan gelir. Devre dışı kutu ve hatalı kutu temanın renklerinde kalır.

> what a screen reader says for the checkbox: its name where it has no `label`, as in a table's row, or in place of the label.
Ekran okuyucunun onay kutusu için söylediği: bir tablo satırındaki gibi `label` verilmeyen kutunun adıdır ya da etiketin yerine okunur.

> the checkbox's interactions, hoisted. It keeps a source of its own when this is null.
Onay kutusunun dışarı taşınan etkileşimleri. Null verilirse kutu kendi kaynağını tutar.

> where the box stands: before the label, as a list of choices has it, or after it. After it, the box is at the end of the width the row is given, `Modifier.fillMaxWidth()` lining it up with the others, or right after the label where the row is given none; the label wraps in what the box leaves.
kutunun durduğu yer: bir seçenek listesindeki gibi etiketin önü ya da arkası. Arkasındaysa kutu satıra verilen genişliğin sonunda durur, `Modifier.fillMaxWidth()` onu ötekilerle hizalar; satıra genişlik verilmemişse etiketin hemen ardındadır. Etiket kutunun bıraktığı yerde sarar.

> the checkbox's automation key: the row is `Checkbox_<tagKey>`. A toggle is reported as a `Checkbox` event that carries the state the box had, and never its label.
Onay kutusunun otomasyon anahtarı: satır `Checkbox_<tagKey>` etiketini taşır. Her değişiklik bir `Checkbox` olayı olarak bildirilir: olay kutunun basıldığı andaki durumunu taşır, etiketini hiçbir zaman taşımaz.

> A checkbox bound to a form's field: its value, its error and its name come from `field`.
Bir formun alanına bağlı onay kutusu: değeri, hatası ve adı `field`'dan gelir.

> A toggle changes the field and marks it touched, so a rule's message shows after the first toggle, or when the form is submitted, and not on a form nobody has touched. While the field is in error the message takes the place of `supportingText`, rather than standing beside it. The field's id is the checkbox's automation key, `Checkbox_<id>`, and the form can send the focus here when it is submitted with this field in error.
Kutuyu değiştirmek alanı değiştirir ve alanı dokunulmuş sayar. Böylece bir kuralın mesajı kimsenin dokunmadığı bir formda değil, ilk değişiklikten sonra ya da form gönderildiğinde görünür. Alan hatadayken mesaj `supportingText`'in yanında durmaz, yerine geçer. Alanın kimliği onay kutusunun otomasyon anahtarıdır, `Checkbox_<id>`. Form bu alan hatadayken gönderilirse odağı buraya yollayabilir.

> It is an overload of its own and not a parameter of the controlled form, so that a value and a field cannot both be given.
Kontrollü biçimin bir parametresi değil, ayrı bir overload'dur: böylece bir değer ile bir alan birlikte verilemez.

> the field the checkbox shows and changes.
Onay kutusunun gösterdiği ve değiştirdiği alan.

> whether the checkbox can be toggled.
Onay kutusunun değiştirilip değiştirilemediği.

> help under the label, while the field has no error to show there.
Alanın orada gösterecek bir hatası yokken etiketin altında duran yardım.

> what a screen reader says for the checkbox where it has no `label`, or in place of it.
Ekran okuyucunun, `label` verilmeyen onay kutusu için ya da etiketin yerine söylediği.

> A checkbox with a third state: checked, not checked, or some of both.
Üçüncü bir durumu olan onay kutusu: işaretli, boş ya da ikisinden de biraz.

> The third state is what a "select all" shows over a list that is partly selected. It draws a dash, and a screen reader hears it as itself and not as unchecked. What a press leads to is the caller's to say: `onClick` only asks. In everything else it is `PantrixCheckbox`: one target with its label, on the label's first line, read-only without a callback.
Üçüncü durum, bir kısmı seçili bir listenin üstündeki "tümünü seç" kutusunun gösterdiği durumdur. Bir çizgi çizer ve ekran okuyucu onu boş diye değil, olduğu gibi duyar. Bir basışın neye yol açacağını çağıran söyler: `onClick` yalnızca sorar. Geri kalan her şeyde `PantrixCheckbox`'tır: etiketiyle birlikte tek bir hedeftir, etiketin ilk satırında durur, geri çağrı verilmezse salt okunurdur.

> checked, not checked, or indeterminate.
İşaretli, boş ya da belirsiz.

> called when the user presses the checkbox. Null makes it read-only.
Kullanıcı onay kutusuna basınca çağrılır. Null onu salt okunur yapar.

> whether the checkbox can be pressed. One that cannot is drawn in the disabled colours and says so.
Onay kutusuna basılıp basılamadığı. Basılamayan kutu devre dışı renklerle çizilir ve devre dışı olduğunu söyler.

> the checkbox's automation key: the row is `Checkbox_<tagKey>`.
Onay kutusunun otomasyon anahtarı: satır `Checkbox_<tagKey>` etiketini taşır.

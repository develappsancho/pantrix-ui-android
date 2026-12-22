# components/overlay/multiselect/MultiSelect.kt

> Several choices out of a list the control opens under itself, each option a check box, in a text field's own box; the list can be searched, options can have icons and can be disabled one by one, and it binds to a form's field.
Kontrolün kendi altında açtığı bir listeden birden çok seçim, her seçenek bir onay kutusu, bir yazı alanının kutusunda; listede aranabilir, seçeneklerin ikonları olabilir ve tek tek devre dışı bırakılabilir; bir formun alanına bağlanır.

> multiple choice, multi dropdown, checkbox dropdown, tags input, filter list, combobox
çoklu seçim, çok seçimli liste, onay kutulu liste, etiket girişi, süzgeç listesi

> Several choices out of a list the control opens: the projects a page is narrowed to, the days a shop is open.
Kontrolün açtığı bir listeden birden çok seçim: bir sayfanın daraltıldığı projeler, bir dükkânın açık olduğu günler.

> It is a `PantrixSelect` whose list takes several choices. The box is a text field's, with a chevron at its end and a field's label, placeholder, error and supporting text, and the list opens under it, as wide as the box. Every option is a check box: a press ticks it or clears it, and the list stays open for the next. A press outside the list, Escape and back close it. What is chosen is its caller's and not the control's: it is given `selected` and asks for another set with `onSelectionChange`.
Listesi birden çok seçim alan bir `PantrixSelect`'tir. Kutusu bir metin alanının kutusudur: sonunda bir ok vardır, bir alanın etiketini, yer tutucusunu, hatasını ve yardım metnini taşır. Liste kutunun altında, kutuyla aynı genişlikte açılır. Her seçenek bir onay kutusudur: basmak işaretler ya da işareti kaldırır ve liste bir sonraki seçim için açık kalır. Listenin dışına basmak, Escape ve geri tuşu listeyi kapatır. Seçim kontrolün değil çağıranındır: kontrole `selected` verilir, kontrol de `onSelectionChange` ile yeni bir küme ister.

> The box shows the labels of what is chosen, in the options' order with a comma between them and cut at one line, or `valueText` where a caller would rather say it another way: a count, or one word for all of them. With nothing chosen it shows its placeholder. Asked how wide it would be, as `Modifier.width(IntrinsicSize.Max)` asks, it answers as a `PantrixSelect` does, with what the longest of its options needs, whatever is chosen.
Kutu seçilenlerin etiketlerini seçeneklerin sırasıyla, aralarında virgülle ve tek satırda kesilmiş olarak gösterir. Çağıran bunu başka türlü söylemek isterse kutu `valueText`'i gösterir: bir sayı ya da hepsi için tek bir söz. Hiçbir şey seçili değilken yer tutucusunu gösterir. Ne kadar geniş olacağı sorulduğunda, `Modifier.width(IntrinsicSize.Max)`'in sorduğu gibi, bir `PantrixSelect` gibi cevap verir: ne seçili olursa olsun, en uzun seçeneğinin gerektirdiğiyle.

> The keyboard is a select's. Opened by the keyboard the list takes the focus on the first chosen option, or on its first; the arrows walk the options and go round, Home and End go to the first and the last, and Enter and the space bar tick or clear. With `searchable` the list has a field that narrows the options, at its edge nearest the box: at its top under the box, at its foot where the list opens above it. The focus stays in that field, and the keyboard's action ticks or clears the marked option.
Klavyesi Select'inkidir. Klavyeyle açılınca liste odağı seçili ilk seçeneğe alır, seçili yoksa ilk seçeneğine. Ok tuşları seçenekler arasında gezer ve sondan başa döner, Home ve End ilk ve son seçeneğe gider, Enter ve boşluk işaretler ya da işareti kaldırır. `searchable` ile listede seçenekleri daraltan bir alan olur, kutuya en yakın kenarında: kutunun altında açılınca en üstte, kutunun üstünde açılınca en altta. Odak o alanda kalır ve klavyenin onay tuşu okların durduğu seçeneği işaretler ya da işaretini kaldırır.

> It shares a select's style and colours, `SelectStyle` and `SelectColors`, and a text field's for its box: a product that restyles its selects restyles these with them.
Stili ve renkleri Select'inkilerdir, `SelectStyle` ve `SelectColors`, kutusununkiler de bir metin alanınınkilerdir: Select'lerini yeniden biçimlendiren bir ürün bunları da onlarla birlikte biçimlendirmiş olur.

> the choices, in the order they are shown. With none, the list says so.
Seçenekler, gösterildikleri sırayla. Hiç seçenek yoksa liste bunu söyler.

> the values that are chosen now: every option whose value is among them is ticked.
Şu an seçili olan değerler: değeri bunların arasında olan her seçenek işaretlidir.

> asked for another set, with the whole of it: the one before with the pressed option's value put in or taken out.
Yeni bir küme istemek için kümenin tamamıyla çağrılır: basılan seçeneğin değeri eklenmiş ya da çıkarılmış önceki küme.

> the modifier of the whole field: its label, its box and what is under it.
Alanın bütününün modifier'ı: etiketinin, kutusunun ve kutunun altındakilerin.

> whether the list can be opened. One that cannot be takes no focus, is drawn in the disabled colours and says so.
Listenin açılıp açılamayacağı. Listesi açılamayan kontrol odak almaz, devre dışı renklerle çizilir ve devre dışı olduğunu söyler.

> what the choice is, written above the box: the field's name for a screen reader, and what its list is announced as.
Seçimin ne olduğu. Kutunun üstüne yazılır ve ekran okuyucu için alanın adıdır, listesi de bu adla duyurulur.

> shown in the box while nothing is chosen.
Hiçbir şey seçili değilken kutuda gösterilir.

> help under the box. With `error` it is the message that says what to put right, which a screen reader announces as the error.
Kutunun altındaki yardım metni. `error` ile birlikte neyin düzeltileceğini söyleyen mesajdır ve ekran okuyucu onu hata olarak duyurur.

> whether the choice is wrong: the border, the label and the supporting text turn to the danger role, and a screen reader is told.
Seçimin hatalı olup olmadığı: kenar, etiket ve yardım metni danger rolüne döner, ekran okuyucuya da söylenir.

> what the box shows while something is chosen, in place of the chosen labels.
Bir şey seçiliyken kutunun, seçili etiketlerin yerine gösterdiği metin.

> whether the list has a field to search its options by.
Listede seçenekleri aramak için bir alan olup olmadığı.

> what the search field shows while it is empty, and what it is called. The theme's word for a search where it is null.
Arama alanının boşken gösterdiği metin ve alanın adı. Bu null ise temanın arama için kullandığı sözcüktür.

> this call's own `SelectStyle`, the one its list is drawn with: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi `SelectStyle`'ı, listesinin çizildiği stil: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this call's own `TextFieldStyle`, the one its box is drawn with: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi `TextFieldStyle`'ı, kutusunun çizildiği stil: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> its list's own colours, in place of the theme's roles: the ones it sets are used, and the rest stay the theme's. The check boxes are the theme's.
Listesinin kendi renkleri, temanın rollerinin yerine: verdikleri kullanılır, gerisi temanın kalır. Onay kutuları temanın renklerindedir.

> its box's own colours, as a text field takes them. A disabled one is drawn in the theme's disabled colours whatever is given.
Kutusunun kendi renkleri, bir metin alanının aldığı gibi. Devre dışı kontrol, ne verilirse verilsin temanın devre dışı renkleriyle çizilir.

> what a screen reader says for the field: its name where it has no `label`.
Ekran okuyucunun alan için söylediği: `label` verilmeyen alanın adıdır.

> the field's interactions, hoisted: its focus, its hover and its presses. It keeps a source of its own when this is null.
Alanın dışarı taşınan etkileşimleri: odağı, üstündeki fare ve basışları. Null verilirse alan kendi kaynağını tutar.

> how the list is shown: under the field, by default; as a sheet from the bottom of the window, its title the field's label; or the one in a narrow window and the other in a wider one. Chosen as the list opens, it stays until the list has closed.
listenin nasıl gösterildiği: varsayılan alanın altında; pencerenin altından bir sheet olarak, başlığı alanın etiketi; ya da dar bir pencerede biri, daha geniş pencerede öteki. Liste açılırken seçilir, kapanana kadar kalır.

> what stands under the list's options, whatever is searched: a note on what the list holds. It is given the list's quieter colour and the footnote type. Null for nothing there.
Ne aranırsa aransın listenin seçeneklerinin altında duran: listenin neyi tuttuğuna dair bir not. Listenin daha sessiz rengini ve footnote yazısını alır. Orada bir şey olmaması için null.

> what the list says where it has no rows to show, given what is searched (empty where nothing is): a line of the app's own, or a control, as a Try again for options that could not be read. The theme's words where it is null.
listenin gösterecek satırı olmadığında ne dediği, aranan verilerek (hiçbir şey aranmıyorsa boş): uygulamanın kendi bir satırı ya da bir kontrol, okunamayan seçenekler için bir Yeniden dene gibi. Null ise temanın sözleri.

> whether the options are still being read: rows of placeholders stand after those there are.
seçeneklerin hâlâ okunup okunmadığı: olanların ardından yer tutucu satırlar durur.

> the title of the list shown as a sheet, where it is to be other than `label`.
sheet olarak gösterilen listenin başlığı, `label`'dan başka olacaksa.

> the field's automation key: the field is `MultiSelect_<tagKey>`, its list `MultiSelectList_<tagKey>`, the list's search field `MultiSelectSearch_<tagKey>`, and its options are named inside it, `MultiSelect_<tagKey>.MultiSelectOption_<option's key>`. It reports that its list opened and that an option was ticked or cleared, by the option's key and never by its label.
Alanın otomasyon anahtarı: alan `MultiSelect_<tagKey>`, listesi `MultiSelectList_<tagKey>`, listenin arama alanı `MultiSelectSearch_<tagKey>` diye etiketlenir, seçenekleri de onun içinde adlandırılır: `MultiSelect_<tagKey>.MultiSelectOption_<option's key>`. Listesinin açıldığını ve bir seçeneğin işaretlendiğini ya da işaretinin kaldırıldığını bildirir: seçeneğin anahtarıyla, hiçbir zaman etiketiyle değil.

> A multi select bound to a form's field: its choices, its error and its name come from `field`.
Bir formun alanına bağlı MultiSelect: seçimleri, hatası ve adı `field`'dan gelir.

> A tick or a clearing changes the field and marks it touched, so a rule's message shows after the first of them, or when the form is submitted, and not on a form nobody has touched. While the field is in error the message takes the place of `supportingText`, rather than standing beside it. The field's id is the automation key, `MultiSelect_<id>`, with its options inside it, and the form can send the focus here when it is submitted with this field in error.
Bir işaretleme ya da bir işaretin kaldırılması alanı değiştirir ve dokunulmuş sayar. Bu yüzden bir kuralın mesajı bunların ilkinden sonra ya da form gönderildiğinde görünür, kimsenin dokunmadığı bir formda görünmez. Alan hatalıyken mesaj `supportingText`'in yanında durmaz, onun yerini alır. Alanın kimliği otomasyon anahtarıdır, `MultiSelect_<id>`, seçenekleri de onun içindedir. Form, bu alan hatalıyken gönderildiğinde odağı buraya yollayabilir.

> It is an overload of its own and not a parameter of the controlled form, so that a set and a field cannot both be given.
Kontrollü biçimin bir parametresi değil, ayrı bir overload'dur: böylece bir küme ile bir alan birlikte verilemez.

> the field the control shows and changes: a set of the options' values.
Kontrolün gösterdiği ve değiştirdiği alan: seçeneklerin değerlerinden oluşan bir küme.

> the choices, in the order they are shown.
Seçenekler, gösterildikleri sırayla.

> whether the list can be opened.
Listenin açılıp açılamayacağı.

> what the choice is, written above the box: the field's name for a screen reader.
Seçimin ne olduğu. Kutunun üstüne yazılır ve ekran okuyucu için alanın adıdır.

> help under the box, while the field has no error to show there.
Kutunun altındaki yardım metni: alanın orada gösterecek bir hatası olmadığı sürece.

> what the search field shows while it is empty, and what it is called.
Arama alanının boşken gösterdiği metin ve alanın adı.

> this call's own `SelectStyle`, the one its list is drawn with.
Bu çağrının kendi `SelectStyle`'ı, listesinin çizildiği stil.

> this call's own `TextFieldStyle`, the one its box is drawn with.
Bu çağrının kendi `TextFieldStyle`'ı, kutusunun çizildiği stil.

> its list's own colours: the ones it sets, with the theme's for the rest.
Listesinin kendi renkleri: verdikleri kullanılır, gerisi temanın kalır.

> its box's own colours, as a text field takes them.
Kutusunun kendi renkleri, bir metin alanının aldığı gibi.

> what a screen reader says for the field where it has no `label`.
`label` verilmeyen alan için ekran okuyucunun söylediği.

> the field's interactions, hoisted. It keeps a source of its own when this is null.
Alanın dışarı taşınan etkileşimleri. Null verilirse alan kendi kaynağını tutar.

> how the list is shown: under the field, as a sheet, or by the window's width.
listenin nasıl gösterildiği: alanın altında, bir sheet olarak ya da pencerenin genişliğine göre.

> what stands under the list's options: a note on what the list holds.
Listenin seçeneklerinin altında duran: listenin neyi tuttuğuna dair bir not.

> what the list says where it has no rows to show, given what is searched.
listenin gösterecek satırı olmadığında, aranan verilerek, ne dediği.

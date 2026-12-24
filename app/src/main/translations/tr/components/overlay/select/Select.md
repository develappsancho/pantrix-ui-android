# components/overlay/select/Select.kt

> One choice out of a list the control opens under itself, in a text field's own box; the list can be searched, options can have icons and can be disabled one by one, and it binds to a form's field.
Kontrolün kendi altında açtığı bir listeden tek bir seçim, bir yazı alanının kutusunda; listede aranabilir, seçeneklerin ikonları olabilir ve tek tek devre dışı bırakılabilir; bir formun alanına bağlanır.

> dropdown, picker, combobox, options, single select, searchable dropdown
açılır liste, açılır menü, seçici, seçim kutusu, seçenekler, aranabilir liste

> One option of a `PantrixSelect`, and of a `PantrixMultiSelect`: the value it stands for, its label, the group it is listed in, and a key for automation.
Bir `PantrixSelect`'in ve bir `PantrixMultiSelect`'in bir seçeneği: karşılık geldiği değer, etiketi, listelendiği grup ve otomasyon için bir anahtar.

> What the select gives to its caller when the option is chosen, and compares with what is chosen by `==`.
Seçenek seçilince select'in çağırana verdiği ve seçili olanla `==` ile karşılaştırdığı değer.

> The visible text, the option's name for a screen reader, and what a search looks in.
Görünen metin, seçeneğin ekran okuyucudaki adı ve aramanın baktığı yer.

> Drawn before the label, in the label's colour, or null for none. A screen reader passes over it.
Etiketin önüne, etiketin renginde çizilir. İkon olmayacaksa null verilir. Ekran okuyucu onu atlar.

> Whether the option can be chosen. One that cannot is drawn in the disabled colour, takes no press, and is passed over by the keyboard. It stays in the list: what cannot be chosen is still there to be read.
Seçeneğin seçilip seçilemeyeceği. Seçilemeyen seçenek devre dışı renkle çizilir, basış almaz ve klavye onu atlar. Listede kalır: seçilemeyen şey yine de okunmak için oradadır.

> The name of the group the option is listed in, as custom events apart from screens, or null for none. The options of one group stand one after another under its name, with how many of them the list shows at the name's end: a run of options of one group has one header, so options are given in their groups' order. The header is read as a heading, is no stop for the keyboard, and counts what a search has left. A search does not look in it.
Seçeneğin listelendiği grubun adı, ekranlardan ayrı özel olaylar gibi; grup yoksa null. Bir grubun seçenekleri adının altında art arda durur, adın sonunda listenin onlardan kaçını gösterdiği yazar: bir grubun art arda gelen seçeneklerinin tek bir başlığı vardır, bu yüzden seçenekler gruplarının sırasıyla verilir. Başlık bir başlık olarak okunur, klavye için bir durak değildir ve aramanın bıraktığını sayar. Arama ona bakmaz.

> A line under the label, smaller and in the list's quieter colour, or null for none: what the option gives, as what a role may do under its name. A screen reader hears it after the label. It is cut at two lines, and a search does not look in it.
Etiketin altında, daha küçük ve listenin sessiz renginde bir satır; yoksa null: seçeneğin ne verdiği, bir rolün adının altında ne yapabileceği gibi. Ekran okuyucu onu etiketten sonra duyar. İki satırda kesilir ve arama ona bakmaz.

> What stands before the label in place of `icon`: a mark of the app's own, as a role's dot in its colour or a workspace's initials. It is given the label's colour as its content colour, and stands in the box too while the option is chosen. A screen reader passes over it unless it says something of its own.
`icon`'un yerine etiketin önünde duran: uygulamanın kendi işareti, bir rolün kendi rengindeki noktası ya da bir çalışma alanının baş harfleri gibi. İçerik rengi olarak etiketin rengini alır ve seçenek seçiliyken kutuda da durur. Kendisi bir şey söylemedikçe ekran okuyucu onu atlar.

> The option's automation key, the same in every language: the option is `SelectOption_<tagKey>`, or `SelectOption_<index>` without one, inside the tag of a select that has a key: `Select_country.SelectOption_tr`. In a multi select it is `MultiSelectOption_<tagKey>`, inside `MultiSelect_<the control's key>`.
Seçeneğin her dilde aynı olan otomasyon anahtarı: seçenek `SelectOption_<tagKey>` olur, anahtar verilmezse `SelectOption_<index>`. Anahtarı olan bir select'in etiketinin içindedir: `Select_country.SelectOption_tr`. MultiSelect'te `MultiSelectOption_<tagKey>` olur, `MultiSelect_<the control's key>` içinde.

> One choice out of a list the control opens: a country, a currency, a plan.
Kontrolün açtığı bir listeden tek bir seçim: bir ülke, bir para birimi, bir plan.

> It is a text field's box with a chevron at its end, with a field's label, placeholder, error and supporting text, and a list that opens under the box, as wide as the box. What is chosen is its caller's and not the control's: it is given `selected` and asks for another with `onSelect`. A press on the field opens the list, and so do Enter and the space bar while the field has the focus. Choosing an option closes it, and so do a press outside it, Escape, back and a page that scrolls the box out of view, which choose nothing. While the list is open the box is drawn as a field with the focus.
Sonunda bir ok olan bir metin alanı kutusudur: bir alanın etiketini, yer tutucusunu, hatasını ve yardım metnini taşır. Listesi kutunun altında, kutuyla aynı genişlikte açılır. Seçim kontrolün değil çağıranındır: kontrole `selected` verilir, kontrol de `onSelect` ile yenisini ister. Alana basmak listeyi açar, odak alandayken Enter ve boşluk da açar. Bir seçeneği seçmek listeyi kapatır. Dışına basmak, Escape, geri tuşu ve kutuyu görünmez olana kadar kaydıran bir sayfa da kapatır, ama hiçbir şey seçmez. Liste açıkken kutu odaklı bir alan gibi çizilir.

> By itself the field is as wide as a text field, and its box grows with a choice longer than that. Asked how wide it would be, it answers with what the longest of its options needs, in the box and in a row of the list, with its placeholder and its label: `Modifier.width(IntrinsicSize.Max)` makes a select that is no wider than its options and as wide whichever of them is chosen, as one in a toolbar or in a table's foot is. An option's own mark (`SelectOption.leading`) counts as an icon there, and `trailing` is not counted: a select with a wider mark, or with a note at its box's end, is given a width.
Alan kendi başına bir metin alanı kadar geniştir ve kutusu ondan uzun bir seçimle büyür. Ne kadar geniş olacağı sorulduğunda en uzun seçeneğinin, kutuda ve listenin bir satırında, gerektirdiğiyle cevap verir; yer tutucusu ve etiketi de hesaba girer. `Modifier.width(IntrinsicSize.Max)` seçeneklerinden geniş olmayan ve hangisi seçilirse seçilsin aynı genişlikte kalan bir select kurar: bir araç çubuğundaki ya da bir tablonun ayağındaki gibi. Bir seçeneğin kendi işareti (`SelectOption.leading`) orada bir ikon sayılır, `trailing` sayılmaz: daha geniş bir işareti ya da kutusunun sonunda bir notu olan bir select'e genişliği verilir.

> The list hangs under the box, over the field's help where it has any, never closer than the style's margin to the edges of the window, its system bars or the keyboard. It opens there where the room holds three of its rows, or all of them where it has fewer, and is as tall as that room at the most, its rows scrolling. With less room than that it opens above the box, and with too little on both sides it lies over the box. Once open it stays on its side while one of its rows has room there: the keyboard, which comes as the list is used, makes it shorter where it is. More options than fit its tallest height scroll, and it opens with the chosen one in view. That option is marked by its row's fill and a tick, and not by a colour alone.
Liste kutunun altından sarkar ve alanın yardım metni varsa onu örter. Pencerenin kenarlarına, sistem çubuklarına ve klavyeye stilin kenar boşluğundan fazla yaklaşmaz. Orada, yer üç satırını ya da daha az satırı varsa hepsini alıyorsa açılır; en çok o yer kadar uzundur ve satırları kayar. Yer bundan azsa kutunun üstünde açılır, iki yanında da yer çok azsa kutuyu örter. Açıldıktan sonra, bir satırına yer kaldığı sürece kendi yanında kalır: liste kullanılırken gelen klavye onu olduğu yerde kısaltır. En çok yüksekliğine sığmayan seçenekler kayar ve liste seçili seçenek görünür hâlde açılır. O seçenek satırının dolgusuyla ve bir onay işaretiyle belli olur, yalnızca bir renkle değil.

> Opened by the keyboard the list takes the focus on the chosen option, or on its first. The arrows walk the options and go round from the last to the first, Home and End go to the first and the last, and Enter and the space bar choose. Opened by a touch or a click no option shows the focus, and the first arrow moves on from the chosen one. Once the list has closed the focus is on the field again.
Klavyeyle açılınca liste odağı seçili seçeneğe alır, seçili yoksa ilk seçeneğine. Ok tuşları seçenekler arasında gezer ve sondan başa döner, Home ve End ilk ve son seçeneğe gider, Enter ve boşluk seçer. Dokunarak ya da tıklayarak açılınca hiçbir seçenek odak göstermez ve ilk ok tuşu seçili olandan devam eder. Liste kapanınca odak yine alandadır.

> With `searchable` the list has a field that narrows the options to those whose label holds what is typed, and the list is as short as the options that are left. The field is at the list's edge next to the box, its top, or its bottom where the list is above the box, so that it stays where it is while the list gets shorter. The focus stays in that field: the arrows move a mark among the options that match, and the keyboard's action chooses the marked one, which is the first match as soon as something is typed.
`searchable` ile listede, seçenekleri etiketinde yazılanı taşıyanlara daraltan bir alan olur ve liste kalan seçenekler kadar kısalır. Alan listenin kutuya bakan kenarındadır: üst kenarında, liste kutunun üstündeyse alt kenarında. Böylece liste kısalırken alan yerinde kalır. Odak o alanda kalır: ok tuşları eşleşen seçenekler arasında bir işareti gezdirir, klavyenin onay tuşu işaretli olanı seçer. Bir şey yazılır yazılmaz işaret ilk eşleşendedir.

> Use it for a list short enough to read, or one worth searching. Two or three choices that should all be in view are a radio group or a segment button, actions are a menu, and several values at once are a `PantrixMultiSelect`.
Okunacak kadar kısa ya da aranmaya değer bir liste içindir. Hepsi birden görünmesi gereken iki üç seçenek için radyo grubu ya da segment düğmesi, işler için menü, aynı anda birden çok değer için `PantrixMultiSelect` kullanılır.

> the choices, in the order they are shown. With none, the list says so.
Seçenekler, gösterildikleri sırayla. Hiç seçenek yoksa liste bunu söyler.

> what is chosen now: the first option whose value it equals. A value no option has is nothing chosen, and so is null, unless an option stands for it.
Şu an seçili olan: değeri buna eşit olan ilk seçenek. Hiçbir seçenekte olmayan bir değer, hiçbir şeyin seçili olmadığı anlamına gelir. Onu temsil eden bir seçenek yoksa null da öyledir.

> asked for another choice, with the option's value. It is asked for the chosen one again too.
Yeni bir seçim istemek için seçeneğin değeriyle çağrılır. Seçili olan yeniden seçilince de çağrılır.

> the modifier of the whole field: its label, its box and what is under it. `fillMaxWidth()` fills a form's column, and `width(IntrinsicSize.Max)` is as wide as the options need.
Alanın bütününün modifier'ı: etiketinin, kutusunun ve kutunun altındakilerin. `fillMaxWidth()` bir formun sütununu doldurur, `width(IntrinsicSize.Max)` seçeneklerin gerektirdiği kadar geniştir.

> whether the list can be opened. A select that cannot be takes no focus, is drawn in the disabled colours and says so.
Listenin açılıp açılamayacağı. Listesi açılamayan select odak almaz, devre dışı renklerle çizilir ve devre dışı olduğunu söyler.

> what the choice is, written above the box: the field's name for a screen reader, and what its list is announced as.
Seçimin ne olduğu. Kutunun üstüne yazılır ve ekran okuyucu için alanın adıdır, listesi de bu adla duyurulur.

> shown in the box while nothing is chosen.
Hiçbir şey seçili değilken kutuda gösterilir.

> help under the box. With `error` it is the message that says what to put right, which a screen reader announces as the error.
Kutunun altındaki yardım metni. `error` ile birlikte neyin düzeltileceğini söyleyen mesajdır ve ekran okuyucu onu hata olarak duyurur.

> whether the choice is wrong: the border, the label and the supporting text turn to the danger role, and a screen reader is told.
Seçimin hatalı olup olmadığı: kenar, etiket ve yardım metni danger rolüne döner, ekran okuyucuya da söylenir.

> whether the list has a field to search its options by.
Listede seçenekleri aramak için bir alan olup olmadığı.

> what the search field shows while it is empty, and what it is called. The theme's word for a search where it is null.
Arama alanının boşken gösterdiği metin ve alanın adı. Bu null ise temanın arama için kullandığı sözcüktür.

> this call's own style, the one its list is drawn with: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili, listesinin çizildiği stil: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this call's own `TextFieldStyle`, the one its box is drawn with: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi `TextFieldStyle`'ı, kutusunun çizildiği stil: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> its list's own colours, in place of the theme's roles: the ones it sets are used, and the rest stay the theme's.
Listesinin kendi renkleri, temanın rollerinin yerine: verdikleri kullanılır, gerisi temanın kalır.

> its box's own colours, as a text field takes them. A disabled select is drawn in the theme's disabled colours whatever is given.
Kutusunun kendi renkleri, bir metin alanının aldığı gibi. Devre dışı bir select, ne verilirse verilsin temanın devre dışı renkleriyle çizilir.

> what a screen reader says for the field: its name where it has no `label`, as a select in a toolbar has none.
Ekran okuyucunun alan için söylediği: `label`'ı yokken alanın adıdır, bir araç çubuğundaki select'te olduğu gibi.

> the field's interactions, hoisted: its focus, its hover and its presses. It keeps a source of its own when this is null.
Alanın dışarı taşınan etkileşimleri: odağı, üstündeki fare ve basışları. Null verilirse alan kendi kaynağını tutar.

> how the list is shown: under the field, by default; as a sheet from the bottom of the window, its title the field's label or `sheetTitle`; or the one in a narrow window and the other in a wider one. Chosen as the list opens, it stays until the list has closed.
listenin nasıl gösterildiği: varsayılan olarak alanın altında; pencerenin altından bir sheet olarak, başlığı alanın etiketi ya da `sheetTitle`; ya da dar pencerede biri, daha geniş pencerede öteki. Liste açılırken seçilir, liste kapanana kadar kalır.

> what stands under the list's options, whatever is searched: a note on what the list holds. It is given the list's quieter colour and the footnote type, and takes nothing of the keyboard's walk unless it holds a control. Null for nothing there.
Ne aranırsa aransın listenin seçeneklerinin altında duran: listenin neyi tuttuğuna dair bir not. Listenin daha sessiz rengini ve footnote yazısını alır, bir kontrol tutmadıkça klavyenin gezintisine katılmaz. Orada bir şey olmaması için null.

> a note at the box's end, after the choice, in the help's quieter colour and the footnote type: what kind of thing the choice is, as an event's kind after its name. Shown while something is chosen.
kutunun sonunda, seçimin ardından, yardımın sessiz renginde ve dipnot yazısında bir not: seçimin ne tür bir şey olduğu, bir olayın adının ardından türü gibi. Bir şey seçiliyken gösterilir.

> what the list says where it has no rows to show, given what is searched (empty where nothing is): a line of the app's own, or a control, as a Try again for options that could not be read. In the list's quieter colour and the label's type. The theme's `noOptions` and `noMatches` where it is null.
listenin gösterecek satırı olmadığında ne dediği, aranan verilerek (hiçbir şey aranmıyorsa boş): uygulamanın kendi bir satırı ya da bir kontrol, okunamayan seçenekler için bir Yeniden dene gibi. Listenin sessiz renginde ve etiketin yazısında. Null ise temanın `noOptions` ve `noMatches`'i.

> whether the options are still being read: rows of placeholders stand after those there are, and a screen reader hears that the list is loading. The list says nothing of being empty meanwhile.
seçeneklerin hâlâ okunup okunmadığı: olanların ardından yer tutucu satırlar durur ve ekran okuyucu listenin yüklendiğini duyar. Liste bu arada boş olduğu hakkında bir şey söylemez.

> the title of the list shown as a sheet, where it is to be other than `label`: what the choice is for, where the field has no label over it.
sheet olarak gösterilen listenin başlığı, `label`'dan başka olacaksa: alanın üstünde bir etiket yoksa seçimin ne için olduğu.

> the field's automation key: the field is `Select_<tagKey>`, its list `SelectList_<tagKey>`, the list's search field `SelectSearch_<tagKey>`, and its options are named inside it, `Select_<tagKey>.SelectOption_<option's key>`. It reports that its list opened and that an option was chosen, by the option's key and never by its label.
Alanın otomasyon anahtarı: alan `Select_<tagKey>`, listesi `SelectList_<tagKey>`, listenin arama alanı `SelectSearch_<tagKey>` diye etiketlenir, seçenekleri de onun içinde adlandırılır: `Select_<tagKey>.SelectOption_<option's key>`. Listesinin açıldığını ve bir seçeneğin seçildiğini bildirir: seçeneğin anahtarıyla, hiçbir zaman etiketiyle değil.

> A select bound to a form's field: its choice, its error and its name come from `field`.
Bir formun alanına bağlı select: seçimi, hatası ve adı `field`'dan gelir.

> A choice changes the field and marks it touched, so a rule's message shows after the first choice, or when the form is submitted, and not on a form nobody has touched. While the field is in error the message takes the place of `supportingText`, rather than standing beside it. The field's id is the select's automation key, `Select_<id>`, with its options inside it, and the form can send the focus here when it is submitted with this field in error.
Bir seçim alanı değiştirir ve dokunulmuş sayar. Bu yüzden bir kuralın mesajı ilk seçimden sonra ya da form gönderildiğinde görünür, kimsenin dokunmadığı bir formda görünmez. Alan hatalıyken mesaj `supportingText`'in yanında durmaz, onun yerini alır. Alanın kimliği select'in otomasyon anahtarıdır, `Select_<id>`, seçenekleri de onun içindedir. Form, bu alan hatalıyken gönderildiğinde odağı buraya yollayabilir.

> A choice that has to be made is a field of a nullable value that starts at null, with `Rules.required`. Its options are options of the value itself: a `SelectOption<String>` is an option of a `FormField<String?>`.
Yapılması zorunlu bir seçim, null olabilen bir değerin null ile başlayan alanı ve `Rules.required` ile kurulur. Seçenekleri değerin kendisinin seçenekleridir: bir `SelectOption<String>`, bir `FormField<String?>`'in seçeneğidir.

> It is an overload of its own and not a parameter of the controlled form, so that a choice and a field cannot both be given.
Kontrollü biçimin bir parametresi değil, ayrı bir overload'dur: böylece bir seçim ile bir alan birlikte verilemez.

> the field the select shows and changes.
Select'in gösterdiği ve değiştirdiği alan.

> the choices, in the order they are shown.
Seçenekler, gösterildikleri sırayla.

> the modifier of the whole field: its label, its box and what is under it.
Alanın bütününün modifier'ı: etiketinin, kutusunun ve kutunun altındakilerin.

> whether the list can be opened.
Listenin açılıp açılamayacağı.

> what the choice is, written above the box: the field's name for a screen reader.
Seçimin ne olduğu. Kutunun üstüne yazılır ve ekran okuyucu için alanın adıdır.

> help under the box, while the field has no error to show there.
Kutunun altındaki yardım metni: alanın orada gösterecek bir hatası olmadığı sürece.

> what the search field shows while it is empty, and what it is called.
Arama alanının boşken gösterdiği metin ve alanın adı.

> this call's own style, the one its list is drawn with: over every enclosing one and under the density.
Bu çağrının kendi stili, listesinin çizildiği stil: çevresindeki her stili ezer, yoğunluk ona da uygulanır.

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

> a note at the box's end, after the choice, while something is chosen.
bir şey seçiliyken kutunun sonunda, seçimin ardından bir not.

> what the list says where it has no rows to show, given what is searched.
listenin gösterecek satırı olmadığında, aranan verilerek, ne dediği.

> whether the options are still being read: rows of placeholders stand after those there are.
seçeneklerin hâlâ okunup okunmadığı: olanların ardından yer tutucu satırlar durur.

> the title of the list shown as a sheet, where it is to be other than `label`.
sheet olarak gösterilen listenin başlığı, `label`'dan başka olacaksa.

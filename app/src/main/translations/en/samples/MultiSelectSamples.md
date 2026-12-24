# samples/MultiSelectSamples.kt

> Projeler
Projects

> Bir listeyi projelere göre daraltan süzgeç. Her satır bir onay kutusudur: basmak işaretler ya da kaldırır ve liste açık kalır. Kutu, işaretlilerin etiketlerini seçeneklerin sırasıyla gösterir; hiçbiri işaretli değilken yer tutucuyu. Burada hiçbiri işaretli değilken bütün projeler gösterilir, kutu da bunu yer tutucusuyla söyler.
A filter that narrows a list by project. Every row is a check box: a press ticks it or clears it, and the list stays open. The box shows the labels of what is ticked, in the options' order, and the placeholder while nothing is ticked. Here all the projects are shown while none is ticked, and the box says so in its placeholder.

> Etiketi yoktur; adını ekran okuyucuya `contentDescription` söyler. Kartın "Son olay" satırı `onSelectionChange`'in en son ne istediğini yazar; öteki örneklerin çoğunda da aynı satır vardır.
It has no label; `contentDescription` tells a screen reader its name. The card's "Last event" line says what `onSelectionChange` last asked for; most of the other examples have the same line.

> "Tüm projeler gösteriliyor"
"Showing all projects"

> "${it.size} proje işaretli"
"Projects selected: ${it.size}"

> "Tüm projeler (${PROJECTS.size})"
"All projects (${PROJECTS.size})"

> "Projeler"
"Projects"

> "${it.size} gün işaretli"
"Days selected: ${it.size}"

> "Açık günler"
"Open days"

> "Kapalı"
"Closed"

> "${chosen.size} gün"
"${chosen.size} days"

> "${it.size} dil işaretli"
"Languages selected: ${it.size}"

> "Bildiğiniz diller"
"Languages you know"

> "Dil seçin"
"Choose languages"

> "Dil ara…"
"Search languages…"

> "${it.size} bildirim kanalı işaretli"
"Notification channels selected: ${it.size}"

> "Bildirim kanalları"
"Notification channels"

> "Bildirim yok"
"No notifications"

> "SMS ve arama bu planda yok."
"SMS and calls are not in this plan."

> "En az bir rol seçin"
"Choose at least one role"

> "Roller"
"Roles"

> "Rol seçin"
"Choose roles"

> "Bir kişinin birden çok rolü olabilir."
"A person can have more than one role."

> "Davet et"
"Invite"

> "Davet gönderildi: ${roles.value.size} rol"
"Invitation sent. Roles: ${roles.value.size}"

> "Sıfırla"
"Reset"

> "Form sıfırlandı"
"Form reset"

> "Rolleri yalnızca yönetici değiştirebilir."
"Only an admin can change the roles."

> "Teslimat günleri"
"Delivery days"

> "Gün seçin"
"Choose days"

> "Rorty Compose Android"
"Rorty Compose Android"

> "Rorty Android"
"Rorty Android"

> "Rorty Wear OS"
"Rorty Wear OS"

> "Rorty Android TV"
"Rorty Android TV"

> "Pazartesi"
"Monday"

> "Salı"
"Tuesday"

> "Çarşamba"
"Wednesday"

> "Perşembe"
"Thursday"

> "Cuma"
"Friday"

> "Cumartesi"
"Saturday"

> "Pazar"
"Sunday"

> "Kotlin"
"Kotlin"

> "Java"
"Java"

> "Swift"
"Swift"

> "Dart"
"Dart"

> "TypeScript"
"TypeScript"

> "JavaScript"
"JavaScript"

> "Python"
"Python"

> "Go"
"Go"

> "Rust"
"Rust"

> "C#"
"C#"

> "Ruby"
"Ruby"

> "E-posta"
"Email"

> "SMS"
"SMS"

> "Anlık bildirim"
"Push notification"

> "Telefon araması"
"Phone call"

> "Yönetici"
"Admin"

> "Düzenleyici"
"Editor"

> "İzleyici"
"Viewer"

> Özet metni
Summary text

> `valueText` verilince kutu, bir şey işaretliyken etiketlerin yerine onu yazar: burada "5 gün". Çok seçenek işaretlenince kutu taşmaz.
Given `valueText`, the box shows it in place of the labels while something is ticked: here "5 days". With many options ticked the box does not overflow.

> Hiçbiri işaretli değilken yine yer tutucu görünür: bütün günlerin işaretini kaldır, kutu "Kapalı" yazar.
With nothing ticked the placeholder still shows: clear every day and the box says "Closed".

> Aranabilir
Searchable

> `searchable = true` listeye bir arama alanı koyar: yazdıkça seçenekler daralır. Odak arama alanında kalır: oklar eşleşen satırlar arasında gezer, klavyenin onay tuşu okların durduğu satırı işaretler ya da işaretini kaldırır ve arama yerinde kalır.
`searchable = true` puts a search field in the list: the options narrow as you type. The focus stays in the search field: the arrows move among the rows that match, the keyboard's action key ticks or clears the row the arrows are on, and the search stays as it is.

> Aramada görünmeyen seçenekler işaretini korur: birkaç dil işaretle, sonra başka bir şey ara. Kutudaki etiketler ve kartın "Son olay" satırındaki sayı değişmez.
Options the search does not show keep their ticks: tick a few languages, then search for something else. The labels in the box and the count in the card's "Last event" line do not change.

> Kısmi devre dışı
Partly disabled

> `SelectOption(enabled = false)` tek bir seçeneği kapatır: seçenek listede kalır ve okunur, ama basılmaz ve ok tuşları onu atlar. Onay kutusu da devre dışı renklerle çizilir.
`SelectOption(enabled = false)` disables a single option: the option stays in the list and is read, but it takes no press and the arrow keys pass over it. Its check box is drawn in the disabled colours too.

> Form alanı
Form field

> `field` alan `PantrixMultiSelect` bir formun alanına bağlıdır: alanın değeri işaretlilerin kümesidir, hatası yardım metninin yerini alır, kimliği otomasyon anahtarıdır (`MultiSelect_roles`). En az birinin işaretlenmesini `Rules.satisfies` ister.
A `PantrixMultiSelect` that takes `field` is bound to a form's field: the field's value is the set of what is ticked, its error takes the place of the supporting text, and its id is the automation key (`MultiSelect_roles`). `Rules.satisfies` asks for at least one to be ticked.

> Hiçbirini işaretlemeden "Davet et"e bas: kuralın mesajı yardım metninin yerine geçer ve odak buraya gelir. Sonra bir rol işaretle ve işaretini kaldır: son işaret kalkınca hata hemen görünür, çünkü alana artık dokunulmuştur.
Press "Invite" with nothing ticked: the rule's message takes the place of the supporting text and the focus comes here. Then tick a role and clear it: the error shows as soon as the last tick is cleared, because by then the field has been touched.

> Hata ve devre dışı
Error and disabled

> `error = true` ve `enabled = false` Select'teki gibidir. Hatalı kutunun kenarı, etiketi ve alttaki metni temanın `danger` rolündedir ve metin ekran okuyucuya hata olarak söylenir. Devre dışı kutu devre dışı renklerle çizilir, odak almaz ve listesi açılmaz; neyin işaretli olduğunu yine gösterir.
`error = true` and `enabled = false` work as in a select. The border, the label and the text under a box in error are in the theme's `danger` role, and a screen reader announces that text as the error. A disabled box is drawn in the disabled colours, takes no focus and does not open its list; it still shows what is ticked.

> Kendi renkleri
Its own colours

> `colors = SelectColors(…)` listenin zeminini, yazısını ve kenarını; `fieldColors = TextFieldColors(…)` kutunun odaklı kenarını değiştirir. Burada liste uygulamanın kendi morunun yumuşak dolgusundadır.
`colors = SelectColors(…)` changes the list's ground, its text and its border; `fieldColors = TextFieldColors(…)` changes the box's focused border. Here the list is in the soft fill of the app's own purple.

> Onay kutuları temanın renginde kalır. Seçili satırın dolgusu (`selectedContainer`) burada kullanılmaz: çok seçimli listede seçim onay kutusuyla gösterilir, satır doldurulmaz.
The check boxes stay in the theme's colour. The selected row's fill (`selectedContainer`) is not used here: a list of several choices shows a choice by its check box and fills no row.

> Stil
Style

> Stil de Select'inkidir: `style` listenin (`SelectStyle`), `fieldStyle` kutunun (`TextFieldStyle`) geometrisidir. Burada listenin satırları 56dp'dir (`itemHeight`), liste en çok 240dp olur ve sığmayan seçenekler içinde kayar (`maxHeight`). Kutunun köşeleri tam yuvarlaktır: `TextFieldStyle(shape = ShapeRole.Full)`.
The style is a select's too: `style` is the geometry of the list (`SelectStyle`), `fieldStyle` that of the box (`TextFieldStyle`). Here the list's rows are 56dp tall (`itemHeight`), and the list is 240dp at the most, with the options that do not fit scrolling inside it (`maxHeight`). The box's corners are fully round: `TextFieldStyle(shape = ShapeRole.Full)`.

> Yalnızca verilen alanlar değişir; gerisi temanın stilinden gelir.
Only the fields that are given change; the rest comes from the theme's style.

> Bir listeden birden çok seçim: bir sayfanın daraltıldığı projeler, bir dükkânın açık olduğu günler. Bir Select'in kutusu ve listesidir; farkı satırlarındadır: her seçenek bir onay kutusudur, basmak işaretler ya da işareti kaldırır ve liste bir sonraki seçim için açık kalır. Dışına basmak, geri hareketi, Escape ve kutunun kaydırılıp görünmez olması listeyi kapatır.
More than one choice out of a list: the projects a page is narrowed to, the days a shop is open. It is a Select's box and list; what differs is its rows: each option is a checkbox, a press ticks it or takes the tick away, and the list stays open for the next choice. Pressing outside, the back gesture, Escape and the box being scrolled out of view close the list.

> Seçim bileşenin değil çağıranındır: `selected` kümesi verilir, `onSelectionChange` yeni kümenin tamamını ister.
What is chosen is the caller's and not the component's: it is given the set in `selected`, and `onSelectionChange` asks for the whole of the new set.

> **Kutudaki yazı.** Kutu, işaretlilerin etiketlerini seçeneklerin sırasıyla ve aralarında virgülle gösterir; sığmayanı tek satırda keser. Hiçbiri işaretli değilken `placeholder` görünür.
**The text in the box.** The box shows the labels of what is ticked, in the options' order and with a comma between them, and cuts what does not fit at one line. With nothing ticked, `placeholder` shows.

> **Özet.** `valueText` verilirse kutu, bir şey işaretliyken etiketlerin yerine onu yazar: bir sayı ya da hepsi için tek bir söz.
**Summary.** Given `valueText`, the box shows it in place of the labels while something is ticked: a count, or one word for all of them.

> **Arama.** `searchable` listeye, seçenekleri etiketine göre daraltan bir arama alanı koyar. Odak o alanda kalır: oklar eşleşen satırlar arasında gezer, klavyenin onay tuşu okların durduğu satırı işaretler ya da işaretini kaldırır.
**Search.** `searchable` puts a search field in the list that narrows the options by their labels. The focus stays in that field: the arrows move among the rows that match, and the keyboard's action key ticks or clears the row the arrows are on.

> **Seçenekler.** Seçenekler Select'in `SelectOption`'ıdır: bir değer, bir etiket, istenirse bir ikon. `enabled = false` olan seçenek listede kalır ve okunur, ama işaretlenemez.
**Options.** The options are a select's `SelectOption`: a value, a label and, if wanted, an icon. An option with `enabled = false` stays in the list and is read, but cannot be ticked.

> **Klavye.** Select'inkidir: takılı bir klavyede Enter ya da boşluk listeyi açar, oklar satırlar arasında gezer ve sondan başa döner, Home ve End ilk ve son satıra gider. Enter ve boşluk işaretler ya da işareti kaldırır.
**Keyboard.** It is a select's: on a keyboard plugged in, Enter or the space bar opens the list, the arrows move among the rows and go round from the last to the first, and Home and End go to the first and the last row. Enter and the space bar tick or clear.

> **Form.** `field` alan `PantrixMultiSelect` seçimlerini, hatasını ve adını formun alanından alır: alanın değeri işaretlilerin kümesidir.
**Form.** A `PantrixMultiSelect` that takes `field` gets its choices, its error and its name from the form's field: the field's value is the set of what is ticked.

> **Hata ve devre dışı.** `error` ve `enabled` Select'teki gibidir: hata kutunun kenarını, etiketini ve alttaki metni `danger` rolüne çevirir; devre dışı kutu odak almaz ve liste açılmaz.
**Error and disabled.** `error` and `enabled` work as in a select: an error turns the box's border, its label and the text under it to the `danger` role; a disabled box takes no focus and its list does not open.

> **Renkler ve stil.** Select'in stilini ve renklerini paylaşır: `SelectStyle` ve `SelectColors`, kutusu için `TextFieldStyle` ve `TextFieldColors`. Select'lerini yeniden biçimlendiren bir ürün bunları da biçimlendirmiş olur. Onay kutuları temanın renginde kalır.
**Colours and style.** It shares a select's style and colours: `SelectStyle` and `SelectColors`, and `TextFieldStyle` and `TextFieldColors` for its box. A product that restyles its selects restyles these with them. The check boxes stay in the theme's colour.

> **Otomasyon.** `tagKey` kutuyu `MultiSelect_<tagKey>`, listesini `MultiSelectList_<tagKey>`, arama alanını `MultiSelectSearch_<tagKey>` diye etiketler. Seçenekler kutunun içinde adlandırılır: `MultiSelect_projects.MultiSelectOption_compose`.
**Automation.** `tagKey` tags the box `MultiSelect_<tagKey>`, its list `MultiSelectList_<tagKey>` and the search field `MultiSelectSearch_<tagKey>`. The options are named inside the box: `MultiSelect_projects.MultiSelectOption_compose`.

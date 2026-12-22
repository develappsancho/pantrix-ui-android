# components/container/tab/Tab.kt

> A row of tabs that switches between views of the same content, one selected; the arrow keys move the selection.
Aynı içeriğin görünümleri arasında geçiş yapan, biri seçili bir sekme satırı; ok tuşları seçimi taşır.

> tab row, tab strip, tabbed view, tab layout, page tabs, top tabs
sekmeler, sekme satırı, sekmeli görünüm, sekme düzeni, sayfa sekmeleri

> A row of tabs that switches between views of the same content: one is selected, and a mark slides to the one selected next.
Aynı içeriğin görünümleri arasında geçen bir sekme satırı: biri seçilidir ve bir işaret, bir sonraki seçilene kayar.

> What marks the selected tab is the style's `TabsStyle.indicator`: a line under it, a line over it, a pill behind it, or its colour alone. The mark is where its tab is. It follows the tab when the row changes size, and slides only when the selection changes: at once under reduced motion.
Seçili sekmeyi stilin `TabsStyle.indicator`'ı işaretler: altında bir çizgi, üstünde bir çizgi, arkasında bir hap ya da yalnızca rengi. İşaret, sekmesi neredeyse oradadır. Satırın boyutu değişince sekmesini izler, yalnızca seçim değişince kayar: hareket azaltılmışsa yerine hemen geçer.

> The row is one stop for Tab, on the selected tab, as the WAI-ARIA tabs pattern has it. The arrow keys select the next or the previous tab, the other way round in a right-to-left layout, and Home and End the first and the last; a tab that is disabled is skipped. While a tab has the focus, the focus goes with the selection, whoever makes it: a key, a press, or the app, as when a pager is swiped to the next view. A press on a tab asks for it, and the focus goes to the row's one stop, the selected tab, where a press can take the focus. For a screen reader each tab is a tab that says whether it is selected, in one group.
Satır, Tab tuşu için seçili sekmenin üstünde tek bir duraktır: WAI-ARIA'nın sekme kalıbında olduğu gibi. Ok tuşları sonraki ya da önceki sekmeyi seçer, sağdan sola düzende ters yönde. Home ve End ilk ve son sekmeyi seçer. Devre dışı sekme atlanır. Bir sekme odaktayken odak seçimle birlikte gider, seçimi kim yaparsa yapsın: bir tuş, bir basış ya da uygulama, bir pager sonraki görünüme kaydırıldığında olduğu gibi. Bir sekmeye basmak onu ister ve odak, basışın odağı götürebildiği yerde, satırın tek durağına, seçili sekmeye gider. Ekran okuyucu için her sekme, seçili olup olmadığını söyleyen bir sekmedir ve hepsi tek bir gruptadır.

> A tab may carry a badge after its label, a count or a dot: `TabItem.badge`. A screen reader hears the badge's description after the label, as a part of the tab.
Bir sekme, etiketinin arkasında bir rozet taşıyabilir: bir sayı ya da bir nokta, `TabItem.badge`. Ekran okuyucu rozetin açıklamasını etiketten sonra, sekmenin parçası olarak okur.

> With `scrollable`, each tab is as wide as its label and the row scrolls sideways. It opens on the selected tab, and brings the one selected next to its middle, so that the tabs on both sides of it can be seen and pressed.
`scrollable` ile her sekme etiketi kadar geniştir ve satır yana kayar. Satır seçili sekmede açılır ve sonra seçileni ortasına getirir: böylece iki yanındaki sekmeler de görünür ve onlara basılabilir.

> A tab is at least as tall as Android's touch target, whatever the style's height and the density say. The row has no fill of its own: it sits on the page or on a surface, and its labels read on both. The tabs are only the row: the view that `selectedIndex` stands for is the app's, below it.
Bir sekme, stilin yüksekliği ve yoğunluk ne derse desin, en az Android'in dokunma hedefi kadar yüksektir. Satırın kendi dolgusu yoktur: sayfanın ya da bir yüzeyin üstünde durur, etiketleri ikisinde de okunur. Sekmeler yalnızca satırdır: `selectedIndex`'in gösterdiği görünümü uygulama, satırın altında kendisi çizer.

> the tabs, in order.
Sekmeler, sırayla.

> the selected tab's index. Outside `tabs`, no tab is selected and no mark is drawn.
Seçili sekmenin sırası. `tabs`'in dışında bir sıra verilirse hiçbir sekme seçili olmaz ve işaret çizilmez.

> called with the index of the tab the user chose, by a press or by the keys, whether or not it is selected already. The row selects nothing by itself: a tab is selected when `selectedIndex` says so.
Kullanıcının basarak ya da tuşlarla seçtiği sekmenin sırasıyla çağrılır, o sekme zaten seçili olsa da. Satır kendiliğinden bir şey seçmez: bir sekme, `selectedIndex` öyle dediğinde seçilidir.

> the row's modifier. The row fills the width it is given.
Satırın modifier'ı. Satır kendisine verilen genişliği doldurur.

> false shares the row's width between the tabs. True makes each as wide as its label, at least the style's `minTabWidth`, in a row that scrolls sideways and keeps the selected tab in its middle.
False iken sekmeler satırın genişliğini paylaşır. True iken her biri etiketi kadar, en az da stilin `minTabWidth`'i kadar geniştir: satır yana kayar ve seçili sekmeyi ortasında tutar.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this row's own colours: the ones it sets, with the theme's for the rest. A disabled tab keeps the theme's.
Bu satırın kendi renkleri: verdikleri kullanılır, gerisi temanınkidir. Devre dışı sekme temanın renginde kalır.

> what stands right after the last tab, in the row and scrolled with it: a button that opens a new tab. Null for nothing.
son sekmenin hemen ardında, satırda ve onunla birlikte kayan: yeni bir sekme açan bir düğme. Hiçbir şey için null.

> the row's automation key: the row is `Tabs_<tagKey>`, and its tabs are named inside it, `Tabs_<tagKey>.Tab_<key>`, so that two rows with the same tabs are told apart. A selection is reported as a `Tabs` event that carries the tab's index and whether a press or a key chose it, and never its label.
Satırın otomasyon anahtarı: satır `Tabs_<tagKey>` olur, sekmeleri de onun içinde adlandırılır, `Tabs_<tagKey>.Tab_<key>`. Böylece aynı sekmeleri taşıyan iki satır birbirinden ayrılır. Bir seçim `Tabs` olayı olarak bildirilir: olay sekmenin sırasını ve seçimin basışla mı tuşla mı yapıldığını taşır, etiketini hiçbir zaman taşımaz.

> One tab of `PantrixTabs`: its label, an icon before it, a badge after it, and a key for automation.
`PantrixTabs`'in bir sekmesi: etiketi, önünde bir ikon, arkasında bir rozet ve otomasyon için bir anahtar.

> The visible text, and the tab's name for a screen reader.
Görünen metin ve sekmenin ekran okuyucu için adı.

> Drawn before the label, in the label's colour, or null for none.
Etiketin önünde, etiketin renginde çizilir. İkon yoksa null.

> Whether the tab can be selected. A press does nothing on one that cannot, and the arrow keys skip it.
Sekmenin seçilip seçilemediği. Seçilemeyen sekmeye basmak bir şey yapmaz ve ok tuşları onu atlar.

> A count or a dot after the label, or null for none.
Etiketin arkasında bir sayı ya da bir nokta. Rozet yoksa null.

> Called to close the tab, as a document's: a cross at the tab's end, which takes no focus and is not read apart from the tab. A screen reader is offered closing among the tab's actions, and Delete closes the tab that has the focus. Null for a tab that cannot be closed.
Sekmeyi, bir belgeninki gibi, kapatmak için çağrılır: sekmenin sonunda odak almayan ve sekmeden ayrı okunmayan bir çarpı. Ekran okuyucuya sekmenin eylemleri arasında kapatmak önerilir, Delete de odaktaki sekmeyi kapatır. Kapatılamayan bir sekme için null.

> Whether the tab's document has changes that are not saved: a dot at the tab's end, where its cross is, as an editor shows it. The cross takes the dot's place under a pointer and while the tab has the focus, and a press on the dot closes the tab as one on the cross does. A screen reader hears that the tab is unsaved, after its label.
Sekmenin belgesinde kaydedilmemiş değişiklikler olup olmadığı: sekmenin sonunda, çarpısının yerinde bir nokta, bir düzenleyicinin gösterdiği gibi. Bir işaretçinin altında ve sekme odaktayken noktanın yerini çarpı alır; noktaya basmak da çarpıya basmak gibi sekmeyi kapatır. Ekran okuyucu, etiketinden sonra sekmenin kaydedilmediğini duyar.

> The tab's automation key, the same in every language: the tab is `Tab_<tagKey>`, or `Tab_<index>` without one, inside the tag of a row that has a key: `Tabs_mail.Tab_inbox`.
Sekmenin otomasyon anahtarı, her dilde aynıdır: sekme `Tab_<tagKey>`, anahtar verilmezse `Tab_<index>` olur. Anahtarı olan bir satırda satırın etiketinin içindedir: `Tabs_mail.Tab_inbox`.

> A badge on a tab of `PantrixTabs`: a count, or a dot where there is nothing to count.
`PantrixTabs`'in bir sekmesindeki rozet: bir sayı, sayılacak bir şey yoksa bir nokta.

> The badge comes after the tab's label, and takes its room from the label where the tab is narrow: a long label is cut, and the badge is whole. It is a `PantrixBadge`, as large as that is and in its colours, on a tab of any state.
Rozet sekmenin etiketinden sonra gelir ve sekme dar kaldığında yerini etiketten alır: uzun etiket kısaltılır, rozet bütün kalır. Rozet bir `PantrixBadge`'dir: sekme hangi durumda olursa olsun onun boyutunda ve onun renklerindedir.

> A screen reader hears `contentDescription` after the tab's label, as a part of the tab: "Inbox, 3 unread". A number alone would say nothing of what it counts, so the badge is silent without one, which is right only where the label says it already. It has no default for that reason: null is a decision.
Ekran okuyucu `contentDescription`'ı sekmenin etiketinden sonra, sekmenin parçası olarak okur: "Gelen kutusu, 3 okunmamış". Tek başına bir sayı neyi saydığını söylemez, bu yüzden açıklaması olmayan rozet sessiz kalır. Bu ancak etiket onu zaten söylüyorsa doğrudur. Varsayılanının olmaması bundandır: null vermek bir karardır.

> What a screen reader says of the badge, after the tab's label, or null to say nothing.
Ekran okuyucunun rozet için, sekmenin etiketinden sonra söylediği. Hiçbir şey söylememesi için null.

> The number to show, or null for a dot. Above `maxCount` it reads that number and a plus, as a badge's does: `99+` unless told. A Long, as a log's entries can pass what an Int holds; the constructor that takes an Int makes the same badge. A count below zero is drawn as `0`.
Gösterilecek sayı; nokta için null. `maxCount`'un üstünde, bir rozetinki gibi, o sayıyı ve bir artıyı yazar: söylenmedikçe `99+`. Bir günlüğün kayıtları bir Int'in tuttuğunu aşabildiği için bir Long'dur; Int alan kurucu aynı rozeti kurar. Sıfırın altındaki bir sayı `0` olarak çizilir.

> The colour role the badge is filled from.
Rozetin dolgusunu aldığı renk rolü.

> The badge's own colours, in place of its tone's: the ones it sets, with the tone's for the rest.
Rozetin, tonunun renkleri yerine kendi renkleri: verdikleri kullanılır, gerisi tonunkidir.

> The largest number that is written out, as `PantrixBadge`'s: a tab whose count runs into the hundreds, as a log's entries, raises it to `999` and reads `186` where `99+` would hide how many. It has to be positive, and a `compact` badge has none.
Tam yazılan en büyük sayı, `PantrixBadge`'inki gibi: sayısı yüzleri bulan bir sekme, bir günlüğün kayıtları gibi, onu `999`'a çıkarır ve `99+`'nın kaç olduğunu gizleyeceği yerde `186` yazar. Pozitif olmalıdır; `compact` bir rozetin böyle bir sınırı yoktur.

> Whether the count is written short, by the thousand, as a card writes its figure: `884.4K` and `1.2M`, in the theme's language as `PantrixStrings.compact` writes it, `884,4 B` in Turkish. Below a thousand it is written whole, and `maxCount` does not cut it. A screen reader still hears `contentDescription`.
Sayının bir kartın rakamı gibi binlerle kısaltılarak yazılıp yazılmadığı: `884.4K` ve `1.2M`, temanın dilinde `PantrixStrings.compact`'ın yazdığı gibi, Türkçede `884,4 B`. Binin altında tam yazılır ve `maxCount` onu kesmez. Ekran okuyucu yine `contentDescription`'ı duyar.

# components/elements/form/FormState.kt

> A `FormState` kept across recompositions; it is not saved state. Declare its fields with `field`.
Yeniden kurulmalar boyunca korunan bir `FormState`. Kaydedilen bir durum değildir. Alanları `field` ile tanımlanır.

> Declares a field.
Bir alan tanımlar.

> Remembered by `id`, so the value survives recomposition but a genuinely different field — a different row of a dynamic list — gets its own state. Its `rules` are taken again at each composition, its value and whether it was touched kept: a message a screen builds from the theme's language follows the language, and one the field shows is written again in the new words.
`id` ile hatırlanır; böylece değer yeniden çizimde kalır ama gerçekten başka bir alan, dinamik bir listenin başka bir satırı, kendi durumunu alır. `rules`'u her çizimde yeniden alınır, değeri ve dokunulup dokunulmadığı korunur: bir ekranın temanın dilinden kurduğu mesaj dili izler, alanın gösterdiği mesaj da yeni kelimelerle yeniden yazılır.

> the field's name in the form, and the automation tag of the component bound to it.
alanın formdaki adı ve ona bağlı bileşenin otomasyon etiketi.

> the value the field starts with, and goes back to when it is reset.
alanın başladığı değer; alan sıfırlanınca da ona döner.

> the rules the value is checked against, in their order: the first one that fails gives the field's message.
değerin sırayla denetlendiği kurallar: tutmayan ilki alanın mesajını verir.

> A form's fields and its submission lifecycle.
Bir formun alanları ve gönderilişinin akışı.

> Holds three things components would otherwise each reinvent, differently: which field to focus when validation fails, whether a submission is in flight, and what Enter does.
Bileşenlerin yoksa her birinin ayrı ayrı ve farklı biçimde yeniden icat edeceği üç şeyi tutar: doğrulama geçmeyince hangi alanın odağı alacağını, bir gönderimin sürüp sürmediğini ve Enter'ın ne yaptığını.

> `@Stable` is a claim the compiler cannot prove but the class honours: everything a composable reads is snapshot state, and the one plain field — the submit handler — is never read during composition. Without it the compiler reports the class unstable, and every component that takes a `form` would be composed again with nothing changed.
`@Stable`, derleyicinin kanıtlayamadığı ama sınıfın uyduğu bir iddiadır: bir composable'ın okuduğu her şey snapshot durumudur, ve tek düz alan, gönderme işi, kompozisyonda hiç okunmaz. O olmasa derleyici sınıfı kararsız sayar ve `form` alan her bileşen, hiçbir şey değişmeden yeniden kurulurdu.

> The form's fields, in the order they were declared: the first one in error takes the focus on a submit.
Formun alanları, tanımlandıkları sırayla: bir gönderimde hatalı ilk alan odağı alır.

> True while `submit` is running.
`submit` çalışırken true.

> `PantrixButton(form = ...)` reads this for its loading state, so a form cannot be submitted twice by an impatient second tap — the disabled state comes from the same source of truth as the spinner rather than from a separate flag someone has to remember to set.
`PantrixButton(form = ...)` yükleniyor durumu için bunu okur: sabırsız ikinci bir basış formu iki kez gönderemez. Devre dışı durumu, birinin ayarlamayı hatırlaması gereken ayrı bir bayraktan değil, spinner ile aynı kaynaktan gelir.

> Whether every field currently passes, without marking anything touched.
Hiçbir şeyi dokunulmuş saymadan, her alanın şu an geçip geçmediği.

> Validates everything and marks every field touched, so errors become visible.
Her şeyi doğrular ve her alanı dokunulmuş sayar: hatalar görünür olur.

> Touching on submit is what makes "press submit on an empty form" show all the errors at once rather than one per attempt.
Gönderirken dokunulmuş saymak, "boş bir formda gönder'e basmak" hataların her denemede birer birer değil, hepsinin birden görünmesini sağlar.

> Moves focus to the first field in error and brings it into view. Returns false when there is nothing to focus.
Odağı hatalı ilk alana taşır ve onu görünür yere getirir. Odaklanacak bir şey yoksa false döner.

> Scrolling a long form to the problem is the difference between a fixable error and a user staring at a submit button that does nothing. A control that takes no focus where the app is used by touch, a select or a check box, is brought into view all the same. Skips fields whose component is not currently composed — requesting focus on a detached FocusRequester throws.
Uzun bir formu sorunun olduğu yere kaydırmak, düzeltilebilir bir hatayla hiçbir şey yapmayan bir gönder düğmesine bakakalan bir kullanıcı arasındaki farktır. Uygulamanın dokunarak kullanıldığı yerde odak almayan bir denetim, bir seçici ya da bir onay kutusu, yine de görünür yere getirilir. Bileşeni şu an kompozisyonda olmayan alanları atlar: bağlı olmayan bir FocusRequester'dan odak istemek hata fırlatır.

> Validates, then runs `block` if everything passed.
Doğrular, her şey geçtiyse `block`'u çalıştırır.

> Owns `isSubmitting` around the call so the flag cannot be left stuck on by an early return or an exception — the single most common bug in hand-written form submission.
Çağrı boyunca `isSubmitting`'i kendisi tutar: bayrak, erken bir dönüşle ya da bir hatayla açık kalamaz. Elle yazılan form gönderiminin en yaygın hatası budur.

> Starts the form over. Every field on screen goes back to its initial value, untouched and without an error, and is still validated. Fields that have left the screen are forgotten; one that comes back registers again.
Formu baştan başlatır. Ekrandaki her alan ilk değerine döner, dokunulmamış ve hatasız; doğrulanmaya devam eder. Ekrandan çıkmış alanlar unutulur; geri gelen yeniden kaydolur.

> Invoked when a field reports that Enter was pressed.
Bir alan Enter'a basıldığını bildirince çağrılır.

> Points Enter at a submit action.
Enter'ı bir gönderme işine yöneltir.

> The last registration wins, which matches what a user expects on a form with both "Save" and "Save and add another": Enter triggers the primary action, and the primary action is the one declared last in the footer.
Son kaydolan kazanır. "Kaydet" ile "Kaydet ve yenisini ekle"nin birlikte durduğu bir formda kullanıcının beklediği de budur: Enter ana işi çalıştırır, ana iş de altlıkta en son bildirilendir.

> what Enter in a field of the form does: the form's primary action.
formun bir alanında Enter'ın yaptığı: formun birincil eylemi.

> A field that has left the screen is validated too, with the value it had, until `reset` forgets it: the fields of a step that went before count. One that is in error there cannot take the focus.
Ekrandan kalkan bir alan da, son değeriyle, `reset` onu unutana kadar denetlenir: önceki bir adımın alanları sayılır. Orada hatalı olan bir alan odağı alamaz.

# components/container/alert/Alert.kt

> A message about what the user is doing, beside the thing it is about: six tones, three ways of drawing it, an action and a close button.
Kullanıcının yaptığı şey hakkında, ilgili olduğu şeyin yanında duran bir mesaj: altı ton, çizmenin üç yolu, bir eylem ve bir kapatma düğmesi.

> callout, inline message, notice, message bar, inline notification, warning
uyarı, satır içi mesaj, duyuru, bilgi kutusu, mesaj barı, ikaz

> A message about what the user is doing, shown beside the thing it is about: the form that was just sent, the row about to be deleted, the one field that needs a second look.
Kullanıcının o an yaptığı işle ilgili bir mesaj; ilgili olduğu şeyin yanında gösterilir: az önce gönderilen form, silinmek üzere olan satır, bir kez daha bakılması gereken tek alan.

> It stands in the content, next to that thing, and is as wide as what holds it. It stays until the screen takes it away: what the app has just done, said for a few seconds over the whole screen, is a snackbar.
İçeriğin içinde, o şeyin yanında durur ve bulunduğu yerin genişliğindedir. Ekran onu kaldırana kadar kalır: uygulamanın az önce yaptığını birkaç saniyeliğine, bütün ekranın üstünde söyleyen ise snackbar'dır.

> A semantic tone reaches the user three ways, as a colour, as an icon and as the way a screen reader is told, because a colour alone fails whoever cannot see it. A screen reader hears the title and the message as one, and the action and the close button after them.
Anlamlı bir ton kullanıcıya üç yoldan ulaşır: renkle, ikonla ve ekran okuyucuya duyurulma biçimiyle. Çünkü renk tek başına, onu göremeyene ulaşmaz. Ekran okuyucu başlığı ve mesajı tek parça duyar, eylemi ve kapatma düğmesini onlardan sonra.

> The icon and the close button stand on the text's first line, as a bullet does, however large the type is set. That line is as tall as an icon with one beside it or without, so alerts one under another are as tall as each other. The close button is as large as its cross where it is laid out, so the alert is no taller for it, and its touch target reaches past it into the room around.
İkon ve kapatma düğmesi, yazı ne kadar büyütülürse büyütülsün, bir madde imi gibi metnin ilk satırında durur. O satır, yanında ikon olsun olmasın, bir ikon kadar yüksektir; böylece alt alta duran alert'ler aynı yüksekliktedir. Kapatma düğmesi düzende çarpısı kadar yer tutar; alert bu düğme yüzünden uzamaz, düğmenin dokunma hedefi ise çevresindeki boşluğa taşar.

> what happened, or what to know: a sentence or two.
Ne olduğu ya da ne bilinmesi gerektiği: bir iki cümle.

> the alert's modifier. The alert fills the width it is given.
Alert'in modifier'ı. Alert kendisine verilen genişliği doldurur.

> what the alert is telling: its colours, its icon and the way it is announced.
Alert'in ne söylediği: renkleri, ikonu ve duyurulma biçimi.

> how it is drawn: a pale fill, an edge alone, or the fill with a bar.
Nasıl çizildiği: soluk bir dolgu, yalnızca bir kenar ya da dolguyla birlikte bir çubuk.

> a line above the message, in a heavier type: what it is about, in a few words.
Mesajın üstünde, daha kalın yazılan bir satır: alert'in neyle ilgili olduğunu birkaç sözcükle söyler.

> the mark before the text: the tone's own unless another is given, and none when null. A primary and a neutral alert have none of their own. It is never read out: the message says what it stands for.
Yazının önündeki işaret: başkası verilmezse tonun kendi ikonu, null verilirse hiçbiri. Primary ve Neutral tonundaki alert'in kendi ikonu yoktur. Hiçbir zaman okunmaz: neyi anlattığını mesaj söyler.

> The tone's own icon; a primary and a neutral alert have none.
Tonun kendi ikonu; Primary ve Neutral tonundaki alert'in ikonu yoktur.

> what the user can do about it, under the message at the end unless `actionPlacement` puts it beside the text: one or two small buttons. A text button's own colour is the brand's: `PantrixTheme.colors.warning.buttonColors(ButtonVariant.Text)` draws it in the tone's, which reads on the tone's fill. A button there takes the room it is drawn in: the room a finger needs around it reaches into the alert's padding, and the alert is no taller for it.
Kullanıcının bu konuda yapabileceği: `actionPlacement` onu metnin yanına koymadıkça mesajın altında, bitiş kenarında bir ya da iki küçük düğme. Bir metin düğmesinin kendi rengi markanınkidir: `PantrixTheme.colors.warning.buttonColors(ButtonVariant.Text)` onu tonun renginde çizer, tonun dolgusunda okunan da odur. Oradaki bir düğme çizildiği kadar yer tutar: bir parmağın çevresinde ihtiyaç duyduğu alan alert'in iç boşluğuna taşar ve alert bu yüzden uzamaz.

> called when the close button is pressed, or a screen reader's dismiss action is used. Null leaves the button out. The alert stays until the caller stops showing it.
Kapatma düğmesine basıldığında ya da ekran okuyucunun kapatma eylemi kullanıldığında çağrılır. Null verilirse düğme konmaz. Alert, çağıran onu göstermeyi bırakana kadar kalır.

> whether a screen reader is told when the alert appears or changes: assertively for `AlertTone.Danger`, politely for the rest. Turn it off for an alert that was there before the user came, as a note that a record cannot be changed: a screen reader gets to it in its own time.
Alert belirdiğinde ya da değiştiğinde ekran okuyucuya duyurulup duyurulmayacağı: `AlertTone.Danger` araya girerek, ötekiler sırasını bekleyerek duyurulur. Kullanıcı gelmeden önce orada duran bir alert için kapatılır, bir kaydın değiştirilemeyeceğini söyleyen bir not gibi: ekran okuyucu ona sırası gelince ulaşır.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this alert's own colours, where they are not its tone's: the ones set here, with the tone's for the rest.
Bu alert'in, tonundan gelmeyen kendi renkleri: burada verilenler kullanılır, gerisi tonunki kalır.

> the type the message is set in, and the title in its bold: the theme's `body` unless given. A colour in it is not the text's, which is the alert's.
mesajın yazı stili, başlığınki de onun kalını: verilmezse temanın `body`'si. İçindeki bir renk yazının değildir; yazının rengi alert'inkidir.

> where `action` stands: under the message, or beside the text at the alert's end, where a wide window keeps the alert to the height of its text. A screen chooses it by the window: under, in a narrow one.
`action`'ın nerede durduğu: mesajın altında ya da metnin yanında, alert'in sonunda; orada geniş bir pencere alert'i metni kadar yüksek tutar. Bir ekran onu pencereye göre seçer: dar bir pencerede altta.

> the alert's automation key: the alert is `Alert_<tagKey>` and its close button `AlertClose_<tagKey>`. A dismissal is reported as an `Alert` event, `dismiss`, with the tone and the variant and never the message.
Alert'in otomasyon anahtarı: alert `Alert_<tagKey>`, kapatma düğmesi `AlertClose_<tagKey>` olarak etiketlenir. Bir kapatma `Alert` olayı olarak bildirilir: `dismiss`, tonu ve çizimiyle; mesajıyla hiçbir zaman.

> `PantrixAlert` for a message with more in it than words: a value set as code, a word set in bold, a link to the page that says more. It is drawn, announced and reported as the other form is; a screen reader hears the message's words with the title, and reaches each link on its own, as it reaches the action.
Sözcüklerden fazlasını taşıyan bir mesaj için `PantrixAlert`: kod olarak yazılan bir değer, kalın yazılan bir sözcük, daha fazlasını söyleyen sayfaya bir bağlantı. Öteki biçim gibi çizilir, duyurulur ve bildirilir; ekran okuyucu mesajın sözcüklerini başlıkla birlikte duyar ve her bağlantıya, eyleme ulaştığı gibi, ayrı ayrı ulaşır.

> A link that carries no styles of its own is drawn as a link in the alert: underlined, in what the alert writes in, so that it reads on the tone's fill. One that carries its own keeps them.
Kendi stilini taşımayan bir bağlantı alert'te bir bağlantı olarak çizilir: altı çizili, alert'in yazdığı renkte; böylece tonun dolgusunda okunur. Kendi stilini taşıyan onu korur.

> what happened, or what to know, with its spans and links.
Ne olduğu ya da ne bilinmesi gerektiği, aralıkları ve bağlantılarıyla.

> the mark before the text: the tone's own unless another is given, and none when null.
Yazının önündeki işaret: başkası verilmezse tonun kendi ikonu, null verilirse hiçbiri.

> what the user can do about it, under the message at the end unless `actionPlacement` puts it beside the text: one or two small buttons.
Kullanıcının bu konuda yapabileceği: `actionPlacement` onu metnin yanına koymadıkça mesajın altında, bitiş kenarında bir ya da iki küçük düğme.

> called when the close button is pressed, or a screen reader's dismiss action is used. Null leaves the button out.
Kapatma düğmesine basıldığında ya da ekran okuyucunun kapatma eylemi kullanıldığında çağrılır. Null verilirse düğme konmaz.

> whether a screen reader is told when the alert appears or changes.
Alert belirdiğinde ya da değiştiğinde ekran okuyucuya duyurulup duyurulmayacağı.

> this call's own style: over every enclosing one and under the density.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır.

> this alert's own colours, where they are not its tone's.
Bu alert'in, tonundan gelmeyen kendi renkleri.

> where `action` stands: under the message, or beside the text at the alert's end.
`action`'ın nerede durduğu: mesajın altında ya da metnin yanında, alert'in sonunda.

> the alert's automation key: the alert is `Alert_<tagKey>` and its close button `AlertClose_<tagKey>`.
Alert'in otomasyon anahtarı: alert `Alert_<tagKey>`, kapatma düğmesi `AlertClose_<tagKey>` olarak etiketlenir.

> What an alert is telling the user: one of the theme's colour roles, which also decides its icon and how it is announced.
Bir alert'in kullanıcıya ne söylediği: temanın renk rollerinden biridir; alert'in ikonunu ve nasıl duyurulduğunu da o belirler.

> The semantic tones, `Info`, `Success`, `Warning` and `Danger`, say how something went, and reach the user as a colour and as an icon, because a colour alone fails whoever cannot see it. `Primary` and `Neutral` say nothing of that, and have no icon of their own: an alert in one of them is a note set apart from the text around it.
Anlamlı tonlar, `Info`, `Success`, `Warning` ve `Danger`, bir işin nasıl gittiğini söyler ve kullanıcıya hem renkle hem ikonla ulaşır, çünkü renk tek başına onu göremeyene ulaşmaz. `Primary` ve `Neutral` bunu söylemez ve kendi ikonları yoktur: onlardaki bir alert, çevresindeki metinden ayrılmış bir nottur.

> Something worth knowing that is neither good nor bad.
Bilinmeye değer, ne iyi ne kötü bir şey.

> Something that worked.
Başarılı olan bir şey.

> Something to look at before it becomes a problem.
Soruna dönüşmeden önce bakılması gereken bir şey.

> Something that failed. The one tone announced assertively: it interrupts what a screen reader is saying.
Başarısız olan bir şey. Araya girerek duyurulan tek tondur: ekran okuyucunun o an söylediğini keser.

> Something the app wants noticed, in the brand's colour, without an icon: a feature to try, an offer.
Uygulamanın fark edilmesini istediği bir şey, markanın renginde ve ikonsuz: denenecek bir özellik, bir teklif.

> A note with no hue of its own, in the theme's grey, without an icon: what does not ask for the eye.
Kendi rengi olmayan, temanın grisinde, ikonsuz bir not: gözü çağırmayan bir şey.

> How an alert is drawn, so that it can be seen on whatever it stands on.
Bir alert'in, neyin üstünde durursa dursun görünebilmesi için nasıl çizildiği.

> The tone's pale fill. The default, and what a page wants.
Tonun soluk dolgusu. Varsayılandır ve bir sayfanın üstünde istenen odur.

> An edge in the tone's colour and no fill: for a card or a dialog, whose own fill a pale one would be lost on.
Tonun renginde bir kenar, dolgusuz: bir kart ya da bir dialog içindir; soluk bir dolgu onların kendi dolgusunda kaybolurdu.

> The pale fill with a bar down its leading edge: for alerts one under another, told apart at a glance.
Soluk dolgu ve baş kenarı boyunca bir çubuk: alt alta duran alert'ler içindir, bir bakışta ayrılırlar.

> Where an alert's action stands: under its message, or beside it at the alert's end.
Bir alert'in eyleminin nerede durduğu: mesajının altında ya da yanında, alert'in sonunda.

> Under the message, at the end of the text's room. The default, and what a narrow window wants.
Mesajın altında, metnin alanının sonunda. Varsayılan budur ve dar bir pencere bunu ister.

> At the alert's end, beside the text and in the middle of the alert's height, before the close button: for an alert of a line or two in a wide window, which a row of its own under the message would make twice as tall. The text takes the room the action leaves, and breaks its lines in it; it and its icon stand in the middle of the alert's height too, as the close button does, so that a line lower than the action is level with it.
Alert'in sonunda, metnin yanında ve alert'in yüksekliğinin ortasında, kapatma düğmesinden önce: geniş bir penceredeki bir iki satırlık bir alert için; mesajın altındaki kendine ait bir satır onu iki kat uzatırdı. Metin, eylemin bıraktığı yeri alır ve satırlarını orada atlar; metin ve ikonu da, kapatma düğmesi gibi, alert'in yüksekliğinin ortasında durur; böylece eylemden alçak bir satır onunla aynı hizada olur.

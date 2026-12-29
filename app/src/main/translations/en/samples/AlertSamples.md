# samples/AlertSamples.kt

> Mesaj ve başlık
Message and title

> En az yazılan hâli yalnızca `message`'dır: ton `Info`, çizim `Soft` olur, ikon tondan gelir. Alert bulunduğu yerin genişliğini doldurur.
The least it takes is `message` alone: the tone is then `Info` and the variant `Soft`, and the icon comes from the tone. The alert fills the width it is given.

> `title` mesajın üstüne daha kalın yazılan bir satır koyar: alert'in neyle ilgili olduğunu birkaç sözcükle söyler. Ekran okuyucu başlığı ve mesajı tek parça duyar.
`title` puts a line in a heavier type above the message: it says in a few words what the alert is about. A screen reader hears the title and the message as one.

> "Profil fotoğrafınız güncellendi"
"Your profile photo has been updated"

> "Yeni adresinize bir doğrulama bağlantısı gönderdik"
"We have sent a verification link to your new address"

> "E-postanızı doğrulayın"
"Verify your email"

> "Yeni sürüm kurulmaya hazır"
"A new version is ready to install"

> "Değişiklikleriniz kaydedildi"
"Your changes have been saved"

> "Depolama alanınız dolmak üzere"
"Your storage is almost full"

> "Mesaj gönderilemedi"
"The message could not be sent"

> "Yeni düzenleyiciyi deneyin"
"Try the new editor"

> "Son açılış: dün"
"Last opened: yesterday"

> "Soluk dolgu: sayfanın üstünde böyle durur"
"A pale fill: this is how it looks on a page"

> "Soft"
"Soft"

> "Arşivlenmiş kayıtlar değiştirilemez"
"Archived records cannot be changed"

> "Outline: salt okunur"
"Outline: read-only"

> "Alt alta duran uyarılar bir bakışta ayrılır"
"Alerts one under another are told apart at a glance"

> "Accent"
"Accent"

> "İkonu kaldırılmış bir bilgi notu"
"An info note with its icon removed"

> "Favorilerinize eklendi"
"Added to your favourites"

> "Toplantı yarın 10.00'da"
"The meeting is at 10:00 tomorrow"

> "Yeni fotoğraflar yedeklenemeyebilir"
"New photos may not be backed up"

> "Sonra"
"Later"

> "Yönet"
"Manage"

> "Depolama açıldı"
"Storage opened"

> "Uyarıyı yeniden göster"
"Show the warning again"

> "Cevap uzun olduğu için yarıda kesildi. Kalanını ayrı bir soruyla isteyebilirsiniz."
"The answer was cut short because it was long. You can ask for the rest in a question of its own."

> "Cevap kesildi"
"The answer was cut"

> "Kalanını iste"
"Ask for the rest"

> "Kalanı istendi"
"The rest was asked for"

> "Adresi denetleyip birkaç dakika sonra yeniden deneyin"
"Check the address and try again in a few minutes"

> "Gönderilemedi"
"Sending failed"

> "Gönder"
"Send"

> "Bu sayfa bir sonraki sürümde kalkacak. Yerine "
"This page goes away in the next release. Read "

> "Yeni rehber açıldı"
"New guide opened"

> "yeni rehbere"
"the new guide"

> " bakın."
" instead."

> "Eski sayfa"
"Old page"

> "Dolgusu, yazısı ve işaretlerinin rengi dışarıdan verildi"
"The colours of its fill, its text and its marks were given by the caller"

> "Renkler AlertColors ile verilir; verilmeyen renk tonunki kalır."
"Colours are given with AlertColors; a colour that is left out stays the tone's."

> "Köşeli, çubuk 8dp"
"Square corners, bar 8dp"

> "İç boşluk 20dp, kenar 2dp"
"Padding 20dp, edge 2dp"

> "Kenar dolgudan ve ikondan ayrı bir renkte; iç boşluk yatayda 14, dikeyde 10dp; yazı etiket boyunda"
"An edge in a colour apart from the fill and the icon; padding of 14 across and 10dp up and down; text the size of a label"

> "Küçük bir yazıda ikon da küçük: ölçeğin orta adımı"
"In a small type the icon is small too: the scale's middle step"

> // Kullanıcı geldiğinde zaten buradaydı: ekran okuyucu ona sırası gelince ulaşır.
// It was already here when the user came: a screen reader gets to it in its own time.

> // Metin düğmesinin kendi rengi markanınkidir; uyarının dolgusunda tonun kendi rengi okunur.
// A text button's own colour is the brand's; on the alert's fill it is the tone's own colour that reads.

> Altı ton
Six tones

> `tone` temanın bir renk rolüdür; alert'in rengini, ikonunu ve ekran okuyucuya nasıl duyurulduğunu birlikte seçer. Anlamlı dört ton üç yoldan ulaşır: renk, ikon ve duyurulma biçimi. `Danger` araya girerek duyurulan tek tondur.
`tone` is one of the theme's colour roles; it chooses the alert's colour, its icon and how it is announced to a screen reader, all at once. The four semantic tones reach the user three ways: as a colour, as an icon and in the way they are announced. `Danger` is the one tone announced assertively.

> `Primary` ve `Neutral` işin nasıl gittiğini söylemez; ikonları yoktur. Onlardaki alert, çevresindeki metinden ayrılmış bir nottur: denenecek bir özellik, gözü çağırmayan bir bilgi.
`Primary` and `Neutral` do not say how something went, and have no icon. An alert in one of them is a note set apart from the text around it: a feature to try, something to know that does not ask for the eye.

> Üç çizim
Three variants

> `variant` alert'in nasıl çizildiğini seçer: soluk dolgu, yalnızca kenar ya da dolguyla birlikte baş kenarda bir çubuk. `Soft` varsayılandır ve bir sayfanın üstünde istenen odur. `Accent` alt alta duran uyarıları bir bakışta ayırır.
`variant` chooses how the alert is drawn: a pale fill, an edge alone, or the fill with a bar down its leading edge. `Soft` is the default, and what a page wants. `Accent` tells alerts one under another apart at a glance.

> `Outline` bir kart ya da bir dialog içindir: soluk bir dolgu onların kendi dolgusunda kaybolurdu. Buradaki, dolgulu bir kartın içinde: kendi dolgusu olmadığı için kartın dolgusu görünür ve yazısı kartın üstünde okunan renkle yazılır. Bu alert'in `announce`'u da false: kullanıcı gelmeden önce orada duran bir not, belirdiğinde duyurulmaz.
`Outline` is for a card or a dialog: a pale fill would be lost on their own fill. The one here is inside a filled card: it has no fill of its own, so the card's fill shows, and its text is written in the colour that reads on the card. This alert's `announce` is false as well: a note that was there before the user came is not announced when it appears.

> İkonu değiştirmek ve kaldırmak
Changing and removing the icon

> `icon` yazının önündeki işarettir: verilmezse tonun kendi ikonu, null verilirse hiçbiri. `Primary` ve `Neutral` tonun kendi ikonu yoktur; burada ikisine birer ikon verildi. İkon hiçbir zaman okunmaz: neyi anlattığını mesaj söyler.
`icon` is the mark before the text: the tone's own unless one is given, and none when null. The `Primary` and `Neutral` tones have no icon of their own; here each of them was given one. The icon is never read out: the message says what it stands for.

> İkonlu ve ikonsuz alert aynı yüksekliktedir: metnin ilk satırı, yanında ikon olsun olmasın bir ikon kadar yer tutar.
An alert with an icon and one without are as tall as each other: the text's first line takes the room of an icon, with one beside it or without.

> Eylem ve kapatma
Action and dismissal

> İki eylemi ve kapatma düğmesi olan uyarı. `action` düğmeleri mesajın altına, bitiş kenarına koyar. Metin düğmesinin kendi rengi markanınkidir; tonun rolünden alınan `buttonColors(ButtonVariant.Text)` onu tonun renginde çizer ve tonun dolgusunda o okunur.
A warning with two actions and a close button. `action` puts the buttons under the message, at the trailing edge. A text button's own colour is the brand's; `buttonColors(ButtonVariant.Text)`, taken from the tone's role, draws it in the tone's colour, which reads on the tone's fill.

> `onDismiss` verildiği için bir kapatma düğmesi var. Çarpıya ya da "Sonra"ya bas: alert'i kaldıran alert değil, ekranın durumudur; yerine onu geri getiren düğme gelir. Ekran okuyucu kullanan biri alert'i düğmeyi aramadan, kapatma eylemiyle de kapatır.
There is a close button because `onDismiss` is given. Press the cross or "Later": it is the screen's state that takes the alert away, not the alert; the button that brings it back takes its place. Someone using a screen reader can also close the alert with the dismiss action, without finding the button.

> Eylem sonda
The action at the end

> `actionPlacement = AlertActionPlacement.End` eylemi mesajın altına değil, alert'in sonuna, metnin yanına koyar; düğme alert'in yüksekliğinin ortasında, kapatma düğmesinden önce durur. Metin, düğmenin bıraktığı yerde satır atlar. Bir iki satırlık bir alert geniş bir pencerede böylece metni kadar yüksek kalır; dar bir pencerede eylem altta daha iyi durur, bu yüzden yerini ekran pencereye göre seçer.
`actionPlacement = AlertActionPlacement.End` puts the action not under the message but at the alert's end, beside the text; the button stands in the middle of the alert's height, before the close button. The text breaks its lines in the room the button leaves. An alert of a line or two in a wide window stays as tall as its text this way; in a narrow window the action is better under it, so a screen chooses its place by the window.

> Form hatası
Form error

> Gönderilince hata veren bir form. "Gönder"e bas: hata alert'i o anda düğmenin üstünde belirir. Tonu `Danger` olduğu için ekran okuyucuya hemen, o an söylediğinin arasına girerek duyurulur. Çarpı onu kaldırır.
A form that fails when it is sent. Press "Send": the error alert appears above the button at once. Because its tone is `Danger`, it is announced to a screen reader straight away, interrupting what it is saying. The cross takes it away.

> Bağlantılı mesaj
A message with a link

> Mesaj bir `AnnotatedString` da olabilir: bir sözcüğü kalın yazmak ya da bir bağlantı koymak için. Bağlantı bir `LinkAnnotation`'dır; alert onu yazısının renginde ve altı çizili çizer. `LinkAnnotation.Clickable` basılınca uygulamanın kendi işini yapar, `LinkAnnotation.Url` adresi tarayıcıda açar.
The message can be an `AnnotatedString` too: to set a word in bold, or to put a link in it. A link is a `LinkAnnotation`; the alert draws it in its text's colour, underlined. A `LinkAnnotation.Clickable` does the app's own work when it is pressed, a `LinkAnnotation.Url` opens its address in the browser.

> Kendi renkleriyle
In its own colours

> Dolgusu, yazısı ve işaretlerinin rengi dışarıdan verilen bir alert. `AlertColors` üç renk alır: dolgu (`container`), yazı (`content`) ve tonu işaretleyenler (`accent`): ikon, `Outline`'ın kenarı ve `Accent`'in çubuğu. Verilmeyen renk tonunki kalır. İkonu ve duyurulma biçimi yine tonundan gelir: değişen yalnızca neyle boyandığıdır.
An alert whose fill, text and marks are in colours the caller gives. `AlertColors` takes three colours: the fill (`container`), the text (`content`) and what marks the tone (`accent`): the icon, the edge of `Outline` and the bar of `Accent`. A colour that is left out stays the tone's. The tone still gives the alert its icon and the way it is announced: only what it is painted in changes.

> Kendi stiliyle
In its own style

> `style` alert'in geometrisini değiştirir: köşeleri, iç boşluğu, parçalarının arasını, `Outline`'ın kenarının ve `Accent`'in çubuğunun kalınlığını. Yalnızca verilen alanlar değişir, gerisi bileşenin kendi stilinden gelir.
`style` changes the alert's geometry: its corners, its padding, the room between its parts, and how thick the edge of `Outline` and the bar of `Accent` are. Only the fields that are set change; the rest comes from the component's own style.

> Üçüncüsü bir not: dolgusu ve ikonu tonun, kenarı onlardan ayrı bir renkte (`AlertColors(border = …)`), iç boşluğu yatayda ve dikeyde ayrı (`horizontalPadding`, `verticalPadding`), yazısı temanın `label`'ı (`textStyle`): ikon ve kapatma düğmesi o yazının ilk satırında durur, rengi yine alert'indir.
The third is a note: its fill and its icon are the tone's, its edge a colour apart from them (`AlertColors(border = …)`), its padding one across and another up and down (`horizontalPadding`, `verticalPadding`), and its text the theme's `label` (`textStyle`): the icon and the close button stand on that text's first line, and its colour is still the alert's.

> Dördüncüsü küçük bir yazının alert'i: `iconSize` ikonu ve metnin ilk satırını ikon ölçeğinin bir adımına indirir, böylece ikon küçük yazının yanında büyük durmaz.
The fourth is an alert in a small type: `iconSize` brings the icon and the text's first line down to a step of the icon scale, so that the icon does not stand large beside the small type.

> Kullanıcının o an yaptığı işle ilgili bir mesaj, ilgili olduğu şeyin yanında: az önce gönderilen form, silinmek üzere olan satır, bir kez daha bakılması gereken alan.
A message about what the user is doing, beside the thing it is about: the form that was just sent, the row about to be deleted, the field that needs a second look.

> Alert içeriğin içinde durur, bulunduğu yerin genişliğindedir ve ekran onu kaldırana kadar kalır. Uygulamanın az önce yaptığı bir şeyi birkaç saniyeliğine, bütün ekranın üstünde söyleyen ise snackbar'dır.
The alert stands in the content, is as wide as what holds it, and stays until the screen takes it away. What the app has just done, said for a few seconds over the whole screen, is a snackbar.

> **Altı ton.** `tone` alert'in rengini, ikonunu ve nasıl duyurulduğunu seçer. Anlamlı dört ton, `Info`, `Success`, `Warning` ve `Danger`, işin nasıl gittiğini üç yoldan söyler: renk tek başına onu göremeyene ulaşmaz. `Primary` ve `Neutral` bunu söylemez ve kendi ikonları yoktur.
**Six tones.** `tone` chooses the alert's colour, its icon and how it is announced. The four semantic tones, `Info`, `Success`, `Warning` and `Danger`, say how something went in three ways: a colour alone fails whoever cannot see it. `Primary` and `Neutral` say nothing of that, and have no icon of their own.

> **Üç çizim.** `variant`: `Soft` tonun soluk dolgusu, `Outline` dolgusuz bir kenar, `Accent` dolguyla birlikte baş kenarda bir çubuk: soldan sağa düzende solda, sağdan sola düzende sağda.
**Three variants.** `variant`: `Soft` is the tone's pale fill, `Outline` an edge with no fill, and `Accent` the fill with a bar down its leading edge: on the left in a left-to-right layout, on the right in a right-to-left one.

> **Bağlantılı mesaj.** `message` bir `AnnotatedString` da olabilir: içindeki `LinkAnnotation` alert'in yazı renginde, altı çizili bir bağlantı olur.
**A message with a link.** `message` can be an `AnnotatedString` too: a `LinkAnnotation` in it becomes a link, underlined, in the alert's text colour.

> **Başlık ve ikon.** `title` mesajın üstünde, daha kalın bir satırdır. `icon` tonun kendi ikonunun yerine başka bir ikon koyar ya da null ile ikonu kaldırır.
**Title and icon.** `title` is a line above the message, in a heavier type. `icon` puts another icon in place of the tone's own, or takes the icon away with null.

> **Eylem.** `action` mesajın altına, bitiş kenarına bir ya da iki küçük düğme koyar. `actionPlacement = AlertActionPlacement.End` onları metnin yanına, alert'in sonuna alır: geniş bir pencerede alert metni kadar yüksek kalır.
**Action.** `action` puts one or two small buttons under the message, at its end. `actionPlacement = AlertActionPlacement.End` takes them beside the text, to the alert's end: in a wide window the alert stays as tall as its text.

> **Kapatma.** `onDismiss` verilince bir kapatma düğmesi çıkar. Alert kendiliğinden kaybolmaz: çağıran onu göstermeyi bırakana kadar durur.
**Dismissal.** With `onDismiss` the alert has a close button. An alert does not go away by itself: it stays until the caller stops showing it.

> **Ekran okuyucu.** Başlık ve mesaj tek parça okunur, eylem ve kapatma düğmesi onlardan sonra. Alert belirdiğinde ya da değiştiğinde duyurulur: `Danger` araya girerek, ötekiler sırasını bekleyerek. `announce = false` kapatır.
**Screen reader.** The title and the message are read as one, and the action and the close button after them. The alert is announced when it appears or changes: assertively for `Danger`, politely for the rest. `announce = false` turns this off.

> **İlk satır.** İkon ve kapatma düğmesi, yazı ne kadar büyütülürse büyütülsün, metnin ilk satırında durur. İkonlu ve ikonsuz alert aynı yüksekliktedir.
**First line.** The icon and the close button stand on the text's first line, however large the type is set. An alert with an icon and one without are as tall as each other.

> **Ölçüler.** Köşeler ortadır; iç boşluk 12dp, çubuk 4dp'dir (`AlertStyle`).
**Sizes.** The corners are medium; the padding is 12dp, and the bar 4dp (`AlertStyle`).

> **Yazı.** `textStyle` mesajın yazısını, başlık onun kalınıyla, değiştirir; ikon ve kapatma düğmesi o yazının ilk satırında durur.
**Text.** `textStyle` changes the type of the message, and of the title in its bold; the icon and the close button stand on that type's first line.

> **Kendi renkleri.** `AlertColors` dolguyu, yazının ve tonu işaretleyenlerin rengini, `border` ikondan ayrı bir kenarın rengini verir; ikonu ve duyurulma biçimini yine ton belirler.
**Colours of its own.** `AlertColors` gives the fill, the colour of the text and of what marks the tone, and `border` the colour of an edge apart from the icon's; the tone still decides the icon and the way the alert is announced.

> **Otomasyon.** `tagKey` ile alert `Alert_<tagKey>`, kapatma düğmesi `AlertClose_<tagKey>` olur. Bir kapatma, tonu ve çizimiyle bildirilir; mesajıyla hiçbir zaman.
**Automation.** With `tagKey` the alert is `Alert_<tagKey>` and its close button `AlertClose_<tagKey>`. A dismissal is reported with its tone and its variant, and never with its message.

# samples/DialogSamples.kt

> Onay
Confirmation

> Geri alınamayan bir işin onayı: bir başlık, bir mesaj ve iki eylem. Dialog kendini kapatmaz: scrim'e basmak, geri hareketi ve Escape `onDismissRequest`'i çağırır, eylemler kendi `onClick`'lerini; üçünde de kapatan `open = false` satırıdır. Kartın "Son olay" satırı en son hangisinin olduğunu söyler.
The confirmation of something that cannot be undone: a title, a message and two actions. The dialog never closes itself: a press on the scrim, the back gesture and Escape call `onDismissRequest`, and the actions call their own `onClick`; in all three it is the `open = false` line that closes it. The card's "Last event" line says which of them happened last.

> Güvenli seçenek önce gelir: "Vazgeç", `Destructive` "Sil"den önce yazılır. Klavyeyle açılınca odak ondadır.
The safe choice comes first: "Cancel" is written before the `Destructive` "Delete". When the dialog is opened with a keyboard, the focus is on "Cancel".

> "Dosyayı sil…"
"Delete file…"

> "Silme dialog'u kapatıldı"
"Delete dialog closed"

> "Dosya silinsin mi?"
"Delete this file?"

> "Rapor.pdf her cihazdan kaldırılır. Bu işlem geri alınamaz."
"Report.pdf will be removed from every device. This cannot be undone."

> "Vazgeç"
"Cancel"

> "Silmekten vazgeçildi"
"Deletion cancelled"

> "Sil"
"Delete"

> "Dosya silindi"
"File deleted"

> "Oturumu sonlandır"
"End session"

> "Oturum dialog'u kapatıldı"
"Session dialog closed"

> "Oturumun süresi doldu"
"Session expired"

> "Güvenliğin için çıkış yapıldı. Kaldığın yerden devam etmek için yeniden giriş yap."
"You were signed out for your security. Sign in again to carry on where you left off."

> "Yeniden giriş yap"
"Sign in again"

> "Yeniden giriş yapıldı"
"Signed in again"

> "Yeniden adlandır…"
"Rename…"

> "Rapor"
"Report"

> "Yeniden adlandırma kapatıldı"
"Renaming closed"

> "Dosyayı yeniden adlandır"
"Rename file"

> "Yeniden adlandırmaktan vazgeçildi"
"Renaming cancelled"

> "Kaydet"
"Save"

> "Yeni ad: ${name.text}"
"New name: ${name.text}"

> "Dosya adı"
"File name"

> "Koşulları göster"
"Show terms"

> "Bu çağrılmaz: dialog kapatılamaz"
"This is never called: the dialog cannot be dismissed"

> "Koşullar güncellendi"
"Terms updated"

> "Devam etmek için yeni kullanım koşullarını kabul etmen gerekiyor."
"To continue, you need to accept the new terms of use."

> "Çıkış yap"
"Sign out"

> "Koşullar reddedildi"
"Terms declined"

> "Kabul et"
"Accept"

> "Koşullar kabul edildi"
"Terms accepted"

> "Sürüm notları"
"Release notes"

> "Sürüm notları kapatıldı"
"Release notes closed"

> "Bu sürümle gelen değişiklikler."
"The changes in this release."

> "Tamam"
"OK"

> "Sürüm notları okundu"
"Release notes read"

> "Kısa bir soru"
"A short question"

> "Uzun bir mesaj"
"A long message"

> "Çıkış yapılsın mı?"
"Sign out?"

> "Eşitleme duraklatıldı"
"Sync paused"

> "Cihaz mobil veriye geçtiği için dosyaların eşitlenmesi duraklatıldı. Wi-Fi'a bağlanınca kaldığı "
"File sync was paused because the device switched to mobile data. Once it connects to Wi-Fi it picks up "

> "yerden sürer; beklemek istemiyorsan ayarlardan mobil veride eşitlemeyi açabilirsin."
"where it left off; if you would rather not wait, you can turn on sync over mobile data in settings."

> "Planı yükselt"
"Upgrade plan"

> "Yükseltme dialog'u kapatıldı"
"Upgrade dialog closed"

> "Pro'ya geç"
"Upgrade to Pro"

> "Sınırsız proje, paylaşılan klasörler ve öncelikli destek."
"Unlimited projects, shared folders and priority support."

> "Şimdi değil"
"Not now"

> "Yükseltme ertelendi"
"Upgrade postponed"

> "Yükselt"
"Upgrade"

> "Plan yükseltildi"
"Plan upgraded"

> "Klasörü paylaş…"
"Share folder…"

> "Klasör paylaşılsın mı?"
"Share the folder?"

> "Bağlantıyı bilen herkes Raporlar klasöründeki dosyaları görebilir."
"Anyone with the link can see the files in the Reports folder."

> "Paylaş"
"Share"

> "Bu bölümden aç"
"Open from this part"

> "Bölümün dialog'u kapatıldı"
"The part's dialog closed"

> "Değişiklikler kaydedilsin mi?"
"Save changes?"

> "Kaydetmezsen bu bölümde yaptıkların kaybolur."
"If you don't save, what you did in this part will be lost."

> "Kaydetme"
"Don't save"

> "Değişiklikler atıldı"
"Changes discarded"

> "Değişiklikler kaydedildi"
"Changes saved"

> "Ağaçta kalan"
"Stays in the tree"

> "Ağaçtan çıkarılan"
"Taken out of the tree"

> "Hareketle çıkar"
"Leaves with motion"

> "Kapalıyken de ağaçta: visible = false olunca temanın hareketiyle çıkar."
"In the tree while closed too: once visible = false, it leaves with the theme's motion."

> "Kapat"
"Close"

> "Bir anda gider"
"Gone at once"

> "Kapanınca kompozisyondan çıkar: çıkış hareketi oynamaz."
"Leaves the composition when it closes: the exit motion does not play."

> "Dosyalar artık sürüklenerek klasörlere taşınıyor."
"Files can now be dragged into folders."

> "Paylaşılan klasörlerde kimin ne değiştirdiği görünüyor."
"Shared folders now show who changed what."

> "Arama, dosya içindeki metni de buluyor."
"Search now finds text inside files too."

> "Çevrimdışıyken yapılan değişiklikler bağlantı gelince eşitleniyor."
"Changes made offline sync when the connection is back."

> İkonlu
With an icon

> `icon` başlığın üstünde durur ve başlık ortalanır. İkon süstür: anlamı başlık taşır, ekran okuyucu ikonu okumaz.
`icon` stands above the title, and the title is centred. The icon is decorative: the title carries the meaning, and a screen reader does not read the icon.

> Tek eylemli bir bildirim: araya girecek kadar önemli bir haber. Scrim'e basmak, geri hareketi ve Escape onu da kapatır.
A notice with a single action: news important enough to interrupt. A press on the scrim, the back gesture and Escape close it too.

> Form
Form

> `content` mesajın altına çağıranın içeriğini koyar: burada dosyanın yeni adını alan bir alan. İçerik taşıyan dialog, kısa bir başlıkla bile olabildiğince geniştir: alan o yeri doldurur. "Kaydet" ad boşken kapalıdır.
`content` puts the caller's content under the message: here a field that takes the file's new name. A dialog that holds content is as wide as it may be, even with a short title: the field fills that room. "Save" is disabled while the name is empty.

> Dokunarak açılınca odak alana geçmez: klavye kendiliğinden açılmaz. Klavyeyle açılınca odak ilk kontrolde başlar.
When the dialog is opened by touch the focus does not move to the field: the keyboard does not come up by itself. When it is opened with a keyboard the focus starts on the first control.

> Seçmek zorunlu
A required choice

> `dismissible = false`: scrim, geri hareketi ve Escape bir şey yapmaz, `onDismissRequest` çağrılmaz. Ekran okuyucuya scrim'in "Kapat" eylemi de sunulmaz.
`dismissible = false`: the scrim, the back gesture and Escape do nothing, and `onDismissRequest` is not called. A screen reader is not offered the scrim's "Close" action either.

> Kullanıcı eylemlerden birini seçmek zorundadır; bu yüzden her çıkış için bir eylem bulunur: koşulları kabul etmeyen "Çıkış yap"a basar. Yalnızca kullanıcının seçmesi gereken yerde kullanılır.
The user has to choose one of the actions, so there is an action for every way out: someone who does not accept the terms presses "Sign out". Use it only where the user must choose.

> Uzun içerik
Long content

> Pencereye sığmayan bir gövde: kırk satırlık sürüm notları. Yalnızca gövde kayar; başlık ve eylem yerinde, görünür kalır. Mesaj da içerikle birlikte kayar.
A body that does not fit the window: release notes of forty lines. Only the body scrolls; the title and the action stay where they are, in view. The message scrolls with the content too.

> Kısa soru, uzun mesaj
A short question, a long message

> Başlık, mesaj ve eylemlerden oluşan dialog en geniş parçası kadar geniştir, stilin iki genişliği arasında. Kısa bir soru en dar hâlindedir (`DialogStyle.minWidth`); uzun bir mesaj en geniş hâlinde (`maxWidth`) alt satıra geçer.
A dialog of a title, a message and actions is as wide as its widest part, between the style's two widths. A short question is at its narrowest (`DialogStyle.minWidth`); a long message wraps at the widest (`maxWidth`).

> İkisini sırayla aç: fark geniş bir pencerede, bir tablette belirgindir. İlki aynı zamanda en az yazılan dialog'dur: bir başlık ve eylemler.
Open the two in turn: the difference shows in a wide window, on a tablet. The first is also the dialog with the least to write: a title and actions.

> Kendi renkleri
Its own colours

> `colors` ile verilen renkler değişir, verilmeyen temanın kalır: burada zemin, başlık, mesaj ve ikon uygulamanın kendi morunda, scrim temanın.
The colours given with `colors` change, and one that is not given stays the theme's: here the fill, the title, the message and the icon are in the app's own purple, and the scrim is the theme's.

> Bu mor temanın hiçbir rolünde yok; bu yüzden üstünde okunan başlık ve mesaj rengini de çağıran verir. Zemin temanın bir rol rengi olsaydı başlık, mesaj ve ikon o rolle eşlenen rengi kendiliğinden alırdı.
This purple is in none of the theme's roles, so the colour that reads on it, for the title and the message, is the caller's to give too. Had the fill been one of the theme's role colours, the title, the message and the icon would have taken the colour paired with that role by themselves.

> Kendi stili
Its own style

> `style` yalnızca bu çağrının geometrisini değiştirir: köşeler temanın en küçük yuvarlaklığında (`ShapeRole.ExtraSmall`), en fazla genişlik 360dp, ikon 40dp. Verilmeyen alanlar, en az genişlik, pencereyle arasındaki boşluk ve gölge, temanın stilinden gelir.
`style` changes the geometry of this call alone: the corners have the theme's smallest rounding (`ShapeRole.ExtraSmall`), the widest width is 360dp and the icon 40dp. The fields that are not set, the narrowest width, the margin to the window and the shadow, come from the theme's style.

> Başka temadaki bir bölümde
In a part in another theme

> Sayfanın tersi renkte bir bölüm ve içinden açılan bir dialog. Bölüm ikinci bir temadır (`PantrixTheme(darkTheme = …)`); dialog da o temanın içinde çağrıldığı için onun renklerindedir: açık sayfada koyu, koyu sayfada açık bir dialog açılır.
A part in the opposite colours to the page, and a dialog opened from inside it. The part is a second theme (`PantrixTheme(darkTheme = …)`); the dialog is called inside that theme too, so it is in its colours: a dark dialog opens on a light page, and a light one on a dark page.

> Kapanırken ağaçta kalan dialog
A dialog that stays in the tree as it closes

> Kapalı bir dialog hiçbir şey kurmaz; bu yüzden ağaçta `visible = false` ile durur ve kapanırken temanın hareketiyle çıkar. İlk dialog böyledir.
A dialog that is closed composes nothing; so it stays in the tree with `visible = false`, and leaves with the theme's motion as it closes. The first dialog is like this.

> İkincisi bir `if`'in içindedir: kapanınca kompozisyondan çıkar ve hareketsiz, bir anda gider. Kaybedilen yalnızca çıkış hareketidir. İkisini sırayla kapat ve çıkışlarına bak; hareketin azaltıldığı temada ikisi de bir anda gider.
The second is inside an `if`: when it closes it leaves the composition and is gone at once, without the motion. The exit motion is all that is lost. Close the two in turn and watch them leave; in a theme with reduced motion both are gone at once.

> Uygulamayı durdurup kullanıcıdan bir karar isteyen, ya da görmeden geçilmemesi gereken bir haberi veren pencere. Pencerenin ortasında, bir scrim'in üstünde durur ve modaldır: arkasındaki hiçbir şeye basılamaz, Tab içinden çıkmaz.
A window that stops the app to ask the user for a decision, or to give news that must not go unseen. It sits in the middle of the app's window, above a scrim, and is modal: nothing behind it takes a press, and Tab never leaves it.

> Dialog kendini kapatmaz. `visible` true olduğu sürece görünür; scrim'e basmak, geri hareketi ve Escape `onDismissRequest`'i çağırır, eylemlerin düğmeleri kendi `onClick`'lerini. Kapatan, `visible`'ı false yapan çağıran koddur.
The dialog never closes itself. It is shown while `visible` is true; a press on the scrim, the back gesture and Escape call `onDismissRequest`, and the actions' buttons call their own `onClick`. What closes it is the calling code, which sets `visible` to false.

> **Başlık, mesaj, eylemler.** `title` kısa bir soru ya da cümledir, `message` altındaki açıklama. `actions` sona yaslı düğmelerdir; yan yana sığmadıklarında alt satıra geçerler.
**Title, message, actions.** `title` is a short question or statement, and `message` the explanation under it. `actions` are end-aligned buttons; they wrap onto another line when they do not fit side by side.

> **Güvenli seçenek önce.** Klavyeyle açılan dialog'da odak ilk kontrolde, çoğunlukla ilk eylemde başlar; bu yüzden "Vazgeç", "Sil"den önce yazılır. Dokunarak açılınca odak yerinde kalır.
**The safe choice first.** In a dialog opened with a keyboard the focus starts on the first control, usually the first action; so "Cancel" is written before "Delete". When it is opened by touch the focus stays where it is.

> **İkon.** `icon` başlığın üstünde durur ve başlığı ortalar. Süstür: ekran okuyucu onu okumaz.
**Icon.** `icon` stands above the title and centres it. It is decorative: a screen reader does not read it.

> **Kendi içeriği.** `content` mesajın altına bir form alanı ya da bir seçenek listesi koyar.
**Its own content.** `content` puts a form field or a list of choices under the message.

> **Genişlik.** Başlık, mesaj ve eylemlerden oluşan dialog en geniş parçası kadar geniştir, stilin iki genişliği arasında: kısa bir soru dardır, uzun bir mesaj en geniş hâlinde alt satıra geçer. İçerik taşıyan dialog olabildiğince geniştir.
**Width.** A dialog of a title, a message and actions is as wide as its widest part, between the style's two widths: a short question is narrow, and a long message wraps at the widest. A dialog that holds content is as wide as it may be.

> **Uzun gövde.** Pencere kısaysa yalnızca mesaj ve içerik kayar; başlık ve eylemler yerinde kalır.
**A long body.** In a short window only the message and the content scroll; the title and the actions stay where they are.

> **Kapatılamayan dialog.** `dismissible = false` ile scrim, geri hareketi ve Escape bir şey yapmaz; çıkış yalnızca eylemlerdir.
**A dialog that cannot be dismissed.** With `dismissible = false` the scrim, the back gesture and Escape do nothing; the actions are the only way out.

> **Kapanırken ağaçta kalır.** Kapalı bir dialog hiçbir şey kurmaz: ağaçta `visible = false` ile durur ve temanın hareketiyle çıkar. Açıkken kompozisyondan çıkarılan dialog hareketsiz, bir anda gider.
**It stays in the tree as it closes.** A dialog that is closed composes nothing: it stays in the tree with `visible = false` and leaves with the theme's motion. An open one that is taken out of the composition is gone at once, without the motion.

> **Renk ve stil.** `colors` zemini, başlığı, mesajı, ikonu ve scrim'i değiştirir; `style` köşeleri, genişlikleri, pencereyle arasındaki boşluğu, gölgeyi ve ikonun boyutunu. Köşeler büyük yuvarlaktır, gölge 6dp.
**Colour and style.** `colors` changes the fill, the title, the message, the icon and the scrim; `style` the corners, the widths, the margin to the window, the shadow and the icon's size. The corners are large rounded, and the shadow 6dp.

> **Ekran okuyucu.** Başlık dialog açılınca duyurulur ve içindekilerin başlığıdır. TalkBack dialog'un içinde kalır. Kapatılabilen dialog'da scrim, içerikten sonra okunan tek bir "Kapat" eylemidir.
**Screen reader.** The title is announced when the dialog opens and is the heading of what it holds. TalkBack stays inside the dialog. In a dialog that can be dismissed the scrim is a single "Close" action, read after the content.

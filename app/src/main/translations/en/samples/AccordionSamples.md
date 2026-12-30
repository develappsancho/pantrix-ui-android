# samples/AccordionSamples.kt

> Sık sorulan sorular: aralarında çizgi
Frequently asked questions: a line between them

> En yalın hâli, soru ve cevaplar. Açık bölümlerin anahtarları ekranın durumudur ve `rememberSaveable` ile tutulur; accordion onu `expanded` ile alır, bir başlığa basılınca yeni kümeyi `onExpandedChange` ile bildirir. İstenildiği kadar bölüm aynı anda açık kalır.
The plainest form, questions and answers. The keys of the open sections are the screen's state and are kept with `rememberSaveable`; the accordion takes them as `expanded` and, when a header is pressed, reports the new set with `onExpandedChange`. Any number of sections stay open at once.

> Varyant verilmedi: `Plain`, bölümlerin arasında bir çizgi ve çevrelerinde hiçbir şey. Satıra sığmayan uzun başlık alt satıra iner ve başlık onunla uzar. Son bölümün `enabled`'ı false: basılamaz, devre dışı yazının rengiyle yazılır ve kapalı kalır.
No variant is given: `Plain`, a line between the sections and nothing around them. A long title that does not fit on one line runs onto a second, and the header grows with it. The last section's `enabled` is false: it cannot be pressed, is written in the disabled text's colour and stays closed.

> "Siparişim ne zaman gelir?"
"When will my order arrive?"

> "İki iş günü içinde. Öğleden önce verilen siparişler ertesi gün teslim edilir."
"Within two working days. Orders placed before noon are delivered the next day."

> "Nasıl iade ederim?"
"How do I return an item?"

> "Otuz gün içinde, kutusuyla birlikte. Kargo ücreti bizden."
"Within thirty days, in its box. Shipping is on us."

> "Hediye paketi yaptırabilir miyim, paketin içine bir not ekletebilir miyim?"
"Can I have my order gift-wrapped, and can I have a note put inside the parcel?"

> "Evet. Ödeme adımında hediye paketi seçeneğini işaretleyin."
"Yes. Tick the gift-wrap option at checkout."

> "Kurumsal fatura"
"Company invoice"

> "Yakında"
"Coming soon"

> "Henüz açık değil."
"Not available yet."

> "Açık siparişler"
"Open orders"

> "SIP-2026-0914 · Yolda"
"SIP-2026-0914 · On its way"

> "SIP-2026-0921 · Hazırlanıyor"
"SIP-2026-0921 · Preparing"

> "Geçmiş siparişler"
"Past orders"

> "Son sipariş: 12 Eylül"
"Last order: 12 September"

> "Bildirimler"
"Notifications"

> "Açık"
"On"

> "Kapalı"
"Off"

> "E-posta"
"Email"

> "Anlık"
"Push"

> "Hesap"
"Account"

> "ada@pantrix.io"
"ada@pantrix.io"

> "Üyelik: 2024'ten beri"
"Member since 2024"

> "Teslimat notu"
"Delivery note"

> "Kurye notu"
"Note for the courier"

> "Zil çalışmıyor, kapıyı çalın"
"The doorbell does not work, please knock"

> "Teslimat adresi"
"Delivery address"

> "Pantrix A.Ş., Maslak, İstanbul"
"Pantrix A.Ş., Maslak, İstanbul"

> "Hepsini aç"
"Open all"

> "Hepsini kapat"
"Close all"

> "Pazartesi"
"Monday"

> "09.00 Haftalık plan"
"09.00 Weekly planning"

> "Salı"
"Tuesday"

> "14.00 Tasarım değerlendirmesi"
"14:00 Design review"

> "Çarşamba"
"Wednesday"

> "Toplantı yok"
"No meetings"

> "Sipariş özeti"
"Order summary"

> "Onaylandı"
"Confirmed"

> "Sipariş onaylandı; artık değiştirilemez."
"The order is confirmed; it can no longer be changed."

> "Ödeme"
"Payment"

> "Kart ile ödendi"
"Paid by card"

> "Plan"
"Plan"

> "Takım"
"Team"

> "On kullanıcıya kadar, aylık faturalandırılır."
"Up to ten users, billed monthly."

> "Kullanım"
"Usage"

> "Bu ay 48,2 milyon istek"
"48,2 million requests this month"

> "Kargo"
"Shipping"

> "Ücretsiz"
"Free"

> "Yarın öğleden önce yola çıkar."
"Ships tomorrow before noon."

> "Garanti"
"Warranty"

> "İki yıl"
"Two years"

> "Birinci adım"
"Step one"

> "Hesabını oluştur."
"Create your account."

> "İkinci adım"
"Step two"

> "E-postanı doğrula."
"Verify your email."

> Tek kenarın içinde, başlığın sonunda bir sayı
Inside one edge, with a count at a header's end

> `AccordionVariant.Bordered` bölümleri tek bir kenarın içine alır; aralarında yine bir çizgi vardır.
`AccordionVariant.Bordered` puts the sections inside one edge; there is still a line between them.

> Başlığın önündeki `icon` başlığın rengiyle çizilir ve ekran okuyucu onu atlar. Başlığın sonundaki sayı `trailing` ile verildi: başlık ile ok arasında durur, başlığın düğmesinin parçasıdır ve ekran okuyucu onu başlıkla birlikte okur. Burada küçük yazıyla yazıldı ve ona renk verilmedi.
The `icon` before the title is drawn in the title's colour, and a screen reader passes over it. The count at the header's end is given with `trailing`: it stands between the title and the chevron, is a part of the header's button, and a screen reader reads it with the title. Here it is written in small type and is given no colour.

> Her bölüm bir kart, aynı anda yalnızca biri açık
Each section a card, only one open at a time

> `AccordionVariant.Separated` her bölümü kendi kartı yapar, aralarında bir boşlukla. `singleExpanded` ile aynı anda yalnızca bir bölüm açık kalır: birini açmak açık olanı kapatır. İki açık bölümün gerisini ekranın dışına ittiği sayfalar içindir.
`AccordionVariant.Separated` makes each section a card of its own, with a gap between them. With `singleExpanded` only one section stays open at a time: opening one closes the one that was open. It is for pages where two open sections would push the rest off the screen.

> `subtitle` başlığın altındaki ikinci satırdır ve bölümün özetini söyler: anahtarları değiştir, "Bildirimler"in alt satırı "Açık" ile "Kapalı" arasında değişir.
`subtitle` is the second line, under the title, and gives the section's summary: flip the switches, and the subtitle of "Notifications" changes between "On" and "Off".

> Kapanan bölüm yazılanı saklar
A section that closes keeps what was typed

> Kapalı bir bölümün içeriği hiç oluşturulmaz; ama bölüm, geri yüklenmek üzere saklanan her şeyi kapalıyken de tutar. Alan metnini `rememberTextFieldState()` ile tutar ve bu durum saklanır.
A closed section's content is not composed at all; yet the section keeps, even while it is closed, everything that was saved to be restored. The field keeps its text with `rememberTextFieldState()`, and that state is saved.

> "Teslimat notu" bölümüne bir şey yaz, bölümü kapat ve yeniden aç: bölüm kapanınca alan ekrandan kalkar, yeniden açılınca yazdığın yerindedir.
Type something into the "Delivery note" section, close the section and open it again: when the section closes the field leaves the screen, and when it opens again what you typed is there.

> Dışarıdan açıp kapamak
Opening and closing from outside

> Açık bölümler ekranın durumu olduğu için accordion'ın dışından da değişir. Üstteki iki düğme başlıklara basmaz, yalnızca kümeyi değiştirir: biri bütün anahtarları koyar, öteki kümeyi boşaltır. Accordion yeni kümeyi çizer.
Since the open sections are the screen's state, they change from outside the accordion too. The two buttons above press no header; they only change the set: one puts every key into it, the other empties it. The accordion draws the new set.

> Tümü devre dışı
All disabled

> `enabled = false` bütün başlıkları basılamaz yapar ve her bölümü olduğu gibi tutar: açık olan açık, kapalı olan kapalı kalır. Başlıklar devre dışı yazının rengiyle yazılır. Tek bir bölüm için aynısını bölümün kendi `enabled`'ı yapar.
With `enabled = false` no header can be pressed and every section is held as it is: an open one stays open and a closed one closed. The headers are written in the disabled text's colour. A section's own `enabled` does the same for that section alone.

> Kendi renkleriyle
In its own colours

> `colors` accordion'a temanın değil, verilen renkleri verir: burada temada olmayan bir renkte kartlar. Dolgu `container` ile verilir; başlıklar ve içerik `content` rengini alır, çizgi ayrıca `divider` ile verilir. Verilmeyen renk temanınki kalır.
`colors` gives the accordion the colours set there in place of the theme's: here, cards in a colour the theme does not have. The fill is given with `container`; the headers and the content take the `content` colour, and the line is given separately, with `divider`. A colour that is left out stays the theme's.

> Bir dolgunun üstünde
On a fill

> `Plain` ve `Bordered` varyantların kendi dolgusu yoktur: arkalarındakinin üstünde dururlar. Burada accordion bir rolün dolgusuyla boyanmış bir yüzeyin içinde ve renk verilmedi: başlıklar, alt satır ve ok o dolgunun içindekilere verdiği renkle yazılır, çizgiler de o rengin bir payıyla çizilir. Temanın çizgisi bu dolguda okunmazdı.
The `Plain` and `Bordered` variants have no fill of their own: they stand on what is behind them. Here the accordion is inside a surface painted with a role's fill, and is given no colours: the titles, the subtitle and the chevron are written in the colour that fill gives what stands on it, and the lines are drawn in a share of that colour. The theme's line would not read on this fill.

> Kendi stiliyle
In its own style

> `style` accordion'ın geometrisini değiştirir; yalnızca verilen alanlar değişir, gerisi bileşenin kendi stilinden gelir. Burada başlığın en az yüksekliği 64dp, kartların arası 16dp verildi; köşeler markanın şekil ölçeğinden bir basamak değil, sabit 20dp: `ShapeSpec.Fixed`.
`style` changes the accordion's geometry; only the fields that are given change, and the rest comes from the component's own style. Here the header's least height is set to 64dp and the gap between the cards to 16dp; the corners are not a step of the brand's shape scale but a fixed 20dp: `ShapeSpec.Fixed`.

> İçeriği başlığının altında açılıp kapanan bölümler: uzun bir sayfa böylece parça parça okunur.
Sections whose content folds away under their headers, so that a long page can be read a part at a time.

> Hangi bölümlerin açık olduğu ekranın durumudur: accordion'a açık bölümlerin anahtarları verilir (`expanded`), bir başlığa basılınca açık olması gereken yeni küme geri bildirilir (`onExpandedChange`). Accordion kendiliğinden bir şey değiştirmez. Böylece ekran bir bağlantının gösterdiği bölümü açabilir, ekran dönünce açık olanı koruyabilir ya da kendi düğmesiyle hepsini kapatabilir.
Which sections are open is the screen's state: the accordion is given the keys of the open sections (`expanded`), and when a header is pressed it reports back the new set that is to be open (`onExpandedChange`). The accordion changes nothing by itself. That is what lets a screen open the section a link points at, keep what was open across a rotation, or close everything from a button of its own.

> **Üç varyant.** `variant` bölümlerin nasıl ayrıldığını söyler: `Plain` aralarına bir çizgi koyar, `Bordered` hepsini tek bir kenarla sarar, `Separated` her bölümü kendi kartı yapar.
**Three variants.** `variant` says how the sections are told apart: `Plain` puts a line between them, `Bordered` puts one edge around them all, `Separated` makes each section a card of its own.

> **Tek ya da çok bölüm.** İstenildiği kadar bölüm aynı anda açık kalır; `singleExpanded` ile birini açmak açık olanı kapatır.
**One section or many.** Any number of sections stay open at once; with `singleExpanded`, opening one closes the one that was open.

> **Başlığın parçaları.** Bir `AccordionSection`'ın başlığında `title`, altında `subtitle`, önünde `icon`, sonunda `trailing` durur. `trailing` başlığın düğmesinin parçasıdır ve onunla birlikte okunur: bir sayı, bir rozet; kendi başına bir denetim oraya konmaz.
**The parts of a header.** The header of an `AccordionSection` has its `title`, with `subtitle` under it, `icon` before it and `trailing` at its end. `trailing` is a part of the header's button and is read with it: a count, a badge; a control of its own does not belong there.

> **Anahtarlar.** Her bölümün `key`'i her dilde aynıdır ve bir accordion'da iki bölüm aynı anahtarı taşımaz.
**Keys.** Each section's `key` is the same in every language, and no two sections of an accordion have one key.

> **Kapalı bölüm oluşturulmaz.** Bir bölümün içeriği yalnızca bölüm açıkken kompoze edilir; `rememberSaveable` ile tuttuğu şey bölüm yeniden açıldığında yerindedir.
**A closed section is not composed.** A section's content is composed only while the section is open; what it kept with `rememberSaveable` is there again when the section is opened again.

> **Devre dışı.** Accordion'ın `enabled`'ı bütün başlıkları, bir bölümün kendi `enabled`'ı yalnızca onu basılamaz yapar; bölüm açık ya da kapalı, olduğu gibi kalır.
**Disabled.** The accordion's `enabled` keeps every header from being pressed, and a section's own `enabled` only that section's; open or closed, the section stays as it is.

> **Ekran okuyucu.** Başlık bir düğmedir ve bölümünün adını taşıyan bir başlıktır. Ekran okuyucuya basışın ne yapacağı sunulur, bölümü genişletmek ya da daraltmak, ve bölümün açık olup olmadığı söylenir. Ok bunun resmidir, okunmaz.
**Screen reader.** A header is a button and a heading that carries its section's name. A screen reader is offered what a press does, to expand the section or to collapse it, and is told whether the section is open. The chevron is a picture of that, and is not read.

> **Boy.** Başlık bir liste satırıdır, 56dp; dokunma hedefinden alçak olmaz, uzun bir başlıkla ve büyük yazıyla uzar. Köşeler kartınkilerdir.
**Height.** A header is a row of a list, 56dp; it is never lower than the touch target, and grows with a long title and a large type. The corners are the card's.

> **Renk.** `AccordionColors` dolguyu, yazının rengini ve çizgileri verir. Dolgusu olmayan varyantlar arkasındakinin üstünde durur: bir dolgunun üstünde, o dolgunun içindekilere verdiği renkle yazılır.
**Colour.** `AccordionColors` gives the fill, the text's colour and the lines. The variants that have no fill stand on what is behind them: on a fill, they are written in the colour that fill gives what stands on it.

> **Otomasyon.** `tagKey` ile accordion `Accordion_<tagKey>`, bir başlığı `Accordion_<tagKey>.Header_<key>`, açtığı içerik `Accordion_<tagKey>.Content_<key>` olur. Bir basış, bölümün anahtarıyla `expand` ya da `collapse` olarak bildirilir.
**Automation.** With `tagKey` the accordion is `Accordion_<tagKey>`, a header in it `Accordion_<tagKey>.Header_<key>` and what it opens `Accordion_<tagKey>.Content_<key>`. A press is reported as `expand` or `collapse`, with the section's key.

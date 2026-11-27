# samples/FileDropSamples.kt

> Ekler: türler, boyut ve satırlar
Attachments: kinds, size and rows

> Bir formun ekleri: PDF ya da görsel, birden fazla, her biri en çok 10 MB. Alınan her dosya bir satır olur ve gönderiliyormuş gibi dolan bir çubuk alır; kaldırma düğmesi satırı siler. Alınmayanlar nedenleriyle yardım metninde yazılır.
A form's attachments: PDF or pictures, several, each at most 10 MB. Every file taken becomes a row and gets a bar that fills as if it were being sent; the remove button deletes the row. The ones not taken are written in the supporting text with their reasons.

> "PDF ya da görsel, her biri en çok 10 MB"
"PDF or a picture, each at most 10 MB"

> "Profil resmi seçin"
"Choose a profile picture"

> "PNG, JPEG ya da WebP, en çok 2 MB"
"PNG, JPEG or WebP, at most 2 MB"

> "Seçilen resim"
"The chosen picture"

> "Bölge dosya alıyor"
"The zone takes files"

> "Raporlarınızı seçin"
"Choose your reports"

> "ya da başka bir uygulamadan buraya bırakın"
"or drop them here from another app"

> "Bırakın, rapora eklensin"
"Let go to add them to the report"

> "Alınan dosya: $taken"
"Files taken: $taken"

> "Bu tür alınmıyor: $names"
"This kind is not taken: $names"

> "Çok büyük: $names"
"Too large: $names"

> "Yalnızca bir dosya alınır: $names"
"Only one file is taken: $names"

> // Baytlar ancak istenince okunur: burada, bölgenin işi bittikten sonra.
// The bytes are read only when asked for: here, once the zone's work is done.

> Tek bir görsel ve ret nedeni
One picture and the reason it was refused

> Tek bir görsel, en çok 2 MB: bir profil resmi. Fotoğraf seçicisi açılır. Seçilen resim okunur ve gösterilir; daha büyüğü ya da görsel olmayan bir dosya reddedilir ve nedeni bölgenin altında hata olarak yazılır.
One picture, at most 2 MB: a profile picture. The photo picker opens. The chosen picture is read and shown; a larger one, or a file that is no picture, is refused, and why is written under the zone as an error.

> Kendi sözleri, renkleri ve devre dışı
The zone's own words, colours, and disabled

> Bölgenin kendi sözleri ve renkleri: üç satırını da çağıran yazar (ilk satırı, altındaki öteki yolu ve bir dosya üstündeyken söylediğini), dolgusu ve kenarı uygulamanın kendi rengidir. Verilmeyen bir söz temanın sözüdür. Anahtar kapalıyken bölge hiçbir şey almaz: basılmaz, üstüne bırakılan alınmaz, soluk çizilir.
The zone's own words and colours: the caller writes all three of its lines (its first line, the other way in under it, and what it says while a file is over it), and its fill and edge are the app's own colour. A word not given is the theme's. While the switch is off the zone takes nothing: it is not pressed, what is dropped on it is not taken, and it is drawn faint.

> Kendi stiliyle alçak bir alan ve sık satırlar
A low area and dense rows in their own style

> Kendi stiliyle: `FileDropStyle` bırakma alanının yüksekliğini, kesik çizgisini ve köşesini, `FileItemStyle` dosya satırının yüksekliğini ve ilerleme çizgisini verir. Verilmeyen her alan temanın stilinden gelir.
In their own style: `FileDropStyle` gives the drop area's height, its dashed line and its corners, `FileItemStyle` a file row's height and its progress line. Every field not given comes from the theme's style.

> Kullanıcının uygulamaya dosya verdiği yer: basınca Android'in seçicisini açan, başka bir uygulamadan üstüne bırakılan dosyaları alan kesik kenarlı bir bölge. Seçmek ve okumak foundation'ın dosya API'siyledir.
Where the user gives the app a file: a zone with a dashed edge that opens Android's picker when pressed and takes the files dropped on it from another app. Choosing and reading are done with foundation's file API.

> **Basmak her zaman çalışır.** Bölgeye basmak (ya da odaktayken Enter veya Boşluk) Android'in belge seçicisini açar; yalnızca görsel alınıyorsa fotoğraf seçicisini. İkisi de izin istemez.
**Pressing always works.** Pressing the zone (or Enter or Space while it has the focus) opens Android's document picker; where only pictures are taken, the photo picker. Neither asks for a permission.

> **Bırakmak da olur.** Bölünmüş ekranda ya da bir tabletin yan yana pencerelerinde, başka bir uygulamadan sürüklenen dosyalar bölgenin üstüne bırakılır. Sürüklerken bölge birincil rolün rengine döner ve "Eklemek için bırakın" der. Yazısı önce seçmeyi, sonra bırakmayı söyler: telefonun yolu basmaktır.
**Dropping works too.** In split screen, or in a tablet's windows side by side, files dragged from another app are dropped on the zone. While something is dragged over it the zone turns the primary role's colour and says "Drop to add". Its words put choosing first and dropping second: a phone's way is the press.

> **Eleme.** `accept` alınan türleri, `maxSize` en büyük boyutu, `multiple` birden fazla dosyayı belirler. Uymayan dosyalar nedenleriyle (tür, boyut, sayı) `onRejected`'a gider, gerisi `onFiles`'a; ne söyleneceği uygulamanındır.
**Screening.** `accept` sets the kinds taken, `maxSize` the largest size, `multiple` more than one file. Files that do not fit go to `onRejected` with their reasons (kind, size, number), the rest to `onFiles`; what to say is the app's.

> **Bölge durum tutmaz.** Alınan dosyaları uygulama tutar ve bölgenin altına `PantrixFileItem` satırları olarak dizer: ad (uzunsa ortası kısaltılır), dile göre boyut, kaldırma düğmesi, isteğe bağlı ilerleme ve hata.
**The zone keeps no state.** The app keeps the files taken and lists them under the zone as `PantrixFileItem` rows: the name (its middle cut when long), the size in the language's way, the remove button, an optional progress and an error.

> **Okumak.** `PantrixFile` adını, boyutunu ve türünü taşır; baytlarını `readBytes()` istendiğinde okur. Dosyanın kendi adresi de oradadır: `uri`.
**Reading.** A `PantrixFile` carries its name, size and type, and reads its bytes when `readBytes()` asks. The file's own address is there too: `uri`.

> **Ekran okuyucu.** Bütün bölge tek bir düğmedir. Kaç dosya alındığı ve kaç dosyanın alınmadığı kibarca duyurulur; `error` ile yardım metni hata olarak okunur.
**Screen reader.** The whole zone is one button. How many files were taken and how many were not is announced politely; with `error` the supporting text is read as the error.

> **Ölçüler.** Bölge 140dp yüksekliğindedir, satırlar 56dp.
**Sizes.** The zone is 140dp tall, the rows 56dp.

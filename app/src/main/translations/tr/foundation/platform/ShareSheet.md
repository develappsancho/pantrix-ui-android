# foundation/platform/ShareSheet.kt

> The system's own sheet for sending a text to another app: a message, a mail, a note, a chat. A link is sent as its text, and every app the sheet lists takes it so. A picture, or a file of any kind, is sent beside a text, or alone.
Bir metni başka bir uygulamaya göndermek için sistemin kendi sayfası: bir mesaja, bir e-postaya, bir nota, bir sohbete. Bir bağlantı metin olarak gönderilir ve sayfanın listelediği her uygulama onu böyle alır. Bir resim ya da herhangi bir dosya bir metnin yanında, ya da tek başına gönderilir.

> `rememberShareSheet` gives Android's chooser over `Intent.ACTION_SEND`, which answers `ShareResult.Started` once it is shown.
`rememberShareSheet`, `Intent.ACTION_SEND` üstünden Android'in seçicisini verir; seçici gösterilince `ShareResult.Started` cevabını verir.

> A sheet that `takesFiles` is given them as `PantrixFile`s, one the app made itself among them:
`takesFiles` olan bir sayfaya onlar `PantrixFile` olarak verilir, uygulamanın kendi yaptığı da:

> The files are lent to the app the reader chooses through a provider of the library's own, which its manifest adds to the app: `<the app's id>.com.pantrixui.android.shared`. No other app can read them.
Dosyalar, okurun seçtiği uygulamaya kütüphanenin kendi sağlayıcısıyla ödünç verilir; onu uygulamaya kütüphanenin manifesti ekler: `<uygulamanın kimliği>.com.pantrixui.android.shared`. Başka hiçbir uygulama onları okuyamaz.

> A test, or a preview, gives one of its own through `LocalShareSheet`:
Bir test ya da bir önizleme kendisininkini `LocalShareSheet` ile verir:

> Shows the sheet with `text`, and `title` where it has a place for one: the subject of a mail and the heading of the chooser. `onResult` is called once, on the main thread, with what became of it.
Sayfayı `text` ile, bir yeri olduğu yerde `title` ile gösterir: bir e-postanın konusu ve seçicinin başlığı. `onResult` bir kez, ana iş parçacığında, metne ne olduğuyla çağrılır.

> Whether the sheet sends files: Android's does. A sheet made of a function sends texts alone, and a screen offers to save the file instead there, with `rememberFileSaver`.
Sayfanın dosya gönderip göndermediği: Android'inki gönderir. Bir fonksiyondan yapılan sayfa yalnızca metin gönderir, orada ekran bunun yerine dosyayı kaydetmeyi önerir, `rememberFileSaver` ile.

> Shows the sheet with `files`, at least one, and with `text` and `title` where they are given: an app takes the files, the text or both, as it is made to. `onResult` is called once, on the main thread, with what became of them: `ShareResult.Failed` too where the sheet does not take files (`takesFiles`), or one of these cannot be read.
Sayfayı en az bir dosyayla, `files`, ve verildikleri yerde `text` ve `title` ile gösterir: bir uygulama, nasıl yapıldıysa öyle, dosyaları, metni ya da ikisini alır. `onResult` bir kez, ana iş parçacığında, onlara ne olduğuyla çağrılır: sayfa dosya almıyorsa (`takesFiles`) ya da bunlardan biri okunamıyorsa da `ShareResult.Failed`.

> `IllegalArgumentException` where `files` is empty.
`files` boşsa `IllegalArgumentException`.

> The system's own sheet for sending a text or files to another app: see `ShareSheet`. Where `LocalShareSheet` gives another sheet, or none, it is that one.
Bir metni ya da dosyaları başka bir uygulamaya göndermek için sistemin kendi sayfası: bkz. `ShareSheet`. `LocalShareSheet` başka bir sayfa verdiğinde, ya da hiçbirini vermediğinde, o olur.

> What became of a text, or of the files, given to `ShareSheet.share`.
`ShareSheet.share`'e verilen bir metne ya da dosyalara ne olduğu.

> The reader chose where to send it, and that app took it: what a sheet of the app's own may say.
Okur nereye gönderileceğini seçti ve o uygulama aldı: uygulamanın kendi sayfasının söyleyebileceği.

> The reader closed the sheet without choosing anything: nothing was sent.
Okur sayfayı hiçbir şey seçmeden kapattı: hiçbir şey gönderilmedi.

> The sheet was shown, and Android says no more: the system's chooser does not tell the app what its reader chose.
Sayfa gösterildi ve Android daha fazlasını söylemiyor: sistemin seçicisi okurun neyi seçtiğini uygulamaya söylemez.

> The sheet could not be shown: no app on the device takes what was given, the system refused it, or a file could not be read.
Sayfa gösterilemedi: cihazda verileni alan bir uygulama yok, sistem onu reddetti ya da bir dosya okunamadı.

> The sheet `rememberShareSheet` gives: Android's chooser, started from the context the composition is in, by default. A test or a preview gives another in its place, or null for a screen shown as if it had none.
`rememberShareSheet`'in verdiği sayfa: varsayılan olarak, kompozisyonun içinde olduğu bağlamdan başlatılan Android'in seçicisi. Bir test ya da bir önizleme yerine başka birini, hiç sayfası yokmuş gibi gösterilen bir ekran için de null verir.

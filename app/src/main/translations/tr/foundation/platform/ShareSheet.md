# foundation/platform/ShareSheet.kt

> The system's own sheet for sending a text to another app: a message, a mail, a note, a chat. A link is sent as its text, and every app the sheet lists takes it so.
Bir metni başka bir uygulamaya göndermek için sistemin kendi sayfası: bir mesaja, bir e-postaya, bir nota, bir sohbete. Bir bağlantı metin olarak gönderilir ve sayfanın listelediği her uygulama onu böyle alır.

> `rememberShareSheet` gives Android's chooser over `Intent.ACTION_SEND` of plain text, which answers `ShareResult.Started` once it is shown.
`rememberShareSheet`, düz metnin `Intent.ACTION_SEND`'i üstünden Android'in seçicisini verir; seçici gösterilince `ShareResult.Started` cevabını verir.

> A test, or a preview, gives one of its own through `LocalShareSheet`:
Bir test ya da bir önizleme kendisininkini `LocalShareSheet` ile verir:

> Shows the sheet with `text`, and `title` where it has a place for one: the subject of a mail and the heading of the chooser. `onResult` is called once, on the main thread, with what became of it.
Sayfayı `text` ile, bir yeri olduğu yerde `title` ile gösterir: bir e-postanın konusu ve seçicinin başlığı. `onResult` bir kez, ana iş parçacığında, metne ne olduğuyla çağrılır.

> The system's own sheet for sending a text to another app: see `ShareSheet`. Where `LocalShareSheet` gives another sheet, or none, it is that one.
Bir metni başka bir uygulamaya göndermek için sistemin kendi sayfası: bkz. `ShareSheet`. `LocalShareSheet` başka bir sayfa verdiğinde, ya da hiçbirini vermediğinde, o olur.

> What became of a text given to `ShareSheet.share`.
`ShareSheet.share`'e verilen bir metne ne olduğu.

> The reader chose where to send it, and that app took it: what a sheet of the app's own may say.
Okur nereye gönderileceğini seçti ve o uygulama aldı: uygulamanın kendi sayfasının söyleyebileceği.

> The reader closed the sheet without choosing anything: nothing was sent.
Okur sayfayı hiçbir şey seçmeden kapattı: hiçbir şey gönderilmedi.

> The sheet was shown, and Android says no more: the system's chooser does not tell the app what its reader chose.
Sayfa gösterildi ve Android daha fazlasını söylemiyor: sistemin seçicisi okurun neyi seçtiğini uygulamaya söylemez.

> The sheet could not be shown: no app on the device takes a text, or the system refused what it was given.
Sayfa gösterilemedi: cihazda metin alan bir uygulama yok ya da sistem kendisine verileni reddetti.

> The sheet `rememberShareSheet` gives: Android's chooser, started from the context the composition is in, by default. A test or a preview gives another in its place, or null for a screen shown as if it had none.
`rememberShareSheet`'in verdiği sayfa: varsayılan olarak, kompozisyonun içinde olduğu bağlamdan başlatılan Android'in seçicisi. Bir test ya da bir önizleme yerine başka birini, hiç sayfası yokmuş gibi gösterilen bir ekran için de null verir.

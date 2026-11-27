# foundation/files/FileSaver.kt

> The system's own window for saving a file: see `FileSaver`. It needs an activity that keeps results, a `ComponentActivity`, as every Compose activity is. Where `LocalFileSaver` gives a saver, it is that one.
Sistemin dosya kaydetmek için kendi penceresi: bkz. `FileSaver`. Sonuç tutan bir activity ister, her Compose activity'si gibi bir `ComponentActivity`. `LocalFileSaver` bir kaydedici veriyorsa o olur.

> The window is registered under a key of its own while the saver is in the composition, as the picker's are, and taken away when it leaves. The file is written off the main thread, and its answer given on the main one.
Pencere, kaydedici kompozisyondayken, seçicininkiler gibi kendi anahtarı altında kaydedilir ve kompozisyondan çıkınca kaldırılır. Dosya ana iş parçacığının dışında yazılır, cevabı ana iş parçacığında verilir.

> Hands the user a file the app made, to keep where they choose: the system's own window for a new document (`ACTION_CREATE_DOCUMENT`), the other half of `FilePicker`. The user chooses a provider, a folder and a name, and the file is written to the place the provider gives. No permission is asked for: the user's choice of a place is the leave to write there.
Uygulamanın yaptığı bir dosyayı kullanıcıya, seçtiği yerde tutması için verir: sistemin yeni belge için kendi penceresi (`ACTION_CREATE_DOCUMENT`), `FilePicker`'ın öteki yarısı. Kullanıcı bir sağlayıcı, bir klasör ve bir ad seçer; dosya sağlayıcının verdiği yere yazılır. İzin istenmez: kullanıcının bir yer seçmesi oraya yazma iznidir.

> A test, or a screen shown before a saver exists, gives one of its own:
Bir test ya da bir kaydedici var olmadan gösterilen bir ekran kendisininkini verir:

> Asks the user where to keep `file`, under its name and as its type, and writes it there. `onResult` is called once, on the main thread, with what became of it.
Kullanıcıya `file`'ı, adıyla ve türüyle, nerede tutacağını sorar ve oraya yazar. `onResult` bir kez, ana iş parçacığında, ona ne olduğuyla çağrılır.

> What became of a file given to `FileSaver.save`.
`FileSaver.save`'e verilen bir dosyaya ne olduğu.

> The user chose a place, and the file was written there.
Kullanıcı bir yer seçti ve dosya oraya yazıldı.

> The user closed the system's window without choosing a place: nothing was written.
Kullanıcı sistemin penceresini bir yer seçmeden kapattı: hiçbir şey yazılmadı.

> The file could not be read, or the place the user chose could not be written.
Dosya okunamadı ya da kullanıcının seçtiği yere yazılamadı.

> The saver `rememberFileSaver` gives inside it: what a test or a preview puts in the place of the system's. Null, the default, leaves the system's.
`rememberFileSaver`'ın içinde verdiği kaydedici: bir testin ya da bir önizlemenin sisteminkinin yerine koyduğu. Varsayılan null sisteminkini bırakır.

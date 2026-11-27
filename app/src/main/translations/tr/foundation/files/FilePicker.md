# foundation/files/FilePicker.kt

> Opens the system's own picker for files, and hands the app what the user chose.
Sistemin kendi dosya seçicisini açar ve kullanıcının seçtiğini uygulamaya verir.

> `rememberFilePicker` gives the system's: the documents of every provider the device has (`ACTION_OPEN_DOCUMENT`), or the photo picker where only pictures are asked for (`FilePickRequest.imagesOnly`). Neither asks for a permission.
`rememberFilePicker` sistemin seçicisini verir: cihazdaki her sağlayıcının belgeleri (`ACTION_OPEN_DOCUMENT`), ya da yalnızca görsel istenince fotoğraf seçicisi (`FilePickRequest.imagesOnly`). İkisi de izin istemez.

> A test, or a screen shown before a picker exists, gives one of its own:
Bir test ya da seçici olmadan önce gösterilen bir ekran kendi seçicisini verir:

> Opens the picker for `request`. `onPicked` is called on the main thread with what the user chose, in the order the system gives it, and is not called when the user chose nothing.
Seçiciyi `request` için açar. `onPicked`, kullanıcının seçtiğiyle, sistemin verdiği sırayla ana iş parçacığında çağrılır; kullanıcı hiçbir şey seçmediyse çağrılmaz.

> What a picker is asked for: the kinds of file it shows, and whether the user may choose more than one.
Bir seçiciden istenen: gösterdiği dosya türleri ve kullanıcının birden fazla dosya seçip seçemeyeceği.

> the kinds of file the picker shows. A file of none of them cannot be chosen.
seçicinin gösterdiği dosya türleri. Hiçbirinden olmayan bir dosya seçilemez.

> whether the user may choose more than one file.
kullanıcının birden fazla dosya seçip seçemeyeceği.

> Whether `file` is of a kind the picker shows.
`file`'ın seçicinin gösterdiği türlerden biri olup olmadığı.

> Whether only pictures are asked for: every kind is an image's. The system's photo picker is then opened, where a user's pictures are, in place of their files.
Yalnızca görsel istenip istenmediği: her tür bir görselin türüdür. O zaman dosyaları yerine kullanıcının resimlerinin durduğu, sistemin fotoğraf seçicisi açılır.

> The system's own pickers, opened through the activity's results: see `FilePicker`. It needs an activity that keeps results, a `ComponentActivity`, as every Compose activity is. Where `LocalFilePicker` gives a picker, it is that one.
Sistemin kendi seçicileri, etkinliğin sonuçlarıyla açılır: bkz. `FilePicker`. Sonuç tutan bir etkinlik ister, bir `ComponentActivity`; her Compose etkinliği öyledir. `LocalFilePicker` bir seçici verdiğinde o seçicidir.

> The app may read what the user chose for as long as it runs. Below Android 11 the photo picker is the documents' picker with only pictures in it, as androidx's activity library opens it there. The pickers are registered under a key of their own while the picker is in the composition, as Compose's `rememberLauncherForActivityResult` does, and taken away when it leaves.
Uygulama, kullanıcının seçtiğini çalıştığı sürece okuyabilir. Android 11'in altında fotoğraf seçicisi, androidx'in activity kütüphanesinin orada açtığı gibi, içinde yalnızca resimler olan belge seçicisidir. Seçiciler, seçici kompozisyondayken, Compose'un `rememberLauncherForActivityResult`'ı gibi kendi anahtarları altında kaydedilir ve kompozisyondan çıkınca kaldırılır.

> The picker `rememberFilePicker` gives inside it: what a test or a preview puts in the place of the system's, for every file drop zone of a screen at once. Null, the default, leaves the system's.
`rememberFilePicker`'ın içinde verdiği seçici: bir testin ya da önizlemenin, bir ekranın bütün dosya bırakma bölgeleri için bir kerede sistemin seçicisinin yerine koyduğu seçici. Varsayılan null, sisteminkini bırakır.

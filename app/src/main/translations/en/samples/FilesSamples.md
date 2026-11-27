# samples/FilesSamples.kt

> Dosya seçtirmek
Having a file chosen

> Android'in kendi seçicisi: "PDF seç" yalnızca PDF'leri gösterir ve birden çok dosya seçtirir (`FilePickRequest(accept = listOf(PantrixFileType.Pdf), multiple = true)`). Seçilenler adlarıyla ve boylarıyla altta yazar; vazgeçilirse liste boş gelir.
Android's own picker: "Choose PDFs" shows only PDFs and lets several files be chosen (`FilePickRequest(accept = listOf(PantrixFileType.Pdf), multiple = true)`). The chosen ones are written underneath with their names and sizes; on a cancel the list comes empty.

> "PDF seç"
"Choose PDFs"

> "Bir dosya seçilmedi"
"No file chosen"

> "Bırak"
"Drop"

> "Dosyaları buraya sürükle"
"Drag files here"

> "Bir dosya bırakılmadı"
"No file dropped"

> "teklif.pdf"
"offer.pdf"

> "ek.pdf"
"attachment.pdf"

> "Örnek dosyalar"
"Sample files"

> "Teklif seç"
"Choose an offer"

> "Bir teklif seçilmedi"
"No offer chosen"

> "Notu kaydet"
"Save the note"

> "not.txt"
"note.txt"

> "Pazartesi: tasarımı gözden geçir"
"Monday: go over the design"

> "Örnek kaydedici"
"Sample saver"

> "Raporu kaydet"
"Save the report"

> "rapor.csv"
"report.csv"

> "ay,ziyaret\nekim,1200"
"month,visits\noctober,1200"

> "Henüz kaydedilmedi"
"Not saved yet"

> "Kaydedildi"
"Saved"

> "Vazgeçildi"
"Cancelled"

> "Kaydedilemedi"
"Could not be saved"

> " · ${(bytes + 1023) / 1024} KB"
" · ${(bytes + 1023) / 1024} KB"

> Bir yere bırakılan dosyalar
Files dropped on a place

> Bir yere bırakılan dosyalar: kutu `fileDropTarget` taşır. Ekranı ikiye böl, yanına bir dosya uygulaması aç ve bir dosyayı kutunun üstüne sürükle: kutu üstündeyken renklenir, bırakınca dosyalar altta yazar. Tek uygulamalı bir telefonda dosya bırakılmaz; orada seçici kullanılır.
Files dropped on a place: the box carries `fileDropTarget`. Split the screen, open a files app beside it and drag a file over the box: the box takes a colour while it is over it, and on a drop the files are written underneath. On a phone with one app on the screen files are not dropped; the picker is used there.

> Örnek dosyalarla bir ekran
A screen with sample files

> Bir ekranın seçicisini dışarıdan vermek: "Örnek dosyalar" açıkken ekran `LocalFilePicker` ile bir örnek seçici alır ve "Teklif seç" Android'in seçicisini açmadan iki örnek dosya verir; kapalıyken Android'in seçicisi açılır. Ekranın kendisi değişmez, `rememberFilePicker()` çağırır: bir önizleme ya da test onu böyle sınar. `PantrixFileDrop` da varsayılan seçicisini buradan alır.
Giving a screen its picker from outside: while "Sample files" is on, the screen gets a sample picker through `LocalFilePicker`, and "Choose an offer" gives two sample files without opening Android's picker; while it is off, Android's picker opens. The screen itself does not change, it calls `rememberFilePicker()`: a preview or a test checks it this way. `PantrixFileDrop` takes its default picker from here too.

> Dosya kaydettirmek
Having a file saved

> Uygulamanın yaptığı bir dosyayı kullanıcıya vermek: "Notu kaydet" Android'in yeni belge penceresini açar, dosya seçilen yere yazılır ve ne olduğu altta yazar: kaydedildi, vazgeçildi ya da yazılamadı.
Handing the user a file the app made: "Save the note" opens Android's window for a new document, the file is written where the user chose, and what became of it is written underneath: saved, cancelled, or not written.

> Örnek kaydediciyle bir ekran
A screen with a sample saver

> Bir ekranın kaydedicisini dışarıdan vermek: "Örnek kaydedici" açıkken ekran `LocalFileSaver` ile bir kaydedici alır ve "Raporu kaydet" pencere açmadan dosyayı alıp kaydedildi der; kapalıyken Android'in penceresi açılır. Bir önizleme ya da test, ekranı değiştirmeden böyle sınar.
Giving a screen its saver from outside: while "Sample saver" is on, the screen is given a saver through `LocalFileSaver`, and "Save the report" takes the file without opening a window and says it was saved; while it is off, Android's window opens. A preview or a test checks a screen this way, without changing it.

> Dosyalar, bir bileşen olmadan: Android'in kendi dosya seçicisi ve bir yere bırakılan dosyalar. `PantrixFileDrop` bu ikisinin üstünde kurulur; kendi görünüşünü isteyen bir ekran onları doğrudan kullanır.
Files, without a component: Android's own file picker and files dropped on a place. `PantrixFileDrop` is built on these two; a screen that wants a look of its own uses them directly.

> **Seçici.** `rememberFilePicker()` Android'in belge seçicisini verir (`FilePicker`); `pick(request) { files -> … }` onu açar ve seçilenleri verir. `FilePickRequest` neyin gösterileceğini (`accept`) ve birden çok dosyanın seçilip seçilemeyeceğini (`multiple`) söyler. Yalnızca resim istendiğinde fotoğraf seçicisi açılır.
**Picker.** `rememberFilePicker()` gives Android's document picker (`FilePicker`); `pick(request) { files -> … }` opens it and hands over what was chosen. `FilePickRequest` says what is shown (`accept`) and whether several files can be chosen (`multiple`). Where only pictures are asked for, the photo picker opens.

> **Bırakmak.** `Modifier.fileDropTarget(onOver, onFiles)` bir öğeye bırakılan dosyaları alır: bölünmüş ekranda ya da bir tabletin yan yana pencerelerinde, başka bir uygulamadan. `onOver` dosyalar üstündeyken `true` söyler. Bir telefonun yanında çoğu zaman başka bir uygulama yoktur: bırakma yeri hiçbir zaman tek yol değildir, yanına bir seçici konur.
**Dropping.** `Modifier.fileDropTarget(onOver, onFiles)` takes the files dropped on an element: in split screen, or in a tablet's windows side by side, from another app. `onOver` says `true` while files are over it. A phone mostly has no other app beside it: a place to drop is never the only way, and a picker is put beside it.

> **Kaydetmek.** `rememberFileSaver()` Android'in yeni belge penceresini verir (`FileSaver`); `save(file) { result -> … }` dosyayı kullanıcının seçtiği yere yazar ve ne olduğunu söyler (`FileSaveResult`): kaydedildi, vazgeçildi ya da yazılamadı.
**Saving.** `rememberFileSaver()` gives Android's window for a new document (`FileSaver`); `save(file) { result -> … }` writes the file where the user chooses and says what became of it (`FileSaveResult`): saved, cancelled, or not written.

> **Dosya.** `PantrixFile` adını, boyunu ve türünü taşır; içeriği istenince okunur.
**File.** `PantrixFile` carries its name, size and type; its content is read when it is asked for.

> **Bir ekranın seçicisi.** `LocalFilePicker` bir seçici verince `rememberFilePicker()` Android'inkinin yerine onu döndürür: bir önizleme ya da bir test, bir ekranın bütün seçicilerine aynı seçiciyi bir kerede verir. `LocalFileSaver` kaydedici için aynısını yapar.
**A screen's picker.** Where `LocalFilePicker` gives a picker, `rememberFilePicker()` returns it in the place of Android's: a preview or a test gives every picker of a screen the same one at once. `LocalFileSaver` does the same for the saver.

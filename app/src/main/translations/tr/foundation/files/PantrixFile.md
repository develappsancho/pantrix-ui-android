# foundation/files/PantrixFile.kt

> A file the user gave the app: chosen in the system's picker (`rememberFilePicker`) or dropped on a drop target (`fileDropTarget`).
Kullanıcının uygulamaya verdiği bir dosya: sistemin seçicisinde seçilen (`rememberFilePicker`) ya da bir bırakma hedefine bırakılan (`fileDropTarget`).

> The system hands a chosen or a dropped file over as a content `Uri`, which this keeps as `uri`, for the code that needs it, and reads its name, size and kind from its provider.
Sistem seçilen ya da bırakılan bir dosyayı bir içerik `Uri`'si olarak verir; bu onu, ona ihtiyacı olan kod için `uri` olarak tutar ve adını, boyutunu ve türünü sağlayıcısından okur.

> Nothing is read until `readBytes` is called. A file is not a value: two files of one name and one size are two files, as two sheets of paper are.
`readBytes` çağrılana kadar hiçbir şey okunmaz. Bir dosya bir değer değildir: aynı adda ve aynı boyutta iki dosya, iki kâğıt gibi iki dosyadır.

> what the file is called, with its extension where it has one, and without the folders it is in.
dosyanın adı, uzantısı varsa uzantısıyla, içinde durduğu klasörler olmadan.

> how many bytes the file has, or null where its provider does not say.
dosyanın kaç bayt olduğu ya da sağlayıcısı söylemiyorsa null.

> what the file holds, as a MIME type: what its provider says, or what its extension does, or `application/octet-stream`.
dosyanın tuttuğu, MIME türü olarak: sağlayıcısının söylediği, ya da uzantısının söylediği, ya da `application/octet-stream`.

> Reads the whole file into memory, off the main thread for a file a provider holds. A file that is no longer there, or that the app may no longer read, throws the provider's error.
Dosyanın tamamını belleğe okur; bir sağlayıcının tuttuğu dosya için ana iş parçacığının dışında. Artık orada olmayan ya da uygulamanın artık okuyamadığı bir dosya sağlayıcının hatasını fırlatır.

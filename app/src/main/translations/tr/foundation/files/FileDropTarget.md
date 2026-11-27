# foundation/files/FileDropTarget.kt

> Takes the files dropped on this element, from another app beside it in a split screen or in a window of its own, as `PantrixFile`s.
Bu öğenin üstüne, bölünmüş ekranda yanındaki ya da kendi penceresindeki başka bir uygulamadan bırakılan dosyaları `PantrixFile` olarak alır.

> Compose hands a drop over as a `DragEvent` whose `ClipData` holds content `Uri`s: this turns them into files. It asks the activity for the right to read what another app dropped, which a drop that is not asked for loses.
Compose bir bırakmayı, `ClipData`'sı içerik `Uri`'leri tutan bir `DragEvent` olarak verir: bu, onları dosyalara çevirir. Başka bir uygulamanın bıraktığını okuma hakkını etkinlikten ister; istenmeyen bir bırakmada bu hak kaybolur.

> Dragging a file in needs another app beside this one, which a phone seldom has. A drop target is never the only way to give an app a file: put a `FilePicker` beside it, on the same press.
Bir dosyayı sürükleyip getirmek bu uygulamanın yanında başka bir uygulama ister, bir telefonda bu nadirdir. Bir bırakma hedefi uygulamaya dosya vermenin hiçbir zaman tek yolu değildir: yanına aynı basışla açılan bir `FilePicker` koyun.

> whether a drop is taken. A target that is not does not light up either: it is never told something is over it.
bir bırakmanın alınıp alınmadığı. Almayan hedef ışıklanmaz da: üstünde bir şey olduğu ona hiç söylenmez.

> told true when something that may hold files is dragged over this element, and false when it leaves, is dropped or the drag ends somewhere else.
dosya tutabilecek bir şey bu öğenin üstüne sürüklenince true, ayrılınca, bırakılınca ya da sürükleme başka bir yerde bitince false söylenir.

> handed the files of a drop, on the main thread. It is not called for a drop that held none.
bir bırakmanın dosyaları ana iş parçacığında ona verilir. Dosya tutmayan bir bırakma için çağrılmaz.

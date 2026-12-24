# samples/DataTableShowcaseSamples.kt

> Projeler: zengin hücreler ve kapalı satırlar
Projects: rich cells and closed rows

> Bir ürünün projeleri: her hücre düz yazıdan fazlasıdır. Proje kolonunda harfli bir karo, ad ve eş aralıklı paket adı; cihaz türleri renkli noktalarla; örnekleme ve saklama birer etiketle; tarihin altında yaşı durur. Hücreye herhangi bir içerik konur: `DataTableColumn`'un `cell`'i bir bileşimdir.
A product's projects: every cell is more than plain text. The project column has a tile with a letter, a name and a package name in monospace; the kinds of device are coloured dots; sampling and retention are a label each; under the date stands its age. A cell takes any content: a `DataTableColumn`'s `cell` is a composable.

> Başlıklar küçük, aralıklı büyük harflerdir: yazı stili `headerTextStyle` ile verilir, başlıkların kendisi büyük harfle yazılır (tablo bir başlığı kendiliğinden büyük harfe çevirmez: "ı" ile "i" her dilde aynı büyümez). Başlığın arkasındaki şerit `DataTableColors.headerContainer`'dır.
The headers are small capitals set apart: the type is given with `headerTextStyle`, and the headers themselves are written in capitals (the table does not turn a header to capitals by itself: "ı" and "i" do not grow alike in every language). The band behind the header is `DataTableColors.headerContainer`.

> Pasif iki proje kapalıdır (`rowEnabled`): satırın gösterdiği her şey soluk çizilir. API anahtarı olmayan projede sayının yanında bir uyarı işareti durur; rengin söylediğini adı da söyler.
The two inactive projects are closed (`rowEnabled`): everything the row shows is drawn fainter. A project without an API key has a warning mark beside its count; what the colour says, its name says too.

> Dar bir ekranda tablo kayıtların listesine döner ve her proje `listContent` ile verilen kartla çizilir: üstte ad ve durum, altında cihazlar ve anahtarlar, en altta etiketler ve tarih.
On a narrow screen the table becomes a list of records, and each project is drawn with the card given with `listContent`: the name and the status on top, the devices and the keys under them, the labels and the date at the foot.

> "Çökme Grupları"
"Crash Groups"

> "312 gruptan ${SHOWCASE_CRASHES.size} tanesi gösteriliyor"
"Showing ${SHOWCASE_CRASHES.size} of 312 groups"

> "İstekler"
"Requests"

> "18.402 istekten ${SHOWCASE_REQUESTS.size} tanesi gösteriliyor"
"Showing ${SHOWCASE_REQUESTS.size} of 18,402 captured"

> "Tablo"
"Table"

> "Kartlar"
"Cards"

> "$minutes dk önce"
"$minutes min ago"

> "${minutes / 60} sa önce"
"${minutes / 60} hr ago"

> "Telefon"
"Phone"

> "Tablet"
"Tablet"

> "Saat"
"Watch"

> "PROJE"
"PROJECT"

> "CİHAZ"
"DEVICE"

> "API ANAHTARI"
"API KEYS"

> "ÖRNEKLEME VE SAKLAMA"
"SAMPLING & RETENTION"

> "DURUM"
"STATUS"

> "OLUŞTURULMA"
"CREATED"

> "Anahtar yok"
"No keys"

> "%${project.sampling}"
"${project.sampling}%"

> "${project.retentionDays} gün"
"${project.retentionDays}d"

> "Aktif"
"Active"

> "Pasif"
"Inactive"

> "API anahtarı"
"API keys"

> "Pantrix Shop"
"Pantrix Shop"

> "io.pantrix.shop"
"io.pantrix.shop"

> "12 Mar 2024"
"12 Mar 2024"

> "18 ay"
"18 months"

> "Pantrix Seller"
"Pantrix Seller"

> "io.pantrix.seller"
"io.pantrix.seller"

> "4 Haz 2024"
"4 Jun 2024"

> "15 ay"
"15 months"

> "Pantrix Courier"
"Pantrix Courier"

> "io.pantrix.courier"
"io.pantrix.courier"

> "22 Eyl 2024"
"22 Sep 2024"

> "11 ay"
"11 months"

> "Pantrix Watch"
"Pantrix Watch"

> "io.pantrix.watch"
"io.pantrix.watch"

> "8 Oca 2025"
"8 Jan 2025"

> "8 ay"
"8 months"

> "Pantrix Pay"
"Pantrix Pay"

> "io.pantrix.pay"
"io.pantrix.pay"

> "14 Şub 2025"
"14 Feb 2025"

> "6 ay"
"6 months"

> "Pantrix Ops Console"
"Pantrix Ops Console"

> "io.pantrix.ops"
"io.pantrix.ops"

> "3 Nis 2025"
"3 Apr 2025"

> "5 ay"
"5 months"

> "Pantrix Labs Sandbox"
"Pantrix Labs Sandbox"

> "io.pantrix.labs.sandbox"
"io.pantrix.labs.sandbox"

> "27 May 2025"
"27 May 2025"

> "3 ay"
"3 months"

> "Pantrix Kiosk"
"Pantrix Kiosk"

> "io.pantrix.kiosk"
"io.pantrix.kiosk"

> "19 Ağu 2025"
"19 Aug 2025"

> "3 hafta"
"3 weeks"

> "Ölümcül"
"Fatal"

> "ANR"
"ANR"

> "Ölümcül değil"
"Non-fatal"

> "Açık"
"Open"

> "İnceleniyor"
"Investigating"

> "Çözüldü"
"Resolved"

> "Yok sayıldı"
"Ignored"

> "İSTİSNA"
"EXCEPTION"

> "SAYI"
"COUNT"

> "KULLANICI"
"USERS"

> "ÖNEM"
"SEVERITY"

> "SON GÖRÜLME"
"LAST SEEN"

> "YIĞIN İZİ"
"STACK FRAME"

> "Ayrıntıları göster"
"Show details"

> "${crash.exception}: ayrıntılar istendi"
"${crash.exception}: details asked for"

> "Yok say"
"Ignore"

> "${crash.exception}: yok sayıldı"
"${crash.exception}: ignored"

> "İLETİ"
"MESSAGE"

> "%$share"
"$share%"

> "${crash.location} ($owner.kt:184)"
"${crash.location} ($owner.kt:184)"

> "androidx.recyclerview.widget.RecyclerView\$Adapter.bindViewHolder (RecyclerView.java:7532)"
"androidx.recyclerview.widget.RecyclerView\$Adapter.bindViewHolder (RecyclerView.java:7532)"

> "com.pantrix.checkout.CartLineAdapter.submitList (CartLineAdapter.kt:61)"
"com.pantrix.checkout.CartLineAdapter.submitList (CartLineAdapter.kt:61)"

> "at $frame"
"at $frame"

> "${grouped(crash.count)} çökme · ${grouped(crash.users)} kullanıcı"
"${grouped(crash.count)} crashes · ${grouped(crash.users)} users"

> "Samsung Galaxy A54 · Android 13"
"Samsung Galaxy A54 · Android 13"

> "Xiaomi Redmi Note 12 · Android 12"
"Xiaomi Redmi Note 12 · Android 12"

> "Samsung Galaxy S21 · Android 14"
"Samsung Galaxy S21 · Android 14"

> "java.lang.NullPointerException"
"java.lang.NullPointerException"

> "com.pantrix.checkout.CartFragment.onBindViewHolder"
"com.pantrix.checkout.CartFragment.onBindViewHolder"

> "Attempt to invoke virtual method 'java.lang.String com.pantrix.model.CartLine.getSku()' on a "
"Attempt to invoke virtual method 'java.lang.String com.pantrix.model.CartLine.getSku()' on a "

> "null object reference"
"null object reference"

> "java.lang.IllegalStateException"
"java.lang.IllegalStateException"

> "com.pantrix.payment.PaymentSheet.commitTransaction"
"com.pantrix.payment.PaymentSheet.commitTransaction"

> "Can not perform this action after onSaveInstanceState"
"Can not perform this action after onSaveInstanceState"

> "ANR: Input dispatching timed out"
"ANR: Input dispatching timed out"

> "com.pantrix.home.HomeActivity.onCreate"
"com.pantrix.home.HomeActivity.onCreate"

> "Input dispatching timed out: waited 5008ms for MotionEvent"
"Input dispatching timed out: waited 5008ms for MotionEvent"

> "java.lang.IndexOutOfBoundsException"
"java.lang.IndexOutOfBoundsException"

> "com.pantrix.gallery.ProductGalleryAdapter.getItem"
"com.pantrix.gallery.ProductGalleryAdapter.getItem"

> "Index 5 out of bounds for length 5"
"Index 5 out of bounds for length 5"

> "java.util.ConcurrentModificationException"
"java.util.ConcurrentModificationException"

> "com.pantrix.sync.OrderSyncWorker.doWork"
"com.pantrix.sync.OrderSyncWorker.doWork"

> "java.util.ArrayList\$Itr.checkForComodification"
"java.util.ArrayList\$Itr.checkForComodification"

> "android.database.sqlite.SQLiteFullException"
"android.database.sqlite.SQLiteFullException"

> "com.pantrix.data.CatalogDao.insertAll"
"com.pantrix.data.CatalogDao.insertAll"

> "database or disk is full (code 13 SQLITE_FULL)"
"database or disk is full (code 13 SQLITE_FULL)"

> "java.lang.OutOfMemoryError"
"java.lang.OutOfMemoryError"

> "com.pantrix.media.ImageLoader.decodeBitmap"
"com.pantrix.media.ImageLoader.decodeBitmap"

> "Failed to allocate a 48771084 byte allocation with 16777216 free bytes"
"Failed to allocate a 48771084 byte allocation with 16777216 free bytes"

> "android.view.WindowManager\$BadTokenException"
"android.view.WindowManager\$BadTokenException"

> "com.pantrix.checkout.CheckoutDialog.show"
"com.pantrix.checkout.CheckoutDialog.show"

> "Unable to add window -- token android.os.BinderProxy is not valid; is your activity running?"
"Unable to add window -- token android.os.BinderProxy is not valid; is your activity running?"

> "retrofit2.HttpException: HTTP 503"
"retrofit2.HttpException: HTTP 503"

> "com.pantrix.network.ApiClient.execute"
"com.pantrix.network.ApiClient.execute"

> "HTTP 503 Service Unavailable"
"HTTP 503 Service Unavailable"

> "ANR: Broadcast of Intent"
"ANR: Broadcast of Intent"

> "com.pantrix.push.NotificationReceiver.onReceive"
"com.pantrix.push.NotificationReceiver.onReceive"

> "Broadcast of Intent { act=com.google.android.c2dm.intent.RECEIVE } timed out"
"Broadcast of Intent { act=com.google.android.c2dm.intent.RECEIVE } timed out"

> "java.lang.SecurityException"
"java.lang.SecurityException"

> "com.pantrix.location.StorePickerFragment.requestFix"
"com.pantrix.location.StorePickerFragment.requestFix"

> "Client must have ACCESS_FINE_LOCATION permission to request PRIORITY_HIGH_ACCURACY locations"
"Client must have ACCESS_FINE_LOCATION permission to request PRIORITY_HIGH_ACCURACY locations"

> "kotlin.KotlinNullPointerException"
"kotlin.KotlinNullPointerException"

> "com.pantrix.profile.AddressBookViewModel.select"
"com.pantrix.profile.AddressBookViewModel.select"

> "Required value was null"
"Required value was null"

> "Wi-Fi"
"Wi-Fi"

> "İSTEK"
"REQUEST"

> "KAYNAK"
"SOURCE"

> "SÜRE"
"DURATION"

> "BOYUT"
"SIZE"

> "ZAMAN"
"TIME"

> "POST"
"POST"

> "DELETE"
"DELETE"

> "YAVAŞ"
"SLOW"

> "${request.millis} ms"
"${request.millis} ms"

> "${request.millis / 1000},${(request.millis % 1000 / 10).toString().padStart(2, '0')} sn"
"${request.millis / 1000}.${(request.millis % 1000 / 10).toString().padStart(2, '0')} s"

> "0 B"
"0 B"

> "${tenths / 10},${tenths % 10} KB"
"${tenths / 10}.${tenths % 10} KB"

> "${tenths / 10} KB"
"${tenths / 10} KB"

> "TANIMLAYICILAR"
"IDENTIFIERS"

> "İstek"
"Request"

> "İz"
"Trace"

> "4bf92f3577b34da6"
"4bf92f3577b34da6"

> "Oturum"
"Session"

> "ses_a3f21c4d"
"ses_a3f21c4d"

> "Kullanıcı"
"User"

> "u_84f21a"
"u_84f21a"

> "Cihaz"
"Device"

> "dev_9c14be"
"dev_9c14be"

> "Sürüm"
"Build"

> "https://${request.url}"
"https://${request.url}"

> "HATA"
"FAIL"

> "OK"
"OK"

> "GET"
"GET"

> "api.pantrix.io/v3/catalog/facets?category=grocery&locale=tr-TR&page=2"
"api.pantrix.io/v3/catalog/facets?category=grocery&locale=tr-TR&page=2"

> "CatalogRepository"
"CatalogRepository"

> "api.pantrix.io/v3/cart/lines?cartId=8f21ac&source=product-detail"
"api.pantrix.io/v3/cart/lines?cartId=8f21ac&source=product-detail"

> "CartRepository"
"CartRepository"

> "api.pantrix.io/v3/checkout/quote?cartId=8f21ac&promo=WELCOME10"
"api.pantrix.io/v3/checkout/quote?cartId=8f21ac&promo=WELCOME10"

> "QuoteRepository"
"QuoteRepository"

> "cdn.pantrix.io/products/SH-2841/hero@3x.webp?v=1842&fit=cover"
"cdn.pantrix.io/products/SH-2841/hero@3x.webp?v=1842&fit=cover"

> "ImageLoader"
"ImageLoader"

> "5G"
"5G"

> "api.pantrix.io/v3/auth/refresh?grant=refresh_token&client=android"
"api.pantrix.io/v3/auth/refresh?grant=refresh_token&client=android"

> "AuthInterceptor"
"AuthInterceptor"

> "api.pantrix.io/v3/orders?status=open&limit=25&cursor=eyJpZCI6MTIzfQ"
"api.pantrix.io/v3/orders?status=open&limit=25&cursor=eyJpZCI6MTIzfQ"

> "OrdersViewModel"
"OrdersViewModel"

> "4G"
"4G"

> "api.pantrix.io/v3/cart/lines/SH-2841?cartId=8f21ac&reason=user"
"api.pantrix.io/v3/cart/lines/SH-2841?cartId=8f21ac&reason=user"

> "api.pantrix.io/v3/search?q=zeytinyagi&facets=brand,price&page=1&sort=relevance"
"api.pantrix.io/v3/search?q=zeytinyagi&facets=brand,price&page=1&sort=relevance"

> "SearchViewModel"
"SearchViewModel"

> "api.pantrix.io/v3/users/me/addresses?include=default"
"api.pantrix.io/v3/users/me/addresses?include=default"

> "ProfileRepository"
"ProfileRepository"

> "api.pantrix.io/v3/payments/intents?provider=iyzico&installments=3"
"api.pantrix.io/v3/payments/intents?provider=iyzico&installments=3"

> "PaymentRepository"
"PaymentRepository"

> // Üç tablonun ortak parçaları.
// What the three tables share.

> // Projeler.
// Projects.

> // Çökme grupları.
// Crash groups.

> // Son görülen önce: az dakika, "büyük" olandır.
// The one seen last comes first: fewer minutes is the "larger".

> // İstekler.
// Requests.

> // Yeni olan "büyük"tür: az dakika önce olan sırada sonra gelir.
// The newer is the "larger": the one fewer minutes ago comes later in the order.

> // Bir satır en az 200dp ister: sığdıkları kadarı yan yana durur ve satırı aralarında paylaşır.
// A line asks for 200dp at the least: as many as fit stand side by side and share the row between them.

> Çökme grupları: sıralama ve satırın ayrıntısı
Crash groups: sorting and a row's detail

> Bir uygulamanın çökme grupları: çok görülen en üstte. Sayı, kullanıcı ve son görülme kolonları sıralanır; başlıktaki ok büyükten küçüğe aşağıyı, küçükten büyüğe yukarıyı gösterir. Her kolonun en büyük değeri kalın yazılır.
An app's crash groups: the one seen most on top. The count, users and last seen columns sort; the arrow in the header points down for largest first and up for smallest first. The largest value of each column is written bold.

> Satırın sonundaki oka bas: çökmenin ayrıntısı satırın altında, tablonun genişliğinde açılır. Ok satırın sonunda durur, kolonlar yana kaysa da yerinde kalır; başında durması istenirse stil söyler (`DataTableStyle(expander = DataTableExpander.Start)`). Ayrıntıda yığın izi eş aralıklı bir blokta, yanında ileti ve çökmenin en çok görüldüğü cihazlar vardır; geniş yerde yan yana, dar yerde alt alta dizilirler.
Press the chevron at the row's end: the crash's detail opens under the row, as wide as the table. The chevron stands at the row's end and stays there while the columns scroll sideways; a style says so where it is to stand at the start (`DataTableStyle(expander = DataTableExpander.Start)`). In the detail the stack frames are in a monospace block, with the message and the devices the crash is seen on most beside them: side by side where there is room, one under the other where there is not.

> Tablonun üstündeki başlık ve "kaç gruptan kaçı" yazısı araç çubuğundadır (`toolbar`). Dar bir ekranda her grup bir karttır: istisnanın adı ve yeri, altında önem ve durum etiketleri, en altta sayılar.
The title over the table and the "how many of how many" note are in the toolbar (`toolbar`). On a narrow screen each group is a card: the exception's name and place, the severity and status labels under them, and the counts at the foot.

> İstekler: tablo ya da kartlar
Requests: a table or cards

> Yakalanan ağ istekleri. Durum kodu rengiyle, yöntem bir etiketle, adres eş aralıklı yazıyla durur; uzun adresin başı ve sonu görünür, ortası kesilir. Süre kolonunda değerin yanında bir çubuk vardır: yavaş istek turuncu, hata dönen istek kırmızıdır, ve yavaş olanın adresinin yanında "YAVAŞ" yazar.
Captured network requests. The status code stands in its colour, the method in a label and the address in monospace; a long address shows its start and its end, and is cut in the middle. The duration column has a bar beside the value: a slow request is orange and one that returned an error red, and a slow one has "SLOW" written beside its address.

> Araç çubuğundaki "Tablo" ve "Kartlar" düğmeleri düzeni seçer (`layout`): tablo her genişlikte tablodur ve sığmayınca yana kayar; kartlar her genişlikte kayıtların listesidir. Dar bir pencerede örnek kartlarla açılır.
The "Table" and "Cards" buttons in the toolbar choose the layout (`layout`): the table is a table at every width and scrolls sideways where it does not fit; the cards are a list of records at every width. In a narrow window the example opens as cards.

> Kartlarda her isteği `listContent` çizer: üstte durum kodu, yöntem ve sonuç; altında adres; onun altında boyut, ağ ve zaman, sonda süre; en altta kaydın genişliğinde süre çubuğu. Kayıtların çerçevesi, aralarındaki çizgi, sondaki ok ve açılan ayrıntı tablonundur: iki düzen aynı `rowDetail`'i gösterir, ve birinde açılan istek ötekinde de açıktır.
As cards, each request is drawn by `listContent`: on top the status code, the method and the outcome; under them the address; under that the size, the network and the time, with the duration at the end; and at the foot a bar of the duration as wide as the record. The edge around the records, the line between them, the chevron at a record's end and the detail it opens are the table's: both layouts show the same `rowDetail`, and a request that is open in one is open in the other.

> İstekler duruma, süreye, boyuta ve zamana göre sıralanır: başlığa basınca o kolona göre dizilirler, bir daha basınca sıra ters döner, üçüncüsünde kalkar. Kartlarda başlık yoktur; sıralayan kolonların adları kayıtların üstündeki şeritte durur ve aynı düğmelerdir. Bunu tablo yapar, örnek yalnızca `sort` ile `onSortChange`'i ve kolonların `comparator`'ını verir. Her kolon hücresindeki yazıyla değil arkasındaki sayıyla karşılaştırır: yazı olarak "412 KB", "84,1 KB"den önce gelirdi. Örnek en yeni istek üstte açılır.
The requests sort by status, duration, size and time: a press on a header puts them in that column's order, another turns the order round, and a third takes it away. As cards they have no header; the names of the columns that sort stand in the strip over the records, and are the same buttons. That is the table's doing: the example gives only `sort`, `onSortChange` and the columns' `comparator`. Each column compares by the number behind its cell and not by the text in it: as texts, "412 KB" would come before "84.1 KB". The example opens with the newest request on top.

> Şeritte ok yalnızca sıralı kolonun adının yanında durur. Adlar sığmazsa şerit yana kayar, taştığı uca doğru solar ve sıralı olanın adı görünür yere gelir; dar bir telefonda dört ad yan yana sığar. Kaynak kolonu da sıralar, ama yalnızca tabloda: kartlar kaynağı göstermez, ve `showInList = false` ile adı şeritte durmaz.
In the strip the arrow stands only beside the name of the column the records are ordered by. Where the names do not fit, the strip scrolls sideways, fades towards the end it goes on past, and brings the name of that column into view; on a narrow phone four names fit side by side. The source column sorts too, but in the table alone: the cards do not show the source, and with `showInList = false` its name does not stand in the strip.

> Satırın ya da kaydın sonundaki ok isteğin tanımlayıcılarını ve adresin tamamını açar; adres seçilip kopyalanabilir. Bir istek açılınca açık olan kapanır: `expansion = DataTableExpansion.Single` ile aynı anda tek satır açık durur. Söylenmezse tablo açılan her satırı açık tutar.
The chevron at the end of a row or of a record opens the request's identifiers and the whole address; the address can be selected and copied. Opening a request closes the one that was open: with `expansion = DataTableExpansion.Single` one row is open at a time. Told nothing, the table keeps every row it opens.

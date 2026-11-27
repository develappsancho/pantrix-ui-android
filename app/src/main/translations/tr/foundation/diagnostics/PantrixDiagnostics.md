# foundation/diagnostics/PantrixDiagnostics.kt

> Where a theme's diagnostics send what they find.
Bir temanın tanılamasının bulduğunu gönderdiği yer.

> `Off`, the default, turns the checks off as well: they return at their first line, and a release build pays next to nothing for them. Pantrix does not know what kind of build it runs in, so an app turns them on in its debug build: `PantrixTheme(diagnostics = if (BuildConfig.DEBUG) PantrixDiagnostics.Log else PantrixDiagnostics.Off)`. A test or an inspector keeps them with `PantrixFindings`.
Varsayılan `Off` denetimleri de kapatır: ilk satırlarında dönerler ve bir yayın sürümü onlar için neredeyse hiçbir şey ödemez. Pantrix hangi tür bir derlemede çalıştığını bilmez; bu yüzden bir uygulama onları kendi debug derlemesinde açar: `PantrixTheme(diagnostics = if (BuildConfig.DEBUG) PantrixDiagnostics.Log else PantrixDiagnostics.Off)`. Bir test ya da bir inspector bulguları `PantrixFindings` ile toplar.

> A finding is reported once while it lasts, and again if it comes back after it was put right. A squeezed touch target, which a layout makes, is reported once it has lasted half a second: a row that opens squeezes what it holds for a moment. Two nodes with one tag are reported once they have lasted a second and a half, longer than a page transition, which shows the page that goes and the one that comes together.
Bir bulgu sürdüğü sürece bir kez bildirilir; düzeltildikten sonra geri gelirse yeniden. Bir yerleşimin yaptığı sıkışan bir dokunma hedefi yarım saniye sürünce bildirilir: açılan bir satır içindekini bir an sıkıştırır. Aynı etiketi taşıyan iki düğüm, bir sayfa geçişinden uzun, bir buçuk saniye sürünce bildirilir: geçiş, giden sayfayla gelen sayfayı birlikte gösterir.

> Called with each `finding` on the UI thread, outside composition and layout.
Her `finding` ile arayüz iş parçacığında, kompozisyonun ve yerleşimin dışında çağrılır.

> Turns the checks off: nothing is looked for, and nothing is reported.
Denetimleri kapatır: hiçbir şey aranmaz, hiçbir şey bildirilmez.

> Writes each finding to Logcat, as a warning under the tag `Pantrix`.
Her bulguyu Logcat'e, `Pantrix` etiketiyle bir uyarı olarak yazar.

> What a check found: which check, where, and why.
Bir denetimin bulduğu: hangi denetim, nerede ve neden.

> The check that found it.
Onu bulan denetim.

> The component it was found in, e.g. `Button`, or null where no component is known.
Bulunduğu bileşen, örneğin `Button`; bir bileşen bilinmiyorsa null.

> The automation tag of the node it was found on, or null where the node carries none.
Bulunduğu düğümün otomasyon etiketi; düğüm bir etiket taşımıyorsa null.

> The enclosing `TestScope` chain, e.g. `Checkout.PaymentForm`, or null outside one.
Dıştaki `TestScope` zinciri, örneğin `Checkout.PaymentForm`; bir bölümün dışında null.

> What is wrong and how it is put right, in English: a developer reads it, not the app's user.
Neyin yanlış olduğu ve nasıl düzeltileceği, İngilizce: onu uygulamanın kullanıcısı değil bir geliştirici okur.

> The measured values the message speaks of, such as the `ratio` a contrast has and the one it needs.
İletinin sözünü ettiği ölçülen değerler: bir kontrastın `ratio`'su ve gerektirdiği oran gibi.

> A kind of defect that only a running screen shows, which a theme's diagnostics look for while they are on.
Yalnızca çalışan bir ekranın gösterdiği, bir temanın tanılamasının açıkken aradığı bir kusur türü.

> Two nodes of one window carry the same automation tag, and a test that looks for it cannot tell which of them it found.
Bir pencerenin iki düğümü aynı otomasyon etiketini taşır ve onu arayan bir test hangisini bulduğunu bilemez.

> A colour is hard to read on the colour it is drawn on: text under 4.5:1, large text and the mark of a control under 3:1, as WCAG 2.2 measures them.
Bir renk üstüne çizildiği renkte zor okunur: WCAG 2.2'nin ölçtüğü gibi yazı 4,5:1'in, büyük yazı ve bir kontrolün işareti 3:1'in altında.

> A control is laid out in less room than Android's touch target, and answers to a press in less than it.
Bir kontrol Android'in dokunma hedefinden daha az yere yerleştirilir ve bir basışa ondan daha az bir yerde yanıt verir.

> What a screen reader says for a control or a picture is blank.
Bir ekran okuyucunun bir kontrol ya da bir resim için söylediği boştur.

> The theme's language has no strings of its own, and the components speak English in it.
Temanın dilinin kendi sözleri yoktur ve bileşenler o dilde İngilizce konuşur.

> A keyboard shortcut is heard first by a node around the one it is on, and never runs there.
Bir klavye kısayolunu önce bulunduğu düğümün çevresindeki bir düğüm duyar ve kısayol bulunduğu yerde hiç çalışmaz.

> A graph's links run in a circle: the link that closes it is drawn backwards and lays nothing out, where the graph was most likely meant to have none.
Bir grafiğin bağları bir döngüye giriyor: döngüyü kapatan bağ geriye çizilir ve hiçbir şeyi yerleştirmez; oysa grafiğin büyük olasılıkla döngüsüz olması amaçlanmıştı.

> Where the checks of the components inside a theme send what they find: the theme's `diagnostics`.
Bir temanın içindeki bileşenlerin denetimlerinin bulduğunu gönderdiği yer: temanın `diagnostics`'i.

> A theme whose diagnostics change while its content is shown turns the checks of that content on or off at once.
İçeriği gösterilirken tanılaması değişen bir tema, o içeriğin denetimlerini hemen açar ya da kapatır.

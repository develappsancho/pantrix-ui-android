# components/elements/spinner/Spinner.kt

> A spinning arc for work in progress, announced as a polite live region; it keeps still under reduced motion.
Süren bir iş için dönen bir yay; kibar bir canlı bölge olarak duyurulur, azaltılmış hareket ayarında durur.

> loading, progress indicator, activity indicator, busy, indeterminate progress, loader
yükleniyor, yükleme göstergesi, ilerleme göstergesi, meşgul, bekleme, dönen çember

> A spinning arc that says something is in progress, `size` square; it keeps still when the system asks for reduced motion. Drawn in `color`, or else the content colour of where it sits, as in a solid button, or the primary colour: the theme's own grounds give no content colour, so on the page, on a surface and in a card it is the brand's. `contentDescription` reaches screen readers as a polite live region; pass null inside something that already says it is loading.
Bir işin sürdüğünü söyleyen, dönen bir yay. Karedir: bir kenarı `size` kadardır. Sistem hareketin azaltılmasını istediğinde yerinde durur. `color` ile verilen renkte çizilir. Renk verilmezse, dolu bir düğmede olduğu gibi, bulunduğu yerin içerik rengini alır. O da yoksa primary rengindedir: temanın kendi zeminleri içerik rengi vermez, bu yüzden sayfada, bir yüzeyde ve bir kartta markanın rengindedir. `contentDescription` ekran okuyuculara araya girmeyen bir canlı bölge olarak ulaşır. Yüklendiğini zaten söyleyen bir şeyin içinde null verilir.

> the spinner's modifier.
spinner'ın modifier'ı.

> the spinner's width and height: the theme's `SpinnerStyle` unless given, 18dp.
spinner'ın eni ve boyu: verilmezse temanın `SpinnerStyle`'ı, 18dp.

> the arc's colour, or else the content colour of where it sits, or else the theme's `primary`.
yayın rengi, yoksa durduğu yerin içerik rengi, o da yoksa temanın `primary`'si.

> what a screen reader is told, politely: the strings' `loading` unless given; null to say nothing.
ekran okuyucuya kibarca söylenen: verilmezse sözlerin `loading`'i; hiçbir şey söylememek için null.

> the spinner's automation key: the spinner is `Spinner_<tagKey>`, and without one a key of where it is called. Visible text is never the key.
spinner'ın otomasyon anahtarı: spinner `Spinner_<tagKey>`'dır, anahtar yoksa çağrıldığı yerden bir anahtar alır. Görünen metin hiçbir zaman anahtar olmaz.

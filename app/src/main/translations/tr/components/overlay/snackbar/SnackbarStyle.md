# components/overlay/snackbar/SnackbarStyle.kt

> Where a `PantrixSnackbarHost` shows its snackbars.
Bir `PantrixSnackbarHost`'un snackbar'larını gösterdiği yer.

> Along the top edge, in the middle.
Üst kenarda, ortada.

> In the bottom corner where lines start: bottom left, and bottom right in a right-to-left layout.
Satırların başladığı alt köşede: sol altta, sağdan sola bir düzende sağ altta.

> Along the bottom edge, in the middle.
Alt kenarda, ortada.

> In the bottom corner where lines end: bottom right, and bottom left in a right-to-left layout. In a wide window it keeps clear of navigation along the start edge, such as a sidebar.
Satırların bittiği alt köşede: sağ altta, sağdan sola bir düzende sol altta. Geniş bir pencerede baş kenardaki gezinmeden, örneğin bir sidebar'dan, uzak durur.

> `PantrixSnackbarHost`'s placement and its snackbars' geometry.
`PantrixSnackbarHost`'un snackbar'larını gösterdiği yer ve o snackbar'ların geometrisi.

> The padding inside a snackbar comes from the theme's spacing, and its height and margin scale with the density as well; the width limit and the elevation do not. A snackbar's colours are not part of its style: they come from its `SnackbarTone`'s colour role, and from `SnackbarColors` where a host has its own.
Snackbar'ın iç boşluğu temanın boşluklarından gelir; yüksekliği ve kenar payı da yoğunlukla ölçeklenir. Genişlik sınırı ve yükselti ölçeklenmez. Bir snackbar'ın renkleri stilinin parçası değildir: `SnackbarTone`'unun renk rolünden gelir, sunucunun kendi renkleri varsa `SnackbarColors`'tan.

> Where the host shows its snackbars: in the middle of the bottom edge.
Sunucunun snackbar'larını gösterdiği yer: alt kenarın ortası.

> The snackbar's corners: extra small.
Snackbar'ın köşeleri: en küçük.

> The widest a snackbar gets. In a narrower host it spans the host, less the margin.
Bir snackbar'ın en çok genişliği. Daha dar bir sunucuda, kenar payı dışında sunucunun tamamına yayılır.

> The height of a snackbar whose message fits on one line.
Mesajı tek satıra sığan bir snackbar'ın yüksekliği.

> Kept clear between a snackbar and the host's edges, inside the window's safe area.
Snackbar ile sunucunun kenarları arasında, pencerenin güvenli alanının içinde açık bırakılan pay.

> How high the snackbar floats over the app, which is how large its shadow is.
Snackbar'ın, uygulamanın üstünde ne kadar yüksekte durduğu, yani gölgesinin ne kadar büyük olduğu.

> What the snackbars of a `PantrixSnackbarHost` are painted with, for a host that does not take their tones' colours: a colour that is set is used on every snackbar of the host, and one that is left out stays the tone's.
Tonlarının renklerini almayan bir sunucu için, bir `PantrixSnackbarHost`'un snackbar'larının boyandığı renkler: verilen renk sunucunun her snackbar'ında kullanılır, verilmeyen tonun kalır.

> A tone still gives a snackbar its icon and the way it is announced: only what it is painted in is the host's.
Snackbar'a ikonunu ve nasıl duyurulacağını yine tonu verir: sunucunun olan yalnızca boyandığı renktir.

> A fill given here that is one of the theme's own colours brings the colour the theme pairs with it for what is drawn on it, unless that is given too. A fill no role has does not: what reads on it is the caller's to give.
Burada verilen dolgu temanın kendi renklerinden biriyse, üstüne çizilenlerin rengi de ayrıca verilmediği sürece, temanın o dolguyla eşleştirdiği rengi getirir. Hiçbir rolde olmayan bir dolgu getirmez: üstünde okunan rengi çağıran verir.

> The snackbar's fill. The `color` of its tone's role.
Snackbar'ın dolgusu. Tonunun rolünün `color`'ı.

> The message, the icon, the action's label and the close button's cross: the colour that reads on `container`. The `onColor` of its tone's role.
Mesaj, ikon, eylemin etiketi ve kapatma düğmesinin çarpısı: `container`'ın üstünde okunan renk. Tonunun rolünün `onColor`'ı.

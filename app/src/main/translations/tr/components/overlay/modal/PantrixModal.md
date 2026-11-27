# components/overlay/modal/PantrixModal.kt

> A modal layer of the app's own over a scrim, in the middle of the window or near its top: back, Escape and the scrim dismiss it, the focus stays inside it, and it keeps to one half of a fold.
Uygulamanın kendi modal katmanı, bir scrim'in üstünde, pencerenin ortasında ya da üstüne yakın: geri, Escape ve scrim onu kapatır, odak içinde kalır ve bir katlanmanın tek yarısında durur.

> overlay, scrim, lightbox, custom dialog, focus trap, full screen modal, backdrop
modal, katman, scrim, ışık kutusu, özel dialog, odak tuzağı, tam ekran modal

> A modal layer of the app's own: a scrim over the whole window, and over it content the app draws, with everything a modal of Pantrix does. It is what `PantrixDialog` and `PantrixCommandPalette` stand on, for a layer neither of them draws: a search with filters of its own, a picture shown large, an editor that fills a phone.
Uygulamanın kendi modal katmanı: bütün pencerenin üstünde bir perde ve onun üstünde, Pantrix'in bir modalının yaptığı her şeyle, uygulamanın çizdiği içerik. `PantrixDialog`'un ve `PantrixCommandPalette`'in üstünde durduğu katmandır; ikisinin de çizmediği bir katman için: kendi süzgeçleri olan bir arama, büyük gösterilen bir resim, bir telefonu dolduran bir düzenleyici.

> The modal never hides itself. Back, Escape and a press on the scrim call `onDismissRequest`, and the caller sets `visible` to false; the content leaves with the theme's motion, and once it has gone nothing of the modal is composed. It enters a frame after its window has first drawn, so that the motion is seen.
Modal kendini hiç gizlemez. Geri, Escape ve perdeye basmak `onDismissRequest`'i çağırır, `visible`'ı çağıran false yapar; içerik temanın hareketiyle çıkar ve gittiğinde modalın hiçbir şeyi kurulmaz. Penceresi ilk kez çizildikten bir kare sonra girer, hareket görünsün diye.

> Focus follows the WAI-ARIA dialog pattern. Opened from the keyboard, the modal moves the focus to the first control of the content, and Tab then goes round inside it and never reaches the app under it; opened by touch, the focus stays where it was, so that no software keyboard rises unasked. Once the modal has closed the focus is where it was. Under the modal the app draws no focus ring. A screen reader hears `paneTitle` as the modal appears, then the content, and last the scrim, as one action called by the theme's word for closing where a press on it dismisses.
Odak WAI-ARIA'nın dialog kalıbına uyar. Klavyeyle açılan modal odağı içeriğin ilk denetimine taşır, Tab da içeride döner ve altındaki uygulamaya hiç ulaşmaz; dokunarak açılınca odak olduğu yerde kalır, yazılım klavyesi istenmeden açılmasın diye. Modal kapandığında odak olduğu yerdedir. Modalın altında uygulama odak halkası çizmez. Ekran okuyucu modal belirirken `paneTitle`'ı, sonra içeriği ve en son, basılınca kapattığı yerde, temanın kapatma sözüyle adlanan tek bir eylem olarak perdeyi duyar.

> The modal gives its content no fill, no shape and no width: the content draws itself, as large as it is, in the room `margin` leaves. Where a fold divides the window, the content keeps to the half it was opened from; opened inside a `PantrixWindowFrame`, the modal takes the frame for its window.
Modal içeriğine dolgu, şekil ya da genişlik vermez: içerik kendini, kendi boyunda, `margin`'in bıraktığı yerde çizer. Bir katlanma pencereyi böldüğünde içerik açıldığı yarıda kalır; bir `PantrixWindowFrame`'in içinde açılan modal o çerçeveyi pencere sayar.

> whether the modal is shown. Set to false, the content leaves with its motion, and then nothing is composed.
modalın gösterilip gösterilmediği. false yapılınca içerik hareketiyle çıkar ve sonra hiçbir şey kurulmaz.

> called when the user asks to close the modal: back, Escape, or a press on the scrim.
kullanıcı modalı kapatmak istediğinde çağrılır: geri, Escape ya da perdeye basmak.

> applied to the content, inside `margin`: the node it tags is the content as it is drawn, and a press anywhere on it is the content's, never the scrim's.
içeriğe, `margin`'in içinde uygulanır: etiketlediği düğüm içeriğin çizildiği hâlidir ve üstünde herhangi bir yere basmak içeriğindir, perdenin değil.

> where the content sits: in the middle of the window, or near its top.
içeriğin durduğu yer: pencerenin ortası ya da üstüne yakın.

> the room kept between the content and the window's safe area, side by side. It is part of the scrim: a press in it, right beside the content, dismisses as one anywhere else on the scrim does. None, with content that fills what it is given, makes the content the whole safe area, as an editor on a phone is.
içerikle pencerenin güvenli alanı arasında, kenar kenar bırakılan boşluk. Perdenin parçasıdır: içeriğin hemen yanında ona basmak, perdenin başka bir yerine basmak gibi kapatır. Hiç boşluk, kendisine verileni dolduran içerikle, içeriği bütün güvenli alan yapar, bir telefondaki düzenleyici gibi.

> what a screen reader announces as the modal appears: what it is, in a word or two.
modal belirirken ekran okuyucunun duyurduğu: ne olduğu, bir iki sözle.

> whether a press on the scrim asks to dismiss. Where it does not, the scrim is a fill a screen reader passes over.
perdeye basmanın kapatmayı isteyip istemediği. İstemiyorsa perde, ekran okuyucunun atladığı bir dolgudur.

> whether back and Escape ask to dismiss.
geri ve Escape'in kapatmayı isteyip istemediği.

> what is drawn over the app while the modal is shown, fading with the content: the theme's scrim unless given. The theme's background makes the modal a page of its own, the window's bars and all.
modal gösterilirken uygulamanın üstüne çizilen, içerikle birlikte solan: verilmezse temanın perdesi. Temanın zemini, pencerenin çubuklarıyla birlikte, modalı kendi başına bir sayfa yapar.

> the modal's automation key: the content is `Modal_<tagKey>`. A dismissal is reported as a `Modal` event, `dismiss`, which says whether it came by the scrim or by back.
modalın otomasyon anahtarı: içerik `Modal_<tagKey>`'dir. Bir kapatma, perdeden mi geriden mi geldiğini söyleyen bir `Modal` olayı, `dismiss`, olarak bildirilir.

> what the modal shows, drawn by the app.
modalın gösterdiği, uygulamanın çizdiği.

> Where `PantrixModal`'s content sits in the window, which also says how it enters and leaves.
`PantrixModal`'ın içeriğinin pencerede durduğu yer; nasıl girip çıktığını da o söyler.

> In the middle of the window's safe area, fading and growing in, as a dialog does.
Pencerenin güvenli alanının ortasında, bir dialog gibi belirerek ve büyüyerek girer.

> Near the top of the window's safe area, in the middle across, fading and growing in: a search or a palette, whose field stays where it is while what is under it grows and shrinks.
Pencerenin güvenli alanının üstüne yakın, yatayda ortada, belirerek ve büyüyerek girer: altındakiler büyüyüp küçülürken alanı yerinde kalan bir arama ya da bir palet.

# foundation/theme/PantrixPreviewTheme.kt

> Pantrix's theme as a preview shows a screen: in the dark or the light, in the window and at the moment the preview chooses, whatever the machine the preview is drawn on. A screen's previews then draw its states as a screenshot test of the same states draws them in `PantrixTestTheme`.
Bir önizlemenin bir ekranı gösterdiği Pantrix teması: koyu ya da açık, önizlemenin seçtiği pencerede ve anda; önizleme hangi makinede çizilirse çizilsin. Bir ekranın önizlemeleri böylece hâllerini, aynı hâllerin bir ekran görüntüsü testinin `PantrixTestTheme`'de çizdiği gibi çizer.

> The app's own theme goes inside it. A theme inside another keeps what this one sets unless it sets it itself: the window and the clock, Android's conventions, and its own colours dark or light as `dark` says.
Uygulamanın kendi teması onun içine konur. Bir başkasının içindeki tema, kendisi vermedikçe bunun verdiğini korur: pencereyi ve saati, Android'in kurallarını; kendi renklerini de `dark`'ın dediği gibi koyu ya da açık.

> Motion is reduced, so that nothing is drawn halfway, and the conventions are Android's with high contrast text off, as in a test. The language is the device's unless the theme inside gives one.
Hareket azaltılmıştır, hiçbir şey yarı yolda çizilmesin diye; kurallar da, bir testteki gibi, yüksek karşıtlıklı metin kapalıyken Android'inkilerdir. İçteki tema bir dil vermedikçe dil cihazınkidir.

> whether the screen is in the dark theme.
ekranın koyu temada olup olmadığı.

> the window the screen is told it is in, its size and its folds, standing over the whole preview; null for the preview's own.
ekrana içinde olduğu söylenen pencere, boyu ve katlarıyla, bütün önizlemenin üstünde durarak; null verilirse önizlemenin kendisininki.

> the time the screen reads: its today, the hour a time picker opens at, a chart's moments; null for the device's.
ekranın okuduğu zaman: bugünü, bir saat seçicinin açıldığı saat, bir grafiğin anları; null verilirse cihazınki.

> the screen, in the app's own theme.
uygulamanın kendi temasındaki ekran.

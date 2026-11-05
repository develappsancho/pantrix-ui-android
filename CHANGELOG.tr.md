# Değişiklik Günlüğü

English: [CHANGELOG.md](./CHANGELOG.md)

Pantrix UI Android'de nelerin değiştiği, kütüphaneyi kullanan biri için.

- **Biçim:** bu dosya [Keep a Changelog](https://keepachangelog.com/tr-TR/1.1.0/)'a, sürümler
  [Semantic Versioning](https://semver.org/lang/tr/)'e uyar.
- **Sürümler:** kütüphanenin kendi numaraları vardır. Her sürüm, Pantrix UI'ın Compose Multiplatform kütüphanesinin hangi
  sürümünün API'sini izlediğini söyler (`README.tr.md`, "Sürümler").
- **Kıran değişiklikler:** 1.0.0'a kadar bir ara sürüm API'yi kırabilir. Kıran bir değişiklik **Kıran** diye işaretlenir.
- **Neyin satır aldığı:** [CONTRIBUTING.tr.md](./CONTRIBUTING.tr.md#değişiklik-günlüğü) hangi değişikliğin satır aldığını ve
  satırın nasıl yazıldığını söyler.

## [Yayınlanmamış]

### Eklenenler

#### Açıklamalar

`com.pantrixui.android:annotations`

- `@PantrixComponent`, `@PantrixExample` ve `@PantrixComponentPart`: bir bileşeni, örneklerini ve parçalarını, Pantrix
  UI'ın Compose Multiplatform kütüphanesinin kendininkileri işaretlediği gibi işaretler.

#### Foundation

`com.pantrixui.android:foundation`

- `PantrixTheme`, bir `DesignPreset` üstünde ya da Pantrix'in kendi görünüşünde, sistem nasılsa açık ya da koyu; renkleri,
  yazı ölçeği, şekilleri, aralıkları, yükseltisi, hareketi, yoğunluğu ve bileşen stilleriyle: Pantrix UI'ın tasarım
  sisteminin token'ları, Compose Multiplatform kütüphanesinin değerleriyle.
- Temanın yazı tipi Plus Jakarta Sans, kütüphanenin kaynaklarından (`PantrixTypeface.Default`). Android 7.0 ve 7.1'de tek
  dosya her ağırlığın yerini tutar ve kalını Android kendisi çizer.
- İngilizce, Türkçe ve Arapça `PantrixStrings`; metinlerin sırası, rakamları ve sayıların yazılışıyla `PantrixLocale`;
  `PantrixDate`, `PantrixTime`, `PantrixTimePoint` ve `PantrixClock`'un günleri ve saatleri.
- Uyarlanan pencere: genişlik ve yükseklik sınıflarıyla ve Jetpack WindowManager'ın bildirdiği katlanma çizgilerinden
  duruşuyla `PantrixTheme.window`, `BoxWithPantrixWindow`, `PantrixLayout`, bölmeler ve `Modifier.keepClearOfFolds`.
- Erişilebilirlik: Android'in 48dp dokunma hedefi, klavyenin gördüğü ve yüksek karşıtlıklı metinde kalınlaşan odak
  halkası, `PantrixModalLayer` ve kaydırılan içerikte halkaya yer (`Modifier.scrollPadding`).
- Cihazın hizmetleri: pano (`PantrixClipboard`), titreşim, sayılar için klavye, Ctrl+V ile yapıştırma
  (`Modifier.onPaste`), Ctrl ile yazılan kısayollar (`PantrixShortcut`), sistemin pencereleriyle dosya seçici ve
  kaydedici, başka bir uygulamadan bırakılan dosyalar, sistem çubuklarının ikonları ve işaretçi ikonları.
- Otomasyon etiketleri (`Modifier.pantrixTestTag`, `TestTagPolicy`), UI otomasyonuna kaynak kimliği olarak gösterilir;
  çalışan bir ekranın tanılaması (`PantrixDiagnostics`), bileşenlerin olayları (`PantrixAnalytics`) ve `PantrixIcons`.

#### Bileşenler

`com.pantrixui.android:components`

- Öğeler, her biri Pantrix UI'ın Compose Multiplatform kütüphanesinin Android'de çizdiği gibi: rolleriyle `PantrixText`,
  `PantrixAutoText`, `PantrixLink`, `PantrixIcon`, `PantrixImage`, `PantrixDivider`, `PantrixSpinner`,
  `PantrixSkeleton` ve `PantrixSkeletonText`, `PantrixSurface`, `PantrixAvatar`, `PantrixBadge` ve `PantrixBadgedBox`;
  düğmeler, `PantrixButton`, `PantrixIconButton`, `PantrixButtonGroup` ve `PantrixSegmentButton`; seçimler,
  `PantrixCheckbox`, `PantrixTriStateCheckbox`, `PantrixRadioButton`, `PantrixRadioGroup`, `PantrixSwitchButton` ve
  `PantrixChip`, denetimli ya da bir formun alanına bağlı (`rememberFormState`, `Rules`); `PantrixFileDrop` ve
  `PantrixFileItem`; ve bir sütunun ya da listenin kaydırma çubuğu (`Modifier.pantrixVerticalScroll`,
  `Modifier.pantrixScrollBar`). Bir bağlantının altı, Android'deki gibi hep çizilidir.

#### Testler

`com.pantrixui.android:testing`

- `PantrixTestTheme`, etiketle bulma (`onPantrixNode`, `hasPantrixTag`), cihazın hizmetlerinin yerine geçenler
  (`TestClipboard`, `TestFilePicker`, `TestFileSaver`, `RecordingAnalytics`, `RecordingHaptics`, `TestClock`), doğrulamalar
  (`assertNoFindings`, `assertTouchTargetOf`, `performShortcut`, `performPaste`) ve testin değiştirdiğini saat
  ilerlemeden önce kompozisyona bildiren `advanceTimeBy` ile `advanceTimeByFrame`: Robolectric bunu bildirmez.

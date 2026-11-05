# 📌 Açık Maddeler

Bu belge, geliştirme sırasında göze çarpan ama o an dokunulmayan maddeleri tutar: bir hata, bir risk, bir tutarsızlık,
yarım kalan ya da doğrulanamayan bir şey.

*   **Nasıl tutulur:** göze çarpan her madde, fark edildiği anda başlığının altına girer: nerede olduğu, ne olduğu ve
    önerilen düzeltme. Kapanan madde silinmez: işaretlenir ve ne zaman, neyle kapandığı yanına yazılır.
*   **İşaretler:** `[ ]` açık, `[x]` tamamlandı.

## 1. Yapı ve Araçlar

*   [ ] **Kotlin'in ABI denetimi AGP 9'un yerleşik Kotlin'iyle bir Android kütüphanesini görmüyor (2026-11-05).**
    *   Nerede: `build-logic/.../abi/AbiTasks.kt`.
    *   Ne: Kotlin 2.4.21'in `abiValidation()`'ı bir modülün sınıflarını Kotlin'in derlemelerinden bulur (Android için
        `release` adlı derlemeyi arar). AGP 9'un yerleşik Kotlin'i bu derlemeleri kurmaz: döküm boş kalır,
        `updateKotlinAbi` de değeri olmayan bir girdide durur. Bu yüzden `build-logic` dökümü kendisi yazar: sınıfları
        AGP'nin `release` değişkesinden alır, Kotlin'in ABI araçlarını (`org.jetbrains.kotlin:abi-tools`) ayrı bir sınıf
        yüklecisinde çalıştırır. Döküm biçimi Kotlin'in ABI denetimininkiyle, bugünkü kütüphanenin Android dökümleriyle
        aynıdır.
    *   Öneri: Kotlin her yükseltildiğinde `abiValidation()` yeniden denenir; yerleşik Kotlin'i gördüğü gün kendi görevler
        bırakılır, görev adları (`checkKotlinAbi`, `updateKotlinAbi`) aynı kaldığı için komutlar değişmez.
*   [ ] **Kapsamanın alt sınırı yok (2026-11-05).** Kover modüllerde ve kökte kurulu, ama ölçülecek kod yok: alt sınır
    (bugünkü kütüphanede %95) 12.3'te, ilk kodla birlikte kurulur. Sınırın kaç olacağı sahibinin kararı.
*   [ ] **Paket boyutu denetimi yok (2026-11-05).** Bugünkü kütüphanenin `checkBundleSize`'ının karşılığı (her modülün
    AAR'ı bir bütçeyle) 12.3'te, tartılacak ilk kodla gelir.
*   [ ] **`updateKotlinAbi`'den önce parametre sırası denetimi yok (2026-11-05).** Bugünkü kütüphane bir döküm
    güncellenmeden önce sırayla verilen çağrıları kıran bir imzayı yakalar (`checkParameterOrder`). Burada izlenen
    API'yi eşitlik denetimi tutar; yalnızca bu kütüphaneye özgü bir API için gereken bu denetim 12.3'te yazılır.

## 2. Eşitlik

*   [ ] **Ekran görüntülerinin ve token'ların karşılaştırması henüz yok (2026-11-05).** Kurgunun 6. bölümündeki iki
    karşılaştırma, bugünkü kütüphanenin Android görüntüleriyle ve tasarım sisteminin `tokens.json`'uyla, 12.3'te ilk
    token'lar ve ilk sahnelerle yazılır. Bugün yalnızca ABI karşılaştırılıyor.

## 3. Demo

*   [ ] **Demo'nun simgesi şablonunki (2026-11-05).** Bugünkü demo'nun simgesi (sitenin #2264FF üstündeki P'si) 12.6'da
    gelir.

## 4. Notlar

*   **`lifecycle`'ın lint kuralları (2026-11-05):** etkinlik ve Compose `lifecycle` 2.9.4 getiriyor; onun lint jar'ı AGP
    9.5'in lint'inde yüklenemiyor ve uyarılar hata sayıldığı için demo'nun lint'i duruyordu. Demo 2.11.0'ı açıkça
    istiyor (`gradle/libs.versions.toml`); `lifecycle`'ın kütüphaneleri kendi aralarında tek sürümde kalıyor.

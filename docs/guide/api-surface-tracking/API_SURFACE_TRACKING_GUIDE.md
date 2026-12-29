# 🔍 Genel API'yi İzleme Rehberi

Bu belge, kütüphane modüllerinin genel API'sinin nasıl izlendiğini anlatır: her modülün `api/` klasöründeki döküm, onu denetleyen ve yeniden yazan görevler, ve bir değişikliğin istenip istenmediğine nasıl karar verildiği.

## 1. Ne İzlenir

*   Her kütüphane modülünün (`ui/foundation`, `ui/components`, `ui/annotations`, `ui/testing`, `ui/material3`) genel API'si, `api/<modül>.api` dosyasında bir döküm olarak durur: her genel sınıf, fonksiyon, özellik ve imzası.
*   Döküm, modülün **release** sınıflarından Kotlin'in ABI araçlarıyla yazılır. Compose'un derleyicinin ürettiği lambda sınıfları (`ComposableSingletons`) dışarıda kalır.
*   Bir genel bildirim değişince, eklenince ya da kalkınca döküm de değişir; değişmeyen döküm, değişmeyen API demektir.

## 2. Neden Kendi Görevleri

Kotlin'in kendi ABI doğrulaması (`kotlin { abiValidation() }`) bir modülün sınıflarını Kotlin'in derlemelerinden bulur. AGP 9'un yerleşik Kotlin'i bir Android kütüphanesi için o derlemeleri yapmaz: döküm boş kalır. Kotlin 2.4.21'de görevler değeri olmayan bir girdide düşüyordu; 2.5.0'da ve 2.5.20-Beta1'de hiçbir şey söylemeden boş döküm yazıyorlar (2026-12-24'te denendi). Bu yüzden build-logic'teki görevler sınıfları AGP'nin kendisinden alır ve aynı dökümü Kotlin'in ABI araçlarıyla yazar (`build-logic/src/main/kotlin/com/pantrixui/android/plugins/abi/`).

## 3. Görevler

| Görev | Ne yapar |
| :--- | :--- |
| `dumpKotlinAbi` | Modülün release sınıflarından dökümü `build/pantrix/abi/<modül>.api`'ye yazar |
| `checkKotlinAbi` | Yazılan dökümü `api/`'deki dökümle karşılaştırır, ayrılırlarsa düşer. `check`'in parçasıdır |
| `checkParameterOrder` | Yeni dökümün eski dökümdeki her fonksiyonu hâlâ taşıdığına bakar (4. bölüm) |
| `updateKotlinAbi` | `checkParameterOrder` geçtikten sonra yeni dökümü `api/`'ye yazar |

```bash
./gradlew checkKotlinAbi
./gradlew updateKotlinAbi
```

## 4. Parametrelerin Sırası

*   Kütüphanenin kuralı: yeni bir genel parametre `tagKey`'in hemen önüne gider; anahtar almayanda sona. Böylece argümanlarını sırayla veren bir çağrı çalışmaya devam eder.
*   `checkParameterOrder`, eski dökümün her fonksiyonu için yeni dökümde onun parametreleriyle başlayan ya da onları anahtarının hemen önünde fazlasıyla alan bir fonksiyon arar. Dökümde parametre adı olmadığından, bir fonksiyonun anahtarını nerede aldığı modülün kaynaklarından okunur. `Color` ya da `Dp` gibi bir değer sınıfı alan bir kurucuyu derleyici `synthetic` yapar ve sonuna bir işaret ekler; denetim onu işareti olmadan, öteki kurucular gibi okur.
*   İstenen bir kırılma, kalkan bir parametre ya da fonksiyon gibi, `-Ppantrix.abi.acceptBreakingSignatures=true` ile kabul edilir; o zaman yalnızca listelenir.
*   **Denetimin göremediği:** dökümler ad yazmadığı için aynı tipte iki parametrenin yer değiştirmesi (`title: String, message: String` ile `message: String, title: String`) ve bir parametrenin yalnızca adının değişmesi görünmez. İkisi de kaynağı kırar: ilki sırayla, ikincisi adıyla veren çağrıyı. Bir genel fonksiyonun parametrelerini değiştiren kişi bunlara kendisi bakar.

### 1.x'te Ne Söz Verilir

1.0.0'dan sonra kaynak uyumu tutulur, derlenmiş hâlin uyumu tutulmaz ([CONTRIBUTING.md](../../../CONTRIBUTING.md#compatibility); sahibinin kararı, 2026-12-23). Dökümdeki farkları bu ayırır:

| Dökümdeki fark | 1.x'te |
| :--- | :--- |
| Yeni bir bildirim | Eklenir |
| `tagKey`'in önüne ya da sona gelen, varsayılanı olan yeni bir parametre: eski imza dökümden çıkar, yenisi girer | Eklenir; gizli bir eski aşırı yükleme yazılmaz |
| Kalkan bir bildirim, araya giren, kalkan ya da tipi değişen bir parametre | 2.0.0'ı bekler: `pantrix.abi.acceptBreakingSignatures` kullanılmaz, eski hâl `@Deprecated` ile kalır |
| Bir enum'a yeni bir değer, `sealed` bir türe yeni bir alt tür | Eklenir, ama `else`'siz bir `when`'i kırar: değişiklik günlüğü söyler |

## 5. Bir Değişiklikte

1.  Kod değişir, `./gradlew checkKotlinAbi` koşturulur.
2.  Düşerse fark okunur: istenen bir değişiklik mi, yanlışlıkla genelleşen bir bildirim mi?
3.  İstenmişse `./gradlew updateKotlinAbi`; yeni `api/<modül>.api` aynı teslime girer.
4.  İstenmemişse döküm güncellenmez: bu bir bulgudur, kod düzeltilir.

## 6. Ölçüyle Birlikte

`checkParity` aynı dökümü Compose Multiplatform kütüphanesinin aynı adlı modülünün dökümüyle karşılaştırır ([parity](../parity/PARITY_GUIDE.md) rehberi): bu yüzden bir değişiklik iki dökümü de etkiler, ve ayrılık ya karşılığına uydurulur ya da gerekçesiyle `parity/known-differences.txt`'e yazılır.

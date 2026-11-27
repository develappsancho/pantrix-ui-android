# 📊 Kover Rehberi

Bu belge, kütüphanenin test kapsamasının nasıl ölçüldüğünü, alt sınırının nasıl denetlendiğini ve demo'nun genel bakışının gösterdiği sayının nasıl yazıldığını anlatır.

## 1. Ne Ölçülür

*   Kover, Robolectric'te, JVM'de koşan testlerin çalıştırdığı satırları sayar.
*   `pantrix.codequality` her kütüphane modülüne `KoverSetupPlugin`'i uygular: modülün kendi raporu.
*   Kök proje `pantrix.coverage` ile modülleri birleştiren raporu yapar; birleştirilen modüller kökün `build.gradle.kts`'inde `kover(projects.…)` ile adlandırılır: `ui/annotations`, `ui/foundation`, `ui/components`, `ui/testing`, `ui/material3`.
*   Önizlemeler sayılmaz: `@Preview` taşıyanlar ve `…PreviewsKt` dosyaları rapordan çıkar.

## 2. Görevler

| Görev | Ne yapar |
| :--- | :--- |
| `:koverVerify` | Birleşik raporun satır kapsamasını en az yüzde 94'te tutar, altına düşerse düşer |
| `:koverXmlReport` | Birleşik raporu XML olarak yazar (`build/reports/kover/report.xml`) |
| `:updateLineCoverage` | Raporun saydığını kökteki `line-coverage.txt`'e yazar: çalıştırılan satırlar ve bütün satırlar |

```bash
./gradlew :koverVerify :updateLineCoverage
```

İkisi de `build`'in parçası değildir; kütüphane kodu değişince elle koşturulur.

## 3. `line-coverage.txt`

*   Dosyada iki sayı durur: testlerin çalıştırdığı satırlar ve bütün satırlar (örneğin `46720 47907`).
*   Demo'nun genel bakışı bu sayıyı gösterir.
*   Kütüphane kodunu değiştiren bir teslim dosyayı yeniden yazar ve aynı teslime koyar.

## 4. Kapsanmayan Satırlara Bakmak

*   Yeni dosyaların kapsanmayan satırlarına XML raporundan bakılır: `build/reports/kover/report.xml`'de bir satırın `mi` (kaçırılan komut) sayısı sıfırdan büyükse o satır çalışmamıştır.
*   Kapsanmayan bir satır ya bir testle çalıştırılır ya da gereksizse kalkar; alt sınır yalnızca bir eşiktir, hedef değil.

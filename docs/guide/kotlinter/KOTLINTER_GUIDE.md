# 🧹 Kotlinter Rehberi

Bu belge, projenin Kotlin kodunun biçiminin nasıl denetlendiğini anlatır: ktlint'i kotlinter üstünden çalıştıran görevler, kuralların nereden geldiği ve hangi kodun denetlendiği.

## 1. Görevler

| Görev | Ne yapar |
| :--- | :--- |
| `lintKotlin` | `.editorconfig`'in yasakladığını bildirir, örneğin sondaki virgülü |
| `formatKotlin` | Bildirdiğini yeniden yazar |

```bash
./gradlew lintKotlin
./gradlew formatKotlin
```

`lintKotlin` `build`'in ve `check`'in parçasıdır; detekt'le birlikte koşturulur: `./gradlew detekt lintKotlin`.

## 2. Hangi Kod Denetlenir

*   **Kütüphanenin modülleri:** `pantrix.codequality` onlara öteki denetimlerle birlikte `KotlinterSetupPlugin`'i uygular.
*   **Demo ve örnekler:** `pantrix.lint` ile, projenin hiçbir Kotlin dosyası denetimsiz kalmasın diye.
*   **build-logic:** kendi kurduğu bir eklentiyi uygulayamaz; kotlinter'ı aynı biçimde kendi derleme betiğinde kurar.
*   **Testler de** denetlenir: her modülün `src/test`'i.

## 3. Kurallar

*   Kurallar kökteki `.editorconfig`'tedir: satır 140 sütundur, sondaki virgül yasaktır, `@Composable` fonksiyonların adları PascalCase'dir.
*   Kapatılan birkaç kural (`class-signature`, `function-expression-body`, `parameter-list-wrapping`) `.editorconfig`'te gerekçesiyle durur.
*   detekt'in `MaxLineLength`'i varsayılanıyla 120 sütundur; iki araç birlikte koşunca dar olanı geçerlidir.

## 4. Bir Bulguda

1.  `./gradlew formatKotlin` biçimi kendisi düzeltir.
2.  Düzeltemediği bir bulgu elle düzeltilir.
3.  Değişen dosyalar yeniden `lintKotlin`'den geçer.

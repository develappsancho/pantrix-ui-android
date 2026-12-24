# ⚖️ Eşitlik Rehberi

Bu belge, Pantrix UI Android'in ölçüsü olan Compose Multiplatform kütüphanesiyle nasıl karşılaştırıldığını anlatır: genel API'nin, ekran görüntülerinin ve token'ların karşılaştırması, bilinen farkların nasıl yazıldığı ve karşılaştırmanın hangi commit'e karşı yapıldığı. Tasarım `docs/JETPACK_COMPOSE_LIBRARY.md`'nin 6. bölümündedir.

## 1. Ne Karşılaştırılır

| Denetim | Neyi | Neyle |
| :--- | :--- | :--- |
| `checkParity` | Modülün ABI dökümünü (`api/<modül>.api`) | Compose Multiplatform kütüphanesinin aynı adlı modülünün dökümü |
| `checkImageParity` | Modülün ekran görüntülerini (`screenshots/`) | O kütüphanenin aynı sahnenin Android görüntüleri, piksel piksel; orada olup burada olmayan bir görüntü de bulgudur |
| `DesignTokensTest` | Temelin token değerlerini | Tasarım sisteminin `tokens.json`'ı |

`check` ilk ikisini koşturur; üçüncüsü `:ui:foundation`'ın testlerindedir.

## 2. Hangi Commit'e Karşı

*   Karşılaştırma sürüm kataloğunun sabitlediği commit'e karşı yapılır: `gradle/libs.versions.toml`'daki `pantrix-cmpCommit`.
*   Öbür kütüphane, `gradle.properties`'teki `pantrix.cmp.dir`'in gösterdiği çıkışta, yalnızca `git show <commit>:<yol>` ile okunur: ne çalışma ağacı ne orada taşınan bir dal okunanı değiştirir, yalnızca yeni bir sabitleme değiştirir.
*   Orada bir git çıkışı yoksa denetimler atlanır ve derleme bunu bir kez söyler: kütüphane öbürü olmadan da derlenir ve sınanır. Karşılaştırmanın yapılması gereken bir derleme, bir sürümünki, `-Ppantrix.cmp.required=true` verir ve çıkış yoksa yapılandırılırken düşer.

## 3. API'nin Karşılaştırılması

*   Öbür kütüphanenin dökümü önce bu kütüphanenin adlarıyla yazılır (`com.pantrixui.` → `com.pantrixui.android.`).
*   Onda olup burada olmayan bir bildirim **eksiktir**: henüz yazılmamış bir parça, yapılacak iş. Denetimi yalnızca modülün tamamlandı dediği bir pakette düşürür: `parity/complete.txt`.
*   Burada olup onda olmayan bir bildirim **fazladır**: bir hata ya da bilinen bir fark.
*   Rapor `build/reports/parity/parity.txt`'tedir; eksikler iş listesi olarak orada sayılır.

## 4. Bilinen Farklar

*   `parity/known-differences.txt` bir sınıfı ya da `" :: "`'den sonra bir üyesini adlandırır, `" # "`'den sonra gerekçesini yazar; `*` herhangi bir karakter dizisinin yerini tutar.
*   En çok görülen gerekçe: **platform kavramı yoktur.** Bu yalnızca bir Android kütüphanesidir, tema Android'in alışkanlıklarını izler.
*   Artık hiçbir şeyle eşleşmeyen bir bilinen fark bayattır ve denetimi o da düşürür: liste doğru kalsın diye.

## 5. Görüntülerin Karşılaştırılması

*   Modülün kaydettiği her görüntü, öbür kütüphanenin aynı sahnesinin Android görüntüsünün yanına konur (onun `androidHostTest` görüntüleri). Farklı olan ya da öbür kütüphanede olmayan bir görüntü bir bulgudur.
*   `parity/known-image-differences.txt` bilinen farkları yazar: bir görüntünün adı (`*` ile) ve gerekçesi. Örneğin bir kısayolu Android `Ctrl`, `Alt` ve `Shift` ile yazar; öbür kütüphanenin sahnesi Apple'ın işaretlerini de gösterir.
*   Rapor `build/reports/parity/images.txt`'tedir.

## 6. Bir Değişiklikte

```bash
./gradlew checkParity checkImageParity
```

1.  Bir ayrılık bulunursa önce karşılığına uydurulur: ölçü öbür kütüphanedir.
2.  Ayrılık istenmişse, gerekçesiyle `known-differences.txt`'e ya da `known-image-differences.txt`'e bir satır girer.
3.  Bir paket bütünüyle yazılınca `complete.txt`'e girer; o andan sonra orada eksik kalan her şey denetimi düşürür.
4.  Sabitlenen commit değişince (`pantrix-cmpCommit`) denetimler yeniden koşturulur ve yeni farklar aynı yolla ele alınır.

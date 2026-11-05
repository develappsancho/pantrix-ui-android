# Güvenlik Politikası

English: [SECURITY.md](./SECURITY.md)

## Desteklenen sürümler

Pantrix UI Android'in henüz bir sürümü yok. 1.0.0'a kadar güvenlik düzeltmelerini yalnızca son sürüm alır. İlk sürümden
önce ana dal alır.

## Bir açığı bildirmek

Bir açığı bir issue'da, bir pull request'te ya da bir tartışmada bildirmeyin: depoyu okuyabilen herkes onları da okur.

- **Şimdi:** depo özelken doğrudan proje sahibine, [@developersancho](https://github.com/developersancho)'ya bildirin.
- **Depo açılınca:** kanal GitHub'ın özel açık bildirimi olacak (**Security** sekmesi, sonra **Report a
  vulnerability**); bu dosya da bunu söyleyecek.

Bir bildirim şunları söyler:

- sürümü ya da commit'i, görüldüğü Android sürümlerini ve cihazları;
- bir saldırganın ne yapabildiğini ve bunun neye bağlı olduğunu;
- açığı gösteren adımları, varsa bir kavram kanıtıyla.

## Sonrasında

- **5 iş günü içinde:** bildirimin ulaştığına dair bir cevap.
- **30 gün içinde:** bir değerlendirme ve bir plan: bir açık olup olmadığı, ne kadar ciddi olduğu, düzeltmenin ne zaman
  gelebileceği.
- **Düzeltme:** bir sürümle gelir. Açık o zaman değişiklik günlüğünün `Security` bölümünde ve, depo açıldıysa, bir
  GitHub güvenlik bildiriminde anlatılır.
- **Teşekkür:** bildiren, isterse, bulduğu şeyle anılır.

Lütfen düzeltme çıkana kadar açığı kendinize saklayın.

## Kapsamdakiler

Kütüphanenin kendi kodu, en çok da söz verdikleri:

- **Analitik olaylar metin taşımaz.** Bir etkileşim içeriğiyle değil kimliğiyle anlatılır: bir kişinin yazdığı ya da
  okuduğu metin hiçbir olaya girmez. Onu oraya koyan bir bileşen bir hata değil, bir açıktır.
- **Dosyalar.** Dosya API'sinin Android'in seçicilerinden ve bırakılanlardan okudukları.
- **Pano.** Pano API'sinin neyi, ne zaman kopyaladığı; Android'in hassas diye işaretlediği metin öyle kalır.
- **Uygulamanın denetlemediği girdi.** Böyle bir girdiyi okuyan bir bileşen onunla çökmemeli, takılmamalıdır.
- **Yayımlananlar.** `com.pantrixui.android` altındaki yayınlar.

## Kapsam dışındakiler

- **Demo,** gösterdiği kütüphaneden gelmiyorsa.
- **Bir bağımlılıktaki açık.** O projeye bildirin. Pantrix UI Android onu açığa çıkarıyorsa burada kapsamdadır.

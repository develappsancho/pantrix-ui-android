# samples/DiagnosticsSamples.kt

> Okunmayan renkler
Colours that do not read

> Bir markanın soluk rengi, üstüne beyaz yazılmış: düğmenin sözleri zor okunur. Örneğin kendi teması bulduğunu kendi alıcısında toplar ve altında yazar: oranı, gereken oran ve iki renk.
A brand's pale colour with white written on it: the button's words are hard to read. The example's own theme keeps what it finds in a sink of its own and writes it underneath: the ratio, the ratio needed and the two colours.

> "Gönder"
"Send"

> "Koşulları okudum"
"I have read the terms"

> "Kaydet"
"Save"

> "Kaydet ve kapat"
"Save and close"

> "de"
"de"

> "Bir Almanca ekran"
"A German screen"

> "SearchBox"
"SearchBox"

> "İçteki alan da aynı kısayolu dinliyor"
"The inner field listens for the same shortcut too"

> "StepRow"
"StepRow"

> "publish → draft"
"publish → draft"

> "draft"
"draft"

> "Taslak"
"Draft"

> "review"
"review"

> "İnceleme"
"Review"

> "publish"
"publish"

> "Yayın"
"Publish"

> "Kum"
"Sand"

> "Bu noktadaki alıcı toplayan alıcı mı: ${here === findings}"
"Is the sink here the one that keeps the findings: ${here === findings}"

> "${finding.check.name} · ${finding.component} · ${finding.testTag} · boş ad: $missing"
"${finding.check.name} · ${finding.component} · ${finding.testTag} · blank name: $missing"

> "label on fill"
"label on fill"

> "Oran: ${(contrastRatio(label, fill) * 100).toInt() / 100f}"
"Ratio: ${(contrastRatio(label, fill) * 100).toInt() / 100f}"

> "Henüz bir bulgu yok."
"No findings yet."

> Boş bir ad
A blank name

> Bir kaynaktan boş gelen bir ad: ikon düğmesinin ekran okuyucuya söyleyecek bir şeyi yok. Pantrix'in adı alan her bileşeni, adı boşsa bunu söyler.
A name that came blank from a source: the icon button has nothing to tell a screen reader. Every component of Pantrix that takes a name says so when its name is blank.

> Sıkışan dokunma hedefi
A squeezed touch target

> Onay kutusunun satırı 24 dp'lik bir kutuya sıkıştırılmış: dokunma hedefinden (48dp) alçak. Yerleşimin bulduğu, yarım saniye sürünce bildirilir: açılan bir satır içindekini bir an sıkıştırır.
The checkbox's row, squeezed into a box 24 dp high: lower than the touch target (48dp). What the layout finds is reported once it has lasted half a second: a row that opens squeezes what it holds for a moment.

> Aynı etiket iki düğümde
One tag on two nodes

> Aynı anahtarla iki düğme: ikisinin etiketi de `Button_save`, bir test hangisini bulduğunu bilemez. Her birine kendi anahtarı ya da kendi bölümü (`TestScope`) verilir.
Two buttons with the same key: both are tagged `Button_save`, and a test cannot tell which one it found. Each is given a key of its own, or a section of its own (`TestScope`).

> Dili için sözleri olmayan tema
A theme with no strings for its language

> Almanca bir tema: Pantrix'in Almanca sözleri yok, bileşenler İngilizce konuşur. Uygulama o dilin sözlerini `PantrixTheme(strings = …)` ile verince bulgu kalkar.
A German theme: Pantrix has no German strings, and the components speak English. Once the app gives that language's strings with `PantrixTheme(strings = …)`, the finding goes away.

> Gölgede kalan kısayol
A shadowed shortcut

> Bir ekranın kökü ve içindeki bir alan aynı kısayolu dinliyor: tuşa basılınca dıştaki çalışır, içteki hiç çalışmaz.
A screen's root and a field inside it listen for the same shortcut: when the key is pressed the outer one runs, and the inner one never does.

> Döngüye giren bağlar
Links that run in a circle

> Bir işin adımları; sonuncusundan ilkine dönen bağ bir döngüyü kapatır. Grafik o bağı geriye çizer ve onu bir bulgu olarak bildirir: grafiğin döngüsüz olması amaçlanmış olabilir. Altındaki satır, aynı adımların uygulamanın kendi çizimidir: döngüsünü `checkGraphCycles` ile kendisi söyler.
The steps of a job; the link from the last back to the first closes a circle. The graph draws that link backwards and reports it as a finding: the graph may have been meant to have no circle. The row under it is the app's own drawing of the same steps: it tells of its circle itself, with `checkGraphCycles`.

> Çizdiğinin dışından basılan
Pressed past what it draws

> Uygulamanın kendi sık satırı: renk örnekleri 24dp, çizdiklerinin dışından da basılır, ama aralarında yalnızca 4dp var. Her biri basıldığı alanı `checkTouchTarget` ile söyler: yanlara en çok 2dp taşar, bu yüzden dokunma hedefinden dardır ve bir bulgu olur.
The app's own dense row: swatches of 24dp, pressed past what they draw too, but with only 4dp between them. Each tells the room it is pressed in with `checkTouchTarget`: it reaches at most 2dp to either side, so it is narrower than the touch target and a finding.

> Kendi bileşeninin denetimi
Checking a component of your own

> Uygulamanın kendi bileşeni de denetimlere katılır: `Swatch` adını `checkName` ile, yazısıyla zemininin çiftini `checkContrast` ile söyler. Altındaki satır iki rengin oranını `contrastRatio` ile yazar.
A component of the app's own takes part in the checks too: `Swatch` tells its name with `checkName`, and the pair of its text and its ground with `checkContrast`. The line under it writes the ratio of the two colours with `contrastRatio`.

> Günlüğe ve bir teste
To the log and to a test

> Bir test ya da günlük için: `PantrixFindings(then = PantrixDiagnostics.Log)` bulguları hem toplar hem Logcat'e yazar. `LocalPantrixDiagnostics` temanın o noktadaki alıcısıdır; bir bulgunun alanları tek tek okunur.
For a test or a log: `PantrixFindings(then = PantrixDiagnostics.Log)` both keeps the findings and writes them to Logcat. `LocalPantrixDiagnostics` is the theme's sink at that point; a finding's fields are read one by one.

> Yalnızca çalışan bir ekranın gösterebildiği kusurlar: tanılaması açık bir tema onları arar ve bulduğunu bir alıcıya verir. Pantrix derlemenin türünü bilmez; uygulama tanılamayı kendi debug derlemesinde açar. Bu uygulamada tanılama açıktır, "Ayarlar"dan kapatılır.
Defects only a running screen can show: a theme whose diagnostics are on looks for them and hands what it finds to a sink. Pantrix does not know what kind of build it runs in; the app turns the diagnostics on in its own debug build. In this app the diagnostics are on, and they are turned off in "Settings".

> **Alıcı.** `PantrixTheme(diagnostics = …)`: `PantrixDiagnostics.Off`, varsayılan, hiçbir şey aramaz; `PantrixDiagnostics.Log` Logcat'e yazar; `PantrixFindings` testler ve inspector için toplar. İçteki bir tema kendi alıcısını alabilir; `LocalPantrixDiagnostics` o noktadaki alıcıdır.
**Sink.** `PantrixTheme(diagnostics = …)`: `PantrixDiagnostics.Off`, the default, looks for nothing; `PantrixDiagnostics.Log` writes to Logcat; `PantrixFindings` keeps the findings for tests and for the inspector. A theme inside can take a sink of its own; `LocalPantrixDiagnostics` is the sink at that point.

> **Yedi denetim.** `PantrixCheck`: iki düğümde aynı etiket, okunmayan renkler, sıkışan dokunma hedefi, boş bir ad, dili için sözleri olmayan bir tema, gölgede kalan bir kısayol ve bağları döngüye giren bir grafik.
**Seven checks.** `PantrixCheck`: one tag on two nodes, colours that do not read, a squeezed touch target, a blank name, a theme with no words for its language, a shortcut in the shadow of another, and a graph whose links run in a circle.

> **Bulgu.** `PantrixFinding`: denetimi, bileşeni, etiketi, bölümü, İngilizce iletisi ve ölçtüğü değerler.
**Finding.** `PantrixFinding`: its check, component, tag, section, English message and the values it measured.

> **Ne zaman.** Bir bulgu sürdüğü sürece bir kez bildirilir; yerleşimin bulduğu yarım saniye, yinelenen bir etiket bir buçuk saniye sürerse: bir sayfa geçişi iki sayfayı aynı etiketlerle birlikte gösterir.
**When.** A finding is reported once while it lasts; one the layout finds once it has lasted half a second, a repeated tag once it has lasted a second and a half: a page transition shows two pages with the same tags together.

> **Kendi bileşenin.** `Modifier.checkName`, `Modifier.checkContrast` (`ContrastPair`, `ContrastNeed`), `Modifier.checkGraphCycles` ve çizdiğinin dışından basılan bir denetim için `Modifier.checkTouchTarget` bir bileşeni denetimlere katar; `contrastRatio` iki rengin WCAG oranıdır.
**Your own component.** `Modifier.checkName`, `Modifier.checkContrast` (`ContrastPair`, `ContrastNeed`), `Modifier.checkGraphCycles`, and `Modifier.checkTouchTarget` for a control pressed past what it draws, bring a component into the checks; `contrastRatio` is two colours' WCAG ratio.

package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.data.codeblock.CodeBlockColors
import com.pantrixui.android.components.data.codeblock.CodeBlockStyle
import com.pantrixui.android.components.data.codeblock.CodeLine
import com.pantrixui.android.components.data.codeblock.CodeMark
import com.pantrixui.android.components.data.codeblock.CodeToken
import com.pantrixui.android.components.data.codeblock.CodeTokenKind
import com.pantrixui.android.components.data.codeblock.CodeTone
import com.pantrixui.android.components.data.codeblock.PantrixCodeBlock
import com.pantrixui.android.components.data.codeblock.codeLines
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.demo.page.kotlinTokens
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Okunmak için dizilmiş kod: temanın kod yazısıyla, her satır kendi satırında, her parçası ne olduğunun renginde ve
 * kopyalanmaya hazır. Bir belgedeki kullanım örneği, incelenen bir dosya, bir komut, iki sürümün farkı böyle
 * gösterilir.
 *
 * Blok gösterdiği dili bilmez. Kodu renklendiren, çağıranın verdiği parçalardır (`tokens`): metnin hangi harflerinin
 * anahtar sözcük, hangilerinin metin, hangilerinin yorum olduğu. Bu sayfada onları uygulamanın kendi Kotlin okuyucusu
 * verir; parça verilmeyen kod tek renkle yazılır.
 *
 * - **İki biçim.** `code` alan biçim bir metni gösterir. `lines` alan biçim satırları tek tek alır: her satır kendi
 *   parçalarını ve kendisi hakkında söyleneni taşır. Bir metnin satırlarını `codeLines` verir; ekran oradan başlar ve
 *   istediği satırı işaretler.
 * - **Parçalar.** On tür parça vardır: düz yazı, yorum, anahtar sözcük, tür, metin, sayı, noktalama, bir şeyin başına
 *   yazılan adlar (`@Composable`), bir üyenin ya da bir ayarın adı ve bir işaretleme dilinin öğesi (`div`). Renkleri
 *   temanın rollerinden gelir; yorum ayrıca eğik yazılır. İki parça aynı harflerin üstündeyse sonra verilen boyar.
 * - **Başlık.** Kodun üstünde, söyleyecek bir şey oldukça bir başlık durur: `title`, çoğu zaman bir dosyanın adı;
 *   `language`, dilin adı; `icon`; ekranın `leading` ile başına, `trailing` ile sonuna koyduğu şey. Kopyalama düğmesi
 *   başlığın sonundadır; söyleyecek başka bir şey yoksa başlık da yoktur ve düğme kodun üstünde, kendi şeridinde
 *   durur.
 * - **Kopyalama ve seçme.** Düğme kodun tamamını kopyalar, ekranda hangi parçası görünüyor olursa olsun.
 *   Kopyalayınca iki saniye bir onay işareti gösterir ve bunu ekran okuyucuya da söyler; `onCopy` kodun panoya ulaşıp
 *   ulaşmadığını bildirir. Ekrandaki satırlar da seçilir, uzun basarak ya da fareyle sürükleyerek. `copyable = false`
 *   düğmeyi kaldırır, `selectable = false` seçmeyi kapatır.
 * - **Satır numaraları.** `lineNumbers` her satırın başına numarasını yazar; `firstLineNumber` ilk satırın numarasını
 *   verir: bir dosyadan alınmış bir parça, orada başladığı yerden başlar. Numaralar seçilmez ve ekran okuyucuya
 *   okunmaz.
 * - **Yana kayma.** Bloğa sığmayan satır bölünmez: kod yana kayar, satır numaraları yerinde durur. Girintisi kaybolan
 *   bir kod satırı okunmaz.
 * - **Bölünen satırlar.** `softWrap` ile uzun satır kendi altında sürer: sütunlardan çok sözcüklerin önemli olduğu dar
 *   bir ekran için.
 * - **Yükseklik.** Yükseklik verilen blokta kod o yüksekliğin içinde, yerinde duran başlığın altında kayar ve yalnızca
 *   ekrandaki satırlar kurulur. Yükseklik verilmeyen blok, kayan bir sayfada, 300 satırı geçmiyorsa satırları kadar
 *   yüksektir; daha uzun kodda pencereden yüksek olmaz ve onun içinde kayar.
 * - **Kaydırma çubukları.** Kaydığı yerde bloğun kendi çubuğu vardır: yan kenarında, yana kayan kodda alt kenarında
 *   da. Parmağın altında yalnızca kod kayarken görünür; bir fare bağlıyken kayacak bir şey oldukça durur ve fareyle
 *   sürüklenir.
 * - **Klavye.** Bir klavyeyle, kayacak bir şey varken satırlar Tab için bir duraktır. Odak oradayken ok tuşları bir
 *   satır ve, yana, bir adım kaydırır; Page Up ve Page Down bir ekran; Home ve End ilk ve son satıra gider.
 * - **Satır işaretleri.** Bir satırın işareti (`CodeMark`) satırın arkasına tonunun rolünün yumuşak dolgusunu, sol
 *   kenarına rolün renginde bir çubuk çizer; `message` verilirse mesaj satırın altında durur. Altı ton vardır:
 *   `Primary`, `Info`, `Success`, `Warning`, `Danger` ve `Neutral`. İşaretli satırın tamamı, temanın o dolguyla
 *   eşlediği tek renkle yazılır.
 * - **Kodun yazısı.** `textStyle` kodu temanın `code`'undan başka bir stille yazar: bir telefonun sayfasında daha
 *   küçük.
 * - **Yazı yönü.** Kod her dilde soldan sağa yazılır; başlık ve bir işaretin mesajı uygulamanın yönündedir.
 * - **Renk.** Temanın kendi zeminlerinde her tür parçanın kendi rengi vardır. Temanın bir rol renginin üstünde kodun
 *   tamamı orada okunan tek renkle yazılır. `CodeBlockColors` ile verilen renk kullanılır, verilmeyen temanınki
 *   kalır.
 * - **Satırlar.** Kod satırları sık durur: içlerinde basılan bir şey yoktur. Temanın kod yazısıyla bir satır 20dp'dir
 *   ve yazının üstünde ve altında 2dp bırakır. Köşeler kartınkilerdir.
 * - **Ekran okuyucu.** Kod satır satır okunur; satır numaraları geçilir. Bir işaretin mesajı satırından sonra, tek bir
 *   şey olarak okunur.
 * - **Otomasyon.** `tagKey` ile blok `CodeBlock_<tagKey>`, bir satırı `CodeBlock_<tagKey>.Line_<number>`, bir satırın
 *   altındaki mesaj `CodeBlock_<tagKey>.Note_<number>`, klavyenin kaydırdığı pencere `CodeBlock_<tagKey>.Lines_window`,
 *   kopyalama düğmesi `CodeBlock_<tagKey>.Button_copy` olur. Bir kopyalama, panoya ulaşıp ulaşmadığıyla, `copy`
 *   olarak bildirilir. Koddan hiçbir şey bildirilmez.
 */
@DemoPage(
    DemoComponent.CodeBlock,
    api = [
        "PantrixCodeBlock",
        "codeLines",
        "CodeLine",
        "CodeToken",
        "CodeTokenKind",
        "CodeMark",
        "CodeTone",
        "CodeBlockStyle",
        "CodeBlockColors"
    ]
)
internal object CodeBlockDemo

/**
 * En yalın hâli: bir kod metni, onu renklendiren parçalar ve dilin adı. Blok dili bilmez; neyin anahtar sözcük, neyin
 * metin, neyin yorum olduğunu `tokens` söyler. Burada onları uygulamanın kendi Kotlin okuyucusu verir.
 *
 * Anahtar sözcükler temanın `primary`, türler `info`, metinler `success`, sayılar `warning`, `@` ile başlayan adlar
 * `danger` rolünün rengindedir; yorum `textSecondary` ile ve eğik yazılır. Başlıktaki düğme kodun tamamını kopyalar
 * ve iki saniye bir onay işareti gösterir.
 */
@DemoExample(DemoComponent.CodeBlock, "Bir kod parçası")
@Composable
internal fun CodeBlockSnippet() {
    PantrixCodeBlock(
        code = GREETING,
        tokens = remember { kotlinTokens(GREETING) },
        language = "Kotlin",
        tagKey = "snippet"
    )
}

/**
 * Bir dosya: `title` adını, `icon` başındaki ikonu, `lineNumbers` satır numaralarını verir. Bloğa bir yükseklik
 * verildi: kod onun içinde, yerinde duran başlığın altında kayar ve yalnızca ekrandaki satırlar kurulur.
 *
 * Sığmayan satır bölünmez. Kodu yana kaydır: satır numaraları yerinde durur, satırlar onların altından geçer. Bir fare
 * bağlıyken bloğun iki kaydırma çubuğu da görünür ve sürüklenir; bir klavyeyle Tab ile satırlara gelince ok tuşları
 * kodu kaydırır.
 */
@DemoExample(DemoComponent.CodeBlock, "Bir dosya, kendi yüksekliğinde")
@Composable
internal fun CodeBlockFile() {
    PantrixCodeBlock(
        code = REPOSITORY,
        modifier = Modifier.height(220.dp),
        tokens = remember { kotlinTokens(REPOSITORY) },
        title = "OrderRepository.kt",
        language = "Kotlin",
        icon = PantrixIcons.Folder,
        lineNumbers = true,
        tagKey = "file"
    )
}

/**
 * Bir inceleme: bulgu, hakkında olduğu satırın altında durur. `lines` alan biçimde her satır kendi işaretini taşır;
 * `codeLines` metnin satırlarını verir, ekran istediğini işaretler. Bir işaret satırın arkasına tonunun rolünün
 * yumuşak dolgusunu, sol kenarına rolün renginde bir çubuk çizer; `message` satırın altında, tonun ikonundan sonra
 * yazılır ve `source` sonunda durur.
 *
 * İşaretli satır, temanın o dolguyla eşlediği tek renkle yazılır. `firstLineNumber` parçanın dosyada başladığı yeri
 * verir: bulgunun satırı dosyadaki numarasını taşır.
 */
@DemoExample(DemoComponent.CodeBlock, "Bir bulgu, ilgili satırın altında")
@Composable
internal fun CodeBlockFinding() {
    val lines = remember {
        codeLines(REVIEWED, kotlinTokens(REVIEWED)).mapIndexed { index, line ->
            when (index) {
                1 -> {
                    line.copy(
                        mark = CodeMark(
                            tone = CodeTone.Danger,
                            message = "Jeton burada boş olabilir; `!!` uygulamayı çökertir.",
                            source = "kotlin:S2259"
                        )
                    )
                }

                4 -> {
                    line.copy(mark = CodeMark(CodeTone.Warning, message = "Süre sabiti bir ada alınmalı."))
                }

                else -> {
                    line
                }
            }
        }
    }
    PantrixCodeBlock(
        lines = lines,
        title = "AuthRepository.kt",
        lineNumbers = true,
        firstLineNumber = 41,
        tagKey = "finding"
    )
}

/**
 * Mesajı olmayan bir işaret yalnızca bir banttır: iki sürümün farkında eklenen satırlar `Success`, çıkarılanlar
 * `Danger` tonunda. Bandın ne demek olduğunu burada satırın başındaki `+` ve `-` de söyler: bir renk, onu göremeyene
 * bir şey söylemez. Ekran okuyucuya satırla birlikte `description` söylenir: "Eklendi", "Çıkarıldı"; ekranda yazmaz.
 */
@DemoExample(DemoComponent.CodeBlock, "Eklenen ve çıkarılan satırlar")
@Composable
internal fun CodeBlockChanges() {
    val lines = remember {
        codeLines(CHANGES, kotlinTokens(CHANGES)).map { line ->
            when {
                line.text.startsWith("+") -> line.copy(mark = CodeMark(CodeTone.Success, description = "Eklendi"))
                line.text.startsWith("-") -> line.copy(mark = CodeMark(CodeTone.Danger, description = "Çıkarıldı"))
                else -> line
            }
        }
    }
    PantrixCodeBlock(lines = lines, title = "Greeting.kt", tagKey = "changes")
}

/**
 * İşaretler ekranın verisidir: bir kılavuzun hangi adımında olunduğu değişince başka satırlar öne çıkar. Burada her
 * adım kendi satırlarını `Primary` tonuyla işaretler; adımı değiştir, bant öteki satırlara geçer.
 */
@DemoExample(DemoComponent.CodeBlock, "Bir kılavuzun adımları")
@Composable
internal fun CodeBlockSteps() {
    var step by remember { mutableIntStateOf(0) }
    val lines = remember(step) {
        codeLines(GREETING, kotlinTokens(GREETING)).mapIndexed { index, line ->
            if (index in STEP_LINES[step]) line.copy(mark = CodeMark(CodeTone.Primary)) else line
        }
    }
    PantrixSegmentButton(
        options = STEPS,
        selected = step,
        onSelect = { step = it },
        fullWidth = false,
        tagKey = "step"
    )
    PantrixCodeBlock(lines = lines, lineNumbers = true, copyable = false, tagKey = "steps")
}

/**
 * Uzun bir komut. `softWrap` ile satır bloğa sığmadığı yerde kendi altında sürer ve blok yana kaymaz; kapalıyken
 * komut tek satırdır ve kod yana kayar. Anahtarı çevir, ikisini karşılaştır.
 *
 * Bölünen bir satır girintisini kaybeder: `softWrap` bir komut ya da bir günlük satırı için iyidir, girintisi anlam
 * taşıyan kod için değil.
 */
@DemoExample(DemoComponent.CodeBlock, "Bölünen satırlar")
@Composable
internal fun CodeBlockWrapped() {
    var wraps by remember { mutableStateOf(true) }
    PantrixSwitchButton(
        checked = wraps,
        onCheckedChange = { wraps = it },
        label = "Uzun satır kendi altında sürsün",
        tagKey = "code_wraps"
    )
    PantrixCodeBlock(code = COMMAND, softWrap = wraps, language = "Shell", tagKey = "command")
}

/**
 * `onCopy` düğmeye basıldıktan sonra, kodun panoya ulaşıp ulaşmadığıyla çağrılır: bunu kendi yoluyla söyleyen ekran
 * burayı dinler. `trailing` başlığın sonuna, kopyalama düğmesinden önce ekranın kendi şeyini koyar: burada satır
 * sayısı.
 *
 * İkinci blokta `copyable` ve `selectable` kapalı, başlıkta duracak başka bir şey de yok: başlığı yoktur ve kod
 * seçilmez.
 */
@DemoExample(DemoComponent.CodeBlock, "Kopyalama ve başlığın sonu")
@Composable
internal fun CodeBlockCopy() {
    val report = LocalExampleEvents.current
    PantrixCodeBlock(
        code = DEPENDENCIES,
        title = "build.gradle.kts",
        onCopy = { copied -> report(if (copied) "Kod panoya kopyalandı" else "Kod panoya kopyalanamadı") },
        trailing = { PantrixText(text = "4 satır", style = PantrixTheme.typography.caption) },
        tagKey = "copied"
    )
    PantrixCodeBlock(code = DEPENDENCIES, selectable = false, copyable = false, tagKey = "plain")
}

/**
 * `leading` başlığın başına, ikondan ve başlıktan önce ekranın kendi şeyini koyar: burada aynı satırın iki biçimi
 * arasında seçen iki sekme, bir belgelemenin kurulum adımındaki gibi. Başlığın yazı renginde yazılırlar.
 *
 * `textStyle` kodu temanın `code`'undan başka bir stille yazar: burada `caption` boyunda, kodun ailesiyle, dar bir sütun
 * için. `style`'ın `headerLineWidth`'i başlığın altındaki çizginin kalınlığıdır; `headerHorizontalPadding`
 * başlıktakileri kenara satırlardan daha yakın durdurur.
 */
@DemoExample(DemoComponent.CodeBlock, "Başlıkta sekmeler", uses = ["FORMS"])
@Composable
internal fun CodeBlockTabs() {
    var form by remember { mutableIntStateOf(0) }
    val code = FORMS[form].second
    val type = PantrixTheme.typography
    PantrixCodeBlock(
        code = code,
        tokens = remember(code) { kotlinTokens(code) },
        style = CodeBlockStyle(headerLineWidth = 2.dp, headerHorizontalPadding = PantrixTheme.spacing.xs),
        leading = {
            FORMS.forEachIndexed { index, (name, _) ->
                PantrixButton(
                    text = name,
                    onClick = { form = index },
                    variant = if (index == form) ButtonVariant.Soft else ButtonVariant.Text,
                    size = ButtonSize.Small,
                    tagKey = "form_$index"
                )
            }
        },
        textStyle = type.caption.copy(fontFamily = type.code.fontFamily),
        tagKey = "tabs"
    )
}

/**
 * Bloğun kendi dolgusu ve kenarı vardır: dolgu temanın `surface`'ı, kenar temanın `divider`'ıdır. İkisi de olan bir
 * kartın içinde `colors` ikisini de saydam verir. Verilen renk kullanılır, verilmeyen temanınki kalır.
 *
 * `style` bloğun geometrisini değiştirir; yalnızca verilen alanlar değişir. Burada satırlar kartın iç boşluğunun
 * bittiği yerden başlasın diye `horizontalPadding` sıfır verildi.
 */
@DemoExample(DemoComponent.CodeBlock, "Bir kartın içinde, kendi renkleriyle")
@Composable
internal fun CodeBlockInACard() {
    PantrixCard(modifier = Modifier.fillMaxWidth(), variant = CardVariant.Outlined) {
        PantrixText(text = "Kurulum", style = PantrixTheme.typography.title)
        PantrixCodeBlock(
            code = DEPENDENCIES,
            tokens = remember { kotlinTokens(DEPENDENCIES) },
            style = CodeBlockStyle(horizontalPadding = 0.dp),
            colors = CodeBlockColors(container = Color.Transparent, border = Color.Transparent),
            tagKey = "in_a_card"
        )
    }
}

/**
 * Blok bir dil okuyucusu taşımaz; parçaları uygulama verir. Okuyucusu olmayan kısa bir metnin parçaları elle de
 * yazılır: her `CodeToken` satırdaki bir aralığın (`start`'tan `end`'e) ne olduğudur (`CodeTokenKind`). Burada bir
 * kabuk komutunun satırları doğrudan `CodeLine` olarak kuruldu: yorum `Comment`, komut `Keyword`, görev
 * `StringLiteral`, seçenek `Type`.
 */
@DemoExample(DemoComponent.CodeBlock, "Elle yazılan parçalar", uses = ["SHELL_LINES"])
@Composable
internal fun CodeBlockHandTokens() {
    PantrixCodeBlock(lines = SHELL_LINES, language = "Shell", tagKey = "hand_tokens")
}

private val STEPS = listOf(
    SegmentOption(value = 0, label = "1. İmza", tagKey = "signature"),
    SegmentOption(value = 1, label = "2. Durum", tagKey = "state"),
    SegmentOption(value = 2, label = "3. Çizim", tagKey = "drawing")
)

/** Her adımın öne çıkardığı satırlar, sıfırdan sayılarak. */
private val STEP_LINES = listOf(0..1, 3..3, 4..4)

private val GREETING =
    """
    @Composable
    fun Greeting(name: String) {
        // The greeting a new account is met with.
        val unread = 3
        PantrixText(text = "Hello, " + name + ": " + unread + " new messages")
    }
    """.trimIndent()

private val REPOSITORY =
    """
    package com.example.orders

    import kotlinx.coroutines.flow.Flow
    import kotlinx.coroutines.flow.map

    /** Reads the orders of an account, newest first. */
    class OrderRepository(private val api: OrderApi, private val cache: OrderCache, private val clock: Clock) {
        fun orders(account: String): Flow<List<Order>> = cache.observe(account).map { it.sortedBy(Order::placedAt) }

        suspend fun refresh(account: String) {
            val fresh = api.orders(account, since = cache.newest(account))
            cache.put(account, fresh, at = clock.now())
        }

        suspend fun cancel(order: Order): Boolean {
            if (order.shipped) return false
            api.cancel(order.id)
            cache.remove(order.id)
            return true
        }
    }
    """.trimIndent()

private val REVIEWED =
    """
    suspend fun token(): String {
        val cached = cache.token!!
        if (cached.isFresh()) return cached.value
        val fresh = api.refresh(cached.refreshToken)
        cache.keep(fresh, seconds = 3600)
        return fresh.value
    }
    """.trimIndent()

private val CHANGES =
    """
      @Composable
      fun Greeting(name: String) {
    -     PantrixText(text = "Hello")
    +     PantrixText(text = "Hello, " + name)
    +     PantrixDivider()
      }
    """.trimIndent()

private val COMMAND =
    "./gradlew :ui:components:testDebugUnitTest --tests 'com.pantrixui.android.components.CodeBlockTest' " +
        "--offline --console=plain"

private val DEPENDENCIES =
    """
    dependencies {
        implementation("com.pantrixui.android:foundation:1.0.0")
        implementation("com.pantrixui.android:components:1.0.0")
    }
    """.trimIndent()

/** "Başlıkta sekmeler" örneğinin aynı satırı, iki derleme dilinde: sekmenin adı ve satır. */
private val FORMS = listOf(
    "Kotlin" to """implementation("com.pantrixui.android:components:1.0.0")""",
    "Groovy" to """implementation 'com.pantrixui.android:components:1.0.0'"""
)

/** Bir kabuk oturumu, satırları ve parçaları elle: bir yorum, sonra komut, görevi ve seçeneği. */
private val SHELL_LINES = listOf(
    CodeLine(text = "# Demoyu cihaza kur", tokens = listOf(CodeToken(0, 19, CodeTokenKind.Comment))),
    CodeLine(
        text = "./gradlew :app:installDebug --offline",
        tokens = listOf(
            CodeToken(0, 9, CodeTokenKind.Keyword),
            CodeToken(10, 27, CodeTokenKind.StringLiteral),
            CodeToken(28, 37, CodeTokenKind.Type)
        )
    )
)

package com.pantrixui.android.demo.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.graph.GraphLink
import com.pantrixui.android.components.data.graph.GraphNode
import com.pantrixui.android.components.data.graph.PantrixGraph
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.a11y.checkTouchTarget
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.LocalPantrixDiagnostics
import com.pantrixui.android.foundation.diagnostics.PantrixCheck
import com.pantrixui.android.foundation.diagnostics.PantrixDiagnostics
import com.pantrixui.android.foundation.diagnostics.PantrixFindings
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.diagnostics.checkGraphCycles
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.keyboard.PantrixShortcut
import com.pantrixui.android.foundation.keyboard.onShortcut
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.contrastRatio

/**
 * Yalnızca çalışan bir ekranın gösterebildiği kusurlar: tanılaması açık bir tema onları arar ve bulduğunu bir alıcıya
 * verir. Pantrix derlemenin türünü bilmez; uygulama tanılamayı kendi debug derlemesinde açar. Bu uygulamada tanılama
 * açıktır, "Ayarlar"dan kapatılır.
 *
 * - **Alıcı.** `PantrixTheme(diagnostics = …)`: `PantrixDiagnostics.Off`, varsayılan, hiçbir şey aramaz;
 *   `PantrixDiagnostics.Log` Logcat'e yazar; `PantrixFindings` testler ve inspector için toplar. İçteki bir tema kendi
 *   alıcısını alabilir; `LocalPantrixDiagnostics` o noktadaki alıcıdır.
 * - **Yedi denetim.** `PantrixCheck`: iki düğümde aynı etiket, okunmayan renkler, sıkışan dokunma hedefi, boş bir ad,
 *   dili için sözleri olmayan bir tema, gölgede kalan bir kısayol ve bağları döngüye giren bir grafik.
 * - **Bulgu.** `PantrixFinding`: denetimi, bileşeni, etiketi, bölümü, İngilizce iletisi ve ölçtüğü değerler.
 * - **Ne zaman.** Bir bulgu sürdüğü sürece bir kez bildirilir; yerleşimin bulduğu yarım saniye, yinelenen bir etiket
 *   bir buçuk saniye sürerse: bir sayfa geçişi iki sayfayı aynı etiketlerle birlikte gösterir.
 * - **Kendi bileşenin.** `Modifier.checkName`, `Modifier.checkContrast` (`ContrastPair`, `ContrastNeed`),
 *   `Modifier.checkGraphCycles` ve çizdiğinin dışından basılan bir denetim için `Modifier.checkTouchTarget` bir
 *   bileşeni denetimlere katar; `contrastRatio` iki rengin WCAG oranıdır.
 */
@DemoPage(
    DemoComponent.Diagnostics,
    api = [
        "PantrixDiagnostics",
        "PantrixFindings",
        "PantrixFinding",
        "PantrixCheck",
        "LocalPantrixDiagnostics",
        "ContrastPair",
        "ContrastNeed",
        "Modifier.checkContrast",
        "Modifier.checkName",
        "Modifier.checkGraphCycles",
        "Modifier.checkTouchTarget",
        "contrastRatio"
    ]
)
internal object DiagnosticsDemo

/**
 * Bir markanın soluk rengi, üstüne beyaz yazılmış: düğmenin sözleri zor okunur. Örneğin kendi teması bulduğunu kendi
 * alıcısında toplar ve altında yazar: oranı, gereken oran ve iki renk.
 */
@DemoExample(DemoComponent.Diagnostics, "Okunmayan renkler", uses = ["Found"])
@Composable
internal fun DiagnosticsLowContrast() {
    val findings = remember { PantrixFindings() }
    PantrixTheme(diagnostics = findings) {
        PantrixButton(
            text = "Gönder",
            onClick = {},
            colors = ButtonColors(container = Color(0xFFFFE082), content = Color.White),
            tagKey = "send"
        )
    }
    Found(findings)
}

/**
 * Bir kaynaktan boş gelen bir ad: ikon düğmesinin ekran okuyucuya söyleyecek bir şeyi yok. Pantrix'in adı alan her
 * bileşeni, adı boşsa bunu söyler.
 */
@DemoExample(DemoComponent.Diagnostics, "Boş bir ad", uses = ["Found"])
@Composable
internal fun DiagnosticsMissingName() {
    val findings = remember { PantrixFindings() }
    PantrixTheme(diagnostics = findings) {
        PantrixIconButton(imageVector = PantrixIcons.Close, contentDescription = " ", onClick = {}, tagKey = "close")
    }
    Found(findings)
}

/**
 * Onay kutusunun satırı 24 dp'lik bir kutuya sıkıştırılmış: dokunma hedefinden (48dp) alçak. Yerleşimin bulduğu,
 * yarım saniye sürünce bildirilir: açılan bir satır içindekini bir an sıkıştırır.
 */
@DemoExample(DemoComponent.Diagnostics, "Sıkışan dokunma hedefi", uses = ["Found"])
@Composable
internal fun DiagnosticsSmallTouchTarget() {
    val findings = remember { PantrixFindings() }
    PantrixTheme(diagnostics = findings) {
        Box(Modifier.height(24.dp)) {
            PantrixCheckbox(checked = true, onCheckedChange = {}, label = "Koşulları okudum", tagKey = "terms")
        }
    }
    Found(findings)
}

/**
 * Aynı anahtarla iki düğme: ikisinin etiketi de `Button_save`, bir test hangisini bulduğunu bilemez. Her birine kendi
 * anahtarı ya da kendi bölümü (`TestScope`) verilir.
 */
@DemoExample(DemoComponent.Diagnostics, "Aynı etiket iki düğümde", uses = ["Found"])
@Composable
internal fun DiagnosticsDuplicateTag() {
    val findings = remember { PantrixFindings() }
    PantrixTheme(diagnostics = findings) {
        Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
            PantrixButton(text = "Kaydet", onClick = {}, tagKey = "save")
            PantrixButton(text = "Kaydet ve kapat", onClick = {}, tagKey = "save")
        }
    }
    Found(findings)
}

/**
 * Almanca bir tema: Pantrix'in Almanca sözleri yok, bileşenler İngilizce konuşur. Uygulama o dilin sözlerini
 * `PantrixTheme(strings = …)` ile verince bulgu kalkar.
 */
@DemoExample(DemoComponent.Diagnostics, "Dili için sözleri olmayan tema", uses = ["Found"])
@Composable
internal fun DiagnosticsNoStrings() {
    val findings = remember { PantrixFindings() }
    PantrixTheme(diagnostics = findings, locale = PantrixLocale.forLanguageTag("de")) {
        PantrixText(text = "Bir Almanca ekran", style = PantrixTheme.typography.footnote)
    }
    Found(findings)
}

/**
 * Bir ekranın kökü ve içindeki bir alan aynı kısayolu dinliyor: tuşa basılınca dıştaki çalışır, içteki hiç çalışmaz.
 */
@DemoExample(DemoComponent.Diagnostics, "Gölgede kalan kısayol", uses = ["Found"])
@Composable
internal fun DiagnosticsShadowedShortcut() {
    val findings = remember { PantrixFindings() }
    val search = PantrixShortcut(Key.F, ctrl = true)
    PantrixTheme(diagnostics = findings) {
        Column(Modifier.onShortcut(search) {}) {
            val tag = rememberPantrixTestTag(component = "SearchBox", tagKey = "inner")
            PantrixText(
                text = "İçteki alan da aynı kısayolu dinliyor",
                modifier = Modifier.pantrixTestTag(tag).onShortcut(search) {}
            )
        }
    }
    Found(findings)
}

/**
 * Bir işin adımları; sonuncusundan ilkine dönen bağ bir döngüyü kapatır. Grafik o bağı geriye çizer ve onu bir bulgu
 * olarak bildirir: grafiğin döngüsüz olması amaçlanmış olabilir. Altındaki satır, aynı adımların uygulamanın kendi
 * çizimidir: döngüsünü `checkGraphCycles` ile kendisi söyler.
 */
@DemoExample(DemoComponent.Diagnostics, "Döngüye giren bağlar", uses = ["Found"])
@Composable
internal fun DiagnosticsGraphCycle() {
    val findings = remember { PantrixFindings() }
    PantrixTheme(diagnostics = findings) {
        Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
            PantrixGraph(
                nodes = CYCLE_STEPS.map { (id, label) -> GraphNode(key = id, label = label, size = STEP_CARD) },
                links = CYCLE_LINKS,
                modifier = Modifier.fillMaxWidth().height(120.dp),
                zoomButtons = false,
                tagKey = "steps"
            ) { node -> PantrixText(text = node.label, modifier = Modifier.padding(8.dp)) }
            PantrixText(
                text = (CYCLE_STEPS + CYCLE_STEPS.first()).joinToString(" → ") { it.second },
                modifier = Modifier.checkGraphCycles(component = "StepRow", cycles = listOf("publish → draft"))
            )
        }
    }
    Found(findings)
}

/** Döngüye giren adımlar, otomasyon anahtarlarıyla, ve aralarındaki bağlar; sonuncusu döngüyü kapatır. */
private val CYCLE_STEPS = listOf("draft" to "Taslak", "review" to "İnceleme", "publish" to "Yayın")
private val CYCLE_LINKS = listOf(
    GraphLink("draft", "review"),
    GraphLink("review", "publish"),
    GraphLink("publish", "draft")
)
private val STEP_CARD = DpSize(96.dp, 32.dp)

/**
 * Uygulamanın kendi sık satırı: renk örnekleri 24dp, çizdiklerinin dışından da basılır, ama aralarında yalnızca 4dp
 * var. Her biri basıldığı alanı `checkTouchTarget` ile söyler: yanlara en çok 2dp taşar, bu yüzden dokunma hedefinden
 * dardır ve bir bulgu olur.
 */
@DemoExample(DemoComponent.Diagnostics, "Çizdiğinin dışından basılan", uses = ["Found"])
@Composable
internal fun DiagnosticsPressReach() {
    val findings = remember { PantrixFindings() }
    PantrixTheme(diagnostics = findings) {
        val target = PantrixTheme.platform.minTouchTarget
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(Color(0xFF2264FF), Color(0xFF12A150), Color(0xFFE5484D)).forEachIndexed { index, color ->
                Box(
                    Modifier
                        .pantrixTestTag("Swatch_$index")
                        .checkTouchTarget(min = target, beyond = DpSize(2.dp, target))
                        .size(24.dp)
                        .background(color, CircleShape)
                )
            }
        }
    }
    Found(findings)
}

/**
 * Uygulamanın kendi bileşeni de denetimlere katılır: `Swatch` adını `checkName` ile, yazısıyla zemininin çiftini
 * `checkContrast` ile söyler. Altındaki satır iki rengin oranını `contrastRatio` ile yazar.
 */
@DemoExample(DemoComponent.Diagnostics, "Kendi bileşeninin denetimi", uses = ["Swatch", "Found"])
@Composable
internal fun DiagnosticsOwnComponent() {
    val findings = remember { PantrixFindings() }
    PantrixTheme(diagnostics = findings) {
        Swatch(name = "Kum", fill = Color(0xFFF5E6C8), label = Color(0xFFB0A080))
    }
    Found(findings)
}

/**
 * Bir test ya da günlük için: `PantrixFindings(then = PantrixDiagnostics.Log)` bulguları hem toplar hem Logcat'e
 * yazar. `LocalPantrixDiagnostics` temanın o noktadaki alıcısıdır; bir bulgunun alanları tek tek okunur.
 */
@DemoExample(DemoComponent.Diagnostics, "Günlüğe ve bir teste")
@Composable
internal fun DiagnosticsLog() {
    val findings = remember { PantrixFindings(then = PantrixDiagnostics.Log) }
    PantrixTheme(diagnostics = findings) {
        PantrixIconButton(imageVector = PantrixIcons.Search, contentDescription = "", onClick = {}, tagKey = "search")
        val here = LocalPantrixDiagnostics.current
        PantrixText(
            text = "Bu noktadaki alıcı toplayan alıcı mı: ${here === findings}",
            style = PantrixTheme.typography.footnote
        )
    }
    findings.all.forEach { finding ->
        val missing = finding.check == PantrixCheck.MissingName
        PantrixText(
            text = "${finding.check.name} · ${finding.component} · ${finding.testTag} · boş ad: $missing",
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary
        )
    }
}

/** Bir renk örneği: adı ve rengi, kendi denetimiyle. */
@Composable
private fun Swatch(
    name: String,
    fill: Color,
    label: Color
) {
    Column(
        modifier = Modifier
            .checkName("Swatch", name)
            .checkContrast("Swatch") { listOf(ContrastPair("label on fill", label, fill, ContrastNeed.Text)) }
            .background(fill)
            .padding(12.dp)
    ) {
        PantrixText(text = name, color = label)
    }
    PantrixText(
        text = "Oran: ${(contrastRatio(label, fill) * 100).toInt() / 100f}",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary
    )
}

/** Örneğin kendi tanılamasının bulduğu: her biri denetimiyle ve iletisiyle. */
@Composable
private fun Found(findings: PantrixFindings) {
    if (findings.all.isEmpty()) {
        PantrixText(
            text = "Henüz bir bulgu yok.",
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary
        )
    }
    findings.all.forEach { finding ->
        PantrixText(text = finding.check.name, style = PantrixTheme.typography.callout)
        PantrixText(
            text = finding.message,
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary
        )
    }
}

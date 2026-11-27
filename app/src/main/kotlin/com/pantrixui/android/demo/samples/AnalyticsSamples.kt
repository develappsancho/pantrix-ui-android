package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.analytics.LocalPantrixAnalytics
import com.pantrixui.android.foundation.analytics.PantrixAnalytics
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Bileşenlerin olayları: bir basış, bir değişim, açılan bir menü. Olay kimliğiyle anlatılır, içeriğiyle değil: hangi
 * bileşen, ne oldu, test etiketi, ekranın adı. Yazılan ya da okunan bir metin olaya girmez; seçilen bir şey, uygulamanın
 * ona verdiği anahtarla girer.
 *
 * - **Olay.** `PantrixUiEvent`'in `component`'i, `action`'ı, `testTag`'i, `screen`'i ve isteğe bağlı `props`'u vardır.
 * - **Gittiği yer.** `PantrixTheme(analytics = PantrixAnalytics { event -> … })` olayları bir yere verir: uygulamanın
 *   analitik kitaplığına, bir günlüğe. Verilmezse olaylar atılır (`PantrixAnalytics.NoOp`).
 * - **Uygulamanın kendi olayı.** `LocalPantrixAnalytics.current` aynı yeri verir: uygulama kendi olayını da oraya
 *   gönderir.
 * - **Uygulamanın anahtarları.** Bir tablonun satırı, bir seçeneğin değeri, bir ağacın düğümü olaya anahtarıyla girer:
 *   anahtar kişisel veri olmamalı. Hangi bileşenin hangi anahtarı gönderdiği
 *   docs/guide/analytics/ANALYTICS_GUIDE.md'de.
 */
@DemoPage(DemoComponent.Analytics, api = ["PantrixAnalytics", "PantrixUiEvent", "LocalPantrixAnalytics"])
internal object AnalyticsDemo

/**
 * Bileşenlerin olayları. İçteki tema olayları bir listeye verir: düğmeye bas ve anahtarı çevir, son olaylar altta
 * yazar, en yenisi üstte. Olayda bileşenin adı, ne olduğu ve test etiketi vardır; düğmenin türü ve anahtarın açılıp
 * açılmadığı gibi Pantrix'in kendi değerleri de.
 */
@DemoExample(DemoComponent.Analytics, "Bileşenlerin olayları", uses = ["EventLines"])
@Composable
internal fun AnalyticsOfComponents() {
    val events = remember { mutableStateListOf<PantrixUiEvent>() }
    var notify by remember { mutableStateOf(true) }
    val sink = remember { PantrixAnalytics { event -> events.add(0, event) } }
    PantrixTheme(analytics = sink) {
        PantrixButton(text = "Kaydet", onClick = {}, tagKey = "save")
        PantrixSwitchButton(checked = notify, onCheckedChange = { notify = it }, label = "Bildirimler", tagKey = "notify")
    }
    EventLines(events)
}

/**
 * Uygulamanın kendi olayı. Paylaş düğmesi temanın olay yerini `LocalPantrixAnalytics.current` ile okur ve kendi
 * olayını oraya gönderir: bileşeni, ne olduğu, ekranı ve bir de `props`. Bileşenlerin olaylarıyla aynı yere gider.
 */
@DemoExample(DemoComponent.Analytics, "Uygulamanın kendi olayı", uses = ["ShareButton", "EventLines"])
@Composable
internal fun AnalyticsOfTheApp() {
    val events = remember { mutableStateListOf<PantrixUiEvent>() }
    val sink = remember { PantrixAnalytics { event -> events.add(0, event) } }
    PantrixTheme(analytics = sink) { ShareButton() }
    EventLines(events)
}

/** Kendi olayını temanın olay yerine gönderen bir düğme. */
@Composable
private fun ShareButton() {
    val analytics = LocalPantrixAnalytics.current
    PantrixButton(
        text = "Bağlantıyı paylaş",
        onClick = {
            analytics.track(
                PantrixUiEvent(
                    component = "ShareSheet",
                    action = "share",
                    testTag = null,
                    screen = "Product",
                    props = mapOf("channel" to "link")
                )
            )
        },
        variant = ButtonVariant.Outline,
        tagKey = "share"
    )
}

/** Son beş olay, en yenisi üstte. */
@Composable
private fun EventLines(events: List<PantrixUiEvent>) {
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
        if (events.isEmpty()) {
            PantrixText(text = "Henüz olay yok", style = PantrixTheme.typography.footnote)
        }
        events.take(5).forEach { event ->
            val props = event.props.entries.joinToString { (key, value) -> "$key=$value" }
            PantrixText(
                text = "${event.component} · ${event.action} · ${event.testTag ?: "-"}" +
                    (event.screen?.let { " · $it" }.orEmpty()) + (if (props.isEmpty()) "" else " · $props"),
                style = PantrixTheme.typography.footnote,
                color = PantrixTheme.colors.textSecondary
            )
        }
    }
}

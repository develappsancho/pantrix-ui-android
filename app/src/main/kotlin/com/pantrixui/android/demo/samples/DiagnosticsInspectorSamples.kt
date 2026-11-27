package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.inspector.PantrixDiagnosticsInspector
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.diagnostics.PantrixFindings
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Temanın tanılamasının bulduğu, uygulamanın üstünde: bulguların sayısını gösteren bir düğme, basınca bir liste;
 * listeden seçilen bulgunun düğümü ekranda çerçevelenir. Bu uygulamanın kendisi de onun altındadır: sağ alttaki
 * düğme, uygulamanın kendi bulgularınındır.
 *
 * - **Uygulamayı sarar.** `PantrixDiagnosticsInspector(findings) { App() }`: içerik onsuz nasılsa öyle yerleşir ve
 *   her basışı alır.
 * - **Bulgu yokken görünmez.** Düğme ilk bulguyla gelir, liste temizlenince gider.
 * - **Çerçeve.** Listeden seçilen bulgunun düğümü, ekrana bir sonraki basışa kadar çerçevelenir; düğümü olmayan bir
 *   bulgu ekranda olmadığını söyler.
 * - **Yeri.** `alignment` düğmenin köşesini seçer; varsayılan bitiş kenarının altı.
 */
@DemoPage(DemoComponent.DiagnosticsInspector, api = ["PantrixDiagnosticsInspector"])
internal object DiagnosticsInspectorDemo

/**
 * Bir ekran, iki bulgusuyla: soluk renkli bir düğme ve adı boş bir ikon düğmesi. Sağ alttaki düğmeye bas, listeden
 * bir bulgu seç: düğümü çerçevelenir.
 */
@DemoExample(DemoComponent.DiagnosticsInspector, "Bir ekranın üstünde", uses = ["Screen"])
@Composable
internal fun DiagnosticsInspectorOverAScreen() {
    val findings = remember { PantrixFindings() }
    PantrixTheme(diagnostics = findings) {
        PantrixDiagnosticsInspector(findings, modifier = Modifier.height(240.dp), tagKey = "orders") {
            Screen(tagKey = "orders")
        }
    }
}

/** Düğme üstte, bir bar'ın eylemlerinin yanında durabileceği yerde. */
@DemoExample(DemoComponent.DiagnosticsInspector, "Düğmesi üstte", uses = ["Screen"])
@Composable
internal fun DiagnosticsInspectorAtTheTop() {
    val findings = remember { PantrixFindings() }
    PantrixTheme(diagnostics = findings) {
        PantrixDiagnosticsInspector(
            findings,
            modifier = Modifier.height(240.dp),
            alignment = Alignment.TopEnd,
            tagKey = "orders_top"
        ) {
            Screen(tagKey = "orders_top")
        }
    }
}

/**
 * Siparişlerin ekranı: içinde, tanılamanın bulacağı iki kusur. Denetimlerinin anahtarları [tagKey]'den yapılır:
 * sayfanın iki örneği aynı ekranı gösterir ve iki düğümde aynı etiket bir kusur daha olurdu.
 */
@Composable
private fun Screen(tagKey: String) {
    PantrixCard(modifier = Modifier.fillMaxSize(), variant = CardVariant.Outlined) {
        Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
            PantrixText(text = "Siparişler", style = PantrixTheme.typography.headline)
            PantrixText(text = "Üç sipariş gönderilmeyi bekliyor.")
            PantrixButton(
                text = "Gönder",
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonColors(container = Color(0xFFFFE082), content = Color.White),
                tagKey = "${tagKey}_send"
            )
            PantrixIconButton(
                imageVector = PantrixIcons.MoreHorizontal,
                contentDescription = "",
                onClick = {},
                tagKey = "${tagKey}_more"
            )
        }
    }
}

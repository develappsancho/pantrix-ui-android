package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.LocalTestTagPolicy
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.testing.TestTagPolicy
import com.pantrixui.android.foundation.testing.derivedTagKey
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.pantrixTestTagOf
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Otomasyonun bir bileşeni bulduğu etiket: `Bölüm.Bileşen_anahtar`. Etiket görünen yazıdan değil, dilden bağımsız bir
 * anahtardan gelir: uygulama başka bir dilde açılınca testler kırılmaz.
 *
 * - **Anahtar.** Bir bileşenin `tagKey`'i, forma bağlı bir bileşende alanın `id`'si: `PantrixButton(tagKey = "pay")`
 *   `Button_pay` olur. Verilmezse çağrının yerinden bir anahtar türetilir.
 * - **Bölüm.** `TestScope("Checkout") { … }` içindeki etiketlerin başına bölümün adını koyar; iç içe bölümler
 *   birleşir: `Checkout.Payment.Button_pay`. `LocalTestScope` o noktadaki bölümdür.
 * - **Politika.** `TestTagPolicy.Stable` etiketler, `Off` hiçbir şeyi etiketlemez; `PantrixTheme(testTagPolicy = …)`
 *   ya da `LocalTestTagPolicy`.
 * - **Kendi bileşenin.** `rememberPantrixTestTag(component, tagKey)` aynı kuralla bir etiket verir,
 *   `Modifier.pantrixTestTag(tag)` onu koyar. Bir bileşenin üstüne kurulan kontrolün anahtarı `derivedTagKey`'dir.
 * - **Testin aradığı.** `pantrixTestTagOf(component, tagKey, scope)` bir bileşenin bir anahtarla ve bir bölümde
 *   taşıdığı etiketi ekran kurulmadan verir: bir Compose testi ya da Maestro bu etiketi arar.
 * - **Otomasyona görünmek.** En dıştaki `PantrixTheme` ve Pantrix'in dialog'ları, sheet'leri, menüleri etiketleri UI
 *   Automator'ın ve Maestro'nun okuduğu kaynak kimliği olarak da gösterir; uygulamanın kendi açtığı bir pencere bunu
 *   `Modifier.pantrixAutomationRoot()` ile yapar.
 */
@DemoPage(
    DemoComponent.TestTags,
    api = [
        "TestScope",
        "LocalTestScope",
        "TestTagPolicy",
        "LocalTestTagPolicy",
        "rememberPantrixTestTag",
        "Modifier.pantrixTestTag",
        "derivedTagKey",
        "pantrixTestTagOf"
    ]
)
internal object TestTagsDemo

/**
 * Bir düğmenin etiketi iki bölümün içinde. Düğmeye yalnızca `tagKey = "pay"` verildi; bölümler (`TestScope`) etiketin
 * başına adlarını koyar. Alttaki satır aynı etiketi `rememberPantrixTestTag("Button", "pay")` ile kurar, bölümü
 * `LocalTestScope`'tan, politikayı `LocalTestTagPolicy`'den okur.
 */
@DemoExample(DemoComponent.TestTags, "Bir bölümdeki düğme")
@Composable
internal fun TestTagsInAScope() {
    TestScope("Checkout") {
        TestScope("Payment") {
            PantrixButton(text = "Öde", onClick = {}, tagKey = "pay")
            val tag = rememberPantrixTestTag(component = "Button", tagKey = "pay")
            PantrixText(
                text = "Etiket: $tag · bölüm: ${LocalTestScope.current} · politika: ${LocalTestTagPolicy.current.name}",
                style = PantrixTheme.typography.footnote,
                color = PantrixTheme.colors.textSecondary
            )
        }
    }
}

/**
 * Uygulamanın kendi bileşeni de aynı kuralla etiketlenir: `PriceRow` etiketini `rememberPantrixTestTag` ile kurar ve
 * `pantrixTestTag` ile koyar. İçindeki düğme satırın üstüne kurulmuştur: anahtarı `derivedTagKey("total", "edit")`'tir,
 * `total_edit`. Alttaki satır etiketleri yazar.
 */
@DemoExample(DemoComponent.TestTags, "Kendi bileşeninin etiketi", uses = ["PriceRow"])
@Composable
internal fun TestTagsOwnComponent() {
    PriceRow(label = "Toplam", amount = "1.240 TL", tagKey = "total")
}

/**
 * Etiketsiz bir yayın: `TestTagPolicy.Off` verilen tema ağaca hiçbir etiket koymaz. Bileşen etiketini yine bilir ve
 * olayları onunla gider: `rememberPantrixTestTag` etiketi kurar, `Modifier.pantrixTestTag` onu ağaca koymaz.
 * Uygulamanın kendisinin koyduğu bir `Modifier.testTag` yine durur: bir dış aracın beklediği birkaç etiket için.
 */
@DemoExample(DemoComponent.TestTags, "Etiketsiz bir yayın")
@Composable
internal fun TestTagsOff() {
    PantrixTheme(testTagPolicy = TestTagPolicy.Off) {
        val tag = rememberPantrixTestTag(component = "Button", tagKey = "save")
        PantrixText(text = "Olayların etiketi: $tag · ağaçta: yok", style = PantrixTheme.typography.footnote)
    }
}

/**
 * Bir testin aradığı etiket, ekran kurulmadan: `pantrixTestTagOf("Button", "Save draft", scope = "Editor")`. Anahtar
 * etikete küçük harflerle ve harf ya da rakam olmayanların yerine `_` ile girer: `Editor.Button_save_draft`. Düğmenin
 * ekranda taşıdığı etiket de odur.
 */
@DemoExample(DemoComponent.TestTags, "Testin aradığı etiket")
@Composable
internal fun TestTagsLookedFor() {
    TestScope("Editor") {
        PantrixButton(text = "Taslağı kaydet", onClick = {}, tagKey = "Save draft")
        val carried = rememberPantrixTestTag(component = "Button", tagKey = "Save draft")
        val lookedFor = pantrixTestTagOf(component = "Button", tagKey = "Save draft", scope = "Editor")
        PantrixText(
            text = "Aranan: $lookedFor · taşınan: $carried",
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary
        )
    }
}

/** Bir tutar satırı: kendi etiketi ve onun üstüne kurulan bir düğme. */
@Composable
private fun PriceRow(
    label: String,
    amount: String,
    tagKey: String
) {
    val tag = rememberPantrixTestTag(component = "PriceRow", tagKey = tagKey)
    val editKey = derivedTagKey(tagKey, "edit")
    Row(
        modifier = Modifier.pantrixTestTag(tag),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixText(text = "$label: $amount")
        PantrixButton(text = "Düzenle", onClick = {}, tagKey = editKey)
    }
    PantrixText(
        text = "Satır: $tag · düğmenin anahtarı: $editKey",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary
    )
}

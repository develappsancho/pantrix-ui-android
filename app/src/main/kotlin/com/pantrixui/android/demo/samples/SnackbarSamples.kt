package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.snackbar.LocalPantrixSnackbars
import com.pantrixui.android.components.overlay.snackbar.PantrixSnackbarHost
import com.pantrixui.android.components.overlay.snackbar.SnackbarColors
import com.pantrixui.android.components.overlay.snackbar.SnackbarData
import com.pantrixui.android.components.overlay.snackbar.SnackbarDuration
import com.pantrixui.android.components.overlay.snackbar.SnackbarPlacement
import com.pantrixui.android.components.overlay.snackbar.SnackbarResult
import com.pantrixui.android.components.overlay.snackbar.SnackbarStyle
import com.pantrixui.android.components.overlay.snackbar.SnackbarTone
import com.pantrixui.android.components.overlay.snackbar.rememberPantrixSnackbarState
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.shell.LocalDemoSettings
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch

/**
 * Uygulamanın az önce yaptığı bir şeyi söyleyen kısa bir mesaj: "Konuşma arşivlendi", "Değişiklikler kaydedildi". En
 * fazla bir eylemi vardır, odağı almaz ve uygulamayı durdurmaz.
 *
 * Bir snackbar çizilmez, istenir: `PantrixSnackbarState.show` onu kuyruğa koyar, bir `PantrixSnackbarHost` da sırası
 * gelince ekrana getirir. Sunucu çoğunlukla uygulamanın kökünde tek bir tanedir; kuyruğu verilen `PantrixScaffold` onu
 * kendisi kurar ve kuyruğu içindeki her ekrana `LocalPantrixSnackbars` ile verir.
 *
 * - **Sırayla, teker teker.** Ekranda tek bir snackbar olur; ötekiler istendikleri sırayla bekler. `show` askıda
 *   bekleyen bir fonksiyondur: snackbar gidince, nasıl gittiğini döndürür.
 * - **Bir eylem.** `actionLabel` snackbar'a tek bir eylem koyar: "Geri al". Sonuç, eyleme basıldıysa
 *   `SnackbarResult.ActionPerformed`, değilse `Dismissed` olur.
 * - **Süre.** Eylemsiz snackbar dört saniyede gider (`Short`); `Long` on saniyedir. Eylemli olan, eylem yapılana ya da
 *   kapatılana kadar kalır (`UntilDismissed`) ve bir kapatma düğmesi taşır. Sürüklenirken, odak içindeyken ve bir fare
 *   üstündeyken süre bekler, sonra baştan başlar. Erişilebilirlik ayarlarındaki "İşlem yapma süresi" süreyi uzatır.
 * - **Altı ton.** `tone` rengi, ikonu ve duyuruluşu birlikte seçer. Anlam taşıyan dört tonun (`Info`, `Success`,
 *   `Warning`, `Danger`) ikonu vardır; `Primary` ve varsayılan `Neutral` ikonsuzdur.
 * - **Gitmenin yolları.** Süresi dolar, eylemine ya da kapatma düğmesine basılır, yana kaydırılır, odak içindeyken
 *   Escape'e basılır, TalkBack'in kapatma eylemi kullanılır ya da uygulama onu kaldırır (`SnackbarData.dismiss`).
 * - **Yeri.** Alt kenarın ortasında çıkar: `SnackbarStyle.placement`. Pencerenin güvenli alanının içinde, gezinme
 *   çubuğunun ve ekran klavyesinin üstünde kalır.
 * - **Renk sunucunundur.** `SnackbarColors` snackbar'a değil sunucuya verilir ve o sunucunun her snackbar'ını boyar;
 *   ikon ve duyuruluş yine tondan gelir.
 * - **Ekran okuyucu.** Snackbar, okunanı kesmeden duyurulur; yalnızca `Danger` tonu araya girer.
 * - **Dialog ve sheet'in altında.** Snackbar uygulamanındır: sunucunun üstüne açılan bir dialog ya da sheet onu örter.
 */
@DemoPage(
    DemoComponent.Snackbar,
    api = [
        "PantrixSnackbarHost",
        "PantrixSnackbarState",
        "rememberPantrixSnackbarState",
        "LocalPantrixSnackbars",
        "SnackbarData",
        "SnackbarTone",
        "SnackbarDuration",
        "SnackbarResult",
        "SnackbarPlacement",
        "SnackbarStyle",
        "SnackbarColors"
    ]
)
internal object SnackbarDemo

/**
 * En az yazılan: bir mesaj. Kuyruk buraya parametreyle gelmez; scaffold onu `LocalPantrixSnackbars` ile içindeki her
 * ekrana verir. `show` askıda bekleyen bir fonksiyondur, bu yüzden bir coroutine'in içinde çağrılır. Eylemsiz snackbar
 * dört saniyede kendiliğinden gider.
 *
 * Scope bu örneğindir (`rememberCoroutineScope`): sayfadan çıkılınca iptal olur ve ekrandaki snackbar'ı da götürür.
 * Ekran değişse de kalması gereken bir snackbar, ekrandan uzun yaşayan bir scope'ta istenir. Scaffold'un dışında,
 * kuyruğu veren kimse yokken, `LocalPantrixSnackbars.current` null'dır ve düğme bir şey yapmaz.
 */
@DemoExample(DemoComponent.Snackbar, "Bir mesaj")
@Composable
internal fun SnackbarMessage() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    PantrixButton(
        text = "Taslağı kaydet",
        onClick = { scope.launch { snackbars?.show(message = "Taslak kaydedildi", tagKey = "draft_saved") } },
        variant = ButtonVariant.Outline,
        tagKey = "save_draft"
    )
}

/**
 * Snackbar'ın altı tonu: her düğme uygulamanın kuyruğundan o tonda bir snackbar ister. `tone` temanın bir rolünün
 * rengini, anlam taşıyan dört tonda bir ikonu ve duyuruluşu seçer: `Danger` TalkBack'in o an okuduğunu keser,
 * ötekiler kesmeden duyurulur. Snackbar her tonda dolu çizilir: rolün soluk `container`'ı ile değil, `color` ve
 * `onColor`'ı ile.
 *
 * Eylemli olanlar eylem yapılana ya da kapatılana kadar kalır, eylemsizler dört saniyede kendiliğinden gider. Art arda
 * basılan düğmelerin snackbar'ları sırayla, teker teker gelir. Her birinin nasıl gittiği düğmelerin altına yazılır.
 */
@DemoExample(DemoComponent.Snackbar, "Tonlar", uses = ["SnackbarSample", "SAMPLES"])
@Composable
internal fun SnackbarTones() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    var lastResult by remember { mutableStateOf<String?>(null) }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        SAMPLES.forEach { sample ->
            PantrixButton(
                text = sample.tone.name,
                onClick = {
                    scope.launch {
                        val result = snackbars?.show(
                            message = sample.message,
                            actionLabel = sample.action,
                            tone = sample.tone,
                            tagKey = sample.tone.name.lowercase()
                        )
                        if (result != null) lastResult = "${sample.tone.name}: ${result.name}"
                    }
                },
                variant = ButtonVariant.Outline,
                tagKey = "show_${sample.tone.name}"
            )
        }
    }
    lastResult?.let { result ->
        PantrixText(
            text = "Son snackbar → $result",
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary
        )
    }
}

/**
 * `actionLabel` snackbar'a tek bir eylem koyar. `show`, snackbar gidince nasıl gittiğini döndürür: eyleme basıldıysa
 * `SnackbarResult.ActionPerformed`; süresi dolduysa, kapatıldıysa ya da uygulama onu kaldırdıysa `Dismissed`. "Geri
 * al"a basılınca konuşma gelen kutusuna döner.
 *
 * Eylemli snackbar kendiliğinden gitmez: birkaç saniye, bazı kullanıcıların eyleme ulaşmasına yetmez. Varsayılan
 * süresi bu yüzden `UntilDismissed`'dır ve bir kapatma düğmesi taşır.
 */
@DemoExample(DemoComponent.Snackbar, "Eylem ve sonucu")
@Composable
internal fun SnackbarUndo() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    var inbox by rememberSaveable { mutableIntStateOf(5) }
    PantrixButton(
        text = "Bir konuşmayı arşivle",
        onClick = {
            inbox -= 1
            scope.launch {
                val result = snackbars?.show(
                    message = "Konuşma arşivlendi",
                    actionLabel = "Geri al",
                    tagKey = "archived"
                )
                if (result == SnackbarResult.ActionPerformed) inbox += 1
            }
        },
        enabled = inbox > 0,
        variant = ButtonVariant.Outline,
        tagKey = "archive"
    )
    PantrixText(text = "Gelen kutusu: $inbox konuşma", color = PantrixTheme.colors.textSecondary)
}

/**
 * `duration`, kimse bir şey yapmadığında snackbar'ın ne kadar kalacağını söyler: `Short` dört, `Long` on saniye;
 * `UntilDismissed` kapatılana kadar. Erişilebilirlik ayarlarındaki "İşlem yapma süresi", daha çok zamana ihtiyacı olan
 * kullanıcı için süreyi uzatır. Kapatılana kadar kalan snackbar bir kapatma düğmesi taşır; `closeButton = true` onu
 * kısa bir snackbar'a da koyar.
 *
 * Snackbar'ı yana doğru sürüklemeye başla ve bırakma: süre bekler, bırakınca baştan başlar. Klavye odağı içindeyken de
 * bekler. Snackbar'ı yana kaydırıp bırakmak onu süresini beklemeden gönderir.
 */
@DemoExample(DemoComponent.Snackbar, "Süre ve kapatma düğmesi")
@Composable
internal fun SnackbarDurations() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixButton(
            text = "Short",
            onClick = {
                scope.launch {
                    snackbars?.show(
                        message = "Bağlantı kopyalandı",
                        duration = SnackbarDuration.Short,
                        tagKey = "short"
                    )
                }
            },
            variant = ButtonVariant.Outline,
            tagKey = "show_short"
        )
        PantrixButton(
            text = "Long",
            onClick = {
                scope.launch {
                    snackbars?.show(
                        message = "Dışa aktarma tamamlandı: dosya İndirilenler klasöründe",
                        duration = SnackbarDuration.Long,
                        tagKey = "long"
                    )
                }
            },
            variant = ButtonVariant.Outline,
            tagKey = "show_long"
        )
        PantrixButton(
            text = "UntilDismissed",
            onClick = {
                scope.launch {
                    snackbars?.show(
                        message = "Güncelleme indirildi: yeniden başlatınca kurulacak",
                        duration = SnackbarDuration.UntilDismissed,
                        tagKey = "until_dismissed"
                    )
                }
            },
            variant = ButtonVariant.Outline,
            tagKey = "show_until_dismissed"
        )
        PantrixButton(
            text = "Short, kapatma düğmesiyle",
            onClick = {
                scope.launch {
                    snackbars?.show(message = "Dosya çöp kutusuna taşındı", closeButton = true, tagKey = "with_close")
                }
            },
            variant = ButtonVariant.Outline,
            tagKey = "show_with_close"
        )
    }
}

/**
 * Üç snackbar art arda istenir; ekrana istendikleri sırayla, teker teker gelirler. `show` kendi sırası gelene kadar
 * askıda bekler. Sırayı uygulamanın tek kuyruğu tutar: başka bir örneğin istediği snackbar da aynı sıraya girer.
 *
 * "Kalanlardan vazgeç" bu örneğin coroutine'lerini iptal eder: `show`'u çağıran coroutine iptal edilince ekrandaki
 * snackbar gider, sırası gelmemiş olanlar hiç gösterilmez.
 */
@DemoExample(DemoComponent.Snackbar, "Sırayla gelen snackbar'lar")
@Composable
internal fun SnackbarQueue() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixButton(
            text = "Üç dosya yükle",
            onClick = {
                listOf("Rapor.pdf", "Bütçe.xlsx", "Sunum.pptx").forEach { file ->
                    scope.launch {
                        snackbars?.show(message = "$file yüklendi", tone = SnackbarTone.Success, tagKey = "uploaded")
                    }
                }
            },
            variant = ButtonVariant.Outline,
            tagKey = "upload_three"
        )
        PantrixButton(
            text = "Kalanlardan vazgeç",
            onClick = { scope.coroutineContext.cancelChildren() },
            variant = ButtonVariant.Text,
            tagKey = "cancel_uploads"
        )
    }
}

/**
 * Kimi snackbar'ı kullanıcı değil uygulama kaldırır: bağlantı geri geldiğinde "Çevrimdışısın" demenin anlamı kalmaz.
 * `PantrixSnackbarState.current` ekrandaki snackbar'dır, yoksa null; `dismiss()` onu götürür ve `show`,
 * `SnackbarResult.Dismissed` döndürür. "Bağlantı geldi" yalnızca bu örneğin snackbar'ı ekrandayken açıktır.
 *
 * Bu snackbar kapatılana kadar kalır ve kapatma düğmesi yoktur (`closeButton = false`); yana kaydırmak onu yine de
 * gönderir.
 */
@DemoExample(DemoComponent.Snackbar, "Uygulamanın kaldırdığı snackbar")
@Composable
internal fun SnackbarDismissedByTheApp() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    val onScreen = snackbars?.current
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixButton(
            text = "Bağlantıyı kes",
            onClick = {
                scope.launch {
                    snackbars?.show(
                        message = "Çevrimdışısın: değişiklikler bağlantı gelince eşitlenecek",
                        duration = SnackbarDuration.UntilDismissed,
                        closeButton = false,
                        tone = SnackbarTone.Warning,
                        tagKey = "offline"
                    )
                }
            },
            variant = ButtonVariant.Outline,
            tagKey = "go_offline"
        )
        PantrixButton(
            text = "Bağlantı geldi",
            onClick = { onScreen?.dismiss() },
            enabled = onScreen?.tagKey == "offline",
            variant = ButtonVariant.Outline,
            tagKey = "back_online"
        )
    }
}

/**
 * Renk snackbar'a değil, onu gösteren sunucuya verilir:
 * `PantrixSnackbarHost(state, colors = SnackbarColors(container = …, content = …))`. Uygulamanın sunucusu kökte durduğu
 * için anahtarın durumu da oradadır, uygulamanın ayarlarında; sunucu ona bakar. Açıkken her snackbar aynı dolguyla
 * çizilir; ikonu ve nasıl duyurulduğu yine tonundan gelir.
 *
 * Anahtarı çevir, sonra buradan ya da "Tonlar"dan bir snackbar iste. Anahtar, snackbar'ın çıktığı kenardan uzak uçta
 * durur: snackbar altta çıktığı için düğmenin üstünde; üstte çıkan bir sunucuda düğmenin altında olurdu.
 */
@DemoExample(DemoComponent.Snackbar, "Sunucuya verilen renk", uses = ["SnackbarOwnColorsSwitch"])
@Composable
internal fun SnackbarOwnColors() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    val snackbarsAtTheTop = PantrixTheme.style(SnackbarStyle).placement == SnackbarPlacement.Top
    if (!snackbarsAtTheTop) SnackbarOwnColorsSwitch()
    PantrixButton(
        text = "Yedeklemeyi bitir",
        onClick = {
            scope.launch {
                snackbars?.show(message = "Yedekleme tamamlandı", tone = SnackbarTone.Success, tagKey = "backed_up")
            }
        },
        variant = ButtonVariant.Outline,
        tagKey = "back_up"
    )
    if (snackbarsAtTheTop) SnackbarOwnColorsSwitch()
}

/**
 * Sunucu çoğunlukla uygulamanın kökünde tek bir tanedir. Burada, parametrelerinin ne yaptığını göstermek için, bir
 * kutunun içinde kendi kuyruğuyla ikinci bir sunucu var: `rememberPantrixSnackbarState` kuyruğu verir,
 * `PantrixSnackbarHost` onu gösterir. Sunucu kutunun son çocuğudur: verilen yeri doldurur ve içeriğin üstünde durur.
 *
 * `style` yeri ve geometriyi değiştirir: `placement` dört yerden birini seçer, `maxWidth` snackbar'ı 320dp'de tutar.
 * Dar bir kutuda snackbar kutuyu doldurur; baş, orta ve son yalnızca geniş bir kutuda, bir tablette ayrılır. `colors`
 * bu sunucunun her snackbar'ını boyar: dolgu uygulamanın kendi moru, ikon yine tonun.
 *
 * Sunucu pencerenin güvenli alanının içinde kalır. Bu kutu pencerenin ortasında durduğu için o payları kendisi tüketir
 * (`consumeWindowInsets`); kökteki bir sunucuda buna gerek yoktur.
 *
 * Kuyruğun gösterdiği snackbar `current`'tır (`SnackbarData`): kutunun altındaki satır mesajını yazar ve "Kaldır" onu
 * `dismiss()` ile kapatır, süresini beklemeden.
 */
@DemoExample(DemoComponent.Snackbar, "Kendi sunucusu: yer, stil ve renk", uses = ["PLACEMENTS"])
@Composable
internal fun SnackbarOwnHost() {
    val snackbars = rememberPantrixSnackbarState()
    val scope = rememberCoroutineScope()
    val own = ownColors()
    var placement by rememberSaveable { mutableStateOf(SnackbarPlacement.BottomCenter) }
    PantrixSegmentButton(
        options = PLACEMENTS,
        selected = placement,
        onSelect = { placement = it },
        tagKey = "placement"
    )
    PantrixSurface(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .consumeWindowInsets(WindowInsets.safeDrawing),
        border = PantrixTheme.colors.divider
    ) {
        PantrixButton(
            text = "Bu kutuda göster",
            onClick = {
                scope.launch {
                    snackbars.show(message = "Kutunun kendi snackbar'ı", tone = SnackbarTone.Success, tagKey = "boxed")
                }
            },
            modifier = Modifier.align(Alignment.Center),
            variant = ButtonVariant.Outline,
            tagKey = "show_boxed"
        )
        PantrixSnackbarHost(
            state = snackbars,
            style = SnackbarStyle(placement = placement, maxWidth = 320.dp),
            colors = SnackbarColors(container = own.color, content = own.onColor)
        )
    }
    val shown: SnackbarData? = snackbars.current
    PantrixText(
        text = shown?.let { "Kutuda: ${it.message}" } ?: "Kutuda snackbar yok",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary
    )
    if (shown != null) {
        PantrixButton(
            text = "Kaldır",
            onClick = shown::dismiss,
            variant = ButtonVariant.Outline,
            size = ButtonSize.Small,
            tagKey = "dismiss_boxed"
        )
    }
}

/** Snackbar'ları uygulamanın kendi rengine çeviren anahtar: uygulamanın ayarını okur ve değiştirir. */
@Composable
private fun SnackbarOwnColorsSwitch() {
    val settings = LocalDemoSettings.current
    PantrixSwitchButton(
        checked = settings.ownSnackbarColors,
        onCheckedChange = { settings.ownSnackbarColors = it },
        label = "Uygulamanın kendi renginde",
        supportingText = "Açıkken snackbar'lar tonlarının değil, sunucularına verilen rengin dolgusuyla çizilir",
        tagKey = "own_snackbar_colors"
    )
}

/** Bir ton, ona uyan bir mesaj ve varsa bir eylem. */
private class SnackbarSample(
    val tone: SnackbarTone,
    val message: String,
    val action: String?
)

private val SAMPLES = listOf(
    SnackbarSample(SnackbarTone.Neutral, "Konuşma arşivlendi", "Geri al"),
    SnackbarSample(SnackbarTone.Primary, "Yeni sürüm hazır", "Güncelle"),
    SnackbarSample(SnackbarTone.Info, "Mobil veride senkronizasyon duraklar", null),
    SnackbarSample(SnackbarTone.Success, "Değişiklikler kaydedildi", null),
    SnackbarSample(SnackbarTone.Warning, "Depolama alanı dolmak üzere", "Yönet"),
    SnackbarSample(SnackbarTone.Danger, "Yükleme başarısız oldu", "Tekrar dene")
)

/** Sunucunun snackbar'larını gösterebileceği dört yer. */
private val PLACEMENTS = listOf(
    SegmentOption(value = SnackbarPlacement.Top, label = "Üst", tagKey = "top"),
    SegmentOption(value = SnackbarPlacement.BottomStart, label = "Alt baş", tagKey = "bottom_start"),
    SegmentOption(value = SnackbarPlacement.BottomCenter, label = "Alt orta", tagKey = "bottom_center"),
    SegmentOption(value = SnackbarPlacement.BottomEnd, label = "Alt son", tagKey = "bottom_end")
)

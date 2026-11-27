package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.selection.ControlPosition
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.switchbutton.SwitchColors
import com.pantrixui.android.components.elements.switchbutton.SwitchStyle
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.snackbar.LocalPantrixSnackbars
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.launch

/**
 * Açık ya da kapalı olan ve hemen uygulanan bir ayar: bir iz, üstünde kayan bir başparmak ve yanındaki etiket.
 * Bildirimler, Wi-Fi, pil tasarrufu gibi. Yanlış olabilen bir cevap için onay kutusu kullanılır: anahtar bir ayardır.
 *
 * Anahtar kendiliğinden bir şey değiştirmez: `checked` ne diyorsa odur. Basış, tuş ve sürükleme, istenen değeri
 * `onCheckedChange` ile bildirir; durumu çağıran tutar.
 *
 * - **Tek hedef.** İz, etiket ve yardım metni tek bir hedeftir: yazıya basmak da anahtarı çevirir. İz ne kadar küçük
 *   olursa olsun satır, 48dp'lik dokunma hedefi kadar yer tutar.
 * - **Sürüklenen başparmak.** Başparmak izin ortasını geçip bırakılırsa anahtar açılır, geçmeden bırakılırsa kapanır;
 *   başladığı yanda bırakılırsa yerine kayar ve hiçbir şey bildirilmez. Sürükleme okuma yönüyle gider: sağdan sola
 *   düzende açık uç soldadır.
 * - **Ölçüler.** İz 52dp'ye 32dp ve 2dp'lik kenarlıdır. Başparmak kapalıyken 16dp, açıkken 24dp, tutulurken 28dp'dir:
 *   kapalıdan açığa büyür, tutulurken daha da büyür.
 * - **Ekran okuyucu.** Tek bir anahtar okunur: adı etiketidir, açık mı kapalı mı olduğu temanın diliyle söylenir.
 *   Etiketi olmayan anahtarın adını `contentDescription` verir.
 * - **Hata.** `error` yalnızca yardım metnini temanın `danger` rolüne çevirir ve TalkBack'e söylenir. Anahtarın
 *   kendisi renklerini korur.
 * - **Form.** `field` alan `PantrixSwitchButton` değerini, hatasını ve adını formun alanından alır. Kuralın mesajı ilk
 *   değişiklikten sonra ya da form gönderilmek istendiğinde görünür ve yardım metninin yerine geçer.
 * - **Salt okunur ve devre dışı.** `onCheckedChange` null ise anahtar salt okunurdur: basış, sürükleme ve odak almaz,
 *   adını ve durumunu yine söyler. `enabled = false` anahtarı devre dışı renklerle çizer.
 * - **Kendi renkleri.** `SwitchColors` açık ve kapalı izin, açık ve kapalı başparmağın ve kenarın rengini ayrı ayrı
 *   alır; verilmeyen temanın rolünde kalır. Devre dışı anahtar, renk verilse de temanın renkleriyle çizilir.
 * - **Stil.** `SwitchStyle` izin enini ve boyunu, başparmağın kapalı, açık ve basılı hâldeki boyunu, kenarın
 *   kalınlığını ve başparmağın gölgesini verir. Etiketin yazısını `labelStyle` verir; iz o yazının ilk satırında durur.
 * - **Anahtar sonda.** `controlPosition = ControlPosition.End` izi etiketin sonuna koyar, bir ayarlar ekranındaki gibi:
 *   satıra bir genişlik verilince iz onun sonunda durur ve etiket kalan yerde sarar.
 * - **Hareket.** Başparmak kayar ve iz onunla birlikte `primary` rengine döner. Hareketin azaltıldığı temada ikisi de
 *   bir anda olur.
 */
@DemoPage(
    DemoComponent.SwitchButton,
    api = ["PantrixSwitchButton", "SwitchStyle", "SwitchColors", "ControlPosition"]
)
internal object SwitchButtonDemo

/**
 * En yalın hâli: `checked` durumu okur, `onCheckedChange` istenen değeri bildirir. İz, etiket ve yardım metni tek bir
 * hedeftir: yazıya basmak da anahtarı çevirir.
 *
 * Başparmağı sürükle: izin ortasını geçip bırakılırsa anahtar döner. Ortayı geçmeden bırakılırsa yerine kayar ve
 * hiçbir şey bildirilmez.
 */
@DemoExample(DemoComponent.SwitchButton, "Etiket ve yardım metni")
@Composable
internal fun SwitchButtonLabelled() {
    var notifications by rememberSaveable { mutableStateOf(true) }
    PantrixSwitchButton(
        checked = notifications,
        onCheckedChange = { notifications = it },
        label = "Bildirimler",
        supportingText = "Sipariş güncellemeleri ve hatırlatmalar",
        tagKey = "notifications"
    )
}

/**
 * Sözcükleri başta, anahtarı sonda olan bir satır uygulamanın kendi satırıdır: yazı ayrı bir `PantrixText`'tir, anahtar
 * etiketsizdir. Anahtarın adını TalkBack'e `contentDescription` söyler.
 *
 * Bu düzende yazı hedefin parçası değildir: basılan yer anahtar ve çevresinde ayrılan dokunma hedefidir.
 */
@DemoExample(DemoComponent.SwitchButton, "Etiketsiz: uygulamanın kendi satırında")
@Composable
internal fun SwitchButtonWithoutALabel() {
    var wifi by rememberSaveable { mutableStateOf(false) }
    Row(modifier = Modifier.widthIn(max = 360.dp), verticalAlignment = Alignment.CenterVertically) {
        PantrixText(text = "Wi-Fi", modifier = Modifier.weight(1f))
        PantrixSwitchButton(
            checked = wifi,
            onCheckedChange = { wifi = it },
            contentDescription = "Wi-Fi",
            tagKey = "wifi"
        )
    }
}

/**
 * `error` yardım metnini temanın `danger` rolüne çevirir ve TalkBack'e girdinin geçersiz olduğu söylenir. Anahtarın
 * kendisi renklerini korur: anahtar bir ayardır, yanlış olabilen bir cevap onay kutusunun işidir.
 *
 * Burada hatayı örnek kendisi hesaplar: anahtar kapalıyken `error` true'dur. Anahtarı aç: metin eski rengine döner.
 */
@DemoExample(DemoComponent.SwitchButton, "Hata")
@Composable
internal fun SwitchButtonError() {
    var location by rememberSaveable { mutableStateOf(false) }
    PantrixSwitchButton(
        checked = location,
        onCheckedChange = { location = it },
        label = "Konum",
        supportingText = if (location) "Yakınınızdaki mağazalar gösterilir" else "Konum kapalıyken mağaza aranamaz",
        error = !location,
        tagKey = "location"
    )
}

/**
 * `field` alan `PantrixSwitchButton` bir formun alanına bağlıdır: değerini, hatasını ve adını alandan alır; `checked`
 * ve `onCheckedChange` verilmez. Alanın kimliği otomasyon anahtarıdır: test etiketi `SwitchButton_two_step` olur.
 *
 * İki adımlı giriş kapalıyken "Kaydet"e bas: `Rules.mustBeTrue` kuralının mesajı yardım metninin yerine geçer ve odak
 * anahtara gider. Anahtarı açıp yeniden dene: uygulamanın snackbar'ı ayarların kaydedildiğini söyler.
 */
@DemoExample(DemoComponent.SwitchButton, "Bir forma bağlı ayar")
@Composable
internal fun SwitchButtonInAForm() {
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    val form = rememberFormState()
    PantrixSwitchButton(
        field = form.field("two_step", initial = false, Rules.mustBeTrue("Kuruluşunuz bunu şart koşuyor")),
        label = "İki adımlı giriş",
        supportingText = "Her girişte kısa mesajla bir kod gelir"
    )
    PantrixButton(
        text = "Kaydet",
        onClick = {
            scope.launch { form.submit { snackbars?.show(message = "Ayarlar kaydedildi", tagKey = "saved") } }
        },
        form = form,
        tagKey = "save_settings"
    )
}

/**
 * `enabled = false` anahtarı devre dışı renklerle çizer: basış ve sürükleme almaz, TalkBack'e devre dışı olduğu
 * söylenir. Açık mı kapalı mı olduğunu başparmağın yeri yine gösterir.
 *
 * `onCheckedChange = null` ise anahtar salt okunurdur: basış, sürükleme ve odak almaz, renkleri değişmez, adını ve
 * durumunu yine söyler.
 */
@DemoExample(DemoComponent.SwitchButton, "Devre dışı ve salt okunur")
@Composable
internal fun SwitchButtonDisabledAndReadOnly() {
    PantrixSwitchButton(checked = true, onCheckedChange = {}, enabled = false, label = "Devre dışı", tagKey = "off")
    PantrixSwitchButton(
        checked = true,
        onCheckedChange = null,
        label = "Salt okunur",
        supportingText = "Çevrilmez; yalnızca durumunu gösterir",
        tagKey = "read_only"
    )
}

/**
 * `colors` yalnızca verilen alanları değiştirir: burada açık izin ve açık başparmağın rengi verildi. Anahtarı kapat:
 * iz, başparmak ve kenar temanın renklerindedir. Arada, başparmak kaydıkça iz ve başparmak bir renkten ötekine döner.
 *
 * Uygulamanın moru temanın hiçbir rolünde yok; böyle bir izin üstündeki başparmağın rengini de çağıran verir. Devre
 * dışı bir anahtar, renk verilse de temanın renkleriyle çizilir.
 */
@DemoExample(DemoComponent.SwitchButton, "Kendi renkleri")
@Composable
internal fun SwitchButtonOwnColors() {
    val own = ownColors()
    var batterySaver by rememberSaveable { mutableStateOf(true) }
    PantrixSwitchButton(
        checked = batterySaver,
        onCheckedChange = { batterySaver = it },
        label = "Pil tasarrufu",
        supportingText = "Açıkken izin ve başparmağın rengi dışarıdan verildi; kapalıyken temanınkiler",
        colors = SwitchColors(checkedTrack = own.color, checkedThumb = own.onColor),
        tagKey = "battery_saver"
    )
}

/**
 * `style` tek bir anahtarın geometrisini değiştirir. Yalnızca verilen alanlar değişir; gerisi temanın stilinden
 * gelir.
 *
 * İlk anahtara üç alan verildi: başparmak hep beyazdır (`thumbAlwaysLight`), altında bir gölge vardır (`thumbShadow`)
 * ve kapalı izin kenarı yoktur (`strokeWidth = 0.dp`). İkincisi daha büyük bir izdir: izin eni ve boyu ile başparmağın
 * üç hâldeki boyu birlikte verildi. Etiketi de `labelStyle` ile temanın `callout`'uyla, kalın yazıldı; iz o yazının
 * ilk satırında durur.
 */
@DemoExample(DemoComponent.SwitchButton, "Stil")
@Composable
internal fun SwitchButtonOwnStyle() {
    var lightThumb by rememberSaveable { mutableStateOf(true) }
    var largeTrack by rememberSaveable { mutableStateOf(false) }
    PantrixSwitchButton(
        checked = lightThumb,
        onCheckedChange = { lightThumb = it },
        label = "Beyaz başparmak, gölgeli ve kenarsız",
        style = SwitchStyle(strokeWidth = 0.dp, thumbAlwaysLight = true, thumbShadow = 2.dp),
        tagKey = "light_thumb"
    )
    PantrixSwitchButton(
        checked = largeTrack,
        onCheckedChange = { largeTrack = it },
        label = "Büyük iz",
        style = SwitchStyle(
            trackWidth = 64.dp,
            trackHeight = 36.dp,
            thumbSizeOff = 28.dp,
            thumbSizeOn = 28.dp,
            thumbSizePressed = 28.dp
        ),
        labelStyle = PantrixTheme.typography.callout.copy(fontWeight = FontWeight.Bold),
        tagKey = "large_track"
    )
}

/**
 * Bir ayarlar ekranı: iz etiketin sonunda (`controlPosition = ControlPosition.End`). Satırlar sütunun genişliğini alır
 * (`Modifier.fillMaxWidth()`), izler alt alta, sütunun sonunda durur; uzun bir etiket kalan yerde sarar.
 */
@DemoExample(DemoComponent.SwitchButton, "Anahtar sonda")
@Composable
internal fun SwitchButtonAtTheEnd() {
    var wifi by rememberSaveable { mutableStateOf(true) }
    var saver by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.widthIn(max = 360.dp)) {
        PantrixSwitchButton(
            checked = wifi,
            onCheckedChange = { wifi = it },
            modifier = Modifier.fillMaxWidth(),
            label = "Wi-Fi",
            controlPosition = ControlPosition.End,
            tagKey = "wifi_end"
        )
        PantrixSwitchButton(
            checked = saver,
            onCheckedChange = { saver = it },
            modifier = Modifier.fillMaxWidth(),
            label = "Pil tasarrufu",
            supportingText = "Arka plandaki yenilemeleri ve bazı görsel etkileri kısar",
            controlPosition = ControlPosition.End,
            tagKey = "saver_end"
        )
    }
}

package com.pantrixui.android.demo.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.container.tabletop.PantrixTabletopLayout
import com.pantrixui.android.components.container.tabletop.TabletopArrangement
import com.pantrixui.android.components.container.tabletop.TabletopControls
import com.pantrixui.android.components.container.tabletop.TabletopScope
import com.pantrixui.android.components.elements.avatar.PantrixAvatar
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Bakılan bir içerik ve ona dokunulan denetimler, katlanabilirin nasıl tutulduğuna göre: video ve oynatıcının
 * düğmeleri, görüntülü görüşme ve düğmeleri, kameranın görüntüsü ve deklanşörü.
 *
 * `PantrixTabletopLayout` iki parça alır: `content` ve `controls`. Katlanabilir masaya yarı açık konunca (menteşe
 * yatay) içerik kat yerinin üstündeki yarıyı, denetimler alttaki yarıyı doldurur: bakılan yukarıda, eller aşağıda.
 * Kitap gibi tutulunca ikisi kat yerinin iki yanında durur. Katlanmayan bir ekranda denetimler içeriğin altında ya da
 * üstündedir.
 *
 * - **Düzken.** `flatControls` varsayılanı `Below`: denetimler kendi yüksekliğinde altta, içerik kalan yeri alır.
 *   `Overlay`: içerik bütün yeri alır, denetimler onun altına, üstüne biner.
 * - **Masada.** İçerik kat yerinin üstündeki yarıyı, denetimler alttaki yarıyı doldurur; kat yerinin üstüne bir şey
 *   düşmez. Denetimler alt yarının tamamını alır, kendilerini nasıl dizeceklerine kendileri karar verir.
 * - **Kitap gibi.** İçerik kat yerinin başında, denetimler öbür yanında.
 * - **Panellere söylenen.** İki parça da `TabletopScope` içinde kurulur: `arrangement` `Flat`, `Tabletop` ya da
 *   `Book`'tur. Denetimler masada daha büyük çizilmeyi seçebilir.
 * - **Kendi yerine bakar.** Kat yeri düzenin kendi yerini kesmiyorsa düzen düz davranır.
 * - **Durum korunur.** Duruş değişince iki parça kompozisyonda yerinde kalır, bir anda ve hareketsiz: video
 *   kaldığı yerden sürer.
 * - **Her parça bir pencere.** Parçanın içindeki her şey parçanın yerini pencere olarak okur.
 * - **Okuma yönü.** Sağdan sola bir dilde kitap gibi tutulunca içerik kat yerinin sağındadır.
 */
@DemoPage(
    DemoComponent.AdaptiveTabletop,
    api = ["PantrixTabletopLayout", "TabletopScope", "TabletopArrangement", "TabletopControls"]
)
internal object AdaptiveTabletopDemo

/**
 * Bir video ve oynatıcısı. Düzken düğmeler videonun altında, kendi yüksekliklerinde durur.
 *
 * Karttaki pencere seçicisinden "Masa"yı seç: video kat yerinin üstüne, düğmeler altına geçer ve alt yarıyı alır;
 * orada `arrangement == Tabletop` olduğu için düğmeler büyür ve videonun adı da yazılır. Oynat'a bas ve pencereyi
 * değiştir: video kaldığı yerden sürer, iki parça da kompozisyondan çıkmaz.
 *
 * Masa duruşunda kat yeri 841dp'lik pencerenin ortasındadır: örnek orada pencere kadar uzundur ki kat yeri onu
 * kessin. Bir ekranda düzen zaten `Modifier.fillMaxSize()` ile bütün pencereyi alır.
 */
@DemoExample(DemoComponent.AdaptiveTabletop, "Video oynatıcı", windowed = true, folds = true)
@Composable
internal fun AdaptiveTabletopPlayer() {
    var playing by remember { mutableStateOf(false) }
    var position by remember { mutableFloatStateOf(VIDEO_START) }
    Playing(playing) { position = (position + VIDEO_STEP) % 1f }
    PantrixTabletopLayout(
        content = { VideoPane(playing = playing, position = position, tagKey = "player") },
        controls = {
            PlayerControls(
                playing = playing,
                position = position,
                onPlay = { playing = !playing },
                // Masada alt yarının tamamı denetimlerindir: düğmeler büyür, videonun adı da yazılır.
                large = arrangement == TabletopArrangement.Tabletop,
                tagKey = "player"
            )
        },
        modifier = Modifier.fillMaxWidth().height(tabletopExampleHeight()),
        tagKey = "player"
    )
}

/**
 * Aynı oynatıcı, `flatControls = TabletopControls.Overlay` ile: düzken video bütün yeri alır, düğmeler onun altına,
 * üstüne biner. Masada yine kat yerinin altına geçerler. Düğmeler videonun üstündeyken (`arrangement == Flat`)
 * okunabilsinler diye yarı saydam koyu bir zemin çizerler.
 */
@DemoExample(DemoComponent.AdaptiveTabletop, "Denetimler videonun üstünde", windowed = true, folds = true)
@Composable
internal fun AdaptiveTabletopOverlay() {
    var playing by remember { mutableStateOf(false) }
    var position by remember { mutableFloatStateOf(VIDEO_START) }
    Playing(playing) { position = (position + VIDEO_STEP) % 1f }
    PantrixTabletopLayout(
        content = { VideoPane(playing = playing, position = position, tagKey = "overlay") },
        controls = {
            val onVideo = arrangement == TabletopArrangement.Flat
            Box(modifier = if (onVideo) Modifier.background(SCRIM_ON_VIDEO) else Modifier) {
                PlayerControls(
                    playing = playing,
                    position = position,
                    onPlay = { playing = !playing },
                    large = arrangement == TabletopArrangement.Tabletop,
                    onVideo = onVideo,
                    tagKey = "overlay"
                )
            }
        },
        modifier = Modifier.fillMaxWidth().height(tabletopExampleHeight()),
        flatControls = TabletopControls.Overlay,
        tagKey = "overlay"
    )
}

/**
 * Görüntülü bir görüşme: kişiler üstte, düğmeler altta. Mikrofon ve kameranın durumu örnekte tutulur; kişilerin
 * kutuları onu okur.
 *
 * "Masa"da kişiler kat yerinin üstünde kalır, düğmeler altta yan yana büyür: telefon masada dururken eller oradadır.
 */
@DemoExample(DemoComponent.AdaptiveTabletop, "Görüntülü görüşme", windowed = true, folds = true)
@Composable
internal fun AdaptiveTabletopCall() {
    var muted by remember { mutableStateOf(false) }
    var cameraOff by remember { mutableStateOf(false) }
    PantrixTabletopLayout(
        content = { CallPeople(muted = muted, cameraOff = cameraOff) },
        controls = {
            val size = if (arrangement == TabletopArrangement.Tabletop) ButtonSize.Large else ButtonSize.Medium
            Row(
                modifier = Modifier.fillMaxWidth().padding(PantrixTheme.spacing.md),
                horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PantrixButton(
                    text = if (muted) "Sesi aç" else "Sessize al",
                    onClick = { muted = !muted },
                    variant = ButtonVariant.Outline,
                    size = size,
                    tagKey = "call_mute"
                )
                PantrixButton(
                    text = if (cameraOff) "Kamerayı aç" else "Kamerayı kapat",
                    onClick = { cameraOff = !cameraOff },
                    variant = ButtonVariant.Outline,
                    size = size,
                    tagKey = "call_camera"
                )
                PantrixButton(text = "Bitir", onClick = {}, size = size, tagKey = "call_end")
            }
        },
        modifier = Modifier.fillMaxWidth().height(tabletopExampleHeight()),
        tagKey = "call"
    )
}

/**
 * Her parça kendi ölçüsünü ve pencere sınıfını yazar. "Kitap"ta 841dp'lik pencere kat yerinde ikiye ayrılır: içerik
 * solda, denetimler sağda. "Masa"da içerik kat yerinin üstünde, denetimler altında; ikisi de 701dp genişliğindedir.
 * Düz bir pencerede denetimler kendi yüksekliğindedir.
 */
@DemoExample(
    DemoComponent.AdaptiveTabletop,
    "Katlanan cihazda: parçalar ölçülerini yazar",
    windowed = true,
    folds = true
)
@Composable
internal fun AdaptiveTabletopMeasured() {
    // İki parça da bir `TabletopScope` içinde kurulur: `arrangement` düzenin şu anki hâlini söyler.
    val controls: @Composable TabletopScope.() -> Unit = {
        MeasuredPart(name = "Denetimler", tall = false, tagKey = "measured_controls")
    }
    PantrixTabletopLayout(
        content = { MeasuredPart(name = "İçerik", tall = true, tagKey = "measured_content") },
        controls = controls,
        modifier = Modifier.fillMaxWidth().height(tabletopExampleHeight()),
        tagKey = "measured"
    )
}

/**
 * Bir örneğin yüksekliği: masaya konmuş bir katlanabilirde kat yeri pencerenin ortasındadır, örnek pencere kadar
 * uzun olur ki kat yeri onu kessin; başka her yerde sabit.
 */
@Composable
private fun tabletopExampleHeight(): Dp {
    val window = PantrixTheme.window
    return if (window.posture.isTabletop) window.size.height else TABLETOP_EXAMPLE_HEIGHT
}

/** Oynarken her adımda [step]'i çağırır: videonun yeri ilerler. */
@Composable
private fun Playing(
    playing: Boolean,
    step: () -> Unit
) {
    LaunchedEffect(playing) {
        while (playing) {
            delay(VIDEO_TICK_MILLIS)
            step()
        }
    }
}

/** Videonun yerine çizilen koyu bir yüzey: ortasında videonun dakikası, duraklatılmışken üstünde bir oynat işareti. */
@Composable
private fun VideoPane(
    playing: Boolean,
    position: Float,
    tagKey: String
) {
    Box(modifier = Modifier.fillMaxSize().background(VIDEO_GROUND), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (!playing) PantrixIcon(PantrixIcons.Play, contentDescription = null, size = 48.dp, tint = Color.White)
            PantrixText(text = timeOf(position), color = Color.White, tagKey = "${tagKey}_time")
        }
    }
}

/**
 * Oynatıcının denetimleri: videonun ilerleyişi ve düğmeler. [large] iken düğmeler büyür ve videonun adı da yazılır;
 * [onVideo] iken videonun üstünde açık renkle çizilir.
 */
@Composable
private fun PlayerControls(
    playing: Boolean,
    position: Float,
    onPlay: () -> Unit,
    large: Boolean,
    tagKey: String,
    onVideo: Boolean = false
) {
    val spacing = PantrixTheme.spacing
    val ink = if (onVideo) Color.White else PantrixTheme.colors.textPrimary
    Column(
        modifier = Modifier.fillMaxWidth().padding(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.sm, Alignment.CenterVertically)
    ) {
        if (large) PantrixText(text = "Boğaz'da bir gün", style = PantrixTheme.typography.headline, color = ink)
        Progress(position = position, ink = ink)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val size = if (large) ButtonSize.Large else ButtonSize.Medium
            PantrixIconButton(
                imageVector = PantrixIcons.ChevronBack,
                contentDescription = "Geri sar",
                onClick = {},
                size = size,
                tagKey = "${tagKey}_back"
            )
            PantrixIconButton(
                imageVector = if (playing) PantrixIcons.Pause else PantrixIcons.Play,
                contentDescription = if (playing) "Duraklat" else "Oynat",
                onClick = onPlay,
                variant = ButtonVariant.Solid,
                size = size,
                tagKey = "${tagKey}_play"
            )
            PantrixIconButton(
                imageVector = PantrixIcons.ChevronForward,
                contentDescription = "İleri sar",
                onClick = {},
                size = size,
                tagKey = "${tagKey}_forward"
            )
        }
    }
}

/** Videonun ilerleyişi: bir çizgi, geçilen yeri dolu, ve sağında dakika. */
@Composable
private fun Progress(
    position: Float,
    ink: Color
) {
    val primary = PantrixTheme.colors.primary.color
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(PROGRESS_HEIGHT)
                .drawBehind {
                    val corner = CornerRadius(size.height / 2)
                    drawRoundRect(color = ink.copy(alpha = TRACK_ALPHA), cornerRadius = corner)
                    val played = Size(size.width * position, size.height)
                    drawRoundRect(color = primary, size = played, cornerRadius = corner)
                }
        )
        // Dakikalar soldan sağa yazılır, sağdan sola bir dilde de.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            PantrixText(
                text = "${timeOf(position)} / ${timeOf(1f)}",
                style = PantrixTheme.typography.footnote,
                color = ink
            )
        }
    }
}

/** Görüşmedeki kişiler: her biri bir kutuda, kamerası kapalıysa baş harfleriyle. */
@Composable
private fun CallPeople(
    muted: Boolean,
    cameraOff: Boolean
) {
    Row(
        modifier = Modifier.fillMaxSize().padding(PantrixTheme.spacing.md),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        CALL_PEOPLE.forEachIndexed { index, person ->
            val you = index == 0
            PersonTile(
                name = if (you) "Sen" else person.first,
                initials = person.second,
                note = if (you && muted) "Sessizde" else null,
                camera = !(you && cameraOff),
                modifier = Modifier.weight(1f).fillMaxSize()
            )
        }
    }
}

/** Görüşmedeki bir kişinin kutusu. */
@Composable
private fun PersonTile(
    name: String,
    initials: String,
    note: String?,
    camera: Boolean,
    modifier: Modifier
) {
    PantrixSurface(
        modifier = modifier,
        color = if (camera) VIDEO_GROUND else PantrixTheme.colors.neutral.container
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)
        ) {
            PantrixAvatar(contentDescription = null, initials = initials)
            PantrixText(text = name, color = if (camera) Color.White else Color.Unspecified)
            if (note != null) {
                PantrixText(
                    text = note,
                    style = PantrixTheme.typography.footnote,
                    color = if (camera) Color.White else PantrixTheme.colors.textSecondary
                )
            }
        }
    }
}

/** Bir parçanın zemini ve ortasında adı, ölçüsü ve pencere sınıfı; [tall] değilse kendi yüksekliğinde. */
@Composable
private fun MeasuredPart(
    name: String,
    tall: Boolean,
    tagKey: String
) {
    var size by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current
    val words = with(density) { "${size.width.toDp().value.roundToInt()} × ${size.height.toDp().value.roundToInt()}" }
    val room = if (tall) Modifier.fillMaxSize() else Modifier.fillMaxWidth()
    PartSurface(modifier = room.onSizeChanged { size = it }) {
        // Ölçüler soldan sağa yazılır: sağdan sola bir paragrafta genişlik ile yükseklik yer değiştirmiş okunurdu.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            PantrixText(
                // Parça kendi penceresidir: sınıfı parçanın genişliğine göredir.
                text = "$name: $words dp · ${PantrixTheme.window.widthClass.name}",
                modifier = Modifier.align(Alignment.Center).padding(PantrixTheme.spacing.lg),
                style = PantrixTheme.typography.footnote,
                color = PantrixTheme.colors.textSecondary,
                tagKey = tagKey
            )
        }
    }
}

/** Bir parçanın zemini: çerçeveli bir yüzey. */
@Composable
private fun PartSurface(
    modifier: Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    PantrixSurface(modifier = modifier, border = PantrixTheme.colors.border) { content() }
}

/** Videonun [position] payındaki dakikası, dört dakikalık bir videoda: `1:24`. */
private fun timeOf(position: Float): String {
    val seconds = (position * VIDEO_SECONDS).roundToInt()
    return "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
}

private val CALL_PEOPLE = listOf("Sen" to "SN", "Deniz Aksoy" to "DA", "Can Öztürk" to "CÖ")

/** Videonun zemini ve üstündeki denetimlerin yarı saydam zemini. */
private val VIDEO_GROUND = Color(0xFF1E2A3A)
private val SCRIM_ON_VIDEO = Color(0x99000000)

/** İlerleme çizgisinin kalınlığı ve geçilmeyen yerinin saydamlığı. */
private val PROGRESS_HEIGHT = 4.dp
private const val TRACK_ALPHA = 0.3f

/** Videonun uzunluğu, başladığı yer ve her adımda ne kadar ilerlediği. */
private const val VIDEO_SECONDS = 240
private const val VIDEO_START = 0.35f
private const val VIDEO_STEP = 0.004f
private const val VIDEO_TICK_MILLIS = 250L

private val TABLETOP_EXAMPLE_HEIGHT = 420.dp

package com.pantrixui.android.components.overlay.inspector

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.unit.dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.sheet.PantrixSheet
import com.pantrixui.android.foundation.diagnostics.PantrixFinding
import com.pantrixui.android.foundation.diagnostics.PantrixFindings
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.derivedTagKey
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Shows over an app what its theme's diagnostics have found: a button with the number of findings, and on its press a
 * sheet that lists them, each with its check, where it was found and what puts it right. A finding chosen in the list
 * is outlined where its node stands, until the screen is next pressed. While nothing has been found, nothing is shown.
 *
 * It holds the app's screen: [content] is laid out as it would be without it, and gets every press, the one that takes
 * an outline away among them. A release build leaves it out, as it leaves the diagnostics off.
 *
 * @param findings what the theme's diagnostics have found: the `diagnostics` of the theme around [content].
 * @param modifier applied to the box that holds [content] and the inspector over it.
 * @param alignment where the button stands over [content].
 * @param tagKey a locale-independent key for automation: the inspector's tag is `DiagnosticsInspector_<tagKey>`, and
 *   its button's, its list's and its findings' are made from the key.
 * @param content the app's screen.
 */
@PantrixComponent(
    name = "DiagnosticsInspector",
    category = "overlay",
    description = "What a theme's diagnostics have found, shown over the app: a button with their number, a list of " +
        "them, and an outline around the node of the one chosen.",
    keywords = ["debug overlay", "accessibility checker", "findings list", "dev tools", "audit"]
)
@PantrixExample(
    title = "Over the screen of a debug build",
    code = """
val findings = remember { PantrixFindings(then = PantrixDiagnostics.Log) }
PantrixTheme(diagnostics = if (BuildConfig.DEBUG) findings else PantrixDiagnostics.Off) {
    if (BuildConfig.DEBUG) PantrixDiagnosticsInspector(findings) { App() } else App()
}
"""
)
@PantrixExample(
    title = "Its button at the top, beside a bar's actions",
    code = """
PantrixDiagnosticsInspector(findings, alignment = Alignment.TopEnd, tagKey = "inspector") {
    Screen()
}
"""
)
@Composable
public fun PantrixDiagnosticsInspector(
    findings: PantrixFindings,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.BottomEnd,
    tagKey: String? = null,
    content: @Composable () -> Unit
) {
    val key = tagKey ?: INSPECTOR
    val tag = rememberPantrixTestTag("DiagnosticsInspector", tagKey = tagKey)
    var listed by remember { mutableStateOf(false) }
    // Where the chosen finding's node stood when it was chosen, in the window: outlined until the next press.
    var outlined by remember { mutableStateOf<Rect?>(null) }
    val place = remember { BoxPlace() }
    val count = findings.all.size

    Box(
        modifier = modifier
            .pantrixTestTag(tag)
            .outline(
                place = place,
                outlined = { outlined },
                color = PantrixTheme.colors.danger.color,
                onPress = { outlined = null }
            )
    ) {
        content()
        if (count > 0) FindingsButton(count, alignment, tagKey = key, onClick = { listed = true })
        PantrixSheet(
            visible = listed,
            onDismissRequest = { listed = false },
            title = PantrixTheme.strings.diagnostics,
            tagKey = derivedTagKey(key, "list")
        ) {
            FindingList(
                findings = findings,
                tagKey = key,
                onShow = { bounds ->
                    outlined = bounds
                    listed = false
                },
                onClear = {
                    outlined = null
                    listed = false
                }
            )
        }
    }
}

/**
 * Draws a line around [outlined] over what the box holds, where the box is placed in [place], and tells [onPress] of
 * every press ahead of what the box holds, which still gets it: the outline goes with whatever is pressed.
 */
private fun Modifier.outline(
    place: BoxPlace,
    outlined: () -> Rect?,
    color: Color,
    onPress: () -> Unit
): Modifier = onPlaced { place.coordinates = it }
    .pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            onPress()
        }
    }
    .drawWithContent {
        drawContent()
        val box = outlined()
        val coordinates = place.coordinates?.takeIf { it.isAttached }
        if (box != null && coordinates != null) {
            drawRect(
                color = color,
                topLeft = coordinates.windowToLocal(box.topLeft),
                size = box.size,
                style = Stroke(OUTLINE_WIDTH.toPx())
            )
        }
    }

/** The button with the number of findings, at [alignment] over the screen: its press opens their list. */
@Composable
private fun BoxScope.FindingsButton(
    count: Int,
    alignment: Alignment,
    tagKey: String,
    onClick: () -> Unit
) {
    val strings = PantrixTheme.strings
    val danger = PantrixTheme.colors.danger
    PantrixButton(
        text = strings.number(count),
        onClick = onClick,
        modifier = Modifier.align(alignment).padding(PantrixTheme.spacing.md),
        size = ButtonSize.Small,
        leadingIcon = { PantrixIcon(imageVector = PantrixIcons.Warning, contentDescription = null) },
        colors = ButtonColors(container = danger.color, content = danger.onColor),
        contentDescription = strings.findingCount(count),
        tagKey = derivedTagKey(tagKey, "findings")
    )
}

/**
 * The inspector's list: a card for each finding, and under them the button that clears them all. A card pressed gives
 * [onShow] where its finding's node is at that moment.
 */
@Composable
private fun FindingList(
    findings: PantrixFindings,
    tagKey: String,
    onShow: (Rect?) -> Unit,
    onClear: () -> Unit
) {
    // The content spans a sheet's width: what stands in it keeps its own room at the sides, as the sheet's title does.
    Column(
        modifier = Modifier.padding(horizontal = PantrixTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        findings.all.forEachIndexed { index, finding ->
            val shown = findings.boundsOf(finding) != null
            FindingCard(finding, shown = shown, tagKey = derivedTagKey(tagKey, "finding_${index + 1}")) {
                onShow(findings.boundsOf(finding))
            }
        }
        PantrixButton(
            text = PantrixTheme.strings.clear,
            onClick = {
                findings.clear()
                onClear()
            },
            variant = ButtonVariant.Outline,
            fullWidth = true,
            tagKey = derivedTagKey(tagKey, "clear")
        )
    }
}

/**
 * One finding in the inspector's list: its check, the component and the tag it was found at, and what puts it right.
 * Pressed, it shows where it is; one whose node is gone, or that has none, says that it is not on the screen.
 */
@Composable
private fun FindingCard(
    finding: PantrixFinding,
    shown: Boolean,
    tagKey: String,
    onShow: () -> Unit
) {
    val typography = PantrixTheme.typography
    val quiet = PantrixTheme.colors.textSecondary
    val where = listOfNotNull(finding.component, finding.testTag, finding.screen)
    PantrixCard(
        modifier = Modifier.fillMaxWidth(),
        variant = CardVariant.Outlined,
        onClick = onShow,
        enabled = shown,
        tagKey = tagKey
    ) {
        PantrixText(text = finding.check.name, style = typography.callout)
        if (where.isNotEmpty()) {
            PantrixText(text = where.joinToString(SEPARATOR), style = typography.footnote, color = quiet)
        }
        PantrixText(text = finding.message, style = typography.body)
        if (!shown) PantrixText(text = PantrixTheme.strings.notOnScreen, style = typography.footnote, color = quiet)
    }
}

/** Where the inspector's box is in its window, which an outline is drawn by: kept as it is placed, read as drawn. */
private class BoxPlace {
    var coordinates: LayoutCoordinates? = null
}

/** The key of an inspector given none, which its parts' keys are made from. */
private const val INSPECTOR = "inspector"

/** What stands between the component, the tag and the screen of a finding. */
private const val SEPARATOR = " · "

/** How thick the line around the chosen finding's node is. */
private val OUTLINE_WIDTH = 2.dp

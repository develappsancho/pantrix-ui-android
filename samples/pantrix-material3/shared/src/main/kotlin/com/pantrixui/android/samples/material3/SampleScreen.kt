package com.pantrixui.android.samples.material3

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.components.elements.chip.PantrixChip
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.material3.MaterialContentFromPantrix
import com.pantrixui.android.material3.PantrixContentFromMaterial

/**
 * The sample's screen: the theme's controls, and beside them, or under them in a narrow window, the same form twice,
 * once in Material's components and once in Pantrix's. Each ends with the other system's text on its own fill.
 *
 * @param source the theme the app is written in.
 * @param onSourceChange what the theme's control asks for.
 * @param dark whether the theme is the dark one.
 * @param onDarkChange what the dark's switch asks for.
 */
@Composable
fun SampleScreen(
    source: ThemeSource,
    onSourceChange: (ThemeSource) -> Unit,
    dark: Boolean,
    onDarkChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = PantrixTheme.spacing
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(spacing.xl),
            verticalArrangement = Arrangement.spacedBy(spacing.xl)
        ) {
            Controls(source, onSourceChange, dark, onDarkChange)
            if (PantrixTheme.window.widthClass == WindowWidthClass.Compact) {
                MaterialForm(Modifier.fillMaxWidth())
                PantrixForm(Modifier.fillMaxWidth())
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.xl)) {
                    MaterialForm(Modifier.weight(1f))
                    PantrixForm(Modifier.weight(1f))
                }
            }
        }
    }
}

/** The theme the app is written in, and the dark: Pantrix's controls, which take whichever theme it is. */
@Composable
private fun Controls(
    source: ThemeSource,
    onSourceChange: (ThemeSource) -> Unit,
    dark: Boolean,
    onDarkChange: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
        PantrixText(
            text = "One theme, two systems",
            style = PantrixTheme.typography.headline,
            role = TextRole.Heading(level = 1)
        )
        PantrixSegmentButton(options = SOURCES, selected = source, onSelect = onSourceChange, tagKey = "source")
        PantrixSwitchButton(checked = dark, onCheckedChange = onDarkChange, label = "Dark", tagKey = "dark")
    }
}

/** The form in Material's components, with a Pantrix text on a Material container at its end. */
@Composable
private fun MaterialForm(modifier: Modifier = Modifier) {
    val spacing = PantrixTheme.spacing
    var notify by remember { mutableStateOf(true) }
    var agree by remember { mutableStateOf(false) }
    var express by remember { mutableStateOf(false) }
    var volume by remember { mutableFloatStateOf(VOLUME) }
    var name by remember { mutableStateOf("") }
    ElevatedCard(modifier = modifier) {
        Column(modifier = Modifier.padding(spacing.lg), verticalArrangement = Arrangement.spacedBy(spacing.md)) {
            Text(text = "Material", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Material 3's own components",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                Button(onClick = {}) { Text("Save") }
                OutlinedButton(onClick = {}) { Text("Cancel") }
                FilledTonalButton(onClick = {}) { Text("Share") }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.md)) {
                Switch(checked = notify, onCheckedChange = { notify = it })
                Text("Notifications")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = agree, onCheckedChange = { agree = it })
                Text("I agree")
            }
            Slider(value = volume, onValueChange = { volume = it })
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth()
            )
            FilterChip(selected = express, onClick = { express = !express }, label = { Text("Express") })
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.medium
            ) {
                PantrixContentFromMaterial {
                    PantrixText(text = "A Pantrix text on Material's container", modifier = Modifier.padding(spacing.md))
                }
            }
        }
    }
}

/** The same form in Pantrix's components, with a Material text on a Pantrix fill at its end. */
@Composable
private fun PantrixForm(modifier: Modifier = Modifier) {
    val spacing = PantrixTheme.spacing
    val colors = PantrixTheme.colors
    var notify by remember { mutableStateOf(true) }
    var agree by remember { mutableStateOf(false) }
    var express by remember { mutableStateOf(false) }
    val name = rememberTextFieldState()
    PantrixCard(modifier = modifier, variant = CardVariant.Elevated) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
            PantrixText(text = "Pantrix", style = PantrixTheme.typography.title, role = TextRole.Heading(level = 2))
            PantrixText(
                text = "Pantrix's own components",
                style = PantrixTheme.typography.footnote,
                color = colors.textSecondary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                PantrixButton(text = "Save", onClick = {}, tagKey = "save")
                PantrixButton(text = "Cancel", onClick = {}, variant = ButtonVariant.Outline, tagKey = "cancel")
                PantrixButton(text = "Share", onClick = {}, variant = ButtonVariant.Soft, tagKey = "share")
            }
            PantrixSwitchButton(
                checked = notify,
                onCheckedChange = { notify = it },
                label = "Notifications",
                tagKey = "notify"
            )
            PantrixCheckbox(checked = agree, onCheckedChange = { agree = it }, label = "I agree", tagKey = "agree")
            PantrixTextField(state = name, label = "Name", modifier = Modifier.fillMaxWidth(), tagKey = "name")
            PantrixChip(label = "Express", selected = express, onSelectedChange = { express = it }, tagKey = "express")
            PantrixSurface(
                modifier = Modifier.fillMaxWidth(),
                color = colors.primary.color,
                contentColor = colors.primary.onColor,
                shape = PantrixTheme.shapes.md
            ) {
                MaterialContentFromPantrix {
                    Text(text = "A Material text on Pantrix's fill", modifier = Modifier.padding(spacing.md))
                }
            }
        }
    }
}

/** The two themes the app can be written in, as the theme's control names them. */
private val SOURCES = listOf(
    SegmentOption(value = ThemeSource.Material, label = "Material theme", tagKey = "material"),
    SegmentOption(value = ThemeSource.Pantrix, label = "Pantrix theme", tagKey = "pantrix")
)

/** Where the slider starts. */
private const val VOLUME = 0.6f

package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.iconsize.PantrixIconSizes

/** This icon size on Pantrix's own scale, the one every test's theme has: what a preset's step is drawn at. */
internal val IconSizeSpec.onOwnScale: Dp
    get() = resolve(PantrixIconSizes())

package com.pantrixui.android.testing

import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.platform.PantrixHaptics

/**
 * Haptics that keep the feedback the screen's components play, in order, and play none on the device: what a test
 * reads to see that a long press or a choice was felt. [PantrixTestTheme] gives them to the screen as its `haptics`.
 */
public class RecordingHaptics : PantrixHaptics {
    private val kept = mutableListOf<HapticType>()

    /** Every feedback played since these were made or last cleared, in order: a copy, which later ones leave alone. */
    public val played: List<HapticType>
        get() = kept.toList()

    /** Forgets every feedback played so far. */
    public fun clear() {
        kept.clear()
    }

    override fun perform(type: HapticType) {
        kept += type
    }
}

package com.pantrixui.android.foundation.primitives

import androidx.compose.ui.Modifier

/** This modifier with [block] applied when [condition] holds, and unchanged otherwise: a link a chain may skip. */
public inline fun Modifier.thenIf(
    condition: Boolean,
    block: Modifier.() -> Modifier
): Modifier {
    return if (condition) block() else this
}

/** This modifier with [ifTrue] applied when [condition] holds, and with [ifFalse] otherwise. */
public fun Modifier.thenIfElse(
    condition: Boolean,
    ifTrue: Modifier.() -> Modifier,
    ifFalse: Modifier.() -> Modifier
): Modifier {
    return if (condition) ifTrue() else ifFalse()
}

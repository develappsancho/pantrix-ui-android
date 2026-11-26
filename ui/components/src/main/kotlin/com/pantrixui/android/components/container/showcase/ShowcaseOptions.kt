package com.pantrixui.android.components.container.showcase

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope

/** Which side of a [PantrixShowcaseScaffold] its showcase stands on, beside the form. */
public enum class ShowcaseSide {
    /** At the start: on the left, and on the right where the language is read from right to left. */
    Start,

    /** At the end: on the right, and on the left where the language is read from right to left. */
    End
}

/** Whether a [PantrixShowcaseScaffold] stands as a card on a backdrop in a wide window, or reaches its edges. */
public enum class ShowcaseFrame {
    /**
     * A card in the middle of the backdrop from the Large class on, no wider and no taller than its style says;
     * narrower, it reaches the window's edges.
     */
    Adaptive,

    /** It reaches the window's edges at every width. */
    Edge
}

/** How the form side of a [PantrixShowcaseScaffold] lays its header, its form and its footer out, top to bottom. */
public enum class ShowcaseFormLayout {
    /** The header, the form and the footer together, as one block in the middle of the side's height. */
    Centered,

    /** The header at the top, the form in the middle and the footer at the foot. */
    Spread
}

/** What a [PantrixShowcaseScaffold] lays over its showcase's background so that what is written on it reads. */
public enum class ShowcaseScrim {
    /** Nothing: the showcase's background is shown as it is. */
    None,

    /** A shade that deepens towards the foot, under a line written at the bottom of a picture. */
    Bottom,

    /** A shade over the whole background, under what is written anywhere on a picture. */
    Full
}

/**
 * Where the form side of a [PantrixShowcaseScaffold] lays out its header, its form and its footer, each in a column.
 */
public interface ShowcaseScaffoldScope : ColumnScope {
    /** Whether the showcase is shown beside the form now. */
    public val showcaseShown: Boolean
}

/**
 * Where a bar of the form side of a [PantrixShowcaseScaffold] lays out what it holds: a row across the side, its parts
 * a little apart and together in its middle; a part with a weight pushes the others to the ends.
 */
public interface ShowcaseBarScope : RowScope {
    /**
     * Whether the showcase is shown beside the form now. A logo or a line the showcase carries in a wide window goes
     * in a bar when it is not: the logo at the top bar's start, the copyright in the bottom bar.
     */
    public val showcaseShown: Boolean
}

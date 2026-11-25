package com.pantrixui.android.foundation.icons

import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Only the icons that point back or forward flip in right-to-left layouts. A wrong mirror is invisible to anyone not
 * reading Arabic or Hebrew, so it is held here rather than left for someone to see.
 */
class PantrixIconsTest {
    private val icons = with(PantrixIcons) {
        listOf(
            Check,
            Close,
            ChevronDown,
            ChevronForward,
            ChevronBack,
            FirstPage,
            LastPage,
            ArrowBack,
            ArrowForward,
            Calendar,
            Clock,
            Refresh,
            ZoomOut,
            ZoomIn,
            FitScreen,
            MoreHorizontal,
            Minus,
            Menu,
            Plus,
            Info,
            Success,
            Warning,
            Error,
            Inbox,
            Star,
            Folder,
            Person,
            Search,
            Download,
            Upload,
            File,
            Copy,
            Eye,
            EyeOff,
            Pause,
            Play,
            Image,
            ExternalLink,
            ChevronUp,
            Code,
            Settings,
            Sun,
            Moon,
            Clipboard,
            History,
            Delete,
            Share
        )
    }

    @Test
    fun only_the_icons_that_point_back_or_forward_mirror_in_rtl() {
        assertEquals(
            setOf("ChevronForward", "ChevronBack", "FirstPage", "LastPage", "ArrowBack", "ArrowForward"),
            icons.filter { it.autoMirror }.map { it.name }.toSet()
        )
    }
}

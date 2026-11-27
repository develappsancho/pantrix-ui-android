package com.pantrixui.android.samples.analytics

/** What the user said of analytics: nothing is collected until they say yes. */
enum class Consent {
    /** Not asked yet: nothing is collected. */
    Unknown,

    /** Yes: the screen's events are collected and sent. */
    Granted,

    /** No: nothing is collected, and what waited was dropped when they said it. */
    Denied
}

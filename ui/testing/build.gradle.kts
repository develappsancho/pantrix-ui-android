plugins {
    alias(libs.plugins.pantrix.android.library)
    alias(libs.plugins.pantrix.android.compose)
    alias(libs.plugins.pantrix.codequality)
    alias(libs.plugins.pantrix.parity)
}

description = "Pantrix UI's helpers for an Android app's tests: finding by tag, a test theme, doubles of the services."

dependencies {
    api(projects.ui.foundation)
}

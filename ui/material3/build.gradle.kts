plugins {
    alias(libs.plugins.pantrix.android.library)
    alias(libs.plugins.pantrix.android.compose)
    alias(libs.plugins.pantrix.codequality)
    alias(libs.plugins.pantrix.parity)
}

description = "The bridge between Pantrix UI's theme and Material 3's on Android, both ways."

dependencies {
    api(projects.ui.foundation)
}

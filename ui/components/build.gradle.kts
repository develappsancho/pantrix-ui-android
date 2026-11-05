plugins {
    alias(libs.plugins.pantrix.android.library)
    alias(libs.plugins.pantrix.android.compose)
    alias(libs.plugins.pantrix.codequality)
    alias(libs.plugins.pantrix.parity)
}

description = "Pantrix UI's components for Android, on Google's Compose."

dependencies {
    api(projects.ui.foundation)
    api(projects.ui.annotations)
}

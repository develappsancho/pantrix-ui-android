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
    // Each component's previews, beside its file: what Android Studio draws, and what the previews' test draws.
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(projects.ui.testing)
}

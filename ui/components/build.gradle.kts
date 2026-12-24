plugins {
    alias(libs.plugins.pantrix.android.library)
    alias(libs.plugins.pantrix.android.compose)
    alias(libs.plugins.pantrix.codequality)
    alias(libs.plugins.pantrix.parity)
    alias(libs.plugins.pantrix.publish)
}

description = "Pantrix UI's components for Android, on Google's Compose."

dependencies {
    api(projects.ui.foundation)
    api(projects.ui.annotations)
    // The icons a modal window shows in the system bars, below the API level that has their controller.
    implementation(libs.androidx.core)
    // The back a scaffold's pane and sheet take, Escape and the system's back gesture with it.
    implementation(libs.androidx.navigationevent.compose)
    // Each component's previews, beside its file: what Android Studio draws, and what the previews' test draws.
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(projects.ui.testing)
    // A dialog's window is a ComponentDialog, whose back the tests press.
    testImplementation(libs.androidx.activity)
}

// The bridge between Pantrix's theme and Material 3's: a Material app's theme drives Pantrix's components, and a
// Pantrix app's theme drives Material's. The one module that may use Material: no other library module depends on it.
plugins {
    alias(libs.plugins.pantrix.android.library)
    alias(libs.plugins.pantrix.android.compose)
    alias(libs.plugins.pantrix.codequality)
    alias(libs.plugins.pantrix.parity)
    alias(libs.plugins.pantrix.publish)
}

description = "The bridge between Pantrix UI's theme and Material 3's on Android, both ways."

dependencies {
    // Both themes are in the bridge's signatures: whoever calls it compiles against them.
    api(projects.ui.foundation)
    api(libs.androidx.compose.material3)
    // androidx.core, which the bars' icons are read with in a test: Compose brings it to an app already.
    testImplementation(libs.androidx.core)
}

// The Material 3 sample's shared code (samples/pantrix-material3/README.md): a Material screen and a Pantrix screen
// drawn from one theme, either one's, through the bridge (ui/material3), and their tests. Never published.
plugins {
    alias(libs.plugins.pantrix.android.sample)
    alias(libs.plugins.pantrix.lint)
    alias(libs.plugins.pantrix.demo.detekt)
}

android {
    namespace = "com.pantrixui.android.samples.material3.shared"
}

dependencies {
    implementation(projects.ui.foundation)
    implementation(projects.ui.components)
    // The bridge, and with it Material 3 at the version it is built against.
    implementation(projects.ui.material3)
    implementation(libs.androidx.compose.material3)

    testImplementation(projects.ui.testing)
}

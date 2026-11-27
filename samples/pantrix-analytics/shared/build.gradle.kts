// The analytics sample's shared code (samples/pantrix-analytics/README.md): the connector between Pantrix's events and
// an analytics product, its tracking plan, the screen and their tests. Never published: the sample's app and the demo's
// analytics page depend on it.
plugins {
    alias(libs.plugins.pantrix.android.sample)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.pantrix.lint)
    alias(libs.plugins.pantrix.demo.detekt)
}

android {
    namespace = "com.pantrixui.android.samples.analytics.shared"
}

dependencies {
    implementation(projects.ui.foundation)
    implementation(projects.ui.components)
    implementation(libs.kotlinx.coroutines.core)
    // A batch is written as the product would receive it.
    implementation(libs.kotlinx.serialization.json)
    // What waits is sent when the app goes into the background.
    implementation(libs.androidx.lifecycle.runtime.compose)

    testImplementation(projects.ui.testing)
}

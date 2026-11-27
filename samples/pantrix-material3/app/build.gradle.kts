// The Material 3 sample's app (samples/pantrix-material3/README.md).
plugins {
    alias(libs.plugins.pantrix.android.app)
    alias(libs.plugins.pantrix.lint)
    alias(libs.plugins.pantrix.demo.detekt)
}

android {
    namespace = "com.pantrixui.android.samples.material3"

    defaultConfig {
        applicationId = "com.pantrixui.android.samples.material3"
        versionCode = 1
        versionName = "1.0.0"
    }
}

dependencies {
    implementation(projects.samples.pantrixMaterial3.shared)
}

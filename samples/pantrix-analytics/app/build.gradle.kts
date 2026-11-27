// The analytics sample's app (samples/pantrix-analytics/README.md).
plugins {
    alias(libs.plugins.pantrix.android.app)
    alias(libs.plugins.pantrix.lint)
    alias(libs.plugins.pantrix.demo.detekt)
}

android {
    namespace = "com.pantrixui.android.samples.analytics"

    defaultConfig {
        applicationId = "com.pantrixui.android.samples.analytics"
        versionCode = 1
        versionName = "1.0.0"
    }
}

dependencies {
    implementation(projects.samples.pantrixAnalytics.shared)
}

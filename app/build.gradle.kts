plugins {
    alias(libs.plugins.pantrix.android.app)
    alias(libs.plugins.pantrix.demo.detekt)
    alias(libs.plugins.pantrix.lint)
}

android {
    namespace = "com.pantrixui.android.demo"

    defaultConfig {
        applicationId = "com.pantrixui.android.demo"
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        release {
            optimization {
                enable = true
            }
        }
    }
}

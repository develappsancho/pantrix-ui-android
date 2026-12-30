plugins {
    alias(libs.plugins.pantrix.android.library)
    alias(libs.plugins.pantrix.android.compose)
    alias(libs.plugins.pantrix.codequality)
    alias(libs.plugins.pantrix.parity)
    alias(libs.plugins.pantrix.publish)
    alias(libs.plugins.pantrix.parity.tokens)
}

description = "Pantrix UI's theme, tokens, adaptive window and platform services for Android, on Google's Compose."

dependencies {
    // Compose's foundation, which every component is drawn with, and its animation for the press and the motion.
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.animation.core)
    // A foldable's folds, for the window's posture: Jetpack WindowManager's FoldingFeature.
    implementation(libs.androidx.window)
    // An activity's results, which the file picker and the file saver open Android's windows with, and androidx.core,
    // which it brings: the system bars' icons and the keys nothing took, below the API levels that have them, and the
    // provider the share sheet lends an app's files through.
    implementation(libs.androidx.activity)
    // A fold without a foldable: the tests publish a layout of their own to WindowManager.
    testImplementation(libs.androidx.window.testing)
}

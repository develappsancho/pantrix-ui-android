plugins {
    alias(libs.plugins.pantrix.android.library)
    alias(libs.plugins.pantrix.android.compose)
    alias(libs.plugins.pantrix.codequality)
    alias(libs.plugins.pantrix.parity)
    alias(libs.plugins.pantrix.publish)
}

description = "Pantrix UI's helpers for an Android app's tests: finding by tag, a test theme, doubles of the services."

dependencies {
    // Components are named by their names alone, so that the module needs nothing of ui:components.
    api(projects.ui.foundation)
    // A helper takes and gives Compose's own test types, a SemanticsMatcher, a ComposeUiTest: whoever calls one compiles
    // against them, so the artifact is exported.
    api(libs.androidx.compose.ui.test)
    // Touch mode is the test process's to set, and not a window's.
    implementation(libs.androidx.test.monitor)
    // The activity a Compose test starts, declared for a library module's tests, which need no manifest of their own
    // then. An app module's tests run on the app's manifest: it names this artifact in debugImplementation itself.
    implementation(libs.androidx.compose.ui.test.manifest)
}

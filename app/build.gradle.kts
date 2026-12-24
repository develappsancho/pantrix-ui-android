import java.util.Properties

plugins {
    alias(libs.plugins.pantrix.android.app)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.pantrix.demo.detekt)
    alias(libs.plugins.pantrix.lint)
    // The pages' content is written from the sources: the examples' code and the library's signatures
    // (generateDemoCatalog).
    alias(libs.plugins.pantrix.demo.catalog)
    // The demo's Maestro flows on a device or an emulator: maestroTest.
    alias(libs.plugins.pantrix.demo.maestro)
}

// The key a release's demo is signed with: its place and its words are in local.properties, which git ignores. A build
// without them makes the release APK unsigned, and a release does not go out with one.
val signingKeys = Properties().apply {
    val local = providers.fileContents(rootProject.layout.projectDirectory.file("local.properties")).asText.orNull
    if (local != null) load(local.reader())
}

android {
    namespace = "com.pantrixui.android.demo"

    signingConfigs {
        if (signingKeys.getProperty("storeFile") != null) {
            create("release") {
                storeFile = rootProject.file(signingKeys.getProperty("storeFile"))
                storePassword = signingKeys.getProperty("storePassword")
                keyAlias = signingKeys.getProperty("keyAlias")
                keyPassword = signingKeys.getProperty("keyPassword")
            }
        }
    }

    defaultConfig {
        applicationId = "com.pantrixui.android.demo"
        // The scheme of the link that opens a page: pantrixui-android://page/<key> (DemoLinks, the manifest).
        manifestPlaceholders["demoLinkScheme"] = "pantrixui-android"
    }

    buildTypes {
        // The debug build is installed beside the release one: its id (.debug), its name (src/debug) and its links'
        // scheme are its own. Were both to listen to one scheme, the system would ask which of them opens a link, and
        // Maestro's flows would stop at the question.
        debug {
            applicationIdSuffix = ".debug"
            manifestPlaceholders["demoLinkScheme"] = "pantrixui-android-debug"
        }
        release {
            signingConfig = signingConfigs.findByName("release")
            optimization {
                enable = true
            }
        }
    }
}

dependencies {
    implementation(projects.ui.foundation)
    implementation(projects.ui.components)
    // The analytics connector's page runs the sample's connector (samples/pantrix-analytics). Neither the sample nor
    // the demo is published.
    implementation(projects.samples.pantrixAnalytics.shared)
    // Kept on purpose and used by nothing: no source of the demo imports anything of Material, as in Pantrix UI's
    // Compose Multiplatform demo.
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    // The pages are Navigation 3's destinations, and their back stack is saved as its keys' serial form.
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.kotlinx.serialization.core)
    // The back a page's own pane takes, with the system's back gesture as it goes.
    implementation(libs.androidx.navigationevent.compose)

    testImplementation(projects.ui.testing)
}

// A test reads files of the repository: MaestroFlowsTest the flows in app/maestro. When they change the tests run again,
// not from the cache.
tasks.withType<Test>().configureEach {
    inputs.dir(rootProject.layout.projectDirectory.dir("app/maestro"))
        .withPropertyName("maestroFlows")
        .withPathSensitivity(PathSensitivity.RELATIVE)
}

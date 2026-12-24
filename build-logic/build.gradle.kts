import org.gradle.initialization.DependenciesAccessors
import org.gradle.kotlin.dsl.support.serviceOf
import org.gradle.plugin.use.PluginDependency
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jmailen.gradle.kotlinter.tasks.ConfigurableKtLintTask

plugins {
    `kotlin-dsl`
    // This build's own sources are linted like every module's. A build cannot apply the convention plugins it builds,
    // so kotlinter is applied here by hand, with the settings KotlinterSetupPlugin gives the modules.
    alias(libs.plugins.kotlinter)
}

kotlinter {
    reporters = arrayOf("checkstyle", "html")
}

tasks.withType<ConfigurableKtLintTask>().configureEach {
    val buildDirSegment = "${File.separator}build${File.separator}"
    exclude { it.file.absolutePath.contains(buildDirSegment) }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_21
    }
}

fun marker(plugin: Provider<PluginDependency>): Provider<String> =
    plugin.map { "${it.pluginId}:${it.pluginId}.gradle.plugin:${it.version}" }

dependencies {
    // The version catalogue's accessors (`libs`), for the convention plugins' own code.
    gradle.serviceOf<DependenciesAccessors>().classes.asFiles.forEach {
        compileOnly(files(it.absolutePath))
    }

    implementation(marker(libs.plugins.androidLibrary))
    implementation(marker(libs.plugins.composeCompiler))
    implementation(marker(libs.plugins.kotlinter))
    implementation(marker(libs.plugins.detekt))
    implementation(marker(libs.plugins.roborazzi))
    implementation(marker(libs.plugins.kover))
    // The ABI dump's task compiles against the tools' API; the tools themselves run in a class loader of their own.
    compileOnly(libs.kotlin.abiToolsApi)

    // The parity check is reckoned by code of this build, which has tests of its own: ./gradlew :build-logic:test
    testImplementation(kotlin("test"))
}

gradlePlugin {
    plugins {
        register("pantrixAndroidLibrary") {
            id = "pantrix.android.library"
            implementationClass = "com.pantrixui.android.plugins.AndroidLibraryPlugin"
        }

        register("pantrixAndroidCompose") {
            id = "pantrix.android.compose"
            implementationClass = "com.pantrixui.android.plugins.AndroidComposePlugin"
        }

        register("pantrixAndroidSample") {
            id = "pantrix.android.sample"
            implementationClass = "com.pantrixui.android.plugins.AndroidSampleLibraryPlugin"
        }

        register("pantrixAndroidApp") {
            id = "pantrix.android.app"
            implementationClass = "com.pantrixui.android.plugins.AndroidAppPlugin"
        }

        register("pantrixCodeQuality") {
            id = "pantrix.codequality"
            implementationClass = "com.pantrixui.android.plugins.quality.CodeQualityPlugin"
        }

        register("pantrixDemoDetekt") {
            id = "pantrix.demo.detekt"
            implementationClass = "com.pantrixui.android.plugins.quality.DemoDetektSetupPlugin"
        }

        register("pantrixDemoCatalog") {
            id = "pantrix.demo.catalog"
            implementationClass = "com.pantrixui.android.plugins.democatalog.DemoCatalogPlugin"
        }

        register("pantrixDemoMaestro") {
            id = "pantrix.demo.maestro"
            implementationClass = "com.pantrixui.android.plugins.maestro.MaestroPlugin"
        }

        register("pantrixLint") {
            id = "pantrix.lint"
            implementationClass = "com.pantrixui.android.plugins.quality.KotlinterSetupPlugin"
        }

        register("pantrixCoverage") {
            id = "pantrix.coverage"
            implementationClass = "com.pantrixui.android.plugins.quality.KoverSetupPlugin"
        }

        register("pantrixParity") {
            id = "pantrix.parity"
            implementationClass = "com.pantrixui.android.plugins.parity.ParityPlugin"
        }

        register("pantrixParityTokens") {
            id = "pantrix.parity.tokens"
            implementationClass = "com.pantrixui.android.plugins.parity.TokenParityPlugin"
        }

        register("pantrixPublish") {
            id = "pantrix.publish"
            implementationClass = "com.pantrixui.android.plugins.publish.PublishPlugin"
        }

        register("pantrixRelease") {
            id = "pantrix.release"
            implementationClass = "com.pantrixui.android.plugins.release.ReleasePlugin"
        }

        register("pantrixAi") {
            id = "pantrix.ai"
            implementationClass = "com.pantrixui.android.plugins.ai.AiDocsPlugin"
        }
    }
}

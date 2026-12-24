plugins {
    alias(libs.plugins.kotlinJvm) apply false
    alias(libs.plugins.kotlinSerialization) apply false
    alias(libs.plugins.pantrix.coverage)
    alias(libs.plugins.pantrix.release)
}

// build-logic is a build of its own, so a task run by name here does not reach it. These make `./gradlew lintKotlin`
// and `./gradlew formatKotlin` cover its sources as well as every module's.
listOf("lintKotlin", "formatKotlin").forEach { name ->
    tasks.register(name) {
        group = "formatting"
        description = "Runs $name in build-logic, the build that holds the convention plugins."
        dependsOn(gradle.includedBuild("build-logic").task(":$name"))
    }
}

// One coverage report for the library's modules: ./gradlew :koverHtmlReport
dependencies {
    kover(projects.ui.annotations)
    kover(projects.ui.foundation)
    kover(projects.ui.components)
    kover(projects.ui.testing)
    kover(projects.ui.material3)
}

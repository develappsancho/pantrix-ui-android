import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.pantrix.lint)
    alias(libs.plugins.pantrix.publish)
}

description = "Pantrix UI's detekt rules for Android: the library's conventions, and the ones an app built on it keeps."

// For apps too, whose detekt runs on their own JDK: 17, what Android's build tools ask for, rather than the library's 21.
kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

tasks.withType<Test>().configureEach { useJUnitPlatform() }

dependencies {
    compileOnly(libs.detekt.api)
    testImplementation(libs.detekt.test)
    testImplementation(libs.kotlin.test)
}

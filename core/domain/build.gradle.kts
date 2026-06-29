plugins {
    alias(libs.plugins.kotlin.jvm)
}

// Pure Kotlin JVM module — no Android dependencies.
// Owns use case interfaces and business logic. Depends only on core:model.
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    implementation(project(":core:model"))
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}

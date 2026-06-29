plugins {
    alias(libs.plugins.kotlin.jvm)
}

// Pure Kotlin JVM module — no Android dependencies.
// Owns all domain-facing data classes shared across layers.
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    testImplementation(libs.junit)
}

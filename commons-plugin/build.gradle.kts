plugins {
    `java-library`
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

java {
    targetCompatibility = JavaVersion.VERSION_21
    sourceCompatibility = JavaVersion.VERSION_21
}

dependencies {
    api(libs.sprukkit.multiarena)
    api(libs.wada)
}

tasks {
    bootJar {
        enabled = false
    }
}
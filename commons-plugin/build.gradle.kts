plugins {
    `java-library`
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

dependencies {
    api(libs.sprukkit.multiarena)
}

tasks {
    bootJar {
        enabled = false
    }
}
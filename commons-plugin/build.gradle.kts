import dev.matswuuu.sprukkit.extension.SprukkitExtension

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
    api(project(":commons"))
    api(project(":cosmetics-data"))
    api(libs.sprukkit.multiarena.commons)
    api(libs.sprukkit.plugin)
    api("dev.matswuuu.twindetector:server:1.0.0")
    api("ru.cristalix.core:custom-blocks:1.4.8")

    api("org.jetbrains:annotations:26.0.2")
}

tasks {
    compileJava {
        options.compilerArgs.add("--enable-preview")
    }

    bootJar {
        enabled = false
    }
}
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
    implementation(project(":commons"))
    api(libs.sprukkit.multiarena.commons)
    api("dev.matswuuu.sprukkit:sprukkit-plugin:0.0.8")
    api("dev.matswuuu.twindetector:twin-detector-mod:1.0.0")
}

tasks {
    compileJava {
        options.compilerArgs.add("--enable-preview")
    }

    bootJar {
        enabled = false
    }
}
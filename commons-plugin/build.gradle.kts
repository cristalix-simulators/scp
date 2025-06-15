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
    api(libs.sprukkit)
    api("dev.matswuuu.twindetector:server:1.0.0")

//    // For overriding old mongo version in Core
//    compileOnlyApi("org.mongodb:mongodb-driver-core:5.4.0")
//    compileOnlyApi("org.mongodb:mongodb-driver-reactivestreams:5.4.0")
}

tasks {
    compileJava {
        options.compilerArgs.add("--enable-preview")
    }

    bootJar {
        enabled = false
    }
}
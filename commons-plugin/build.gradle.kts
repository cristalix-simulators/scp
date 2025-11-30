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
    api(project(":commons-game"))
    api(project(":commons-lobby"))
    api(libs.sprukkit.multiarena.commons)
    api(libs.sprukkit.plugin)
    api("ru.cristalix.core:custom-blocks:1.4.8")

    api("org.jetbrains:annotations:26.0.2")
//    compileOnlyApi("io.projectreactor:reactor-core:3.8.0")
//    compileOnlyApi("org.reactivestreams:reactive-streams:1.0.4")
//    api("org.mongodb:mongodb-driver-reactivestreams:5.5.0")
//    compileOnlyApi("org.mongodb:mongodb-driver-core:5.5.0")
//    compileOnlyApi("org.mongodb:bson:5.5.0")
}

tasks {
    bootJar {
        enabled = false
    }

    compileJava {
        options.compilerArgs.apply {
            add("--enable-preview")
            add("-Xlint:-options")
            add("-parameters")
        }
    }
}
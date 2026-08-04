plugins {
    `java-library`
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

java {
    targetCompatibility = JavaVersion.VERSION_25
    sourceCompatibility = JavaVersion.VERSION_25
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

dependencies {
    api(project(":commons"))
    api(project(":cosmetics-data"))
    api(project(":commons-game"))
    api(project(":commons-lobby"))
    api(libs.sprukkit.plugin)
    api("ru.cristalix.core:custom-blocks:1.4.8")

    api("org.jetbrains:annotations:26.0.2")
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

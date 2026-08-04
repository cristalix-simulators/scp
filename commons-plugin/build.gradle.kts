plugins {
    `java-library`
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
    api("org.jetbrains:annotations:26.0.2")
}

tasks {
    compileJava {
        options.compilerArgs.apply {
            add("--enable-preview")
            add("-Xlint:-options")
            add("-parameters")
        }
    }
}

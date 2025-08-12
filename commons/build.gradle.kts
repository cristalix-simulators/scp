plugins {
    id("java")
}

java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

tasks {
    compileJava {
        dependsOn(rootProject.tasks.getByName("generateI18n"))
    }
}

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

    api(rootProject.libs.config.core)
    api(rootProject.libs.config.bukkit)
    api(rootProject.libs.config.wada)
    api(rootProject.libs.config.wada.addons)
    api(rootProject.libs.world)
    api(rootProject.libs.message.plugin)

    compileOnlyApi(rootProject.libs.diamondpaper)
    compileOnlyApi(rootProject.libs.bukkit.api)
    api(rootProject.libs.wada)
    api(rootProject.libs.wada.addons)
}

tasks {
    compileJava {
        options.compilerArgs.apply {
            add("--enable-preview")
            add("-Xlint:-options")
            add("-parameters")
        }
    }
    jar {
        dependsOn(":commons:jar")
        dependsOn(":cosmetics-data:jar")
        dependsOn(":commons-game:jar")
        dependsOn(":commons-lobby:jar")
    }
}

plugins {
    id("com.gradleup.shadow") version "9.2.2"
}

java {
    targetCompatibility = JavaVersion.VERSION_25
    sourceCompatibility = JavaVersion.VERSION_25
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

ext {
    set("sourcePath", "${name}-${version}.jar")
    set("outputPath", "lobby-server/plugins/lobby-plugin.jar")
    set("dockerName", "lobby-server")
}

dependencies {
    implementation(project(":commons-plugin"))
    implementation(project(":commons-lobby"))
}

tasks {
    named<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJar") {
        archiveFileName.set(ext.get("sourcePath") as String)
        archiveClassifier.set("")
        mergeServiceFiles()

        val lib = "${project.group}.lib"
        relocate("com.fasterxml", "$lib.com.fasterxml")
        relocate("tools.jackson", "$lib.tools.jackson")
        relocate("jakarta", "$lib.jakarta")
    }

    compileJava {
        dependsOn("clean")
    }

    build {
        dependsOn(shadowJar)
    }

    jar {
        dependsOn(":commons:jar")
        dependsOn(":commons-plugin:jar")
        dependsOn(":cosmetics-data:jar")
        dependsOn(":commons-game:jar")
        dependsOn(":commons-lobby:jar")
    }
}

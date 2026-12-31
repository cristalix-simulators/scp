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
    set("outputPath", "map-generator-server/plugins/map-loader-plugin.jar")
    set("dockerName", "map-generator-server")
}

dependencies {
    implementation(project(":commons-plugin"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testImplementation("org.assertj:assertj-core:3.26.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.11.4")
}

tasks {
    withType<Test> {
        useJUnitPlatform()
    }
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
plugins {
    `java-library`
    id("io.freefair.lombok") version "8.12"
    id("dev.matswuuu.sprukkit.sprukkit-mod-codegen") version "0.0.8"
}

java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

apply {
    plugin("dev.matswuuu.sprukkit.sprukkit-mod-codegen")
    plugin("io.freefair.lombok")
}

codeGen {
    isGenerateConfig = true
}

dependencies {
    api(project(":commons"))
    api(libs.sprukkit.mod)
    api(libs.sprukkit.mod.addons)
    api("gg.cristalix:enginex:5.1.2")
    api("dev.matswuuu.twindetector:mod:1.0.0")
}

tasks {
    jar {
        dependsOn(":commons:jar")

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        from(configurations.runtimeClasspath.get().map {
            if (it.isDirectory) it else zipTree(it)
        })
    }

    compileJava {
        options.compilerArgs.add("-Xlint:unchecked")
        options.compilerArgs.add("-Xlint:deprecation")
    }
}

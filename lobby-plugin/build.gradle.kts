plugins {
    id("org.springframework.boot") version "3.3.3"
    id("io.spring.dependency-management") version "1.1.6"
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

project.ext {
    set("dev-outPath", "${get("dev-path")}/server/plugins")
    set("test-outPath", "${get("test-path")}/server/plugins")
    set("fileName", "${rootProject.name}-plugin-${version}.jar")
}

dependencies {
    implementation("dev.matswuuu.sprukkit:sprukkit:+")
    compileOnly("dev.matswuuu.sprukkit:sprukkit-boot-starter:+")

    implementation("ru.cristalix:wada:3.4.1")
    compileOnly("net.diamondden:diamondpaper:+")
    compileOnly("ru.cristalix.core:bukkit-api:+")

    implementation("org.jetbrains:annotations:24.0.0")
}

tasks {
    bootJar {
        enabled = false
    }

    compileJava {
        options.encoding = "UTF-8"
        options.compilerArgs.add("--enable-preview")
    }

    jar {
        from(configurations.getByName("runtimeClasspath").map {
            if (it.isDirectory) it else zipTree(it)
        })
        manifest {
            attributes["Manifest-Version"] = "1.0"
            attributes["Class-Path"] = "./libs/sprukkit-boot-starter-0.0.2-plain.jar"
        }

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveFileName = "${rootProject.name}-plugin-${version}.jar"
    }
}
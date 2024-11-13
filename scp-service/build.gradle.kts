plugins {
    id("org.springframework.boot") version "3.3.0"
    id("io.spring.dependency-management") version "1.1.5"
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

project.ext {
    set("dev-outPath", "${get("dev-path")}/service")
    set("test-outPath", "${get("test-path")}/service")
    set("fileName", "${rootProject.name}-service-${version}.jar")
}

dependencies {
    compileOnly("dev.matswuuu.sprukkit:sprukkit-service:0.0.1")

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

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveFileName = "${rootProject.name}-service-${version}.jar"
    }
}
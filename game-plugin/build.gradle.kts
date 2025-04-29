import dev.matswuuu.sprukkit.extension.SprukkitExtension

plugins {
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

java {
    targetCompatibility = JavaVersion.VERSION_21
    sourceCompatibility = JavaVersion.VERSION_21
}

ext {
    set("project-path", "/game")
    set("dev-outPath", "${get("dev-path")}/${get("project-path")}/plugins")
    set("test-outPath", "${get("test-path")}/${get("project-path")}/plugins")
    set("prod-outPath", "${get("prod-path")}/${get("project-path")}/plugins")
    set("fileName", "${rootProject.name}-plugin-${version}.jar")
}

sprukkitManagement {
    type = SprukkitExtension.Type.PLUGIN
}

dependencies {
    implementation(project(":commons-plugin"))
    implementation(libs.sprukkit.multiarena.game)

    implementation("ru.cristalix.core:unsafe:1.4.9")
    implementation("ru.cristalix.core:public:1.5.7")
    implementation("ru.cristalix.core:custom-blocks:1.4.8")
    implementation("ru.cristalix.core:common:1.1.10")
    implementation("ru.cristalix.core:brigadier:1.4.9")
}

tasks {
    compileJava {
        options.compilerArgs.add("--enable-preview")
    }

    bootJar {
        enabled = false
    }

    jar {
        dependsOn(":commons-plugin:jar")

        from(configurations.getByName("runtimeClasspath").map {
            if (it.isDirectory) it else zipTree(it)
        })

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveFileName = project.ext.get("fileName") as String
    }
}
import dev.matswuuu.sprukkit.extension.SprukkitExtension
import dev.matswuuu.sprukkit.task.UploadDependenciesTask
import dev.matswuuu.sprukkit.task.UploadJarTask

plugins {
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

java {
    targetCompatibility = JavaVersion.VERSION_21
    sourceCompatibility = JavaVersion.VERSION_21
}

ext {
    set("project-path", "/lobby")
    set("dev-outPath", "${get("dev-path")}/${get("project-path")}/plugins")
    set("test-outPath", "${get("test-path")}/${get("project-path")}/plugins")
    set("prod-outPath", "${get("prod-path")}/${get("project-path")}/plugins")
    set("fileName", "${rootProject.name}-plugin-${version}.jar")
}

sprukkitManagement {
    type = SprukkitExtension.Type.PLUGIN
}

configurations.all {
    exclude(group = "org.mongodb", module = "mongodb-driver-reactivestreams")
}

dependencies {
    implementation(project(":commons-plugin"))
    implementation(libs.sprukkit.multiarena.lobby)

//    implementation("ru.cristalix.core:unsafe:1.7.2")
//    implementation("ru.cristalix.core:public:1.5.7")
    implementation("ru.cristalix.core:bukkit-api:1.8.4")
    implementation("ru.cristalix.core:common:1.8.4")
    implementation("ru.cristalix.core:custom-blocks:1.4.8")
//    implementation("ru.cristalix.core:brigadier:1.4.9")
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

        val excludeDependencies = setOf("mongodb-driver", "mongo-java-driver", "bson")
        from(configurations.runtimeClasspath.get()
            .filterNot { excludeDependencies.contains(it.name) }
            .map { if (it.isDirectory) it else zipTree(it) })

        exclude("META-INF/*.RSA", "META-INF/*.SF")
        exclude("**/org/bson/**")
        exclude("**/com/mongodb/**")

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveFileName = project.ext.get("fileName") as String
    }
}
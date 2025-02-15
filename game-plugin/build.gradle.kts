//import dev.matswuuu.sprukkit.management.extension.ManagementExtension

plugins {
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

//sprukkitManagement {
//    type = ManagementExtension.Type.PLUGIN
//}

project.ext {
    set("dev-outPath", "${get("dev-path")}/game/plugins")
    set("test-outPath", "${get("test-path")}/game/plugins")
    set("fileName", "${rootProject.name}-plugin-${version}.jar")
}

dependencies {
    implementation(libs.sprukkit)
//    implementation(libs.sprukkit.multiarena)
    implementation(libs.wada)

    annotationProcessor(libs.lombok)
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
        archiveFileName = project.ext.get("fileName") as String
    }
}
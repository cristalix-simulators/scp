import dev.matswuuu.sprukkit.management.extension.ManagementExtension

plugins {
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

sprukkitManagement {
    type = ManagementExtension.Type.PLUGIN
}

project.ext {
    set("dev-outPath", "${get("dev-path")}/lobby/plugins")
    set("test-outPath", "${get("test-path")}/lobby/plugins")
    set("fileName", "${rootProject.name}-plugin-${version}.jar")
}

dependencies {
    implementation(project(":commons-plugin"))
    implementation(libs.spring.cloud.starter.config)
    implementation(libs.spring.boot.starter.web)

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
        dependsOn(":commons-plugin:jar")

        from(configurations.getByName("runtimeClasspath").map {
            if (it.isDirectory) it else zipTree(it)
        })

        exclude("META-INF/*.RSA", "META-INF/*.SF")

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveFileName = project.ext.get("fileName") as String
    }
}
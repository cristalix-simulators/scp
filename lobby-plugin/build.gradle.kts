plugins {
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

java {
    targetCompatibility = JavaVersion.VERSION_21
    sourceCompatibility = JavaVersion.VERSION_21
}

ext {
    set("dev-outPath", "${get("dev-path")}/lobby/plugins")
    set("test-outPath", "${get("test-path")}/lobby/plugins")
    set("prod-outPath", "${get("prod-path")}/lobby/plugins")
    set("fileName", "${rootProject.name}-plugin-${version}.jar")
}

dependencies {
    implementation(project(":commons"))
    implementation(project(":commons-plugin"))

    implementation("dev.matswuuu.sprukkit:sprukkit-plugin:0.0.8")

    implementation("ru.cristalix.core:unsafe:1.4.9")
    implementation("ru.cristalix.core:public:1.5.7")
    implementation("ru.cristalix.core:custom-blocks:1.4.8")
    implementation("ru.cristalix.core:common:1.1.10")
    implementation("ru.cristalix.core:brigadier:1.4.9")
//    implementation(libs.spring.cloud.starter.config)
//    implementation(libs.spring.boot.starter.web)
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

        exclude("META-INF/*.RSA", "META-INF/*.SF")

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveFileName = project.ext.get("fileName") as String
    }
}
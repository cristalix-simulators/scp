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
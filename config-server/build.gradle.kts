plugins {
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

project.ext {
    val path = "${get("path")}/config-server"
    set("dev-outPath", path)
    set("test-outPath", path)
    set("prod-outPath", path)
    set("fileName", "scp.jar")
}

dependencies {
//    implementation(libs.spring.cloud.config.server)
}

tasks {
    bootJar {
        archiveFileName = project.ext.get("fileName") as String
    }
}
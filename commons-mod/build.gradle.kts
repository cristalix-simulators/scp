plugins {
    `java-library`
}

java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

dependencies {
    api(project(":commons"))
    implementation(project(":commons-game"))
    api(project(":cosmetics-data"))
    api("gg.cristalix:enginex:5.16.5")
    api("gg.cristalix:particle-system:2.2.1")
    api(rootProject.libs.message.mod)
}


tasks {
    jar {
        dependsOn(":commons:jar")
        dependsOn(":commons-game:jar")
        dependsOn(":cosmetics-data:jar")
    }
}

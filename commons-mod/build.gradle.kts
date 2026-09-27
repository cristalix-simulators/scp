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
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testImplementation("org.assertj:assertj-core:3.26.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.11.4")
}


tasks {
    withType<Test> {
        useJUnitPlatform()
    }
    jar {
        dependsOn(":commons:jar")
        dependsOn(":commons-game:jar")
        dependsOn(":cosmetics-data:jar")
    }
}

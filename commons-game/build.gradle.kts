dependencies {
    implementation(project(":commons"))
}

java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}


tasks {
    jar {
        dependsOn(":commons:jar")
    }
}

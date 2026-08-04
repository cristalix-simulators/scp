plugins {
    `java-library`
    id("io.freefair.lombok") version "8.12"
}

java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

apply {
    plugin("io.freefair.lombok")
}

dependencies {
    api(project(":commons"))
    api(project(":cosmetics-data"))
    api("gg.cristalix:enginex:5.16.5")
}

tasks {
    jar {
        dependsOn(":commons:jar")
        dependsOn(":cosmetics-data:jar")

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        from(configurations.runtimeClasspath.get().map {
            if (it.isDirectory) it else zipTree(it)
        })
    }
}

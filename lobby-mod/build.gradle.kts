plugins {
    alias(libs.plugins.cristalix.bundler)
}

ext {
    set("sourcePath", "${name}-bundle-${version}.jar")
    set("outputPath", "lobby-server/mods/mod.jar")
}

java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

bundle {
    modName = "SCP Lobby"
    mainClass = "dev.matswuuu.scp.LobbySCPMod"
    author = "matswuuu"
    asyncModLoad = true
    modVersion = version.toString()
    optimizationPasses = 0
}

dependencies {
    implementation(project(":commons-mod"))
    implementation(project(":commons-lobby"))
}

tasks {
    compileJava {
        dependsOn("clean")
    }

    build {
        dependsOn("bundle")
        bundle.get()
    }

    jar {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        dependsOn(":commons-mod:jar")
        dependsOn(":commons-lobby:jar")
        dependsOn(":commons:jar")
        dependsOn(":commons-game:jar")
        dependsOn(":cosmetics-data:jar")
    }
}

afterEvaluate {
    tasks.named<gg.cristalix.bundler.BundlerTask>("bundle") {
        printusage(project.layout.buildDirectory.file("usage.txt").get().asFile)
        printmapping(project.layout.buildDirectory.file("mapping.txt").get().asFile)
        printconfiguration(project.layout.buildDirectory.file("proguard-configuration.txt").get().asFile)

        // Keep field names
        keepclassmembernames(
            """
            class ** {
                <fields>;
            }
            """.trimIndent()
        )

        // Keep all lambdas (Therefore all fields will be kept too)
        // Fixes "throw null"
        keepclassmembers("""
            class * {
                synthetic <methods>;
            }
        """.trimIndent())
        keepclasseswithmembers("""
            class * {
                synthetic <methods>;
            }
        """.trimIndent())
    }
}


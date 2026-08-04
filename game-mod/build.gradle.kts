plugins {
    alias(libs.plugins.cristalix.bundler)
}

java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

apply {
    plugin("gg.cristalix.bundler")
}

ext {
    set("dev-outPath", "${get("dev-path")}/game/mods")
    set("test-outPath", "${get("test-path")}/game/mods")
    set("prod-outPath", "${get("prod-path")}/game/mods")
    set("fileName", "${name}-bundle-${version}.jar")
}

dependencies {
    implementation(project(":commons-mod"))
    implementation(project(":commons-game"))
}

tasks {
    bundle {
        modName = "SCP"
        mainClass = "dev.matswuuu.scp.GameSCPMod"
        author = "matswuuu"
        asyncModLoad = true
        modVersion = version.toString()
    }

    build {
        bundle.get()
    }

    jar {
        dependsOn(":commons-mod:jar")

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        from(configurations.getByName("runtimeClasspath").map {
            if (it.isDirectory) it else zipTree(it)
        })
    }

    compileJava {
        options.compilerArgs.add("-Xlint:unchecked")
        options.compilerArgs.add("-Xlint:deprecation")
    }
}

plugins {
    alias(libs.plugins.cristalix.bundler)
    alias(libs.plugins.delombok)
}

java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

apply {
    plugin(libs.plugins.delombok.get().pluginId)
    plugin(libs.plugins.cristalix.bundler.get().pluginId)
}

ext {
    set("dev-outPath", "${get("dev-path")}/lobby/mods")
    set("test-outPath", "${get("test-path")}/lobby/mods")
    set("prod-outPath", "${get("prod-path")}/lobby/mods")
    set("fileName", "lobby-mod-bundle-${version}.jar")
}

dependencies {
    implementation(libs.sprukkit.mod)
    implementation(libs.sprukkit.mod.addons)
}

tasks {
    bundle {
        modName = "SCP"
        mainClass = "dev.matswuuu.scp.lobby.mod.LobbySCPMod"
        author = "matswuuu"
        asyncModLoad = true
        modVersion = version.toString()
    }

    build {
        bundle.get()
    }

    jar {
        from(configurations.getByName("runtimeClasspath").map {
            if (it.isDirectory) it else zipTree(it)
        })

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }
}

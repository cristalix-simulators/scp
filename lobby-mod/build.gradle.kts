import dev.matswuuu.sprukkit.management.extension.ManagementExtension

plugins {
    alias(libs.plugins.cristalix.bundler)
    id("io.freefair.lombok") version "8.12"
    id("dev.matswuuu.sprukkit.sprukkit-mod-codegen") version "0.0.6"
}

sprukkitManagement {
    type = ManagementExtension.Type.MOD
}

java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

apply {
    plugin("dev.matswuuu.sprukkit.sprukkit-management")
    plugin("io.freefair.lombok")
    plugin("gg.cristalix.bundler")
}

project.ext {
    set("dev-outPath", "${get("dev-path")}/lobby/mods")
    set("test-outPath", "${get("test-path")}/lobby/mods")
    set("prod-outPath", "${get("prod-path")}/lobby/mods")
    set("fileName", "lobby-mod-bundle-${version}.jar")
}

dependencies {
    implementation(libs.sprukkit.mod)
    implementation(libs.sprukkit.mod.addons)
    annotationProcessor(libs.lombok)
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

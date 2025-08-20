import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import dev.matswuuu.sprukkit.extension.SprukkitExtension
import org.apache.commons.io.FileUtils
import org.apache.commons.io.IOUtils
import java.io.FileOutputStream
import java.nio.charset.StandardCharsets

plugins {
    id("io.freefair.lombok") version "8.12"
    id("dev.matswuuu.sprukkit.sprukkit-mod-codegen") version "0.0.8"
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
    plugin("dev.matswuuu.sprukkit.sprukkit-mod-codegen")
    plugin("io.freefair.lombok")
    plugin("gg.cristalix.bundler")
}

sprukkitManagement {
    type = SprukkitExtension.Type.MOD
}

sprukkit {
    i18n.apply {
        isDirectRegistration = true
        localizationDir = File(rootProject.projectDir, "localization")
    }
}

ext {
    set("dev-outPath", "${get("dev-path")}/lobby/mods")
    set("test-outPath", "${get("test-path")}/lobby/mods")
    set("prod-outPath", "${get("prod-path")}/lobby/mods")
    set("fileName", "${name}-bundle-${version}.jar")
}

dependencies {
    implementation(project(":commons-mod"))
    implementation(project(":commons-lobby"))
}

tasks {
    bundle {
        modName = "SCP Lobby"
        mainClass = "dev.matswuuu.scp.LobbySCPMod"
        author = "matswuuu"
        asyncModLoad = true
        modVersion = version.toString()
    }

    generateResourcesConfig {
        storageUrl = "https://storage.c7x.dev/matswuuu/scp/v$version/"
        assets = setOf(
            File(rootProject.projectDir, "resources/textures/cosmetics")
        )
    }

    build {
        bundle.get()
    }

    jar {
        dependsOn(generateResourcesConfig)
        dependsOn(":commons:jar")
        dependsOn(":commons-mod:jar")

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        from(configurations.runtimeClasspath.get().map {
            if (it.isDirectory) it else zipTree(it)
        })
    }

    compileJava {
        options.compilerArgs.add("-Xlint:unchecked")
        options.compilerArgs.add("-Xlint:deprecation")
    }
}

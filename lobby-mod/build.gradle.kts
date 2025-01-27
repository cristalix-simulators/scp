import dev.matswuuu.sprukkit.management.extension.ManagementExtension

plugins {
    alias(libs.plugins.cristalix.bundler)
    id("sprukkit-mod-reflector") version "0.0.2"
    id("dev.matswuuu.mod.code-generator") version "0.0.1"
}

sprukkitManagement {
    type = ManagementExtension.Type.MOD
}

java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
}

apply {
    plugin("dev.matswuuu.sprukkit.sprukkit-management")
    plugin("gg.cristalix.bundler")
}

project.ext {
    set("dev-outPath", "${get("dev-path")}/lobby/mods")
    set("test-outPath", "${get("test-path")}/lobby/mods")
    set("prod-outPath", "${get("prod-path")}/lobby/mods")
    set("fileName", "lobby-mod-bundle-${version}.jar")
}

repositories {
    mavenLocal()
    mavenCentral()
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

    generateDependentClasses {
        reflector {
            packageName = "scp"
            beanClasses = setOf(
                "Bean",
                "BeanPostProcessor",
                "Manager",
                "EventListener",
                "MessageListener",
                "ByteBufReader",
                "ByteBufWriter"
            )
        }
    }

    compileJava {
        dependsOn("generateDependentClasses")
    }

    build {
        bundle.get()
    }

    jar {
//        dependsOn(":beeswarm-constants:jar")

        from(configurations.getByName("runtimeClasspath").map {
            if (it.isDirectory) it else zipTree(it)
        })

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }
}

import dev.matswuuu.sprukkit.management.extension.ManagementExtension

plugins {
    alias(libs.plugins.cristalix.bundler)
    id("sprukkit-mod-reflector") version "0.0.2"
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
    set("dev-outPath", "${get("dev-path")}/server/mods")
    set("test-outPath", "${get("test-path")}/server/mods")
    set("prod-outPath", "${get("prod-path")}/server/mods")
    set("fileName", "${rootProject.name}-mod-bundle-${version}.jar")
}

repositories {
    mavenLocal()
}

dependencies {
//    implementation(project(":beeswarm-constants"))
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
        options.encoding = "UTF-8"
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

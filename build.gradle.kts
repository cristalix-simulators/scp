import dev.matswuuu.sprukkit.extension.SprukkitRemoteExtension.Remote
import dev.matswuuu.sprukkit.task.UploadDependenciesTask
import dev.matswuuu.sprukkit.task.UploadJarTask
import net.lingala.zip4j.ZipFile
import org.apache.commons.io.FileUtils
import java.io.FileOutputStream
import java.nio.file.Files
import java.util.*

plugins {
    java
    id("dev.matswuuu.sprukkit.sprukkit-management") version "0.0.8"
}

buildscript {
    dependencies {
        classpath("net.lingala.zip4j:zip4j:2.11.5")
        classpath("com.google.code.gson:gson:2.11.0")
        classpath("commons-io:commons-io:2.16.1")
        classpath("commons-codec:commons-codec:1.17.1")
    }
}

fun getValue(key: String) : String {
    var value = System.getenv(key)
    if (value == null) value = project.findProperty(key) as String
    return value
}

tasks {
    generateI18n {
        localPath = File(rootProject.rootDir, "localization")
        constantClass = File(rootProject.rootDir, "/commons/src/main/java/dev/matswuuu/scp/SCPi18n.java")
    }
    stagingI18n {
        localPath = File(rootProject.rootDir, "localization")
        remotePath = "minigame/scp/"
    }

    register("bundleResourcePack") {
        group = "resourcePack"

        val resourcesPath = "${rootProject.rootDir}/resources/in"
        val outPath = "${rootProject.rootDir}/resources/rp/${rootProject.name}-rp-${rootProject.version}.zip"
        val nbtKey = "scp"
        val items = mapOf(
            "scp-268" to "blaze_rod",
            "scp-428-v" to "flint",
        )

        fun processTexture(name: String): Properties {
            return Properties().apply {
                setProperty("type", "item")
                setProperty("items", items.getOrDefault(name, "clay_ball"))
                setProperty("texture", name)
                setProperty("nbt.$nbtKey", name)
            }
        }

        fun processModel(name: String): Properties {
            return processTexture(name).apply {
                setProperty("model", "$name.json")
            }
        }

        val out = File(outPath)
        FileUtils.cleanDirectory(out.parentFile)
        out.createNewFile()

        ZipFile(out).use { zip ->
            val tmp = Files.createTempDirectory("${rootProject.name}-rp-bundler").toFile()
            val assets = File(tmp, "assets/minecraft")
            assets.mkdirs()
            val cit = File(assets, "mcpatcher/cit/")
            cit.mkdirs()

            FileUtils.listFiles(File(resourcesPath, "mcpatcher"), arrayOf("png"), true).forEach { file ->
                val name = file.name.replace(".png", "")
                val modelFile = File(file.parentFile, "$name.json")
                val properties = if (modelFile.exists()) {
                    modelFile.copyTo(File(cit, modelFile.name))
                    processModel(name)
                } else {
                    processTexture(name)
                }
                val propertiesFile = File(cit, "$name.properties")

                propertiesFile.createNewFile()
                file.copyTo(File(cit, file.name))

                FileOutputStream(propertiesFile).use {
                    properties.store(it, "")
                }
            }

            FileUtils.copyDirectory(File(resourcesPath, "textures"), File(assets, "textures"))
            FileUtils.copyDirectory(File(resourcesPath, "model"), File(assets, "bedrock"))

            val resourcePackDir = "${rootProject.rootDir}/resources/resourcepack"
            zip.addFolder(File(tmp, "assets"))
            zip.addFile("$resourcePackDir/pack.mcmeta")
            zip.addFile("$resourcePackDir/pack.png")
        }
    }
}

allprojects {
    group = "dev.matswuuu.scp"
    version = "0.0.1"

    apply {
        plugin("java")
        plugin("dev.matswuuu.sprukkit.sprukkit-management")
    }

    ext {
        val path = "/home/matswuuu/scp"
        set("path", path)
        set("dev-path", "$path/dev")
        set("test-path", "$path/test")
        set("prod-path", "$path/prod")
    }

    remote {
        hosts = setOf(
            Remote("dev", "star.dedi.c7x.dev"),
            Remote("test", "star.dedi.c7x.dev"),
            Remote("prod", "new2b2t.dedi.c7x.dev")
        )
    }

    repositories {
        mavenLocal()
        mavenCentral()
        maven {
            url = uri("https://repo.c7x.dev/repository/maven-public")
            credentials {
                username = getValue("C7X_USERNAME")
                password = getValue("C7X_PASSWORD")
            }
        }
    }

    configurations.all {
        exclude(group = "org.mongodb", module = "mongodb-driver-reactivestreams")
    }

    dependencies {
        compileOnly(rootProject.libs.lombok)
        annotationProcessor(rootProject.libs.lombok)
    }

    afterEvaluate {
        tasks {
            withType(UploadJarTask::class.java).configureEach {
                remotePath = ext.get("${remoteName.get()}-outPath") as String
            }
            withType(UploadDependenciesTask::class.java).configureEach {
                remotePath = "${ext.get("${remoteName.get()}-path")}/${ext.get("project-path")}/libs"
                exclude = setOf("log4j-to-slf4j", "logback")
            }
        }
    }
}

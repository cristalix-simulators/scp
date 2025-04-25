import dev.matswuuu.sprukkit.extension.SprukkitRemoteExtension.Remote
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
    register("bundleResourcePack") {
        val resourcesPath = "${rootProject.rootDir}/resources"
        val outPath = "${rootProject.rootDir}/resources/rp/${rootProject.name}-rp-${rootProject.version}.zip"
        val nbtKey = "scp"

        fun processTexture(name: String): Properties {
            return Properties().apply {
                setProperty("type", "item")
                setProperty("items", "clay_ball")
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
        if (out.exists()) out.delete()

        ZipFile(out).use { zip ->
            val tmp = Files.createTempDirectory("${rootProject.name}-rp-bundler").toFile()
            val cit = File(tmp, "assets/minecraft/mcpatcher/cit/")
            cit.mkdirs()

            FileUtils.listFiles(File(resourcesPath), arrayOf("png"), true).forEach { file ->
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

    ext {
        val path = "/home/matswuuu/scp"
        set("path", path)
        set("dev-path", "$path/dev")
        set("test-path", "$path/test")
        set("prod-path", "$path/prod")
    }

    apply {
        plugin("java")
        plugin("dev.matswuuu.sprukkit.sprukkit-management")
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

    dependencies {
        compileOnly(rootProject.libs.lombok)
        annotationProcessor(rootProject.libs.lombok)
    }

//    fun addRemote(name: String, host: String) {
//        val remote = Remote(mapOf<String, Any>(
//            "name" to name,
//            "host" to host,
//            "user" to getValue("SSH_USER"),
//            "identity" to file(getValue("PRIVATE_KEY")),
//            "passphrase" to getValue("SSH_PASSPHRASE"),
//            "knownHosts" to AllowAnyHosts.instance
//        ))
//        ext["$name-remote"] = remote
//
//        ssh {
//            remotes {
//                add(remote)
//            }
//        }
//
//        tasks {
//            register("upload-${name}") {
//                dependsOn(build)
//                doLast {
//                    ssh.run(delegateClosureOf<RunHandler> {
//                        session(remote, delegateClosureOf<SessionHandler> {
//                            put(
//                                hashMapOf(
//                                    "from" to "${buildDir}/libs/${project.ext.get("fileName")}",
//                                    "into" to ext.get("${name}-outPath") as String + "/${project.name}.jar"
//                                )
//                            )
//                        })
//                    })
//                }
//            }
//        }
//    }
//
//    val hosts: Map<String, String> = mapOf(
//        "dev" to "star.dedi.c7x.dev",
//        "test" to "star.dedi.c7x.dev",
//        "prod" to "new2b2t.dedi.c7x.dev",
//        "no-wipe" to "new2b2t.dedi.c7x.dev"
//    )
//
//    ext["hosts"] = hosts
//
//    hosts.forEach {
//        addRemote(it.key, it.value)
//    }
}

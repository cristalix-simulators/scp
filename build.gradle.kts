import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.stream.JsonWriter
import net.lingala.zip4j.ZipFile
import org.apache.commons.io.FileUtils
import java.io.BufferedWriter
import java.io.FileOutputStream
import java.io.FileWriter
import java.nio.file.Files
import java.util.*

plugins {
    java
    id("org.hidetake.ssh") version "2.12.0"
}

buildscript {
    dependencies {
        classpath("net.lingala.zip4j:zip4j:2.11.5")
        classpath("com.google.code.gson:gson:2.11.0")
        classpath("commons-io:commons-io:2.16.1")
        classpath("commons-codec:commons-codec:1.17.1")
    }
}

tasks {
    register("bundleResourcePack") {
        group = "resourcePack"

        val resourcesPath = "${rootProject.rootDir}/resources/in"
        val outPath = "${rootProject.rootDir}/resources/rp/${rootProject.name}-rp-${rootProject.version}.zip"
        val nbtKey = "scp"
        val items = mapOf(
            "scp-268" to "blaze_rod",
            "scp-428-v" to "flint",
            "camouflage-enabled" to "coal",
            "camouflage-disabled" to "coal"
        )

        fun processDefault(name: String): Properties {
            return Properties().apply {
                setProperty("type", "item")
                setProperty("items", items.getOrDefault(name, "CLAY_BALL"))
                setProperty("nbt.$nbtKey", name)
            }
        }

        fun processTexture(name: String): Properties {
            return processDefault(name).apply {
                setProperty("texture", name)
            }
        }

        fun processModel(name: String): Properties {
            return processDefault(name).apply {
                setProperty("model", "$name.json")
            }
        }

        fun processSounds(namespace: String, inputDir: File, dest: File) {
            val dir = File(dest, "$namespace/sounds")
            dir.mkdirs()

            val json = JsonObject()
            FileUtils.listFiles(inputDir, arrayOf("ogg"), true).forEach { file ->
                val sounds = JsonArray().apply {
                    add("$namespace:${file.nameWithoutExtension}")
                }
                val soundJson = JsonObject().apply {
                    add("sounds", sounds)
                }
                json.add(file.nameWithoutExtension, soundJson)

                file.copyTo(File(dir, file.name))
                println("Processing sound '${file.nameWithoutExtension}'")
            }

            val jsonFile = File(dest, "$namespace/sounds.json")
            if (!jsonFile.exists()) jsonFile.createNewFile()
            BufferedWriter(FileWriter(jsonFile)).use {
                it.write(json.toString())
            }
        }

        val out = File(outPath)
        FileUtils.cleanDirectory(out.parentFile)
        out.createNewFile()

        ZipFile(out).use { zip ->
            val tmp = Files.createTempDirectory("${rootProject.name}-rp-bundler").toFile()
            val assets = File(tmp, "assets")
            val minecraft = File(assets, "minecraft")
            minecraft.mkdirs()
            val cit = File(minecraft, "mcpatcher/cit")
            cit.mkdirs()

            FileUtils.listFiles(File(resourcesPath, "mcpatcher"), arrayOf("png"), true).forEach { file ->
                var name = file.nameWithoutExtension

                val currentFiles = file.parentFile.listFiles()!!
                val model = currentFiles.firstOrNull { it.name.endsWith(".json") }
                val properties = if (model != null) {
                    currentFiles.forEach {
                        val dest = File(cit, it.name)
                        if (!dest.exists()) it.copyTo(dest)
                    }
                    name = model.nameWithoutExtension
                    processModel(name)
                } else {
                    file.copyTo(File(cit, file.name))
                    processTexture(name)
                }

                val propertiesFile = File(cit, "$name.properties")
                println("Writing properties for \"$name\"")
                propertiesFile.createNewFile()
                FileOutputStream(propertiesFile).use {
                    properties.store(it, "")
                }
            }

            FileUtils.copyDirectory(File(resourcesPath, "textures"), File(minecraft, "textures"))
            FileUtils.copyDirectory(File(resourcesPath, "model"), File(minecraft, "bedrock"))
            processSounds("scp", File(resourcesPath, "sounds"), assets)

            val resourcePackDir = "${rootProject.rootDir}/resources/resourcepack"
            zip.addFolder(assets)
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
        from("${rootProject.projectDir}/deployment.gradle")
    }

    ext {
        val path = "/home/matswuuu/scp"
        set("path", path)
        set("dev-path", "$path/dev")
        set("test-path", "$path/test")
        set("prod-path", "$path/prod")
    }

    repositories {
        mavenLocal()
        mavenCentral()
        maven {
            url = uri("https://repo.c7x.dev/repository/maven-public")
            credentials {
                username = getValue("REPO_USERNAME")
                password = getValue("REPO_PASSWORD")
            }
        }
    }

    dependencies {
        compileOnly(rootProject.libs.lombok)
        annotationProcessor(rootProject.libs.lombok)
    }

    tasks {
        compileJava {
            options.apply {
                encoding = "UTF-8"
                compilerArgs.add("-Xlint:-options")
                compilerArgs.add("-Xlint:unchecked")
                compilerArgs.add("-Xlint:deprecation")
            }
        }

        jar {
            duplicatesStrategy = DuplicatesStrategy.EXCLUDE
            exclude("META-INF/*.SF", "META-INF/*.DSA","META-INF/*.RSA")
            from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
        }
    }

    if ((name.endsWith("plugin") || name.endsWith("service")) && !name.contains("common")) {
        afterEvaluate {
            tasks {
                val baseTag = "registry.gitlab.com/cristalix/butowka/matswuuu/scp_test/${project.ext["dockerName"]}"
                val tagLatest = "$baseTag:latest"

                register<Exec>("dockerBuild") {
                    group = "docker"

                    environment("REPO_USERNAME", getValue("REPO_USERNAME"))
                    environment("REPO_PASSWORD", getValue("REPO_PASSWORD"))
                    val repoId = "c7x-repo"
                    val dockerFile = if (project.name.endsWith("service"))
                        "docker/service/Dockerfile" else "docker/plugin/Dockerfile"
                    commandLine(
                        "docker",
                        "build",
                        "-t", tagLatest,
                        "-f", "${rootProject.projectDir.absolutePath}/$dockerFile",
                        "--build-arg", "MODULE=${project.name}",
                        "--build-arg", "REPO_ID=$repoId",
                        "--secret", "id=repo_user,env=REPO_USERNAME",
                        "--secret", "id=repo_password,env=REPO_PASSWORD",
                        "${rootProject.projectDir.absolutePath}"
                    )
                }
                register<Exec>("dockerPush") {
                    group = "docker"
                    dependsOn("dockerBuild")
                    commandLine("docker", "push", tagLatest)
                }
            }
        }
    }
}

fun getValue(key: String): String {
    return providers.gradleProperty(key)
        .map { it.split(",") }.get()
        .firstNotNullOfOrNull {
                key -> System.getenv(key) ?: findProperty(key) as? String
        } ?: throw IllegalArgumentException("Value not found for keys: keys")
}

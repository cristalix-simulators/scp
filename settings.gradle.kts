pluginManagement {
    repositories {
        mavenLocal()
        mavenCentral()
        gradlePluginPortal()

        maven {
            url = uri("https://repo.c7x.dev/repository/maven-releases/")
            credentials {
                username = providers.gradleProperty("C7X_USERNAME").get()
                password = providers.gradleProperty("C7X_PASSWORD").get()
            }
        }
    }
    plugins {
        kotlin("jvm") version "2.0.21"
    }
}

rootProject.name = "scp"
include("lobby-plugin")
include("game-plugin")
include("lobby-mod")

pluginManagement {
    repositories {
        mavenLocal()
        mavenCentral()
        gradlePluginPortal()

        maven {
            url = uri("https://repo.c7x.dev/repository/maven-public/")
            credentials {
                username = System.getenv("C7X_USERNAME")
                password = System.getenv("C7X_PASSWORD")
            }
        }
    }
}

rootProject.name = "scp"
include("lobby-plugin")
include("game-plugin")
include("lobby-mod")
include("commons-plugin")
include("config-server")

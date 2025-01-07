pluginManagement {
    repositories {
        mavenLocal()
        mavenCentral()
        gradlePluginPortal()

        maven {
            url = uri("https://repo.c7x.dev/repository/maven-releases/")
            credentials {
                username = System.getenv("CRI_REPO_USER")
                password = System.getenv("CRI_REPO_PASSWORD")
            }
        }
    }
}

rootProject.name = "scp"
include("lobby-plugin")
include("game-plugin")
include("lobby-mod")

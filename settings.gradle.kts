pluginManagement {
    fun getValue(key: String): String {
        return providers.gradleProperty(key)
            .map { it.split(",") }.get()
            .firstNotNullOfOrNull {
                    key -> System.getenv(key) ?: settings.extra[key] as? String
            } ?: throw IllegalArgumentException("Value not found for keys: keys")
    }

    repositories {
        mavenLocal()
        gradlePluginPortal()
        maven {
            url = uri("https://repo.c7x.dev/repository/maven-public/")
            credentials {
                username = getValue("REPO_USERNAME")
                password = getValue("REPO_PASSWORD")
            }
        }
    }
}


rootProject.name = "scp"
include("lobby-plugin")
include("game-plugin")
include("commons-plugin")
include("lobby-mod")
include("commons")
include("commons-mod")
include("game-mod")

include("commons-lobby")
include("commons-game")
include("cosmetics-data")

include("map-loader-plugin")
include("queue-service")

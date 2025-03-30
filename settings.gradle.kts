pluginManagement {
    fun getValue(key: String): String {
        var value = System.getenv(key)
        if (value == null) value = settings.extra[key] as String
        return value
    }

    repositories {
        mavenLocal()
        mavenCentral()
        gradlePluginPortal()
        maven {
            url = uri("https://repo.c7x.dev/repository/maven-public/")
            credentials {
                username = getValue("C7X_USERNAME")
                password = getValue("C7X_PASSWORD")
            }
        }
    }
}

rootProject.name = "scp"
include("lobby-plugin")
include("game-plugin")
include("commons-plugin")
include("config-server")
include("lobby-mod")
include("commons")

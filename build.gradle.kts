import org.hidetake.groovy.ssh.connection.AllowAnyHosts
import org.hidetake.groovy.ssh.core.Remote
import org.hidetake.groovy.ssh.core.RunHandler
import org.hidetake.groovy.ssh.session.SessionHandler

plugins {
    java
    alias(libs.plugins.ssh)
}

fun getValue(key: String) : String {
    var value = System.getenv(key)
    if (value == null) value = project.findProperty(key) as String
    return value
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
        plugin(rootProject.libs.plugins.ssh.get().pluginId)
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

    fun addRemote(name: String, host: String) {
        val remote = Remote(mapOf<String, Any>(
            "name" to name,
            "host" to host,
            "user" to getValue("SSH_USER"),
            "identity" to file(getValue("PRIVATE_KEY")),
            "passphrase" to getValue("SSH_PASSPHRASE"),
            "knownHosts" to AllowAnyHosts.instance
        ))

        ssh {
            remotes {
                add(remote)
            }
        }

        tasks {
            register("upload-${name}") {
                dependsOn(build)
                doLast {
                    ssh.run(delegateClosureOf<RunHandler> {
                        session(remote, delegateClosureOf<SessionHandler> {
                            put(
                                hashMapOf(
                                    "from" to "${buildDir}/libs/${project.ext.get("fileName")}",
                                    "into" to ext.get("${name}-outPath") as String + "/${project.name}.jar"
                                )
                            )
                        })
                    })
                }
            }
        }
    }

    addRemote("dev", "star.dedi.c7x.dev")
    addRemote("test", "star.dedi.c7x.dev")
    addRemote("prod", "new2b2t.dedi.c7x.dev")
}

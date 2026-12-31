ext {
    set("sourcePath", "${name}-${version}.jar")
    set("outputPath", "queue-service/service.jar")
    set("dockerName", "queue-service")
}

java {
    targetCompatibility = JavaVersion.VERSION_25
    sourceCompatibility = JavaVersion.VERSION_25
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

dependencies {
    implementation("ru.cristalix.core:microservice:1.15.16")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.19.2")
    implementation("org.slf4j:slf4j-api:2.0.17")
    implementation("org.apache.logging.log4j:log4j-core:2.25.3")
    implementation("org.apache.logging.log4j:log4j-api:2.25.3")
    implementation("org.apache.logging.log4j:log4j-slf4j2-impl:2.25.3")
    compileOnly("jakarta.validation:jakarta.validation-api:3.1.1")
    compileOnly(rootProject.libs.annotations)
}

tasks {
    jar {
        manifest {
            attributes["Main-Class"] = "dev.matswuuu.scp.Main"
        }
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        exclude("META-INF/*.SF", "META-INF/*.DSA","META-INF/*.RSA")
        from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
    }
}

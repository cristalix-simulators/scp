ext {
    set("sourcePath", "${name}-${version}.jar")
    set("outputPath", "queue-service/service.jar")
}

java {
    targetCompatibility = JavaVersion.VERSION_25
    sourceCompatibility = JavaVersion.VERSION_25
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

dependencies {
    implementation(rootProject.libs.log4j.core)
    implementation(rootProject.libs.log4j.api)
    implementation(rootProject.libs.log4j.slf4j2.impl)
    implementation(rootProject.libs.log4j.jul)
    implementation(rootProject.libs.slf4j.api)
    implementation(rootProject.libs.core.microservice)
    implementation("com.fasterxml.jackson.core:jackson-databind:2.19.2")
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

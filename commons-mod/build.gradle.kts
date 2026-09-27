plugins {
    `java-library`
}

java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

dependencies {
    api(project(":commons"))
    implementation(project(":commons-game"))
    api(project(":cosmetics-data"))
    api("gg.cristalix:enginex:5.16.5")
    api("gg.cristalix:particle-system:2.2.1")
    api(rootProject.libs.message.mod)
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testImplementation("org.assertj:assertj-core:3.26.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.11.4")
}

// No `classpath += compileClasspath` on the test task here, unlike game-mod, and
// that asymmetry is load-bearing rather than an oversight. The cached
// enginex-5.16.5.jar carries no `dev/xdark` and no `net/minecraft` classes at all —
// only its java-api variant reaches this module's compile classpath — so
// GraphLinkRenderer compiles against enginex alone, and the geometry test loads
// because every static helper it calls keeps BufferBuilder out of its signature and
// HotSpot resolves those classes lazily, only when a method that needs one runs.
//
// The trap: give any of those helpers a BufferBuilder parameter, or add a static
// initialiser that touches a client-API type, and the test turns red with no compile
// error at all. Keep BufferBuilder out of the static helpers' signatures, and if a
// test ever does need the client API on the classpath, copy game-mod's task block
// rather than guessing which of the two mechanisms is missing.

tasks {
    withType<Test> {
        useJUnitPlatform()
    }
    jar {
        dependsOn(":commons:jar")
        dependsOn(":commons-game:jar")
        dependsOn(":cosmetics-data:jar")
    }
}

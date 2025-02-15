plugins {
    java
//    alias(libs.plugins.sprukkit.management)
    alias(libs.plugins.ssh)
}

apply {
    from("${project.rootDir}/configsSsh.gradle")
}

allprojects {
    group = "dev.matswuuu.scp"
    version = "0.0.1"
    project.ext {
        val path = "/home/matswuuu/scp"
        set("dev-path", "$path/dev")
        set("test-path", "$path/test")
        set("prod-path", "$path/prod")
    }

    apply {
        plugin("java")
//        plugin("dev.matswuuu.sprukkit.sprukkit-management")
    }
}

subprojects {
    apply {
        plugin("java")
        plugin("org.hidetake.ssh")
        from("${project.rootDir}/subProjectsSsh.gradle")
    }
}
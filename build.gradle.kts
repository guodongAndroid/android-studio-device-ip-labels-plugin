plugins {
    java
}

group = "com.guodong.android.stuido"
version = "1.0.1"

val androidStudioHome = providers.gradleProperty("androidStudioHome")
    .orElse("D:/JetBrainsToolbox/Android Studio")

val studioJbr = androidStudioHome.map { file("$it/jbr") }
val studioJavac = studioJbr.map { jbr ->
    jbr.resolve("bin").resolve(if (System.getProperty("os.name").startsWith("Win")) "javac.exe" else "javac")
}

java {
    sourceCompatibility = JavaVersion.toVersion(25)
    targetCompatibility = JavaVersion.toVersion(25)
}

tasks.withType<JavaCompile>().configureEach {
    classpath = files(
        fileTree(androidStudioHome.get()) {
            include("lib/*.jar")
            include("plugins/android/lib/*.jar")
        }
    )
    options.isFork = true
    options.forkOptions.executable = studioJavac.get().absolutePath
    options.encoding = "UTF-8"
}

tasks.jar {
    archiveBaseName.set("studio-device-ip-labels-plugin")
    archiveVersion.set(version.toString())
}

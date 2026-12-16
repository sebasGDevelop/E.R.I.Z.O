plugins {
    id("firewall.java-conventions")
    application
}

apply(from = "windows.gradle.kts")

dependencies {
    implementation(project(":domain"))
    implementation(project(":application"))
    implementation(project(":infrastructure"))

    implementation(libs.gdx.core)
    implementation(libs.gdx.backend.lwjgl3)
    implementation(libs.gdx.gltf)
    implementation(libs.gdx.freetype)

    runtimeOnly(variantOf(libs.gdx.platform) { classifier("natives-desktop") })
    runtimeOnly(variantOf(libs.gdx.freetype.platform) { classifier("natives-desktop") })
}

application {
    mainClass.set("dev.erizo.firewall.client.DesktopLauncher")
}

// Gdx.files.internal falls back to the classpath when launched outside the source tree.
sourceSets.main {
    resources.srcDir(rootProject.file("assets"))
}

distributions {
    main {
        distributionBaseName.set("Tuberculos-vs-Plagas")
        contents.filteringCharset = "UTF-8"
        contents.filesMatching("LEEME.txt") {
            filter { line -> line.replace("@lanzador@", "En Windows abre Jugar.bat con Java 21 instalado.") }
        }
    }
}

tasks.named<JavaExec>("run") {
    workingDir = rootProject.file("assets")
    if (System.getProperty("os.name").lowercase().contains("mac")) {
        jvmArgs("-XstartOnFirstThread")
    }
}

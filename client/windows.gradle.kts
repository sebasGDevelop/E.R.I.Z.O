import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Properties

val title = "Tubérculos vs Plagas"
val jdk = file(System.getProperty("java.home"))
val brand = rootProject.file("assets/ui/brand")
val icons = listOf(16, 32, 48, 64, 128, 256).associateWith { brand.resolve("criolla-$it.png") }

val windowsLibs = tasks.register<Sync>("windowsLibs") {
    from(tasks.named("jar"))
    from(configurations.named("runtimeClasspath"))
    exclude("*-natives-linux*.jar", "*-natives-macos*.jar", "*-natives-windows-*.jar")
    into(layout.buildDirectory.dir("windows/lib"))
}

val windowsApp = tasks.register<Exec>("windowsApp") {
    val libs = windowsLibs.get().destinationDir
    val output = layout.buildDirectory.dir("windows/image").get().asFile
    val icon = temporaryDir.resolve("criolla.ico")
    val releaseFile = jdk.resolve("release")
    // ClasspathFolder mounts client content from JARs through the zipfs service.
    val modules = listOf(
        "java.desktop", "java.net.http", "java.sql", "java.management",
        "jdk.unsupported", "jdk.crypto.ec", "jdk.localedata", "jdk.zipfs"
    )
    dependsOn(windowsLibs)
    inputs.dir(libs)
    inputs.files(icons.values)
    inputs.file(releaseFile)
    inputs.property("runtimeModules", modules)
    outputs.dir(output)

    doFirst {
        val release = Properties().apply { releaseFile.reader().use { load(it) } }
        val version = release.getProperty("IMPLEMENTOR_VERSION", "").trim('"')
        check(release.getProperty("OS_NAME") == "\"Windows\"" &&
            release.getProperty("OS_ARCH") == "\"x86_64\"" && version.startsWith("Temurin-21.")) {
            "Para crear el EXE usa el JDK Eclipse Temurin 21 para Windows x64."
        }

        // ICO stores an index followed by the original PNG bytes at each resolution.
        val images = icons.mapValues { it.value.readBytes() }
        val table = ByteBuffer.allocate(6 + 16 * images.size).order(ByteOrder.LITTLE_ENDIAN)
        table.putShort(0).putShort(1).putShort(images.size.toShort())
        var offset = table.capacity()
        for ((size, png) in images) {
            table.put(size.toByte()).put(size.toByte()).putShort(0)
            table.putShort(1).putShort(32).putInt(png.size).putInt(offset)
            offset += png.size
        }
        icon.outputStream().use { out ->
            out.write(table.array())
            images.values.forEach { out.write(it) }
        }

        // jpackage expects a fresh application directory on each build.
        val oldImage = output.resolve(title)
        check(oldImage.canonicalFile == oldImage.absoluteFile && oldImage.isAbsolute)
        if (oldImage.exists()) check(oldImage.deleteRecursively()) { "Cierra el juego antes de generar el EXE." }
        output.mkdirs()
        val tag = version.removePrefix("Temurin-").replace("+", "%2B")
        output.resolve("JAVA.txt").writeText(
            "Eclipse $version\nLicencias en runtime/legal\n" +
                "Código fuente y binarios de OpenJDK\n" +
                "https://github.com/adoptium/temurin21-binaries/releases/tag/jdk-$tag\n"
        )
    }

    commandLine(
        jdk.resolve("bin/jpackage.exe"), "--type", "app-image",
        "--name", title, "--app-version", "1.0.0", "--vendor", "sebasGDevelop",
        "--icon", icon, "--dest", output, "--input", libs,
        "--main-jar", "client.jar", "--main-class", "dev.erizo.firewall.client.DesktopLauncher",
        "--add-modules", modules.joinToString(","),
        "--jlink-options", "--strip-debug --no-header-files --no-man-pages --strip-native-commands --compress=zip-6 --include-locales=en,es"
    )
    doLast {
        val app = output.resolve(title)
        check(app.resolve("$title.exe").isFile && app.resolve("runtime/bin/server/jvm.dll").isFile)
        val built = Properties().apply { app.resolve("runtime/release").reader().use { load(it) } }
        check(built.getProperty("MODULES").trim('"').split(" ").containsAll(modules))
    }
}

tasks.register<Zip>("windowsZip") {
    group = "distribution"
    description = "Crea el juego portátil para Windows x64 con Java incluido."
    archiveFileName.set("Tuberculos-vs-Plagas.zip")
    destinationDirectory.set(layout.buildDirectory.dir("distributions/windows-x64"))
    setMetadataCharset("UTF-8")
    filteringCharset = "UTF-8"
    from(windowsApp) { include("$title/**") }
    into(title) {
        from("src/dist/LEEME.txt") {
            filter { line -> line.replace("@lanzador@",
                "Abre $title.exe con doble clic. Java ya viene incluido.\n" +
                "Mantén las carpetas app y runtime junto al ejecutable.") }
        }
        from(windowsApp) { include("JAVA.txt") }
    }
}

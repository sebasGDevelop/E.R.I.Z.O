package dev.erizo.firewall.infrastructure.content;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/** Lists the file names in a classpath folder, whether the folder sits in a directory or in a jar. */
final class ClasspathFolder {

    private static final String JAR_SCHEME = "jar";

    private final ClassLoader loader;

    ClasspathFolder(ClassLoader loader) {
        this.loader = loader;
    }

    /** The names of the files directly inside the folder, sorted. */
    List<String> fileNames(String folder) {
        URL url = loader.getResource(folder);
        if (url == null) {
            throw new ContentLoadException("Content folder not found: " + folder);
        }
        try {
            URI uri = url.toURI();
            return JAR_SCHEME.equals(uri.getScheme()) ? namesInJar(uri, folder) : namesIn(Path.of(uri));
        } catch (URISyntaxException | IOException cause) {
            throw new ContentLoadException("Could not list content: " + folder, cause);
        }
    }

    private static List<String> namesInJar(URI uri, String folder) throws IOException {
        try (FileSystem jar = FileSystems.newFileSystem(uri, Map.of())) {
            return namesIn(jar.getPath(folder));
        }
    }

    private static List<String> namesIn(Path directory) throws IOException {
        try (Stream<Path> files = Files.list(directory)) {
            return files.filter(Files::isRegularFile)
                    .map(file -> file.getFileName().toString())
                    .sorted()
                    .toList();
        }
    }
}

package utils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Ho tro mo InputStream tu classpath resource hoac duong dan file cuc bo.
 */
public final class ResourceUtils {

    private ResourceUtils() {
    }

    public static InputStream openResourceOrFile(String resourceOrFilePath) throws IOException {
        if (resourceOrFilePath == null || resourceOrFilePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Duong dan tai nguyen khong duoc rong.");
        }
        String normalized = resourceOrFilePath.trim().replace('\\', '/');
        InputStream classpathStream = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(normalized);
        if (classpathStream != null) {
            return classpathStream;
        }
        Path path = Paths.get(resourceOrFilePath);
        if (Files.exists(path)) {
            return Files.newInputStream(path);
        }
        throw new IOException("Khong tim thay file du lieu: " + resourceOrFilePath);
    }
}

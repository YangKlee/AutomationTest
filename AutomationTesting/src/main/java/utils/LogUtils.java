package utils;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Ghi log ra console va file target/logs/automation.log theo dinh dang thong nhat.
 */
public final class LogUtils {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Path LOG_FILE = Paths.get(ConfigReader.getLogDir(), "automation.log");
    private static final Object LOCK = new Object();

    static {
        try {
            Files.createDirectories(LOG_FILE.getParent());
            Files.writeString(LOG_FILE, "", StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException ignored) {
        }
    }

    private LogUtils() {
    }

    public static void info(String message) {
        log("INFO", message);
    }

    public static void warn(String message) {
        log("WARN", message);
    }

    public static void error(String message) {
        log("ERROR", message);
    }

    private static void log(String level, String message) {
        String timestamp = LocalDateTime.now().format(TIME_FMT);
        String thread = Thread.currentThread().getName();
        String line = String.format("[%s] [%-5s] [%s] %s", timestamp, level, thread, message);

        synchronized (LOCK) {
            if ("ERROR".equals(level)) {
                System.err.println(line);
            } else {
                System.out.println(line);
            }
            try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(
                    LOG_FILE, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND))) {
                out.println(line);
            } catch (IOException ignored) {
            }
        }
    }
}

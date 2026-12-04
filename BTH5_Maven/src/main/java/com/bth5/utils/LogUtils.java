package com.bth5.utils;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Ghi log ra console và file execution.log trong thư mục logs.
 */
public final class LogUtils {

    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Object FILE_LOCK = new Object();

    private LogUtils() {
    }

    public static void info(String message) {
        writeLog("INFO", message, null, false);
    }

    public static void warn(String message) {
        writeLog("WARN", message, null, false);
    }

    public static void error(String message) {
        writeLog("ERROR", message, null, true);
    }

    public static void error(String message, Throwable throwable) {
        writeLog("ERROR", message, throwable, true);
    }

    private static void writeLog(String level, String message, Throwable throwable, boolean isError) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        String line = String.format("[%s] [%s] %s", timestamp, level, message);

        if (isError) {
            System.err.println(line);
        } else {
            System.out.println(line);
        }

        StringBuilder fileContent = new StringBuilder(line).append(System.lineSeparator());
        if (throwable != null) {
            StringWriter sw = new StringWriter();
            throwable.printStackTrace(new PrintWriter(sw));
            fileContent.append(sw);
        }

        Path logFile = Path.of(ConfigReader.getLogsDir(), "execution.log");
        synchronized (FILE_LOCK) {
            try {
                Path parent = logFile.getParent();
                if (parent != null) {
                    Files.createDirectories(parent);
                }
                Files.writeString(
                    logFile,
                    fileContent.toString(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
                );
            } catch (IOException e) {
                System.err.println("Không thể ghi file log: " + e.getMessage());
            }
        }
    }
}

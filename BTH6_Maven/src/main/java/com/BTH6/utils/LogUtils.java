package com.BTH6.utils;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.BTH6.reports.ReportManager;

/**
 * Tiện ích ghi log ra console, file logs/automation.log và đồng thời đẩy vào ReportManager.
 */
public final class LogUtils {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Object FILE_LOCK = new Object();

    private LogUtils() {
    }

    public static void info(String message) {
        write("INFO", message, false);
    }

    public static void step(String message) {
        write("STEP", message, false);
    }

    public static void warn(String message) {
        write("WARN", message, false);
    }

    public static void error(String message) {
        write("ERROR", message, true);
    }

    public static void error(String message, Throwable throwable) {
        if (throwable == null) {
            error(message);
            return;
        }
        StringWriter sw = new StringWriter();
        throwable.printStackTrace(new PrintWriter(sw));
        write("ERROR", message + System.lineSeparator() + sw, true);
    }

    private static void write(String level, String message, boolean isError) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String formatted = "[" + timestamp + "] [" + level + "] " + message;

        if (isError) {
            System.err.println(formatted);
        } else {
            System.out.println(formatted);
        }

        appendToFile(formatted);
        ReportManager.log(level, message);
    }

    private static void appendToFile(String line) {
        Path logsDir = Paths.get(ConfigReader.getLogsDir());
        Path logFile = logsDir.resolve("automation.log");
        synchronized (FILE_LOCK) {
            try {
                Files.createDirectories(logsDir);
                Files.writeString(
                        logFile,
                        line + System.lineSeparator(),
                        StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.APPEND
                );
            } catch (IOException e) {
                System.err.println("[LogUtils] Không thể ghi log file: " + e.getMessage());
            }
        }
    }
}

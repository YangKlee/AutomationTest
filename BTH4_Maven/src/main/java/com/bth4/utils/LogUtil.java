package com.bth4.utils;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * Centralized execution logger writing formatted entries to console and reports/test-execution.log.
 */
public final class LogUtil {

    private static final Logger LOGGER = configureLogger();

    private LogUtil() {
    }

    private static Logger configureLogger() {
        Logger logger = Logger.getLogger("com.bth4");
        logger.setUseParentHandlers(false);
        logger.setLevel(Level.INFO);

        if (logger.getHandlers().length == 0) {
            Formatter formatter = new SingleLineFormatter();

            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setLevel(Level.INFO);
            consoleHandler.setFormatter(formatter);
            logger.addHandler(consoleHandler);

            try {
                Path reportsDir = Paths.get(ConfigReader.get("reports.dir", "reports"));
                Files.createDirectories(reportsDir);
                Path logFile = reportsDir.resolve("test-execution.log");
                FileHandler fileHandler = new FileHandler(logFile.toString(), false);
                fileHandler.setLevel(Level.INFO);
                fileHandler.setFormatter(formatter);
                logger.addHandler(fileHandler);
            } catch (IOException e) {
                System.err.println("Could not initialize file logger: " + e.getMessage());
            }
        }
        return logger;
    }

    public static void info(String message) {
        LOGGER.info(message);
    }

    public static void warn(String message) {
        LOGGER.warning(message);
    }

    public static void error(String message) {
        LOGGER.severe(message);
    }

    public static void error(String message, Throwable throwable) {
        LOGGER.log(Level.SEVERE, message, throwable);
    }

    private static final class SingleLineFormatter extends Formatter {
        private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter
                .ofPattern("yyyy-MM-dd HH:mm:ss")
                .withZone(ZoneId.systemDefault());

        @Override
        public String format(LogRecord record) {
            String timestamp = TIME_FORMATTER.format(Instant.ofEpochMilli(record.getMillis()));
            StringBuilder sb = new StringBuilder();
            sb.append('[').append(timestamp).append("] [")
                    .append(record.getLevel().getName()).append("] ")
                    .append(formatMessage(record)).append(System.lineSeparator());
            if (record.getThrown() != null) {
                StringWriter sw = new StringWriter();
                record.getThrown().printStackTrace(new PrintWriter(sw));
                sb.append(sw);
            }
            return sb.toString();
        }
    }
}

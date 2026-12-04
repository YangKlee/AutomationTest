package com.BTH3.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Wrapper tiện ích cho SLF4J Logger dùng chung trong dự án BTH3_Maven.
 */
public final class LogUtils {

    private static final Logger DEFAULT_LOGGER = LoggerFactory.getLogger("BTH3");

    private LogUtils() {
    }

    public static Logger getLogger(Class<?> clazz) {
        return LoggerFactory.getLogger(clazz);
    }

    public static void info(String message) {
        DEFAULT_LOGGER.info(message);
    }

    public static void info(String format, Object... arguments) {
        DEFAULT_LOGGER.info(format, arguments);
    }

    public static void debug(String message) {
        DEFAULT_LOGGER.debug(message);
    }

    public static void debug(String format, Object... arguments) {
        DEFAULT_LOGGER.debug(format, arguments);
    }

    public static void warn(String message) {
        DEFAULT_LOGGER.warn(message);
    }

    public static void warn(String format, Object... arguments) {
        DEFAULT_LOGGER.warn(format, arguments);
    }

    public static void error(String message) {
        DEFAULT_LOGGER.error(message);
    }

    public static void error(String message, Throwable throwable) {
        DEFAULT_LOGGER.error(message, throwable);
    }
}

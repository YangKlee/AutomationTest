package com.BTH3.utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Đọc cấu hình từ {@code config/config.properties} theo UTF-8,
 * ưu tiên giá trị truyền qua JVM system property ({@code -Dkey=value}).
 */
public final class ConfigReader {

    private static final String CONFIG_RESOURCE = "config/config.properties";
    private static final Properties PROPERTIES = loadProperties();

    private ConfigReader() {
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        try (InputStream stream = classLoader.getResourceAsStream(CONFIG_RESOURCE)) {
            if (stream == null) {
                throw new IllegalStateException("Không tìm thấy file cấu hình: " + CONFIG_RESOURCE);
            }
            try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                props.load(reader);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Không thể đọc file cấu hình: " + CONFIG_RESOURCE, e);
        }
        return props;
    }

    public static String get(String key) {
        String sysValue = System.getProperty(key);
        if (sysValue != null && !sysValue.trim().isEmpty()) {
            return sysValue.trim();
        }
        String fileValue = PROPERTIES.getProperty(key);
        return fileValue != null ? fileValue.trim() : null;
    }

    public static String getRequired(String key) {
        String value = get(key);
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException("Thiếu key cấu hình bắt buộc: " + key);
        }
        return value;
    }

    public static String getBrowser() {
        String browser = get("browser");
        return (browser == null || browser.isEmpty()) ? "chrome" : browser;
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(get("headless"));
    }

    public static boolean isMaximize() {
        String value = get("maximize");
        return value == null || Boolean.parseBoolean(value);
    }

    public static int getExplicitWaitSeconds() {
        return parseIntOrDefault("explicit.wait.seconds", 15);
    }

    public static int getPageLoadTimeoutSeconds() {
        return parseIntOrDefault("page.load.timeout.seconds", 45);
    }

    public static String getUrl(String key) {
        return getRequired(key);
    }

    public static String getReportsDir() {
        String dir = get("reports.dir");
        return (dir == null || dir.isEmpty()) ? "reports" : dir;
    }

    public static String getScreenshotsDir() {
        String dir = get("screenshots.dir");
        return (dir == null || dir.isEmpty()) ? "reports/screenshots" : dir;
    }

    private static int parseIntOrDefault(String key, int defaultValue) {
        String raw = get(key);
        if (raw == null || raw.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Giá trị số không hợp lệ cho key '" + key + "': " + raw, e);
        }
    }
}

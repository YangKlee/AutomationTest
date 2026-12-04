package com.BTH6.utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Đọc cấu hình môi trường, browser, timeout và đường dẫn từ config/config.properties.
 * Cho phép ghi đè bất kỳ key nào qua JVM System Property (ví dụ: -Dbrowser=edge -Dheadless=true).
 */
public final class ConfigReader {

    private static final String CONFIG_CLASSPATH = "config/config.properties";
    private static final Path CONFIG_FALLBACK_PATH = Paths.get("src", "main", "resources", "config", "config.properties");
    private static final Properties PROPERTIES = new Properties();

    static {
        loadProperties();
    }

    private ConfigReader() {
    }

    private static void loadProperties() {
        try (InputStream stream = openConfigStream();
             InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            PROPERTIES.load(reader);
        } catch (IOException e) {
            throw new IllegalStateException("Không thể đọc file cấu hình: " + CONFIG_CLASSPATH, e);
        }
    }

    private static InputStream openConfigStream() throws IOException {
        InputStream classpathStream = ConfigReader.class.getClassLoader().getResourceAsStream(CONFIG_CLASSPATH);
        if (classpathStream != null) {
            return classpathStream;
        }
        if (Files.exists(CONFIG_FALLBACK_PATH)) {
            return Files.newInputStream(CONFIG_FALLBACK_PATH);
        }
        throw new IOException("Không tìm thấy " + CONFIG_CLASSPATH + " trong classpath hoặc " + CONFIG_FALLBACK_PATH.toAbsolutePath());
    }

    public static String get(String key) {
        return get(key, null);
    }

    public static String get(String key, String defaultValue) {
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.trim().isEmpty()) {
            return systemValue.trim();
        }
        String fileValue = PROPERTIES.getProperty(key);
        if (fileValue != null && !fileValue.trim().isEmpty()) {
            return fileValue.trim();
        }
        return defaultValue;
    }

    public static int getInt(String key, int defaultValue) {
        String raw = get(key);
        if (raw == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String raw = get(key);
        if (raw == null) {
            return defaultValue;
        }
        return Boolean.parseBoolean(raw);
    }

    public static String getBrowser() {
        return get("browser", "chrome");
    }

    public static boolean isHeadless() {
        return getBoolean("headless", false);
    }

    public static int getImplicitWait() {
        return getInt("timeout.implicit", 10);
    }

    public static int getExplicitWait() {
        return getInt("timeout.explicit", 15);
    }

    public static int getPageLoadTimeout() {
        return getInt("timeout.pageLoad", 60);
    }

    public static int getAlertFallbackTimeout() {
        return getInt("timeout.alertFallback", 10);
    }

    public static String getReportsDir() {
        return get("reports.dir", "reports");
    }

    public static String getScreenshotsDir() {
        return get("screenshots.dir", "reports/screenshots");
    }

    public static String getLogsDir() {
        return get("logs.dir", "reports/logs");
    }
}

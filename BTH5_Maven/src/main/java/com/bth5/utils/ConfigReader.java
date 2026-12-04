package com.bth5.utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Đọc cấu hình từ config/config.properties (hỗ trợ ghi đè bằng System Properties).
 */
public final class ConfigReader {

    private static final String RESOURCE_PATH = "config/config.properties";
    private static final Path FALLBACK_PATH = Path.of("src", "test", "resources", "config", "config.properties");
    private static final Properties PROPERTIES = loadProperties();

    private ConfigReader() {
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream is = ConfigReader.class.getClassLoader().getResourceAsStream(RESOURCE_PATH)) {
            if (is != null) {
                props.load(new InputStreamReader(is, StandardCharsets.UTF_8));
                return props;
            }
        } catch (IOException e) {
            throw new IllegalStateException("Không thể đọc file cấu hình từ classpath: " + RESOURCE_PATH, e);
        }

        if (Files.exists(FALLBACK_PATH)) {
            try (InputStream is = Files.newInputStream(FALLBACK_PATH)) {
                props.load(new InputStreamReader(is, StandardCharsets.UTF_8));
                return props;
            } catch (IOException e) {
                throw new IllegalStateException("Không thể đọc file cấu hình: " + FALLBACK_PATH, e);
            }
        }

        throw new IllegalStateException("Không tìm thấy file cấu hình: " + RESOURCE_PATH);
    }

    public static String get(String key) {
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isBlank()) {
            return sysProp.trim();
        }
        String value = PROPERTIES.getProperty(key);
        return value != null ? value.trim() : null;
    }

    public static String get(String key, String defaultValue) {
        String value = get(key);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }

    public static int getInt(String key, int defaultValue) {
        String value = get(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value);
    }

    public static String getBrowser() {
        return get("browser", "chrome");
    }

    public static boolean isHeadless() {
        return getBoolean("headless", false);
    }

    public static int getImplicitWait() {
        return getInt("implicit.wait", 10);
    }

    public static int getExplicitWait() {
        return getInt("explicit.wait", 10);
    }

    public static int getPageLoadTimeout() {
        return getInt("page.load.timeout", 30);
    }

    public static String getGoogleUrl() {
        return get("google.url", "https://www.google.com");
    }

    public static String getFlipkartUrl() {
        return get("flipkart.url", "https://www.flipkart.com");
    }

    public static String getFlipkartCartUrl() {
        return get("flipkart.cart.url", "https://www.flipkart.com/viewcart");
    }

    public static String getSnapdealUrl() {
        return get("snapdeal.url", "https://www.snapdeal.com");
    }

    public static String getSnapdealCartUrl() {
        return get("snapdeal.cart.url", "https://www.snapdeal.com/checkout");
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

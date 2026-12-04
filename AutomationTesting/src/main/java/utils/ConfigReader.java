package utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Doc cau hinh tu src/main/resources/config.properties va ho tro ghi de qua System properties (-D...).
 */
public final class ConfigReader {

    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream is = ConfigReader.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (is == null) {
                throw new IllegalStateException("Khong tim thay file cau hinh: " + CONFIG_FILE);
            }
            PROPERTIES.load(is);
        } catch (IOException e) {
            throw new IllegalStateException("Loi khi doc file cau hinh: " + CONFIG_FILE, e);
        }
    }

    private ConfigReader() {
    }

    public static String getProperty(String key, String defaultValue) {
        String sysValue = System.getProperty(key);
        if (sysValue != null && !sysValue.trim().isEmpty()) {
            return sysValue.trim();
        }
        String fileValue = PROPERTIES.getProperty(key);
        if (fileValue != null && !fileValue.trim().isEmpty()) {
            return fileValue.trim();
        }
        return defaultValue;
    }

    public static String getBaseUrl() {
        String alt = System.getProperty("baseUrl");
        String url = (alt != null && !alt.trim().isEmpty())
                ? alt.trim()
                : getProperty("base.url", "https://automationexercise.com");
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public static String getBrowser() {
        return getProperty("browser", "chrome");
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(getProperty("headless", "false"));
    }

    public static int getExplicitWait() {
        return parseIntProperty("explicit.wait", 15);
    }

    public static int getImplicitWait() {
        return parseIntProperty("implicit.wait", 0);
    }

    public static int getPageLoadTimeout() {
        return parseIntProperty("page.load.timeout", 30);
    }

    public static String getScreenshotDir() {
        return getProperty("screenshot.dir", "target/screenshots");
    }

    public static String getReportDir() {
        return getProperty("report.dir", "target/reports");
    }

    public static String getLogDir() {
        return getProperty("log.dir", "target/logs");
    }

    private static int parseIntProperty(String key, int defaultValue) {
        try {
            return Integer.parseInt(getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}

package com.bth4.utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Reads configuration properties from classpath config/config.properties with
 * fallback to src/test/resources/config/config.properties and System property overrides.
 */
public final class ConfigReader {

    private static final String CONFIG_RESOURCE = "config/config.properties";
    private static final Path CONFIG_FALLBACK_PATH = Paths.get("src", "test", "resources", "config", "config.properties");
    private static final Properties PROPERTIES = new Properties();

    static {
        loadProperties();
    }

    private ConfigReader() {
    }

    private static void loadProperties() {
        try (InputStream is = openConfigStream()) {
            if (is == null) {
                throw new IllegalStateException("Configuration file not found: " + CONFIG_RESOURCE);
            }
            try (InputStreamReader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
                PROPERTIES.load(reader);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load configuration properties", e);
        }
    }

    private static InputStream openConfigStream() throws IOException {
        InputStream classpathStream = Thread.currentThread().getContextClassLoader()
                .getResourceAsStream(CONFIG_RESOURCE);
        if (classpathStream != null) {
            return classpathStream;
        }
        if (Files.exists(CONFIG_FALLBACK_PATH)) {
            return Files.newInputStream(CONFIG_FALLBACK_PATH);
        }
        return null;
    }

    public static String get(String key) {
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.trim().isEmpty()) {
            return systemValue.trim();
        }
        String value = PROPERTIES.getProperty(key);
        return value != null ? value.trim() : null;
    }

    public static String get(String key, String defaultValue) {
        String value = get(key);
        return (value == null || value.isEmpty()) ? defaultValue : value;
    }

    public static int getInt(String key, int defaultValue) {
        String value = get(key);
        if (value == null || value.isEmpty()) {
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
        if (value == null || value.isEmpty()) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value);
    }
}

package com.BTH3.utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Đọc dữ liệu kiểm thử từ thư mục {@code testdata/} trên classpath theo mã hóa UTF-8.
 */
public final class TestDataReader {

    private static final String TESTDATA_PREFIX = "testdata/";
    private static final Map<String, Properties> CACHE = new ConcurrentHashMap<>();

    private TestDataReader() {
    }

    public static String getString(String fileName, String key) {
        Properties props = loadFile(fileName);
        String value = props.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException(
                    "Không tìm thấy key '" + key + "' trong file testdata: " + fileName);
        }
        return value.trim();
    }

    public static int getInt(String fileName, String key) {
        String raw = getString(fileName, key);
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Giá trị không phải số nguyên cho key '" + key + "' trong " + fileName + ": " + raw, e);
        }
    }

    private static Properties loadFile(String fileName) {
        return CACHE.computeIfAbsent(fileName, name -> {
            String resourcePath = TESTDATA_PREFIX + name;
            Properties props = new Properties();
            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
            try (InputStream stream = classLoader.getResourceAsStream(resourcePath)) {
                if (stream == null) {
                    throw new IllegalArgumentException("Không tìm thấy file testdata: " + resourcePath);
                }
                try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                    props.load(reader);
                }
            } catch (IOException e) {
                throw new IllegalStateException("Không thể đọc file testdata: " + resourcePath, e);
            }
            return props;
        });
    }
}

package com.bth4.utils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.json.Json;

/**
 * Reads structured JSON test data from testdata/testdata.json using dot-separated keys.
 */
public final class TestDataReader {

    private static final String DATA_RESOURCE = "testdata/testdata.json";
    private static final Path DATA_FALLBACK_PATH = Paths.get("src", "test", "resources", "testdata", "testdata.json");
    private static final Map<String, Object> DATA = loadData();

    private TestDataReader() {
    }

    private static Map<String, Object> loadData() {
        try (InputStream is = openDataStream()) {
            if (is == null) {
                throw new IllegalStateException("Test data file not found: " + DATA_RESOURCE);
            }
            String content = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            Map<String, Object> parsed = new Json().toType(content, Json.MAP_TYPE);
            return parsed != null ? parsed : Collections.emptyMap();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load test data JSON", e);
        }
    }

    private static InputStream openDataStream() throws IOException {
        InputStream classpathStream = Thread.currentThread().getContextClassLoader()
                .getResourceAsStream(DATA_RESOURCE);
        if (classpathStream != null) {
            return classpathStream;
        }
        if (Files.exists(DATA_FALLBACK_PATH)) {
            return Files.newInputStream(DATA_FALLBACK_PATH);
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static Object getValue(String path) {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("Test data path must not be blank");
        }
        String[] segments = path.split("\\.");
        Object current = DATA;
        for (String segment : segments) {
            if (!(current instanceof Map)) {
                throw new IllegalArgumentException("Test data path not found: " + path);
            }
            Map<String, Object> map = (Map<String, Object>) current;
            if (!map.containsKey(segment)) {
                throw new IllegalArgumentException("Missing test data key '" + segment + "' in path: " + path);
            }
            current = map.get(segment);
        }
        return current;
    }

    public static String getString(String path) {
        Object value = getValue(path);
        return value != null ? String.valueOf(value) : null;
    }

    public static int getInt(String path) {
        Object value = getValue(path);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return Integer.parseInt(String.valueOf(value));
    }

    public static List<String> getStringList(String path) {
        Object value = getValue(path);
        if (!(value instanceof List<?>)) {
            throw new IllegalArgumentException("Test data path is not a list: " + path);
        }
        List<?> rawList = (List<?>) value;
        List<String> result = new ArrayList<>(rawList.size());
        for (Object item : rawList) {
            result.add(String.valueOf(item));
        }
        return Collections.unmodifiableList(result);
    }
}

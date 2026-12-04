package com.BTH6.utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Đọc dữ liệu kiểm thử dạng JSON từ testdata/testdata.json theo đường dẫn phân cấp (dot-path).
 */
public final class TestDataReader {

    private static final String TESTDATA_CLASSPATH = "testdata/testdata.json";
    private static final Path TESTDATA_FALLBACK_PATH = Paths.get("src", "test", "resources", "testdata", "testdata.json");
    private static final JsonObject ROOT_OBJECT = loadJson();

    private TestDataReader() {
    }

    private static JsonObject loadJson() {
        try (InputStream stream = openTestDataStream();
             InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            JsonElement parsed = JsonParser.parseReader(reader);
            if (parsed == null || !parsed.isJsonObject()) {
                throw new IllegalStateException("File testdata.json không phải JSON object hợp lệ.");
            }
            return parsed.getAsJsonObject();
        } catch (IOException e) {
            throw new IllegalStateException("Không thể đọc file test data: " + TESTDATA_CLASSPATH, e);
        }
    }

    private static InputStream openTestDataStream() throws IOException {
        InputStream classpathStream = TestDataReader.class.getClassLoader().getResourceAsStream(TESTDATA_CLASSPATH);
        if (classpathStream != null) {
            return classpathStream;
        }
        if (Files.exists(TESTDATA_FALLBACK_PATH)) {
            return Files.newInputStream(TESTDATA_FALLBACK_PATH);
        }
        throw new IOException("Không tìm thấy " + TESTDATA_CLASSPATH + " trong classpath hoặc " + TESTDATA_FALLBACK_PATH.toAbsolutePath());
    }

    private static JsonElement resolvePath(String path) {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("Đường dẫn test data không được rỗng.");
        }
        String[] segments = path.split("\\.");
        JsonElement current = ROOT_OBJECT;
        for (String segment : segments) {
            if (current == null || !current.isJsonObject()) {
                throw new IllegalArgumentException("Không tìm thấy khóa '" + path + "' trong testdata.json (dừng tại '" + segment + "').");
            }
            JsonObject obj = current.getAsJsonObject();
            if (!obj.has(segment)) {
                throw new IllegalArgumentException("Không tìm thấy khóa '" + path + "' trong testdata.json (thiếu '" + segment + "').");
            }
            current = obj.get(segment);
        }
        if (current == null || current.isJsonNull()) {
            throw new IllegalArgumentException("Giá trị của khóa '" + path + "' trong testdata.json bị null.");
        }
        return current;
    }

    public static String getString(String path) {
        return resolvePath(path).getAsString();
    }

    public static int getInt(String path) {
        return resolvePath(path).getAsInt();
    }

    public static boolean getBoolean(String path) {
        return resolvePath(path).getAsBoolean();
    }
}

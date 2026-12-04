package com.bth5.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Đọc dữ liệu kiểm thử từ file CSV (testdata/search_data.csv).
 */
public final class TestDataReader {

    public record SearchTestData(String site, String keyword, String expectedTitleKeyword) {
    }

    private static final String RESOURCE_PATH = "testdata/search_data.csv";
    private static final Path FALLBACK_PATH = Path.of("src", "test", "resources", "testdata", "search_data.csv");

    private TestDataReader() {
    }

    public static List<SearchTestData> getAllSearchData() {
        List<SearchTestData> results = new ArrayList<>();
        try (BufferedReader reader = openReader()) {
            String line;
            boolean isHeader = true;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                String[] parts = trimmed.split(",", -1);
                if (parts.length < 3) {
                    throw new IllegalStateException("Dòng CSV không hợp lệ: " + line);
                }
                results.add(new SearchTestData(
                    parts[0].trim(),
                    parts[1].trim(),
                    parts[2].trim()
                ));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Không thể đọc dữ liệu test từ: " + RESOURCE_PATH, e);
        }
        return Collections.unmodifiableList(results);
    }

    public static SearchTestData getSearchData(String site) {
        if (site == null || site.isBlank()) {
            throw new IllegalArgumentException("Tên site không được để trống");
        }
        return getAllSearchData().stream()
            .filter(data -> data.site().equalsIgnoreCase(site.trim()))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy test data cho site: " + site));
    }

    public static String getSearchKeyword(String site) {
        return getSearchData(site).keyword();
    }

    private static BufferedReader openReader() throws IOException {
        InputStream is = TestDataReader.class.getClassLoader().getResourceAsStream(RESOURCE_PATH);
        if (is != null) {
            return new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
        }
        if (Files.exists(FALLBACK_PATH)) {
            return Files.newBufferedReader(FALLBACK_PATH, StandardCharsets.UTF_8);
        }
        throw new IllegalStateException("Không tìm thấy file test data: " + RESOURCE_PATH);
    }
}

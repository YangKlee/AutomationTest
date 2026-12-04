package utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tien ich doc file CSV UTF-8 (ho tro BOM va cac truong co dau ngoac kep).
 */
public final class CsvUtils {

    private CsvUtils() {
    }

    public static List<Map<String, String>> readCsv(String resourceOrFilePath) {
        List<Map<String, String>> records = new ArrayList<>();
        try (InputStream is = ResourceUtils.openResourceOrFile(resourceOrFilePath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {

            String headerLine = reader.readLine();
            if (headerLine == null) {
                return records;
            }
            if (headerLine.startsWith("\uFEFF")) {
                headerLine = headerLine.substring(1);
            }

            List<String> headers = parseCsvLine(headerLine);
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                List<String> values = parseCsvLine(line);
                Map<String, String> rowMap = new LinkedHashMap<>();
                boolean hasValue = false;
                for (int i = 0; i < headers.size(); i++) {
                    String key = headers.get(i).trim();
                    if (key.isEmpty()) {
                        continue;
                    }
                    String val = i < values.size() ? values.get(i).trim() : "";
                    if (!val.isEmpty()) {
                        hasValue = true;
                    }
                    rowMap.put(key, val);
                }
                if (hasValue) {
                    records.add(rowMap);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Loi khi doc file CSV: " + resourceOrFilePath, e);
        }
        return records;
    }

    private static List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        fields.add(current.toString());
        return fields;
    }
}

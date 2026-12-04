package utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/**
 * Tien ich doc va ghi du lieu kiem thu dinh dang Excel (.xls / .xlsx) bang Apache POI.
 */
public final class ExcelUtils {

    private ExcelUtils() {
    }

    public static final class SheetContent {
        private final List<String> headers;
        private final List<List<String>> rows;

        public SheetContent(List<String> headers, List<List<String>> rows) {
            this.headers = headers;
            this.rows = rows;
        }

        public List<String> getHeaders() {
            return headers;
        }

        public List<List<String>> getRows() {
            return rows;
        }
    }

    public static List<Map<String, String>> readSheet(String resourceOrFilePath, String sheetName) {
        List<Map<String, String>> records = new ArrayList<>();
        try (InputStream is = ResourceUtils.openResourceOrFile(resourceOrFilePath);
             Workbook workbook = WorkbookFactory.create(is)) {

            Sheet sheet = (sheetName != null && !sheetName.trim().isEmpty())
                    ? workbook.getSheet(sheetName.trim())
                    : workbook.getSheetAt(0);
            if (sheet == null) {
                throw new IllegalArgumentException(
                        "Khong tim thay sheet '" + sheetName + "' trong file: " + resourceOrFilePath);
            }

            Row headerRow = sheet.getRow(sheet.getFirstRowNum());
            if (headerRow == null) {
                return records;
            }

            DataFormatter formatter = new DataFormatter();
            int colCount = headerRow.getLastCellNum();
            List<String> headers = new ArrayList<>(colCount);
            for (int c = 0; c < colCount; c++) {
                headers.add(formatter.formatCellValue(headerRow.getCell(c)).trim());
            }

            for (int r = sheet.getFirstRowNum() + 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }
                Map<String, String> rowMap = new LinkedHashMap<>();
                boolean hasNonEmptyValue = false;
                for (int c = 0; c < headers.size(); c++) {
                    String header = headers.get(c);
                    if (header.isEmpty()) {
                        continue;
                    }
                    Cell cell = row.getCell(c);
                    String value = cell == null ? "" : formatter.formatCellValue(cell).trim();
                    if (!value.isEmpty()) {
                        hasNonEmptyValue = true;
                    }
                    rowMap.put(header, value);
                }
                if (hasNonEmptyValue) {
                    records.add(rowMap);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Loi khi doc file Excel: " + resourceOrFilePath, e);
        }
        return records;
    }

    public static void writeXlsWorkbook(Path outputPath, Map<String, SheetContent> sheets) {
        try {
            if (outputPath.getParent() != null) {
                Files.createDirectories(outputPath.getParent());
            }
            try (HSSFWorkbook workbook = new HSSFWorkbook();
                 OutputStream os = Files.newOutputStream(outputPath)) {

                CellStyle headerStyle = workbook.createCellStyle();
                Font boldFont = workbook.createFont();
                boldFont.setBold(true);
                headerStyle.setFont(boldFont);

                for (Map.Entry<String, SheetContent> entry : sheets.entrySet()) {
                    Sheet sheet = workbook.createSheet(entry.getKey());
                    SheetContent content = entry.getValue();

                    Row headerRow = sheet.createRow(0);
                    List<String> headers = content.getHeaders();
                    for (int c = 0; c < headers.size(); c++) {
                        Cell cell = headerRow.createCell(c);
                        cell.setCellValue(headers.get(c));
                        cell.setCellStyle(headerStyle);
                    }

                    List<List<String>> rows = content.getRows();
                    for (int r = 0; r < rows.size(); r++) {
                        Row dataRow = sheet.createRow(r + 1);
                        List<String> values = rows.get(r);
                        for (int c = 0; c < values.size(); c++) {
                            dataRow.createCell(c).setCellValue(values.get(c) != null ? values.get(c) : "");
                        }
                    }

                    for (int c = 0; c < headers.size(); c++) {
                        sheet.autoSizeColumn(c);
                    }
                }
                workbook.write(os);
            }
        } catch (IOException e) {
            throw new RuntimeException("Loi khi ghi file Excel .xls: " + outputPath, e);
        }
    }
}

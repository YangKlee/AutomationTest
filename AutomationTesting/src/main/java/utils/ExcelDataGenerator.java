package utils;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import utils.ExcelUtils.SheetContent;

/**
 * Cong cu tao cac file du lieu kiem thu dinh dang Excel 97-2003 (.xls) chuan nhi phan bang Apache POI HSSF.
 */
public final class ExcelDataGenerator {

    private static final Path TEST_DATA_DIR = Paths.get("src", "test", "resources", "testdata");

    private ExcelDataGenerator() {
    }

    public static void main(String[] args) {
        generateRegisterExcel();
        generateLoginExcel();
        generateSearchExcel();
        System.out.println("Da tao thanh cong cac file .xls tai: " + TEST_DATA_DIR.toAbsolutePath());
    }

    private static void generateRegisterExcel() {
        List<String> headers = Arrays.asList(
                "testCase", "name", "email", "password", "title", "day", "month", "year",
                "newsletter", "optin", "firstName", "lastName", "company", "address1",
                "address2", "country", "state", "city", "zipcode", "mobileNumber"
        );

        List<List<String>> registerRows = Collections.singletonList(
                Arrays.asList(
                        "TC_REG_XLS_01", "Excel Auto User", "pom_reg_xls_{unique}@example.com",
                        "Pass@12345", "Mr", "10", "May", "1995",
                        "true", "false", "Excel", "User", "QA Studio", "789 POM Blvd",
                        "Unit 12", "United States", "Texas", "Austin", "73301", "0987654321"
                )
        );

        List<List<String>> duplicateRows = Collections.singletonList(
                Arrays.asList(
                        "TC_REG_DUP_01", "Duplicate Check User", "pom_dup_xls_{unique}@example.com",
                        "Pass@12345", "Mr", "5", "March", "1994",
                        "false", "false", "Dup", "User", "QA Studio", "101 Dup Road",
                        "Suite 2", "Singapore", "Central", "Singapore", "018956", "0909876543"
                )
        );

        Map<String, SheetContent> sheets = new LinkedHashMap<>();
        sheets.put("RegisterUsers", new SheetContent(headers, registerRows));
        sheets.put("DuplicateEmail", new SheetContent(headers, duplicateRows));
        ExcelUtils.writeXlsWorkbook(TEST_DATA_DIR.resolve("register_users.xls"), sheets);
    }

    private static void generateLoginExcel() {
        List<String> headers = Arrays.asList(
                "testCase", "email", "password", "expectedName", "expectedResult", "expectedErrorMessage"
        );
        List<List<String>> rows = Arrays.asList(
                Arrays.asList(
                        "TC_LOGIN_XLS_01", "pom_login_{runId}@example.com", "Password@123",
                        "Auto Login User", "SUCCESS", ""
                ),
                Arrays.asList(
                        "TC_LOGIN_XLS_02", "nonexistent_xls_99999@example.com", "WrongPass!123",
                        "", "FAILURE", "Your email or password is incorrect!"
                )
        );

        Map<String, SheetContent> sheets = new LinkedHashMap<>();
        sheets.put("LoginUsers", new SheetContent(headers, rows));
        ExcelUtils.writeXlsWorkbook(TEST_DATA_DIR.resolve("login_users.xls"), sheets);
    }

    private static void generateSearchExcel() {
        List<String> headers = Arrays.asList(
                "testCase", "keyword", "expectResults", "expectedMatchText"
        );
        List<List<String>> rows = Arrays.asList(
                Arrays.asList("TC_SEARCH_XLS_01", "Tshirt", "true", "Shirt"),
                Arrays.asList("TC_SEARCH_XLS_02", "Dress", "true", "Dress"),
                Arrays.asList("TC_SEARCH_XLS_03", "no_such_item_xls_888", "false", "")
        );

        Map<String, SheetContent> sheets = new LinkedHashMap<>();
        sheets.put("SearchProducts", new SheetContent(headers, rows));
        ExcelUtils.writeXlsWorkbook(TEST_DATA_DIR.resolve("search_data.xls"), sheets);
    }
}

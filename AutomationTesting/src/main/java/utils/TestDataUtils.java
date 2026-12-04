package utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Chuyen doi du lieu tho tu .xls va .csv thanh cac doi tuong model va Object[][] cho TestNG @DataProvider.
 */
public final class TestDataUtils {

    public static final String REGISTER_EXCEL_PATH = "testdata/register_users.xls";
    public static final String REGISTER_CSV_PATH = "testdata/register_users.csv";
    public static final String LOGIN_EXCEL_PATH = "testdata/login_users.xls";
    public static final String LOGIN_CSV_PATH = "testdata/login_users.csv";
    public static final String SEARCH_EXCEL_PATH = "testdata/search_data.xls";
    public static final String SEARCH_CSV_PATH = "testdata/search_data.csv";

    private static final String RUN_ID = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now());
    private static final AtomicInteger UNIQUE_SEQ = new AtomicInteger(1);

    private TestDataUtils() {
    }

    public static String resolvePlaceholders(String raw) {
        if (raw == null) {
            return "";
        }
        String resolved = raw.replace("{runId}", RUN_ID);
        if (resolved.contains("{unique}")) {
            resolved = resolved.replace("{unique}", RUN_ID + "_" + UNIQUE_SEQ.getAndIncrement());
        }
        return resolved.trim();
    }

    public static UserData getSeedLoginUser() {
        return new UserData(
                "SEED_LOGIN_USER",
                "Auto Login User",
                resolvePlaceholders("pom_login_{runId}@example.com"),
                "Password@123",
                "Mr",
                "15",
                "May",
                "1996",
                false,
                false,
                "Auto",
                "LoginUser",
                "Automation Lab",
                "123 Test Street",
                "Suite 100",
                "United States",
                "California",
                "Los Angeles",
                "90001",
                "0901234567"
        );
    }

    public static Object[][] getRegisterUsersFromExcel(String sheetName) {
        return toUserDataArray(ExcelUtils.readSheet(REGISTER_EXCEL_PATH, sheetName));
    }

    public static Object[][] getRegisterUsersFromCsv() {
        return toUserDataArray(CsvUtils.readCsv(REGISTER_CSV_PATH));
    }

    public static Object[][] getLoginDataFromCsv() {
        return toLoginDataArray(CsvUtils.readCsv(LOGIN_CSV_PATH));
    }

    public static Object[][] getLoginDataFromExcel(String sheetName) {
        return toLoginDataArray(ExcelUtils.readSheet(LOGIN_EXCEL_PATH, sheetName));
    }

    public static Object[][] getSearchDataFromCsv() {
        return toSearchDataArray(CsvUtils.readCsv(SEARCH_CSV_PATH));
    }

    public static Object[][] getSearchDataFromExcel(String sheetName) {
        return toSearchDataArray(ExcelUtils.readSheet(SEARCH_EXCEL_PATH, sheetName));
    }

    private static Object[][] toUserDataArray(List<Map<String, String>> rows) {
        Object[][] data = new Object[rows.size()][1];
        for (int i = 0; i < rows.size(); i++) {
            Map<String, String> row = rows.get(i);
            data[i][0] = new UserData(
                    get(row, "testCase"),
                    resolvePlaceholders(get(row, "name")),
                    resolvePlaceholders(get(row, "email")),
                    get(row, "password"),
                    get(row, "title"),
                    get(row, "day"),
                    get(row, "month"),
                    get(row, "year"),
                    Boolean.parseBoolean(get(row, "newsletter")),
                    Boolean.parseBoolean(get(row, "optin")),
                    get(row, "firstName"),
                    get(row, "lastName"),
                    get(row, "company"),
                    get(row, "address1"),
                    get(row, "address2"),
                    get(row, "country"),
                    get(row, "state"),
                    get(row, "city"),
                    get(row, "zipcode"),
                    get(row, "mobileNumber")
            );
        }
        return data;
    }

    private static Object[][] toLoginDataArray(List<Map<String, String>> rows) {
        Object[][] data = new Object[rows.size()][1];
        for (int i = 0; i < rows.size(); i++) {
            Map<String, String> row = rows.get(i);
            data[i][0] = new LoginData(
                    get(row, "testCase"),
                    resolvePlaceholders(get(row, "email")),
                    get(row, "password"),
                    get(row, "expectedName"),
                    get(row, "expectedResult"),
                    get(row, "expectedErrorMessage")
            );
        }
        return data;
    }

    private static Object[][] toSearchDataArray(List<Map<String, String>> rows) {
        Object[][] data = new Object[rows.size()][1];
        for (int i = 0; i < rows.size(); i++) {
            Map<String, String> row = rows.get(i);
            data[i][0] = new SearchData(
                    get(row, "testCase"),
                    get(row, "keyword"),
                    Boolean.parseBoolean(get(row, "expectResults")),
                    get(row, "expectedMatchText")
            );
        }
        return data;
    }

    private static String get(Map<String, String> row, String key) {
        String val = row.get(key);
        return val != null ? val.trim() : "";
    }
}

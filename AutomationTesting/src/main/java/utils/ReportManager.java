package utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.testng.ITestResult;

/**
 * Thu thap ket qua kiem thu TestNG va xuat bao cao HTML tong hop tai target/reports/test-report.html.
 */
public final class ReportManager {

    private static final List<TestRecord> RECORDS = Collections.synchronizedList(new ArrayList<>());
    private static final DateTimeFormatter REPORT_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ReportManager() {
    }

    private static final class TestRecord {
        final String testClass;
        final String testMethod;
        final String parameters;
        final String status;
        final long durationMs;
        final String errorMessage;
        final String screenshotPath;

        TestRecord(String testClass, String testMethod, String parameters, String status,
                   long durationMs, String errorMessage, String screenshotPath) {
            this.testClass = testClass;
            this.testMethod = testMethod;
            this.parameters = parameters;
            this.status = status;
            this.durationMs = durationMs;
            this.errorMessage = errorMessage;
            this.screenshotPath = screenshotPath;
        }
    }

    public static void clearRecords() {
        RECORDS.clear();
    }

    public static void recordResult(ITestResult result, String status, String screenshotPath) {
        String className = result.getTestClass() != null ? result.getTestClass().getRealClass().getSimpleName() : "";
        String methodName = result.getMethod() != null ? result.getMethod().getMethodName() : "";
        Object[] params = result.getParameters();
        String paramText = (params != null && params.length > 0) ? Arrays.toString(params) : "-";
        long duration = Math.max(0L, result.getEndMillis() - result.getStartMillis());
        String error = result.getThrowable() != null ? result.getThrowable().toString() : "";

        RECORDS.add(new TestRecord(className, methodName, paramText, status, duration, error, screenshotPath));
    }

    public static Path generateHtmlReport() {
        Path reportPath = Paths.get(ConfigReader.getReportDir(), "test-report.html");
        try {
            Files.createDirectories(reportPath.getParent());

            int total = RECORDS.size();
            long passed = RECORDS.stream().filter(r -> "PASS".equals(r.status)).count();
            long failed = RECORDS.stream().filter(r -> "FAIL".equals(r.status)).count();
            long skipped = RECORDS.stream().filter(r -> "SKIP".equals(r.status)).count();
            long totalMs = RECORDS.stream().mapToLong(r -> r.durationMs).sum();

            StringBuilder html = new StringBuilder();
            html.append("<!DOCTYPE html><html lang='vi'><head><meta charset='UTF-8'>")
                .append("<title>AutomationExercise TestNG POM Report</title>")
                .append("<style>")
                .append("body{font-family:Segoe UI,Arial,sans-serif;margin:24px;background:#f7f9fc;color:#222;}")
                .append("h1{margin-bottom:6px;color:#1b365d;}")
                .append(".meta{color:#555;margin-bottom:18px;font-size:14px;}")
                .append(".cards{display:flex;gap:14px;margin-bottom:20px;flex-wrap:wrap;}")
                .append(".card{background:#fff;border-radius:8px;padding:12px 18px;box-shadow:0 1px 4px rgba(0,0,0,.08);min-width:130px;}")
                .append(".card b{display:block;font-size:22px;margin-top:4px;}")
                .append("table{width:100%;border-collapse:collapse;background:#fff;box-shadow:0 1px 4px rgba(0,0,0,.08);}")
                .append("th,td{padding:10px 12px;border-bottom:1px solid #e6ebf1;text-align:left;font-size:13px;vertical-align:top;}")
                .append("th{background:#1b365d;color:#fff;}")
                .append(".PASS{color:#157347;font-weight:700;}")
                .append(".FAIL{color:#bb2d3b;font-weight:700;}")
                .append(".SKIP{color:#b58105;font-weight:700;}")
                .append(".err{color:#842029;white-space:pre-wrap;max-width:420px;word-break:break-word;}")
                .append("</style></head><body>");

            html.append("<h1>AutomationExercise - Selenium POM &amp; TestNG Report</h1>")
                .append("<div class='meta'>Generated: ").append(LocalDateTime.now().format(REPORT_TIME_FMT))
                .append(" | Base URL: ").append(escapeHtml(ConfigReader.getBaseUrl()))
                .append(" | Browser: ").append(escapeHtml(ConfigReader.getBrowser()))
                .append(" | Headless: ").append(ConfigReader.isHeadless())
                .append("</div>");

            html.append("<div class='cards'>")
                .append("<div class='card'>Total<b>").append(total).append("</b></div>")
                .append("<div class='card'>Passed<b class='PASS'>").append(passed).append("</b></div>")
                .append("<div class='card'>Failed<b class='FAIL'>").append(failed).append("</b></div>")
                .append("<div class='card'>Skipped<b class='SKIP'>").append(skipped).append("</b></div>")
                .append("<div class='card'>Duration<b>").append(String.format("%.2f s", totalMs / 1000.0)).append("</b></div>")
                .append("</div>");

            html.append("<table><thead><tr>")
                .append("<th>#</th><th>Test Class</th><th>Test Method</th><th>Parameters</th>")
                .append("<th>Status</th><th>Duration (ms)</th><th>Details / Error</th><th>Screenshot</th>")
                .append("</tr></thead><tbody>");

            synchronized (RECORDS) {
                for (int i = 0; i < RECORDS.size(); i++) {
                    TestRecord r = RECORDS.get(i);
                    html.append("<tr>")
                        .append("<td>").append(i + 1).append("</td>")
                        .append("<td>").append(escapeHtml(r.testClass)).append("</td>")
                        .append("<td>").append(escapeHtml(r.testMethod)).append("</td>")
                        .append("<td>").append(escapeHtml(r.parameters)).append("</td>")
                        .append("<td class='").append(escapeHtml(r.status)).append("'>").append(escapeHtml(r.status)).append("</td>")
                        .append("<td>").append(r.durationMs).append("</td>")
                        .append("<td class='err'>").append(r.errorMessage.isEmpty() ? "-" : escapeHtml(r.errorMessage)).append("</td>")
                        .append("<td>").append(formatScreenshotCell(reportPath, r.screenshotPath)).append("</td>")
                        .append("</tr>");
                }
            }

            html.append("</tbody></table></body></html>");
            Files.writeString(reportPath, html.toString(), StandardCharsets.UTF_8);
            LogUtils.info("Da xuat bao cao HTML tai: " + reportPath.toAbsolutePath());
        } catch (IOException e) {
            LogUtils.error("Khong the ghi bao cao HTML: " + e.getMessage());
        }
        return reportPath;
    }

    private static String formatScreenshotCell(Path reportPath, String screenshotPath) {
        if (screenshotPath == null || screenshotPath.isEmpty()) {
            return "-";
        }
        try {
            Path rel = reportPath.getParent().toAbsolutePath().relativize(Paths.get(screenshotPath).toAbsolutePath());
            String href = rel.toString().replace('\\', '/');
            return "<a href='" + escapeHtml(href) + "' target='_blank'>View</a>";
        } catch (Exception e) {
            return escapeHtml(screenshotPath);
        }
    }

    private static String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}

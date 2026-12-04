package com.BTH6.reports;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.BTH6.utils.ConfigReader;

/**
 * Quản lý kết quả chạy test theo thread và xuất báo cáo HTML tổng hợp tại reports/TestReport.html.
 */
public final class ReportManager {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final List<TestRecord> TEST_RECORDS = Collections.synchronizedList(new ArrayList<>());
    private static final ThreadLocal<TestRecord> CURRENT_TEST = new ThreadLocal<>();

    private static volatile String suiteName = "BTH6 Automation Suite";
    private static volatile String browserName = ConfigReader.getBrowser();
    private static volatile String suiteStartedAt = LocalDateTime.now().format(TIME_FORMATTER);
    private static volatile boolean initialized = false;

    private ReportManager() {
    }

    public static synchronized void initSuite(String name, String browser) {
        TEST_RECORDS.clear();
        CURRENT_TEST.remove();
        suiteName = (name != null && !name.trim().isEmpty()) ? name.trim() : "BTH6 Automation Suite";
        browserName = (browser != null && !browser.trim().isEmpty()) ? browser.trim() : ConfigReader.getBrowser();
        suiteStartedAt = LocalDateTime.now().format(TIME_FORMATTER);
        initialized = true;
    }

    private static synchronized void ensureInitialized() {
        if (!initialized) {
            initSuite("BTH6 Automation Suite", ConfigReader.getBrowser());
        }
    }

    public static void startTest(String className, String methodName) {
        ensureInitialized();
        TestRecord record = new TestRecord(className, methodName);
        CURRENT_TEST.set(record);
        TEST_RECORDS.add(record);
    }

    public static void log(String level, String message) {
        TestRecord record = CURRENT_TEST.get();
        if (record != null) {
            String timestamp = LocalDateTime.now().format(TIME_FORMATTER);
            record.logs.add("[" + timestamp + "] [" + level + "] " + message);
        }
    }

    public static void endTest(String status, long durationMs, Throwable error, String screenshotRelPath) {
        TestRecord record = CURRENT_TEST.get();
        if (record != null) {
            record.status = status;
            record.durationMs = durationMs;
            record.screenshotRelativePath = screenshotRelPath;
            if (error != null) {
                record.errorMessage = error.getMessage() != null ? error.getMessage() : error.getClass().getName();
                StringWriter sw = new StringWriter();
                error.printStackTrace(new PrintWriter(sw));
                record.stackTrace = sw.toString();
            }
        }
        CURRENT_TEST.remove();
    }

    public static synchronized Path flushReport() {
        ensureInitialized();
        Path reportsDir = Paths.get(ConfigReader.getReportsDir());
        try {
            Files.createDirectories(reportsDir);
        } catch (IOException e) {
            throw new IllegalStateException("Không thể tạo thư mục báo cáo: " + reportsDir.toAbsolutePath(), e);
        }

        Path reportFile = reportsDir.resolve("TestReport.html");
        String html = buildHtmlReport();
        try {
            Files.writeString(reportFile, html, StandardCharsets.UTF_8);
            return reportFile;
        } catch (IOException e) {
            throw new IllegalStateException("Không thể ghi file báo cáo HTML: " + reportFile.toAbsolutePath(), e);
        }
    }

    private static String buildHtmlReport() {
        List<TestRecord> snapshot;
        synchronized (TEST_RECORDS) {
            snapshot = new ArrayList<>(TEST_RECORDS);
        }

        int total = snapshot.size();
        int passed = 0;
        int failed = 0;
        int skipped = 0;
        long totalDurationMs = 0;

        for (TestRecord r : snapshot) {
            totalDurationMs += r.durationMs;
            if ("PASSED".equalsIgnoreCase(r.status)) {
                passed++;
            } else if ("FAILED".equalsIgnoreCase(r.status)) {
                failed++;
            } else if ("SKIPPED".equalsIgnoreCase(r.status)) {
                skipped++;
            }
        }

        double passRate = total > 0 ? (passed * 100.0 / total) : 0.0;
        String generatedAt = LocalDateTime.now().format(TIME_FORMATTER);

        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html>\n<html lang=\"vi\">\n<head>\n")
          .append("  <meta charset=\"UTF-8\">\n")
          .append("  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n")
          .append("  <title>").append(escapeHtml(suiteName)).append(" - Test Report</title>\n")
          .append("  <style>\n")
          .append("    body { font-family: 'Segoe UI', Arial, sans-serif; background: #f4f6f9; color: #1f2937; margin: 0; padding: 24px; }\n")
          .append("    .container { max-width: 1180px; margin: 0 auto; }\n")
          .append("    .header { background: #1e293b; color: #fff; padding: 20px 24px; border-radius: 10px; margin-bottom: 20px; }\n")
          .append("    .header h1 { margin: 0 0 8px 0; font-size: 22px; }\n")
          .append("    .meta { font-size: 13px; color: #cbd5e1; display: flex; flex-wrap: wrap; gap: 18px; }\n")
          .append("    .kpis { display: grid; grid-template-columns: repeat(auto-fit, minmax(160px, 1fr)); gap: 14px; margin-bottom: 22px; }\n")
          .append("    .kpi { background: #fff; border-radius: 10px; padding: 16px; box-shadow: 0 1px 3px rgba(0,0,0,0.08); border-top: 4px solid #64748b; }\n")
          .append("    .kpi.pass { border-top-color: #16a34a; } .kpi.fail { border-top-color: #dc2626; } .kpi.skip { border-top-color: #d97706; } .kpi.rate { border-top-color: #2563eb; }\n")
          .append("    .kpi .label { font-size: 12px; color: #64748b; text-transform: uppercase; font-weight: 600; }\n")
          .append("    .kpi .value { font-size: 26px; font-weight: 700; margin-top: 6px; }\n")
          .append("    .card { background: #fff; border-radius: 10px; box-shadow: 0 1px 3px rgba(0,0,0,0.08); overflow: hidden; }\n")
          .append("    table { width: 100%; border-collapse: collapse; }\n")
          .append("    th, td { text-align: left; padding: 12px 14px; border-bottom: 1px solid #e5e7eb; vertical-align: top; font-size: 14px; }\n")
          .append("    th { background: #f8fafc; font-weight: 600; color: #475569; }\n")
          .append("    .badge { display: inline-block; padding: 3px 10px; border-radius: 999px; font-size: 12px; font-weight: 700; }\n")
          .append("    .badge.PASSED { background: #dcfce7; color: #166534; }\n")
          .append("    .badge.FAILED { background: #fee2e2; color: #991b1b; }\n")
          .append("    .badge.SKIPPED { background: #fef3c7; color: #92400e; }\n")
          .append("    .badge.RUNNING { background: #e0f2fe; color: #075985; }\n")
          .append("    details { margin-top: 6px; }\n")
          .append("    summary { cursor: pointer; color: #2563eb; font-size: 13px; font-weight: 600; }\n")
          .append("    pre { background: #0f172a; color: #e2e8f0; padding: 10px 12px; border-radius: 6px; overflow-x: auto; font-size: 12px; white-space: pre-wrap; }\n")
          .append("    .error-box { background: #fef2f2; border: 1px solid #fecaca; color: #991b1b; padding: 8px 10px; border-radius: 6px; margin-top: 6px; font-size: 13px; }\n")
          .append("    .screenshot { margin-top: 8px; max-width: 480px; border: 1px solid #cbd5e1; border-radius: 6px; display: block; }\n")
          .append("  </style>\n</head>\n<body>\n<div class=\"container\">\n");

        sb.append("  <div class=\"header\">\n")
          .append("    <h1>").append(escapeHtml(suiteName)).append("</h1>\n")
          .append("    <div class=\"meta\">\n")
          .append("      <span>Browser: <strong>").append(escapeHtml(browserName)).append("</strong></span>\n")
          .append("      <span>Started: <strong>").append(escapeHtml(suiteStartedAt)).append("</strong></span>\n")
          .append("      <span>Generated: <strong>").append(escapeHtml(generatedAt)).append("</strong></span>\n")
          .append("      <span>Total Duration: <strong>").append(String.format("%.2f s", totalDurationMs / 1000.0)).append("</strong></span>\n")
          .append("    </div>\n  </div>\n");

        sb.append("  <div class=\"kpis\">\n")
          .append("    <div class=\"kpi\"><div class=\"label\">Total Tests</div><div class=\"value\">").append(total).append("</div></div>\n")
          .append("    <div class=\"kpi pass\"><div class=\"label\">Passed</div><div class=\"value\">").append(passed).append("</div></div>\n")
          .append("    <div class=\"kpi fail\"><div class=\"label\">Failed</div><div class=\"value\">").append(failed).append("</div></div>\n")
          .append("    <div class=\"kpi skip\"><div class=\"label\">Skipped</div><div class=\"value\">").append(skipped).append("</div></div>\n")
          .append("    <div class=\"kpi rate\"><div class=\"label\">Pass Rate</div><div class=\"value\">").append(String.format("%.1f%%", passRate)).append("</div></div>\n")
          .append("  </div>\n");

        sb.append("  <div class=\"card\">\n    <table>\n      <thead>\n        <tr>\n")
          .append("          <th>#</th><th>Test Class</th><th>Test Method</th><th>Status</th><th>Duration</th><th>Details &amp; Logs</th>\n")
          .append("        </tr>\n      </thead>\n      <tbody>\n");

        for (int i = 0; i < snapshot.size(); i++) {
            TestRecord r = snapshot.get(i);
            sb.append("        <tr>\n")
              .append("          <td>").append(i + 1).append("</td>\n")
              .append("          <td>").append(escapeHtml(r.className)).append("</td>\n")
              .append("          <td><strong>").append(escapeHtml(r.methodName)).append("</strong></td>\n")
              .append("          <td><span class=\"badge ").append(escapeHtml(r.status)).append("\">").append(escapeHtml(r.status)).append("</span></td>\n")
              .append("          <td>").append(String.format("%.2f s", r.durationMs / 1000.0)).append("</td>\n")
              .append("          <td>\n");

            if (r.errorMessage != null) {
                sb.append("            <div class=\"error-box\">").append(escapeHtml(r.errorMessage)).append("</div>\n");
            }
            if (r.screenshotRelativePath != null && !r.screenshotRelativePath.isEmpty()) {
                String safePath = escapeHtml(r.screenshotRelativePath);
                sb.append("            <div style=\"margin-top:6px;\"><a href=\"").append(safePath).append("\" target=\"_blank\">View Screenshot</a>")
                  .append("<img class=\"screenshot\" src=\"").append(safePath).append("\" alt=\"Failure Screenshot\"/></div>\n");
            }
            if (!r.logs.isEmpty()) {
                sb.append("            <details><summary>Step Logs (").append(r.logs.size()).append(")</summary><pre>");
                synchronized (r.logs) {
                    for (String line : r.logs) {
                        sb.append(escapeHtml(line)).append("\n");
                    }
                }
                sb.append("</pre></details>\n");
            }
            if (r.stackTrace != null && !r.stackTrace.isEmpty()) {
                sb.append("            <details><summary>Stack Trace</summary><pre>")
                  .append(escapeHtml(r.stackTrace)).append("</pre></details>\n");
            }
            sb.append("          </td>\n        </tr>\n");
        }

        sb.append("      </tbody>\n    </table>\n  </div>\n</div>\n</body>\n</html>\n");
        return sb.toString();
    }

    private static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static final class TestRecord {
        private final String className;
        private final String methodName;
        private final List<String> logs = Collections.synchronizedList(new ArrayList<>());
        private String status = "RUNNING";
        private long durationMs;
        private String errorMessage;
        private String stackTrace;
        private String screenshotRelativePath;

        private TestRecord(String className, String methodName) {
            this.className = className;
            this.methodName = methodName;
        }
    }
}

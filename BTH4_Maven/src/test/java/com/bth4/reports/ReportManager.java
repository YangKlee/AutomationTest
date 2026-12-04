package com.bth4.reports;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.bth4.utils.ConfigReader;
import com.bth4.utils.LogUtil;

/**
 * Collects TestNG execution records and generates a standalone HTML report under reports/test-report.html.
 */
public final class ReportManager {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final List<TestResultRecord> RECORDS = Collections.synchronizedList(new ArrayList<>());

    private ReportManager() {
    }

    public static void reset() {
        RECORDS.clear();
    }

    public static void addRecord(
            String className,
            String methodName,
            String description,
            String status,
            long durationMs,
            String message,
            String screenshotRelativePath) {
        RECORDS.add(new TestResultRecord(
                className,
                methodName,
                description,
                status,
                durationMs,
                message,
                screenshotRelativePath,
                LocalDateTime.now().format(TIME_FORMATTER)));
    }

    public static Path generateHtmlReport(String suiteName) {
        Path reportsDir = Paths.get(ConfigReader.get("reports.dir", "reports"));
        Path reportPath = reportsDir.resolve("test-report.html");
        try {
            Files.createDirectories(reportsDir);

            List<TestResultRecord> snapshot;
            synchronized (RECORDS) {
                snapshot = new ArrayList<>(RECORDS);
            }

            long passed = snapshot.stream().filter(r -> "PASSED".equals(r.status)).count();
            long failed = snapshot.stream().filter(r -> "FAILED".equals(r.status)).count();
            long skipped = snapshot.stream().filter(r -> "SKIPPED".equals(r.status)).count();
            long totalDurationMs = snapshot.stream().mapToLong(r -> r.durationMs).sum();

            StringBuilder html = new StringBuilder();
            html.append("<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"UTF-8\">")
                .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">")
                .append("<title>").append(escapeHtml(suiteName != null ? suiteName : "Test Report")).append("</title>")
                .append("<style>")
                .append("body{font-family:Segoe UI,Arial,sans-serif;margin:24px;background:#f8fafc;color:#0f172a;}")
                .append("h1{margin:0 0 6px 0;font-size:24px;} .meta{color:#475569;margin-bottom:20px;font-size:14px;}")
                .append(".summary{display:flex;gap:12px;flex-wrap:wrap;margin-bottom:20px;}")
                .append(".card{background:#fff;border:1px solid #e2e8f0;border-radius:8px;padding:12px 18px;min-width:120px;}")
                .append(".card .label{font-size:12px;color:#64748b;text-transform:uppercase;} .card .value{font-size:22px;font-weight:700;margin-top:4px;}")
                .append("table{width:100%;border-collapse:collapse;background:#fff;border:1px solid #e2e8f0;border-radius:8px;overflow:hidden;}")
                .append("th,td{padding:10px 12px;border-bottom:1px solid #e2e8f0;text-align:left;vertical-align:top;font-size:14px;}")
                .append("th{background:#f1f5f9;font-weight:600;color:#334155;}")
                .append(".badge{display:inline-block;padding:2px 8px;border-radius:999px;font-size:12px;font-weight:600;}")
                .append(".PASSED{background:#dcfce7;color:#166534;} .FAILED{background:#fee2e2;color:#991b1b;} .SKIPPED{background:#fef3c7;color:#92400e;}")
                .append(".msg{font-family:Consolas,monospace;font-size:12px;white-space:pre-wrap;color:#334155;max-width:460px;}")
                .append("</style></head><body>");

            html.append("<h1>").append(escapeHtml(suiteName != null ? suiteName : "BTH4 Automation Report")).append("</h1>")
                .append("<div class=\"meta\">Generated at: ").append(escapeHtml(LocalDateTime.now().format(TIME_FORMATTER))).append("</div>");

            html.append("<div class=\"summary\">")
                .append(summaryCard("Total", String.valueOf(snapshot.size())))
                .append(summaryCard("Passed", String.valueOf(passed)))
                .append(summaryCard("Failed", String.valueOf(failed)))
                .append(summaryCard("Skipped", String.valueOf(skipped)))
                .append(summaryCard("Duration", String.format("%.2f s", totalDurationMs / 1000.0)))
                .append("</div>");

            html.append("<table><thead><tr>")
                .append("<th>Class</th><th>Test Method</th><th>Status</th><th>Duration</th><th>Timestamp</th><th>Details</th><th>Screenshot</th>")
                .append("</tr></thead><tbody>");

            for (TestResultRecord record : snapshot) {
                html.append("<tr>")
                    .append("<td>").append(escapeHtml(record.className)).append("</td>")
                    .append("<td><strong>").append(escapeHtml(record.methodName)).append("</strong>");
                if (record.description != null && !record.description.isEmpty()) {
                    html.append("<div style=\"font-size:12px;color:#64748b;\">").append(escapeHtml(record.description)).append("</div>");
                }
                html.append("</td>")
                    .append("<td><span class=\"badge ").append(escapeHtml(record.status)).append("\">")
                    .append(escapeHtml(record.status)).append("</span></td>")
                    .append("<td>").append(record.durationMs).append(" ms</td>")
                    .append("<td>").append(escapeHtml(record.timestamp)).append("</td>")
                    .append("<td><div class=\"msg\">").append(escapeHtml(record.message != null ? record.message : "-")).append("</div></td>")
                    .append("<td>");
                if (record.screenshotRelativePath != null && !record.screenshotRelativePath.isEmpty()) {
                    String safePath = escapeHtml(record.screenshotRelativePath);
                    html.append("<a href=\"").append(safePath).append("\" target=\"_blank\">View PNG</a>");
                } else {
                    html.append("-");
                }
                html.append("</td></tr>");
            }

            html.append("</tbody></table></body></html>");
            Files.writeString(reportPath, html.toString(), StandardCharsets.UTF_8);
            return reportPath.toAbsolutePath();
        } catch (IOException e) {
            LogUtil.error("Failed to generate HTML test report", e);
            return reportPath;
        }
    }

    private static String summaryCard(String label, String value) {
        return "<div class=\"card\"><div class=\"label\">" + escapeHtml(label)
                + "</div><div class=\"value\">" + escapeHtml(value) + "</div></div>";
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

    private static final class TestResultRecord {
        private final String className;
        private final String methodName;
        private final String description;
        private final String status;
        private final long durationMs;
        private final String message;
        private final String screenshotRelativePath;
        private final String timestamp;

        private TestResultRecord(
                String className,
                String methodName,
                String description,
                String status,
                long durationMs,
                String message,
                String screenshotRelativePath,
                String timestamp) {
            this.className = className;
            this.methodName = methodName;
            this.description = description;
            this.status = status;
            this.durationMs = durationMs;
            this.message = message;
            this.screenshotRelativePath = screenshotRelativePath;
            this.timestamp = timestamp;
        }
    }
}

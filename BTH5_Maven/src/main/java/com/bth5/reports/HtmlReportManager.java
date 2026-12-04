package com.bth5.reports;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.bth5.utils.ConfigReader;

/**
 * Tổng hợp kết quả chạy test và xuất báo cáo HTML tự chứa.
 */
public final class HtmlReportManager {

    public enum Status {
        PASS,
        FAIL,
        SKIP
    }

    public record TestResultEntry(
        String suiteName,
        String testName,
        String className,
        String methodName,
        Status status,
        long durationMs,
        String errorMessage,
        String screenshotRelativePath
    ) {
    }

    private static final DateTimeFormatter REPORT_TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final List<TestResultEntry> RESULTS = Collections.synchronizedList(new ArrayList<>());
    private static volatile String currentSuiteName = "BTH5 Test Suite";

    private HtmlReportManager() {
    }

    public static void reset(String suiteName) {
        currentSuiteName = (suiteName == null || suiteName.isBlank()) ? "BTH5 Test Suite" : suiteName;
        RESULTS.clear();
    }

    public static void addResult(TestResultEntry entry) {
        if (entry != null) {
            RESULTS.add(entry);
        }
    }

    public static Path generateReport() {
        Path reportPath = Path.of(ConfigReader.getReportsDir(), "test-report.html");
        List<TestResultEntry> snapshot;
        synchronized (RESULTS) {
            snapshot = new ArrayList<>(RESULTS);
        }
        return writeReport(reportPath, currentSuiteName, snapshot);
    }

    public static Path writeReport(Path outputPath, String suiteName, List<TestResultEntry> entries) {
        long total = entries.size();
        long passed = entries.stream().filter(e -> e.status() == Status.PASS).count();
        long failed = entries.stream().filter(e -> e.status() == Status.FAIL).count();
        long skipped = entries.stream().filter(e -> e.status() == Status.SKIP).count();
        String generatedAt = LocalDateTime.now().format(REPORT_TIMESTAMP);

        StringBuilder rows = new StringBuilder();
        for (TestResultEntry entry : entries) {
            String badgeClass = switch (entry.status()) {
                case PASS -> "badge-pass";
                case FAIL -> "badge-fail";
                case SKIP -> "badge-skip";
            };
            String screenshotCell = (entry.screenshotRelativePath() == null || entry.screenshotRelativePath().isBlank())
                ? "-"
                : "<a href=\"" + escapeHtml(entry.screenshotRelativePath()) + "\" target=\"_blank\">View</a>";
            String errorCell = (entry.errorMessage() == null || entry.errorMessage().isBlank())
                ? "-"
                : escapeHtml(entry.errorMessage());

            rows.append("<tr>")
                .append("<td>").append(escapeHtml(entry.testName())).append("</td>")
                .append("<td>").append(escapeHtml(entry.className())).append("</td>")
                .append("<td>").append(escapeHtml(entry.methodName())).append("</td>")
                .append("<td><span class=\"badge ").append(badgeClass).append("\">")
                .append(entry.status().name()).append("</span></td>")
                .append("<td>").append(entry.durationMs()).append(" ms</td>")
                .append("<td>").append(errorCell).append("</td>")
                .append("<td>").append(screenshotCell).append("</td>")
                .append("</tr>\n");
        }

        String html = """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8">
              <meta name="viewport" content="width=device-width, initial-scale=1.0">
              <title>%s - Test Report</title>
              <style>
                body { font-family: Segoe UI, Arial, sans-serif; margin: 24px; background: #f7f9fc; color: #1f2937; }
                h1 { margin-bottom: 4px; }
                .meta { color: #6b7280; margin-bottom: 20px; }
                .summary { display: flex; gap: 12px; margin-bottom: 20px; flex-wrap: wrap; }
                .card { background: #fff; border: 1px solid #e5e7eb; border-radius: 8px; padding: 12px 18px; min-width: 110px; }
                .card strong { display: block; font-size: 22px; }
                table { width: 100%%; border-collapse: collapse; background: #fff; border: 1px solid #e5e7eb; }
                th, td { padding: 10px 12px; border-bottom: 1px solid #e5e7eb; text-align: left; font-size: 14px; }
                th { background: #f3f4f6; font-weight: 600; }
                .badge { padding: 3px 8px; border-radius: 4px; font-weight: 600; font-size: 12px; }
                .badge-pass { background: #dcfce7; color: #166534; }
                .badge-fail { background: #fee2e2; color: #991b1b; }
                .badge-skip { background: #fef3c7; color: #92400e; }
              </style>
            </head>
            <body>
              <h1>%s</h1>
              <div class="meta">Generated at: %s</div>
              <div class="summary">
                <div class="card"><span>Total</span><strong>%d</strong></div>
                <div class="card"><span>Passed</span><strong>%d</strong></div>
                <div class="card"><span>Failed</span><strong>%d</strong></div>
                <div class="card"><span>Skipped</span><strong>%d</strong></div>
              </div>
              <table>
                <thead>
                  <tr>
                    <th>Test Suite</th>
                    <th>Class</th>
                    <th>Method</th>
                    <th>Status</th>
                    <th>Duration</th>
                    <th>Details</th>
                    <th>Screenshot</th>
                  </tr>
                </thead>
                <tbody>
                  %s
                </tbody>
              </table>
            </body>
            </html>
            """.formatted(
                escapeHtml(suiteName),
                escapeHtml(suiteName),
                escapeHtml(generatedAt),
                total,
                passed,
                failed,
                skipped,
                rows.toString()
            );

        try {
            Path parent = outputPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(outputPath, html, StandardCharsets.UTF_8);
            return outputPath;
        } catch (IOException e) {
            throw new IllegalStateException("Không thể ghi báo cáo HTML: " + outputPath, e);
        }
    }

    private static String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }
}

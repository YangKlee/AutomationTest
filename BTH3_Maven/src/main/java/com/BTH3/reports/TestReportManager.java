package com.BTH3.reports;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.slf4j.Logger;

import com.BTH3.utils.ConfigReader;
import com.BTH3.utils.LogUtils;

/**
 * Thu thập kết quả các test case và sinh báo cáo HTML tổng hợp vào thư mục {@code reports/}.
 */
public final class TestReportManager {

    public enum Status {
        PASSED, FAILED, SKIPPED, ABORTED
    }

    public static final class TestRecord {
        private final String className;
        private final String testName;
        private final Status status;
        private final long durationMs;
        private final String message;
        private final Path screenshotPath;
        private final LocalDateTime timestamp;

        public TestRecord(String className, String testName, Status status, long durationMs,
                          String message, Path screenshotPath, LocalDateTime timestamp) {
            this.className = className;
            this.testName = testName;
            this.status = status;
            this.durationMs = durationMs;
            this.message = message;
            this.screenshotPath = screenshotPath;
            this.timestamp = timestamp;
        }

        public String getClassName() {
            return className;
        }

        public String getTestName() {
            return testName;
        }

        public Status getStatus() {
            return status;
        }

        public long getDurationMs() {
            return durationMs;
        }

        public String getMessage() {
            return message;
        }

        public Path getScreenshotPath() {
            return screenshotPath;
        }

        public LocalDateTime getTimestamp() {
            return timestamp;
        }
    }

    private static final Logger LOG = LogUtils.getLogger(TestReportManager.class);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final List<TestRecord> RECORDS = new CopyOnWriteArrayList<>();

    private TestReportManager() {
    }

    public static void recordResult(String className, String testName, Status status,
                                    long durationMs, String message, Path screenshotPath) {
        RECORDS.add(new TestRecord(
                className,
                testName,
                status,
                durationMs,
                message,
                screenshotPath,
                LocalDateTime.now()));
    }

    public static List<TestRecord> getResults() {
        return Collections.unmodifiableList(RECORDS);
    }

    public static void reset() {
        RECORDS.clear();
    }

    public static Path generateHtmlReport() {
        Path reportPath = Paths.get(ConfigReader.getReportsDir(), "test-report.html");
        return generateHtmlReport(reportPath);
    }

    public static Path generateHtmlReport(Path outputPath) {
        try {
            Path parent = outputPath.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            String html = buildHtml(outputPath);
            Files.writeString(outputPath, html, StandardCharsets.UTF_8);
            LOG.info("Đã sinh báo cáo HTML tại: {}", outputPath.toAbsolutePath());
            return outputPath;
        } catch (IOException e) {
            LOG.error("Không thể ghi báo cáo HTML tại {}: {}", outputPath, e.getMessage(), e);
            throw new IllegalStateException("Không thể sinh báo cáo HTML", e);
        }
    }

    private static String buildHtml(Path outputPath) {
        long total = RECORDS.size();
        long passed = RECORDS.stream().filter(r -> r.getStatus() == Status.PASSED).count();
        long failed = RECORDS.stream().filter(r -> r.getStatus() == Status.FAILED).count();
        long skipped = RECORDS.stream().filter(r -> r.getStatus() == Status.SKIPPED).count();
        long aborted = RECORDS.stream().filter(r -> r.getStatus() == Status.ABORTED).count();

        StringBuilder sb = new StringBuilder(4096);
        sb.append("<!DOCTYPE html>\n<html lang=\"vi\">\n<head>\n<meta charset=\"UTF-8\">\n")
          .append("<title>BTH3_Maven Test Report</title>\n")
          .append("<style>\n")
          .append("body{font-family:Segoe UI,Arial,sans-serif;margin:24px;background:#f7f9fc;color:#1f2937;}\n")
          .append("h1{margin-bottom:4px;}\n")
          .append(".meta{color:#6b7280;margin-bottom:20px;font-size:14px;}\n")
          .append(".summary{display:flex;gap:12px;flex-wrap:wrap;margin-bottom:20px;}\n")
          .append(".card{background:#fff;border:1px solid #e5e7eb;border-radius:8px;padding:12px 18px;min-width:110px;}\n")
          .append(".card .label{font-size:12px;color:#6b7280;text-transform:uppercase;}\n")
          .append(".card .val{font-size:22px;font-weight:700;margin-top:4px;}\n")
          .append("table{width:100%;border-collapse:collapse;background:#fff;border:1px solid #e5e7eb;}\n")
          .append("th,td{padding:10px 12px;border-bottom:1px solid #e5e7eb;text-align:left;vertical-align:top;font-size:14px;}\n")
          .append("th{background:#f3f4f6;font-weight:600;}\n")
          .append(".badge{display:inline-block;padding:2px 8px;border-radius:999px;font-size:12px;font-weight:600;}\n")
          .append(".PASSED{background:#dcfce7;color:#166534;}\n")
          .append(".FAILED{background:#fee2e2;color:#991b1b;}\n")
          .append(".SKIPPED{background:#fef9c3;color:#854d0e;}\n")
          .append(".ABORTED{background:#e5e7eb;color:#374151;}\n")
          .append("pre{margin:0;white-space:pre-wrap;word-break:break-word;font-family:Consolas,monospace;font-size:12px;}\n")
          .append("</style>\n</head>\n<body>\n");

        sb.append("<h1>BTH3_Maven - Báo cáo kết quả kiểm thử</h1>\n")
          .append("<div class=\"meta\">Thời gian tạo: ")
          .append(escapeHtml(LocalDateTime.now().format(TIME_FORMATTER)))
          .append("</div>\n");

        sb.append("<div class=\"summary\">\n")
          .append(summaryCard("Tổng số", total))
          .append(summaryCard("Passed", passed))
          .append(summaryCard("Failed", failed))
          .append(summaryCard("Skipped", skipped))
          .append(summaryCard("Aborted", aborted))
          .append("</div>\n");

        sb.append("<table>\n<thead><tr>")
          .append("<th>Class</th><th>Test Case</th><th>Trạng thái</th>")
          .append("<th>Thời gian (ms)</th><th>Thời điểm</th><th>Chi tiết</th><th>Screenshot</th>")
          .append("</tr></thead>\n<tbody>\n");

        Path reportDir = outputPath.toAbsolutePath().getParent();
        for (TestRecord record : RECORDS) {
            sb.append("<tr>")
              .append("<td>").append(escapeHtml(record.getClassName())).append("</td>")
              .append("<td>").append(escapeHtml(record.getTestName())).append("</td>")
              .append("<td><span class=\"badge ").append(record.getStatus().name()).append("\">")
              .append(record.getStatus().name()).append("</span></td>")
              .append("<td>").append(record.getDurationMs()).append("</td>")
              .append("<td>").append(escapeHtml(record.getTimestamp().format(TIME_FORMATTER))).append("</td>")
              .append("<td>");
            if (record.getMessage() != null && !record.getMessage().isEmpty()) {
                sb.append("<pre>").append(escapeHtml(record.getMessage())).append("</pre>");
            } else {
                sb.append("-");
            }
            sb.append("</td><td>");
            if (record.getScreenshotPath() != null) {
                String href = formatRelativeScreenshotHref(reportDir, record.getScreenshotPath());
                sb.append("<a href=\"").append(escapeHtml(href)).append("\" target=\"_blank\">Xem ảnh</a>");
            } else {
                sb.append("-");
            }
            sb.append("</td></tr>\n");
        }

        sb.append("</tbody>\n</table>\n</body>\n</html>\n");
        return sb.toString();
    }

    private static String summaryCard(String label, long value) {
        return "<div class=\"card\"><div class=\"label\">" + escapeHtml(label)
                + "</div><div class=\"val\">" + value + "</div></div>\n";
    }

    private static String formatRelativeScreenshotHref(Path reportDir, Path screenshotPath) {
        try {
            Path absScreenshot = screenshotPath.toAbsolutePath().normalize();
            if (reportDir != null) {
                return reportDir.normalize().relativize(absScreenshot).toString().replace('\\', '/');
            }
            return absScreenshot.toString().replace('\\', '/');
        } catch (IllegalArgumentException e) {
            return screenshotPath.toString().replace('\\', '/');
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

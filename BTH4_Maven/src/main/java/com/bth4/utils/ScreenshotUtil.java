package com.bth4.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/**
 * Captures PNG screenshots on demand (typically on test failure).
 */
public final class ScreenshotUtil {

    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ScreenshotUtil() {
    }

    public static String captureScreenshot(WebDriver driver, String testName) {
        if (!(driver instanceof TakesScreenshot)) {
            return null;
        }
        try {
            String safeName = (testName == null || testName.trim().isEmpty())
                    ? "test"
                    : testName.replaceAll("[^a-zA-Z0-9_-]", "_");
            String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
            String fileName = safeName + "_" + timestamp + ".png";

            Path reportsDir = Paths.get(ConfigReader.get("reports.dir", "reports"));
            Path screenshotsDir = Paths.get(ConfigReader.get("screenshots.dir", "reports/screenshots"));
            Files.createDirectories(screenshotsDir);

            File sourceFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path destination = screenshotsDir.resolve(fileName);
            Files.copy(sourceFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);

            LogUtil.info("Saved failure screenshot: " + destination.toAbsolutePath());

            Path normalizedReports = reportsDir.toAbsolutePath().normalize();
            Path normalizedDest = destination.toAbsolutePath().normalize();
            if (normalizedDest.startsWith(normalizedReports)) {
                return normalizedReports.relativize(normalizedDest).toString().replace('\\', '/');
            }
            return normalizedDest.toString().replace('\\', '/');
        } catch (IOException | RuntimeException e) {
            LogUtil.warn("Failed to capture screenshot for " + testName + ": " + e.getMessage());
            return null;
        }
    }
}

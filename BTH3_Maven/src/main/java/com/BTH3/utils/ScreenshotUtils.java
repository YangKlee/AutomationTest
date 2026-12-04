package com.BTH3.utils;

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
import org.slf4j.Logger;

/**
 * Tiện ích chụp ảnh màn hình khi test gặp lỗi hoặc cần lưu bằng chứng.
 */
public final class ScreenshotUtils {

    private static final Logger LOG = LogUtils.getLogger(ScreenshotUtils.class);
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtils() {
    }

    public static Path captureScreenshot(WebDriver driver, String testName) {
        if (driver == null) {
            LOG.warn("Không thể chụp screenshot cho '{}' vì WebDriver đang null.", testName);
            return null;
        }
        if (!(driver instanceof TakesScreenshot)) {
            LOG.warn("WebDriver hiện tại không hỗ trợ TakesScreenshot.");
            return null;
        }

        try {
            Path screenshotsDir = Paths.get(ConfigReader.getScreenshotsDir());
            Files.createDirectories(screenshotsDir);

            String safeName = sanitizeFileName(testName);
            String fileName = safeName + "_" + LocalDateTime.now().format(TIMESTAMP_FORMAT) + ".png";
            Path targetPath = screenshotsDir.resolve(fileName);

            Path tempFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath();
            Files.copy(tempFile, targetPath, StandardCopyOption.REPLACE_EXISTING);

            LOG.info("Đã lưu screenshot tại: {}", targetPath.toAbsolutePath());
            return targetPath;
        } catch (IOException | RuntimeException e) {
            LOG.warn("Không thể chụp screenshot cho '{}': {}", testName, e.getMessage());
            return null;
        }
    }

    private static String sanitizeFileName(String rawName) {
        if (rawName == null || rawName.trim().isEmpty()) {
            return "screenshot";
        }
        return rawName.trim().replaceAll("[^a-zA-Z0-9._-]+", "_");
    }
}

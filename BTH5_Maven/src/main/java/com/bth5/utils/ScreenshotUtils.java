package com.bth5.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/**
 * Chụp ảnh màn hình khi test thất bại hoặc theo yêu cầu.
 */
public final class ScreenshotUtils {

    private static final DateTimeFormatter FILE_TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ScreenshotUtils() {
    }

    public static String captureScreenshot(WebDriver driver, String testName) {
        if (!(driver instanceof TakesScreenshot screenshotDriver)) {
            return null;
        }

        String safeName = (testName == null || testName.isBlank())
            ? "screenshot"
            : testName.replaceAll("[^a-zA-Z0-9._-]", "_");

        String fileName = safeName + "_" + LocalDateTime.now().format(FILE_TIMESTAMP) + ".png";
        Path screenshotsDir = Path.of(ConfigReader.getScreenshotsDir());
        Path targetPath = screenshotsDir.resolve(fileName);

        try {
            Files.createDirectories(screenshotsDir);
            File sourceFile = screenshotDriver.getScreenshotAs(OutputType.FILE);
            Files.copy(sourceFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            LogUtils.info("Đã lưu screenshot tại: " + targetPath.toAbsolutePath());
            return targetPath.toString();
        } catch (IOException e) {
            LogUtils.error("Không thể lưu screenshot cho test: " + safeName, e);
            return null;
        }
    }
}

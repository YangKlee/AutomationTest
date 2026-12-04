package com.BTH6.utils;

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
 * Hỗ trợ chụp ảnh màn hình trình duyệt (thường dùng khi test fail) và lưu vào thư mục screenshots.
 */
public final class ScreenshotUtils {

    private static final DateTimeFormatter FILE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtils() {
    }

    /**
     * Chụp screenshot và trả về đường dẫn tương đối tính từ thư mục reports (dùng dấu '/')
     * để nhúng trực tiếp vào file HTML report. Trả về null nếu không thể chụp.
     */
    public static String captureScreenshot(WebDriver driver, String testName) {
        if (!(driver instanceof TakesScreenshot)) {
            return null;
        }
        try {
            Path reportsDir = Paths.get(ConfigReader.getReportsDir()).toAbsolutePath().normalize();
            Path screenshotsDir = Paths.get(ConfigReader.getScreenshotsDir()).toAbsolutePath().normalize();
            Files.createDirectories(screenshotsDir);

            String safeName = (testName != null ? testName : "test").replaceAll("[^a-zA-Z0-9_-]", "_");
            String fileName = safeName + "_" + LocalDateTime.now().format(FILE_TIME_FORMATTER) + ".png";
            Path targetFile = screenshotsDir.resolve(fileName);

            File tempFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(tempFile.toPath(), targetFile, StandardCopyOption.REPLACE_EXISTING);

            Path relative = reportsDir.relativize(targetFile);
            return relative.toString().replace('\\', '/');
        } catch (IOException | RuntimeException e) {
            LogUtils.warn("Không thể chụp screenshot cho '" + testName + "': " + e.getMessage());
            return null;
        }
    }
}

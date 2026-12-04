package utils;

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
 * Tien ich chup anh man hinh khi test gap loi hoac can luu bang chung kiem thu.
 */
public final class ScreenshotUtils {

    private static final DateTimeFormatter FILE_TIME_FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtils() {
    }

    public static String captureScreenshot(WebDriver driver, String testName) {
        if (driver == null) {
            return "";
        }
        try {
            Path dir = Paths.get(ConfigReader.getScreenshotDir());
            Files.createDirectories(dir);

            String safeName = (testName == null ? "screenshot" : testName)
                    .replaceAll("[^a-zA-Z0-9._-]", "_");
            String fileName = safeName + "_" + LocalDateTime.now().format(FILE_TIME_FMT) + ".png";
            Path target = dir.resolve(fileName);

            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(srcFile.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
            LogUtils.info("Da chup anh man hinh: " + target.toString());
            return target.toString();
        } catch (IOException | RuntimeException e) {
            LogUtils.error("Khong the chup anh man hinh: " + e.getMessage());
            return "";
        }
    }
}

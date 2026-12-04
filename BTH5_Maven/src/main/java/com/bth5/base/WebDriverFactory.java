package com.bth5.base;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import com.bth5.utils.ConfigReader;

/**
 * Khởi tạo WebDriver theo tên trình duyệt và áp dụng cấu hình timeout/headless.
 */
public final class WebDriverFactory {

    private WebDriverFactory() {
    }

    public static WebDriver createChromeDriver() {
        ChromeOptions options = new ChromeOptions();
        if (ConfigReader.isHeadless()) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        }
        return configureDriver(new ChromeDriver(options));
    }

    public static WebDriver createFirefoxDriver() {
        FirefoxOptions options = new FirefoxOptions();
        if (ConfigReader.isHeadless()) {
            options.addArguments("-headless");
        }
        return configureDriver(new FirefoxDriver(options));
    }

    public static WebDriver createEdgeDriver() {
        EdgeOptions options = new EdgeOptions();
        if (ConfigReader.isHeadless()) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        }
        return configureDriver(new EdgeDriver(options));
    }

    public static WebDriver createDriver(String browser) {
        if (browser == null || browser.isBlank()) {
            throw new IllegalArgumentException("Tên trình duyệt không được để trống");
        }

        return switch (browser.trim().toLowerCase()) {
            case "chrome" -> createChromeDriver();
            case "firefox" -> createFirefoxDriver();
            case "edge" -> createEdgeDriver();
            default -> throw new IllegalArgumentException("Trình duyệt chưa hỗ trợ: " + browser);
        };
    }

    private static WebDriver configureDriver(WebDriver driver) {
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigReader.getImplicitWait()));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getPageLoadTimeout()));
        if (!ConfigReader.isHeadless()) {
            driver.manage().window().maximize();
        }
        return driver;
    }
}

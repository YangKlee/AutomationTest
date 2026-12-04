package com.BTH3.utils;

import java.time.Duration;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;

/**
 * Factory khởi tạo WebDriver cho Chrome, Firefox và Edge dựa trên cấu hình.
 */
public final class DriverFactory {

    private static final Logger LOG = LogUtils.getLogger(DriverFactory.class);

    private DriverFactory() {
    }

    public static WebDriver createDriver() {
        return createDriver(ConfigReader.getBrowser(), ConfigReader.isHeadless());
    }

    public static WebDriver createDriver(String browser, boolean headless) {
        if (browser == null || browser.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên trình duyệt không được để trống");
        }

        String normalized = browser.trim().toLowerCase();
        LOG.info("Khởi tạo WebDriver: browser={}, headless={}", normalized, headless);

        WebDriver driver;
        switch (normalized) {
            case "chrome":
                driver = new ChromeDriver(buildChromeOptions(headless));
                break;
            case "firefox":
                driver = new FirefoxDriver(buildFirefoxOptions(headless));
                break;
            case "edge":
                driver = new EdgeDriver(buildEdgeOptions(headless));
                break;
            default:
                throw new IllegalArgumentException("Trình duyệt chưa hỗ trợ: " + browser);
        }

        configureTimeoutsAndWindow(driver, headless);
        return driver;
    }

    private static ChromeOptions buildChromeOptions(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-notifications");
        if (headless) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
        }
        return options;
    }

    private static FirefoxOptions buildFirefoxOptions(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless");
        }
        return options;
    }

    private static EdgeOptions buildEdgeOptions(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        if (headless) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
        }
        return options;
    }

    private static void configureTimeoutsAndWindow(WebDriver driver, boolean headless) {
        int pageLoadTimeout = ConfigReader.getPageLoadTimeoutSeconds();
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeout));

        if (headless) {
            driver.manage().window().setSize(new Dimension(1920, 1080));
        } else if (ConfigReader.isMaximize()) {
            driver.manage().window().maximize();
        }
    }
}

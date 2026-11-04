package com.BTH3.BTH4_Maven;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;

public final class WebDriverFactory {

    private WebDriverFactory() {
        // Không tạo đối tượng WebDriverFactory
    }

    public static WebDriver getChromeDriver() {
        return new ChromeDriver();
    }

    public static WebDriver getFirefoxDriver() {
        return new FirefoxDriver();
    }

    public static WebDriver getEdgeDriver() {
        return new EdgeDriver();
    }

    public static WebDriver getDriver(String browser) {
        if (browser == null) {
            throw new IllegalArgumentException("Tên trình duyệt không được để trống");
        }

        switch (browser.trim().toLowerCase()) {
            case "chrome":
                return getChromeDriver();
            case "firefox":
                return getFirefoxDriver();
            case "edge":
                return getEdgeDriver();
            default:
                throw new IllegalArgumentException(
                    "Trình duyệt chưa hỗ trợ: " + browser
                );
        }
    }
}
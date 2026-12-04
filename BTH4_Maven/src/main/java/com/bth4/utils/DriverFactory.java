package com.bth4.utils;

import java.time.Duration;

import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * Creates configured WebDriver instances for Chrome, Firefox, and Edge.
 */
public final class DriverFactory {

    private DriverFactory() {
    }

    public static WebDriver createDriver(String browser) {
        String resolvedBrowser = (browser == null || browser.trim().isEmpty())
                ? ConfigReader.get("browser", "chrome")
                : browser.trim();

        boolean headless = ConfigReader.getBoolean("headless", false);
        PageLoadStrategy pageLoadStrategy = resolvePageLoadStrategy(
                ConfigReader.get("page.load.strategy", "eager"));

        WebDriver driver;
        switch (resolvedBrowser.toLowerCase()) {
            case "chrome":
                driver = new ChromeDriver(buildChromeOptions(headless, pageLoadStrategy));
                break;
            case "firefox":
                driver = new FirefoxDriver(buildFirefoxOptions(headless, pageLoadStrategy));
                break;
            case "edge":
                driver = new EdgeDriver(buildEdgeOptions(headless, pageLoadStrategy));
                break;
            default:
                throw new IllegalArgumentException("Unsupported browser: " + resolvedBrowser);
        }

        int implicitWait = ConfigReader.getInt("implicit.wait.seconds", 10);
        int pageLoadTimeout = ConfigReader.getInt("page.load.timeout.seconds", 45);

        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeout));

        LogUtil.info("Initialized " + resolvedBrowser + " driver (headless=" + headless
                + ", pageLoadStrategy=" + pageLoadStrategy + ")");
        return driver;
    }

    private static ChromeOptions buildChromeOptions(boolean headless, PageLoadStrategy strategy) {
        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(strategy);
        options.addArguments("--disable-notifications");
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--window-size=1920,1080");
        if (headless) {
            options.addArguments("--headless=new");
        }
        return options;
    }

    private static EdgeOptions buildEdgeOptions(boolean headless, PageLoadStrategy strategy) {
        EdgeOptions options = new EdgeOptions();
        options.setPageLoadStrategy(strategy);
        options.addArguments("--disable-notifications");
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--window-size=1920,1080");
        if (headless) {
            options.addArguments("--headless=new");
        }
        return options;
    }

    private static FirefoxOptions buildFirefoxOptions(boolean headless, PageLoadStrategy strategy) {
        FirefoxOptions options = new FirefoxOptions();
        options.setPageLoadStrategy(strategy);
        if (headless) {
            options.addArguments("-headless");
        }
        return options;
    }

    private static PageLoadStrategy resolvePageLoadStrategy(String strategyValue) {
        if (strategyValue == null) {
            return PageLoadStrategy.EAGER;
        }
        switch (strategyValue.trim().toLowerCase()) {
            case "normal":
                return PageLoadStrategy.NORMAL;
            case "none":
                return PageLoadStrategy.NONE;
            case "eager":
            default:
                return PageLoadStrategy.EAGER;
        }
    }
}

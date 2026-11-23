package com.BTH6.base;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

public class BaseSetup {

    protected WebDriver driver;

    public WebDriver getDriver() {
        return driver;
    }

    public WebDriver setupDriver(String browserType) {
        if (browserType == null || browserType.trim().isEmpty()) {
            browserType = "chrome";
        }

        switch (browserType.trim().toLowerCase()) {
            case "chrome":
                ChromeOptions chromeOptions = new ChromeOptions();
                chromeOptions.addArguments("--disable-notifications");
                chromeOptions.addArguments("--remote-allow-origins=*");
                driver = new ChromeDriver(chromeOptions);
                break;

            case "firefox":
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                driver = new FirefoxDriver(firefoxOptions);
                break;

            case "edge":
                EdgeOptions edgeOptions = new EdgeOptions();
                edgeOptions.addArguments("--remote-allow-origins=*");
                driver = new EdgeDriver(edgeOptions);
                break;

            default:
                System.out.println("Browser " + browserType + " is not supported, launching Chrome by default.");
                ChromeOptions defaultOptions = new ChromeOptions();
                defaultOptions.addArguments("--disable-notifications");
                defaultOptions.addArguments("--remote-allow-origins=*");
                driver = new ChromeDriver(defaultOptions);
                break;
        }

        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        return driver;
    }

    @Parameters({"browserType", "appUrl"})
    @BeforeClass
    public void initializeTestBaseSetup(@Optional("chrome") String browserType, @Optional("") String appUrl) {
        try {
            setupDriver(browserType);
            if (appUrl != null && !appUrl.trim().isEmpty()) {
                driver.get(appUrl);
            }
        } catch (Exception e) {
            System.err.println("Error initializing WebDriver: " + e.getMessage());
        }
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            try {
                driver.quit();
                System.out.println("Closed browser successfully.");
            } catch (Exception e) {
                System.err.println("Error quitting browser: " + e.getMessage());
            }
        }
    }
}

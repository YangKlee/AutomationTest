package com.bth4.base;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import com.bth4.reports.TestReportListener;
import com.bth4.utils.ConfigReader;
import com.bth4.utils.DriverFactory;
import com.bth4.utils.LogUtil;

/**
 * Superclass for all TestNG test classes managing WebDriver lifecycle per test method.
 */
@Listeners(TestReportListener.class)
public abstract class BaseTest {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    public static WebDriver getCurrentDriver() {
        return DRIVER.get();
    }

    protected WebDriver getDriver() {
        return DRIVER.get();
    }

    @Parameters({ "browser" })
    @BeforeMethod(alwaysRun = true)
    public void setUp(@Optional("") String browser) {
        String resolvedBrowser = resolveBrowser(browser);
        WebDriver webDriver = DriverFactory.createDriver(resolvedBrowser);
        DRIVER.set(webDriver);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        WebDriver webDriver = DRIVER.get();
        if (webDriver != null) {
            try {
                webDriver.quit();
                LogUtil.info("Closed browser session.");
            } catch (Exception e) {
                LogUtil.warn("Error quitting browser: " + e.getMessage());
            } finally {
                DRIVER.remove();
            }
        }
    }

    private String resolveBrowser(String testNgBrowser) {
        String cliBrowser = System.getProperty("browser");
        if (cliBrowser != null && !cliBrowser.trim().isEmpty()) {
            return cliBrowser.trim();
        }
        if (testNgBrowser != null && !testNgBrowser.trim().isEmpty()) {
            return testNgBrowser.trim();
        }
        return ConfigReader.get("browser", "chrome");
    }
}

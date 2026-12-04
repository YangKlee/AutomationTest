package com.bth5.base;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import com.bth5.utils.ConfigReader;
import com.bth5.utils.LogUtils;

/**
 * Superclass quản lý vòng đời WebDriver cho các test class TestNG.
 */
public abstract class BaseTest {

    @BeforeClass(alwaysRun = true)
    @Parameters({"browser"})
    public void setUp(@Optional String browser) {
        String targetBrowser = (browser != null && !browser.isBlank())
            ? browser
            : ConfigReader.getBrowser();
        WebDriver driver = WebDriverFactory.createDriver(targetBrowser);
        DriverManager.setDriver(driver);
        LogUtils.info("Khởi tạo trình duyệt '" + targetBrowser + "' cho " + getClass().getSimpleName());
    }

    protected WebDriver getDriver() {
        return DriverManager.getDriver();
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        DriverManager.quitDriver();
        LogUtils.info("Đã đóng trình duyệt cho " + getClass().getSimpleName());
    }
}

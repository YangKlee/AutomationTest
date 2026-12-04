package com.BTH3.base;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;

import com.BTH3.reports.TestReportExtension;
import com.BTH3.utils.ConfigReader;
import com.BTH3.utils.DriverFactory;
import com.BTH3.utils.LogUtils;

/**
 * Lớp cha (Superclass) cho toàn bộ UI test class, quản lý vòng đời WebDriver
 * và tích hợp báo cáo/chụp ảnh màn hình khi test thất bại.
 */
@ExtendWith(TestReportExtension.class)
public abstract class BaseTest {

    private static final Logger LOG = LogUtils.getLogger(BaseTest.class);

    protected WebDriver driver;

    public WebDriver getDriver() {
        return driver;
    }

    protected String getBrowser() {
        return ConfigReader.getBrowser();
    }

    @BeforeEach
    protected void setUp() {
        driver = DriverFactory.createDriver(getBrowser(), ConfigReader.isHeadless());
    }

    @AfterEach
    protected void tearDown() {
        if (driver != null) {
            try {
                driver.quit();
            } catch (RuntimeException e) {
                LOG.warn("Lỗi khi đóng WebDriver: {}", e.getMessage());
            } finally {
                driver = null;
            }
        }
    }
}

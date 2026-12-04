package com.BTH3.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;

import com.BTH3.base.BaseTest;
import com.BTH3.pages.OrangeHrmDashboardPage;
import com.BTH3.pages.OrangeHrmLoginPage;
import com.BTH3.utils.LogUtils;
import com.BTH3.utils.TestDataReader;

/**
 * Lab01: Kiểm thử đăng nhập hệ thống OrangeHRM theo mô hình POM.
 */
@Tag("e2e")
class Lab01OrangeHrmLoginTest extends BaseTest {

    private static final Logger LOG = LogUtils.getLogger(Lab01OrangeHrmLoginTest.class);
    private static final String TEST_DATA = "orangehrm.properties";

    @Test
    void testLoginOrangeHrm() {
        String username = TestDataReader.getString(TEST_DATA, "orangehrm.username");
        String password = TestDataReader.getString(TEST_DATA, "orangehrm.password");
        String expectedTitle = TestDataReader.getString(TEST_DATA, "orangehrm.expected.title");

        OrangeHrmLoginPage loginPage = new OrangeHrmLoginPage(driver).open();
        LOG.info("Tiêu đề trang đăng nhập: {}", loginPage.getPageTitle());
        assertEquals(expectedTitle, loginPage.getPageTitle());

        OrangeHrmDashboardPage dashboardPage = loginPage.loginAs(username, password);
        assertTrue(dashboardPage.isLoaded(), "Dashboard phải hiển thị sau khi đăng nhập thành công");
        assertEquals(expectedTitle, dashboardPage.getPageTitle());
    }
}

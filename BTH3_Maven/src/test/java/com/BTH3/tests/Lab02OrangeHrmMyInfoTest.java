package com.BTH3.tests;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;

import com.BTH3.base.BaseTest;
import com.BTH3.pages.OrangeHrmDashboardPage;
import com.BTH3.pages.OrangeHrmLoginPage;
import com.BTH3.pages.OrangeHrmMaintenancePage;
import com.BTH3.pages.OrangeHrmMyInfoPage;
import com.BTH3.utils.LogUtils;
import com.BTH3.utils.TestDataReader;

/**
 * Lab02: Kiểm thử luồng đăng nhập -> Maintenance -> My Info trên OrangeHRM.
 */
@Tag("e2e")
class Lab02OrangeHrmMyInfoTest extends BaseTest {

    private static final Logger LOG = LogUtils.getLogger(Lab02OrangeHrmMyInfoTest.class);
    private static final String TEST_DATA = "orangehrm.properties";

    @Test
    void testReadEmployeePersonalDetailsAfterMaintenanceCheck() {
        String username = TestDataReader.getString(TEST_DATA, "orangehrm.username");
        String password = TestDataReader.getString(TEST_DATA, "orangehrm.password");

        OrangeHrmDashboardPage dashboardPage = new OrangeHrmLoginPage(driver)
                .open()
                .loginAs(username, password);
        assertTrue(dashboardPage.isLoaded(), "Dashboard phải tải thành công");

        OrangeHrmMaintenancePage maintenancePage = dashboardPage
                .openMaintenance()
                .confirmAdministratorAccess(password);
        assertTrue(maintenancePage.isAccessConfirmed(), "Phải xác nhận được quyền Maintenance");

        OrangeHrmMyInfoPage myInfoPage = maintenancePage
                .navigateToMyInfo()
                .waitForPersonalDetailsLoaded();

        LOG.info("Tiêu đề trang My Info: {}", myInfoPage.getPageTitle());
        String firstName = myInfoPage.getFirstName();
        String middleName = myInfoPage.getMiddleName();
        String lastName = myInfoPage.getLastName();

        LOG.info("First Name: {}, Middle Name: {}, Last Name: {}", firstName, middleName, lastName);
        assertFalse(firstName.trim().isEmpty(), "First Name không được để trống");
        assertFalse(lastName.trim().isEmpty(), "Last Name không được để trống");
    }
}

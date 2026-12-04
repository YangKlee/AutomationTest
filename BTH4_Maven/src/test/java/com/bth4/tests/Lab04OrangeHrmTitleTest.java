package com.bth4.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.bth4.base.BaseTest;
import com.bth4.pages.OrangeHrmLoginPage;
import com.bth4.utils.TestDataReader;

/**
 * Lab 04: Verify OrangeHRM login page title and visibility.
 */
public class Lab04OrangeHrmTitleTest extends BaseTest {

    @Test(description = "Verify OrangeHRM homepage title matches expected title")
    public void verifyOrangeHrmHomepageTitle() {
        String expectedTitle = TestDataReader.getString("lab04.expectedTitle");

        OrangeHrmLoginPage loginPage = new OrangeHrmLoginPage(getDriver())
                .open()
                .waitForLoginFormVisible();

        Assert.assertTrue(loginPage.isUsernameFieldVisible(), "OrangeHRM username field should be visible");
        Assert.assertEquals(loginPage.getPageTitle(), expectedTitle, "OrangeHRM homepage title mismatch");
    }
}

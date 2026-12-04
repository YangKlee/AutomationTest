package com.BTH3.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.BTH3.base.BasePage;

/**
 * Page Object cho màn hình Dashboard sau khi đăng nhập OrangeHRM.
 */
public class OrangeHrmDashboardPage extends BasePage {

    // Locators
    private static final By SIDEBAR_NAV = By.cssSelector("aside.oxd-sidepanel nav");
    private static final By HEADER_TITLE = By.cssSelector("header.oxd-topbar h6");
    private static final By MAINTENANCE_MENU = By.xpath("//a[contains(@href, '/maintenance/viewMaintenanceModule')]");
    private static final By MY_INFO_MENU = By.xpath("//a[contains(@href, '/pim/viewMyDetails')]");

    public OrangeHrmDashboardPage(WebDriver driver) {
        super(driver);
    }

    // Business Actions
    public boolean isLoaded() {
        return isDisplayed(SIDEBAR_NAV) && isDisplayed(HEADER_TITLE);
    }

    public String getHeaderText() {
        return getText(HEADER_TITLE);
    }

    public OrangeHrmMaintenancePage openMaintenance() {
        click(MAINTENANCE_MENU);
        return new OrangeHrmMaintenancePage(driver);
    }

    public OrangeHrmMyInfoPage openMyInfo() {
        click(MY_INFO_MENU);
        return new OrangeHrmMyInfoPage(driver);
    }
}

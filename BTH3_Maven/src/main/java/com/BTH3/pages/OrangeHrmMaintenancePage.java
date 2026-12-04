package com.BTH3.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.BTH3.base.BasePage;

/**
 * Page Object cho màn hình xác nhận quyền quản trị (Maintenance) trên OrangeHRM.
 */
public class OrangeHrmMaintenancePage extends BasePage {

    // Locators
    private static final By PASSWORD_INPUT = By.name("password");
    private static final By CONFIRM_BUTTON = By.cssSelector("button[type='submit']");
    private static final By HEADER_TITLE = By.cssSelector("header.oxd-topbar h6");
    private static final By MY_INFO_MENU = By.xpath("//a[contains(@href, '/pim/viewMyDetails')]");

    public OrangeHrmMaintenancePage(WebDriver driver) {
        super(driver);
    }

    // Business Actions
    public OrangeHrmMaintenancePage confirmAdministratorAccess(String password) {
        type(PASSWORD_INPUT, password);
        click(CONFIRM_BUTTON);
        return this;
    }

    public boolean isAccessConfirmed() {
        return isDisplayed(HEADER_TITLE);
    }

    public OrangeHrmMyInfoPage navigateToMyInfo() {
        click(MY_INFO_MENU);
        return new OrangeHrmMyInfoPage(driver);
    }
}

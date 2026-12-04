package com.BTH6.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.BTH6.base.BasePage;

/**
 * Page Object cho trang Dashboard OrangeHRM.
 */
public class DashboardPage extends BasePage {

    // ==================== LOCATORS ====================
    private final By dashboardHeader = By.xpath("//h6[contains(@class,'oxd-topbar-header-breadcrumb-module')]");
    private final By menuMyInfo = By.xpath("//aside//nav//ul//li//a[contains(@href, '/pim/viewMyDetails')]");
    private final By userDropdown = By.xpath("//span[contains(@class,'oxd-userdropdown-tab')]");
    private final By logoutLink = By.xpath("//a[contains(text(),'Logout')]");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    // ==================== BUSINESS METHODS ====================

    public boolean isDashboardLoaded() {
        return isElementDisplayed(dashboardHeader);
    }

    public String getDashboardHeaderTitle() {
        return getText(dashboardHeader);
    }

    public MyInfoPage navigateToMyInfo() {
        clickElement(menuMyInfo);
        waitForPageLoaded();
        return new MyInfoPage(driver);
    }

    public SignInPage logout() {
        clickElement(userDropdown);
        clickElement(logoutLink);
        return new SignInPage(driver);
    }
}

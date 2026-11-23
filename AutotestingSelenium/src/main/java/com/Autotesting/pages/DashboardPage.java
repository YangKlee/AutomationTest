package com.Autotesting.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import com.Autotesting.base.ValidateHelper;

public class DashboardPage {

    private WebDriver driver;
    private ValidateHelper validateHelper;

    // Locators
    private By dashboardHeader = By.xpath("//h6[contains(@class,'oxd-topbar-header-breadcrumb-module')]");
    private By menuMyInfo = By.xpath("//aside//nav//ul//li//a[contains(@href, '/pim/viewMyDetails')]");
    private By userDropdown = By.xpath("//span[contains(@class,'oxd-userdropdown-tab')]");
    private By logoutLink = By.xpath("//a[contains(text(),'Logout')]");

    public DashboardPage(WebDriver driver) {
        this.driver = driver;
        this.validateHelper = new ValidateHelper(driver);
    }

    public boolean isDashboardLoaded() {
        return validateHelper.verifyElementDisplayed(dashboardHeader);
    }

    public String getDashboardHeaderTitle() {
        return validateHelper.getText(dashboardHeader);
    }

    public MyInfoPage navigateToMyInfo() {
        validateHelper.clickElement(menuMyInfo);
        validateHelper.waitForPageLoaded();
        return new MyInfoPage(driver);
    }

    public SignInPage logout() {
        validateHelper.clickElement(userDropdown);
        validateHelper.clickElement(logoutLink);
        return new SignInPage(driver);
    }
}

package com.BTH6.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.BTH6.base.ValidateHelper;

/**
 * POM cho trang Dashboard OrangeHRM - sử dụng Actions class cho các thao tác điều hướng
 */
public class DashboardPage {

    private final WebDriver driver;
    private final ValidateHelper validateHelper;

    private final By dashboardHeader = By.xpath("//h6[contains(@class,'oxd-topbar-header-breadcrumb-module')]");
    private final By menuMyInfo = By.xpath("//aside//nav//ul//li//a[contains(@href, '/pim/viewMyDetails')]");
    private final By userDropdown = By.xpath("//span[contains(@class,'oxd-userdropdown-tab')]");
    private final By logoutLink = By.xpath("//a[contains(text(),'Logout')]");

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

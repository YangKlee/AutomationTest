package com.BTH6.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.BTH6.base.BasePage;
import com.BTH6.utils.ConfigReader;

/**
 * Page Object cho trang đăng nhập OrangeHRM.
 */
public class SignInPage extends BasePage {

    // ==================== LOCATORS ====================
    private final By usernameInput = By.xpath("//input[@name='username']");
    private final By passwordInput = By.xpath("//input[@name='password']");
    private final By loginButton = By.xpath("//button[@type='submit']");
    private final By loginHeading = By.xpath("//h5[contains(@class,'orangehrm-login-title')]");
    private final By alertErrorMessage = By.xpath("//div[contains(@class,'oxd-alert-content')]//p");

    public SignInPage(WebDriver driver) {
        super(driver);
    }

    // ==================== BUSINESS METHODS ====================

    public void openPage() {
        openUrl(ConfigReader.get("url.orangehrm"));
    }

    public void enterUsername(String username) {
        setText(usernameInput, username);
    }

    public void enterPassword(String password) {
        setText(passwordInput, password);
    }

    public DashboardPage clickLoginButton() {
        clickElement(loginButton);
        return new DashboardPage(driver);
    }

    public DashboardPage loginAs(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        return clickLoginButton();
    }

    public boolean isTitleMatching(String expectedTitle) {
        return verifyPageTitle(expectedTitle);
    }

    public boolean isLoginHeadingMatching(String expectedHeading) {
        return verifyElementText(loginHeading, expectedHeading);
    }

    public String getErrorMessage() {
        return getText(alertErrorMessage);
    }

    public boolean isLoaded() {
        return isElementDisplayed(usernameInput) && isElementDisplayed(loginButton);
    }
}

package com.BTH6.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.BTH6.base.ValidateHelper;

/**
 * POM cho trang đăng nhập OrangeHRM - mọi thao tác nhập liệu và click sử dụng Actions class
 */
public class SignInPage {

    private final WebDriver driver;
    private final ValidateHelper validateHelper;

    public static final String PAGE_URL = "https://opensource-demo.orangehrmlive.com/";

    private final By usernameInput = By.xpath("//input[@name='username']");
    private final By passwordInput = By.xpath("//input[@name='password']");
    private final By loginButton = By.xpath("//button[@type='submit']");
    private final By loginHeading = By.xpath("//h5[contains(@class,'orangehrm-login-title')]");
    private final By alertErrorMessage = By.xpath("//div[contains(@class,'oxd-alert-content')]//p");

    public SignInPage(WebDriver driver) {
        this.driver = driver;
        this.validateHelper = new ValidateHelper(driver);
    }

    public void openPage() {
        driver.get(PAGE_URL);
        validateHelper.waitForPageLoaded();
    }

    public DashboardPage signIn(String username, String password) {
        validateHelper.setText(usernameInput, username);
        validateHelper.setText(passwordInput, password);
        validateHelper.clickElement(loginButton);
        return new DashboardPage(driver);
    }

    public boolean verifySignInPageTitle(String expectedTitle) {
        return validateHelper.verifyPageTitle(expectedTitle);
    }

    public boolean verifyLoginHeading(String expectedHeading) {
        return validateHelper.verifyElementText(loginHeading, expectedHeading);
    }

    public String getErrorMessage() {
        return validateHelper.getText(alertErrorMessage);
    }

    public boolean isLoaded() {
        return validateHelper.verifyElementDisplayed(usernameInput)
                && validateHelper.verifyElementDisplayed(loginButton);
    }
}

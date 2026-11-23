package com.Autotesting.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import com.Autotesting.base.ValidateHelper;

public class SignInPage {

    private WebDriver driver;
    private ValidateHelper validateHelper;

    public static final String PAGE_URL = "https://opensource-demo.orangehrmlive.com/";

    // Locators
    private By usernameInput = By.xpath("//input[@name='username']");
    private By passwordInput = By.xpath("//input[@name='password']");
    private By loginButton = By.xpath("//button[@type='submit']");
    private By forgotPasswordLink = By.xpath("//p[contains(@class,'orangehrm-login-forgot-header')]");
    private By loginHeading = By.xpath("//h5[contains(@class,'orangehrm-login-title')]");
    private By alertErrorMessage = By.xpath("//div[contains(@class,'oxd-alert-content')]//p");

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
        return validateHelper.verifyElementDisplayed(usernameInput) && validateHelper.verifyElementDisplayed(loginButton);
    }
}

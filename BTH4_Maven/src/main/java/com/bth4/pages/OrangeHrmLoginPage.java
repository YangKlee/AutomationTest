package com.bth4.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.bth4.base.BasePage;
import com.bth4.utils.ConfigReader;

/**
 * Page Object for OrangeHRM Login Page (https://opensource-demo.orangehrmlive.com/).
 */
public class OrangeHrmLoginPage extends BasePage {

    private final By usernameInput = By.name("username");
    private final By passwordInput = By.name("password");
    private final By loginButton = By.cssSelector("button[type='submit']");

    public OrangeHrmLoginPage(WebDriver driver) {
        super(driver);
    }

    public OrangeHrmLoginPage open() {
        openUrl(ConfigReader.get("url.orangehrm.login"));
        return this;
    }

    public OrangeHrmLoginPage waitForLoginFormVisible() {
        waitForVisible(usernameInput);
        return this;
    }

    public OrangeHrmLoginPage enterUsername(String username) {
        type(usernameInput, username);
        return this;
    }

    public OrangeHrmLoginPage enterPassword(String password) {
        type(passwordInput, password);
        return this;
    }

    public OrangeHrmLoginPage clickLoginButton() {
        click(loginButton);
        return this;
    }

    public void loginAs(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLoginButton();
    }

    public boolean isUsernameFieldVisible() {
        return isDisplayed(usernameInput);
    }
}

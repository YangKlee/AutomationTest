package com.BTH3.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.BTH3.base.BasePage;
import com.BTH3.utils.ConfigReader;

/**
 * Page Object cho màn hình đăng nhập OrangeHRM.
 */
public class OrangeHrmLoginPage extends BasePage {

    // Locators
    private static final By USERNAME_INPUT = By.name("username");
    private static final By PASSWORD_INPUT = By.name("password");
    private static final By LOGIN_BUTTON = By.cssSelector("button[type='submit']");

    public OrangeHrmLoginPage(WebDriver driver) {
        super(driver);
    }

    // Business Actions
    public OrangeHrmLoginPage open() {
        openUrl(ConfigReader.getUrl("url.orangehrm"));
        waitForVisible(USERNAME_INPUT);
        return this;
    }

    public OrangeHrmLoginPage enterUsername(String username) {
        type(USERNAME_INPUT, username);
        return this;
    }

    public OrangeHrmLoginPage enterPassword(String password) {
        click(PASSWORD_INPUT);
        type(PASSWORD_INPUT, password);
        return this;
    }

    public OrangeHrmDashboardPage clickLoginButton() {
        click(LOGIN_BUTTON);
        return new OrangeHrmDashboardPage(driver);
    }

    public OrangeHrmDashboardPage loginAs(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        return clickLoginButton();
    }
}

package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import base.BasePage;
import utils.ConfigReader;

/**
 * Page Object cho trang Login / Signup (/login).
 */
public class LoginPage extends BasePage {

    private static final By LOGIN_HEADING = By.cssSelector(".login-form h2");
    private static final By LOGIN_EMAIL_INPUT = By.cssSelector("input[data-qa='login-email']");
    private static final By LOGIN_PASSWORD_INPUT = By.cssSelector(".login-form input[name='password']");
    private static final By LOGIN_BUTTON = By.cssSelector("button[data-qa='login-button']");
    private static final By LOGIN_ERROR_MESSAGE = By.cssSelector(".login-form form p");

    private static final By SIGNUP_HEADING = By.cssSelector(".signup-form h2");
    private static final By SIGNUP_NAME_INPUT = By.cssSelector("input[data-qa='signup-name']");
    private static final By SIGNUP_EMAIL_INPUT = By.cssSelector("input[data-qa='signup-email']");
    private static final By SIGNUP_BUTTON = By.cssSelector("button[data-qa='signup-button']");
    private static final By SIGNUP_ERROR_MESSAGE = By.cssSelector(".signup-form form p");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        openUrl(ConfigReader.getBaseUrl() + "/login");
        return this;
    }

    // ==================== LOGIN SECTION ====================

    public boolean isLoginSectionVisible() {
        return isElementDisplayed(LOGIN_HEADING);
    }

    public String getLoginHeading() {
        return getCleanText(LOGIN_HEADING);
    }

    public void login(String email, String password) {
        setText(LOGIN_EMAIL_INPUT, email);
        setText(LOGIN_PASSWORD_INPUT, password);
        safeClick(LOGIN_BUTTON);
        waitForPageLoaded();
        hideAds();
    }

    public HomePage loginExpectingSuccess(String email, String password) {
        login(email, password);
        return new HomePage(driver);
    }

    public boolean isLoginErrorDisplayed() {
        return isElementDisplayed(LOGIN_ERROR_MESSAGE);
    }

    public String getLoginErrorMessage() {
        return getCleanText(LOGIN_ERROR_MESSAGE);
    }

    // ==================== SIGNUP SECTION ====================

    public boolean isSignupSectionVisible() {
        return isElementDisplayed(SIGNUP_HEADING);
    }

    public String getSignupHeading() {
        return getCleanText(SIGNUP_HEADING);
    }

    public void startSignup(String name, String email) {
        setText(SIGNUP_NAME_INPUT, name);
        setText(SIGNUP_EMAIL_INPUT, email);
        safeClick(SIGNUP_BUTTON);
        waitForPageLoaded();
        hideAds();
    }

    public RegisterPage startSignupExpectingRegisterPage(String name, String email) {
        startSignup(name, email);
        return new RegisterPage(driver);
    }

    public boolean isSignupErrorDisplayed() {
        return isElementDisplayed(SIGNUP_ERROR_MESSAGE);
    }

    public String getSignupErrorMessage() {
        return getCleanText(SIGNUP_ERROR_MESSAGE);
    }
}

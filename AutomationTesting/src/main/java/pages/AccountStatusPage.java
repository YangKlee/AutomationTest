package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import base.BasePage;

/**
 * Page Object cho trang xac nhan trang thai tai khoan (/account_created va /delete_account).
 */
public class AccountStatusPage extends BasePage {

    private static final By ACCOUNT_CREATED_HEADING = By.cssSelector("h2[data-qa='account-created']");
    private static final By ACCOUNT_DELETED_HEADING = By.cssSelector("h2[data-qa='account-deleted']");
    private static final By CONTINUE_BUTTON = By.cssSelector("a[data-qa='continue-button']");

    public AccountStatusPage(WebDriver driver) {
        super(driver);
    }

    public boolean isAccountCreatedVisible() {
        return isElementDisplayed(ACCOUNT_CREATED_HEADING);
    }

    public String getAccountCreatedText() {
        return getCleanText(ACCOUNT_CREATED_HEADING);
    }

    public boolean isAccountDeletedVisible() {
        return isElementDisplayed(ACCOUNT_DELETED_HEADING);
    }

    public String getAccountDeletedText() {
        return getCleanText(ACCOUNT_DELETED_HEADING);
    }

    public HomePage clickContinue() {
        clickLinkWithVignetteGuard(CONTINUE_BUTTON);
        return new HomePage(driver);
    }
}

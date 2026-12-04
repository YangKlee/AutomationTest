package com.BTH6.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.BTH6.base.BasePage;
import com.BTH6.utils.ConfigReader;

/**
 * Page Object cho bài thực hành xử lý Popup Window (Guru99 Popup Demo).
 */
public class PopupWindowPage extends BasePage {

    // ==================== LOCATORS ====================
    private final By clickHereLink = By.xpath("//a[contains(@href,'articles_popup.php')]");
    private final By emailInput = By.name("emailid");
    private final By submitBtn = By.name("btnLogin");
    private final By accessDetailsHeading = By.xpath("//h2[contains(.,'Access details')]");
    private final By userIdCell = By.xpath("//td[contains(text(),'User ID')]/following-sibling::td");

    private String mainWindowHandle;

    public PopupWindowPage(WebDriver driver) {
        super(driver);
    }

    // ==================== BUSINESS METHODS ====================

    public void openPage() {
        openUrl(ConfigReader.get("url.guru.popup"));
        mainWindowHandle = getCurrentWindowHandle();
    }

    public String getMainWindowHandle() {
        return mainWindowHandle;
    }

    public String openPopupAndSwitch() {
        mainWindowHandle = getCurrentWindowHandle();
        clickElement(clickHereLink);
        return switchToNewWindow(mainWindowHandle);
    }

    public void submitEmailInPopup(String email) {
        setText(emailInput, email);
        clickElement(submitBtn);
        waitForPageLoaded();
    }

    public boolean isAccessDetailsDisplayed() {
        return isElementDisplayed(accessDetailsHeading);
    }

    public String getGeneratedUserId() {
        return getText(userIdCell);
    }

    public int getOpenWindowCount() {
        return getWindowCount();
    }

    public void closePopupAndReturnToMain() {
        closeCurrentWindowAndSwitchBack(mainWindowHandle);
    }

    public boolean isMainClickHereVisible() {
        return isElementDisplayed(clickHereLink);
    }
}

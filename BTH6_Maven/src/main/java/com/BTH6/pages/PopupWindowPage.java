package com.BTH6.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.BTH6.base.ValidateHelper;

/**
 * POM cho bài thực hành xử lý Popup Window (Guru99 Popup Demo)
 * Sử dụng Actions class cho thao tác click/nhập liệu và getWindowHandles() để chuyển cửa sổ.
 */
public class PopupWindowPage {

    private final WebDriver driver;
    private final ValidateHelper validateHelper;

    public static final String PAGE_URL = "https://demo.guru99.com/popup.php";

    private final By clickHereLink = By.xpath("//a[contains(@href,'articles_popup.php')]");
    private final By emailInput = By.name("emailid");
    private final By submitBtn = By.name("btnLogin");
    private final By accessDetailsHeading = By.xpath("//h2[contains(.,'Access details')]");
    private final By userIdCell = By.xpath("//td[contains(text(),'User ID')]/following-sibling::td");

    private String mainWindowHandle;

    public PopupWindowPage(WebDriver driver) {
        this.driver = driver;
        this.validateHelper = new ValidateHelper(driver);
    }

    public void openPage() {
        driver.get(PAGE_URL);
        validateHelper.waitForPageLoaded();
        mainWindowHandle = validateHelper.getCurrentWindowHandle();
    }

    public String getMainWindowHandle() {
        return mainWindowHandle;
    }

    public String openPopupAndSwitch() {
        mainWindowHandle = validateHelper.getCurrentWindowHandle();
        validateHelper.clickElement(clickHereLink);
        return validateHelper.switchToNewWindow(mainWindowHandle);
    }

    public void submitEmailInPopup(String email) {
        validateHelper.setText(emailInput, email);
        validateHelper.clickElement(submitBtn);
        validateHelper.waitForPageLoaded();
    }

    public boolean isAccessDetailsDisplayed() {
        return validateHelper.verifyElementDisplayed(accessDetailsHeading);
    }

    public String getGeneratedUserId() {
        return validateHelper.getText(userIdCell);
    }

    public int getWindowCount() {
        return validateHelper.getWindowCount();
    }

    public void closePopupAndReturnToMain() {
        validateHelper.closeCurrentWindowAndSwitchBack(mainWindowHandle);
    }

    public boolean isMainClickHereVisible() {
        return validateHelper.verifyElementDisplayed(clickHereLink);
    }
}

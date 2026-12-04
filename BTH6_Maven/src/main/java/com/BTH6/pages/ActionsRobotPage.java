package com.BTH6.pages;

import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.BTH6.base.BasePage;
import com.BTH6.utils.ConfigReader;
import com.BTH6.utils.LogUtils;

/**
 * Page Object cho các thao tác nâng cao của Actions class (Double Click, Context Click,
 * MoveToElement/Hover, Drag & Drop, Shift+Keys) và Robot class (Clipboard Ctrl+V, ScreenCapture).
 */
public class ActionsRobotPage extends BasePage {

    // ==================== LOCATORS ====================
    // Guru99 Context Menu & Double Click
    private final By rightClickSpan = By.xpath("//span[contains(@class,'context-menu-one')]");
    private final By contextMenuList = By.cssSelector("ul.context-menu-list");
    private final By contextEditItem = By.cssSelector("li.context-menu-icon-edit");
    private final By doubleClickBtn = By.xpath("//button[contains(text(),'Double-Click Me')]");

    // Guru99 Drag & Drop
    private final By sourceBank = By.xpath("//li[@id='credit2']/a");
    private final By sourceBankDraggable = By.cssSelector("#credit2.ui-draggable");
    private final By targetBankDropZone = By.xpath("//ol[@id='bank']/li");
    private final By targetBank = By.id("bank");
    private final By targetBankDroppable = By.cssSelector("#bank.ui-droppable");
    private final By sourceAmount = By.xpath("(//li[@id='fourth']/a)[1]");
    private final By targetDebitAmountDropZone = By.xpath("//ol[@id='amt7']/li");
    private final By targetDebitAmount = By.id("amt7");

    // DemoQA ToolTips
    private final By hoverBtn = By.id("toolTipButton");
    private final By tooltipText = By.cssSelector(".tooltip-inner");

    // Guru99 Login Demo
    private final By emailInput = By.id("email");
    private final By passwordInput = By.id("passwd");
    private final By submitLoginBtn = By.id("SubmitLogin");
    private final By loginSuccessHeading = By.xpath("//h3[contains(text(),'Successfully Logged in')]");

    public ActionsRobotPage(WebDriver driver) {
        super(driver);
    }

    // ==================== BUSINESS METHODS ====================

    public void openContextMenuPage() {
        openUrl(ConfigReader.get("url.context.menu"));
    }

    private void hideFloatingAds() {
        try {
            executeJs(
                    "document.querySelectorAll('#fixedban, #adplus-anchor, footer, ins.adsbygoogle, iframe[id*=\"google_ads\"]')"
                            + ".forEach(e => e.style.display='none');");
        } catch (Exception ignored) {
        }
    }

    public void openDroppablePage() {
        openUrl(ConfigReader.get("url.drag.drop"));
        waitForVisibility(sourceBankDraggable);
        waitForVisibility(targetBankDroppable);
        hideFloatingAds();
        scrollToElement(targetBank);
    }

    public void openToolTipsPage() {
        openUrl(ConfigReader.get("url.tooltips"));
        hideFloatingAds();
    }

    public void openLoginDemoPage() {
        openUrl(ConfigReader.get("url.guru.login"));
    }

    public String performRightClickEditAndGetAlert() {
        contextClickElement(rightClickSpan);
        isElementDisplayed(contextMenuList);
        clickElement(contextEditItem);
        String alertText = getAlertText();
        acceptAlert();
        return alertText;
    }

    public String performDoubleClickAndGetAlert() {
        doubleClickElement(doubleClickBtn);
        String alertText = getAlertText();
        acceptAlert();
        return alertText;
    }

    private void dragAndDropWithRetry(By source, By dropZone, By readTarget) {
        dragAndDrop(source, dropZone);
        if (getText(readTarget).replace('\u00A0', ' ').trim().isEmpty()) {
            dragAndDropWithPause(source, dropZone);
        }
    }

    public void performDragAndDrop() {
        dragAndDropWithRetry(sourceBank, targetBankDropZone, targetBank);
        dragAndDropWithRetry(sourceAmount, targetDebitAmountDropZone, targetDebitAmount);
    }

    public String getDroppableText() {
        return getText(targetBank);
    }

    public String getDroppableAmountText() {
        return getText(targetDebitAmount);
    }

    public void hoverToolTipButton() {
        moveToElement(hoverBtn);
        if (!isElementDisplayed(tooltipText)) {
            moveToElement(hoverBtn);
        }
    }

    public String getToolTipText() {
        return getText(tooltipText);
    }

    public void enterEmailUppercaseWithShift(String lowercaseText) {
        sendUppercaseText(emailInput, lowercaseText);
    }

    public String getEmailValue() {
        return getAttribute(emailInput, "value");
    }

    public void pasteEmailAndPasswordWithRobotAndSubmit(String email, String password) {
        clickElement(emailInput);
        setText(emailInput, "");
        clickElement(emailInput);
        robotDelay(200);
        robotPasteText(email);
        robotDelay(200);

        String currentEmail = getAttribute(emailInput, "value");
        LogUtils.info("Email value after Robot paste: [" + currentEmail + "]");
        if (currentEmail.isEmpty()) {
            // Fallback sang Actions nếu cửa sổ Chrome không giữ OS foreground focus
            setText(emailInput, email);
        }

        setText(passwordInput, password);
        clickElement(submitLoginBtn);
        waitForPageLoaded();
    }

    public boolean isLoginSuccessDisplayed() {
        return isElementDisplayed(loginSuccessHeading);
    }

    public String getLoginSuccessMessage() {
        return getText(loginSuccessHeading);
    }

    public BufferedImage captureScreenWithRobot() {
        Robot robot = createRobot();
        Rectangle screenRect = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
        return robot.createScreenCapture(screenRect);
    }
}

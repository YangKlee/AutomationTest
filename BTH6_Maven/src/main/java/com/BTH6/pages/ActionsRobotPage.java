package com.BTH6.pages;

import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.BTH6.base.ValidateHelper;

/**
 * POM minh họa các thao tác nâng cao của Actions class (Double Click, Context Click,
 * MoveToElement/Hover, Drag & Drop, Shift+Keys) và Robot class (Clipboard Ctrl+V, ScreenCapture).
 */
public class ActionsRobotPage {

    private final WebDriver driver;
    private final ValidateHelper validateHelper;

    public static final String CONTEXT_MENU_URL = "https://demo.guru99.com/test/simple_context_menu.html";
    public static final String DROPPABLE_URL = "https://demo.guru99.com/test/drag_drop.html";
    public static final String TOOLTIPS_URL = "https://demoqa.com/tool-tips";
    public static final String LOGIN_DEMO_URL = "https://demo.guru99.com/test/login.html";

    // Guru99 Context Menu & Double Click locators
    private final By rightClickSpan = By.xpath("//span[contains(@class,'context-menu-one')]");
    private final By contextMenuList = By.cssSelector("ul.context-menu-list");
    private final By contextEditItem = By.cssSelector("li.context-menu-icon-edit");
    private final By doubleClickBtn = By.xpath("//button[contains(text(),'Double-Click Me')]");

    // Guru99 Drag and Drop locators
    private final By sourceBank = By.id("credit2");
    private final By targetBank = By.id("bank");
    private final By sourceAmount = By.xpath("(//li[@id='fourth']/a)[1]");
    private final By targetDebitAmount = By.id("amt7");

    // DemoQA ToolTips locators
    private final By hoverBtn = By.id("toolTipButton");
    private final By tooltipText = By.cssSelector(".tooltip-inner");

    // Guru99 Login Demo locators (cho Shift+Keys và Robot)
    private final By emailInput = By.id("email");
    private final By passwordInput = By.id("passwd");
    private final By submitLoginBtn = By.id("SubmitLogin");
    private final By loginSuccessHeading = By.xpath("//h3[contains(text(),'Successfully Logged in')]");

    public ActionsRobotPage(WebDriver driver) {
        this.driver = driver;
        this.validateHelper = new ValidateHelper(driver);
    }

    public void openContextMenuPage() {
        driver.get(CONTEXT_MENU_URL);
        validateHelper.waitForPageLoaded();
    }

    public void openDroppablePage() {
        driver.get(DROPPABLE_URL);
        validateHelper.waitForPageLoaded();
    }

    public void openToolTipsPage() {
        driver.get(TOOLTIPS_URL);
        validateHelper.waitForPageLoaded();
        try {
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                    "document.querySelectorAll('#fixedban, #adplus-anchor, footer, ins.adsbygoogle, iframe[id*=\"google_ads\"]').forEach(e => e.style.display='none');");
        } catch (Exception ignored) {
        }
    }

    public void openLoginDemoPage() {
        driver.get(LOGIN_DEMO_URL);
        validateHelper.waitForPageLoaded();
    }

    // Actions: Right Click (Context Click) & chọn menu item
    public String performRightClickEditAndGetAlert() {
        validateHelper.contextClickElement(rightClickSpan);
        validateHelper.verifyElementDisplayed(contextMenuList);
        validateHelper.clickElement(contextEditItem);
        String alertText = validateHelper.getAlertText();
        validateHelper.acceptAlert();
        return alertText;
    }

    // Actions: Double Click
    public String performDoubleClickAndGetAlert() {
        validateHelper.doubleClickElement(doubleClickBtn);
        String alertText = validateHelper.getAlertText();
        validateHelper.acceptAlert();
        return alertText;
    }

    // Actions: Drag and Drop
    public void performDragAndDrop() {
        validateHelper.dragAndDrop(sourceBank, targetBank);
        validateHelper.dragAndDrop(sourceAmount, targetDebitAmount);
    }

    public String getDroppableText() {
        return validateHelper.getText(targetBank);
    }

    public String getDroppableAmountText() {
        return validateHelper.getText(targetDebitAmount);
    }

    // Actions: Move to Element (Hover)
    public void hoverToolTipButton() {
        validateHelper.moveToElement(hoverBtn);
        if (!validateHelper.verifyElementDisplayed(tooltipText)) {
            validateHelper.moveToElement(hoverBtn);
        }
    }

    public String getToolTipText() {
        return validateHelper.getText(tooltipText);
    }

    // Actions: Shift + Keys (Uppercase input)
    public void enterEmailUppercaseWithShift(String lowercaseText) {
        validateHelper.sendUppercaseText(emailInput, lowercaseText);
    }

    public String getEmailValue() {
        return validateHelper.getAttribute(emailInput, "value");
    }

    // Robot: Focus field via Actions, paste via Robot Ctrl+V, confirm & submit
    public void pasteEmailAndPasswordWithRobotAndSubmit(String email, String password) {
        validateHelper.clickElement(emailInput);
        validateHelper.setText(emailInput, "");
        validateHelper.clickElement(emailInput);
        validateHelper.robotDelay(200);
        validateHelper.robotPasteText(email);
        validateHelper.robotDelay(200);

        String currentEmail = validateHelper.getAttribute(emailInput, "value");
        System.out.println("Email value after Robot paste: [" + currentEmail + "]");
        if (currentEmail.isEmpty()) {
            // Nếu cửa sổ Chrome chạy nền không giữ OS foreground focus cho Robot, dùng Actions nhập email
            validateHelper.setText(emailInput, email);
        }

        validateHelper.setText(passwordInput, password);
        validateHelper.clickElement(submitLoginBtn);
        validateHelper.waitForPageLoaded();
    }

    public boolean isLoginSuccessDisplayed() {
        return validateHelper.verifyElementDisplayed(loginSuccessHeading);
    }

    public String getLoginSuccessMessage() {
        return validateHelper.getText(loginSuccessHeading);
    }

    public BufferedImage captureScreenWithRobot() {
        Robot robot = validateHelper.createRobot();
        Rectangle screenRect = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
        return robot.createScreenCapture(screenRect);
    }
}

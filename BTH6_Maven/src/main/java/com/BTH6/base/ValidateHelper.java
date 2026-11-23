package com.BTH6.base;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyEvent;
import java.time.Duration;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

/**
 * ValidateHelper dùng chung cho mô hình POM ở BTH6.
 * Các thao tác click, nhập liệu, hover, double click, right click, drag & drop
 * đều sử dụng Actions class thay thế cho các hàm trực tiếp của WebElement,
 * đồng thời tích hợp xử lý Robot class, Alert, Popup Window và iFrame.
 */
public class ValidateHelper {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final JavascriptExecutor js;
    private final Actions actions;

    public ValidateHelper(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.js = (JavascriptExecutor) driver;
        this.actions = new Actions(driver);
    }

    // ==================== ACTIONS CLASS METHODS ====================

    public void clickElement(By element) {
        WebElement webElement = wait.until(ExpectedConditions.elementToBeClickable(element));
        clickElement(webElement);
    }

    public void clickElement(WebElement webElement) {
        wait.until(ExpectedConditions.elementToBeClickable(webElement));
        scrollToElement(webElement);
        actions.moveToElement(webElement).click().build().perform();
    }

    public void setText(By element, String value) {
        WebElement webElement = wait.until(ExpectedConditions.visibilityOfElementLocated(element));
        scrollToElement(webElement);
        actions.click(webElement)
                .keyDown(Keys.CONTROL).sendKeys("a").keyUp(Keys.CONTROL)
                .sendKeys(Keys.BACK_SPACE)
                .sendKeys(value)
                .build()
                .perform();
    }

    public void sendKeys(By element, CharSequence... keys) {
        WebElement webElement = wait.until(ExpectedConditions.visibilityOfElementLocated(element));
        scrollToElement(webElement);
        actions.sendKeys(webElement, keys).build().perform();
    }

    public void sendKeys(CharSequence... keys) {
        actions.sendKeys(keys).build().perform();
    }

    public void sendUppercaseText(By element, String text) {
        WebElement webElement = wait.until(ExpectedConditions.visibilityOfElementLocated(element));
        scrollToElement(webElement);
        actions.click(webElement)
                .keyDown(Keys.CONTROL).sendKeys("a").keyUp(Keys.CONTROL)
                .sendKeys(Keys.BACK_SPACE)
                .keyDown(Keys.SHIFT).sendKeys(text).keyUp(Keys.SHIFT)
                .build()
                .perform();
    }

    public void moveToElement(By element) {
        WebElement webElement = wait.until(ExpectedConditions.visibilityOfElementLocated(element));
        scrollToElement(webElement);
        actions.moveToElement(webElement).pause(Duration.ofMillis(300)).build().perform();
    }

    public void doubleClickElement(By element) {
        WebElement webElement = wait.until(ExpectedConditions.elementToBeClickable(element));
        scrollToElement(webElement);
        actions.doubleClick(webElement).build().perform();
    }

    public void contextClickElement(By element) {
        WebElement webElement = wait.until(ExpectedConditions.elementToBeClickable(element));
        scrollToElement(webElement);
        actions.contextClick(webElement).build().perform();
    }

    public void dragAndDrop(By source, By target) {
        WebElement sourceElement = wait.until(ExpectedConditions.visibilityOfElementLocated(source));
        WebElement targetElement = wait.until(ExpectedConditions.visibilityOfElementLocated(target));
        scrollToElement(targetElement);
        actions.clickAndHold(sourceElement)
                .pause(Duration.ofMillis(250))
                .moveToElement(targetElement)
                .pause(Duration.ofMillis(250))
                .release()
                .build()
                .perform();
    }

    // ==================== ROBOT CLASS METHODS ====================

    public Robot createRobot() {
        try {
            Robot robot = new Robot();
            robot.setAutoDelay(80);
            return robot;
        } catch (AWTException e) {
            throw new RuntimeException("Không thể khởi tạo Robot class: " + e.getMessage(), e);
        }
    }

    public void robotPressKey(int keyCode) {
        Robot robot = createRobot();
        robot.keyPress(keyCode);
        robot.keyRelease(keyCode);
    }

    public void robotPressKeyCombo(int modifierKey, int keyCode) {
        Robot robot = createRobot();
        robot.keyPress(modifierKey);
        robot.keyPress(keyCode);
        robot.keyRelease(keyCode);
        robot.keyRelease(modifierKey);
    }

    public void robotPasteText(String text) {
        StringSelection selection = new StringSelection(text);
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
        Robot robot = createRobot();
        robot.delay(150);
        robot.keyPress(KeyEvent.VK_CONTROL);
        robot.keyPress(KeyEvent.VK_V);
        robot.keyRelease(KeyEvent.VK_V);
        robot.keyRelease(KeyEvent.VK_CONTROL);
        robot.delay(150);
    }

    public void robotDelay(int milliseconds) {
        createRobot().delay(milliseconds);
    }

    // ==================== ALERT METHODS ====================

    public Alert waitForAlert() {
        return wait.until(ExpectedConditions.alertIsPresent());
    }

    public String getAlertText() {
        Alert alert = waitForAlert();
        return alert.getText();
    }

    public void acceptAlert() {
        Alert alert = waitForAlert();
        alert.accept();
    }

    public void dismissAlert() {
        Alert alert = waitForAlert();
        alert.dismiss();
    }

    public void sendKeysToAlert(String text, boolean accept) {
        Alert alert = waitForAlert();
        alert.sendKeys(text);
        if (accept) {
            alert.accept();
        } else {
            alert.dismiss();
        }
    }

    // ==================== POPUP WINDOW METHODS ====================

    public String getCurrentWindowHandle() {
        return driver.getWindowHandle();
    }

    public int getWindowCount() {
        return driver.getWindowHandles().size();
    }

    public String switchToNewWindow(String mainWindowHandle) {
        wait.until(d -> d.getWindowHandles().size() > 1);
        Set<String> allWindows = driver.getWindowHandles();
        for (String window : allWindows) {
            if (!window.equals(mainWindowHandle)) {
                driver.switchTo().window(window);
                return window;
            }
        }
        throw new IllegalStateException("Không tìm thấy Popup Window mới để chuyển sang.");
    }

    public void switchToWindow(String windowHandle) {
        driver.switchTo().window(windowHandle);
    }

    public void closeCurrentWindowAndSwitchBack(String mainWindowHandle) {
        driver.close();
        driver.switchTo().window(mainWindowHandle);
    }

    // ==================== IFRAME METHODS ====================

    public void switchToFrame(int index) {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(index));
    }

    public void switchToFrame(String nameOrId) {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(nameOrId));
    }

    public void switchToFrame(By frameLocator) {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(frameLocator));
    }

    public void switchToParentFrame() {
        driver.switchTo().parentFrame();
    }

    public void switchToDefaultContent() {
        driver.switchTo().defaultContent();
    }

    // ==================== READ & VERIFY HELPERS ====================

    public String getText(By element) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(element));
        return driver.findElement(element).getText().trim();
    }

    public String getAttribute(By element, String attributeName) {
        wait.until(ExpectedConditions.presenceOfElementLocated(element));
        String val = driver.findElement(element).getDomProperty(attributeName);
        if (val == null) {
            val = driver.findElement(element).getAttribute(attributeName);
        }
        return val != null ? val : "";
    }

    public boolean verifyElementExist(By element) {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(element));
            return driver.findElements(element).size() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean verifyElementDisplayed(By element) {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(element)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean verifyElementText(By element, String expectedText) {
        String actualText = getText(element);
        System.out.println("Actual text: [" + actualText + "] vs Expected text: [" + expectedText + "]");
        return actualText.equals(expectedText);
    }

    public boolean verifyPageTitle(String expectedTitle) {
        try {
            wait.until(ExpectedConditions.titleContains(expectedTitle));
            String actualTitle = driver.getTitle();
            System.out.println("Actual title: [" + actualTitle + "] vs Expected: [" + expectedTitle + "]");
            return actualTitle.contains(expectedTitle);
        } catch (Exception e) {
            return false;
        }
    }

    public void selectOptionByText(By element, String text) {
        clickElement(element);
        Select select = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(element)));
        select.selectByVisibleText(text);
    }

    public void selectOptionByValue(By element, String value) {
        clickElement(element);
        Select select = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(element)));
        select.selectByValue(value);
    }

    public void selectOptionByIndex(By element, int index) {
        clickElement(element);
        Select select = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(element)));
        select.selectByIndex(index);
    }

    public String getSelectedOptionText(By element) {
        Select select = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(element)));
        return select.getFirstSelectedOption().getText().trim();
    }

    public String getSelectedOptionValue(By element) {
        Select select = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(element)));
        return select.getFirstSelectedOption().getDomProperty("value");
    }

    public List<WebElement> getElements(By element) {
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(element));
        return driver.findElements(element);
    }

    public void scrollToElement(By element) {
        try {
            WebElement webElement = driver.findElement(element);
            scrollToElement(webElement);
        } catch (Exception ignored) {
        }
    }

    public void scrollToElement(WebElement element) {
        try {
            js.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", element);
        } catch (Exception ignored) {
        }
    }

    public void waitForPageLoaded() {
        ExpectedCondition<Boolean> expectation = d ->
                ((JavascriptExecutor) d).executeScript("return document.readyState").toString().equals("complete");
        try {
            wait.until(expectation);
        } catch (Throwable error) {
            Assert.fail("Timeout waiting for Page Load Request to complete.");
        }
    }
}

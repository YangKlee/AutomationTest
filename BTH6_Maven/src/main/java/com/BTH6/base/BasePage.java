package com.BTH6.base;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyEvent;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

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

import com.BTH6.utils.ConfigReader;

/**
 * Superclass cho tất cả Page Objects trong mô hình POM.
 * Đóng gói WebDriver, WebDriverWait, JavascriptExecutor, Actions, Robot,
 * xử lý Alert, Popup Window, iFrame, Dropdown và các thao tác đọc/kiểm tra phần tử.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final JavascriptExecutor js;
    protected final Actions actions;

    protected BasePage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver không được null khi khởi tạo Page Object.");
        }
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getExplicitWait()));
        this.js = (JavascriptExecutor) driver;
        this.actions = new Actions(driver);
    }

    // ==================== NAVIGATION & PAGE STATE ====================

    protected void openUrl(String url) {
        driver.get(url);
        waitForPageLoaded();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    protected Object executeJs(String script, Object... args) {
        return js.executeScript(script, args);
    }

    protected void waitForPageLoaded() {
        ExpectedCondition<Boolean> expectation = d -> {
            String state = String.valueOf(((JavascriptExecutor) d).executeScript("return document.readyState"));
            return "complete".equals(state) || "interactive".equals(state);
        };
        try {
            wait.until(expectation);
        } catch (Exception e) {
            throw new RuntimeException("Timeout khi chờ trang tải hoàn tất: " + e.getMessage(), e);
        }
    }

    protected WebElement waitForVisibility(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected <V> V waitForCondition(Function<? super WebDriver, V> condition, int timeoutSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds)).until(condition);
    }

    // ==================== ACTIONS CLASS METHODS ====================

    protected void clickElement(By locator) {
        WebElement webElement = wait.until(ExpectedConditions.elementToBeClickable(locator));
        clickElement(webElement);
    }

    protected void clickElement(WebElement webElement) {
        wait.until(ExpectedConditions.elementToBeClickable(webElement));
        scrollToElement(webElement);
        actions.moveToElement(webElement).click().build().perform();
    }

    protected void setText(By locator, String value) {
        WebElement webElement = waitForVisibility(locator);
        scrollToElement(webElement);
        actions.click(webElement)
                .keyDown(Keys.CONTROL).sendKeys("a").keyUp(Keys.CONTROL)
                .sendKeys(Keys.BACK_SPACE)
                .sendKeys(value)
                .build()
                .perform();
    }

    protected void sendKeys(By locator, CharSequence... keys) {
        WebElement webElement = waitForVisibility(locator);
        scrollToElement(webElement);
        actions.sendKeys(webElement, keys).build().perform();
    }

    protected void sendKeys(CharSequence... keys) {
        actions.sendKeys(keys).build().perform();
    }

    protected void sendUppercaseText(By locator, String text) {
        WebElement webElement = waitForVisibility(locator);
        scrollToElement(webElement);
        actions.click(webElement)
                .keyDown(Keys.CONTROL).sendKeys("a").keyUp(Keys.CONTROL)
                .sendKeys(Keys.BACK_SPACE)
                .keyDown(Keys.SHIFT).sendKeys(text).keyUp(Keys.SHIFT)
                .build()
                .perform();
    }

    protected void moveToElement(By locator) {
        WebElement webElement = waitForVisibility(locator);
        scrollToElement(webElement);
        actions.moveToElement(webElement).pause(Duration.ofMillis(300)).build().perform();
    }

    protected void doubleClickElement(By locator) {
        WebElement webElement = wait.until(ExpectedConditions.elementToBeClickable(locator));
        scrollToElement(webElement);
        actions.doubleClick(webElement).build().perform();
    }

    protected void contextClickElement(By locator) {
        WebElement webElement = wait.until(ExpectedConditions.elementToBeClickable(locator));
        scrollToElement(webElement);
        actions.contextClick(webElement).build().perform();
    }

    protected void dragAndDrop(By source, By target) {
        WebElement sourceElement = waitForVisibility(source);
        WebElement targetElement = waitForVisibility(target);
        scrollToElement(targetElement);
        new Actions(driver)
                .dragAndDrop(sourceElement, targetElement)
                .build()
                .perform();
    }

    protected void dragAndDropWithPause(By source, By target) {
        WebElement sourceElement = waitForVisibility(source);
        WebElement targetElement = waitForVisibility(target);
        scrollToElement(targetElement);
        new Actions(driver)
                .moveToElement(sourceElement)
                .pause(Duration.ofMillis(150))
                .clickAndHold(sourceElement)
                .pause(Duration.ofMillis(200))
                .moveByOffset(0, 10)
                .moveToElement(targetElement)
                .pause(Duration.ofMillis(250))
                .release(targetElement)
                .build()
                .perform();
    }

    // ==================== ROBOT CLASS METHODS ====================

    protected Robot createRobot() {
        try {
            Robot robot = new Robot();
            robot.setAutoDelay(80);
            return robot;
        } catch (AWTException e) {
            throw new RuntimeException("Không thể khởi tạo Robot class: " + e.getMessage(), e);
        }
    }

    protected void robotPressKey(int keyCode) {
        Robot robot = createRobot();
        robot.keyPress(keyCode);
        robot.keyRelease(keyCode);
    }

    protected void robotPressKeyCombo(int modifierKey, int keyCode) {
        Robot robot = createRobot();
        robot.keyPress(modifierKey);
        robot.keyPress(keyCode);
        robot.keyRelease(keyCode);
        robot.keyRelease(modifierKey);
    }

    protected void robotPasteText(String text) {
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

    protected void robotDelay(int milliseconds) {
        createRobot().delay(milliseconds);
    }

    // ==================== ALERT METHODS ====================

    protected Alert waitForAlert() {
        return wait.until(ExpectedConditions.alertIsPresent());
    }

    protected String getAlertText() {
        return waitForAlert().getText();
    }

    protected void acceptAlert() {
        waitForAlert().accept();
    }

    protected void dismissAlert() {
        waitForAlert().dismiss();
    }

    protected void sendKeysToAlert(String text, boolean accept) {
        Alert alert = waitForAlert();
        alert.sendKeys(text);
        if (accept) {
            alert.accept();
        } else {
            alert.dismiss();
        }
    }

    // ==================== POPUP WINDOW METHODS ====================

    protected String getCurrentWindowHandle() {
        return driver.getWindowHandle();
    }

    protected int getWindowCount() {
        return driver.getWindowHandles().size();
    }

    protected String switchToNewWindow(String mainWindowHandle) {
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

    protected void switchToWindow(String windowHandle) {
        driver.switchTo().window(windowHandle);
    }

    protected void closeCurrentWindowAndSwitchBack(String mainWindowHandle) {
        driver.close();
        driver.switchTo().window(mainWindowHandle);
    }

    // ==================== IFRAME METHODS ====================

    protected void switchToFrame(int index) {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(index));
    }

    protected void switchToFrame(String nameOrId) {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(nameOrId));
    }

    protected void switchToFrame(By frameLocator) {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(frameLocator));
    }

    protected void switchToParentFrame() {
        driver.switchTo().parentFrame();
    }

    protected void switchToDefaultContent() {
        driver.switchTo().defaultContent();
    }

    // ==================== READ, SELECT & VERIFY HELPERS ====================

    protected String getText(By locator) {
        waitForVisibility(locator);
        return driver.findElement(locator).getText().trim();
    }

    protected String getAttribute(By locator, String attributeName) {
        wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        WebElement element = driver.findElement(locator);
        String val = element.getDomProperty(attributeName);
        if (val == null) {
            val = element.getAttribute(attributeName);
        }
        return val != null ? val : "";
    }

    protected boolean isElementPresent(By locator) {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(locator));
            return !driver.findElements(locator).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    protected boolean isElementDisplayed(By locator) {
        try {
            return waitForVisibility(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    protected boolean isElementSelected(By locator) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator)).isSelected();
    }

    protected boolean verifyElementText(By locator, String expectedText) {
        return getText(locator).equals(expectedText);
    }

    protected boolean verifyPageTitle(String expectedTitle) {
        try {
            wait.until(ExpectedConditions.titleContains(expectedTitle));
            return driver.getTitle().contains(expectedTitle);
        } catch (Exception e) {
            return false;
        }
    }

    protected void selectOptionByText(By locator, String text) {
        clickElement(locator);
        Select select = new Select(waitForVisibility(locator));
        select.selectByVisibleText(text);
    }

    protected void selectOptionByValue(By locator, String value) {
        clickElement(locator);
        Select select = new Select(waitForVisibility(locator));
        select.selectByValue(value);
    }

    protected void selectOptionByIndex(By locator, int index) {
        clickElement(locator);
        Select select = new Select(waitForVisibility(locator));
        select.selectByIndex(index);
    }

    protected String getSelectedOptionText(By locator) {
        Select select = new Select(waitForVisibility(locator));
        return select.getFirstSelectedOption().getText().trim();
    }

    protected String getSelectedOptionValue(By locator) {
        Select select = new Select(waitForVisibility(locator));
        return select.getFirstSelectedOption().getDomProperty("value");
    }

    protected List<WebElement> getElements(By locator) {
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
        return driver.findElements(locator);
    }

    protected void scrollToElement(By locator) {
        try {
            WebElement webElement = driver.findElement(locator);
            scrollToElement(webElement);
        } catch (Exception ignored) {
        }
    }

    protected void scrollToElement(WebElement element) {
        try {
            js.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", element);
        } catch (Exception ignored) {
        }
    }
}

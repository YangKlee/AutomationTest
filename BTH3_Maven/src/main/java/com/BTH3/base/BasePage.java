package com.BTH3.base;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.BTH3.utils.ConfigReader;

/**
 * Lớp cha (Superclass) cho toàn bộ Page Object, đóng gói WebDriver, WebDriverWait
 * và các thao tác tương tác DOM dùng chung.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver không được null khi khởi tạo Page Object");
        }
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getExplicitWaitSeconds()));
    }

    public void openUrl(String url) {
        driver.get(url);
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected WebElement waitForClickable(WebElement element) {
        return wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    protected WebElement waitForPresence(By locator) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    protected boolean waitForUrlContains(String fragment) {
        return wait.until(ExpectedConditions.urlContains(fragment));
    }

    protected boolean waitForAttributeValue(By locator, String attribute, String expectedValue) {
        return wait.until(ExpectedConditions.attributeToBe(locator, attribute, expectedValue));
    }

    protected List<WebElement> waitForCountMoreThan(By locator, int count) {
        return wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(locator, count));
    }

    protected <T> T waitUntil(Function<WebDriver, T> condition) {
        return wait.until(condition);
    }

    protected void click(By locator) {
        WebElement element = waitForClickable(locator);
        scrollToElement(element);
        element.click();
    }

    protected void click(WebElement element) {
        scrollToElement(element);
        waitForClickable(element).click();
    }

    protected void type(By locator, String text) {
        WebElement element = waitForVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected void clearAndType(By locator, String text) {
        WebElement element = waitForVisible(locator);
        element.sendKeys(Keys.CONTROL, "a");
        element.sendKeys(text);
    }

    protected void sendKeys(By locator, CharSequence... keys) {
        WebElement element = waitForVisible(locator);
        element.sendKeys(keys);
    }

    protected void scrollToElement(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'});", element);
    }

    protected void setChecked(WebElement element, boolean selected) {
        if (element.isSelected() != selected) {
            click(element);
        }
        wait.until(d -> element.isSelected() == selected);
    }

    protected Select getSelect(By locator) {
        return new Select(waitForVisible(locator));
    }

    protected void selectByVisibleText(By locator, String text) {
        getSelect(locator).selectByVisibleText(text);
    }

    protected void selectByValue(By locator, String value) {
        getSelect(locator).selectByValue(value);
    }

    protected void selectByIndex(By locator, int index) {
        getSelect(locator).selectByIndex(index);
    }

    protected String getText(By locator) {
        return waitForVisible(locator).getText().trim();
    }

    protected String getInputValue(By locator) {
        String value = waitForVisible(locator).getDomProperty("value");
        return value != null ? value : "";
    }

    protected List<WebElement> findElements(By locator) {
        return driver.findElements(locator);
    }

    protected boolean isDisplayed(By locator) {
        try {
            return waitForVisible(locator).isDisplayed();
        } catch (RuntimeException e) {
            return false;
        }
    }
}

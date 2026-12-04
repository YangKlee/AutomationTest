package com.bth4.base;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.bth4.utils.ConfigReader;
import com.bth4.utils.LogUtil;

/**
 * Superclass for all Page Objects providing reusable WebDriver wait, click,
 * input, select, and navigation helpers.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver must not be null");
        }
        this.driver = driver;
        int explicitWaitSeconds = ConfigReader.getInt("explicit.wait.seconds", 20);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(explicitWaitSeconds));
    }

    protected void openUrl(String url) {
        LogUtil.info("Navigating to: " + url);
        try {
            driver.get(url);
        } catch (TimeoutException e) {
            LogUtil.warn("Page load timed out for " + url + "; continuing with available DOM.");
        }

        int manualWaitSeconds = ConfigReader.getInt("manual.captcha.wait.seconds", 0);
        if (manualWaitSeconds > 0) {
            LogUtil.info("Waiting " + manualWaitSeconds + "s for manual verification (config manual.captcha.wait.seconds)...");
            try {
                Thread.sleep(Duration.ofSeconds(manualWaitSeconds).toMillis());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected List<WebElement> waitForPresenceAll(By locator) {
        return wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
    }

    protected void scrollToCenter(WebElement element) {
        if (driver instanceof JavascriptExecutor) {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", element);
        }
    }

    protected void click(By locator) {
        WebElement element = waitForClickable(locator);
        scrollToCenter(element);
        try {
            element.click();
        } catch (ElementClickInterceptedException e) {
            LogUtil.warn("Click intercepted on " + locator + "; retrying with JavaScript click.");
            if (driver instanceof JavascriptExecutor) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
            } else {
                throw e;
            }
        }
    }

    protected void type(By locator, String text) {
        WebElement element = waitForVisible(locator);
        scrollToCenter(element);
        element.clear();
        element.sendKeys(text);
    }

    protected String getText(By locator) {
        return waitForVisible(locator).getText().trim();
    }

    protected String getAttribute(By locator, String attributeName) {
        return waitForVisible(locator).getAttribute(attributeName);
    }

    protected boolean isSelected(By locator) {
        return waitForVisible(locator).isSelected();
    }

    protected boolean isDisplayed(By locator) {
        try {
            return waitForVisible(locator).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected Select getSelect(By locator) {
        WebElement element = waitForClickable(locator);
        scrollToCenter(element);
        return new Select(element);
    }

    protected void selectByVisibleText(By locator, String visibleText) {
        getSelect(locator).selectByVisibleText(visibleText);
    }

    protected void selectByValue(By locator, String value) {
        getSelect(locator).selectByValue(value);
    }

    protected void selectByIndex(By locator, int index) {
        getSelect(locator).selectByIndex(index);
    }

    protected String getFirstSelectedOptionText(By locator) {
        return getSelect(locator).getFirstSelectedOption().getText().trim();
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}

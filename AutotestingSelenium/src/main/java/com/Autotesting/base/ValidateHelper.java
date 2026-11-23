package com.Autotesting.base;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

public class ValidateHelper {

    private WebDriver driver;
    private WebDriverWait wait;
    private JavascriptExecutor js;

    public ValidateHelper(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.js = (JavascriptExecutor) driver;
    }

    public void setText(By element, String value) {
        WebElement webElement = wait.until(ExpectedConditions.visibilityOfElementLocated(element));
        webElement.clear();
        webElement.sendKeys(value);
    }

    public void clickElement(By element) {
        wait.until(ExpectedConditions.elementToBeClickable(element));
        scrollToElement(element);
        driver.findElement(element).click();
    }

    public void clickElement(WebElement webElement) {
        wait.until(ExpectedConditions.elementToBeClickable(webElement));
        scrollToElement(webElement);
        webElement.click();
    }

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
        Select select = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(element)));
        select.selectByVisibleText(text);
    }

    public void selectOptionByValue(By element, String value) {
        Select select = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(element)));
        select.selectByValue(value);
    }

    public void selectOptionByIndex(By element, int index) {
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
            js.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", element);
        } catch (Exception ignored) {
        }
    }

    public void waitForPageLoaded() {
        ExpectedCondition<Boolean> expectation = driver ->
                ((JavascriptExecutor) driver).executeScript("return document.readyState").toString().equals("complete");
        try {
            wait.until(expectation);
        } catch (Throwable error) {
            Assert.fail("Timeout waiting for Page Load Request to complete.");
        }
    }
}

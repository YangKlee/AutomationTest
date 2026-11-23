package com.Autotesting.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.Autotesting.base.ValidateHelper;

public class GoogleSearchPage {

    private WebDriver driver;
    private ValidateHelper validateHelper;
    private WebDriverWait wait;

    public static final String PAGE_URL = "https://www.google.com";

    // Locators
    private By searchBox = By.name("q");
    private By searchButton = By.name("btnK");
    private By searchResults = By.id("search");

    public GoogleSearchPage(WebDriver driver) {
        this.driver = driver;
        this.validateHelper = new ValidateHelper(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void openPage() {
        driver.get(PAGE_URL);
        validateHelper.waitForPageLoaded();
    }

    public void search(String keyword) {
        WebElement box = wait.until(ExpectedConditions.visibilityOfElementLocated(searchBox));
        box.clear();
        box.sendKeys(keyword);
        box.sendKeys(Keys.ENTER);
        waitForResults();
    }

    public void searchByButton(String keyword) {
        WebElement box = wait.until(ExpectedConditions.visibilityOfElementLocated(searchBox));
        box.clear();
        box.sendKeys(keyword);
        box.sendKeys(Keys.ESCAPE); // close suggestions

        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(searchButton));
        btn.click();
        waitForResults();
    }

    public void searchEmpty() {
        WebElement box = wait.until(ExpectedConditions.visibilityOfElementLocated(searchBox));
        box.sendKeys(Keys.ENTER);
    }

    public void changeSearchKeyword(String newKeyword) {
        WebElement box = wait.until(ExpectedConditions.visibilityOfElementLocated(searchBox));
        box.sendKeys(Keys.CONTROL, "a");
        box.sendKeys(newKeyword);
        box.sendKeys(Keys.ENTER);
        wait.until(ExpectedConditions.attributeToBe(searchBox, "value", newKeyword));
        waitForResults();
    }

    public void waitForResults() {
        try {
            wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("/search"),
                ExpectedConditions.visibilityOfElementLocated(searchResults)
            ));
        } catch (Exception ignored) {
        }
    }

    public String getSearchValue() {
        return validateHelper.getAttribute(searchBox, "value");
    }

    public boolean isResultDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(searchResults)).isDisplayed();
        } catch (Exception e) {
            return driver.getCurrentUrl().contains("/search");
        }
    }

    public String getResultText() {
        try {
            return validateHelper.getText(searchResults);
        } catch (Exception e) {
            return "";
        }
    }
}

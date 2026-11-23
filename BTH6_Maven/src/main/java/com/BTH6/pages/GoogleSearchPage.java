package com.BTH6.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.BTH6.base.ValidateHelper;

/**
 * POM cho Google Search - sử dụng Actions class thay thế các hàm WebElement (click, clear, sendKeys)
 */
public class GoogleSearchPage {

    private final WebDriver driver;
    private final ValidateHelper validateHelper;
    private final WebDriverWait wait;

    public static final String PAGE_URL = "https://www.google.com";

    // Locators
    private final By searchBox = By.name("q");
    private final By searchButton = By.name("btnK");
    private final By searchResults = By.id("search");
    private final By firstResultTitle = By.xpath("(//*[@id='rso']//a/h3 | //div[@id='search']//a//h3)[1]");

    public GoogleSearchPage(WebDriver driver) {
        this.driver = driver;
        this.validateHelper = new ValidateHelper(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void openPage() {
        driver.get(PAGE_URL);
        validateHelper.waitForPageLoaded();
    }

    public void typeSearchKeyword(String keyword) {
        validateHelper.setText(searchBox, keyword);
    }

    public void submitSearchWithEnter() {
        validateHelper.sendKeys(Keys.ENTER);
        waitForResults();
    }

    public void search(String keyword) {
        typeSearchKeyword(keyword);
        submitSearchWithEnter();
    }

    public void searchByButton(String keyword) {
        validateHelper.setText(searchBox, keyword);
        validateHelper.sendKeys(Keys.ESCAPE);
        validateHelper.clickElement(searchButton);
        waitForResults();
    }

    public void searchEmpty() {
        validateHelper.clickElement(searchBox);
        validateHelper.sendKeys(Keys.ENTER);
    }

    public void changeSearchKeyword(String newKeyword) {
        validateHelper.setText(searchBox, newKeyword);
        validateHelper.sendKeys(Keys.ENTER);
        wait.until(ExpectedConditions.attributeToBe(searchBox, "value", newKeyword));
        waitForResults();
    }

    public void clickFirstResultTitle() {
        validateHelper.clickElement(firstResultTitle);
        validateHelper.waitForPageLoaded();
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

package com.BTH6.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.BTH6.base.BasePage;
import com.BTH6.utils.ConfigReader;

/**
 * Page Object cho Google Search - sử dụng Actions class thông qua BasePage.
 */
public class GoogleSearchPage extends BasePage {

    // ==================== LOCATORS ====================
    private final By searchBox = By.name("q");
    private final By searchButton = By.name("btnK");
    private final By searchResults = By.id("search");
    private final By firstResultTitle = By.xpath("(//*[@id='rso']//a/h3 | //div[@id='search']//a//h3)[1]");

    public GoogleSearchPage(WebDriver driver) {
        super(driver);
    }

    // ==================== BUSINESS METHODS ====================

    public void openPage() {
        openUrl(ConfigReader.get("url.google"));
    }

    public void typeSearchKeyword(String keyword) {
        setText(searchBox, keyword);
    }

    public void submitSearchWithEnter() {
        sendKeys(Keys.ENTER);
        waitForResults();
    }

    public void search(String keyword) {
        typeSearchKeyword(keyword);
        submitSearchWithEnter();
    }

    public void searchByButton(String keyword) {
        setText(searchBox, keyword);
        sendKeys(Keys.ESCAPE);
        clickElement(searchButton);
        waitForResults();
    }

    public void searchEmpty() {
        clickElement(searchBox);
        sendKeys(Keys.ENTER);
    }

    public void changeSearchKeyword(String newKeyword) {
        setText(searchBox, newKeyword);
        sendKeys(Keys.ENTER);
        wait.until(ExpectedConditions.attributeToBe(searchBox, "value", newKeyword));
        waitForResults();
    }

    public void clickFirstResultTitle() {
        clickElement(firstResultTitle);
        waitForPageLoaded();
    }

    public void waitForResults() {
        try {
            waitForCondition(
                    ExpectedConditions.or(
                            ExpectedConditions.urlContains("/search"),
                            ExpectedConditions.visibilityOfElementLocated(searchResults)
                    ),
                    10
            );
        } catch (Exception ignored) {
        }
    }

    public boolean isBotVerificationTriggered() {
        return getCurrentUrl().contains("/sorry");
    }

    public boolean hasSearchResultsOrSearchUrl() {
        return getCurrentUrl().contains("/search") || isResultDisplayed();
    }

    public String getSearchValue() {
        return getAttribute(searchBox, "value");
    }

    public boolean isResultDisplayed() {
        return isElementDisplayed(searchResults) || getCurrentUrl().contains("/search");
    }

    public String getResultText() {
        try {
            return getText(searchResults);
        } catch (Exception e) {
            return "";
        }
    }
}

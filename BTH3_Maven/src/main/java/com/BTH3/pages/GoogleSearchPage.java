package com.BTH3.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;

import com.BTH3.base.BasePage;
import com.BTH3.utils.ConfigReader;

/**
 * Page Object cho trang tìm kiếm Google.
 */
public class GoogleSearchPage extends BasePage {

    // Locators
    private static final By SEARCH_BOX = By.name("q");
    private static final By SEARCH_BUTTON = By.name("btnK");
    private static final By SEARCH_RESULTS = By.id("search");

    public GoogleSearchPage(WebDriver driver) {
        super(driver);
    }

    // Business Actions
    public GoogleSearchPage open() {
        openUrl(ConfigReader.getUrl("url.google"));
        waitForVisible(SEARCH_BOX);
        return this;
    }

    public GoogleSearchPage enterSearchKeyword(String keyword) {
        type(SEARCH_BOX, keyword);
        return this;
    }

    public GoogleSearchPage searchByEnter(String keyword) {
        type(SEARCH_BOX, keyword);
        sendKeys(SEARCH_BOX, Keys.ENTER);
        waitForSearchResults();
        return this;
    }

    public GoogleSearchPage searchByButton(String keyword) {
        type(SEARCH_BOX, keyword);
        // Đóng danh sách gợi ý để nút Google Search không bị che khuất.
        sendKeys(SEARCH_BOX, Keys.ESCAPE);
        click(SEARCH_BUTTON);
        waitForSearchResults();
        return this;
    }

    public GoogleSearchPage submitEmptySearch() {
        sendKeys(SEARCH_BOX, Keys.ENTER);
        return this;
    }

    public GoogleSearchPage replaceSearchKeywordAndSubmit(String newKeyword) {
        clearAndType(SEARCH_BOX, newKeyword);
        sendKeys(SEARCH_BOX, Keys.ENTER);
        waitForAttributeValue(SEARCH_BOX, "value", newKeyword);
        waitForSearchResults();
        return this;
    }

    public String getSearchInputValue() {
        return getInputValue(SEARCH_BOX);
    }

    public boolean isResultDisplayed() {
        return isDisplayed(SEARCH_RESULTS);
    }

    public String getSearchResultsText() {
        return getText(SEARCH_RESULTS);
    }

    public boolean isOnSearchResultsUrl() {
        return getCurrentUrl().contains("/search");
    }

    public boolean hasSearchQueryInUrl() {
        return getCurrentUrl().contains("/search?");
    }

    private void waitForSearchResults() {
        waitForUrlContains("/search");
        waitForVisible(SEARCH_RESULTS);
    }
}

package com.bth5.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.bth5.base.BasePage;
import com.bth5.utils.ConfigReader;

/**
 * Page Object cho trang tìm kiếm Google.
 */
public class GoogleSearchPage extends BasePage {

    private static final By SEARCH_INPUT = By.name("q");

    public GoogleSearchPage(WebDriver driver) {
        super(driver);
    }

    public GoogleSearchPage open() {
        openUrl(ConfigReader.getGoogleUrl());
        return this;
    }

    public GoogleSearchPage search(String keyword) {
        typeAndEnter(SEARCH_INPUT, keyword);
        return this;
    }

    public String waitForSearchTitle(String keyword) {
        waitForTitleContainsIgnoreCase(keyword);
        return getPageTitle();
    }

    public boolean isGoogleSearchTitle(String expectedKeyword) {
        String title = getPageTitle();
        String url = getCurrentUrl();
        if (title == null || !title.toLowerCase().contains(expectedKeyword.toLowerCase())) {
            return false;
        }
        return title.contains("Google Search")
            || title.contains("Tìm trên Google")
            || title.contains("Google")
            || (url != null && url.toLowerCase().contains("google.com/search"));
    }
}

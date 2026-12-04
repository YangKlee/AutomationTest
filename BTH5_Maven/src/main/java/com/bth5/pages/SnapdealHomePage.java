package com.bth5.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.bth5.base.BasePage;
import com.bth5.utils.ConfigReader;
import com.bth5.utils.LogUtils;

/**
 * Page Object cho trang chủ Snapdeal.
 */
public class SnapdealHomePage extends BasePage {

    private static final By SEARCH_INPUT = By.xpath("//input[@id='inputValEnter' or @name='keyword']");

    public SnapdealHomePage(WebDriver driver) {
        super(driver);
    }

    public SnapdealHomePage open() {
        openUrl(ConfigReader.getSnapdealUrl());
        LogUtils.info("[Snapdeal] Đã mở trang chủ Snapdeal. Tiêu đề: " + getPageTitle());
        return this;
    }

    public SnapdealSearchResultsPage searchProduct(String keyword) {
        typeAndEnter(SEARCH_INPUT, keyword);
        return new SnapdealSearchResultsPage(driver);
    }
}

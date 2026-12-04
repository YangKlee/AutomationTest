package com.bth5.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.bth5.base.BasePage;
import com.bth5.utils.ConfigReader;
import com.bth5.utils.LogUtils;

/**
 * Page Object cho trang chủ Flipkart.
 */
public class FlipkartHomePage extends BasePage {

    private static final By CLOSE_LOGIN_POPUP_BTN = By.xpath(
        "//span[@role='button'] | //button[contains(text(),'✕')] | //span[contains(text(),'✕')]"
    );
    private static final By SEARCH_INPUT = By.name("q");

    public FlipkartHomePage(WebDriver driver) {
        super(driver);
    }

    public FlipkartHomePage open() {
        openUrl(ConfigReader.getFlipkartUrl());
        LogUtils.info("[Flipkart] Đã mở trang chủ Flipkart.");
        return this;
    }

    public FlipkartHomePage closeLoginPopupIfPresent() {
        boolean closed = clickIfPresent(CLOSE_LOGIN_POPUP_BTN, 3);
        if (closed) {
            LogUtils.info("[Flipkart] Đã đóng popup đăng nhập.");
        } else {
            LogUtils.info("[Flipkart] Không có popup đăng nhập xuất hiện.");
        }
        return this;
    }

    public FlipkartSearchResultsPage searchProduct(String keyword) {
        typeAndEnter(SEARCH_INPUT, keyword);
        return new FlipkartSearchResultsPage(driver);
    }
}

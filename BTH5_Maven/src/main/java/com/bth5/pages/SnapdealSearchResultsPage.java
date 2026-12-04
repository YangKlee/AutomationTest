package com.bth5.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.bth5.base.BasePage;
import com.bth5.utils.LogUtils;

/**
 * Page Object cho trang kết quả tìm kiếm Snapdeal.
 */
public class SnapdealSearchResultsPage extends BasePage {

    private static final By PRODUCT_ITEMS = By.xpath(
        "//picture[@class='picture-elem'] | //div[contains(@class,'product-tuple-listing')]//a | //p[@class='product-title']"
    );

    public SnapdealSearchResultsPage(WebDriver driver) {
        super(driver);
    }

    public String waitForResults(String keyword) {
        waitForTitleContainsIgnoreCase(keyword);
        return getPageTitle();
    }

    public int getProductCount() {
        List<WebElement> products = waitForAllVisible(PRODUCT_ITEMS);
        return products.size();
    }

    public SnapdealProductPage selectFirstProduct() {
        String originalWindow = driver.getWindowHandle();
        List<WebElement> products = waitForAllVisible(PRODUCT_ITEMS);
        if (products.isEmpty()) {
            throw new IllegalStateException("[Snapdeal] Không có sản phẩm nào trong kết quả tìm kiếm.");
        }
        products.get(0).click();
        switchToNewWindow(originalWindow);
        LogUtils.info("[Snapdeal] Đã chuyển tới trang chi tiết: " + getPageTitle());
        return new SnapdealProductPage(driver);
    }
}

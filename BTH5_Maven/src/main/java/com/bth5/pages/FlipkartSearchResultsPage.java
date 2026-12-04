package com.bth5.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.bth5.base.BasePage;
import com.bth5.utils.LogUtils;

/**
 * Page Object cho trang kết quả tìm kiếm sản phẩm trên Flipkart.
 */
public class FlipkartSearchResultsPage extends BasePage {

    private static final By PRODUCT_LINKS = By.xpath(
        "//div[@data-id]//a[contains(@href,'/p/')] | //a[contains(@href,'/p/')]"
    );

    public FlipkartSearchResultsPage(WebDriver driver) {
        super(driver);
    }

    public String waitForResults(String keyword) {
        waitForTitleContainsIgnoreCase(keyword);
        return getPageTitle();
    }

    public int getProductCount() {
        List<WebElement> products = waitForAllVisible(PRODUCT_LINKS);
        return products.size();
    }

    public FlipkartProductPage selectFirstProduct() {
        String originalWindow = driver.getWindowHandle();
        List<WebElement> products = waitForAllVisible(PRODUCT_LINKS);
        if (products.isEmpty()) {
            throw new IllegalStateException("[Flipkart] Danh sách sản phẩm tìm kiếm bị trống.");
        }
        products.get(0).click();
        switchToNewWindow(originalWindow);
        LogUtils.info("[Flipkart] Đã chuyển sang tab sản phẩm: " + getPageTitle());
        return new FlipkartProductPage(driver);
    }
}

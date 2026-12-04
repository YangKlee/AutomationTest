package com.bth5.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.bth5.base.BasePage;
import com.bth5.utils.ConfigReader;
import com.bth5.utils.LogUtils;

/**
 * Page Object cho trang chi tiết sản phẩm Flipkart.
 */
public class FlipkartProductPage extends BasePage {

    private static final By ADD_TO_CART_BTN = By.xpath(
        "//button[contains(., 'Add to Cart') or contains(., 'ADD TO CART') or contains(., 'Add to cart')]"
    );

    public FlipkartProductPage(WebDriver driver) {
        super(driver);
    }

    public FlipkartCartPage addToCart() {
        try {
            scrollBy(0, 400);
            click(ADD_TO_CART_BTN);
            LogUtils.info("[Flipkart] Đã nhấn nút 'Add to Cart'.");
            waitForUrlContains("viewcart");
        } catch (Exception e) {
            LogUtils.warn("[Flipkart] Chuyển hướng trực tiếp tới trang giỏ hàng: " + e.getMessage());
            openUrl(ConfigReader.getFlipkartCartUrl());
        }
        return new FlipkartCartPage(driver);
    }
}

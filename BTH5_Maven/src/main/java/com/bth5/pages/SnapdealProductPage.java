package com.bth5.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.bth5.base.BasePage;
import com.bth5.utils.ConfigReader;
import com.bth5.utils.LogUtils;

/**
 * Page Object cho trang chi tiết sản phẩm Snapdeal.
 */
public class SnapdealProductPage extends BasePage {

    private static final By ADD_TO_CART_BTN = By.xpath(
        "//*[@id='add-cart-button-id'] | //span[contains(text(),'ADD TO CART')] | //div[contains(@class,'add-to-cart')]"
    );
    private static final By VIEW_CART_BTN = By.xpath(
        "//a[contains(@class,'cartBtn')] | //div[contains(@class,'cart-heading')] | //span[contains(text(),'Cart')]"
    );

    public SnapdealProductPage(WebDriver driver) {
        super(driver);
    }

    public SnapdealProductPage addToCart() {
        scrollBy(0, 300);
        click(ADD_TO_CART_BTN);
        LogUtils.info("[Snapdeal] Đã nhấn nút 'Add to Cart'.");
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                .until(ExpectedConditions.visibilityOfElementLocated(VIEW_CART_BTN));
        } catch (TimeoutException ignored) {
            // Tiếp tục nếu overlay giỏ hàng chưa xuất hiện ngay
        }
        return this;
    }

    public SnapdealCartPage openCart() {
        if (!clickIfPresent(VIEW_CART_BTN, 3)) {
            openUrl(ConfigReader.getSnapdealCartUrl());
        }
        return new SnapdealCartPage(driver);
    }
}

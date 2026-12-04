package com.bth5.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.bth5.base.BasePage;
import com.bth5.utils.ConfigReader;
import com.bth5.utils.LogUtils;

/**
 * Page Object cho trang giỏ hàng Flipkart.
 */
public class FlipkartCartPage extends BasePage {

    private static final By REMOVE_BTNS = By.xpath(
        "//div[text()='Remove'] | //div[contains(text(),'Remove')] | //button[contains(.,'Remove')]"
    );
    private static final By CONFIRM_REMOVE_BTN = By.xpath(
        "//div[contains(@class,'_3dsJAO') and text()='Remove']"
            + " | //div[text()='Remove' and contains(@class,'_2n0Wmg')]"
            + " | //button[contains(.,'Remove')]"
    );

    public FlipkartCartPage(WebDriver driver) {
        super(driver);
    }

    public FlipkartCartPage ensureOnCartPage() {
        String currentUrl = getCurrentUrl();
        if (currentUrl == null || !currentUrl.contains("viewcart")) {
            openUrl(ConfigReader.getFlipkartCartUrl());
        }
        return this;
    }

    public boolean hasRemovableItems() {
        return !findElements(REMOVE_BTNS).isEmpty();
    }

    public boolean removeFirstItem() {
        List<WebElement> removeButtons = findElements(REMOVE_BTNS);
        if (removeButtons.isEmpty()) {
            LogUtils.info("[Flipkart] Giỏ hàng hiện đang trống hoặc chưa có sản phẩm để xóa.");
            return false;
        }
        removeButtons.get(0).click();
        boolean confirmed = clickIfPresent(CONFIRM_REMOVE_BTN, 3);
        if (confirmed) {
            LogUtils.info("[Flipkart] Đã xác nhận xóa sản phẩm khỏi giỏ hàng.");
        } else {
            LogUtils.info("[Flipkart] Đã xóa sản phẩm (không có popup xác nhận).");
        }
        return true;
    }
}

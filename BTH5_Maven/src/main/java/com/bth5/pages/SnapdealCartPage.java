package com.bth5.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.bth5.base.BasePage;
import com.bth5.utils.LogUtils;

/**
 * Page Object cho trang giỏ hàng Snapdeal.
 */
public class SnapdealCartPage extends BasePage {

    private static final By REMOVE_BTNS = By.xpath(
        "//span[contains(@class,'remove-item')] | //div[contains(text(),'Remove')] | //a[contains(text(),'Remove')]"
    );

    public SnapdealCartPage(WebDriver driver) {
        super(driver);
    }

    public boolean hasRemovableItems() {
        return !findElements(REMOVE_BTNS).isEmpty();
    }

    public boolean removeFirstItem() {
        List<WebElement> removeBtns = findElements(REMOVE_BTNS);
        if (removeBtns.isEmpty()) {
            LogUtils.info("[Snapdeal] Không tìm thấy sản phẩm trong giỏ hàng để xóa.");
            return false;
        }
        removeBtns.get(0).click();
        LogUtils.info("[Snapdeal] Đã xóa sản phẩm khỏi giỏ hàng.");
        return true;
    }
}

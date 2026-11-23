package com.BTH6.testcases;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.BTH6.base.BaseSetup;
import com.BTH6.pages.PopupWindowPage;

/**
 * BTH6 - Kiểm thử xử lý Popup Window / Multiple Windows theo mô hình POM.
 */
public class BTH6_PopupWindowTest extends BaseSetup {

    private PopupWindowPage popupWindowPage;

    @BeforeClass
    public void setupTest() {
        popupWindowPage = new PopupWindowPage(driver);
    }

    @Test(priority = 1)
    public void testSwitchAndHandlePopupWindow() {
        System.out.println("----- BTH6 Popup Window: Guru99 Popup Demo -----");
        popupWindowPage.openPage();

        String mainWindow = popupWindowPage.getMainWindowHandle();
        String popupWindow = popupWindowPage.openPopupAndSwitch();

        Assert.assertNotEquals(popupWindow, mainWindow, "Chưa chuyển sang cửa sổ Popup mới!");
        Assert.assertEquals(popupWindowPage.getWindowCount(), 2, "Phải có 2 cửa sổ đang mở!");

        // Thao tác trên Popup Window bằng Actions class
        popupWindowPage.submitEmailInPopup("bth6.student@example.com");
        Assert.assertTrue(popupWindowPage.isAccessDetailsDisplayed(),
                "Không hiển thị bảng thông tin Access details trong Popup!");

        String userId = popupWindowPage.getGeneratedUserId();
        System.out.println("Popup User ID nhận được: " + userId);
        Assert.assertFalse(userId.isEmpty(), "User ID không được rỗng!");

        // Đóng Popup Window và quay lại cửa sổ chính
        popupWindowPage.closePopupAndReturnToMain();
        Assert.assertEquals(popupWindowPage.getWindowCount(), 1, "Cửa sổ Popup chưa được đóng!");
        Assert.assertTrue(popupWindowPage.isMainClickHereVisible(),
                "Chưa quay lại đúng trang chính!");
    }
}

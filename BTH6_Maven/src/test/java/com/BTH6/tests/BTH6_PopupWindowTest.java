package com.BTH6.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.BTH6.base.BaseTest;
import com.BTH6.pages.PopupWindowPage;
import com.BTH6.utils.LogUtils;
import com.BTH6.utils.TestDataReader;

/**
 * BTH6 - Kiểm thử xử lý Popup Window / Multiple Windows theo mô hình POM.
 */
public class BTH6_PopupWindowTest extends BaseTest {

    private PopupWindowPage popupWindowPage;

    @BeforeClass(alwaysRun = true)
    public void initPages() {
        popupWindowPage = new PopupWindowPage(getDriver());
    }

    @Test(priority = 1)
    public void testSwitchAndHandlePopupWindow() {
        LogUtils.step("Mở trang Guru99 Popup Demo và chuyển sang cửa sổ Popup");
        popupWindowPage.openPage();

        String mainWindow = popupWindowPage.getMainWindowHandle();
        String popupWindow = popupWindowPage.openPopupAndSwitch();

        Assert.assertNotEquals(popupWindow, mainWindow, "Chưa chuyển sang cửa sổ Popup mới!");
        Assert.assertEquals(
                popupWindowPage.getOpenWindowCount(),
                TestDataReader.getInt("popup.expectedWindowCountOpened"),
                "Phải có 2 cửa sổ đang mở!"
        );

        LogUtils.step("Nhập email trong Popup và kiểm tra User ID sinh ra");
        popupWindowPage.submitEmailInPopup(TestDataReader.getString("popup.email"));
        Assert.assertTrue(popupWindowPage.isAccessDetailsDisplayed(),
                "Không hiển thị bảng thông tin Access details trong Popup!");

        String userId = popupWindowPage.getGeneratedUserId();
        LogUtils.info("Popup User ID nhận được: " + userId);
        Assert.assertFalse(userId.isEmpty(), "User ID không được rỗng!");

        LogUtils.step("Đóng Popup Window và quay lại cửa sổ chính");
        popupWindowPage.closePopupAndReturnToMain();
        Assert.assertEquals(
                popupWindowPage.getOpenWindowCount(),
                TestDataReader.getInt("popup.expectedWindowCountClosed"),
                "Cửa sổ Popup chưa được đóng!"
        );
        Assert.assertTrue(popupWindowPage.isMainClickHereVisible(),
                "Chưa quay lại đúng trang chính!");
    }
}

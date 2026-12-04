package com.BTH6.tests;

import java.awt.image.BufferedImage;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.BTH6.base.BaseTest;
import com.BTH6.pages.ActionsRobotPage;
import com.BTH6.utils.LogUtils;
import com.BTH6.utils.TestDataReader;

/**
 * BTH6 - Kiểm thử Actions class (Double Click, Context Click, Drag & Drop, Hover, Shift+Keys)
 * và Robot class (Clipboard Ctrl+V paste, ScreenCapture) theo mô hình POM.
 */
public class BTH6_ActionsRobotTest extends BaseTest {

    private ActionsRobotPage actionsRobotPage;

    @BeforeClass(alwaysRun = true)
    public void initPages() {
        actionsRobotPage = new ActionsRobotPage(getDriver());
    }

    @Test(priority = 1)
    public void testActionsContextClickAndDoubleClick() {
        LogUtils.step("Kiểm tra Context Click (Right Click) & Double Click với Actions");
        actionsRobotPage.openContextMenuPage();

        String contextAlert = actionsRobotPage.performRightClickEditAndGetAlert();
        LogUtils.info("Context menu alert: " + contextAlert);
        Assert.assertEquals(contextAlert, TestDataReader.getString("actionsRobot.expectedContextMenuAlert"));

        String doubleClickAlert = actionsRobotPage.performDoubleClickAndGetAlert();
        LogUtils.info("Double click alert: " + doubleClickAlert);
        Assert.assertTrue(
                doubleClickAlert.contains(TestDataReader.getString("actionsRobot.expectedDoubleClickSubstring")),
                "Alert double click không đúng!"
        );
    }

    @Test(priority = 2)
    public void testActionsDragAndDrop() {
        LogUtils.step("Kiểm tra Drag and Drop (Guru99 Bank)");
        actionsRobotPage.openDroppablePage();

        actionsRobotPage.performDragAndDrop();
        String bankDropped = actionsRobotPage.getDroppableText();
        String amountDropped = actionsRobotPage.getDroppableAmountText();
        LogUtils.info("Dropped Account: " + bankDropped + " | Amount: " + amountDropped);

        Assert.assertTrue(
                bankDropped.contains(TestDataReader.getString("actionsRobot.expectedDroppedBank")),
                "Kéo thả BANK thất bại! Actual: [" + bankDropped + "]"
        );
        Assert.assertTrue(
                amountDropped.contains(TestDataReader.getString("actionsRobot.expectedDroppedAmount")),
                "Kéo thả 5000 thất bại! Actual: [" + amountDropped + "]"
        );
    }

    @Test(priority = 3)
    public void testActionsMoveToElementHover() {
        LogUtils.step("Kiểm tra MoveToElement (Hover) trên DemoQA ToolTips");
        actionsRobotPage.openToolTipsPage();

        actionsRobotPage.hoverToolTipButton();
        String tooltip = actionsRobotPage.getToolTipText();
        LogUtils.info("Tooltip text: " + tooltip);
        Assert.assertTrue(
                tooltip.contains(TestDataReader.getString("actionsRobot.expectedTooltipSubstring")),
                "Tooltip không hiển thị đúng!"
        );
    }

    @Test(priority = 4)
    public void testActionsShiftKeyAndRobotClass() {
        LogUtils.step("Kiểm tra Actions Shift Uppercase, Robot ScreenCapture và Robot Paste");
        actionsRobotPage.openLoginDemoPage();

        // 1. Dùng Actions keyDown(Keys.SHIFT) để nhập chữ in hoa
        actionsRobotPage.enterEmailUppercaseWithShift(TestDataReader.getString("actionsRobot.shiftInputLowercase"));
        Assert.assertEquals(
                actionsRobotPage.getEmailValue(),
                TestDataReader.getString("actionsRobot.shiftExpectedUppercase")
        );

        // 2. Dùng Robot class chụp màn hình (BufferedImage)
        BufferedImage screenshot = actionsRobotPage.captureScreenWithRobot();
        Assert.assertTrue(screenshot.getWidth() > 0 && screenshot.getHeight() > 0,
                "Robot captureScreen thất bại!");

        // 3. Dùng Robot class (Ctrl+V) dán email vào ô nhập liệu và submit bằng Actions
        actionsRobotPage.pasteEmailAndPasswordWithRobotAndSubmit(
                TestDataReader.getString("actionsRobot.loginEmail"),
                TestDataReader.getString("actionsRobot.loginPassword")
        );
        Assert.assertTrue(actionsRobotPage.isLoginSuccessDisplayed(),
                "Không hiển thị thông báo đăng nhập thành công!");
        LogUtils.info("Login demo message: " + actionsRobotPage.getLoginSuccessMessage());
    }
}

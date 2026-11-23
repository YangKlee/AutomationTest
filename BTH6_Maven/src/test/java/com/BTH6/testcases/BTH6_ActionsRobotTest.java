package com.BTH6.testcases;

import java.awt.image.BufferedImage;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.BTH6.base.BaseSetup;
import com.BTH6.pages.ActionsRobotPage;

/**
 * BTH6 - Kiểm thử Actions class (Double Click, Context Click, Drag & Drop, Hover, Shift+Keys)
 * và Robot class (Clipboard Ctrl+V paste, ScreenCapture) theo mô hình POM.
 */
public class BTH6_ActionsRobotTest extends BaseSetup {

    private ActionsRobotPage actionsRobotPage;

    @BeforeClass
    public void setupTest() {
        actionsRobotPage = new ActionsRobotPage(driver);
    }

    @Test(priority = 1)
    public void testActionsContextClickAndDoubleClick() {
        System.out.println("----- BTH6 Actions: Context Click (Right Click) & Double Click -----");
        actionsRobotPage.openContextMenuPage();

        String contextAlert = actionsRobotPage.performRightClickEditAndGetAlert();
        System.out.println("Context menu alert: " + contextAlert);
        Assert.assertEquals(contextAlert, "clicked: edit");

        String doubleClickAlert = actionsRobotPage.performDoubleClickAndGetAlert();
        System.out.println("Double click alert: " + doubleClickAlert);
        Assert.assertTrue(doubleClickAlert.contains("You double clicked me"),
                "Alert double click không đúng!");
    }

    @Test(priority = 2)
    public void testActionsDragAndDrop() {
        System.out.println("----- BTH6 Actions: Drag and Drop (Guru99 Bank) -----");
        actionsRobotPage.openDroppablePage();

        actionsRobotPage.performDragAndDrop();
        String bankDropped = actionsRobotPage.getDroppableText();
        String amountDropped = actionsRobotPage.getDroppableAmountText();
        System.out.println("Dropped Account: " + bankDropped + " | Amount: " + amountDropped);
        Assert.assertTrue(bankDropped.contains("BANK"), "Kéo thả BANK thất bại!");
        Assert.assertTrue(amountDropped.contains("5000"), "Kéo thả 5000 thất bại!");
    }

    @Test(priority = 3)
    public void testActionsMoveToElementHover() {
        System.out.println("----- BTH6 Actions: MoveToElement (Hover) -----");
        actionsRobotPage.openToolTipsPage();

        actionsRobotPage.hoverToolTipButton();
        String tooltip = actionsRobotPage.getToolTipText();
        System.out.println("Tooltip text: " + tooltip);
        Assert.assertTrue(tooltip.contains("You hovered over the Button"), "Tooltip không hiển thị đúng!");
    }

    @Test(priority = 4)
    public void testActionsShiftKeyAndRobotClass() {
        System.out.println("----- BTH6 Actions + Robot: Shift Uppercase, Robot Paste & ScreenCapture -----");
        actionsRobotPage.openLoginDemoPage();

        // 1. Dùng Actions keyDown(Keys.SHIFT) để nhập chữ in hoa
        actionsRobotPage.enterEmailUppercaseWithShift("anhtester");
        Assert.assertEquals(actionsRobotPage.getEmailValue(), "ANHTESTER");

        // 2. Dùng Robot class chụp màn hình (BufferedImage)
        BufferedImage screenshot = actionsRobotPage.captureScreenWithRobot();
        Assert.assertTrue(screenshot.getWidth() > 0 && screenshot.getHeight() > 0,
                "Robot captureScreen thất bại!");

        // 3. Dùng Robot class (Ctrl+V) dán email vào ô nhập liệu và submit bằng Actions
        actionsRobotPage.pasteEmailAndPasswordWithRobotAndSubmit("anhtester@example.com", "123456");
        Assert.assertTrue(actionsRobotPage.isLoginSuccessDisplayed(),
                "Không hiển thị thông báo đăng nhập thành công!");
        System.out.println("Login demo message: " + actionsRobotPage.getLoginSuccessMessage());
    }
}

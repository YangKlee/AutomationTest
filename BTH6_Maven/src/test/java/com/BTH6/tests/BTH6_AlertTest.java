package com.BTH6.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.BTH6.base.BaseTest;
import com.BTH6.pages.AlertDemoPage;
import com.BTH6.utils.LogUtils;
import com.BTH6.utils.TestDataReader;

/**
 * BTH6 - Kiểm thử xử lý Alert (Simple Alert, Confirm Box, Prompt Box) theo mô hình POM.
 */
public class BTH6_AlertTest extends BaseTest {

    private AlertDemoPage alertDemoPage;

    @BeforeClass(alwaysRun = true)
    public void initPages() {
        alertDemoPage = new AlertDemoPage(getDriver());
    }

    @Test(priority = 1)
    public void testHandleSimpleAlertAccept() {
        LogUtils.step("Mở trang Alert Demo và kiểm tra Simple Alert Box");
        alertDemoPage.openPage();
        LogUtils.info("Sử dụng fallback nội bộ: " + alertDemoPage.isUsingLocalFallback());

        alertDemoPage.clickSimpleAlertButton();
        String alertText = alertDemoPage.getAlertMessage();
        LogUtils.info("Simple Alert text: " + alertText);

        String expectedSubstring = TestDataReader.getString("alert.simpleAlertExpectedSubstring");
        Assert.assertTrue(alertText.contains(expectedSubstring), "Nội dung Simple Alert không đúng!");

        alertDemoPage.acceptAlertDialog();
    }

    @Test(priority = 2)
    public void testHandleConfirmAlertAcceptAndDismiss() {
        LogUtils.step("Kiểm tra Confirm Box (Accept & Dismiss)");
        alertDemoPage.openPage();

        // Trường hợp 1: Nhấn OK (accept)
        alertDemoPage.clickConfirmAlertButton();
        String confirmText = alertDemoPage.getAlertMessage();
        LogUtils.info("Confirm Alert text: " + confirmText);
        Assert.assertEquals(confirmText, TestDataReader.getString("alert.confirmAlertExpectedText"));

        alertDemoPage.acceptAlertDialog();
        Assert.assertEquals(
                alertDemoPage.getConfirmResultText(),
                TestDataReader.getString("alert.confirmAcceptResult")
        );

        // Trường hợp 2: Nhấn Cancel (dismiss)
        alertDemoPage.clickConfirmAlertButton();
        alertDemoPage.dismissAlertDialog();
        Assert.assertEquals(
                alertDemoPage.getConfirmResultText(),
                TestDataReader.getString("alert.confirmDismissResult")
        );
    }

    @Test(priority = 3)
    public void testHandlePromptAlertSendKeys() {
        LogUtils.step("Kiểm tra Prompt Box (sendKeys & Accept)");
        alertDemoPage.openPage();

        String inputName = TestDataReader.getString("alert.promptInputName");
        String expectedResult = TestDataReader.getString("alert.promptResultPrefix")
                + inputName
                + TestDataReader.getString("alert.promptResultSuffix");

        alertDemoPage.clickPromptAlertButton();
        alertDemoPage.enterPromptAndAccept(inputName);

        String result = alertDemoPage.getPromptResultText();
        LogUtils.info("Prompt result: " + result);
        Assert.assertEquals(result, expectedResult);
    }
}

package com.BTH6.testcases;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.BTH6.base.BaseSetup;
import com.BTH6.pages.AlertDemoPage;

/**
 * BTH6 - Kiểm thử xử lý Alert (Simple Alert, Confirm Box, Prompt Box)
 * Sử dụng web http://demo.seleniumeasy.com/javascript-alert-box-demo.html theo mô hình POM.
 */
public class BTH6_AlertTest extends BaseSetup {

    private AlertDemoPage alertDemoPage;

    @BeforeClass
    public void setupTest() {
        alertDemoPage = new AlertDemoPage(driver);
    }

    @Test(priority = 1)
    public void testHandleSimpleAlertAccept() {
        System.out.println("----- BTH6 Alert: Simple Alert Box -----");
        alertDemoPage.openPage();
        System.out.println("Sử dụng fallback nội bộ: " + alertDemoPage.isUsingLocalFallback());

        alertDemoPage.clickSimpleAlertButton();
        String alertText = alertDemoPage.getAlertMessage();
        System.out.println("Simple Alert text: " + alertText);
        Assert.assertTrue(alertText.contains("alert box"), "Nội dung Simple Alert không đúng!");

        alertDemoPage.acceptAlert();
    }

    @Test(priority = 2)
    public void testHandleConfirmAlertAcceptAndDismiss() {
        System.out.println("----- BTH6 Alert: Confirm Box (Accept & Dismiss) -----");
        alertDemoPage.openPage();

        // Trường hợp 1: Nhấn OK (accept)
        alertDemoPage.clickConfirmAlertButton();
        String confirmText = alertDemoPage.getAlertMessage();
        System.out.println("Confirm Alert text: " + confirmText);
        Assert.assertEquals(confirmText, "Press a button!");
        alertDemoPage.acceptAlert();
        Assert.assertEquals(alertDemoPage.getConfirmResultText(), "You pressed OK!");

        // Trường hợp 2: Nhấn Cancel (dismiss)
        alertDemoPage.clickConfirmAlertButton();
        alertDemoPage.dismissAlert();
        Assert.assertEquals(alertDemoPage.getConfirmResultText(), "You pressed Cancel!");
    }

    @Test(priority = 3)
    public void testHandlePromptAlertSendKeys() {
        System.out.println("----- BTH6 Alert: Prompt Box (sendKeys & Accept) -----");
        alertDemoPage.openPage();

        String inputName = "Anh Tester";
        alertDemoPage.clickPromptAlertButton();
        alertDemoPage.enterPromptAndAccept(inputName);

        String result = alertDemoPage.getPromptResultText();
        System.out.println("Prompt result: " + result);
        Assert.assertEquals(result, "You have entered '" + inputName + "' !");
    }
}

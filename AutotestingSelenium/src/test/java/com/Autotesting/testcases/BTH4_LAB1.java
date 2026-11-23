package com.Autotesting.testcases;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.Autotesting.base.BaseSetup;
import com.Autotesting.pages.GuruAjaxPage;

/**
 * BTH4 - Lab 1: Kiểm thử thao tác trên Ajax Radio 'Yes' và nút Check
 * Sử dụng mô hình Page Object Model (POM)
 */
public class BTH4_LAB1 extends BaseSetup {

    private GuruAjaxPage ajaxPage;

    @BeforeClass
    public void setupTest() {
        ajaxPage = new GuruAjaxPage(driver);
    }

    @Test(priority = 1)
    public void testSelectRadioYesAndClickCheck() {
        System.out.println("----- BTH4_LAB1: Guru99 Ajax Radio Check -----");
        ajaxPage.openPage();

        // 1. Chọn radio 'Yes'
        ajaxPage.selectRadioYes();

        // 2. Nhấn nút 'Check'
        ajaxPage.clickCheckButton();

        // 3. Xác minh radio 'Yes' được chọn thành công
        Assert.assertTrue(ajaxPage.isRadioYesSelected(), "Radio 'Yes' chưa được chọn!");
        System.out.println("BTH4_LAB1 hoàn thành: Radio 'Yes' đã được chọn và nhấn Check.");
    }
}

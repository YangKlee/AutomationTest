package com.Autotesting.testcases;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.Autotesting.base.BaseSetup;
import com.Autotesting.pages.GuruNewToursPage;
import com.Autotesting.pages.GuruRadioCheckboxPage;

/**
 * BTH3 - Lab 3: Xử lý Radio, Checkbox và Dropdown đơn/nhiều lựa chọn
 * Sử dụng mô hình Page Object Model (POM)
 */
public class BTH3_LAB3 extends BaseSetup {

    private GuruRadioCheckboxPage radioCheckboxPage;
    private GuruNewToursPage newToursPage;

    @BeforeClass
    public void setupTest() {
        radioCheckboxPage = new GuruRadioCheckboxPage(driver);
        newToursPage = new GuruNewToursPage(driver);
    }

    @Test(priority = 1)
    public void testRadioMutualExclusion() {
        System.out.println("----- BTH3_LAB3: Kiểm tra tính loại trừ của Radio Buttons -----");
        radioCheckboxPage.openPage();

        // Chọn Radio 1
        radioCheckboxPage.selectRadio(0);
        Assert.assertTrue(radioCheckboxPage.isRadioSelected(0), "Radio 1 phải được chọn!");

        // Chọn Radio 2 -> Radio 1 phải bị bỏ chọn
        radioCheckboxPage.selectRadio(1);
        Assert.assertTrue(radioCheckboxPage.isRadioSelected(1), "Radio 2 phải được chọn!");
        Assert.assertFalse(radioCheckboxPage.isRadioSelected(0), "Radio 1 phải bị bỏ chọn khi Radio 2 được chọn!");
    }

    @Test(priority = 2)
    public void testCheckboxIndependentSelection() {
        System.out.println("----- BTH3_LAB3: Kiểm tra tính độc lập của Checkbox -----");
        radioCheckboxPage.openPage();

        // Chọn Checkbox 1 và 2
        radioCheckboxPage.setCheckbox(0, true);
        radioCheckboxPage.setCheckbox(1, true);
        Assert.assertTrue(radioCheckboxPage.isCheckboxSelected(0));
        Assert.assertTrue(radioCheckboxPage.isCheckboxSelected(1));

        // Bỏ chọn Checkbox 1 -> Checkbox 2 vẫn giữ nguyên trạng thái được chọn
        radioCheckboxPage.setCheckbox(0, false);
        Assert.assertFalse(radioCheckboxPage.isCheckboxSelected(0));
        Assert.assertTrue(radioCheckboxPage.isCheckboxSelected(1));
    }

    @Test(priority = 3)
    public void testDropdownSelection() {
        System.out.println("----- BTH3_LAB3: Kiểm tra Dropdown Country -----");
        newToursPage.openPage();

        // 1. Chọn theo Text
        newToursPage.selectCountryByText("VIETNAM");
        Assert.assertEquals(newToursPage.getSelectedCountryText(), "VIETNAM");

        // 2. Chọn theo Value
        newToursPage.selectCountryByValue("INDIA");
        Assert.assertEquals(newToursPage.getSelectedCountryValue(), "INDIA");
    }
}

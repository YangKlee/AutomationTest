package com.Autotesting.testcases;

import java.util.List;

import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.Autotesting.base.BaseSetup;
import com.Autotesting.pages.GuruAjaxPage;
import com.Autotesting.pages.GuruNewToursPage;
import com.Autotesting.pages.GuruRadioCheckboxPage;

public class GuruElementsTest extends BaseSetup {

    private GuruRadioCheckboxPage radioCheckboxPage;
    private GuruAjaxPage ajaxPage;
    private GuruNewToursPage newToursPage;

    @BeforeClass
    public void setupTest() {
        radioCheckboxPage = new GuruRadioCheckboxPage(driver);
        ajaxPage = new GuruAjaxPage(driver);
        newToursPage = new GuruNewToursPage(driver);
    }

    /**
     * BTH3 Lab03 & BTH4 Lab03: Radio & Checkbox
     */
    @Test(priority = 1)
    public void testRadioAndCheckbox() {
        radioCheckboxPage.openPage();
        Assert.assertTrue(radioCheckboxPage.getRadioCount() >= 2, "Cần ít nhất 2 radio buttons!");

        // Chọn Radio 1
        radioCheckboxPage.selectRadio(0);
        Assert.assertTrue(radioCheckboxPage.isRadioSelected(0), "Radio 1 phải được chọn!");

        // Chọn Radio 2 -> Radio 1 phải bị bỏ chọn
        radioCheckboxPage.selectRadio(1);
        Assert.assertTrue(radioCheckboxPage.isRadioSelected(1), "Radio 2 phải được chọn!");
        Assert.assertFalse(radioCheckboxPage.isRadioSelected(0), "Radio 1 phải bị bỏ chọn khi Radio 2 được chọn!");

        // Checkbox: chọn Checkbox 1 và 2
        radioCheckboxPage.setCheckbox(0, true);
        radioCheckboxPage.setCheckbox(1, true);
        Assert.assertTrue(radioCheckboxPage.isCheckboxSelected(0), "Checkbox 1 phải được chọn!");
        Assert.assertTrue(radioCheckboxPage.isCheckboxSelected(1), "Checkbox 2 phải được chọn!");

        // Bỏ chọn Checkbox 1 -> Checkbox 2 vẫn được chọn
        radioCheckboxPage.setCheckbox(0, false);
        Assert.assertFalse(radioCheckboxPage.isCheckboxSelected(0), "Checkbox 1 đã bị bỏ chọn!");
        Assert.assertTrue(radioCheckboxPage.isCheckboxSelected(1), "Checkbox 2 vẫn được chọn độc lập!");
    }

    /**
     * BTH4 Lab1: Guru99 Ajax Radio 'Yes' and click Check
     */
    @Test(priority = 2)
    public void testAjaxRadioCheck() {
        ajaxPage.openPage();
        ajaxPage.selectRadioYes();
        ajaxPage.clickCheckButton();
        Assert.assertTrue(ajaxPage.isRadioYesSelected(), "Radio 'Yes' phải được chọn!");
    }

    /**
     * BTH4 Lab2: Guru99 Ajax liệt kê danh sách các radio buttons
     */
    @Test(priority = 3)
    public void testAjaxRadioListing() {
        ajaxPage.openPage();
        List<WebElement> radios = ajaxPage.getAllRadioButtons();
        System.out.println("BTH4 Lab2 - Số lượng radio buttons tìm thấy: " + radios.size());
        Assert.assertTrue(radios.size() > 0, "Không tìm thấy radio button nào!");

        List<String> values = ajaxPage.getAllRadioValues();
        for (String val : values) {
            System.out.println("Radio button value: " + val);
        }
    }

    /**
     * BTH3 Lab03 & BTH4 Lab03: Dropdown chọn quốc gia New Tours
     */
    @Test(priority = 4)
    public void testCountryDropdown() {
        newToursPage.openPage();

        // 1. Chọn theo Text
        newToursPage.selectCountryByText("VIETNAM");
        Assert.assertEquals(newToursPage.getSelectedCountryText(), "VIETNAM");

        // 2. Chọn theo Value
        newToursPage.selectCountryByValue("ALBANIA");
        Assert.assertEquals(newToursPage.getSelectedCountryValue(), "ALBANIA");

        // 3. Chọn theo Index
        newToursPage.selectCountryByIndex(0);
        Assert.assertFalse(newToursPage.getSelectedCountryText().isEmpty());
    }
}

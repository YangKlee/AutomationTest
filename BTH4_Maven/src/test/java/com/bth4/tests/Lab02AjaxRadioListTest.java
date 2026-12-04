package com.bth4.tests;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.bth4.base.BaseTest;
import com.bth4.pages.GuruAjaxPage;
import com.bth4.utils.TestDataReader;

/**
 * Lab 02: Verify listing all radio button elements and their values on Guru99 Ajax page.
 */
public class Lab02AjaxRadioListTest extends BaseTest {

    @Test(description = "Verify total radio buttons and their values on Guru99 Ajax page")
    public void testListAllAjaxRadioButtons() {
        int expectedCount = TestDataReader.getInt("lab02.expectedRadioCount");
        List<String> expectedValues = TestDataReader.getStringList("lab02.expectedRadioValues");

        GuruAjaxPage ajaxPage = new GuruAjaxPage(getDriver()).open();

        int actualCount = ajaxPage.getRadioButtonCount();
        List<String> actualValues = ajaxPage.getRadioButtonValues();

        Assert.assertEquals(actualCount, expectedCount, "Unexpected number of radio buttons");
        Assert.assertEquals(actualValues, expectedValues, "Unexpected radio button values");
    }
}

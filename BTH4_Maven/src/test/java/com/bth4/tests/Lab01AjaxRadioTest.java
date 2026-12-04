package com.bth4.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.bth4.base.BaseTest;
import com.bth4.pages.GuruAjaxPage;
import com.bth4.utils.TestDataReader;

/**
 * Lab 01: Verify selecting Ajax radio button and submitting check action.
 */
public class Lab01AjaxRadioTest extends BaseTest {

    @Test(description = "Select Yes radio button on Guru99 Ajax page and verify confirmation message")
    public void testSelectYesRadioAndClickCheck() {
        String option = TestDataReader.getString("lab01.radioOption");
        String expectedMessage = TestDataReader.getString("lab01.expectedResultContains");

        GuruAjaxPage ajaxPage = new GuruAjaxPage(getDriver())
                .open()
                .selectRadioByOption(option);

        Assert.assertTrue(ajaxPage.isYesRadioSelected(), "Radio 'Yes' should be selected");

        ajaxPage.clickCheckButton();
        String actualMessage = ajaxPage.getResultMessage();

        Assert.assertTrue(
                actualMessage.contains(expectedMessage),
                "Expected result message to contain '" + expectedMessage + "', but got: " + actualMessage);
    }
}

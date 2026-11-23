package com.BTH6.testcases;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.BTH6.base.BaseSetup;
import com.BTH6.pages.IFramePage;

/**
 * BTH6 - Kiểm thử xử lý iFrame và Nested iFrame theo mô hình POM.
 */
public class BTH6_IFrameTest extends BaseSetup {

    private IFramePage iFramePage;

    @BeforeClass
    public void setupTest() {
        iFramePage = new IFramePage(driver);
    }

    @Test(priority = 1)
    public void testSwitchToSingleIFrames() {
        System.out.println("----- BTH6 iFrame: Single Frames -----");
        iFramePage.openFramesPage();

        String frame1Text = iFramePage.getFrame1Heading();
        System.out.println("Frame 1 heading: " + frame1Text);
        Assert.assertEquals(frame1Text, "This is a sample page");

        String frame2Text = iFramePage.getFrame2Heading();
        System.out.println("Frame 2 heading: " + frame2Text);
        Assert.assertEquals(frame2Text, "This is a sample page");

        String mainTitle = iFramePage.getMainPageHeading();
        System.out.println("Main page heading after defaultContent(): " + mainTitle);
        Assert.assertEquals(mainTitle, "Frames");
    }

    @Test(priority = 2)
    public void testSwitchToNestedIFrames() {
        System.out.println("----- BTH6 iFrame: Nested Frames -----");
        iFramePage.openNestedFramesPage();

        String[] hierarchyTexts = iFramePage.readNestedFramesHierarchy();
        System.out.println("Parent frame text: " + hierarchyTexts[0]);
        System.out.println("Child iframe text: " + hierarchyTexts[1]);
        System.out.println("Back to parent frame text: " + hierarchyTexts[2]);
        System.out.println("Main page heading: " + hierarchyTexts[3]);

        Assert.assertTrue(hierarchyTexts[0].contains("Parent frame"), "Không đọc được nội dung Parent frame!");
        Assert.assertTrue(hierarchyTexts[1].contains("Child Iframe"), "Không đọc được nội dung Child Iframe!");
        Assert.assertTrue(hierarchyTexts[2].contains("Parent frame"), "Không quay lại được Parent frame!");
        Assert.assertEquals(hierarchyTexts[3], "Nested Frames");
    }
}

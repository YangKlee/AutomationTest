package com.BTH6.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.BTH6.base.BaseTest;
import com.BTH6.pages.IFramePage;
import com.BTH6.utils.LogUtils;
import com.BTH6.utils.TestDataReader;

/**
 * BTH6 - Kiểm thử xử lý iFrame và Nested iFrame theo mô hình POM.
 */
public class BTH6_IFrameTest extends BaseTest {

    private IFramePage iFramePage;

    @BeforeClass(alwaysRun = true)
    public void initPages() {
        iFramePage = new IFramePage(getDriver());
    }

    @Test(priority = 1)
    public void testSwitchToSingleIFrames() {
        LogUtils.step("Kiểm tra chuyển đổi qua lại các Single iFrame trên DemoQA");
        iFramePage.openFramesPage();

        String expectedHeading = TestDataReader.getString("iframe.expectedFrameHeading");
        String frame1Text = iFramePage.getFrame1Heading();
        LogUtils.info("Frame 1 heading: " + frame1Text);
        Assert.assertEquals(frame1Text, expectedHeading);

        String frame2Text = iFramePage.getFrame2Heading();
        LogUtils.info("Frame 2 heading: " + frame2Text);
        Assert.assertEquals(frame2Text, expectedHeading);

        String mainTitle = iFramePage.getMainPageHeading();
        LogUtils.info("Main page heading after defaultContent(): " + mainTitle);
        Assert.assertEquals(mainTitle, TestDataReader.getString("iframe.expectedFramesMainHeading"));
    }

    @Test(priority = 2)
    public void testSwitchToNestedIFrames() {
        LogUtils.step("Kiểm tra đọc cấu trúc Nested iFrame (Parent -> Child -> Parent -> Main)");
        iFramePage.openNestedFramesPage();

        String[] hierarchyTexts = iFramePage.readNestedFramesHierarchy();
        LogUtils.info("Parent frame text: " + hierarchyTexts[0]);
        LogUtils.info("Child iframe text: " + hierarchyTexts[1]);
        LogUtils.info("Back to parent frame text: " + hierarchyTexts[2]);
        LogUtils.info("Main page heading: " + hierarchyTexts[3]);

        Assert.assertTrue(
                hierarchyTexts[0].contains(TestDataReader.getString("iframe.expectedParentFrameSubstring")),
                "Không đọc được nội dung Parent frame!"
        );
        Assert.assertTrue(
                hierarchyTexts[1].contains(TestDataReader.getString("iframe.expectedChildFrameSubstring")),
                "Không đọc được nội dung Child Iframe!"
        );
        Assert.assertTrue(
                hierarchyTexts[2].contains(TestDataReader.getString("iframe.expectedParentFrameSubstring")),
                "Không quay lại được Parent frame!"
        );
        Assert.assertEquals(hierarchyTexts[3], TestDataReader.getString("iframe.expectedNestedMainHeading"));
    }
}

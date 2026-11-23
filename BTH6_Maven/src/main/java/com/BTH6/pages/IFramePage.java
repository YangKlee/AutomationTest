package com.BTH6.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.BTH6.base.ValidateHelper;

/**
 * POM cho bài thực hành xử lý iFrame & Nested iFrame (DemoQA Frames)
 */
public class IFramePage {

    private final WebDriver driver;
    private final ValidateHelper validateHelper;

    public static final String FRAMES_URL = "https://demoqa.com/frames";
    public static final String NESTED_FRAMES_URL = "https://demoqa.com/nestedframes";

    private final By frame1Locator = By.id("frame1");
    private final By frame2Locator = By.id("frame2");
    private final By sampleHeading = By.id("sampleHeading");
    private final By bodyTag = By.tagName("body");
    private final By childFrameTag = By.tagName("iframe");
    private final By mainHeaderText = By.xpath("//div[@id='framesWrapper']/h1 | //h1");

    public IFramePage(WebDriver driver) {
        this.driver = driver;
        this.validateHelper = new ValidateHelper(driver);
    }

    public void openFramesPage() {
        driver.get(FRAMES_URL);
        validateHelper.waitForPageLoaded();
    }

    public void openNestedFramesPage() {
        driver.get(NESTED_FRAMES_URL);
        validateHelper.waitForPageLoaded();
    }

    public String getFrame1Heading() {
        validateHelper.switchToFrame("frame1");
        String text = validateHelper.getText(sampleHeading);
        validateHelper.switchToDefaultContent();
        return text;
    }

    public String getFrame2Heading() {
        validateHelper.switchToFrame(frame2Locator);
        String text = validateHelper.getText(sampleHeading);
        validateHelper.switchToDefaultContent();
        return text;
    }

    public String getMainPageHeading() {
        validateHelper.switchToDefaultContent();
        return validateHelper.getText(mainHeaderText);
    }

    public String[] readNestedFramesHierarchy() {
        validateHelper.switchToFrame(frame1Locator);
        String parentText = validateHelper.getText(bodyTag);

        validateHelper.switchToFrame(childFrameTag);
        String childText = validateHelper.getText(bodyTag);

        validateHelper.switchToParentFrame();
        String backToParentText = validateHelper.getText(bodyTag);

        validateHelper.switchToDefaultContent();
        String mainText = validateHelper.getText(mainHeaderText);

        return new String[] { parentText, childText, backToParentText, mainText };
    }
}
